package com.arrazyfathan.pocketrig.service.network

import android.util.Log
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Local UDP forwarding engine supporting IPv4/IPv6 DNS (53), QUIC/HTTP3 (443), and general UDP.
 * Uses a bound [DatagramSocket] protected via [protectSocket] so DNS and QUIC traffic
 * bypass the TUN interface and forward cleanly with [NetworkShaper] enforcement.
 */
internal class UdpForwarder(
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher,
    private val shaperProvider: () -> NetworkShaper,
    private val protectSocket: (DatagramSocket) -> Boolean,
    private val writeToTun: (ByteArray) -> Unit
) {
    private val sessions = ConcurrentHashMap<FlowKey, UdpSession>()

    fun handlePacket(packet: ParsedIpPacket) {
        val payload = packet.copyPayload()
        if (payload.isEmpty()) return
        val shaper = shaperProvider()
        val isDns = packet.dstPort == DNS_PORT || packet.srcPort == DNS_PORT
        if (!isDns && shaper.shouldDropPacket()) return

        val key = packet.flowKey()
        val session = sessions[key] ?: createSession(key) ?: return
        session.lastActivityMillis = System.currentTimeMillis()

        val delayMs = shaper.computeUplinkDelayMs(payload.size)
        scope.launch(ioDispatcher) {
            if (delayMs > 0L) delay(delayMs)
            session.send(payload, packet.dstAddress, packet.dstPort)
        }
    }

    fun close() {
        val snapshot = sessions.values.toList()
        sessions.clear()
        snapshot.forEach { it.close() }
    }

    private fun createSession(key: FlowKey): UdpSession? {
        evictIfOverCapacity()
        val socket = try {
            // DatagramSocket() binds to an ephemeral local port immediately and allocates its native FD.
            DatagramSocket().apply {
                soTimeout = SOCKET_READ_TIMEOUT_MS
            }
        } catch (e: Exception) {
            Log.w(TAG, "UDP socket creation failed: ${e.javaClass.simpleName}: ${e.message}")
            return null
        }

        if (!protectSocket(socket)) {
            Log.w(TAG, "UDP protect() returned false for $key")
            closeQuietly(socket)
            return null
        }

        val session = UdpSession(key, socket)
        val existing = sessions.putIfAbsent(key, session)
        if (existing != null) {
            closeQuietly(socket)
            return existing
        }

        session.readerJob = scope.launch(ioDispatcher) {
            readLoop(session)
        }
        return session
    }

    private suspend fun readLoop(session: UdpSession) {
        val receiveBuffer = ByteArray(MAX_UDP_PAYLOAD)
        val datagram = DatagramPacket(receiveBuffer, receiveBuffer.size)
        val isDns = session.key.remotePort == DNS_PORT
        val idleTimeoutMs = if (isDns) DNS_IDLE_TIMEOUT_MS else SESSION_IDLE_TIMEOUT_MS
        try {
            while (scope.isActive && !session.socket.isClosed) {
                datagram.setLength(receiveBuffer.size)
                try {
                    session.socket.receive(datagram)
                } catch (_: SocketTimeoutException) {
                    val idleMs = System.currentTimeMillis() - session.lastActivityMillis
                    if (idleMs > idleTimeoutMs) break
                    continue
                }

                session.lastActivityMillis = System.currentTimeMillis()
                val length = datagram.length
                if (length <= 0) continue
                if (!isDns && shaperProvider().shouldDropPacket()) continue

                deliverResponse(session, receiveBuffer.copyOf(length), isDns)
                // DNS queries are single request-response; release the socket & thread right after reply
                if (isDns) break
            }
        } catch (e: Exception) {
            if (!session.socket.isClosed) {
                Log.w(TAG, "UDP readLoop error for ${session.key}: ${e.javaClass.simpleName}: ${e.message}")
            }
        } finally {
            sessions.remove(session.key, session)
            session.close()
        }
    }

    private suspend fun deliverResponse(session: UdpSession, responsePayload: ByteArray, isDns: Boolean) {
        val responsePacket = IpPacketCodec.buildUdpPacket(
            version = session.key.version,
            srcAddress = session.key.remoteAddress,
            srcPort = session.key.remotePort,
            dstAddress = session.key.clientAddress,
            dstPort = session.key.clientPort,
            payload = responsePayload
        )
        val shaper = shaperProvider()
        val pacingDelayMs = shaper.computeDownlinkBandwidthDelayMs(responsePayload.size)
        if (pacingDelayMs > 0L) delay(pacingDelayMs)
        val latencyDelayMs = shaper.computeOneWayLatencyMs()
        if (latencyDelayMs > 0L && !isDns) {
            scope.launch(ioDispatcher) {
                delay(latencyDelayMs)
                writeToTun(responsePacket)
            }
        } else {
            if (latencyDelayMs > 0L) delay(latencyDelayMs)
            writeToTun(responsePacket)
        }
    }

    private fun evictIfOverCapacity() {
        if (sessions.size < MAX_UDP_SESSIONS) return
        val now = System.currentTimeMillis()
        sessions.entries
            .filter { (_, session) -> now - session.lastActivityMillis > SESSION_IDLE_TIMEOUT_MS }
            .forEach { (key, session) ->
                if (sessions.remove(key, session)) {
                    session.close()
                }
            }
    }

    private fun closeQuietly(socket: DatagramSocket) {
        try {
            socket.close()
        } catch (_: Exception) {
            // Ignore close errors
        }
    }

    private inner class UdpSession(val key: FlowKey, val socket: DatagramSocket) {
        @Volatile
        var lastActivityMillis: Long = System.currentTimeMillis()
        var readerJob: Job? = null

        @Synchronized
        fun send(payload: ByteArray, address: InetAddress, port: Int) {
            if (socket.isClosed) return
            try {
                socket.send(DatagramPacket(payload, payload.size, InetSocketAddress(address, port)))
            } catch (e: Exception) {
                Log.w(TAG, "UDP send failed to ${address.hostAddress}:$port: ${e.javaClass.simpleName}: ${e.message}")
            }
        }

        fun close() {
            readerJob?.cancel()
            closeQuietly(socket)
        }
    }

    private companion object {
        const val TAG = "PocketRigTun"
        const val DNS_PORT = 53
        const val MAX_UDP_PAYLOAD = 16_384
        const val SOCKET_READ_TIMEOUT_MS = 3_000
        const val DNS_IDLE_TIMEOUT_MS = 3_000L
        const val SESSION_IDLE_TIMEOUT_MS = 20_000L
        const val MAX_UDP_SESSIONS = 128
    }
}

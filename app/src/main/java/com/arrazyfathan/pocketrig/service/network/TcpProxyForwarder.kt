package com.arrazyfathan.pocketrig.service.network

import android.util.Log
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Lightweight user-space TCP proxy bridging TUN flows to protected outbound sockets.
 * Uses [SocketChannel.open] so the native socket FD is allocated before [protectSocket] is invoked,
 * handling HTTP, HTTPS/TLS, and WebSockets over IPv4/IPv6 with [NetworkShaper] enforcement.
 */
internal class TcpProxyForwarder(
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher,
    private val shaperProvider: () -> NetworkShaper,
    private val protectSocket: (Socket) -> Boolean,
    private val writeToTun: (ByteArray) -> Unit
) {
    private val sessions = ConcurrentHashMap<FlowKey, TcpSession>()

    fun handlePacket(packet: ParsedIpPacket) {
        val key = packet.flowKey()
        val isSyn = (packet.tcpFlags and TCP_FLAG_SYN) != 0
        val isAck = (packet.tcpFlags and TCP_FLAG_ACK) != 0
        val isRst = (packet.tcpFlags and TCP_FLAG_RST) != 0
        val isFin = (packet.tcpFlags and TCP_FLAG_FIN) != 0

        if (isRst) {
            sessions.remove(key)?.close()
            return
        }

        if (isSyn && !isAck) {
            handleSyn(key, packet)
            return
        }

        val session = sessions[key]
        if (session == null) {
            sendRst(key, packet)
            return
        }

        session.touch()
        if (packet.payloadLength > 0) {
            handleClientPayload(session, packet)
        }
        if (isFin) {
            handleClientFin(session, packet)
        }
    }

    fun close() {
        val snapshot = sessions.values.toList()
        sessions.clear()
        snapshot.forEach { it.close() }
    }

    private fun handleSyn(key: FlowKey, packet: ParsedIpPacket) {
        val existing = sessions[key]
        if (existing != null && existing.initialClientSeq == packet.seqNumber && !existing.isClosed.get()) {
            // Ignore duplicate SYN retransmission while connect/handshake is already in progress
            return
        }
        sessions.remove(key)?.close()
        evictStaleSessions()

        val initialServerSeq = (System.nanoTime() and SEQ_MASK)
        val expectedClientSeq = (packet.seqNumber + 1L) and SEQ_MASK
        val session = TcpSession(
            key = key,
            initialClientSeq = packet.seqNumber,
            serverSeq = initialServerSeq,
            clientAck = expectedClientSeq
        )
        sessions[key] = session

        session.connectJob = scope.launch(ioDispatcher) {
            connectAndBridge(session)
        }
    }

    private suspend fun connectAndBridge(session: TcpSession) {
        val socket = Socket()
        try {
            // Bind to an ephemeral local port first so the native socket FD is allocated before protect().
            // Plain Socket (unlike SocketChannel.socket()) supports full-duplex concurrent read() + write()
            // without deadlocking on SocketAdaptor's shared blockingLock().
            socket.bind(InetSocketAddress(0))
            if (!protectSocket(socket)) {
                Log.w(TAG, "TCP protect() returned false for ${session.key}")
                closeWithRst(session)
                return
            }
            socket.tcpNoDelay = true
            socket.connect(
                InetSocketAddress(session.key.remoteAddress, session.key.remotePort),
                CONNECT_TIMEOUT_MS
            )
            session.socket = socket

            // Inject initial handshake propagation latency before returning SYN-ACK
            val handshakeDelay = shaperProvider().computeOneWayLatencyMs()
            if (handshakeDelay > 0L) delay(handshakeDelay)

            session.sendControl(TCP_FLAG_SYN or TCP_FLAG_ACK, advanceSeqByOne = true, mssOption = TCP_MSS)
            session.uplinkJob = scope.launch(ioDispatcher) { uplinkLoop(session, socket) }
            session.downlinkDeliveryJob = scope.launch(ioDispatcher) { downlinkDeliveryLoop(session) }
            downlinkLoop(session, socket)
        } catch (e: Exception) {
            if (!session.isClosed.get()) {
                Log.w(
                    TAG,
                    "TCP connect/bridge failed ${session.key.remoteAddress.hostAddress}:${session.key.remotePort}: " +
                        "${e.javaClass.simpleName}: ${e.message}"
                )
            }
            closeWithRst(session)
        } finally {
            sessions.remove(session.key, session)
            session.close()
            try {
                socket.close()
            } catch (_: Exception) {
                // Ignore close errors
            }
        }
    }

    private fun handleClientPayload(session: TcpSession, packet: ParsedIpPacket) {
        val expected = session.clientAck
        if (packet.seqNumber != expected) {
            session.sendControl(TCP_FLAG_ACK, advanceSeqByOne = false)
            return
        }

        val shaper = shaperProvider()
        if (shaper.shouldDropPacket()) return

        val payload = packet.copyPayload()
        session.advanceClientAck(payload.size.toLong())
        session.sendControl(TCP_FLAG_ACK, advanceSeqByOne = false)
        val deliverAt = System.nanoTime() + shaper.computeOneWayLatencyMs() * NANOS_PER_MILLI
        session.uplinkChannel.trySend(DelayedChunk(payload, deliverAt))
    }

    private fun handleClientFin(session: TcpSession, packet: ParsedIpPacket) {
        val expectedAfterData = (packet.seqNumber + packet.payloadLength.toLong()) and SEQ_MASK
        if (expectedAfterData == session.clientAck) {
            session.advanceClientAck(1L)
        }
        session.sendControl(TCP_FLAG_ACK, advanceSeqByOne = false)
        session.uplinkChannel.close()
        try {
            session.socket?.shutdownOutput()
        } catch (_: Exception) {
            // Ignore shutdown errors on already-closed sockets
        }
    }

    private suspend fun uplinkLoop(session: TcpSession, socket: Socket) {
        try {
            val output = socket.getOutputStream()
            for (item in session.uplinkChannel) {
                val waitForLatencyMs = (item.deliverAtNanos - System.nanoTime()) / NANOS_PER_MILLI
                if (waitForLatencyMs > 0L) delay(waitForLatencyMs)
                val pacingDelayMs = shaperProvider().computeUplinkBandwidthDelayMs(item.bytes.size)
                if (pacingDelayMs > 0L) delay(pacingDelayMs)
                output.write(item.bytes)
                output.flush()
                session.touch()
            }
        } catch (_: Exception) {
            // Expected on socket shutdown/close
        }
    }

    private suspend fun downlinkLoop(session: TcpSession, socket: Socket) {
        val input = socket.getInputStream()
        val buffer = ByteArray(TCP_MSS)
        while (scope.isActive && !session.isClosed.get()) {
            val read = input.read(buffer)
            val shaper = shaperProvider()
            if (read < 0) {
                val deliverAt = System.nanoTime() + shaper.computeOneWayLatencyMs() * NANOS_PER_MILLI
                session.downlinkChannel.send(DelayedDownlink.Fin(deliverAt))
                session.downlinkChannel.close()
                session.downlinkDeliveryJob?.join()
                break
            }
            if (read == 0) continue

            // Pace reads strictly by the downlink token bucket so full configured bandwidth is achieved
            val pacingDelayMs = shaper.computeDownlinkBandwidthDelayMs(read)
            if (pacingDelayMs > 0L) delay(pacingDelayMs)

            val extraStallMs = if (shaper.shouldDropPacket()) {
                SIMULATED_RETRANSMIT_STALL_MS + shaper.config.latencyMs.toLong()
            } else {
                0L
            }
            val deliverAt = System.nanoTime() + (shaper.computeOneWayLatencyMs() + extraStallMs) * NANOS_PER_MILLI
            session.downlinkChannel.send(DelayedDownlink.Data(buffer.copyOf(read), deliverAt))
            session.touch()
        }
    }

    private suspend fun downlinkDeliveryLoop(session: TcpSession) {
        try {
            for (item in session.downlinkChannel) {
                val waitMs = (item.deliverAtNanos - System.nanoTime()) / NANOS_PER_MILLI
                if (waitMs > 0L) delay(waitMs)
                when (item) {
                    is DelayedDownlink.Data -> session.sendData(item.bytes, item.bytes.size)
                    is DelayedDownlink.Fin -> session.sendControl(TCP_FLAG_FIN or TCP_FLAG_ACK, advanceSeqByOne = true)
                }
            }
        } catch (_: Exception) {
            // Expected on teardown
        }
    }

    private fun closeWithRst(session: TcpSession) {
        if (session.isClosed.get()) return
        session.sendControl(TCP_FLAG_RST or TCP_FLAG_ACK, advanceSeqByOne = false)
        sessions.remove(session.key, session)
        session.close()
    }

    private fun sendRst(key: FlowKey, packet: ParsedIpPacket) {
        val rst = IpPacketCodec.buildTcpPacket(
            version = key.version,
            srcAddress = key.remoteAddress,
            srcPort = key.remotePort,
            dstAddress = key.clientAddress,
            dstPort = key.clientPort,
            seqNumber = packet.ackNumber,
            ackNumber = (packet.seqNumber + packet.payloadLength.toLong().coerceAtLeast(1L)) and SEQ_MASK,
            flags = TCP_FLAG_RST or TCP_FLAG_ACK,
            windowSize = 0
        )
        writeToTun(rst)
    }

    private fun evictStaleSessions() {
        if (sessions.size < MAX_TCP_SESSIONS) return
        val now = System.currentTimeMillis()
        sessions.entries
            .filter { (_, session) -> now - session.lastActivityMillis > SESSION_IDLE_TIMEOUT_MS }
            .forEach { (key, session) ->
                if (sessions.remove(key, session)) {
                    session.close()
                }
            }
    }

    private class DelayedChunk(val bytes: ByteArray, val deliverAtNanos: Long)

    private sealed class DelayedDownlink(val deliverAtNanos: Long) {
        class Data(val bytes: ByteArray, deliverAtNanos: Long) : DelayedDownlink(deliverAtNanos)
        class Fin(deliverAtNanos: Long) : DelayedDownlink(deliverAtNanos)
    }

    private inner class TcpSession(
        val key: FlowKey,
        val initialClientSeq: Long,
        @Volatile var serverSeq: Long,
        @Volatile var clientAck: Long
    ) {
        val isClosed = AtomicBoolean(false)
        val uplinkChannel = Channel<DelayedChunk>(UPLINK_CHANNEL_CAPACITY)
        val downlinkChannel = Channel<DelayedDownlink>(DOWNLINK_CHANNEL_CAPACITY)

        @Volatile
        var socket: Socket? = null

        @Volatile
        var lastActivityMillis: Long = System.currentTimeMillis()
        var connectJob: Job? = null
        var uplinkJob: Job? = null
        var downlinkDeliveryJob: Job? = null

        fun touch() {
            lastActivityMillis = System.currentTimeMillis()
        }

        @Synchronized
        fun advanceClientAck(delta: Long) {
            clientAck = (clientAck + delta) and SEQ_MASK
        }

        @Synchronized
        fun sendControl(flags: Int, advanceSeqByOne: Boolean, mssOption: Int? = null) {
            if (isClosed.get()) return
            val packet = IpPacketCodec.buildTcpPacket(
                version = key.version,
                srcAddress = key.remoteAddress,
                srcPort = key.remotePort,
                dstAddress = key.clientAddress,
                dstPort = key.clientPort,
                seqNumber = serverSeq,
                ackNumber = clientAck,
                flags = flags,
                windowSize = ADVERTISED_WINDOW,
                mssOption = mssOption
            )
            if (advanceSeqByOne) {
                serverSeq = (serverSeq + 1L) and SEQ_MASK
            }
            writeToTun(packet)
        }

        @Synchronized
        fun sendData(payload: ByteArray, length: Int) {
            if (isClosed.get()) return
            val packet = IpPacketCodec.buildTcpPacket(
                version = key.version,
                srcAddress = key.remoteAddress,
                srcPort = key.remotePort,
                dstAddress = key.clientAddress,
                dstPort = key.clientPort,
                seqNumber = serverSeq,
                ackNumber = clientAck,
                flags = TCP_FLAG_PSH or TCP_FLAG_ACK,
                windowSize = ADVERTISED_WINDOW,
                payload = payload,
                payloadLength = length
            )
            serverSeq = (serverSeq + length.toLong()) and SEQ_MASK
            writeToTun(packet)
        }

        fun close() {
            if (!isClosed.compareAndSet(false, true)) return
            uplinkChannel.close()
            downlinkChannel.close()
            connectJob?.cancel()
            uplinkJob?.cancel()
            downlinkDeliveryJob?.cancel()
            try {
                socket?.close()
            } catch (_: Exception) {
                // Ignore close errors during teardown
            }
        }
    }

    private companion object {
        const val TAG = "PocketRigTun"
        const val SEQ_MASK = 0xFFFF_FFFFL
        const val TCP_MSS = 1_360
        const val ADVERTISED_WINDOW = 65_535
        const val CONNECT_TIMEOUT_MS = 10_000
        const val SIMULATED_RETRANSMIT_STALL_MS = 150L
        const val UPLINK_CHANNEL_CAPACITY = 128
        const val DOWNLINK_CHANNEL_CAPACITY = 256
        const val NANOS_PER_MILLI = 1_000_000L
        const val SESSION_IDLE_TIMEOUT_MS = 60_000L
        const val MAX_TCP_SESSIONS = 128
    }
}

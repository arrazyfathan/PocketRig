package com.arrazyfathan.pocketrig.service.network

import android.os.ParcelFileDescriptor
import android.util.Log
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramSocket
import java.net.Socket
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Unified local Android TUN packet engine supporting both **Offline Blackhole** (silent drop,
 * zero outbound sockets) and **Network Throttler** (asymmetric kbps rate limiting, propagation
 * latency/jitter pipe, and packet loss) with zero-teardown live mode switching.
 *
 * IMPORTANT: Never closes [FileInputStream] or [FileOutputStream] directly on [tunFd.fileDescriptor];
 * [RigNetworkGuardVpnService] exclusively owns and closes [ParcelFileDescriptor] so a cancelled
 * reader thread can never close a recycled POSIX FD number belonging to a new TUN session.
 */
internal class TunPacketEngine(
    private val tunFd: ParcelFileDescriptor,
    initialConfig: NetworkThrottleConfig?,
    protectTcpSocket: (Socket) -> Boolean,
    protectUdpSocket: (DatagramSocket) -> Boolean
) {
    private val ioExecutor = Executors.newCachedThreadPool()
    private val ioDispatcher = ioExecutor.asCoroutineDispatcher()
    private val engineScope = CoroutineScope(SupervisorJob() + ioDispatcher)

    @Volatile
    private var blackholeMode: Boolean = initialConfig == null

    @Volatile
    private var activeShaper: NetworkShaper = NetworkShaper(initialConfig ?: NetworkThrottleConfig.DEFAULT)

    @Volatile
    private var stopped: Boolean = false

    private val writeLock = Any()
    private val tunInput = FileInputStream(tunFd.fileDescriptor)
    private val tunOutput = FileOutputStream(tunFd.fileDescriptor)
    private val udpForwarder = UdpForwarder(
        scope = engineScope,
        ioDispatcher = ioDispatcher,
        shaperProvider = { activeShaper },
        protectSocket = protectUdpSocket,
        writeToTun = ::writePacketToTun
    )
    private val tcpForwarder = TcpProxyForwarder(
        scope = engineScope,
        ioDispatcher = ioDispatcher,
        shaperProvider = { activeShaper },
        protectSocket = protectTcpSocket,
        writeToTun = ::writePacketToTun
    )
    private var readerJob: Job? = null

    fun start() {
        readerJob = engineScope.launch(ioDispatcher) {
            readLoop()
        }
    }

    /**
     * Hot-swaps between Offline Blackhole (`config == null`) and any throttling preset/custom
     * profile in-place without tearing down the Android TUN interface.
     */
    fun updateConfig(config: NetworkThrottleConfig?) {
        if (config == null) {
            blackholeMode = true
            tcpForwarder.close()
            udpForwarder.close()
        } else {
            activeShaper = NetworkShaper(config)
            blackholeMode = false
        }
    }

    fun stop() {
        stopped = true
        readerJob?.cancel()
        readerJob = null
        tcpForwarder.close()
        udpForwarder.close()
        engineScope.cancel()
        ioExecutor.shutdownNow()
    }

    private fun readLoop() {
        val buffer = ByteArray(MAX_PACKET_SIZE)
        try {
            while (!stopped && engineScope.isActive) {
                val bytesRead = tunInput.read(buffer)
                if (bytesRead < 0) break
                if (bytesRead == 0 || blackholeMode) continue
                val packet = IpPacketCodec.parse(buffer, bytesRead) ?: continue
                when (packet.protocol) {
                    PROTOCOL_UDP -> udpForwarder.handlePacket(packet)
                    PROTOCOL_TCP -> tcpForwarder.handlePacket(packet)
                }
            }
        } catch (e: Exception) {
            if (!stopped) {
                Log.w(TAG, "TUN readLoop ended unexpectedly: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }

    private fun writePacketToTun(packet: ByteArray) {
        if (stopped || blackholeMode) return
        synchronized(writeLock) {
            if (stopped || blackholeMode) return
            try {
                tunOutput.write(packet)
                tunOutput.flush()
            } catch (e: Exception) {
                if (!stopped) {
                    Log.w(TAG, "TUN write failed: ${e.javaClass.simpleName}: ${e.message}")
                }
            }
        }
    }

    private companion object {
        const val TAG = "PocketRigTun"
        const val MAX_PACKET_SIZE = 32_767
    }
}

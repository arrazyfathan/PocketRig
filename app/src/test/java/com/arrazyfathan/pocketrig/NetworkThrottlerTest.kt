package com.arrazyfathan.pocketrig

import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.service.network.IP_VERSION_4
import com.arrazyfathan.pocketrig.service.network.IP_VERSION_6
import com.arrazyfathan.pocketrig.service.network.IpPacketCodec
import com.arrazyfathan.pocketrig.service.network.NetworkShaper
import com.arrazyfathan.pocketrig.service.network.PROTOCOL_TCP
import com.arrazyfathan.pocketrig.service.network.PROTOCOL_UDP
import com.arrazyfathan.pocketrig.service.network.TCP_FLAG_ACK
import com.arrazyfathan.pocketrig.service.network.TCP_FLAG_PSH
import com.arrazyfathan.pocketrig.service.network.TokenBucket
import java.net.InetAddress
import kotlin.random.Random
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkThrottlerTest {

    @Test
    fun `NetworkSimulationMode resolves preset throttle configs accurately`() {
        assertNull(NetworkSimulationMode.OFF.resolveThrottleConfig())
        assertNull(NetworkSimulationMode.OFFLINE_BLACKHOLE.resolveThrottleConfig())
        assertEquals(NetworkThrottleConfig.EDGE_2G, NetworkSimulationMode.EDGE_2G.resolveThrottleConfig())
        assertEquals(NetworkThrottleConfig.SLOW_3G, NetworkSimulationMode.SLOW_3G.resolveThrottleConfig())
        assertEquals(NetworkThrottleConfig.FLAKY_MOBILE, NetworkSimulationMode.FLAKY_MOBILE.resolveThrottleConfig())

        val custom = NetworkThrottleConfig(downloadKbps = 750, uploadKbps = 250, latencyMs = 180)
        assertEquals(custom, NetworkSimulationMode.CUSTOM.resolveThrottleConfig(custom))
        assertTrue(NetworkSimulationMode.EDGE_2G.isThrottling)
        assertFalse(NetworkSimulationMode.OFFLINE_BLACKHOLE.isThrottling)
    }

    @Test
    fun `NetworkThrottleConfig sanitizes out-of-range values`() {
        val raw = NetworkThrottleConfig(
            downloadKbps = -10,
            uploadKbps = 100_000,
            latencyMs = 99_999,
            jitterMs = -5,
            packetLossPercent = 150
        )
        val safe = raw.sanitized()
        assertEquals(NetworkThrottleConfig.MIN_SPEED_KBPS, safe.downloadKbps)
        assertEquals(NetworkThrottleConfig.MAX_UPLOAD_KBPS, safe.uploadKbps)
        assertEquals(NetworkThrottleConfig.MAX_LATENCY_MS, safe.latencyMs)
        assertEquals(NetworkThrottleConfig.MIN_JITTER_MS, safe.jitterMs)
        assertEquals(NetworkThrottleConfig.MAX_PACKET_LOSS_PERCENT, safe.packetLossPercent)
    }

    @Test
    fun `TokenBucket allows initial burst and enforces sustained kbps delay`() {
        var nowNanos = 0L
        // 80 kbps = 10,000 bytes/sec; burst capacity = max(1500, 500) = 1500 bytes
        val bucket = TokenBucket(rateKbps = 80, clockNanos = { nowNanos })

        assertEquals(0L, bucket.reserveDelayMs(1_500))

        // Bucket is now empty; sending 1,000 bytes at 10,000 B/s requires 100ms
        assertEquals(100L, bucket.reserveDelayMs(1_000))

        // After 500ms elapses, bucket refills to full 1,500 B burst
        nowNanos += 500_000_000L
        assertEquals(0L, bucket.reserveDelayMs(1_000))
    }

    @Test
    fun `NetworkShaper enforces deterministic packet loss bounds and half-RTT latency`() {
        val zeroLoss = NetworkShaper(
            NetworkThrottleConfig(
                downloadKbps = 50_000,
                uploadKbps = 50_000,
                latencyMs = 400,
                jitterMs = 0,
                packetLossPercent = 0
            ),
            random = Random(42)
        )
        assertFalse(zeroLoss.shouldDropPacket())
        assertEquals(200L, zeroLoss.computeUplinkDelayMs(100))
        assertEquals(200L, zeroLoss.computeDownlinkDelayMs(100))

        val fullLoss = NetworkShaper(
            NetworkThrottleConfig(packetLossPercent = 100),
            random = Random(42)
        )
        assertTrue(fullLoss.shouldDropPacket())
    }

    @Test
    fun `IpPacketCodec round-trips IPv4 UDP packet with valid checksum`() {
        val src = InetAddress.getByName("1.1.1.1")
        val dst = InetAddress.getByName("10.215.173.1")
        val payload = "dns-response-payload".encodeToByteArray()

        val raw = IpPacketCodec.buildUdpPacket(
            version = IP_VERSION_4,
            srcAddress = src,
            srcPort = 53,
            dstAddress = dst,
            dstPort = 54_321,
            payload = payload
        )

        val parsed = IpPacketCodec.parse(raw, raw.size)
        assertNotNull(parsed)
        parsed!!
        assertEquals(IP_VERSION_4, parsed.version)
        assertEquals(PROTOCOL_UDP, parsed.protocol)
        assertEquals(src, parsed.srcAddress)
        assertEquals(dst, parsed.dstAddress)
        assertEquals(53, parsed.srcPort)
        assertEquals(54_321, parsed.dstPort)
        assertArrayEquals(payload, parsed.copyPayload())
        // IPv4 header checksum validates to 0
        assertEquals(0, IpPacketCodec.internetChecksum(raw, 0, 20))
    }

    @Test
    fun `IpPacketCodec round-trips IPv6 TCP packet with valid checksum`() {
        val src = InetAddress.getByName("2606:4700:4700::1111")
        val dst = InetAddress.getByName("fd00:1:fd00:1:fd00:1:fd00:1")
        val payload = "hello-tls".encodeToByteArray()

        val raw = IpPacketCodec.buildTcpPacket(
            version = IP_VERSION_6,
            srcAddress = src,
            srcPort = 443,
            dstAddress = dst,
            dstPort = 49_152,
            seqNumber = 1_234_567L,
            ackNumber = 7_654_321L,
            flags = TCP_FLAG_PSH or TCP_FLAG_ACK,
            windowSize = 65_535,
            payload = payload
        )

        val parsed = IpPacketCodec.parse(raw, raw.size)
        assertNotNull(parsed)
        parsed!!
        assertEquals(IP_VERSION_6, parsed.version)
        assertEquals(PROTOCOL_TCP, parsed.protocol)
        assertEquals(443, parsed.srcPort)
        assertEquals(49_152, parsed.dstPort)
        assertEquals(1_234_567L, parsed.seqNumber)
        assertEquals(7_654_321L, parsed.ackNumber)
        assertEquals(TCP_FLAG_PSH or TCP_FLAG_ACK, parsed.tcpFlags)
        assertArrayEquals(payload, parsed.copyPayload())
        assertEquals(
            0,
            IpPacketCodec.computeTransportChecksum(
                version = IP_VERSION_6,
                protocol = PROTOCOL_TCP,
                srcAddress = src,
                dstAddress = dst,
                packet = raw,
                transportOffset = 40,
                transportLen = raw.size - 40
            )
        )
    }
}

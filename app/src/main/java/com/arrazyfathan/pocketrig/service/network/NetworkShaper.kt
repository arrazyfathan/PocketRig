package com.arrazyfathan.pocketrig.service.network

import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Thread-safe token-bucket rate limiter measured in kilobits per second (kbps).
 * Accumulates fractional sub-millisecond debt across consecutive packets and only sleeps
 * once the deficit reaches [MIN_PACE_DELAY_MS] (avoiding per-packet `ceil()` quantization
 * loss at multi-Mbps rates while staying dead-accurate from 10 kbps to 50 Mbps).
 */
class TokenBucket(rateKbps: Int, private val clockNanos: () -> Long = System::nanoTime) {
    private val bytesPerSecond: Double =
        rateKbps.coerceAtLeast(NetworkThrottleConfig.MIN_SPEED_KBPS) * BITS_PER_KILOBIT / BITS_PER_BYTE
    private val burstCapacityBytes: Double = max(MIN_BURST_BYTES, bytesPerSecond * BURST_WINDOW_SECONDS)
    private var availableTokens: Double = burstCapacityBytes
    private var lastRefillNanos: Long = clockNanos()

    @Synchronized
    fun reserveDelayMs(bytes: Int): Long {
        if (bytes <= 0) return 0L
        val now = clockNanos()
        val elapsedSeconds = ((now - lastRefillNanos).coerceAtLeast(0L)) / NANOS_PER_SECOND
        availableTokens = min(burstCapacityBytes, availableTokens + elapsedSeconds * bytesPerSecond)
        lastRefillNanos = now

        availableTokens -= bytes.toDouble()
        if (availableTokens >= 0.0) {
            return 0L
        }

        val deficitMs = (-availableTokens / bytesPerSecond) * MILLIS_PER_SECOND
        return if (deficitMs >= MIN_PACE_DELAY_MS) {
            deficitMs.roundToLong().coerceAtLeast(1L)
        } else {
            0L
        }
    }

    private companion object {
        const val BITS_PER_KILOBIT = 1_000.0
        const val BITS_PER_BYTE = 8.0
        const val MIN_BURST_BYTES = 1_500.0
        const val BURST_WINDOW_SECONDS = 0.05
        const val MIN_PACE_DELAY_MS = 4.0
        const val NANOS_PER_SECOND = 1_000_000_000.0
        const val MILLIS_PER_SECOND = 1_000.0
    }
}

/**
 * Traffic shaper separating **bandwidth pacing** ([computeUplinkBandwidthDelayMs] /
 * [computeDownlinkBandwidthDelayMs]) from **propagation latency** ([computeOneWayLatencyMs]),
 * so high-latency links still achieve their full configured throughput (just like a real
 * network pipe / `tc netem + tbf`).
 */
class NetworkShaper(
    rawConfig: NetworkThrottleConfig,
    private val random: Random = Random.Default,
    clockNanos: () -> Long = System::nanoTime
) {
    val config: NetworkThrottleConfig = rawConfig.sanitized()
    private val downlinkBucket = TokenBucket(config.downloadKbps, clockNanos)
    private val uplinkBucket = TokenBucket(config.uploadKbps, clockNanos)

    fun shouldDropPacket(): Boolean {
        val loss = config.packetLossPercent
        return when {
            loss <= 0 -> false
            loss >= PERCENT_MAX -> true
            else -> random.nextInt(PERCENT_MAX) < loss
        }
    }

    fun computeUplinkBandwidthDelayMs(bytes: Int): Long = uplinkBucket.reserveDelayMs(bytes)

    fun computeDownlinkBandwidthDelayMs(bytes: Int): Long = downlinkBucket.reserveDelayMs(bytes)

    fun computeUplinkDelayMs(bytes: Int): Long = computeUplinkBandwidthDelayMs(bytes) + computeOneWayLatencyMs()

    fun computeDownlinkDelayMs(bytes: Int): Long = computeDownlinkBandwidthDelayMs(bytes) + computeOneWayLatencyMs()

    fun computeOneWayLatencyMs(): Long {
        val halfLatency = config.latencyMs / 2
        val halfJitter = config.jitterMs / 2
        if (halfLatency <= 0 && halfJitter <= 0) return 0L
        val jitterOffset = if (halfJitter > 0) {
            random.nextInt(-halfJitter, halfJitter + 1)
        } else {
            0
        }
        return (halfLatency + jitterOffset).coerceAtLeast(0).toLong()
    }

    private companion object {
        const val PERCENT_MAX = 100
    }
}

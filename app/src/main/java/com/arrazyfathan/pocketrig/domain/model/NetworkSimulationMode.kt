package com.arrazyfathan.pocketrig.domain.model

data class NetworkThrottleConfig(
    val downloadKbps: Int = DEFAULT_DOWNLOAD_KBPS,
    val uploadKbps: Int = DEFAULT_UPLOAD_KBPS,
    val latencyMs: Int = DEFAULT_LATENCY_MS,
    val jitterMs: Int = DEFAULT_JITTER_MS,
    val packetLossPercent: Int = DEFAULT_PACKET_LOSS_PERCENT
) {
    fun sanitized(): NetworkThrottleConfig = copy(
        downloadKbps = downloadKbps.coerceIn(MIN_SPEED_KBPS, MAX_DOWNLOAD_KBPS),
        uploadKbps = uploadKbps.coerceIn(MIN_SPEED_KBPS, MAX_UPLOAD_KBPS),
        latencyMs = latencyMs.coerceIn(MIN_LATENCY_MS, MAX_LATENCY_MS),
        jitterMs = jitterMs.coerceIn(MIN_JITTER_MS, MAX_JITTER_MS),
        packetLossPercent = packetLossPercent.coerceIn(MIN_PACKET_LOSS_PERCENT, MAX_PACKET_LOSS_PERCENT)
    )

    companion object {
        const val MIN_SPEED_KBPS = 10
        const val MAX_DOWNLOAD_KBPS = 50_000
        const val MAX_UPLOAD_KBPS = 50_000
        const val MIN_LATENCY_MS = 0
        const val MAX_LATENCY_MS = 5_000
        const val MIN_JITTER_MS = 0
        const val MAX_JITTER_MS = 2_000
        const val MIN_PACKET_LOSS_PERCENT = 0
        const val MAX_PACKET_LOSS_PERCENT = 100

        const val DEFAULT_DOWNLOAD_KBPS = 250
        const val DEFAULT_UPLOAD_KBPS = 100
        const val DEFAULT_LATENCY_MS = 300
        const val DEFAULT_JITTER_MS = 50
        const val DEFAULT_PACKET_LOSS_PERCENT = 5

        val DEFAULT = NetworkThrottleConfig()

        val EDGE_2G = NetworkThrottleConfig(
            downloadKbps = 50,
            uploadKbps = 20,
            latencyMs = 600,
            jitterMs = 100,
            packetLossPercent = 2
        )

        val SLOW_3G = NetworkThrottleConfig(
            downloadKbps = 400,
            uploadKbps = 150,
            latencyMs = 250,
            jitterMs = 50,
            packetLossPercent = 1
        )

        val FLAKY_MOBILE = NetworkThrottleConfig(
            downloadKbps = 1_500,
            uploadKbps = 500,
            latencyMs = 400,
            jitterMs = 200,
            packetLossPercent = 12
        )
    }
}

enum class NetworkSimulationMode(val key: String) {
    OFF("off"),
    OFFLINE_BLACKHOLE("offline_blackhole"),
    EDGE_2G("edge_2g"),
    SLOW_3G("slow_3g"),
    FLAKY_MOBILE("flaky_mobile"),
    CUSTOM("custom");

    val isActive: Boolean
        get() = this != OFF

    val isThrottling: Boolean
        get() = isActive && this != OFFLINE_BLACKHOLE

    fun resolveThrottleConfig(
        customConfig: NetworkThrottleConfig = NetworkThrottleConfig.DEFAULT
    ): NetworkThrottleConfig? = when (this) {
        OFF, OFFLINE_BLACKHOLE -> null
        EDGE_2G -> NetworkThrottleConfig.EDGE_2G
        SLOW_3G -> NetworkThrottleConfig.SLOW_3G
        FLAKY_MOBILE -> NetworkThrottleConfig.FLAKY_MOBILE
        CUSTOM -> customConfig.sanitized()
    }

    companion object {
        fun fromKey(key: String?): NetworkSimulationMode = entries.firstOrNull { it.key == key } ?: OFF
    }
}

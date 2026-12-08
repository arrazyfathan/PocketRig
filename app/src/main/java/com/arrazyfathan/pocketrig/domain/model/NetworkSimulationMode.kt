package com.arrazyfathan.pocketrig.domain.model

enum class NetworkSimulationMode(val key: String) {
    OFF("off"),
    OFFLINE_BLACKHOLE("offline_blackhole");

    val isActive: Boolean
        get() = this != OFF

    companion object {
        fun fromKey(key: String?): NetworkSimulationMode = entries.firstOrNull { it.key == key } ?: OFF
    }
}

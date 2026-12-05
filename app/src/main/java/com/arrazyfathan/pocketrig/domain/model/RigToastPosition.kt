package com.arrazyfathan.pocketrig.domain.model

enum class RigToastPosition(val key: String) {
    TOP("top"),
    BOTTOM("bottom")
    ;

    companion object {
        fun fromKey(key: String?): RigToastPosition = entries.firstOrNull { it.key == key } ?: TOP
    }
}

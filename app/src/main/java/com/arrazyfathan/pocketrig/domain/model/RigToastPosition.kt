package com.arrazyfathan.pocketrig.domain.model

enum class RigToastPosition(
    val key: String,
    val label: String,
) {
    TOP("top", "Top"),
    BOTTOM("bottom", "Bottom"),
    ;

    companion object {
        fun fromKey(key: String?): RigToastPosition =
            entries.firstOrNull { it.key == key } ?: TOP
    }
}

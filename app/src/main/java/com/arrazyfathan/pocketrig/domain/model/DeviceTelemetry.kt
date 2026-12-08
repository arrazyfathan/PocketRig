package com.arrazyfathan.pocketrig.domain.model

data class DeviceTelemetry(
    val deviceModel: String,
    val androidRelease: String,
    val apiLevel: Int,
    val widthDp: Int,
    val heightDp: Int,
    val smallestWidthDp: Int,
    val densityDpi: Int,
    val refreshRateHz: Float?
) {
    val widthClass: WindowWidthClass get() = WindowWidthClass.fromWidthDp(widthDp)
    val densityBucket: DisplayDensityBucket get() = DisplayDensityBucket.fromDensityDpi(densityDpi)
}

enum class WindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED;

    companion object {
        fun fromWidthDp(widthDp: Int): WindowWidthClass = when {
            widthDp < 600 -> COMPACT
            widthDp < 840 -> MEDIUM
            else -> EXPANDED
        }
    }
}

enum class DisplayDensityBucket(val qualifier: String, private val nominalDpi: Int) {
    MDPI("mdpi", 160),
    HDPI("hdpi", 240),
    XHDPI("xhdpi", 320),
    XXHDPI("xxhdpi", 480),
    XXXHDPI("xxxhdpi", 640);

    companion object {
        fun fromDensityDpi(densityDpi: Int): DisplayDensityBucket =
            entries.zipWithNext().firstOrNull { (lower, upper) ->
                densityDpi < (lower.nominalDpi + upper.nominalDpi) / 2
            }?.first ?: XXXHDPI
    }
}

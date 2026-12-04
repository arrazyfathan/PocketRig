package com.arrazyfathan.pocketrig.domain.model

enum class RigColorTheme(
    val key: String,
    val label: String,
    val isLightCanvas: Boolean,
    val aliasClassName: String,
) {
    COBALT(
        key = "cobalt",
        label = "Cobalt",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherCobalt",
    ),
    MIDNIGHT_BLUE(
        key = "midnight_blue",
        label = "Midnight",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherMidnightBlue",
    ),
    SKY_BLUE(
        key = "sky_blue",
        label = "Sky",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherSkyBlue",
    ),
    OBSIDIAN(
        key = "obsidian",
        label = "Obsidian",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherObsidian",
    ),
    CERAMIC(
        key = "ceramic",
        label = "Ceramic",
        isLightCanvas = true,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherCeramic",
    ),
    EMERALD(
        key = "emerald",
        label = "Emerald",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherEmerald",
    ),
    SUNSET(
        key = "sunset",
        label = "Sunset",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherSunset",
    ),
    VIOLET(
        key = "violet",
        label = "Violet",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherViolet",
    ),
    CYBER_CYAN(
        key = "cyber_cyan",
        label = "Cyan",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherCyberCyan",
    ),
    ;

    companion object {
        fun fromKey(key: String?): RigColorTheme =
            entries.firstOrNull { it.key == key } ?: COBALT
    }
}

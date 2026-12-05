package com.arrazyfathan.pocketrig.domain.model

enum class RigColorTheme(val key: String, val isLightCanvas: Boolean, val aliasClassName: String) {
    COBALT(
        key = "cobalt",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherCobalt"
    ),
    MIDNIGHT_BLUE(
        key = "midnight_blue",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherMidnightBlue"
    ),
    SKY_BLUE(
        key = "sky_blue",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherSkyBlue"
    ),
    OBSIDIAN(
        key = "obsidian",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherObsidian"
    ),
    CERAMIC(
        key = "ceramic",
        isLightCanvas = true,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherCeramic"
    ),
    EMERALD(
        key = "emerald",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherEmerald"
    ),
    SUNSET(
        key = "sunset",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherSunset"
    ),
    VIOLET(
        key = "violet",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherViolet"
    ),
    CYBER_CYAN(
        key = "cyber_cyan",
        isLightCanvas = false,
        aliasClassName = "com.arrazyfathan.pocketrig.LauncherCyberCyan"
    )
    ;

    companion object {
        fun fromKey(key: String?): RigColorTheme = entries.firstOrNull { it.key == key } ?: COBALT
    }
}

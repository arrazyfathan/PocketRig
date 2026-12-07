package com.arrazyfathan.pocketrig.domain.model

enum class RigSurfaceEffect(val key: String) {
    LIQUID_GLASS("liquid_glass"),
    BLUR("blur"),
    MATERIAL("material");

    companion object {
        fun fromKey(key: String?, default: RigSurfaceEffect = BLUR): RigSurfaceEffect =
            entries.firstOrNull { it.key == key } ?: default
    }
}

enum class RigSurfaceTarget {
    BOTTOM_NAV,
    TOAST,
    CARDS,
    TOP_BAR
}

enum class RigSurfacePreset {
    PERFORMANCE,
    BALANCED,
    ALL_BLUR,
    MAX_GLASS
}

data class RigSurfaceEffectsConfig(
    val topBar: RigSurfaceEffect = RigSurfaceEffect.BLUR,
    val bottomNav: RigSurfaceEffect = RigSurfaceEffect.LIQUID_GLASS,
    val toast: RigSurfaceEffect = RigSurfaceEffect.BLUR,
    val cards: RigSurfaceEffect = RigSurfaceEffect.MATERIAL
) {
    /** Matching 1-tap preset, or null when the user customized a non-preset mix. */
    val activePreset: RigSurfacePreset?
        get() = RigSurfacePreset.entries.firstOrNull { forPreset(it) == this }

    /** True when any floating overlay bar or toast requires live feed capture via hazeSource. */
    val requiresFeedHazeSource: Boolean
        get() = topBar != RigSurfaceEffect.MATERIAL ||
            bottomNav != RigSurfaceEffect.MATERIAL ||
            toast != RigSurfaceEffect.MATERIAL

    fun effectFor(target: RigSurfaceTarget): RigSurfaceEffect = when (target) {
        RigSurfaceTarget.TOP_BAR -> topBar
        RigSurfaceTarget.BOTTOM_NAV -> bottomNav
        RigSurfaceTarget.TOAST -> toast
        RigSurfaceTarget.CARDS -> cards
    }

    fun withTarget(target: RigSurfaceTarget, effect: RigSurfaceEffect): RigSurfaceEffectsConfig = when (target) {
        RigSurfaceTarget.TOP_BAR -> copy(topBar = effect)
        RigSurfaceTarget.BOTTOM_NAV -> copy(bottomNav = effect)
        RigSurfaceTarget.TOAST -> copy(toast = effect)
        RigSurfaceTarget.CARDS -> copy(cards = effect)
    }

    companion object {
        /** Balanced fresh-install default: Liquid Glass nav, Blur top bar & toasts, Material cards. */
        val DEFAULT: RigSurfaceEffectsConfig = forPreset(RigSurfacePreset.BALANCED)

        fun forPreset(preset: RigSurfacePreset): RigSurfaceEffectsConfig = when (preset) {
            RigSurfacePreset.PERFORMANCE -> RigSurfaceEffectsConfig(
                topBar = RigSurfaceEffect.MATERIAL,
                bottomNav = RigSurfaceEffect.MATERIAL,
                toast = RigSurfaceEffect.MATERIAL,
                cards = RigSurfaceEffect.MATERIAL
            )

            RigSurfacePreset.BALANCED -> RigSurfaceEffectsConfig(
                topBar = RigSurfaceEffect.BLUR,
                bottomNav = RigSurfaceEffect.LIQUID_GLASS,
                toast = RigSurfaceEffect.BLUR,
                cards = RigSurfaceEffect.MATERIAL
            )

            RigSurfacePreset.ALL_BLUR -> RigSurfaceEffectsConfig(
                topBar = RigSurfaceEffect.BLUR,
                bottomNav = RigSurfaceEffect.BLUR,
                toast = RigSurfaceEffect.BLUR,
                cards = RigSurfaceEffect.BLUR
            )

            RigSurfacePreset.MAX_GLASS -> RigSurfaceEffectsConfig(
                topBar = RigSurfaceEffect.LIQUID_GLASS,
                bottomNav = RigSurfaceEffect.LIQUID_GLASS,
                toast = RigSurfaceEffect.LIQUID_GLASS,
                cards = RigSurfaceEffect.LIQUID_GLASS
            )
        }
    }
}

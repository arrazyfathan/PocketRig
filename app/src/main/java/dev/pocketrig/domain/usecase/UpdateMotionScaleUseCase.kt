package dev.pocketrig.domain.usecase

import dev.pocketrig.domain.repository.PocketRigRepository

class UpdateMotionScaleUseCase(
    private val repository: PocketRigRepository,
) {
    fun setTargetScale(scale: Float) = repository.setTargetScale(scale)
    fun cycleNextScale(): Float = repository.cycleNextScale()
    fun setAutoLockEnabled(enabled: Boolean) = repository.setAutoLockEnabled(enabled)
    fun setPerChannelEnabled(enabled: Boolean) = repository.setPerChannelScaleEnabled(enabled)
    fun setChannelScales(window: Float, transition: Float, animator: Float) =
        repository.setChannelTargetScales(window, transition, animator)
    fun enforce(): Boolean = repository.enforceAnimationScale()
}

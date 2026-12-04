package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository

class UpdateQaInspectorUseCase(
    private val repository: PocketRigRepository,
) {
    fun setShowTaps(enabled: Boolean): Boolean = repository.setShowTaps(enabled)
    fun setPointerLocation(enabled: Boolean): Boolean = repository.setPointerLocation(enabled)
    fun setForceRtl(enabled: Boolean): Boolean = repository.setForceRtl(enabled)
    fun setFontScale(scale: Float): Boolean = repository.setFontScale(scale)
}

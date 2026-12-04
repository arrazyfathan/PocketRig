package dev.pocketrig.domain.usecase

import dev.pocketrig.domain.model.RigProfile
import dev.pocketrig.domain.repository.PocketRigRepository

class SwitchRigProfileUseCase(
    private val repository: PocketRigRepository,
) {
    operator fun invoke(profile: RigProfile): Boolean =
        repository.applyProfile(profile)

    fun togglePocketAndDesk(): RigProfile {
        val current = repository.getCurrentState()
        val next = if (current.isDevOptionsEnabled) {
            RigProfile.POCKET_SAFE
        } else {
            RigProfile.DESK_RIG
        }
        repository.applyProfile(next)
        return next
    }
}

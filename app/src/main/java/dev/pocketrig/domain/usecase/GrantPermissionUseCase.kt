package dev.pocketrig.domain.usecase

import dev.pocketrig.domain.repository.PocketRigRepository

class GrantPermissionUseCase(
    private val repository: PocketRigRepository,
) {
    suspend operator fun invoke(): Pair<Boolean, String> =
        repository.attemptSelfGrant()
}

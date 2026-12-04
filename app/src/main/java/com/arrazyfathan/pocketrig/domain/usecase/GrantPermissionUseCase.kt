package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository

class GrantPermissionUseCase(
    private val repository: PocketRigRepository,
) {
    suspend operator fun invoke(): Pair<Boolean, String> =
        repository.attemptSelfGrant()
}

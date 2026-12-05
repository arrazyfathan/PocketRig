package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.model.PermissionGrantResult
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository

class GrantPermissionUseCase(private val repository: PocketRigRepository) {
    suspend operator fun invoke(): PermissionGrantResult = repository.attemptSelfGrant()
}

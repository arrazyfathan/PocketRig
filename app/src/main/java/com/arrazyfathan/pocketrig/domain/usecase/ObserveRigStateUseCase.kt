package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import kotlinx.coroutines.flow.Flow

class ObserveRigStateUseCase(
    private val repository: PocketRigRepository,
) {
    operator fun invoke(): Flow<RigState> = repository.stateFlow

    fun current(): RigState = repository.getCurrentState()

    fun refresh() = repository.refresh()
}

package dev.pocketrig.domain.usecase

import dev.pocketrig.domain.model.RigState
import dev.pocketrig.domain.repository.PocketRigRepository
import kotlinx.coroutines.flow.Flow

class ObserveRigStateUseCase(
    private val repository: PocketRigRepository,
) {
    operator fun invoke(): Flow<RigState> = repository.stateFlow

    fun current(): RigState = repository.getCurrentState()

    fun refresh() = repository.refresh()
}

package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.model.TargetAppInfo
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import kotlinx.coroutines.flow.Flow

class UpdateNetworkQaUseCase(private val repository: PocketRigRepository) {
    val revokedEvents: Flow<Unit>
        get() = repository.networkRevokedEvents

    fun setTargetPackages(packages: Set<String>) = repository.setTargetNetworkPackages(packages)

    fun needsVpnConsent(): Boolean = repository.needsVpnConsent()

    fun startOfflineSimulation(): Boolean = repository.startOfflineNetworkSimulation()

    fun stopOfflineSimulation() = repository.stopOfflineNetworkSimulation()

    suspend fun loadInstalledTargetApps(): List<TargetAppInfo> = repository.getInstalledTargetApps()
}

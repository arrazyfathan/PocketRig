package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.domain.model.TargetAppInfo
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import kotlinx.coroutines.flow.Flow

class UpdateNetworkQaUseCase(private val repository: PocketRigRepository) {
    val revokedEvents: Flow<Unit>
        get() = repository.networkRevokedEvents

    fun setTargetPackages(packages: Set<String>) = repository.setTargetNetworkPackages(packages)

    fun setSelectedProfile(mode: NetworkSimulationMode) = repository.setSelectedNetworkProfile(mode)

    fun setCustomThrottleConfig(config: NetworkThrottleConfig) = repository.setCustomNetworkThrottle(config)

    fun needsVpnConsent(): Boolean = repository.needsVpnConsent()

    fun startSimulation(mode: NetworkSimulationMode): Boolean = repository.startNetworkSimulation(mode)

    fun startOfflineSimulation(): Boolean = repository.startOfflineNetworkSimulation()

    fun stopSimulation() = repository.stopOfflineNetworkSimulation()

    fun stopOfflineSimulation() = repository.stopOfflineNetworkSimulation()

    suspend fun loadInstalledTargetApps(): List<TargetAppInfo> = repository.getInstalledTargetApps()
}

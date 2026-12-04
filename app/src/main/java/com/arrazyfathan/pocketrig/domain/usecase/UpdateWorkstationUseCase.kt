package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository

class UpdateWorkstationUseCase(
    private val repository: PocketRigRepository,
) {
    fun setDeveloperOptions(enabled: Boolean): Boolean = repository.setDevMode(enabled)
    fun setUsbDebugging(enabled: Boolean): Boolean = repository.setUsbDebugging(enabled)
    fun setWirelessDebugging(enabled: Boolean): Boolean = repository.setWirelessDebugging(enabled)
    fun setStayAwake(enabled: Boolean): Boolean = repository.setStayAwakeOnCharge(enabled)
    fun setAutoStayAwake(enabled: Boolean) = repository.setAutoStayAwake(enabled)
    fun setRevertOnUsbUnplug(enabled: Boolean) = repository.setRevertOnUsbUnplug(enabled)
    fun setRestoreAdb(enabled: Boolean) = repository.setRestoreAdb(enabled)
    fun setAutoRevertMinutes(minutes: Int) = repository.setAutoRevertMinutes(minutes)
}

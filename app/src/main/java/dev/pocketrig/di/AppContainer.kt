package dev.pocketrig.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import dev.pocketrig.data.local.RigPreferencesDataSource
import dev.pocketrig.data.repository.PocketRigRepositoryImpl
import dev.pocketrig.data.system.PermissionGranterDataSource
import dev.pocketrig.data.system.SystemSettingsDataSource
import dev.pocketrig.domain.repository.PocketRigRepository
import dev.pocketrig.domain.usecase.GrantPermissionUseCase
import dev.pocketrig.domain.usecase.ObserveRigStateUseCase
import dev.pocketrig.domain.usecase.SwitchRigProfileUseCase
import dev.pocketrig.domain.usecase.UpdateMotionScaleUseCase
import dev.pocketrig.domain.usecase.UpdateQaInspectorUseCase
import dev.pocketrig.domain.usecase.UpdateWorkstationUseCase
import dev.pocketrig.presentation.mvi.PocketRigViewModel
import kotlin.reflect.KClass

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val preferencesDataSource = RigPreferencesDataSource(appContext)
    val systemSettingsDataSource = SystemSettingsDataSource(appContext)
    val permissionGranterDataSource = PermissionGranterDataSource(
        context = appContext,
        systemSettings = systemSettingsDataSource,
    )

    val repository: PocketRigRepository = PocketRigRepositoryImpl(
        context = appContext,
        prefs = preferencesDataSource,
        systemSettings = systemSettingsDataSource,
        permissionGranter = permissionGranterDataSource,
    )

    val observeRigStateUseCase = ObserveRigStateUseCase(repository)
    val switchRigProfileUseCase = SwitchRigProfileUseCase(repository)
    val updateWorkstationUseCase = UpdateWorkstationUseCase(repository)
    val updateQaInspectorUseCase = UpdateQaInspectorUseCase(repository)
    val updateMotionScaleUseCase = UpdateMotionScaleUseCase(repository)
    val grantPermissionUseCase = GrantPermissionUseCase(repository)

    val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            createPocketRigViewModel() as T

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
            createPocketRigViewModel() as T

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T =
            createPocketRigViewModel() as T
    }

    private fun createPocketRigViewModel(): PocketRigViewModel =
        PocketRigViewModel(
            repository = repository,
            systemSettings = systemSettingsDataSource,
            observeRigState = observeRigStateUseCase,
            switchRigProfile = switchRigProfileUseCase,
            updateWorkstation = updateWorkstationUseCase,
            updateQaInspector = updateQaInspectorUseCase,
            updateMotionScale = updateMotionScaleUseCase,
            grantPermission = grantPermissionUseCase,
        )

    companion object {
        @Volatile
        private var instance: AppContainer? = null

        fun get(context: Context): AppContainer =
            instance ?: synchronized(this) {
                instance ?: AppContainer(context).also { instance = it }
            }
    }
}

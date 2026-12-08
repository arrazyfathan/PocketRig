package com.arrazyfathan.pocketrig.di

import android.content.Context
import com.arrazyfathan.pocketrig.data.local.RigPreferencesDataSource
import com.arrazyfathan.pocketrig.data.remote.GitHubReleaseDataSource
import com.arrazyfathan.pocketrig.data.repository.AppUpdateRepositoryImpl
import com.arrazyfathan.pocketrig.data.repository.PocketRigRepositoryImpl
import com.arrazyfathan.pocketrig.data.system.InstalledAppsDataSource
import com.arrazyfathan.pocketrig.data.system.PermissionGranterDataSource
import com.arrazyfathan.pocketrig.data.system.SystemSettingsDataSource
import com.arrazyfathan.pocketrig.domain.repository.AppUpdateRepository
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.domain.usecase.CheckAppUpdateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.DownloadAppUpdateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.GrantPermissionUseCase
import com.arrazyfathan.pocketrig.domain.usecase.ObserveRigStateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.SwitchRigProfileUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateMotionScaleUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateNetworkQaUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateQaInspectorUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateWorkstationUseCase
import com.arrazyfathan.pocketrig.presentation.mvi.AppUpdateController
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigViewModel
import com.arrazyfathan.pocketrig.presentation.mvi.QaInspectorIntentHandler
import org.koin.android.ext.koin.androidContext
import org.koin.core.Koin
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val dataModule = module {
    single { RigPreferencesDataSource(androidContext()) }
    single { SystemSettingsDataSource(androidContext()) }
    single {
        PermissionGranterDataSource(
            context = androidContext(),
            systemSettings = get()
        )
    }
    single { InstalledAppsDataSource(androidContext()) }
    single { GitHubReleaseDataSource(androidContext()) }
    single<AppUpdateRepository> {
        AppUpdateRepositoryImpl(
            releaseDataSource = get(),
            prefs = get()
        )
    }
    single<PocketRigRepository> {
        PocketRigRepositoryImpl(
            context = androidContext(),
            prefs = get(),
            systemSettings = get(),
            permissionGranter = get(),
            installedApps = get()
        )
    }
}

val domainModule = module {
    factoryOf(::ObserveRigStateUseCase)
    factoryOf(::SwitchRigProfileUseCase)
    factoryOf(::UpdateWorkstationUseCase)
    factoryOf(::UpdateQaInspectorUseCase)
    factoryOf(::UpdateNetworkQaUseCase)
    factoryOf(::UpdateMotionScaleUseCase)
    factoryOf(::GrantPermissionUseCase)
    factoryOf(::CheckAppUpdateUseCase)
    factoryOf(::DownloadAppUpdateUseCase)
}

val presentationModule = module {
    factoryOf(::AppUpdateController)
    factoryOf(::QaInspectorIntentHandler)
    viewModelOf(::PocketRigViewModel)
}

val pocketRigAppModule = module {
    includes(dataModule, domainModule, presentationModule)
}

/**
 * Ensures Koin is initialized cleanly from Application, Direct-Boot receivers,
 * TileServices, JobServices, and Jetpack Glance widget callbacks.
 */
object PocketRigKoin {
    @Synchronized
    fun ensureStarted(context: Context): Koin {
        GlobalContext.getOrNull()?.let { return it }
        return startKoin {
            androidContext(context.applicationContext)
            modules(pocketRigAppModule)
        }.koin
    }

    inline fun <reified T : Any> get(context: Context): T = ensureStarted(context).get()
}

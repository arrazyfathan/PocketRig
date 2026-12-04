package dev.pocketrig

import android.app.Application
import dev.pocketrig.di.AppContainer

class PocketRigApp : Application() {
    val container: AppContainer by lazy { AppContainer.get(this) }

    override fun onCreate() {
        super.onCreate()
        AppContainer.get(this)
    }
}

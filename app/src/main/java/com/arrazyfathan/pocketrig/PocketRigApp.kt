package com.arrazyfathan.pocketrig

import android.app.Application
import com.arrazyfathan.pocketrig.di.PocketRigKoin

class PocketRigApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PocketRigKoin.ensureStarted(this)
    }
}

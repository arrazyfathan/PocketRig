package com.arrazyfathan.pocketrig

import android.app.Application
import android.content.Context
import com.arrazyfathan.pocketrig.di.pocketRigAppModule
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class KoinModulesVerificationTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `verify Koin dependency graph resolves all definitions`() {
        pocketRigAppModule.verify(
            extraTypes = listOf(
                Context::class,
                Application::class
            )
        )
    }
}

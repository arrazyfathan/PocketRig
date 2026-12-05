package com.arrazyfathan.pocketrig

import android.animation.ObjectAnimator
import android.app.StatusBarManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arrazyfathan.pocketrig.di.AppContainer
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigIntent
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigViewModel
import com.arrazyfathan.pocketrig.presentation.mvi.QuickTileType
import com.arrazyfathan.pocketrig.presentation.mvi.WidgetPinType
import com.arrazyfathan.pocketrig.presentation.screen.PocketRigRoute
import com.arrazyfathan.pocketrig.presentation.theme.PocketRigTheme
import com.arrazyfathan.pocketrig.presentation.theme.paletteForTheme
import com.arrazyfathan.pocketrig.presentation.theme.splashThemeRes
import com.arrazyfathan.pocketrig.service.DevModeTileService
import com.arrazyfathan.pocketrig.service.ProfileCycleTileService
import com.arrazyfathan.pocketrig.service.ScaleGuardJobService
import com.arrazyfathan.pocketrig.service.SurfaceSyncNotifier
import com.arrazyfathan.pocketrig.service.UsbDisconnectReceiver
import com.arrazyfathan.pocketrig.widget.PocketRigCircleWidgetReceiver
import com.arrazyfathan.pocketrig.widget.PocketRigWidgetReceiver

class MainActivity : ComponentActivity() {
    private val viewModel: PocketRigViewModel by viewModels {
        AppContainer.get(this).viewModelFactory
    }
    private val usbDisconnectReceiver = UsbDisconnectReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        val initialTheme =
            AppContainer
                .get(this)
                .repository
                .getCurrentState()
                .colorTheme
        setTheme(initialTheme.splashThemeRes())
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        applyNativeSplashTheme(initialTheme)

        val initialPalette = paletteForTheme(initialTheme)
        window.setBackgroundDrawable(ColorDrawable(initialPalette.canvasMid.toArgb()))

        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            splashViewProvider.view.setBackgroundColor(initialPalette.canvasMid.toArgb())
            val fadeOut =
                ObjectAnimator.ofFloat(splashViewProvider.view, View.ALPHA, 1f, 0f).apply {
                    duration = 240L
                    interpolator = DecelerateInterpolator()
                    doOnEnd { splashViewProvider.remove() }
                }
            fadeOut.start()
        }

        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        handleShortcutIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.rig.colorTheme) {
                applyNativeSplashTheme(uiState.rig.colorTheme)
                val palette = paletteForTheme(uiState.rig.colorTheme)
                window.setBackgroundDrawable(ColorDrawable(palette.canvasMid.toArgb()))
            }

            PocketRigTheme(
                colorTheme = uiState.rig.colorTheme,
                darkTheme = uiState.rig.isDarkTheme,
                dynamicColor = uiState.rig.isDynamicColor,
            ) {
                PocketRigRoute(
                    viewModel = viewModel,
                    onRequestQuickTile = ::handleRequestQuickTile,
                    onRequestPinWidget = ::handlePinHomeWidget,
                    onOpenWriteSettings = ::openWriteSettingsScreen,
                    onOpenDeveloperOptions = ::openDeveloperOptionsScreen,
                    onNavigateToHome = ::navigateToHomeScreen,
                )
            }
        }
    }

    private fun applyNativeSplashTheme(theme: RigColorTheme) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                splashScreen.setSplashScreenTheme(theme.splashThemeRes())
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onIntent(PocketRigIntent.Refresh)
        ContextCompat.registerReceiver(
            this,
            usbDisconnectReceiver,
            IntentFilter(Intent.ACTION_POWER_DISCONNECTED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onPause() {
        runCatching { unregisterReceiver(usbDisconnectReceiver) }
        super.onPause()
    }

    private fun handleShortcutIntent(intent: Intent?) {
        val action = intent?.action ?: return
        val repo = AppContainer.get(this).repository
        if (!repo.getCurrentState().hasPermission) return

        val targetProfile =
            when (action) {
                ACTION_SWITCH_POCKET_MODE -> RigProfile.POCKET_SAFE
                ACTION_SWITCH_DESK_MODE -> RigProfile.DESK_RIG
                ACTION_SWITCH_QA_MODE -> RigProfile.QA_INSPECTOR
                else -> null
            } ?: return

        repo.applyProfile(targetProfile)
        ScaleGuardJobService.schedule(this)
        viewModel.onIntent(PocketRigIntent.Refresh)
        Toast
            .makeText(
                this,
                "Pocket Rig switched to ${targetProfile.title}",
                Toast.LENGTH_SHORT,
            ).show()
    }

    private fun navigateToHomeScreen() {
        Toast
            .makeText(
                this,
                "Pocket Safe is on — ready for banking & payment apps",
                Toast.LENGTH_SHORT,
            ).show()
        val homeIntent =
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        startActivity(homeIntent)
    }

    private fun handlePinHomeWidget(type: WidgetPinType) {
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val receiverClass =
            when (type) {
                WidgetPinType.SWITCHER -> PocketRigWidgetReceiver::class.java
                WidgetPinType.CIRCLE -> PocketRigCircleWidgetReceiver::class.java
            }
        val provider = ComponentName(this, receiverClass)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(provider, null, null)
        } else {
            Toast
                .makeText(
                    this,
                    "Long-press your home screen and open Widgets to add Pocket Rig",
                    Toast.LENGTH_LONG,
                ).show()
        }
    }

    private fun openWriteSettingsScreen() {
        runCatching {
            val intent =
                Intent(
                    Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:$packageName"),
                )
            startActivity(intent)
        }
    }

    private fun openDeveloperOptionsScreen() {
        runCatching {
            startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
        }.onFailure {
            runCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }
    }

    private fun handleRequestQuickTile(type: QuickTileType) {
        when (type) {
            QuickTileType.MODE_SWITCH -> {
                requestQuickSettingsTile(
                    serviceClass = DevModeTileService::class.java,
                    label = "Pocket Rig",
                )
            }

            QuickTileType.PROFILE_CYCLE -> {
                requestQuickSettingsTile(
                    serviceClass = ProfileCycleTileService::class.java,
                    label = "Rig Mode",
                )
            }
        }
    }

    private fun requestQuickSettingsTile(
        serviceClass: Class<*>,
        label: String,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = getSystemService(StatusBarManager::class.java) ?: return
            statusBarManager.requestAddTileService(
                ComponentName(this, serviceClass),
                label,
                Icon.createWithResource(this, R.drawable.ic_tile),
                ContextCompat.getMainExecutor(this),
            ) { resultCode ->
                if (resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                    resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
                ) {
                    SurfaceSyncNotifier.notifyAll(this)
                    val msg =
                        if (resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                            "$label is already in your Quick Settings panel"
                        } else {
                            "$label added to your Quick Settings panel"
                        }
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast
                .makeText(
                    this,
                    "Swipe down twice and tap Edit in Quick Settings to add $label",
                    Toast.LENGTH_LONG,
                ).show()
        }
    }

    companion object {
        const val ACTION_SWITCH_POCKET_MODE = "com.arrazyfathan.pocketrig.action.SWITCH_POCKET_MODE"
        const val ACTION_SWITCH_DESK_MODE = "com.arrazyfathan.pocketrig.action.SWITCH_DESK_MODE"
        const val ACTION_SWITCH_QA_MODE = "com.arrazyfathan.pocketrig.action.SWITCH_QA_MODE"
    }
}

package com.arrazyfathan.pocketrig

import android.Manifest
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.StatusBarManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.Animatable
import android.graphics.drawable.Icon
import android.hardware.display.DisplayManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.TileService
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigIntent
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigViewModel
import com.arrazyfathan.pocketrig.presentation.mvi.QuickTileType
import com.arrazyfathan.pocketrig.presentation.mvi.WidgetPinType
import com.arrazyfathan.pocketrig.presentation.screen.PocketRigRoute
import com.arrazyfathan.pocketrig.presentation.theme.PocketRigTheme
import com.arrazyfathan.pocketrig.presentation.theme.paletteForTheme
import com.arrazyfathan.pocketrig.presentation.theme.splashThemeRes
import com.arrazyfathan.pocketrig.presentation.util.readDeviceTelemetry
import com.arrazyfathan.pocketrig.presentation.util.titleRes
import com.arrazyfathan.pocketrig.service.DevModeTileService
import com.arrazyfathan.pocketrig.service.NetworkSimulationTileService
import com.arrazyfathan.pocketrig.service.ProfileCycleTileService
import com.arrazyfathan.pocketrig.service.ScaleGuardJobService
import com.arrazyfathan.pocketrig.service.SurfaceSyncNotifier
import com.arrazyfathan.pocketrig.service.UsbDisconnectReceiver
import com.arrazyfathan.pocketrig.widget.PocketRigCircleWidgetReceiver
import com.arrazyfathan.pocketrig.widget.PocketRigNetworkWidgetReceiver
import com.arrazyfathan.pocketrig.widget.PocketRigWidgetReceiver
import java.io.File
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

internal sealed interface MainActivityIntentAction {
    data object None : MainActivityIntentAction
    data class OpenTab(val tab: RigSectionTab) : MainActivityIntentAction
    data class OpenNetworkTargetPicker(
        val preselectedMode: NetworkSimulationMode? = null,
        val autoStart: Boolean = true
    ) : MainActivityIntentAction
    data class StartNetworkSimulationFromTile(val preselectedMode: NetworkSimulationMode? = null) :
        MainActivityIntentAction
    data class SwitchProfile(val profile: RigProfile) : MainActivityIntentAction
}

internal fun resolveMainActivityIntentAction(
    action: String?,
    qsTileComponentClassName: String?,
    hasSecurePermission: Boolean,
    requestedNetworkModeKey: String? = null,
    autoStartAfterPick: Boolean = true
): MainActivityIntentAction {
    val parsedMode = requestedNetworkModeKey
        ?.let { NetworkSimulationMode.fromKey(it) }
        ?.takeIf { it.isActive }
    return when (action) {
        MainActivity.ACTION_OPEN_INSPECTOR -> MainActivityIntentAction.OpenTab(RigSectionTab.INSPECTOR)

        MainActivity.ACTION_OPEN_NETWORK_TARGET_PICKER -> MainActivityIntentAction.OpenNetworkTargetPicker(
            preselectedMode = parsedMode,
            autoStart = autoStartAfterPick
        )

        MainActivity.ACTION_START_NETWORK_SIMULATION_FROM_TILE ->
            MainActivityIntentAction.StartNetworkSimulationFromTile(preselectedMode = parsedMode)

        TileService.ACTION_QS_TILE_PREFERENCES -> {
            if (qsTileComponentClassName == NetworkSimulationTileService::class.java.name) {
                MainActivityIntentAction.OpenTab(RigSectionTab.INSPECTOR)
            } else {
                MainActivityIntentAction.None
            }
        }

        MainActivity.ACTION_SWITCH_POCKET_MODE -> {
            if (hasSecurePermission) {
                MainActivityIntentAction.SwitchProfile(
                    RigProfile.POCKET_SAFE
                )
            } else {
                MainActivityIntentAction.None
            }
        }

        MainActivity.ACTION_SWITCH_DESK_MODE -> {
            if (hasSecurePermission) {
                MainActivityIntentAction.SwitchProfile(
                    RigProfile.DESK_RIG
                )
            } else {
                MainActivityIntentAction.None
            }
        }

        MainActivity.ACTION_SWITCH_QA_MODE -> {
            if (hasSecurePermission) {
                MainActivityIntentAction.SwitchProfile(
                    RigProfile.QA_INSPECTOR
                )
            } else {
                MainActivityIntentAction.None
            }
        }

        else -> MainActivityIntentAction.None
    }
}

class MainActivity : ComponentActivity() {
    private val viewModel: PocketRigViewModel by viewModel()
    private val repository: PocketRigRepository by inject()
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit

        override fun onDisplayChanged(displayId: Int) {
            if (window.decorView.display?.displayId == displayId) {
                refreshDeviceTelemetry()
            }
        }
    }
    private val usbDisconnectReceiver = UsbDisconnectReceiver()
    private var pendingInstallApkPath: String? = null
    private var pendingOfflineStartAfterNotifPrompt = false
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val shouldContinue = pendingOfflineStartAfterNotifPrompt
        pendingOfflineStartAfterNotifPrompt = false
        viewModel.onIntent(
            PocketRigIntent.OnNotificationPermissionResult(
                granted = granted,
                continueOfflineStart = shouldContinue
            )
        )
    }
    private val vpnConsentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val granted = result.resultCode == RESULT_OK
        viewModel.onIntent(PocketRigIntent.OnVpnConsentResult(granted = granted))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val initialTheme = repository.getCurrentState().colorTheme
        setTheme(initialTheme.splashThemeRes())
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        applyNativeSplashTheme(initialTheme)

        val initialPalette = paletteForTheme(initialTheme)
        window.setBackgroundDrawable(initialPalette.canvasMid.toArgb().toDrawable())

        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            splashViewProvider.view.setBackgroundColor(initialPalette.canvasMid.toArgb())
            val animDurationMs = 980L
            val iconView = runCatching { splashViewProvider.iconView }.getOrNull()
            val remainingMs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val startMs = splashViewProvider.iconAnimationStartMillis
                val reportedDuration = splashViewProvider.iconAnimationDurationMillis
                    .takeIf { it > 0L } ?: animDurationMs
                if (startMs > 0L) {
                    val elapsed = System.currentTimeMillis() - startMs
                    (reportedDuration - elapsed).coerceIn(0L, animDurationMs)
                } else {
                    val drawable = (iconView as? ImageView)?.drawable ?: iconView?.background
                    (drawable as? Animatable)?.start()
                    animDurationMs
                }
            } else {
                val drawable = (iconView as? ImageView)?.drawable ?: iconView?.background
                (drawable as? Animatable)?.start()
                animDurationMs
            }

            val fadeOut = ObjectAnimator.ofFloat(splashViewProvider.view, View.ALPHA, 1f, 0f)
            val iconScaleX = iconView?.let { ObjectAnimator.ofFloat(it, View.SCALE_X, 1f, 1.08f) }
            val iconScaleY = iconView?.let { ObjectAnimator.ofFloat(it, View.SCALE_Y, 1f, 1.08f) }

            AnimatorSet().apply {
                playTogether(listOfNotNull(fadeOut, iconScaleX, iconScaleY))
                startDelay = remainingMs
                duration = 260L
                interpolator = DecelerateInterpolator()
                doOnEnd { splashViewProvider.remove() }
                start()
            }
        }

        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        if (savedInstanceState == null) {
            handleShortcutIntent(intent)
        }
        refreshDeviceTelemetry()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.rig.colorTheme) {
                applyNativeSplashTheme(uiState.rig.colorTheme)
                val palette = paletteForTheme(uiState.rig.colorTheme)
                window.setBackgroundDrawable(palette.canvasMid.toArgb().toDrawable())
            }

            PocketRigTheme(
                colorTheme = uiState.rig.colorTheme,
                darkTheme = uiState.rig.isDarkTheme,
                dynamicColor = uiState.rig.isDynamicColor,
                surfaceEffects = uiState.rig.surfaceEffects
            ) {
                PocketRigRoute(
                    viewModel = viewModel,
                    onRequestQuickTile = ::handleRequestQuickTile,
                    onRequestPinWidget = ::handlePinHomeWidget,
                    onOpenWriteSettings = ::openWriteSettingsScreen,
                    onOpenDeveloperOptions = ::openDeveloperOptionsScreen,
                    onRequestVpnConsent = ::handleRequestVpnConsent,
                    onRequestNotificationPermission = ::handleRequestNotificationPermission,
                    onOpenNotificationSettings = ::openNotificationSettingsScreen,
                    onNavigateToHome = ::navigateToHomeScreen,
                    onInstallApk = ::handleInstallApk
                )
            }
        }
    }

    private fun applyNativeSplashTheme(theme: RigColorTheme) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                splashScreen.setSplashScreenTheme(theme.splashThemeRes())
            } catch (_: Exception) {
                // Ignore OEM splash theme hook failures
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        getSystemService(DisplayManager::class.java)?.registerDisplayListener(
            displayListener,
            Handler(Looper.getMainLooper())
        )
    }

    override fun onStop() {
        getSystemService(DisplayManager::class.java)?.unregisterDisplayListener(displayListener)
        super.onStop()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshDeviceTelemetry()
        viewModel.onIntent(PocketRigIntent.Refresh)
    }

    override fun onResume() {
        super.onResume()
        refreshDeviceTelemetry()
        viewModel.onIntent(PocketRigIntent.Refresh)
        ContextCompat.registerReceiver(
            this,
            usbDisconnectReceiver,
            IntentFilter(Intent.ACTION_POWER_DISCONNECTED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        pendingInstallApkPath?.let { pendingPath ->
            if (packageManager.canRequestPackageInstalls()) {
                pendingInstallApkPath = null
                launchApkInstaller(pendingPath)
            }
        }
    }

    override fun onPause() {
        try {
            unregisterReceiver(usbDisconnectReceiver)
        } catch (_: IllegalArgumentException) {
            // Receiver already unregistered
        }
        super.onPause()
    }

    private fun refreshDeviceTelemetry() {
        viewModel.onIntent(PocketRigIntent.UpdateDeviceTelemetry(readDeviceTelemetry()))
    }

    private fun handleShortcutIntent(intent: Intent?) {
        val componentName = intent?.let {
            IntentCompat.getParcelableExtra(it, Intent.EXTRA_COMPONENT_NAME, ComponentName::class.java)
        }
        val resolvedAction = resolveMainActivityIntentAction(
            action = intent?.action,
            qsTileComponentClassName = componentName?.className,
            hasSecurePermission = repository.getCurrentState().hasPermission,
            requestedNetworkModeKey = intent?.getStringExtra(EXTRA_NETWORK_MODE),
            autoStartAfterPick = intent?.getBooleanExtra(EXTRA_AUTO_START_AFTER_PICK, true) ?: true
        )
        when (resolvedAction) {
            MainActivityIntentAction.None -> Unit

            is MainActivityIntentAction.OpenTab -> {
                viewModel.onIntent(PocketRigIntent.SelectTab(resolvedAction.tab))
            }

            is MainActivityIntentAction.OpenNetworkTargetPicker -> {
                viewModel.onIntent(
                    PocketRigIntent.OpenNetworkTargetPickerFromTile(
                        preselectedMode = resolvedAction.preselectedMode,
                        autoStart = resolvedAction.autoStart
                    )
                )
            }

            is MainActivityIntentAction.StartNetworkSimulationFromTile -> {
                viewModel.onIntent(
                    PocketRigIntent.StartNetworkSimulationFromTile(
                        preselectedMode = resolvedAction.preselectedMode
                    )
                )
            }

            is MainActivityIntentAction.SwitchProfile -> {
                repository.applyProfile(resolvedAction.profile)
                ScaleGuardJobService.schedule(this)
                viewModel.onIntent(PocketRigIntent.Refresh)
                Toast
                    .makeText(
                        this,
                        getString(
                            R.string.sys_toast_switched_profile,
                            getString(resolvedAction.profile.titleRes())
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
            }
        }
    }

    private fun navigateToHomeScreen() {
        Toast
            .makeText(
                this,
                getString(R.string.sys_toast_pocket_safe_home),
                Toast.LENGTH_SHORT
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
                WidgetPinType.NETWORK_SIMULATION -> PocketRigNetworkWidgetReceiver::class.java
            }
        val provider = ComponentName(this, receiverClass)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(provider, null, null)
        } else {
            Toast
                .makeText(
                    this,
                    getString(R.string.sys_toast_pin_widget_manual),
                    Toast.LENGTH_LONG
                ).show()
        }
    }

    private fun openWriteSettingsScreen() {
        try {
            val intent =
                Intent(
                    Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    "package:$packageName".toUri()
                )
            startActivity(intent)
        } catch (_: Exception) {
            // Ignore when no Settings activity handles the intent
        }
    }

    private fun openDeveloperOptionsScreen() {
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
                // Ignore when Settings cannot be opened
            }
        }
    }

    private fun handleRequestVpnConsent() {
        val prepareIntent = VpnService.prepare(this)
        if (prepareIntent != null) {
            vpnConsentLauncher.launch(prepareIntent)
        } else {
            viewModel.onIntent(PocketRigIntent.OnVpnConsentResult(granted = true))
        }
    }

    private fun handleRequestNotificationPermission(continueOfflineStart: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                pendingOfflineStartAfterNotifPrompt = continueOfflineStart
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        viewModel.onIntent(
            PocketRigIntent.OnNotificationPermissionResult(
                granted = true,
                continueOfflineStart = continueOfflineStart
            )
        )
    }

    private fun openNotificationSettingsScreen() {
        try {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            }
            startActivity(intent)
        } catch (_: Exception) {
            // Ignore when notification settings cannot be opened
        }
    }

    private fun handleInstallApk(apkFilePath: String) {
        if (!packageManager.canRequestPackageInstalls()) {
            pendingInstallApkPath = apkFilePath
            Toast.makeText(
                this,
                getString(R.string.sys_toast_allow_install_unknown_apps),
                Toast.LENGTH_LONG
            ).show()
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    "package:$packageName".toUri()
                )
                startActivity(intent)
            } catch (_: Exception) {
                // Ignore when unknown sources settings screen cannot be opened
            }
            return
        }
        launchApkInstaller(apkFilePath)
    }

    private fun launchApkInstaller(apkFilePath: String) {
        val apkFile = File(apkFilePath)
        if (!apkFile.isFile) {
            Toast.makeText(this, getString(R.string.sys_toast_install_failed), Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val contentUri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, APK_MIME_TYPE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(installIntent)
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.sys_toast_install_failed), Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleRequestQuickTile(type: QuickTileType) {
        when (type) {
            QuickTileType.MODE_SWITCH -> {
                requestQuickSettingsTile(
                    serviceClass = DevModeTileService::class.java,
                    label = getString(R.string.qs_tile_toggle_label),
                    iconRes = R.drawable.ic_tile
                )
            }

            QuickTileType.PROFILE_CYCLE -> {
                requestQuickSettingsTile(
                    serviceClass = ProfileCycleTileService::class.java,
                    label = getString(R.string.qs_tile_cycle_label),
                    iconRes = R.drawable.ic_tile
                )
            }

            QuickTileType.NETWORK_SIMULATION -> {
                requestQuickSettingsTile(
                    serviceClass = NetworkSimulationTileService::class.java,
                    label = getString(R.string.qs_tile_network_label),
                    iconRes = R.drawable.ic_tile_network
                )
            }
        }
    }

    private fun requestQuickSettingsTile(serviceClass: Class<*>, label: String, @DrawableRes iconRes: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = getSystemService(StatusBarManager::class.java) ?: return
            statusBarManager.requestAddTileService(
                ComponentName(this, serviceClass),
                label,
                Icon.createWithResource(this, iconRes),
                ContextCompat.getMainExecutor(this)
            ) { resultCode ->
                if (resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                    resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
                ) {
                    SurfaceSyncNotifier.notifyAll(this)
                    val msg =
                        if (resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                            getString(R.string.sys_toast_tile_already_added, label)
                        } else {
                            getString(R.string.sys_toast_tile_added, label)
                        }
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast
                .makeText(
                    this,
                    getString(R.string.sys_toast_tile_manual, label),
                    Toast.LENGTH_LONG
                ).show()
        }
    }

    companion object {
        const val ACTION_SWITCH_POCKET_MODE = "com.arrazyfathan.pocketrig.action.SWITCH_POCKET_MODE"
        const val ACTION_SWITCH_DESK_MODE = "com.arrazyfathan.pocketrig.action.SWITCH_DESK_MODE"
        const val ACTION_SWITCH_QA_MODE = "com.arrazyfathan.pocketrig.action.SWITCH_QA_MODE"
        const val ACTION_OPEN_INSPECTOR = "com.arrazyfathan.pocketrig.action.OPEN_INSPECTOR"
        const val ACTION_OPEN_NETWORK_TARGET_PICKER = "com.arrazyfathan.pocketrig.action.OPEN_NETWORK_TARGET_PICKER"
        const val ACTION_START_NETWORK_SIMULATION_FROM_TILE =
            "com.arrazyfathan.pocketrig.action.START_NETWORK_SIMULATION_FROM_TILE"
        const val EXTRA_NETWORK_MODE = "com.arrazyfathan.pocketrig.extra.NETWORK_MODE"
        const val EXTRA_AUTO_START_AFTER_PICK = "com.arrazyfathan.pocketrig.extra.AUTO_START_AFTER_PICK"
        private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
    }
}

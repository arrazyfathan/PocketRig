package dev.pocketrig

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pocketrig.di.AppContainer
import dev.pocketrig.domain.model.RigProfile
import dev.pocketrig.presentation.mvi.PocketRigIntent
import dev.pocketrig.presentation.mvi.PocketRigViewModel
import dev.pocketrig.presentation.mvi.QuickTileType
import dev.pocketrig.presentation.screen.PocketRigRoute
import dev.pocketrig.presentation.theme.PocketRigTheme
import dev.pocketrig.service.DevModeTileService
import dev.pocketrig.service.ProfileCycleTileService
import dev.pocketrig.service.ScaleGuardJobService
import dev.pocketrig.service.UsbDisconnectReceiver

class MainActivity : ComponentActivity() {

    private val viewModel: PocketRigViewModel by viewModels {
        AppContainer.get(this).viewModelFactory
    }
    private val usbDisconnectReceiver = UsbDisconnectReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleShortcutIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            PocketRigTheme(
                darkTheme = uiState.rig.isDarkTheme,
                dynamicColor = uiState.rig.isDynamicColor,
            ) {
                PocketRigRoute(
                    viewModel = viewModel,
                    onRequestQuickTile = ::handleRequestQuickTile,
                    onNavigateToHome = ::navigateToHomeScreen,
                )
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

        val targetProfile = when (action) {
            ACTION_SWITCH_POCKET_MODE -> RigProfile.POCKET_SAFE
            ACTION_SWITCH_DESK_MODE -> RigProfile.DESK_RIG
            ACTION_SWITCH_QA_MODE -> RigProfile.QA_INSPECTOR
            else -> null
        } ?: return

        repo.applyProfile(targetProfile)
        ScaleGuardJobService.schedule(this)
        viewModel.onIntent(PocketRigIntent.Refresh)
        Toast.makeText(
            this,
            "PocketRig: ${targetProfile.title} Active",
            Toast.LENGTH_SHORT,
        ).show()
    }

    private fun navigateToHomeScreen() {
        Toast.makeText(
            this,
            "PocketRig: Pocket Safe Mode Active • Ready for Banking Apps",
            Toast.LENGTH_SHORT,
        ).show()
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
    }

    private fun handleRequestQuickTile(type: QuickTileType) {
        when (type) {
            QuickTileType.MODE_SWITCH -> requestQuickSettingsTile(
                serviceClass = DevModeTileService::class.java,
                label = "PocketRig Mode",
            )
            QuickTileType.PROFILE_CYCLE -> requestQuickSettingsTile(
                serviceClass = ProfileCycleTileService::class.java,
                label = "PocketRig QA",
            )
        }
    }

    private fun requestQuickSettingsTile(serviceClass: Class<*>, label: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = getSystemService(StatusBarManager::class.java) ?: return
            statusBarManager.requestAddTileService(
                ComponentName(this, serviceClass),
                label,
                Icon.createWithResource(this, R.drawable.ic_tile),
                ContextCompat.getMainExecutor(this),
            ) {
                Toast.makeText(
                    this,
                    "$label Tile ready in notification shade",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    companion object {
        const val ACTION_SWITCH_POCKET_MODE = "dev.pocketrig.action.SWITCH_POCKET_MODE"
        const val ACTION_SWITCH_DESK_MODE = "dev.pocketrig.action.SWITCH_DESK_MODE"
        const val ACTION_SWITCH_QA_MODE = "dev.pocketrig.action.SWITCH_QA_MODE"
    }
}

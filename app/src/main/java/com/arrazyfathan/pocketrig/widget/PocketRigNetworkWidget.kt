package com.arrazyfathan.pocketrig.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.arrazyfathan.pocketrig.MainActivity
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.presentation.theme.CeramicInk
import com.arrazyfathan.pocketrig.presentation.theme.RigCobaltPalette
import com.arrazyfathan.pocketrig.presentation.theme.RigThumbDarkInk
import com.arrazyfathan.pocketrig.presentation.theme.RigWidgetSpeedPillLightBg
import com.arrazyfathan.pocketrig.presentation.theme.paletteForTheme
import com.arrazyfathan.pocketrig.presentation.util.shortLabelRes
import com.arrazyfathan.pocketrig.presentation.util.titleRes
import com.arrazyfathan.pocketrig.presentation.util.widgetPillLabelRes
import com.arrazyfathan.pocketrig.service.SurfaceSyncNotifier
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private val KEY_TARGET_NETWORK_MODE = ActionParameters.Key<String>("target_network_mode")

private const val COMPACT_WIDTH_THRESHOLD_DP = 168f
private const val COMPACT_HEIGHT_THRESHOLD_DP = 104f
private const val FULL_GRID_WIDTH_THRESHOLD_DP = 210f
private const val FULL_GRID_HEIGHT_THRESHOLD_DP = 176f
private const val COMPACT_GRID_TARGET_STRIP_HEIGHT_DP = 136f
private const val KBPS_PER_MBPS = 1_000
private const val LUMINANCE_DARK_INK_THRESHOLD = 0.52f

internal enum class NetworkWidgetLayoutTier {
    COMPACT,
    GRID_COMPACT,
    GRID_FULL
}

internal enum class NetworkWidgetCondition {
    RUNNING,
    IDLE_READY,
    NO_TARGETS,
    NEEDS_VPN_CONSENT
}

internal data class NetworkWidgetSnapshot(
    val condition: NetworkWidgetCondition,
    val isRunning: Boolean,
    val activeMode: NetworkSimulationMode,
    val armedProfile: NetworkSimulationMode,
    val targetCount: Int
)

internal sealed interface NetworkWidgetClickAction {
    data object StopSimulation : NetworkWidgetClickAction
    data class StartOrSwapSimulation(val mode: NetworkSimulationMode) : NetworkWidgetClickAction
    data class OpenTargetAppPicker(val preselectedMode: NetworkSimulationMode?, val autoStart: Boolean) :
        NetworkWidgetClickAction
    data class RequestVpnConsentInApp(val mode: NetworkSimulationMode) : NetworkWidgetClickAction
}

internal fun resolveNetworkWidgetLayoutTier(widthDp: Float, heightDp: Float): NetworkWidgetLayoutTier = when {
    widthDp < COMPACT_WIDTH_THRESHOLD_DP || heightDp < COMPACT_HEIGHT_THRESHOLD_DP ->
        NetworkWidgetLayoutTier.COMPACT

    widthDp >= FULL_GRID_WIDTH_THRESHOLD_DP && heightDp >= FULL_GRID_HEIGHT_THRESHOLD_DP ->
        NetworkWidgetLayoutTier.GRID_FULL

    else -> NetworkWidgetLayoutTier.GRID_COMPACT
}

internal fun resolveNetworkWidgetSnapshot(state: RigState, needsVpnConsent: Boolean): NetworkWidgetSnapshot {
    val targetCount = state.targetNetworkPackages.size
    val armedProfile = state.selectedNetworkProfile.takeIf { it.isActive }
        ?: NetworkSimulationMode.OFFLINE_BLACKHOLE
    val isRunning = state.networkSimulationMode.isActive

    val condition = when {
        isRunning -> NetworkWidgetCondition.RUNNING
        targetCount == 0 -> NetworkWidgetCondition.NO_TARGETS
        needsVpnConsent -> NetworkWidgetCondition.NEEDS_VPN_CONSENT
        else -> NetworkWidgetCondition.IDLE_READY
    }

    return NetworkWidgetSnapshot(
        condition = condition,
        isRunning = isRunning,
        activeMode = state.networkSimulationMode,
        armedProfile = if (isRunning) state.networkSimulationMode else armedProfile,
        targetCount = targetCount
    )
}

internal fun resolveNetworkWidgetToggleAction(state: RigState, needsVpnConsent: Boolean): NetworkWidgetClickAction {
    if (state.networkSimulationMode.isActive) return NetworkWidgetClickAction.StopSimulation
    val armedProfile = state.selectedNetworkProfile.takeIf { it.isActive }
        ?: NetworkSimulationMode.OFFLINE_BLACKHOLE
    return when {
        state.targetNetworkPackages.isEmpty() -> NetworkWidgetClickAction.OpenTargetAppPicker(
            preselectedMode = armedProfile,
            autoStart = true
        )

        needsVpnConsent -> NetworkWidgetClickAction.RequestVpnConsentInApp(mode = armedProfile)

        else -> NetworkWidgetClickAction.StartOrSwapSimulation(mode = armedProfile)
    }
}

internal fun resolveNetworkWidgetProfileClickAction(
    state: RigState,
    tappedMode: NetworkSimulationMode,
    needsVpnConsent: Boolean
): NetworkWidgetClickAction {
    val targetMode = tappedMode.takeIf { it.isActive } ?: NetworkSimulationMode.OFFLINE_BLACKHOLE
    return when {
        state.networkSimulationMode == targetMode -> NetworkWidgetClickAction.StopSimulation

        state.targetNetworkPackages.isEmpty() -> NetworkWidgetClickAction.OpenTargetAppPicker(
            preselectedMode = targetMode,
            autoStart = true
        )

        !state.networkSimulationMode.isActive && needsVpnConsent ->
            NetworkWidgetClickAction.RequestVpnConsentInApp(mode = targetMode)

        else -> NetworkWidgetClickAction.StartOrSwapSimulation(mode = targetMode)
    }
}

class PocketRigNetworkWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = PocketRigKoin.get<PocketRigRepository>(context)
        repository.refresh()
        val initial = repository.getCurrentState()

        // Cache decoded target app bitmaps outside orientation recomposition passes so RemoteViews
        // deduplicates identical Bitmap instances across SizeMode.Exact portrait/landscape sizes.
        var cachedPackages: Set<String>? = null
        var cachedTargets = NetworkWidgetTargetsSummary()

        provideContent {
            val state by repository.stateFlow.collectAsState(initial = initial)
            if (state.targetNetworkPackages != cachedPackages) {
                cachedPackages = state.targetNetworkPackages
                cachedTargets = resolveNetworkWidgetTargetApps(
                    context = context,
                    packages = state.targetNetworkPackages,
                    maxIcons = MAX_WIDGET_APP_ICONS
                )
            }
            val needsVpnConsent = repository.needsVpnConsent()
            PocketRigNetworkWidgetContent(
                state = state,
                targets = cachedTargets,
                needsVpnConsent = needsVpnConsent
            )
        }
    }

    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        val fallback = RemoteViews(context.packageName, R.layout.widget_network_error_fallback)
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }
}

@Composable
private fun PocketRigNetworkWidgetContent(
    state: RigState,
    targets: NetworkWidgetTargetsSummary,
    needsVpnConsent: Boolean
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val palette = paletteForTheme(state.colorTheme)
    val snapshot = resolveNetworkWidgetSnapshot(state = state, needsVpnConsent = needsVpnConsent)
    val tier = resolveNetworkWidgetLayoutTier(widthDp = size.width.value, heightDp = size.height.value)

    when (tier) {
        NetworkWidgetLayoutTier.COMPACT -> {
            NetworkWidgetCompactCard(
                context = context,
                palette = palette,
                state = state,
                snapshot = snapshot,
                targets = targets,
                needsVpnConsent = needsVpnConsent
            )
        }

        NetworkWidgetLayoutTier.GRID_COMPACT -> {
            NetworkWidgetGridDeckCard(
                context = context,
                palette = palette,
                state = state,
                snapshot = snapshot,
                targets = targets,
                needsVpnConsent = needsVpnConsent,
                isFullGrid = false,
                showTargetStrip = size.height.value >= COMPACT_GRID_TARGET_STRIP_HEIGHT_DP
            )
        }

        NetworkWidgetLayoutTier.GRID_FULL -> {
            NetworkWidgetGridDeckCard(
                context = context,
                palette = palette,
                state = state,
                snapshot = snapshot,
                targets = targets,
                needsVpnConsent = needsVpnConsent,
                isFullGrid = true,
                showTargetStrip = true
            )
        }
    }
}

@Composable
private fun NetworkWidgetGridDeckCard(
    context: Context,
    palette: RigCobaltPalette,
    state: RigState,
    snapshot: NetworkWidgetSnapshot,
    targets: NetworkWidgetTargetsSummary,
    needsVpnConsent: Boolean,
    isFullGrid: Boolean,
    showTargetStrip: Boolean
) {
    val maxIcons = if (isFullGrid) MAX_WIDGET_APP_ICONS else 3
    val toggleAction = buildToggleGlanceAction(context, state, needsVpnConsent)
    val editTargetsAction = actionStartActivity(
        buildOpenTargetPickerIntent(
            context = context,
            preselectedMode = null,
            autoStart = state.targetNetworkPackages.isEmpty()
        )
    )

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(palette.canvasMid)
            .cornerRadius(28.dp)
            .padding(10.dp)
    ) {
        NetworkWidgetHeader(
            context = context,
            palette = palette,
            isRunning = snapshot.isRunning,
            titleText = context.getString(R.string.section_network_qa),
            toggleAction = toggleAction
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight()
                .background(palette.sheetBg)
                .cornerRadius(20.dp)
                .padding(horizontal = 10.dp, vertical = if (isFullGrid) 10.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showTargetStrip) {
                NetworkWidgetTargetStrip(
                    context = context,
                    palette = palette,
                    state = state,
                    snapshot = snapshot,
                    targets = targets,
                    maxVisibleIcons = maxIcons,
                    onClickAction = editTargetsAction
                )
                Spacer(modifier = GlanceModifier.height(if (isFullGrid) 8.dp else 6.dp))
            }

            if (isFullGrid) {
                NetworkWidgetFullTileGrid(
                    context = context,
                    palette = palette,
                    state = state,
                    snapshot = snapshot,
                    needsVpnConsent = needsVpnConsent
                )
            } else {
                NetworkWidgetCompactTileGrid(
                    context = context,
                    palette = palette,
                    state = state,
                    snapshot = snapshot,
                    needsVpnConsent = needsVpnConsent
                )
            }
        }
    }
}

@Composable
private fun NetworkWidgetFullTileGrid(
    context: Context,
    palette: RigCobaltPalette,
    state: RigState,
    snapshot: NetworkWidgetSnapshot,
    needsVpnConsent: Boolean
) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        // Row 1: Offline | Edge / 2G
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.OFFLINE_BLACKHOLE.shortLabelRes()),
                metric = context.getString(R.string.control_network_tile_offline_metric),
                isActiveRunning = snapshot.isRunning &&
                    snapshot.activeMode == NetworkSimulationMode.OFFLINE_BLACKHOLE,
                isArmedIdle = !snapshot.isRunning &&
                    snapshot.armedProfile == NetworkSimulationMode.OFFLINE_BLACKHOLE,
                action = buildProfileGlanceAction(
                    context,
                    state,
                    NetworkSimulationMode.OFFLINE_BLACKHOLE,
                    needsVpnConsent
                ),
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.EDGE_2G.titleRes()),
                metric = context.getString(R.string.control_network_tile_2g_metric),
                isActiveRunning = snapshot.isRunning && snapshot.activeMode == NetworkSimulationMode.EDGE_2G,
                isArmedIdle = !snapshot.isRunning && snapshot.armedProfile == NetworkSimulationMode.EDGE_2G,
                action = buildProfileGlanceAction(context, state, NetworkSimulationMode.EDGE_2G, needsVpnConsent),
                modifier = GlanceModifier.defaultWeight()
            )
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Row 2: Slow 3G | Flaky
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.SLOW_3G.shortLabelRes()),
                metric = context.getString(R.string.control_network_tile_3g_metric),
                isActiveRunning = snapshot.isRunning && snapshot.activeMode == NetworkSimulationMode.SLOW_3G,
                isArmedIdle = !snapshot.isRunning && snapshot.armedProfile == NetworkSimulationMode.SLOW_3G,
                action = buildProfileGlanceAction(context, state, NetworkSimulationMode.SLOW_3G, needsVpnConsent),
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.FLAKY_MOBILE.shortLabelRes()),
                metric = context.getString(R.string.control_network_tile_flaky_metric),
                isActiveRunning = snapshot.isRunning && snapshot.activeMode == NetworkSimulationMode.FLAKY_MOBILE,
                isArmedIdle = !snapshot.isRunning && snapshot.armedProfile == NetworkSimulationMode.FLAKY_MOBILE,
                action = buildProfileGlanceAction(
                    context,
                    state,
                    NetworkSimulationMode.FLAKY_MOBILE,
                    needsVpnConsent
                ),
                modifier = GlanceModifier.defaultWeight()
            )
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Row 3: Full-width Custom tile with live custom throttle metrics
        NetworkWidgetCustomTile(
            palette = palette,
            title = context.getString(NetworkSimulationMode.CUSTOM.shortLabelRes()),
            metric = formatCompactThrottleMetrics(context, state.customNetworkThrottle),
            isActiveRunning = snapshot.isRunning && snapshot.activeMode == NetworkSimulationMode.CUSTOM,
            isArmedIdle = !snapshot.isRunning && snapshot.armedProfile == NetworkSimulationMode.CUSTOM,
            action = buildProfileGlanceAction(context, state, NetworkSimulationMode.CUSTOM, needsVpnConsent)
        )
    }
}

@Composable
private fun NetworkWidgetCompactTileGrid(
    context: Context,
    palette: RigCobaltPalette,
    state: RigState,
    snapshot: NetworkWidgetSnapshot,
    needsVpnConsent: Boolean
) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        // Row 1: Offline | 2G | 3G
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.OFFLINE_BLACKHOLE.widgetPillLabelRes()),
                metric = context.getString(R.string.widget_network_tile_offline_compact),
                isActiveRunning = snapshot.isRunning &&
                    snapshot.activeMode == NetworkSimulationMode.OFFLINE_BLACKHOLE,
                isArmedIdle = !snapshot.isRunning &&
                    snapshot.armedProfile == NetworkSimulationMode.OFFLINE_BLACKHOLE,
                action = buildProfileGlanceAction(
                    context,
                    state,
                    NetworkSimulationMode.OFFLINE_BLACKHOLE,
                    needsVpnConsent
                ),
                compact = true,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(5.dp))
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.EDGE_2G.widgetPillLabelRes()),
                metric = context.getString(R.string.widget_network_tile_2g_compact),
                isActiveRunning = snapshot.isRunning && snapshot.activeMode == NetworkSimulationMode.EDGE_2G,
                isArmedIdle = !snapshot.isRunning && snapshot.armedProfile == NetworkSimulationMode.EDGE_2G,
                action = buildProfileGlanceAction(context, state, NetworkSimulationMode.EDGE_2G, needsVpnConsent),
                compact = true,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(5.dp))
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.SLOW_3G.widgetPillLabelRes()),
                metric = context.getString(R.string.widget_network_tile_3g_compact),
                isActiveRunning = snapshot.isRunning && snapshot.activeMode == NetworkSimulationMode.SLOW_3G,
                isArmedIdle = !snapshot.isRunning && snapshot.armedProfile == NetworkSimulationMode.SLOW_3G,
                action = buildProfileGlanceAction(context, state, NetworkSimulationMode.SLOW_3G, needsVpnConsent),
                compact = true,
                modifier = GlanceModifier.defaultWeight()
            )
        }

        Spacer(modifier = GlanceModifier.height(5.dp))

        // Row 2: Flaky | Custom
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.FLAKY_MOBILE.widgetPillLabelRes()),
                metric = context.getString(R.string.widget_network_tile_flaky_compact),
                isActiveRunning = snapshot.isRunning && snapshot.activeMode == NetworkSimulationMode.FLAKY_MOBILE,
                isArmedIdle = !snapshot.isRunning && snapshot.armedProfile == NetworkSimulationMode.FLAKY_MOBILE,
                action = buildProfileGlanceAction(
                    context,
                    state,
                    NetworkSimulationMode.FLAKY_MOBILE,
                    needsVpnConsent
                ),
                compact = true,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(5.dp))
            NetworkWidgetModeTile(
                palette = palette,
                title = context.getString(NetworkSimulationMode.CUSTOM.widgetPillLabelRes()),
                metric = formatSpeedShort(context, state.customNetworkThrottle.downloadKbps),
                isActiveRunning = snapshot.isRunning && snapshot.activeMode == NetworkSimulationMode.CUSTOM,
                isArmedIdle = !snapshot.isRunning && snapshot.armedProfile == NetworkSimulationMode.CUSTOM,
                action = buildProfileGlanceAction(context, state, NetworkSimulationMode.CUSTOM, needsVpnConsent),
                compact = true,
                modifier = GlanceModifier.defaultWeight()
            )
        }
    }
}

@Composable
private fun NetworkWidgetModeTile(
    palette: RigCobaltPalette,
    title: String,
    metric: String,
    isActiveRunning: Boolean,
    isArmedIdle: Boolean,
    action: Action,
    modifier: GlanceModifier = GlanceModifier,
    compact: Boolean = false
) {
    val tileBg = resolveTileBackground(palette, isActiveRunning, isArmedIdle)
    val titleColor = resolveTileTitleColor(palette, isActiveRunning)
    val metricColor = resolveTileMetricColor(palette, isActiveRunning)
    val horizontalPad = if (compact) 8.dp else 10.dp
    val verticalPad = if (compact) 5.dp else 7.dp

    Column(
        modifier = modifier
            .background(tileBg)
            .cornerRadius(14.dp)
            .padding(horizontal = horizontalPad, vertical = verticalPad)
            .clickable(action),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = TextStyle(
                    color = titleColor,
                    fontSize = if (compact) 11.sp else 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            if (isActiveRunning || isArmedIdle) {
                Box(
                    modifier = GlanceModifier
                        .size(6.dp)
                        .background(if (isActiveRunning) palette.tangerine else palette.primaryAccent)
                        .cornerRadius(99.dp)
                ) {}
            }
        }
        Spacer(modifier = GlanceModifier.height(1.dp))
        Text(
            text = metric,
            style = TextStyle(
                color = metricColor,
                fontSize = if (compact) 9.sp else 10.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun NetworkWidgetCustomTile(
    palette: RigCobaltPalette,
    title: String,
    metric: String,
    isActiveRunning: Boolean,
    isArmedIdle: Boolean,
    action: Action
) {
    val tileBg = resolveTileBackground(palette, isActiveRunning, isArmedIdle)
    val titleColor = resolveTileTitleColor(palette, isActiveRunning)
    val metricColor = resolveTileMetricColor(palette, isActiveRunning)

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(tileBg)
            .cornerRadius(14.dp)
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .clickable(action),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = TextStyle(
                color = titleColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        if (isActiveRunning || isArmedIdle) {
            Spacer(modifier = GlanceModifier.width(6.dp))
            Box(
                modifier = GlanceModifier
                    .size(6.dp)
                    .background(if (isActiveRunning) palette.tangerine else palette.primaryAccent)
                    .cornerRadius(99.dp)
            ) {}
        }
        Spacer(modifier = GlanceModifier.width(8.dp))
        Text(
            text = metric,
            style = TextStyle(
                color = metricColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
    }
}

@Composable
private fun NetworkWidgetCompactCard(
    context: Context,
    palette: RigCobaltPalette,
    state: RigState,
    snapshot: NetworkWidgetSnapshot,
    targets: NetworkWidgetTargetsSummary,
    needsVpnConsent: Boolean
) {
    val onCanvasColor = ColorProvider(day = palette.onCanvasPrimary, night = palette.onCanvasPrimary)
    val deckInkColor = ColorProvider(day = palette.sheetInk, night = palette.sheetInk)
    val deckMutedColor = ColorProvider(day = palette.sheetInkMuted, night = palette.sheetInkMuted)
    val onActiveColor = ColorProvider(day = palette.onPrimaryAccent, night = palette.onPrimaryAccent)
    val onActiveMuted = ColorProvider(
        day = palette.onPrimaryAccent.copy(alpha = 0.80f),
        night = palette.onPrimaryAccent.copy(alpha = 0.80f)
    )
    val toggleAction = buildToggleGlanceAction(context, state, needsVpnConsent)

    val statusDotColor = resolveStatusDotColor(palette, snapshot.isRunning)
    val onOffPillBg = resolveTogglePillBackground(palette, snapshot.isRunning)
    val onOffPillInk = resolveTogglePillTextColor(palette, snapshot.isRunning)
    val onOffPillTextColor = ColorProvider(day = onOffPillInk, night = onOffPillInk)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(palette.canvasMid)
            .cornerRadius(24.dp)
            .clickable(toggleAction)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = GlanceModifier
                    .size(7.dp)
                    .background(statusDotColor)
                    .cornerRadius(99.dp)
            ) {}
            Spacer(modifier = GlanceModifier.width(5.dp))
            Text(
                text = context.getString(R.string.widget_network_short_title),
                style = TextStyle(
                    color = onCanvasColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            Box(
                modifier = GlanceModifier
                    .background(onOffPillBg)
                    .cornerRadius(99.dp)
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = context.getString(if (snapshot.isRunning) R.string.common_on else R.string.common_off),
                    style = TextStyle(
                        color = onOffPillTextColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        if (targets.icons.isNotEmpty()) {
            NetworkWidgetAppIconsRow(
                context = context,
                palette = palette,
                targets = targets,
                maxVisibleIcons = 3,
                onCanvas = true
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
        }

        val tileBg = if (snapshot.isRunning) palette.primaryAccent else palette.sheetBg
        val tileTitleColor = if (snapshot.isRunning) onActiveColor else deckInkColor
        val tileMetricColor = if (snapshot.isRunning) onActiveMuted else deckMutedColor
        val tileTitle = when (snapshot.condition) {
            NetworkWidgetCondition.NO_TARGETS -> context.getString(R.string.qs_tile_network_sub_pick_apps)

            NetworkWidgetCondition.NEEDS_VPN_CONSENT -> context.getString(R.string.qs_tile_network_sub_allow_vpn)

            NetworkWidgetCondition.RUNNING, NetworkWidgetCondition.IDLE_READY ->
                context.getString(snapshot.armedProfile.shortLabelRes())
        }
        val tileMetric = formatProfileMetricLine(context, snapshot.armedProfile, state.customNetworkThrottle)

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(tileBg)
                .cornerRadius(14.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = tileTitle,
                style = TextStyle(
                    color = tileTitleColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            if (snapshot.condition == NetworkWidgetCondition.RUNNING ||
                snapshot.condition == NetworkWidgetCondition.IDLE_READY
            ) {
                Text(
                    text = tileMetric,
                    style = TextStyle(
                        color = tileMetricColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun NetworkWidgetHeader(
    context: Context,
    palette: RigCobaltPalette,
    isRunning: Boolean,
    titleText: String,
    toggleAction: Action
) {
    val onCanvasColor = ColorProvider(day = palette.onCanvasPrimary, night = palette.onCanvasPrimary)
    val statusDotColor = resolveStatusDotColor(palette, isRunning)
    val togglePillBg = resolveTogglePillBackground(palette, isRunning)
    val togglePillInk = resolveTogglePillTextColor(palette, isRunning)
    val togglePillText = ColorProvider(day = togglePillInk, night = togglePillInk)
    val openInspectorAction = actionStartActivity(
        Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_INSPECTOR
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    )

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier
                .defaultWeight()
                .clickable(openInspectorAction),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = GlanceModifier
                    .size(8.dp)
                    .background(statusDotColor)
                    .cornerRadius(4.dp)
            ) {}
            Spacer(modifier = GlanceModifier.width(7.dp))
            Text(
                text = titleText,
                style = TextStyle(
                    color = onCanvasColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }

        Box(
            modifier = GlanceModifier
                .background(togglePillBg)
                .cornerRadius(99.dp)
                .padding(horizontal = 11.dp, vertical = 5.dp)
                .clickable(toggleAction),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = context.getString(if (isRunning) R.string.common_on else R.string.common_off),
                style = TextStyle(
                    color = togglePillText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NetworkWidgetTargetStrip(
    context: Context,
    palette: RigCobaltPalette,
    state: RigState,
    snapshot: NetworkWidgetSnapshot,
    targets: NetworkWidgetTargetsSummary,
    maxVisibleIcons: Int,
    onClickAction: Action
) {
    val summaryText = formatWidgetSummaryLine(
        context = context,
        state = state,
        snapshot = snapshot,
        targets = targets
    )
    val summaryColor = if (snapshot.isRunning) {
        ColorProvider(day = palette.sheetInk, night = palette.sheetInk)
    } else {
        ColorProvider(day = palette.sheetInkMuted, night = palette.sheetInkMuted)
    }

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp)
            .clickable(onClickAction),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (targets.icons.isNotEmpty()) {
            NetworkWidgetAppIconsRow(
                context = context,
                palette = palette,
                targets = targets,
                maxVisibleIcons = maxVisibleIcons,
                onCanvas = false
            )
            Spacer(modifier = GlanceModifier.width(7.dp))
        }

        Text(
            text = summaryText,
            style = TextStyle(
                color = summaryColor,
                fontSize = 11.sp,
                fontWeight = if (snapshot.isRunning) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
    }
}

@Composable
private fun NetworkWidgetAppIconsRow(
    context: Context,
    palette: RigCobaltPalette,
    targets: NetworkWidgetTargetsSummary,
    maxVisibleIcons: Int,
    onCanvas: Boolean
) {
    val displayed = targets.icons.take(maxVisibleIcons)
    val overflow = computeTargetOverflowCount(targets.totalCount, displayed.size)
    val badgeBg = if (onCanvas) {
        if (palette.isLightCanvas) RigWidgetSpeedPillLightBg else Color.White.copy(alpha = 0.22f)
    } else {
        palette.sheetTrack
    }
    val badgeInk = if (onCanvas) {
        ColorProvider(day = palette.onCanvasPrimary, night = palette.onCanvasPrimary)
    } else {
        ColorProvider(day = palette.sheetInk, night = palette.sheetInk)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        displayed.forEachIndexed { index, app ->
            val bitmap = app.iconBitmap
            if (bitmap != null) {
                Image(
                    provider = ImageProvider(bitmap),
                    contentDescription = app.label,
                    contentScale = ContentScale.Fit,
                    modifier = GlanceModifier.size(18.dp)
                )
                if (index < displayed.lastIndex || overflow > 0) {
                    Spacer(modifier = GlanceModifier.width(4.dp))
                }
            }
        }
        if (overflow > 0) {
            Box(
                modifier = GlanceModifier
                    .background(badgeBg)
                    .cornerRadius(99.dp)
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = context.getString(R.string.widget_network_overflow_badge, overflow),
                    style = TextStyle(
                        color = badgeInk,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

private fun resolveTileBackground(palette: RigCobaltPalette, isActiveRunning: Boolean, isArmedIdle: Boolean): Color =
    when {
        isActiveRunning -> palette.primaryAccent
        isArmedIdle -> palette.sheetTrack
        else -> palette.sheetTrack.copy(alpha = 0.50f)
    }

private fun resolveTileTitleColor(palette: RigCobaltPalette, isActiveRunning: Boolean) = if (isActiveRunning) {
    ColorProvider(day = palette.onPrimaryAccent, night = palette.onPrimaryAccent)
} else {
    ColorProvider(day = palette.sheetInk, night = palette.sheetInk)
}

private fun resolveTileMetricColor(palette: RigCobaltPalette, isActiveRunning: Boolean) = if (isActiveRunning) {
    val muted = palette.onPrimaryAccent.copy(alpha = 0.82f)
    ColorProvider(day = muted, night = muted)
} else {
    ColorProvider(day = palette.sheetInkMuted, night = palette.sheetInkMuted)
}

private fun resolveStatusDotColor(palette: RigCobaltPalette, isRunning: Boolean): Color = when {
    isRunning -> palette.tangerine
    palette.isLightCanvas -> CeramicInk.copy(alpha = 0.26f)
    else -> Color.White.copy(alpha = 0.34f)
}

private fun resolveTogglePillBackground(palette: RigCobaltPalette, isRunning: Boolean): Color = when {
    isRunning -> palette.tangerine
    palette.isLightCanvas -> RigWidgetSpeedPillLightBg
    else -> Color.White.copy(alpha = 0.20f)
}

private fun resolveTogglePillTextColor(palette: RigCobaltPalette, isRunning: Boolean): Color = if (isRunning) {
    if (palette.tangerine.luminance() > LUMINANCE_DARK_INK_THRESHOLD) RigThumbDarkInk else Color.White
} else {
    palette.onCanvasPrimary
}

private fun buildToggleGlanceAction(context: Context, state: RigState, needsVpnConsent: Boolean): Action =
    when (val resolved = resolveNetworkWidgetToggleAction(state, needsVpnConsent)) {
        is NetworkWidgetClickAction.OpenTargetAppPicker -> actionStartActivity(
            buildOpenTargetPickerIntent(context, resolved.preselectedMode, resolved.autoStart)
        )

        is NetworkWidgetClickAction.RequestVpnConsentInApp -> actionStartActivity(
            buildStartFromExternalIntent(context, resolved.mode)
        )

        NetworkWidgetClickAction.StopSimulation, is NetworkWidgetClickAction.StartOrSwapSimulation ->
            actionRunCallback<ToggleNetworkWidgetAction>()
    }

private fun buildProfileGlanceAction(
    context: Context,
    state: RigState,
    profile: NetworkSimulationMode,
    needsVpnConsent: Boolean
): Action = when (val resolved = resolveNetworkWidgetProfileClickAction(state, profile, needsVpnConsent)) {
    is NetworkWidgetClickAction.OpenTargetAppPicker -> actionStartActivity(
        buildOpenTargetPickerIntent(context, resolved.preselectedMode, resolved.autoStart)
    )

    is NetworkWidgetClickAction.RequestVpnConsentInApp -> actionStartActivity(
        buildStartFromExternalIntent(context, resolved.mode)
    )

    NetworkWidgetClickAction.StopSimulation, is NetworkWidgetClickAction.StartOrSwapSimulation ->
        actionRunCallback<SelectNetworkProfileWidgetAction>(
            actionParametersOf(KEY_TARGET_NETWORK_MODE to profile.key)
        )
}

private fun formatProfileMetricLine(
    context: Context,
    mode: NetworkSimulationMode,
    customConfig: NetworkThrottleConfig
): String = when (mode) {
    NetworkSimulationMode.OFF, NetworkSimulationMode.OFFLINE_BLACKHOLE ->
        context.getString(R.string.control_network_tile_offline_metric)

    NetworkSimulationMode.EDGE_2G -> context.getString(R.string.control_network_tile_2g_metric)

    NetworkSimulationMode.SLOW_3G -> context.getString(R.string.control_network_tile_3g_metric)

    NetworkSimulationMode.FLAKY_MOBILE -> context.getString(R.string.control_network_tile_flaky_metric)

    NetworkSimulationMode.CUSTOM -> formatCompactThrottleMetrics(context, customConfig)
}

private fun formatWidgetSummaryLine(
    context: Context,
    state: RigState,
    snapshot: NetworkWidgetSnapshot,
    targets: NetworkWidgetTargetsSummary
): String {
    val appCountText = context.resources.getQuantityString(
        R.plurals.qs_tile_network_app_count,
        snapshot.targetCount,
        snapshot.targetCount
    )
    return when (snapshot.condition) {
        NetworkWidgetCondition.NO_TARGETS -> context.getString(R.string.widget_network_select_apps)

        NetworkWidgetCondition.NEEDS_VPN_CONSENT -> context.getString(R.string.widget_network_allow_vpn)

        NetworkWidgetCondition.IDLE_READY -> {
            val profileLabel = context.getString(snapshot.armedProfile.shortLabelRes())
            if (snapshot.targetCount == 1 && targets.firstLabel != null) {
                context.getString(R.string.widget_network_ready_single, profileLabel, targets.firstLabel)
            } else {
                context.getString(R.string.widget_network_ready_multiple, profileLabel, appCountText)
            }
        }

        NetworkWidgetCondition.RUNNING -> {
            val throttle = snapshot.activeMode.resolveThrottleConfig(state.customNetworkThrottle)
            if (throttle != null) {
                formatCompactThrottleMetrics(context, throttle)
            } else if (snapshot.targetCount == 1 && targets.firstLabel != null) {
                context.getString(R.string.widget_network_blocking_single, targets.firstLabel)
            } else {
                context.getString(R.string.widget_network_blocking_multiple, appCountText)
            }
        }
    }
}

private fun formatSpeedShort(context: Context, kbps: Int): String = if (kbps >= KBPS_PER_MBPS) {
    val formatted = String.format(Locale.US, "%.1f", kbps / KBPS_PER_MBPS.toDouble()).removeSuffix(".0")
    context.getString(R.string.network_speed_mbps, formatted)
} else {
    context.getString(R.string.network_speed_kbps, kbps)
}

private fun formatCompactThrottleMetrics(context: Context, config: NetworkThrottleConfig): String = context.getString(
    R.string.network_throttle_metrics_compact,
    formatSpeedShort(context, config.downloadKbps),
    config.latencyMs,
    config.packetLossPercent
)

class ToggleNetworkWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = PocketRigKoin.get<PocketRigRepository>(context)
        val state = repo.getCurrentState()
        executeNetworkWidgetClickAction(
            context = context,
            repo = repo,
            state = state,
            action = resolveNetworkWidgetToggleAction(state, repo.needsVpnConsent())
        )
    }
}

class SelectNetworkProfileWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = PocketRigKoin.get<PocketRigRepository>(context)
        val state = repo.getCurrentState()
        val tappedMode = NetworkSimulationMode.fromKey(parameters[KEY_TARGET_NETWORK_MODE])
        executeNetworkWidgetClickAction(
            context = context,
            repo = repo,
            state = state,
            action = resolveNetworkWidgetProfileClickAction(state, tappedMode, repo.needsVpnConsent())
        )
    }
}

private suspend fun executeNetworkWidgetClickAction(
    context: Context,
    repo: PocketRigRepository,
    state: RigState,
    action: NetworkWidgetClickAction
) {
    when (action) {
        NetworkWidgetClickAction.StopSimulation -> {
            repo.stopOfflineNetworkSimulation()
            PocketRigNetworkWidget().updateAll(context)
            SurfaceSyncNotifier.notifyAll(context)
            showNetworkWidgetToast(context, context.getString(R.string.sys_toast_network_qa_stopped))
        }

        is NetworkWidgetClickAction.StartOrSwapSimulation -> {
            val started = runCatching { repo.startNetworkSimulation(action.mode) }.getOrDefault(false)
            if (started) {
                PocketRigNetworkWidget().updateAll(context)
                SurfaceSyncNotifier.notifyAll(context)
                val appCountText = context.resources.getQuantityString(
                    R.plurals.qs_tile_network_app_count,
                    state.targetNetworkPackages.size,
                    state.targetNetworkPackages.size
                )
                showNetworkWidgetToast(
                    context,
                    context.getString(
                        R.string.sys_toast_network_qa_started,
                        context.getString(action.mode.shortLabelRes()),
                        appCountText
                    )
                )
            } else if (repo.getCurrentState().targetNetworkPackages.isEmpty()) {
                context.startActivity(
                    buildOpenTargetPickerIntent(context, preselectedMode = action.mode, autoStart = true)
                )
            } else {
                context.startActivity(buildStartFromExternalIntent(context, mode = action.mode))
            }
        }

        is NetworkWidgetClickAction.OpenTargetAppPicker -> {
            context.startActivity(
                buildOpenTargetPickerIntent(context, action.preselectedMode, action.autoStart)
            )
        }

        is NetworkWidgetClickAction.RequestVpnConsentInApp -> {
            context.startActivity(buildStartFromExternalIntent(context, action.mode))
        }
    }
}

private fun buildOpenTargetPickerIntent(
    context: Context,
    preselectedMode: NetworkSimulationMode?,
    autoStart: Boolean
): Intent = Intent(context, MainActivity::class.java).apply {
    action = MainActivity.ACTION_OPEN_NETWORK_TARGET_PICKER
    if (preselectedMode != null && preselectedMode.isActive) {
        putExtra(MainActivity.EXTRA_NETWORK_MODE, preselectedMode.key)
    }
    putExtra(MainActivity.EXTRA_AUTO_START_AFTER_PICK, autoStart)
    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
}

private fun buildStartFromExternalIntent(context: Context, mode: NetworkSimulationMode): Intent =
    Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_START_NETWORK_SIMULATION_FROM_TILE
        if (mode.isActive) {
            putExtra(MainActivity.EXTRA_NETWORK_MODE, mode.key)
        }
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

private fun showNetworkWidgetToast(context: Context, message: String) {
    Handler(Looper.getMainLooper()).post {
        Toast.makeText(context.applicationContext, message, Toast.LENGTH_SHORT).show()
    }
}

class PocketRigNetworkWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PocketRigNetworkWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == PocketRigWidgetReceiver.ACTION_REFRESH_WIDGET) {
            val pendingResult = goAsync()
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                try {
                    PocketRigKoin.get<PocketRigRepository>(context).refresh()
                    glanceAppWidget.updateAll(context)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

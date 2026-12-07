package com.arrazyfathan.pocketrig.widget

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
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
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.domain.usecase.SwitchRigProfileUseCase
import com.arrazyfathan.pocketrig.presentation.theme.RigWidgetSpeedPillLightBg
import com.arrazyfathan.pocketrig.presentation.theme.paletteForTheme
import com.arrazyfathan.pocketrig.presentation.util.shortLabelRes
import com.arrazyfathan.pocketrig.presentation.util.titleRes
import com.arrazyfathan.pocketrig.service.ScaleGuardJobService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private val KEY_TARGET_PROFILE = ActionParameters.Key<String>("target_profile")

class PocketRigAppWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = PocketRigKoin.get<PocketRigRepository>(context)
        repository.refresh()
        val initial = repository.getCurrentState()

        provideContent {
            // Collect stateFlow INSIDE provideContent so Glance recomposes immediately on every change
            val state by repository.stateFlow.collectAsState(initial = initial)
            PocketRigWidgetContent(state = state)
        }
    }
}

@Composable
private fun PocketRigWidgetContent(state: RigState) {
    val context = LocalContext.current
    val palette = paletteForTheme(state.colorTheme)

    val outerCanvasBg = palette.canvasMid
    val speedPillBg = if (palette.isLightCanvas) RigWidgetSpeedPillLightBg else Color.White.copy(alpha = 0.20f)
    val deckBg = palette.sheetBg
    val switcherTrackBg = palette.sheetTrack
    val activePillBg = palette.primaryAccent

    val statusDotColor = when (state.activeProfile) {
        RigProfile.POCKET_SAFE -> palette.acidLime
        RigProfile.DESK_RIG -> palette.iceCyan
        RigProfile.QA_INSPECTOR -> palette.tangerine
    }

    val onCanvasColor = ColorProvider(day = palette.onCanvasPrimary, night = palette.onCanvasPrimary)
    val deckInkColor = ColorProvider(day = palette.sheetInk, night = palette.sheetInk)
    val deckMutedColor = ColorProvider(day = palette.sheetInkMuted, night = palette.sheetInkMuted)
    val onActivePillColor = ColorProvider(day = palette.onPrimaryAccent, night = palette.onPrimaryAccent)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(outerCanvasBg)
            .cornerRadius(28.dp)
            .padding(10.dp)
    ) {
        // 1. Top Header Bar on Active Theme Canvas (Tapping title opens Pocket Rig)
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity<MainActivity>()),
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
                    text = context.getString(R.string.app_name),
                    style = TextStyle(
                        color = onCanvasColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // 1-Tap Animation Speed Cycler Pill
            Box(
                modifier = GlanceModifier
                    .background(speedPillBg)
                    .cornerRadius(99.dp)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .clickable(actionRunCallback<CycleScaleWidgetAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = context.getString(R.string.common_scale_format, state.targetScale.toString()),
                    style = TextStyle(
                        color = onCanvasColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        // 2. Crisp Off-White Inner Control Deck (Matches Main Screen Hero Card)
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight()
                .background(deckBg)
                .cornerRadius(20.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Active Mode Summary Line (Tap opens Pocket Rig)
            Text(
                text = if (!state.hasPermission) {
                    context.getString(R.string.widget_tap_grant_adb)
                } else {
                    when (state.activeProfile) {
                        RigProfile.POCKET_SAFE -> context.getString(R.string.widget_summary_pocket_safe)

                        RigProfile.DESK_RIG -> context.getString(
                            when {
                                state.isUsbDebuggingEnabled && state.isStayAwakeEnabled ->
                                    R.string.widget_summary_desk_adb_on_awake

                                state.isUsbDebuggingEnabled ->
                                    R.string.widget_summary_desk_adb_on

                                state.isStayAwakeEnabled ->
                                    R.string.widget_summary_desk_adb_off_awake

                                else ->
                                    R.string.widget_summary_desk_adb_off
                            }
                        )

                        RigProfile.QA_INSPECTOR -> context.getString(
                            R.string.widget_summary_qa_inspector,
                            state.targetScale.toString()
                        )
                    }
                },
                style = TextStyle(
                    color = deckMutedColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .clickable(actionStartActivity<MainActivity>())
            )

            Spacer(modifier = GlanceModifier.height(8.dp))

            // 3-Mode Pill Switcher: Pocket | Desk | QA (Mirrors Main Hero Switcher)
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(switcherTrackBg)
                    .cornerRadius(99.dp)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RigProfile.entries.forEachIndexed { index, profile ->
                    val selected = state.hasPermission && state.activeProfile == profile
                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .then(
                                if (selected) {
                                    GlanceModifier.background(activePillBg)
                                } else {
                                    GlanceModifier
                                }
                            )
                            .cornerRadius(99.dp)
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .clickable(
                                actionRunCallback<SelectProfileWidgetAction>(
                                    actionParametersOf(KEY_TARGET_PROFILE to profile.name)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = context.getString(profile.shortLabelRes()),
                            style = TextStyle(
                                color = if (selected) onActivePillColor else deckInkColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                    if (index < RigProfile.entries.lastIndex) {
                        Spacer(modifier = GlanceModifier.width(2.dp))
                    }
                }
            }
        }
    }
}

class SelectProfileWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = PocketRigKoin.get<PocketRigRepository>(context)
        val state = repo.getCurrentState()
        if (!state.hasPermission) {
            openAppForPermission(context)
            return
        }

        val profileName = parameters[KEY_TARGET_PROFILE]
        val target = RigProfile.entries.firstOrNull { it.name == profileName } ?: RigProfile.POCKET_SAFE
        repo.applyProfile(target)
        ScaleGuardJobService.schedule(context)
        PocketRigAppWidget().updateAll(context)
        showToast(context, context.getString(R.string.sys_toast_profile_active, context.getString(target.titleRes())))
    }
}

class ToggleModeWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = PocketRigKoin.get<PocketRigRepository>(context)
        if (!repo.getCurrentState().hasPermission) {
            openAppForPermission(context)
            return
        }
        val switchRigProfile = PocketRigKoin.get<SwitchRigProfileUseCase>(context)
        val next = switchRigProfile.togglePocketAndDesk()
        ScaleGuardJobService.schedule(context)
        PocketRigAppWidget().updateAll(context)
        showToast(context, context.getString(R.string.sys_toast_profile_active, context.getString(next.titleRes())))
    }
}

class ToggleQaWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = PocketRigKoin.get<PocketRigRepository>(context)
        val state = repo.getCurrentState()
        if (!state.hasPermission) {
            openAppForPermission(context)
            return
        }
        val next = if (state.activeProfile == RigProfile.QA_INSPECTOR) {
            RigProfile.DESK_RIG
        } else {
            RigProfile.QA_INSPECTOR
        }
        repo.applyProfile(next)
        ScaleGuardJobService.schedule(context)
        PocketRigAppWidget().updateAll(context)
        showToast(context, context.getString(R.string.sys_toast_profile_active, context.getString(next.titleRes())))
    }
}

class CycleScaleWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = PocketRigKoin.get<PocketRigRepository>(context)
        if (!repo.getCurrentState().hasPermission) {
            openAppForPermission(context)
            return
        }
        val nextScale = repo.cycleNextScale()
        ScaleGuardJobService.schedule(context)
        PocketRigAppWidget().updateAll(context)
        showToast(context, context.getString(R.string.sys_toast_animation_speed, nextScale.toString()))
    }
}

private fun openAppForPermission(context: Context) {
    showToast(context, context.getString(R.string.sys_toast_widget_needs_adb))
    val launchIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    context.startActivity(launchIntent)
}

private fun showToast(context: Context, message: String) {
    Handler(Looper.getMainLooper()).post {
        Toast.makeText(context.applicationContext, message, Toast.LENGTH_SHORT).show()
    }
}

class PocketRigWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PocketRigAppWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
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

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.arrazyfathan.pocketrig.action.REFRESH_WIDGET"
    }
}

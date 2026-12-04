package dev.pocketrig.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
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
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dev.pocketrig.MainActivity
import dev.pocketrig.di.AppContainer
import dev.pocketrig.domain.model.RigProfile
import dev.pocketrig.domain.model.RigState
import dev.pocketrig.service.ScaleGuardJobService
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class PocketRigAppWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = AppContainer.get(context).repository.getCurrentState()
        provideContent {
            PocketRigWidgetContent(state = state)
        }
    }
}

@Composable
private fun PocketRigWidgetContent(state: RigState) {
    val isDevOrQa = state.activeProfile != RigProfile.POCKET_SAFE
    val containerBg = Color(0xFF14121C)
    val accentBg = when (state.activeProfile) {
        RigProfile.POCKET_SAFE -> Color(0xFF059669)
        RigProfile.DESK_RIG -> Color(0xFF6750A4)
        RigProfile.QA_INSPECTOR -> Color(0xFF984061)
    }
    val primaryTextColor = androidx.glance.color.ColorProvider(
        day = Color(0xFFF5F2FA),
        night = Color(0xFFF5F2FA),
    )
    val secondaryTextColor = androidx.glance.color.ColorProvider(
        day = Color(0xFFB8B2C8),
        night = Color(0xFFB8B2C8),
    )

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(containerBg)
            .cornerRadius(26.dp)
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = if (!state.hasPermission) {
                        "PocketRig • Setup"
                    } else {
                        "PocketRig • ${state.activeProfile.title}"
                    },
                    style = TextStyle(
                        color = primaryTextColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = when (state.activeProfile) {
                        RigProfile.POCKET_SAFE -> "Banking Ready • Dev OFF"
                        RigProfile.DESK_RIG ->
                            "ADB ON • ${if (state.isStayAwakeEnabled) "Stay Awake" else "USB Ready"}"
                        RigProfile.QA_INSPECTOR -> "Show Taps • ${state.targetScale}x Motion"
                    },
                    style = TextStyle(
                        color = secondaryTextColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }

            Box(
                modifier = GlanceModifier
                    .background(Color(0xFF252236))
                    .cornerRadius(14.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(actionRunCallback<CycleScaleWidgetAction>()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${state.targetScale}x",
                    style = TextStyle(
                        color = primaryTextColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(12.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .background(accentBg)
                    .cornerRadius(16.dp)
                    .padding(vertical = 10.dp, horizontal = 12.dp)
                    .clickable(actionRunCallback<ToggleModeWidgetAction>()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isDevOrQa) "Pocket Safe" else "Desk Rig",
                    style = TextStyle(
                        color = primaryTextColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            Box(
                modifier = GlanceModifier
                    .background(Color(0xFF252236))
                    .cornerRadius(16.dp)
                    .padding(vertical = 10.dp, horizontal = 14.dp)
                    .clickable(actionRunCallback<ToggleQaWidgetAction>()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "QA",
                    style = TextStyle(
                        color = primaryTextColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

class ToggleModeWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val container = AppContainer.get(context)
        if (container.repository.getCurrentState().hasPermission) {
            container.switchRigProfileUseCase.togglePocketAndDesk()
            ScaleGuardJobService.schedule(context)
        }
        PocketRigAppWidget().updateAll(context)
    }
}

class ToggleQaWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val repo = AppContainer.get(context).repository
        val state = repo.getCurrentState()
        if (state.hasPermission) {
            val next = if (state.activeProfile == RigProfile.QA_INSPECTOR) {
                RigProfile.DESK_RIG
            } else {
                RigProfile.QA_INSPECTOR
            }
            repo.applyProfile(next)
            ScaleGuardJobService.schedule(context)
        }
        PocketRigAppWidget().updateAll(context)
    }
}

class CycleScaleWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val repo = AppContainer.get(context).repository
        if (repo.getCurrentState().hasPermission) {
            repo.cycleNextScale()
            ScaleGuardJobService.schedule(context)
        }
        PocketRigAppWidget().updateAll(context)
    }
}

class PocketRigWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PocketRigAppWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            MainScope().launch {
                glanceAppWidget.updateAll(context)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "dev.pocketrig.action.REFRESH_WIDGET"
    }
}

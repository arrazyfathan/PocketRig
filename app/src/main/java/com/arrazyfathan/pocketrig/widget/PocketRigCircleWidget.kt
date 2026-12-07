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
import com.arrazyfathan.pocketrig.presentation.theme.CeramicInk
import com.arrazyfathan.pocketrig.presentation.theme.paletteForTheme
import com.arrazyfathan.pocketrig.presentation.util.shortLabelRes
import com.arrazyfathan.pocketrig.presentation.util.titleRes
import com.arrazyfathan.pocketrig.service.ScaleGuardJobService
import com.arrazyfathan.pocketrig.service.SurfaceSyncNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Minimal Circular 1-Tap Widget: tapping anywhere on the circle cycles cleanly through
 * Pocket Safe -> Desk Rig -> QA Inspector while matching the active color theme.
 */
class PocketRigCircleWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = PocketRigKoin.get<PocketRigRepository>(context)
        repository.refresh()
        val initial = repository.getCurrentState()

        provideContent {
            val state by repository.stateFlow.collectAsState(initial = initial)
            PocketRigCircleWidgetContent(state = state)
        }
    }
}

@Composable
private fun PocketRigCircleWidgetContent(state: RigState) {
    val context = LocalContext.current
    val palette = paletteForTheme(state.colorTheme)
    val dimDotColor = if (palette.isLightCanvas) CeramicInk.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.30f)
    val primaryText = ColorProvider(day = palette.onCanvasPrimary, night = palette.onCanvasPrimary)
    val secondaryText = ColorProvider(day = palette.onCanvasSecondary, night = palette.onCanvasSecondary)

    val activeDotColor = when (state.activeProfile) {
        RigProfile.POCKET_SAFE -> palette.acidLime
        RigProfile.DESK_RIG -> palette.iceCyan
        RigProfile.QA_INSPECTOR -> palette.tangerine
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(palette.canvasMid)
                .cornerRadius(999.dp)
                .clickable(actionRunCallback<CycleProfileCircleWidgetAction>())
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 3-Mode Indicator Dots (Pocket • Desk • QA)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RigProfile.entries.forEachIndexed { index, profile ->
                    val isCurrent = state.hasPermission && state.activeProfile == profile
                    Box(
                        modifier = GlanceModifier
                            .size(if (isCurrent) 9.dp else 6.dp)
                            .background(if (isCurrent) activeDotColor else dimDotColor)
                            .cornerRadius(99.dp)
                    ) {}
                    if (index < RigProfile.entries.lastIndex) {
                        Spacer(modifier = GlanceModifier.width(5.dp))
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Text(
                text = if (!state.hasPermission) {
                    context.getString(R.string.widget_circle_setup)
                } else {
                    context.getString(state.activeProfile.shortLabelRes())
                },
                style = TextStyle(
                    color = primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = if (!state.hasPermission) {
                    context.getString(R.string.widget_circle_tap)
                } else {
                    when (state.activeProfile) {
                        RigProfile.POCKET_SAFE -> context.getString(R.string.widget_circle_safe)

                        RigProfile.DESK_RIG -> context.getString(R.string.widget_circle_adb)

                        RigProfile.QA_INSPECTOR -> context.getString(
                            R.string.common_scale_format,
                            state.targetScale.toString()
                        )
                    }
                },
                style = TextStyle(
                    color = secondaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}

class CycleProfileCircleWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = PocketRigKoin.get<PocketRigRepository>(context)
        val state = repo.getCurrentState()
        if (!state.hasPermission) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    context.applicationContext,
                    context.getString(R.string.sys_toast_widget_needs_adb),
                    Toast.LENGTH_SHORT
                ).show()
            }
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            context.startActivity(launchIntent)
            return
        }

        val next = state.activeProfile.nextInCycle()
        repo.applyProfile(next)
        ScaleGuardJobService.schedule(context)
        PocketRigCircleWidget().updateAll(context)
        PocketRigAppWidget().updateAll(context)
        SurfaceSyncNotifier.notifyAll(context)

        Handler(Looper.getMainLooper()).post {
            Toast.makeText(
                context.applicationContext,
                context.getString(R.string.sys_toast_profile_active, context.getString(next.titleRes())),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

class PocketRigCircleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PocketRigCircleWidget()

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

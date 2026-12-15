package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette

/**
 * Handcrafted, cohesive 24dp rounded-stroke vector icon set tailored to Pocket Rig's
 * developer, QA inspector, motion, widget, and Quick Settings controls.
 */
@Suppress("LargeClass")
object RigIcons {

    private val stroke = SolidColor(Color.Black)

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    /** Workstation tab: developer terminal window `>_` */
    val Terminal: ImageVector by lazy {
        icon("Terminal") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Rounded terminal box (3..21, 4..20, r=3)
                moveTo(6f, 4f)
                horizontalLineTo(18f)
                arcTo(3f, 3f, 0f, false, true, 21f, 7f)
                verticalLineTo(17f)
                arcTo(3f, 3f, 0f, false, true, 18f, 20f)
                horizontalLineTo(6f)
                arcTo(3f, 3f, 0f, false, true, 3f, 17f)
                verticalLineTo(7f)
                arcTo(3f, 3f, 0f, false, true, 6f, 4f)
                close()
                // Prompt >
                moveTo(7.5f, 9.2f)
                lineTo(10.8f, 12f)
                lineTo(7.5f, 14.8f)
                // Cursor _
                moveTo(12.8f, 14.8f)
                horizontalLineTo(16.5f)
            }
        }
    }

    val DeviceInfo: ImageVector by lazy {
        icon("DeviceInfo") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 2f)
                horizontalLineTo(16f)
                arcTo(2f, 2f, 0f, false, true, 18f, 4f)
                verticalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 16f, 22f)
                horizontalLineTo(8f)
                arcTo(2f, 2f, 0f, false, true, 6f, 20f)
                verticalLineTo(4f)
                arcTo(2f, 2f, 0f, false, true, 8f, 2f)
                close()
                moveTo(12f, 8f)
                verticalLineTo(8.1f)
                moveTo(12f, 12f)
                verticalLineTo(16f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        icon("Copy") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 17f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 3f, 15f)
                verticalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                horizontalLineTo(15f)
                arcTo(2f, 2f, 0f, false, true, 17f, 5f)
                verticalLineTo(7f)
                moveTo(11f, 7f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 9f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                horizontalLineTo(11f)
                arcTo(2f, 2f, 0f, false, true, 9f, 19f)
                verticalLineTo(9f)
                arcTo(2f, 2f, 0f, false, true, 11f, 7f)
                close()
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        icon("ChevronDown") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    /** Inspector tab: stacked UI overlay layers */
    val Layers: ImageVector by lazy {
        icon("Layers") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(20.5f, 7.6f)
                lineTo(12f, 12.2f)
                lineTo(3.5f, 7.6f)
                close()
                moveTo(3.5f, 12.2f)
                lineTo(12f, 16.8f)
                lineTo(20.5f, 12.2f)
                moveTo(3.5f, 16.4f)
                lineTo(12f, 21f)
                lineTo(20.5f, 16.4f)
            }
        }
    }

    /** Motion tab: animation speed gauge */
    val SpeedGauge: ImageVector by lazy {
        icon("SpeedGauge") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.8f, 18.2f)
                arcTo(8.5f, 8.5f, 0f, true, true, 19.2f, 18.2f)
                moveTo(12f, 14f)
                lineTo(16.2f, 9.6f)
            }
            path(fill = stroke) {
                moveTo(12f, 12.4f)
                arcTo(1.6f, 1.6f, 0f, true, true, 12f, 15.6f)
                arcTo(1.6f, 1.6f, 0f, true, true, 12f, 12.4f)
                close()
            }
        }
    }

    /** Safe & Home: banking-safe shield with checkmark */
    val ShieldCheck: ImageVector by lazy {
        icon("ShieldCheck") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.8f)
                lineTo(19.2f, 5.6f)
                verticalLineTo(11.4f)
                curveTo(19.2f, 16.1f, 16.1f, 19.8f, 12f, 21.3f)
                curveTo(7.9f, 19.8f, 4.8f, 16.1f, 4.8f, 11.4f)
                verticalLineTo(5.6f)
                close()
                moveTo(8.8f, 12.1f)
                lineTo(11f, 14.3f)
                lineTo(15.4f, 9.8f)
            }
        }
    }

    /** Return to Pocket Safe on USB Unplug: shield with lock keyhole */
    val ShieldLock: ImageVector by lazy {
        icon("ShieldLock") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.8f)
                lineTo(19.2f, 5.6f)
                verticalLineTo(11.4f)
                curveTo(19.2f, 16.1f, 16.1f, 19.8f, 12f, 21.3f)
                curveTo(7.9f, 19.8f, 4.8f, 16.1f, 4.8f, 11.4f)
                verticalLineTo(5.6f)
                close()
                moveTo(12f, 12.4f)
                verticalLineTo(15.2f)
            }
            path(fill = stroke) {
                moveTo(12f, 9.4f)
                arcTo(1.6f, 1.6f, 0f, true, true, 12f, 12.6f)
                arcTo(1.6f, 1.6f, 0f, true, true, 12f, 9.4f)
                close()
            }
        }
    }

    /** Developer Options: code brackets `</>` */
    val Code: ImageVector by lazy {
        icon("Code") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 7.8f)
                lineTo(3.5f, 12f)
                lineTo(8f, 16.2f)
                moveTo(16f, 7.8f)
                lineTo(20.5f, 12f)
                lineTo(16f, 16.2f)
                moveTo(13.6f, 5.5f)
                lineTo(10.4f, 18.5f)
            }
        }
    }

    /** USB Debugging (ADB): USB trident */
    val Usb: ImageVector by lazy {
        icon("Usb") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Main stem
                moveTo(12f, 17.8f)
                verticalLineTo(4.5f)
                // Top arrow
                moveTo(9.5f, 7f)
                lineTo(12f, 4.2f)
                lineTo(14.5f, 7f)
                // Left branch
                moveTo(12f, 15.2f)
                lineTo(7.2f, 12.2f)
                verticalLineTo(9.8f)
                // Right branch
                moveTo(12f, 13.2f)
                lineTo(16.8f, 10.6f)
                verticalLineTo(8.8f)
            }
            // Bottom node + left dot + right square
            path(fill = stroke) {
                // Bottom circle
                moveTo(12f, 17.5f)
                arcTo(2.1f, 2.1f, 0f, true, true, 12f, 21.7f)
                arcTo(2.1f, 2.1f, 0f, true, true, 12f, 17.5f)
                close()
                // Left circle
                moveTo(7.2f, 7.3f)
                arcTo(1.6f, 1.6f, 0f, true, true, 7.2f, 10.5f)
                arcTo(1.6f, 1.6f, 0f, true, true, 7.2f, 7.3f)
                close()
                // Right square
                moveTo(15.3f, 6.4f)
                horizontalLineTo(18.3f)
                verticalLineTo(9.4f)
                horizontalLineTo(15.3f)
                close()
            }
        }
    }

    /** Wireless Debugging: Wi-Fi arcs */
    val Wifi: ImageVector by lazy {
        icon("Wifi") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.2f, 9.2f)
                curveTo(8.1f, 4.7f, 15.9f, 4.7f, 20.8f, 9.2f)
                moveTo(6.3f, 12.7f)
                curveTo(9.4f, 9.8f, 14.6f, 9.8f, 17.7f, 12.7f)
                moveTo(9.4f, 16.1f)
                curveTo(10.8f, 14.8f, 13.2f, 14.8f, 14.6f, 16.1f)
            }
            path(fill = stroke) {
                moveTo(12f, 17.8f)
                arcTo(1.4f, 1.4f, 0f, true, true, 12f, 20.6f)
                arcTo(1.4f, 1.4f, 0f, true, true, 12f, 17.8f)
                close()
            }
        }
    }

    /** Keep Screen Awake While Charging: lightning bolt */
    val Bolt: ImageVector by lazy {
        icon("Bolt") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13.2f, 2.8f)
                lineTo(5.6f, 13.2f)
                horizontalLineTo(11.6f)
                lineTo(10.8f, 21.2f)
                lineTo(18.4f, 10.8f)
                horizontalLineTo(12.4f)
                close()
            }
        }
    }

    /** Restore ADB & Stay Awake: circular auto-restore arrow */
    val AutoRestore: ImageVector by lazy {
        icon("AutoRestore") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 12f)
                arcTo(7.5f, 7.5f, 0f, true, true, 6.7f, 17.3f)
                moveTo(4.5f, 7.2f)
                verticalLineTo(12f)
                horizontalLineTo(9.2f)
                moveTo(12f, 8.6f)
                verticalLineTo(12.2f)
                lineTo(14.5f, 13.7f)
            }
        }
    }

    /** Add Switcher Widget (4x2): bento widget layout */
    val WidgetGrid: ImageVector by lazy {
        icon("WidgetGrid") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Top 4x2 pill switcher card
                moveTo(5.5f, 4f)
                horizontalLineTo(18.5f)
                arcTo(2f, 2f, 0f, false, true, 20.5f, 6f)
                verticalLineTo(9.5f)
                arcTo(2f, 2f, 0f, false, true, 18.5f, 11.5f)
                horizontalLineTo(5.5f)
                arcTo(2f, 2f, 0f, false, true, 3.5f, 9.5f)
                verticalLineTo(6f)
                arcTo(2f, 2f, 0f, false, true, 5.5f, 4f)
                close()
                // Bottom-left card
                moveTo(5.5f, 14.5f)
                horizontalLineTo(9f)
                arcTo(1.8f, 1.8f, 0f, false, true, 10.8f, 16.3f)
                verticalLineTo(18.2f)
                arcTo(1.8f, 1.8f, 0f, false, true, 9f, 20f)
                horizontalLineTo(5.5f)
                arcTo(1.8f, 1.8f, 0f, false, true, 3.7f, 18.2f)
                verticalLineTo(16.3f)
                arcTo(1.8f, 1.8f, 0f, false, true, 5.5f, 14.5f)
                close()
                // Bottom-right card
                moveTo(15f, 14.5f)
                horizontalLineTo(18.5f)
                arcTo(1.8f, 1.8f, 0f, false, true, 20.3f, 16.3f)
                verticalLineTo(18.2f)
                arcTo(1.8f, 1.8f, 0f, false, true, 18.5f, 20f)
                horizontalLineTo(15f)
                arcTo(1.8f, 1.8f, 0f, false, true, 13.2f, 18.2f)
                verticalLineTo(16.3f)
                arcTo(1.8f, 1.8f, 0f, false, true, 15f, 14.5f)
                close()
            }
        }
    }

    /** Add Minimal Circle Widget (2x2): circular 3-mode widget icon */
    val CircleWidget: ImageVector by lazy {
        icon("CircleWidget") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 12f, 20.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 12f, 3.5f)
                close()
                moveTo(9f, 14.8f)
                horizontalLineTo(15f)
            }
            path(fill = stroke) {
                // Active left dot
                moveTo(8.6f, 9.2f)
                arcTo(1.3f, 1.3f, 0f, true, true, 8.6f, 11.8f)
                arcTo(1.3f, 1.3f, 0f, true, true, 8.6f, 9.2f)
                close()
                // Center dot
                moveTo(12f, 9.5f)
                arcTo(1f, 1f, 0f, true, true, 12f, 11.5f)
                arcTo(1f, 1f, 0f, true, true, 12f, 9.5f)
                close()
                // Right dot
                moveTo(15.4f, 9.5f)
                arcTo(1f, 1f, 0f, true, true, 15.4f, 11.5f)
                arcTo(1f, 1f, 0f, true, true, 15.4f, 9.5f)
                close()
            }
        }
    }

    /** Quick Settings Pocket/Desk Toggle: pill switch tile */
    val QuickTileToggle: ImageVector by lazy {
        icon("QuickTileToggle") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 7f)
                horizontalLineTo(16.5f)
                arcTo(5f, 5f, 0f, false, true, 16.5f, 17f)
                horizontalLineTo(7.5f)
                arcTo(5f, 5f, 0f, false, true, 7.5f, 7f)
                close()
            }
            path(fill = stroke) {
                moveTo(16.2f, 9.6f)
                arcTo(2.4f, 2.4f, 0f, true, true, 16.2f, 14.4f)
                arcTo(2.4f, 2.4f, 0f, true, true, 16.2f, 9.6f)
                close()
            }
        }
    }

    /** Quick Settings Profile Cycle: dual cycle arrows */
    val CycleModes: ImageVector by lazy {
        icon("CycleModes") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.6f, 11f)
                arcTo(7.5f, 7.5f, 0f, false, true, 18.2f, 7.5f)
                moveTo(18.6f, 4.2f)
                verticalLineTo(7.8f)
                horizontalLineTo(15f)
                moveTo(19.4f, 13f)
                arcTo(7.5f, 7.5f, 0f, false, true, 5.8f, 16.5f)
                moveTo(5.4f, 19.8f)
                verticalLineTo(16.2f)
                horizontalLineTo(9f)
            }
        }
    }

    /** Allow Modify System Settings: permission key */
    val PermissionKey: ImageVector by lazy {
        icon("PermissionKey") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.8f, 8.2f)
                arcTo(3.8f, 3.8f, 0f, true, true, 7.8f, 15.8f)
                arcTo(3.8f, 3.8f, 0f, true, true, 7.8f, 8.2f)
                close()
                moveTo(11.6f, 12f)
                horizontalLineTo(20.5f)
                moveTo(17.2f, 12f)
                verticalLineTo(15.2f)
                moveTo(20.2f, 12f)
                verticalLineTo(14.5f)
            }
        }
    }

    /** Show Touch Taps: concentric touch ripples + tap dot */
    val TouchTap: ImageVector by lazy {
        icon("TouchTap") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Outer ripple
                moveTo(12f, 3.8f)
                arcTo(8.2f, 8.2f, 0f, true, true, 12f, 20.2f)
                arcTo(8.2f, 8.2f, 0f, true, true, 12f, 3.8f)
                close()
                // Mid ripple
                moveTo(12f, 7.4f)
                arcTo(4.6f, 4.6f, 0f, true, true, 12f, 16.6f)
                arcTo(4.6f, 4.6f, 0f, true, true, 12f, 7.4f)
                close()
            }
            // Center touch dot
            path(fill = stroke) {
                moveTo(12f, 10.2f)
                arcTo(1.8f, 1.8f, 0f, true, true, 12f, 13.8f)
                arcTo(1.8f, 1.8f, 0f, true, true, 12f, 10.2f)
                close()
            }
        }
    }

    /** Pointer Coordinates Overlay: X/Y crosshair target */
    val Crosshair: ImageVector by lazy {
        icon("Crosshair") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5.5f)
                arcTo(6.5f, 6.5f, 0f, true, true, 12f, 18.5f)
                arcTo(6.5f, 6.5f, 0f, true, true, 12f, 5.5f)
                close()
                moveTo(12f, 2.5f)
                verticalLineTo(5.8f)
                moveTo(12f, 18.2f)
                verticalLineTo(21.5f)
                moveTo(2.5f, 12f)
                horizontalLineTo(5.8f)
                moveTo(18.2f, 12f)
                horizontalLineTo(21.5f)
            }
            path(fill = stroke) {
                moveTo(12f, 10.7f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 13.3f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 10.7f)
                close()
            }
        }
    }

    /** Force Right-to-Left (RTL) Layout: right-aligned lines + leftward arrow */
    val RtlMirror: ImageVector by lazy {
        icon("RtlMirror") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10f, 6f)
                horizontalLineTo(20f)
                moveTo(13.5f, 10.5f)
                horizontalLineTo(20f)
                moveTo(20f, 16.5f)
                horizontalLineTo(4.5f)
                moveTo(8.2f, 12.8f)
                lineTo(4.5f, 16.5f)
                lineTo(8.2f, 20.2f)
            }
        }
    }

    /** Adjust Channels Independently: 3 staggered horizontal sliders */
    val Sliders: ImageVector by lazy {
        icon("Sliders") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Top track + knob at x=9
                moveTo(3.5f, 6f)
                horizontalLineTo(7f)
                moveTo(11f, 6f)
                horizontalLineTo(20.5f)
                moveTo(9f, 4f)
                arcTo(2f, 2f, 0f, true, true, 9f, 8f)
                arcTo(2f, 2f, 0f, true, true, 9f, 4f)
                close()
                // Middle track + knob at x=15
                moveTo(3.5f, 12f)
                horizontalLineTo(13f)
                moveTo(17f, 12f)
                horizontalLineTo(20.5f)
                moveTo(15f, 10f)
                arcTo(2f, 2f, 0f, true, true, 15f, 14f)
                arcTo(2f, 2f, 0f, true, true, 15f, 10f)
                close()
                // Bottom track + knob at x=10
                moveTo(3.5f, 18f)
                horizontalLineTo(8f)
                moveTo(12f, 18f)
                horizontalLineTo(20.5f)
                moveTo(10f, 16f)
                arcTo(2f, 2f, 0f, true, true, 10f, 20f)
                arcTo(2f, 2f, 0f, true, true, 10f, 16f)
                close()
            }
        }
    }

    /** Keep Speed Locked: rounded padlock */
    val Lock: ImageVector by lazy {
        icon("Lock") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 10.5f)
                verticalLineTo(7.8f)
                arcTo(4f, 4f, 0f, false, true, 16f, 7.8f)
                verticalLineTo(10.5f)
                moveTo(6.8f, 10.5f)
                horizontalLineTo(17.2f)
                arcTo(2.2f, 2.2f, 0f, false, true, 19.4f, 12.7f)
                verticalLineTo(18f)
                arcTo(2.2f, 2.2f, 0f, false, true, 17.2f, 20.2f)
                horizontalLineTo(6.8f)
                arcTo(2.2f, 2.2f, 0f, false, true, 4.6f, 18f)
                verticalLineTo(12.7f)
                arcTo(2.2f, 2.2f, 0f, false, true, 6.8f, 10.5f)
                close()
            }
            path(fill = stroke) {
                moveTo(12f, 14f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 16.6f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 14f)
                close()
            }
        }
    }

    /** Dark mode toggle: crisp crescent moon */
    val Moon: ImageVector by lazy {
        icon("Moon") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.2f, 14.4f)
                arcTo(7.8f, 7.8f, 0f, true, true, 9.6f, 3.8f)
                arcTo(6.2f, 6.2f, 0f, false, false, 20.2f, 14.4f)
                close()
            }
        }
    }

    /** Light mode toggle: crisp sun */
    val Sun: ImageVector by lazy {
        icon("Sun") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 8.2f)
                arcTo(3.8f, 3.8f, 0f, true, true, 12f, 15.8f)
                arcTo(3.8f, 3.8f, 0f, true, true, 12f, 8.2f)
                close()
                moveTo(12f, 2.6f)
                verticalLineTo(4.8f)
                moveTo(12f, 19.2f)
                verticalLineTo(21.4f)
                moveTo(2.6f, 12f)
                horizontalLineTo(4.8f)
                moveTo(19.2f, 12f)
                horizontalLineTo(21.4f)
                moveTo(5.3f, 5.3f)
                lineTo(6.9f, 6.9f)
                moveTo(17.1f, 17.1f)
                lineTo(18.7f, 18.7f)
                moveTo(18.7f, 5.3f)
                lineTo(17.1f, 6.9f)
                moveTo(6.9f, 17.1f)
                lineTo(5.3f, 18.7f)
            }
        }
    }

    /** Play preview triangle */
    val Play: ImageVector by lazy {
        icon("Play") {
            path(
                fill = stroke,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(7.5f, 5.4f)
                curveTo(7.5f, 4.4f, 8.6f, 3.8f, 9.5f, 4.3f)
                lineTo(19f, 10.9f)
                curveTo(19.8f, 11.4f, 19.8f, 12.6f, 19f, 13.1f)
                lineTo(9.5f, 19.7f)
                curveTo(8.6f, 20.2f, 7.5f, 19.6f, 7.5f, 18.6f)
                close()
            }
        }
    }

    /** GitHub mark for repository attribution link */
    val GitHub: ImageVector by lazy {
        icon("GitHub") {
            path(
                fill = stroke,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(12f, 2.2f)
                curveTo(6.48f, 2.2f, 2f, 6.68f, 2f, 12.2f)
                curveTo(2f, 16.62f, 4.87f, 20.37f, 8.84f, 21.7f)
                curveTo(9.34f, 21.79f, 9.52f, 21.48f, 9.52f, 21.22f)
                curveTo(9.52f, 20.98f, 9.51f, 20.18f, 9.51f, 19.33f)
                curveTo(7f, 19.79f, 6.35f, 18.72f, 6.15f, 18.16f)
                curveTo(6.04f, 17.87f, 5.55f, 16.98f, 5.12f, 16.74f)
                curveTo(4.77f, 16.55f, 4.27f, 16.09f, 5.11f, 16.08f)
                curveTo(5.9f, 16.07f, 6.46f, 16.81f, 6.65f, 17.11f)
                curveTo(7.55f, 18.63f, 8.99f, 18.2f, 9.56f, 17.94f)
                curveTo(9.65f, 17.29f, 9.91f, 16.85f, 10.2f, 16.6f)
                curveTo(7.98f, 16.35f, 5.65f, 15.49f, 5.65f, 11.66f)
                curveTo(5.65f, 10.57f, 6.04f, 9.67f, 6.68f, 8.97f)
                curveTo(6.58f, 8.72f, 6.23f, 7.69f, 6.78f, 6.31f)
                curveTo(6.78f, 6.31f, 7.62f, 6.04f, 9.53f, 7.33f)
                curveTo(10.33f, 7.11f, 11.18f, 7f, 12.03f, 7f)
                curveTo(12.88f, 7f, 13.73f, 7.11f, 14.53f, 7.33f)
                curveTo(16.44f, 6.03f, 17.28f, 6.31f, 17.28f, 6.31f)
                curveTo(17.83f, 7.69f, 17.48f, 8.72f, 17.38f, 8.97f)
                curveTo(18.02f, 9.67f, 18.41f, 10.56f, 18.41f, 11.66f)
                curveTo(18.41f, 15.5f, 16.07f, 16.35f, 13.84f, 16.6f)
                curveTo(14.2f, 16.91f, 14.52f, 17.51f, 14.52f, 18.45f)
                curveTo(14.52f, 19.79f, 14.51f, 20.87f, 14.51f, 21.22f)
                curveTo(14.51f, 21.49f, 14.69f, 21.81f, 15.2f, 21.7f)
                curveTo(19.14f, 20.36f, 22f, 16.61f, 22f, 12.2f)
                curveTo(22f, 6.68f, 17.52f, 2.2f, 12f, 2.2f)
                close()
            }
        }
    }

    /** External link diagonal arrow */
    val ArrowUpRight: ImageVector by lazy {
        icon("ArrowUpRight") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 17f)
                lineTo(17f, 7f)
                moveTo(9f, 7f)
                horizontalLineTo(17f)
                verticalLineTo(15f)
            }
        }
    }

    /** In-app update download arrow into rounded tray */
    val Download: ImageVector by lazy {
        icon("Download") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                verticalLineTo(14.5f)
                moveTo(7.8f, 10.6f)
                lineTo(12f, 14.8f)
                lineTo(16.2f, 10.6f)
                moveTo(4.5f, 16.5f)
                verticalLineTo(18f)
                arcTo(2f, 2f, 0f, false, false, 6.5f, 20f)
                horizontalLineTo(17.5f)
                arcTo(2f, 2f, 0f, false, false, 19.5f, 18f)
                verticalLineTo(16.5f)
            }
        }
    }

    /** Check for updates circular refresh arrow */
    val UpdateRefresh: ImageVector by lazy {
        icon("UpdateRefresh") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.2f, 12f)
                arcTo(7.2f, 7.2f, 0f, true, true, 16.8f, 6.6f)
                moveTo(17.2f, 3.6f)
                verticalLineTo(7f)
                horizontalLineTo(13.8f)
            }
        }
    }

    /** Don't Keep Activities: app window frame with destroy X */
    val ActivityDestroy: ImageVector by lazy {
        icon("ActivityDestroy") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 4f)
                horizontalLineTo(18f)
                arcTo(3f, 3f, 0f, false, true, 21f, 7f)
                verticalLineTo(17f)
                arcTo(3f, 3f, 0f, false, true, 18f, 20f)
                horizontalLineTo(6f)
                arcTo(3f, 3f, 0f, false, true, 3f, 17f)
                verticalLineTo(7f)
                arcTo(3f, 3f, 0f, false, true, 6f, 4f)
                close()
                moveTo(9.2f, 9.2f)
                lineTo(14.8f, 14.8f)
                moveTo(14.8f, 9.2f)
                lineTo(9.2f, 14.8f)
            }
        }
    }

    /** Show Background ANRs: rounded clock/alert ring with exclamation mark */
    val AnrAlert: ImageVector by lazy {
        icon("AnrAlert") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 12f, 20.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 12f, 3.5f)
                close()
                moveTo(12f, 8.2f)
                verticalLineTo(12.6f)
            }
            path(fill = stroke) {
                moveTo(12f, 15.1f)
                arcTo(1.25f, 1.25f, 0f, true, true, 12f, 17.6f)
                arcTo(1.25f, 1.25f, 0f, true, true, 12f, 15.1f)
                close()
            }
        }
    }

    /** Color Vision Simulator: clean eye silhouette with iris circle */
    val EyeVision: ImageVector by lazy {
        icon("EyeVision") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.5f, 12f)
                curveTo(4.8f, 7.6f, 8.2f, 5.5f, 12f, 5.5f)
                curveTo(15.8f, 5.5f, 19.2f, 7.6f, 21.5f, 12f)
                curveTo(19.2f, 16.4f, 15.8f, 18.5f, 12f, 18.5f)
                curveTo(8.2f, 18.5f, 4.8f, 16.4f, 2.5f, 12f)
                close()
                moveTo(12f, 9f)
                arcTo(3f, 3f, 0f, true, true, 12f, 15f)
                arcTo(3f, 3f, 0f, true, true, 12f, 9f)
                close()
            }
        }
    }

    /** Bold Text: strong typographic B glyph */
    val BoldText: ImageVector by lazy {
        icon("BoldText") {
            path(
                stroke = stroke,
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 4.5f)
                verticalLineTo(19.5f)
                moveTo(7f, 4.5f)
                horizontalLineTo(13.2f)
                arcTo(3.6f, 3.6f, 0f, false, true, 13.2f, 11.7f)
                horizontalLineTo(7f)
                moveTo(7f, 11.7f)
                horizontalLineTo(14.2f)
                arcTo(3.9f, 3.9f, 0f, false, true, 14.2f, 19.5f)
                horizontalLineTo(7f)
            }
        }
    }

    /** High-Contrast Text: split contrast circle */
    val ContrastText: ImageVector by lazy {
        icon("ContrastText") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 12f, 20.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 12f, 3.5f)
                close()
            }
            path(fill = stroke) {
                moveTo(12f, 4.2f)
                arcTo(7.8f, 7.8f, 0f, false, true, 12f, 19.8f)
                close()
            }
        }
    }

    /** Offline / Timeout Simulator: Wi-Fi arcs crossed out with a diagonal slash */
    val NetworkOffline: ImageVector by lazy {
        icon("NetworkOffline") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Slash from top-left to bottom-right
                moveTo(3f, 3f)
                lineTo(21f, 21f)
                // Outer arc right segment
                moveTo(12f, 5.5f)
                curveTo(15.4f, 5.5f, 18.5f, 6.8f, 20.8f, 9f)
                // Outer arc left segment
                moveTo(3.2f, 9f)
                curveTo(4.3f, 7.9f, 5.7f, 7.1f, 7.2f, 6.5f)
                // Middle arc right segment
                moveTo(14.5f, 10.6f)
                curveTo(15.8f, 11.1f, 17f, 11.8f, 18f, 12.8f)
                // Middle arc left segment
                moveTo(6f, 12.8f)
                curveTo(7.2f, 11.6f, 8.7f, 10.8f, 10.4f, 10.5f)
                // Inner arc
                moveTo(9f, 16.2f)
                curveTo(10.6f, 14.8f, 13.4f, 14.8f, 15f, 16.2f)
            }
            path(fill = stroke) {
                moveTo(12f, 18.4f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 21f)
                arcTo(1.3f, 1.3f, 0f, true, true, 12f, 18.4f)
                close()
            }
        }
    }

    /** Target Apps picker: 2x2 rounded app tiles */
    val TargetApps: ImageVector by lazy {
        icon("TargetApps") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Top-left tile
                moveTo(5.5f, 4f)
                horizontalLineTo(9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 10.5f, 5.5f)
                verticalLineTo(9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 9f, 10.5f)
                horizontalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4f, 9f)
                verticalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 5.5f, 4f)
                close()
                // Top-right tile
                moveTo(15f, 4f)
                horizontalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20f, 5.5f)
                verticalLineTo(9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18.5f, 10.5f)
                horizontalLineTo(15f)
                arcTo(1.5f, 1.5f, 0f, false, true, 13.5f, 9f)
                verticalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 15f, 4f)
                close()
                // Bottom-left tile
                moveTo(5.5f, 13.5f)
                horizontalLineTo(9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 10.5f, 15f)
                verticalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 9f, 20f)
                horizontalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4f, 18.5f)
                verticalLineTo(15f)
                arcTo(1.5f, 1.5f, 0f, false, true, 5.5f, 13.5f)
                close()
                // Bottom-right check mark
                moveTo(13.8f, 16.8f)
                lineTo(15.8f, 18.8f)
                lineTo(20f, 14.5f)
            }
        }
    }

    /** Search magnifying glass */
    val Search: ImageVector by lazy {
        icon("Search") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 4.5f)
                arcTo(6.5f, 6.5f, 0f, true, true, 11f, 17.5f)
                arcTo(6.5f, 6.5f, 0f, true, true, 11f, 4.5f)
                close()
                moveTo(15.8f, 15.8f)
                lineTo(20f, 20f)
            }
        }
    }

    /** Clear / Close X mark */
    val Close: ImageVector by lazy {
        icon("Close") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    /** Notification bell */
    val Bell: ImageVector by lazy {
        icon("Bell") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 15.5f)
                verticalLineTo(10f)
                arcTo(6f, 6f, 0f, false, false, 6f, 10f)
                verticalLineTo(15.5f)
                lineTo(4.5f, 17.5f)
                horizontalLineTo(19.5f)
                close()
                moveTo(10f, 20f)
                arcTo(2.2f, 2.2f, 0f, false, false, 14f, 20f)
            }
        }
    }

    /** Add Network QA Widget (4x2): rounded widget card with signal bars & mode pill */
    val NetworkWidget: ImageVector by lazy {
        icon("NetworkWidget") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Outer 4x2 widget card frame
                moveTo(5.5f, 4.5f)
                horizontalLineTo(18.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 21f, 7f)
                verticalLineTo(17f)
                arcTo(2.5f, 2.5f, 0f, false, true, 18.5f, 19.5f)
                horizontalLineTo(5.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 3f, 17f)
                verticalLineTo(7f)
                arcTo(2.5f, 2.5f, 0f, false, true, 5.5f, 4.5f)
                close()
                // Bottom 5-mode pill track line
                moveTo(6.5f, 15.5f)
                horizontalLineTo(17.5f)
                // Signal bars inside top deck
                moveTo(7.5f, 11.5f)
                verticalLineTo(10.2f)
                moveTo(11f, 11.5f)
                verticalLineTo(8.8f)
                moveTo(14.5f, 11.5f)
                verticalLineTo(7.8f)
            }
            path(fill = stroke) {
                // Active status indicator dot
                moveTo(17.5f, 8.2f)
                arcTo(1.2f, 1.2f, 0f, true, true, 17.5f, 10.6f)
                arcTo(1.2f, 1.2f, 0f, true, true, 17.5f, 8.2f)
                close()
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 420, name = "RigIcons · Full 24dp Catalog")
@Composable
private fun RigIconsCatalogPreview() {
    val allIcons = listOf(
        "Terminal" to RigIcons.Terminal,
        "DeviceInfo" to RigIcons.DeviceInfo,
        "Copy" to RigIcons.Copy,
        "ChevronDown" to RigIcons.ChevronDown,
        "Layers" to RigIcons.Layers,
        "SpeedGauge" to RigIcons.SpeedGauge,
        "ShieldCheck" to RigIcons.ShieldCheck,
        "ShieldLock" to RigIcons.ShieldLock,
        "Code" to RigIcons.Code,
        "Usb" to RigIcons.Usb,
        "Wifi" to RigIcons.Wifi,
        "Bolt" to RigIcons.Bolt,
        "AutoRestore" to RigIcons.AutoRestore,
        "WidgetGrid" to RigIcons.WidgetGrid,
        "CircleWidget" to RigIcons.CircleWidget,
        "QuickTile" to RigIcons.QuickTileToggle,
        "CycleModes" to RigIcons.CycleModes,
        "PermKey" to RigIcons.PermissionKey,
        "TouchTap" to RigIcons.TouchTap,
        "Crosshair" to RigIcons.Crosshair,
        "RtlMirror" to RigIcons.RtlMirror,
        "Sliders" to RigIcons.Sliders,
        "Lock" to RigIcons.Lock,
        "Moon" to RigIcons.Moon,
        "Sun" to RigIcons.Sun,
        "Play" to RigIcons.Play,
        "GitHub" to RigIcons.GitHub,
        "ArrowUpRight" to RigIcons.ArrowUpRight,
        "Download" to RigIcons.Download,
        "Update" to RigIcons.UpdateRefresh,
        "Destroy" to RigIcons.ActivityDestroy,
        "AnrAlert" to RigIcons.AnrAlert,
        "EyeVision" to RigIcons.EyeVision,
        "BoldText" to RigIcons.BoldText,
        "Contrast" to RigIcons.ContrastText,
        "NetOffline" to RigIcons.NetworkOffline,
        "TargetApps" to RigIcons.TargetApps,
        "Search" to RigIcons.Search,
        "Close" to RigIcons.Close,
        "Bell" to RigIcons.Bell,
        "NetWidget" to RigIcons.NetworkWidget
    )

    ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
        val palette = LocalRigPalette.current
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            allIcons.chunked(5).forEach { rowIcons ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowIcons.forEach { (name, vector) ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(palette.controlIconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = vector,
                                    contentDescription = name,
                                    tint = palette.onCanvasPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onCanvasSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    repeat(5 - rowIcons.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

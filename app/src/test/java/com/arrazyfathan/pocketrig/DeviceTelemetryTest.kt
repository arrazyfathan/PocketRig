package com.arrazyfathan.pocketrig

import com.arrazyfathan.pocketrig.domain.model.DeviceTelemetry
import com.arrazyfathan.pocketrig.domain.model.DisplayDensityBucket
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.WindowWidthClass
import com.arrazyfathan.pocketrig.presentation.util.UiText
import com.arrazyfathan.pocketrig.presentation.util.displayText
import com.arrazyfathan.pocketrig.presentation.util.formatDeviceTelemetryMarkdown
import com.arrazyfathan.pocketrig.presentation.util.qaTelemetryText
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceTelemetryTest {
    private val telemetry = DeviceTelemetry(
        deviceModel = "Google Pixel 10",
        androidRelease = "17",
        apiLevel = 37,
        widthDp = 412,
        heightDp = 915,
        smallestWidthDp = 400,
        densityDpi = 420,
        refreshRateHz = 120f
    )

    @Test
    fun `width class changes at 600 and 840 dp`() {
        assertEquals(WindowWidthClass.COMPACT, WindowWidthClass.fromWidthDp(599))
        assertEquals(WindowWidthClass.MEDIUM, WindowWidthClass.fromWidthDp(600))
        assertEquals(WindowWidthClass.MEDIUM, WindowWidthClass.fromWidthDp(839))
        assertEquals(WindowWidthClass.EXPANDED, WindowWidthClass.fromWidthDp(840))
    }

    @Test
    fun `density maps to the closest standard bucket with ties going up`() {
        val cases = mapOf(
            120 to DisplayDensityBucket.MDPI,
            199 to DisplayDensityBucket.MDPI,
            200 to DisplayDensityBucket.HDPI,
            279 to DisplayDensityBucket.HDPI,
            280 to DisplayDensityBucket.XHDPI,
            399 to DisplayDensityBucket.XHDPI,
            400 to DisplayDensityBucket.XXHDPI,
            420 to DisplayDensityBucket.XXHDPI,
            559 to DisplayDensityBucket.XXHDPI,
            560 to DisplayDensityBucket.XXXHDPI,
            640 to DisplayDensityBucket.XXXHDPI
        )
        cases.forEach { (dpi, bucket) ->
            assertEquals("densityDpi = $dpi", bucket, DisplayDensityBucket.fromDensityDpi(dpi))
        }
    }

    @Test
    fun `Markdown includes all four lines and live QA animation scale`() {
        val rig = RigState(
            fontScale = 1.3000001f,
            isBoldTextEnabled = true,
            isHighContrastTextEnabled = true,
            colorVisionMode = RigColorVisionMode.DEUTERANOMALY,
            isForceRtlEnabled = false,
            targetScale = 0.5f,
            windowAnimationScale = 2.0f,
            transitionAnimationScale = 2.0f,
            animatorDurationScale = 2.0f,
            isDontKeepActivitiesEnabled = true
        )

        assertEquals(
            UiText.StringResource(
                R.string.device_telemetry_markdown,
                UiText.StringResource(R.string.device_telemetry_device_value, "Google Pixel 10", "17", 37),
                UiText.StringResource(
                    R.string.device_telemetry_viewport_markdown,
                    412,
                    915,
                    400,
                    UiText.StringResource(R.string.device_telemetry_compact)
                ),
                UiText.StringResource(
                    R.string.device_telemetry_display_markdown,
                    420,
                    "xxhdpi",
                    UiText.StringResource(R.string.device_telemetry_refresh_rate, "120")
                ),
                UiText.StringResource(
                    R.string.device_telemetry_qa_value,
                    "1.3",
                    UiText.StringResource(R.string.common_on),
                    UiText.StringResource(R.string.common_on),
                    UiText.StringResource(R.string.vision_mode_deutan),
                    UiText.StringResource(R.string.common_off),
                    "2.0x",
                    UiText.StringResource(R.string.common_on)
                )
            ),
            formatDeviceTelemetryMarkdown(telemetry, rig)
        )
    }

    @Test
    fun `QA telemetry reports per-channel animation scales when channels differ`() {
        val rig = RigState(
            fontScale = 1.0f,
            windowAnimationScale = 0.5f,
            transitionAnimationScale = 1.0f,
            animatorDurationScale = 2.0f
        )

        assertEquals(
            UiText.StringResource(
                R.string.device_telemetry_qa_value,
                "1.0",
                UiText.StringResource(R.string.common_off),
                UiText.StringResource(R.string.common_off),
                UiText.StringResource(R.string.vision_mode_off),
                UiText.StringResource(R.string.common_off),
                "0.5x/1.0x/2.0x",
                UiText.StringResource(R.string.common_off)
            ),
            rig.qaTelemetryText()
        )
    }

    @Test
    fun `display formatting preserves fractional refresh rates and handles missing data`() {
        assertEquals(
            UiText.StringResource(
                R.string.device_telemetry_display_value,
                420,
                "xxhdpi",
                UiText.StringResource(R.string.device_telemetry_refresh_rate, "59.94")
            ),
            telemetry.copy(refreshRateHz = 59.94006f).displayText()
        )
        assertEquals(
            UiText.StringResource(
                R.string.device_telemetry_display_value,
                420,
                "xxhdpi",
                UiText.StringResource(R.string.device_telemetry_refresh_unavailable)
            ),
            telemetry.copy(refreshRateHz = null).displayText()
        )
    }
}

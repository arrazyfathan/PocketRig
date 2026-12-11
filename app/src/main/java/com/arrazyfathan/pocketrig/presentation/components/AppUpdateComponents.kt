package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.AppUpdateDownloadState
import com.arrazyfathan.pocketrig.domain.model.AppUpdateError
import com.arrazyfathan.pocketrig.domain.model.AppUpdateInfo
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveSheetMaxWidth
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.theme.RigDarkSheetBg
import com.arrazyfathan.pocketrig.presentation.theme.RigInkBase
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusWarning
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusWarningSoftText
import com.arrazyfathan.pocketrig.presentation.util.formatByteCount
import com.arrazyfathan.pocketrig.presentation.util.messageRes
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape

/**
 * Compact top update banner displayed in the home feed after the user dismisses the
 * Update Bottom Sheet (and also displays live progress if a download continues in the background).
 */
@Composable
fun MinimalUpdateBanner(
    update: AppUpdateInfo,
    downloadState: AppUpdateDownloadState,
    onOpenSheet: () -> Unit,
    onInstallNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val isDownloading = downloadState is AppUpdateDownloadState.Downloading
    val isVerifying = downloadState is AppUpdateDownloadState.Verifying
    val isReady = downloadState is AppUpdateDownloadState.ReadyToInstall

    val subtitle = when (downloadState) {
        is AppUpdateDownloadState.Downloading -> {
            val pct = downloadState.percent ?: 0
            stringResource(R.string.update_banner_downloading_subtitle, update.versionName, pct)
        }

        AppUpdateDownloadState.Verifying -> {
            stringResource(R.string.update_banner_verifying_subtitle, update.versionName)
        }

        is AppUpdateDownloadState.ReadyToInstall -> {
            stringResource(R.string.update_banner_ready_subtitle, update.versionName)
        }

        is AppUpdateDownloadState.Failed -> {
            stringResource(downloadState.error.messageRes())
        }

        AppUpdateDownloadState.Idle -> {
            stringResource(R.string.update_banner_subtitle)
        }
    }

    val actionLabel = when {
        isReady -> stringResource(R.string.update_banner_action_install)
        isDownloading || isVerifying -> stringResource(R.string.update_banner_action_view)
        else -> stringResource(R.string.update_banner_action_update)
    }

    val badgeBg = if (isReady) palette.acidLime else palette.primaryAccent
    val badgeIconTint = if (isReady) RigInkBase else palette.onPrimaryAccent

    GoCobaltGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (isReady) onInstallNow() else onOpenSheet()
            },
        shape = ContinuousRoundedCornerShape(26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isReady) RigIcons.ShieldCheck else RigIcons.Download,
                        contentDescription = null,
                        tint = badgeIconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.update_banner_title, update.versionName),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = palette.onCanvasPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = if (isDownloading || isVerifying) {
                            MonoTelemetryStyle
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = palette.onCanvasSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (palette.isLightCanvas) palette.primaryAccent else Color.White)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = if (palette.isLightCanvas) Color.White else palette.sheetInk
                    )
                }
            }

            if (downloadState is AppUpdateDownloadState.Downloading) {
                UpdateProgressTrack(
                    progress = downloadState.progress,
                    activeColor = if (palette.isLightCanvas) palette.primaryAccent else palette.acidLime,
                    trackColor = palette.onCanvasPrimary.copy(alpha = 0.16f)
                )
            } else if (isVerifying) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (palette.isLightCanvas) palette.primaryAccent else palette.acidLime,
                    trackColor = palette.onCanvasPrimary.copy(alpha = 0.16f)
                )
            }
        }
    }
}

/**
 * Modal Bottom Sheet presenting release details, direct in-app APK download progress,
 * SHA-256 verification status, and automatic system package installation.
 */
@Composable
fun AppUpdateBottomSheet(
    currentVersionName: String,
    update: AppUpdateInfo,
    downloadState: AppUpdateDownloadState,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = RigAdaptiveSheetMaxWidth,
        containerColor = RigDarkSheetBg,
        contentColor = Color.White,
        shape = ContinuousRoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        AppUpdateSheetContent(
            currentVersionName = currentVersionName,
            update = update,
            downloadState = downloadState,
            onStartDownload = onStartDownload,
            onCancelDownload = onCancelDownload,
            onInstallNow = onInstallNow,
            onDismiss = onDismiss
        )
    }
}

@Composable
internal fun AppUpdateSheetContent(
    currentVersionName: String,
    update: AppUpdateInfo,
    downloadState: AppUpdateDownloadState,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRigPalette.current
    val formattedNotes = remember(update.releaseNotes) { formatReleaseNotes(update.releaseNotes) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        UpdateSheetHeader(
            currentVersionName = currentVersionName,
            update = update,
            accentColor = palette.primaryAccent,
            onAccentColor = palette.onPrimaryAccent
        )

        // Release Notes Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ContinuousRoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.10f),
                    shape = ContinuousRoundedCornerShape(20.dp)
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.update_sheet_whats_new),
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = Color.White.copy(alpha = 0.72f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = formattedNotes.ifEmpty { stringResource(R.string.update_sheet_no_notes) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }

        // Live Progress / Status Card
        UpdateDownloadStatusSection(
            downloadState = downloadState,
            accentColor = palette.primaryAccent,
            successColor = palette.acidLime
        )

        // Action Buttons
        UpdateSheetActionRow(
            downloadState = downloadState,
            accentColor = palette.primaryAccent,
            onAccentColor = palette.onPrimaryAccent,
            onStartDownload = onStartDownload,
            onCancelDownload = onCancelDownload,
            onInstallNow = onInstallNow,
            onDismiss = onDismiss
        )

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun UpdateSheetHeader(
    currentVersionName: String,
    update: AppUpdateInfo,
    accentColor: Color,
    onAccentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(ContinuousRoundedCornerShape(14.dp))
                .background(accentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = RigIcons.Download,
                contentDescription = null,
                tint = onAccentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.update_sheet_title),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = Color.White
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.update_sheet_version_transition,
                            currentVersionName,
                            update.versionName
                        ),
                        style = MonoTelemetryStyle,
                        color = Color.White
                    )
                }
                if (update.apkSizeBytes > 0L) {
                    Text(
                        text = formatByteCount(update.apkSizeBytes),
                        style = MonoTelemetryStyle,
                        color = Color.White.copy(alpha = 0.62f)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateDownloadStatusSection(
    downloadState: AppUpdateDownloadState,
    accentColor: Color,
    successColor: Color
) {
    when (downloadState) {
        AppUpdateDownloadState.Idle -> Unit

        is AppUpdateDownloadState.Downloading -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ContinuousRoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.update_sheet_downloading_title),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = Color.White
                    )
                    downloadState.percent?.let { pct ->
                        Text(
                            text = stringResource(R.string.update_sheet_downloading_percent, pct),
                            style = MonoTelemetryStyle,
                            color = Color.White
                        )
                    }
                }

                UpdateProgressTrack(
                    progress = downloadState.progress,
                    activeColor = accentColor,
                    trackColor = Color.White.copy(alpha = 0.16f)
                )

                val byteReadout = if (downloadState.totalBytes > 0L) {
                    stringResource(
                        R.string.update_sheet_downloading_bytes,
                        formatByteCount(downloadState.bytesDownloaded),
                        formatByteCount(downloadState.totalBytes)
                    )
                } else {
                    stringResource(
                        R.string.update_sheet_downloading_size_only,
                        formatByteCount(downloadState.bytesDownloaded)
                    )
                }
                Text(
                    text = byteReadout,
                    style = MonoTelemetryStyle,
                    color = Color.White.copy(alpha = 0.66f)
                )
            }
        }

        AppUpdateDownloadState.Verifying -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ContinuousRoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.update_sheet_verifying),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = Color.White
                )
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = accentColor,
                    trackColor = Color.White.copy(alpha = 0.16f)
                )
            }
        }

        is AppUpdateDownloadState.ReadyToInstall -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ContinuousRoundedCornerShape(18.dp))
                    .background(successColor.copy(alpha = 0.14f))
                    .border(
                        width = 1.dp,
                        color = successColor.copy(alpha = 0.35f),
                        shape = ContinuousRoundedCornerShape(18.dp)
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = RigIcons.ShieldCheck,
                    contentDescription = null,
                    tint = successColor,
                    modifier = Modifier.size(20.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.update_sheet_ready_title),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.update_sheet_ready_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }

        is AppUpdateDownloadState.Failed -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ContinuousRoundedCornerShape(16.dp))
                    .background(RigStatusWarning.copy(alpha = 0.18f))
                    .border(
                        width = 1.dp,
                        color = RigStatusWarning.copy(alpha = 0.40f),
                        shape = ContinuousRoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = stringResource(downloadState.error.messageRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RigStatusWarningSoftText
                )
            }
        }
    }
}

@Composable
private fun UpdateSheetActionRow(
    downloadState: AppUpdateDownloadState,
    accentColor: Color,
    onAccentColor: Color,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (downloadState) {
            is AppUpdateDownloadState.Downloading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(onClick = onCancelDownload)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.common_cancel),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(accentColor)
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.update_sheet_later),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = onAccentColor
                    )
                }
            }

            AppUpdateDownloadState.Verifying -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.update_sheet_later),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = Color.White
                    )
                }
            }

            is AppUpdateDownloadState.ReadyToInstall -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.update_sheet_later),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1.5f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(accentColor)
                        .clickable(onClick = onInstallNow)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.update_sheet_install_now),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = onAccentColor
                    )
                }
            }

            is AppUpdateDownloadState.Failed,
            AppUpdateDownloadState.Idle -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.update_sheet_later),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = Color.White
                    )
                }

                val primaryLabelRes = if (downloadState is AppUpdateDownloadState.Failed) {
                    R.string.update_sheet_retry
                } else {
                    R.string.update_sheet_download_install
                }
                Box(
                    modifier = Modifier
                        .weight(1.5f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(accentColor)
                        .clickable(onClick = onStartDownload)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(primaryLabelRes),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = onAccentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateProgressTrack(
    progress: Float?,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    if (progress != null) {
        val animatedProgress by animateFloatAsState(
            targetValue = progress.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
            label = "updateDownloadProgress"
        )
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = activeColor,
            trackColor = trackColor
        )
    } else {
        LinearProgressIndicator(
            modifier = modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = activeColor,
            trackColor = trackColor
        )
    }
}

private fun formatReleaseNotes(rawMarkdown: String): String = rawMarkdown
    .lineSequence()
    .map { line ->
        line.trim()
            .replace(Regex("^#{1,6}\\s+"), "")
            .replace(Regex("^[-*]\\s+"), "• ")
            .replace("**", "")
            .replace("`", "")
    }
    .filter { it.isNotEmpty() && !it.startsWith("<!--") }
    .joinToString("\n")

private val PreviewAppUpdateInfo = AppUpdateInfo(
    versionName = "2.1.0",
    tagName = "v2.1.0",
    releaseTitle = "Pocket Rig v2.1.0",
    releaseNotes = """
        ## Highlights
        - Added per-app network throttling profiles with jitter & packet loss
        - Refined Liquid Glass & Material surface presets
        - Fixed Quick Settings tile subtitle contrast on Android 16
    """.trimIndent(),
    apkDownloadUrl = "https://example.com/PocketRig-v2.1.0.apk",
    apkFileName = "PocketRig-v2.1.0.apk",
    apkSizeBytes = 6_840_320L
)

@Preview(showBackground = true, name = "Update Banner · States")
@Composable
private fun MinimalUpdateBannerStatesPreview() {
    Column {
        ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MinimalUpdateBanner(
                    update = PreviewAppUpdateInfo,
                    downloadState = AppUpdateDownloadState.Idle,
                    onOpenSheet = {},
                    onInstallNow = {}
                )
                MinimalUpdateBanner(
                    update = PreviewAppUpdateInfo,
                    downloadState = AppUpdateDownloadState.Downloading(
                        bytesDownloaded = 4_240_998L,
                        totalBytes = 6_840_320L
                    ),
                    onOpenSheet = {},
                    onInstallNow = {}
                )
            }
        }
        ComponentPreviewCanvas(colorTheme = RigColorTheme.CERAMIC) {
            MinimalUpdateBanner(
                update = PreviewAppUpdateInfo,
                downloadState = AppUpdateDownloadState.ReadyToInstall("/cache/PocketRig-v2.1.0.apk"),
                onOpenSheet = {},
                onInstallNow = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "Update Sheet · Idle")
@Composable
private fun AppUpdateSheetIdlePreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.COBALT) {
        AppUpdateSheetContent(
            currentVersionName = "2.0.0",
            update = PreviewAppUpdateInfo,
            downloadState = AppUpdateDownloadState.Idle,
            onStartDownload = {},
            onCancelDownload = {},
            onInstallNow = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "Update Sheet · Downloading")
@Composable
private fun AppUpdateSheetDownloadingPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.COBALT) {
        AppUpdateSheetContent(
            currentVersionName = "2.0.0",
            update = PreviewAppUpdateInfo,
            downloadState = AppUpdateDownloadState.Downloading(
                bytesDownloaded = 4_240_998L,
                totalBytes = 6_840_320L
            ),
            onStartDownload = {},
            onCancelDownload = {},
            onInstallNow = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "Update Sheet · Ready to Install")
@Composable
private fun AppUpdateSheetReadyPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.EMERALD) {
        AppUpdateSheetContent(
            currentVersionName = "2.0.0",
            update = PreviewAppUpdateInfo,
            downloadState = AppUpdateDownloadState.ReadyToInstall("/cache/PocketRig-v2.1.0.apk"),
            onStartDownload = {},
            onCancelDownload = {},
            onInstallNow = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "Update Sheet · Failed")
@Composable
private fun AppUpdateSheetFailedPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.OBSIDIAN) {
        AppUpdateSheetContent(
            currentVersionName = "2.0.0",
            update = PreviewAppUpdateInfo,
            downloadState = AppUpdateDownloadState.Failed(AppUpdateError.CHECKSUM_MISMATCH),
            onStartDownload = {},
            onCancelDownload = {},
            onInstallNow = {},
            onDismiss = {}
        )
    }
}

package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.TargetAppInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.LocalRigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveSheetMaxWidth
import com.arrazyfathan.pocketrig.presentation.adaptive.RigLayoutMode
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.theme.RigDarkSheetBg
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusAmber
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusAmberText
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Bottom sheet for choosing one or more launchable apps to isolate in Pocket Rig's
 * Per-App Offline / Timeout Simulator. Pins recently tested apps at the top and highlights
 * debuggable builds.
 */
@Composable
fun TargetAppPickerBottomSheet(
    installedApps: List<TargetAppInfo>,
    selectedPackages: Set<String>,
    recentPackages: List<String>,
    isLoading: Boolean,
    onTogglePackage: (String) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = RigAdaptiveSheetMaxWidth,
        containerColor = RigDarkSheetBg,
        contentColor = Color.White,
        shape = ContinuousRoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        TargetAppPickerSheetContent(
            installedApps = installedApps,
            selectedPackages = selectedPackages,
            recentPackages = recentPackages,
            isLoading = isLoading,
            onTogglePackage = onTogglePackage,
            onClearAll = onClearAll,
            onDismiss = onDismiss
        )
    }
}

@Composable
internal fun TargetAppPickerSheetContent(
    installedApps: List<TargetAppInfo>,
    selectedPackages: Set<String>,
    recentPackages: List<String>,
    isLoading: Boolean,
    onTogglePackage: (String) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRigPalette.current
    val isWideSheet = LocalRigAdaptiveInfo.current.isWideSheetLayout
    val searchState = rememberTextFieldState()

    val trimmedQuery = searchState.text.toString().trim()
    val filteredApps = remember(installedApps, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            installedApps
        } else {
            installedApps.filter { app ->
                app.label.contains(trimmedQuery, ignoreCase = true) ||
                    app.packageName.contains(trimmedQuery, ignoreCase = true)
            }
        }
    }

    val recentApps = remember(filteredApps, recentPackages) {
        if (recentPackages.isEmpty()) {
            emptyList()
        } else {
            val byPackage = filteredApps.associateBy { it.packageName }
            recentPackages.mapNotNull { byPackage[it] }
        }
    }

    val recentPackageSet = remember(recentApps) { recentApps.map { it.packageName }.toSet() }
    val remainingApps = remember(filteredApps, recentPackageSet) {
        filteredApps.filterNot { it.packageName in recentPackageSet }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.network_picker_title),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.network_picker_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.68f)
                )
            }

            if (selectedPackages.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(onClick = onClearAll)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.network_picker_clear_all),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        TargetAppSearchField(searchState = searchState)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                isLoading && installedApps.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = palette.tangerine,
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = stringResource(R.string.network_picker_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.68f)
                        )
                    }
                }

                filteredApps.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.network_picker_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isWideSheet) 2 else 1),
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (recentApps.isNotEmpty()) {
                            item(
                                key = "section_recent",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                PickerSectionHeader(title = stringResource(R.string.network_picker_section_recent))
                            }
                            items(
                                items = recentApps,
                                key = { "recent_${it.packageName}" }
                            ) { app ->
                                TargetAppPickerRow(
                                    app = app,
                                    selected = app.packageName in selectedPackages,
                                    accentColor = palette.tangerine,
                                    onClick = { onTogglePackage(app.packageName) }
                                )
                            }
                        }

                        if (remainingApps.isNotEmpty()) {
                            item(
                                key = "section_all",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                PickerSectionHeader(
                                    title = stringResource(R.string.network_picker_section_all),
                                    modifier = Modifier.padding(top = if (recentApps.isNotEmpty()) 6.dp else 0.dp)
                                )
                            }
                            items(
                                items = remainingApps,
                                key = { it.packageName }
                            ) { app ->
                                TargetAppPickerRow(
                                    app = app,
                                    selected = app.packageName in selectedPackages,
                                    accentColor = palette.tangerine,
                                    onClick = { onTogglePackage(app.packageName) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White)
                .clickable(onClick = onDismiss)
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (selectedPackages.isEmpty()) {
                    stringResource(R.string.network_picker_done)
                } else {
                    stringResource(R.string.network_picker_done_count, selectedPackages.size)
                },
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = RigDarkSheetBg
            )
        }
    }
}

@Composable
private fun TargetAppSearchField(searchState: TextFieldState, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ContinuousRoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.12f),
                shape = ContinuousRoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = RigIcons.Search,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp)
        )

        Box(modifier = Modifier.weight(1f)) {
            if (searchState.text.isEmpty()) {
                Text(
                    text = stringResource(R.string.network_picker_search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.45f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                state = searchState,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (searchState.text.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable { searchState.clearText() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RigIcons.Close,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun PickerSectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = Color.White.copy(alpha = 0.6f),
        modifier = modifier.padding(vertical = 2.dp)
    )
}

@Composable
private fun TargetAppPickerRow(
    app: TargetAppInfo,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rowShape = ContinuousRoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(
                if (selected) accentColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f)
            )
            .border(
                width = 1.dp,
                color = if (selected) accentColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
                shape = rowShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppIconThumbnail(
            packageName = app.packageName,
            label = app.label
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (app.isDebuggable) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(RigStatusAmber.copy(alpha = 0.2f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.network_picker_debug_badge),
                            style = MonoTelemetryStyle.copy(fontSize = 9.sp, lineHeight = 12.sp),
                            color = RigStatusAmberText,
                            maxLines = 1
                        )
                    }
                }
            }
            Text(
                text = app.packageName,
                style = MonoTelemetryStyle.copy(fontSize = 11.sp, lineHeight = 14.sp),
                color = Color.White.copy(alpha = 0.55f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) accentColor else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (selected) accentColor else Color.White.copy(alpha = 0.3f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
internal fun AppIconThumbnail(
    packageName: String,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    cornerRadius: Dp = 12.dp
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = packageName) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.packageManager
                    .getApplicationIcon(packageName)
                    .toBitmap(width = 96, height = 96)
                    .asImageBitmap()
            }.getOrNull()
        }
    }

    val iconShape = ContinuousRoundedCornerShape(cornerRadius)
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = null,
            modifier = modifier
                .size(size)
                .clip(iconShape)
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(iconShape)
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label.firstOrNull()?.uppercase() ?: "?",
                style = if (size <= 22.dp) {
                    MaterialTheme.typography.labelSmall
                } else {
                    MaterialTheme.typography.titleMediumEmphasized
                },
                color = Color.White
            )
        }
    }
}

private val PREVIEW_TARGET_APPS = listOf(
    TargetAppInfo(packageName = "com.example.shop.debug", label = "Shop Staging", isDebuggable = true),
    TargetAppInfo(packageName = "com.example.banking", label = "Wallet Pay", isDebuggable = false),
    TargetAppInfo(packageName = "com.example.rider.dev", label = "Rider Debug", isDebuggable = true),
    TargetAppInfo(packageName = "com.example.chat", label = "Pulse Chat", isDebuggable = false)
)

@Preview(showBackground = true, heightDp = 640, name = "Target App Picker · Populated")
@Composable
private fun TargetAppPickerSheetPopulatedPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.COBALT) {
        TargetAppPickerSheetContent(
            installedApps = PREVIEW_TARGET_APPS,
            selectedPackages = setOf("com.example.shop.debug", "com.example.banking"),
            recentPackages = listOf("com.example.shop.debug"),
            isLoading = false,
            onTogglePackage = {},
            onClearAll = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 360, name = "Target App Picker · Loading")
@Composable
private fun TargetAppPickerSheetLoadingPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.OBSIDIAN) {
        TargetAppPickerSheetContent(
            installedApps = emptyList(),
            selectedPackages = emptySet(),
            recentPackages = emptyList(),
            isLoading = true,
            onTogglePackage = {},
            onClearAll = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 620, heightDp = 520, name = "Target App Picker · Wide Grid")
@Composable
private fun TargetAppPickerSheetWidePreview() {
    ComponentPreviewSheetContainer(
        colorTheme = RigColorTheme.COBALT,
        adaptiveInfo = RigAdaptiveInfo(
            layoutMode = RigLayoutMode.BENTO,
            windowWidthDp = 620,
            windowHeightDp = 840,
            isWideSheetLayout = true
        )
    ) {
        TargetAppPickerSheetContent(
            installedApps = PREVIEW_TARGET_APPS,
            selectedPackages = setOf("com.example.rider.dev"),
            recentPackages = listOf("com.example.shop.debug", "com.example.rider.dev"),
            isLoading = false,
            onTogglePackage = {},
            onClearAll = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "App Icon Thumbnail · Fallback Sizes")
@Composable
private fun AppIconThumbnailPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconThumbnail(packageName = "com.example.shop", label = "Shop Staging")
            AppIconThumbnail(packageName = "com.example.wallet", label = "Wallet Pay")
            AppIconThumbnail(
                packageName = "com.example.rider",
                label = "Rider",
                size = 20.dp,
                cornerRadius = 6.dp
            )
        }
    }
}

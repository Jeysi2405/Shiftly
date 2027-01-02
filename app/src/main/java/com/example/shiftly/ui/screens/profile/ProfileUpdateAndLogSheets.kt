package com.example.shiftly.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.example.shiftly.data.backup.CsvExportKind
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyScreenEntrance
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import java.io.File
import java.util.Locale
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

// =============================================================================
// In-App Update & Release Log Sheets
// =============================================================================

internal fun formatMegabytes(bytes: Long): String {
    val mb = bytes.coerceAtLeast(0L) / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}

internal fun formatSpeedMbPerSec(bytesPerSec: Long): String {
    val mbPerSec = bytesPerSec.coerceAtLeast(0L) / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB/s", mbPerSec)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdateBottomSheet(
    state: UpdateState,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: (File) -> Unit,
    onRetry: () -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    com.example.shiftly.ui.components.ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(
            title = when (state) {
                is UpdateState.Available -> "Update available"
                is UpdateState.Downloading -> "Downloading"
                is UpdateState.ReadyToInstall -> "Ready to install"
                is UpdateState.UpToDate -> "Up to date"
                is UpdateState.Error -> "Update failed"
                else -> "Updates"
            }
        )

        when (state) {
            UpdateState.Idle, UpdateState.Checking -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colors.azurePrimary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            is UpdateState.UpToDate -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = PhosphorIcons.CheckCircle,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        animateOnMount = false,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "v${state.currentVersion}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textPrimary
                    )
                }
                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.inputSurface,
                        contentColor = colors.textPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            is UpdateState.Available -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "v${state.latestVersion}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textPrimary
                    )
                    if (state.sizeBytes > 0L) {
                        Text(
                            text = formatMegabytes(state.sizeBytes),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textMuted
                        )
                    }
                }

                if (state.changelogBullets.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ShiftlyShapes.Card)
                            .background(colors.inputSurface, ShiftlyShapes.Card)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.changelogBullets.forEach { bullet ->
                            ReleaseBulletLine(text = bullet)
                        }
                    }
                }

                ShiftlyBlueSaveButton(
                    text = "Download",
                    onClick = onDownload
                )
            }

            is UpdateState.Downloading -> {
                val fraction = (state.percent / 100f).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShiftlyShapes.Card)
                        .background(colors.inputSurface, ShiftlyShapes.Card)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "v${state.latestVersion}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${state.percent}%",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.azureAccent
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(colors.cardElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = fraction)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(colors.azurePrimary)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.totalBytes > 0L) {
                                "${formatMegabytes(state.downloadedBytes)} / ${formatMegabytes(state.totalBytes)}"
                            } else {
                                formatMegabytes(state.downloadedBytes)
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textMuted
                        )
                        if (state.speedBytesPerSec > 0L) {
                            Text(
                                text = formatSpeedMbPerSec(state.speedBytesPerSec),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textMuted
                            )
                        }
                    }
                }

                Button(
                    onClick = onCancelDownload,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.inputSurface,
                        contentColor = colors.textPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            is UpdateState.ReadyToInstall -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = PhosphorIcons.CheckCircle,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        animateOnMount = false,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "v${state.latestVersion}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textPrimary
                    )
                }

                ShiftlyBlueSaveButton(
                    text = "Install",
                    onClick = { onInstall(state.apkFile) }
                )
            }

            is UpdateState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShiftlyShapes.Card)
                        .background(colors.inputSurface, ShiftlyShapes.Card)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                        .padding(16.dp)
                ) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily
                        ),
                        color = colors.textSecondary
                    )
                }

                ShiftlyBlueSaveButton(
                    text = "Try again",
                    onClick = onRetry
                )
            }
        }
    }
}

@Composable
fun ViewLogBottomSheet(
    state: ViewLogState,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val cardShape = RoundedCornerShape(22.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val view = LocalView.current
        val isDark = colors.isDark
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setDimAmount(0f)
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }

        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val backdropState = rememberShiftlyFrostedBackdropState()
        val logScrollState = rememberScrollState()
        val isScrolled by remember(logScrollState) {
            derivedStateOf { logScrollState.value > 0 }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .shiftlyScreenEntrance()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shiftlyFrostedBackdropSource(backdropState)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(logScrollState)
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 12.dp,
                            bottom = navBarBottom + 32.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (state) {
                        ViewLogState.Loading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyLightCardElevation(cardShape)
                                    .clip(cardShape)
                                    .background(colors.card, cardShape)
                                    .border(0.5.dp, colors.divider, cardShape)
                                    .padding(vertical = 44.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = colors.azureAccent,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Loading release history...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = colors.textSecondary
                                )
                            }
                        }

                        is ViewLogState.Loaded -> {
                            val latest = state.entries.firstOrNull()
                            if (latest != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shiftlyLightCardElevation(cardShape)
                                        .clip(cardShape)
                                        .background(colors.card, cardShape)
                                        .border(0.5.dp, colors.divider, cardShape)
                                        .padding(18.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(ShiftlyShapes.IconBadgeLarge)
                                            .background(colors.inputSurface, ShiftlyShapes.IconBadgeLarge)
                                            .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadgeLarge),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.History,
                                            contentDescription = null,
                                            tint = colors.iconNeutral,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "Shifty v${latest.versionName}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp
                                            ).tabular(),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "${state.entries.size} signed ${if (state.entries.size == 1) "release" else "releases"} tracked",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontSize = 12.5.sp
                                            ).tabular(),
                                            color = colors.textMuted
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(colors.mintContainer.copy(alpha = 0.72f), CircleShape)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Latest",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.5.sp
                                            ),
                                            color = colors.mintTextOnSurface
                                        )
                                    }
                                }
                            }

                            state.entries.forEachIndexed { index, entry ->
                                val isLatest = index == 0
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shiftlyLightCardElevation(cardShape)
                                        .clip(cardShape)
                                        .background(colors.card, cardShape)
                                        .border(
                                            width = if (isLatest) 0.75.dp else 0.5.dp,
                                            color = if (isLatest) colors.azureAccent.copy(alpha = 0.30f) else colors.divider,
                                            shape = cardShape
                                        )
                                        .padding(horizontal = 18.dp, vertical = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isLatest) colors.azureAccent.copy(alpha = 0.14f) else colors.inputSurface,
                                                        CircleShape
                                                    )
                                                    .border(
                                                        0.5.dp,
                                                        if (isLatest) colors.azureAccent.copy(alpha = 0.25f) else colors.divider,
                                                        CircleShape
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "v${entry.versionName}",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontFamily = GoogleSansFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.5.sp
                                                    ).tabular(),
                                                    color = if (isLatest) colors.azureAccent else colors.textPrimary
                                                )
                                            }
                                            if (isLatest) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(colors.mintContainer.copy(alpha = 0.72f), CircleShape)
                                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Current",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = colors.mintTextOnSurface
                                                    )
                                                }
                                            }
                                        }
                                        if (entry.publishedDate.isNotBlank()) {
                                            Text(
                                                text = entry.publishedDate,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ).tabular(),
                                                color = colors.textMuted
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(0.5.dp)
                                            .background(colors.divider)
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                        entry.changes.forEach { change ->
                                            ReleaseBulletLine(
                                                text = change,
                                                accentDot = isLatest
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ShiftlyFrostedSubScreenTopBar(
                title = "Changelog",
                backdropState = backdropState,
                isScrolled = isScrolled,
                onBack = onDismiss,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

private fun formatConsistentBullet(raw: String): String {
    val clean = raw.trim().replace(Regex("\\s+"), " ")
    if (clean.isEmpty()) return ""
    return if (clean.last() == '.' || clean.last() == '!' || clean.last() == '?') clean else "$clean."
}

@Composable
internal fun ReleaseBulletLine(
    text: String,
    accentDot: Boolean = false
) {
    val colors = ShiftlyColors.current
    val formatted = remember(text) { formatConsistentBullet(text) }
    if (formatted.isEmpty()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(
                    if (accentDot) colors.azureAccent else colors.textMuted.copy(alpha = 0.65f),
                    CircleShape
                )
        )
        Text(
            text = formatted,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontSize = 14.sp,
                lineHeight = 21.sp
            ),
            color = colors.textSecondaryStrong,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportCsvBottomSheet(
    onExportShifts: () -> Unit,
    onExportExpenses: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    com.example.shiftly.ui.components.ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 12.dp
    ) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(title = "Export CSV")

        ExportCsvActionRow(
            icon = PhosphorIcons.Schedule,
            title = "Shifts CSV",
            onClick = {
                haptics.lightTick()
                onDismiss()
                onExportShifts()
            }
        )

        ExportCsvActionRow(
            icon = PhosphorIcons.TableChart,
            title = "Expenses CSV",
            onClick = {
                haptics.lightTick()
                onDismiss()
                onExportExpenses()
            }
        )
    }
}

@Composable
private fun ExportCsvActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.inputSurface, RoundedCornerShape(18.dp))
            .shiftlyCardDepthOutline(RoundedCornerShape(18.dp), ShiftlyOutlineVariant.INPUT)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon = icon)
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = PhosphorIcons.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun formatCsvByteSize(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L)
    return when {
        safe < 1024L -> "$safe B"
        safe < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", safe / 1024.0)
        else -> String.format(Locale.US, "%.2f MB", safe / (1024.0 * 1024.0))
    }
}

@Composable
fun CsvPreviewFullScreen(
    state: CsvPreviewState,
    onDismiss: () -> Unit,
    onRetry: (CsvExportKind) -> Unit,
    onCopyRaw: (String) -> Unit,
    onExport: (CsvExportKind) -> Unit
) {
    if (state is CsvPreviewState.Hidden) return

    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var selectedViewMode by remember { mutableIntStateOf(0) } // 0 = Table, 1 = Raw CSV

    val screenTitle = when (state) {
        is CsvPreviewState.Ready -> state.preview.title
        is CsvPreviewState.Loading -> if (state.kind == CsvExportKind.SHIFTS) "Shifts CSV" else "Expenses CSV"
        is CsvPreviewState.Error -> if (state.kind == CsvExportKind.SHIFTS) "Shifts CSV" else "Expenses CSV"
        CsvPreviewState.Hidden -> "CSV Preview"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val view = LocalView.current
        val isDark = colors.isDark
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setDimAmount(0f)
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .shiftlyScreenEntrance()
        ) {
            ShiftlySubScreenTopBar(
                title = screenTitle,
                onBack = onDismiss,
                trailing = {
                    val ready = state as? CsvPreviewState.Ready
                    if (ready != null) {
                        IconButton(
                            onClick = {
                                haptics.lightTick()
                                onCopyRaw(ready.preview.rawCsv)
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Copy,
                                contentDescription = "Copy raw CSV",
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )

            when (state) {
                is CsvPreviewState.Loading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = colors.azureAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Preparing preview...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                is CsvPreviewState.Error -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = ShiftlyShapes.Card,
                            color = colors.card,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                .clip(ShiftlyShapes.Card)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Preview unavailable",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = GoogleSansFontFamily
                                    ),
                                    color = colors.textMuted
                                )
                            }
                        }
                        ShiftlyBlueSaveButton(
                            text = "Try again",
                            onClick = { onRetry(state.kind) }
                        )
                    }
                }

                is CsvPreviewState.Ready -> {
                    val preview = state.preview
                    val rowCountLabel = when (preview.rows.size) {
                        0 -> "No entries"
                        1 -> "1 row"
                        else -> "${preview.rows.size} rows"
                    }
                    val sizeLabel = remember(preview.sizeBytes) {
                        formatCsvByteSize(preview.sizeBytes)
                    }

                    // Summary & Table/Raw switcher
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                .clip(ShiftlyShapes.Card)
                                .background(colors.card, ShiftlyShapes.Card)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = preview.fileName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$rowCountLabel · $sizeLabel",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.sp
                                    ).tabular(),
                                    color = colors.textMuted
                                )
                            }
                            Text(
                                text = "${preview.headers.size} cols",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.azureAccent
                            )
                        }

                        ShiftlySlidingSegmentedControl(
                            options = listOf(0, 1),
                            selectedOption = selectedViewMode,
                            labelProvider = { if (it == 0) "Table" else "Raw CSV" },
                            onSelect = { selectedViewMode = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Main preview body
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        if (selectedViewMode == 0) {
                            if (preview.rows.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                        .clip(ShiftlyShapes.Card)
                                        .background(colors.card, ShiftlyShapes.Card)
                                        .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                                        .padding(horizontal = 20.dp, vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (preview.kind == CsvExportKind.SHIFTS) {
                                            "No shifts logged yet"
                                        } else {
                                            "No expenses logged yet"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp
                                        ),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Only column headers will be included if you export now.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 12.sp
                                        ),
                                        color = colors.textMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                val columnWidths = remember(preview.headers, preview.rows) {
                                    val sampleRows = preview.rows.take(80)
                                    preview.headers.indices.map { col ->
                                        val headerLen = preview.headers.getOrElse(col) { "" }.length
                                        val maxCellLen = sampleRows.maxOfOrNull { r ->
                                            r.getOrElse(col) { "" }.length
                                        } ?: 0
                                        val chars = maxOf(headerLen, maxCellLen)
                                        (chars * 8 + 28).dp.coerceIn(96.dp, 210.dp)
                                    }
                                }
                                val rawTableWidth = remember(columnWidths) {
                                    columnWidths.fold(8.dp) { acc, w -> acc + w }
                                }
                                val horizontalScroll = rememberScrollState()

                                Surface(
                                    shape = ShiftlyShapes.Card,
                                    color = colors.card,
                                    shadowElevation = 0.dp,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                        .clip(ShiftlyShapes.Card)
                                        .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                                ) {
                                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                        val tableWidth = if (rawTableWidth > maxWidth) rawTableWidth else maxWidth
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .horizontalScroll(horizontalScroll)
                                        ) {
                                            // Sticky table header row
                                            Row(
                                                modifier = Modifier
                                                    .width(tableWidth)
                                                    .background(colors.inputSurface)
                                                    .padding(vertical = 11.dp, horizontal = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                preview.headers.forEachIndexed { colIndex, header ->
                                                    Text(
                                                        text = header,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp
                                                        ).tabular(),
                                                        color = colors.textSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier
                                                            .width(columnWidths[colIndex])
                                                            .padding(horizontal = 10.dp)
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .width(tableWidth)
                                                    .height(1.dp)
                                                    .background(colors.divider)
                                            )

                                            LazyColumn(
                                                modifier = Modifier
                                                    .width(tableWidth)
                                                    .weight(1f),
                                                contentPadding = PaddingValues(bottom = 12.dp)
                                            ) {
                                                itemsIndexed(preview.rows) { rowIndex, row ->
                                                    Column(modifier = Modifier.width(tableWidth)) {
                                                        Row(
                                                            modifier = Modifier
                                                                .width(tableWidth)
                                                                .padding(vertical = 10.dp, horizontal = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            preview.headers.indices.forEach { colIndex ->
                                                                val cell = row.getOrElse(colIndex) { "" }.ifBlank { "—" }
                                                                Text(
                                                                    text = cell,
                                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                                        fontFamily = GoogleSansFontFamily,
                                                                        fontSize = 13.sp
                                                                    ).tabular(),
                                                                    color = if (cell == "—") colors.textMuted else colors.textPrimary,
                                                                    maxLines = 2,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier
                                                                        .width(columnWidths[colIndex])
                                                                        .padding(horizontal = 10.dp)
                                                                )
                                                            }
                                                        }
                                                        if (rowIndex < preview.rows.lastIndex) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .width(tableWidth)
                                                                    .height(1.dp)
                                                                    .background(colors.divider)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Raw CSV view
                            Surface(
                                shape = ShiftlyShapes.Card,
                                color = colors.card,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                    .clip(ShiftlyShapes.Card)
                                    .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                            ) {
                                SelectionContainer {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .horizontalScroll(rememberScrollState())
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            text = preview.rawCsv.trimEnd(),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                lineHeight = 19.sp
                                            ),
                                            color = colors.textSecondaryStrong
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Pinned bottom Export button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        ShiftlyBlueSaveButton(
                            text = "Export CSV",
                            onClick = {
                                haptics.confirm()
                                onExport(preview.kind)
                            }
                        )
                    }
                }

                CsvPreviewState.Hidden -> Unit
            }
        }
    }
}

@Composable
fun RestoreBackupConfirmSheet(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    com.example.shiftly.ui.components.ShiftlyConfirmDialog(
        title = "Restore backup?",
        message = "Import data from a backup file?",
        noLabel = "Cancel",
        yesLabel = "Restore",
        isDestructive = false,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

data class SettingsPickerOption<T>(
    val value: T,
    val title: String,
    val subtitle: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SettingsOptionPickerSheet(
    title: String,
    options: List<SettingsPickerOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    com.example.shiftly.ui.components.ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        verticalSpacing = 14.dp
    ) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(title = title)

        val rowShape = RoundedCornerShape(14.dp)
        com.example.shiftly.ui.components.ShiftlySheetSectionCard(
            contentPadding = PaddingValues(6.dp),
            verticalSpacing = 2.dp
        ) {
            options.forEach { option ->
                val isSelected = option.value == selectedValue
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                        .clip(rowShape)
                        .background(
                            color = if (isSelected) colors.azureContainer.copy(alpha = 0.72f) else Color.Transparent,
                            shape = rowShape
                        )
                        .shiftlyPressClickable(role = Role.RadioButton) {
                            haptics.lightTick()
                            onSelect(option.value)
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .semantics(mergeDescendants = true) {
                            selected = isSelected
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = option.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 15.sp
                            ).tabular(),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!option.subtitle.isNullOrBlank()) {
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(colors.azurePrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Check,
                                contentDescription = "Selected",
                                tint = colors.onAccent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHourlyRateSheet(
    currentRate: Double,
    currencySymbol: String,
    onSave: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var rateText by remember(currentRate) {
        mutableStateOf(
            if (currentRate > 0.0) {
                com.example.shiftly.utils.ShiftlyFormatters.formatEditableDecimal(currentRate)
            } else {
                ""
            }
        )
    }
    val parsedRate = rateText.replace(",", "").trim().toDoubleOrNull()
    val canSave = parsedRate != null && parsedRate.isFinite() && parsedRate > 0.0
    val dailyEquivalent = remember(parsedRate) {
        parsedRate?.takeIf { it.isFinite() && it > 0.0 }?.let { it * 8.0 }
    }

    com.example.shiftly.ui.components.ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        verticalSpacing = 14.dp
    ) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(title = "Default hourly rate")

        com.example.shiftly.ui.components.ShiftlyFormTextField(
            value = rateText,
            onValueChange = { raw ->
                rateText = com.example.shiftly.utils.ShiftlyFormatters.filterDecimalInput(
                    raw,
                    maxDecimalPlaces = 3
                )
            },
            label = "Hourly rate",
            placeholder = "0",
            leadingPrefix = currencySymbol,
            trailingSuffix = "/ hr",
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
            isTabular = true
        )

        if (dailyEquivalent != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.inputSurface, RoundedCornerShape(14.dp))
                    .border(0.5.dp, colors.divider, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "8-hour shift equivalent",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = colors.textSecondary
                )
                Text(
                    text = com.example.shiftly.ui.screens.formatHomeCurrency(currencySymbol, dailyEquivalent),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = colors.mintTextOnSurface
                )
            }
        }

        ShiftlyBlueSaveButton(
            text = "Save rate",
            enabled = canSave,
            onClick = {
                val value = parsedRate ?: return@ShiftlyBlueSaveButton
                haptics.confirm()
                onSave(value)
                onDismiss()
            }
        )
    }
}

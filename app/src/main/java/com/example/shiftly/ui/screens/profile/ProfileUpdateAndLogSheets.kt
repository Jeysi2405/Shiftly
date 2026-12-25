package com.example.shiftly.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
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
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SmokedSheetTopShape
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(colors.dragHandle)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (state) {
                        is UpdateState.Available -> "Update available"
                        is UpdateState.Downloading -> "Downloading update"
                        is UpdateState.ReadyToInstall -> "Update ready"
                        else -> "Check for updates"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                IconButton(
                    onClick = {
                        haptics.lightTick()
                        onDismiss()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Close",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            when (state) {
                UpdateState.Idle, UpdateState.Checking -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.azurePrimary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "Checking for updates...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colors.textSecondary
                        )
                    }
                }

                is UpdateState.UpToDate -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.CheckCircle,
                            contentDescription = null,
                            tint = colors.iconNeutral,
                            animateOnMount = false,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "You are up to date",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Version ${state.currentVersion}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textSecondary
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.inputSurface,
                            contentColor = colors.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Version ${state.latestVersion}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary
                        )
                        if (state.sizeBytes > 0L) {
                            Text(
                                text = formatMegabytes(state.sizeBytes),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.inputSurface,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "What changed",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colors.textPrimary
                            )
                            state.changelogBullets.forEach { bullet ->
                                ReleaseBulletLine(text = bullet)
                            }
                        }
                    }

                    Button(
                        onClick = onDownload,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Download",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                is UpdateState.Downloading -> {
                    val fraction = (state.percent / 100f).coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Downloading version ${state.latestVersion}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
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
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.cardElevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = fraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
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
                                color = colors.textSecondary
                            )
                            Text(
                                text = formatSpeedMbPerSec(state.speedBytesPerSec),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onCancelDownload,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.inputSurface,
                            contentColor = colors.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Cancel download",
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
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.CheckCircle,
                            contentDescription = null,
                            tint = colors.iconNeutral,
                            animateOnMount = false,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Version ${state.latestVersion} is ready",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary
                        )
                    }

                    Button(
                        onClick = { onInstall(state.apkFile) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Install update",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                is UpdateState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.inputSurface,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Update failed",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Try again",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .statusBarsPadding()
                .shiftlyScreenEntrance()
        ) {
            ShiftlySubScreenTopBar(
                title = "Changelog",
                onBack = onDismiss
            )

            val logScrollState = rememberScrollState()
            val showTopFade by remember(logScrollState) {
                derivedStateOf { logScrollState.value > 0 }
            }
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
                label = "changelogTopFadeAlpha"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .verticalScroll(logScrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (state) {
                        ViewLogState.Loading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = colors.azureAccent,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Loading changelog...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = colors.textSecondary
                                )
                            }
                        }

                        is ViewLogState.Loaded -> {
                            state.entries.forEachIndexed { index, entry ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(ShiftlyShapes.Card)
                                        .background(colors.card, ShiftlyShapes.Card)
                                        .shiftlyCardDepthOutline(shape = ShiftlyShapes.Card)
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
                                            Text(
                                                text = "Version ${entry.versionName}",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                ).tabular(),
                                                color = colors.textPrimary
                                            )
                                            if (index == 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(colors.azureAccent.copy(alpha = 0.12f), CircleShape)
                                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Latest",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp
                                                        ),
                                                        color = colors.azureAccent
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

                                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                        entry.changes.forEach { change ->
                                            ReleaseBulletLine(text = change)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }

                // Smooth solid-to-clear black fade directly below sticky header (only visible when scrolled)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(22.dp)
                        .graphicsLayer { alpha = topFadeAlpha }
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(colors.background, Color.Transparent)
                            )
                        )
                )
            }
        }
    }
}

private fun formatConsistentBullet(raw: String): String {
    val clean = raw.trim().replace(Regex("\\s+"), " ")
    if (clean.isEmpty()) return ""
    return if (clean.last() == '.' || clean.last() == '!' || clean.last() == '?') clean else "$clean."
}

@Composable
internal fun ReleaseBulletLine(text: String) {
    val colors = ShiftlyColors.current
    val formatted = remember(text) { formatConsistentBullet(text) }
    if (formatted.isEmpty()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "–",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 21.sp
            ),
            color = colors.textMuted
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
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.dragHandle)
                    )
                }

                // Header with single top-right close button (no bottom Close button)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Export CSV",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Close",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                ExportCsvActionRow(
                    icon = PhosphorIcons.Schedule,
                    title = "Shifts CSV",
                    subtitle = "Work hours, rates, day types, and pay",
                    onClick = {
                        haptics.lightTick()
                        onDismiss()
                        onExportShifts()
                    }
                )

                ExportCsvActionRow(
                    icon = PhosphorIcons.TableChart,
                    title = "Expenses CSV",
                    subtitle = "Amounts, categories, wallets, and dates",
                    onClick = {
                        haptics.lightTick()
                        onDismiss()
                        onExportExpenses()
                    }
                )
            }
        }
    }
}

@Composable
private fun ExportCsvActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.inputSurface, RoundedCornerShape(14.dp))
            .shiftlyCardDepthOutline(RoundedCornerShape(14.dp), ShiftlyOutlineVariant.INPUT)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon = icon)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = colors.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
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
        message = "Restores shifts, expenses, receipts, loans, wallets, cards, and settings from a .zip or .json backup. Card numbers and CVVs are never exported.",
        noLabel = "Cancel",
        yesLabel = "Choose file",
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

    com.example.shiftly.ui.components.ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(
            title = title,
            trailingContent = {
                IconButton(
                    onClick = {
                        haptics.lightTick()
                        onDismiss()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Close",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        Surface(
            shape = ShiftlyShapes.Card,
            color = colors.inputSurface,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
            ) {
                options.forEach { option ->
                    val isSelected = option.value == selectedValue
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                            .clip(ShiftlyShapes.Control)
                            .background(
                                color = if (isSelected) colors.azurePrimary else Color.Transparent,
                                shape = ShiftlyShapes.Control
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
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 15.sp
                                ).tabular(),
                                color = if (isSelected) colors.onAccent else colors.textPrimary,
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
                                    color = if (isSelected) colors.onAccent.copy(alpha = 0.85f) else colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = PhosphorIcons.Check,
                                contentDescription = "Selected",
                                tint = colors.onAccent,
                                modifier = Modifier.size(18.dp)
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

    com.example.shiftly.ui.components.ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(
            title = "Default hourly rate",
            trailingContent = {
                IconButton(
                    onClick = {
                        haptics.lightTick()
                        onDismiss()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Close",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        com.example.shiftly.ui.components.ShiftlyFormTextField(
            value = rateText,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() || it == '.' }
                if (cleaned.count { it == '.' } <= 1) {
                    rateText = cleaned
                }
            },
            label = "Hourly rate",
            placeholder = "e.g. 96.38",
            leadingPrefix = currencySymbol,
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
            isTabular = true
        )

        Text(
            text = "Applied to new shifts. Existing logged shifts keep their saved rate.",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontSize = 12.sp
            ),
            color = colors.textMuted
        )

        ShiftlyBlueSaveButton(
            text = "Save rate",
            enabled = canSave,
            onClick = {
                val value = parsedRate ?: return@ShiftlyBlueSaveButton
                haptics.lightTick()
                onSave(value)
                onDismiss()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsCustomCategoriesSheet(
    customCategories: List<String>,
    onAddCategory: (String) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var newName by remember { mutableStateOf("") }
    val allCategories = remember(customCategories) {
        com.example.shiftly.utils.ExpenseCategoryCatalog.mergedCategories(customCategories)
    }
    val cleanInput = newName.trim().replace(Regex("\\s+"), " ").take(24)
    val canAdd = cleanInput.isNotEmpty() &&
        allCategories.none { it.equals(cleanInput, ignoreCase = true) }

    com.example.shiftly.ui.components.ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(
            title = "Expense categories",
            trailingContent = {
                IconButton(
                    onClick = {
                        haptics.lightTick()
                        onDismiss()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Close",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            com.example.shiftly.ui.components.ShiftlyFormTextField(
                value = newName,
                onValueChange = { if (it.length <= 24) newName = it },
                label = "Add custom category",
                placeholder = "e.g. Coffee, Groceries, Pets",
                capitalization = KeyboardCapitalization.Words,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (canAdd) {
                        haptics.lightTick()
                        onAddCategory(cleanInput)
                        newName = ""
                    }
                },
                enabled = canAdd,
                shape = ShiftlyShapes.Control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.azurePrimary,
                    contentColor = colors.onAccent,
                    disabledContainerColor = colors.inputSurface,
                    disabledContentColor = colors.disabledContent
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .padding(top = 20.dp)
                    .height(50.dp)
            ) {
                Text(
                    text = "Add",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                )
            }
        }

        Text(
            text = if (customCategories.isEmpty()) {
                "No custom categories yet. Built-in categories are always available."
            } else {
                "Custom categories (${customCategories.size})"
            },
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontSize = 12.sp
            ),
            color = colors.textMuted
        )

        if (customCategories.isNotEmpty()) {
            Surface(
                shape = ShiftlyShapes.Card,
                color = colors.inputSurface,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    customCategories.forEachIndexed { idx, category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    haptics.lightTick()
                                    onRemoveCategory(category)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.DeleteOutline,
                                    contentDescription = "Remove $category",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (idx < customCategories.lastIndex) {
                            SettingsGroupDivider()
                        }
                    }
                }
            }
        }
    }
}

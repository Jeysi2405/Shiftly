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

@Composable
internal fun SettingsIconBadge(
    icon: ImageVector,
    highlighted: Boolean = false
) {
    val colors = ShiftlyColors.current
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (highlighted) colors.azureAccent else colors.iconNeutral,
        modifier = Modifier.size(19.dp)
    )
}

@Composable
fun SettingsGroupDivider() {
    val colors = ShiftlyColors.current
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(dividerColor)
    )
}

@Composable
fun SettingsAppearanceCard(
    selectedMode: AppThemeMode,
    onSelectMode: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIconBadge(icon = PhosphorIcons.Palette)
            Text(
                text = "Appearance",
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
        }

        // Direct 1-tap theme selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Control)
                .background(colors.inputSurface, ShiftlyShapes.Control)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AppThemeMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                val icon = when (mode) {
                    AppThemeMode.DARK -> if (isSelected) PhosphorIcons.DarkModeFill else PhosphorIcons.DarkMode
                    AppThemeMode.LIGHT -> if (isSelected) PhosphorIcons.LightModeFill else PhosphorIcons.LightMode
                    AppThemeMode.SYSTEM -> if (isSelected) PhosphorIcons.BrightnessAutoFill else PhosphorIcons.BrightnessAuto
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            color = if (isSelected) colors.azurePrimary else Color.Transparent,
                            shape = RoundedCornerShape(9.dp)
                        )
                        .shiftlyPressClickable(role = Role.RadioButton) {
                            if (!isSelected) {
                                haptics.lightTick()
                                onSelectMode(mode)
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                        .semantics { selected = isSelected },
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) colors.onAccent else colors.iconNeutral,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = if (isSelected) colors.onAccent else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsOutlinedGroupBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    val boxShape = ShiftlyShapes.Card
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(boxShape)
            .background(colors.card, boxShape)
            .shiftlyCardDepthOutline(shape = boxShape),
        content = content
    )
}

@Composable
fun ProfilePitchBlackRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Normal
                    ).tabular(),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = PhosphorIcons.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
fun ProfilePitchBlackSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String = if (checked) "On" else "Off",
    onRowClick: () -> Unit = { onCheckedChange(!checked) }
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .shiftlyPressClickable(role = Role.Switch) {
                haptics.lightTick()
                onRowClick()
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon = icon, highlighted = checked)
        Text(
            text = title,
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
        ShiftlyIosSwitch(
            checked = checked,
            onCheckedChange = { next ->
                haptics.lightTick()
                onCheckedChange(next)
            }
        )
    }
}

@Composable
fun SettingsInlineUpdateSection(
    installedVersion: String,
    state: UpdateState,
    onCheckUpdates: () -> Unit,
    onOpenUpdateSheet: () -> Unit = {},
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: (File) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val hasUpdate = state is UpdateState.Available || state is UpdateState.ReadyToInstall
    val statusSubtitle = when (state) {
        UpdateState.Checking -> "Checking..."
        is UpdateState.UpToDate -> "Up to date · v$installedVersion"
        is UpdateState.Available -> "v${state.latestVersion} available"
        is UpdateState.Downloading -> "Downloading ${state.percent}%"
        is UpdateState.ReadyToInstall -> "Ready to install"
        is UpdateState.Error -> state.message.ifBlank { "Could not check" }
        UpdateState.Idle -> "v$installedVersion"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                when (state) {
                    is UpdateState.Available,
                    is UpdateState.Downloading,
                    is UpdateState.ReadyToInstall -> onOpenUpdateSheet()
                    else -> onCheckUpdates()
                }
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIconBadge(icon = PhosphorIcons.Refresh, highlighted = hasUpdate)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "App updates",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = statusSubtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 12.sp
                    ).tabular(),
                    color = if (hasUpdate) colors.azureAccent else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when (state) {
                UpdateState.Checking -> {
                    CircularProgressIndicator(
                        color = colors.azureAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                }
                UpdateState.Idle, is UpdateState.UpToDate, is UpdateState.Error -> {
                    Box(
                        modifier = Modifier
                            .clip(ShiftlyShapes.Chip)
                            .background(colors.inputSurface, ShiftlyShapes.Chip)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                onCheckUpdates()
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state is UpdateState.Error) "Retry" else "Check",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.azureAccent
                        )
                    }
                }
                is UpdateState.Available -> {
                    Box(
                        modifier = Modifier
                            .clip(ShiftlyShapes.Chip)
                            .background(colors.azurePrimary, ShiftlyShapes.Chip)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                onDownload()
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Download",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = PureWhite
                        )
                    }
                }
                is UpdateState.Downloading -> {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.coralTextOnSurface,
                        modifier = Modifier
                            .clip(ShiftlyShapes.Chip)
                            .shiftlyPressClickable(role = Role.Button, onClick = onCancelDownload)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                is UpdateState.ReadyToInstall -> {
                    Box(
                        modifier = Modifier
                            .clip(ShiftlyShapes.Chip)
                            .background(colors.azurePrimary, ShiftlyShapes.Chip)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                onInstall(state.apkFile)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Install",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = PureWhite
                        )
                    }
                }
            }
        }

        if (state is UpdateState.Available && state.changelogBullets.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.changelogBullets.forEach { bullet ->
                    ReleaseBulletLine(text = bullet)
                }
            }
        }

        if (state is UpdateState.Downloading) {
            val fraction = (state.percent / 100f).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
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
                    horizontalArrangement = Arrangement.SpaceBetween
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
    }
}

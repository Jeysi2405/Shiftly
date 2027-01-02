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
import com.example.shiftly.ui.components.LocalShiftlyThemeRevealController
import com.example.shiftly.ui.components.ShiftlyFolderSectionCard
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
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

private val SettingsCardShape = RoundedCornerShape(22.dp)

@Composable
internal fun SettingsIconBadge(
    icon: ImageVector,
    highlighted: Boolean = false,
    tint: Color? = null,
    containerColor: Color? = null,
    triggerKey: Any? = null
) {
    val colors = ShiftlyColors.current
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(ShiftlyShapes.IconBadge)
            .background(colors.inputSurface, ShiftlyShapes.IconBadge)
            .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadge),
        contentAlignment = Alignment.Center
    ) {
        com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) colors.textPrimary else colors.iconNeutral,
            triggerKey = triggerKey,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun SettingsGroupDivider() {
    val colors = ShiftlyColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 66.dp, end = 16.dp)
            .height(0.5.dp)
            .background(colors.divider)
    )
}

@Composable
fun SettingsAppearanceCard(
    selectedMode: AppThemeMode,
    onSelectMode: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val themeRevealController = LocalShiftlyThemeRevealController.current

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
            SettingsIconBadge(
                icon = PhosphorIcons.Palette,
                tint = colors.azureAccent,
                containerColor = colors.azureAccent.copy(alpha = 0.12f)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${selectedMode.label} theme",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Direct 1-tap theme selector with sliding active pill
        ShiftlySlidingSegmentedControl(
            options = AppThemeMode.entries,
            selectedOption = selectedMode,
            labelProvider = { it.label },
            iconProvider = { mode, isSelected ->
                when (mode) {
                    AppThemeMode.DARK -> if (isSelected) PhosphorIcons.DarkModeFill else PhosphorIcons.DarkMode
                    AppThemeMode.LIGHT -> if (isSelected) PhosphorIcons.LightModeFill else PhosphorIcons.LightMode
                    AppThemeMode.SYSTEM -> if (isSelected) PhosphorIcons.BrightnessAutoFill else PhosphorIcons.BrightnessAuto
                }
            },
            onSelect = onSelectMode,
            onSelectWithOrigin = { mode, origin ->
                if (themeRevealController != null) {
                    themeRevealController.requestThemeChange(mode, origin)
                } else {
                    onSelectMode(mode)
                }
            },
            height = 40.dp,
            withOutline = false,
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SettingsOutlinedGroupBox(
    label: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .semantics { heading() }
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyLightCardElevation(shape = SettingsCardShape)
                .clip(SettingsCardShape)
                .background(colors.card, SettingsCardShape)
                .border(0.5.dp, colors.divider, SettingsCardShape),
            content = content
        )
    }
}

@Composable
fun ProfilePitchBlackRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconTint: Color? = null,
    iconFill: Color? = null,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    var tapCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .shiftlyPressClickable(role = Role.Button) {
                tapCount++
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(
            icon = icon,
            tint = iconTint,
            containerColor = iconFill,
            triggerKey = tapCount
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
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
            tint = colors.textMuted.copy(alpha = 0.8f),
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
    subtitle: String? = null,
    iconTint: Color? = null,
    iconFill: Color? = null,
    onRowClick: () -> Unit = { onCheckedChange(!checked) }
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var tapCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .shiftlyPressClickable(role = Role.Switch) {
                tapCount++
                haptics.lightTick()
                onRowClick()
            }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(
            icon = icon,
            highlighted = false,
            tint = iconTint,
            containerColor = iconFill,
            triggerKey = tapCount
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        ShiftlyIosSwitch(
            checked = checked,
            onCheckedChange = { next ->
                tapCount++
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
        UpdateState.Checking -> "Checking for updates..."
        is UpdateState.UpToDate -> "Up to date"
        is UpdateState.Available -> "v${state.latestVersion} available"
        is UpdateState.Downloading -> "Downloading ${state.percent}%"
        is UpdateState.ReadyToInstall -> "Ready to install"
        is UpdateState.Error -> state.message.ifBlank { "Could not check" }
        UpdateState.Idle -> ""
    }

    var updateTapCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shiftlyPressClickable(role = Role.Button) {
                updateTapCount++
                haptics.lightTick()
                when (state) {
                    is UpdateState.Downloading,
                    is UpdateState.ReadyToInstall -> onOpenUpdateSheet()
                    is UpdateState.Available -> {
                        onCheckUpdates()
                        onOpenUpdateSheet()
                    }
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
            SettingsIconBadge(
                icon = PhosphorIcons.Refresh,
                highlighted = hasUpdate,
                triggerKey = updateTapCount
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "App updates",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.inputSurface, CircleShape)
                            .border(0.5.dp, colors.divider, CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "v$installedVersion",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ).tabular(),
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                    }
                }
                if (statusSubtitle.isNotBlank()) {
                    Text(
                        text = statusSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = when {
                            hasUpdate -> colors.azureAccent
                            state is UpdateState.UpToDate -> colors.mintTextOnSurface
                            state is UpdateState.Error -> colors.coralTextOnSurface
                            else -> colors.textMuted
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
                            .clip(CircleShape)
                            .background(colors.inputSurface, CircleShape)
                            .border(0.5.dp, colors.divider, CircleShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                onCheckUpdates()
                            }
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state is UpdateState.Error) "Retry" else "Check",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.textPrimary
                        )
                    }
                }
                is UpdateState.Available -> {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.azurePrimary, CircleShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                onDownload()
                            }
                            .padding(horizontal = 13.dp, vertical = 7.dp),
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
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.coralContainer.copy(alpha = 0.65f), CircleShape)
                            .shiftlyPressClickable(role = Role.Button, onClick = onCancelDownload)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.coralTextOnSurface
                        )
                    }
                }
                is UpdateState.ReadyToInstall -> {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.azurePrimary, CircleShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                onInstall(state.apkFile)
                            }
                            .padding(horizontal = 13.dp, vertical = 7.dp),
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
                    .padding(start = 50.dp),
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
                    .padding(start = 50.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface)
                        .border(0.5.dp, colors.divider, CircleShape)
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

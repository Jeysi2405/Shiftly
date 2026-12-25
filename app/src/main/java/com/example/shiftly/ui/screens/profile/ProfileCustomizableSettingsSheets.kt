package com.example.shiftly.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyScreenEntrance
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.CutoffSchedule
import com.example.shiftly.utils.ExpenseCategoryCatalog

internal fun formatReminderTime(hour24: Int, minute: Int = 0): String {
    val safeHour = hour24.coerceIn(0, 23)
    val safeMin = minute.coerceIn(0, 59)
    val amPm = if (safeHour >= 12) "PM" else "AM"
    val h12 = when {
        safeHour == 0 -> 12
        safeHour > 12 -> safeHour - 12
        else -> safeHour
    }
    return "$h12:${safeMin.toString().padStart(2, '0')} $amPm"
}

internal fun formatBreakDurationLabel(minutes: Int): String {
    val safe = minutes.coerceIn(0, 180)
    if (safe <= 0) return "None"
    val hrs = safe / 60
    val rem = safe % 60
    return when {
        hrs == 0 -> "$rem min unpaid"
        rem == 0 -> if (hrs == 1) "1 hr unpaid" else "$hrs hrs unpaid"
        else -> "${hrs}h ${rem}m unpaid"
    }
}

@Composable
private fun SettingsSheetCloseButton(onDismiss: () -> Unit) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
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

@Composable
private fun SettingsSelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.azurePrimary else colors.inputSurface,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "settingsChipBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textPrimary,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "settingsChipText"
    )

    Box(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(ShiftlyShapes.Control)
            .background(bgColor, ShiftlyShapes.Control)
            .then(
                if (!selected) {
                    Modifier.shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                } else {
                    Modifier
                }
            )
            .shiftlyPressClickable(role = Role.RadioButton) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp
            ).tabular(),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsStepperIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(ShiftlyShapes.Control)
            .background(
                color = if (enabled) colors.cardElevated else colors.inputSurface,
                shape = ShiftlyShapes.Control
            )
            .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
            .shiftlyPressClickable(enabled = enabled, role = Role.Button) {
                haptics.lightTick()
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) colors.textPrimary else colors.disabledContent,
            modifier = Modifier.size(17.dp)
        )
    }
}

// =============================================================================
// 1. Customizable Cutoff Schedule Sheet
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsCutoffScheduleSheet(
    selectedSchedule: CutoffSchedule,
    customFirstDay: Int,
    customSecondDay: Int,
    onSelectPreset: (CutoffSchedule) -> Unit,
    onSaveCustomDays: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()

    var activeChoice by remember(selectedSchedule) { mutableStateOf(selectedSchedule) }
    val normalizedInit = remember(customFirstDay, customSecondDay) {
        CutoffCalculator.normalizeCustomDays(customFirstDay, customSecondDay)
    }
    var firstDay by remember(normalizedInit) { mutableIntStateOf(normalizedInit.first) }
    var secondDay by remember(normalizedInit) { mutableIntStateOf(normalizedInit.second) }

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        ShiftlySheetHeader(
            title = "Cutoff schedule",
            trailingContent = { SettingsSheetCloseButton(onDismiss) }
        )

        Surface(
            shape = ShiftlyShapes.Card,
            color = colors.inputSurface,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                .animateContentSize(ShiftlyMotion.sizeSpring(reduceMotion))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
            ) {
                CutoffSchedule.entries.forEach { schedule ->
                    val isSelected = activeChoice == schedule
                    val rowBg by animateColorAsState(
                        targetValue = if (isSelected) colors.azurePrimary else Color.Transparent,
                        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
                        label = "cutoffOptionBg"
                    )
                    val titleColor by animateColorAsState(
                        targetValue = if (isSelected) colors.onAccent else colors.textPrimary,
                        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
                        label = "cutoffOptionTitle"
                    )
                    val subtitleColor by animateColorAsState(
                        targetValue = if (isSelected) colors.onAccent.copy(alpha = 0.85f) else colors.textMuted,
                        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
                        label = "cutoffOptionSub"
                    )
                    val subtitleText = if (schedule == CutoffSchedule.CUSTOM) {
                        CutoffCalculator.formatCustomRangePreview(firstDay, secondDay)
                    } else {
                        schedule.subtitle
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                            .clip(ShiftlyShapes.Control)
                            .background(rowBg, ShiftlyShapes.Control)
                            .shiftlyPressClickable(role = Role.RadioButton) {
                                haptics.lightTick()
                                activeChoice = schedule
                                if (schedule != CutoffSchedule.CUSTOM) {
                                    onSelectPreset(schedule)
                                    onDismiss()
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .semantics(mergeDescendants = true) { selected = isSelected },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = schedule.label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 15.sp
                                ).tabular(),
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = subtitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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

        AnimatedVisibility(
            visible = activeChoice == CutoffSchedule.CUSTOM,
            enter = ShiftlyMotion.expandEnter(reduceMotion),
            exit = ShiftlyMotion.shrinkExit(reduceMotion)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1st cutoff end day stepper
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "1st cutoff ends on",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Day 1 to 27 of each month",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textMuted
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SettingsStepperIconButton(
                                    icon = PhosphorIcons.Remove,
                                    contentDescription = "Decrease 1st cutoff day",
                                    enabled = firstDay > 1,
                                    onClick = { firstDay = (firstDay - 1).coerceAtLeast(1) }
                                )
                                Text(
                                    text = CutoffCalculator.formatOrdinalDay(firstDay),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ).tabular(),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.defaultMinSize(minWidth = 44.dp)
                                )
                                SettingsStepperIconButton(
                                    icon = PhosphorIcons.Add,
                                    contentDescription = "Increase 1st cutoff day",
                                    enabled = firstDay < 27,
                                    onClick = {
                                        val next = (firstDay + 1).coerceAtMost(27)
                                        firstDay = next
                                        if (secondDay <= next) {
                                            secondDay = (next + 1).coerceAtMost(CutoffCalculator.END_OF_MONTH_DAY)
                                        }
                                    }
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(colors.divider)
                        )

                        // 2nd cutoff end day stepper
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "2nd cutoff ends on",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (secondDay >= CutoffCalculator.END_OF_MONTH_DAY) {
                                        "Adapts to 28, 29, 30, or 31"
                                    } else {
                                        "Rolls into next month"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textMuted
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SettingsStepperIconButton(
                                    icon = PhosphorIcons.Remove,
                                    contentDescription = "Decrease 2nd cutoff day",
                                    enabled = secondDay > firstDay + 1,
                                    onClick = { secondDay = (secondDay - 1).coerceAtLeast(firstDay + 1) }
                                )
                                Text(
                                    text = if (secondDay >= CutoffCalculator.END_OF_MONTH_DAY) {
                                        "End"
                                    } else {
                                        CutoffCalculator.formatOrdinalDay(secondDay)
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ).tabular(),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.defaultMinSize(minWidth = 44.dp)
                                )
                                SettingsStepperIconButton(
                                    icon = PhosphorIcons.Add,
                                    contentDescription = "Increase 2nd cutoff day",
                                    enabled = secondDay < CutoffCalculator.END_OF_MONTH_DAY,
                                    onClick = {
                                        secondDay = (secondDay + 1).coerceAtMost(CutoffCalculator.END_OF_MONTH_DAY)
                                    }
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(colors.divider)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Preview",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 12.sp
                                ),
                                color = colors.textMuted
                            )
                            Text(
                                text = CutoffCalculator.formatCustomRangePreview(firstDay, secondDay),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.azureAccent
                            )
                        }
                    }
                }

                ShiftlyBlueSaveButton(
                    text = "Save custom cutoff",
                    onClick = {
                        haptics.confirm()
                        onSaveCustomDays(firstDay, secondDay)
                        onDismiss()
                    }
                )
            }
        }
    }
}

// =============================================================================
// 2. Customizable Shift Reminder Time Sheet
// =============================================================================

private val QUICK_REMINDER_PRESETS = listOf(
    8 to 0,
    12 to 0,
    17 to 0,
    19 to 0,
    20 to 0,
    21 to 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsShiftReminderTimeSheet(
    currentHour24: Int,
    currentMinute: Int,
    notificationsEnabled: Boolean,
    onSave: (hour24: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var pickedHour by remember(currentHour24) { mutableIntStateOf(currentHour24.coerceIn(0, 23)) }
    var pickedMinute by remember(currentMinute) { mutableIntStateOf(currentMinute.coerceIn(0, 59)) }
    var showTimePicker by remember { mutableStateOf(false) }

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        ShiftlySheetHeader(
            title = "Shift reminder time",
            trailingContent = { SettingsSheetCloseButton(onDismiss) }
        )

        // Hero current time card with direct 1-tap custom clock picker
        Surface(
            shape = ShiftlyShapes.Card,
            color = colors.inputSurface,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    showTimePicker = true
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Reminder time",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = formatReminderTime(pickedHour, pickedMinute),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ).tabular(),
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(ShiftlyShapes.Chip)
                        .background(colors.azureAccent.copy(alpha = 0.14f), ShiftlyShapes.Chip)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.AccessTime,
                            contentDescription = null,
                            tint = colors.azureAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Custom time",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.azureAccent
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Quick presets",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.textSecondary
            )
            QUICK_REMINDER_PRESETS.chunked(3).forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPresets.forEach { (h, m) ->
                        SettingsSelectableChip(
                            label = formatReminderTime(h, m),
                            selected = pickedHour == h && pickedMinute == m,
                            onClick = {
                                pickedHour = h
                                pickedMinute = m
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Text(
            text = if (notificationsEnabled) {
                "Sends a reminder once per day if you have not logged a shift yet."
            } else {
                "Turn on Notifications in Settings to receive daily shift reminders."
            },
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontSize = 12.sp
            ),
            color = colors.textMuted
        )

        ShiftlyBlueSaveButton(
            text = "Save reminder time",
            onClick = {
                haptics.confirm()
                onSave(pickedHour, pickedMinute)
                onDismiss()
            }
        )
    }

    if (showTimePicker) {
        ShiftlyTimePickerDialog(
            initialHour = pickedHour,
            initialMinute = pickedMinute,
            title = "Reminder time",
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                pickedHour = h
                pickedMinute = m
                showTimePicker = false
            }
        )
    }
}

// =============================================================================
// 3. Customizable Default Meal Break Sheet
// =============================================================================

private val QUICK_BREAK_PRESETS = listOf(0, 15, 30, 45, 60, 90)

private fun formatBreakHeroDisplay(minutes: Int): String {
    val safe = minutes.coerceIn(0, 180)
    if (safe <= 0) return "None"
    val hrs = safe / 60
    val rem = safe % 60
    return when {
        hrs == 0 -> "$rem min"
        rem == 0 -> if (hrs == 1) "1 hr" else "$hrs hrs"
        else -> "${hrs}h ${rem}m"
    }
}

private fun formatBreakChipLabel(minutes: Int): String = when (minutes) {
    0 -> "None"
    60 -> "1 hr"
    90 -> "1h 30m"
    else -> "${minutes}m"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDefaultBreakSheet(
    currentMinutes: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    var minutes by remember(currentMinutes) { mutableIntStateOf(currentMinutes.coerceIn(0, 180)) }
    var minutesInput by remember(currentMinutes) {
        mutableStateOf(currentMinutes.coerceIn(0, 180).toString())
    }

    fun applyMinutes(next: Int) {
        val clamped = next.coerceIn(0, 180)
        minutes = clamped
        minutesInput = clamped.toString()
    }

    val heroColor by animateColorAsState(
        targetValue = if (minutes > 0) colors.textPrimary else colors.textMuted,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "breakHeroColor"
    )

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        ShiftlySheetHeader(
            title = "Default meal break",
            trailingContent = { SettingsSheetCloseButton(onDismiss) }
        )

        // Centered hero duration + spacious stepper & direct minute entry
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
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formatBreakHeroDisplay(minutes),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            letterSpacing = (-0.5).sp
                        ).tabular(),
                        color = heroColor,
                        maxLines = 1
                    )
                    Text(
                        text = if (minutes <= 0) {
                            "No unpaid break deducted on new shifts"
                        } else {
                            "Unpaid break deducted from each new shift"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted,
                        textAlign = TextAlign.Center
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.divider)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val canMinus = minutes > 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(ShiftlyShapes.Control)
                            .background(
                                color = if (canMinus) colors.card else colors.inputSurface,
                                shape = ShiftlyShapes.Control
                            )
                            .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                            .shiftlyPressClickable(enabled = canMinus, role = Role.Button) {
                                haptics.lightTick()
                                applyMinutes(minutes - 5)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "− 5m",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ).tabular(),
                            color = if (canMinus) colors.textPrimary else colors.disabledContent
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1.15f)
                            .height(44.dp)
                            .clip(ShiftlyShapes.Control)
                            .background(colors.card, ShiftlyShapes.Control)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        BasicTextField(
                            value = minutesInput,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(3)
                                minutesInput = digits
                                val parsed = digits.toIntOrNull()
                                minutes = when {
                                    parsed != null -> parsed.coerceIn(0, 180)
                                    digits.isEmpty() -> 0
                                    else -> minutes
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            cursorBrush = SolidColor(colors.azureAccent),
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            ).tabular(),
                            modifier = Modifier.defaultMinSize(minWidth = 34.dp)
                        )
                        Text(
                            text = "min",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = colors.textMuted
                        )
                    }

                    val canPlus = minutes < 180
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(ShiftlyShapes.Control)
                            .background(
                                color = if (canPlus) colors.card else colors.inputSurface,
                                shape = ShiftlyShapes.Control
                            )
                            .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                            .shiftlyPressClickable(enabled = canPlus, role = Role.Button) {
                                haptics.lightTick()
                                applyMinutes(minutes + 5)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+ 5m",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ).tabular(),
                            color = if (canPlus) colors.textPrimary else colors.disabledContent
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Quick pick",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            QUICK_BREAK_PRESETS.chunked(3).forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPresets.forEach { preset ->
                        SettingsSelectableChip(
                            label = formatBreakChipLabel(preset),
                            selected = minutes == preset,
                            onClick = { applyMinutes(preset) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        ShiftlyBlueSaveButton(
            text = "Save",
            onClick = {
                haptics.confirm()
                onSave(minutes.coerceIn(0, 180))
                onDismiss()
            }
        )
    }
}

// =============================================================================
// 4. Customizable Expense Categories Full Screen (Add, Rename, Remove + Show/Hide Defaults)
// =============================================================================

@Composable
fun SettingsCustomCategoriesSheet(
    customCategories: List<String>,
    hiddenDefaultCategories: List<String>,
    onAddCategory: (String) -> Unit,
    onRenameCategory: (oldName: String, newName: String) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onToggleDefaultCategory: (String) -> Unit,
    onResetDefaultCategories: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    var newName by remember { mutableStateOf("") }
    var editingCategory by remember { mutableStateOf<String?>(null) }
    var editingDraft by remember { mutableStateOf("") }

    val allExistingLower = remember(customCategories) {
        (ExpenseCategoryCatalog.DEFAULT_CATEGORIES + customCategories)
            .map { it.lowercase() }
            .toSet()
    }
    val cleanInput = newName.trim().replace(Regex("\\s+"), " ").take(24)
    val canAdd = cleanInput.isNotEmpty() && cleanInput.lowercase() !in allExistingLower

    val availableSuggestions = remember(allExistingLower) {
        ExpenseCategoryCatalog.QUICK_SUGGESTIONS.filter { it.lowercase() !in allExistingLower }
    }
    val hiddenDefaultLower = remember(hiddenDefaultCategories) {
        hiddenDefaultCategories.map { it.lowercase() }.toSet()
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
                .imePadding()
                .shiftlyScreenEntrance()
        ) {
            ShiftlySubScreenTopBar(
                title = "Expense categories",
                onBack = onDismiss
            )

            val scrollState = rememberScrollState()
            val showTopFade by remember(scrollState) {
                derivedStateOf { scrollState.value > 0 }
            }
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
                label = "categoriesTopFade"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. Add new category section
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Add category",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .semantics { heading() }
                        )
                        Surface(
                            shape = ShiftlyShapes.Card,
                            color = colors.card,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                .clip(ShiftlyShapes.Card)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                                .animateContentSize(ShiftlyMotion.sizeSpring(reduceMotion))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(ShiftlyShapes.Control)
                                            .background(colors.inputSurface, ShiftlyShapes.Control)
                                            .shiftlyCardDepthOutline(
                                                ShiftlyShapes.Control,
                                                ShiftlyOutlineVariant.INPUT
                                            )
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (newName.isEmpty()) {
                                            Text(
                                                text = "e.g. Coffee, Groceries, Pets",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontSize = 14.sp
                                                ),
                                                color = colors.textMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        BasicTextField(
                                            value = newName,
                                            onValueChange = { if (it.length <= 24) newName = it },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                capitalization = KeyboardCapitalization.Words
                                            ),
                                            cursorBrush = SolidColor(colors.azureAccent),
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp,
                                                color = colors.textPrimary
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            if (canAdd) {
                                                haptics.confirm()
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
                                        modifier = Modifier.height(48.dp)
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

                                AnimatedVisibility(
                                    visible = availableSuggestions.isNotEmpty(),
                                    enter = ShiftlyMotion.expandEnter(reduceMotion),
                                    exit = ShiftlyMotion.shrinkExit(reduceMotion)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(1.dp)
                                                .background(colors.divider)
                                        )
                                        Text(
                                            text = "Quick add",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = colors.textMuted
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            availableSuggestions.forEach { suggestion ->
                                                Row(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(colors.inputSurface, CircleShape)
                                                        .shiftlyCardDepthOutline(
                                                            CircleShape,
                                                            ShiftlyOutlineVariant.INPUT
                                                        )
                                                        .shiftlyPressClickable(role = Role.Button) {
                                                            haptics.lightTick()
                                                            onAddCategory(suggestion)
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = PhosphorIcons.Add,
                                                        contentDescription = null,
                                                        tint = colors.azureAccent,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = suggestion,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.Medium,
                                                            fontSize = 12.sp
                                                        ),
                                                        color = colors.textPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Custom categories section
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Custom categories",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier.semantics { heading() }
                            )
                            if (customCategories.isNotEmpty()) {
                                Text(
                                    text = "${customCategories.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    ).tabular(),
                                    color = colors.textMuted
                                )
                            }
                        }

                        Surface(
                            shape = ShiftlyShapes.Card,
                            color = colors.card,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                .clip(ShiftlyShapes.Card)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                                .animateContentSize(ShiftlyMotion.sizeSpring(reduceMotion))
                        ) {
                            if (customCategories.isEmpty()) {
                                Text(
                                    text = "No custom categories yet. Add one above or pick from quick add.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.textMuted,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 18.dp)
                                )
                            } else {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    customCategories.forEachIndexed { idx, category ->
                                        val isEditingThis = editingCategory == category
                                        if (isEditingThis) {
                                            val cleanRename = editingDraft.trim().replace(Regex("\\s+"), " ").take(24)
                                            val canSaveRename = cleanRename.isNotEmpty() &&
                                                !ExpenseCategoryCatalog.isDefaultCategory(cleanRename) &&
                                                (cleanRename.equals(category, ignoreCase = true) ||
                                                    customCategories.none { it.equals(cleanRename, ignoreCase = true) })
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(ShiftlyShapes.Control)
                                                        .background(colors.inputSurface, ShiftlyShapes.Control)
                                                        .shiftlyCardDepthOutline(
                                                            ShiftlyShapes.Control,
                                                            ShiftlyOutlineVariant.INPUT
                                                        )
                                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                                ) {
                                                    BasicTextField(
                                                        value = editingDraft,
                                                        onValueChange = { if (it.length <= 24) editingDraft = it },
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(
                                                            capitalization = KeyboardCapitalization.Words
                                                        ),
                                                        cursorBrush = SolidColor(colors.azureAccent),
                                                        textStyle = MaterialTheme.typography.titleSmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.Medium,
                                                            fontSize = 14.sp,
                                                            color = colors.textPrimary
                                                        ),
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (canSaveRename) {
                                                            haptics.confirm()
                                                            if (cleanRename != category) {
                                                                onRenameCategory(category, cleanRename)
                                                            }
                                                            editingCategory = null
                                                        }
                                                    },
                                                    enabled = canSaveRename,
                                                    modifier = Modifier.size(38.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = PhosphorIcons.Check,
                                                        contentDescription = "Save rename",
                                                        tint = if (canSaveRename) colors.azureAccent else colors.disabledContent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        haptics.lightTick()
                                                        editingCategory = null
                                                    },
                                                    modifier = Modifier.size(38.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = PhosphorIcons.Close,
                                                        contentDescription = "Cancel rename",
                                                        tint = colors.textMuted,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 52.dp)
                                                    .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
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
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = {
                                                            haptics.lightTick()
                                                            editingCategory = category
                                                            editingDraft = category
                                                        },
                                                        modifier = Modifier.size(38.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = PhosphorIcons.Edit,
                                                            contentDescription = "Rename $category",
                                                            tint = colors.textMuted,
                                                            modifier = Modifier.size(17.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            haptics.lightTick()
                                                            onRemoveCategory(category)
                                                        },
                                                        modifier = Modifier.size(38.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = PhosphorIcons.DeleteOutline,
                                                            contentDescription = "Remove $category",
                                                            tint = colors.textMuted,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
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

                    // 3. Built-in categories section
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Built-in categories",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier.semantics { heading() }
                            )
                            if (hiddenDefaultCategories.isNotEmpty()) {
                                Text(
                                    text = "Show all",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.azureAccent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .shiftlyPressClickable(role = Role.Button) {
                                            haptics.lightTick()
                                            onResetDefaultCategories()
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ExpenseCategoryCatalog.TOGGLEABLE_DEFAULT_CATEGORIES.forEach { defaultCat ->
                                    val isVisible = defaultCat.lowercase() !in hiddenDefaultLower
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 54.dp)
                                            .shiftlyPressClickable(role = Role.Switch) {
                                                onToggleDefaultCategory(defaultCat)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = defaultCat,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 15.sp
                                            ),
                                            color = if (isVisible) colors.textPrimary else colors.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ShiftlyIosSwitch(
                                            checked = isVisible,
                                            onCheckedChange = { onToggleDefaultCategory(defaultCat) }
                                        )
                                    }
                                    SettingsGroupDivider()
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp)
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Other",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 15.sp
                                        ),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Always shown",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 12.sp
                                        ),
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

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

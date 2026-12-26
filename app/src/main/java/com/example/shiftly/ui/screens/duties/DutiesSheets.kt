package com.example.shiftly.ui.screens.duties

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyManualTimeRangeDialog
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.navigation.QuickAddWalletOption
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.navigation.QuickShiftFormContent
import com.example.shiftly.ui.screens.BankBrandCatalog
import com.example.shiftly.ui.screens.BankBrandLogo
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.PayVarianceCalculator
import com.example.shiftly.utils.PayVarianceStatus
import com.example.shiftly.utils.PhilippineHolidayCalendar
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import com.example.shiftly.utils.WageDetails
import com.example.shiftly.utils.WalletBalanceCalculator
import kotlin.math.abs
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private fun to12HourParts(hour24: Int): Pair<Int, Boolean> {
    val normalized = ((hour24 % 24) + 24) % 24
    val isPm = normalized >= 12
    val hour12 = when {
        normalized == 0 -> 12
        normalized > 12 -> normalized - 12
        else -> normalized
    }
    return hour12 to isPm
}

private fun format12HourTime(time: LocalTime): String {
    val (h12, isPm) = to12HourParts(time.hour)
    val amPm = if (isPm) "PM" else "AM"
    return String.format(java.util.Locale.US, "%02d:%02d %s", h12, time.minute, amPm)
}

@Composable
fun ManualTimeEntryBottomSheet(
    initialStartHour: Int,
    initialStartMinute: Int,
    initialEndHour: Int,
    initialEndMinute: Int,
    title: String = "Enter manually",
    onDismiss: () -> Unit,
    onConfirm: (startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit
) {
    ShiftlyManualTimeRangeDialog(
        initialStartHour = initialStartHour,
        initialStartMinute = initialStartMinute,
        initialEndHour = initialEndHour,
        initialEndMinute = initialEndMinute,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayTypePickerBottomSheet(
    selectedDayType: DayType,
    onSelect: (DayType) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        ShiftlySheetHeader(
            title = "Day type",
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
                        tint = if (colors.isDark) PureWhite else colors.textPrimary,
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
                DayType.orderedForSelection.forEach { option ->
                    val isSelected = option == selectedDayType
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
                                onSelect(option)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .semantics(mergeDescendants = true) {
                                selected = isSelected
                                contentDescription = option.label
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 15.sp
                            ),
                            color = if (isSelected) colors.onAccent else colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(8.dp))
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
fun CompactShiftScheduleGrid(
    date: LocalDate,
    startHour24: Int,
    startMinute: Int,
    endHour24: Int,
    endMinute: Int,
    hasChosenTime: Boolean,
    selectedDayType: DayType,
    isEditing: Boolean,
    showPresets: Boolean,
    matchedPresetLabel: String?,
    hasPresets: Boolean,
    shiftNote: String,
    workdayCostText: String,
    currencySymbol: String,
    onDateChanged: (LocalDate) -> Unit,
    onManualTimeConfirmed: (startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit,
    onDayTypeClick: () -> Unit,
    onPresetTimeClick: () -> Unit,
    onShiftNoteChange: (String) -> Unit,
    onWorkdayCostChange: (String) -> Unit,
    labelFontSize: TextUnit = 13.sp,
    iconTint: Color = if (ShiftlyColors.current.isDark) PureWhite else ShiftlyColors.current.textPrimary,
    onChildPickerVisibleChange: (Boolean) -> Unit = {}
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showManualTimeSheet by remember { mutableStateOf(false) }

    LaunchedEffect(showDatePicker, showManualTimeSheet) {
        onChildPickerVisibleChange(showDatePicker || showManualTimeSheet)
    }

    val startLocal = remember(startHour24, startMinute) { LocalTime.of(startHour24, startMinute) }
    val endLocal = remember(endHour24, endMinute) { LocalTime.of(endHour24, endMinute) }
    val dayTypeLabel = selectedDayType.shortLabel
    val hasManualTime = hasChosenTime && (!showPresets || matchedPresetLabel == null)
    val compactManualRange = remember(startHour24, startMinute, endHour24, endMinute) {
        "${ShiftlyFormatters.formatCompact12h(startHour24, startMinute)} – ${ShiftlyFormatters.formatCompact12h(endHour24, endMinute)}"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Date",
                value = date.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconVector = PhosphorIcons.CalendarToday,
                leadingIconTint = iconTint,
                labelFontSize = labelFontSize,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Day type",
                value = dayTypeLabel,
                onClick = onDayTypeClick,
                labelFontSize = labelFontSize,
                showChevron = true,
                trailingIconTint = iconTint,
                modifier = Modifier.weight(1f)
            )
        }

        if (showPresets) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                ShiftlyBoldSelectorField(
                    label = "Scheduled time",
                    value = matchedPresetLabel ?: if (hasPresets) "Select time" else "Add time",
                    valueColor = if (matchedPresetLabel != null) colors.textPrimary else colors.textMuted,
                    onClick = onPresetTimeClick,
                    leadingIconVector = PhosphorIcons.AccessTime,
                    leadingIconTint = iconTint,
                    labelFontSize = labelFontSize,
                    isTabular = true,
                    showChevron = false,
                    centerContent = true,
                    modifier = Modifier.weight(1f)
                )

                ShiftlyBoldSelectorField(
                    label = "Manual time",
                    value = if (hasManualTime) compactManualRange else "Enter manually",
                    valueColor = if (hasManualTime) colors.textPrimary else colors.textMuted,
                    onClick = { showManualTimeSheet = true },
                    leadingIconVector = PhosphorIcons.AccessTime,
                    leadingIconTint = iconTint,
                    labelFontSize = labelFontSize,
                    isTabular = true,
                    showChevron = false,
                    centerContent = true,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            val manualInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    haptics.lightTick()
                    showManualTimeSheet = true
                },
                interactionSource = manualInteraction,
                shape = ShiftlyShapes.Control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.inputSurface,
                    contentColor = colors.textPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .shiftlyPressEffect(manualInteraction)
            ) {
                Icon(
                    imageVector = PhosphorIcons.AccessTime,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val timeRangeText = "${format12HourTime(startLocal)} – ${format12HourTime(endLocal)}"
                Text(
                    text = timeRangeText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ).tabular(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldTextField(
                label = "Shift note",
                value = shiftNote,
                onValueChange = onShiftNoteChange,
                placeholder = "Optional",
                labelFontSize = labelFontSize,
                modifier = Modifier.weight(1f)
            )

            ShiftlyFormTextField(
                label = "Workday cost",
                value = workdayCostText,
                onValueChange = onWorkdayCostChange,
                placeholder = "0",
                leadingPrefix = currencySymbol,
                labelFontSize = labelFontSize,
                keyboardType = KeyboardType.Decimal,
                isTabular = true,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showDatePicker) {
        ShiftlyDatePickerDialog(
            initialDate = date,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                onDateChanged(picked)
                showDatePicker = false
            }
        )
    }

    if (showManualTimeSheet) {
        ManualTimeEntryBottomSheet(
            initialStartHour = startHour24,
            initialStartMinute = startMinute,
            initialEndHour = endHour24,
            initialEndMinute = endMinute,
            title = if (isEditing) "Edit time" else "Enter manually",
            onDismiss = { showManualTimeSheet = false },
            onConfirm = { sH, sM, eH, eM ->
                onManualTimeConfirmed(sH, sM, eH, eM)
                showManualTimeSheet = false
            }
        )
    }
}

@Composable
fun EstimatedPayBreakdownCard(
    totalMinutes: Long,
    currencySymbol: String,
    wageDetails: WageDetails,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.inputSurface,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .shiftlyCardDepthOutline(RoundedCornerShape(18.dp), ShiftlyOutlineVariant.INPUT)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estimated pay",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = formatDurationCompact(totalMinutes),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ).tabular(),
                    color = colors.textSecondary
                )
            }

            EstimatedPayBreakdownRow(
                label = "Regular",
                amountText = formatHomeCurrency(currencySymbol, wageDetails.regularPay),
                valueColor = colors.textPrimary
            )
            EstimatedPayBreakdownRow(
                label = "Night diff",
                amountText = formatHomeCurrency(currencySymbol, wageDetails.nightDiffPay),
                valueColor = colors.nightDiffPurple
            )
            EstimatedPayBreakdownRow(
                label = "Overtime",
                amountText = formatHomeCurrency(currencySymbol, wageDetails.overtimePay),
                valueColor = colors.azureAccent
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = formatHomeCurrency(currencySymbol, wageDetails.totalEarned),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ).tabular(),
                    color = colors.mintTextOnSurface
                )
            }
        }
    }
}

@Composable
private fun EstimatedPayBreakdownRow(
    label: String,
    amountText: String,
    valueColor: Color
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
            color = colors.textSecondary
        )
        Text(
            text = amountText,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ).tabular(),
            color = valueColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ScheduledTimePickerBottomSheet(
    presets: List<ShiftTimePreset>,
    selectedPreset: ShiftTimePreset?,
    initialStartHour: Int = 9,
    initialStartMinute: Int = 0,
    initialEndHour: Int = 17,
    initialEndMinute: Int = 0,
    onSelect: (ShiftTimePreset) -> Unit,
    onAddPreset: (startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit,
    onDeletePreset: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddTimeSheet by remember { mutableStateOf(false) }
    var pendingDeletePreset by remember { mutableStateOf<ShiftTimePreset?>(null) }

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
                    .imePadding()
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

                ShiftlySheetHeader(
                    title = "Scheduled time",
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val addInteraction = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(CircleShape)
                                    .background(colors.azureAccent.copy(alpha = 0.14f), CircleShape)
                                    .shiftlyPressEffect(addInteraction)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showAddTimeSheet = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Add,
                                    contentDescription = null,
                                    tint = if (colors.isDark) PureWhite else colors.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add time",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                            }
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDismiss()
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Close",
                                    tint = if (colors.isDark) PureWhite else colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                )

                if (presets.isEmpty()) {
                    val emptyShape = ShiftlyShapes.Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(emptyShape)
                            .background(colors.inputSurface)
                            .shiftlyCardDepthOutline(emptyShape, ShiftlyOutlineVariant.INPUT)
                            .padding(horizontal = 16.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No saved schedules yet",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        presets.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { preset ->
                                    val isSelected = selectedPreset != null &&
                                        selectedPreset.startHour24 == preset.startHour24 &&
                                        selectedPreset.startMinute == preset.startMinute &&
                                        selectedPreset.endHour24 == preset.endHour24 &&
                                        selectedPreset.endMinute == preset.endMinute
                                    val tileShape = RoundedCornerShape(18.dp)

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 52.dp)
                                            .clip(tileShape)
                                            .background(
                                                if (isSelected) colors.azurePrimary else colors.inputSurface,
                                                tileShape
                                            )
                                            .then(
                                                if (!isSelected) {
                                                    Modifier.shiftlyCardDepthOutline(tileShape, ShiftlyOutlineVariant.INPUT)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .combinedClickable(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onSelect(preset)
                                                    onDismiss()
                                                },
                                                onLongClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    pendingDeletePreset = preset
                                                }
                                            )
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ShiftlyFormatters.sanitizePresetLabel(preset.label),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            ).tabular(),
                                            color = if (isSelected) colors.onAccent else colors.textPrimary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTimeSheet) {
        AddScheduledTimeBottomSheet(
            initialStartHour = initialStartHour,
            initialStartMinute = initialStartMinute,
            initialEndHour = initialEndHour,
            initialEndMinute = initialEndMinute,
            onDismiss = { showAddTimeSheet = false },
            onConfirm = { sH, sM, eH, eM ->
                onAddPreset(sH, sM, eH, eM)
                showAddTimeSheet = false
            }
        )
    }

    pendingDeletePreset?.let { presetToDelete ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete scheduled time?",
            message = "Delete \"${ShiftlyFormatters.sanitizePresetLabel(presetToDelete.label)}\"?",
            confirmLabel = "Delete",
            confirmButtonColor = colors.coralBright,
            onDismiss = { pendingDeletePreset = null },
            onConfirm = {
                onDeletePreset(presetToDelete.id)
                pendingDeletePreset = null
            }
        )
    }
}

@Composable
fun AddScheduledTimeBottomSheet(
    initialStartHour: Int = 9,
    initialStartMinute: Int = 0,
    initialEndHour: Int = 17,
    initialEndMinute: Int = 0,
    onDismiss: () -> Unit,
    onConfirm: (startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit
) {
    ShiftlyManualTimeRangeDialog(
        initialStartHour = initialStartHour,
        initialStartMinute = initialStartMinute,
        initialEndHour = initialEndHour,
        initialEndMinute = initialEndMinute,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualShiftBottomSheet(
    selectedDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    presets: List<ShiftTimePreset> = ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS,
    title: String = "Log shift",
    confirmButtonText: String = "Save shift",
    initialStartHour24: Int = 14,
    initialStartMinute: Int = 0,
    initialEndHour24: Int = 18,
    initialEndMinute: Int = 0,
    initialNote: String = "",
    initialDayType: DayType = DayType.ORDINARY,
    initialWorkdayCost: Double = 0.0,
    initialBreakMinutes: Int = 0,
    isEditing: Boolean = false,
    showPresets: Boolean = true,
    blockedEpochDays: Set<Long> = emptySet(),
    onSwitchToEdit: ((LocalDate) -> Unit)? = null,
    onSavePreset: (startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _ -> },
    onDeletePreset: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (
        date: LocalDate,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        note: String,
        dayType: DayType,
        workdayCost: Double,
        breakMinutes: Int
    ) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var hasChildPickerOpen by remember { mutableStateOf(false) }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        dragHandleAlpha = if (hasChildPickerOpen) 0f else 1f,
        verticalSpacing = 12.dp
    ) {
        ShiftlySheetHeader(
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

        QuickShiftFormContent(
            defaultDate = selectedDate,
            hourlyRate = hourlyRate,
            currencySymbol = currencySymbol,
            savedPresets = if (showPresets || presets.isNotEmpty()) presets else emptyList(),
            defaultBreakMinutes = initialBreakMinutes,
            initialStartHour24 = initialStartHour24,
            initialStartMinute = initialStartMinute,
            initialEndHour24 = initialEndHour24,
            initialEndMinute = initialEndMinute,
            initialNote = initialNote,
            initialDayType = initialDayType,
            initialWorkdayCost = initialWorkdayCost,
            isEditing = isEditing,
            confirmButtonText = confirmButtonText,
            blockedEpochDays = blockedEpochDays,
            onSwitchToEdit = onSwitchToEdit,
            onChildPickerVisibleChange = { hasChildPickerOpen = it },
            onSavePreset = onSavePreset,
            onDeletePreset = onDeletePreset,
            onSave = onSave
        )
    }
}

@Composable
fun ManualShiftSheetContent(
    selectedDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    presets: List<ShiftTimePreset> = ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS,
    title: String = "Log shift",
    confirmButtonText: String = "Save shift",
    initialStartHour24: Int = 14,
    initialStartMinute: Int = 0,
    initialEndHour24: Int = 18,
    initialEndMinute: Int = 0,
    initialNote: String = "",
    initialDayType: DayType = DayType.ORDINARY,
    initialWorkdayCost: Double = 0.0,
    initialBreakMinutes: Int = 0,
    isEditing: Boolean = false,
    showPresets: Boolean = true,
    blockedEpochDays: Set<Long> = emptySet(),
    onSwitchToEdit: ((LocalDate) -> Unit)? = null,
    onSavePreset: (startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _ -> },
    onDeletePreset: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (
        date: LocalDate,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        note: String,
        dayType: DayType,
        workdayCost: Double,
        breakMinutes: Int
    ) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShiftlySheetHeader(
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

        QuickShiftFormContent(
            defaultDate = selectedDate,
            hourlyRate = hourlyRate,
            currencySymbol = currencySymbol,
            savedPresets = if (showPresets || presets.isNotEmpty()) presets else emptyList(),
            defaultBreakMinutes = initialBreakMinutes,
            initialStartHour24 = initialStartHour24,
            initialStartMinute = initialStartMinute,
            initialEndHour24 = initialEndHour24,
            initialEndMinute = initialEndMinute,
            initialNote = initialNote,
            initialDayType = initialDayType,
            initialWorkdayCost = initialWorkdayCost,
            isEditing = isEditing,
            confirmButtonText = confirmButtonText,
            blockedEpochDays = blockedEpochDays,
            onSwitchToEdit = onSwitchToEdit,
            onSavePreset = onSavePreset,
            onDeletePreset = onDeletePreset,
            onSave = onSave
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftDayPreviewBottomSheet(
    shifts: List<ShiftEntity>,
    currencySymbol: String,
    onEdit: (ShiftEntity) -> Unit,
    onDelete: (ShiftEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val leadShift = shifts.firstOrNull() ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val zone = remember { ZoneId.systemDefault() }
    val fullDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMMM d, yyyy", locale) }
    val weekdayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEEE", locale) }
    val dividerColor = colors.divider

    val shiftLocalDate = remember(leadShift.dateEpochDay) {
        LocalDate.ofEpochDay(leadShift.dateEpochDay)
    }
    val fullDateText = remember(shiftLocalDate, fullDateFormatter) {
        shiftLocalDate.format(fullDateFormatter)
    }
    val weekdayText = remember(shiftLocalDate, weekdayFormatter) {
        shiftLocalDate.format(weekdayFormatter)
    }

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
                    .imePadding()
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

                if (shifts.size == 1) {
                    val shift = leadShift
                    val dayTypeLabel = remember(shift.dayType) {
                        runCatching { DayType.valueOf(shift.dayType).shortLabel }.getOrNull() ?: shift.dayType
                    }
                    val timeRangeText = remember(shift.timeInMillis, shift.timeOutMillis, shift.breakMinutes, zone) {
                        val start = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime()
                        val end = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime()
                        val base = "${format12HourTime(start)} – ${format12HourTime(end)}"
                        if (shift.breakMinutes > 0) "$base · ${shift.breakMinutes}m break" else base
                    }
                    val wageDetails = remember(
                        shift.timeInMillis,
                        shift.timeOutMillis,
                        shift.lockedHourlyRate,
                        shift.dayType,
                        shift.breakMinutes
                    ) {
                        WageCalculator.calculateTotalEarned(
                            startMillis = shift.timeInMillis,
                            endMillis = shift.timeOutMillis,
                            hourlyRate = shift.lockedHourlyRate,
                            dayTypeStr = shift.dayType,
                            breakMinutes = shift.breakMinutes
                        )
                    }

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
                                text = fullDateText,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold
                                ).tabular(),
                                color = colors.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = "$weekdayText · $dayTypeLabel",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onDelete(shift) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Delete,
                                    contentDescription = "Delete shift",
                                    tint = colors.iconNeutral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Close",
                                    tint = colors.iconNeutral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .oledFlatSurface(
                                shape = CircleShape,
                                backgroundColor = colors.inputSurface,
                                borderColor = Color.Transparent
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.AccessTime,
                            contentDescription = null,
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = timeRangeText,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ).tabular(),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (shift.overtimeNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.inputSurface,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .shiftlyCardDepthOutline(RoundedCornerShape(18.dp), ShiftlyOutlineVariant.INPUT)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Note",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = shift.overtimeNote,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }

                    EstimatedPayBreakdownCard(
                        totalMinutes = wageDetails.regularBaseMinutes,
                        currencySymbol = currencySymbol,
                        wageDetails = wageDetails
                    )

                    ShiftlyBlueSaveButton(
                        text = "Edit shift",
                        onClick = {
                            haptics.lightTick()
                            onEdit(shift)
                        }
                    )
                } else {
                    val dayTotalEarned = shifts.sumOf { it.totalEarned }
                    val dayTotalMinutes = shifts.sumOf { it.durationMinutes.toLong() }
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
                                text = fullDateText,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold
                                ).tabular(),
                                color = colors.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = "$weekdayText · ${shifts.size} shifts · ${formatDurationCompact(dayTotalMinutes)} · ${formatHomeCurrency(currencySymbol, dayTotalEarned)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ).tabular(),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Close,
                                contentDescription = "Close",
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ShiftlyShapes.Card)
                            .background(colors.inputSurface, ShiftlyShapes.Card)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
                    ) {
                        shifts.sortedBy { it.timeInMillis }.forEachIndexed { idx, shift ->
                            val start = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime()
                            val end = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime()
                            val timeStr = "${format12HourTime(start)} – ${format12HourTime(end)}"
                            val meta = buildList {
                                add(formatDurationCompact(shift.durationMinutes.toLong()))
                                if (shift.breakMinutes > 0) add("${shift.breakMinutes}m break")
                                if (shift.overtimeNote.isNotBlank()) add(shift.overtimeNote)
                            }.joinToString(" · ")

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        onEdit(shift)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = timeStr,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        ).tabular(),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 12.sp
                                        ).tabular(),
                                        color = colors.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = formatHomeCurrency(currencySymbol, shift.totalEarned),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ).tabular(),
                                        color = colors.mintTextOnSurface,
                                        maxLines = 1
                                    )
                                    IconButton(
                                        onClick = { onDelete(shift) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.DeleteOutline,
                                            contentDescription = "Delete shift",
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            if (idx < shifts.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                        .height(1.dp)
                                        .background(dividerColor)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Immutable
data class PendingPaydayDeposit(
    val title: String,
    val dateRange: String,
    val estimatedAmount: Double,
    val depositNote: String,
    val isNetAfterDeductions: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaydayDepositComparisonBottomSheet(
    pendingDeposit: PendingPaydayDeposit,
    currencySymbol: String,
    wallets: List<QuickAddWalletOption>,
    onConfirmDeposit: (walletKey: String, walletDisplayName: String, actualAmount: Double) -> Unit,
    onAddWallet: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val defaultWalletKey = remember(wallets) {
        wallets.firstOrNull { it.isCard }?.key
            ?: wallets.firstOrNull()?.key
            ?: WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY
    }
    var selectedWalletKey by remember(pendingDeposit, defaultWalletKey) {
        mutableStateOf(defaultWalletKey)
    }
    val selectedWallet = remember(wallets, selectedWalletKey) {
        wallets.firstOrNull { it.key.equals(selectedWalletKey, ignoreCase = true) }
            ?: wallets.firstOrNull()
    }
    val selectedWalletLabel = selectedWallet?.displayName
        ?: WalletBalanceCalculator.displayWalletLabel(selectedWalletKey)

    var actualPayText by remember(pendingDeposit) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(pendingDeposit.estimatedAmount))
    }
    var showWalletPicker by remember { mutableStateOf(false) }

    val parsedActual = remember(actualPayText) {
        actualPayText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
    }
    val comparison = remember(pendingDeposit.estimatedAmount, parsedActual) {
        if (parsedActual > 0.004) {
            PayVarianceCalculator.compare(pendingDeposit.estimatedAmount, parsedActual)
        } else {
            PayVarianceCalculator.compare(pendingDeposit.estimatedAmount, null)
        }
    }
    val hasModifiedAmount = parsedActual > 0.004 && comparison.status != PayVarianceStatus.EXACT

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = true
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                        text = "Deposit payday",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "${pendingDeposit.title} × ${pendingDeposit.dateRange}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.5.sp
                        ),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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

            // Live Estimated vs. Actual comparison card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (pendingDeposit.isNetAfterDeductions) "Estimated net pay" else "Estimated pay",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = colors.textSecondary
                    )
                    Text(
                        text = formatHomeCurrency(currencySymbol, pendingDeposit.estimatedAmount),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(1.dp)
                        .background(colors.divider)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Actual pay received",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary
                        )
                        if (hasModifiedAmount) {
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = colors.azureAccent,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        haptics.lightTick()
                                        actualPayText = ShiftlyFormatters.formatEditableDecimal(
                                            pendingDeposit.estimatedAmount
                                        )
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    ShiftlyFormTextField(
                        label = "Amount",
                        value = actualPayText,
                        onValueChange = { raw ->
                            actualPayText = ShiftlyFormatters.filterDecimalInput(raw, maxDecimalPlaces = 2)
                        },
                        placeholder = "0",
                        leadingPrefix = currencySymbol,
                        keyboardType = KeyboardType.Decimal,
                        isTabular = true,
                        containerColor = colors.card
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(1.dp)
                        .background(colors.divider)
                )

                // Live positive / negative difference strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Difference",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = colors.textSecondary
                    )

                    val variance = comparison.variance ?: 0.0
                    val (badgeBg, badgeFg, badgeText) = when (comparison.status) {
                        PayVarianceStatus.POSITIVE -> Triple(
                            colors.mintContainer,
                            colors.mintTextOnSurface,
                            "+${formatHomeCurrency(currencySymbol, variance)} × Over"
                        )
                        PayVarianceStatus.NEGATIVE -> Triple(
                            colors.coralContainer,
                            colors.coralTextOnSurface,
                            "-${formatHomeCurrency(currencySymbol, abs(variance))} × Under"
                        )
                        PayVarianceStatus.EXACT -> Triple(
                            colors.card,
                            colors.textSecondary,
                            "${currencySymbol}0 × Exact"
                        )
                        PayVarianceStatus.NOT_DEPOSITED -> Triple(
                            Color.Transparent,
                            colors.textMuted,
                            "Enter actual pay"
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(badgeBg, CircleShape)
                            .padding(
                                horizontal = if (badgeBg == Color.Transparent) 0.dp else 10.dp,
                                vertical = 5.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ).tabular(),
                            color = badgeFg,
                            maxLines = 1
                        )
                    }
                }
            }

            // Wallet destination selector with bank logo & projected balance
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Deposit to",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                val matchedBrand = remember(selectedWalletLabel) {
                    BankBrandCatalog.match(selectedWalletLabel)
                }
                val currentBalance = selectedWallet?.balance ?: 0.0
                val projectedBalance = currentBalance + parsedActual

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 60.dp)
                        .clip(ShiftlyShapes.Card)
                        .background(colors.inputSurface, ShiftlyShapes.Card)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            showWalletPicker = true
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        if (matchedBrand != null) {
                            BankBrandLogo(
                                bankName = selectedWalletLabel,
                                size = 30.dp,
                                cornerRadius = 8.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.card),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = colors.iconNeutral,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = selectedWalletLabel,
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
                                text = if (parsedActual > 0.004) {
                                    "Balance ${formatHomeCurrency(currencySymbol, currentBalance)} -> ${formatHomeCurrency(currencySymbol, projectedBalance)}"
                                } else {
                                    "Balance ${formatHomeCurrency(currencySymbol, currentBalance)}"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = GoogleSansFontFamily,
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
                        contentDescription = "Choose wallet",
                        tint = colors.textMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            ShiftlyBlueSaveButton(
                text = if (parsedActual > 0.004) {
                    "Deposit ${formatHomeCurrency(currencySymbol, parsedActual)}"
                } else {
                    "Deposit to wallet"
                },
                enabled = parsedActual > 0.004,
                onClick = {
                    if (parsedActual > 0.004) {
                        onConfirmDeposit(selectedWalletKey, selectedWalletLabel, parsedActual)
                    }
                }
            )
        }
    }

    if (showWalletPicker) {
        QuickAddWalletPickerSheet(
            wallets = wallets,
            selectedWalletKey = selectedWalletKey,
            currencySymbol = currencySymbol,
            enteredAmount = 0.0,
            title = "Deposit to wallet",
            onSelect = { chosen ->
                selectedWalletKey = chosen.key
                showWalletPicker = false
            },
            onAddWallet = {
                showWalletPicker = false
                onAddWallet()
            },
            onDismiss = { showWalletPicker = false }
        )
    }
}

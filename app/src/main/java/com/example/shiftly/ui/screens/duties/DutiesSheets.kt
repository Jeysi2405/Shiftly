package com.example.shiftly.ui.screens.duties

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.R
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyOptionPickerBottomSheet
import com.example.shiftly.ui.components.ShiftlyPrimaryPillButton
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetCloseButton
import com.example.shiftly.ui.components.ShiftlySheetDragHandle
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import com.example.shiftly.utils.WageDetails
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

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

private val DUTIES_BUILTIN_SHIFT_PRESETS = listOf(
    ShiftTimePreset(
        id = "builtin_morning",
        label = "Morning (8:00 AM to 4:00 PM)",
        startHour24 = 8,
        startMinute = 0,
        endHour24 = 16,
        endMinute = 0
    ),
    ShiftTimePreset(
        id = "builtin_mid",
        label = "Mid (12:00 PM to 8:00 PM)",
        startHour24 = 12,
        startMinute = 0,
        endHour24 = 20,
        endMinute = 0
    ),
    ShiftTimePreset(
        id = "builtin_night",
        label = "Night (10:00 PM to 6:00 AM)",
        startHour24 = 22,
        startMinute = 0,
        endHour24 = 6,
        endMinute = 0
    )
)

private fun cleanPresetDisplayLabel(raw: String): String = raw
    .replace(" \u2014 ", " to ")
    .replace(" \u2013 ", " to ")
    .replace("\u2014", " to ")
    .replace("\u2013", " to ")
    .replace(" - ", " to ")
    .trim()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactShiftScheduleGrid(
    date: LocalDate,
    startHour24: Int,
    startMinute: Int,
    endHour24: Int,
    endMinute: Int,
    selectedDayType: DayType,
    matchedPresetLabel: String?,
    hasPresets: Boolean,
    shiftNote: String,
    onDateChanged: (LocalDate) -> Unit,
    onStartTimeChanged: (Int, Int) -> Unit,
    onEndTimeChanged: (Int, Int) -> Unit,
    onDayTypeClick: () -> Unit,
    onPresetTimeClick: () -> Unit,
    onShiftNoteChange: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val startLocal = remember(startHour24, startMinute) { LocalTime.of(startHour24, startMinute) }
    val endLocal = remember(endHour24, endMinute) { LocalTime.of(endHour24, endMinute) }
    val endsNextDay = !endLocal.isAfter(startLocal)
    val dayTypeLabel = remember(selectedDayType) {
        selectedDayType.holidayBadge?.let { "${selectedDayType.shortLabel} ($it)" }
            ?: selectedDayType.shortLabel
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShiftlyBoldSelectorField(
            label = "Scheduled Time",
            value = matchedPresetLabel ?: if (hasPresets) "Select scheduled time" else "No scheduled times",
            valueColor = if (matchedPresetLabel != null) PureWhite else Color(0xFF8E8E93),
            onClick = onPresetTimeClick,
            leadingIconRes = R.drawable.ic_lucide_clock,
            isTabular = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Start Time",
                value = format12HourTime(startLocal),
                onClick = { showStartTimePicker = true },
                leadingIconRes = R.drawable.ic_lucide_clock,
                isTabular = true,
                showChevron = false,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = if (endsNextDay) "End Time (+1 day)" else "End Time",
                value = format12HourTime(endLocal),
                onClick = { showEndTimePicker = true },
                labelColor = if (endsNextDay) PureWhite else Color(0xFF8E8E93),
                leadingIconRes = R.drawable.ic_lucide_clock,
                isTabular = true,
                showChevron = false,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Day Type",
                value = dayTypeLabel,
                onClick = onDayTypeClick,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Date",
                value = date.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconRes = R.drawable.ic_lucide_calendar,
                isTabular = true,
                showChevron = false,
                modifier = Modifier.weight(1f)
            )
        }

        ShiftlyBoldTextField(
            label = "Shift Note",
            value = shiftNote,
            onValueChange = onShiftNoteChange,
            placeholder = "Optional note"
        )
    }

    if (showDatePicker) {
        val initialMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        ShiftlyDialogShell(
            title = "Select Date",
            onDismiss = { showDatePicker = false },
            actionLabel = "Done",
            onAction = {
                datePickerState.selectedDateMillis?.let { millis ->
                    onDateChanged(
                        Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                    )
                }
                showDatePicker = false
            },
            horizontalOuterPadding = 12.dp,
            contentHorizontalPadding = 8.dp
        ) {
            DatePicker(
                state = datePickerState,
                title = null,
                headline = null,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = colors.surface,
                    titleContentColor = colors.textPrimary,
                    headlineContentColor = colors.textPrimary,
                    weekdayContentColor = colors.textSecondary,
                    subheadContentColor = colors.textSecondary,
                    yearContentColor = colors.textPrimary,
                    currentYearContentColor = colors.azureAccent,
                    selectedYearContentColor = colors.onAzurePrimary,
                    selectedYearContainerColor = colors.azurePrimary,
                    dayContentColor = colors.textPrimary,
                    disabledDayContentColor = colors.textSecondary.copy(alpha = 0.45f),
                    selectedDayContentColor = colors.onAzurePrimary,
                    selectedDayContainerColor = colors.azurePrimary,
                    todayContentColor = colors.azureAccent,
                    todayDateBorderColor = colors.azureAccent
                )
            )
        }
    }

    if (showStartTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = startHour24,
            initialMinute = startMinute,
            is24Hour = false
        )
        ShiftTimePickerDialog(
            title = "Start Time",
            timePickerState = timePickerState,
            onDismiss = { showStartTimePicker = false },
            onConfirm = {
                onStartTimeChanged(timePickerState.hour, timePickerState.minute)
                showStartTimePicker = false
            }
        )
    }

    if (showEndTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = endHour24,
            initialMinute = endMinute,
            is24Hour = false
        )
        ShiftTimePickerDialog(
            title = "End Time",
            timePickerState = timePickerState,
            onDismiss = { showEndTimePicker = false },
            onConfirm = {
                onEndTimeChanged(timePickerState.hour, timePickerState.minute)
                showEndTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShiftTimePickerDialog(
    title: String = "Select Time",
    timePickerState: androidx.compose.material3.TimePickerState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = ShiftlyColors.current
    ShiftlyDialogShell(
        title = title,
        onDismiss = onDismiss,
        actionLabel = "Done",
        onAction = onConfirm
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors(
                    clockDialColor = colors.cardElevated,
                    clockDialSelectedContentColor = colors.onAzurePrimary,
                    clockDialUnselectedContentColor = colors.textSecondary,
                    selectorColor = colors.azurePrimary,
                    containerColor = colors.surface,
                    periodSelectorBorderColor = Color.Transparent,
                    periodSelectorSelectedContainerColor = colors.azurePrimary,
                    periodSelectorUnselectedContainerColor = colors.cardElevated,
                    periodSelectorSelectedContentColor = colors.onAzurePrimary,
                    periodSelectorUnselectedContentColor = colors.textSecondary,
                    timeSelectorSelectedContainerColor = colors.cardElevated,
                    timeSelectorUnselectedContainerColor = colors.cardElevated,
                    timeSelectorSelectedContentColor = colors.textPrimary,
                    timeSelectorUnselectedContentColor = colors.textSecondary
                )
            )
        }
    }
}

@Composable
private fun ShiftTimePresetsStrip(
    presets: List<ShiftTimePreset>,
    currentStartHour24: Int,
    currentStartMinute: Int,
    currentEndHour24: Int,
    currentEndMinute: Int,
    onSelectPreset: (ShiftTimePreset) -> Unit,
    onSaveCurrentAsPreset: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val alreadyExists = remember(
        presets,
        currentStartHour24,
        currentStartMinute,
        currentEndHour24,
        currentEndMinute
    ) {
        presets.any {
            it.startHour24 == currentStartHour24 &&
                it.startMinute == currentStartMinute &&
                it.endHour24 == currentEndHour24 &&
                it.endMinute == currentEndMinute
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (presets.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scheduled Time",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary
                )

                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .shiftlyPressClickable(enabled = !alreadyExists, onClick = onSaveCurrentAsPreset),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (alreadyExists) colors.cardElevated else colors.azureContainer,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ShiftlyAnimatedIcon(
                                iconRes = if (alreadyExists) R.drawable.ic_lucide_check else R.drawable.ic_lucide_plus,
                                contentDescription = null,
                                tint = if (alreadyExists) colors.mintTextOnSurface else colors.azureAccent,
                                triggerKey = alreadyExists,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (alreadyExists) "Saved" else "Save Time",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (alreadyExists) colors.mintTextOnSurface else colors.azureAccent
                            )
                        }
                    }
                }
            }
        }

        if (presets.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    val isActive = preset.startHour24 == currentStartHour24 &&
                        preset.startMinute == currentStartMinute &&
                        preset.endHour24 == currentEndHour24 &&
                        preset.endMinute == currentEndMinute

                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .shiftlyPressClickable {
                                if (!isActive) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPreset(preset)
                            }
                            .semantics(mergeDescendants = true) {
                                selected = isActive
                                contentDescription = "Scheduled time ${preset.label}"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isActive) colors.azurePrimary else colors.cardElevated,
                            shadowElevation = 0.dp
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                ).tabular(),
                                color = if (isActive) colors.onAzurePrimary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogShiftReceiptPreviewCard(
    totalMinutes: Long,
    currencySymbol: String,
    wageDetails: WageDetails
) {
    val colors = ShiftlyColors.current
    val breakdownParts = remember(wageDetails) {
        buildList {
            if (wageDetails.regularBaseMinutes > 0L) {
                add("Reg ${formatDurationCompact(wageDetails.regularBaseMinutes)}")
            }
            if (wageDetails.nightDiffMinutes > 0L) {
                add("ND ${formatDurationCompact(wageDetails.nightDiffMinutes)}")
            }
            if (wageDetails.overtimeMinutes > 0L) {
                add("OT ${formatDurationCompact(wageDetails.overtimeMinutes)}")
            }
        }
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardElevated,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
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
                        text = "Est. Pay",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = formatDurationCompact(totalMinutes),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ).tabular(),
                        color = colors.textSecondary
                    )
                }

                Text(
                    text = "+${ShiftlyFormatters.formatCurrency(currencySymbol, wageDetails.totalEarned)}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ).tabular(),
                    color = colors.mintInk
                )
            }

            if (wageDetails.nightDiffMinutes > 0L || wageDetails.overtimeMinutes > 0L) {
                Text(
                    text = breakdownParts.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium
                    ).tabular(),
                    color = colors.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualShiftBottomSheet(
    selectedDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    presets: List<ShiftTimePreset> = ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS,
    title: String = "Log Shift",
    confirmButtonText: String = "Save Shift",
    initialStartHour24: Int = 14,
    initialStartMinute: Int = 0,
    initialEndHour24: Int = 18,
    initialEndMinute: Int = 0,
    initialNote: String = "",
    initialDayType: DayType = DayType.ORDINARY,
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
        dayType: DayType
    ) -> Unit
) {
    val colors = ShiftlyColors.current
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
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            ManualShiftSheetContent(
                selectedDate = selectedDate,
                hourlyRate = hourlyRate,
                currencySymbol = currencySymbol,
                presets = presets,
                title = title,
                confirmButtonText = confirmButtonText,
                initialStartHour24 = initialStartHour24,
                initialStartMinute = initialStartMinute,
                initialEndHour24 = initialEndHour24,
                initialEndMinute = initialEndMinute,
                initialNote = initialNote,
                initialDayType = initialDayType,
                showPresets = showPresets,
                blockedEpochDays = blockedEpochDays,
                onSwitchToEdit = onSwitchToEdit,
                onSavePreset = onSavePreset,
                onDeletePreset = onDeletePreset,
                onDismiss = onDismiss,
                onSave = onSave
            )
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun ManualShiftSheetContent(
    selectedDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    presets: List<ShiftTimePreset> = ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS,
    title: String = "Log Shift",
    confirmButtonText: String = "Save Shift",
    initialStartHour24: Int = 14,
    initialStartMinute: Int = 0,
    initialEndHour24: Int = 18,
    initialEndMinute: Int = 0,
    initialNote: String = "",
    initialDayType: DayType = DayType.ORDINARY,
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
        dayType: DayType
    ) -> Unit
) {
    val colors = ShiftlyColors.current
    var pickedDate by remember(selectedDate) { mutableStateOf(selectedDate) }
    var startHour24 by remember(initialStartHour24) { mutableIntStateOf(initialStartHour24.coerceIn(0, 23)) }
    var startMin by remember(initialStartMinute) { mutableIntStateOf(initialStartMinute.coerceIn(0, 59)) }
    var endHour24 by remember(initialEndHour24) { mutableIntStateOf(initialEndHour24.coerceIn(0, 23)) }
    var endMin by remember(initialEndMinute) { mutableIntStateOf(initialEndMinute.coerceIn(0, 59)) }
    var manualNote by remember(initialNote) { mutableStateOf(initialNote) }
    var selectedDayType by remember(initialDayType) { mutableStateOf(initialDayType) }
    var showDayTypeSheet by remember { mutableStateOf(false) }
    var showPresetTimeSheet by remember { mutableStateOf(false) }

    val availablePresets = remember(presets) {
        presets.map { it.copy(label = cleanPresetDisplayLabel(it.label)) }
    }
    val matchedPreset = remember(availablePresets, startHour24, startMin, endHour24, endMin) {
        availablePresets.firstOrNull {
            it.startHour24 == startHour24 &&
                it.startMinute == startMin &&
                it.endHour24 == endHour24 &&
                it.endMinute == endMin
        }
    }

    val zone = remember { ZoneId.systemDefault() }
    val computedShiftPreview = remember(
        pickedDate,
        startHour24,
        startMin,
        endHour24,
        endMin,
        hourlyRate,
        selectedDayType,
        zone
    ) {
        val startDateTime = pickedDate.atTime(LocalTime.of(startHour24, startMin))
        var endDateTime = pickedDate.atTime(LocalTime.of(endHour24, endMin))
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }
        val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
        val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()
        val totalMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(0L)
        val wageDetails = WageCalculator.calculateTotalEarned(
            startMillis = startMillis,
            endMillis = endMillis,
            hourlyRate = hourlyRate,
            dayTypeStr = selectedDayType.name
        )
        totalMinutes to wageDetails
    }
    val totalMinutes = computedShiftPreview.first
    val wageDetails = computedShiftPreview.second
    val isDateAlreadyLogged = remember(pickedDate, blockedEpochDays) {
        pickedDate.toEpochDay() in blockedEpochDays
    }

    val saveAction: () -> Unit = {
        if (!isDateAlreadyLogged) {
            onSave(
                pickedDate,
                startHour24,
                startMin,
                endHour24,
                endMin,
                manualNote.trim(),
                selectedDayType
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ShiftlySheetHeader(
            title = title,
            onCancel = onDismiss,
            actionLabel = "Save",
            actionEnabled = !isDateAlreadyLogged,
            onAction = saveAction
        )

        CompactShiftScheduleGrid(
            date = pickedDate,
            startHour24 = startHour24,
            startMinute = startMin,
            endHour24 = endHour24,
            endMinute = endMin,
            selectedDayType = selectedDayType,
            matchedPresetLabel = matchedPreset?.label,
            hasPresets = availablePresets.isNotEmpty(),
            shiftNote = manualNote,
            onDateChanged = { pickedDate = it },
            onStartTimeChanged = { h, m ->
                startHour24 = h
                startMin = m
            },
            onEndTimeChanged = { h, m ->
                endHour24 = h
                endMin = m
            },
            onDayTypeClick = { showDayTypeSheet = true },
            onPresetTimeClick = {
                if (availablePresets.isNotEmpty()) {
                    showPresetTimeSheet = true
                }
            },
            onShiftNoteChange = { manualNote = it }
        )

        if (isDateAlreadyLogged) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.coralContainer,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "A shift is already logged for this date.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.coralInk,
                        modifier = Modifier.weight(1f)
                    )
                    if (onSwitchToEdit != null) {
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .shiftlyPressClickable { onSwitchToEdit(pickedDate) },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surface,
                                shadowElevation = 0.dp
                            ) {
                                Text(
                                    text = "Edit Existing",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.coralInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        LogShiftReceiptPreviewCard(
            totalMinutes = totalMinutes,
            currencySymbol = currencySymbol,
            wageDetails = wageDetails
        )

        ShiftlyBlueSaveButton(
            text = "Save",
            enabled = !isDateAlreadyLogged,
            onClick = saveAction
        )
    }

    if (showDayTypeSheet) {
        ShiftlyBoldOptionPickerSheet(
            title = "Day Type",
            options = DayType.orderedForSelection,
            selectedOption = selectedDayType,
            optionLabel = { it.label },
            optionSubtitle = { it.holidayBadge },
            onSelect = { selectedDayType = it },
            onDismiss = { showDayTypeSheet = false }
        )
    }

    if (showPresetTimeSheet) {
        ShiftlyBoldOptionPickerSheet(
            title = "Scheduled Time",
            options = availablePresets,
            selectedOption = matchedPreset,
            optionLabel = { it.label },
            equalsPredicate = { a, b ->
                a.startHour24 == b.startHour24 &&
                    a.startMinute == b.startMinute &&
                    a.endHour24 == b.endHour24 &&
                    a.endMinute == b.endMinute
            },
            onSelect = { preset ->
                startHour24 = preset.startHour24
                startMin = preset.startMinute
                endHour24 = preset.endHour24
                endMin = preset.endMinute
            },
            onDismiss = { showPresetTimeSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DutiesSettingsSheet(
    defaultHourlyRate: Double,
    minimumWagePerDay: Double,
    currencySymbol: String,
    presets: List<ShiftTimePreset>,
    onSaveWageRates: (hourlyRate: Double, minimumWagePerDay: Double) -> Unit,
    onShowMessage: (String) -> Unit,
    onSavePreset: (startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit,
    onDeletePreset: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    var startHour24 by remember { mutableIntStateOf(14) }
    var startMin by remember { mutableIntStateOf(0) }
    var endHour24 by remember { mutableIntStateOf(18) }
    var endMin by remember { mutableIntStateOf(0) }
    var pendingDeletePreset by remember { mutableStateOf<ShiftTimePreset?>(null) }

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
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ShiftlySheetHeader(
                    title = "Work Shift Settings",
                    onCancel = onDismiss,
                    actionLabel = "Done",
                    onAction = onDismiss
                )

            DutiesWageRateCard(
                defaultHourlyRate = defaultHourlyRate,
                minimumWagePerDay = minimumWagePerDay,
                currencySymbol = currencySymbol,
                onSaveRates = onSaveWageRates,
                onShowMessage = onShowMessage
            )

            Text(
                text = "Scheduled Time",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = UrbanistFontFamily),
                color = colors.textSecondary
            )

            if (presets.isEmpty()) {
                Text(
                    text = "No scheduled times yet.",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily),
                    color = colors.textSecondary
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.cardElevated,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ).tabular(),
                                    color = colors.textPrimary
                                )
                                val deletePresetInteraction = remember { MutableInteractionSource() }
                                IconButton(
                                    onClick = { pendingDeletePreset = preset },
                                    interactionSource = deletePresetInteraction,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .shiftlyPressEffect(deletePresetInteraction)
                                ) {
                                    ShiftlyAnimatedIcon(
                                        iconRes = R.drawable.ic_lucide_trash_2,
                                        contentDescription = "Delete scheduled time",
                                        tint = colors.coralBright,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "New Scheduled Time",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = UrbanistFontFamily),
                color = colors.textSecondary
            )

            BasicPresetTimeSelectorCard(
                startHour24 = startHour24,
                startMinute = startMin,
                endHour24 = endHour24,
                endMinute = endMin,
                onStartTimeChanged = { h, m ->
                    startHour24 = h
                    startMin = m
                },
                onEndTimeChanged = { h, m ->
                    endHour24 = h
                    endMin = m
                }
            )

            ShiftlyPrimaryPillButton(
                text = "Add Scheduled Time",
                onClick = {
                    onSavePreset(startHour24, startMin, endHour24, endMin)
                }
            )

            ShiftlySheetCloseButton(
                label = "Done",
                onClick = onDismiss
            )
            }
        }
    }

    pendingDeletePreset?.let { presetToDelete ->
        ShiftlyDeleteConfirmDialog(
            title = "Remove Scheduled Time?",
            message = "Remove scheduled time ${presetToDelete.label}?",
            confirmLabel = "Remove",
            onDismiss = { pendingDeletePreset = null },
            onConfirm = {
                onDeletePreset(presetToDelete.id)
                pendingDeletePreset = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BasicPresetTimeSelectorCard(
    startHour24: Int,
    startMinute: Int,
    endHour24: Int,
    endMinute: Int,
    onStartTimeChanged: (Int, Int) -> Unit,
    onEndTimeChanged: (Int, Int) -> Unit
) {
    val colors = ShiftlyColors.current
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val startLocal = remember(startHour24, startMinute) { LocalTime.of(startHour24, startMinute) }
    val endLocal = remember(endHour24, endMinute) { LocalTime.of(endHour24, endMinute) }
    val endsNextDay = !endLocal.isAfter(startLocal)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        ShiftlyBoldSelectorField(
            label = "Start Time",
            value = format12HourTime(startLocal),
            onClick = { showStartTimePicker = true },
            leadingIconRes = R.drawable.ic_lucide_clock,
            isTabular = true,
            showChevron = false,
            modifier = Modifier.weight(1f)
        )

        ShiftlyBoldSelectorField(
            label = if (endsNextDay) "End Time (+1 day)" else "End Time",
            value = format12HourTime(endLocal),
            onClick = { showEndTimePicker = true },
            labelColor = if (endsNextDay) PureWhite else Color(0xFF8E8E93),
            leadingIconRes = R.drawable.ic_lucide_clock,
            isTabular = true,
            showChevron = false,
            modifier = Modifier.weight(1f)
        )
    }

    if (showStartTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = startHour24,
            initialMinute = startMinute,
            is24Hour = false
        )
        ShiftTimePickerDialog(
            title = "Start Time",
            timePickerState = timePickerState,
            onDismiss = { showStartTimePicker = false },
            onConfirm = {
                onStartTimeChanged(timePickerState.hour, timePickerState.minute)
                showStartTimePicker = false
            }
        )
    }

    if (showEndTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = endHour24,
            initialMinute = endMinute,
            is24Hour = false
        )
        ShiftTimePickerDialog(
            title = "End Time",
            timePickerState = timePickerState,
            onDismiss = { showEndTimePicker = false },
            onConfirm = {
                onEndTimeChanged(timePickerState.hour, timePickerState.minute)
                showEndTimePicker = false
            }
        )
    }
}

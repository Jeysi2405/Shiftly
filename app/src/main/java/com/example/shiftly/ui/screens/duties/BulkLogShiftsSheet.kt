package com.example.shiftly.ui.screens.duties

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.SavedShiftTime
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.PhilippineHolidayCalendar
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkLogShiftsBottomSheet(
    hourlyRate: Double,
    currencySymbol: String,
    presets: List<ShiftTimePreset>,
    lastSavedShiftTime: SavedShiftTime? = null,
    defaultBreakMinutes: Int,
    lastLoggedShift: ShiftEntity?,
    loggedEpochDays: Set<Long>,
    scheduledEpochDays: Set<Long> = emptySet(),
    onSavePreset: ((name: String, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit)? = null,
    onUpdatePreset: ((presetId: String, name: String, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit)? = null,
    onDeletePreset: ((String) -> Unit)? = null,
    onDismiss: () -> Unit,
    onConfirmBulkLog: (
        dates: List<LocalDate>,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        templateName: String,
        note: String,
        workdayCost: Double,
        breakMinutes: Int,
        autoDetectHolidays: Boolean
    ) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }
    val thisMonday = remember(today) { today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
    val twoWeeksDays = remember(thisMonday) { List(14) { thisMonday.plusDays(it.toLong()) } }

    val availablePresets = remember(presets) {
        ShiftTimePreset.normalizePresetNames(
            presets.map { it.copy(label = ShiftlyFormatters.sanitizePresetLabel(it.label)) }
        )
    }

    val initialTimes = remember(lastSavedShiftTime, lastLoggedShift, availablePresets) {
        if (lastSavedShiftTime != null) {
            listOf(
                lastSavedShiftTime.startHour24,
                lastSavedShiftTime.startMinute,
                lastSavedShiftTime.endHour24,
                lastSavedShiftTime.endMinute
            )
        } else if (lastLoggedShift != null) {
            val s = Instant.ofEpochMilli(lastLoggedShift.timeInMillis).atZone(zone).toLocalTime()
            val e = Instant.ofEpochMilli(lastLoggedShift.timeOutMillis).atZone(zone).toLocalTime()
            listOf(s.hour, s.minute, e.hour, e.minute)
        } else {
            val first = availablePresets.firstOrNull()
            listOf(first?.startHour24 ?: 9, first?.startMinute ?: 0, first?.endHour24 ?: 17, first?.endMinute ?: 0)
        }
    }

    var startHour by remember { mutableIntStateOf(initialTimes[0]) }
    var startMinute by remember { mutableIntStateOf(initialTimes[1]) }
    var endHour by remember { mutableIntStateOf(initialTimes[2]) }
    var endMinute by remember { mutableIntStateOf(initialTimes[3]) }
    var selectedPresetId by remember { mutableStateOf<String?>(null) }
    var breakMinutes by remember {
        mutableIntStateOf((lastLoggedShift?.breakMinutes ?: defaultBreakMinutes).coerceIn(0, 180))
    }
    var autoDetectHolidays by remember { mutableStateOf(true) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var showTemplatesManager by remember { mutableStateOf(false) }

    // Default selection: remaining weekdays of this week that aren't logged or scheduled yet
    var selectedDates by remember(thisMonday, loggedEpochDays, scheduledEpochDays) {
        val defaultSelection = (0..4)
            .map { thisMonday.plusDays(it.toLong()) }
            .filter {
                !it.isBefore(today) &&
                    it.toEpochDay() !in loggedEpochDays &&
                    it.toEpochDay() !in scheduledEpochDays
            }
            .ifEmpty {
                listOf(today).filter {
                    it.toEpochDay() !in loggedEpochDays && it.toEpochDay() !in scheduledEpochDays
                }
            }
            .toSet()
        mutableStateOf(defaultSelection)
    }

    val estimatedTotal = remember(selectedDates, startHour, startMinute, endHour, endMinute, breakMinutes, autoDetectHolidays, hourlyRate) {
        selectedDates.sumOf { date ->
            val startDt = date.atTime(LocalTime.of(startHour, startMinute))
            var endDt = date.atTime(LocalTime.of(endHour, endMinute))
            if (!endDt.isAfter(startDt)) endDt = endDt.plusDays(1)
            val dayType = if (autoDetectHolidays) {
                PhilippineHolidayCalendar.findHoliday(date)?.dayType ?: DayType.ORDINARY
            } else {
                DayType.ORDINARY
            }
            WageCalculator.calculateTotalEarned(
                startMillis = startDt.atZone(zone).toInstant().toEpochMilli(),
                endMillis = endDt.atZone(zone).toInstant().toEpochMilli(),
                hourlyRate = hourlyRate,
                dayTypeStr = dayType.name,
                breakMinutes = breakMinutes
            ).totalEarned
        }
    }

    val holidayCount = remember(selectedDates, autoDetectHolidays) {
        if (!autoDetectHolidays) 0 else selectedDates.count { PhilippineHolidayCalendar.findHoliday(it) != null }
    }

    val compactTimeRange = remember(startHour, startMinute, endHour, endMinute) {
        "${ShiftlyFormatters.formatCompact12h(startHour, startMinute)} – ${ShiftlyFormatters.formatCompact12h(endHour, endMinute)}"
    }

    ShiftlyModalBottomSheet(onDismiss = onDismiss, verticalSpacing = 14.dp) {
        ShiftlySheetHeader(title = "Repeat shifts")

        // Schedule row (Saved templates + Custom hours + Manage templates)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val matchedPreset = remember(availablePresets, selectedPresetId, startHour, startMinute, endHour, endMinute) {
                availablePresets.firstOrNull {
                    it.id == selectedPresetId &&
                        it.startHour24 == startHour &&
                        it.startMinute == startMinute &&
                        it.endHour24 == endHour &&
                        it.endMinute == endMinute
                } ?: availablePresets.firstOrNull {
                    it.startHour24 == startHour &&
                        it.startMinute == startMinute &&
                        it.endHour24 == endHour &&
                        it.endMinute == endMinute
                }
            }
            val isCustom = matchedPreset == null
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (availablePresets.isNotEmpty()) {
                    availablePresets.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { preset ->
                                val isMatched = matchedPreset?.id == preset.id
                                BulkSelectPill(
                                    label = preset.displayTitle,
                                    subtitle = preset.displaySubtitle,
                                    selected = isMatched,
                                    onClick = {
                                        haptics.lightTick()
                                        startHour = preset.startHour24
                                        startMinute = preset.startMinute
                                        endHour = preset.endHour24
                                        endMinute = preset.endMinute
                                        selectedPresetId = preset.id
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BulkSelectPill(
                        label = if (isCustom) compactTimeRange else "Custom hours",
                        selected = isCustom,
                        onClick = {
                            haptics.lightTick()
                            showTimeDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (onSavePreset != null && onDeletePreset != null) {
                        BulkSelectPill(
                            label = if (availablePresets.isEmpty()) "Add template" else "Templates",
                            selected = false,
                            onClick = {
                                haptics.lightTick()
                                showTemplatesManager = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Meal break strip (always visible: None, 30 min, Custom minutes)
        var showCustomBreakInput by remember { mutableStateOf(breakMinutes != 0 && breakMinutes != 30) }
        var customBreakText by remember {
            mutableStateOf(
                if (breakMinutes != 0 && breakMinutes != 30) breakMinutes.toString() else ""
            )
        }
        val isCustomBreakSelected = showCustomBreakInput || (breakMinutes != 0 && breakMinutes != 30)
        val customBreakPillLabel = if (breakMinutes != 0 && breakMinutes != 30) {
            "${breakMinutes} min"
        } else {
            "Custom"
        }
        val reduceMotionBulkBreak = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Meal break",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.textSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BulkSelectPill(
                    label = "None",
                    selected = !isCustomBreakSelected && breakMinutes == 0,
                    onClick = {
                        haptics.lightTick()
                        breakMinutes = 0
                        showCustomBreakInput = false
                    },
                    modifier = Modifier.weight(1f)
                )
                BulkSelectPill(
                    label = "30 min",
                    selected = !isCustomBreakSelected && breakMinutes == 30,
                    onClick = {
                        haptics.lightTick()
                        breakMinutes = 30
                        showCustomBreakInput = false
                    },
                    modifier = Modifier.weight(1f)
                )
                BulkSelectPill(
                    label = customBreakPillLabel,
                    selected = isCustomBreakSelected,
                    onClick = {
                        haptics.lightTick()
                        showCustomBreakInput = true
                        if (customBreakText.isBlank()) {
                            val fallback = if (breakMinutes != 0 && breakMinutes != 30) breakMinutes else 60
                            customBreakText = fallback.toString()
                            breakMinutes = fallback
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = showCustomBreakInput,
                enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionBulkBreak),
                exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionBulkBreak)
            ) {
                ShiftlyFormTextField(
                    label = "Custom minutes",
                    value = customBreakText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(3)
                        customBreakText = digits
                        val parsed = digits.toIntOrNull()
                        if (parsed != null) {
                            breakMinutes = parsed.coerceIn(0, 180)
                        }
                    },
                    placeholder = "Minutes (e.g. 45)",
                    keyboardType = KeyboardType.Number,
                    isTabular = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Quick range presets + 2-week multi-day grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select dates (${selectedDates.size})",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ).tabular(),
                    color = colors.textSecondary
                )
                if (selectedDates.isNotEmpty()) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.azureAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) {
                                haptics.lightTick()
                                selectedDates = emptySet()
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            // 2-week calendar rows (Mon..Sun x 2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                twoWeeksDays.chunked(7).forEachIndexed { weekIdx, weekDates ->
                    Text(
                        text = if (weekIdx == 0) "This week" else "Next week",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekDates.forEach { date ->
                            val isSelected = date in selectedDates
                            val alreadyLogged = date.toEpochDay() in loggedEpochDays
                            val alreadyScheduled = !alreadyLogged && date.toEpochDay() in scheduledEpochDays
                            val isHoliday = PhilippineHolidayCalendar.findHoliday(date) != null
                            val dayShort = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).take(2)

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isSelected -> colors.azurePrimary
                                            alreadyLogged -> colors.card
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (alreadyScheduled && !isSelected) {
                                            Modifier.border(
                                                width = 1.5.dp,
                                                color = colors.azureAccent.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .shiftlyPressClickable(enabled = !alreadyLogged, role = Role.Checkbox) {
                                        haptics.lightTick()
                                        selectedDates = if (isSelected) selectedDates - date else selectedDates + date
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = dayShort,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isSelected) colors.onAccent.copy(alpha = 0.85f) else colors.textMuted,
                                    maxLines = 1
                                )
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = if (isSelected || date == today || alreadyScheduled) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = when {
                                        isSelected -> colors.onAccent
                                        alreadyScheduled -> colors.azureAccent
                                        isHoliday -> colors.azureAccent
                                        alreadyLogged -> colors.mintTextOnSurface
                                        else -> colors.textPrimary
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Auto-apply PH holiday pay toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Control)
                .background(colors.inputSurface, ShiftlyShapes.Control)
                .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                .shiftlyPressClickable(role = Role.Switch) {
                    haptics.lightTick()
                    autoDetectHolidays = !autoDetectHolidays
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = "Auto-apply PH holiday pay",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    ),
                    color = colors.textPrimary
                )
            }
            ShiftlyIosSwitch(
                checked = autoDetectHolidays,
                onCheckedChange = {
                    haptics.lightTick()
                    autoDetectHolidays = it
                }
            )
        }

        val nowMillis = System.currentTimeMillis()
        val futureCount = remember(selectedDates, startHour, startMinute, endHour, endMinute, zone, nowMillis) {
            selectedDates.count { date ->
                val startDt = date.atTime(LocalTime.of(startHour, startMinute))
                var endDt = date.atTime(LocalTime.of(endHour, endMinute))
                if (!endDt.isAfter(startDt)) endDt = endDt.plusDays(1)
                endDt.atZone(zone).toInstant().toEpochMilli() > nowMillis
            }
        }
        val pastCount = selectedDates.size - futureCount
        val activeTemplateName = remember(availablePresets, selectedPresetId, startHour, startMinute, endHour, endMinute) {
            (availablePresets.firstOrNull { it.id == selectedPresetId }
                ?: availablePresets.firstOrNull {
                    it.startHour24 == startHour && it.startMinute == startMinute &&
                        it.endHour24 == endHour && it.endMinute == endMinute
                })?.cleanName.orEmpty()
        }

        val ctaText = when {
            selectedDates.isEmpty() -> "Select at least 1 date"
            futureCount > 0 && pastCount == 0 ->
                "Schedule ${selectedDates.size} ${if (selectedDates.size == 1) "shift" else "shifts"}"
            futureCount > 0 && pastCount > 0 ->
                "Schedule & log ${selectedDates.size} shifts"
            estimatedTotal > 0.004 ->
                "Log ${selectedDates.size} ${if (selectedDates.size == 1) "shift" else "shifts"} · ${formatHomeCurrency(currencySymbol, estimatedTotal)}"
            else -> "Log ${selectedDates.size} ${if (selectedDates.size == 1) "shift" else "shifts"}"
        }

        ShiftlyBlueSaveButton(
            text = ctaText,
            enabled = selectedDates.isNotEmpty(),
            onClick = {
                haptics.confirm()
                onConfirmBulkLog(
                    selectedDates.sorted(),
                    startHour,
                    startMinute,
                    endHour,
                    endMinute,
                    activeTemplateName,
                    lastLoggedShift?.overtimeNote.orEmpty(),
                    lastLoggedShift?.workdayCost ?: 0.0,
                    breakMinutes,
                    autoDetectHolidays
                )
            }
        )
    }

    if (showTimeDialog) {
        ManualTimeEntryBottomSheet(
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            title = "Shift time",
            onDismiss = { showTimeDialog = false },
            onConfirm = { sH, sM, eH, eM ->
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                selectedPresetId = null
                showTimeDialog = false
            }
        )
    }

    if (showTemplatesManager && onSavePreset != null && onDeletePreset != null) {
        val currentMatched = availablePresets.firstOrNull {
            it.id == selectedPresetId || (
                it.startHour24 == startHour &&
                    it.startMinute == startMinute &&
                    it.endHour24 == endHour &&
                    it.endMinute == endMinute
                )
        }
        ScheduledTimePickerBottomSheet(
            presets = availablePresets,
            selectedPreset = currentMatched,
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            onSelect = { preset ->
                startHour = preset.startHour24
                startMinute = preset.startMinute
                endHour = preset.endHour24
                endMinute = preset.endMinute
                selectedPresetId = preset.id
            },
            onAddPreset = { name, sH, sM, eH, eM ->
                onSavePreset(name, sH, sM, eH, eM)
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                selectedPresetId = null
            },
            onUpdatePreset = { presetId, name, sH, sM, eH, eM ->
                onUpdatePreset?.invoke(presetId, name, sH, sM, eH, eM)
                if (selectedPresetId == presetId) {
                    startHour = sH
                    startMinute = sM
                    endHour = eH
                    endMinute = eM
                }
            },
            onDeletePreset = onDeletePreset,
            onDismiss = { showTemplatesManager = false }
        )
    }
}

@Composable
private fun BulkSelectPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val colors = ShiftlyColors.current
    val hasSubtitle = !subtitle.isNullOrBlank()
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = if (hasSubtitle) 46.dp else 36.dp)
            .clip(ShiftlyShapes.Chip)
            .background(if (selected) colors.azurePrimary else colors.inputSurface, ShiftlyShapes.Chip)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 12.sp
                ).tabular(),
                color = if (selected) colors.onAccent else colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (hasSubtitle) {
                Text(
                    text = subtitle.orEmpty(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ).tabular(),
                    color = if (selected) colors.onAccent.copy(alpha = 0.82f) else colors.textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

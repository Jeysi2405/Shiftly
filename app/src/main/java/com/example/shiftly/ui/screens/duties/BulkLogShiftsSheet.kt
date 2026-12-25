package com.example.shiftly.ui.screens.duties

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader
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
    defaultBreakMinutes: Int,
    lastLoggedShift: ShiftEntity?,
    loggedEpochDays: Set<Long>,
    onDismiss: () -> Unit,
    onConfirmBulkLog: (
        dates: List<LocalDate>,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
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
        presets.map { it.copy(label = ShiftlyFormatters.sanitizePresetLabel(it.label)) }
    }

    val initialTimes = remember(lastLoggedShift, availablePresets) {
        if (lastLoggedShift != null) {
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
    var breakMinutes by remember {
        mutableIntStateOf((lastLoggedShift?.breakMinutes ?: defaultBreakMinutes).coerceIn(0, 180))
    }
    var autoDetectHolidays by remember { mutableStateOf(true) }
    var showTimeDialog by remember { mutableStateOf(false) }

    // Default selection: remaining weekdays of this week that aren't logged yet
    var selectedDates by remember(thisMonday, loggedEpochDays) {
        val defaultSelection = (0..4)
            .map { thisMonday.plusDays(it.toLong()) }
            .filter { !it.isBefore(today) && it.toEpochDay() !in loggedEpochDays }
            .ifEmpty {
                listOf(today).filter { it.toEpochDay() !in loggedEpochDays }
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
        ShiftlySheetHeader(
            title = "Repeat shifts",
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

        // Schedule row (Last shift / Saved presets / Custom)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Shift time",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondary
                )
                if (lastLoggedShift != null) {
                    Text(
                        text = "Pre-filled from last shift",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 11.sp
                        ),
                        color = colors.textMuted
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availablePresets.forEach { preset ->
                    val isMatched = preset.startHour24 == startHour &&
                        preset.startMinute == startMinute &&
                        preset.endHour24 == endHour &&
                        preset.endMinute == endMinute
                    BulkSelectPill(
                        label = preset.label,
                        selected = isMatched,
                        onClick = {
                            haptics.lightTick()
                            startHour = preset.startHour24
                            startMinute = preset.startMinute
                            endHour = preset.endHour24
                            endMinute = preset.endMinute
                        }
                    )
                }
                val isCustom = availablePresets.none {
                    it.startHour24 == startHour && it.startMinute == startMinute &&
                        it.endHour24 == endHour && it.endMinute == endMinute
                }
                BulkSelectPill(
                    label = compactTimeRange,
                    selected = isCustom,
                    onClick = {
                        haptics.lightTick()
                        showTimeDialog = true
                    }
                )
            }
        }

        // Collapsible meal break strip
        var showBulkMealBreak by remember { mutableStateOf(false) }
        val bulkBreakSummary = when (breakMinutes) {
            0 -> "None"
            60 -> "1 hr"
            else -> "${breakMinutes}m"
        }
        val reduceMotionBulkBreak = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ShiftlyCollapsibleSectionHeader(
                title = "Meal break (unpaid)",
                countLabel = bulkBreakSummary,
                expanded = showBulkMealBreak,
                onToggle = { showBulkMealBreak = !showBulkMealBreak }
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = showBulkMealBreak,
                enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionBulkBreak),
                exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionBulkBreak)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val bulkBreakOptions = remember(defaultBreakMinutes, lastLoggedShift) {
                        val base = mutableListOf(0 to "None", 30 to "30m", 45 to "45m", 60 to "60m")
                        val seed = (lastLoggedShift?.breakMinutes ?: defaultBreakMinutes).coerceIn(0, 180)
                        if (seed > 0 && base.none { it.first == seed }) {
                            base.add(seed to "${seed}m")
                        }
                        base
                    }
                    var showCustomBulkBreak by remember { mutableStateOf(false) }
                    val isCustomBulkBreak = bulkBreakOptions.none { it.first == breakMinutes }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        bulkBreakOptions.forEach { (mins, label) ->
                            BulkSelectPill(
                                label = label,
                                selected = breakMinutes == mins && !showCustomBulkBreak,
                                onClick = {
                                    haptics.lightTick()
                                    breakMinutes = mins
                                    showCustomBulkBreak = false
                                }
                            )
                        }
                        BulkSelectPill(
                            label = if (isCustomBulkBreak) "${breakMinutes}m" else "Custom",
                            selected = showCustomBulkBreak || isCustomBulkBreak,
                            onClick = {
                                haptics.lightTick()
                                showCustomBulkBreak = !showCustomBulkBreak
                            }
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showCustomBulkBreak,
                        enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionBulkBreak),
                        exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionBulkBreak)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.inputSurface, RoundedCornerShape(16.dp))
                                .shiftlyCardDepthOutline(RoundedCornerShape(16.dp), ShiftlyOutlineVariant.INPUT)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Unpaid break",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 12.sp
                                ),
                                color = colors.textSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.cardElevated, RoundedCornerShape(12.dp))
                                        .shiftlyPressClickable(enabled = breakMinutes > 0, role = Role.Button) {
                                            breakMinutes = (breakMinutes - 5).coerceAtLeast(0)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Remove,
                                        contentDescription = "Decrease meal break",
                                        tint = if (breakMinutes > 0) colors.textPrimary else colors.disabledContent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = if (breakMinutes == 0) "None" else "${breakMinutes}m",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = colors.textPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.cardElevated, RoundedCornerShape(12.dp))
                                        .shiftlyPressClickable(enabled = breakMinutes < 180, role = Role.Button) {
                                            breakMinutes = (breakMinutes + 5).coerceAtMost(180)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Add,
                                        contentDescription = "Increase meal break",
                                        tint = if (breakMinutes < 180) colors.textPrimary else colors.disabledContent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BulkSelectPill(
                    label = "This week (M–F)",
                    selected = false,
                    onClick = {
                        haptics.lightTick()
                        selectedDates = (0..4)
                            .map { thisMonday.plusDays(it.toLong()) }
                            .filter { it.toEpochDay() !in loggedEpochDays }
                            .toSet()
                    }
                )
                BulkSelectPill(
                    label = "Next week (M–F)",
                    selected = false,
                    onClick = {
                        haptics.lightTick()
                        selectedDates = (7..11)
                            .map { thisMonday.plusDays(it.toLong()) }
                            .filter { it.toEpochDay() !in loggedEpochDays }
                            .toSet()
                    }
                )
                BulkSelectPill(
                    label = "Unlogged M–F",
                    selected = false,
                    onClick = {
                        haptics.lightTick()
                        selectedDates = (0..4)
                            .map { thisMonday.plusDays(it.toLong()) }
                            .filter { it.toEpochDay() !in loggedEpochDays }
                            .toSet()
                    }
                )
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
                                        fontWeight = if (isSelected || date == today) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = when {
                                        isSelected -> colors.onAccent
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
                if (holidayCount > 0) {
                    Text(
                        text = "$holidayCount selected ${if (holidayCount == 1) "date is a" else "dates are"} PH holiday",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 11.sp
                        ),
                        color = colors.azureAccent
                    )
                }
            }
            ShiftlyIosSwitch(
                checked = autoDetectHolidays,
                onCheckedChange = {
                    haptics.lightTick()
                    autoDetectHolidays = it
                }
            )
        }

        val ctaText = when {
            selectedDates.isEmpty() -> "Select at least 1 date"
            estimatedTotal > 0.004 -> "Log ${selectedDates.size} ${if (selectedDates.size == 1) "shift" else "shifts"} · ${formatHomeCurrency(currencySymbol, estimatedTotal)}"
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
                showTimeDialog = false
            }
        )
    }
}

@Composable
private fun BulkSelectPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(ShiftlyShapes.Chip)
            .background(if (selected) colors.azurePrimary else colors.inputSurface, ShiftlyShapes.Chip)
            .then(
                if (!selected) Modifier.shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                else Modifier
            )
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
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
    }
}

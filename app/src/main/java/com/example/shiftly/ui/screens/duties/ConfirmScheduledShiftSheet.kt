package com.example.shiftly.ui.screens.duties

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.ScheduledRepeatShift
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmScheduledShiftBottomSheet(
    scheduled: ScheduledRepeatShift,
    hourlyRate: Double,
    currencySymbol: String,
    isEarlyPreview: Boolean = false,
    onConfirm: () -> Unit,
    onEdit: () -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val locale = LocalConfiguration.current.locales[0]
    val zone = remember { ZoneId.systemDefault() }
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE, MMM d", locale) }

    val shiftDate = remember(scheduled.dateEpochDay) { LocalDate.ofEpochDay(scheduled.dateEpochDay) }
    val detectedHoliday = remember(shiftDate, scheduled.autoDetectHolidays) {
        if (scheduled.autoDetectHolidays) PhilippineHolidayCalendar.findHoliday(shiftDate) else null
    }
    val dayType = detectedHoliday?.dayType ?: DayType.ORDINARY

    val timeRange = remember(scheduled) {
        "${ShiftlyFormatters.formatCompact12h(scheduled.startHour24, scheduled.startMinute)} – ${ShiftlyFormatters.formatCompact12h(scheduled.endHour24, scheduled.endMinute)}"
    }

    val computed = remember(scheduled, shiftDate, hourlyRate, dayType, zone) {
        val startDt = shiftDate.atTime(LocalTime.of(scheduled.startHour24, scheduled.startMinute))
        var endDt = shiftDate.atTime(LocalTime.of(scheduled.endHour24, scheduled.endMinute))
        if (!endDt.isAfter(startDt)) endDt = endDt.plusDays(1)
        val startMillis = startDt.atZone(zone).toInstant().toEpochMilli()
        val endMillis = endDt.atZone(zone).toInstant().toEpochMilli()
        val rawMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(1L)
        val safeBreak = scheduled.breakMinutes.coerceIn(0, (rawMinutes - 1L).coerceAtLeast(0L).toInt())
        val paidMinutes = (rawMinutes - safeBreak).coerceAtLeast(1L)
        val earned = if (hourlyRate > 0.0) {
            WageCalculator.calculateTotalEarned(
                startMillis = startMillis,
                endMillis = endMillis,
                hourlyRate = hourlyRate,
                dayTypeStr = dayType.name,
                breakMinutes = safeBreak
            ).totalEarned
        } else {
            0.0
        }
        paidMinutes to earned
    }

    val durationText = remember(computed.first) {
        ShiftlyFormatters.formatHours(computed.first / 60.0, compact = true)
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(title = if (isEarlyPreview) "Scheduled shift" else "Confirm shift")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.inputSurface, RoundedCornerShape(20.dp))
                .border(0.5.dp, colors.divider, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        text = shiftDate.format(dateFormatter),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val detailsLine = buildList {
                        if (scheduled.templateName.isNotBlank()) add(scheduled.templateName)
                        add(timeRange)
                        add(durationText)
                        if (scheduled.breakMinutes > 0) add("${scheduled.breakMinutes}m break")
                    }.joinToString(" · ")
                    Text(
                        text = detailsLine,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 13.sp
                        ).tabular(),
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (computed.second > 0.004) {
                    Text(
                        text = formatHomeCurrency(currencySymbol, computed.second),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ).tabular(),
                        color = colors.mintTextOnSurface,
                        maxLines = 1
                    )
                }
            }

            if (detectedHoliday != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(colors.divider)
                )
                val rateLabel = if (detectedHoliday.dayType == DayType.REGULAR_HOLIDAY) "200%" else "130%"
                Text(
                    text = "PH Holiday · ${detectedHoliday.name} ($rateLabel)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.azureAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        ShiftlyBlueSaveButton(
            text = if (isEarlyPreview) "Log now" else "Confirm",
            onClick = {
                haptics.confirm()
                onConfirm()
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    haptics.lightTick()
                    onEdit()
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.inputSurface,
                    contentColor = colors.textPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = "Edit",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                )
            }

            Button(
                onClick = {
                    haptics.lightTick()
                    onSkip()
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.inputSurface,
                    contentColor = colors.coralTextOnSurface
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = if (isEarlyPreview) "Remove" else "Skip",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                )
            }
        }
    }
}

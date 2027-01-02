package com.example.shiftly.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as TimeTextStyle
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

private val PickerContainerShape = RoundedCornerShape(22.dp)
private val PickerTileShape = RoundedCornerShape(14.dp)

/**
 * Shared modern minimalist bottom-sheet shell for Date and Time pickers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShiftlyPickerBottomSheetShell(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmLabel: String = "Done",
    subtitle: String? = null,
    headerLeading: (@Composable RowScope.() -> Unit)? = null,
    headerExtra: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        verticalSpacing = 14.dp
    ) {
        // Minimalist header with centered title + optional subtitle + subtle circular actions
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
        ) {
            if (headerLeading != null) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    content = headerLeading
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = if (headerExtra != null || headerLeading != null) 82.dp else 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 23.sp
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.azureAccent,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                headerExtra?.invoke(this)
                ShiftlySheetCloseButton(onClick = onDismiss)
            }
        }

        content()

        ShiftlyBlueSaveButton(
            text = confirmLabel,
            onClick = onConfirm
        )
    }
}

private enum class DatePickerViewMode {
    CALENDAR,
    YEAR,
    MONTH
}

internal enum class MonthYearStep {
    YEAR,
    MONTH
}

/**
 * Modern, clean editorial bottom-sheet Date Picker shared across all screens and sheets.
 * Features a live selected-date subtitle, 1-tap Today/Yesterday pills, framed hairline calendar
 * surface with circular month arrows, and smooth Year -> Month -> Calendar transitions.
 */
@Composable
fun ShiftlyDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
    title: String? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { LocalDate.now() }
    val yesterday = remember(today) { today.minusDays(1) }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var displayedMonth by remember(initialDate) { mutableStateOf(YearMonth.from(initialDate)) }
    var pickerMode by remember { mutableStateOf(DatePickerViewMode.CALENDAR) }
    var pendingYear by remember(initialDate) { mutableIntStateOf(initialDate.year) }

    val monthYearLabel = remember(displayedMonth, locale) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }
    val selectedDateSubtitle = remember(selectedDate, today, yesterday, locale) {
        val formatted = selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", locale))
        when (selectedDate) {
            today -> "Today · $formatted"
            yesterday -> "Yesterday · $formatted"
            else -> formatted
        }
    }
    val weekdayLabels = remember { listOf("S", "M", "T", "W", "T", "F", "S") }
    val yearOptions = remember(today, displayedMonth) {
        val minY = minOf(today.year - 10, displayedMonth.year - 5)
        val maxY = maxOf(today.year + 10, displayedMonth.year + 5)
        (minY..maxY).toList()
    }
    val months = remember { (1..12).toList() }
    val modeChevronRotation by animateFloatAsState(
        targetValue = if (pickerMode != DatePickerViewMode.CALENDAR) 180f else 0f,
        animationSpec = if (reduceMotion) tween(0) else ShiftlyMotion.snappyControlSpring(),
        label = "datePickerModeChevron"
    )

    ShiftlyPickerBottomSheetShell(
        title = title ?: "Select date",
        subtitle = selectedDateSubtitle,
        onDismiss = onDismiss,
        onConfirm = { onConfirm(selectedDate) }
    ) {
        // Minimal centered Today / Yesterday quick-jump pills
        if (pickerMode == DatePickerViewMode.CALENDAR) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Today" to today, "Yesterday" to yesterday).forEach { (quickLabel, targetDate) ->
                    val isQuickSelected = selectedDate == targetDate
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(
                                color = if (isQuickSelected) colors.azureContainer else colors.inputSurface,
                                shape = CircleShape
                            )
                            .border(
                                width = 0.5.dp,
                                color = if (isQuickSelected) colors.azureAccent.copy(alpha = 0.25f) else colors.divider,
                                shape = CircleShape
                            )
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                selectedDate = targetDate
                                displayedMonth = YearMonth.from(targetDate)
                            }
                            .padding(horizontal = 15.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = quickLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (isQuickSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = if (isQuickSelected) colors.azureAccent else colors.textSecondary
                        )
                    }
                }
            }
        }

        // Framed modern calendar surface
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PickerContainerShape)
                .background(colors.inputSurface, PickerContainerShape)
                .border(0.5.dp, colors.divider, PickerContainerShape)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Month & Year bar with crisp circular navigation buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val headerText = when (pickerMode) {
                    DatePickerViewMode.CALENDAR -> monthYearLabel
                    DatePickerViewMode.YEAR -> "Choose year"
                    DatePickerViewMode.MONTH -> pendingYear.toString()
                }
                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(CircleShape)
                        .background(colors.card, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            pickerMode = when (pickerMode) {
                                DatePickerViewMode.CALENDAR -> {
                                    pendingYear = displayedMonth.year
                                    DatePickerViewMode.YEAR
                                }
                                DatePickerViewMode.YEAR -> DatePickerViewMode.CALENDAR
                                DatePickerViewMode.MONTH -> DatePickerViewMode.YEAR
                            }
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    AnimatedContent(
                        targetState = headerText,
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                fadeIn(tween(160, easing = ShiftlyMotion.FluidEasing)) togetherWith
                                    fadeOut(tween(100, easing = ShiftlyMotion.EmphasizedAccelerate))
                            }
                        },
                        label = "datePickerHeaderFade"
                    ) { labelText ->
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ).tabular(),
                            color = colors.textPrimary
                        )
                    }
                    Icon(
                        imageVector = PhosphorIcons.ArrowDown,
                        contentDescription = "Change year or month",
                        tint = colors.textSecondary,
                        modifier = Modifier
                            .size(14.dp)
                            .graphicsLayer { rotationZ = modeChevronRotation }
                    )
                }

                if (pickerMode == DatePickerViewMode.CALENDAR) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        var prevTapCount by remember { mutableIntStateOf(0) }
                        var nextTapCount by remember { mutableIntStateOf(0) }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.card, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    prevTapCount++
                                    haptics.lightTick()
                                    displayedMonth = displayedMonth.minusMonths(1)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            ShiftlyAnimatedIcon(
                                imageVector = PhosphorIcons.ChevronLeft,
                                contentDescription = "Previous month",
                                tint = colors.textPrimary,
                                triggerKey = prevTapCount,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.card, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    nextTapCount++
                                    haptics.lightTick()
                                    displayedMonth = displayedMonth.plusMonths(1)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            ShiftlyAnimatedIcon(
                                imageVector = PhosphorIcons.ChevronRight,
                                contentDescription = "Next month",
                                tint = colors.textPrimary,
                                triggerKey = nextTapCount,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = pickerMode,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        fadeIn(tween(145, easing = ShiftlyMotion.FluidEasing)) togetherWith
                            fadeOut(tween(100, easing = ShiftlyMotion.EmphasizedAccelerate))
                    }
                },
                label = "datePickerModeFade"
            ) { mode ->
                when (mode) {
                    DatePickerViewMode.YEAR -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 248.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            yearOptions.chunked(3).forEach { rowYears ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowYears.forEach { year ->
                                        val isSelectedYear = year == pendingYear
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (isSelectedYear) {
                                                        Modifier.background(colors.accentBrush(), CircleShape)
                                                    } else {
                                                        Modifier
                                                            .background(colors.card, CircleShape)
                                                            .border(0.5.dp, colors.divider, CircleShape)
                                                    }
                                                )
                                                .shiftlyPressClickable(role = Role.Button) {
                                                    haptics.lightTick()
                                                    pendingYear = year
                                                    pickerMode = DatePickerViewMode.MONTH
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = year.toString(),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = if (isSelectedYear) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 14.sp
                                                ).tabular(),
                                                color = if (isSelectedYear) colors.onAccent else colors.textPrimary
                                            )
                                        }
                                    }
                                    repeat(3 - rowYears.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    DatePickerViewMode.MONTH -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            months.chunked(3).forEach { rowMonths ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowMonths.forEach { monthNum ->
                                        val isSelectedMonth = pendingYear == displayedMonth.year && monthNum == displayedMonth.monthValue
                                        val label = remember(monthNum, locale) {
                                            Month.of(monthNum).getDisplayName(TimeTextStyle.SHORT, locale)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (isSelectedMonth) {
                                                        Modifier.background(colors.accentBrush(), CircleShape)
                                                    } else {
                                                        Modifier
                                                            .background(colors.card, CircleShape)
                                                            .border(0.5.dp, colors.divider, CircleShape)
                                                    }
                                                )
                                                .shiftlyPressClickable(role = Role.Button) {
                                                    haptics.lightTick()
                                                    displayedMonth = YearMonth.of(pendingYear, monthNum)
                                                    pickerMode = DatePickerViewMode.CALENDAR
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = if (isSelectedMonth) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 14.sp
                                                ),
                                                color = if (isSelectedMonth) colors.onAccent else colors.textPrimary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    DatePickerViewMode.CALENDAR -> {
                        AnimatedContent(
                            targetState = displayedMonth,
                            transitionSpec = {
                                if (reduceMotion) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else {
                                    fadeIn(tween(170, easing = ShiftlyMotion.FluidEasing)) togetherWith
                                        fadeOut(tween(110, easing = ShiftlyMotion.EmphasizedAccelerate))
                                }
                            },
                            label = "datePickerMonthFade"
                        ) { activeMonth ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    weekdayLabels.forEach { dayLabel ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dayLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp,
                                                    letterSpacing = 0.5.sp
                                                ),
                                                color = colors.textMuted
                                            )
                                        }
                                    }
                                }

                                val firstOfMonth = activeMonth.atDay(1)
                                val leadingEmpty = firstOfMonth.dayOfWeek.value % 7
                                val daysInMonth = activeMonth.lengthOfMonth()
                                val totalCells = leadingEmpty + daysInMonth
                                val rowCount = (totalCells + 6) / 7

                                for (row in 0 until rowCount) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        for (col in 0 until 7) {
                                            val cellIndex = row * 7 + col
                                            val dayNum = cellIndex - leadingEmpty + 1
                                            if (dayNum in 1..daysInMonth) {
                                                val cellDate = activeMonth.atDay(dayNum)
                                                val isSelected = cellDate == selectedDate
                                                val isToday = cellDate == today
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(44.dp)
                                                        .clip(CircleShape)
                                                        .shiftlyPressClickable(role = Role.Button) {
                                                            haptics.lightTick()
                                                            selectedDate = cellDate
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(38.dp)
                                                            .clip(CircleShape)
                                                            .then(
                                                                when {
                                                                    isSelected -> Modifier.background(colors.accentBrush(), CircleShape)
                                                                    isToday -> Modifier.background(colors.azureContainer, CircleShape)
                                                                    else -> Modifier
                                                                }
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = dayNum.toString(),
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                fontFamily = GoogleSansFontFamily,
                                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                                fontSize = 14.sp
                                                            ).tabular(),
                                                            color = when {
                                                                isSelected -> colors.onAccent
                                                                isToday -> colors.azureAccent
                                                                else -> colors.textPrimary
                                                            }
                                                        )
                                                        if (isToday && !isSelected) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomCenter)
                                                                    .padding(bottom = 4.dp)
                                                                    .size(3.5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(colors.azureAccent, CircleShape)
                                                            )
                                                        }
                                                    }
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modern minimalist Time Picker bottom sheet featuring an airy open-canvas hero time display,
 * smooth 3-column snapping wheel picker (Hour | Minute | AM/PM), 1-tap "Now" pill, and direct keyboard input.
 */
@Composable
fun ShiftlyTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
    title: String = "Select time"
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()

    val safeInitHour = initialHour.coerceIn(0, 23)
    val safeInitMinute = initialMinute.coerceIn(0, 59)

    var hour24 by remember(safeInitHour, safeInitMinute) { mutableIntStateOf(safeInitHour) }
    var minute by remember(safeInitHour, safeInitMinute) { mutableIntStateOf(safeInitMinute) }
    var useKeyboardInput by remember { mutableStateOf(false) }
    var wheelSyncNonce by remember { mutableIntStateOf(0) }

    val isPm = hour24 >= 12
    val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12

    var hourInputText by remember { mutableStateOf(hour12.toString().padStart(2, '0')) }
    var minuteInputText by remember { mutableStateOf(minute.toString().padStart(2, '0')) }

    fun toHour24(h12: Int, pm: Boolean): Int {
        val clamped = h12.coerceIn(1, 12)
        return when {
            pm && clamped == 12 -> 12
            pm -> clamped + 12
            !pm && clamped == 12 -> 0
            else -> clamped
        }
    }

    fun syncInputsFromValues(h24: Int, m: Int) {
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        hourInputText = h12.toString().padStart(2, '0')
        minuteInputText = m.toString().padStart(2, '0')
    }

    fun commitKeyboardIfNeeded() {
        if (useKeyboardInput) {
            val parsedH = hourInputText.toIntOrNull()?.coerceIn(1, 12) ?: hour12
            val parsedM = minuteInputText.toIntOrNull()?.coerceIn(0, 59) ?: minute
            hour24 = toHour24(parsedH, isPm)
            minute = parsedM
        }
    }

    val hourFocusRequester = remember { FocusRequester() }
    LaunchedEffect(useKeyboardInput) {
        if (useKeyboardInput) {
            syncInputsFromValues(hour24, minute)
            runCatching { hourFocusRequester.requestFocus() }
        }
    }

    ShiftlyPickerBottomSheetShell(
        title = title,
        onDismiss = onDismiss,
        onConfirm = {
            commitKeyboardIfNeeded()
            onConfirm(hour24, minute)
        },
        headerLeading = {
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(colors.azureContainer, CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        val now = LocalTime.now()
                        hour24 = now.hour
                        minute = now.minute
                        syncInputsFromValues(hour24, minute)
                        wheelSyncNonce++
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Now",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = colors.azureAccent
                )
            }
        },
        headerExtra = {
            var toggleTapCount by remember { mutableIntStateOf(0) }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .border(0.5.dp, colors.divider, CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        toggleTapCount++
                        haptics.lightTick()
                        if (useKeyboardInput) {
                            commitKeyboardIfNeeded()
                            wheelSyncNonce++
                        }
                        useKeyboardInput = !useKeyboardInput
                    },
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = if (useKeyboardInput) PhosphorIcons.Schedule else PhosphorIcons.Keyboard,
                    contentDescription = if (useKeyboardInput) "Switch to wheel" else "Type time",
                    tint = colors.textPrimary,
                    triggerKey = toggleTapCount,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    ) {
        AnimatedContent(
            targetState = useKeyboardInput,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(160, easing = ShiftlyMotion.FluidEasing)) togetherWith
                        fadeOut(tween(100, easing = ShiftlyMotion.EmphasizedAccelerate))
                }
            },
            label = "timePickerMode"
        ) { keyboardMode ->
            if (keyboardMode) {
                ModernKeyboardTimeEditor(
                    hourText = hourInputText,
                    minuteText = minuteInputText,
                    isPm = isPm,
                    hourFocusRequester = hourFocusRequester,
                    onHourChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        hourInputText = digits
                        digits.toIntOrNull()?.takeIf { it in 1..12 }?.let {
                            hour24 = toHour24(it, isPm)
                        }
                    },
                    onMinuteChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        minuteInputText = digits
                        digits.toIntOrNull()?.takeIf { it in 0..59 }?.let {
                            minute = it
                        }
                    },
                    onPeriodChange = { targetPm ->
                        if (targetPm != isPm) {
                            haptics.lightTick()
                            hour24 = toHour24(hour12, targetPm)
                            syncInputsFromValues(hour24, minute)
                        }
                    }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ModernHeroTimeDisplay(
                        hour12 = hour12,
                        minute = minute,
                        isPm = isPm
                    )

                    key(wheelSyncNonce) {
                        ModernTimeWheelPicker(
                            hour12 = hour12,
                            minute = minute,
                            isPm = isPm,
                            onTimeChanged = { newH12, newMin, newPm ->
                                val nextH24 = toHour24(newH12, newPm)
                                if (nextH24 != hour24 || newMin != minute) {
                                    hour24 = nextH24
                                    minute = newMin
                                    syncInputsFromValues(hour24, minute)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modern two-step Start -> End Time Range Picker bottom sheet with a sleek monochrome
 * live duration step switcher, open-canvas hero readout, snapping wheel picker, and keyboard mode.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyManualTimeRangeDialog(
    initialStartHour: Int,
    initialStartMinute: Int,
    initialEndHour: Int,
    initialEndMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()

    var isEndStep by remember { mutableStateOf(false) }
    var startHour by remember(initialStartHour) { mutableIntStateOf(initialStartHour.coerceIn(0, 23)) }
    var startMinute by remember(initialStartMinute) { mutableIntStateOf(initialStartMinute.coerceIn(0, 59)) }
    var endHour by remember(initialEndHour) { mutableIntStateOf(initialEndHour.coerceIn(0, 23)) }
    var endMinute by remember(initialEndMinute) { mutableIntStateOf(initialEndMinute.coerceIn(0, 59)) }
    var useKeyboardInput by remember { mutableStateOf(false) }
    var wheelSyncNonce by remember { mutableIntStateOf(0) }

    val activeHour24 = if (isEndStep) endHour else startHour
    val activeMinute = if (isEndStep) endMinute else startMinute
    val isPm = activeHour24 >= 12
    val activeHour12 = if (activeHour24 % 12 == 0) 12 else activeHour24 % 12

    var hourInputText by remember(isEndStep) { mutableStateOf(activeHour12.toString().padStart(2, '0')) }
    var minuteInputText by remember(isEndStep) { mutableStateOf(activeMinute.toString().padStart(2, '0')) }

    fun toHour24(h12: Int, pm: Boolean): Int {
        val clamped = h12.coerceIn(1, 12)
        return when {
            pm && clamped == 12 -> 12
            pm -> clamped + 12
            !pm && clamped == 12 -> 0
            else -> clamped
        }
    }

    fun setActiveTime(newHour24: Int, newMinute: Int) {
        val clampedH = newHour24.coerceIn(0, 23)
        val clampedM = newMinute.coerceIn(0, 59)
        if (isEndStep) {
            endHour = clampedH
            endMinute = clampedM
        } else {
            startHour = clampedH
            startMinute = clampedM
        }
        val h12 = if (clampedH % 12 == 0) 12 else clampedH % 12
        hourInputText = h12.toString().padStart(2, '0')
        minuteInputText = clampedM.toString().padStart(2, '0')
    }

    fun commitKeyboardIfNeeded() {
        if (useKeyboardInput) {
            val parsedH = hourInputText.toIntOrNull()?.coerceIn(1, 12) ?: activeHour12
            val parsedM = minuteInputText.toIntOrNull()?.coerceIn(0, 59) ?: activeMinute
            setActiveTime(toHour24(parsedH, isPm), parsedM)
        }
    }

    val hourFocusRequester = remember { FocusRequester() }
    LaunchedEffect(useKeyboardInput, isEndStep) {
        if (useKeyboardInput) {
            val h12 = if (activeHour24 % 12 == 0) 12 else activeHour24 % 12
            hourInputText = h12.toString().padStart(2, '0')
            minuteInputText = activeMinute.toString().padStart(2, '0')
            runCatching { hourFocusRequester.requestFocus() }
        }
    }

    val startCompact = remember(startHour, startMinute) {
        ShiftlyFormatters.formatCompact12h(startHour, startMinute)
    }
    val endCompact = remember(endHour, endMinute) {
        ShiftlyFormatters.formatCompact12h(endHour, endMinute)
    }
    val rangeDurationText = remember(startHour, startMinute, endHour, endMinute) {
        val sMins = startHour * 60 + startMinute
        var eMins = endHour * 60 + endMinute
        if (eMins <= sMins) eMins += 24 * 60
        val total = (eMins - sMins).coerceAtLeast(1)
        val h = total / 60
        val m = total % 60
        when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    ShiftlyPickerBottomSheetShell(
        title = if (isEndStep) "End time" else "Start time",
        confirmLabel = if (isEndStep) "Done" else "Next",
        onDismiss = onDismiss,
        onConfirm = {
            commitKeyboardIfNeeded()
            if (!isEndStep) {
                isEndStep = true
            } else {
                onConfirm(startHour, startMinute, endHour, endMinute)
            }
        },
        headerLeading = if (isEndStep) {
            {
                var backTapCount by remember { mutableIntStateOf(0) }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            backTapCount++
                            haptics.lightTick()
                            commitKeyboardIfNeeded()
                            isEndStep = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = PhosphorIcons.ChevronLeft,
                        contentDescription = "Back to start time",
                        tint = colors.textPrimary,
                        triggerKey = backTapCount,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        } else null,
        headerExtra = {
            var toggleTapCount by remember { mutableIntStateOf(0) }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .border(0.5.dp, colors.divider, CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        toggleTapCount++
                        haptics.lightTick()
                        if (useKeyboardInput) {
                            commitKeyboardIfNeeded()
                            wheelSyncNonce++
                        }
                        useKeyboardInput = !useKeyboardInput
                    },
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = if (useKeyboardInput) PhosphorIcons.Schedule else PhosphorIcons.Keyboard,
                    contentDescription = if (useKeyboardInput) "Switch to wheel" else "Type time",
                    tint = colors.textPrimary,
                    triggerKey = toggleTapCount,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    ) {
        // Calm monochrome Start <-> End pill bar with live duration
        val stepThumbColor = if (colors.isDark) colors.cardElevated else PureWhite
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(colors.inputSurface, CircleShape)
                .border(0.5.dp, colors.divider, CircleShape)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .then(
                        if (!isEndStep && !colors.isDark) {
                            Modifier.shadow(2.dp, CircleShape, clip = false, Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.12f))
                        } else Modifier
                    )
                    .clip(CircleShape)
                    .background(if (!isEndStep) stepThumbColor else Color.Transparent, CircleShape)
                    .then(if (!isEndStep) Modifier.border(0.5.dp, colors.divider, CircleShape) else Modifier)
                    .shiftlyPressClickable(role = Role.Tab) {
                        if (isEndStep) {
                            haptics.lightTick()
                            commitKeyboardIfNeeded()
                            isEndStep = false
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Start · $startCompact",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = if (!isEndStep) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    ).tabular(),
                    color = if (!isEndStep) colors.textPrimary else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = rangeDurationText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ).tabular(),
                color = colors.azureAccent,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .then(
                        if (isEndStep && !colors.isDark) {
                            Modifier.shadow(2.dp, CircleShape, clip = false, Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.12f))
                        } else Modifier
                    )
                    .clip(CircleShape)
                    .background(if (isEndStep) stepThumbColor else Color.Transparent, CircleShape)
                    .then(if (isEndStep) Modifier.border(0.5.dp, colors.divider, CircleShape) else Modifier)
                    .shiftlyPressClickable(role = Role.Tab) {
                        if (!isEndStep) {
                            haptics.lightTick()
                            commitKeyboardIfNeeded()
                            isEndStep = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "End · $endCompact",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = if (isEndStep) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    ).tabular(),
                    color = if (isEndStep) colors.textPrimary else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        AnimatedContent(
            targetState = isEndStep to useKeyboardInput,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(150, easing = ShiftlyMotion.FluidEasing)) togetherWith
                        fadeOut(tween(100, easing = ShiftlyMotion.EmphasizedAccelerate))
                }
            },
            label = "manualTimeRangeContent"
        ) { (endStep, keyboardMode) ->
            val stepH24 = if (endStep) endHour else startHour
            val stepMin = if (endStep) endMinute else startMinute
            val stepPm = stepH24 >= 12
            val stepH12 = if (stepH24 % 12 == 0) 12 else stepH24 % 12

            if (keyboardMode) {
                ModernKeyboardTimeEditor(
                    hourText = hourInputText,
                    minuteText = minuteInputText,
                    isPm = stepPm,
                    hourFocusRequester = hourFocusRequester,
                    onHourChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        hourInputText = digits
                        digits.toIntOrNull()?.takeIf { it in 1..12 }?.let {
                            setActiveTime(toHour24(it, stepPm), stepMin)
                        }
                    },
                    onMinuteChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        minuteInputText = digits
                        digits.toIntOrNull()?.takeIf { it in 0..59 }?.let {
                            setActiveTime(stepH24, it)
                        }
                    },
                    onPeriodChange = { targetPm ->
                        if (targetPm != stepPm) {
                            haptics.lightTick()
                            setActiveTime(toHour24(stepH12, targetPm), stepMin)
                        }
                    }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ModernHeroTimeDisplay(
                        hour12 = stepH12,
                        minute = stepMin,
                        isPm = stepPm
                    )

                    key(endStep, wheelSyncNonce) {
                        ModernTimeWheelPicker(
                            hour12 = stepH12,
                            minute = stepMin,
                            isPm = stepPm,
                            onTimeChanged = { newH12, newMin, newPm ->
                                val nextH24 = toHour24(newH12, newPm)
                                if (nextH24 != stepH24 || newMin != stepMin) {
                                    setActiveTime(nextH24, newMin)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Open-canvas digital hero readout floating above the wheel picker.
 */
@Composable
private fun ModernHeroTimeDisplay(
    hour12: Int,
    minute: Int,
    isPm: Boolean
) {
    val colors = ShiftlyColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = "${hour12.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 42.sp,
                lineHeight = 48.sp,
                letterSpacing = (-1.0).sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ).tabular(),
            color = colors.textPrimary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.azureContainer, CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isPm) "PM" else "AM",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = colors.azureAccent
            )
        }
    }
}

/**
 * Clean 3-column snapping wheel time picker (Hour 1..12 | : | Minute 00..59 | AM/PM)
 * with centered highlight bar, top/bottom soft fades, and tactile haptic ticks.
 */
@Composable
private fun ModernTimeWheelPicker(
    hour12: Int,
    minute: Int,
    isPm: Boolean,
    onTimeChanged: (hour12: Int, minute: Int, isPm: Boolean) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val currentHour by rememberUpdatedState(hour12)
    val currentMinute by rememberUpdatedState(minute)
    val currentPm by rememberUpdatedState(isPm)
    val currentCallback by rememberUpdatedState(onTimeChanged)

    val wheelHeight = 184.dp
    val itemHeight = 44.dp
    val verticalPadding = (wheelHeight - itemHeight) / 2
    val highlightColor = if (colors.isDark) colors.cardElevated else PureWhite

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(wheelHeight)
            .clip(PickerContainerShape)
            .background(colors.inputSurface, PickerContainerShape)
            .border(0.5.dp, colors.divider, PickerContainerShape),
        contentAlignment = Alignment.Center
    ) {
        // Centered active selection band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(itemHeight)
                .then(
                    if (!colors.isDark) {
                        Modifier.shadow(2.dp, PickerTileShape, clip = false, Color.Black.copy(alpha = 0.06f), Color.Black.copy(alpha = 0.10f))
                    } else Modifier
                )
                .clip(PickerTileShape)
                .background(highlightColor, PickerTileShape)
                .border(0.5.dp, colors.divider, PickerTileShape)
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Hour wheel (1..12, circular wrapping)
            SnappingWheelColumn(
                items = (1..12).map { it.toString().padStart(2, '0') },
                initialSelectedIndex = (hour12 - 1).coerceIn(0, 11),
                infiniteWrap = true,
                itemHeight = itemHeight,
                verticalPadding = verticalPadding,
                onSelectedIndexChanged = { idx ->
                    val pickedHour = idx + 1
                    if (pickedHour != currentHour) {
                        haptics.lightTick()
                        currentCallback(pickedHour, currentMinute, currentPm)
                    }
                },
                modifier = Modifier.weight(1f)
            )

            Text(
                text = ":",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ).tabular(),
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 2.dp)
            )

            // Minute wheel (00..59, circular wrapping)
            SnappingWheelColumn(
                items = (0..59).map { it.toString().padStart(2, '0') },
                initialSelectedIndex = minute.coerceIn(0, 59),
                infiniteWrap = true,
                itemHeight = itemHeight,
                verticalPadding = verticalPadding,
                onSelectedIndexChanged = { idx ->
                    if (idx != currentMinute) {
                        haptics.lightTick()
                        currentCallback(currentHour, idx, currentPm)
                    }
                },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(6.dp))

            // AM / PM wheel (bounded 2-item smooth snap)
            SnappingWheelColumn(
                items = listOf("AM", "PM"),
                initialSelectedIndex = if (isPm) 1 else 0,
                infiniteWrap = false,
                itemHeight = itemHeight,
                verticalPadding = verticalPadding,
                onSelectedIndexChanged = { idx ->
                    val pickedPm = idx == 1
                    if (pickedPm != currentPm) {
                        haptics.lightTick()
                        currentCallback(currentHour, currentMinute, pickedPm)
                    }
                },
                modifier = Modifier.weight(0.9f)
            )
        }

        // Top soft fade gradient
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(48.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(colors.inputSurface, colors.inputSurface.copy(alpha = 0f))
                    )
                )
        )

        // Bottom soft fade gradient
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(48.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(colors.inputSurface.copy(alpha = 0f), colors.inputSurface)
                    )
                )
        )
    }
}

@Composable
private fun SnappingWheelColumn(
    items: List<String>,
    initialSelectedIndex: Int,
    infiniteWrap: Boolean,
    itemHeight: androidx.compose.ui.unit.Dp,
    verticalPadding: androidx.compose.ui.unit.Dp,
    onSelectedIndexChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val scope = rememberCoroutineScope()
    val count = items.size
    val totalCount = if (infiniteWrap) count * 200 else count
    val initialRawIndex = remember(count, initialSelectedIndex, infiniteWrap) {
        if (infiniteWrap) {
            val midBase = (totalCount / 2) - ((totalCount / 2) % count)
            midBase + initialSelectedIndex.coerceIn(0, count - 1)
        } else {
            initialSelectedIndex.coerceIn(0, count - 1)
        }
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialRawIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val currentOnChanged by rememberUpdatedState(onSelectedIndexChanged)

    val centeredRawIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull { info ->
                abs((info.offset + info.size / 2) - viewportCenter)
            }?.index ?: listState.firstVisibleItemIndex
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { centeredRawIndex }
            .distinctUntilChanged()
            .drop(1)
            .collect { raw ->
                val mapped = ((raw % count) + count) % count
                currentOnChanged(mapped)
            }
    }

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior,
        contentPadding = PaddingValues(vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize()
    ) {
        items(count = totalCount, key = { it }) { rawIndex ->
            val mappedIndex = ((rawIndex % count) + count) % count
            val distance = abs(rawIndex - centeredRawIndex)
            val isCentered = distance == 0
            val itemAlpha = when (distance) {
                0 -> 1f
                1 -> 0.48f
                else -> 0.22f
            }
            val itemScale = when (distance) {
                0 -> 1f
                1 -> 0.88f
                else -> 0.78f
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .graphicsLayer {
                        alpha = itemAlpha
                        scaleX = itemScale
                        scaleY = itemScale
                    }
                    .shiftlyPressClickable(role = Role.Button) {
                        if (rawIndex != centeredRawIndex) {
                            scope.launch {
                                listState.animateScrollToItem(rawIndex)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = items[mappedIndex],
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 21.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ).tabular(),
                    color = if (isCentered) colors.textPrimary else colors.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Clean keyboard time entry mode with open-canvas tonal digit fields and monochrome AM/PM capsule toggle.
 */
@Composable
private fun ModernKeyboardTimeEditor(
    hourText: String,
    minuteText: String,
    isPm: Boolean,
    hourFocusRequester: FocusRequester,
    onHourChange: (String) -> Unit,
    onMinuteChange: (String) -> Unit,
    onPeriodChange: (Boolean) -> Unit
) {
    val colors = ShiftlyColors.current
    var editingHour by remember { mutableStateOf(true) }
    val thumbColor = if (colors.isDark) colors.cardElevated else PureWhite

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeDigitInputBox(
                text = hourText,
                isActive = editingHour,
                focusRequester = hourFocusRequester,
                onFocus = { editingHour = true },
                onValueChange = onHourChange
            )
            Text(
                text = ":",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp
                ).tabular(),
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            TimeDigitInputBox(
                text = minuteText,
                isActive = !editingHour,
                onFocus = { editingHour = false },
                onValueChange = onMinuteChange
            )
        }

        // Sleek horizontal monochrome AM / PM capsule toggle
        Row(
            modifier = Modifier
                .width(156.dp)
                .height(40.dp)
                .clip(CircleShape)
                .background(colors.inputSurface, CircleShape)
                .border(0.5.dp, colors.divider, CircleShape)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            listOf("AM" to false, "PM" to true).forEach { (label, targetPm) ->
                val isSelected = isPm == targetPm
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(if (isSelected) thumbColor else Color.Transparent, CircleShape)
                        .then(if (isSelected) Modifier.border(0.5.dp, colors.divider, CircleShape) else Modifier)
                        .shiftlyPressClickable(role = Role.RadioButton) {
                            onPeriodChange(targetPm)
                        }
                        .semantics { selected = isSelected },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = if (isSelected) colors.textPrimary else colors.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeDigitInputBox(
    text: String,
    isActive: Boolean,
    onFocus: () -> Unit,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester? = null
) {
    val colors = ShiftlyColors.current
    val bgColor = if (isActive) colors.azureContainer else colors.inputSurface
    val contentColor = if (isActive) colors.azureAccent else colors.textPrimary

    Box(
        modifier = Modifier
            .size(width = 88.dp, height = 74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor, RoundedCornerShape(18.dp))
            .border(
                width = 0.5.dp,
                color = if (isActive) colors.azureAccent.copy(alpha = 0.35f) else colors.divider,
                shape = RoundedCornerShape(18.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = text,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.displaySmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                textAlign = TextAlign.Center,
                color = contentColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ).tabular(),
            cursorBrush = SolidColor(colors.azureAccent),
            modifier = Modifier
                .fillMaxWidth()
                .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
                .onFocusChanged { if (it.isFocused) onFocus() }
        )
    }
}

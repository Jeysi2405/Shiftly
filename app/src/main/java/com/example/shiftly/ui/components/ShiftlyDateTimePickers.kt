package com.example.shiftly.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.DarkShiftlyColors
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlySpacing
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as TimeTextStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily
/**
 * Shared OLED picker dialog shell used by Date and Time pickers:
 * Shared rounded dark bottom-sheet shell used by ShiftlyDatePickerDialog and ShiftlyTimePickerDialog.
 * Drag handle, Sentence case title, single subtle top-right 48.dp close button,
 * flat borderless surface, and one clean full-width Done button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShiftlyPickerBottomSheetShell(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmLabel: String = "Done",
    headerExtra: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        // Title + optional extras + single subtle top-right 48.dp close button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = if (headerExtra != null) 44.dp else 8.dp)
                    .semantics { heading() }
            )
            if (headerExtra != null) {
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    headerExtra.invoke(this)
                }
            }
        }

        content()

        // One clean full-width Done button (no redundant Cancel button)
        Button(
            onClick = {
                haptics.lightTick()
                onConfirm()
            },
            shape = PrimaryButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.azurePrimary,
                contentColor = colors.onAzurePrimary
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(SheetButtonHeight)
        ) {
            Text(
                text = confirmLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
        }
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
 * Unified OLED bottom-sheet date picker shared across all screens and sheets.
 * Displays the current month & year calendar; tapping the month/year header smoothly fades
 * through Year -> Month -> Calendar.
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
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var displayedMonth by remember(initialDate) { mutableStateOf(YearMonth.from(initialDate)) }
    var pickerMode by remember { mutableStateOf(DatePickerViewMode.CALENDAR) }
    var pendingYear by remember(initialDate) { mutableIntStateOf(initialDate.year) }

    val monthYearLabel = remember(displayedMonth, locale) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }
    val weekdayLabels = remember {
        listOf("S", "M", "T", "W", "T", "F", "S")
    }
    val yearOptions = remember(today, displayedMonth) {
        val minY = minOf(today.year - 10, displayedMonth.year - 5)
        val maxY = maxOf(today.year + 10, displayedMonth.year + 5)
        (minY..maxY).toList()
    }
    val months = remember { (1..12).toList() }

    ShiftlyPickerBottomSheetShell(
        title = title ?: "Select date",
        onDismiss = onDismiss,
        onConfirm = { onConfirm(selectedDate) }
    ) {
        // Quick-jump date pills (Today / Yesterday) when browsing the calendar
        if (pickerMode == DatePickerViewMode.CALENDAR) {
            val yesterday = remember(today) { today.minusDays(1) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Today" to today, "Yesterday" to yesterday).forEach { (quickLabel, targetDate) ->
                    val isQuickSelected = selectedDate == targetDate
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(
                                color = if (isQuickSelected) colors.azureContainer else colors.inputSurface,
                                shape = CircleShape
                            )
                            .then(
                                if (isQuickSelected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = colors.azureAccent.copy(alpha = 0.55f),
                                        shape = CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                selectedDate = targetDate
                                displayedMonth = YearMonth.from(targetDate)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = quickLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (isQuickSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            ),
                            color = if (isQuickSelected) colors.azureAccent else colors.textSecondary
                        )
                    }
                }
            }
        }

        // Month & year switcher + 48.dp arrows
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val headerText = when (pickerMode) {
                DatePickerViewMode.CALENDAR -> monthYearLabel
                DatePickerViewMode.YEAR -> "Select year"
                DatePickerViewMode.MONTH -> pendingYear.toString()
            }
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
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
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AnimatedContent(
                    targetState = headerText,
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            fadeIn(tween(180, easing = ShiftlyMotion.FluidEasing)) togetherWith
                                fadeOut(tween(120, easing = ShiftlyMotion.EmphasizedAccelerate))
                        }
                    },
                    label = "datePickerHeaderFade"
                ) { labelText ->
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ).tabular(),
                        color = colors.textPrimary
                    )
                }
                Icon(
                    imageVector = PhosphorIcons.ArrowDown,
                    contentDescription = "Change year or month",
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (pickerMode == DatePickerViewMode.CALENDAR) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            displayedMonth = displayedMonth.minusMonths(1)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            displayedMonth = displayedMonth.plusMonths(1)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.ChevronRight,
                            contentDescription = "Next month",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(22.dp)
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
                            .heightIn(max = 264.dp)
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
                                            .heightIn(min = 48.dp)
                                            .clip(ControlBoxShape)
                                            .background(
                                                color = if (isSelectedYear) colors.azurePrimary else colors.inputSurface,
                                                shape = ControlBoxShape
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
                                            .heightIn(min = 48.dp)
                                            .clip(ControlBoxShape)
                                            .background(
                                                color = if (isSelectedMonth) colors.azurePrimary else colors.inputSurface,
                                                shape = ControlBoxShape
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
                                fadeIn(tween(180, easing = ShiftlyMotion.FluidEasing)) togetherWith
                                    fadeOut(tween(120, easing = ShiftlyMotion.EmphasizedAccelerate))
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
                                            fontSize = 12.sp
                                        ),
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }

                        val firstOfMonth = activeMonth.atDay(1)
                        val leadingEmpty = firstOfMonth.dayOfWeek.value % 7 // Sun = 0 .. Sat = 6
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
                                                .heightIn(min = 48.dp)
                                                .clip(CircleShape)
                                                .shiftlyPressClickable(role = Role.Button) {
                                                    haptics.lightTick()
                                                    selectedDate = cellDate
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        color = when {
                                                            isSelected -> colors.azurePrimary
                                                            isToday -> colors.azureContainer
                                                            else -> Color.Transparent
                                                        },
                                                        shape = CircleShape
                                                    )
                                                    .then(
                                                        if (isToday && !isSelected) {
                                                            Modifier.border(
                                                                width = 1.dp,
                                                                color = colors.azureAccent.copy(alpha = 0.55f),
                                                                shape = CircleShape
                                                            )
                                                        } else {
                                                            Modifier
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

/**
 * Unified OLED bottom-sheet time picker shared across all screens and sheets.
 * Features a one-tap "Now" chip, calm rounded flat hour/minute blocks with active indicator bar,
 * balanced AM/PM pill toggle, interactive radial dial, and direct keyboard input mode.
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

    val safeInitHour = initialHour.coerceIn(0, 23)
    val safeInitMinute = initialMinute.coerceIn(0, 59)

    var hour24 by remember(safeInitHour, safeInitMinute) { mutableIntStateOf(safeInitHour) }
    var minute by remember(safeInitHour, safeInitMinute) { mutableIntStateOf(safeInitMinute) }
    var editingHour by remember { mutableStateOf(true) }
    var useKeyboardInput by remember { mutableStateOf(false) }

    val isPm = hour24 >= 12
    val hour12 = when {
        hour24 % 12 == 0 -> 12
        else -> hour24 % 12
    }

    var hourInputText by remember { mutableStateOf(hour12.toString().padStart(2, '0')) }
    var minuteInputText by remember { mutableStateOf(minute.toString().padStart(2, '0')) }

    fun syncInputsFromValues(h24: Int, m: Int) {
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        hourInputText = h12.toString().padStart(2, '0')
        minuteInputText = m.toString().padStart(2, '0')
    }

    fun setHour12(h12: Int, pm: Boolean) {
        val clamped = h12.coerceIn(1, 12)
        hour24 = when {
            pm && clamped == 12 -> 12
            pm -> clamped + 12
            !pm && clamped == 12 -> 0
            else -> clamped
        }
    }

    fun setPeriod(targetPm: Boolean) {
        if (targetPm == isPm) return
        haptics.lightTick()
        hour24 = if (targetPm) (hour24 + 12).coerceAtMost(23) else (hour24 - 12).coerceAtLeast(0)
        syncInputsFromValues(hour24, minute)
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
            if (useKeyboardInput) {
                val parsedH = hourInputText.toIntOrNull()?.coerceIn(1, 12) ?: hour12
                val parsedM = minuteInputText.toIntOrNull()?.coerceIn(0, 59) ?: minute
                setHour12(parsedH, isPm)
                minute = parsedM
            }
            onConfirm(hour24, minute)
        },
        headerExtra = {
            Box(
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        val now = LocalTime.now()
                        hour24 = now.hour
                        minute = now.minute
                        syncInputsFromValues(hour24, minute)
                    }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.azureAccent.copy(alpha = 0.14f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Now",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.azureAccent
                    )
                }
            }

            IconButton(
                onClick = {
                    haptics.lightTick()
                    useKeyboardInput = !useKeyboardInput
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (useKeyboardInput) PhosphorIcons.Schedule else PhosphorIcons.Keyboard,
                    contentDescription = if (useKeyboardInput) "Switch to clock" else "Type time",
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    ) {
        // Calm rounded flat hour / minute selector + balanced AM/PM pill toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeValueBlock(
                text = if (useKeyboardInput) hourInputText else hour12.toString().padStart(2, '0'),
                isActive = editingHour,
                isKeyboardMode = useKeyboardInput,
                focusRequester = hourFocusRequester,
                onClick = {
                    if (!editingHour) {
                        haptics.lightTick()
                        editingHour = true
                    }
                },
                onFocus = { editingHour = true },
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(2)
                    hourInputText = digits
                    val num = digits.toIntOrNull()
                    if (num != null && num in 1..12) {
                        setHour12(num, isPm)
                    }
                }
            )

            Text(
                text = ":",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                ).tabular(),
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            TimeValueBlock(
                text = if (useKeyboardInput) minuteInputText else minute.toString().padStart(2, '0'),
                isActive = !editingHour,
                isKeyboardMode = useKeyboardInput,
                onClick = {
                    if (editingHour) {
                        haptics.lightTick()
                        editingHour = false
                    }
                },
                onFocus = { editingHour = false },
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(2)
                    minuteInputText = digits
                    val num = digits.toIntOrNull()
                    if (num != null && num in 0..59) {
                        minute = num
                    }
                }
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Balanced AM / PM toggle matching shared corner radius
            Column(
                modifier = Modifier
                    .clip(ControlBoxShape)
                    .background(colors.inputSurface, ControlBoxShape)
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf("AM" to false, "PM" to true).forEach { (periodLabel, targetPm) ->
                    val selectedPeriod = isPm == targetPm
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                color = if (selectedPeriod) colors.azurePrimary else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .shiftlyPressClickable(role = Role.RadioButton) {
                                setPeriod(targetPm)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .semantics { selected = selectedPeriod },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = periodLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (selectedPeriod) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = if (selectedPeriod) colors.onAccent else colors.textSecondary
                        )
                    }
                }
            }
        }

        if (useKeyboardInput) {
            Text(
                text = "Tap hours or minutes to type (1–12 and 00–59)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 12.sp
                ).tabular(),
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                CalmRadialClockDial(
                    value = if (editingHour) hour12 else minute,
                    isHourMode = editingHour,
                    onValueChange = { newVal ->
                        if (editingHour) {
                            if (newVal != hour12) {
                                haptics.lightTick()
                                setHour12(newVal, isPm)
                                syncInputsFromValues(hour24, minute)
                            }
                        } else {
                            if (newVal != minute) {
                                haptics.lightTick()
                                minute = newVal
                                syncInputsFromValues(hour24, minute)
                            }
                        }
                    },
                    onInteractionEnd = {
                        if (editingHour) {
                            editingHour = false
                        }
                    }
                )
            }
        }
    }
}

/**
 * Two-step sliding manual time range picker:
 * Step 1 prompts Start time with a single "Next" button;
 * slides horizontally to Step 2 (End time) with a single "Done" button.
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
    var editingHour by remember(isEndStep) { mutableStateOf(true) }
    var useKeyboardInput by remember { mutableStateOf(false) }

    val activeHour24 = if (isEndStep) endHour else startHour
    val activeMinute = if (isEndStep) endMinute else startMinute
    val isPm = activeHour24 >= 12
    val activeHour12 = when {
        activeHour24 % 12 == 0 -> 12
        else -> activeHour24 % 12
    }

    var hourInputText by remember(isEndStep) { mutableStateOf(activeHour12.toString().padStart(2, '0')) }
    var minuteInputText by remember(isEndStep) { mutableStateOf(activeMinute.toString().padStart(2, '0')) }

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

    fun toHour24(h12: Int, pm: Boolean): Int {
        val clamped = h12.coerceIn(1, 12)
        return when {
            pm && clamped == 12 -> 12
            pm -> clamped + 12
            !pm && clamped == 12 -> 0
            else -> clamped
        }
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

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        // Header with back arrow on End time + centered title + keyboard toggle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            if (isEndStep) {
                IconButton(
                    onClick = {
                        haptics.lightTick()
                        commitKeyboardIfNeeded()
                        isEndStep = false
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.ChevronLeft,
                        contentDescription = "Back to start time",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = if (isEndStep) "End time" else "Start time",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 52.dp)
                    .semantics { heading() }
            )
            IconButton(
                onClick = {
                    haptics.lightTick()
                    useKeyboardInput = !useKeyboardInput
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = if (useKeyboardInput) PhosphorIcons.Schedule else PhosphorIcons.Keyboard,
                    contentDescription = if (useKeyboardInput) "Switch to clock" else "Type time",
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // Live 2-step summary pill bar (Start -> End + calculated duration)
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(colors.inputSurface, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(
                        color = if (!isEndStep) colors.azureContainer else Color.Transparent,
                        shape = CircleShape
                    )
                    .then(
                        if (!isEndStep) {
                            Modifier.border(1.dp, colors.azureAccent.copy(alpha = 0.55f), CircleShape)
                        } else {
                            Modifier
                        }
                    )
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
                    color = if (!isEndStep) colors.azureAccent else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.card, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = rangeDurationText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ).tabular(),
                    color = colors.textMuted,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(
                        color = if (isEndStep) colors.azureContainer else Color.Transparent,
                        shape = CircleShape
                    )
                    .then(
                        if (isEndStep) {
                            Modifier.border(1.dp, colors.azureAccent.copy(alpha = 0.55f), CircleShape)
                        } else {
                            Modifier
                        }
                    )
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
                    color = if (isEndStep) colors.azureAccent else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Slide horizontally between Start time and End time
        AnimatedContent(
            targetState = isEndStep,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(145, easing = ShiftlyMotion.FluidEasing)) togetherWith
                        fadeOut(tween(100, easing = ShiftlyMotion.EmphasizedAccelerate))
                }
            },
            label = "manualTimeRangeSlide"
        ) { endStep ->
            val stepH24 = if (endStep) endHour else startHour
            val stepMin = if (endStep) endMinute else startMinute
            val stepPm = stepH24 >= 12
            val stepH12 = if (stepH24 % 12 == 0) 12 else stepH24 % 12

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeValueBlock(
                        text = if (useKeyboardInput) hourInputText else stepH12.toString().padStart(2, '0'),
                        isActive = editingHour,
                        isKeyboardMode = useKeyboardInput,
                        focusRequester = hourFocusRequester,
                        onClick = {
                            if (!editingHour) {
                                haptics.lightTick()
                                editingHour = true
                            }
                        },
                        onFocus = { editingHour = true },
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(2)
                            hourInputText = digits
                            val num = digits.toIntOrNull()
                            if (num != null && num in 1..12) {
                                setActiveTime(toHour24(num, stepPm), stepMin)
                            }
                        }
                    )

                    Text(
                        text = ":",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        ).tabular(),
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    TimeValueBlock(
                        text = if (useKeyboardInput) minuteInputText else stepMin.toString().padStart(2, '0'),
                        isActive = !editingHour,
                        isKeyboardMode = useKeyboardInput,
                        onClick = {
                            if (editingHour) {
                                haptics.lightTick()
                                editingHour = false
                            }
                        },
                        onFocus = { editingHour = false },
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(2)
                            minuteInputText = digits
                            val num = digits.toIntOrNull()
                            if (num != null && num in 0..59) {
                                setActiveTime(stepH24, num)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier
                            .clip(ControlBoxShape)
                            .background(colors.inputSurface, ControlBoxShape)
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf("AM" to false, "PM" to true).forEach { (periodLabel, targetPm) ->
                            val selectedPeriod = stepPm == targetPm
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        color = if (selectedPeriod) colors.azurePrimary else Color.Transparent,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .shiftlyPressClickable(role = Role.RadioButton) {
                                        if (targetPm != stepPm) {
                                            haptics.lightTick()
                                            val updatedH = if (targetPm) (stepH24 + 12).coerceAtMost(23) else (stepH24 - 12).coerceAtLeast(0)
                                            setActiveTime(updatedH, stepMin)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .semantics { selected = selectedPeriod },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = periodLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = if (selectedPeriod) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = if (selectedPeriod) colors.onAccent else colors.textSecondary
                                )
                            }
                        }
                    }
                }

                if (useKeyboardInput) {
                    Text(
                        text = "Tap hours or minutes to type (1–12 and 00–59)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmRadialClockDial(
                            value = if (editingHour) stepH12 else stepMin,
                            isHourMode = editingHour,
                            onValueChange = { newVal ->
                                if (editingHour) {
                                    if (newVal != stepH12) {
                                        haptics.lightTick()
                                        setActiveTime(toHour24(newVal, stepPm), stepMin)
                                    }
                                } else {
                                    if (newVal != stepMin) {
                                        haptics.lightTick()
                                        setActiveTime(stepH24, newVal)
                                    }
                                }
                            },
                            onInteractionEnd = {
                                if (editingHour) {
                                    editingHour = false
                                }
                            }
                        )
                    }
                }
            }
        }

        // Single bottom button: "Next" on Start time, "Done" on End time
        Button(
            onClick = {
                haptics.lightTick()
                commitKeyboardIfNeeded()
                if (!isEndStep) {
                    isEndStep = true
                } else {
                    onConfirm(startHour, startMinute, endHour, endMinute)
                }
            },
            shape = PrimaryButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.azurePrimary,
                contentColor = colors.onAzurePrimary
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(SheetButtonHeight)
        ) {
            Text(
                text = if (isEndStep) "Done" else "Next",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
        }
    }
}

@Composable
private fun TimeValueBlock(
    text: String,
    isActive: Boolean,
    isKeyboardMode: Boolean,
    onClick: () -> Unit,
    onFocus: () -> Unit,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester? = null
) {
    val colors = ShiftlyColors.current
    val bgColor = if (isActive) colors.azureContainer else colors.inputSurface
    val contentColor = if (isActive) colors.azureAccent else colors.textPrimary

    Box(
        modifier = Modifier
            .size(width = 86.dp, height = 74.dp)
            .clip(ControlBoxShape)
            .background(bgColor, ControlBoxShape)
            .then(
                if (isActive) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = colors.azureAccent.copy(alpha = 0.65f),
                        shape = ControlBoxShape
                    )
                } else {
                    Modifier
                }
            )
            .then(
                if (!isKeyboardMode) {
                    Modifier.shiftlyPressClickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isKeyboardMode) {
            BasicTextField(
                value = text,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    textAlign = TextAlign.Center,
                    color = contentColor
                ).tabular(),
                cursorBrush = SolidColor(colors.azureAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
                    .onFocusChanged { if (it.isFocused) onFocus() }
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp
                ).tabular(),
                color = contentColor
            )
        }

        // Subtle active indicator bar so hour vs minute selection is unmistakable
        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .size(width = 24.dp, height = 3.dp)
                    .clip(CircleShape)
                    .background(colors.azureAccent)
            )
        }
    }
}

@Composable
private fun CalmRadialClockDial(
    value: Int,
    isHourMode: Boolean,
    onValueChange: (Int) -> Unit,
    onInteractionEnd: () -> Unit
) {
    val colors = ShiftlyColors.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnInteractionEnd by rememberUpdatedState(onInteractionEnd)
    val currentIsHourMode by rememberUpdatedState(isHourMode)

    val dialSize = 236.dp
    val dialColor = colors.inputSurface
    val handColor = colors.azurePrimary
    val selectedTextColor = colors.onAccent
    val unselectedTextColor = colors.textSecondaryStrong

    val markerLabels = remember(isHourMode) {
        if (isHourMode) {
            (0 until 12).map { i -> if (i == 0) "12" else i.toString() }
        } else {
            (0 until 12).map { i -> (i * 5).toString().padStart(2, '0') }
        }
    }

    val selectedAngleDeg = if (isHourMode) {
        (value % 12) * 30.0 - 90.0
    } else {
        (value % 60) * 6.0 - 90.0
    }

    fun pickFromOffset(offset: Offset, center: Offset) {
        val dx = offset.x - center.x
        val dy = offset.y - center.y
        var angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0
        if (angleDeg < 0.0) angleDeg += 360.0
        if (currentIsHourMode) {
            val step = ((angleDeg / 30.0).roundToInt()) % 12
            currentOnValueChange(if (step == 0) 12 else step)
        } else {
            val step = ((angleDeg / 6.0).roundToInt()) % 60
            currentOnValueChange(step)
        }
    }

    Box(
        modifier = Modifier
            .size(dialSize)
            .clip(CircleShape)
            .background(dialColor, CircleShape)
            .pointerInput(Unit) {
                val center = Offset(size.width / 2f, size.height / 2f)
                detectTapGestures { pos ->
                    pickFromOffset(pos, center)
                    currentOnInteractionEnd()
                }
            }
            .pointerInput(Unit) {
                val center = Offset(size.width / 2f, size.height / 2f)
                detectDragGestures(
                    onDragStart = { pos -> pickFromOffset(pos, center) },
                    onDrag = { change, _ ->
                        change.consume()
                        pickFromOffset(change.position, center)
                    },
                    onDragEnd = { currentOnInteractionEnd() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        val markerRadius = 86.dp
        val markerRadiusPx = with(LocalDensity.current) { markerRadius.toPx() }
        val handleRadiusPx = with(LocalDensity.current) { 20.dp.toPx() }
        val centerDotPx = with(LocalDensity.current) { 4.dp.toPx() }
        val lineWidthPx = with(LocalDensity.current) { 2.dp.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val rad = Math.toRadians(selectedAngleDeg)
            val tip = Offset(
                x = center.x + (cos(rad) * markerRadiusPx).toFloat(),
                y = center.y + (sin(rad) * markerRadiusPx).toFloat()
            )
            drawLine(
                color = handColor,
                start = center,
                end = tip,
                strokeWidth = lineWidthPx,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = handColor,
                radius = centerDotPx,
                center = center
            )
            drawCircle(
                color = handColor,
                radius = handleRadiusPx,
                center = tip
            )
        }

        markerLabels.forEachIndexed { index, label ->
            val angleRad = (index * 30.0 - 90.0) * (PI / 180.0)
            val xDp = (cos(angleRad) * markerRadius.value).dp
            val yDp = (sin(angleRad) * markerRadius.value).dp
            val isMarkerSelected = if (isHourMode) {
                val targetHour = if (index == 0) 12 else index
                value == targetHour
            } else {
                value == index * 5
            }

            Box(
                modifier = Modifier
                    .offset(x = xDp, y = yDp)
                    .size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = if (isMarkerSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp
                    ).tabular(),
                    color = if (isMarkerSelected) selectedTextColor else unselectedTextColor
                )
            }
        }
    }
}

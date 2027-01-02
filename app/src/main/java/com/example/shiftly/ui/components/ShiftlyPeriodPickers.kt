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
 * Separate Month and Year selectors, with an optional third trailing selector (e.g., Category).
 */
@Composable
fun ShiftlyMonthYearFilterBar(
    selectedMonth: YearMonth,
    availableYears: List<Int>,
    onSelectMonth: (Int) -> Unit,
    onSelectYear: (Int) -> Unit,
    modifier: Modifier = Modifier,
    trailingSelectorLabel: String? = null,
    onTrailingSelectorClick: (() -> Unit)? = null
) {
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]

    var showMonthPicker by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }

    val hasTrailing = !trailingSelectorLabel.isNullOrBlank() && onTrailingSelectorClick != null
    val monthText = remember(selectedMonth, locale) {
        selectedMonth.month.getDisplayName(
            TimeTextStyle.SHORT,
            locale
        )
    }
    val yearOptions = remember(availableYears, selectedMonth) {
        (availableYears + selectedMonth.year).distinct().sortedDescending()
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShiftlyFilterDropdownPill(
            text = monthText,
            contentDescription = "Select month",
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                showMonthPicker = true
            },
            modifier = Modifier.weight(1f)
        )

        ShiftlyFilterDropdownPill(
            text = selectedMonth.year.toString(),
            contentDescription = "Select year",
            isTabular = true,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                showYearPicker = true
            },
            modifier = Modifier.weight(if (hasTrailing) 0.9f else 1f)
        )

        if (hasTrailing) {
            ShiftlyFilterDropdownPill(
                text = trailingSelectorLabel.orEmpty(),
                contentDescription = "Select category",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTrailingSelectorClick.invoke()
                },
                modifier = Modifier.weight(1.2f)
            )
        }
    }

    if (showMonthPicker) {
        ShiftlyMonthYearPickerSheet(
            selectedMonth = selectedMonth,
            availableYears = yearOptions,
            onSelectMonthYear = { yr, m ->
                if (yr != selectedMonth.year) onSelectYear(yr)
                onSelectMonth(m)
            },
            onDismiss = { showMonthPicker = false }
        )
    }

    if (showYearPicker) {
        ShiftlyYearPickerSheet(
            selectedYear = selectedMonth.year,
            availableYears = yearOptions,
            onSelectYear = {
                onSelectYear(it)
                showYearPicker = false
            },
            onDismiss = { showYearPicker = false }
        )
    }
}

object ShiftlyPeriodPickerDefaults {
    fun buildYearOptions(availableYears: List<Int>, selectedYear: Int): List<Int> {
        val currentYear = LocalDate.now().year
        return (availableYears + selectedYear + (currentYear - 4..currentYear + 2))
            .distinct()
            .sortedDescending()
    }
}

/**
 * Uniform Year & Month picker sheet used across Work Shift, Expenses, Split Bill, and Activity.
 * Starts on Months for the active year with quick `< Year ▾ >` controls, a 1-tap `This month`
 * jump, and smooth transition to the full Year grid when tapping the year button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyMonthYearPickerSheet(
    selectedMonth: YearMonth,
    availableYears: List<Int>,
    onSelectMonthYear: (year: Int, monthValue: Int) -> Unit,
    onDismiss: () -> Unit,
    onClearFilter: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val locale = LocalConfiguration.current.locales[0]
    val months = remember { (1..12).toList() }
    val todayYm = remember { YearMonth.now() }
    val yearOptions = remember(availableYears, selectedMonth) {
        ShiftlyPeriodPickerDefaults.buildYearOptions(availableYears, selectedMonth.year)
    }
    val minYear = yearOptions.minOrNull() ?: (todayYm.year - 4)
    val maxYear = yearOptions.maxOrNull() ?: (todayYm.year + 2)

    var step by remember { mutableStateOf(MonthYearStep.MONTH) }
    var pickedYear by remember(selectedMonth) { mutableIntStateOf(selectedMonth.year) }
    val tileShape = RoundedCornerShape(16.dp)

    ShiftlyModalBottomSheet(onDismiss = onDismiss, verticalSpacing = 14.dp) {
        ShiftlySheetHeader(
            title = if (step == MonthYearStep.YEAR) "Select year" else "Select month"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val selectedMonthLabel = remember(selectedMonth, pickedYear, locale) {
                if (pickedYear == selectedMonth.year) {
                    selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
                } else {
                    pickedYear.toString()
                }
            }
            val headerText = when (step) {
                MonthYearStep.YEAR -> "Choose year"
                MonthYearStep.MONTH -> selectedMonthLabel
            }

            Row(
                modifier = Modifier
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .border(0.5.dp, colors.divider, CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        step = if (step == MonthYearStep.YEAR) MonthYearStep.MONTH else MonthYearStep.YEAR
                    }
                    .padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                    label = "monthYearHeaderTextFade"
                ) { textValue ->
                    Text(
                        text = textValue,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ).tabular(),
                        color = colors.textPrimary
                    )
                }
                Icon(
                    imageVector = PhosphorIcons.ArrowDown,
                    contentDescription = "Switch year view",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (onClearFilter != null) {
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(colors.azureContainer, CircleShape)
                            .border(0.5.dp, colors.azureAccent.copy(alpha = 0.25f), CircleShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                onClearFilter()
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "All",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            ),
                            color = colors.azureAccent
                        )
                    }
                }
                if (step == MonthYearStep.MONTH) {
                    var prevTapCount by remember { mutableIntStateOf(0) }
                    var nextTapCount by remember { mutableIntStateOf(0) }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.inputSurface, CircleShape)
                            .border(0.5.dp, colors.divider, CircleShape)
                            .shiftlyPressClickable(enabled = pickedYear > minYear, role = Role.Button) {
                                if (pickedYear > minYear) {
                                    prevTapCount++
                                    haptics.lightTick()
                                    pickedYear = (pickedYear - 1).coerceAtLeast(minYear)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.ChevronLeft,
                            contentDescription = "Previous year",
                            tint = if (pickedYear > minYear) colors.textPrimary else colors.disabledContent,
                            triggerKey = prevTapCount,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.inputSurface, CircleShape)
                            .border(0.5.dp, colors.divider, CircleShape)
                            .shiftlyPressClickable(enabled = pickedYear < maxYear, role = Role.Button) {
                                if (pickedYear < maxYear) {
                                    nextTapCount++
                                    haptics.lightTick()
                                    pickedYear = (pickedYear + 1).coerceAtMost(maxYear)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.ChevronRight,
                            contentDescription = "Next year",
                            tint = if (pickedYear < maxYear) colors.textPrimary else colors.disabledContent,
                            triggerKey = nextTapCount,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        AnimatedContent(
            targetState = step to pickedYear,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(180, easing = ShiftlyMotion.FluidEasing)) togetherWith
                        fadeOut(tween(120, easing = ShiftlyMotion.EmphasizedAccelerate))
                }
            },
            label = "monthYearStepFade"
        ) { (activeStep, activeYear) ->
            when (activeStep) {
                MonthYearStep.YEAR -> {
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
                                rowYears.forEach { yr ->
                                    val isSelectedYear = yr == activeYear
                                    val isCurrentYear = yr == todayYm.year
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(tileShape)
                                            .then(
                                                when {
                                                    isSelectedYear -> Modifier.background(brush = colors.accentBrush(), shape = tileShape)
                                                    isCurrentYear -> Modifier
                                                        .background(colors.azureContainer, tileShape)
                                                        .border(0.5.dp, colors.azureAccent.copy(alpha = 0.3f), tileShape)
                                                    else -> Modifier
                                                        .background(colors.inputSurface, tileShape)
                                                        .border(0.5.dp, colors.divider, tileShape)
                                                }
                                            )
                                            .shiftlyPressClickable(role = Role.RadioButton) {
                                                haptics.lightTick()
                                                pickedYear = yr
                                                step = MonthYearStep.MONTH
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = yr.toString(),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelectedYear || isCurrentYear) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 14.sp
                                            ).tabular(),
                                            color = when {
                                                isSelectedYear -> colors.onAccent
                                                isCurrentYear -> colors.azureAccent
                                                else -> colors.textPrimary
                                            },
                                            maxLines = 1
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

                MonthYearStep.MONTH -> {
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
                                    val isSelected = activeYear == selectedMonth.year && monthNum == selectedMonth.monthValue
                                    val isCurrentMonth = activeYear == todayYm.year && monthNum == todayYm.monthValue
                                    val label = remember(monthNum, locale) {
                                        Month.of(monthNum).getDisplayName(TimeTextStyle.SHORT, locale)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(tileShape)
                                            .then(
                                                when {
                                                    isSelected -> Modifier.background(brush = colors.accentBrush(), shape = tileShape)
                                                    isCurrentMonth -> Modifier
                                                        .background(colors.azureContainer, tileShape)
                                                        .border(0.5.dp, colors.azureAccent.copy(alpha = 0.3f), tileShape)
                                                    else -> Modifier
                                                        .background(colors.inputSurface, tileShape)
                                                        .border(0.5.dp, colors.divider, tileShape)
                                                }
                                            )
                                            .shiftlyPressClickable(role = Role.RadioButton) {
                                                haptics.lightTick()
                                                onSelectMonthYear(activeYear, monthNum)
                                                onDismiss()
                                            }
                                            .semantics(mergeDescendants = true) {
                                                selected = isSelected
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelected || isCurrentMonth) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = when {
                                                isSelected -> colors.onAccent
                                                isCurrentMonth -> colors.azureAccent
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
            }
        }
    }
}

/**
 * Uniform Year-only picker sheet matching ShiftlyMonthYearPickerSheet's exact 3-column grid and year range.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyYearPickerSheet(
    selectedYear: Int,
    availableYears: List<Int>,
    onSelectYear: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val currentYear = remember { LocalDate.now().year }
    val tileShape = RoundedCornerShape(16.dp)
    val yearOptions = remember(availableYears, selectedYear) {
        ShiftlyPeriodPickerDefaults.buildYearOptions(availableYears, selectedYear)
    }

    ShiftlyModalBottomSheet(onDismiss = onDismiss, verticalSpacing = 14.dp) {
        ShiftlySheetHeader(title = "Select year")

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
                    rowYears.forEach { yr ->
                        val isSelectedYear = yr == selectedYear
                        val isCurrent = yr == currentYear
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(tileShape)
                                .then(
                                    when {
                                        isSelectedYear -> Modifier.background(brush = colors.accentBrush(), shape = tileShape)
                                        isCurrent -> Modifier
                                            .background(colors.azureContainer, tileShape)
                                            .border(0.5.dp, colors.azureAccent.copy(alpha = 0.3f), tileShape)
                                        else -> Modifier
                                            .background(colors.inputSurface, tileShape)
                                            .border(0.5.dp, colors.divider, tileShape)
                                    }
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.lightTick()
                                    onSelectYear(yr)
                                    onDismiss()
                                }
                                .semantics(mergeDescendants = true) { selected = isSelectedYear },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = yr.toString(),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = if (isSelectedYear || isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp
                                ).tabular(),
                                color = when {
                                    isSelectedYear -> colors.onAccent
                                    isCurrent -> colors.azureAccent
                                    else -> colors.textPrimary
                                },
                                maxLines = 1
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyMonthPickerSheet(
    selectedMonth: Int,
    onSelectMonth: (Int) -> Unit,
    onDismiss: () -> Unit,
    selectedYear: Int? = null,
    availableYears: List<Int> = emptyList(),
    onSelectYear: ((Int) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val months = remember { (1..12).toList() }
    val tileShape = RoundedCornerShape(16.dp)

    ShiftlyModalBottomSheet(onDismiss = onDismiss, verticalSpacing = 14.dp) {
        ShiftlySheetHeader(
            title = if (selectedYear != null) "Select month & year" else "Select month"
        )

        if (selectedYear != null && availableYears.isNotEmpty() && onSelectYear != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableYears.distinct().sortedDescending().take(4).forEach { yr ->
                    val isSelectedYear = yr == selectedYear
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelectedYear) {
                                    Modifier.background(brush = colors.accentBrush(), shape = CircleShape)
                                } else {
                                    Modifier
                                        .background(colors.inputSurface, CircleShape)
                                        .border(0.5.dp, colors.divider, CircleShape)
                                }
                            )
                            .shiftlyPressClickable(role = Role.RadioButton) {
                                haptics.lightTick()
                                onSelectYear(yr)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = yr.toString(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (isSelectedYear) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            ).tabular(),
                            color = if (isSelectedYear) colors.onAccent else colors.textPrimary
                        )
                    }
                }
            }
        }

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
                        val isSelected = monthNum == selectedMonth
                        val label = remember(monthNum, locale) {
                            Month.of(monthNum).getDisplayName(TimeTextStyle.SHORT, locale)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(tileShape)
                                .then(
                                    if (isSelected) {
                                        Modifier.background(brush = colors.accentBrush(), shape = tileShape)
                                    } else {
                                        Modifier
                                            .background(colors.inputSurface, tileShape)
                                            .border(0.5.dp, colors.divider, tileShape)
                                    }
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.lightTick()
                                    onSelectMonth(monthNum)
                                    onDismiss()
                                }
                                .semantics(mergeDescendants = true) {
                                    selected = isSelected
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = if (isSelected) colors.onAccent else colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShiftlyFilterDropdownPill(
    text: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTabular: Boolean = false
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = ControlBoxShape,
        color = colors.card,
        shadowElevation = 0.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(ControlBoxShape)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ).let { if (isTabular) it.tabular() else it },
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = PhosphorIcons.ArrowDown,
                contentDescription = null,
                tint = colors.iconNeutral,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

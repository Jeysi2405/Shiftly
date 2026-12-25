package com.example.shiftly.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.ReceiptStorageHelper
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.BankCardStyleSpec
import com.example.shiftly.ui.screens.CardVaultPinSheet
import com.example.shiftly.ui.screens.FirstLaunchFlowScreen
import com.example.shiftly.ui.screens.HomeActiveLoanItem
import com.example.shiftly.ui.screens.HomeScreen
import com.example.shiftly.ui.screens.canUseBiometrics
import com.example.shiftly.ui.screens.launchBiometricPrompt
import com.example.shiftly.ui.screens.activity.RecentActivityScreen
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.ToolsScreen
import com.example.shiftly.ui.screens.duties.DayTypePickerBottomSheet
import com.example.shiftly.ui.screens.duties.DutiesScreen
import com.example.shiftly.ui.screens.duties.DutiesViewModel
import com.example.shiftly.ui.screens.duties.EstimatedPayBreakdownCard
import com.example.shiftly.ui.screens.duties.ManualTimeEntryBottomSheet
import com.example.shiftly.ui.screens.duties.ScheduledTimePickerBottomSheet
import com.example.shiftly.ui.screens.expense.ExpenseScreen
import com.example.shiftly.ui.screens.expense.ExpenseViewModel
import com.example.shiftly.ui.screens.expense.categoryDisplayLabel
import com.example.shiftly.ui.screens.expense.categoryMaterialIcon
import com.example.shiftly.ui.screens.loans.ActiveLoansScreen
import com.example.shiftly.ui.screens.loans.AddEditInstallmentLoanSheet
import com.example.shiftly.ui.screens.loans.EditLoanScreen
import com.example.shiftly.ui.screens.loans.LoanDetailScreen
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.payroll.PayrollTrackerScreen
import com.example.shiftly.ui.screens.profile.ProfileScreen
import com.example.shiftly.ui.screens.recurring.RecurringBillsScreen
import com.example.shiftly.ui.screens.utang.UtangScreen
import com.example.shiftly.ui.screens.wallets.WalletsScreen
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.screens.splitbill.SplitBillScreen
import com.example.shiftly.ui.screens.toHomeActiveLoanItems
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.PhilippineHolidayCalendar
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import com.example.shiftly.utils.WalletBalanceCalculator
import com.example.shiftly.workers.ShiftlyDailyWorker
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickLogShiftBottomSheet(
    defaultDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    savedPresets: List<ShiftTimePreset>,
    defaultBreakMinutes: Int = 0,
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
    val dragHandleAlpha by animateFloatAsState(
        targetValue = if (hasChildPickerOpen) 0f else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "quickLogShiftDragHandleAlpha"
    )

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        dragHandleAlpha = dragHandleAlpha,
        verticalSpacing = 12.dp
    ) {
        ShiftlySheetHeader(
            title = "Log shift",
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
            defaultDate = defaultDate,
            hourlyRate = hourlyRate,
            currencySymbol = currencySymbol,
            savedPresets = savedPresets,
            defaultBreakMinutes = defaultBreakMinutes,
            blockedEpochDays = blockedEpochDays,
            onSwitchToEdit = onSwitchToEdit,
            onChildPickerVisibleChange = { hasChildPickerOpen = it },
            onSavePreset = onSavePreset,
            onDeletePreset = onDeletePreset,
            onSave = onSave
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickShiftFormContent(
    defaultDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    savedPresets: List<ShiftTimePreset>,
    defaultBreakMinutes: Int = 0,
    initialStartHour24: Int? = null,
    initialStartMinute: Int? = null,
    initialEndHour24: Int? = null,
    initialEndMinute: Int? = null,
    initialNote: String = "",
    initialDayType: DayType = DayType.ORDINARY,
    initialWorkdayCost: Double = 0.0,
    isEditing: Boolean = false,
    confirmButtonText: String = "Save shift",
    blockedEpochDays: Set<Long> = emptySet(),
    onSwitchToEdit: ((LocalDate) -> Unit)? = null,
    onChildPickerVisibleChange: (Boolean) -> Unit = {},
    onSavePreset: (startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _ -> },
    onDeletePreset: (String) -> Unit = {},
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
    val locale = LocalConfiguration.current.locales[0]
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }
    val yesterday = remember(today) { today.minusDays(1) }

    val availablePresets = remember(savedPresets) {
        savedPresets.map { it.copy(label = ShiftlyFormatters.sanitizePresetLabel(it.label)) }
    }
    val initialPreset = remember(availablePresets) { availablePresets.firstOrNull() }
    val hasExplicitInitialTime = isEditing || (initialStartHour24 != null && initialEndHour24 != null)

    var selectedDate by remember(defaultDate) { mutableStateOf(defaultDate) }
    var startHour by remember(initialStartHour24, isEditing) {
        mutableIntStateOf((initialStartHour24 ?: initialPreset?.startHour24 ?: 9).coerceIn(0, 23))
    }
    var startMinute by remember(initialStartMinute, isEditing) {
        mutableIntStateOf((initialStartMinute ?: initialPreset?.startMinute ?: 0).coerceIn(0, 59))
    }
    var endHour by remember(initialEndHour24, isEditing) {
        mutableIntStateOf((initialEndHour24 ?: initialPreset?.endHour24 ?: 17).coerceIn(0, 23))
    }
    var endMinute by remember(initialEndMinute, isEditing) {
        mutableIntStateOf((initialEndMinute ?: initialPreset?.endMinute ?: 0).coerceIn(0, 59))
    }
    val detectedHoliday = remember(selectedDate) { PhilippineHolidayCalendar.findHoliday(selectedDate) }
    var selectedDayType by remember(defaultDate, initialDayType, isEditing) {
        mutableStateOf(
            if (isEditing) {
                initialDayType
            } else {
                PhilippineHolidayCalendar.findHoliday(defaultDate)?.dayType ?: initialDayType
            }
        )
    }
    var userOverrodeDayType by remember(defaultDate, isEditing) { mutableStateOf(isEditing) }

    LaunchedEffect(selectedDate) {
        if (!userOverrodeDayType) {
            selectedDayType = detectedHoliday?.dayType ?: DayType.ORDINARY
        }
    }
    var breakMinutes by remember(defaultBreakMinutes) { mutableIntStateOf(defaultBreakMinutes.coerceIn(0, 180)) }
    var shiftNote by remember(initialNote) { mutableStateOf(initialNote) }
    var workdayCostText by remember(initialWorkdayCost) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(initialWorkdayCost))
    }
    var hasChosenTime by remember(hasExplicitInitialTime) {
        mutableStateOf(hasExplicitInitialTime || initialPreset != null)
    }
    var showPayDetails by remember { mutableStateOf(false) }
    var showExtraFields by remember(initialNote, initialWorkdayCost) {
        mutableStateOf(initialNote.isNotBlank() || initialWorkdayCost > 0.004)
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showManualTimeSheet by remember { mutableStateOf(false) }
    var showDayTypePicker by remember { mutableStateOf(false) }
    var showPresetTimePicker by remember { mutableStateOf(false) }

    // If presets load asynchronously after sheet opens, auto-select the first preset for 1-tap logging
    LaunchedEffect(availablePresets) {
        if (!hasChosenTime && availablePresets.isNotEmpty()) {
            val first = availablePresets.first()
            startHour = first.startHour24
            startMinute = first.startMinute
            endHour = first.endHour24
            endMinute = first.endMinute
            hasChosenTime = true
        }
    }

    val anyChildPickerOpen = showDatePicker || showManualTimeSheet || showDayTypePicker || showPresetTimePicker
    LaunchedEffect(anyChildPickerOpen) {
        onChildPickerVisibleChange(anyChildPickerOpen)
    }

    val matchedPreset = remember(availablePresets, startHour, startMinute, endHour, endMinute) {
        availablePresets.firstOrNull {
            it.startHour24 == startHour &&
                it.startMinute == startMinute &&
                it.endHour24 == endHour &&
                it.endMinute == endMinute
        }
    }
    val displayedMatchedPreset = if (hasChosenTime) matchedPreset else null
    val hasCustomTime = hasChosenTime && displayedMatchedPreset == null
    val compactTimeRange = remember(startHour, startMinute, endHour, endMinute) {
        "${ShiftlyFormatters.formatCompact12h(startHour, startMinute)} – ${ShiftlyFormatters.formatCompact12h(endHour, endMinute)}"
    }

    val computedShiftPreview = remember(
        selectedDate,
        startHour,
        startMinute,
        endHour,
        endMinute,
        hourlyRate,
        selectedDayType,
        breakMinutes,
        zone
    ) {
        val startDateTime = selectedDate.atTime(LocalTime.of(startHour, startMinute))
        var endDateTime = selectedDate.atTime(LocalTime.of(endHour, endMinute))
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }
        val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
        val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()
        val wageDetails = WageCalculator.calculateTotalEarned(
            startMillis = startMillis,
            endMillis = endMillis,
            hourlyRate = hourlyRate,
            dayTypeStr = selectedDayType.name,
            breakMinutes = breakMinutes
        )
        wageDetails.regularBaseMinutes to wageDetails
    }

    val isDateAlreadyLogged = remember(selectedDate, blockedEpochDays) {
        selectedDate.toEpochDay() in blockedEpochDays
    }
    val canSaveShift = hasChosenTime && !isDateAlreadyLogged
    val estTotalPay = computedShiftPreview.second.totalEarned
    val saveLabel = if (canSaveShift && estTotalPay > 0.004) {
        "$confirmButtonText × ${formatHomeCurrency(currencySymbol, estTotalPay)}"
    } else {
        confirmButtonText
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Shift hours section (saved presets + Custom hours + Edit presets)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickAddSectionLabel(
                text = "Shift hours",
                trailingAction = if (availablePresets.isEmpty()) "+ Save preset" else "Edit presets",
                onTrailingClick = { showPresetTimePicker = true }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                availablePresets.forEach { preset ->
                    val isSelected = displayedMatchedPreset?.id == preset.id
                    QuickAddSelectChip(
                        label = preset.label,
                        leadingIcon = PhosphorIcons.AccessTime,
                        selected = isSelected,
                        onClick = {
                            startHour = preset.startHour24
                            startMinute = preset.startMinute
                            endHour = preset.endHour24
                            endMinute = preset.endMinute
                            hasChosenTime = true
                        }
                    )
                }

                QuickAddSelectChip(
                    label = if (hasCustomTime) compactTimeRange else "Custom hours",
                    leadingIcon = PhosphorIcons.AccessTime,
                    selected = hasCustomTime,
                    onClick = { showManualTimeSheet = true }
                )
            }
        }

        // 2. Clearly labeled Shift date quick chips
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickAddSectionLabel(text = "Shift date")
            val isCustomDate = selectedDate != today && selectedDate != yesterday
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickAddSelectChip(
                    label = "Today",
                    selected = selectedDate == today,
                    onClick = {
                        userOverrodeDayType = false
                        selectedDate = today
                    }
                )
                QuickAddSelectChip(
                    label = "Yesterday",
                    selected = selectedDate == yesterday,
                    onClick = {
                        userOverrodeDayType = false
                        selectedDate = yesterday
                    }
                )
                QuickAddSelectChip(
                    label = if (isCustomDate) selectedDate.format(shortDateFormatter) else "Choose date",
                    leadingIcon = PhosphorIcons.CalendarToday,
                    selected = isCustomDate,
                    onClick = { showDatePicker = true }
                )
            }
            if (detectedHoliday != null) {
                val holidayRateLabel = if (detectedHoliday.dayType == DayType.REGULAR_HOLIDAY) "200%" else "130%"
                Text(
                    text = "PH Holiday × ${detectedHoliday.name} ($holidayRateLabel)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.azureAccent,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // 3. Clearly labeled Details card (Day type, collapsible Meal break, Note & workday cost)
        val reduceMotionShift = rememberReduceMotionEnabled()
        val hasOptionalData = shiftNote.isNotBlank() || workdayCostText.isNotBlank()
        var showMealBreak by remember { mutableStateOf(false) }
        var showCustomBreakRow by remember { mutableStateOf(false) }
        val baseBreakOptions = remember(defaultBreakMinutes) {
            val base = mutableListOf(0 to "None", 30 to "30 min", 45 to "45 min", 60 to "1 hr")
            val safeDefault = defaultBreakMinutes.coerceIn(0, 180)
            if (safeDefault > 0 && base.none { it.first == safeDefault }) {
                base.add(safeDefault to "${safeDefault}m")
            }
            base
        }
        val isCustomBreakSelected = baseBreakOptions.none { it.first == breakMinutes }
        val breakDisplayLabel = when (breakMinutes) {
            0 -> "None"
            30 -> "30 min"
            45 -> "45 min"
            60 -> "1 hr"
            else -> "${breakMinutes}m"
        }
        val mealBreakChevronRotation by animateFloatAsState(
            targetValue = if (showMealBreak) 180f else 0f,
            animationSpec = if (reduceMotionShift) tween(0) else ShiftlyMotion.snappyControlSpring(),
            label = "shiftMealBreakChevron"
        )
        val extraFieldsChevronRotation by animateFloatAsState(
            targetValue = if (showExtraFields) 180f else 0f,
            animationSpec = if (reduceMotionShift) tween(0) else ShiftlyMotion.snappyControlSpring(),
            label = "shiftExtraFieldsChevron"
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickAddSectionLabel(text = "Details")
            QuickAddGroupedCard {
                QuickAddDetailRow(
                    icon = PhosphorIcons.CalendarMonth,
                    label = "Day type",
                    value = selectedDayType.shortLabel,
                    valueColor = if (selectedDayType != DayType.ORDINARY) colors.azureAccent else colors.textPrimary,
                    onClick = { showDayTypePicker = true }
                )
                QuickAddDetailDivider()
                QuickAddDetailRow(
                    icon = PhosphorIcons.Restaurant,
                    label = "Meal break",
                    value = breakDisplayLabel,
                    valueColor = if (showMealBreak || breakMinutes > 0) colors.textPrimary else colors.textMuted,
                    trailingIcon = PhosphorIcons.ArrowDown,
                    trailingIconRotation = mealBreakChevronRotation,
                    onClick = { showMealBreak = !showMealBreak }
                )
                AnimatedVisibility(
                    visible = showMealBreak,
                    enter = ShiftlyMotion.expandEnter(reduceMotionShift),
                    exit = ShiftlyMotion.shrinkExit(reduceMotionShift)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            baseBreakOptions.forEach { (mins, label) ->
                                QuickAddSelectChip(
                                    label = label,
                                    selected = breakMinutes == mins && !showCustomBreakRow,
                                    onClick = {
                                        breakMinutes = mins
                                        showCustomBreakRow = false
                                    }
                                )
                            }
                            QuickAddSelectChip(
                                label = if (isCustomBreakSelected) "${breakMinutes}m" else "Custom",
                                selected = showCustomBreakRow || isCustomBreakSelected,
                                onClick = { showCustomBreakRow = !showCustomBreakRow }
                            )
                        }
                        AnimatedVisibility(
                            visible = showCustomBreakRow,
                            enter = ShiftlyMotion.expandEnter(reduceMotionShift),
                            exit = ShiftlyMotion.shrinkExit(reduceMotionShift)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(QuickAddCardShape)
                                    .background(colors.card, QuickAddCardShape)
                                    .shiftlyCardDepthOutline(QuickAddCardShape, ShiftlyOutlineVariant.INPUT)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Custom unpaid break",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.textSecondary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(colors.cardElevated, CircleShape)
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
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(colors.cardElevated, CircleShape)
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
                QuickAddDetailDivider()
                QuickAddDetailRow(
                    icon = PhosphorIcons.Edit,
                    label = "Note & workday cost",
                    value = when {
                        showExtraFields -> "Hide"
                        hasOptionalData -> "Added"
                        else -> "Optional"
                    },
                    valueColor = if (hasOptionalData) colors.azureAccent else colors.textMuted,
                    trailingIcon = PhosphorIcons.ArrowDown,
                    trailingIconRotation = extraFieldsChevronRotation,
                    onClick = { showExtraFields = !showExtraFields }
                )
            }

            AnimatedVisibility(
                visible = showExtraFields,
                enter = ShiftlyMotion.expandEnter(reduceMotionShift),
                exit = ShiftlyMotion.shrinkExit(reduceMotionShift)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ShiftlyFormTextField(
                        label = "Shift note",
                        value = shiftNote,
                        onValueChange = { shiftNote = it },
                        placeholder = "Optional",
                        capitalization = KeyboardCapitalization.Sentences,
                        modifier = Modifier.weight(1f)
                    )
                    ShiftlyFormTextField(
                        label = "Workday cost",
                        value = workdayCostText,
                        onValueChange = { workdayCostText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                        placeholder = "0",
                        leadingPrefix = currencySymbol,
                        keyboardType = KeyboardType.Decimal,
                        isTabular = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Clearly labeled Estimated pay preview card (tap to view breakdown)
        val payChevronRotationState = animateFloatAsState(
            targetValue = if (showPayDetails) 180f else 0f,
            animationSpec = if (reduceMotionShift) tween(0) else ShiftlyMotion.snappyControlSpring(),
            label = "shiftPayChevronRotation"
        )
        AnimatedVisibility(
            visible = hasChosenTime,
            enter = ShiftlyMotion.expandEnter(reduceMotionShift),
            exit = ShiftlyMotion.shrinkExit(reduceMotionShift)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(QuickAddCardShape)
                        .background(colors.inputSurface, QuickAddCardShape)
                        .shiftlyCardDepthOutline(QuickAddCardShape, ShiftlyOutlineVariant.INPUT)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            showPayDetails = !showPayDetails
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Estimated pay",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )
                        val meta = buildList {
                            add("$compactTimeRange (${formatQuickShiftDuration(computedShiftPreview.first)})")
                            if (computedShiftPreview.second.nightDiffPay > 0.004) add("Night diff")
                            if (computedShiftPreview.second.overtimePay > 0.004) add("OT")
                        }.joinToString(" × ")
                        Text(
                            text = if (hourlyRate <= 0.0) "Set hourly rate in Settings" else meta,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textMuted
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = formatHomeCurrency(currencySymbol, estTotalPay),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ).tabular(),
                            color = if (estTotalPay > 0.004) colors.mintTextOnSurface else colors.textMuted
                        )
                        Icon(
                            imageVector = PhosphorIcons.ArrowDown,
                            contentDescription = if (showPayDetails) "Hide breakdown" else "Show breakdown",
                            tint = colors.textMuted,
                            modifier = Modifier
                                .size(15.dp)
                                .graphicsLayer { rotationZ = payChevronRotationState.value }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showPayDetails,
                    enter = ShiftlyMotion.expandEnter(reduceMotionShift),
                    exit = ShiftlyMotion.shrinkExit(reduceMotionShift)
                ) {
                    EstimatedPayBreakdownCard(
                        totalMinutes = computedShiftPreview.first,
                        currencySymbol = currencySymbol,
                        wageDetails = computedShiftPreview.second
                    )
                }
            }
        }

        if (isDateAlreadyLogged && onSwitchToEdit != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(colors.coralContainer, CircleShape)
                    .border(
                        width = 1.dp,
                        color = colors.coralInk.copy(alpha = 0.28f),
                        shape = CircleShape
                    )
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onSwitchToEdit(selectedDate)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Shift already logged × Edit",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = colors.coralInk,
                    maxLines = 1
                )
            }
        } else {
            ShiftlyBlueSaveButton(
                text = if (isDateAlreadyLogged) "Shift already logged" else saveLabel,
                enabled = canSaveShift,
                onClick = {
                    if (canSaveShift) {
                        onSave(
                            selectedDate,
                            startHour,
                            startMinute,
                            endHour,
                            endMinute,
                            shiftNote.trim(),
                            selectedDayType,
                            (workdayCostText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                            breakMinutes
                        )
                    }
                }
            )
        }
    }

    if (showDatePicker) {
        ShiftlyDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                userOverrodeDayType = false
                selectedDate = picked
                showDatePicker = false
            }
        )
    }

    if (showManualTimeSheet) {
        ManualTimeEntryBottomSheet(
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            title = "Custom shift time",
            onDismiss = { showManualTimeSheet = false },
            onConfirm = { sH, sM, eH, eM ->
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                hasChosenTime = true
                showManualTimeSheet = false
            }
        )
    }

    if (showDayTypePicker) {
        DayTypePickerBottomSheet(
            selectedDayType = selectedDayType,
            onSelect = {
                userOverrodeDayType = true
                selectedDayType = it
            },
            onDismiss = { showDayTypePicker = false }
        )
    }

    if (showPresetTimePicker) {
        ScheduledTimePickerBottomSheet(
            presets = availablePresets,
            selectedPreset = displayedMatchedPreset,
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            onSelect = { preset ->
                startHour = preset.startHour24
                startMinute = preset.startMinute
                endHour = preset.endHour24
                endMinute = preset.endMinute
                hasChosenTime = true
            },
            onAddPreset = { sH, sM, eH, eM ->
                onSavePreset(sH, sM, eH, eM)
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                hasChosenTime = true
            },
            onDeletePreset = onDeletePreset,
            onDismiss = { showPresetTimePicker = false }
        )
    }
}

data class QuickAddWalletOption(
    val key: String,
    val displayName: String,
    val balance: Double,
    val isCard: Boolean = false,
    val last4: String = "",
    val cardAccentColor: Color? = null,
    val cardStyle: BankCardStyleSpec? = null
)

@Composable
internal fun rememberQuickAddWalletOptions(repository: ShiftlyRepository): List<QuickAddWalletOption> {
    val allLoans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val allWallets by repository.allWallets.collectAsStateWithLifecycle(initialValue = emptyList())
    val allBankCards by repository.allBankCards.collectAsStateWithLifecycle(initialValue = emptyList())
    val allExpenses by repository.allExpenses.collectAsStateWithLifecycle(initialValue = emptyList())
    val allTransfers by repository.allWalletTransfers.collectAsStateWithLifecycle(initialValue = emptyList())

    return remember(allWallets, allBankCards, allExpenses, allLoans, allTransfers) {
        val allPayments = allLoans.flatMap { it.payments }
        val summary = WalletBalanceCalculator.compute(
            wallets = allWallets,
            bankCards = allBankCards,
            expenses = allExpenses,
            loanPayments = allPayments,
            transfers = allTransfers
        )
        summary.accounts.map { acc ->
            val card = acc.bankCard
            if (card != null) {
                val style = BankCardStyleSpec.fromCard(card)
                QuickAddWalletOption(
                    key = acc.key,
                    displayName = acc.displayName,
                    balance = acc.currentBalance,
                    isCard = true,
                    last4 = card.last4.trim().takeLast(4),
                    cardAccentColor = style.accentColor(),
                    cardStyle = style
                )
            } else {
                QuickAddWalletOption(
                    key = acc.key,
                    displayName = acc.displayName,
                    balance = acc.currentBalance,
                    isCard = false
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickAddWalletPickerSheet(
    wallets: List<QuickAddWalletOption>,
    selectedWalletKey: String,
    currencySymbol: String,
    enteredAmount: Double,
    title: String = "Select wallet",
    onSelect: (QuickAddWalletOption) -> Unit,
    onAddWallet: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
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
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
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

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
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
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(6.dp)
                    ) {
                        wallets.forEach { option ->
                            val isSelected = option.key.equals(selectedWalletKey, ignoreCase = true)
                            val isZeroOrNegative = option.balance <= 0.0
                            val isShortForAmount = enteredAmount > 0.0 && option.balance < enteredAmount - 0.004
                            val lowBalanceNote = if (isShortForAmount && !isZeroOrNegative) "Low balance" else null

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
                                        contentDescription = option.displayName
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = option.displayName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 15.sp
                                            ),
                                            color = if (isSelected) colors.onAccent else colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (option.isCard && option.last4.isNotEmpty()) {
                                            Text(
                                                text = "×××× ${option.last4}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ).tabular(),
                                                color = if (isSelected) colors.onAccent.copy(alpha = 0.8f) else colors.textMuted,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (lowBalanceNote != null) {
                                        Text(
                                            text = lowBalanceNote,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = if (isSelected) colors.onAccent.copy(alpha = 0.9f) else colors.iosOrange,
                                            maxLines = 1
                                        )
                                    }
                                }

                                Text(
                                    text = formatHomeCurrency(currencySymbol, option.balance),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ).tabular(),
                                    color = when {
                                        isSelected -> colors.onAccent
                                        isShortForAmount -> colors.iosOrange
                                        isZeroOrNegative -> colors.textMuted
                                        else -> colors.textPrimary
                                    },
                                    maxLines = 1
                                )
                            }
                        }

                        // Compact "+ Add wallet" row inside unified box
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                .clip(ShiftlyShapes.Control)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    onAddWallet()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Add,
                                contentDescription = null,
                                tint = if (colors.isDark) PureWhite else colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add wallet",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.azureAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

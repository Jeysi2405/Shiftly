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
import com.example.shiftly.data.local.SavedShiftTime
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
    lastSavedShiftTime: SavedShiftTime? = null,
    defaultBreakMinutes: Int = 0,
    blockedEpochDays: Set<Long> = emptySet(),
    onSwitchToEdit: ((LocalDate) -> Unit)? = null,
    onSavePreset: (name: String, startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _, _ -> },
    onUpdatePreset: (presetId: String, name: String, startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _, _, _ -> },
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
        ShiftlySheetHeader(title = "Log shift")

        QuickShiftFormContent(
            defaultDate = defaultDate,
            hourlyRate = hourlyRate,
            currencySymbol = currencySymbol,
            savedPresets = savedPresets,
            lastSavedShiftTime = lastSavedShiftTime,
            defaultBreakMinutes = defaultBreakMinutes,
            canManagePresets = true,
            blockedEpochDays = blockedEpochDays,
            onSwitchToEdit = onSwitchToEdit,
            onChildPickerVisibleChange = { hasChildPickerOpen = it },
            onSavePreset = onSavePreset,
            onUpdatePreset = onUpdatePreset,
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
    lastSavedShiftTime: SavedShiftTime? = null,
    defaultBreakMinutes: Int = 0,
    initialStartHour24: Int? = null,
    initialStartMinute: Int? = null,
    initialEndHour24: Int? = null,
    initialEndMinute: Int? = null,
    initialNote: String = "",
    initialDayType: DayType = DayType.ORDINARY,
    initialWorkdayCost: Double = 0.0,
    isEditing: Boolean = false,
    canManagePresets: Boolean = false,
    confirmButtonText: String = "Save shift",
    blockedEpochDays: Set<Long> = emptySet(),
    onSwitchToEdit: ((LocalDate) -> Unit)? = null,
    onChildPickerVisibleChange: (Boolean) -> Unit = {},
    onSavePreset: (name: String, startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _, _ -> },
    onUpdatePreset: (presetId: String, name: String, startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _, _, _ -> },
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
        ShiftTimePreset.normalizePresetNames(
            savedPresets.map { it.copy(label = ShiftlyFormatters.sanitizePresetLabel(it.label)) }
        )
    }
    val initialPreset = remember(availablePresets) { availablePresets.firstOrNull() }
    val hasExplicitInitialTime = isEditing || (initialStartHour24 != null && initialEndHour24 != null)

    var selectedDate by remember(defaultDate) { mutableStateOf(defaultDate) }
    var userModifiedTime by remember(hasExplicitInitialTime) { mutableStateOf(false) }
    var startHour by remember(initialStartHour24, isEditing) {
        mutableIntStateOf((initialStartHour24 ?: lastSavedShiftTime?.startHour24 ?: initialPreset?.startHour24 ?: 9).coerceIn(0, 23))
    }
    var startMinute by remember(initialStartMinute, isEditing) {
        mutableIntStateOf((initialStartMinute ?: lastSavedShiftTime?.startMinute ?: initialPreset?.startMinute ?: 0).coerceIn(0, 59))
    }
    var endHour by remember(initialEndHour24, isEditing) {
        mutableIntStateOf((initialEndHour24 ?: lastSavedShiftTime?.endHour24 ?: initialPreset?.endHour24 ?: 17).coerceIn(0, 23))
    }
    var endMinute by remember(initialEndMinute, isEditing) {
        mutableIntStateOf((initialEndMinute ?: lastSavedShiftTime?.endMinute ?: initialPreset?.endMinute ?: 0).coerceIn(0, 59))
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
        mutableStateOf(true)
    }
    var selectedPresetId by remember(initialPreset, hasExplicitInitialTime) {
        mutableStateOf(if (!hasExplicitInitialTime) initialPreset?.id else null)
    }
    var showPayDetails by remember { mutableStateOf(false) }
    var showExtraFields by remember(initialNote, initialWorkdayCost) {
        mutableStateOf(initialNote.isNotBlank() || initialWorkdayCost > 0.004)
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showManualTimeSheet by remember { mutableStateOf(false) }
    var showDayTypePicker by remember { mutableStateOf(false) }
    var showPresetTimePicker by remember { mutableStateOf(false) }

    // Sync auto-saved shift time if it finishes loading after sheet opens before the user picks a time
    LaunchedEffect(lastSavedShiftTime, hasExplicitInitialTime) {
        if (!hasExplicitInitialTime && !userModifiedTime && lastSavedShiftTime != null) {
            startHour = lastSavedShiftTime.startHour24.coerceIn(0, 23)
            startMinute = lastSavedShiftTime.startMinute.coerceIn(0, 59)
            endHour = lastSavedShiftTime.endHour24.coerceIn(0, 23)
            endMinute = lastSavedShiftTime.endMinute.coerceIn(0, 59)
            hasChosenTime = true
        }
    }

    // If presets load asynchronously after sheet opens, auto-select the first preset for 1-tap logging
    LaunchedEffect(availablePresets) {
        if (!hasChosenTime && !userModifiedTime && lastSavedShiftTime == null && availablePresets.isNotEmpty()) {
            val first = availablePresets.first()
            startHour = first.startHour24
            startMinute = first.startMinute
            endHour = first.endHour24
            endMinute = first.endMinute
            selectedPresetId = first.id
            hasChosenTime = true
        }
    }

    val anyChildPickerOpen = showDatePicker || showManualTimeSheet || showDayTypePicker || showPresetTimePicker
    LaunchedEffect(anyChildPickerOpen) {
        onChildPickerVisibleChange(anyChildPickerOpen)
    }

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
        "$confirmButtonText · ${formatHomeCurrency(currencySymbol, estTotalPay)}"
    } else {
        confirmButtonText
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (detectedHoliday != null) {
            val holidayRateLabel = if (detectedHoliday.dayType == DayType.REGULAR_HOLIDAY) "200%" else "130%"
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.azureContainer, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "PH Holiday · ${detectedHoliday.name} ($holidayRateLabel)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.azureAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 1. Saved shift time choices + custom shift time picker
        if (availablePresets.isEmpty()) {
            QuickAddSelectChip(
                label = compactTimeRange,
                leadingIcon = PhosphorIcons.AccessTime,
                selected = true,
                onClick = { showManualTimeSheet = true },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availablePresets.chunked(2).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowPresets.forEach { preset ->
                            val isSelected = displayedMatchedPreset?.id == preset.id
                            QuickAddSelectChip(
                                label = preset.displayTitle,
                                subtitle = preset.displaySubtitle,
                                stackSubtitle = preset.hasCustomName,
                                leadingIcon = if (preset.hasCustomName) null else PhosphorIcons.AccessTime,
                                selected = isSelected,
                                onClick = {
                                    startHour = preset.startHour24
                                    startMinute = preset.startMinute
                                    endHour = preset.endHour24
                                    endMinute = preset.endMinute
                                    userModifiedTime = true
                                    selectedPresetId = preset.id
                                    hasChosenTime = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowPresets.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickAddSelectChip(
                        label = if (hasCustomTime) compactTimeRange else "Custom time",
                        leadingIcon = PhosphorIcons.AccessTime,
                        selected = hasCustomTime,
                        onClick = { showManualTimeSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                    if (canManagePresets) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(QuickAddChipShape)
                                .background(colors.inputSurface, QuickAddChipShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    showPresetTimePicker = true
                                }
                                .semantics { contentDescription = "Manage saved shift times" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Edit,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Shift date quick buttons filling the full bottom sheet width
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isCustomDate = selectedDate != today && selectedDate != yesterday
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickAddSelectChip(
                    label = "Today",
                    selected = selectedDate == today,
                    onClick = {
                        userOverrodeDayType = false
                        selectedDate = today
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickAddSelectChip(
                    label = "Yesterday",
                    selected = selectedDate == yesterday,
                    onClick = {
                        userOverrodeDayType = false
                        selectedDate = yesterday
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickAddSelectChip(
                    label = if (isCustomDate) selectedDate.format(shortDateFormatter) else "Date",
                    leadingIcon = PhosphorIcons.CalendarToday,
                    selected = isCustomDate,
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Clearly labeled Details card (Day type, collapsible Meal break, collapsible Note & workday cost)
        val reduceMotionShift = rememberReduceMotionEnabled()
        val hasOptionalData = shiftNote.isNotBlank() || workdayCostText.isNotBlank()
        var showMealBreak by remember { mutableStateOf(false) }
        val breakOptions = remember {
            listOf(0 to "None", 30 to "30 min", 60 to "1 hr")
        }
        val breakDisplayLabel = when (breakMinutes) {
            0 -> "None"
            30 -> "30 min"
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        breakOptions.forEach { (mins, label) ->
                            QuickAddSelectChip(
                                label = label,
                                selected = breakMinutes == mins,
                                unselectedContainerColor = colors.card,
                                onClick = { breakMinutes = mins },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                QuickAddDetailDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ShiftlyFormTextField(
                        label = "Note",
                        value = shiftNote,
                        onValueChange = { shiftNote = it },
                        placeholder = "Add note",
                        capitalization = KeyboardCapitalization.Sentences,
                        containerColor = colors.card,
                        modifier = Modifier.weight(1f)
                    )
                    ShiftlyFormTextField(
                        label = "Workday cost",
                        value = workdayCostText,
                        onValueChange = { workdayCostText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                        placeholder = "0",
                        leadingPrefix = currencySymbol,
                        keyboardType = KeyboardType.Decimal,
                        isTabular = true,
                        containerColor = colors.card,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Unified expandable Estimated pay card (single card with inline breakdown)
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
            val wageDetails = computedShiftPreview.second
            QuickAddGroupedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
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
                            if (wageDetails.nightDiffPay > 0.004) add("Night diff")
                            if (wageDetails.overtimePay > 0.004) add("OT")
                        }.joinToString(" · ")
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
                    Column(modifier = Modifier.fillMaxWidth()) {
                        QuickAddDetailDivider()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UnifiedPayBreakdownRow(
                                label = "Regular",
                                amountText = formatHomeCurrency(currencySymbol, wageDetails.regularPay),
                                valueColor = colors.textPrimary
                            )
                            UnifiedPayBreakdownRow(
                                label = "Night diff",
                                amountText = formatHomeCurrency(currencySymbol, wageDetails.nightDiffPay),
                                valueColor = colors.nightDiffPurple
                            )
                            UnifiedPayBreakdownRow(
                                label = "Overtime",
                                amountText = formatHomeCurrency(currencySymbol, wageDetails.overtimePay),
                                valueColor = colors.azureAccent
                            )
                        }
                    }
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
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onSwitchToEdit(selectedDate)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Shift already logged · Edit",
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
                userModifiedTime = true
                selectedPresetId = null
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
                userModifiedTime = true
                selectedPresetId = preset.id
                hasChosenTime = true
            },
            onAddPreset = { name, sH, sM, eH, eM ->
                onSavePreset(name, sH, sM, eH, eM)
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                userModifiedTime = true
                selectedPresetId = null
                hasChosenTime = true
            },
            onUpdatePreset = { presetId, name, sH, sM, eH, eM ->
                onUpdatePreset(presetId, name, sH, sM, eH, eM)
                if (selectedPresetId == presetId) {
                    startHour = sH
                    startMinute = sM
                    endHour = eH
                    endMinute = eM
                }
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
                ShiftlySheetHeader(title = title)

                Surface(
                    shape = ShiftlyShapes.Card,
                    color = colors.inputSurface,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShiftlyShapes.Card)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        wallets.forEachIndexed { index, option ->
                            val isSelected = option.key.equals(selectedWalletKey, ignoreCase = true)
                            val isZeroOrNegative = option.balance <= 0.0
                            val isShortForAmount = enteredAmount > 0.0 && option.balance < enteredAmount - 0.004
                            val lowBalanceNote = if (isShortForAmount && !isZeroOrNegative) "Low balance" else null

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                    .clip(ShiftlyShapes.Control)
                                    .background(
                                        color = if (isSelected) colors.azureContainer else Color.Transparent,
                                        shape = ShiftlyShapes.Control
                                    )
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 1.25.dp,
                                                color = colors.azureAccent.copy(alpha = 0.55f),
                                                shape = ShiftlyShapes.Control
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .shiftlyPressClickable(role = Role.RadioButton) {
                                        haptics.lightTick()
                                        onSelect(option)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .semantics(mergeDescendants = true) {
                                        selected = isSelected
                                        contentDescription = option.displayName
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val optionBrand = remember(option.displayName) {
                                        com.example.shiftly.ui.screens.BankBrandCatalog.match(option.displayName)
                                    }
                                    if (optionBrand != null) {
                                        com.example.shiftly.ui.screens.BankBrandLogo(
                                            bankName = option.displayName,
                                            size = 34.dp,
                                            cornerRadius = 10.dp
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    color = if (isSelected) colors.azureAccent.copy(alpha = 0.16f) else colors.card,
                                                    shape = RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (option.isCard) PhosphorIcons.CreditCard else PhosphorIcons.AccountBalanceWallet,
                                                contentDescription = null,
                                                tint = if (isSelected) colors.azureAccent else colors.textSecondary,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = option.displayName,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                    fontSize = 14.5.sp
                                                ),
                                                color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (option.isCard && option.last4.isNotEmpty()) {
                                                Text(
                                                    text = "•••• ${option.last4}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = GoogleSansFontFamily,
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 11.5.sp
                                                    ).tabular(),
                                                    color = colors.textMuted,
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
                                                    fontSize = 11.5.sp
                                                ),
                                                color = colors.iosOrange,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = formatHomeCurrency(currencySymbol, option.balance),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        ).tabular(),
                                        color = when {
                                            isShortForAmount -> colors.iosOrange
                                            isZeroOrNegative -> colors.textMuted
                                            isSelected -> colors.azureAccent
                                            else -> colors.textPrimary
                                        },
                                        maxLines = 1
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(colors.azurePrimary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = PhosphorIcons.Check,
                                                contentDescription = "Selected",
                                                tint = colors.onAccent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (wallets.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .height(1.dp)
                                    .background(colors.divider)
                            )
                        }

                        // Clean "+ Add wallet" row inside unified card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(ShiftlyShapes.Control)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    onAddWallet()
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Add,
                                contentDescription = null,
                                tint = colors.azureAccent,
                                modifier = Modifier.size(17.dp)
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

@Composable
private fun UnifiedPayBreakdownRow(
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
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ).tabular(),
            color = valueColor
        )
    }
}

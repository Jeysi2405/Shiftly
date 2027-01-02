package com.example.shiftly.ui.screens.duties

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingAddBar
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingBarBottomClearance
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyMonthYearPickerSheet
import com.example.shiftly.ui.components.ShiftlySheetDragHandle
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.QuickLogShiftBottomSheet
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WalletBalanceCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

@Composable
fun DutiesScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: DutiesViewModel = viewModel(factory = DutiesViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val walletOptions = rememberQuickAddWalletOptions(repository)
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]

    var showLogShiftSheet by remember { mutableStateOf(false) }
    var showBulkLogSheet by remember { mutableStateOf(false) }
    var showEditHourlyRateSheet by remember { mutableStateOf(false) }
    var previewingDateEpochDay by remember { mutableStateOf<Long?>(null) }
    var previewingScheduledShift by remember { mutableStateOf<com.example.shiftly.data.local.ScheduledRepeatShift?>(null) }
    var editingScheduledShift by remember { mutableStateOf<com.example.shiftly.data.local.ScheduledRepeatShift?>(null) }
    var editingShift by remember { mutableStateOf<ShiftEntity?>(null) }
    var pendingDeleteShift by remember { mutableStateOf<ShiftEntity?>(null) }
    var pendingDeposit by remember { mutableStateOf<PendingPaydayDeposit?>(null) }
    var pendingUndoDeposits by remember { mutableStateOf<List<com.example.shiftly.data.local.WalletTransferEntity>?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    DutiesScreenContent(
        state = state,
        onBack = onBack,
        onOpenNewShift = {
            viewModel.setDutyDate(LocalDate.now())
            showLogShiftSheet = true
        },
        onOpenRepeatShifts = { showBulkLogSheet = true },
        onEditHourlyRate = { showEditHourlyRateSheet = true },
        onToggleNetDeductions = viewModel::toggleShowNetAfterDeductions,
        onDepositCutoff = { deposit ->
            pendingDeposit = deposit
        },
        onUndoDepositCutoff = { transfers ->
            pendingUndoDeposits = transfers
        },
        onSelectMonth = { viewModel.selectCalendarMonth(it) },
        onSelectYear = { viewModel.selectCalendarYear(it) },
        onSelectMonthYear = { year, month -> viewModel.selectCalendarMonthYear(year, month) },
        onSelectCalendarDate = { clickedDate ->
            val epochDay = clickedDate.toEpochDay()
            val dayShifts = state.shiftsByEpochDay[epochDay].orEmpty()
            val scheduledForDay = state.scheduledRepeatShifts.firstOrNull { it.dateEpochDay == epochDay }
            when {
                dayShifts.isNotEmpty() -> {
                    previewingDateEpochDay = epochDay
                }
                scheduledForDay != null -> {
                    previewingScheduledShift = scheduledForDay
                }
                else -> {
                    viewModel.setDutyDate(clickedDate)
                    showLogShiftSheet = true
                }
            }
        },
        onEditShift = { editingShift = it },
        onDeleteShift = { pendingDeleteShift = it }
    )

    pendingDeposit?.let { deposit ->
        PaydayDepositComparisonBottomSheet(
            pendingDeposit = deposit,
            currencySymbol = state.currencySymbol,
            wallets = walletOptions,
            autoSplitRule = state.paydayAutoSplitRule,
            onSaveAutoSplitRule = { updatedRule ->
                viewModel.updatePaydayAutoSplitRule(updatedRule)
                onShowMessage("Auto-split saved")
            },
            onConfirmDeposit = { walletKey, walletDisplayName, actualAmount ->
                viewModel.depositPaydayToWallet(walletKey, actualAmount, deposit.depositNote) { saved ->
                    if (saved) {
                        onShowMessage("Deposited ${formatHomeCurrency(state.currencySymbol, actualAmount)} to $walletDisplayName")
                    } else {
                        onShowMessage("Already deposited. Undo first to change.")
                    }
                }
                pendingDeposit = null
            },
            onConfirmSplitDeposit = { splits, totalAmount ->
                viewModel.depositPaydaySplitToWallets(splits, deposit.depositNote) { saved ->
                    if (saved) {
                        onShowMessage("Split ${formatHomeCurrency(state.currencySymbol, totalAmount)} across ${splits.size} wallets")
                    } else {
                        onShowMessage("Already deposited. Undo first to change.")
                    }
                }
                pendingDeposit = null
            },
            onAddWallet = {
                pendingDeposit = null
                onOpenWallets()
            },
            onDismiss = { pendingDeposit = null }
        )
    }

    pendingUndoDeposits?.let { transfers ->
        val totalAmt = transfers.sumOf { it.amount }
        val formattedAmt = formatHomeCurrency(state.currencySymbol, totalAmt)
        val undoMessage = if (transfers.size == 1) {
            val walletName = WalletBalanceCalculator.displayWalletLabel(transfers.first().toWallet)
            "Remove $formattedAmt from $walletName?"
        } else {
            "Remove $formattedAmt across ${transfers.size} wallets?"
        }
        com.example.shiftly.ui.components.ShiftlyConfirmDialog(
            title = "Undo deposit?",
            message = undoMessage,
            noLabel = "Cancel",
            yesLabel = "Undo",
            isDestructive = true,
            onDismiss = { pendingUndoDeposits = null },
            onConfirm = {
                viewModel.undoPaydayDeposits(transfers) {
                    onShowMessage(
                        if (transfers.size == 1) {
                            "Undid deposit from ${WalletBalanceCalculator.displayWalletLabel(transfers.first().toWallet)}"
                        } else {
                            "Undid split deposit"
                        }
                    )
                }
                pendingUndoDeposits = null
            }
        )
    }

    if (showEditHourlyRateSheet) {
        EditHourlyRateBottomSheet(
            currentHourlyRate = state.defaultHourlyRate,
            currencySymbol = state.currencySymbol,
            onSaveHourlyRate = { hourlyRate ->
                viewModel.updateHourlyRate(hourlyRate)
                onShowMessage("Hourly rate saved")
            },
            onShowMessage = onShowMessage,
            onDismiss = { showEditHourlyRateSheet = false }
        )
    }

    if (showBulkLogSheet) {
        BulkLogShiftsBottomSheet(
            hourlyRate = state.defaultHourlyRate,
            currencySymbol = state.currencySymbol,
            presets = state.shiftTimePresets,
            lastSavedShiftTime = state.lastSavedShiftTime,
            defaultBreakMinutes = state.defaultBreakMinutes,
            lastLoggedShift = state.lastLoggedShift,
            loggedEpochDays = state.loggedEpochDays,
            scheduledEpochDays = state.scheduledEpochDays,
            onSavePreset = { name, sH, sM, eH, eM ->
                viewModel.saveShiftTimePreset(sH, sM, eH, eM, name)
                onShowMessage("Template saved")
            },
            onUpdatePreset = { presetId, name, sH, sM, eH, eM ->
                viewModel.updateShiftTimePreset(presetId, sH, sM, eH, eM, name)
                onShowMessage("Template updated")
            },
            onDeletePreset = { presetId ->
                viewModel.deleteShiftTimePreset(presetId)
                onShowMessage("Template deleted")
            },
            onDismiss = { showBulkLogSheet = false },
            onConfirmBulkLog = { dates, sH, sM, eH, eM, templateName, note, workdayCost, breakMins, autoHolidays ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.scheduleOrLogRepeatShifts(
                    context = context,
                    dates = dates,
                    startHour = sH,
                    startMinute = sM,
                    endHour = eH,
                    endMinute = eM,
                    templateName = templateName,
                    overtimeNote = note,
                    workdayCost = workdayCost,
                    breakMinutes = breakMins,
                    autoDetectHolidays = autoHolidays,
                    onResult = { loggedCount, scheduledCount ->
                        showBulkLogSheet = false
                        val msg = when {
                            scheduledCount > 0 && loggedCount > 0 ->
                                "Logged $loggedCount, scheduled $scheduledCount"
                            scheduledCount > 0 ->
                                "Scheduled $scheduledCount ${if (scheduledCount == 1) "shift" else "shifts"}"
                            loggedCount > 0 ->
                                "Logged $loggedCount ${if (loggedCount == 1) "shift" else "shifts"}"
                            else -> ""
                        }
                        if (msg.isNotEmpty()) onShowMessage(msg)
                    }
                )
            }
        )
    }

    previewingScheduledShift?.let { scheduled ->
        val isEarly = scheduled.triggerAtMillis > System.currentTimeMillis()
        ConfirmScheduledShiftBottomSheet(
            scheduled = scheduled,
            hourlyRate = state.defaultHourlyRate,
            currencySymbol = state.currencySymbol,
            isEarlyPreview = isEarly,
            onConfirm = {
                viewModel.confirmScheduledShift(scheduled) { saved ->
                    if (saved) onShowMessage("Shift logged")
                }
                previewingScheduledShift = null
            },
            onEdit = {
                previewingScheduledShift = null
                editingScheduledShift = scheduled
            },
            onSkip = {
                viewModel.skipScheduledShift(scheduled.id)
                onShowMessage(if (isEarly) "Scheduled shift removed" else "Shift skipped")
                previewingScheduledShift = null
            },
            onDismiss = { previewingScheduledShift = null }
        )
    }

    editingScheduledShift?.let { scheduled ->
        val shiftDate = remember(scheduled.dateEpochDay) { LocalDate.ofEpochDay(scheduled.dateEpochDay) }
        val initialDayType = remember(shiftDate, scheduled.autoDetectHolidays) {
            if (scheduled.autoDetectHolidays) {
                com.example.shiftly.utils.PhilippineHolidayCalendar.findHoliday(shiftDate)?.dayType ?: DayType.ORDINARY
            } else {
                DayType.ORDINARY
            }
        }
        ManualShiftBottomSheet(
            selectedDate = shiftDate,
            hourlyRate = state.defaultHourlyRate,
            currencySymbol = state.currencySymbol,
            presets = state.shiftTimePresets,
            title = "Edit shift",
            confirmButtonText = "Save shift",
            initialStartHour24 = scheduled.startHour24,
            initialStartMinute = scheduled.startMinute,
            initialEndHour24 = scheduled.endHour24,
            initialEndMinute = scheduled.endMinute,
            initialNote = scheduled.overtimeNote,
            initialDayType = initialDayType,
            initialWorkdayCost = scheduled.workdayCost,
            initialBreakMinutes = scheduled.breakMinutes,
            isEditing = true,
            showPresets = true,
            canManagePresets = true,
            blockedEpochDays = state.loggedEpochDays,
            onSavePreset = { name, sH, sM, eH, eM ->
                viewModel.saveShiftTimePreset(sH, sM, eH, eM, name)
                onShowMessage("Template saved")
            },
            onUpdatePreset = { presetId, name, sH, sM, eH, eM ->
                viewModel.updateShiftTimePreset(presetId, sH, sM, eH, eM, name)
                onShowMessage("Template updated")
            },
            onDeletePreset = { presetId ->
                viewModel.deleteShiftTimePreset(presetId)
                onShowMessage("Template deleted")
            },
            onDismiss = { editingScheduledShift = null },
            onSave = { date, sH, sM, eH, eM, note, dayType, workdayCost, breakMins ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.logManualShift(
                    date = date,
                    startHour = sH,
                    startMinute = sM,
                    endHour = eH,
                    endMinute = eM,
                    overtimeNote = note,
                    dayType = dayType,
                    workdayCost = workdayCost,
                    breakMinutes = breakMins,
                    onResult = { saved ->
                        if (saved) {
                            viewModel.skipScheduledShift(scheduled.id)
                            editingScheduledShift = null
                            onShowMessage("Shift logged")
                        } else {
                            onShowMessage("Shift already logged for this date")
                        }
                    }
                )
            }
        )
    }

    if (showLogShiftSheet) {
        QuickLogShiftBottomSheet(
            defaultDate = state.selectedDutyDate,
            hourlyRate = state.defaultHourlyRate,
            currencySymbol = state.currencySymbol,
            savedPresets = state.shiftTimePresets,
            lastSavedShiftTime = state.lastSavedShiftTime,
            defaultBreakMinutes = state.defaultBreakMinutes,
            blockedEpochDays = state.loggedEpochDays,
            onSwitchToEdit = { targetDate ->
                val existing = state.shiftsByEpochDay[targetDate.toEpochDay()]?.firstOrNull()
                if (existing != null) {
                    showLogShiftSheet = false
                    editingShift = existing
                }
            },
            onSavePreset = { name, sH, sM, eH, eM ->
                viewModel.saveShiftTimePreset(sH, sM, eH, eM, name)
                onShowMessage("Template saved")
            },
            onUpdatePreset = { presetId, name, sH, sM, eH, eM ->
                viewModel.updateShiftTimePreset(presetId, sH, sM, eH, eM, name)
                onShowMessage("Template updated")
            },
            onDeletePreset = { presetId ->
                viewModel.deleteShiftTimePreset(presetId)
                onShowMessage("Template deleted")
            },
            onDismiss = { showLogShiftSheet = false },
            onSave = { date, sH, sM, eH, eM, note, dayType, workdayCost, breakMins ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.logManualShift(
                    date = date,
                    startHour = sH,
                    startMinute = sM,
                    endHour = eH,
                    endMinute = eM,
                    overtimeNote = note,
                    dayType = dayType,
                    workdayCost = workdayCost,
                    breakMinutes = breakMins,
                    onResult = { saved ->
                        if (saved) {
                            showLogShiftSheet = false
                            onShowMessage("Shift logged")
                        } else {
                            onShowMessage("A shift is already logged for this date")
                        }
                    }
                )
            }
        )
    }

    previewingDateEpochDay?.let { epochDay ->
        val shiftsForDay = state.shiftsByEpochDay[epochDay].orEmpty()
        if (shiftsForDay.isEmpty()) {
            previewingDateEpochDay = null
        } else {
            ShiftDayPreviewBottomSheet(
                shifts = shiftsForDay,
                currencySymbol = state.currencySymbol,
                onEdit = { target ->
                    previewingDateEpochDay = null
                    editingShift = target
                },
                onDelete = { target ->
                    previewingDateEpochDay = null
                    pendingDeleteShift = target
                },
                onDismiss = { previewingDateEpochDay = null }
            )
        }
    }

    editingShift?.let { targetShift ->
        val zone = remember { ZoneId.systemDefault() }
        val startLocalTime = remember(targetShift.id, targetShift.timeInMillis) {
            Instant.ofEpochMilli(targetShift.timeInMillis).atZone(zone).toLocalTime()
        }
        val endLocalTime = remember(targetShift.id, targetShift.timeOutMillis) {
            Instant.ofEpochMilli(targetShift.timeOutMillis).atZone(zone).toLocalTime()
        }
        val initialDayType = remember(targetShift.id, targetShift.dayType) {
            runCatching { DayType.valueOf(targetShift.dayType) }.getOrNull() ?: DayType.ORDINARY
        }

        ManualShiftBottomSheet(
            selectedDate = LocalDate.ofEpochDay(targetShift.dateEpochDay),
            hourlyRate = targetShift.lockedHourlyRate,
            currencySymbol = state.currencySymbol,
            presets = state.shiftTimePresets,
            title = "Edit shift",
            confirmButtonText = "Save changes",
            initialStartHour24 = startLocalTime.hour,
            initialStartMinute = startLocalTime.minute,
            initialEndHour24 = endLocalTime.hour,
            initialEndMinute = endLocalTime.minute,
            initialNote = targetShift.overtimeNote,
            initialDayType = initialDayType,
            initialWorkdayCost = targetShift.workdayCost,
            initialBreakMinutes = targetShift.breakMinutes,
            isEditing = true,
            showPresets = false,
            canManagePresets = true,
            blockedEpochDays = state.loggedEpochDays - targetShift.dateEpochDay,
            onSavePreset = { name, sH, sM, eH, eM ->
                viewModel.saveShiftTimePreset(sH, sM, eH, eM, name)
                onShowMessage("Template saved")
            },
            onUpdatePreset = { presetId, name, sH, sM, eH, eM ->
                viewModel.updateShiftTimePreset(presetId, sH, sM, eH, eM, name)
                onShowMessage("Template updated")
            },
            onDeletePreset = { presetId ->
                viewModel.deleteShiftTimePreset(presetId)
                onShowMessage("Template deleted")
            },
            onDismiss = { editingShift = null },
            onSave = { date, sH, sM, eH, eM, note, dayType, workdayCost, breakMins ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.editShift(
                    shift = targetShift,
                    date = date,
                    startHour = sH,
                    startMinute = sM,
                    endHour = eH,
                    endMinute = eM,
                    dayType = dayType,
                    overtimeNote = note,
                    workdayCost = workdayCost,
                    breakMinutes = breakMins,
                    onResult = { updated ->
                        if (updated) {
                            editingShift = null
                            onShowMessage("Shift updated")
                        } else {
                            onShowMessage("A shift is already logged for this date")
                        }
                    }
                )
            }
        )
    }

    pendingDeleteShift?.let { shiftToDelete ->
        val deleteFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
        val formattedDate = LocalDate.ofEpochDay(shiftToDelete.dateEpochDay).format(deleteFormatter)
        ShiftlyDeleteConfirmDialog(
            title = "Delete shift?",
            message = "Remove shift on $formattedDate?",
            confirmLabel = "Delete",
            confirmButtonColor = ShiftlyColors.current.coralBright,
            onDismiss = { pendingDeleteShift = null },
            onConfirm = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.deleteShift(shiftToDelete)
                pendingDeleteShift = null
                onShowMessage("Shift deleted")
            }
        )
    }
}

@Composable
fun DutiesScreenContent(
    state: DutiesUiState,
    onBack: () -> Unit = {},
    onOpenNewShift: () -> Unit = {},
    onOpenRepeatShifts: () -> Unit = {},
    onEditHourlyRate: () -> Unit = {},
    onToggleNetDeductions: (Boolean) -> Unit = {},
    onDepositCutoff: ((PendingPaydayDeposit) -> Unit)? = null,
    onUndoDepositCutoff: ((List<com.example.shiftly.data.local.WalletTransferEntity>) -> Unit)? = null,
    onSelectMonth: (Int) -> Unit = {},
    onSelectYear: (Int) -> Unit = {},
    onSelectMonthYear: ((year: Int, monthValue: Int) -> Unit)? = null,
    onSelectCalendarDate: (LocalDate) -> Unit = {},
    onEditShift: (ShiftEntity) -> Unit = {},
    onDeleteShift: (ShiftEntity) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    todayOverride: LocalDate? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    var isHistoryExpanded by rememberSaveable { mutableStateOf(false) }
    var showTopBarMonthPicker by remember { mutableStateOf(false) }
    val historyChevronRotation by animateFloatAsState(
        targetValue = if (isHistoryExpanded) 180f else 0f,
        animationSpec = ShiftlyMotion.snappyControlSpring(),
        label = "historyChevronRotation"
    )
    val topBarMonthLabel = remember(state.displayedMonth, locale) {
        state.displayedMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topBarTotalHeight = statusBarTop + ShiftlyFrostedSubTopBarHeight
    val backdropState = rememberShiftlyFrostedBackdropState()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shiftlyFrostedBackdropSource(backdropState)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentPadding = PaddingValues(
                    top = topBarTotalHeight + 10.dp,
                    bottom = navBarBottomPadding + ShiftlyFrostedFloatingBarBottomClearance
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Monthly Pay & Hours Hero Card
                item(key = "time_breakdown", contentType = "summary") {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        TimeBreakdownCard(
                            monthlyTotalEarnings = state.monthlyTotalEarnings,
                            timeBreakdown = state.monthlyTimeBreakdown,
                            currencySymbol = state.currencySymbol,
                            displayedMonth = state.displayedMonth,
                            defaultHourlyRate = state.defaultHourlyRate,
                            monthlyWorkdayCost = state.monthlyWorkdayCost,
                            governmentDeductionsTotal = state.governmentDeductionsTotal,
                            showNetAfterDeductions = state.showNetAfterDeductions,
                            balancesHidden = state.balancesHidden,
                            onToggleNetDeductions = onToggleNetDeductions,
                            onEditHourlyRate = onEditHourlyRate
                        )
                    }
                }

                // 2. Cutoffs Section
                item(key = "cutoff_summary", contentType = "cutoff_summary") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cutoffs",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = if (state.showNetAfterDeductions) "Net estimate" else "Gross pay",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                color = colors.textMuted
                            )
                        }
                        CutoffSalaryIncomeCard(
                            firstCutoff = state.firstCutoffIncome,
                            secondCutoff = state.secondCutoffIncome,
                            currencySymbol = state.currencySymbol,
                            displayedMonth = state.displayedMonth,
                            governmentDeductionsTotal = state.governmentDeductionsTotal,
                            showNetAfterDeductions = state.showNetAfterDeductions,
                            balancesHidden = state.balancesHidden,
                            onDepositCutoff = onDepositCutoff,
                            onUndoDepositCutoff = onUndoDepositCutoff
                        )
                    }
                }

                // 3. Monthly Shift Calendar
                item(key = "shift_calendar", contentType = "calendar") {
                    val monthStartEpoch = remember(state.displayedMonth) {
                        state.displayedMonth.atDay(1).toEpochDay()
                    }
                    val monthEndEpoch = remember(state.displayedMonth) {
                        state.displayedMonth.atEndOfMonth().toEpochDay()
                    }
                    val monthLoggedCount = remember(state.loggedEpochDays, monthStartEpoch, monthEndEpoch) {
                        state.loggedEpochDays.count { it in monthStartEpoch..monthEndEpoch }
                    }
                    val monthScheduledCount = remember(state.scheduledEpochDays, state.loggedEpochDays, monthStartEpoch, monthEndEpoch) {
                        state.scheduledEpochDays.count { it in monthStartEpoch..monthEndEpoch && it !in state.loggedEpochDays }
                    }
                    val scheduleSummaryText = remember(monthLoggedCount, monthScheduledCount) {
                        when {
                            monthLoggedCount > 0 && monthScheduledCount > 0 ->
                                "$monthLoggedCount logged · $monthScheduledCount scheduled"
                            monthLoggedCount > 0 ->
                                "$monthLoggedCount ${if (monthLoggedCount == 1) "day" else "days"} logged"
                            monthScheduledCount > 0 ->
                                "$monthScheduledCount scheduled"
                            else -> "Tap a date to log"
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Schedule",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = scheduleSummaryText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ).tabular(),
                                color = colors.textMuted
                            )
                        }
                        ShiftCalendarCard(
                            displayedMonth = state.displayedMonth,
                            loggedEpochDays = state.loggedEpochDays,
                            scheduledEpochDays = state.scheduledEpochDays,
                            availableYears = state.availableYears,
                            onSelectMonth = onSelectMonth,
                            onSelectYear = onSelectYear,
                            onSelectMonthYear = onSelectMonthYear,
                            onSelectDate = onSelectCalendarDate,
                            todayOverride = todayOverride
                        )
                    }
                }

                // 4. Clean Editorial Collapsible Monthly Shift History
                item(key = "shift_history_section", contentType = "shift_history") {
                    val historyMonthYear = remember(state.displayedMonth, locale) {
                        state.displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
                    }
                    val totalHistoryHours = remember(state.monthlyTimeBreakdown) {
                        state.monthlyTimeBreakdown.regularHours + state.monthlyTimeBreakdown.overtimeHours
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    isHistoryExpanded = !isHistoryExpanded
                                }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$historyMonthYear shifts",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.textSecondary,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.inputSurface, CircleShape)
                                        .border(0.5.dp, colors.divider, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${state.displayedShifts.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ).tabular(),
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (totalHistoryHours > 0.0) {
                                    Text(
                                        text = ShiftlyFormatters.formatHours(totalHistoryHours, compact = true),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ).tabular(),
                                        color = colors.textMuted
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(colors.card, CircleShape)
                                        .border(0.5.dp, colors.divider, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.ArrowDown,
                                        contentDescription = if (isHistoryExpanded) "Collapse shift history" else "Expand shift history",
                                        tint = colors.textSecondary,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .rotate(historyChevronRotation)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = isHistoryExpanded,
                            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                        ) {
                            if (state.displayedShifts.isEmpty()) {
                                ShiftHistoryEmptyCard(onLogShift = onOpenNewShift)
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    state.displayedShifts.forEach { shift ->
                                        ShiftHistoryItemCard(
                                            shift = shift,
                                            currencySymbol = state.currencySymbol,
                                            onEditNote = { onEditShift(shift) },
                                            onDelete = { onDeleteShift(shift) },
                                            balancesHidden = state.balancesHidden,
                                            containerColor = colors.card,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Frosted glass top bar with capsule Month-Year picker pill
        ShiftlyFrostedSubScreenTopBar(
            title = "Work shift",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.card, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            showTopBarMonthPicker = true
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = topBarMonthLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        ).tabular(),
                        color = colors.textPrimary
                    )
                    Icon(
                        imageVector = PhosphorIcons.ArrowDown,
                        contentDescription = "Choose month and year",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Borderless frosted glass floating bottom nav bar combining Repeat and + Log Shift
        ShiftlyFrostedFloatingAddBar(
            label = "Log Shift",
            onClick = onOpenNewShift,
            backdropState = backdropState,
            secondaryLabel = "Repeat",
            secondaryIcon = PhosphorIcons.Repeat,
            onSecondaryClick = onOpenRepeatShifts,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }

    if (showTopBarMonthPicker) {
        ShiftlyMonthYearPickerSheet(
            selectedMonth = state.displayedMonth,
            availableYears = (state.availableYears + state.displayedMonth.year).distinct().sortedDescending(),
            onSelectMonthYear = { year, month ->
                if (onSelectMonthYear != null) {
                    onSelectMonthYear(year, month)
                } else {
                    onSelectYear(year)
                    onSelectMonth(month)
                }
            },
            onDismiss = { showTopBarMonthPicker = false }
        )
    }
}

// =============================================================================
// High-Fidelity Previews
// =============================================================================

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "1. Duties Default")
@Composable
private fun DutiesDefaultPreview() {
    val today = LocalDate.of(2026, 5, 16)
    val state = DutiesUiState(
        defaultHourlyRate = 96.38,
        currencySymbol = "₱",
        selectedDutyDate = today,
        displayedMonth = YearMonth.from(today),
        monthlyTotalEarnings = 0.0
    )

    ShiftlyTheme {
        ShiftlyBlueGradientBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                DutiesScreenContent(
                    state = state,
                    onSelectCalendarDate = {},
                    onEditShift = {},
                    onDeleteShift = {},
                    todayOverride = today
                )
                FloatingPillBottomBar(
                    items = Screen.bottomNavItems,
                    isSelected = { it == Screen.Tools },
                    onSelect = {},
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "2. Log Shift Sheet")
@Composable
private fun DutiesLogShiftSheetPreview() {
    val today = LocalDate.of(2026, 5, 16)
    val state = DutiesUiState(
        defaultHourlyRate = 100.0,
        currencySymbol = "₱",
        selectedDutyDate = today,
        displayedMonth = YearMonth.from(today)
    )

    ShiftlyTheme {
        val colors = ShiftlyColors.current
        ShiftlyBlueGradientBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                DutiesScreenContent(
                    state = state,
                    onSelectCalendarDate = {},
                    onEditShift = {},
                    onDeleteShift = {},
                    todayOverride = today
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(shiftlySheetScrimColor())
                ) {
                    Surface(
                        shape = ShiftlyShapes.Sheet,
                        color = colors.surface,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        Column {
                            ShiftlySheetDragHandle()
                            Spacer(modifier = Modifier.height(6.dp))
                            ManualShiftSheetContent(
                                selectedDate = today,
                                hourlyRate = 100.0,
                                currencySymbol = "₱",
                                initialStartHour24 = 22,
                                initialEndHour24 = 8,
                                onDismiss = {},
                                onSave = { _, _, _, _, _, _, _, _, _ -> }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "3. Duties History Filled")
@Composable
private fun DutiesHistoryFilledPreview() {
    val today = LocalDate.of(2026, 5, 16)
    val zone = ZoneId.systemDefault()

    fun millisOn(date: LocalDate, hour: Int, min: Int): Long =
        date.atTime(LocalTime.of(hour, min)).atZone(zone).toInstant().toEpochMilli()

    val day1 = today.minusDays(1)
    val day2 = today.minusDays(3)
    val day3 = today.minusDays(5)

    val sampleShifts = listOf(
        ShiftEntity(
            id = 1L,
            dateEpochDay = day1.toEpochDay(),
            timeInMillis = millisOn(day1, 14, 0),
            timeOutMillis = millisOn(day1, 18, 0),
            durationMinutes = 240,
            lockedHourlyRate = 96.38,
            totalEarned = 385.52,
            overtimeNote = "Campus Café Shift",
            dayType = DayType.ORDINARY.name
        ),
        ShiftEntity(
            id = 2L,
            dateEpochDay = day2.toEpochDay(),
            timeInMillis = millisOn(day2, 18, 0),
            timeOutMillis = millisOn(day2, 23, 30),
            durationMinutes = 330,
            lockedHourlyRate = 96.38,
            totalEarned = 544.55,
            overtimeNote = "Library Evening Desk",
            dayType = DayType.ORDINARY.name
        ),
        ShiftEntity(
            id = 3L,
            dateEpochDay = day3.toEpochDay(),
            timeInMillis = millisOn(day3, 9, 0),
            timeOutMillis = millisOn(day3, 18, 0),
            durationMinutes = 540,
            lockedHourlyRate = 96.38,
            totalEarned = 891.52,
            overtimeNote = "Student Center Full Day",
            dayType = DayType.ORDINARY.name
        )
    )

    val state = DutiesUiState(
        defaultHourlyRate = 96.38,
        currencySymbol = "₱",
        selectedDutyDate = today,
        displayedMonth = YearMonth.from(today),
        monthlyTotalEarnings = 1821.59,
        monthlyTimeBreakdown = TimeBreakdown(
            regularHours = 13.0,
            nightDiffHours = 3.5,
            overtimeHours = 2.0
        ),
        firstCutoffIncome = DutiesCutoffIncome(
            earnings = 1821.59,
            shiftDaysCount = 3,
            totalHours = 18.5
        ),
        secondCutoffIncome = DutiesCutoffIncome(),
        loggedEpochDays = setOf(day1.toEpochDay(), day2.toEpochDay(), day3.toEpochDay()),
        shiftsByEpochDay = sampleShifts.groupBy { it.dateEpochDay },
        displayedShifts = sampleShifts
    )

    ShiftlyTheme {
        ShiftlyBlueGradientBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                DutiesScreenContent(
                    state = state,
                    onSelectCalendarDate = {},
                    onEditShift = {},
                    onDeleteShift = {},
                    listState = rememberLazyListState(initialFirstVisibleItemIndex = 2),
                    todayOverride = today
                )
                FloatingPillBottomBar(
                    items = Screen.bottomNavItems,
                    isSelected = { it == Screen.Tools },
                    onSelect = {},
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

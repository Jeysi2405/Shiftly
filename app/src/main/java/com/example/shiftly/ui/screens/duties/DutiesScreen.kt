package com.example.shiftly.ui.screens.duties

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.shiftly.ui.components.ShiftlySheetDragHandle
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.shiftlyCard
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
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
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
    var editingShift by remember { mutableStateOf<ShiftEntity?>(null) }
    var pendingDeleteShift by remember { mutableStateOf<ShiftEntity?>(null) }
    var pendingDeposit by remember { mutableStateOf<PendingPaydayDeposit?>(null) }
    var pendingUndoDeposit by remember { mutableStateOf<com.example.shiftly.data.local.WalletTransferEntity?>(null) }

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
        onUndoDepositCutoff = { transfer ->
            pendingUndoDeposit = transfer
        },
        onSelectMonth = { viewModel.selectCalendarMonth(it) },
        onSelectYear = { viewModel.selectCalendarYear(it) },
        onSelectMonthYear = { year, month -> viewModel.selectCalendarMonthYear(year, month) },
        onSelectCalendarDate = { clickedDate ->
            val dayShifts = state.shiftsByEpochDay[clickedDate.toEpochDay()].orEmpty()
            if (dayShifts.isNotEmpty()) {
                previewingDateEpochDay = clickedDate.toEpochDay()
            } else {
                viewModel.setDutyDate(clickedDate)
                showLogShiftSheet = true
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
            onConfirmDeposit = { walletKey, walletDisplayName, actualAmount ->
                viewModel.depositPaydayToWallet(walletKey, actualAmount, deposit.depositNote) { saved ->
                    if (saved) {
                        onShowMessage("Deposited ${formatHomeCurrency(state.currencySymbol, actualAmount)} to $walletDisplayName")
                    } else {
                        onShowMessage("This cutoff is already deposited. Undo it first to deposit elsewhere.")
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

    pendingUndoDeposit?.let { transfer ->
        val walletName = WalletBalanceCalculator.displayWalletLabel(transfer.toWallet)
        val formattedAmt = formatHomeCurrency(state.currencySymbol, transfer.amount)
        com.example.shiftly.ui.components.ShiftlyConfirmDialog(
            title = "Undo payday deposit?",
            message = "Removes $formattedAmt from $walletName so you can deposit this cutoff to another wallet.",
            noLabel = "Keep",
            yesLabel = "Undo deposit",
            isDestructive = true,
            onDismiss = { pendingUndoDeposit = null },
            onConfirm = {
                viewModel.undoPaydayDeposit(transfer) {
                    onShowMessage("Undid deposit from $walletName")
                }
                pendingUndoDeposit = null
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
            defaultBreakMinutes = state.defaultBreakMinutes,
            lastLoggedShift = state.lastLoggedShift,
            loggedEpochDays = state.loggedEpochDays,
            onDismiss = { showBulkLogSheet = false },
            onConfirmBulkLog = { dates, sH, sM, eH, eM, note, workdayCost, breakMins, autoHolidays ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.bulkLogShifts(
                    dates = dates,
                    startHour = sH,
                    startMinute = sM,
                    endHour = eH,
                    endMinute = eM,
                    overtimeNote = note,
                    workdayCost = workdayCost,
                    breakMinutes = breakMins,
                    autoDetectHolidays = autoHolidays,
                    onResult = { count ->
                        showBulkLogSheet = false
                        if (count > 0) {
                            onShowMessage("Logged $count ${if (count == 1) "shift" else "shifts"}")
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
            defaultBreakMinutes = state.defaultBreakMinutes,
            blockedEpochDays = state.loggedEpochDays,
            onSwitchToEdit = { targetDate ->
                val existing = state.shiftsByEpochDay[targetDate.toEpochDay()]?.firstOrNull()
                if (existing != null) {
                    showLogShiftSheet = false
                    editingShift = existing
                }
            },
            onSavePreset = { sH, sM, eH, eM ->
                viewModel.saveShiftTimePreset(sH, sM, eH, eM)
                onShowMessage("Scheduled time saved")
            },
            onDeletePreset = { presetId ->
                viewModel.deleteShiftTimePreset(presetId)
                onShowMessage("Scheduled time deleted")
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
            blockedEpochDays = state.loggedEpochDays - targetShift.dateEpochDay,
            onSavePreset = { sH, sM, eH, eM ->
                viewModel.saveShiftTimePreset(sH, sM, eH, eM)
                onShowMessage("Scheduled time saved")
            },
            onDeletePreset = { presetId ->
                viewModel.deleteShiftTimePreset(presetId)
                onShowMessage("Scheduled time deleted")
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
            message = "Delete shift on $formattedDate?",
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
    onUndoDepositCutoff: ((com.example.shiftly.data.local.WalletTransferEntity) -> Unit)? = null,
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
    var isHistoryExpanded by rememberSaveable { mutableStateOf(false) }
    val historyChevronRotation by animateFloatAsState(
        targetValue = if (isHistoryExpanded) 180f else 0f,
        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.snappyControlSpring(),
        label = "historyChevronRotation"
    )

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarTotalHeight = statusBarTop + 56.dp
    val backdropLayer = rememberGraphicsLayer()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }
    val frostProgress by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 160, easing = ShiftlyMotion.FluidEasing),
        label = "dutiesFrostProgress"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    backdropLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(backdropLayer)
                }
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(top = topBarTotalHeight + 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.Top
            ) {
            // 1. Monthly Pay & Hours Summary Card
            item(key = "time_breakdown", contentType = "summary") {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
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

            // 2. 1st & 2nd Cutoff Pay Card
            item(key = "cutoff_summary", contentType = "cutoff_summary") {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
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
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                    ShiftCalendarCard(
                        displayedMonth = state.displayedMonth,
                        loggedEpochDays = state.loggedEpochDays,
                        availableYears = state.availableYears,
                        onSelectMonth = onSelectMonth,
                        onSelectYear = onSelectYear,
                        onSelectMonthYear = onSelectMonthYear,
                        onSelectDate = onSelectCalendarDate,
                        todayOverride = todayOverride
                    )
                }
            }

            // 4. Positive & Negative Pay Comparison Card (Actual vs. Estimated)
            item(key = "pay_variance_comparison", contentType = "pay_variance") {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                    PayComparisonVarianceCard(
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

            // 5. Collapsible Monthly Shift History Header (outside card at top-left)
            item(key = "sheet_header", contentType = "sheet_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = if (isHistoryExpanded) 8.dp else 0.dp)
                        .clip(ShiftlyShapes.Control)
                        .clickable(role = Role.Button) { isHistoryExpanded = !isHistoryExpanded }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .semantics {
                            contentDescription = if (isHistoryExpanded) {
                                "Collapse shift history, ${state.displayedShifts.size} shifts"
                            } else {
                                "Expand shift history, ${state.displayedShifts.size} shifts"
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Shift history",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = when (state.displayedShifts.size) {
                                0 -> "No shifts"
                                1 -> "1 shift"
                                else -> "${state.displayedShifts.size} shifts"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textMuted
                        )
                    }

                    Icon(
                        imageVector = PhosphorIcons.ArrowDown,
                        contentDescription = null,
                        tint = colors.iconNeutral,
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(historyChevronRotation)
                    )
                }
            }

            if (isHistoryExpanded) {
                if (state.displayedShifts.isEmpty()) {
                    item(key = "sheet_empty", contentType = "sheet_empty") {
                        Box(
                            modifier = Modifier
                                .animateItem(
                                fadeInSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeInSpec(),
                                placementSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listPlacementSpec(),
                                fadeOutSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeOutSpec()
                            )
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            ShiftHistoryEmptyCard()
                        }
                    }
                } else {
                    itemsIndexed(
                        items = state.displayedShifts,
                        key = { _, shift -> "shift_${shift.id}" },
                        contentType = { _, _ -> "shift_item" }
                    ) { idx, shift ->
                        Box(
                            modifier = Modifier
                                .animateItem(
                                fadeInSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeInSpec(),
                                placementSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listPlacementSpec(),
                                fadeOutSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeOutSpec()
                            )
                                .fillMaxWidth()
                                .padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = if (idx < state.displayedShifts.lastIndex) 10.dp else 0.dp
                                )
                        ) {
                            ShiftHistoryItemCard(
                                shift = shift,
                                currencySymbol = state.currencySymbol,
                                onEditNote = { onEditShift(shift) },
                                onDelete = { onDeleteShift(shift) },
                                balancesHidden = state.balancesHidden,
                                containerColor = colors.card,
                                shape = ShiftlyShapes.Card
                            )
                        }
                    }
                }
            }
        }
        }

        // Frosted glass top bar overlapping scrolling content
        DutiesFrostedTopBar(
            title = "Work shift",
            backdropLayer = backdropLayer,
            frostProgress = frostProgress,
            onBack = onBack,
            onOpenRepeatShifts = onOpenRepeatShifts,
            onOpenNewShift = onOpenNewShift,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(topBarTotalHeight)
        )
    }
}

@Composable
private fun DutiesFrostedTopBar(
    title: String,
    backdropLayer: androidx.compose.ui.graphics.layer.GraphicsLayer,
    frostProgress: Float,
    onBack: () -> Unit,
    onOpenRepeatShifts: () -> Unit,
    onOpenNewShift: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val backInteraction = remember { MutableInteractionSource() }
    var backTapCount by remember { mutableIntStateOf(0) }
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val glassBase = if (colors.isDark) colors.sheetSurface else PureWhite
    val tintAlpha = if (supportsBlur) {
        if (colors.isDark) 0.56f + 0.14f * frostProgress else 0.64f + 0.12f * frostProgress
    } else {
        if (colors.isDark) 0.86f + 0.06f * frostProgress else 0.88f + 0.06f * frostProgress
    }
    val hairlineColor = (if (colors.isDark) Color.White else Color(0xFF1A2233)).copy(
        alpha = (if (colors.isDark) 0.12f else 0.09f) * (0.35f + 0.65f * frostProgress)
    )

    Box(modifier = modifier.clipToBounds()) {
        if (supportsBlur) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val blurPx = (14.dp + 10.dp * frostProgress).toPx()
                        renderEffect = BlurEffect(blurPx, blurPx, TileMode.Clamp)
                    }
                    .drawWithContent {
                        drawLayer(backdropLayer)
                    }
            )
        }

        // Translucent frosted tint + subtle vertical specular sheen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glassBase.copy(alpha = tintAlpha))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (colors.isDark) 0.06f else 0.30f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Crisp bottom glass hairline
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(hairlineColor)
        )

        // Foreground controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(start = 8.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    backTapCount++
                    onBack()
                },
                interactionSource = backInteraction,
                modifier = Modifier
                    .size(48.dp)
                    .shiftlyPressEffect(backInteraction)
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = PhosphorIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.iconNeutral,
                    triggerKey = backTapCount,
                    animateOnMount = true,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShiftlyTopBarActionPill(
                    label = "Repeat",
                    leadingIcon = PhosphorIcons.Repeat,
                    onClick = onOpenRepeatShifts
                )
                ShiftlyTopBarActionPill(
                    label = "Log",
                    leadingIcon = PhosphorIcons.Add,
                    onClick = onOpenNewShift
                )
            }
        }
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

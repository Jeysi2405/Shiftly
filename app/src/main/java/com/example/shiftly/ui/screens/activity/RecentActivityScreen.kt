package com.example.shiftly.ui.screens.activity

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyFrostedTabScreenHeader
import com.example.shiftly.ui.components.ShiftlyFrostedTabTopBarHeight
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyMonthYearPickerSheet
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.navigation.QuickAddExpenseBottomSheet
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.duties.ManualShiftBottomSheet
import com.example.shiftly.ui.screens.expense.categoryMaterialIcon
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.loans.LoanPaymentEditorBottomSheet
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.WalletBalanceCalculator
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val ActivityCardShape = RoundedCornerShape(22.dp)
private val ActivityDetailCardShape = RoundedCornerShape(20.dp)

@Composable
fun RecentActivityScreen(
    repository: ShiftlyRepository,
    onBack: (() -> Unit)? = null,
    onOpenQuickAdd: () -> Unit = {},
    onLogShiftClick: () -> Unit = onOpenQuickAdd,
    onAddExpenseClick: () -> Unit = onOpenQuickAdd,
    onOpenWallets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: RecentActivityViewModel = viewModel(factory = RecentActivityViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val walletOptions = rememberQuickAddWalletOptions(repository)
    val haptics = LocalHapticFeedback.current

    var selectedItem by remember { mutableStateOf<RecentActivityItem?>(null) }
    var pendingDeleteItem by remember { mutableStateOf<RecentActivityItem?>(null) }
    var editingShift by remember { mutableStateOf<ShiftEntity?>(null) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var editingLoanPayment by remember { mutableStateOf<RecentActivityItem.LoanPayment?>(null) }
    var showMonthPicker by remember { mutableStateOf(false) }

    RecentActivityScreenContent(
        state = state,
        onBack = onBack,
        onOpenNew = onOpenQuickAdd,
        onLogShiftClick = onLogShiftClick,
        onAddExpenseClick = onAddExpenseClick,
        onSearchQueryChange = viewModel::setSearchQuery,
        onSelectFilter = viewModel::selectFilter,
        onClearFilters = viewModel::clearFilters,
        onOpenMonthPicker = { showMonthPicker = true },
        onClearMonthFilter = { viewModel.selectMonth(null) },
        onItemClick = { item ->
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            selectedItem = item
        }
    )

    if (showMonthPicker) {
        val currentYm = state.selectedMonth ?: YearMonth.now()
        ShiftlyMonthYearPickerSheet(
            selectedMonth = currentYm,
            availableYears = state.availableYears.ifEmpty { listOf(LocalDate.now().year) },
            onSelectMonthYear = { year, month ->
                viewModel.selectMonth(YearMonth.of(year, month))
                showMonthPicker = false
            },
            onClearFilter = if (state.selectedMonth != null) {
                { viewModel.selectMonth(null) }
            } else {
                null
            },
            onDismiss = { showMonthPicker = false }
        )
    }

    selectedItem?.let { item ->
        RecentActivityDetailBottomSheet(
            item = item,
            currencySymbol = state.currencySymbol,
            balancesHidden = state.balancesHidden,
            onDismiss = { selectedItem = null },
            onRequestEdit = {
                selectedItem = null
                when (item) {
                    is RecentActivityItem.Shift -> editingShift = item.entity
                    is RecentActivityItem.Expense -> editingExpense = item.entity
                    is RecentActivityItem.LoanPayment -> editingLoanPayment = item
                }
            },
            onRequestDelete = {
                selectedItem = null
                pendingDeleteItem = item
            }
        )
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
            onSavePreset = { _, _, _, _, _ -> },
            onUpdatePreset = { _, _, _, _, _, _ -> },
            onDeletePreset = {},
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
                        }
                    }
                )
            }
        )
    }

    editingExpense?.let { existing ->
        QuickAddExpenseBottomSheet(
            currencySymbol = state.currencySymbol,
            availableCategories = state.availableExpenseCategories,
            walletOptions = walletOptions,
            onAddWallet = {
                editingExpense = null
                onOpenWallets()
            },
            editingExpense = existing,
            onDelete = {
                val target = state.groups
                    .asSequence()
                    .flatMap { it.items.asSequence() }
                    .filterIsInstance<RecentActivityItem.Expense>()
                    .firstOrNull { it.entity.id == existing.id }
                editingExpense = null
                if (target != null) {
                    pendingDeleteItem = target
                }
            },
            onDismiss = { editingExpense = null },
            onSave = { title, amount, category, date, timestampMillis, receiptPath, walletName ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.updateExpense(
                    existing.copy(
                        title = title,
                        amount = amount,
                        category = category,
                        dateEpochDay = date.toEpochDay(),
                        receiptImagePath = receiptPath,
                        createdAtMillis = timestampMillis,
                        walletName = walletName
                    )
                )
                editingExpense = null
                onShowMessage("Expense updated")
            }
        )
    }

    editingLoanPayment?.let { paymentItem ->
        LoanPaymentEditorBottomSheet(
            title = "Edit payment",
            actionLabel = "Save changes",
            currencySymbol = state.currencySymbol,
            initialAmount = paymentItem.payment.amountPaid,
            initialDateTimeMillis = paymentItem.payment.datePaidMillis,
            walletOptions = walletOptions,
            initialWalletName = paymentItem.payment.walletName.ifBlank {
                WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY
            },
            loanName = paymentItem.loan.gadgetName,
            monthlyAmount = paymentItem.loan.installmentPerMonth,
            remainingBalance = paymentItem.loanRemainingBalance,
            onAddWallet = {
                editingLoanPayment = null
                onOpenWallets()
            },
            onDismiss = { editingLoanPayment = null },
            onSave = { amountPaid, datePaidMillis, walletName ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.updateLoanPayment(
                    paymentItem.payment.copy(
                        amountPaid = amountPaid,
                        datePaidMillis = datePaidMillis,
                        walletName = walletName
                    )
                )
                editingLoanPayment = null
                onShowMessage("Payment updated")
            }
        )
    }

    pendingDeleteItem?.let { itemToDelete ->
        val itemTypeLabel = when (itemToDelete) {
            is RecentActivityItem.Shift -> "Shift"
            is RecentActivityItem.Expense -> "Expense"
            is RecentActivityItem.LoanPayment -> "Loan payment"
        }
        ShiftlyDeleteConfirmDialog(
            title = "Delete ${itemTypeLabel.lowercase()}?",
            message = "Remove \"${itemToDelete.title}\"?",
            onDismiss = { pendingDeleteItem = null },
            onConfirm = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.deleteActivity(itemToDelete)
                pendingDeleteItem = null
                onShowMessage("$itemTypeLabel deleted")
            }
        )
    }
}

@Composable
fun RecentActivityScreenContent(
    state: RecentActivityUiState,
    onBack: (() -> Unit)?,
    onOpenNew: () -> Unit,
    onLogShiftClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ActivityFilterType) -> Unit,
    onClearFilters: () -> Unit,
    onOpenMonthPicker: () -> Unit = {},
    onClearMonthFilter: () -> Unit = {},
    onItemClick: (RecentActivityItem) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val backdropState = rememberShiftlyFrostedBackdropState()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }
    val topBarHeight = if (onBack != null) ShiftlyFrostedSubTopBarHeight else ShiftlyFrostedTabTopBarHeight

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shiftlyFrostedBackdropSource(backdropState)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .then(if (onBack != null) Modifier.navigationBarsPadding() else Modifier),
                contentPadding = PaddingValues(
                    top = statusBarTop + topBarHeight + 10.dp,
                    bottom = if (onBack != null) 108.dp else navBarBottomPadding + 108.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.totalCount > 0) {
                    item(key = "flow_summary", contentType = "flow_summary") {
                        ActivityFlowSummaryCard(
                            state = state,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                item(key = "search_and_filters", contentType = "search_and_filters") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActivitySearchPill(
                            query = state.searchQuery,
                            onQueryChange = onSearchQueryChange
                        )
                        ActivityFilterSegmentedBar(
                            selectedFilter = state.selectedFilter,
                            onSelectFilter = onSelectFilter
                        )
                    }
                }

                if (state.groups.isEmpty()) {
                    item(key = "empty_state", contentType = "empty_state") {
                        Box(
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = ShiftlyMotion.listFadeOutSpec()
                                )
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            if (state.totalCount == 0) {
                                RecentActivityEmptyState(
                                    icon = PhosphorIcons.History,
                                    title = "No activity yet",
                                    subtitle = "Your shifts, expenses, and loan payments will appear here.",
                                    primaryActionText = "Log activity",
                                    onPrimaryAction = onOpenNew
                                )
                            } else {
                                RecentActivityEmptyState(
                                    icon = PhosphorIcons.Search,
                                    title = "No matching activity",
                                    subtitle = "Try another keyword or clear your active filters.",
                                    primaryActionText = "Clear filters",
                                    onPrimaryAction = onClearFilters
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = state.groups,
                        key = { group -> "month_${group.monthKey}" },
                        contentType = { "activity_month_group" }
                    ) { group ->
                        val monthYearHeader = remember(group.monthKey) {
                            group.monthKey.format(
                                DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
                            )
                        }
                        var isMonthExpanded by rememberSaveable(group.monthKey.toString()) {
                            mutableStateOf(true)
                        }
                        ActivityMonthSection(
                            monthLabel = monthYearHeader,
                            group = group,
                            selectedFilter = state.selectedFilter,
                            currencySymbol = state.currencySymbol,
                            balancesHidden = state.balancesHidden,
                            expanded = isMonthExpanded,
                            onToggle = { isMonthExpanded = !isMonthExpanded },
                            onItemClick = onItemClick,
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = ShiftlyMotion.listFadeOutSpec()
                                )
                                .padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }

        if (onBack != null) {
            ShiftlyFrostedSubScreenTopBar(
                title = "Activity",
                backdropState = backdropState,
                isScrolled = isScrolled,
                onBack = onBack,
                trailing = {
                    ShiftlyTopBarActionPill(
                        label = "Add",
                        leadingIcon = PhosphorIcons.Add,
                        onClick = onOpenNew
                    )
                },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        } else {
            ShiftlyFrostedTabScreenHeader(
                title = "Activity",
                backdropState = backdropState,
                isScrolled = isScrolled,
                trailing = {
                    ActivityMonthFilterPill(
                        selectedMonth = state.selectedMonth,
                        onOpenMonthPicker = onOpenMonthPicker,
                        onClearMonthFilter = onClearMonthFilter
                    )
                },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun ActivityMonthFilterPill(
    selectedMonth: YearMonth?,
    onOpenMonthPicker: () -> Unit,
    onClearMonthFilter: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val isActive = selectedMonth != null
    val label = remember(selectedMonth) {
        selectedMonth?.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()))
            ?: "All months"
    }
    val containerColor by animateColorAsState(
        targetValue = if (isActive) colors.azureContainer else colors.card,
        animationSpec = tween(if (reduceMotion) 0 else 160),
        label = "activityMonthPillBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) colors.azureAccent.copy(alpha = 0.28f) else colors.divider,
        animationSpec = tween(if (reduceMotion) 0 else 160),
        label = "activityMonthPillBorder"
    )
    val contentTint by animateColorAsState(
        targetValue = if (isActive) colors.azureAccent else colors.textSecondary,
        animationSpec = tween(if (reduceMotion) 0 else 160),
        label = "activityMonthPillTint"
    )

    Row(
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(CircleShape)
            .background(containerColor, CircleShape)
            .border(0.5.dp, borderColor, CircleShape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    onOpenMonthPicker()
                }
                .padding(
                    start = 12.dp,
                    end = if (isActive) 8.dp else 12.dp,
                    top = 7.dp,
                    bottom = 7.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = PhosphorIcons.CalendarToday,
                contentDescription = "Filter by month",
                tint = contentTint,
                modifier = Modifier.size(14.dp)
            )
            AnimatedContent(
                targetState = label,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        fadeIn(tween(160)) togetherWith fadeOut(tween(110))
                    }
                },
                label = "activityMonthPillLabel"
            ) { textValue ->
                Text(
                    text = textValue,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ).tabular(),
                    color = if (isActive) colors.azureAccent else colors.textPrimary,
                    maxLines = 1
                )
            }
        }

        if (isActive) {
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(14.dp)
                    .background(colors.azureAccent.copy(alpha = 0.22f))
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onClearMonthFilter()
                    }
                    .semantics { contentDescription = "Clear month filter" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.Close,
                    contentDescription = null,
                    tint = colors.azureAccent,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun ActivityFlowSummaryCard(
    state: RecentActivityUiState,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val reduceMotion = rememberReduceMotionEnabled()
    val periodLabel = remember(state.selectedMonth) {
        state.selectedMonth?.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()))
            ?: "All time"
    }
    val headingText = when (state.selectedFilter) {
        ActivityFilterType.ALL -> "Net flow · $periodLabel"
        ActivityFilterType.SHIFTS -> "Earned · $periodLabel"
        ActivityFilterType.EXPENSES -> "Expenses · $periodLabel"
        ActivityFilterType.LOANS -> "Loan payments · $periodLabel"
    }
    val entryCountLabel = if (state.filteredCount == 1) "1 entry" else "${state.filteredCount} entries"

    val heroRawAmount = when (state.selectedFilter) {
        ActivityFilterType.ALL -> state.netTotal
        ActivityFilterType.SHIFTS -> state.inflowTotal
        ActivityFilterType.EXPENSES, ActivityFilterType.LOANS -> -state.outflowTotal
    }
    val isHeroZero = remember(heroRawAmount) {
        BigDecimal.valueOf(abs(heroRawAmount)).setScale(2, RoundingMode.HALF_UP)
            .compareTo(BigDecimal.ZERO) == 0
    }
    val heroText = remember(state.currencySymbol, heroRawAmount, isHeroZero, state.balancesHidden, state.selectedFilter) {
        if (state.balancesHidden) {
            "${state.currencySymbol} ••••"
        } else {
            val showPlus = !isHeroZero && heroRawAmount > 0.0
            val showMinus = !isHeroZero && heroRawAmount < 0.0
            formatHomeCurrency(
                symbol = state.currencySymbol,
                amount = abs(heroRawAmount),
                showPlus = showPlus,
                showMinus = showMinus
            )
        }
    }
    val heroColor = when {
        state.balancesHidden -> colors.textPrimary
        isHeroZero -> colors.textPrimary
        heroRawAmount > 0.0 -> colors.mintTextOnSurface
        else -> colors.coralTextOnSurface
    }
    val heroStyle = MaterialTheme.typography.headlineMedium.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.8).sp,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = "tnum"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(ActivityCardShape)
            .clip(ActivityCardShape)
            .background(colors.card, ActivityCardShape)
            .border(0.5.dp, colors.divider, ActivityCardShape)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = headingText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp
                ),
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = entryCountLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ).tabular(),
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
        }

        AnimatedContent(
            targetState = Triple(heroText, heroColor, state.balancesHidden),
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                }
            },
            label = "activityHeroAmount"
        ) { (amountText, amountTint, hidden) ->
            Text(
                text = if (hidden) {
                    AnnotatedString(amountText)
                } else {
                    buildHeroCurrencyAnnotatedString(
                        formattedAmount = amountText,
                        style = heroStyle,
                        decimalColor = colors.textMuted
                    )
                },
                style = heroStyle,
                color = amountTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (state.selectedFilter == ActivityFilterType.ALL) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(colors.divider)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActivityFlowStatCell(
                    dotColor = colors.mintBright,
                    label = "Earned",
                    amountText = if (state.balancesHidden) {
                        "${state.currencySymbol} ••••"
                    } else {
                        formatHomeCurrency(
                            symbol = state.currencySymbol,
                            amount = state.inflowTotal,
                            showPlus = state.inflowTotal > 0.004
                        )
                    },
                    amountColor = if (state.balancesHidden || state.inflowTotal <= 0.004) {
                        colors.textSecondary
                    } else {
                        colors.mintTextOnSurface
                    },
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .width(0.5.dp)
                        .height(26.dp)
                        .background(colors.divider)
                )
                ActivityFlowStatCell(
                    dotColor = colors.coralBright,
                    label = "Spent",
                    amountText = if (state.balancesHidden) {
                        "${state.currencySymbol} ••••"
                    } else {
                        formatHomeCurrency(
                            symbol = state.currencySymbol,
                            amount = state.outflowTotal,
                            showMinus = state.outflowTotal > 0.004
                        )
                    },
                    amountColor = if (state.balancesHidden || state.outflowTotal <= 0.004) {
                        colors.textSecondary
                    } else {
                        colors.coralTextOnSurface
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ActivityFlowStatCell(
    dotColor: Color,
    label: String,
    amountText: String,
    amountColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                ),
                color = colors.textMuted,
                maxLines = 1
            )
        }
        Text(
            text = amountText,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                fontFeatureSettings = "tnum"
            ),
            color = amountColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActivitySearchPill(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) colors.azureAccent.copy(alpha = 0.50f) else colors.divider,
        animationSpec = tween(if (reduceMotion) 0 else 150),
        label = "activitySearchBorder"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .shiftlyLightCardElevation(CircleShape)
            .clip(CircleShape)
            .background(colors.card, CircleShape)
            .border(0.5.dp, borderColor, CircleShape)
            .padding(start = 15.dp, end = if (query.isNotEmpty()) 6.dp else 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = PhosphorIcons.Search,
            contentDescription = null,
            tint = if (isFocused) colors.azureAccent else colors.textMuted,
            modifier = Modifier.size(16.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search shifts, expenses, loans...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 13.5.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 13.5.sp,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.azureAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
            )
        }
        AnimatedVisibility(
            visible = query.isNotEmpty(),
            enter = fadeIn(tween(120)) + scaleIn(tween(120), initialScale = 0.85f),
            exit = fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.85f)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onQueryChange("")
                    }
                    .semantics { contentDescription = "Clear search" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.Close,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun ActivityFilterSegmentedBar(
    selectedFilter: ActivityFilterType,
    onSelectFilter: (ActivityFilterType) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val activeThumbColor = if (colors.isDark) colors.cardElevated else PureWhite

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(colors.controlTrack, CircleShape)
            .border(0.5.dp, colors.divider, CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActivityFilterType.entries.forEach { filter ->
            val isSelected = selectedFilter == filter
            val pillBg by animateColorAsState(
                targetValue = if (isSelected) activeThumbColor else Color.Transparent,
                animationSpec = tween(if (reduceMotion) 0 else 160),
                label = "activityTabBg_${filter.name}"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) colors.textPrimary else colors.textSecondary,
                animationSpec = tween(if (reduceMotion) 0 else 160),
                label = "activityTabText_${filter.name}"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .clip(CircleShape)
                    .background(pillBg, CircleShape)
                    .then(
                        if (isSelected) {
                            Modifier.border(0.5.dp, colors.divider, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .shiftlyPressClickable(role = Role.Tab) {
                        if (!isSelected) {
                            haptics.lightTick()
                            onSelectFilter(filter)
                        }
                    }
                    .semantics { selected = isSelected }
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = filter.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ActivityMonthSection(
    monthLabel: String,
    group: RecentActivityGroup,
    selectedFilter: ActivityFilterType,
    currencySymbol: String,
    balancesHidden: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onItemClick: (RecentActivityItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduceMotion) tween(0) else ShiftlyMotion.snappyControlSpring(),
        label = "activityMonthChevron"
    )

    val monthRawTotal = when (selectedFilter) {
        ActivityFilterType.ALL -> group.netTotal
        ActivityFilterType.SHIFTS -> group.inflowTotal
        ActivityFilterType.EXPENSES, ActivityFilterType.LOANS -> -group.outflowTotal
    }
    val isMonthZero = remember(monthRawTotal) {
        BigDecimal.valueOf(abs(monthRawTotal)).setScale(2, RoundingMode.HALF_UP)
            .compareTo(BigDecimal.ZERO) == 0
    }
    val monthTotalLabel = remember(currencySymbol, monthRawTotal, isMonthZero, balancesHidden) {
        if (balancesHidden) {
            "$currencySymbol ••••"
        } else {
            formatHomeCurrency(
                symbol = currencySymbol,
                amount = abs(monthRawTotal),
                showPlus = !isMonthZero && monthRawTotal > 0.0,
                showMinus = !isMonthZero && monthRawTotal < 0.0
            )
        }
    }
    val monthTotalColor = when {
        balancesHidden || isMonthZero -> colors.textMuted
        monthRawTotal > 0.0 -> colors.mintTextOnSurface
        else -> colors.coralTextOnSurface
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    onToggle()
                }
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${group.items.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        ).tabular(),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = PhosphorIcons.ArrowDown,
                    contentDescription = if (expanded) "Collapse month" else "Expand month",
                    tint = colors.textMuted,
                    modifier = Modifier
                        .size(13.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }

            Text(
                text = monthTotalLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = monthTotalColor,
                maxLines = 1
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(160)) + expandVertically(),
            exit = if (reduceMotion) fadeOut(tween(0)) else fadeOut(tween(120)) + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shiftlyLightCardElevation(ActivityCardShape)
                    .clip(ActivityCardShape)
                    .background(colors.card, ActivityCardShape)
                    .border(0.5.dp, colors.divider, ActivityCardShape)
            ) {
                group.items.forEachIndexed { idx, item ->
                    RecentActivityRow(
                        item = item,
                        currencySymbol = currencySymbol,
                        balancesHidden = balancesHidden,
                        onClick = { onItemClick(item) }
                    )
                    if (idx < group.items.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 66.dp, end = 14.dp)
                                .height(0.5.dp)
                                .background(colors.divider)
                        )
                    }
                }
            }
        }
    }
}

private data class ActivityBadgeStyle(
    val icon: ImageVector,
    val tint: Color,
    val container: Color
)

@Composable
private fun rememberActivityBadgeStyle(item: RecentActivityItem): ActivityBadgeStyle {
    val colors = ShiftlyColors.current
    val softAlpha = if (colors.isDark) 0.16f else 0.11f
    return when (item) {
        is RecentActivityItem.Shift -> ActivityBadgeStyle(
            icon = PhosphorIcons.AccessTime,
            tint = colors.azureAccent,
            container = colors.azureContainer
        )
        is RecentActivityItem.Expense -> {
            val accent = when (item.category.trim().lowercase(Locale.getDefault())) {
                "food" -> colors.iosOrange
                "transport", "supplies" -> colors.azureAccent
                "bills" -> colors.nightDiffPurple
                "savings" -> colors.mintBright
                "split bill" -> colors.azurePrimary
                "other" -> colors.textSecondary
                else -> colors.coralTextOnSurface
            }
            ActivityBadgeStyle(
                icon = categoryMaterialIcon(item.category),
                tint = accent,
                container = accent.copy(alpha = softAlpha)
            )
        }
        is RecentActivityItem.LoanPayment -> ActivityBadgeStyle(
            icon = PhosphorIcons.CreditCard,
            tint = colors.nightDiffPurple,
            container = colors.nightDiffPurple.copy(alpha = softAlpha)
        )
    }
}

@Composable
private fun RecentActivityRow(
    item: RecentActivityItem,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val badge = rememberActivityBadgeStyle(item)
    val truncatedAmount = remember(item.amount) {
        BigDecimal.valueOf(item.amount).setScale(3, RoundingMode.DOWN)
    }
    val isZero = truncatedAmount.compareTo(BigDecimal.ZERO) == 0
    val amountColor = when {
        balancesHidden -> colors.textMuted
        isZero -> colors.textMuted
        item.isInflow -> colors.mintTextOnSurface
        else -> colors.coralTextOnSurface
    }
    val formattedAmount = remember(currencySymbol, item.amount, item.isInflow, isZero, balancesHidden) {
        if (balancesHidden) {
            "$currencySymbol ••••"
        } else {
            formatHomeCurrency(
                symbol = currencySymbol,
                amount = item.amount,
                showPlus = item.isInflow && !isZero,
                showMinus = !item.isInflow && !isZero
            )
        }
    }
    val subtitleText = remember(item) {
        when (item) {
            is RecentActivityItem.Shift -> "${item.durationLabel} · ${item.dayTypeLabel}"
            is RecentActivityItem.Expense -> "${item.category} · ${item.timeLabel}"
            is RecentActivityItem.LoanPayment -> "Loan payment · ${item.timeLabel}"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(badge.container, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = badge.icon,
                contentDescription = null,
                tint = badge.tint,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp
                ),
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = formattedAmount,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = amountColor,
                maxLines = 1
            )
            Text(
                text = item.dateLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RecentActivityEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    primaryActionText: String? = null,
    onPrimaryAction: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(ActivityCardShape)
            .clip(ActivityCardShape)
            .background(colors.card, ActivityCardShape)
            .border(0.5.dp, colors.divider, ActivityCardShape)
            .padding(horizontal = 24.dp, vertical = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(colors.inputSurface, CircleShape)
                .border(0.5.dp, colors.divider, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            ),
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = colors.textMuted,
                textAlign = TextAlign.Center
            )
        }
        if (primaryActionText != null && onPrimaryAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .border(0.5.dp, colors.divider, CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onPrimaryAction()
                    }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = primaryActionText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecentActivityDetailBottomSheet(
    item: RecentActivityItem,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    onDismiss: () -> Unit,
    onRequestEdit: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val badge = rememberActivityBadgeStyle(item)
    val typeLabel = when (item) {
        is RecentActivityItem.Shift -> "Duty shift"
        is RecentActivityItem.Expense -> "Expense"
        is RecentActivityItem.LoanPayment -> "Loan payment"
    }
    val truncatedAmount = remember(item.amount) {
        BigDecimal.valueOf(item.amount).setScale(3, RoundingMode.DOWN)
    }
    val isZero = truncatedAmount.compareTo(BigDecimal.ZERO) == 0
    val amountColor = when {
        balancesHidden -> colors.textPrimary
        isZero -> colors.textPrimary
        item.isInflow -> colors.mintTextOnSurface
        else -> colors.coralTextOnSurface
    }
    val formattedAmount = remember(currencySymbol, item.amount, item.isInflow, isZero, balancesHidden) {
        if (balancesHidden) {
            "$currencySymbol •••••"
        } else {
            formatHomeCurrency(
                symbol = currencySymbol,
                amount = item.amount,
                showPlus = item.isInflow && !isZero,
                showMinus = !item.isInflow && !isZero
            )
        }
    }
    val metaPillText = remember(item) {
        when (item) {
            is RecentActivityItem.Shift -> "${item.dateLabel} · ${item.durationLabel}"
            is RecentActivityItem.Expense -> "${item.dateLabel} · ${item.timeLabel}"
            is RecentActivityItem.LoanPayment -> "${item.dateLabel} · ${item.timeLabel}"
        }
    }
    val amountStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.9).sp,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = "tnum"
    )

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        ShiftlySheetHeader(title = typeLabel)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(badge.container, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badge.icon,
                    contentDescription = null,
                    tint = badge.tint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.5.sp
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Text(
                text = if (balancesHidden) {
                    AnnotatedString(formattedAmount)
                } else {
                    buildHeroCurrencyAnnotatedString(
                        formattedAmount = formattedAmount,
                        style = amountStyle,
                        decimalColor = colors.textMuted
                    )
                },
                style = amountStyle,
                color = amountColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .border(0.5.dp, colors.divider, CircleShape)
                    .padding(horizontal = 11.dp, vertical = 5.dp)
            ) {
                Text(
                    text = metaPillText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp
                    ).tabular(),
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
        }

        val detailRows = buildList {
            add("Date" to item.dateLabel)
            when (item) {
                is RecentActivityItem.Shift -> {
                    add("Time" to item.timeRange)
                    add("Duration" to item.durationLabel)
                    if (item.entity.breakMinutes > 0) {
                        add("Meal break" to "${item.entity.breakMinutes}m unpaid")
                    }
                    add("Day type" to item.dayTypeLabel)
                    add(
                        "Hourly rate" to if (balancesHidden) {
                            "$currencySymbol ••••"
                        } else {
                            formatHomeCurrency(currencySymbol, item.entity.lockedHourlyRate)
                        }
                    )
                    if (item.entity.workdayCost > 0.004) {
                        add(
                            "Workday cost" to if (balancesHidden) {
                                "$currencySymbol ••••"
                            } else {
                                formatHomeCurrency(currencySymbol, item.entity.workdayCost)
                            }
                        )
                    }
                }
                is RecentActivityItem.Expense -> {
                    add("Time" to item.timeLabel)
                    add("Category" to item.category)
                    add("Wallet" to WalletBalanceCalculator.displayWalletLabel(item.entity.walletName))
                }
                is RecentActivityItem.LoanPayment -> {
                    add("Time" to item.timeLabel)
                    add("Loan" to item.loan.gadgetName)
                    add("Wallet" to WalletBalanceCalculator.displayWalletLabel(item.payment.walletName))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ActivityDetailCardShape)
                .background(colors.inputSurface, ActivityDetailCardShape)
                .border(0.5.dp, colors.divider, ActivityDetailCardShape)
                .padding(horizontal = 16.dp)
        ) {
            detailRows.forEachIndexed { idx, (label, value) ->
                DetailRow(label = label, value = value)
                if (idx < detailRows.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .background(colors.divider)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(colors.coralContainer, CircleShape)
                    .border(0.5.dp, colors.coralTextOnSurface.copy(alpha = 0.22f), CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onRequestDelete()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.DeleteOutline,
                        contentDescription = null,
                        tint = colors.coralTextOnSurface,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = colors.coralTextOnSurface,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1.35f)
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(brush = colors.accentBrush(), shape = CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.confirm()
                        onRequestEdit()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Edit,
                        contentDescription = null,
                        tint = colors.onAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = colors.onAccent,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontSize = 13.sp
            ),
            color = colors.textMuted
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                fontFeatureSettings = "tnum"
            ),
            color = colors.textPrimary,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

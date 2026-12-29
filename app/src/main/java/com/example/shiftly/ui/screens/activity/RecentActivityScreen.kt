package com.example.shiftly.ui.screens.activity

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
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
import com.example.shiftly.ui.components.ShiftlyMonthYearPickerSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySheetCloseIconButton
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.duties.ManualShiftBottomSheet
import com.example.shiftly.ui.screens.expense.AddExpenseBottomSheet
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.loans.LoanPaymentEditorBottomSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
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
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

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
            onSavePreset = { _, _, _, _ -> },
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
        AddExpenseBottomSheet(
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
            onSaveExpense = { title, amount, category, date, time, receiptPath, walletName ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                val updatedMillis = date.atTime(time)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
                viewModel.updateExpense(
                    existing.copy(
                        title = title,
                        amount = amount,
                        category = category,
                        dateEpochDay = date.toEpochDay(),
                        receiptImagePath = receiptPath,
                        createdAtMillis = updatedMillis,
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
        val deleteAmountText = if (state.balancesHidden) {
            "${state.currencySymbol} ××××"
        } else {
            formatHomeCurrency(state.currencySymbol, itemToDelete.amount)
        }
        ShiftlyDeleteConfirmDialog(
            title = "Delete ${itemTypeLabel.lowercase()}?",
            message = "Delete \"${itemToDelete.title}\" ($deleteAmountText)?",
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
    val haptics = LocalHapticFeedback.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dividerColor = colors.divider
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            item(key = "search_and_filters", contentType = "search_and_filters") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActivitySearchBox(
                        query = state.searchQuery,
                        onQueryChange = onSearchQueryChange
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ActivityFilterType.entries.forEach { filter ->
                            val selected = state.selectedFilter == filter
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(ShiftlyShapes.Chip)
                                    .background(
                                        if (selected) colors.azurePrimary else colors.card,
                                        ShiftlyShapes.Chip
                                    )
                                    .shiftlyPressClickable(role = Role.Tab) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectFilter(filter)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = if (selected) colors.onAccent else colors.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (state.groups.isEmpty()) {
                item(key = "empty_state", contentType = "empty_state") {
                    Box(
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeInSpec(),
                                placementSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listPlacementSpec(),
                                fadeOutSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeOutSpec()
                            )
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        if (state.totalCount == 0) {
                            RecentActivityEmptyState(
                                title = "No activity yet",
                                subtitle = "Shifts, expenses, and payments show up here."
                            )
                        } else {
                            RecentActivityEmptyState(
                                title = "No matching activity",
                                subtitle = "No results for your filter.",
                                primaryActionText = "Clear filters",
                                onPrimaryAction = onClearFilters
                            )
                        }
                    }
                }
            } else {
                item(key = "activity_transactions_collapsible", contentType = "activity_collapsible") {
                    var isAllExpanded by androidx.compose.runtime.saveable.rememberSaveable {
                        mutableStateOf(true)
                    }
                    val totalShown = remember(state.groups) { state.groups.sumOf { it.items.size } }
                    val reduceMotionAct = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader(
                            title = "Transactions",
                            countLabel = if (totalShown == 1) "1 item" else "$totalShown items",
                            expanded = isAllExpanded,
                            onToggle = { isAllExpanded = !isAllExpanded },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isAllExpanded,
                            enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionAct),
                            exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionAct)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                state.groups.forEach { group ->
                                    var isDayExpanded by androidx.compose.runtime.saveable.rememberSaveable(group.dateKey.toString()) {
                                        mutableStateOf(true)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader(
                                            title = group.headerLabel,
                                            countLabel = "${group.items.size}",
                                            expanded = isDayExpanded,
                                            onToggle = { isDayExpanded = !isDayExpanded }
                                        )

                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = isDayExpanded,
                                            enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionAct),
                                            exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionAct)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .shiftlyCard(ShiftlyShapes.Card, withOutline = false)
                                            ) {
                                                group.items.forEachIndexed { idx, item ->
                                                    RecentActivityRow(
                                                        item = item,
                                                        currencySymbol = state.currencySymbol,
                                                        balancesHidden = state.balancesHidden,
                                                        onClick = { onItemClick(item) }
                                                    )
                                                    if (idx < group.items.lastIndex) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 16.dp)
                                                                .height(1.dp)
                                                                .background(dividerColor)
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
            }
            }
        }

        // Frosted glass top bar matching Tools screen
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
                    val selectedMonth = state.selectedMonth
                    if (selectedMonth == null) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenMonthPicker()
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.CalendarToday,
                                contentDescription = "Filter by month",
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        val monthChipLabel = remember(selectedMonth) {
                            selectedMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 36.dp)
                                    .clip(CircleShape)
                                    .background(colors.navActivePillFill, CircleShape)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenMonthPicker()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.CalendarToday,
                                    contentDescription = "Select month",
                                    tint = colors.azureAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = monthChipLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ).tabular(),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colors.card, CircleShape)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onClearMonthFilter()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear month filter",
                                    tint = colors.iconNeutral,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun ActivitySearchBox(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val shape = ShiftlyShapes.Control
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .shiftlyLightCardElevation(shape)
            .clip(shape)
            .background(colors.card, shape)
            .padding(start = 14.dp, end = if (query.isNotEmpty()) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = PhosphorIcons.Search,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(17.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search activity...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 14.sp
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
                    fontSize = 14.sp,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.azureAccent),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            val haptics = rememberShiftlyHaptics()
            IconButton(
                onClick = {
                    haptics.lightTick()
                    onQueryChange("")
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Close,
                    contentDescription = "Clear search",
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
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
    val typeIcon = when (item) {
        is RecentActivityItem.Shift -> PhosphorIcons.AccessTime
        is RecentActivityItem.Expense -> PhosphorIcons.ReceiptLong
        is RecentActivityItem.LoanPayment -> PhosphorIcons.CreditCard
    }
    val formattedAmount = remember(currencySymbol, item.amount, item.isInflow, isZero, balancesHidden) {
        if (balancesHidden) {
            "$currencySymbol ××××"
        } else {
            formatHomeCurrency(
                symbol = currencySymbol,
                amount = item.amount,
                showPlus = item.isInflow && !isZero,
                showMinus = !item.isInflow && !isZero
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val iconBg = when (item) {
                is RecentActivityItem.Shift -> colors.azureContainer
                is RecentActivityItem.Expense -> colors.coralContainer
                is RecentActivityItem.LoanPayment -> colors.mintContainer
            }
            val iconTint = when (item) {
                is RecentActivityItem.Shift -> colors.azureAccent
                is RecentActivityItem.Expense -> colors.coralTextOnSurface
                is RecentActivityItem.LoanPayment -> colors.mintTextOnSurface
            }
            val iconShape = RoundedCornerShape(11.dp)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(iconShape)
                    .background(iconBg, iconShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = typeIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.metadataLine,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = formattedAmount,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = amountColor,
                maxLines = 1
            )
            Icon(
                imageVector = PhosphorIcons.ChevronRight,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun RecentActivityEmptyState(
    title: String,
    subtitle: String,
    primaryActionText: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = ShiftlyShapes.Card,
        color = colors.card,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(ShiftlyShapes.Card)
            .clip(ShiftlyShapes.Card)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = PhosphorIcons.History,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            if (primaryActionText != null && onPrimaryAction != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShiftlySecondaryTextButton(
                        text = primaryActionText,
                        onClick = onPrimaryAction
                    )
                    if (secondaryActionText != null && onSecondaryAction != null) {
                        ShiftlySecondaryTextButton(
                            text = secondaryActionText,
                            onClick = onSecondaryAction
                        )
                    }
                }
            }
        }
    }
}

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
            "$currencySymbol ×××××"
        } else {
            formatHomeCurrency(
                symbol = currencySymbol,
                amount = item.amount,
                showPlus = item.isInflow && !isZero,
                showMinus = !item.isInflow && !isZero
            )
        }
    }
    val amountStyle = MaterialTheme.typography.headlineMedium.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    )

    ShiftlyToolSheetContainer(
        title = typeLabel,
        onDismiss = onDismiss,
        trailingContent = {
            ShiftlySheetCloseIconButton(onClick = onDismiss)
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
                maxLines = 1
            )
        }

        val detailDividerColor = if (colors.isDark) {
            Color.White.copy(alpha = 0.08f)
        } else {
            Color(0xFF1A2233).copy(alpha = 0.09f)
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
                            "$currencySymbol ××××"
                        } else {
                            formatHomeCurrency(currencySymbol, item.entity.lockedHourlyRate)
                        }
                    )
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
                .clip(ShiftlyShapes.Card)
                .background(colors.inputSurface, ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
                .padding(horizontal = 16.dp)
        ) {
            detailRows.forEachIndexed { idx, (label, value) ->
                DetailRow(label = label, value = value)
                if (idx < detailRows.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(detailDividerColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .clip(ShiftlyShapes.Button)
                    .background(colors.inputSurface, ShiftlyShapes.Button)
                    .shiftlyPressClickable(role = Role.Button, onClick = onRequestDelete)
                    .padding(horizontal = 16.dp, vertical = 13.dp),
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

            Button(
                onClick = onRequestEdit,
                shape = ShiftlyShapes.Button,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.azurePrimary,
                    contentColor = colors.onAccent
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Edit",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1
                )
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
            .padding(vertical = 12.dp),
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
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum"
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

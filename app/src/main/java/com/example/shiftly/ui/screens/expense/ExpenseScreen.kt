package com.example.shiftly.ui.screens.expense

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingAddBar
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingBarBottomClearance
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyMonthYearPickerSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.QuickAddExpenseBottomSheet
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

@Composable
fun ExpenseScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (message: String, onUndo: () -> Unit, onDismissed: () -> Unit) -> Unit = { msg, _, onDismissed ->
        onShowMessage(msg)
        onDismissed()
    }
) {
    val viewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val balancesHidden by repository.balancesHidden.collectAsStateWithLifecycle(initialValue = false)
    val walletOptions = rememberQuickAddWalletOptions(repository)
    val haptics = LocalHapticFeedback.current

    var showAddExpenseSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var viewingReceiptExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var pendingDeleteExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    ExpenseScreenContent(
        state = state,
        balancesHidden = balancesHidden,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        onBack = onBack,
        onOpenAddExpense = { showAddExpenseSheet = true },
        onEditExpense = { expense -> editingExpense = expense },
        onSelectMonthYear = { year, month -> viewModel.selectMonthYear(year, month) },
        onClearMonthFilter = { viewModel.clearMonthFilter() },
        onClearFilters = {
            searchQuery = ""
            viewModel.clearFilters()
        },
        onSelectCategory = { viewModel.selectCategory(it) },
        onViewReceipt = { viewingReceiptExpense = it },
        onDeleteExpense = { pendingDeleteExpense = it },
        onSwipeDeleteExpense = { expense ->
            if (expense.linkedSavingsDepositId != null || expense.linkedSplitBillId != null) {
                pendingDeleteExpense = expense
            } else {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.deleteExpense(expense, deleteReceiptFile = false)
                onShowUndoMessage(
                    "Deleted \"${expense.title}\"",
                    { viewModel.restoreExpense(expense) },
                    { viewModel.cleanupReceiptFile(expense.receiptImagePath) }
                )
            }
        }
    )

    if (showAddExpenseSheet) {
        QuickAddExpenseBottomSheet(
            currencySymbol = state.currencySymbol,
            availableCategories = state.availableCategories,
            walletOptions = walletOptions,
            onAddWallet = onOpenWallets,
            onAddCustomCategory = { name ->
                viewModel.addCustomCategory(name) { added ->
                    if (added) onShowMessage("Added category \"$name\"")
                }
            },
            onDismiss = { showAddExpenseSheet = false },
            onSave = { title, amount, category, date, timestampMillis, receiptPath, walletName ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.addExpense(
                    title = title,
                    amount = amount,
                    category = category,
                    date = date,
                    receiptImagePath = receiptPath,
                    createdAtMillis = timestampMillis,
                    walletName = walletName
                )
                onShowMessage("Expense saved")
            }
        )
    }

    editingExpense?.let { existing ->
        QuickAddExpenseBottomSheet(
            currencySymbol = state.currencySymbol,
            availableCategories = state.availableCategories,
            walletOptions = walletOptions,
            onAddWallet = onOpenWallets,
            onAddCustomCategory = { name ->
                viewModel.addCustomCategory(name) { added ->
                    if (added) onShowMessage("Added category \"$name\"")
                }
            },
            editingExpense = existing,
            onDelete = {
                editingExpense = null
                pendingDeleteExpense = existing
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
                onShowMessage("Expense updated")
            }
        )
    }

    pendingDeleteExpense?.let { expenseToDelete ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete expense?",
            message = "Remove \"${expenseToDelete.title}\"?",
            confirmLabel = "Delete",
            onDismiss = { pendingDeleteExpense = null },
            onConfirm = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                val backup = expenseToDelete
                viewModel.deleteExpense(backup, deleteReceiptFile = false)
                pendingDeleteExpense = null
                onShowUndoMessage(
                    "Deleted \"${backup.title}\"",
                    { viewModel.restoreExpense(backup) },
                    { viewModel.cleanupReceiptFile(backup.receiptImagePath) }
                )
            }
        )
    }

    viewingReceiptExpense?.let { expense ->
        ReceiptViewerDialog(
            expense = expense,
            currencySymbol = state.currencySymbol,
            onDismiss = { viewingReceiptExpense = null }
        )
    }
}

@Composable
fun ExpenseScreenContent(
    state: ExpenseUiState,
    onSelectCategory: (String) -> Unit,
    onViewReceipt: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit = {},
    onOpenAddExpense: () -> Unit = {},
    onBack: () -> Unit = {},
    onSelectMonthYear: (Int, Int) -> Unit = { _, _ -> },
    onClearMonthFilter: () -> Unit = {},
    onClearFilters: () -> Unit = {},
    onSwipeDeleteExpense: (ExpenseEntity) -> Unit = onDeleteExpense,
    balancesHidden: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    var showMonthYearPicker by remember { mutableStateOf(false) }

    val displayedGroups = remember(state.monthGroups, state.filteredExpenses, searchQuery, locale) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            state.monthGroups
        } else {
            val matching = state.filteredExpenses.filter { e ->
                e.title.contains(q, ignoreCase = true) ||
                    e.category.contains(q, ignoreCase = true) ||
                    e.walletName.contains(q, ignoreCase = true)
            }
            val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", locale)
            val groupedEntries = matching
                .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)) }
                .entries
                .sortedByDescending { it.key }
            val hasMultipleYears = groupedEntries.map { it.key.year }.distinct().size > 1
            groupedEntries.map { (monthKey, monthItems) ->
                val header = if (hasMultipleYears) {
                    monthKey.format(monthYearFormatter)
                } else {
                    monthKey.month.getDisplayName(TextStyle.FULL, locale)
                }
                ExpenseMonthGroup(
                    monthKey = monthKey,
                    headerLabel = header,
                    items = monthItems
                )
            }
        }
    }

    val dividerColor = colors.divider
    val isSearching = searchQuery.isNotBlank()
    val displayedTotal = remember(displayedGroups, state.monthlyTotal, isSearching) {
        if (isSearching) {
            displayedGroups.sumOf { grp -> grp.items.sumOf { it.amount } }
        } else {
            state.monthlyTotal
        }
    }
    val displayedCount = remember(displayedGroups, state.filteredExpenses, isSearching) {
        if (isSearching) displayedGroups.sumOf { it.items.size } else state.filteredExpenses.size
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val backdropState = rememberShiftlyFrostedBackdropState()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shiftlyFrostedBackdropSource(backdropState, enabled = isScrolled)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentPadding = PaddingValues(
                    top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 12.dp,
                    bottom = navBarBottomPadding + ShiftlyFrostedFloatingBarBottomClearance
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Clean Spend Summary Hero Card
                item(key = "expense_summary", contentType = "expense_summary") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        ExpenseSummaryCard(
                            monthlyTotal = displayedTotal,
                            expenseCount = displayedCount,
                            totalReceiptCount = if (isSearching) {
                                displayedGroups.sumOf { grp -> grp.items.count { !it.receiptImagePath.isNullOrBlank() } }
                            } else {
                                state.totalReceiptCount
                            },
                            categoryBreakdown = state.categoryBreakdown,
                            currencySymbol = state.currencySymbol,
                            selectedMonth = state.selectedMonth,
                            selectedCategory = state.selectedCategory,
                            balancesHidden = balancesHidden,
                            onSelectCategory = onSelectCategory
                        )
                    }
                }

                // 2. Full-pill search bar + calm monochrome category filter pills
                item(key = "search_and_filters", contentType = "search_and_filters") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExpenseSearchPill(
                            query = searchQuery,
                            onQueryChange = onSearchQueryChange
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val reduceMotion = rememberReduceMotionEnabled()
                            state.filterCategories.forEach { category ->
                                val isSelected = state.selectedCategory.equals(category, ignoreCase = true)
                                val pillBg by animateColorAsState(
                                    targetValue = if (isSelected) colors.textPrimary else colors.card,
                                    animationSpec = ShiftlyMotion.colorTween(reduceMotion),
                                    label = "expenseCatPillBg"
                                )
                                val pillText by animateColorAsState(
                                    targetValue = if (isSelected) colors.background else colors.textSecondary,
                                    animationSpec = ShiftlyMotion.colorTween(reduceMotion),
                                    label = "expenseCatPillText"
                                )
                                Box(
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clip(CircleShape)
                                        .background(color = pillBg, shape = CircleShape)
                                        .then(
                                            if (!isSelected) {
                                                Modifier.border(0.5.dp, colors.divider, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .shiftlyPressClickable(role = Role.Tab) {
                                            haptics.lightTick()
                                            onSelectCategory(category)
                                        }
                                        .semantics(mergeDescendants = true) { selected = isSelected }
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = categoryDisplayLabel(category),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            fontSize = 12.5.sp
                                        ),
                                        color = pillText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                if (displayedGroups.isEmpty()) {
                    item(key = "sheet_empty", contentType = "sheet_empty") {
                        Box(
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = ShiftlyMotion.listFadeOutSpec()
                                )
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            ExpenseEmptyCard(
                                selectedCategory = state.selectedCategory,
                                selectedMonth = state.selectedMonth,
                                isCompletelyEmpty = state.totalExpenseCount == 0,
                                onClearFilters = onClearFilters,
                                onAddExpense = onOpenAddExpense
                            )
                        }
                    }
                } else {
                    items(
                        items = displayedGroups,
                        key = { group -> "month_${group.monthKey}" },
                        contentType = { "expense_month_group" }
                    ) { group ->
                        val monthYearHeader = remember(group.monthKey, locale) {
                            group.monthKey.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
                        }
                        val monthTotal = remember(group.items) {
                            group.items.sumOf { it.amount }
                        }
                        var isMonthExpanded by rememberSaveable(group.monthKey.toString()) {
                            mutableStateOf(true)
                        }
                        ExpenseMonthSection(
                            monthLabel = monthYearHeader,
                            itemCount = group.items.size,
                            monthTotal = monthTotal,
                            currencySymbol = state.currencySymbol,
                            balancesHidden = balancesHidden,
                            expanded = isMonthExpanded,
                            onToggle = { isMonthExpanded = !isMonthExpanded },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            group.items.forEachIndexed { idx, expense ->
                                ShiftlySwipeActionRow(
                                    shape = RoundedCornerShape(0.dp),
                                    endToStartAction = ShiftlySwipeAction(
                                        imageVector = PhosphorIcons.Delete,
                                        label = "Delete",
                                        backgroundColor = colors.coralBright,
                                        onTrigger = { onSwipeDeleteExpense(expense) }
                                    )
                                ) {
                                    ExpenseDayGroupRow(
                                        expense = expense,
                                        currencySymbol = state.currencySymbol,
                                        onViewReceipt = onViewReceipt,
                                        onClick = { onEditExpense(expense) },
                                        balancesHidden = balancesHidden
                                    )
                                }
                                if (idx < group.items.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 68.dp, end = 16.dp)
                                            .height(0.5.dp)
                                            .background(dividerColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Frosted glass top bar with unified Month Filter Pill
        ShiftlyFrostedSubScreenTopBar(
            title = "Expenses",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            trailing = {
                ExpenseMonthFilterPill(
                    selectedMonth = state.selectedMonth,
                    onOpenPicker = { showMonthYearPicker = true },
                    onClear = onClearMonthFilter
                )
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Borderless frosted glass floating bottom nav bar for + Add Expense
        ShiftlyFrostedFloatingAddBar(
            label = "Add Expense",
            onClick = onOpenAddExpense,
            backdropState = backdropState,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }

    if (showMonthYearPicker) {
        ShiftlyMonthYearPickerSheet(
            selectedMonth = state.selectedMonth ?: YearMonth.now(),
            availableYears = state.availableYears,
            onSelectMonthYear = { year, month ->
                onSelectMonthYear(year, month)
                showMonthYearPicker = false
            },
            onClearFilter = if (state.selectedMonth != null) {
                onClearMonthFilter
            } else {
                null
            },
            onDismiss = { showMonthYearPicker = false }
        )
    }
}

@Composable
private fun ExpenseMonthFilterPill(
    selectedMonth: YearMonth?,
    onOpenPicker: () -> Unit,
    onClear: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val label = remember(selectedMonth, locale) {
        selectedMonth?.format(DateTimeFormatter.ofPattern("MMM yyyy", locale)) ?: "All months"
    }
    val isActive = selectedMonth != null

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(
                color = if (isActive) colors.azureContainer else colors.card,
                shape = CircleShape
            )
            .border(
                width = 0.5.dp,
                color = if (isActive) colors.azureAccent.copy(alpha = 0.35f) else colors.divider,
                shape = CircleShape
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    onOpenPicker()
                }
                .padding(start = 11.dp, end = if (isActive) 8.dp else 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = PhosphorIcons.CalendarToday,
                contentDescription = "Filter by month",
                tint = if (isActive) colors.textPrimary else colors.textSecondary,
                modifier = Modifier.size(13.5.dp)
            )
            AnimatedContent(
                targetState = label,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                },
                label = "expensesMonthFade"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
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
                    .background(colors.azureAccent.copy(alpha = 0.25f))
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onClear()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.Close,
                    contentDescription = "Clear month filter",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpenseSearchPill(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .shiftlyLightCardElevation(CircleShape)
            .clip(CircleShape)
            .background(colors.card, CircleShape)
            .border(
                width = if (isFocused) 1.dp else 0.5.dp,
                color = if (isFocused) colors.azureAccent.copy(alpha = 0.65f) else colors.divider,
                shape = CircleShape
            )
            .padding(start = 15.dp, end = if (query.isNotEmpty()) 6.dp else 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = PhosphorIcons.Search,
            contentDescription = null,
            tint = if (isFocused) colors.textPrimary else colors.textMuted,
            modifier = Modifier.size(17.dp)
        )
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            cursorBrush = SolidColor(colors.azureAccent),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontSize = 14.sp,
                color = colors.textPrimary
            ),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 14.sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1
                        )
                    }
                    inner()
                }
            },
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { isFocused = it.isFocused }
        )
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onQueryChange("")
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.Close,
                    contentDescription = "Clear search",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpenseMonthSection(
    monthLabel: String,
    itemCount: Int,
    monthTotal: Double,
    currencySymbol: String,
    balancesHidden: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val cardShape = RoundedCornerShape(22.dp)
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduceMotion) tween(0) else ShiftlyMotion.snappyControlSpring(),
        label = "expenseMonthChevron"
    )
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button
                ) {
                    haptics.lightTick()
                    onToggle()
                }
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$itemCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ).tabular(),
                        color = colors.textSecondary
                    )
                }
                Icon(
                    imageVector = PhosphorIcons.ArrowDown,
                    contentDescription = if (expanded) "Collapse $monthLabel" else "Expand $monthLabel",
                    tint = colors.textMuted,
                    modifier = Modifier
                        .size(15.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }

            Text(
                text = if (balancesHidden) {
                    "$cleanSymbol ••••"
                } else {
                    formatHomeCurrency(cleanSymbol, monthTotal, showMinus = monthTotal > 0.004)
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ).tabular(),
                color = if (balancesHidden) colors.textMuted else colors.coralTextOnSurface
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = ShiftlyMotion.expandEnter(reduceMotion),
            exit = ShiftlyMotion.shrinkExit(reduceMotion)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shiftlyLightCardElevation(shape = cardShape)
                    .clip(cardShape)
                    .background(colors.card, cardShape)
                    .border(0.5.dp, colors.divider, cardShape)
            ) {
                content()
            }
        }
    }
}

// =============================================================================
// High-Fidelity Previews
// =============================================================================

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "1. Expenses List")
@Composable
private fun ExpenseListPreview() {
    val today = LocalDate.of(2026, 5, 16)
    val sampleExpenses = listOf(
        ExpenseEntity(
            id = 1L,
            title = "Split: Group Dinner",
            amount = 300.0,
            category = "Split Bill",
            dateEpochDay = today.toEpochDay(),
            linkedSplitBillId = 10L,
            walletName = "GCash"
        ),
        ExpenseEntity(
            id = 2L,
            title = "Tapsilog & Iced Coffee",
            amount = 145.0,
            category = "Food",
            dateEpochDay = today.toEpochDay(),
            walletName = "Cash In Hand"
        )
    )
    val state = ExpenseUiState(
        currencySymbol = "₱",
        selectedMonth = YearMonth.of(2026, 5),
        selectedCategory = "All",
        monthlyTotal = 445.0,
        categoryBreakdown = listOf(
            CategorySpendSummary("Split Bill", 300.0, 0.67f),
            CategorySpendSummary("Food", 145.0, 0.33f)
        ),
        filteredExpenses = sampleExpenses,
        totalReceiptCount = 0
    )

    ShiftlyTheme {
        ShiftlyBlueGradientBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                ExpenseScreenContent(
                    state = state,
                    onSelectCategory = {},
                    onViewReceipt = {},
                    onDeleteExpense = {}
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

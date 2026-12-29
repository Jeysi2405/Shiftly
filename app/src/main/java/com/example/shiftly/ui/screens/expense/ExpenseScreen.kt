package com.example.shiftly.ui.screens.expense

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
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
        AddExpenseBottomSheet(
            currencySymbol = state.currencySymbol,
            availableCategories = state.availableCategories,
            walletOptions = walletOptions,
            onAddWallet = onOpenWallets,
            onAddCustomCategory = { name ->
                viewModel.addCustomCategory(name) { added ->
                    if (added) onShowMessage("Added category \"$name\"")
                }
            },
            onDeleteCustomCategory = { name ->
                viewModel.removeCustomCategory(name)
                onShowMessage("Removed category \"$name\"")
            },
            editingExpense = existing,
            onDelete = {
                editingExpense = null
                pendingDeleteExpense = existing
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
                onShowMessage("Expense updated")
            }
        )
    }

    pendingDeleteExpense?.let { expenseToDelete ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete expense?",
            message = "Delete \"${expenseToDelete.title}\"?",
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
                .shiftlyFrostedBackdropSource(backdropState)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentPadding = PaddingValues(
                    top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 10.dp,
                    bottom = navBarBottomPadding + ShiftlyFrostedFloatingBarBottomClearance
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Search bar + category filter chips (matching Activity screen)
                item(key = "search_and_filters", contentType = "search_and_filters") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 46.dp)
                                .shiftlyLightCardElevation(ShiftlyShapes.Control)
                                .clip(ShiftlyShapes.Control)
                                .background(colors.card, ShiftlyShapes.Control)
                                .padding(start = 14.dp, end = if (searchQuery.isNotEmpty()) 4.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Search,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(17.dp)
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search expenses...",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 14.sp
                                        ),
                                        color = colors.textMuted,
                                        maxLines = 1
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    cursorBrush = SolidColor(colors.azureAccent),
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 14.sp,
                                        color = colors.textPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        haptics.lightTick()
                                        onSearchQueryChange("")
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

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            state.filterCategories.forEach { category ->
                                val isSelected = state.selectedCategory.equals(category, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 38.dp)
                                        .clip(ShiftlyShapes.Chip)
                                        .background(
                                            color = if (isSelected) colors.azurePrimary else colors.card,
                                            shape = ShiftlyShapes.Chip
                                        )
                                        .shiftlyPressClickable(role = Role.Tab) {
                                            haptics.lightTick()
                                            onSelectCategory(category)
                                        }
                                        .semantics(mergeDescendants = true) { selected = isSelected }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = categoryDisplayLabel(category),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            fontSize = 13.sp
                                        ),
                                        color = if (isSelected) colors.onAccent else colors.textSecondary,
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
                                    fadeInSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeOutSpec()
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
                        val reduceMotionExp = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                        var isMonthExpanded by androidx.compose.runtime.saveable.rememberSaveable(group.monthKey.toString()) {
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
                                countAtEnd = true,
                                expanded = isMonthExpanded,
                                onToggle = { isMonthExpanded = !isMonthExpanded }
                            )

                            androidx.compose.animation.AnimatedVisibility(
                                visible = isMonthExpanded,
                                enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionExp),
                                exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionExp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shiftlyCard(ShiftlyShapes.Card, withOutline = false)
                                ) {
                                    group.items.forEachIndexed { idx, expense ->
                                        ShiftlySwipeActionRow(
                                            shape = ShiftlyShapes.Control,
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

        // Frosted glass top bar matching Activity screen
        ShiftlyFrostedSubScreenTopBar(
            title = "Expenses",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            trailing = {
                val selectedMonth = state.selectedMonth
                if (selectedMonth == null) {
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            showMonthYearPicker = true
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
                    val monthChipLabel = remember(selectedMonth, locale) {
                        selectedMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    showMonthYearPicker = true
                                }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.CalendarToday,
                                contentDescription = "Select month",
                                tint = colors.azureAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            AnimatedContent(
                                targetState = monthChipLabel,
                                transitionSpec = {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                },
                                label = "expensesMonthFade"
                            ) { labelText ->
                                Text(
                                    text = labelText,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.card, CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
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

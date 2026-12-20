package com.example.shiftly.ui.screens.expense

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.shiftly.ui.components.ShiftlyMonthYearFilterBar
import com.example.shiftly.ui.components.ShiftlySectionHeader
import com.example.shiftly.ui.components.ShiftlySheetDragHandle
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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
        onSelectMonth = { viewModel.selectMonth(it) },
        onSelectYear = { viewModel.selectYear(it) },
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
        AddExpenseBottomSheet(
            currencySymbol = state.currencySymbol,
            availableCategories = state.availableCategories,
            walletOptions = walletOptions,
            onAddWallet = onOpenWallets,
            editingExpense = null,
            onDismiss = { showAddExpenseSheet = false },
            onSaveExpense = { title, amount, category, date, time, receiptPath, walletName ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                val createdMillis = date.atTime(time)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
                viewModel.addExpense(
                    title = title,
                    amount = amount,
                    category = category,
                    date = date,
                    receiptImagePath = receiptPath,
                    createdAtMillis = createdMillis,
                    walletName = walletName
                )
                onShowMessage("Expense logged")
            }
        )
    }

    editingExpense?.let { existing ->
        AddExpenseBottomSheet(
            currencySymbol = state.currencySymbol,
            availableCategories = state.availableCategories,
            walletOptions = walletOptions,
            onAddWallet = onOpenWallets,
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
    onSelectMonth: (Int) -> Unit = {},
    onSelectYear: (Int) -> Unit = {},
    onSwipeDeleteExpense: (ExpenseEntity) -> Unit = onDeleteExpense,
    balancesHidden: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val itemDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    var showCategoryPickerSheet by remember { mutableStateOf(false) }

    val displayedExpenses = remember(state.filteredExpenses, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            state.filteredExpenses
        } else {
            state.filteredExpenses.filter { e ->
                e.title.contains(q, ignoreCase = true) ||
                    e.category.contains(q, ignoreCase = true) ||
                    e.walletName.contains(q, ignoreCase = true)
            }
        }
    }

    val listTitle = remember(state.selectedCategory) {
        if (state.selectedCategory == "All") {
            "Expense history"
        } else {
            "${categoryDisplayLabel(state.selectedCategory)} expenses"
        }
    }

    val showTopFade by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }
    val topFadeAlpha by animateFloatAsState(
        targetValue = if (showTopFade) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "expenseTopFadeAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Expenses",
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                        .clip(CircleShape)
                        .background(colors.azureAccent.copy(alpha = 0.14f), CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            onOpenAddExpense()
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = colors.azureAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "New",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.azureAccent
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "month_filter", contentType = "month_filter") {
                    ShiftlyMonthYearFilterBar(
                        selectedMonth = state.selectedMonth,
                        availableYears = state.availableYears,
                        onSelectMonth = onSelectMonth,
                        onSelectYear = onSelectYear,
                        trailingSelectorLabel = categoryDisplayLabel(state.selectedCategory),
                        onTrailingSelectorClick = { showCategoryPickerSheet = true },
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
                    )
                }

                item(key = "expense_summary", contentType = "summary") {
                    Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp)) {
                        ExpenseSummaryCard(
                            monthlyTotal = state.monthlyTotal,
                            expenseCount = state.filteredExpenses.size,
                            totalReceiptCount = state.totalReceiptCount,
                            categoryBreakdown = state.categoryBreakdown,
                            currencySymbol = state.currencySymbol,
                            selectedMonth = state.selectedMonth,
                            selectedCategory = state.selectedCategory,
                            balancesHidden = balancesHidden,
                            onSelectCategory = onSelectCategory
                        )
                    }
                }

                // Flat borderless search bar
                item(key = "expense_search", contentType = "search") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.inputSurface, RoundedCornerShape(14.dp))
                            .padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search expenses, categories, or wallets...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = TikTokSansFontFamily,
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
                                    fontFamily = TikTokSansFontFamily,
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
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(12.dp))
                        }
                    }
                }

                item(key = "sheet_header", contentType = "sheet_header") {
                    ShiftlySectionHeader(
                        title = listTitle,
                        count = displayedExpenses.size,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 2.dp)
                    )
                }

                if (displayedExpenses.isEmpty()) {
                    item(key = "sheet_empty", contentType = "sheet_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            ExpenseEmptyCard(
                                selectedCategory = state.selectedCategory,
                                selectedMonth = state.selectedMonth,
                                onAddExpense = onOpenAddExpense
                            )
                        }
                    }
                } else {
                    items(
                        items = displayedExpenses,
                        key = { expense -> "expense_${expense.id}" },
                        contentType = { "expense_item" }
                    ) { expense ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            ShiftlySwipeActionRow(
                                shape = RoundedCornerShape(16.dp),
                                endToStartAction = ShiftlySwipeAction(
                                    imageVector = Icons.Outlined.Delete,
                                    label = "Delete",
                                    backgroundColor = colors.coralBright,
                                    onTrigger = { onSwipeDeleteExpense(expense) }
                                )
                            ) {
                                ExpenseItemCard(
                                    expense = expense,
                                    currencySymbol = state.currencySymbol,
                                    onViewReceipt = onViewReceipt,
                                    onDelete = { onDeleteExpense(expense) },
                                    onClick = { onEditExpense(expense) },
                                    dateFormatter = itemDateFormatter,
                                    containerColor = colors.card,
                                    shape = RoundedCornerShape(16.dp),
                                    balancesHidden = balancesHidden
                                )
                            }
                        }
                    }
                }
            }

            // Scroll-aware top black fade
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(22.dp)
                    .graphicsLayer { alpha = topFadeAlpha }
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.background, Color.Transparent)
                        )
                    )
            )
        }
    }

    if (showCategoryPickerSheet) {
        CategoryPromptSheet(
            categoryOptions = state.filterCategories,
            selectedCategory = state.selectedCategory,
            onSelectCategory = { onSelectCategory(it) },
            onDismiss = { showCategoryPickerSheet = false }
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

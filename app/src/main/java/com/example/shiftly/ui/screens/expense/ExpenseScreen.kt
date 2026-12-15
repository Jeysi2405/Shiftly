package com.example.shiftly.ui.screens.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyMonthYearFilterBar
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySectionHeader
import com.example.shiftly.ui.components.ShiftlySheetDragHandle
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ExpenseScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (message: String, onUndo: () -> Unit, onDismissed: () -> Unit) -> Unit = { msg, _, onDismissed ->
        onShowMessage(msg)
        onDismissed()
    }
) {
    val viewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    var showAddExpenseSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var viewingReceiptExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var pendingDeleteExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    ExpenseScreenContent(
        state = state,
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
            availableWallets = state.availableWallets,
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
            availableWallets = state.availableWallets,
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
            title = "Delete Expense?",
            message = "Delete \"${expenseToDelete.title}\"?",
            onDismiss = { pendingDeleteExpense = null },
            onConfirm = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.deleteExpense(expenseToDelete)
                pendingDeleteExpense = null
                onShowMessage("Expense deleted")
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
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val itemDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    var showCategoryPickerSheet by remember { mutableStateOf(false) }
    val listTitle = remember(state.selectedCategory) {
        if (state.selectedCategory == "All") {
            "Expense History"
        } else {
            "${state.selectedCategory} Expenses"
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Expenses",
            onBack = onBack,
            trailing = {
                ShiftlySecondaryTextButton(
                    text = "New",
                    onClick = onOpenAddExpense,
                    leadingIcon = {
                        ShiftlyAnimatedIcon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.azureAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.Top
        ) {
            item(key = "month_filter", contentType = "month_filter") {
                ShiftlyMonthYearFilterBar(
                    selectedMonth = state.selectedMonth,
                    availableYears = state.availableYears,
                    onSelectMonth = onSelectMonth,
                    onSelectYear = onSelectYear,
                    trailingSelectorLabel = state.selectedCategory,
                    onTrailingSelectorClick = { showCategoryPickerSheet = true },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                )
            }

            item(key = "expense_summary", contentType = "summary") {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) {
                    ExpenseSummaryCard(
                        monthlyTotal = state.monthlyTotal,
                        expenseCount = state.filteredExpenses.size,
                        totalReceiptCount = state.totalReceiptCount,
                        categoryBreakdown = state.categoryBreakdown,
                        currencySymbol = state.currencySymbol,
                        selectedMonth = state.selectedMonth
                    )
                }
            }

            item(key = "sheet_header", contentType = "sheet_header") {
                ShiftlySectionHeader(
                    title = listTitle,
                    count = state.filteredExpenses.size,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                )
            }

            if (state.filteredExpenses.isEmpty()) {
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
                itemsIndexed(
                    items = state.filteredExpenses,
                    key = { _, expense -> "expense_${expense.id}" },
                    contentType = { _, _ -> "expense_item" }
                ) { idx, expense ->
                    val rowShape = when {
                        state.filteredExpenses.size == 1 -> ShiftlyShapes.Card
                        idx == 0 -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        idx == state.filteredExpenses.lastIndex -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                        else -> RectangleShape
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        ShiftlySwipeActionRow(
                            shape = rowShape,
                            endToStartAction = ShiftlySwipeAction(
                                imageVector = Icons.Outlined.Delete,
                                label = "Delete",
                                backgroundColor = colors.coralBright,
                                onTrigger = { onSwipeDeleteExpense(expense) }
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.card)
                            ) {
                                ExpenseItemCard(
                                    expense = expense,
                                    currencySymbol = state.currencySymbol,
                                    onViewReceipt = onViewReceipt,
                                    onDelete = { onDeleteExpense(expense) },
                                    onClick = { onEditExpense(expense) },
                                    dateFormatter = itemDateFormatter,
                                    containerColor = Color.Transparent,
                                    shape = RectangleShape
                                )
                                if (idx < state.filteredExpenses.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 54.dp),
                                        thickness = 1.dp,
                                        color = OledHairlineBorder
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCategoryPickerSheet) {
        ShiftlyBoldOptionPickerSheet(
            title = "Category",
            options = state.filterCategories,
            selectedOption = state.selectedCategory,
            optionLabel = { it },
            onSelect = { onSelectCategory(it) },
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
            linkedSplitBillId = 10L
        ),
        ExpenseEntity(
            id = 2L,
            title = "Tapsilog & Iced Coffee",
            amount = 145.0,
            category = "Food",
            dateEpochDay = today.toEpochDay()
        ),
        ExpenseEntity(
            id = 3L,
            title = "Jeepney & LRT Fare",
            amount = 58.0,
            category = "Transport",
            dateEpochDay = today.toEpochDay()
        ),
        ExpenseEntity(
            id = 4L,
            title = "Thesis Binding & Prints",
            amount = 180.0,
            category = "Supplies",
            dateEpochDay = today.minusDays(1).toEpochDay()
        )
    )
    val state = ExpenseUiState(
        currencySymbol = "₱",
        selectedMonth = YearMonth.of(2026, 5),
        selectedCategory = "All",
        monthlyTotal = 683.0,
        categoryBreakdown = listOf(
            CategorySpendSummary("Split Bill", 300.0, 0.44f),
            CategorySpendSummary("Supplies", 180.0, 0.26f),
            CategorySpendSummary("Food", 145.0, 0.21f),
            CategorySpendSummary("Transport", 58.0, 0.09f)
        ),
        filteredExpenses = sampleExpenses,
        totalReceiptCount = 1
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

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "2. Add Expense Sheet")
@Composable
private fun AddExpenseSheetPreview() {
    val today = LocalDate.of(2026, 5, 16)
    val emptyState = ExpenseUiState(
        currencySymbol = "₱",
        selectedMonth = YearMonth.of(2026, 5),
        selectedCategory = "All",
        monthlyTotal = 683.0
    )

    ShiftlyTheme {
        val colors = ShiftlyColors.current
        ShiftlyBlueGradientBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                ExpenseScreenContent(
                    state = emptyState,
                    onSelectCategory = {},
                    onViewReceipt = {},
                    onDeleteExpense = {}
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
                            AddExpenseSheetContent(
                                currencySymbol = "₱",
                                savedReceiptPath = null,
                                onReceiptChanged = {},
                                onDismiss = {},
                                onSaveExpense = { _, _, _, _, _, _, _ -> },
                                initialAmount = "145",
                                initialTitle = "Tapsilog & Iced Coffee",
                                initialCategory = "Food",
                                initialDate = today
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "3. Expenses Empty")
@Composable
private fun ExpenseEmptyPreview() {
    val state = ExpenseUiState(
        currencySymbol = "₱",
        selectedMonth = YearMonth.of(2026, 5)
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

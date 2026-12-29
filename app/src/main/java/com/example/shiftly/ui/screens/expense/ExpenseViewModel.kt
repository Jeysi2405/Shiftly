package com.example.shiftly.ui.screens.expense

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.utils.ExpenseCategoryCatalog
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class CategorySpendSummary(
    val category: String,
    val totalAmount: Double,
    val fraction: Float
)

@Immutable
data class ExpenseMonthGroup(
    val monthKey: YearMonth,
    val headerLabel: String,
    val items: List<ExpenseEntity>
)

@Immutable
data class ExpenseUiState(
    val currencySymbol: String = "₱",
    val selectedMonth: YearMonth? = null,
    val availableYears: List<Int> = ShiftlyFormatters.defaultSelectableYears(),
    val selectedCategory: String = "All",
    val availableCategories: List<String> = ExpenseViewModel.EXPENSE_CATEGORIES,
    val filterCategories: List<String> = ExpenseViewModel.FILTER_CATEGORIES,
    val customCategories: List<String> = emptyList(),
    val monthlyTotal: Double = 0.0,
    val categoryBreakdown: List<CategorySpendSummary> = emptyList(),
    val filteredExpenses: List<ExpenseEntity> = emptyList(),
    val totalExpenseCount: Int = 0,
    val monthGroups: List<ExpenseMonthGroup> = emptyList(),
    val totalReceiptCount: Int = 0,
    val availableWallets: List<String> = listOf("Cash", "GCash", "Maya", "Bank")
)

class ExpenseViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    companion object {
        val EXPENSE_CATEGORIES = listOf(
            "Food",
            "Transport",
            "Bills",
            "Supplies",
            "Savings",
            "Split Bill",
            "Other"
        )
        val FILTER_CATEGORIES = listOf("All") + EXPENSE_CATEGORIES

        fun filterExpensesByMonth(
            expenses: List<ExpenseEntity>,
            selectedMonth: YearMonth?
        ): List<ExpenseEntity> {
            if (selectedMonth == null) return expenses
            val startEpoch = selectedMonth.atDay(1).toEpochDay()
            val endEpoch = selectedMonth.atEndOfMonth().toEpochDay()
            return expenses.filter { it.dateEpochDay in startEpoch..endEpoch }
        }
    }

    private val _selectedCategory = MutableStateFlow("All")
    private val _selectedMonth = MutableStateFlow<YearMonth?>(null)

    val uiState: StateFlow<ExpenseUiState> = combine(
        repository.currencySymbol,
        repository.allExpenses,
        repository.allWallets,
        repository.settingsSnapshot,
        _selectedCategory,
        _selectedMonth
    ) { values ->
        val currency = values[0] as String
        @Suppress("UNCHECKED_CAST")
        val allExpenses = values[1] as List<ExpenseEntity>
        @Suppress("UNCHECKED_CAST")
        val wallets = (values[2] as List<com.example.shiftly.data.local.WalletEntity>)
            .map { it.name }
            .ifEmpty { listOf("Cash", "GCash", "Maya", "Bank") }
        val settings = values[3] as ShiftlySettingsSnapshot
        val selectedCategory = values[4] as String
        val selectedMonth = values[5] as YearMonth?
        val customCategories = settings.customExpenseCategories
        val hiddenDefaultCategories = settings.hiddenDefaultExpenseCategories
        val mergedCategories = ExpenseCategoryCatalog.mergedCategories(customCategories, hiddenDefaultCategories)
        val mergedFilters = ExpenseCategoryCatalog.mergedFilterCategories(customCategories, hiddenDefaultCategories)
        val effectiveSelectedCategory = if (
            selectedCategory == "All" ||
            mergedCategories.any { it.equals(selectedCategory, ignoreCase = true) }
        ) {
            selectedCategory
        } else {
            "All"
        }

        val periodExpenses = filterExpensesByMonth(allExpenses, selectedMonth)
        val periodTotal = periodExpenses.sumOf { it.amount }
        val dataYears = allExpenses.map { LocalDate.ofEpochDay(it.dateEpochDay).year }
        val years = (ShiftlyFormatters.defaultSelectableYears() + dataYears + listOfNotNull(selectedMonth?.year))
            .distinct()
            .sortedDescending()

        val breakdownDenominator = periodTotal.takeIf { it > 0.0 } ?: 1.0
        val categoryBreakdown = periodExpenses
            .groupBy { it.category }
            .map { (category, items) ->
                val sum = items.sumOf { it.amount }
                CategorySpendSummary(
                    category = category,
                    totalAmount = sum,
                    fraction = (sum / breakdownDenominator).toFloat().coerceIn(0f, 1f)
                )
            }
            .sortedByDescending { it.totalAmount }

        val filtered = (if (effectiveSelectedCategory == "All") {
            periodExpenses
        } else {
            periodExpenses.filter { it.category.equals(effectiveSelectedCategory, ignoreCase = true) }
        }).sortedWith(
            compareByDescending<ExpenseEntity> { it.dateEpochDay }
                .thenByDescending { it.createdAtMillis }
                .thenByDescending { it.id }
        )

        val locale = Locale.getDefault()
        val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", locale)
        val groupedEntries = filtered
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)) }
            .entries
            .sortedByDescending { it.key }
        val hasMultipleYears = groupedEntries.map { it.key.year }.distinct().size > 1
        val monthGroups = groupedEntries.map { (monthKey, monthItems) ->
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

        val receiptCount = periodExpenses.count { !it.receiptImagePath.isNullOrBlank() }

        ExpenseUiState(
            currencySymbol = currency,
            selectedMonth = selectedMonth,
            availableYears = years,
            selectedCategory = effectiveSelectedCategory,
            availableCategories = mergedCategories,
            filterCategories = mergedFilters,
            customCategories = customCategories,
            monthlyTotal = periodTotal,
            categoryBreakdown = categoryBreakdown,
            filteredExpenses = filtered,
            totalExpenseCount = allExpenses.size,
            monthGroups = monthGroups,
            totalReceiptCount = receiptCount,
            availableWallets = wallets
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExpenseUiState()
        )

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addCustomCategory(name: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            onDone(repository.addCustomExpenseCategory(name))
        }
    }

    fun removeCustomCategory(name: String) {
        viewModelScope.launch {
            repository.removeCustomExpenseCategory(name)
        }
    }

    fun selectMonth(monthValue: Int) {
        val current = _selectedMonth.value ?: YearMonth.now()
        _selectedMonth.value = YearMonth.of(current.year, monthValue.coerceIn(1, 12))
    }

    fun selectYear(year: Int) {
        val current = _selectedMonth.value ?: YearMonth.now()
        _selectedMonth.value = YearMonth.of(year, current.monthValue)
    }

    fun selectMonthYear(year: Int, monthValue: Int) {
        _selectedMonth.value = YearMonth.of(year, monthValue.coerceIn(1, 12))
    }

    fun clearMonthFilter() {
        _selectedMonth.value = null
    }

    fun clearFilters() {
        _selectedCategory.value = "All"
        _selectedMonth.value = null
    }

    fun addExpense(
        title: String,
        amount: Double,
        category: String,
        date: LocalDate,
        receiptImagePath: String?,
        createdAtMillis: Long = System.currentTimeMillis(),
        walletName: String = "Cash"
    ) {
        if (title.isBlank() || !amount.isFinite() || amount <= 0.0) return
        viewModelScope.launch {
            repository.insertExpense(
                ExpenseEntity(
                    title = title.trim(),
                    amount = amount,
                    category = category,
                    dateEpochDay = date.toEpochDay(),
                    receiptImagePath = receiptImagePath,
                    createdAtMillis = createdAtMillis,
                    walletName = walletName.trim().ifBlank { "Cash" }
                )
            )
        }
    }

    fun updateExpense(expense: ExpenseEntity) {
        if (expense.id <= 0L || expense.title.isBlank() || !expense.amount.isFinite() || expense.amount <= 0.0) return
        viewModelScope.launch {
            repository.updateExpense(
                expense.copy(title = expense.title.trim())
            )
        }
    }

    fun deleteExpense(expense: ExpenseEntity, deleteReceiptFile: Boolean = true) {
        viewModelScope.launch {
            repository.deleteExpense(expense, deleteReceiptFile = deleteReceiptFile)
        }
    }

    fun restoreExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.insertExpense(expense)
        }
    }

    fun cleanupReceiptFile(path: String?) {
        viewModelScope.launch {
            repository.deleteReceiptFile(path)
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExpenseViewModel(repository) as T
        }
    }
}

package com.example.shiftly.ui.screens.recurring

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.screens.loans.formatOrdinalDayOfMonth
import com.example.shiftly.utils.ExpenseCategoryCatalog
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class RecurringBillUiItem(
    val entity: RecurringBillEntity,
    val isPaidThisMonth: Boolean,
    val dueDayLabel: String,
    val nextDueDate: LocalDate,
    val nextDueDateLabel: String,
    val isDueSoonOrOverdue: Boolean
)

@Immutable
data class RecurringBillsUiState(
    val currencySymbol: String = "₱",
    val balancesHidden: Boolean = false,
    val currentMonthLabel: String = "",
    val monthlyTotal: Double = 0.0,
    val unpaidTotal: Double = 0.0,
    val paidCount: Int = 0,
    val unpaidCount: Int = 0,
    val unpaidBills: List<RecurringBillUiItem> = emptyList(),
    val paidBills: List<RecurringBillUiItem> = emptyList(),
    val availableCategories: List<String> = listOf(
        "Bills",
        "Rent",
        "Utilities",
        "Subscriptions",
        "Internet",
        "Food",
        "Transport",
        "Other"
    )
)

class RecurringBillsViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    val uiState: StateFlow<RecurringBillsUiState> = combine(
        repository.currencySymbol,
        repository.balancesHidden,
        repository.allRecurringBills,
        repository.allExpenses,
        repository.settingsSnapshot
    ) { currency, hidden, bills, expenses, settings ->
        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)
        val currentMonthKey = currentMonth.toString()
        val locale = Locale.getDefault()
        val dateFormatter = DateTimeFormatter.ofPattern("MMM d", locale)
        val monthLabel = today.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))

        val paidBillIdsFromExpenses = expenses
            .filter { exp ->
                val expDate = LocalDate.ofEpochDay(exp.dateEpochDay)
                exp.linkedRecurringBillId != null &&
                    expDate.year == currentMonth.year &&
                    expDate.monthValue == currentMonth.monthValue
            }
            .mapNotNull { it.linkedRecurringBillId }
            .toSet()

        val items = bills.map { bill ->
            val isPaid = bill.lastPaidMonthKey == currentMonthKey || bill.id in paidBillIdsFromExpenses
            val targetMonth = if (isPaid) currentMonth.plusMonths(1) else currentMonth
            val clampedDay = bill.dueDayOfMonth.coerceIn(1, targetMonth.lengthOfMonth())
            val nextDue = targetMonth.atDay(clampedDay)
            val daysUntil = nextDue.toEpochDay() - today.toEpochDay()
            RecurringBillUiItem(
                entity = bill,
                isPaidThisMonth = isPaid,
                dueDayLabel = formatOrdinalDayOfMonth(bill.dueDayOfMonth),
                nextDueDate = nextDue,
                nextDueDateLabel = nextDue.format(dateFormatter),
                isDueSoonOrOverdue = !isPaid && daysUntil <= 3L
            )
        }

        val unpaid = items.filter { !it.isPaidThisMonth }.sortedBy { it.entity.dueDayOfMonth }
        val paid = items.filter { it.isPaidThisMonth }.sortedBy { it.entity.dueDayOfMonth }
        val hiddenLower = ExpenseCategoryCatalog.sanitizeHiddenDefaultCategories(settings.hiddenDefaultExpenseCategories)
            .map { it.lowercase() }
            .toSet()
        val baseBillCategories = listOf("Bills", "Rent", "Utilities", "Subscriptions", "Internet", "Food", "Transport")
            .filterNot { it.lowercase() in hiddenLower }
        val mergedCategories = (baseBillCategories + ExpenseCategoryCatalog.sanitizeCustomCategories(settings.customExpenseCategories))
            .distinctBy { it.lowercase() } + "Other"

        RecurringBillsUiState(
            currencySymbol = currency,
            balancesHidden = hidden,
            currentMonthLabel = monthLabel,
            monthlyTotal = bills.sumOf { it.amount.coerceAtLeast(0.0) },
            unpaidTotal = unpaid.sumOf { it.entity.amount.coerceAtLeast(0.0) },
            paidCount = paid.size,
            unpaidCount = unpaid.size,
            unpaidBills = unpaid,
            paidBills = paid,
            availableCategories = mergedCategories
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RecurringBillsUiState()
        )

    fun saveBill(
        existing: RecurringBillEntity?,
        title: String,
        amount: Double,
        category: String,
        dueDayOfMonth: Int,
        note: String,
        onInserted: (Long) -> Unit = {}
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() || !amount.isFinite() || amount <= 0.0) return
        viewModelScope.launch {
            if (existing == null) {
                val id = repository.insertRecurringBill(
                    RecurringBillEntity(
                        title = cleanTitle,
                        amount = amount,
                        category = category.trim().ifBlank { "Bills" },
                        dueDayOfMonth = dueDayOfMonth.coerceIn(1, 31),
                        note = note.trim(),
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
                onInserted(id)
            } else {
                repository.updateRecurringBill(
                    existing.copy(
                        title = cleanTitle,
                        amount = amount,
                        category = category.trim().ifBlank { "Bills" },
                        dueDayOfMonth = dueDayOfMonth.coerceIn(1, 31),
                        note = note.trim()
                    )
                )
            }
        }
    }

    fun deleteBill(bill: RecurringBillEntity) {
        viewModelScope.launch {
            repository.deleteRecurringBill(bill)
        }
    }

    fun restoreBill(bill: RecurringBillEntity) {
        viewModelScope.launch {
            repository.insertRecurringBill(bill)
        }
    }

    fun deleteBillById(id: Long) {
        if (id <= 0L) return
        viewModelScope.launch {
            val target = uiState.value.let { s ->
                (s.unpaidBills + s.paidBills).firstOrNull { it.entity.id == id }?.entity
            }
            if (target != null) repository.deleteRecurringBill(target)
        }
    }

    fun markBillPaid(bill: RecurringBillEntity, walletName: String = "Cash In Hand") {
        viewModelScope.launch {
            repository.markRecurringBillPaid(bill, walletName = walletName)
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecurringBillsViewModel(repository) as T
        }
    }
}

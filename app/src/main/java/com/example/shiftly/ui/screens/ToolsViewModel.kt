package com.example.shiftly.ui.screens

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.actualIsCompleted
import com.example.shiftly.data.local.actualRemainingBalance
import com.example.shiftly.data.local.dueStatus
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.utils.SplitBillMath
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class ToolsUiState(
    val currencySymbol: String = "₱",
    val iouEntries: List<IouEntrySetting> = emptyList(),
    val currentMonthExpensesTotal: Double = 0.0,
    val currentMonthExpensesCount: Int = 0,
    val pendingSplitAmount: Double = 0.0,
    val pendingSplitBillCount: Int = 0,
    val unpaidUtangCount: Int = 0,
    val unpaidUtangTotal: Double = 0.0,
    val activeLoansCount: Int = 0,
    val activeLoansTotalRemaining: Double = 0.0,
    val overdueLoansCount: Int = 0,
    val recurringBillsCount: Int = 0,
    val recurringBillsUnpaidCount: Int = 0,
    val recurringBillsUnpaidTotal: Double = 0.0
)

class ToolsViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    val uiState: StateFlow<ToolsUiState> = combine(
        repository.currencySymbol,
        repository.iouEntries,
        repository.allExpenses,
        repository.allSplitBills,
        repository.allInstallmentLoans,
        repository.allRecurringBills
    ) { values ->
        val currency = values[0] as String
        @Suppress("UNCHECKED_CAST")
        val ious = values[1] as List<IouEntrySetting>
        @Suppress("UNCHECKED_CAST")
        val expenses = values[2] as List<ExpenseEntity>
        @Suppress("UNCHECKED_CAST")
        val splitBills = values[3] as List<SplitBillWithParticipants>
        @Suppress("UNCHECKED_CAST")
        val loans = values[4] as List<InstallmentLoanWithPayments>
        @Suppress("UNCHECKED_CAST")
        val recurringBills = values[5] as List<RecurringBillEntity>

        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)
        val currentMonthKey = currentMonth.toString()

        var monthExpTotal = 0.0
        var monthExpCount = 0
        val paidBillIds = HashSet<Long>()
        for (expense in expenses) {
            val expDate = LocalDate.ofEpochDay(expense.dateEpochDay)
            if (expDate.year == currentMonth.year && expDate.monthValue == currentMonth.monthValue) {
                monthExpTotal += expense.amount.coerceAtLeast(0.0)
                monthExpCount++
                expense.linkedRecurringBillId?.let { paidBillIds.add(it) }
            }
        }

        val splitSummary = SplitBillMath.summarizeFriendsOwed(splitBills)
        val unpaidIous = ious.filter { !it.isSettled }
        val activeLoans = loans.filter { !it.actualIsCompleted && it.actualRemainingBalance > 0.009 }
        val overdueLoans = activeLoans.count { it.loan.dueStatus(today) == LoanDueStatus.OVERDUE }
        val unpaidRecurring = recurringBills.filter { bill ->
            bill.lastPaidMonthKey != currentMonthKey && bill.id !in paidBillIds
        }

        ToolsUiState(
            currencySymbol = currency,
            iouEntries = ious,
            currentMonthExpensesTotal = monthExpTotal,
            currentMonthExpensesCount = monthExpCount,
            pendingSplitAmount = splitSummary.pendingFriendsAmount,
            pendingSplitBillCount = splitSummary.pendingBillCount,
            unpaidUtangCount = unpaidIous.size,
            unpaidUtangTotal = unpaidIous.sumOf { it.amount.coerceAtLeast(0.0) },
            activeLoansCount = activeLoans.size,
            activeLoansTotalRemaining = activeLoans.sumOf { it.actualRemainingBalance },
            overdueLoansCount = overdueLoans,
            recurringBillsCount = recurringBills.size,
            recurringBillsUnpaidCount = unpaidRecurring.size,
            recurringBillsUnpaidTotal = unpaidRecurring.sumOf { it.amount.coerceAtLeast(0.0) }
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ToolsUiState()
        )

    fun updateIouEntries(items: List<IouEntrySetting>) {
        viewModelScope.launch {
            repository.updateIouEntries(items)
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ToolsViewModel(repository) as T
        }
    }
}

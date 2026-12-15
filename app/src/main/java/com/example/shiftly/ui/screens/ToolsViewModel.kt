package com.example.shiftly.ui.screens

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.local.LoanDueStatus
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
    val overdueLoansCount: Int = 0
)

class ToolsViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    val uiState: StateFlow<ToolsUiState> = combine(
        repository.currencySymbol,
        repository.iouEntries,
        repository.allExpenses,
        repository.allSplitBills,
        repository.allInstallmentLoans
    ) { currency, ious, expenses, splitBills, loans ->
        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)

        var monthExpTotal = 0.0
        var monthExpCount = 0
        for (expense in expenses) {
            val expDate = LocalDate.ofEpochDay(expense.dateEpochDay)
            if (expDate.year == currentMonth.year && expDate.monthValue == currentMonth.monthValue) {
                monthExpTotal += expense.amount.coerceAtLeast(0.0)
                monthExpCount++
            }
        }

        val splitSummary = SplitBillMath.summarizeFriendsOwed(splitBills)
        val unpaidIous = ious.filter { !it.isSettled }
        val activeLoans = loans.filter { !it.actualIsCompleted && it.actualRemainingBalance > 0.009 }
        val overdueLoans = activeLoans.count { it.loan.dueStatus(today) == LoanDueStatus.OVERDUE }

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
            overdueLoansCount = overdueLoans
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

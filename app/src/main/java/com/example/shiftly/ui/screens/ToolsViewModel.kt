package com.example.shiftly.ui.screens

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.WalletEntity
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.data.local.actualIsCompleted
import com.example.shiftly.data.local.actualRemainingBalance
import com.example.shiftly.data.local.dueStatus
import com.example.shiftly.data.local.nextDueDate
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.SplitBillMath
import com.example.shiftly.utils.WageCalculator
import com.example.shiftly.utils.WalletBalanceCalculator
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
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
    val balancesHidden: Boolean = false,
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
    val nextLoanDueLabel: String = "",
    val recurringBillsCount: Int = 0,
    val recurringBillsUnpaidCount: Int = 0,
    val recurringBillsUnpaidTotal: Double = 0.0,
    val overdueBillsCount: Int = 0,
    val nextBillDueLabel: String = "",
    val ytdThirteenthAccrued: Double = 0.0,
    val currentCutoffPay: Double = 0.0,
    val currentCutoffDays: Int = 0,
    val currentCutoffHours: Double = 0.0,
    val totalWalletBalance: Double = 0.0,
    val walletsCount: Int = 0
)

class ToolsViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    private data class WalletsShiftsCards(
        val shifts: List<ShiftEntity>,
        val wallets: List<WalletEntity>,
        val transfers: List<WalletTransferEntity>,
        val bankCards: List<BankCardEntity>,
        val balancesHidden: Boolean,
        val settings: ShiftlySettingsSnapshot
    )

    private val flagsFlow = combine(
        repository.balancesHidden,
        repository.settingsSnapshot
    ) { hidden, settings ->
        hidden to settings
    }

    private val walletsAndShiftsFlow = combine(
        repository.allShifts,
        repository.allWallets,
        repository.allWalletTransfers,
        repository.allBankCards,
        flagsFlow
    ) { shifts, wallets, transfers, cards, (hidden, settings) ->
        WalletsShiftsCards(shifts, wallets, transfers, cards, hidden, settings)
    }

    val uiState: StateFlow<ToolsUiState> = combine(
        repository.currencySymbol,
        repository.iouEntries,
        repository.allExpenses,
        repository.allSplitBills,
        repository.allInstallmentLoans,
        repository.allRecurringBills,
        walletsAndShiftsFlow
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
        val extra = values[6] as WalletsShiftsCards
        val shifts = extra.shifts
        val wallets = extra.wallets
        val transfers = extra.transfers
        val bankCards = extra.bankCards

        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)
        val currentMonthKey = currentMonth.toString()
        val dueFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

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
        val unpaidIous = ious.filter { !it.isEffectivelySettled }
        val activeLoans = loans
            .filter { !it.actualIsCompleted && it.actualRemainingBalance > 0.009 }
            .sortedBy { it.loan.nextDueDate() }
        val overdueLoans = activeLoans.count { it.loan.dueStatus(today) == LoanDueStatus.OVERDUE }
        val nextLoanDueLabel = activeLoans.firstOrNull()?.let { entry ->
            val nextDue = entry.loan.nextDueDate()
            val daysUntil = ChronoUnit.DAYS.between(today, nextDue)
            when {
                daysUntil < 0L -> "Overdue ${nextDue.format(dueFormatter)}"
                daysUntil == 0L -> "Due today"
                daysUntil == 1L -> "Due tomorrow"
                else -> "Due ${nextDue.format(dueFormatter)}"
            }
        }.orEmpty()

        val unpaidRecurring = recurringBills
            .filter { bill -> bill.lastPaidMonthKey != currentMonthKey && bill.id !in paidBillIds }
            .sortedBy { bill -> bill.dueDayOfMonth.coerceIn(1, currentMonth.lengthOfMonth()) }
        var overdueBills = 0
        val nextBillDueLabel = unpaidRecurring.firstOrNull()?.let { bill ->
            val clampedDay = bill.dueDayOfMonth.coerceIn(1, currentMonth.lengthOfMonth())
            val dueDate = currentMonth.atDay(clampedDay)
            val daysUntil = ChronoUnit.DAYS.between(today, dueDate)
            if (daysUntil < 0L) overdueBills++
            when {
                daysUntil < 0L -> "Overdue ${dueDate.format(dueFormatter)}"
                daysUntil == 0L -> "Due today"
                daysUntil == 1L -> "Due tomorrow"
                else -> "Due ${dueDate.format(dueFormatter)}"
            }
        }.orEmpty()
        if (overdueBills == 0 && unpaidRecurring.isNotEmpty()) {
            overdueBills = unpaidRecurring.count { bill ->
                val d = bill.dueDayOfMonth.coerceIn(1, currentMonth.lengthOfMonth())
                ChronoUnit.DAYS.between(today, currentMonth.atDay(d)) < 0L
            }
        }

        val ytdShifts = shifts.filter { LocalDate.ofEpochDay(it.dateEpochDay).year == today.year }
        val ytdThirteenth = ytdShifts.sumOf { shift ->
            if (extra.settings.thirteenthMonthBasicPayOnly) {
                WageCalculator.computeBasicPayForShift(shift.durationMinutes, shift.lockedHourlyRate)
            } else {
                shift.totalEarned.coerceAtLeast(0.0)
            }
        } / 12.0

        val cutoffSummary = CutoffCalculator.summarizeCutoffShifts(
            shifts = shifts,
            referenceDate = today,
            schedule = extra.settings.cutoffSchedule,
            customFirstDay = extra.settings.customCutoffFirstDay,
            customSecondDay = extra.settings.customCutoffSecondDay
        )

        val allLoanPayments = loans.flatMap { it.payments }
        val walletSummary = WalletBalanceCalculator.compute(
            wallets = wallets,
            bankCards = bankCards,
            expenses = expenses,
            loanPayments = allLoanPayments,
            transfers = transfers
        )
        val totalWalletBalance = walletSummary.totalBalance
        val walletsCount = walletSummary.accounts.size

        ToolsUiState(
            currencySymbol = currency,
            balancesHidden = extra.balancesHidden,
            iouEntries = ious,
            currentMonthExpensesTotal = monthExpTotal,
            currentMonthExpensesCount = monthExpCount,
            pendingSplitAmount = splitSummary.pendingFriendsAmount,
            pendingSplitBillCount = splitSummary.pendingBillCount,
            unpaidUtangCount = unpaidIous.size,
            unpaidUtangTotal = unpaidIous.sumOf { it.remainingAmount },
            activeLoansCount = activeLoans.size,
            activeLoansTotalRemaining = activeLoans.sumOf { it.actualRemainingBalance },
            overdueLoansCount = overdueLoans,
            nextLoanDueLabel = nextLoanDueLabel,
            recurringBillsCount = recurringBills.size,
            recurringBillsUnpaidCount = unpaidRecurring.size,
            recurringBillsUnpaidTotal = unpaidRecurring.sumOf { it.amount.coerceAtLeast(0.0) },
            overdueBillsCount = overdueBills,
            nextBillDueLabel = nextBillDueLabel,
            ytdThirteenthAccrued = ytdThirteenth,
            currentCutoffPay = cutoffSummary.totalEarnings,
            currentCutoffDays = cutoffSummary.shiftDaysCount,
            currentCutoffHours = cutoffSummary.totalHours,
            totalWalletBalance = totalWalletBalance,
            walletsCount = walletsCount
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

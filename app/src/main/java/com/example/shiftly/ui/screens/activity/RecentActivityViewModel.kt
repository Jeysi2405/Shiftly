package com.example.shiftly.ui.screens.activity

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.actualRemainingBalance
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.screens.expense.ExpenseViewModel
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.ExpenseCategoryCatalog
import com.example.shiftly.utils.WageCalculator
import com.example.shiftly.utils.WalletBalanceCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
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

enum class ActivityFilterType(val label: String) {
    ALL("All"),
    SHIFTS("Shifts"),
    EXPENSES("Expenses"),
    LOANS("Loans")
}

@Immutable
sealed class RecentActivityItem {
    abstract val uniqueKey: String
    abstract val title: String
    abstract val amount: Double
    abstract val isInflow: Boolean
    abstract val sortEpochDay: Long
    abstract val sortTimestamp: Long
    abstract val dateLabel: String
    abstract val monthGroupKey: YearMonth
    abstract val monthGroupLabel: String
    abstract val metadataLine: String
    abstract val searchBlob: String

    @Immutable
    data class Shift(
        val entity: ShiftEntity,
        override val title: String,
        val timeRange: String,
        val durationLabel: String,
        val dayTypeLabel: String,
        override val amount: Double,
        override val sortEpochDay: Long,
        override val sortTimestamp: Long,
        override val dateLabel: String,
        override val monthGroupKey: YearMonth,
        override val monthGroupLabel: String,
        override val metadataLine: String,
        override val searchBlob: String
    ) : RecentActivityItem() {
        override val uniqueKey: String get() = "shift_${entity.id}"
        override val isInflow: Boolean get() = true
    }

    @Immutable
    data class Expense(
        val entity: ExpenseEntity,
        override val title: String,
        val category: String,
        val timeLabel: String,
        override val amount: Double,
        override val sortEpochDay: Long,
        override val sortTimestamp: Long,
        override val dateLabel: String,
        override val monthGroupKey: YearMonth,
        override val monthGroupLabel: String,
        override val metadataLine: String,
        override val searchBlob: String
    ) : RecentActivityItem() {
        override val uniqueKey: String get() = "expense_${entity.id}"
        override val isInflow: Boolean get() = false
    }

    @Immutable
    data class LoanPayment(
        val loan: InstallmentLoanEntity,
        val payment: LoanPaymentEntity,
        val loanRemainingBalance: Double = 0.0,
        override val title: String,
        val timeLabel: String,
        override val amount: Double,
        override val sortEpochDay: Long,
        override val sortTimestamp: Long,
        override val dateLabel: String,
        override val monthGroupKey: YearMonth,
        override val monthGroupLabel: String,
        override val metadataLine: String,
        override val searchBlob: String
    ) : RecentActivityItem() {
        override val uniqueKey: String get() = "loan_${payment.id}"
        override val isInflow: Boolean get() = false
    }
}

@Immutable
data class RecentActivityGroup(
    val monthKey: YearMonth,
    val headerLabel: String,
    val items: List<RecentActivityItem>,
    val inflowTotal: Double = 0.0,
    val outflowTotal: Double = 0.0,
    val netTotal: Double = 0.0
)

@Immutable
data class RecentActivityUiState(
    val currencySymbol: String = "₱",
    val balancesHidden: Boolean = false,
    val searchQuery: String = "",
    val selectedFilter: ActivityFilterType = ActivityFilterType.ALL,
    val selectedMonth: YearMonth? = null,
    val availableYears: List<Int> = emptyList(),
    val shiftTimePresets: List<ShiftTimePreset> = emptyList(),
    val loggedEpochDays: Set<Long> = emptySet(),
    val availableExpenseCategories: List<String> = ExpenseViewModel.EXPENSE_CATEGORIES,
    val totalCount: Int = 0,
    val filteredCount: Int = 0,
    val inflowTotal: Double = 0.0,
    val outflowTotal: Double = 0.0,
    val netTotal: Double = 0.0,
    val groups: List<RecentActivityGroup> = emptyList()
)

class RecentActivityViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedFilterFlow = MutableStateFlow(ActivityFilterType.ALL)
    private val selectedMonthFlow = MutableStateFlow<YearMonth?>(null)

    private val allItemsFlow = combine(
        repository.allShifts,
        repository.allExpenses,
        repository.allInstallmentLoans
    ) { shifts, expenses, installmentLoans ->
        val locale = Locale.getDefault()
        val zone = ZoneId.systemDefault()
        val currentYear = LocalDate.now().year
        val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d", locale)
        val fullDateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", locale)
        val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", locale)
        val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", locale)

        val dayHeaderFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", locale)

        val shiftItems = shifts.map { shift ->
            val localDate = LocalDate.ofEpochDay(shift.dateEpochDay)
            val dateLabel = localDate.format(
                if (localDate.year == currentYear) shortDateFormatter else fullDateFormatter
            )
            val startStr = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val endStr = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val hrs = shift.durationMinutes / 60
            val mins = shift.durationMinutes % 60
            val dur = if (hrs > 0 && mins > 0) "${hrs}h ${mins}m" else if (hrs > 0) "${hrs}h" else "${mins}m"
            val dayTypeLabel = runCatching { DayType.valueOf(shift.dayType).shortLabel }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: "Regular"
            val title = shift.overtimeNote.trim().ifBlank { "Duty shift" }
            val meta = "Shift"
            val ym = YearMonth.from(localDate)
            RecentActivityItem.Shift(
                entity = shift,
                title = title,
                timeRange = "$startStr to $endStr",
                durationLabel = dur,
                dayTypeLabel = dayTypeLabel,
                amount = shift.totalEarned,
                sortEpochDay = shift.dateEpochDay,
                sortTimestamp = shift.timeInMillis,
                dateLabel = dateLabel,
                monthGroupKey = ym,
                monthGroupLabel = localDate.format(dayHeaderFormatter),
                metadataLine = meta,
                searchBlob = "$title shift $dayTypeLabel $dateLabel $dur".lowercase(locale)
            )
        }

        val expenseItems = expenses.map { exp ->
            val localDate = LocalDate.ofEpochDay(exp.dateEpochDay)
            val dateLabel = localDate.format(
                if (localDate.year == currentYear) shortDateFormatter else fullDateFormatter
            )
            val createdMillis = exp.createdAtMillis.takeIf { it > 0L }
                ?: (exp.dateEpochDay * 86_400_000L + exp.id)
            val timeLabel = Instant.ofEpochMilli(createdMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val category = exp.category.trim().ifBlank { "Expense" }
            val walletLabel = WalletBalanceCalculator.displayWalletLabel(exp.walletName)
            val meta = category
            val ym = YearMonth.from(localDate)
            RecentActivityItem.Expense(
                entity = exp,
                title = exp.title,
                category = category,
                timeLabel = timeLabel,
                amount = exp.amount,
                sortEpochDay = exp.dateEpochDay,
                sortTimestamp = createdMillis,
                dateLabel = dateLabel,
                monthGroupKey = ym,
                monthGroupLabel = localDate.format(dayHeaderFormatter),
                metadataLine = meta,
                searchBlob = "${exp.title} $category $walletLabel expense $dateLabel".lowercase(locale)
            )
        }

        val loanPaymentItems = installmentLoans.flatMap { entry ->
            entry.payments.map { payment ->
                val zoned = Instant.ofEpochMilli(payment.datePaidMillis).atZone(zone)
                val paidDate = zoned.toLocalDate()
                val dateLabel = paidDate.format(
                    if (paidDate.year == currentYear) shortDateFormatter else fullDateFormatter
                )
                val timeLabel = zoned.toLocalTime().format(timeFormatter)
                val walletLabel = WalletBalanceCalculator.displayWalletLabel(payment.walletName)
                val ym = YearMonth.from(paidDate)
                RecentActivityItem.LoanPayment(
                    loan = entry.loan,
                    payment = payment,
                    loanRemainingBalance = entry.actualRemainingBalance,
                    title = entry.loan.gadgetName,
                    timeLabel = timeLabel,
                    amount = payment.amountPaid,
                    sortEpochDay = paidDate.toEpochDay(),
                    sortTimestamp = payment.datePaidMillis,
                    dateLabel = dateLabel,
                    monthGroupKey = ym,
                    monthGroupLabel = paidDate.format(dayHeaderFormatter),
                    metadataLine = "Loan payment",
                    searchBlob = "${entry.loan.gadgetName} $walletLabel loan payment $dateLabel".lowercase(locale)
                )
            }
        }

        (shiftItems + expenseItems + loanPaymentItems)
            .sortedWith(
                compareByDescending<RecentActivityItem> { it.sortEpochDay }
                    .thenByDescending { it.sortTimestamp }
            )
    }

    val uiState: StateFlow<RecentActivityUiState> = combine(
        combine(
            repository.currencySymbol,
            repository.balancesHidden,
            repository.settingsSnapshot
        ) { c, h, settings -> Triple(c, h, settings) },
        allItemsFlow,
        searchQueryFlow,
        selectedFilterFlow,
        selectedMonthFlow
    ) { (currency, balancesHidden, settings), items, query, filter, selectedMonth ->
        val filteredByMonth = if (selectedMonth == null) {
            items
        } else {
            items.filter { it.monthGroupKey == selectedMonth }
        }

        val filteredByType = when (filter) {
            ActivityFilterType.ALL -> filteredByMonth
            ActivityFilterType.SHIFTS -> filteredByMonth.filterIsInstance<RecentActivityItem.Shift>()
            ActivityFilterType.EXPENSES -> filteredByMonth.filterIsInstance<RecentActivityItem.Expense>()
            ActivityFilterType.LOANS -> filteredByMonth.filterIsInstance<RecentActivityItem.LoanPayment>()
        }

        val trimmedQuery = query.trim().lowercase(Locale.getDefault())
        val filtered = if (trimmedQuery.isEmpty()) {
            filteredByType
        } else {
            filteredByType.filter { it.searchBlob.contains(trimmedQuery) }
        }

        val currentYear = LocalDate.now().year
        val availableYears = (items.map { it.monthGroupKey.year } + listOf(currentYear, currentYear - 1, currentYear + 1))
            .distinct()
            .sortedDescending()

        val locale = Locale.getDefault()
        val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", locale)
        val groupedEntries = filtered
            .groupBy { it.monthGroupKey }
            .entries
            .sortedByDescending { it.key }
        val hasMultipleYears = groupedEntries.map { it.key.year }.distinct().size > 1
        val groups = groupedEntries.map { (monthKey, monthItems) ->
            val header = if (hasMultipleYears) {
                monthKey.format(monthYearFormatter)
            } else {
                monthKey.month.getDisplayName(TextStyle.FULL, locale)
            }
            var monthInflow = 0.0
            var monthOutflow = 0.0
            monthItems.forEach { item ->
                if (item.isInflow) {
                    monthInflow += item.amount
                } else {
                    monthOutflow += item.amount
                }
            }
            RecentActivityGroup(
                monthKey = monthKey,
                headerLabel = header,
                items = monthItems,
                inflowTotal = monthInflow,
                outflowTotal = monthOutflow,
                netTotal = monthInflow - monthOutflow
            )
        }

        var filteredInflow = 0.0
        var filteredOutflow = 0.0
        filtered.forEach { item ->
            if (item.isInflow) {
                filteredInflow += item.amount
            } else {
                filteredOutflow += item.amount
            }
        }

        val loggedDays = items
            .asSequence()
            .filterIsInstance<RecentActivityItem.Shift>()
            .map { it.entity.dateEpochDay }
            .toSet()

        RecentActivityUiState(
            currencySymbol = currency,
            balancesHidden = balancesHidden,
            searchQuery = query,
            selectedFilter = filter,
            selectedMonth = selectedMonth,
            availableYears = availableYears,
            shiftTimePresets = settings.shiftTimePresets,
            availableExpenseCategories = ExpenseCategoryCatalog.mergedCategories(
                customCategories = settings.customExpenseCategories,
                hiddenDefaultCategories = settings.hiddenDefaultExpenseCategories
            ),
            loggedEpochDays = loggedDays,
            totalCount = items.size,
            filteredCount = filtered.size,
            inflowTotal = filteredInflow,
            outflowTotal = filteredOutflow,
            netTotal = filteredInflow - filteredOutflow,
            groups = groups
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RecentActivityUiState()
        )

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectFilter(filter: ActivityFilterType) {
        selectedFilterFlow.value = filter
    }

    fun selectMonth(month: YearMonth?) {
        selectedMonthFlow.value = month
    }

    fun clearFilters() {
        searchQueryFlow.value = ""
        selectedFilterFlow.value = ActivityFilterType.ALL
        selectedMonthFlow.value = null
    }

    fun editShift(
        shift: ShiftEntity,
        date: LocalDate,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        dayType: DayType,
        overtimeNote: String,
        workdayCost: Double,
        breakMinutes: Int = shift.breakMinutes,
        onResult: (Boolean) -> Unit = {}
    ) {
        val epochDay = date.toEpochDay()
        val zone = ZoneId.systemDefault()
        val startDateTime = date.atTime(LocalTime.of(startHour, startMinute))
        var endDateTime = date.atTime(LocalTime.of(endHour, endMinute))
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }
        val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
        val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()
        val rawMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(1L)
        val safeBreak = breakMinutes.coerceIn(0, (rawMinutes - 1L).coerceAtLeast(0L).toInt())
        val paidMinutes = (rawMinutes - safeBreak).toInt().coerceAtLeast(1)
        val totalEarned = WageCalculator.calculateTotalEarned(
            startMillis = startMillis,
            endMillis = endMillis,
            hourlyRate = shift.lockedHourlyRate,
            dayTypeStr = dayType.name,
            breakMinutes = safeBreak
        ).totalEarned

        viewModelScope.launch {
            val updated = repository.updateShift(
                shift.copy(
                    dateEpochDay = epochDay,
                    timeInMillis = startMillis,
                    timeOutMillis = endMillis,
                    durationMinutes = paidMinutes,
                    totalEarned = totalEarned,
                    overtimeNote = overtimeNote.trim(),
                    dayType = dayType.name,
                    workdayCost = workdayCost.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    breakMinutes = safeBreak
                )
            )
            onResult(updated)
        }
    }

    fun updateExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun updateLoanPayment(payment: LoanPaymentEntity) {
        viewModelScope.launch {
            repository.updateLoanPayment(payment)
        }
    }

    fun deleteActivity(item: RecentActivityItem) {
        viewModelScope.launch {
            when (item) {
                is RecentActivityItem.Shift -> repository.deleteShift(item.entity)
                is RecentActivityItem.Expense -> repository.deleteExpense(item.entity)
                is RecentActivityItem.LoanPayment -> repository.deleteLoanPayment(item.loan, item.payment)
            }
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecentActivityViewModel(repository) as T
        }
    }
}

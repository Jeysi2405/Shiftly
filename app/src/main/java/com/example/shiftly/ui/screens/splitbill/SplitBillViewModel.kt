package com.example.shiftly.ui.screens.splitbill

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.SplitBillMath
import com.example.shiftly.utils.SplitMyPendingShare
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
data class SplitBillMonthGroup(
    val monthKey: YearMonth,
    val headerLabel: String,
    val items: List<SplitBillWithParticipants>
)

@Immutable
data class SplitBillUiState(
    val currencySymbol: String = "₱",
    val balancesHidden: Boolean = false,
    val selectedMonth: YearMonth? = null,
    val availableYears: List<Int> = ShiftlyFormatters.defaultSelectableYears(),
    val billsWithParticipants: List<SplitBillWithParticipants> = emptyList(),
    val monthGroups: List<SplitBillMonthGroup> = emptyList(),
    val totalBillsCount: Int = 0,
    val activeSplitBillCount: Int = 0,
    val totalPendingAmount: Double = 0.0,
    val paidParticipantsCount: Int = 0,
    val totalParticipantsCount: Int = 0,
    val myPendingShares: List<SplitMyPendingShare> = emptyList(),
    val defaultParticipantNames: List<String> = emptyList()
)

class SplitBillViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    companion object {
        fun filterBillsByMonth(
            bills: List<SplitBillWithParticipants>,
            selectedMonth: YearMonth?
        ): List<SplitBillWithParticipants> {
            if (selectedMonth == null) return bills
            val startEpoch = selectedMonth.atDay(1).toEpochDay()
            val endEpoch = selectedMonth.atEndOfMonth().toEpochDay()
            return bills.filter { it.bill.dateEpochDay in startEpoch..endEpoch }
        }
    }

    private val _selectedMonth = MutableStateFlow<YearMonth?>(null)

    val uiState: StateFlow<SplitBillUiState> = combine(
        repository.currencySymbol,
        repository.balancesHidden,
        repository.allSplitBills,
        repository.settingsSnapshot,
        _selectedMonth
    ) { currency, hidden, allBills, settings, selectedMonth ->
        val filteredBills = filterBillsByMonth(allBills, selectedMonth)
            .sortedWith(
                compareByDescending<SplitBillWithParticipants> { it.bill.dateEpochDay }
                    .thenByDescending { it.bill.id }
            )
        val mySummary = SplitBillMath.summarizeCurrentUserShares(filteredBills)
        val dataYears = allBills.map { LocalDate.ofEpochDay(it.bill.dateEpochDay).year }
        val years = (ShiftlyFormatters.defaultSelectableYears() + dataYears + listOfNotNull(selectedMonth?.year))
            .distinct()
            .sortedDescending()

        val locale = Locale.getDefault()
        val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", locale)
        val groupedEntries = filteredBills
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.bill.dateEpochDay)) }
            .entries
            .sortedByDescending { it.key }
        val hasMultipleYears = groupedEntries.map { it.key.year }.distinct().size > 1
        val monthGroups = groupedEntries.map { (monthKey, monthItems) ->
            val header = if (hasMultipleYears) {
                monthKey.format(monthYearFormatter)
            } else {
                monthKey.month.getDisplayName(TextStyle.FULL, locale)
            }
            SplitBillMonthGroup(
                monthKey = monthKey,
                headerLabel = header,
                items = monthItems
            )
        }

        SplitBillUiState(
            currencySymbol = currency,
            balancesHidden = hidden,
            selectedMonth = selectedMonth,
            availableYears = years,
            billsWithParticipants = filteredBills,
            monthGroups = monthGroups,
            totalBillsCount = filteredBills.size,
            activeSplitBillCount = mySummary.pendingShares.size,
            totalPendingAmount = mySummary.pendingAmount,
            paidParticipantsCount = mySummary.paidSharesCount,
            totalParticipantsCount = mySummary.totalSharesCount,
            myPendingShares = mySummary.pendingShares,
            defaultParticipantNames = settings.splitBillDefaultParticipants
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SplitBillUiState()
        )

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

    fun updateDefaultParticipantNames(names: List<String>) {
        viewModelScope.launch {
            repository.updateSplitBillDefaultParticipants(names)
        }
    }

    fun createSplitBill(
        rawTitle: String,
        totalAmount: Double,
        personCount: Int,
        participantNames: List<String> = emptyList(),
        customShares: List<Double> = emptyList(),
        participantPaidStates: List<Boolean> = emptyList(),
        alsoLogMyShareAsExpense: Boolean = false,
        walletName: String = "Cash In Hand"
    ) {
        val validCustom = customShares.size == personCount &&
            personCount >= 2 &&
            customShares.all { it.isFinite() && it > 0.0 }
        val resolvedTotal = if (validCustom) customShares.sum() else totalAmount
        if (resolvedTotal <= 0.0 || personCount < 2) return

        val cleanTitle = rawTitle.trim().ifBlank { "Group Bill" }
        val shares = if (validCustom) {
            customShares.map { ShiftlyFormatters.round2(it) }
        } else {
            SplitBillMath.distributeEqualShares(resolvedTotal, personCount)
        }
        val perPerson = shares.firstOrNull() ?: 0.0
        val todayEpoch = LocalDate.now().toEpochDay()

        val billEntity = SplitBillEntity(
            title = cleanTitle,
            totalAmount = ShiftlyFormatters.round2(resolvedTotal),
            personCount = personCount,
            perPersonAmount = perPerson,
            dateEpochDay = todayEpoch,
            isLoggedToExpense = false
        )

        val savedDefaults = uiState.value.defaultParticipantNames
        val participants = (0 until personCount).map { index ->
            val fallbackName = savedDefaults.getOrNull(index)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: if (index == 0) "You" else "Person ${index + 1}"
            val label = participantNames.getOrNull(index)?.trim().orEmpty().ifBlank { fallbackName }
            val isSelf = index == 0
            val isPaid = participantPaidStates.getOrElse(index) { false }
            SplitParticipantEntity(
                billId = 0L,
                personLabel = label,
                amountOwed = shares.getOrElse(index) { perPerson },
                hasPaid = isPaid,
                isCurrentUser = isSelf
            )
        }

        viewModelScope.launch {
            val insertedBillId = repository.createSplitBill(billEntity, participants)
            if (alsoLogMyShareAsExpense) {
                val myShare = shares.firstOrNull() ?: perPerson
                repository.logSplitShareAsExpense(
                    bill = billEntity.copy(id = insertedBillId),
                    shareAmount = myShare,
                    walletName = walletName
                )
            }
        }
    }

    fun updateSplitBill(
        existing: SplitBillWithParticipants,
        rawTitle: String,
        totalAmount: Double,
        personCount: Int,
        participantNames: List<String> = emptyList(),
        customShares: List<Double> = emptyList()
    ) {
        val validCustom = customShares.size == personCount &&
            personCount >= 2 &&
            customShares.all { it.isFinite() && it > 0.0 }
        val resolvedTotal = if (validCustom) customShares.sum() else totalAmount
        if (resolvedTotal <= 0.0 || personCount < 2) return

        val cleanTitle = rawTitle.trim().ifBlank { "Group Bill" }
        val shares = if (validCustom) {
            customShares.map { ShiftlyFormatters.round2(it) }
        } else {
            SplitBillMath.distributeEqualShares(resolvedTotal, personCount)
        }
        val perPerson = shares.firstOrNull() ?: 0.0

        val updatedBill = existing.bill.copy(
            title = cleanTitle,
            totalAmount = ShiftlyFormatters.round2(resolvedTotal),
            personCount = personCount,
            perPersonAmount = perPerson
        )

        val savedDefaults = uiState.value.defaultParticipantNames
        val previousParticipants = existing.participants
        val updatedParticipants = (0 until personCount).map { index ->
            val previous = previousParticipants.getOrNull(index)
            val fallbackName = previous?.personLabel?.trim()?.takeIf { it.isNotEmpty() }
                ?: savedDefaults.getOrNull(index)?.trim()?.takeIf { it.isNotEmpty() }
                ?: if (index == 0) "You" else "Person ${index + 1}"
            val label = participantNames.getOrNull(index)?.trim().orEmpty().ifBlank { fallbackName }
            val isSelf = index == 0
            SplitParticipantEntity(
                id = 0L,
                billId = existing.bill.id,
                personLabel = label,
                amountOwed = shares.getOrElse(index) { perPerson },
                hasPaid = previous?.hasPaid ?: false,
                isCurrentUser = isSelf
            )
        }

        viewModelScope.launch {
            repository.updateSplitBill(updatedBill, updatedParticipants)
        }
    }

    fun toggleParticipantPaid(
        bill: SplitBillEntity,
        participant: SplitParticipantEntity,
        walletName: String = "Cash In Hand"
    ) {
        val newPaid = !participant.hasPaid
        viewModelScope.launch {
            repository.toggleParticipantPaid(
                participantId = participant.id,
                hasPaid = newPaid
            )
            if (participant.isCurrentUser) {
                if (newPaid) {
                    repository.logSplitShareAsExpense(
                        bill = bill,
                        shareAmount = participant.amountOwed,
                        walletName = walletName
                    )
                } else {
                    repository.unlogSplitShareExpense(bill.id)
                }
            }
        }
    }

    fun renameParticipant(participantId: Long, newLabel: String) {
        val cleaned = newLabel.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateParticipantLabel(participantId, cleaned)
        }
    }

    fun deleteSplitBill(bill: SplitBillEntity, deleteLinkedExpense: Boolean = false) {
        viewModelScope.launch {
            repository.deleteSplitBill(bill, deleteLinkedExpense)
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SplitBillViewModel(repository) as T
        }
    }
}

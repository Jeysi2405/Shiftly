package com.example.shiftly.ui.screens

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.WalletEntity
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.actualIsCompleted
import com.example.shiftly.data.local.actualProgressFraction
import com.example.shiftly.data.local.actualRemainingBalance
import com.example.shiftly.data.local.dueStatus
import com.example.shiftly.data.local.monthlyPay
import com.example.shiftly.data.local.nextDueDate
import com.example.shiftly.data.local.paidMonthsClamped
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.utils.BackupFreshnessHelper
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.CutoffShiftSummary
import com.example.shiftly.utils.CutoffWindow
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.SplitBillMath
import com.example.shiftly.utils.WalletBalanceCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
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
data class HomeActiveLoanItem(
    val id: Long,
    val name: String,
    val remainingBalance: Double,
    val suggestedPayment: Double,
    val monthlyInstallment: Double = 0.0,
    val paidMonths: Int = 0,
    val totalMonths: Int = 0,
    val progressFraction: Float = 0f,
    val nextDueDateLabel: String,
    val nextDueEpochDay: Long,
    val dueStatus: LoanDueStatus,
    val hasPayments: Boolean = paidMonths > 0 || progressFraction > 0.0001f
)

internal fun List<InstallmentLoanWithPayments>.toHomeActiveLoanItems(
    today: LocalDate,
    monthDayFormatter: DateTimeFormatter
): List<HomeActiveLoanItem> = this
    .filter { !it.actualIsCompleted && it.actualRemainingBalance > 0.009 }
    .sortedWith(
        compareBy<InstallmentLoanWithPayments> { it.loan.nextDueDate() }
            .thenByDescending { it.loan.id }
    )
    .map { entry ->
        val remaining = entry.actualRemainingBalance
        val suggested = minOf(entry.loan.monthlyPay, remaining)
            .takeIf { it > 0.0 } ?: remaining
        val nextDue = entry.loan.nextDueDate()
        val daysUntil = ChronoUnit.DAYS.between(today, nextDue)
        val hasPayments = entry.payments.isNotEmpty() || entry.loan.paidMonthsClamped > 0
        val dueLabel = when {
            daysUntil < 0L -> "Overdue ${nextDue.format(monthDayFormatter)}"
            daysUntil == 0L -> "Due Today"
            daysUntil == 1L -> "Due Tomorrow"
            !hasPayments -> "Starts ${nextDue.format(monthDayFormatter)}"
            else -> "Due ${nextDue.format(monthDayFormatter)}"
        }
        HomeActiveLoanItem(
            id = entry.loan.id,
            name = entry.loan.gadgetName,
            remainingBalance = remaining,
            suggestedPayment = suggested,
            monthlyInstallment = entry.loan.monthlyPay,
            paidMonths = entry.loan.paidMonthsClamped,
            totalMonths = entry.loan.termsInMonths,
            progressFraction = entry.actualProgressFraction,
            nextDueDateLabel = dueLabel,
            nextDueEpochDay = nextDue.toEpochDay(),
            dueStatus = entry.loan.dueStatus(today),
            hasPayments = hasPayments
        )
    }

@Immutable
sealed class TimelineActivityItem {
    abstract val sortEpochDay: Long
    abstract val sortTimestamp: Long

    @Immutable
    data class ShiftActivity(
        val id: Long,
        val title: String,
        val timeRange: String,
        val durationLabel: String,
        val amount: Double,
        val epochDay: Long,
        val timestamp: Long,
        val dateLabel: String = "",
        val dayTypeLabel: String = "Regular"
    ) : TimelineActivityItem() {
        override val sortEpochDay: Long get() = epochDay
        override val sortTimestamp: Long get() = timestamp
    }

    @Immutable
    data class ExpenseActivity(
        val id: Long,
        val title: String,
        val category: String,
        val timeLabel: String,
        val amount: Double,
        val epochDay: Long,
        val timestamp: Long
    ) : TimelineActivityItem() {
        override val sortEpochDay: Long get() = epochDay
        override val sortTimestamp: Long get() = timestamp
    }

    @Immutable
    data class LoanPaymentActivity(
        val id: Long,
        val loanId: Long,
        val title: String,
        val timeLabel: String,
        val amount: Double,
        val epochDay: Long,
        val timestamp: Long
    ) : TimelineActivityItem() {
        override val sortEpochDay: Long get() = epochDay
        override val sortTimestamp: Long get() = timestamp
    }
}

@Immutable
data class HomeUpcomingBillItem(
    val id: Long,
    val title: String,
    val amount: Double,
    val dueLabel: String,
    val isOverdue: Boolean
)

@Immutable
data class HomeUiState(
    val currencySymbol: String = "₱",
    val cashFlowMonthLabel: String = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy")),
    val netCashFlow: Double = 0.0,
    val totalGain: Double = 0.0,
    val totalLoss: Double = 0.0,
    val balancesHidden: Boolean = false,
    val defaultHourlyRate: Double = 0.0,
    val dueSoonBill: HomeUpcomingBillItem? = null,
    val bankCards: List<BankCardEntity> = emptyList(),
    val bankCardLiveBalances: Map<Long, Double> = emptyMap(),
    val hasCardVaultPin: Boolean = false,
    val pendingSplitsOwed: Double = 0.0,
    val pendingSplitBillCount: Int = 0,
    val notifications: List<InAppNotificationItem> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val pendingHeadsUpNotification: InAppNotificationItem? = null,
    val cutoffSummary: CutoffShiftSummary = CutoffShiftSummary(
        window = CutoffWindow(
            startDate = LocalDate.now(),
            endDate = LocalDate.now(),
            isFirstCutoff = true,
            label = ""
        ),
        totalEarnings = 0.0,
        shiftDaysCount = 0,
        totalHours = 0.0
    ),
    val currentMonth: YearMonth = YearMonth.now(),
    val currentMonthShiftDays: Set<Int> = emptySet(),
    val activeLoans: List<HomeActiveLoanItem> = emptyList(),
    val timelineItems: List<TimelineActivityItem> = emptyList(),
    val backupNudgeSubtitle: String? = null
)

class HomeViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    private class CachedHomeFormatters(
        val locale: Locale,
        val timeFormatter: DateTimeFormatter,
        val paymentTimeFormatter: DateTimeFormatter,
        val monthDayFormatter: DateTimeFormatter
    )

    @Volatile
    private var cachedFormatters: CachedHomeFormatters? = null

    private fun formattersFor(locale: Locale): CachedHomeFormatters {
        val existing = cachedFormatters
        if (existing != null && existing.locale == locale) return existing
        return CachedHomeFormatters(
            locale = locale,
            timeFormatter = DateTimeFormatter.ofPattern("h:mm a", locale),
            paymentTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a", locale),
            monthDayFormatter = DateTimeFormatter.ofPattern("MMM d", locale)
        ).also { cachedFormatters = it }
    }

    private data class HomeExtraState(
        val settings: ShiftlySettingsSnapshot,
        val inbox: List<InAppNotificationItem>,
        val balancesHidden: Boolean,
        val defaultHourlyRate: Double,
        val recurringBills: List<RecurringBillEntity>,
        val bankCards: List<BankCardEntity>,
        val hasCardVaultPin: Boolean,
        val wallets: List<WalletEntity>,
        val walletTransfers: List<WalletTransferEntity>
    )

    private val walletLedgerFlow = combine(
        repository.allWallets,
        repository.allWalletTransfers
    ) { wallets, transfers ->
        wallets to transfers
    }

    private val cardAndPrivacyFlow = combine(
        repository.balancesHidden,
        repository.defaultHourlyRate,
        repository.allBankCards,
        repository.hasCardVaultPin,
        walletLedgerFlow
    ) { hidden, rate, cards, hasPin, ledger ->
        arrayOf(hidden, rate, cards, hasPin, ledger.first, ledger.second)
    }

    private val settingsAndInboxFlow = combine(
        repository.settingsSnapshot,
        repository.notificationInbox,
        repository.allRecurringBills,
        cardAndPrivacyFlow
    ) { settings, inbox, bills, extra ->
        @Suppress("UNCHECKED_CAST")
        HomeExtraState(
            settings = settings,
            inbox = inbox,
            balancesHidden = extra[0] as Boolean,
            defaultHourlyRate = extra[1] as Double,
            recurringBills = bills,
            bankCards = extra[2] as List<BankCardEntity>,
            hasCardVaultPin = extra[3] as Boolean,
            wallets = extra[4] as List<WalletEntity>,
            walletTransfers = extra[5] as List<WalletTransferEntity>
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        repository.currencySymbol,
        repository.allShifts,
        repository.allExpenses,
        repository.allSplitBills,
        repository.allInstallmentLoans,
        settingsAndInboxFlow
    ) { values ->
        val currency = values[0] as String
        @Suppress("UNCHECKED_CAST")
        val shifts = values[1] as List<ShiftEntity>
        @Suppress("UNCHECKED_CAST")
        val expenses = values[2] as List<ExpenseEntity>
        @Suppress("UNCHECKED_CAST")
        val splitBills = values[3] as List<SplitBillWithParticipants>
        @Suppress("UNCHECKED_CAST")
        val installmentLoans = values[4] as List<InstallmentLoanWithPayments>
        val extra = values[5] as HomeExtraState
        val settings = extra.settings
        val inboxItems = extra.inbox.map(::sanitizeNotificationItem)

        val today = LocalDate.now()
        val zone = ZoneId.systemDefault()
        val currentMonth = YearMonth.from(today)
        val currentMonthKey = currentMonth.toString()

        val totalGain = shifts.sumOf { it.totalEarned }
        val totalLoanPayments = installmentLoans.sumOf { entry ->
            entry.payments.sumOf { it.amountPaid.coerceAtLeast(0.0) }
        }
        val totalLoss = expenses.sumOf { it.amount } + totalLoanPayments
        val netCashFlow = totalGain - totalLoss

        val splitSummary = SplitBillMath.summarizeFriendsOwed(splitBills)
        val cutoffSummary = CutoffCalculator.summarizeCutoffShifts(
            shifts = shifts,
            referenceDate = today,
            schedule = settings.cutoffSchedule,
            customFirstDay = settings.customCutoffFirstDay,
            customSecondDay = settings.customCutoffSecondDay
        )

        val formatters = formattersFor(Locale.getDefault())
        val timeFormatter = formatters.timeFormatter
        val paymentTimeFormatter = formatters.paymentTimeFormatter
        val monthDayFormatter = formatters.monthDayFormatter
        val cashFlowMonthLabel = today.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

        val activeLoans = installmentLoans.toHomeActiveLoanItems(today, monthDayFormatter)

        val dueSoonBill = extra.recurringBills
            .filter { it.lastPaidMonthKey != currentMonthKey }
            .mapNotNull { bill ->
                val clampedDay = bill.dueDayOfMonth.coerceIn(1, currentMonth.lengthOfMonth())
                val dueDate = currentMonth.atDay(clampedDay)
                val daysUntil = ChronoUnit.DAYS.between(today, dueDate)
                if (daysUntil <= 7L) {
                    val label = when {
                        daysUntil < 0L -> "Overdue ${dueDate.format(monthDayFormatter)}"
                        daysUntil == 0L -> "Due today"
                        daysUntil == 1L -> "Due tomorrow"
                        else -> "Due ${dueDate.format(monthDayFormatter)}"
                    }
                    daysUntil to HomeUpcomingBillItem(
                        id = bill.id,
                        title = bill.title,
                        amount = bill.amount,
                        dueLabel = label,
                        isOverdue = daysUntil < 0L
                    )
                } else {
                    null
                }
            }
            .minByOrNull { it.first }
            ?.second

        val shiftItems = shifts.map { shift ->
            val startStr = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val endStr = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val dateLabel = LocalDate.ofEpochDay(shift.dateEpochDay).format(monthDayFormatter)
            val hrs = shift.durationMinutes / 60
            val mins = shift.durationMinutes % 60
            val dur = if (hrs > 0 && mins > 0) "${hrs}h ${mins}m" else if (hrs > 0) "${hrs}h" else "${mins}m"
            val dayTypeLabel = runCatching { DayType.valueOf(shift.dayType).shortLabel }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: "Regular"
            TimelineActivityItem.ShiftActivity(
                id = shift.id,
                title = shift.overtimeNote.trim().ifBlank { "Duty Shift" },
                timeRange = "$startStr to $endStr",
                durationLabel = dur,
                amount = shift.totalEarned,
                epochDay = shift.dateEpochDay,
                timestamp = shift.timeInMillis,
                dateLabel = dateLabel,
                dayTypeLabel = dayTypeLabel
            )
        }

        val expenseItems = expenses.map { exp ->
            val dateLabel = LocalDate.ofEpochDay(exp.dateEpochDay).format(monthDayFormatter)
            TimelineActivityItem.ExpenseActivity(
                id = exp.id,
                title = exp.title,
                category = exp.category,
                timeLabel = dateLabel,
                amount = exp.amount,
                epochDay = exp.dateEpochDay,
                timestamp = exp.createdAtMillis.takeIf { it > 0L } ?: (exp.dateEpochDay * 86_400_000L + exp.id)
            )
        }

        val loanPaymentItems = installmentLoans
            .flatMap { entry ->
                entry.payments.map { payment ->
                    val zoned = Instant.ofEpochMilli(payment.datePaidMillis).atZone(zone)
                    val paidDate = zoned.toLocalDate()
                    val dateStr = paidDate.format(monthDayFormatter)
                    val timeStr = zoned.toLocalTime().format(paymentTimeFormatter)
                    TimelineActivityItem.LoanPaymentActivity(
                        id = payment.id,
                        loanId = entry.loan.id,
                        title = entry.loan.gadgetName,
                        timeLabel = "$dateStr · $timeStr",
                        amount = payment.amountPaid,
                        epochDay = paidDate.toEpochDay(),
                        timestamp = payment.datePaidMillis
                    )
                }
            }
            .sortedByDescending { it.timestamp }

        val combinedTimeline = (shiftItems + expenseItems + loanPaymentItems)
            .sortedWith(compareByDescending<TimelineActivityItem> { it.sortEpochDay }.thenByDescending { it.sortTimestamp })

        val allLoanPayments = installmentLoans.flatMap { it.payments }
        val walletSummary = WalletBalanceCalculator.compute(
            wallets = extra.wallets,
            bankCards = extra.bankCards,
            expenses = expenses,
            loanPayments = allLoanPayments,
            transfers = extra.walletTransfers
        )

        val unreadCount = inboxItems.count { !it.isRead }
        val pendingToast = if (settings.notificationsEnabled) {
            inboxItems.firstOrNull { !it.isRead && !it.hasShownToast }
        } else {
            null
        }

        val backupFreshness = BackupFreshnessHelper.evaluate(
            lastBackupMillis = settings.lastBackupMillis,
            totalRecordsCount = shifts.size + expenses.size
        )

        val currentMonthShiftDays = shifts
            .asSequence()
            .map { LocalDate.ofEpochDay(it.dateEpochDay) }
            .filter { YearMonth.from(it) == currentMonth }
            .map { it.dayOfMonth }
            .toSet()

        HomeUiState(
            currencySymbol = currency,
            cashFlowMonthLabel = cashFlowMonthLabel,
            netCashFlow = netCashFlow,
            totalGain = totalGain,
            totalLoss = totalLoss,
            balancesHidden = extra.balancesHidden,
            defaultHourlyRate = extra.defaultHourlyRate,
            dueSoonBill = dueSoonBill,
            bankCards = extra.bankCards,
            bankCardLiveBalances = walletSummary.cardBalancesById,
            hasCardVaultPin = extra.hasCardVaultPin,
            pendingSplitsOwed = splitSummary.pendingFriendsAmount,
            pendingSplitBillCount = splitSummary.pendingBillCount,
            notifications = inboxItems,
            unreadNotificationCount = unreadCount,
            pendingHeadsUpNotification = pendingToast,
            cutoffSummary = cutoffSummary,
            currentMonth = currentMonth,
            currentMonthShiftDays = currentMonthShiftDays,
            activeLoans = activeLoans,
            timelineItems = combinedTimeline,
            backupNudgeSubtitle = if (backupFreshness.needsNudge) backupFreshness.subtitle else null
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    fun recordLoanPayment(
        loanId: Long,
        amountPaid: Double,
        datePaidMillis: Long,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val saved = repository.recordLoanPayment(
                loanId = loanId,
                amountPaid = amountPaid,
                datePaidMillis = datePaidMillis
            )
            onResult(saved)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markNotificationToastShown(id: String) {
        viewModelScope.launch {
            repository.markNotificationToastShown(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearNotificationInbox()
        }
    }

    fun dismissNotification(id: String) {
        viewModelScope.launch {
            repository.dismissNotification(id)
        }
    }

    fun restoreNotification(item: InAppNotificationItem) {
        viewModelScope.launch {
            repository.restoreNotification(item)
        }
    }

    fun toggleBalancesHidden(currentlyHidden: Boolean) {
        viewModelScope.launch {
            repository.setBalancesHidden(!currentlyHidden)
        }
    }

    fun saveBankCard(
        id: Long = 0L,
        bankName: String,
        balance: Double,
        cardholderName: String,
        plainCardNumber: String,
        plainCvv: String,
        plainValidThru: String,
        style: BankCardStyleSpec,
        existing: BankCardEntity? = null,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveBankCard(
                id = id,
                bankName = bankName,
                balance = balance,
                cardholderName = cardholderName,
                plainCardNumber = plainCardNumber,
                plainCvv = plainCvv,
                plainValidThru = plainValidThru,
                colorTheme = style.themeKey,
                styleMode = style.styleMode.key,
                primaryColorHex = style.primaryColorHex,
                secondaryColorHex = style.secondaryColorHex,
                gradientDirection = style.gradientDirection.key,
                cardFinish = style.cardFinish.key,
                textColorMode = style.textColorMode.key,
                existing = existing
            )
            onDone()
        }
    }

    fun deleteBankCard(card: BankCardEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteBankCard(card)
            onDone()
        }
    }

    fun restoreBankCard(card: BankCardEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.restoreBankCard(card)
            onDone()
        }
    }

    fun setCardVaultPin(pin: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.setCardVaultPin(pin)
            onDone()
        }
    }

    fun verifyCardVaultPin(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(repository.verifyCardVaultPin(pin))
        }
    }

    fun decryptCardDetails(card: BankCardEntity): Triple<String, String, String> = Triple(
        repository.decryptCardNumber(card),
        repository.decryptCardCvv(card),
        repository.decryptCardValidThru(card)
    )

    private fun sanitizeNotificationItem(item: InAppNotificationItem): InAppNotificationItem {
        val cleanTitle = item.title
            .replace(" \u2014 ", " ")
            .replace("\u2014", " ")
            .replace("\u2013", " ")
        val cleanMessage = item.message
            .replace(Regex("\\s+in (?:Shiftly|ShiftPay|Shifty)\\b", RegexOption.IGNORE_CASE), "")
            .replace(" \u2014 ", ". ")
            .replace("\u2014", " ")
            .replace("\u2013", " ")
            .replace("..", ".")
            .trim()
        return item.copy(title = cleanTitle, message = cleanMessage)
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}

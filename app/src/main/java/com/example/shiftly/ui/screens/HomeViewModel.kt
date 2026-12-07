package com.example.shiftly.ui.screens

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.AllowanceEntryEntity
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.ExtraIncomeEntity
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InstallmentLoanEntity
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
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.CutoffShiftSummary
import com.example.shiftly.utils.CutoffWindow
import com.example.shiftly.utils.SplitBillMath
import java.time.Instant
import java.time.LocalDate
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

fun greetingForHour(hourOfDay: Int): String {
    val normalized = ((hourOfDay % 24) + 24) % 24
    return when (normalized) {
        in 5..11 -> "Good morning,"
        in 12..17 -> "Good afternoon,"
        else -> "Good evening,"
    }
}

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
    val dueStatus: LoanDueStatus
)

@Immutable
data class HomeLatestShiftSummary(
    val title: String,
    val dateLabel: String,
    val timeRange: String,
    val durationLabel: String,
    val lockedHourlyRate: Double,
    val earned: Double
)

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
        val dateLabel: String = ""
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
        val timestamp: Long,
        val isSavings: Boolean = false
    ) : TimelineActivityItem() {
        override val sortEpochDay: Long get() = epochDay
        override val sortTimestamp: Long get() = timestamp
    }

    @Immutable
    data class ExtraIncomeActivity(
        val id: Long,
        val title: String,
        val timeLabel: String,
        val amount: Double,
        val epochDay: Long,
        val timestamp: Long,
        val subtitleTag: String = "Recurring"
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

fun TimelineActivityItem.matchesSearchQuery(
    query: String,
    locale: Locale = Locale.ENGLISH
): Boolean {
    val normalizedQuery = query.trim().lowercase(locale)
    if (normalizedQuery.isEmpty()) return true

    val activityDate = LocalDate.ofEpochDay(sortEpochDay)
    val shortDate = activityDate.format(DateTimeFormatter.ofPattern("MMM d", locale))
    val mediumDate = activityDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
    val fullDate = activityDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy", locale))
    val isoDate = activityDate.toString()

    val searchableText = buildString {
        append(shortDate).append(' ')
        append(mediumDate).append(' ')
        append(fullDate).append(' ')
        append(isoDate).append(' ')
        when (val item = this@matchesSearchQuery) {
            is TimelineActivityItem.ShiftActivity -> {
                append(item.title).append(' ')
                append(item.dateLabel).append(' ')
                append(item.timeRange).append(' ')
                append(item.durationLabel).append(' ')
                append("shift duty income")
            }

            is TimelineActivityItem.ExpenseActivity -> {
                append(item.title).append(' ')
                append(item.category).append(' ')
                append(item.timeLabel).append(' ')
                append("expense")
                if (item.isSavings || item.category.equals("Savings", ignoreCase = true)) {
                    append(" savings")
                }
            }

            is TimelineActivityItem.ExtraIncomeActivity -> {
                append(item.title).append(' ')
                append(item.subtitleTag).append(' ')
                append(item.timeLabel).append(' ')
                append("income extra income")
                if (item.subtitleTag.contains("saving", ignoreCase = true)) {
                    append(" savings")
                }
            }

            is TimelineActivityItem.LoanPaymentActivity -> {
                append(item.title).append(' ')
                append(item.timeLabel).append(' ')
                append("loan loan payment payment")
            }
        }
    }.lowercase(locale)

    if (searchableText.contains(normalizedQuery)) return true
    val tokens = normalizedQuery.split(Regex("\\s+")).filter { it.isNotEmpty() }
    return tokens.isNotEmpty() && tokens.all { token -> searchableText.contains(token) }
}

@Immutable
data class UpcomingBillBannerInfo(
    val billId: Long,
    val title: String,
    val amount: Double,
    val dueEpochDay: Long,
    val dueDateLabel: String
)

@Immutable
data class PaydayCutoffBannerInfo(
    val cutoffDayOfMonth: Int,
    val daysRemaining: Int,
    val estimatedEarnings: Double
)

@Immutable
data class HomeUiState(
    val userName: String = "",
    val currencySymbol: String = "₱",
    val hourlyRate: Double = 0.0,
    val netCashFlow: Double = 0.0,
    val totalGain: Double = 0.0,
    val totalLoss: Double = 0.0,
    val inflowCount: Int = 0,
    val outflowCount: Int = 0,
    val lockedHourlyRate: Double = 0.0,
    val latestShiftSummary: HomeLatestShiftSummary? = null,
    val pendingSplitsOwed: Double = 0.0,
    val pendingSplitBillCount: Int = 0,
    val notifications: List<InAppNotificationItem> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val pendingHeadsUpNotification: InAppNotificationItem? = null,
    val upcomingBillBanner: UpcomingBillBannerInfo? = null,
    val paydayCutoffBanner: PaydayCutoffBannerInfo? = null,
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
    val activeLoans: List<HomeActiveLoanItem> = emptyList(),
    val timelineItems: List<TimelineActivityItem> = emptyList()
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

    private data class CorePrefs(
        val userName: String,
        val currency: String,
        val rate: Double
    )

    private val corePrefsFlow = combine(
        repository.userName,
        repository.currencySymbol,
        repository.defaultHourlyRate
    ) { userName, currency, rate ->
        CorePrefs(
            userName = userName,
            currency = currency,
            rate = rate
        )
    }

    private val settingsAndInboxFlow = combine(
        repository.settingsSnapshot,
        repository.notificationInbox
    ) { settings, inbox ->
        settings to inbox
    }

    val uiState: StateFlow<HomeUiState> = combine(
        corePrefsFlow,
        repository.allShifts,
        repository.allExtraIncomes,
        repository.allExpenses,
        repository.allSplitBills,
        repository.allInstallmentLoans,
        repository.allAllowanceEntries,
        settingsAndInboxFlow,
        repository.allRecurringBills
    ) { values ->
        val prefs = values[0] as CorePrefs
        @Suppress("UNCHECKED_CAST")
        val shifts = values[1] as List<ShiftEntity>
        @Suppress("UNCHECKED_CAST")
        val extraIncomes = values[2] as List<ExtraIncomeEntity>
        @Suppress("UNCHECKED_CAST")
        val expenses = values[3] as List<ExpenseEntity>
        @Suppress("UNCHECKED_CAST")
        val splitBills = values[4] as List<SplitBillWithParticipants>
        @Suppress("UNCHECKED_CAST")
        val installmentLoans = values[5] as List<InstallmentLoanWithPayments>
        @Suppress("UNCHECKED_CAST")
        val allowanceEntries = values[6] as List<AllowanceEntryEntity>
        @Suppress("UNCHECKED_CAST")
        val settingsAndInbox = values[7] as Pair<ShiftlySettingsSnapshot, List<InAppNotificationItem>>
        @Suppress("UNCHECKED_CAST")
        val recurringBills = values[8] as List<RecurringBillEntity>
        val settings = settingsAndInbox.first
        val inboxItems = settingsAndInbox.second.map(::sanitizeNotificationItem)

        val today = LocalDate.now()
        val zone = ZoneId.systemDefault()

        // Exclude auto-credited Duties cutoff entries (cutoffKey != null) so shifts are never double-counted
        val manualAllowances = allowanceEntries.filter { it.cutoffKey.isNullOrBlank() }

        val totalGain = shifts.sumOf { it.totalEarned } +
            extraIncomes.sumOf { it.amount } +
            manualAllowances.sumOf { it.amount }
        // Exclude Savings transfers so savings deposits are never counted as a loss
        val nonSavingsExpenses = expenses.filterNot { it.isSavingsTransfer() }
        val totalLoanPayments = installmentLoans.sumOf { entry ->
            entry.payments.sumOf { it.amountPaid.coerceAtLeast(0.0) }
        }
        val totalLoss = nonSavingsExpenses.sumOf { it.amount } + totalLoanPayments
        val netCashFlow = totalGain - totalLoss
        val inflowCount = shifts.size + extraIncomes.size + manualAllowances.size
        val loanPaymentsCount = installmentLoans.sumOf { it.payments.size }
        val outflowCount = nonSavingsExpenses.size + loanPaymentsCount

        val splitSummary = SplitBillMath.summarizeFriendsOwed(splitBills)
        val pendingSplitsOwed = splitSummary.pendingFriendsAmount
        val pendingSplitBillCount = splitSummary.pendingBillCount

        val cutoffSummary = CutoffCalculator.summarizeCutoffShifts(
            shifts = shifts,
            referenceDate = today,
            config = settings.cutoffScheduleConfig()
        )

        val formatters = formattersFor(Locale.getDefault())
        val timeFormatter = formatters.timeFormatter
        val paymentTimeFormatter = formatters.paymentTimeFormatter
        val monthDayFormatter = formatters.monthDayFormatter

        val activeLoans = installmentLoans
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
                val dueLabel = when {
                    daysUntil < 0L -> "Overdue ${nextDue.format(monthDayFormatter)}"
                    daysUntil == 0L -> "Due Today"
                    daysUntil == 1L -> "Due Tomorrow"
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
                    dueStatus = entry.loan.dueStatus(today)
                )
            }

        val dueSoonBill = recurringBills
            .filter { it.isEnabled && it.dueEpochDay >= today.toEpochDay() && it.dueEpochDay <= today.toEpochDay() + 7 }
            .minByOrNull { it.dueEpochDay }
        val upcomingBillBanner = dueSoonBill?.let { bill ->
            val dueDays = (bill.dueEpochDay - today.toEpochDay()).toInt()
            val dueLabel = when (dueDays) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> LocalDate.ofEpochDay(bill.dueEpochDay).format(monthDayFormatter)
            }
            UpcomingBillBannerInfo(
                billId = bill.id,
                title = bill.title,
                amount = bill.amount,
                dueEpochDay = bill.dueEpochDay,
                dueDateLabel = dueLabel
            )
        }

        val cutoffEndDate = cutoffSummary.window.endDate
        val daysUntilCutoff = (cutoffEndDate.toEpochDay() - today.toEpochDay()).toInt()
        val paydayCutoffBanner = if (daysUntilCutoff in 0..5) {
            PaydayCutoffBannerInfo(
                cutoffDayOfMonth = cutoffEndDate.dayOfMonth,
                daysRemaining = daysUntilCutoff,
                estimatedEarnings = cutoffSummary.totalEarnings
            )
        } else {
            null
        }

        val latestShift = shifts.maxWithOrNull(
            compareBy<ShiftEntity> { it.dateEpochDay }.thenBy { it.timeInMillis }
        )
        val latestShiftSummary = latestShift?.let { shift ->
            val startStr = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val endStr = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val dateLabel = LocalDate.ofEpochDay(shift.dateEpochDay).format(monthDayFormatter)
            val hrs = shift.durationMinutes / 60
            val mins = shift.durationMinutes % 60
            val dur = if (hrs > 0 && mins > 0) "${hrs}h ${mins}m" else if (hrs > 0) "${hrs}h" else "${mins}m"
            HomeLatestShiftSummary(
                title = shift.overtimeNote.ifBlank { "Duty Shift" },
                dateLabel = dateLabel,
                timeRange = "$startStr to $endStr",
                durationLabel = dur,
                lockedHourlyRate = shift.lockedHourlyRate,
                earned = shift.totalEarned
            )
        }
        val lockedHourlyRate = latestShift?.lockedHourlyRate?.takeIf { it > 0.0 } ?: prefs.rate

        val shiftItems = shifts.map { shift ->
            val startStr = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val endStr = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime().format(timeFormatter)
            val dateLabel = LocalDate.ofEpochDay(shift.dateEpochDay).format(monthDayFormatter)
            val hrs = shift.durationMinutes / 60
            val mins = shift.durationMinutes % 60
            val dur = if (hrs > 0 && mins > 0) "${hrs}h ${mins}m" else if (hrs > 0) "${hrs}h" else "${mins}m"
            TimelineActivityItem.ShiftActivity(
                id = shift.id,
                title = shift.overtimeNote.ifBlank { "Duty Shift" },
                timeRange = "$startStr to $endStr",
                durationLabel = dur,
                amount = shift.totalEarned,
                epochDay = shift.dateEpochDay,
                timestamp = shift.timeInMillis,
                dateLabel = dateLabel
            )
        }

        val extraItems = extraIncomes.map { inc ->
            val dateLabel = LocalDate.ofEpochDay(inc.dateEpochDay).format(monthDayFormatter)
            TimelineActivityItem.ExtraIncomeActivity(
                id = inc.id,
                title = inc.title,
                timeLabel = dateLabel,
                amount = inc.amount,
                epochDay = inc.dateEpochDay,
                timestamp = inc.createdAtMillis.takeIf { it > 0L } ?: (inc.dateEpochDay * 86_400_000L + inc.id),
                subtitleTag = "Recurring"
            )
        }

        val manualAllowanceItems = manualAllowances.map { entry ->
            val dateLabel = LocalDate.ofEpochDay(entry.dateEpochDay).format(monthDayFormatter)
            TimelineActivityItem.ExtraIncomeActivity(
                id = entry.id,
                title = entry.title,
                timeLabel = dateLabel,
                amount = entry.amount,
                epochDay = entry.dateEpochDay,
                timestamp = entry.createdAtMillis.takeIf { it > 0L } ?: (entry.dateEpochDay * 86_400_000L + entry.id),
                subtitleTag = "Allowance"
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
                timestamp = exp.createdAtMillis.takeIf { it > 0L } ?: (exp.dateEpochDay * 86_400_000L + exp.id),
                isSavings = exp.isSavingsTransfer()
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

        val combinedTimeline = (shiftItems + extraItems + manualAllowanceItems + expenseItems + loanPaymentItems)
            .sortedWith(compareByDescending<TimelineActivityItem> { it.sortEpochDay }.thenByDescending { it.sortTimestamp })

        val unreadCount = inboxItems.count { !it.isRead }
        val pendingToast = if (settings.notificationsEnabled) {
            inboxItems.firstOrNull { !it.isRead && !it.hasShownToast }
        } else {
            null
        }

        HomeUiState(
            userName = prefs.userName,
            currencySymbol = prefs.currency,
            hourlyRate = prefs.rate,
            netCashFlow = netCashFlow,
            totalGain = totalGain,
            totalLoss = totalLoss,
            inflowCount = inflowCount,
            outflowCount = outflowCount,
            lockedHourlyRate = lockedHourlyRate,
            latestShiftSummary = latestShiftSummary,
            pendingSplitsOwed = pendingSplitsOwed,
            pendingSplitBillCount = pendingSplitBillCount,
            notifications = inboxItems,
            unreadNotificationCount = unreadCount,
            pendingHeadsUpNotification = pendingToast,
            upcomingBillBanner = upcomingBillBanner,
            paydayCutoffBanner = paydayCutoffBanner,
            cutoffSummary = cutoffSummary,
            activeLoans = activeLoans,
            timelineItems = combinedTimeline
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

    fun addInstallmentLoan(loan: InstallmentLoanEntity) {
        viewModelScope.launch {
            repository.addOrUpdateInstallmentLoan(loan)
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

    private fun ExpenseEntity.isSavingsTransfer(): Boolean {
        if (linkedSavingsDepositId != null) return true
        val normalized = category.trim()
        return normalized.equals("Savings", ignoreCase = true) ||
            normalized.equals("Savings Goal", ignoreCase = true)
    }

    private fun sanitizeNotificationItem(item: InAppNotificationItem): InAppNotificationItem {
        val cleanTitle = if (item.title.equals("Log Saving Reminder", ignoreCase = true)) {
            "Savings Reminder"
        } else {
            item.title
                .replace(" \u2014 ", " ")
                .replace("\u2014", " ")
                .replace("\u2013", " ")
        }
        val cleanMessage = item.message
            .replace(Regex("\\s+in Shiftly\\b", RegexOption.IGNORE_CASE), "")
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

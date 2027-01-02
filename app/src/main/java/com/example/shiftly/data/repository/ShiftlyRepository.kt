package com.example.shiftly.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import com.example.shiftly.data.backup.BackupBankCardRecord
import com.example.shiftly.data.backup.BackupBankCardStyle
import com.example.shiftly.data.backup.BackupCodec
import com.example.shiftly.data.backup.BackupExpenseRecord
import com.example.shiftly.data.backup.BackupInstallmentLoan
import com.example.shiftly.data.backup.BackupPayload
import com.example.shiftly.data.backup.BackupSplitBill
import com.example.shiftly.data.backup.CsvExportKind
import com.example.shiftly.data.backup.CsvExportPreview
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.CardCrypto
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.PaydayAutoSplitRule
import com.example.shiftly.data.local.ReceiptStorageHelper
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.local.ScheduledRepeatShift
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.ShiftlyDatabase
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.data.local.UserPreferencesManager
import com.example.shiftly.data.local.WalletEntity
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.data.local.actualIsCompleted
import com.example.shiftly.data.local.daysUntilNextDue
import com.example.shiftly.data.local.finalPrice
import com.example.shiftly.data.local.monthlyPay
import com.example.shiftly.data.local.normalizedOrNull
import com.example.shiftly.data.local.paidMonthsClamped
import com.example.shiftly.data.local.toInstallmentLoanEntity
import com.example.shiftly.notifications.ShiftlyNotificationHelper
import com.example.shiftly.utils.CutoffSchedule
import com.example.shiftly.utils.RecurringEngine
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.SplitBillMath
import com.example.shiftly.widget.ShiftlyWidgetUpdater
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class ShiftlyRepository(context: Context) {
    private val appContext: Context = context.applicationContext ?: context
    private val db = ShiftlyDatabase.getInstance(appContext)
    private val shiftDao = db.shiftDao()
    private val expenseDao = db.expenseDao()
    private val splitBillDao = db.splitBillDao()
    private val installmentLoanDao = db.installmentLoanDao()
    private val recurringBillDao = db.recurringBillDao()
    private val walletDao = db.walletDao()
    private val bankCardDao = db.bankCardDao()
    private val prefs = UserPreferencesManager(appContext)
    private val notificationMutex = Mutex()
    private val installmentLoanMutex = Mutex()

    private fun notifyWidgets() {
        ShiftlyWidgetUpdater.requestUpdate(appContext)
    }

    // Preferences
    val defaultHourlyRate: Flow<Double> = prefs.defaultHourlyRate
    val minimumWagePerDay: Flow<Double> = prefs.minimumWagePerDay
    val currencySymbol: Flow<String> = prefs.currencySymbol
    val hasCompletedOnboarding: Flow<Boolean> = prefs.hasCompletedOnboarding
    val themeMode: Flow<AppThemeMode> = prefs.themeMode
    val balancesHidden: Flow<Boolean> = prefs.balancesHidden
    val hasCardVaultPin: Flow<Boolean> = prefs.hasCardVaultPin
    val allBankCards: Flow<List<BankCardEntity>> = bankCardDao.getAllBankCards()
    val settingsSnapshot: Flow<ShiftlySettingsSnapshot> = prefs.settingsSnapshot
    val notificationInbox: Flow<List<InAppNotificationItem>> = prefs.notificationInbox
    val iouEntries: Flow<List<IouEntrySetting>> = prefs.iouEntries
    val scheduledRepeatShifts: Flow<List<ScheduledRepeatShift>> = prefs.scheduledRepeatShifts

    suspend fun updateScheduledRepeatShifts(items: List<ScheduledRepeatShift>) = withContext(Dispatchers.IO) {
        prefs.setScheduledRepeatShifts(items)
    }

    suspend fun addScheduledRepeatShifts(newItems: List<ScheduledRepeatShift>) = withContext(Dispatchers.IO) {
        if (newItems.isEmpty()) return@withContext
        val existing = prefs.scheduledRepeatShifts.first()
        val replacedDays = newItems.map { it.dateEpochDay }.toSet()
        val merged = (existing.filterNot { it.dateEpochDay in replacedDays } + newItems)
            .sortedBy { it.triggerAtMillis }
        prefs.setScheduledRepeatShifts(merged)
    }

    suspend fun removeScheduledRepeatShift(id: String) = withContext(Dispatchers.IO) {
        val existing = prefs.scheduledRepeatShifts.first()
        val updated = existing.filterNot { it.id == id }
        if (updated.size != existing.size) {
            prefs.setScheduledRepeatShifts(updated)
        }
    }

    suspend fun removeScheduledRepeatShiftsForDate(epochDay: Long) = withContext(Dispatchers.IO) {
        val existing = prefs.scheduledRepeatShifts.first()
        val updated = existing.filterNot { it.dateEpochDay == epochDay }
        if (updated.size != existing.size) {
            prefs.setScheduledRepeatShifts(updated)
        }
    }
    val governmentDeductions: Flow<GovernmentDeductionsConfig> = prefs.governmentDeductions

    suspend fun saveGovernmentDeductions(config: GovernmentDeductionsConfig) = withContext(Dispatchers.IO) {
        prefs.saveGovernmentDeductions(config)
    }

    suspend fun markNotificationRead(id: String) = withContext(Dispatchers.IO) {
        prefs.markNotificationRead(id)
    }

    suspend fun markNotificationToastShown(id: String) = withContext(Dispatchers.IO) {
        prefs.markNotificationToastShown(id)
    }

    suspend fun markAllNotificationsRead() = withContext(Dispatchers.IO) {
        prefs.markAllNotificationsRead()
    }

    suspend fun clearNotificationInbox() = withContext(Dispatchers.IO) {
        prefs.clearNotificationInbox()
    }

    suspend fun dismissNotification(id: String) = withContext(Dispatchers.IO) {
        prefs.dismissNotification(id)
    }

    suspend fun restoreNotification(item: InAppNotificationItem) = withContext(Dispatchers.IO) {
        prefs.restoreNotification(item)
    }

    suspend fun syncInAppNotifications(now: LocalDateTime = LocalDateTime.now()) =
        withContext(Dispatchers.IO) {
            notificationMutex.withLock {
                val settings = settingsSnapshot.first()
                if (!settings.notificationsEnabled) return@withLock

                val currency = currencySymbol.first()
                val todayEpoch = now.toLocalDate().toEpochDay()

                val splitBills = splitBillDao.getAllBillsWithParticipantsOnce()
                val splitSummary = SplitBillMath.summarizeFriendsOwed(splitBills)
                if (splitSummary.pendingBillCount > 0 && splitSummary.pendingFriendsAmount > 0.0) {
                    val amountKey = (splitSummary.pendingFriendsAmount * 100.0).roundToLong()
                    val count = splitSummary.pendingBillCount
                    val plural = if (count > 1) "s" else ""
                    prefs.recordInAppNotification(
                        eventKey = "split_pending_${todayEpoch}_${count}_$amountKey",
                        type = InAppNotificationType.SPLIT_BILL,
                        title = "$count Split Bill$plural Pending",
                        message = "${ShiftlyFormatters.formatCurrency(currency, splitSummary.pendingFriendsAmount)} awaiting payment from friends."
                    )
                }

                val shifts = shiftDao.getAllShiftsOnce()
                val loggedDays = shifts.map { it.dateEpochDay }.toSet()
                val nowMillis = System.currentTimeMillis()
                val dueScheduled = prefs.scheduledRepeatShifts.first()
                    .filter { it.triggerAtMillis <= nowMillis && it.dateEpochDay !in loggedDays }
                if (dueScheduled.isNotEmpty()) {
                    val lead = dueScheduled.first()
                    val leadRange = "${ShiftlyFormatters.formatCompact12h(lead.startHour24, lead.startMinute)} – ${ShiftlyFormatters.formatCompact12h(lead.endHour24, lead.endMinute)}"
                    val prefix = lead.templateName.trim().takeIf { it.isNotEmpty() }?.let { "$it · " }.orEmpty()
                    prefs.recordInAppNotification(
                        eventKey = "repeat_shift_due_${lead.id}",
                        type = InAppNotificationType.SHIFT_REMINDER,
                        title = "Confirm shift",
                        message = "$prefix$leadRange ended"
                    )
                }

                val hasLoggedToday = todayEpoch in loggedDays
                if (RecurringEngine.shouldSendShiftReminder(
                        settings = settings,
                        hasLoggedShiftToday = hasLoggedToday,
                        isTimerRunning = false,
                        hourOfDay = now.hour,
                        minuteOfHour = now.minute
                    )
                ) {
                    val copy = ShiftlyNotificationHelper.formatShiftReminderCopy()
                    prefs.recordInAppNotification(
                        eventKey = "shift_reminder_$todayEpoch",
                        type = InAppNotificationType.SHIFT_REMINDER,
                        title = copy.title,
                        message = copy.message
                    )
                }

                // Upcoming / overdue recurring bills within 3 days
                val today = now.toLocalDate()
                val currentMonth = YearMonth.from(today)
                val currentMonthKey = currentMonth.toString()
                val recurringBills = recurringBillDao.getAllRecurringBillsOnce()
                val dueBills = recurringBills
                    .filter { it.lastPaidMonthKey != currentMonthKey }
                    .map { bill ->
                        val dueDay = bill.dueDayOfMonth.coerceIn(1, currentMonth.lengthOfMonth())
                        val dueDate = currentMonth.atDay(dueDay)
                        bill to (dueDate.toEpochDay() - todayEpoch)
                    }
                    .filter { (_, daysUntil) -> daysUntil <= 3L }
                    .sortedBy { it.second }
                if (dueBills.isNotEmpty()) {
                    val (lead, daysUntil) = dueBills.first()
                    val title = when {
                        dueBills.size > 1 -> "${dueBills.size} bills due soon"
                        daysUntil < 0L -> "${lead.title} is overdue"
                        daysUntil == 0L -> "${lead.title} is due today"
                        daysUntil == 1L -> "${lead.title} is due tomorrow"
                        else -> "${lead.title} due in ${daysUntil}d"
                    }
                    val totalAmt = dueBills.sumOf { it.first.amount.coerceAtLeast(0.0) }
                    prefs.recordInAppNotification(
                        eventKey = "bill_due_${todayEpoch}_${dueBills.size}_${(totalAmt * 100.0).roundToLong()}",
                        type = InAppNotificationType.BILL_DUE,
                        title = title,
                        message = "${ShiftlyFormatters.formatCurrency(currency, totalAmt)} remaining this month."
                    )
                }

                // Upcoming / overdue active installment loans within 3 days
                val loans = installmentLoanDao.getAllInstallmentLoansWithPaymentsOnce()
                val dueLoans = loans
                    .filter { !it.actualIsCompleted }
                    .map { entry -> entry to entry.loan.daysUntilNextDue(today) }
                    .filter { (_, daysUntil) -> daysUntil <= 3L }
                    .sortedBy { it.second }
                if (dueLoans.isNotEmpty()) {
                    val (lead, daysUntil) = dueLoans.first()
                    val title = when {
                        dueLoans.size > 1 -> "${dueLoans.size} loans due soon"
                        daysUntil < 0L -> "${lead.loan.gadgetName} is overdue"
                        daysUntil == 0L -> "${lead.loan.gadgetName} is due today"
                        daysUntil == 1L -> "${lead.loan.gadgetName} is due tomorrow"
                        else -> "${lead.loan.gadgetName} due in ${daysUntil}d"
                    }
                    val totalMonthly = dueLoans.sumOf { it.first.loan.monthlyPay.coerceAtLeast(0.0) }
                    prefs.recordInAppNotification(
                        eventKey = "loan_due_${todayEpoch}_${dueLoans.size}_${(totalMonthly * 100.0).roundToLong()}",
                        type = InAppNotificationType.LOAN_DUE,
                        title = title,
                        message = "${ShiftlyFormatters.formatCurrency(currency, totalMonthly)} monthly due."
                    )
                }

                // Upcoming / overdue IOUs with due dates within 3 days
                val ious = iouEntries.first()
                val dueIous = ious
                    .filter { !it.isEffectivelySettled && it.dueDateEpochDay != null }
                    .map { entry -> entry to (entry.dueDateEpochDay!! - todayEpoch) }
                    .filter { (_, daysUntil) -> daysUntil <= 3L }
                    .sortedBy { it.second }
                if (dueIous.isNotEmpty()) {
                    val (lead, daysUntil) = dueIous.first()
                    val title = when {
                        dueIous.size > 1 -> "${dueIous.size} IOUs due soon"
                        daysUntil < 0L -> "IOU with ${lead.personName} is overdue"
                        daysUntil == 0L -> "IOU with ${lead.personName} is due today"
                        daysUntil == 1L -> "IOU with ${lead.personName} is due tomorrow"
                        else -> "IOU with ${lead.personName} due in ${daysUntil}d"
                    }
                    val totalRemaining = dueIous.sumOf { it.first.remainingAmount }
                    prefs.recordInAppNotification(
                        eventKey = "iou_due_${todayEpoch}_${dueIous.size}_${(totalRemaining * 100.0).roundToLong()}",
                        type = InAppNotificationType.IOU_DUE,
                        title = title,
                        message = "${ShiftlyFormatters.formatCurrency(currency, totalRemaining)} remaining."
                    )
                }
            }
        }

    suspend fun updateDefaultHourlyRate(rate: Double) = withContext(Dispatchers.IO) {
        prefs.setDefaultHourlyRate(rate)
    }

    suspend fun updateCurrencySymbol(symbol: String) = withContext(Dispatchers.IO) {
        prefs.setCurrencySymbol(symbol)
        notifyWidgets()
    }

    suspend fun updateCutoffSchedule(schedule: CutoffSchedule) = withContext(Dispatchers.IO) {
        prefs.setCutoffSchedule(schedule)
        notifyWidgets()
    }

    suspend fun updateCustomCutoffDays(firstDay: Int, secondDay: Int) = withContext(Dispatchers.IO) {
        prefs.setCustomCutoffDays(firstDay, secondDay)
        notifyWidgets()
    }

    suspend fun updateDefaultBreakMinutes(minutes: Int) = withContext(Dispatchers.IO) {
        prefs.setDefaultBreakMinutes(minutes)
    }

    suspend fun updateShiftReminderHour(hour24: Int) = withContext(Dispatchers.IO) {
        prefs.setShiftReminderHour(hour24)
    }

    suspend fun updateShiftReminderTime(hour24: Int, minute: Int) = withContext(Dispatchers.IO) {
        prefs.setShiftReminderTime(hour24, minute)
    }

    suspend fun updateThirteenthMonthBasicPayOnly(basicOnly: Boolean) = withContext(Dispatchers.IO) {
        prefs.setThirteenthMonthBasicPayOnly(basicOnly)
    }

    suspend fun updateAppLockEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        prefs.setAppLockEnabled(enabled)
    }

    suspend fun updateCustomExpenseCategories(categories: List<String>) = withContext(Dispatchers.IO) {
        prefs.setCustomExpenseCategories(categories)
    }

    suspend fun addCustomExpenseCategory(name: String): Boolean = withContext(Dispatchers.IO) {
        val clean = name.trim().replace(Regex("\\s+"), " ").take(24)
        if (clean.isEmpty() || com.example.shiftly.utils.ExpenseCategoryCatalog.isDefaultCategory(clean)) {
            return@withContext false
        }
        val current = settingsSnapshot.first().customExpenseCategories
        if (current.any { it.equals(clean, ignoreCase = true) }) return@withContext false
        prefs.setCustomExpenseCategories(current + clean)
        true
    }

    suspend fun renameCustomExpenseCategory(oldName: String, newName: String): Boolean = withContext(Dispatchers.IO) {
        val cleanNew = newName.trim().replace(Regex("\\s+"), " ").take(24)
        val cleanOld = oldName.trim()
        if (cleanNew.isEmpty() || cleanOld.isEmpty()) return@withContext false
        if (com.example.shiftly.utils.ExpenseCategoryCatalog.isDefaultCategory(cleanNew)) return@withContext false
        val current = settingsSnapshot.first().customExpenseCategories
        val idx = current.indexOfFirst { it.equals(cleanOld, ignoreCase = true) }
        if (idx < 0) return@withContext false
        if (current.withIndex().any { (i, item) -> i != idx && item.equals(cleanNew, ignoreCase = true) }) {
            return@withContext false
        }
        val updated = current.toMutableList().apply { this[idx] = cleanNew }
        prefs.setCustomExpenseCategories(updated)
        expenseDao.renameExpenseCategory(oldCategory = cleanOld, newCategory = cleanNew)
        true
    }

    suspend fun removeCustomExpenseCategory(name: String) = withContext(Dispatchers.IO) {
        val current = settingsSnapshot.first().customExpenseCategories
        val updated = current.filterNot { it.equals(name.trim(), ignoreCase = true) }
        if (updated.size != current.size) {
            prefs.setCustomExpenseCategories(updated)
        }
    }

    suspend fun toggleDefaultExpenseCategory(name: String) = withContext(Dispatchers.IO) {
        val clean = name.trim()
        if (clean.isEmpty() || clean.equals("Other", ignoreCase = true)) return@withContext
        if (!com.example.shiftly.utils.ExpenseCategoryCatalog.isDefaultCategory(clean)) return@withContext
        val currentHidden = settingsSnapshot.first().hiddenDefaultExpenseCategories
        val alreadyHidden = currentHidden.any { it.equals(clean, ignoreCase = true) }
        val updated = if (alreadyHidden) {
            currentHidden.filterNot { it.equals(clean, ignoreCase = true) }
        } else {
            currentHidden + clean
        }
        prefs.setHiddenDefaultExpenseCategories(updated)
    }

    suspend fun resetDefaultExpenseCategories() = withContext(Dispatchers.IO) {
        prefs.setHiddenDefaultExpenseCategories(emptyList())
    }

    suspend fun getLastDueAlertDay(): Long = withContext(Dispatchers.IO) {
        prefs.getLastDueAlertDay()
    }

    suspend fun markDueAlertNotified(epochDay: Long) = withContext(Dispatchers.IO) {
        prefs.markDueAlertNotified(epochDay)
    }

    suspend fun setOnboardingCompleted(completed: Boolean) = withContext(Dispatchers.IO) {
        prefs.setOnboardingCompleted(completed)
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        prefs.setNotificationsEnabled(enabled)
    }

    suspend fun updateThemeMode(mode: AppThemeMode) = withContext(Dispatchers.IO) {
        prefs.setThemeMode(mode)
    }

    suspend fun updateIouEntries(items: List<IouEntrySetting>) = withContext(Dispatchers.IO) {
        prefs.setIouEntries(items)
    }

    suspend fun updateShiftTimePresets(items: List<ShiftTimePreset>) = withContext(Dispatchers.IO) {
        prefs.setShiftTimePresets(items)
    }

    suspend fun updatePaydayAutoSplitRule(rule: PaydayAutoSplitRule) = withContext(Dispatchers.IO) {
        prefs.setPaydayAutoSplitRule(rule)
    }

    suspend fun updateLastSavedShiftTime(
        startHour24: Int,
        startMinute: Int,
        endHour24: Int,
        endMinute: Int
    ) = withContext(Dispatchers.IO) {
        prefs.recordLoggedShiftTime(startHour24, startMinute, endHour24, endMinute)
    }

    suspend fun updateSplitBillDefaultParticipants(names: List<String>) = withContext(Dispatchers.IO) {
        prefs.setSplitBillDefaultParticipants(names)
    }

    suspend fun getLastShiftNotifiedDay(): Long = withContext(Dispatchers.IO) {
        prefs.getLastShiftNotifiedDay()
    }

    suspend fun markShiftNotified(epochDay: Long) = withContext(Dispatchers.IO) {
        prefs.markShiftNotified(epochDay)
    }

    // Installment Loans (Room: installment_loans + loan_payments)
    val allInstallmentLoans: Flow<List<InstallmentLoanWithPayments>> =
        installmentLoanDao.getAllInstallmentLoansWithPayments()

    /**
     * One-time, non-destructive move of loans saved by the earlier DataStore-based tracker into
     * Room. Legacy rows are only cleared after they have been inserted successfully.
     */
    suspend fun migrateLegacyInstallmentLoans() = withContext(Dispatchers.IO) {
        installmentLoanMutex.withLock {
            val legacy = prefs.legacyInstallmentLoans.first()
            if (legacy.isEmpty()) return@withLock
            val converted = legacy.mapNotNull { it.toInstallmentLoanEntity().normalizedOrNull() }
            db.withTransaction {
                converted.forEach { installmentLoanDao.insertInstallmentLoan(it.copy(id = 0L)) }
            }
            prefs.clearLegacyInstallmentLoans()
        }
    }

    /** Inserts a new loan (id == 0) or updates an existing one while preserving its paid progress. */
    suspend fun addOrUpdateInstallmentLoan(loan: InstallmentLoanEntity): Long = withContext(Dispatchers.IO) {
        val normalized = loan.normalizedOrNull() ?: return@withContext 0L
        installmentLoanMutex.withLock {
            db.withTransaction {
                if (normalized.id > 0L) {
                    val existing = installmentLoanDao.getLoanByIdOnce(normalized.id)
                    if (existing == null) {
                        installmentLoanDao.insertInstallmentLoan(normalized.copy(id = 0L, paidMonths = 0))
                    } else {
                        val safePaid = existing.paidMonths.coerceIn(0, normalized.termsInMonths)
                        installmentLoanDao.updateInstallmentLoan(normalized.copy(paidMonths = safePaid))
                        normalized.id
                    }
                } else {
                    installmentLoanDao.insertInstallmentLoan(normalized.copy(id = 0L))
                }
            }
        }
    }

    /**
     * Persists a loan payment with custom amount and timestamp in Room, updating paid progress
     * and remaining balance accurately for partial, regular, or full payoff payments.
     */
    suspend fun recordLoanPayment(
        loanId: Long,
        amountPaid: Double,
        datePaidMillis: Long = System.currentTimeMillis(),
        walletName: String = "Cash In Hand"
    ): Boolean = withContext(Dispatchers.IO) {
        if (!amountPaid.isFinite() || amountPaid <= 0.0) return@withContext false
        installmentLoanMutex.withLock {
            db.withTransaction {
                val loan = installmentLoanDao.getLoanByIdOnce(loanId) ?: return@withTransaction false
                val existingPayments = installmentLoanDao.getPaymentsForLoanOnce(loanId)

                val seededPaymentsSum = if (existingPayments.isEmpty() && loan.paidMonthsClamped > 0) {
                    var sum = 0.0
                    for (month in 1..loan.paidMonthsClamped) {
                        installmentLoanDao.insertLoanPayment(
                            LoanPaymentEntity(
                                loanId = loan.id,
                                monthNumber = month,
                                amountPaid = loan.monthlyPay,
                                datePaidMillis = loan.startDateMillis
                            )
                        )
                        sum += loan.monthlyPay
                    }
                    sum
                } else {
                    existingPayments.sumOf { it.amountPaid.coerceAtLeast(0.0) }
                }

                val remainingBefore = (loan.finalPrice - seededPaymentsSum).coerceAtLeast(0.0)
                if (remainingBefore <= 0.009) return@withTransaction false

                val safeAmount = ShiftlyFormatters.round2(amountPaid)
                    .coerceAtMost(ShiftlyFormatters.round2(remainingBefore))
                if (safeAmount <= 0.0) return@withTransaction false

                val nextMonthNumber = (existingPayments.maxOfOrNull { it.monthNumber }
                    ?: loan.paidMonthsClamped) + 1
                installmentLoanDao.insertLoanPayment(
                    LoanPaymentEntity(
                        loanId = loan.id,
                        monthNumber = nextMonthNumber,
                        amountPaid = safeAmount,
                        datePaidMillis = datePaidMillis,
                        walletName = walletName.trim().ifBlank { "Cash In Hand" }
                    )
                )

                val newRemaining = (remainingBefore - safeAmount).coerceAtLeast(0.0)
                val newPaidMonths = if (newRemaining <= 0.009) {
                    loan.termsInMonths
                } else if (loan.monthlyPay > 0.0) {
                    val paidInstallmentsByAmount =
                        ((seededPaymentsSum + safeAmount + 0.009) / loan.monthlyPay).toInt()
                    maxOf(loan.paidMonthsClamped, paidInstallmentsByAmount)
                        .coerceIn(0, (loan.termsInMonths - 1).coerceAtLeast(0))
                } else {
                    loan.paidMonthsClamped
                }

                installmentLoanDao.updateInstallmentLoan(loan.copy(paidMonths = newPaidMonths))
                true
            }
        }.also { recorded -> if (recorded) notifyWidgets() }
    }

    suspend fun updateLoanPayment(payment: LoanPaymentEntity) = withContext(Dispatchers.IO) {
        installmentLoanMutex.withLock {
            installmentLoanDao.updateLoanPayment(payment)
        }
        notifyWidgets()
    }

    suspend fun deleteLoanPayment(loan: InstallmentLoanEntity, payment: LoanPaymentEntity) = withContext(Dispatchers.IO) {
        installmentLoanMutex.withLock {
            db.withTransaction {
                installmentLoanDao.deleteLoanPayment(payment)
                val existingLoan = installmentLoanDao.getLoanByIdOnce(loan.id) ?: loan
                val newPaidMonths = (existingLoan.paidMonths - 1).coerceAtLeast(0)
                installmentLoanDao.updateInstallmentLoan(existingLoan.copy(paidMonths = newPaidMonths))
            }
        }
        notifyWidgets()
    }

    suspend fun restoreLoanPayment(loanId: Long, payment: LoanPaymentEntity) = withContext(Dispatchers.IO) {
        installmentLoanMutex.withLock {
            db.withTransaction {
                installmentLoanDao.insertLoanPayment(payment.copy(id = 0))
                val existingLoan = installmentLoanDao.getLoanByIdOnce(loanId) ?: return@withTransaction
                val updatedPaidMonths = (existingLoan.paidMonths + 1).coerceAtMost(existingLoan.termsInMonths)
                installmentLoanDao.updateInstallmentLoan(existingLoan.copy(paidMonths = updatedPaidMonths))
            }
        }
        notifyWidgets()
    }

    suspend fun deleteInstallmentLoan(loan: InstallmentLoanEntity) = withContext(Dispatchers.IO) {
        installmentLoanMutex.withLock {
            db.withTransaction {
                installmentLoanDao.deletePaymentsForLoan(loan.id)
                installmentLoanDao.deleteInstallmentLoan(loan)
            }
        }
        notifyWidgets()
    }

    // Shifts (strictly one shift per calendar day)
    val allShifts: Flow<List<ShiftEntity>> = shiftDao.getAllShifts()

    suspend fun insertShift(shift: ShiftEntity): Long = withContext(Dispatchers.IO) {
        try {
            if (shiftDao.getShiftByDateOnce(shift.dateEpochDay) != null) {
                return@withContext -1L
            }
            shiftDao.insertShift(shift).also {
                if (it > 0L) {
                    val zone = ZoneId.systemDefault()
                    val startLocal = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime()
                    val endLocal = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime()
                    prefs.recordLoggedShiftTime(
                        startHour24 = startLocal.hour,
                        startMinute = startLocal.minute,
                        endHour24 = endLocal.hour,
                        endMinute = endLocal.minute
                    )
                    removeScheduledRepeatShiftsForDate(shift.dateEpochDay)
                    notifyWidgets()
                }
            }
        } catch (_: SQLiteConstraintException) {
            -1L
        }
    }

    suspend fun updateShift(shift: ShiftEntity): Boolean = withContext(Dispatchers.IO) {
        try {
            val existing = shiftDao.getShiftByDateOnce(shift.dateEpochDay)
            if (existing != null && existing.id != shift.id) {
                return@withContext false
            }
            shiftDao.updateShift(shift)
            notifyWidgets()
            true
        } catch (_: SQLiteConstraintException) {
            false
        }
    }

    suspend fun deleteShift(shift: ShiftEntity) = withContext(Dispatchers.IO) {
        shiftDao.deleteShift(shift)
        notifyWidgets()
    }

    // Expenses
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    suspend fun insertExpense(expense: ExpenseEntity): Long = withContext(Dispatchers.IO) {
        expenseDao.insertExpense(expense).also { notifyWidgets() }
    }

    suspend fun updateExpense(expense: ExpenseEntity) = withContext(Dispatchers.IO) {
        val existing = expenseDao.getExpenseByIdOnce(expense.id)
        expenseDao.updateExpense(expense)
        val oldReceiptPath = existing?.receiptImagePath
        if (!oldReceiptPath.isNullOrBlank() && oldReceiptPath != expense.receiptImagePath) {
            ReceiptStorageHelper.deleteReceiptFile(oldReceiptPath)
        }
        notifyWidgets()
    }

    suspend fun deleteExpense(
        expense: ExpenseEntity,
        deleteReceiptFile: Boolean = true
    ) = withContext(Dispatchers.IO) {
        db.withTransaction {
            expenseDao.deleteExpense(expense)
            expense.linkedSplitBillId?.let { billId ->
                splitBillDao.setBillLoggedToExpense(billId, isLogged = false)
            }
        }
        if (deleteReceiptFile) {
            ReceiptStorageHelper.deleteReceiptFile(expense.receiptImagePath)
        }
        notifyWidgets()
    }

    suspend fun deleteReceiptFile(path: String?) = withContext(Dispatchers.IO) {
        ReceiptStorageHelper.deleteReceiptFile(path)
    }

    // Recurring Bills
    val allRecurringBills: Flow<List<RecurringBillEntity>> = recurringBillDao.getAllRecurringBills()

    suspend fun insertRecurringBill(bill: RecurringBillEntity): Long = withContext(Dispatchers.IO) {
        recurringBillDao.insertRecurringBill(bill)
    }

    suspend fun updateRecurringBill(bill: RecurringBillEntity) = withContext(Dispatchers.IO) {
        recurringBillDao.updateRecurringBill(bill)
    }

    suspend fun deleteRecurringBill(bill: RecurringBillEntity) = withContext(Dispatchers.IO) {
        recurringBillDao.deleteRecurringBill(bill)
    }

    suspend fun markRecurringBillPaid(
        bill: RecurringBillEntity,
        walletName: String = "Cash In Hand",
        today: LocalDate = LocalDate.now()
    ) = withContext(Dispatchers.IO) {
        val currentMonth = YearMonth.from(today)
        val clampedDay = bill.dueDayOfMonth.coerceIn(1, currentMonth.lengthOfMonth())
        val dueDate = currentMonth.atDay(clampedDay)
        val cleanWallet = walletName.trim().ifBlank { "Cash In Hand" }
        db.withTransaction {
            expenseDao.insertExpense(
                ExpenseEntity(
                    title = bill.title,
                    amount = bill.amount,
                    category = bill.category,
                    dateEpochDay = today.toEpochDay(),
                    createdAtMillis = System.currentTimeMillis(),
                    linkedRecurringBillId = bill.id,
                    recurringOccurrenceEpochDay = dueDate.toEpochDay(),
                    walletName = cleanWallet
                )
            )
            recurringBillDao.updateRecurringBill(
                bill.copy(lastPaidMonthKey = currentMonth.toString())
            )
        }
        notifyWidgets()
    }

    // Wallets & Transfers
    val allWallets: Flow<List<WalletEntity>> = walletDao.getAllWallets()
    val allWalletTransfers: Flow<List<WalletTransferEntity>> = walletDao.getAllTransfers()

    suspend fun ensureDefaultWallets() = withContext(Dispatchers.IO) {
        val existing = walletDao.getAllWalletsOnce()
        if (existing.isEmpty()) {
            val defaults = listOf(
                WalletEntity(name = "Cash In Hand", initialBalance = 0.0, isDefault = true),
                WalletEntity(name = "GCash", initialBalance = 0.0, isDefault = false),
                WalletEntity(name = "Maya", initialBalance = 0.0, isDefault = false),
                WalletEntity(name = "Bank", initialBalance = 0.0, isDefault = false)
            )
            defaults.forEach { walletDao.insertWallet(it) }
        } else {
            val hasCashInHand = existing.any { it.name.equals("Cash In Hand", ignoreCase = true) }
            val legacyCash = existing.firstOrNull { it.isDefault && it.name.equals("Cash", ignoreCase = true) }
            if (!hasCashInHand && legacyCash != null) {
                walletDao.updateWallet(legacyCash.copy(name = "Cash In Hand"))
            }
        }
    }

    suspend fun upsertWallet(wallet: WalletEntity) = withContext(Dispatchers.IO) {
        val cleanName = wallet.name.trim()
        if (cleanName.isEmpty()) return@withContext
        val sanitized = wallet.copy(
            name = cleanName,
            initialBalance = if (wallet.initialBalance.isFinite()) wallet.initialBalance else 0.0
        )
        if (sanitized.id == 0L) {
            walletDao.insertWallet(sanitized)
        } else {
            walletDao.updateWallet(sanitized)
        }
        notifyWidgets()
    }

    suspend fun deleteWallet(wallet: WalletEntity) = withContext(Dispatchers.IO) {
        if (!wallet.isDefault) {
            walletDao.deleteWallet(wallet)
            notifyWidgets()
        }
    }

    suspend fun transferBetweenWallets(
        fromWallet: String,
        toWallet: String,
        amount: Double,
        dateEpochDay: Long = LocalDate.now().toEpochDay(),
        note: String = ""
    ) = withContext(Dispatchers.IO) {
        val cleanFrom = fromWallet.trim()
        val cleanTo = toWallet.trim()
        if (cleanFrom.isEmpty() || cleanTo.isEmpty() || cleanFrom == cleanTo) return@withContext
        if (!amount.isFinite() || amount <= 0.0) return@withContext
        walletDao.insertTransfer(
            WalletTransferEntity(
                fromWallet = cleanFrom,
                toWallet = cleanTo,
                amount = amount,
                dateEpochDay = dateEpochDay,
                note = note.trim()
            )
        )
        notifyWidgets()
    }

    suspend fun depositPaydayToWallet(
        toWallet: String,
        amount: Double,
        note: String = "Payday deposit",
        dateEpochDay: Long = LocalDate.now().toEpochDay()
    ): Long = withContext(Dispatchers.IO) {
        val cleanTo = toWallet.trim()
        val cleanNote = note.trim()
        if (cleanTo.isEmpty() || !amount.isFinite() || amount <= 0.0) return@withContext -1L
        if (cleanNote.isNotEmpty()) {
            val alreadyDeposited = walletDao.getAllTransfersOnce().any { tx ->
                tx.fromWallet.equals(PAYROLL_DEPOSIT_SOURCE, ignoreCase = true) &&
                    tx.note.trim().equals(cleanNote, ignoreCase = true)
            }
            if (alreadyDeposited) return@withContext -1L
        }
        val insertedId = walletDao.insertTransfer(
            WalletTransferEntity(
                fromWallet = PAYROLL_DEPOSIT_SOURCE,
                toWallet = cleanTo,
                amount = amount,
                dateEpochDay = dateEpochDay,
                note = cleanNote
            )
        )
        notifyWidgets()
        insertedId
    }

    suspend fun depositPaydaySplitToWallets(
        splits: List<Pair<String, Double>>,
        note: String = "Payday deposit",
        dateEpochDay: Long = LocalDate.now().toEpochDay()
    ): Boolean = withContext(Dispatchers.IO) {
        val cleanNote = note.trim()
        val validSplits = splits.mapNotNull { (walletKey, amount) ->
            val cleanWallet = walletKey.trim()
            if (cleanWallet.isNotEmpty() && amount.isFinite() && amount > 0.004) {
                cleanWallet to amount
            } else {
                null
            }
        }
        if (validSplits.isEmpty()) return@withContext false

        val inserted = db.withTransaction {
            if (cleanNote.isNotEmpty()) {
                val alreadyDeposited = walletDao.getAllTransfersOnce().any { tx ->
                    tx.fromWallet.equals(PAYROLL_DEPOSIT_SOURCE, ignoreCase = true) &&
                        tx.note.trim().equals(cleanNote, ignoreCase = true)
                }
                if (alreadyDeposited) return@withTransaction false
            }
            validSplits.forEach { (walletKey, amount) ->
                walletDao.insertTransfer(
                    WalletTransferEntity(
                        fromWallet = PAYROLL_DEPOSIT_SOURCE,
                        toWallet = walletKey,
                        amount = amount,
                        dateEpochDay = dateEpochDay,
                        note = cleanNote
                    )
                )
            }
            true
        }
        if (inserted) {
            notifyWidgets()
        }
        inserted
    }

    suspend fun deleteWalletTransfers(transfers: List<WalletTransferEntity>) = withContext(Dispatchers.IO) {
        if (transfers.isEmpty()) return@withContext
        db.withTransaction {
            transfers.forEach { transfer ->
                walletDao.deleteTransfer(transfer)
            }
        }
        notifyWidgets()
    }

    suspend fun recordIouWalletAdjustment(
        walletName: String,
        amount: Double,
        isCredit: Boolean,
        note: String = "IOU",
        dateEpochDay: Long = LocalDate.now().toEpochDay()
    ) = withContext(Dispatchers.IO) {
        val cleanWallet = walletName.trim()
        if (cleanWallet.isEmpty() || !amount.isFinite() || amount <= 0.0) return@withContext
        walletDao.insertTransfer(
            WalletTransferEntity(
                fromWallet = if (isCredit) IOU_TRANSFER_PARTY else cleanWallet,
                toWallet = if (isCredit) cleanWallet else IOU_TRANSFER_PARTY,
                amount = amount,
                dateEpochDay = dateEpochDay,
                note = note.trim()
            )
        )
        notifyWidgets()
    }

    suspend fun deleteWalletTransfer(transfer: WalletTransferEntity) = withContext(Dispatchers.IO) {
        walletDao.deleteTransfer(transfer)
        notifyWidgets()
    }

    // Split Bills
    val allSplitBills: Flow<List<SplitBillWithParticipants>> = splitBillDao.getAllBillsWithParticipants()

    suspend fun createSplitBill(
        bill: SplitBillEntity,
        participants: List<SplitParticipantEntity>
    ): Long = withContext(Dispatchers.IO) {
        val insertedId = db.withTransaction {
            val billId = splitBillDao.insertBill(bill)
            val linkedParticipants = participants.map { it.copy(billId = billId) }
            splitBillDao.insertParticipants(linkedParticipants)
            billId
        }
        if (insertedId > 0L) {
            syncInAppNotifications()
        }
        insertedId
    }

    suspend fun updateSplitBill(
        bill: SplitBillEntity,
        participants: List<SplitParticipantEntity>
    ) = withContext(Dispatchers.IO) {
        if (bill.id <= 0L) return@withContext
        db.withTransaction {
            splitBillDao.updateBill(bill)
            splitBillDao.deleteParticipantsForBill(bill.id)
            val linkedParticipants = participants.map { it.copy(id = 0L, billId = bill.id) }
            splitBillDao.insertParticipants(linkedParticipants)
            if (bill.isLoggedToExpense) {
                val myShare = linkedParticipants.firstOrNull { it.isCurrentUser }?.amountOwed
                    ?: bill.perPersonAmount
                val linkedExpenses = expenseDao.getExpensesByLinkedSplitBillIdOnce(bill.id)
                linkedExpenses.forEach { expense ->
                    expenseDao.updateExpense(
                        expense.copy(
                            title = "Split: ${bill.title}",
                            amount = myShare
                        )
                    )
                }
            }
        }
        syncInAppNotifications()
        notifyWidgets()
    }

    suspend fun toggleParticipantPaid(participantId: Long, hasPaid: Boolean) = withContext(Dispatchers.IO) {
        splitBillDao.updateParticipantPaidStatus(participantId, hasPaid)
    }

    suspend fun updateParticipantLabel(participantId: Long, personLabel: String) = withContext(Dispatchers.IO) {
        val cleaned = personLabel.trim()
        if (cleaned.isNotEmpty()) {
            splitBillDao.updateParticipantLabel(participantId, cleaned)
        }
    }

    suspend fun logSplitShareAsExpense(
        bill: SplitBillEntity,
        shareAmount: Double = bill.perPersonAmount,
        walletName: String = "Cash In Hand"
    ) = withContext(Dispatchers.IO) {
        if (bill.isLoggedToExpense) return@withContext
        val safeAmount = shareAmount.takeIf { it.isFinite() && it > 0.0 } ?: bill.perPersonAmount
        val cleanWallet = walletName.trim().ifBlank { "Cash In Hand" }
        db.withTransaction {
            expenseDao.insertExpense(
                ExpenseEntity(
                    title = "Split: ${bill.title}",
                    amount = safeAmount,
                    category = "Split Bill",
                    dateEpochDay = bill.dateEpochDay,
                    linkedSplitBillId = bill.id,
                    createdAtMillis = System.currentTimeMillis(),
                    walletName = cleanWallet
                )
            )
            splitBillDao.setBillLoggedToExpense(bill.id, isLogged = true)
        }
        notifyWidgets()
    }

    suspend fun unlogSplitShareExpense(billId: Long) = withContext(Dispatchers.IO) {
        db.withTransaction {
            expenseDao.deleteExpensesByLinkedSplitBillId(billId)
            splitBillDao.setBillLoggedToExpense(billId, isLogged = false)
        }
        notifyWidgets()
    }

    suspend fun deleteSplitBill(bill: SplitBillEntity, deleteLinkedExpense: Boolean = false) =
        withContext(Dispatchers.IO) {
            val linkedReceiptPaths = if (deleteLinkedExpense) {
                expenseDao.getExpensesByLinkedSplitBillIdOnce(bill.id)
                    .mapNotNull { it.receiptImagePath }
            } else {
                emptyList()
            }
            db.withTransaction {
                if (deleteLinkedExpense) {
                    expenseDao.deleteExpensesByLinkedSplitBillId(bill.id)
                } else {
                    expenseDao.unlinkExpensesBySplitBillId(bill.id)
                }
                splitBillDao.deleteBill(bill)
            }
            linkedReceiptPaths.forEach { ReceiptStorageHelper.deleteReceiptFile(it) }
        }

    private suspend fun buildCurrentBackupPayload(includeReceipts: Boolean = false): BackupPayload = withContext(Dispatchers.IO) {
        // Make sure any loans still living in the legacy DataStore are part of the export.
        migrateLegacyInstallmentLoans()

        val shifts = shiftDao.getAllShiftsOnce()
        val expenses = expenseDao.getAllExpensesOnce()
        val bills = splitBillDao.getAllBillsWithParticipantsOnce()
        val loans = installmentLoanDao.getAllInstallmentLoansWithPaymentsOnce()
        val recurringBills = recurringBillDao.getAllRecurringBillsOnce()
        val wallets = walletDao.getAllWalletsOnce()
        val walletTransfers = walletDao.getAllTransfersOnce()
        val bankCards = bankCardDao.getAllBankCardsOnce()
        val settings = settingsSnapshot.first()
        val govDeductions = governmentDeductions.first()
        val ious = iouEntries.first()
        val currency = currencySymbol.first()
        val rate = defaultHourlyRate.first()
        val minWage = minimumWagePerDay.first()

        val receiptFiles = LinkedHashMap<String, ByteArray>()
        val backupExpenses = expenses.map { e ->
            val path = e.receiptImagePath
            val file = if (!path.isNullOrBlank()) File(path) else null
            val safeName = BackupCodec.sanitizeReceiptFileName(file?.name)
            if (includeReceipts && safeName != null && file != null && file.exists() && file.isFile) {
                val length = file.length()
                if (length in 1L..(15L * 1024L * 1024L)) {
                    runCatching { file.readBytes() }.getOrNull()?.let { bytes ->
                        if (bytes.isNotEmpty()) {
                            receiptFiles[safeName] = bytes
                        }
                    }
                }
            }
            BackupExpenseRecord(
                expense = e,
                receiptFileName = safeName
            )
        }

        val backupBills = bills.map { entry ->
            BackupSplitBill(
                originalId = entry.bill.id,
                bill = entry.bill,
                participants = entry.participants
            )
        }

        val backupLoans = loans.map { entry ->
            BackupInstallmentLoan(
                originalId = entry.loan.id,
                loan = entry.loan,
                payments = entry.payments.sortedBy { it.monthNumber }
            )
        }

        val backupBankCards = bankCards.map { card ->
            BackupBankCardRecord(
                bankName = card.bankName,
                balance = card.balance,
                cardholderName = card.cardholderName,
                last4 = card.last4.takeLast(4),
                colorTheme = card.colorTheme,
                styleMode = card.styleMode,
                primaryColorHex = card.primaryColorHex,
                secondaryColorHex = card.secondaryColorHex,
                gradientDirection = card.gradientDirection,
                cardFinish = card.cardFinish,
                textColorMode = card.textColorMode,
                createdAtMillis = card.createdAtMillis
            )
        }

        val backupCardStyles = bankCards.map { card ->
            BackupBankCardStyle(
                bankName = card.bankName,
                last4 = card.last4.takeLast(4),
                colorTheme = card.colorTheme,
                styleMode = card.styleMode,
                primaryColorHex = card.primaryColorHex,
                secondaryColorHex = card.secondaryColorHex,
                gradientDirection = card.gradientDirection,
                cardFinish = card.cardFinish,
                textColorMode = card.textColorMode
            )
        }

        BackupPayload(
            currencySymbol = currency,
            defaultHourlyRate = rate,
            minimumWagePerDay = minWage,
            settings = settings,
            governmentDeductions = govDeductions,
            iouEntries = ious,
            installmentLoans = backupLoans,
            shifts = shifts,
            expenses = backupExpenses,
            splitBills = backupBills,
            recurringBills = recurringBills,
            wallets = wallets,
            walletTransfers = walletTransfers,
            bankCards = backupBankCards,
            cardStyles = backupCardStyles,
            receiptFiles = receiptFiles
        )
    }

    // Complete Offline JSON Snapshot Export
    suspend fun generateOfflineBackupSummary(): String = withContext(Dispatchers.IO) {
        val json = BackupCodec.encodeJson(buildCurrentBackupPayload(includeReceipts = false))
        prefs.setLastBackupMillis(System.currentTimeMillis())
        json
    }

    // Complete Offline ZIP Backup (JSON snapshot + receipt photos)
    suspend fun generateOfflineBackupZipFile(): File = withContext(Dispatchers.IO) {
        val payload = buildCurrentBackupPayload(includeReceipts = true)
        val zipBytes = BackupCodec.encodeZipBytes(payload)
        val exportDir = prepareExportsDir()
        val stamp = LocalDate.now().toString().replace("-", "")
        val zipFile = File(exportDir, "shifty_backup_$stamp.zip")
        zipFile.writeBytes(zipBytes)
        prefs.setLastBackupMillis(System.currentTimeMillis())
        zipFile
    }

    suspend fun restoreFromBackupBytes(rawBytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = BackupCodec.decodeZipOrJsonBytes(rawBytes)
            applyBackupPayload(payload)
        }
    }

    private suspend fun applyBackupPayload(payload: BackupPayload): String {
        val receiptsDir = File(appContext.filesDir, "receipts").apply { mkdirs() }

        var restoredShiftsCount = 0
        var restoredExpensesCount = 0
        var restoredBillsCount = 0
        var restoredLoansCount = 0
        var restoredCardsCount = 0

        val receiptsToWrite = mutableListOf<Pair<File, ByteArray>>()
        val restoredReceiptPaths = mutableMapOf<String, String>()
        payload.receiptFiles.forEach { (fileName, bytes) ->
            val safeName = BackupCodec.sanitizeReceiptFileName(fileName)
            if (safeName != null && bytes.isNotEmpty()) {
                val target = File(receiptsDir, safeName)
                restoredReceiptPaths[safeName] = target.absolutePath
                receiptsToWrite.add(target to bytes)
            }
        }

        // Fold any pending legacy loans into Room first so MERGE de-duplication sees them.
        migrateLegacyInstallmentLoans()

        db.withTransaction {
            val existingShiftSigs = shiftDao.getAllShiftsOnce()
                .asSequence()
                .map { BackupCodec.shiftSignature(it) }
                .toMutableSet()

            payload.shifts.forEach { shift ->
                if (existingShiftSigs.add(BackupCodec.shiftSignature(shift))) {
                    shiftDao.insertShift(shift.copy(id = 0L))
                    restoredShiftsCount++
                }
            }

            val existingBillsMap = splitBillDao.getAllBillsWithParticipantsOnce()
                .associateBy(
                    keySelector = { BackupCodec.splitBillSignature(it.bill) },
                    valueTransform = { it.bill.id }
                )
                .toMutableMap()

            val oldToNewBillId = mutableMapOf<Long, Long>()
            payload.splitBills.forEach { entry ->
                val sig = BackupCodec.splitBillSignature(entry.bill)
                val existingId = existingBillsMap[sig]
                if (existingId != null) {
                    oldToNewBillId[entry.originalId] = existingId
                } else {
                    val newId = splitBillDao.insertBill(entry.bill.copy(id = 0L))
                    oldToNewBillId[entry.originalId] = newId
                    existingBillsMap[sig] = newId
                    if (entry.participants.isNotEmpty()) {
                        splitBillDao.insertParticipants(
                            entry.participants.map { p -> p.copy(id = 0L, billId = newId) }
                        )
                    }
                    restoredBillsCount++
                }
            }

            val existingLoanSigs = installmentLoanDao.getAllInstallmentLoansOnce()
                .asSequence()
                .map { BackupCodec.installmentLoanSignature(it) }
                .toMutableSet()

            payload.installmentLoans.forEach { entry ->
                val sig = BackupCodec.installmentLoanSignature(entry.loan)
                if (existingLoanSigs.add(sig)) {
                    val newLoanId = installmentLoanDao.insertInstallmentLoan(entry.loan.copy(id = 0L))
                    entry.payments.forEach { payment ->
                        installmentLoanDao.insertLoanPayment(
                            payment.copy(id = 0L, loanId = newLoanId)
                        )
                    }
                    restoredLoansCount++
                }
            }

            val existingExpenses = expenseDao.getAllExpensesOnce()
                .asSequence()
                .map { BackupCodec.expenseSignature(it) }
                .toMutableSet()

            payload.expenses.forEach { record ->
                val e = record.expense
                val sig = BackupCodec.expenseSignature(e)
                if (existingExpenses.add(sig)) {
                    val mappedBillId = e.linkedSplitBillId?.let { oldToNewBillId[it] }
                    val receiptPath = record.receiptFileName?.let { restoredReceiptPaths[it] }
                    expenseDao.insertExpense(
                        e.copy(
                            id = 0L,
                            linkedSplitBillId = mappedBillId,
                            linkedSavingsDepositId = null,
                            linkedRecurringBillId = null,
                            recurringOccurrenceEpochDay = null,
                            receiptImagePath = receiptPath
                        )
                    )
                    restoredExpensesCount++
                }
            }

            val existingRecurringSigs = recurringBillDao.getAllRecurringBillsOnce()
                .asSequence()
                .map { BackupCodec.recurringBillSignature(it) }
                .toMutableSet()

            payload.recurringBills.forEach { bill ->
                val sig = BackupCodec.recurringBillSignature(bill)
                if (existingRecurringSigs.add(sig)) {
                    recurringBillDao.insertRecurringBill(bill.copy(id = 0L))
                }
            }

            val existingWalletNames = walletDao.getAllWalletsOnce()
                .asSequence()
                .map { it.name.trim().lowercase() }
                .toMutableSet()

            payload.wallets.forEach { wallet ->
                if (existingWalletNames.add(wallet.name.trim().lowercase())) {
                    walletDao.insertWallet(wallet.copy(id = 0L))
                }
            }

            val existingTransferSigs = walletDao.getAllTransfersOnce()
                .asSequence()
                .map { BackupCodec.walletTransferSignature(it) }
                .toMutableSet()

            payload.walletTransfers.forEach { transfer ->
                val sig = BackupCodec.walletTransferSignature(transfer)
                if (existingTransferSigs.add(sig)) {
                    walletDao.insertTransfer(transfer.copy(id = 0L))
                }
            }

            if (payload.bankCards.isNotEmpty()) {
                val existingCards = bankCardDao.getAllBankCardsOnce().toMutableList()
                payload.bankCards.forEach { cardRecord ->
                    val targetName = cardRecord.bankName.trim().lowercase()
                    val match = existingCards.firstOrNull { card ->
                        card.bankName.trim().lowercase() == targetName &&
                            (cardRecord.last4.isBlank() || card.last4.takeLast(4) == cardRecord.last4.takeLast(4))
                    }
                    if (match != null) {
                        bankCardDao.updateBankCard(
                            match.copy(
                                cardholderName = cardRecord.cardholderName.ifBlank { match.cardholderName },
                                colorTheme = cardRecord.colorTheme.trim().ifBlank { "NAVY" },
                                styleMode = cardRecord.styleMode,
                                primaryColorHex = cardRecord.primaryColorHex,
                                secondaryColorHex = cardRecord.secondaryColorHex,
                                gradientDirection = cardRecord.gradientDirection,
                                cardFinish = cardRecord.cardFinish,
                                textColorMode = cardRecord.textColorMode
                            )
                        )
                    } else {
                        val inserted = BankCardEntity(
                            bankName = cardRecord.bankName.trim(),
                            balance = if (cardRecord.balance.isFinite()) cardRecord.balance else 0.0,
                            cardholderName = cardRecord.cardholderName.trim(),
                            last4 = cardRecord.last4.takeLast(4),
                            colorTheme = cardRecord.colorTheme.trim().ifBlank { "NAVY" },
                            encryptedCardNumber = "",
                            encryptedCvv = "",
                            encryptedValidThru = "",
                            createdAtMillis = cardRecord.createdAtMillis.takeIf { it > 0L }
                                ?: System.currentTimeMillis(),
                            styleMode = cardRecord.styleMode,
                            primaryColorHex = cardRecord.primaryColorHex,
                            secondaryColorHex = cardRecord.secondaryColorHex,
                            gradientDirection = cardRecord.gradientDirection,
                            cardFinish = cardRecord.cardFinish,
                            textColorMode = cardRecord.textColorMode
                        )
                        val newId = bankCardDao.insertBankCard(inserted)
                        existingCards.add(inserted.copy(id = newId))
                        restoredCardsCount++
                    }
                }
            } else if (payload.cardStyles.isNotEmpty()) {
                val existingCards = bankCardDao.getAllBankCardsOnce()
                payload.cardStyles.forEach { cs ->
                    val targetName = cs.bankName.trim().lowercase()
                    val match = existingCards.firstOrNull { card ->
                        card.bankName.trim().lowercase() == targetName &&
                            (cs.last4.isBlank() || card.last4.takeLast(4) == cs.last4.takeLast(4))
                    }
                    if (match != null) {
                        bankCardDao.updateBankCard(
                            match.copy(
                                colorTheme = cs.colorTheme.trim().ifBlank { "NAVY" },
                                styleMode = cs.styleMode,
                                primaryColorHex = cs.primaryColorHex,
                                secondaryColorHex = cs.secondaryColorHex,
                                gradientDirection = cs.gradientDirection,
                                cardFinish = cs.cardFinish,
                                textColorMode = cs.textColorMode
                            )
                        )
                    }
                }
            }
        }

        receiptsToWrite.forEach { (target, bytes) ->
            target.writeBytes(bytes)
        }
        val restoredReceiptsCount = receiptsToWrite.size

        val resolvedIous: List<IouEntrySetting>? = if (payload.iouEntries.isEmpty()) {
            null
        } else {
            val existingIous = iouEntries.first()
            val seenIds = existingIous.map { it.id }.toMutableSet()
            existingIous + payload.iouEntries.filter { seenIds.add(it.id) }
        }

        prefs.applyRestoredSettings(
            currencySymbol = payload.currencySymbol,
            defaultHourlyRate = payload.defaultHourlyRate,
            minimumWagePerDay = payload.minimumWagePerDay,
            settings = payload.settings,
            iouEntries = resolvedIous,
            governmentDeductions = payload.governmentDeductions
        )

        notifyWidgets()

        return "Restored $restoredShiftsCount shift(s), $restoredExpensesCount expense(s), " +
            "$restoredBillsCount split bill(s)" +
            (if (restoredLoansCount > 0) ", $restoredLoansCount loan(s)" else "") +
            (if (restoredCardsCount > 0) ", $restoredCardsCount card(s)" else "") +
            if (restoredReceiptsCount > 0) ", $restoredReceiptsCount receipt(s)" else ""
    }

    private fun prepareExportsDir(): File {
        val exportDir = File(appContext.cacheDir, "exports").apply { mkdirs() }
        exportDir.listFiles()?.forEach { file ->
            if (file.isFile) {
                file.delete()
            }
        }
        return exportDir
    }

    suspend fun pruneOrphanedStorage() = withContext(Dispatchers.IO) {
        val referencedPaths = expenseDao.getAllReferencedReceiptPathsOnce().toSet()
        ReceiptStorageHelper.pruneOrphanedReceipts(appContext, referencedPaths)
        ReceiptStorageHelper.deleteLegacyProfilePhotosDir(appContext)
        val exportDir = File(appContext.cacheDir, "exports")
        if (exportDir.exists() && exportDir.isDirectory) {
            exportDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    file.delete()
                }
            }
        }
    }

    suspend fun generateShiftsCsvExportFile(): File = withContext(Dispatchers.IO) {
        val shifts = allShifts.first()
        val currency = currencySymbol.first()
        val exportDir = prepareExportsDir()
        val csvFile = File(exportDir, "shiftpay_shifts.csv")
        val csvContent = BackupCodec.buildShiftsCsvExport(
            shifts = shifts,
            currencySymbol = currency
        )
        csvFile.writeText(csvContent)
        csvFile
    }

    suspend fun generateExpensesCsvExportFile(): File = withContext(Dispatchers.IO) {
        val expenses = allExpenses.first()
        val currency = currencySymbol.first()
        val exportDir = prepareExportsDir()
        val csvFile = File(exportDir, "shiftpay_expenses.csv")
        val csvContent = BackupCodec.buildExpensesCsvExport(
            expenses = expenses,
            currencySymbol = currency
        )
        csvFile.writeText(csvContent)
        csvFile
    }

    suspend fun buildCsvPreview(kind: CsvExportKind): CsvExportPreview = withContext(Dispatchers.IO) {
        val currency = currencySymbol.first()
        val (title, fileName, rawCsv) = when (kind) {
            CsvExportKind.SHIFTS -> {
                val shifts = allShifts.first()
                Triple(
                    "Shifts CSV",
                    "shiftpay_shifts.csv",
                    BackupCodec.buildShiftsCsvExport(shifts = shifts, currencySymbol = currency)
                )
            }
            CsvExportKind.EXPENSES -> {
                val expenses = allExpenses.first()
                Triple(
                    "Expenses CSV",
                    "shiftpay_expenses.csv",
                    BackupCodec.buildExpensesCsvExport(expenses = expenses, currencySymbol = currency)
                )
            }
        }
        val parsed = BackupCodec.parseCsvRows(rawCsv)
        val headers = parsed.firstOrNull().orEmpty()
        val rows = if (parsed.size > 1) parsed.drop(1) else emptyList()
        CsvExportPreview(
            kind = kind,
            title = title,
            fileName = fileName,
            headers = headers,
            rows = rows,
            rawCsv = rawCsv,
            sizeBytes = rawCsv.toByteArray(Charsets.UTF_8).size.toLong()
        )
    }

    // Privacy toggle & Encrypted Bank Cards
    suspend fun setBalancesHidden(hidden: Boolean) = withContext(Dispatchers.IO) {
        prefs.setBalancesHidden(hidden)
        notifyWidgets()
    }

    suspend fun setCardVaultPin(pin: String) = withContext(Dispatchers.IO) {
        val salt = CardCrypto.generateSalt()
        val hash = CardCrypto.hashPin(pin, salt)
        prefs.saveCardVaultPin(hash, salt)
    }

    suspend fun verifyCardVaultPin(pin: String): Boolean = withContext(Dispatchers.IO) {
        val (hash, salt) = prefs.getCardVaultPinCredentials() ?: return@withContext false
        CardCrypto.verifyPin(pin, salt, hash)
    }

    suspend fun saveBankCard(
        id: Long = 0L,
        bankName: String,
        balance: Double,
        cardholderName: String,
        plainCardNumber: String,
        plainCvv: String,
        plainValidThru: String,
        colorTheme: String,
        styleMode: String = "GRADIENT",
        primaryColorHex: String = "",
        secondaryColorHex: String = "",
        gradientDirection: String = "DIAGONAL",
        cardFinish: String = "MATTE",
        textColorMode: String = "AUTO",
        existing: BankCardEntity? = null
    ) = withContext(Dispatchers.IO) {
        val cleanNumber = CardCrypto.digitsOnly(plainCardNumber)
        val cleanCvv = CardCrypto.digitsOnly(plainCvv).take(4)
        val cleanValidThru = plainValidThru.trim().take(5)

        val encryptedNumber = when {
            cleanNumber.isNotEmpty() -> CardCrypto.encrypt(cleanNumber)
            existing != null -> existing.encryptedCardNumber
            else -> ""
        }
        val last4 = when {
            cleanNumber.isNotEmpty() -> CardCrypto.last4Digits(cleanNumber)
            existing != null -> existing.last4
            else -> ""
        }
        val encryptedCvv = when {
            cleanCvv.isNotEmpty() -> CardCrypto.encrypt(cleanCvv)
            existing != null -> existing.encryptedCvv
            else -> ""
        }
        val encryptedValidThru = when {
            cleanValidThru.isNotEmpty() -> CardCrypto.encrypt(cleanValidThru)
            existing != null -> existing.encryptedValidThru
            else -> ""
        }

        val entity = BankCardEntity(
            id = id,
            bankName = bankName.trim().ifBlank { "Bank Card" },
            balance = balance.takeIf { it.isFinite() } ?: 0.0,
            cardholderName = cardholderName.trim(),
            last4 = last4,
            colorTheme = colorTheme.trim().ifBlank { "NAVY" },
            encryptedCardNumber = encryptedNumber,
            encryptedCvv = encryptedCvv,
            encryptedValidThru = encryptedValidThru,
            createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
            styleMode = styleMode.takeIf { it == "SOLID" || it == "GRADIENT" } ?: "GRADIENT",
            primaryColorHex = BackupCodec.sanitizeHexColor(primaryColorHex),
            secondaryColorHex = BackupCodec.sanitizeHexColor(secondaryColorHex),
            gradientDirection = gradientDirection.takeIf { it == "DIAGONAL" || it == "HORIZONTAL" || it == "VERTICAL" } ?: "DIAGONAL",
            cardFinish = cardFinish.takeIf { it == "MATTE" || it == "GLASS" || it == "MINIMAL" } ?: "MATTE",
            textColorMode = textColorMode.takeIf { it == "AUTO" || it == "LIGHT" || it == "DARK" } ?: "AUTO"
        )
        if (id == 0L) {
            bankCardDao.insertBankCard(entity)
        } else {
            bankCardDao.updateBankCard(entity)
        }
        notifyWidgets()
    }

    suspend fun restoreBankCard(card: BankCardEntity) = withContext(Dispatchers.IO) {
        bankCardDao.insertBankCard(card)
        notifyWidgets()
    }

    suspend fun deleteBankCard(card: BankCardEntity) = withContext(Dispatchers.IO) {
        bankCardDao.deleteBankCard(card)
        notifyWidgets()
    }

    fun decryptCardNumber(card: BankCardEntity): String = CardCrypto.decrypt(card.encryptedCardNumber)
    fun decryptCardCvv(card: BankCardEntity): String = CardCrypto.decrypt(card.encryptedCvv)
    fun decryptCardValidThru(card: BankCardEntity): String = CardCrypto.decrypt(card.encryptedValidThru)

    companion object {
        const val PAYROLL_DEPOSIT_SOURCE = "Payroll"
        const val IOU_TRANSFER_PARTY = "IOU"

        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var INSTANCE: ShiftlyRepository? = null

        fun getInstance(context: Context): ShiftlyRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ShiftlyRepository(context.applicationContext ?: context).also { INSTANCE = it }
            }
        }
    }
}

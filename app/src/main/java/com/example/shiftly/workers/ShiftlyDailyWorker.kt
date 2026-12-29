package com.example.shiftly.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.shiftly.data.local.actualIsCompleted
import com.example.shiftly.data.local.daysUntilNextDue
import com.example.shiftly.data.local.monthlyPay
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.notifications.ShiftlyNotificationHelper
import com.example.shiftly.utils.RecurringEngine
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.widget.ShiftlyWidgetUpdater
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class ShiftlyDailyWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val repository = ShiftlyRepository.getInstance(applicationContext)
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        val todayEpoch = today.toEpochDay()

        // 1. Prune aged orphaned receipt files, stale export cache, and legacy profile dir
        runCatching {
            repository.pruneOrphanedStorage()
        }

        // Refresh Home Screen Widget so active cutoff window stays accurate on day rollover
        ShiftlyWidgetUpdater.requestUpdate(applicationContext)

        // 2. Evaluate scheduled repeat shifts, shift reminder, due-date alerts, and in-app inbox sync
        val nowMillis = System.currentTimeMillis()
        val allShiftsNow = repository.allShifts.first()
        val loggedEpochDaysNow = allShiftsNow.map { it.dateEpochDay }.toSet()
        val scheduledShifts = repository.scheduledRepeatShifts.first()
        if (scheduledShifts.isNotEmpty()) {
            val cleaned = scheduledShifts.filterNot { it.dateEpochDay in loggedEpochDaysNow }
            val dueUnnotified = cleaned.filter { it.triggerAtMillis <= nowMillis && !it.notified }
            var updatedScheduled = cleaned

            if (dueUnnotified.isNotEmpty() && ShiftlyNotificationHelper.canPostNotifications(applicationContext)) {
                val lead = dueUnnotified.first()
                val leadRange = "${ShiftlyFormatters.formatCompact12h(lead.startHour24, lead.startMinute)} – ${ShiftlyFormatters.formatCompact12h(lead.endHour24, lead.endMinute)}"
                val title = if (dueUnnotified.size == 1) {
                    "Confirm shift"
                } else {
                    "${dueUnnotified.size} shifts ready to confirm"
                }
                val message = if (dueUnnotified.size == 1) {
                    val prefix = lead.templateName.trim().takeIf { it.isNotEmpty() }?.let { "$it · " }.orEmpty()
                    "$prefix$leadRange ended. Tap to confirm or edit."
                } else {
                    "Tap to confirm or edit your scheduled shifts."
                }
                if (ShiftlyNotificationHelper.showScheduledShiftConfirmAlert(applicationContext, title, message)) {
                    val notifiedIds = dueUnnotified.map { it.id }.toSet()
                    updatedScheduled = cleaned.map { item ->
                        if (item.id in notifiedIds) item.copy(notified = true) else item
                    }
                }
            }

            if (updatedScheduled != scheduledShifts) {
                repository.updateScheduledRepeatShifts(updatedScheduled)
            }

            val nextFutureTrigger = updatedScheduled
                .filter { it.triggerAtMillis > nowMillis }
                .minOfOrNull { it.triggerAtMillis }
            if (nextFutureTrigger != null) {
                scheduleRepeatShiftCheck(applicationContext, nextFutureTrigger)
            }
        }

        val settings = repository.settingsSnapshot.first()
        if (!settings.notificationsEnabled) return Result.success()

        runCatching {
            repository.syncInAppNotifications(now)
        }

        if (!ShiftlyNotificationHelper.canPostNotifications(applicationContext)) {
            return Result.success()
        }

        val lastShiftDay = repository.getLastShiftNotifiedDay()
        val hasLoggedToday = todayEpoch in loggedEpochDaysNow
        val nowTime = LocalTime.now()

        if (lastShiftDay < todayEpoch &&
            RecurringEngine.shouldSendShiftReminder(
                settings = settings,
                hasLoggedShiftToday = hasLoggedToday,
                hourOfDay = nowTime.hour,
                minuteOfHour = nowTime.minute
            )
        ) {
            if (ShiftlyNotificationHelper.showShiftReminder(applicationContext)) {
                repository.markShiftNotified(todayEpoch)
            }
        }

        // 3. Evaluate upcoming & overdue Bills + Loans alerts (once per day)
        val lastDueDay = repository.getLastDueAlertDay()
        if (lastDueDay < todayEpoch) {
            val currency = repository.currencySymbol.first()
            val currentMonth = YearMonth.from(today)
            val currentMonthKey = currentMonth.toString()
            var anyDuePosted = false

            val recurringBills = repository.allRecurringBills.first()
            val dueBills = recurringBills
                .filter { it.lastPaidMonthKey != currentMonthKey }
                .map { bill ->
                    val clampedDay = bill.dueDayOfMonth.coerceIn(1, currentMonth.lengthOfMonth())
                    val dueDate = currentMonth.atDay(clampedDay)
                    bill to ChronoUnit.DAYS.between(today, dueDate)
                }
                .filter { (_, daysUntil) -> daysUntil <= 3L }
                .sortedBy { it.second }

            if (dueBills.isNotEmpty()) {
                val (leadBill, leadDays) = dueBills.first()
                val title = when {
                    dueBills.size > 1 -> "${dueBills.size} recurring bills need attention"
                    leadDays < 0L -> "${leadBill.title} is overdue"
                    leadDays == 0L -> "${leadBill.title} is due today"
                    leadDays == 1L -> "${leadBill.title} is due tomorrow"
                    else -> "${leadBill.title} due in ${leadDays}d"
                }
                val totalAmount = dueBills.sumOf { it.first.amount.coerceAtLeast(0.0) }
                val message = if (dueBills.size == 1) {
                    "${ShiftlyFormatters.formatCurrency(currency, leadBill.amount)} · Tap to mark paid."
                } else {
                    "${ShiftlyFormatters.formatCurrency(currency, totalAmount)} total due · Tap to review."
                }
                if (ShiftlyNotificationHelper.showBillDueAlert(applicationContext, title, message)) {
                    anyDuePosted = true
                }
            }

            val loans = repository.allInstallmentLoans.first()
            val dueLoans = loans
                .filter { !it.actualIsCompleted }
                .map { entry -> entry to entry.loan.daysUntilNextDue(today) }
                .filter { (_, daysUntil) -> daysUntil <= 3L }
                .sortedBy { it.second }

            if (dueLoans.isNotEmpty()) {
                val (leadLoan, leadDays) = dueLoans.first()
                val title = when {
                    dueLoans.size > 1 -> "${dueLoans.size} loan payments due soon"
                    leadDays < 0L -> "${leadLoan.loan.gadgetName} is overdue"
                    leadDays == 0L -> "${leadLoan.loan.gadgetName} is due today"
                    leadDays == 1L -> "${leadLoan.loan.gadgetName} is due tomorrow"
                    else -> "${leadLoan.loan.gadgetName} due in ${leadDays}d"
                }
                val message = if (dueLoans.size == 1) {
                    "${ShiftlyFormatters.formatCurrency(currency, leadLoan.loan.monthlyPay)} monthly payment · Tap to log."
                } else {
                    val totalMonthly = dueLoans.sumOf { it.first.loan.monthlyPay.coerceAtLeast(0.0) }
                    "${ShiftlyFormatters.formatCurrency(currency, totalMonthly)} due · Tap to review loans."
                }
                if (ShiftlyNotificationHelper.showLoanDueAlert(applicationContext, title, message)) {
                    anyDuePosted = true
                }
            }

            val ious = repository.iouEntries.first()
            val dueIous = ious
                .filter { !it.isEffectivelySettled && it.dueDateEpochDay != null }
                .map { entry -> entry to (entry.dueDateEpochDay!! - todayEpoch) }
                .filter { (_, daysUntil) -> daysUntil <= 3L }
                .sortedBy { it.second }

            if (dueIous.isNotEmpty()) {
                val (leadIou, leadDays) = dueIous.first()
                val title = when {
                    dueIous.size > 1 -> "${dueIous.size} IOUs due soon"
                    leadDays < 0L -> "IOU with ${leadIou.personName} is overdue"
                    leadDays == 0L -> "IOU with ${leadIou.personName} is due today"
                    leadDays == 1L -> "IOU with ${leadIou.personName} is due tomorrow"
                    else -> "IOU with ${leadIou.personName} due in ${leadDays}d"
                }
                val totalRemaining = dueIous.sumOf { it.first.remainingAmount }
                val message = if (dueIous.size == 1) {
                    val direction = if (leadIou.isLent) "owed to you" else "you owe"
                    "${ShiftlyFormatters.formatCurrency(currency, leadIou.remainingAmount)} $direction · Tap to open."
                } else {
                    "${ShiftlyFormatters.formatCurrency(currency, totalRemaining)} remaining · Tap to review IOUs."
                }
                if (ShiftlyNotificationHelper.showIouDueAlert(applicationContext, title, message)) {
                    anyDuePosted = true
                }
            }

            if (anyDuePosted) {
                repository.markDueAlertNotified(todayEpoch)
            }
        }

        return Result.success()
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "shiftly_daily_maintenance"
        private const val IMMEDIATE_WORK_NAME = "shiftly_immediate_maintenance"
        private const val REPEAT_SHIFT_WORK_NAME = "shiftly_repeat_shift_trigger"

        fun scheduleDailyMaintenance(context: Context) {
            val request = PeriodicWorkRequestBuilder<ShiftlyDailyWorker>(
                12L, TimeUnit.HOURS
            ).build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun scheduleRepeatShiftCheck(context: Context, triggerAtMillis: Long) {
            val delayMillis = (triggerAtMillis - System.currentTimeMillis()).coerceAtLeast(1_000L)
            val request = OneTimeWorkRequestBuilder<ShiftlyDailyWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                REPEAT_SHIFT_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        fun triggerImmediateCheck(context: Context) {
            val request = OneTimeWorkRequestBuilder<ShiftlyDailyWorker>().build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}

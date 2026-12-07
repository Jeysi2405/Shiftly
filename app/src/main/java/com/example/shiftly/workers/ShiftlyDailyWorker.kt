package com.example.shiftly.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.notifications.ShiftlyNotificationHelper
import com.example.shiftly.utils.RecurringEngine
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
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

        // 2. Evaluate shift reminder + in-app inbox sync
        val settings = repository.settingsSnapshot.first()
        if (!settings.notificationsEnabled) return Result.success()

        runCatching {
            repository.syncInAppNotifications(now)
        }

        if (!ShiftlyNotificationHelper.canPostNotifications(applicationContext)) {
            return Result.success()
        }

        val lastDays = repository.getNotificationLastDays()

        // Log shift reminder
        val shifts = repository.allShifts.first()
        val hasLoggedToday = shifts.any { it.dateEpochDay == todayEpoch }
        val hour = LocalTime.now().hour

        if (lastDays.lastShiftDay < todayEpoch &&
            RecurringEngine.shouldSendShiftReminder(
                settings = settings,
                hasLoggedShiftToday = hasLoggedToday,
                isTimerRunning = false,
                hourOfDay = hour
            )
        ) {
            if (ShiftlyNotificationHelper.showShiftReminder(applicationContext)) {
                repository.markShiftNotified(todayEpoch)
                val copy = ShiftlyNotificationHelper.formatShiftReminderCopy()
                repository.recordInAppNotification(
                    eventKey = "shift_reminder_$todayEpoch",
                    type = InAppNotificationType.SHIFT_REMINDER,
                    title = copy.title,
                    message = copy.message
                )
            }
        }

        return Result.success()
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "shiftly_daily_maintenance"
        private const val IMMEDIATE_WORK_NAME = "shiftly_immediate_maintenance"
        private const val NEXT_RECURRING_WORK_NAME = "shiftly_next_recurring_execution"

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

        fun triggerImmediateCheck(context: Context) {
            val request = OneTimeWorkRequestBuilder<ShiftlyDailyWorker>().build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        fun scheduleNextRecurringCheck(context: Context, nextDue: LocalDateTime?) {
            val wm = WorkManager.getInstance(context.applicationContext)
            if (nextDue == null) {
                wm.cancelUniqueWork(NEXT_RECURRING_WORK_NAME)
                return
            }
            val delayMillis = RecurringEngine.millisUntilDue(nextDue)
            val request = OneTimeWorkRequestBuilder<ShiftlyDailyWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .build()
            wm.enqueueUniqueWork(
                NEXT_RECURRING_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}

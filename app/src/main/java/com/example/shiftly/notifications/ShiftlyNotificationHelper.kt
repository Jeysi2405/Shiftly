package com.example.shiftly.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.shiftly.MainActivity
import com.example.shiftly.R

data class NotificationCopy(
    val title: String,
    val message: String
)

object ShiftlyNotificationHelper {
    const val CHANNEL_SHIFT = "shift_reminders"
    const val CHANNEL_DUE_ALERTS = "due_date_alerts"
    const val EXTRA_TARGET_ROUTE = "shiftly_target_route"

    const val ROUTE_HOME = "home"
    const val ROUTE_DUTIES = "duties"
    const val ROUTE_WALLETS = "wallets"
    const val ROUTE_RECURRING_BILLS = "recurring_bills"
    const val ROUTE_ACTIVE_LOANS = "active_loans"
    const val ROUTE_UTANG = "utang"
    const val ROUTE_QUICK_ADD_SHIFT = "quick_add_shift"
    const val ROUTE_QUICK_ADD_EXPENSE = "quick_add_expense"
    const val ROUTE_CONFIRM_SCHEDULED_SHIFT = "confirm_scheduled_shift"

    private const val NOTIFICATION_ID_SHIFT = 1002
    private const val NOTIFICATION_ID_BILL_DUE = 1003
    private const val NOTIFICATION_ID_LOAN_DUE = 1004
    private const val NOTIFICATION_ID_IOU_DUE = 1005
    private const val NOTIFICATION_ID_SCHEDULED_SHIFT = 1006

    fun formatShiftReminderCopy(): NotificationCopy =
        NotificationCopy(
            title = "Log Shift Reminder",
            message = "Did you work today? Tap to log your shift hours."
        )

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val shiftChannel = NotificationChannel(
            CHANNEL_SHIFT,
            "Log Shift Reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Daily reminder to log your shift hours."
        }
        val dueChannel = NotificationChannel(
            CHANNEL_DUE_ALERTS,
            "Bills & Loan Due Alerts",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Reminders for upcoming and overdue bills and loans."
        }
        manager.createNotificationChannel(shiftChannel)
        manager.createNotificationChannel(dueChannel)
    }

    fun canPostNotifications(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun launchAppPendingIntent(
        context: Context,
        targetRoute: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TARGET_ROUTE, targetRoute)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showShiftReminder(context: Context): Boolean {
        if (!canPostNotifications(context)) return false
        ensureChannels(context)
        val copy = formatShiftReminderCopy()
        val notification = NotificationCompat.Builder(context, CHANNEL_SHIFT)
            .setSmallIcon(R.drawable.ic_stat_shiftly)
            .setContentTitle(copy.title)
            .setContentText(copy.message)
            .setAutoCancel(true)
            .setContentIntent(launchAppPendingIntent(context, "duties", NOTIFICATION_ID_SHIFT))
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SHIFT, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showScheduledShiftConfirmAlert(context: Context, title: String, message: String): Boolean {
        if (!canPostNotifications(context)) return false
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_SHIFT)
            .setSmallIcon(R.drawable.ic_stat_shiftly)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(
                launchAppPendingIntent(
                    context = context,
                    targetRoute = ROUTE_CONFIRM_SCHEDULED_SHIFT,
                    requestCode = NOTIFICATION_ID_SCHEDULED_SHIFT
                )
            )
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SCHEDULED_SHIFT, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showBillDueAlert(context: Context, title: String, message: String): Boolean {
        if (!canPostNotifications(context)) return false
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_DUE_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_shiftly)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(launchAppPendingIntent(context, "recurring_bills", NOTIFICATION_ID_BILL_DUE))
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_BILL_DUE, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showLoanDueAlert(context: Context, title: String, message: String): Boolean {
        if (!canPostNotifications(context)) return false
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_DUE_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_shiftly)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(launchAppPendingIntent(context, "active_loans", NOTIFICATION_ID_LOAN_DUE))
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_LOAN_DUE, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showIouDueAlert(context: Context, title: String, message: String): Boolean {
        if (!canPostNotifications(context)) return false
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_DUE_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_shiftly)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(launchAppPendingIntent(context, ROUTE_UTANG, NOTIFICATION_ID_IOU_DUE))
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_IOU_DUE, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}

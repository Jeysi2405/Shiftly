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
    private const val NOTIFICATION_ID_SHIFT = 1002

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
        manager.createNotificationChannel(shiftChannel)
    }

    fun canPostNotifications(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun launchAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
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
            .setContentIntent(launchAppPendingIntent(context))
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SHIFT, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}

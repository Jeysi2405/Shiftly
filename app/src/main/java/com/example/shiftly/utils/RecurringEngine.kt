package com.example.shiftly.utils

import com.example.shiftly.data.local.ShiftlySettingsSnapshot

object RecurringEngine {
    fun shouldSendShiftReminder(
        settings: ShiftlySettingsSnapshot,
        hasLoggedShiftToday: Boolean,
        isTimerRunning: Boolean = false,
        hourOfDay: Int,
        minuteOfHour: Int = 0
    ): Boolean {
        val startHour = settings.shiftReminderHour.coerceIn(0, 23)
        val startMinute = settings.shiftReminderMinute.coerceIn(0, 59)
        val startTotal = startHour * 60 + startMinute
        val nowTotal = hourOfDay.coerceIn(0, 23) * 60 + minuteOfHour.coerceIn(0, 59)
        val endTotal = if (startHour >= 6) {
            maxOf(21 * 60 + 59, startTotal + 180).coerceAtMost(23 * 60 + 59)
        } else {
            (startTotal + 240).coerceAtMost(23 * 60 + 59)
        }
        return settings.notificationsEnabled &&
            !hasLoggedShiftToday &&
            !isTimerRunning &&
            nowTotal in startTotal..endTotal
    }
}

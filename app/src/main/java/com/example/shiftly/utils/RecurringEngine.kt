package com.example.shiftly.utils

import com.example.shiftly.data.local.ShiftlySettingsSnapshot

object RecurringEngine {
    fun shouldSendShiftReminder(
        settings: ShiftlySettingsSnapshot,
        hasLoggedShiftToday: Boolean,
        isTimerRunning: Boolean = false,
        hourOfDay: Int
    ): Boolean {
        val startHour = settings.shiftReminderHour.coerceIn(6, 22)
        val endHour = maxOf(21, startHour + 2).coerceAtMost(23)
        return settings.notificationsEnabled &&
            !hasLoggedShiftToday &&
            !isTimerRunning &&
            hourOfDay in startHour..endHour
    }
}

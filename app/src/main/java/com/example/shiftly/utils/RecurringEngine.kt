package com.example.shiftly.utils

import com.example.shiftly.data.local.ShiftlySettingsSnapshot

object RecurringEngine {
    fun shouldSendShiftReminder(
        settings: ShiftlySettingsSnapshot,
        hasLoggedShiftToday: Boolean,
        isTimerRunning: Boolean = false,
        hourOfDay: Int
    ): Boolean {
        return settings.notificationsEnabled &&
            !hasLoggedShiftToday &&
            !isTimerRunning &&
            hourOfDay in 12..21
    }
}

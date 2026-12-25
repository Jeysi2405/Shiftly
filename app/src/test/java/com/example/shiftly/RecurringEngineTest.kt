package com.example.shiftly

import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.utils.RecurringEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurringEngineTest {

    @Test
    fun shouldSendShiftReminder_respectsSettingsAndLoggedShift() {
        val enabled = ShiftlySettingsSnapshot(notificationsEnabled = true)
        assertTrue(RecurringEngine.shouldSendShiftReminder(enabled, hasLoggedShiftToday = false, hourOfDay = 15))
        assertFalse(RecurringEngine.shouldSendShiftReminder(enabled, hasLoggedShiftToday = true, hourOfDay = 15))
        assertFalse(RecurringEngine.shouldSendShiftReminder(enabled, hasLoggedShiftToday = false, hourOfDay = 9))
        assertFalse(RecurringEngine.shouldSendShiftReminder(enabled.copy(notificationsEnabled = false), hasLoggedShiftToday = false, hourOfDay = 15))
    }

    @Test
    fun shouldSendShiftReminder_respectsCustomReminderHour() {
        val evening = ShiftlySettingsSnapshot(notificationsEnabled = true, shiftReminderHour = 19)
        assertFalse(RecurringEngine.shouldSendShiftReminder(evening, hasLoggedShiftToday = false, hourOfDay = 18))
        assertTrue(RecurringEngine.shouldSendShiftReminder(evening, hasLoggedShiftToday = false, hourOfDay = 19))
        assertTrue(RecurringEngine.shouldSendShiftReminder(evening, hasLoggedShiftToday = false, hourOfDay = 21))
    }

    @Test
    fun shouldSendShiftReminder_respectsCustomReminderMinuteAndEarlyHours() {
        val halfPastSix = ShiftlySettingsSnapshot(
            notificationsEnabled = true,
            shiftReminderHour = 18,
            shiftReminderMinute = 30
        )
        assertFalse(RecurringEngine.shouldSendShiftReminder(halfPastSix, hasLoggedShiftToday = false, hourOfDay = 18, minuteOfHour = 15))
        assertTrue(RecurringEngine.shouldSendShiftReminder(halfPastSix, hasLoggedShiftToday = false, hourOfDay = 18, minuteOfHour = 30))

        val nightShift = ShiftlySettingsSnapshot(
            notificationsEnabled = true,
            shiftReminderHour = 2,
            shiftReminderMinute = 15
        )
        assertFalse(RecurringEngine.shouldSendShiftReminder(nightShift, hasLoggedShiftToday = false, hourOfDay = 2, minuteOfHour = 0))
        assertTrue(RecurringEngine.shouldSendShiftReminder(nightShift, hasLoggedShiftToday = false, hourOfDay = 2, minuteOfHour = 15))
    }
}

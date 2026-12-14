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
}

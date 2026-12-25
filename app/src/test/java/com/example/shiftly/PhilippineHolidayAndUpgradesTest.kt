package com.example.shiftly

import com.example.shiftly.data.backup.BackupCodec
import com.example.shiftly.data.backup.BackupPayload
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.local.PreferenceJsonCodec
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.utils.BackupFreshnessHelper
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.ExpenseCategoryCatalog
import com.example.shiftly.utils.PhilippineHolidayCalendar
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhilippineHolidayAndUpgradesTest {

    @Test
    fun philippineHolidayCalendar_detectsFixedAndMovableHolidaysAccurately() {
        val christmas = PhilippineHolidayCalendar.findHoliday(LocalDate.of(2026, 12, 25))
        assertNotNull(christmas)
        assertEquals("Christmas Day", christmas?.name)
        assertEquals(DayType.REGULAR_HOLIDAY, christmas?.dayType)

        val allSaints = PhilippineHolidayCalendar.findHoliday(LocalDate.of(2026, 11, 1))
        assertEquals("All Saints' Day", allSaints?.name)
        assertEquals(DayType.SPECIAL_NON_WORKING, allSaints?.dayType)

        // Easter 2026 is April 5 -> Maundy Thu Apr 2, Good Fri Apr 3, Black Sat Apr 4
        assertEquals(DayType.REGULAR_HOLIDAY, PhilippineHolidayCalendar.findHoliday(LocalDate.of(2026, 4, 2))?.dayType)
        assertEquals("Good Friday", PhilippineHolidayCalendar.findHoliday(LocalDate.of(2026, 4, 3))?.name)
        assertEquals(DayType.SPECIAL_NON_WORKING, PhilippineHolidayCalendar.findHoliday(LocalDate.of(2026, 4, 4))?.dayType)

        // National Heroes Day 2026: last Monday of August is Aug 31
        val heroes = PhilippineHolidayCalendar.findHoliday(LocalDate.of(2026, 8, 31))
        assertEquals("National Heroes Day", heroes?.name)
        assertEquals(DayType.REGULAR_HOLIDAY, heroes?.dayType)

        // Ordinary workday
        assertNull(PhilippineHolidayCalendar.findHoliday(LocalDate.of(2026, 7, 15)))
    }

    @Test
    fun expenseCategoryCatalog_sanitizesDeduplicatesAndKeepsOtherLast() {
        val merged = ExpenseCategoryCatalog.mergedCategories(
            listOf("  Coffee  ", "food", "Pets", "coffee", "", "Groceries")
        )
        assertTrue(merged.contains("Coffee"))
        assertTrue(merged.contains("Pets"))
        assertTrue(merged.contains("Groceries"))
        assertEquals("Other", merged.last())
        assertEquals(1, merged.count { it.equals("Food", ignoreCase = true) })
        assertEquals(1, merged.count { it.equals("Coffee", ignoreCase = true) })

        val withHidden = ExpenseCategoryCatalog.mergedCategories(
            customCategories = listOf("Coffee"),
            hiddenDefaultCategories = listOf("Supplies", "Other")
        )
        assertFalse(withHidden.contains("Supplies"))
        assertTrue(withHidden.contains("Other"))
        assertTrue(withHidden.contains("Coffee"))
    }

    @Test
    fun backupFreshnessHelper_evaluatesFreshStaleAndFirstTimeNudge() {
        val zone = ZoneId.of("UTC")
        val nowMillis = LocalDate.of(2026, 12, 25).atTime(10, 0).atZone(zone).toInstant().toEpochMilli()

        val neverFew = BackupFreshnessHelper.evaluate(0L, totalRecordsCount = 2, nowMillis = nowMillis, zoneId = zone)
        assertFalse(neverFew.needsNudge)
        assertEquals("Not backed up yet", neverFew.subtitle)

        val neverMany = BackupFreshnessHelper.evaluate(0L, totalRecordsCount = 8, nowMillis = nowMillis, zoneId = zone)
        assertTrue(neverMany.needsNudge)

        val today = BackupFreshnessHelper.evaluate(nowMillis, totalRecordsCount = 20, nowMillis = nowMillis, zoneId = zone)
        assertFalse(today.needsNudge)
        assertEquals("Backed up today", today.subtitle)

        val staleMillis = LocalDate.of(2026, 12, 1).atTime(10, 0).atZone(zone).toInstant().toEpochMilli()
        val stale = BackupFreshnessHelper.evaluate(staleMillis, totalRecordsCount = 20, nowMillis = nowMillis, zoneId = zone)
        assertTrue(stale.needsNudge)
        assertEquals(24L, stale.daysSinceBackup)
    }

    @Test
    fun iouEntry_partialPaymentsAndDueDateRoundTripThroughJsonAndBackup() {
        val dueEpoch = LocalDate.of(2027, 1, 15).toEpochDay()
        val partial = IouEntrySetting(
            id = "iou-1",
            personName = "Alex",
            amount = 2000.0,
            isLent = true,
            dateEpochDay = LocalDate.of(2026, 12, 25).toEpochDay(),
            note = "Lunch + bus",
            isSettled = false,
            paidAmount = 750.0,
            dueDateEpochDay = dueEpoch
        )
        assertEquals(750.0, partial.effectivePaidAmount, 0.01)
        assertEquals(1250.0, partial.remainingAmount, 0.01)
        assertFalse(partial.isEffectivelySettled)

        val encoded = PreferenceJsonCodec.encodeIouEntries(listOf(partial))
        val decoded = PreferenceJsonCodec.decodeIouEntries(encoded)
        assertEquals(1, decoded.size)
        assertEquals(750.0, decoded[0].paidAmount, 0.01)
        assertEquals(dueEpoch, decoded[0].dueDateEpochDay)

        val payload = BackupPayload(
            settings = ShiftlySettingsSnapshot(
                cutoffSchedule = com.example.shiftly.utils.CutoffSchedule.CUSTOM,
                customCutoffFirstDay = 7,
                customCutoffSecondDay = 22,
                defaultBreakMinutes = 75,
                shiftReminderHour = 18,
                shiftReminderMinute = 45,
                customExpenseCategories = listOf("Coffee", "Pets"),
                hiddenDefaultExpenseCategories = listOf("Supplies")
            ),
            iouEntries = listOf(partial)
        )
        val restored = BackupCodec.decodeJson(BackupCodec.encodeJson(payload))
        assertEquals(com.example.shiftly.utils.CutoffSchedule.CUSTOM, restored.settings?.cutoffSchedule)
        assertEquals(7, restored.settings?.customCutoffFirstDay)
        assertEquals(22, restored.settings?.customCutoffSecondDay)
        assertEquals(75, restored.settings?.defaultBreakMinutes)
        assertEquals(18, restored.settings?.shiftReminderHour)
        assertEquals(45, restored.settings?.shiftReminderMinute)
        assertEquals(listOf("Coffee", "Pets"), restored.settings?.customExpenseCategories)
        assertEquals(listOf("Supplies"), restored.settings?.hiddenDefaultExpenseCategories)
        assertEquals(1, restored.iouEntries.size)
        assertEquals(750.0, restored.iouEntries[0].paidAmount, 0.01)
        assertEquals(dueEpoch, restored.iouEntries[0].dueDateEpochDay)
    }
}

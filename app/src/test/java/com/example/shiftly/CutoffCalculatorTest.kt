package com.example.shiftly

import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.CutoffDepositTracker
import com.example.shiftly.utils.CutoffSchedule
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CutoffCalculatorTest {

    @Test
    fun resolveCutoffWindow_firstCutoffCoversDay1To15() {
        val window = CutoffCalculator.resolveCutoffWindow(LocalDate.of(2026, 5, 10))
        assertTrue(window.isFirstCutoff)
        assertEquals(LocalDate.of(2026, 5, 1), window.startDate)
        assertEquals(LocalDate.of(2026, 5, 15), window.endDate)
        assertEquals("1st Cutoff × May 1–15", window.label)
    }

    @Test
    fun resolveCutoffWindow_secondCutoffAdaptsToMonthLength() {
        val mayWindow = CutoffCalculator.resolveCutoffWindow(LocalDate.of(2026, 5, 16))
        assertFalse(mayWindow.isFirstCutoff)
        assertEquals(LocalDate.of(2026, 5, 16), mayWindow.startDate)
        assertEquals(LocalDate.of(2026, 5, 31), mayWindow.endDate)

        val febNonLeap = CutoffCalculator.resolveCutoffWindow(LocalDate.of(2025, 2, 20))
        assertEquals(LocalDate.of(2025, 2, 16), febNonLeap.startDate)
        assertEquals(LocalDate.of(2025, 2, 28), febNonLeap.endDate)

        val febLeap = CutoffCalculator.resolveCutoffWindow(LocalDate.of(2024, 2, 20))
        assertEquals(LocalDate.of(2024, 2, 29), febLeap.endDate)
    }

    @Test
    fun summarizeCutoffShifts_resetsWhenMovingAcrossDay15Boundary() {
        val day14 = LocalDate.of(2026, 5, 14).toEpochDay()
        val day15 = LocalDate.of(2026, 5, 15).toEpochDay()
        val day16 = LocalDate.of(2026, 5, 16).toEpochDay()
        val day18 = LocalDate.of(2026, 5, 18).toEpochDay()

        val shifts = listOf(
            ShiftEntity(
                id = 1, dateEpochDay = day14, timeInMillis = 0, timeOutMillis = 0,
                durationMinutes = 240, lockedHourlyRate = 100.0, totalEarned = 400.0
            ),
            ShiftEntity(
                id = 2, dateEpochDay = day15, timeInMillis = 0, timeOutMillis = 0,
                durationMinutes = 180, lockedHourlyRate = 100.0, totalEarned = 300.0
            ),
            ShiftEntity(
                id = 3, dateEpochDay = day16, timeInMillis = 0, timeOutMillis = 0,
                durationMinutes = 300, lockedHourlyRate = 100.0, totalEarned = 500.0
            ),
            ShiftEntity(
                id = 4, dateEpochDay = day18, timeInMillis = 0, timeOutMillis = 0,
                durationMinutes = 120, lockedHourlyRate = 100.0, totalEarned = 200.0
            ),
            // Second shift on day 18 to verify distinct day counting
            ShiftEntity(
                id = 5, dateEpochDay = day18, timeInMillis = 0, timeOutMillis = 0,
                durationMinutes = 60, lockedHourlyRate = 100.0, totalEarned = 100.0
            )
        )

        val firstCutoffSummary = CutoffCalculator.summarizeCutoffShifts(
            shifts = shifts,
            referenceDate = LocalDate.of(2026, 5, 15)
        )
        assertEquals(700.0, firstCutoffSummary.totalEarnings, 0.001)
        assertEquals(2, firstCutoffSummary.shiftDaysCount)
        assertEquals(7.0, firstCutoffSummary.totalHours, 0.001)

        val secondCutoffSummary = CutoffCalculator.summarizeCutoffShifts(
            shifts = shifts,
            referenceDate = LocalDate.of(2026, 5, 20)
        )
        assertEquals(800.0, secondCutoffSummary.totalEarnings, 0.001)
        assertEquals(2, secondCutoffSummary.shiftDaysCount)
        assertEquals(8.0, secondCutoffSummary.totalHours, 0.001)
    }

    @Test
    fun resolveCutoffWindow_supportsCustomSchedules() {
        // 5th & 20th: May 10 falls in May 6–20 (1st cutoff); May 25 falls in May 21–Jun 5 (2nd cutoff)
        val fiveTwentyFirst = CutoffCalculator.resolveCutoffWindow(
            date = LocalDate.of(2026, 5, 10),
            schedule = CutoffSchedule.SEMI_MONTHLY_5_20
        )
        assertTrue(fiveTwentyFirst.isFirstCutoff)
        assertEquals(LocalDate.of(2026, 5, 6), fiveTwentyFirst.startDate)
        assertEquals(LocalDate.of(2026, 5, 20), fiveTwentyFirst.endDate)

        val fiveTwentySecond = CutoffCalculator.resolveCutoffWindow(
            date = LocalDate.of(2026, 5, 25),
            schedule = CutoffSchedule.SEMI_MONTHLY_5_20
        )
        assertFalse(fiveTwentySecond.isFirstCutoff)
        assertEquals(LocalDate.of(2026, 5, 21), fiveTwentySecond.startDate)
        assertEquals(LocalDate.of(2026, 6, 5), fiveTwentySecond.endDate)

        // 10th & 25th: May 4 falls in Apr 26–May 10
        val tenTwentyFive = CutoffCalculator.resolveCutoffWindow(
            date = LocalDate.of(2026, 5, 4),
            schedule = CutoffSchedule.SEMI_MONTHLY_10_25
        )
        assertEquals(LocalDate.of(2026, 4, 26), tenTwentyFive.startDate)
        assertEquals(LocalDate.of(2026, 5, 10), tenTwentyFive.endDate)

        // Weekly: May 14, 2026 (Thursday) -> Mon May 11 – Sun May 17
        val weekly = CutoffCalculator.resolveCutoffWindow(
            date = LocalDate.of(2026, 5, 14),
            schedule = CutoffSchedule.WEEKLY
        )
        assertEquals(LocalDate.of(2026, 5, 11), weekly.startDate)
        assertEquals(LocalDate.of(2026, 5, 17), weekly.endDate)
    }

    @Test
    fun resolveDisplayedPair_returnsAdjacentWindowsForCustomSchedule() {
        val (first, second) = CutoffCalculator.resolveDisplayedPair(
            month = YearMonth.of(2026, 5),
            schedule = CutoffSchedule.SEMI_MONTHLY_10_25
        )
        assertEquals(LocalDate.of(2026, 5, 11), first.startDate)
        assertEquals(LocalDate.of(2026, 5, 25), first.endDate)
        assertEquals(LocalDate.of(2026, 5, 26), second.startDate)
        assertEquals(LocalDate.of(2026, 6, 10), second.endDate)
    }

    @Test
    fun resolveCutoffWindow_supportsCustomCutoffDaysAndEndOfMonth() {
        val customEnd = CutoffCalculator.resolveCutoffWindow(
            date = LocalDate.of(2026, 5, 14),
            schedule = CutoffSchedule.CUSTOM,
            customFirstDay = 12,
            customSecondDay = CutoffCalculator.END_OF_MONTH_DAY
        )
        assertFalse(customEnd.isFirstCutoff)
        assertEquals(LocalDate.of(2026, 5, 13), customEnd.startDate)
        assertEquals(LocalDate.of(2026, 5, 31), customEnd.endDate)

        val customSplit = CutoffCalculator.resolveCutoffWindow(
            date = LocalDate.of(2026, 5, 25),
            schedule = CutoffSchedule.CUSTOM,
            customFirstDay = 7,
            customSecondDay = 22
        )
        assertFalse(customSplit.isFirstCutoff)
        assertEquals(LocalDate.of(2026, 5, 23), customSplit.startDate)
        assertEquals(LocalDate.of(2026, 6, 7), customSplit.endDate)
        assertEquals("Custom (7th & 22nd)", CutoffCalculator.formatScheduleSummary(CutoffSchedule.CUSTOM, 7, 22))
        assertEquals("Custom (12th & End)", CutoffCalculator.formatScheduleSummary(CutoffSchedule.CUSTOM, 12, 31))
    }

    @Test
    fun cutoffDepositTracker_matchesCurrentAndLegacyNotesAndRejectsOtherWindows() {
        val window = CutoffCalculator.resolveCutoffWindow(LocalDate.of(2026, 5, 10))
        val secondWindow = CutoffCalculator.resolveCutoffWindow(LocalDate.of(2026, 5, 20))
        val payrollSource = "Payday"
        val exactNote = CutoffDepositTracker.buildDepositNote(window)
        assertEquals("1st cutoff · May 1–15, 2026", exactNote)

        val exactTransfer = WalletTransferEntity(
            id = 1L,
            fromWallet = payrollSource,
            toWallet = "GCash",
            amount = 7500.0,
            dateEpochDay = LocalDate.of(2026, 5, 15).toEpochDay(),
            note = exactNote
        )
        assertTrue(CutoffDepositTracker.matchesWindow(exactTransfer, window, payrollSource))
        assertFalse(CutoffDepositTracker.matchesWindow(exactTransfer, secondWindow, payrollSource))

        val legacyTransfer = exactTransfer.copy(note = "1st cutoff · May 1–15")
        assertTrue(CutoffDepositTracker.matchesWindow(legacyTransfer, window, payrollSource))

        val nonPayrollTransfer = exactTransfer.copy(fromWallet = "Cash")
        assertFalse(CutoffDepositTracker.matchesWindow(nonPayrollTransfer, window, payrollSource))

        val differentYearLegacy = legacyTransfer.copy(dateEpochDay = LocalDate.of(2025, 5, 15).toEpochDay())
        assertFalse(CutoffDepositTracker.matchesWindow(differentYearLegacy, window, payrollSource))

        val splitTransferTwo = exactTransfer.copy(id = 2L, toWallet = "BDO", amount = 4500.0)
        val otherWindowTransfer = exactTransfer.copy(id = 3L, note = CutoffDepositTracker.buildDepositNote(secondWindow))
        val matchedBatch = CutoffDepositTracker.filterWindowTransfers(
            transfers = listOf(exactTransfer, splitTransferTwo, otherWindowTransfer, nonPayrollTransfer),
            window = window,
            payrollSource = payrollSource
        )
        assertEquals(2, matchedBatch.size)
        assertEquals(12000.0, matchedBatch.sumOf { it.amount }, 0.001)
    }
}

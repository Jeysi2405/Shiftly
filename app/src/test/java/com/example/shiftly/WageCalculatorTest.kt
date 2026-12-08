package com.example.shiftly

import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.WageCalculator
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class WageCalculatorTest {

    private fun millisAt(date: LocalDate, hour: Int, minute: Int = 0): Long =
        ZonedDateTime.of(date, LocalTime.of(hour, minute), ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    @Test
    fun ordinaryDayShift_calculatesExactRegularHours() {
        val date = LocalDate.of(2026, 5, 18)
        val start = millisAt(date, 9)
        val end = millisAt(date, 13) // 4h regular

        val details = WageCalculator.calculateTotalEarned(
            startMillis = start,
            endMillis = end,
            hourlyRate = 100.0,
            dayTypeStr = DayType.ORDINARY.name
        )

        assertEquals(400.0, details.totalEarned, 0.01)
        assertEquals(240L, details.regularMinutes)
        assertEquals(240L, details.regularBaseMinutes)
        assertEquals(0L, details.nightDiffMinutes)
        assertEquals(0L, details.overtimeMinutes)
        assertEquals(400.0, details.regularPay, 0.01)
        assertEquals(0.0, details.nightDiffPay, 0.01)
        assertEquals(0.0, details.overtimePay, 0.01)
        assertEquals(100.0, details.effectiveRegularHourlyRate, 0.01)
        assertEquals(125.0, details.effectiveOvertimeHourlyRate, 0.01)
        assertEquals(details.totalEarned, details.regularPay + details.nightDiffPay + details.overtimePay, 0.01)
    }

    @Test
    fun midnightToNineAmAt96_matchesBaseAllHoursPlusNdAndOtPremiums() {
        // 12:00 AM to 9:00 AM (9h total, 6h NSD 12 AM-6 AM, 1h OT beyond 8h) at ₱96/hr
        // Regular: 9 * 96 = 864.00
        // Night Diff: 6 * 96 * 0.10 = 57.60
        // Overtime: 1 * 96 * 0.25 = 24.00
        // Total: 945.60
        val date = LocalDate.of(2026, 5, 19)
        val start = millisAt(date, 0)
        val end = millisAt(date, 9)

        val details = WageCalculator.calculateTotalEarned(
            startMillis = start,
            endMillis = end,
            hourlyRate = 96.0,
            dayTypeStr = DayType.ORDINARY.name
        )

        assertEquals(540L, details.regularBaseMinutes)
        assertEquals(360L, details.nightDiffMinutes)
        assertEquals(60L, details.overtimeMinutes)
        assertEquals(864.00, details.regularPay, 0.01)
        assertEquals(57.60, details.nightDiffPay, 0.01)
        assertEquals(24.00, details.overtimePay, 0.01)
        assertEquals(945.60, details.totalEarned, 0.01)
        assertEquals(details.totalEarned, details.regularPay + details.nightDiffPay + details.overtimePay, 0.01)
    }

    @Test
    fun doleExample1_ordinaryDayPlusOvertime_matchesOfficialRate() {
        // Daily rate = 755.00 -> Hourly rate = 94.375; 10h base + 2h OT premium = 990.94
        val date = LocalDate.of(2026, 5, 19)
        val start = millisAt(date, 8)
        val end = millisAt(date, 18) // 10h daytime

        val details = WageCalculator.calculateTotalEarned(
            startMillis = start,
            endMillis = end,
            hourlyRate = 755.0 / 8.0,
            dayTypeStr = DayType.ORDINARY.name
        )

        assertEquals(600L, details.regularBaseMinutes)
        assertEquals(0L, details.nightDiffMinutes)
        assertEquals(120L, details.overtimeMinutes)
        assertEquals(943.75, details.regularPay, 0.01)
        assertEquals(47.19, details.overtimePay, 0.01)
        assertEquals(990.94, details.totalEarned, 0.01)
    }

    @Test
    fun doleExample2_ordinaryDayFullNightShift_appliesFixed10PmTo6AmNsd() {
        // Daily rate = 755.00 -> Hourly rate = 94.375; 10 PM - 6 AM (8h NSD @ +10%) = 830.50
        val date = LocalDate.of(2026, 5, 19)
        val start = millisAt(date, 22)
        val end = millisAt(date.plusDays(1), 6)

        val details = WageCalculator.calculateTotalEarned(
            startMillis = start,
            endMillis = end,
            hourlyRate = 755.0 / 8.0,
            dayTypeStr = DayType.ORDINARY.name
        )

        assertEquals(480L, details.regularBaseMinutes)
        assertEquals(480L, details.nightDiffMinutes)
        assertEquals(0L, details.overtimeMinutes)
        assertEquals(755.00, details.regularPay, 0.01)
        assertEquals(75.50, details.nightDiffPay, 0.01)
        assertEquals(830.50, details.totalEarned, 0.01)
    }

    @Test
    fun doleExample3_specialNonWorkingHolidayPlusOvertime_applies130And169Percent() {
        // Daily rate = 755.00 -> Hourly rate = 94.375; 9h @ 130% = 1104.19; 1h OT premium (+30% of 130%) = 36.81; Total = 1140.99
        val date = LocalDate.of(2026, 5, 19)
        val start = millisAt(date, 8)
        val end = millisAt(date, 17) // 9h daytime

        val details = WageCalculator.calculateTotalEarned(
            startMillis = start,
            endMillis = end,
            hourlyRate = 755.0 / 8.0,
            dayTypeStr = DayType.SPECIAL_NON_WORKING.name
        )

        assertEquals(540L, details.regularBaseMinutes)
        assertEquals(60L, details.overtimeMinutes)
        assertEquals(1104.19, details.regularPay, 0.01)
        assertEquals(36.81, details.overtimePay, 0.01)
        assertEquals(1140.99, details.totalEarned, 0.01)
    }

    @Test
    fun doleExample4_regularHolidayPlusOvertimeAndNsd_matchesOfficialRate() {
        // Daily rate = 755.00 -> Hourly rate = 94.375
        // 2:00 AM - 12:00 PM (10h): 10h base @ 200% = 1887.50, 2h OT premium = 113.25, 4h NSD = 75.50 -> Total = 2076.25
        val date = LocalDate.of(2026, 5, 19)
        val start = millisAt(date, 2)
        val end = millisAt(date, 12)

        val details = WageCalculator.calculateTotalEarned(
            startMillis = start,
            endMillis = end,
            hourlyRate = 755.0 / 8.0,
            dayTypeStr = DayType.REGULAR_HOLIDAY.name
        )

        assertEquals(600L, details.regularBaseMinutes)
        assertEquals(240L, details.nightDiffMinutes)
        assertEquals(120L, details.overtimeMinutes)
        assertEquals(1887.50, details.regularPay, 0.01)
        assertEquals(113.25, details.overtimePay, 0.01)
        assertEquals(75.50, details.nightDiffPay, 0.01)
        assertEquals(2076.25, details.totalEarned, 0.01)
    }

    @Test
    fun restDayAndCombinedHolidayRestRates_applyFixedDoleMultipliers() {
        val date = LocalDate.of(2026, 5, 18)
        val start = millisAt(date, 8)
        val end = millisAt(date, 18) // 10h daytime (10h base + 2h OT premium)

        val restDay = WageCalculator.calculateTotalEarned(start, end, 100.0, DayType.REST_DAY.name)
        assertEquals(1300.0, restDay.regularPay, 0.01) // 10 * 130
        assertEquals(78.0, restDay.overtimePay, 0.01)  // 2 * 130 * 0.30
        assertEquals(1378.0, restDay.totalEarned, 0.01)

        val specialRest = WageCalculator.calculateTotalEarned(start, end, 100.0, DayType.SPECIAL_NON_WORKING_REST.name)
        assertEquals(1500.0, specialRest.regularPay, 0.01) // 10 * 150
        assertEquals(90.0, specialRest.overtimePay, 0.01)  // 2 * 150 * 0.30
        assertEquals(1590.0, specialRest.totalEarned, 0.01)

        val regHolidayRest = WageCalculator.calculateTotalEarned(start, end, 100.0, DayType.REGULAR_HOLIDAY_REST.name)
        assertEquals(2600.0, regHolidayRest.regularPay, 0.01) // 10 * 260
        assertEquals(156.0, regHolidayRest.overtimePay, 0.01) // 2 * 260 * 0.30
        assertEquals(2756.0, regHolidayRest.totalEarned, 0.01)
    }

    @Test
    fun midnightToSixAmPreset_calculatesFullRegularBasePlusFullNightDiff() {
        val date = LocalDate.of(2026, 5, 18)
        val start = millisAt(date, 0) // 12:00 AM
        val end = millisAt(date, 6)   // 6:00 AM (6h total, all inside 10 PM - 6 AM)

        val details = WageCalculator.calculateTotalEarned(
            startMillis = start,
            endMillis = end,
            hourlyRate = 100.0,
            dayTypeStr = DayType.ORDINARY.name
        )

        assertEquals(360L, details.regularBaseMinutes)
        assertEquals(360L, details.nightDiffMinutes)
        assertEquals(0L, details.overtimeMinutes)
        assertEquals(600.0, details.regularPay, 0.01)
        assertEquals(60.0, details.nightDiffPay, 0.01)
        assertEquals(0.0, details.overtimePay, 0.01)
        assertEquals(660.0, details.totalEarned, 0.01)
        assertEquals(details.totalEarned, details.regularPay + details.nightDiffPay + details.overtimePay, 0.01)
    }

    @Test
    fun tenPmToEightAmShift_calculatesReceiptRegularNightDiffAndOvertime() {
        val date = LocalDate.of(2026, 5, 18)
        val start = millisAt(date, 22) // 10:00 PM
        val end = millisAt(date.plusDays(1), 8) // 8:00 AM (10h total: 10h base + 8h ND + 2h OT)

        val details = WageCalculator.calculateTotalEarned(
            startMillis = start,
            endMillis = end,
            hourlyRate = 100.0,
            dayTypeStr = DayType.ORDINARY.name
        )

        assertEquals(600L, details.regularBaseMinutes)
        assertEquals(480L, details.nightDiffMinutes)
        assertEquals(120L, details.overtimeMinutes)
        assertEquals(1000.0, details.regularPay, 0.01)
        assertEquals(80.0, details.nightDiffPay, 0.01)
        assertEquals(50.0, details.overtimePay, 0.01)
        assertEquals(1130.0, details.totalEarned, 0.01)
        assertEquals(details.totalEarned, details.regularPay + details.nightDiffPay + details.overtimePay, 0.01)
    }
}

package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.temporal.TemporalAdjusters

@Immutable
data class PhilippineHoliday(
    val name: String,
    val dayType: DayType
)

/**
 * Pure offline Philippine holiday detector for fixed and movable nationwide holidays
 * (Regular Holidays and Special Non-Working Days) under Philippine labor rules.
 */
object PhilippineHolidayCalendar {

    fun findHoliday(date: LocalDate): PhilippineHoliday? {
        val month = date.month
        val day = date.dayOfMonth

        // Fixed Regular Holidays (200%)
        when {
            month == Month.JANUARY && day == 1 ->
                return PhilippineHoliday("New Year's Day", DayType.REGULAR_HOLIDAY)
            month == Month.APRIL && day == 9 ->
                return PhilippineHoliday("Araw ng Kagitingan", DayType.REGULAR_HOLIDAY)
            month == Month.MAY && day == 1 ->
                return PhilippineHoliday("Labor Day", DayType.REGULAR_HOLIDAY)
            month == Month.JUNE && day == 12 ->
                return PhilippineHoliday("Independence Day", DayType.REGULAR_HOLIDAY)
            month == Month.NOVEMBER && day == 30 ->
                return PhilippineHoliday("Bonifacio Day", DayType.REGULAR_HOLIDAY)
            month == Month.DECEMBER && day == 25 ->
                return PhilippineHoliday("Christmas Day", DayType.REGULAR_HOLIDAY)
            month == Month.DECEMBER && day == 30 ->
                return PhilippineHoliday("Rizal Day", DayType.REGULAR_HOLIDAY)
        }

        // Movable Regular Holiday: National Heroes Day (last Monday of August)
        if (month == Month.AUGUST) {
            val nationalHeroesDay = LocalDate.of(date.year, Month.AUGUST, 1)
                .with(TemporalAdjusters.lastInMonth(DayOfWeek.MONDAY))
            if (date == nationalHeroesDay) {
                return PhilippineHoliday("National Heroes Day", DayType.REGULAR_HOLIDAY)
            }
        }

        // Movable Holy Week Holidays (Easter-based)
        if (month == Month.MARCH || month == Month.APRIL) {
            val easter = computeGregorianEaster(date.year)
            when (date) {
                easter.minusDays(3) ->
                    return PhilippineHoliday("Maundy Thursday", DayType.REGULAR_HOLIDAY)
                easter.minusDays(2) ->
                    return PhilippineHoliday("Good Friday", DayType.REGULAR_HOLIDAY)
                easter.minusDays(1) ->
                    return PhilippineHoliday("Black Saturday", DayType.SPECIAL_NON_WORKING)
            }
        }

        // Fixed Special Non-Working Days (130%)
        return when {
            month == Month.FEBRUARY && day == 25 ->
                PhilippineHoliday("EDSA Anniversary", DayType.SPECIAL_NON_WORKING)
            month == Month.AUGUST && day == 21 ->
                PhilippineHoliday("Ninoy Aquino Day", DayType.SPECIAL_NON_WORKING)
            month == Month.NOVEMBER && day == 1 ->
                PhilippineHoliday("All Saints' Day", DayType.SPECIAL_NON_WORKING)
            month == Month.NOVEMBER && day == 2 ->
                PhilippineHoliday("All Souls' Day", DayType.SPECIAL_NON_WORKING)
            month == Month.DECEMBER && day == 8 ->
                PhilippineHoliday("Immaculate Conception", DayType.SPECIAL_NON_WORKING)
            month == Month.DECEMBER && day == 24 ->
                PhilippineHoliday("Christmas Eve", DayType.SPECIAL_NON_WORKING)
            month == Month.DECEMBER && day == 31 ->
                PhilippineHoliday("New Year's Eve", DayType.SPECIAL_NON_WORKING)
            else -> null
        }
    }

    /**
     * Anonymous Gregorian algorithm (Meeus/Jones/Butcher) for Easter Sunday.
     */
    internal fun computeGregorianEaster(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(year, month, day)
    }
}

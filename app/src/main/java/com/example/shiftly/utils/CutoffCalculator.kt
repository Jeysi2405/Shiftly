package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import com.example.shiftly.data.local.ShiftEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class CutoffSchedule(
    val key: String,
    val label: String,
    val subtitle: String
) {
    SEMI_MONTHLY_1_15("SEMI_1_15", "1st & 15th", "1–15 and 16–end of month"),
    SEMI_MONTHLY_5_20("SEMI_5_20", "5th & 20th", "6–20 and 21–5"),
    SEMI_MONTHLY_10_25("SEMI_10_25", "10th & 25th", "11–25 and 26–10"),
    WEEKLY("WEEKLY", "Weekly", "Monday to Sunday");

    companion object {
        fun fromStored(raw: String?): CutoffSchedule =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) || it.name.equals(raw?.trim(), ignoreCase = true) }
                ?: SEMI_MONTHLY_1_15
    }
}

@Immutable
data class CutoffWindow(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val isFirstCutoff: Boolean,
    val label: String,
    val shortTitle: String = if (isFirstCutoff) "1st cutoff" else "2nd cutoff",
    val shortRange: String = "",
    val key: String = "SEMI_$endDate"
)

@Immutable
data class CutoffShiftSummary(
    val window: CutoffWindow,
    val totalEarnings: Double,
    val shiftDaysCount: Int,
    val totalHours: Double
)

object CutoffCalculator {

    private fun formatShortRange(start: LocalDate, end: LocalDate, locale: Locale): String {
        val startMonth = start.month.getDisplayName(TextStyle.SHORT, locale)
        val endMonth = end.month.getDisplayName(TextStyle.SHORT, locale)
        return if (start.month == end.month) {
            "$startMonth ${start.dayOfMonth}–${end.dayOfMonth}"
        } else {
            "$startMonth ${start.dayOfMonth}–$endMonth ${end.dayOfMonth}"
        }
    }

    /**
     * Resolves the active cutoff window containing [date] for the given [schedule].
     * Defaults to 1st–15th and 16th–End of Month.
     */
    fun resolveCutoffWindow(
        date: LocalDate,
        locale: Locale = Locale.ENGLISH,
        schedule: CutoffSchedule = CutoffSchedule.SEMI_MONTHLY_1_15
    ): CutoffWindow {
        val ym = YearMonth.from(date)
        return when (schedule) {
            CutoffSchedule.SEMI_MONTHLY_1_15 -> {
                val anchor1 = ym.atDay(15)
                val anchor2 = ym.atEndOfMonth()
                val isFirst = !date.isAfter(anchor1)
                val startDate = if (isFirst) ym.atDay(1) else ym.atDay(16)
                val endDate = if (isFirst) anchor1 else anchor2
                val range = formatShortRange(startDate, endDate, locale)
                val order = if (isFirst) "1st Cutoff" else "2nd Cutoff"
                CutoffWindow(
                    startDate = startDate,
                    endDate = endDate,
                    isFirstCutoff = isFirst,
                    label = "$order • $range",
                    shortTitle = if (isFirst) "1st cutoff" else "2nd cutoff",
                    shortRange = range,
                    key = "SEMI_$endDate"
                )
            }
            CutoffSchedule.SEMI_MONTHLY_5_20 -> resolveSplitMonthCutoff(date, firstEndDay = 5, secondEndDay = 20, locale = locale)
            CutoffSchedule.SEMI_MONTHLY_10_25 -> resolveSplitMonthCutoff(date, firstEndDay = 10, secondEndDay = 25, locale = locale)
            CutoffSchedule.WEEKLY -> {
                val startDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val endDate = startDate.plusDays(6)
                val range = formatShortRange(startDate, endDate, locale)
                CutoffWindow(
                    startDate = startDate,
                    endDate = endDate,
                    isFirstCutoff = true,
                    label = "This week • $range",
                    shortTitle = "This week",
                    shortRange = range,
                    key = "WEEK_$endDate"
                )
            }
        }
    }

    private fun resolveSplitMonthCutoff(
        date: LocalDate,
        firstEndDay: Int,
        secondEndDay: Int,
        locale: Locale
    ): CutoffWindow {
        val ym = YearMonth.from(date)
        val day = date.dayOfMonth
        val (startDate, endDate, isFirst) = when {
            day <= firstEndDay -> {
                val prev = ym.minusMonths(1)
                Triple(prev.atDay(secondEndDay + 1), ym.atDay(firstEndDay), false)
            }
            day <= secondEndDay -> {
                Triple(ym.atDay(firstEndDay + 1), ym.atDay(secondEndDay), true)
            }
            else -> {
                val next = ym.plusMonths(1)
                Triple(ym.atDay(secondEndDay + 1), next.atDay(firstEndDay), false)
            }
        }
        val range = formatShortRange(startDate, endDate, locale)
        val order = if (isFirst) "1st Cutoff" else "2nd Cutoff"
        return CutoffWindow(
            startDate = startDate,
            endDate = endDate,
            isFirstCutoff = isFirst,
            label = "$order • $range",
            shortTitle = if (isFirst) "1st cutoff" else "2nd cutoff",
            shortRange = range,
            key = "SEMI_$endDate"
        )
    }

    /**
     * Resolves the pair of cutoff windows shown side-by-side on the Work Shift screen for [month].
     */
    fun resolveDisplayedPair(
        month: YearMonth,
        schedule: CutoffSchedule,
        referenceToday: LocalDate = LocalDate.now(),
        locale: Locale = Locale.ENGLISH
    ): Pair<CutoffWindow, CutoffWindow> {
        return when (schedule) {
            CutoffSchedule.SEMI_MONTHLY_1_15 -> {
                resolveCutoffWindow(month.atDay(1), locale, schedule) to
                    resolveCutoffWindow(month.atDay(16), locale, schedule)
            }
            CutoffSchedule.SEMI_MONTHLY_5_20 -> {
                val first = resolveCutoffWindow(month.atDay(6), locale, schedule)
                val second = resolveCutoffWindow(month.atDay(21), locale, schedule)
                first to second
            }
            CutoffSchedule.SEMI_MONTHLY_10_25 -> {
                val first = resolveCutoffWindow(month.atDay(11), locale, schedule)
                val second = resolveCutoffWindow(month.atDay(26), locale, schedule)
                first to second
            }
            CutoffSchedule.WEEKLY -> {
                val anchor = if (YearMonth.from(referenceToday) == month) {
                    referenceToday
                } else {
                    month.atEndOfMonth()
                }
                val currentWeek = resolveCutoffWindow(anchor, locale, schedule)
                val prevStart = currentWeek.startDate.minusDays(7)
                val prevEnd = currentWeek.startDate.minusDays(1)
                val prevRange = formatShortRange(prevStart, prevEnd, locale)
                val prevWeek = CutoffWindow(
                    startDate = prevStart,
                    endDate = prevEnd,
                    isFirstCutoff = false,
                    label = "Last week • $prevRange",
                    shortTitle = "Last week",
                    shortRange = prevRange,
                    key = "WEEK_$prevEnd"
                )
                prevWeek to currentWeek
            }
        }
    }

    fun summarizeWindow(
        shifts: List<ShiftEntity>,
        window: CutoffWindow
    ): CutoffShiftSummary {
        val startEpoch = window.startDate.toEpochDay()
        val endEpoch = window.endDate.toEpochDay()
        val cutoffShifts = shifts.filter { it.dateEpochDay in startEpoch..endEpoch }
        return CutoffShiftSummary(
            window = window,
            totalEarnings = cutoffShifts.sumOf { it.totalEarned },
            shiftDaysCount = cutoffShifts.map { it.dateEpochDay }.distinct().size,
            totalHours = cutoffShifts.sumOf { it.durationMinutes } / 60.0
        )
    }

    fun summarizeCutoffShifts(
        shifts: List<ShiftEntity>,
        referenceDate: LocalDate = LocalDate.now(),
        locale: Locale = Locale.ENGLISH,
        schedule: CutoffSchedule = CutoffSchedule.SEMI_MONTHLY_1_15
    ): CutoffShiftSummary {
        val window = resolveCutoffWindow(referenceDate, locale, schedule)
        return summarizeWindow(shifts, window)
    }
}

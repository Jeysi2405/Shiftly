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
    WEEKLY("WEEKLY", "Weekly", "Monday to Sunday"),
    CUSTOM("CUSTOM", "Custom", "Pick your own cutoff end days");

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

    const val END_OF_MONTH_DAY = 31

    fun normalizeCustomDays(firstEndDay: Int, secondEndDay: Int): Pair<Int, Int> {
        val safeFirst = firstEndDay.coerceIn(1, 27)
        val safeSecond = secondEndDay.coerceIn(safeFirst + 1, END_OF_MONTH_DAY)
        return safeFirst to safeSecond
    }

    fun formatOrdinalDay(day: Int): String {
        if (day >= END_OF_MONTH_DAY) return "End"
        val mod100 = day % 100
        val suffix = if (mod100 in 11..13) {
            "th"
        } else {
            when (day % 10) {
                1 -> "st"
                2 -> "nd"
                3 -> "rd"
                else -> "th"
            }
        }
        return "$day$suffix"
    }

    fun formatScheduleSummary(
        schedule: CutoffSchedule,
        customFirstDay: Int = 15,
        customSecondDay: Int = END_OF_MONTH_DAY
    ): String {
        if (schedule != CutoffSchedule.CUSTOM) return schedule.label
        val (d1, d2) = normalizeCustomDays(customFirstDay, customSecondDay)
        val secondLabel = if (d2 >= END_OF_MONTH_DAY) "End" else formatOrdinalDay(d2)
        return "Custom (${formatOrdinalDay(d1)} & $secondLabel)"
    }

    fun formatCustomRangePreview(
        customFirstDay: Int,
        customSecondDay: Int
    ): String {
        val (d1, d2) = normalizeCustomDays(customFirstDay, customSecondDay)
        return if (d2 >= END_OF_MONTH_DAY) {
            "1–$d1 and ${d1 + 1}–end of month"
        } else {
            "${d1 + 1}–$d2 and ${d2 + 1}–$d1"
        }
    }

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
        schedule: CutoffSchedule = CutoffSchedule.SEMI_MONTHLY_1_15,
        customFirstDay: Int = 15,
        customSecondDay: Int = END_OF_MONTH_DAY
    ): CutoffWindow {
        val ym = YearMonth.from(date)
        return when (schedule) {
            CutoffSchedule.SEMI_MONTHLY_1_15 -> {
                resolveEndOfMonthCutoff(date, firstEndDay = 15, locale = locale)
            }
            CutoffSchedule.SEMI_MONTHLY_5_20 -> resolveSplitMonthCutoff(date, firstEndDay = 5, secondEndDay = 20, locale = locale)
            CutoffSchedule.SEMI_MONTHLY_10_25 -> resolveSplitMonthCutoff(date, firstEndDay = 10, secondEndDay = 25, locale = locale)
            CutoffSchedule.CUSTOM -> {
                val (d1, d2) = normalizeCustomDays(customFirstDay, customSecondDay)
                if (d2 >= END_OF_MONTH_DAY) {
                    resolveEndOfMonthCutoff(date, firstEndDay = d1, locale = locale)
                } else {
                    resolveSplitMonthCutoff(date, firstEndDay = d1, secondEndDay = d2, locale = locale)
                }
            }
            CutoffSchedule.WEEKLY -> {
                val startDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val endDate = startDate.plusDays(6)
                val range = formatShortRange(startDate, endDate, locale)
                CutoffWindow(
                    startDate = startDate,
                    endDate = endDate,
                    isFirstCutoff = true,
                    label = "This week × $range",
                    shortTitle = "This week",
                    shortRange = range,
                    key = "WEEK_$endDate"
                )
            }
        }
    }

    private fun resolveEndOfMonthCutoff(
        date: LocalDate,
        firstEndDay: Int,
        locale: Locale
    ): CutoffWindow {
        val ym = YearMonth.from(date)
        val anchor1 = ym.atDay(firstEndDay.coerceIn(1, ym.lengthOfMonth()))
        val anchor2 = ym.atEndOfMonth()
        val isFirst = !date.isAfter(anchor1)
        val startDate = if (isFirst) ym.atDay(1) else anchor1.plusDays(1)
        val endDate = if (isFirst) anchor1 else anchor2
        val range = formatShortRange(startDate, endDate, locale)
        val order = if (isFirst) "1st Cutoff" else "2nd Cutoff"
        return CutoffWindow(
            startDate = startDate,
            endDate = endDate,
            isFirstCutoff = isFirst,
            label = "$order × $range",
            shortTitle = if (isFirst) "1st cutoff" else "2nd cutoff",
            shortRange = range,
            key = "SEMI_$endDate"
        )
    }

    private fun resolveSplitMonthCutoff(
        date: LocalDate,
        firstEndDay: Int,
        secondEndDay: Int,
        locale: Locale
    ): CutoffWindow {
        val ym = YearMonth.from(date)
        val end1ThisMonth = ym.atDay(firstEndDay.coerceIn(1, ym.lengthOfMonth()))
        val end2ThisMonth = ym.atDay(secondEndDay.coerceIn(1, ym.lengthOfMonth()))
        val (startDate, endDate, isFirst) = when {
            !date.isAfter(end1ThisMonth) -> {
                val prev = ym.minusMonths(1)
                val prevEnd2 = prev.atDay(secondEndDay.coerceIn(1, prev.lengthOfMonth()))
                Triple(prevEnd2.plusDays(1), end1ThisMonth, false)
            }
            !date.isAfter(end2ThisMonth) -> {
                Triple(end1ThisMonth.plusDays(1), end2ThisMonth, true)
            }
            else -> {
                val next = ym.plusMonths(1)
                val nextEnd1 = next.atDay(firstEndDay.coerceIn(1, next.lengthOfMonth()))
                Triple(end2ThisMonth.plusDays(1), nextEnd1, false)
            }
        }
        val range = formatShortRange(startDate, endDate, locale)
        val order = if (isFirst) "1st Cutoff" else "2nd Cutoff"
        return CutoffWindow(
            startDate = startDate,
            endDate = endDate,
            isFirstCutoff = isFirst,
            label = "$order × $range",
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
        locale: Locale = Locale.ENGLISH,
        customFirstDay: Int = 15,
        customSecondDay: Int = END_OF_MONTH_DAY
    ): Pair<CutoffWindow, CutoffWindow> {
        return when (schedule) {
            CutoffSchedule.SEMI_MONTHLY_1_15 -> {
                resolveEndOfMonthCutoff(month.atDay(1), firstEndDay = 15, locale = locale) to
                    resolveEndOfMonthCutoff(month.atDay(16), firstEndDay = 15, locale = locale)
            }
            CutoffSchedule.SEMI_MONTHLY_5_20 -> {
                val first = resolveSplitMonthCutoff(month.atDay(6), firstEndDay = 5, secondEndDay = 20, locale = locale)
                val second = resolveSplitMonthCutoff(month.atDay(21), firstEndDay = 5, secondEndDay = 20, locale = locale)
                first to second
            }
            CutoffSchedule.SEMI_MONTHLY_10_25 -> {
                val first = resolveSplitMonthCutoff(month.atDay(11), firstEndDay = 10, secondEndDay = 25, locale = locale)
                val second = resolveSplitMonthCutoff(month.atDay(26), firstEndDay = 10, secondEndDay = 25, locale = locale)
                first to second
            }
            CutoffSchedule.CUSTOM -> {
                val (d1, d2) = normalizeCustomDays(customFirstDay, customSecondDay)
                if (d2 >= END_OF_MONTH_DAY) {
                    val end1 = month.atDay(d1.coerceAtMost(month.lengthOfMonth()))
                    val first = resolveEndOfMonthCutoff(month.atDay(1), firstEndDay = d1, locale = locale)
                    val second = resolveEndOfMonthCutoff(end1.plusDays(1), firstEndDay = d1, locale = locale)
                    first to second
                } else {
                    val end1 = month.atDay(d1.coerceAtMost(month.lengthOfMonth()))
                    val end2 = month.atDay(d2.coerceAtMost(month.lengthOfMonth()))
                    val firstStart = end1.plusDays(1)
                    val firstRange = formatShortRange(firstStart, end2, locale)
                    val first = CutoffWindow(
                        startDate = firstStart,
                        endDate = end2,
                        isFirstCutoff = true,
                        label = "1st Cutoff × $firstRange",
                        shortTitle = "1st cutoff",
                        shortRange = firstRange,
                        key = "SEMI_$end2"
                    )
                    val nextMonth = month.plusMonths(1)
                    val secondStart = end2.plusDays(1)
                    val secondEnd = nextMonth.atDay(d1.coerceAtMost(nextMonth.lengthOfMonth()))
                    val secondRange = formatShortRange(secondStart, secondEnd, locale)
                    val second = CutoffWindow(
                        startDate = secondStart,
                        endDate = secondEnd,
                        isFirstCutoff = false,
                        label = "2nd Cutoff × $secondRange",
                        shortTitle = "2nd cutoff",
                        shortRange = secondRange,
                        key = "SEMI_$secondEnd"
                    )
                    first to second
                }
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
                    label = "Last week × $prevRange",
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
        schedule: CutoffSchedule = CutoffSchedule.SEMI_MONTHLY_1_15,
        customFirstDay: Int = 15,
        customSecondDay: Int = END_OF_MONTH_DAY
    ): CutoffShiftSummary {
        val window = resolveCutoffWindow(
            date = referenceDate,
            locale = locale,
            schedule = schedule,
            customFirstDay = customFirstDay,
            customSecondDay = customSecondDay
        )
        return summarizeWindow(shifts, window)
    }
}

object CutoffDepositTracker {
    fun buildDepositNote(window: CutoffWindow): String {
        val title = window.shortTitle.ifBlank { if (window.isFirstCutoff) "1st cutoff" else "2nd cutoff" }
        val range = window.shortRange.ifBlank { "${window.startDate}–${window.endDate}" }
        return "$title · $range, ${window.endDate.year}"
    }

    fun matchesWindow(
        transfer: com.example.shiftly.data.local.WalletTransferEntity,
        window: CutoffWindow,
        payrollSource: String
    ): Boolean {
        if (!transfer.fromWallet.equals(payrollSource, ignoreCase = true)) return false
        val note = transfer.note.trim()
        if (note.equals(buildDepositNote(window), ignoreCase = true)) return true
        val legacy = "${window.shortTitle} · ${window.shortRange}"
        if (note.equals(legacy, ignoreCase = true)) {
            val txYear = LocalDate.ofEpochDay(transfer.dateEpochDay).year
            if (txYear == window.endDate.year || txYear == window.startDate.year) return true
        }
        return false
    }

    fun filterWindowTransfers(
        transfers: List<com.example.shiftly.data.local.WalletTransferEntity>,
        window: CutoffWindow,
        payrollSource: String
    ): List<com.example.shiftly.data.local.WalletTransferEntity> =
        transfers.filter { matchesWindow(it, window, payrollSource) }
}

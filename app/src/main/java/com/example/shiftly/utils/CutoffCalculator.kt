package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import com.example.shiftly.data.local.ShiftEntity
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Immutable
data class CutoffWindow(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val isFirstCutoff: Boolean,
    val label: String,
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

    /**
     * Resolves the semi-monthly cutoff window containing [date]:
     * 1st Cutoff = 1st–15th, 2nd Cutoff = 16th–End of Month.
     */
    fun resolveCutoffWindow(
        date: LocalDate,
        locale: Locale = Locale.ENGLISH
    ): CutoffWindow {
        val ym = YearMonth.from(date)
        val anchor1 = ym.atDay(15)
        val anchor2 = ym.atEndOfMonth()
        val isFirst = !date.isAfter(anchor1)
        val startDate = if (isFirst) ym.atDay(1) else ym.atDay(16)
        val endDate = if (isFirst) anchor1 else anchor2
        val monthShort = endDate.month.getDisplayName(TextStyle.SHORT, locale)
        val cutoffOrder = if (isFirst) "1st Cutoff" else "2nd Cutoff"
        return CutoffWindow(
            startDate = startDate,
            endDate = endDate,
            isFirstCutoff = isFirst,
            label = "$cutoffOrder • $monthShort ${startDate.dayOfMonth}–${endDate.dayOfMonth}",
            key = "SEMI_$endDate"
        )
    }

    fun summarizeCutoffShifts(
        shifts: List<ShiftEntity>,
        referenceDate: LocalDate = LocalDate.now(),
        locale: Locale = Locale.ENGLISH
    ): CutoffShiftSummary {
        val window = resolveCutoffWindow(referenceDate, locale)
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
}

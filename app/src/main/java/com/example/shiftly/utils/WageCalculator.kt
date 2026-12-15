package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.ZoneId

enum class DayType(
    val label: String,
    val holidayBadge: String? = null,
    val shortLabel: String = label
) {
    ORDINARY("Regular Day", "Base", "Regular Day"),
    SPECIAL_NON_WORKING("Special Non-Working Holiday", "+30%", "SNW Day"),
    REGULAR_HOLIDAY("Regular Holiday", "2× Pay", "Regular Holiday"),
    SPECIAL_WORKING("Special Working Holiday", null, "SW Day"),
    SPECIAL_WORKING_REST("Special Working + Rest Day", "+30%", "SW + Rest"),
    SPECIAL_NON_WORKING_REST("Special Non-Working + Rest Day", "+50%", "SNW + Rest"),
    REGULAR_HOLIDAY_REST("Regular Holiday + Rest Day", "+160%", "RH + Rest"),
    REST_DAY("Rest Day", null, "Rest Day");

    companion object {
        val orderedForSelection: List<DayType> = listOf(
            ORDINARY,
            SPECIAL_NON_WORKING,
            REGULAR_HOLIDAY,
            SPECIAL_WORKING_REST,
            SPECIAL_NON_WORKING_REST,
            REGULAR_HOLIDAY_REST
        )
    }
}

@Immutable
data class WageDetails(
    val totalEarned: Double,
    val regularMinutes: Long,
    val nightDiffMinutes: Long,
    val overtimeMinutes: Long,
    val regularBaseMinutes: Long = 0L,
    val regularPay: Double = 0.0,
    val nightDiffPay: Double = 0.0,
    val overtimePay: Double = 0.0,
    val effectiveRegularHourlyRate: Double = 0.0,
    val effectiveOvertimeHourlyRate: Double = 0.0
)

/**
 * Computes shift earnings where base pay covers all worked hours while Night Differential
 * and Overtime add their respective premiums:
 * - Regular: totalHours * baseHourlyRate
 * - Night Differential (10:00 PM to 6:00 AM): nightDiffHours * baseHourlyRate * 0.10
 * - Overtime (beyond 8 hours): overtimeHours * baseHourlyRate * otPremiumFactor (0.25 on ordinary days)
 * - Total: Regular + Night Differential + Overtime
 */
object WageCalculator {
    const val FIXED_NIGHT_DIFF_START_HOUR = 22 // 10:00 PM
    const val FIXED_NIGHT_DIFF_END_HOUR = 6    // 6:00 AM
    const val FIXED_NIGHT_DIFF_MULTIPLIER = 1.10 // +10% NSD
    const val FIXED_ORDINARY_OVERTIME_MULTIPLIER = 1.25 // +25% Ordinary OT
    const val FIXED_HOLIDAY_REST_OT_FACTOR = 1.30 // +30% of applicable day rate

    fun calculateTotalEarned(
        startMillis: Long,
        endMillis: Long,
        hourlyRate: Double,
        dayTypeStr: String
    ): WageDetails {
        val type = try {
            DayType.valueOf(dayTypeStr)
        } catch (_: Exception) {
            DayType.ORDINARY
        }

        // Day multipliers for base hourly rate
        val regularMultiplier = when (type) {
            DayType.ORDINARY -> 1.00
            DayType.REST_DAY -> 1.30
            DayType.SPECIAL_NON_WORKING -> 1.30
            DayType.SPECIAL_NON_WORKING_REST -> 1.50
            DayType.REGULAR_HOLIDAY -> 2.00
            DayType.REGULAR_HOLIDAY_REST -> 2.60
            DayType.SPECIAL_WORKING -> 1.00
            DayType.SPECIAL_WORKING_REST -> 1.30
        }

        val otPremiumFactor = when (type) {
            DayType.ORDINARY, DayType.SPECIAL_WORKING -> FIXED_ORDINARY_OVERTIME_MULTIPLIER - 1.0
            else -> FIXED_HOLIDAY_REST_OT_FACTOR - 1.0
        }

        val overtimeMultiplier = regularMultiplier * (1.0 + otPremiumFactor)
        val totalMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(0L)

        var regularMins = 0L
        var nightDiffMins = 0L
        var overtimeMins = 0L

        val safeRate = if (hourlyRate.isFinite() && hourlyRate > 0.0) hourlyRate else 0.0
        val baseHourlyRate = safeRate * regularMultiplier
        val zoneId = ZoneId.systemDefault()

        var currentMillis = startMillis
        var minutesProcessed = 0L

        while (minutesProcessed < totalMinutes) {
            val zonedDateTime = Instant.ofEpochMilli(currentMillis).atZone(zoneId)
            val hour = zonedDateTime.hour

            // Night Shift Differential window: 10:00 PM (22) until 6:00 AM (6)
            val isNightShift = hour >= FIXED_NIGHT_DIFF_START_HOUR || hour < FIXED_NIGHT_DIFF_END_HOUR
            val isOvertime = minutesProcessed >= 480L // Beyond 8 hours (480 mins)

            if (isOvertime) {
                overtimeMins++
            }
            if (isNightShift) {
                nightDiffMins++
            }
            if (!isOvertime && !isNightShift) {
                regularMins++
            }

            currentMillis += 60_000L
            minutesProcessed++
        }

        val totalHours = totalMinutes / 60.0
        val nightDiffHours = nightDiffMins / 60.0
        val overtimeHours = overtimeMins / 60.0

        val regularPay = totalHours * baseHourlyRate
        val nightDiffPay = nightDiffHours * baseHourlyRate * (FIXED_NIGHT_DIFF_MULTIPLIER - 1.0)
        val overtimePay = overtimeHours * baseHourlyRate * otPremiumFactor
        val totalPay = regularPay + nightDiffPay + overtimePay

        return WageDetails(
            totalEarned = totalPay,
            regularMinutes = regularMins,
            nightDiffMinutes = nightDiffMins,
            overtimeMinutes = overtimeMins,
            regularBaseMinutes = totalMinutes,
            regularPay = regularPay,
            nightDiffPay = nightDiffPay,
            overtimePay = overtimePay,
            effectiveRegularHourlyRate = baseHourlyRate,
            effectiveOvertimeHourlyRate = safeRate * overtimeMultiplier
        )
    }
}

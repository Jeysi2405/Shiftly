package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.ZoneId

enum class DayType(
    val label: String,
    val holidayBadge: String? = null,
    val shortLabel: String = label,
    val baseMultiplier: Double = 1.0
) {
    ORDINARY("Regular day", "1x", "Regular day", 1.00),
    SPECIAL_NON_WORKING("Special non-working holiday", "1.3x", "SNW holiday", 1.30),
    REGULAR_HOLIDAY("Regular holiday", "2x", "Regular holiday", 2.00),
    SPECIAL_WORKING("Special working holiday", "1x", "SW holiday", 1.00),
    SPECIAL_WORKING_REST("Special working + rest day", "1.3x", "SW + rest day", 1.30),
    SPECIAL_NON_WORKING_REST("Special non-working + rest day", "1.5x", "SNW + rest day", 1.50),
    REGULAR_HOLIDAY_REST("Regular holiday + rest day", "2.6x", "RH + rest day", 2.60),
    REST_DAY("Rest day", "1.3x", "Rest day", 1.30);

    val multiplierLabel: String
        get() = holidayBadge ?: "1x"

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
        dayTypeStr: String,
        breakMinutes: Int = 0
    ): WageDetails {
        val type = try {
            DayType.valueOf(dayTypeStr)
        } catch (_: Exception) {
            DayType.ORDINARY
        }

        // Day multipliers for base hourly rate
        val regularMultiplier = type.baseMultiplier

        val otPremiumFactor = when (type) {
            DayType.ORDINARY, DayType.SPECIAL_WORKING -> FIXED_ORDINARY_OVERTIME_MULTIPLIER - 1.0
            else -> FIXED_HOLIDAY_REST_OT_FACTOR - 1.0
        }

        val overtimeMultiplier = regularMultiplier * (1.0 + otPremiumFactor)
        val rawTotalMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(0L)
        val effectiveBreakMinutes = breakMinutes.coerceAtLeast(0).toLong().coerceAtMost(rawTotalMinutes)
        val paidTotalMinutes = (rawTotalMinutes - effectiveBreakMinutes).coerceAtLeast(0L)

        var rawNightDiffMins = 0L
        val safeRate = if (hourlyRate.isFinite() && hourlyRate > 0.0) hourlyRate else 0.0
        val baseHourlyRate = safeRate * regularMultiplier
        val zoneId = ZoneId.systemDefault()

        var currentMillis = startMillis
        var minutesProcessed = 0L

        while (minutesProcessed < rawTotalMinutes) {
            val zonedDateTime = Instant.ofEpochMilli(currentMillis).atZone(zoneId)
            val hour = zonedDateTime.hour

            // Night Shift Differential window: 10:00 PM (22) until 6:00 AM (6)
            if (hour >= FIXED_NIGHT_DIFF_START_HOUR || hour < FIXED_NIGHT_DIFF_END_HOUR) {
                rawNightDiffMins++
            }

            currentMillis += 60_000L
            minutesProcessed++
        }

        // Deduct unpaid meal break from non-NSD daytime hours first, then NSD if shift is mostly night.
        val rawDayMins = (rawTotalMinutes - rawNightDiffMins).coerceAtLeast(0L)
        val breakFromDay = effectiveBreakMinutes.coerceAtMost(rawDayMins)
        val breakFromNight = (effectiveBreakMinutes - breakFromDay).coerceAtLeast(0L)
        val nightDiffMins = (rawNightDiffMins - breakFromNight).coerceAtLeast(0L)
        val overtimeMins = (paidTotalMinutes - 480L).coerceAtLeast(0L)
        val regularMins = (paidTotalMinutes - overtimeMins - nightDiffMins).coerceAtLeast(0L)

        val totalHours = paidTotalMinutes / 60.0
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
            regularBaseMinutes = paidTotalMinutes,
            regularPay = regularPay,
            nightDiffPay = nightDiffPay,
            overtimePay = overtimePay,
            effectiveRegularHourlyRate = baseHourlyRate,
            effectiveOvertimeHourlyRate = safeRate * overtimeMultiplier
        )
    }

    /**
     * Philippine Labor Code 13th month basic pay for a single shift:
     * base hourly rate times paid regular hours (capped at 8h, excluding OT, NSD, and holiday premiums).
     */
    fun computeBasicPayForShift(
        durationMinutes: Int,
        lockedHourlyRate: Double
    ): Double {
        val safeRate = if (lockedHourlyRate.isFinite() && lockedHourlyRate > 0.0) lockedHourlyRate else 0.0
        val regularMins = durationMinutes.coerceIn(0, 480)
        return (regularMins / 60.0) * safeRate
    }
}

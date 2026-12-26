package com.example.shiftly.utils

import com.example.shiftly.data.local.DeductionCalculationMode
import com.example.shiftly.data.local.DeductionCutoffSplit
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import kotlin.math.floor

data class ResolvedMonthDeductions(
    val sss: Double = 0.0,
    val philHealth: Double = 0.0,
    val pagIbig: Double = 0.0,
    val withholdingTax: Double = 0.0,
    val customAmount: Double = 0.0,
    val totalMonthly: Double = 0.0,
    val firstCutoffDeduction: Double = 0.0,
    val secondCutoffDeduction: Double = 0.0
)

/**
 * 2025-2026 Philippine employee payroll deduction calculator:
 * - SSS (Circular 2024-006): 5% employee share of MSC (₱5,000–₱35,000 in ₱500 steps)
 * - PhilHealth: 2.5% employee share of monthly basic pay (floor ₱10,000, ceiling ₱100,000)
 * - Pag-IBIG: 1% if basic <= ₱1,500 else 2%, capped at ₱10,000 MFS (max ₱200/mo)
 * - BIR Withholding Tax (TRAIN semi-monthly): ₱0 for Minimum Wage Earners (RA 9504)
 */
object PhDeductionsCalculator {

    private fun safeNonNegative(value: Double): Double =
        if (value.isFinite() && value > 0.0) value else 0.0

    fun computeMonthlySssEmployee(monthlyGross: Double): Double {
        val gross = safeNonNegative(monthlyGross)
        if (gross <= 0.0) return 0.0
        val msc = when {
            gross < 5_250.0 -> 5_000.0
            gross >= 34_750.0 -> 35_000.0
            else -> {
                val steps = floor((gross - 4_750.0) / 500.0).toInt().coerceIn(0, 60)
                5_000.0 + steps * 500.0
            }
        }
        return ShiftlyFormatters.round2(msc * 0.05)
    }

    fun computeMonthlyPhilHealthEmployee(monthlyBasic: Double): Double {
        val basic = safeNonNegative(monthlyBasic)
        if (basic <= 0.0) return 0.0
        val clamped = basic.coerceIn(10_000.0, 100_000.0)
        return ShiftlyFormatters.round2(clamped * 0.025)
    }

    fun computeMonthlyPagIbigEmployee(monthlyBasic: Double): Double {
        val basic = safeNonNegative(monthlyBasic)
        if (basic <= 0.0) return 0.0
        val rate = if (basic <= 1_500.0) 0.01 else 0.02
        val base = basic.coerceAtMost(10_000.0)
        return ShiftlyFormatters.round2(base * rate)
    }

    fun computeSemiMonthlyWithholdingTax(
        taxableSemiMonthly: Double,
        isMinimumWageEarner: Boolean
    ): Double {
        if (isMinimumWageEarner) return 0.0
        val t = safeNonNegative(taxableSemiMonthly)
        if (t <= 10_417.0) return 0.0
        val raw = when {
            t <= 16_666.0 -> (t - 10_417.0) * 0.15
            t <= 33_332.0 -> 937.50 + (t - 16_667.0) * 0.20
            t <= 83_332.0 -> 4_270.83 + (t - 33_333.0) * 0.25
            t <= 333_332.0 -> 16_770.83 + (t - 83_333.0) * 0.30
            else -> 91_770.83 + (t - 333_333.0) * 0.35
        }
        return ShiftlyFormatters.round2(raw.coerceAtLeast(0.0))
    }

    fun resolveMonthDeductions(
        config: GovernmentDeductionsConfig,
        firstCutoffGross: Double,
        firstCutoffBasic: Double,
        secondCutoffGross: Double,
        secondCutoffBasic: Double
    ): ResolvedMonthDeductions {
        val firstGross = safeNonNegative(firstCutoffGross)
        val firstBasic = safeNonNegative(firstCutoffBasic)
        val secondGross = safeNonNegative(secondCutoffGross)
        val secondBasic = safeNonNegative(secondCutoffBasic)
        val custom = ShiftlyFormatters.round2(safeNonNegative(config.customAmount))
        val split = config.cutoffSplit

        if (config.mode == DeductionCalculationMode.FIXED) {
            val sss = ShiftlyFormatters.round2(safeNonNegative(config.sss))
            val ph = ShiftlyFormatters.round2(safeNonNegative(config.philHealth))
            val pi = ShiftlyFormatters.round2(safeNonNegative(config.pagIbig))
            val tax = ShiftlyFormatters.round2(safeNonNegative(config.withholdingTax))
            val total = ShiftlyFormatters.round2(sss + ph + pi + tax + custom)
            val firstDed = if (split == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
                0.0
            } else {
                ShiftlyFormatters.round2(total / 2.0)
            }
            val secondDed = if (split == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
                total
            } else {
                ShiftlyFormatters.round2(total - firstDed)
            }
            return ResolvedMonthDeductions(
                sss = sss,
                philHealth = ph,
                pagIbig = pi,
                withholdingTax = tax,
                customAmount = custom,
                totalMonthly = total,
                firstCutoffDeduction = firstDed,
                secondCutoffDeduction = secondDed
            )
        }

        val hasFirst = firstGross > 0.004
        val hasSecond = secondGross > 0.004
        if (!hasFirst && !hasSecond) {
            val firstCustom = if (split == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
                0.0
            } else {
                ShiftlyFormatters.round2(custom / 2.0)
            }
            val secondCustom = if (split == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
                custom
            } else {
                ShiftlyFormatters.round2(custom - firstCustom)
            }
            return ResolvedMonthDeductions(
                customAmount = custom,
                totalMonthly = custom,
                firstCutoffDeduction = firstCustom,
                secondCutoffDeduction = secondCustom
            )
        }

        val monthlyGross = if (hasFirst && !hasSecond) firstGross * 2.0 else firstGross + secondGross
        val monthlyBasic = if (hasFirst && !hasSecond) firstBasic * 2.0 else firstBasic + secondBasic

        val sss = if (config.includeSss) computeMonthlySssEmployee(monthlyGross) else 0.0
        val ph = if (config.includePhilHealth) computeMonthlyPhilHealthEmployee(monthlyBasic) else 0.0
        val pi = if (config.includePagIbig) computeMonthlyPagIbigEmployee(monthlyBasic) else 0.0
        val statutoryTotal = ShiftlyFormatters.round2(sss + ph + pi)

        val firstStat: Double
        val secondStat: Double
        val firstCustom: Double
        val secondCustom: Double
        if (split == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
            firstStat = 0.0
            secondStat = statutoryTotal
            firstCustom = 0.0
            secondCustom = custom
        } else {
            firstStat = ShiftlyFormatters.round2(statutoryTotal / 2.0)
            secondStat = ShiftlyFormatters.round2(statutoryTotal - firstStat)
            firstCustom = ShiftlyFormatters.round2(custom / 2.0)
            secondCustom = ShiftlyFormatters.round2(custom - firstCustom)
        }

        val firstTax = if (hasFirst) {
            computeSemiMonthlyWithholdingTax(
                taxableSemiMonthly = (firstGross - firstStat).coerceAtLeast(0.0),
                isMinimumWageEarner = config.isMinimumWageEarner
            )
        } else {
            0.0
        }
        val secondTax = if (hasSecond) {
            computeSemiMonthlyWithholdingTax(
                taxableSemiMonthly = (secondGross - secondStat).coerceAtLeast(0.0),
                isMinimumWageEarner = config.isMinimumWageEarner
            )
        } else {
            0.0
        }
        val tax = ShiftlyFormatters.round2(firstTax + secondTax)

        val firstDed = if (hasFirst) ShiftlyFormatters.round2(firstStat + firstTax + firstCustom) else 0.0
        val secondDed = when {
            hasSecond -> ShiftlyFormatters.round2(secondStat + secondTax + secondCustom)
            split == DeductionCutoffSplit.SECOND_CUTOFF_ONLY && hasFirst ->
                ShiftlyFormatters.round2(secondStat + secondCustom)
            else -> 0.0
        }
        val total = ShiftlyFormatters.round2(sss + ph + pi + tax + custom)

        return ResolvedMonthDeductions(
            sss = sss,
            philHealth = ph,
            pagIbig = pi,
            withholdingTax = tax,
            customAmount = custom,
            totalMonthly = total,
            firstCutoffDeduction = firstDed,
            secondCutoffDeduction = secondDed
        )
    }

    fun estimateForMonthlyEarnings(
        config: GovernmentDeductionsConfig,
        monthlyGross: Double,
        monthlyBasic: Double = monthlyGross
    ): ResolvedMonthDeductions {
        val gross = safeNonNegative(monthlyGross)
        val basic = safeNonNegative(monthlyBasic)
        return resolveMonthDeductions(
            config = config,
            firstCutoffGross = gross / 2.0,
            firstCutoffBasic = basic / 2.0,
            secondCutoffGross = gross / 2.0,
            secondCutoffBasic = basic / 2.0
        )
    }
}

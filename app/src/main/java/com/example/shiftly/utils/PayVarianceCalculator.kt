package com.example.shiftly.utils

enum class PayVarianceStatus {
    NOT_DEPOSITED,
    EXACT,
    POSITIVE,
    NEGATIVE
}

data class CutoffPayComparison(
    val estimatedPay: Double,
    val actualPay: Double?,
    val variance: Double?,
    val status: PayVarianceStatus
)

data class MonthlyPayVarianceSummary(
    val first: CutoffPayComparison,
    val second: CutoffPayComparison,
    val depositedCount: Int,
    val totalEstimatedDeposited: Double,
    val totalActualDeposited: Double,
    val totalVariance: Double?,
    val overallStatus: PayVarianceStatus
)

object PayVarianceCalculator {
    private const val MATCH_EPSILON = 0.004

    fun cutoffEstimatedPay(
        earnings: Double,
        workdayCost: Double,
        halfGovernmentDeductions: Double,
        showNetAfterDeductions: Boolean
    ): Double {
        val safeEarnings = earnings.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
        if (!showNetAfterDeductions) return safeEarnings
        val safeCost = workdayCost.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
        val govShare = if (safeEarnings > MATCH_EPSILON) halfGovernmentDeductions.coerceAtLeast(0.0) else 0.0
        return (safeEarnings - safeCost - govShare).coerceAtLeast(0.0)
    }

    fun compare(estimatedPay: Double, actualPay: Double?): CutoffPayComparison {
        val safeEst = estimatedPay.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        if (actualPay == null || !actualPay.isFinite()) {
            return CutoffPayComparison(safeEst, null, null, PayVarianceStatus.NOT_DEPOSITED)
        }
        val safeActual = actualPay.coerceAtLeast(0.0)
        val diff = safeActual - safeEst
        val status = when {
            diff > MATCH_EPSILON -> PayVarianceStatus.POSITIVE
            diff < -MATCH_EPSILON -> PayVarianceStatus.NEGATIVE
            else -> PayVarianceStatus.EXACT
        }
        val cleanDiff = if (status == PayVarianceStatus.EXACT) 0.0 else diff
        return CutoffPayComparison(safeEst, safeActual, cleanDiff, status)
    }

    fun summarizeMonth(
        firstEstimated: Double,
        firstActual: Double?,
        secondEstimated: Double,
        secondActual: Double?
    ): MonthlyPayVarianceSummary {
        val first = compare(firstEstimated, firstActual)
        val second = compare(secondEstimated, secondActual)
        val deposited = listOf(first, second).filter { it.actualPay != null }
        if (deposited.isEmpty()) {
            return MonthlyPayVarianceSummary(
                first = first,
                second = second,
                depositedCount = 0,
                totalEstimatedDeposited = 0.0,
                totalActualDeposited = 0.0,
                totalVariance = null,
                overallStatus = PayVarianceStatus.NOT_DEPOSITED
            )
        }
        val totalEst = deposited.sumOf { it.estimatedPay }
        val totalAct = deposited.sumOf { it.actualPay ?: 0.0 }
        val combined = compare(totalEst, totalAct)
        return MonthlyPayVarianceSummary(
            first = first,
            second = second,
            depositedCount = deposited.size,
            totalEstimatedDeposited = totalEst,
            totalActualDeposited = totalAct,
            totalVariance = combined.variance,
            overallStatus = combined.status
        )
    }
}

package com.example.shiftly.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PayVarianceCalculatorTest {

    @Test
    fun compare_notDeposited_returnsNotDepositedStatus() {
        val result = PayVarianceCalculator.compare(estimatedPay = 8500.0, actualPay = null)
        assertEquals(8500.0, result.estimatedPay, 0.0001)
        assertNull(result.actualPay)
        assertNull(result.variance)
        assertEquals(PayVarianceStatus.NOT_DEPOSITED, result.status)
    }

    @Test
    fun compare_positiveVariance_returnsPositiveStatusAndDiff() {
        val result = PayVarianceCalculator.compare(estimatedPay = 8500.0, actualPay = 9125.5)
        assertEquals(PayVarianceStatus.POSITIVE, result.status)
        assertEquals(625.5, result.variance!!, 0.0001)
    }

    @Test
    fun compare_negativeVariance_returnsNegativeStatusAndDiff() {
        val result = PayVarianceCalculator.compare(estimatedPay = 8500.0, actualPay = 7950.25)
        assertEquals(PayVarianceStatus.NEGATIVE, result.status)
        assertEquals(-549.75, result.variance!!, 0.0001)
    }

    @Test
    fun compare_withinEpsilon_returnsExactMatch() {
        val result = PayVarianceCalculator.compare(estimatedPay = 8500.0, actualPay = 8500.003)
        assertEquals(PayVarianceStatus.EXACT, result.status)
        assertEquals(0.0, result.variance!!, 0.0001)
    }

    @Test
    fun cutoffEstimatedPay_handlesGrossAndNet() {
        val gross = PayVarianceCalculator.cutoffEstimatedPay(
            earnings = 10000.0,
            workdayCost = 500.0,
            halfGovernmentDeductions = 400.0,
            showNetAfterDeductions = false
        )
        assertEquals(10000.0, gross, 0.0001)

        val net = PayVarianceCalculator.cutoffEstimatedPay(
            earnings = 10000.0,
            workdayCost = 500.0,
            halfGovernmentDeductions = 400.0,
            showNetAfterDeductions = true
        )
        assertEquals(9100.0, net, 0.0001)

        val zeroNet = PayVarianceCalculator.cutoffEstimatedPay(
            earnings = 0.0,
            workdayCost = 200.0,
            halfGovernmentDeductions = 400.0,
            showNetAfterDeductions = true
        )
        assertEquals(0.0, zeroNet, 0.0001)
    }

    @Test
    fun summarizeMonth_noDeposits_returnsNotDeposited() {
        val summary = PayVarianceCalculator.summarizeMonth(
            firstEstimated = 8000.0,
            firstActual = null,
            secondEstimated = 8500.0,
            secondActual = null
        )
        assertEquals(0, summary.depositedCount)
        assertNull(summary.totalVariance)
        assertEquals(PayVarianceStatus.NOT_DEPOSITED, summary.overallStatus)
    }

    @Test
    fun summarizeMonth_oneDeposit_ignoresUndepositedCutoff() {
        val summary = PayVarianceCalculator.summarizeMonth(
            firstEstimated = 8000.0,
            firstActual = 8300.0,
            secondEstimated = 8500.0,
            secondActual = null
        )
        assertEquals(1, summary.depositedCount)
        assertEquals(8000.0, summary.totalEstimatedDeposited, 0.0001)
        assertEquals(8300.0, summary.totalActualDeposited, 0.0001)
        assertEquals(300.0, summary.totalVariance!!, 0.0001)
        assertEquals(PayVarianceStatus.POSITIVE, summary.overallStatus)
    }

    @Test
    fun summarizeMonth_twoDeposits_offsetsPositiveAndNegativeCleanly() {
        val positiveNet = PayVarianceCalculator.summarizeMonth(
            firstEstimated = 8000.0,
            firstActual = 8500.0,
            secondEstimated = 8000.0,
            secondActual = 7800.0
        )
        assertEquals(2, positiveNet.depositedCount)
        assertEquals(300.0, positiveNet.totalVariance!!, 0.0001)
        assertEquals(PayVarianceStatus.POSITIVE, positiveNet.overallStatus)

        val exactOffset = PayVarianceCalculator.summarizeMonth(
            firstEstimated = 8000.0,
            firstActual = 8250.0,
            secondEstimated = 8000.0,
            secondActual = 7750.0
        )
        assertEquals(0.0, exactOffset.totalVariance!!, 0.0001)
        assertEquals(PayVarianceStatus.EXACT, exactOffset.overallStatus)
    }
}

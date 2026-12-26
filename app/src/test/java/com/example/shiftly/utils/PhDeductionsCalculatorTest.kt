package com.example.shiftly.utils

import com.example.shiftly.data.local.DeductionCalculationMode
import com.example.shiftly.data.local.DeductionCutoffSplit
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class PhDeductionsCalculatorTest {

    @Test
    fun sssEmployee_matches2025CircularBrackets() {
        assertEquals(0.0, PhDeductionsCalculator.computeMonthlySssEmployee(0.0), 0.001)
        assertEquals(250.0, PhDeductionsCalculator.computeMonthlySssEmployee(4_000.0), 0.001)
        assertEquals(250.0, PhDeductionsCalculator.computeMonthlySssEmployee(5_249.99), 0.001)
        assertEquals(900.0, PhDeductionsCalculator.computeMonthlySssEmployee(18_000.0), 0.001)
        assertEquals(1_750.0, PhDeductionsCalculator.computeMonthlySssEmployee(34_750.0), 0.001)
        assertEquals(1_750.0, PhDeductionsCalculator.computeMonthlySssEmployee(50_000.0), 0.001)
    }

    @Test
    fun philHealthEmployee_matchesFloorMidAndCeiling() {
        assertEquals(0.0, PhDeductionsCalculator.computeMonthlyPhilHealthEmployee(0.0), 0.001)
        assertEquals(250.0, PhDeductionsCalculator.computeMonthlyPhilHealthEmployee(8_000.0), 0.001)
        assertEquals(500.0, PhDeductionsCalculator.computeMonthlyPhilHealthEmployee(20_000.0), 0.001)
        assertEquals(2_500.0, PhDeductionsCalculator.computeMonthlyPhilHealthEmployee(120_000.0), 0.001)
    }

    @Test
    fun pagIbigEmployee_matchesRateAndCap() {
        assertEquals(0.0, PhDeductionsCalculator.computeMonthlyPagIbigEmployee(0.0), 0.001)
        assertEquals(15.0, PhDeductionsCalculator.computeMonthlyPagIbigEmployee(1_500.0), 0.001)
        assertEquals(100.0, PhDeductionsCalculator.computeMonthlyPagIbigEmployee(5_000.0), 0.001)
        assertEquals(200.0, PhDeductionsCalculator.computeMonthlyPagIbigEmployee(10_000.0), 0.001)
        assertEquals(200.0, PhDeductionsCalculator.computeMonthlyPagIbigEmployee(25_000.0), 0.001)
    }

    @Test
    fun withholdingTax_matchesTrainSemiMonthlyAndMweExemption() {
        assertEquals(0.0, PhDeductionsCalculator.computeSemiMonthlyWithholdingTax(30_000.0, isMinimumWageEarner = true), 0.001)
        assertEquals(0.0, PhDeductionsCalculator.computeSemiMonthlyWithholdingTax(10_000.0, isMinimumWageEarner = false), 0.001)
        assertEquals(687.45, PhDeductionsCalculator.computeSemiMonthlyWithholdingTax(15_000.0, isMinimumWageEarner = false), 0.01)
        assertEquals(2_604.10, PhDeductionsCalculator.computeSemiMonthlyWithholdingTax(25_000.0, isMinimumWageEarner = false), 0.01)
        assertEquals(8_437.58, PhDeductionsCalculator.computeSemiMonthlyWithholdingTax(50_000.0, isMinimumWageEarner = false), 0.01)
    }

    @Test
    fun resolveMonthDeductions_handlesFixedSplitAndSecondCutoffOnly() {
        val base = GovernmentDeductionsConfig(
            sss = 500.0,
            philHealth = 300.0,
            pagIbig = 100.0,
            withholdingTax = 100.0,
            customAmount = 50.0,
            mode = DeductionCalculationMode.FIXED,
            cutoffSplit = DeductionCutoffSplit.SPLIT_BOTH_CUTOFFS
        )
        val split = PhDeductionsCalculator.resolveMonthDeductions(base, 8_000.0, 8_000.0, 8_000.0, 8_000.0)
        assertEquals(1_050.0, split.totalMonthly, 0.001)
        assertEquals(525.0, split.firstCutoffDeduction, 0.001)
        assertEquals(525.0, split.secondCutoffDeduction, 0.001)

        val secondOnly = PhDeductionsCalculator.resolveMonthDeductions(
            base.copy(cutoffSplit = DeductionCutoffSplit.SECOND_CUTOFF_ONLY),
            8_000.0, 8_000.0, 8_000.0, 8_000.0
        )
        assertEquals(1_050.0, secondOnly.totalMonthly, 0.001)
        assertEquals(0.0, secondOnly.firstCutoffDeduction, 0.001)
        assertEquals(1_050.0, secondOnly.secondCutoffDeduction, 0.001)
    }

    @Test
    fun resolveMonthDeductions_handlesAutoZeroProjectedFirstCutoffAndBothCutoffs() {
        val autoConfig = GovernmentDeductionsConfig(
            mode = DeductionCalculationMode.AUTO_EARNINGS,
            cutoffSplit = DeductionCutoffSplit.SPLIT_BOTH_CUTOFFS,
            isMinimumWageEarner = true,
            includeSss = true,
            includePhilHealth = true,
            includePagIbig = true,
            customAmount = 100.0
        )

        val zero = PhDeductionsCalculator.resolveMonthDeductions(autoConfig, 0.0, 0.0, 0.0, 0.0)
        assertEquals(0.0, zero.sss, 0.001)
        assertEquals(100.0, zero.totalMonthly, 0.001)
        assertEquals(50.0, zero.firstCutoffDeduction, 0.001)
        assertEquals(50.0, zero.secondCutoffDeduction, 0.001)

        // First cutoff only (₱9,000) projects monthly to ₱18,000: SSS 900, PH 450, Pag-IBIG 200 = 1550
        val projected = PhDeductionsCalculator.resolveMonthDeductions(autoConfig, 9_000.0, 9_000.0, 0.0, 0.0)
        assertEquals(900.0, projected.sss, 0.001)
        assertEquals(450.0, projected.philHealth, 0.001)
        assertEquals(200.0, projected.pagIbig, 0.001)
        assertEquals(0.0, projected.withholdingTax, 0.001)
        assertEquals(1_650.0, projected.totalMonthly, 0.001)
        assertEquals(825.0, projected.firstCutoffDeduction, 0.001)
        assertEquals(0.0, projected.secondCutoffDeduction, 0.001)

        // Both cutoffs (₱9,000 + ₱9,000)
        val both = PhDeductionsCalculator.resolveMonthDeductions(autoConfig, 9_000.0, 9_000.0, 9_000.0, 9_000.0)
        assertEquals(1_650.0, both.totalMonthly, 0.001)
        assertEquals(825.0, both.firstCutoffDeduction, 0.001)
        assertEquals(825.0, both.secondCutoffDeduction, 0.001)

        // Second-cutoff-only with only first cutoff logged still puts full statutory on 2nd cutoff
        val secondOnlyFirstLogged = PhDeductionsCalculator.resolveMonthDeductions(
            autoConfig.copy(cutoffSplit = DeductionCutoffSplit.SECOND_CUTOFF_ONLY),
            9_000.0, 9_000.0, 0.0, 0.0
        )
        assertEquals(0.0, secondOnlyFirstLogged.firstCutoffDeduction, 0.001)
        assertEquals(1_650.0, secondOnlyFirstLogged.secondCutoffDeduction, 0.001)
    }
}

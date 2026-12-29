package com.example.shiftly.utils

import com.example.shiftly.data.local.PaydayAutoSplitRule
import com.example.shiftly.data.local.PaydaySplitAllocation
import com.example.shiftly.data.local.PaydaySplitShareType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaydayAutoSplitCalculatorTest {

    @Test
    fun mixedFixedAndPercent_percentAppliesToTotalPayAndRemainderGetsRest() {
        val rule = PaydayAutoSplitRule(
            enabled = true,
            remainderWalletKey = "BDO",
            allocations = listOf(
                PaydaySplitAllocation(
                    id = "1",
                    walletKey = "GCash",
                    shareType = PaydaySplitShareType.FIXED,
                    value = 2000.0
                ),
                PaydaySplitAllocation(
                    id = "2",
                    walletKey = "Maya",
                    shareType = PaydaySplitShareType.PERCENT,
                    value = 20.0
                )
            )
        )

        val result = PaydayAutoSplitCalculator.evaluate(
            totalPay = 10000.0,
            rule = rule,
            availableWalletKeys = listOf("Cash In Hand", "BDO", "GCash", "Maya")
        )

        assertTrue(result.isValid)
        assertEquals(0.0, result.shortfallAmount, 0.001)
        assertEquals(4000.0, result.allocatedTotal, 0.001)
        assertEquals(6000.0, result.remainderAmount, 0.001)
        assertEquals(3, result.transferTargets.size)
        assertEquals("GCash", result.transferTargets[0].walletKey)
        assertEquals(2000.0, result.transferTargets[0].amount, 0.001)
        assertEquals("Maya", result.transferTargets[1].walletKey)
        assertEquals(2000.0, result.transferTargets[1].amount, 0.001)
        assertEquals("BDO", result.transferTargets[2].walletKey)
        assertEquals(6000.0, result.transferTargets[2].amount, 0.001)
    }

    @Test
    fun shortfallBlocksDepositAndReportsExactExcess() {
        val rule = PaydayAutoSplitRule(
            enabled = true,
            remainderWalletKey = "Cash In Hand",
            allocations = listOf(
                PaydaySplitAllocation(
                    id = "1",
                    walletKey = "GCash",
                    shareType = PaydaySplitShareType.FIXED,
                    value = 5000.0
                ),
                PaydaySplitAllocation(
                    id = "2",
                    walletKey = "Maya",
                    shareType = PaydaySplitShareType.PERCENT,
                    value = 50.0
                )
            )
        )

        // Total pay 6000: 5000 fixed + 3000 (50% of 6000) = 8000 -> exceeds by 2000
        val result = PaydayAutoSplitCalculator.evaluate(
            totalPay = 6000.0,
            rule = rule,
            availableWalletKeys = listOf("Cash In Hand", "GCash", "Maya")
        )

        assertFalse(result.isValid)
        assertEquals(2000.0, result.shortfallAmount, 0.001)
        assertTrue(result.transferTargets.isEmpty())
    }

    @Test
    fun mergesDuplicateWalletTargetsAndFallsBackWhenRemainderWalletDeleted() {
        val rule = PaydayAutoSplitRule(
            enabled = true,
            remainderWalletKey = "DeletedBank",
            allocations = listOf(
                PaydaySplitAllocation(
                    id = "1",
                    walletKey = "GCash",
                    shareType = PaydaySplitShareType.FIXED,
                    value = 1000.0
                ),
                PaydaySplitAllocation(
                    id = "2",
                    walletKey = "gcash",
                    shareType = PaydaySplitShareType.PERCENT,
                    value = 10.0
                )
            )
        )

        val result = PaydayAutoSplitCalculator.evaluate(
            totalPay = 5000.0,
            rule = rule,
            availableWalletKeys = listOf("Cash In Hand", "GCash")
        )

        assertTrue(result.isValid)
        assertEquals(2, result.transferTargets.size)
        assertEquals("GCash", result.transferTargets[0].walletKey)
        assertEquals(1500.0, result.transferTargets[0].amount, 0.001)
        assertEquals("Cash In Hand", result.transferTargets[1].walletKey)
        assertEquals(3500.0, result.transferTargets[1].amount, 0.001)
    }

    @Test
    fun percentRoundingDriftReconcilesExactlyToTotalPay() {
        val rule = PaydayAutoSplitRule(
            enabled = true,
            remainderWalletKey = "BDO",
            allocations = listOf(
                PaydaySplitAllocation("1", "GCash", PaydaySplitShareType.PERCENT, 33.33),
                PaydaySplitAllocation("2", "Maya", PaydaySplitShareType.PERCENT, 33.33)
            )
        )

        val result = PaydayAutoSplitCalculator.evaluate(
            totalPay = 100.0,
            rule = rule,
            availableWalletKeys = listOf("BDO", "GCash", "Maya")
        )

        assertTrue(result.isValid)
        val sum = result.transferTargets.sumOf { it.amount }
        assertEquals(100.0, sum, 0.001)
    }
}

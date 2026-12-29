package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import com.example.shiftly.data.local.PaydayAutoSplitRule
import com.example.shiftly.data.local.PaydaySplitShareType
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

@Immutable
data class ComputedPaydaySplitLine(
    val walletKey: String,
    val amount: Double,
    val shareType: PaydaySplitShareType?, // null for remainder line
    val shareValue: Double,
    val isRemainder: Boolean
)

@Immutable
data class PaydaySplitTransferTarget(
    val walletKey: String,
    val amount: Double
)

@Immutable
data class PaydayAutoSplitEvaluation(
    val totalPay: Double,
    val lines: List<ComputedPaydaySplitLine>,
    val transferTargets: List<PaydaySplitTransferTarget>,
    val allocatedTotal: Double,
    val remainderAmount: Double,
    val shortfallAmount: Double,
    val isValid: Boolean
)

object PaydayAutoSplitCalculator {

    private fun round2(value: Double): Double {
        if (!value.isFinite()) return 0.0
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    /**
     * Evaluates a PaydayAutoSplitRule against [totalPay].
     *
     * Rules:
     * - Fixed allocations deduct their exact currency amount.
     * - Percentage allocations calculate from [totalPay] (not the post-fixed leftover).
     * - If total allocated exceeds [totalPay], [isValid] is false and [shortfallAmount] > 0.
     * - Remaining balance (>= 0.01) routes to [PaydayAutoSplitRule.remainderWalletKey]
     *   (falling back to the first available wallet or Cash on hand if missing).
     * - [transferTargets] merges multiple lines targeting the same wallet into a single deposit.
     */
    fun evaluate(
        totalPay: Double,
        rule: PaydayAutoSplitRule,
        availableWalletKeys: List<String> = emptyList()
    ): PaydayAutoSplitEvaluation {
        val safeTotal = if (totalPay.isFinite() && totalPay > 0.0) round2(totalPay) else 0.0
        if (safeTotal <= 0.0) {
            return PaydayAutoSplitEvaluation(
                totalPay = 0.0,
                lines = emptyList(),
                transferTargets = emptyList(),
                allocatedTotal = 0.0,
                remainderAmount = 0.0,
                shortfallAmount = 0.0,
                isValid = false
            )
        }

        val canonicalLookup = availableWalletKeys
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        fun resolveWalletKey(requested: String): String {
            val clean = requested.trim()
            if (canonicalLookup.isEmpty()) {
                return clean.ifEmpty { WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY }
            }
            val matched = canonicalLookup.firstOrNull { candidate ->
                WalletBalanceCalculator.matchesAccountKey(
                    recordedName = clean,
                    accountKey = candidate,
                    isCashInHand = WalletBalanceCalculator.isCashInHandName(candidate)
                )
            }
            return matched
                ?: canonicalLookup.firstOrNull { WalletBalanceCalculator.isCashInHandName(it) }
                ?: canonicalLookup.first()
        }

        val lines = mutableListOf<ComputedPaydaySplitLine>()
        var allocatedSum = 0.0

        rule.allocations.forEach { alloc ->
            val rawWallet = alloc.walletKey.trim()
            val rawValue = alloc.value
            if (rawWallet.isEmpty() || !rawValue.isFinite() || rawValue <= 0.0) return@forEach

            val resolvedKey = resolveWalletKey(rawWallet)
            val amount = when (alloc.shareType) {
                PaydaySplitShareType.FIXED -> round2(rawValue)
                PaydaySplitShareType.PERCENT -> round2(safeTotal * (rawValue.coerceIn(0.0, 100.0) / 100.0))
            }
            if (amount <= 0.0) return@forEach

            allocatedSum = round2(allocatedSum + amount)
            lines.add(
                ComputedPaydaySplitLine(
                    walletKey = resolvedKey,
                    amount = amount,
                    shareType = alloc.shareType,
                    shareValue = rawValue,
                    isRemainder = false
                )
            )
        }

        val rawRemainder = round2(safeTotal - allocatedSum)
        if (rawRemainder < -0.004) {
            return PaydayAutoSplitEvaluation(
                totalPay = safeTotal,
                lines = lines,
                transferTargets = emptyList(),
                allocatedTotal = allocatedSum,
                remainderAmount = 0.0,
                shortfallAmount = round2(abs(rawRemainder)),
                isValid = false
            )
        }

        val remainderAmount = if (rawRemainder >= 0.005) rawRemainder else 0.0
        val resolvedRemainderKey = resolveWalletKey(rule.remainderWalletKey)
        if (remainderAmount > 0.0) {
            lines.add(
                ComputedPaydaySplitLine(
                    walletKey = resolvedRemainderKey,
                    amount = remainderAmount,
                    shareType = null,
                    shareValue = 0.0,
                    isRemainder = true
                )
            )
        }

        // Merge duplicate destinations so each wallet gets one clean deposit transfer
        val mergedOrder = LinkedHashMap<String, Pair<String, Double>>()
        lines.forEach { line ->
            val normKey = line.walletKey.lowercase()
            val existing = mergedOrder[normKey]
            if (existing == null) {
                mergedOrder[normKey] = line.walletKey to line.amount
            } else {
                mergedOrder[normKey] = existing.first to round2(existing.second + line.amount)
            }
        }

        val targets = mergedOrder.values
            .filter { it.second > 0.004 }
            .map { PaydaySplitTransferTarget(walletKey = it.first, amount = it.second) }
            .toMutableList()

        // Reconcile any +/-0.01 rounding drift onto the last target (the remainder wallet when present)
        if (targets.isNotEmpty()) {
            val targetSum = round2(targets.sumOf { it.amount })
            val drift = round2(safeTotal - targetSum)
            if (abs(drift) >= 0.005 && abs(drift) <= 0.05) {
                val last = targets.last()
                val adjusted = round2(last.amount + drift)
                if (adjusted > 0.0) {
                    targets[targets.lastIndex] = last.copy(amount = adjusted)
                }
            }
        }

        return PaydayAutoSplitEvaluation(
            totalPay = safeTotal,
            lines = lines,
            transferTargets = targets,
            allocatedTotal = allocatedSum,
            remainderAmount = remainderAmount,
            shortfallAmount = 0.0,
            isValid = targets.isNotEmpty()
        )
    }

    fun totalPercentConfigured(rule: PaydayAutoSplitRule): Double {
        val total = rule.allocations
            .filter { it.shareType == PaydaySplitShareType.PERCENT && it.value.isFinite() && it.value > 0.0 }
            .sumOf { it.value }
        return round2(total)
    }
}

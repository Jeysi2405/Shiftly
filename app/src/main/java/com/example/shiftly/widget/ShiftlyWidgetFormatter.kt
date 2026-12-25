package com.example.shiftly.widget

import java.util.Locale
import kotlin.math.abs

data class ShiftlyWidgetSnapshot(
    val cutoffLabel: String,
    val balanceText: String,
    val balanceSubtitle: String,
    val cutoffPayText: String,
    val cutoffSubtitle: String
)

object ShiftlyWidgetFormatter {
    private const val HIDDEN_MASK = "×××××"

    fun formatAmount(
        currencySymbol: String,
        amount: Double,
        hidden: Boolean = false,
        locale: Locale = Locale.US
    ): String {
        if (hidden) return HIDDEN_MASK
        val safe = if (amount.isFinite()) amount else 0.0
        val sign = if (safe < -0.004) "-" else ""
        return String.format(locale, "%s%s%,.2f", sign, currencySymbol, abs(safe))
    }

    fun formatAccountCountSubtitle(accountCount: Int): String = when {
        accountCount <= 0 -> "No wallets"
        accountCount == 1 -> "1 wallet"
        else -> "$accountCount accounts"
    }

    fun formatCutoffSubtitle(
        shiftDaysCount: Int,
        totalHours: Double,
        locale: Locale = Locale.US
    ): String {
        if (shiftDaysCount <= 0 || totalHours <= 0.0) return "No shifts yet"
        val dayWord = if (shiftDaysCount == 1) "day" else "days"
        val hoursText = String.format(locale, "%.1fh", totalHours.coerceAtLeast(0.0))
        return "$shiftDaysCount $dayWord · $hoursText"
    }

    fun buildSnapshot(
        currencySymbol: String,
        totalBalance: Double,
        accountCount: Int,
        cutoffLabel: String,
        cutoffEarnings: Double,
        shiftDaysCount: Int,
        totalHours: Double,
        balancesHidden: Boolean = false,
        locale: Locale = Locale.US
    ): ShiftlyWidgetSnapshot {
        return ShiftlyWidgetSnapshot(
            cutoffLabel = cutoffLabel.ifBlank { "Active cutoff" },
            balanceText = formatAmount(currencySymbol, totalBalance, balancesHidden, locale),
            balanceSubtitle = formatAccountCountSubtitle(accountCount),
            cutoffPayText = formatAmount(currencySymbol, cutoffEarnings, balancesHidden, locale),
            cutoffSubtitle = formatCutoffSubtitle(shiftDaysCount, totalHours, locale)
        )
    }
}

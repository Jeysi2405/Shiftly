package com.example.shiftly

import com.example.shiftly.widget.ShiftlyWidgetFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class ShiftlyWidgetFormatterTest {

    @Test
    fun formatAmount_handlesPositiveNegativeZeroNonFiniteAndHidden() {
        assertEquals("₱12,450.50", ShiftlyWidgetFormatter.formatAmount("₱", 12450.5, hidden = false, locale = Locale.US))
        assertEquals("-₱350.25", ShiftlyWidgetFormatter.formatAmount("₱", -350.25, hidden = false, locale = Locale.US))
        assertEquals("₱0.00", ShiftlyWidgetFormatter.formatAmount("₱", -0.001, hidden = false, locale = Locale.US))
        assertEquals("$0.00", ShiftlyWidgetFormatter.formatAmount("$", Double.NaN, hidden = false, locale = Locale.US))
        assertEquals("×××××", ShiftlyWidgetFormatter.formatAmount("₱", 9999.0, hidden = true, locale = Locale.US))
    }

    @Test
    fun formatSubtitles_useCleanSingularAndPluralCopy() {
        assertEquals("No wallets", ShiftlyWidgetFormatter.formatAccountCountSubtitle(0))
        assertEquals("1 wallet", ShiftlyWidgetFormatter.formatAccountCountSubtitle(1))
        assertEquals("4 accounts", ShiftlyWidgetFormatter.formatAccountCountSubtitle(4))

        assertEquals("No shifts yet", ShiftlyWidgetFormatter.formatCutoffSubtitle(0, 0.0, Locale.US))
        assertEquals("1 day · 8.0h", ShiftlyWidgetFormatter.formatCutoffSubtitle(1, 8.0, Locale.US))
        assertEquals("6 days · 48.5h", ShiftlyWidgetFormatter.formatCutoffSubtitle(6, 48.5, Locale.US))
    }

    @Test
    fun buildSnapshot_masksAmountsWhenBalancesHidden() {
        val visible = ShiftlyWidgetFormatter.buildSnapshot(
            currencySymbol = "₱",
            totalBalance = 5200.0,
            accountCount = 3,
            cutoffLabel = "1st Cutoff × Dec 1–15",
            cutoffEarnings = 8450.75,
            shiftDaysCount = 5,
            totalHours = 40.0,
            balancesHidden = false,
            locale = Locale.US
        )
        assertEquals("1st Cutoff × Dec 1–15", visible.cutoffLabel)
        assertEquals("₱5,200.00", visible.balanceText)
        assertEquals("3 accounts", visible.balanceSubtitle)
        assertEquals("₱8,450.75", visible.cutoffPayText)
        assertEquals("5 days · 40.0h", visible.cutoffSubtitle)

        val masked = ShiftlyWidgetFormatter.buildSnapshot(
            currencySymbol = "₱",
            totalBalance = 5200.0,
            accountCount = 3,
            cutoffLabel = "",
            cutoffEarnings = 8450.75,
            shiftDaysCount = 5,
            totalHours = 40.0,
            balancesHidden = true,
            locale = Locale.US
        )
        assertEquals("Active cutoff", masked.cutoffLabel)
        assertEquals("×××××", masked.balanceText)
        assertEquals("×××××", masked.cutoffPayText)
    }
}

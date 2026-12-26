package com.example.shiftly

import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.utils.ShiftlyFormatters
import org.junit.Assert.assertEquals
import org.junit.Test

class ShiftlyFormattersTest {

    @Test
    fun formatCurrency_omitsDecimalOnWholeAmounts() {
        assertEquals("₱0", ShiftlyFormatters.formatCurrency("₱", 0.0))
        assertEquals("₱3,000", ShiftlyFormatters.formatCurrency("₱", 3000.0))
        assertEquals("+₱500", ShiftlyFormatters.formatCurrency("₱", 500.0, showPlus = true))
        assertEquals("-₱250", ShiftlyFormatters.formatCurrency("₱", 250.0, showMinus = true))
        assertEquals("₱0", ShiftlyFormatters.formatCurrency("₱", 0.0, showPlus = true))
    }

    @Test
    fun formatCurrency_showsUpToThreeTruncatedDecimals_andStripsTrailingZeros() {
        assertEquals("₱96.38", ShiftlyFormatters.formatCurrency("₱", 96.38))
        assertEquals("₱12.5", ShiftlyFormatters.formatCurrency("₱", 12.5))
        assertEquals("₱1,250.05", ShiftlyFormatters.formatCurrency("₱", 1250.05))
        assertEquals("₱1,388.89", ShiftlyFormatters.formatCurrency("₱", 1388.89))
        assertEquals("₱1,388.889", ShiftlyFormatters.formatCurrency("₱", 1388.8899))
        assertEquals("₱10.999", ShiftlyFormatters.formatCurrency("₱", 10.9999))
        assertEquals("₱12.345", ShiftlyFormatters.formatCurrency("₱", 12.3456))
        assertEquals("₱12.345", ShiftlyFormatters.formatCurrency("₱", 12.345))
        assertEquals("₱1,388.89", ShiftlyFormatters.formatCurrency("₱ ", 1388.89))
        assertEquals("-₱99.99", ShiftlyFormatters.formatCurrency("₱", -99.99))
        assertEquals("-₱99.999", ShiftlyFormatters.formatCurrency("₱", -99.9999))
        assertEquals("₱0", ShiftlyFormatters.formatCurrency("₱", 0.0009, showPlus = true))
    }

    @Test
    fun formatDecimalGrouping_insertsThousandsCommasAndMapsOffsetsAccurately() {
        assertEquals("", ShiftlyFormatters.formatDecimalGrouping(""))
        assertEquals(".", ShiftlyFormatters.formatDecimalGrouping("."))
        assertEquals("999", ShiftlyFormatters.formatDecimalGrouping("999"))
        assertEquals("1,000", ShiftlyFormatters.formatDecimalGrouping("1000"))
        assertEquals("1,388.89", ShiftlyFormatters.formatDecimalGrouping("1388.89"))
        assertEquals("45,000", ShiftlyFormatters.formatDecimalGrouping("45000"))
        assertEquals("1,234,567.50", ShiftlyFormatters.formatDecimalGrouping("1234567.50"))
        assertEquals("1,000.", ShiftlyFormatters.formatDecimalGrouping("1000."))

        val grouped = ShiftlyFormatters.formatDecimalGroupingWithOffsets("1388.89")
        assertEquals("1,388.89", grouped.text)
        assertEquals(0, grouped.originalToTransformed[0])
        assertEquals(2, grouped.originalToTransformed[1])
        assertEquals(5, grouped.originalToTransformed[4])
        assertEquals(8, grouped.originalToTransformed[7])
        assertEquals(0, grouped.transformedToOriginal[0])
        assertEquals(1, grouped.transformedToOriginal[1])
        assertEquals(1, grouped.transformedToOriginal[2])
        assertEquals(4, grouped.transformedToOriginal[5])
        assertEquals(7, grouped.transformedToOriginal[8])
    }

    @Test
    fun formatHours_omitsDecimalOnWholeHours_andShowsTenthsWhenNeeded() {
        assertEquals("0 hours", ShiftlyFormatters.formatHours(0.0))
        assertEquals("1 hour", ShiftlyFormatters.formatHours(1.0))
        assertEquals("6 hours", ShiftlyFormatters.formatHours(6.0))
        assertEquals("6.5 hours", ShiftlyFormatters.formatHours(6.5))

        assertEquals("0h", ShiftlyFormatters.formatHours(0.0, compact = true))
        assertEquals("6h", ShiftlyFormatters.formatHours(6.0, compact = true))
        assertEquals("6.5h", ShiftlyFormatters.formatHours(6.5, compact = true))
    }

    @Test
    fun sharedFormattingAndInputHelpers_workAccurately() {
        assertEquals(12.35, ShiftlyFormatters.round2(12.345), 0.0001)
        assertEquals(0.0, ShiftlyFormatters.round2(Double.NaN), 0.0001)

        assertEquals("123.45", ShiftlyFormatters.filterDecimalInput("a12b3.4.5c"))
        assertEquals("12.34", ShiftlyFormatters.filterDecimalInput("12.3456", maxDecimalPlaces = 2))
        assertEquals("12.345", ShiftlyFormatters.filterDecimalInput("12.3456", maxDecimalPlaces = 3))

        assertEquals("", ShiftlyFormatters.formatEditableDecimal(0.0))
        assertEquals("150", ShiftlyFormatters.formatEditableDecimal(150.0))
        assertEquals("96.38", ShiftlyFormatters.formatEditableDecimal(96.38))
        assertEquals("12.345", ShiftlyFormatters.formatEditableDecimal(12.3456))
        assertEquals("12.5", ShiftlyFormatters.formatEditableDecimal(12.5))

        assertEquals("12 AM", ShiftlyFormatters.formatCompact12h(0, 0))
        assertEquals("9 AM", ShiftlyFormatters.formatCompact12h(9, 0))
        assertEquals("2:30 PM", ShiftlyFormatters.formatCompact12h(14, 30))

        assertEquals("9 AM to 5 PM", ShiftlyFormatters.sanitizePresetLabel("9 AM – 5 PM"))
        assertEquals("9 AM to 5 PM", ShiftlyFormatters.sanitizePresetLabel("9 AM — 5 PM"))

        assertEquals(listOf(2027, 2026, 2025, 2024, 2023, 2022, 2021), ShiftlyFormatters.defaultSelectableYears(2026))
    }

    @Test
    fun formatHomeCurrency_preservesUpToThreeDecimalsWithoutRoundingUp() {
        assertEquals("₱12.345", formatHomeCurrency("₱", 12.345))
        assertEquals("₱96.385", formatHomeCurrency("₱", 96.3859))
        assertEquals("₱100", formatHomeCurrency("₱", 100.0))
    }
}

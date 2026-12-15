package com.example.shiftly.utils

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToLong

object ShiftlyFormatters {

    private fun decimalFormat(pattern: String): DecimalFormat {
        val symbols = DecimalFormatSymbols(Locale.US)
        return DecimalFormat(pattern, symbols)
    }

    /** Truncates a finite value to 3 decimal places without rounding up (returns 0 for NaN/Infinity). */
    fun truncate3(value: Double): BigDecimal {
        if (!value.isFinite()) return BigDecimal.ZERO
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.DOWN)
    }

    /** Rounds a finite value to 2 decimal places (returns 0.0 for NaN/Infinity). */
    fun round2(value: Double): Double =
        if (value.isFinite()) (value * 100.0).roundToLong() / 100.0 else 0.0

    /** Filters raw numeric text input to digits and at most one decimal point. */
    fun filterDecimalInput(raw: String, maxDecimalPlaces: Int? = null): String {
        val sb = StringBuilder()
        var hasDot = false
        var decimals = 0
        for (ch in raw) {
            if (ch.isDigit()) {
                if (hasDot && maxDecimalPlaces != null && decimals >= maxDecimalPlaces) continue
                sb.append(ch)
                if (hasDot) decimals++
            } else if (ch == '.' && !hasDot) {
                hasDot = true
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /** Formats a positive double for text fields up to 3 decimal places without rounding up, omitting trailing zeros. */
    fun formatEditableDecimal(value: Double): String {
        if (!value.isFinite() || value <= 0.0) return ""
        val truncated = truncate3(value)
        if (truncated.compareTo(BigDecimal.ZERO) <= 0) return ""
        val stripped = truncated.stripTrailingZeros()
        return if (stripped.scale() <= 0) {
            stripped.toBigInteger().toString()
        } else {
            stripped.toPlainString()
        }
    }

    /** Formats a 24-hour clock pair compactly (e.g. `9 AM`, `2:30 PM`). */
    fun formatCompact12h(hour24: Int, minute: Int): String {
        val h24 = hour24.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val period = if (h24 < 12) "AM" else "PM"
        val hour12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return if (m == 0) {
            "$hour12 $period"
        } else {
            "$hour12:${m.toString().padStart(2, '0')} $period"
        }
    }

    /** Normalizes dash separators in preset labels to `" to "`. */
    fun sanitizePresetLabel(raw: String): String = raw
        .replace(" \u2014 ", " to ")
        .replace(" \u2013 ", " to ")
        .replace("\u2014", " to ")
        .replace("\u2013", " to ")
        .replace(" - ", " to ")
        .trim()

    /** Standard descending 7-year picker range centered around [currentYear]. */
    fun defaultSelectableYears(currentYear: Int = LocalDate.now().year): List<Int> =
        ((currentYear - 5)..(currentYear + 1)).toList().reversed()

    /**
     * Inserts thousands commas into a raw numeric input string (e.g. `"1388.89"` -> `"1,388.89"`,
     * `"45000"` -> `"45,000"`, `"1000."` -> `"1,000."`) alongside exact cursor offset mappings.
     */
    data class GroupedInputResult(
        val text: String,
        val originalToTransformed: IntArray,
        val transformedToOriginal: IntArray
    )

    fun formatDecimalGroupingWithOffsets(raw: String): GroupedInputResult {
        if (raw.isEmpty()) {
            return GroupedInputResult(
                text = "",
                originalToTransformed = intArrayOf(0),
                transformedToOriginal = intArrayOf(0)
            )
        }
        val dotIndex = raw.indexOf('.')
        val intEnd = if (dotIndex >= 0) dotIndex else raw.length
        val intPartIsDigits = intEnd > 3 && (0 until intEnd).all { raw[it].isDigit() }
        if (!intPartIsDigits) {
            val identity = IntArray(raw.length + 1) { it }
            return GroupedInputResult(
                text = raw,
                originalToTransformed = identity,
                transformedToOriginal = identity.copyOf()
            )
        }

        val sb = StringBuilder(raw.length + intEnd / 3)
        val origToTrans = IntArray(raw.length + 1)
        val transToOrigList = ArrayList<Int>(raw.length + intEnd / 3 + 1)
        var transIdx = 0

        for (i in raw.indices) {
            if (i in 1 until intEnd && (intEnd - i) % 3 == 0) {
                sb.append(',')
                transToOrigList.add(i)
                transIdx++
            }
            origToTrans[i] = transIdx
            sb.append(raw[i])
            transToOrigList.add(i)
            transIdx++
        }
        origToTrans[raw.length] = transIdx
        transToOrigList.add(raw.length)

        val transToOrig = IntArray(transToOrigList.size) { transToOrigList[it] }
        return GroupedInputResult(
            text = sb.toString(),
            originalToTransformed = origToTrans,
            transformedToOriginal = transToOrig
        )
    }

    /** Formats a raw decimal input string with thousands commas for display (e.g. `1,388.89`). */
    fun formatDecimalGrouping(raw: String): String = formatDecimalGroupingWithOffsets(raw).text

    /**
     * Formats currency cleanly without rounding up: truncates to 3 decimal places,
     * omits `.000` on whole amounts (e.g. `₱0`, `₱1,250`), and strips trailing zeros
     * while preserving up to 3 decimal digits (e.g. `₱1,388.89`, `₱1,388.889`).
     */
    fun formatCurrency(
        symbol: String,
        amount: Double,
        showPlus: Boolean = false,
        showMinus: Boolean = false
    ): String {
        val cleanSymbol = symbol.trim()
        val truncated = truncate3(amount)
        val absTruncated = truncated.abs()
        val isPositive = truncated.compareTo(BigDecimal.ZERO) > 0
        val isNegative = truncated.compareTo(BigDecimal.ZERO) < 0
        val prefix = when {
            isNegative -> "-"
            showMinus && isPositive -> "-"
            showPlus && isPositive -> "+"
            else -> ""
        }
        val formatter = decimalFormat("#,##0.###").apply {
            roundingMode = RoundingMode.DOWN
        }
        val formattedNumber = formatter.format(absTruncated)
        return "$prefix$cleanSymbol$formattedNumber"
    }

    /**
     * Formats hours cleanly: omits `.0` on whole hours (e.g. `0 hours`, `6 hours`, or `6h`),
     * and shows 1 decimal only when tenths are `1..9` (e.g. `6.5 hours`, `1.5h`).
     */
    fun formatHours(hours: Double, compact: Boolean = false): String {
        val safe = if (hours.isFinite() && hours >= 0.0) hours else 0.0
        val totalTenths = (safe * 10.0).roundToLong()
        val whole = totalTenths / 10L
        val tenths = totalTenths % 10L
        val numStr = if (tenths == 0L) {
            whole.toString()
        } else {
            "$whole.$tenths"
        }
        return if (compact) {
            "${numStr}h"
        } else {
            val unit = if (tenths == 0L && whole == 1L) "hour" else "hours"
            "$numStr $unit"
        }
    }
}

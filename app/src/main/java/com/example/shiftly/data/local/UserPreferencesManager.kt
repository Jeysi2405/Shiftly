package com.example.shiftly.data.local

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.shiftly.utils.CutoffSchedule
import com.example.shiftly.utils.ExpenseCategoryCatalog
import java.io.IOException
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shiftly_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

enum class InAppNotificationType {
    SHIFT_REMINDER,
    SPLIT_BILL,
    BILL_DUE,
    LOAN_DUE,
    IOU_DUE
}

@Immutable
data class InAppNotificationItem(
    val id: String,
    val eventKey: String,
    val type: InAppNotificationType,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val isRead: Boolean = false,
    val hasShownToast: Boolean = false
)

enum class WorkShiftType(val label: String) {
    OPENING("Opening"),
    MID("Mid"),
    CLOSING("Closing"),
    GRAVEYARD("Graveyard");

    companion object {
        /**
         * Automatically selects Opening, Mid, Closing, or Graveyard based on chosen shift time.
         * - Graveyard: starts 9:00 PM..4:59 AM or covers >= 50% overnight hours (10:00 PM..6:00 AM)
         * - Opening:   starts 5:00 AM..10:59 AM
         * - Mid:       starts 11:00 AM..1:59 PM
         * - Closing:   starts 2:00 PM..8:59 PM
         */
        fun inferFromTime(
            startHour24: Int,
            startMinute: Int,
            endHour24: Int,
            endMinute: Int
        ): WorkShiftType {
            val sH = startHour24.coerceIn(0, 23)
            val sM = startMinute.coerceIn(0, 59)
            val eH = endHour24.coerceIn(0, 23)
            val eM = endMinute.coerceIn(0, 59)
            val startMins = sH * 60 + sM
            var endMins = eH * 60 + eM
            if (endMins <= startMins) endMins += 24 * 60

            var overnightMins = 0
            for (m in startMins until endMins) {
                val h = (m / 60) % 24
                if (h >= 22 || h < 6) overnightMins++
            }
            val totalMins = (endMins - startMins).coerceAtLeast(1)

            return when {
                sH >= 21 || sH < 5 -> GRAVEYARD
                overnightMins * 2 >= totalMins -> GRAVEYARD
                sH in 5..10 -> OPENING
                sH in 11..13 -> MID
                else -> CLOSING
            }
        }

        /** Extracts the base WorkShiftType from a saved name like "Opening", "Opening 2", or "Graveyard 3". */
        fun fromSavedName(rawName: String?): WorkShiftType? {
            val cleaned = rawName?.trim().orEmpty()
            if (cleaned.isEmpty()) return null
            val base = cleaned.replace(Regex("\\s+\\d+$"), "").trim()
            return entries.firstOrNull { it.label.equals(base, ignoreCase = true) }
        }
    }
}

@Immutable
data class ShiftTimePreset(
    val id: String,
    val label: String,
    val startHour24: Int,
    val startMinute: Int,
    val endHour24: Int,
    val endMinute: Int,
    val name: String = ""
) {
    val cleanName: String
        get() = name.trim()

    val hasCustomName: Boolean
        get() = cleanName.isNotEmpty()

    val timeRangeLabel: String
        get() = "${com.example.shiftly.utils.ShiftlyFormatters.formatCompact12h(startHour24, startMinute)} – ${com.example.shiftly.utils.ShiftlyFormatters.formatCompact12h(endHour24, endMinute)}"

    val displayTitle: String
        get() = cleanName.ifEmpty { timeRangeLabel }

    val displaySubtitle: String?
        get() = if (hasCustomName) timeRangeLabel else null

    val resolvedWorkShiftType: WorkShiftType
        get() = WorkShiftType.fromSavedName(name)
            ?: WorkShiftType.inferFromTime(startHour24, startMinute, endHour24, endMinute)

    companion object {
        /**
         * Assigns clean WorkShiftType names and numbers duplicates starting from 2
         * (e.g. "Opening", "Opening 2", "Graveyard", "Graveyard 2").
         */
        fun normalizePresetNames(presets: List<ShiftTimePreset>): List<ShiftTimePreset> {
            val counts = mutableMapOf<WorkShiftType, Int>()
            return presets.map { preset ->
                val type = preset.resolvedWorkShiftType
                val occurrence = (counts[type] ?: 0) + 1
                counts[type] = occurrence
                val numberedName = if (occurrence == 1) type.label else "${type.label} $occurrence"
                if (preset.name == numberedName) preset else preset.copy(name = numberedName)
            }
        }

        /**
         * Appends the given shift time as a saved choice (and normalizes shift type names)
         * if no existing saved choice already has the exact same start and end hours/minutes.
         */
        fun addIfAbsent(
            presets: List<ShiftTimePreset>,
            startHour24: Int,
            startMinute: Int,
            endHour24: Int,
            endMinute: Int,
            id: String = "p_${System.currentTimeMillis()}"
        ): List<ShiftTimePreset> {
            val safeStartH = startHour24.coerceIn(0, 23)
            val safeStartM = startMinute.coerceIn(0, 59)
            val safeEndH = endHour24.coerceIn(0, 23)
            val safeEndM = endMinute.coerceIn(0, 59)
            val exists = presets.any {
                it.startHour24 == safeStartH &&
                    it.startMinute == safeStartM &&
                    it.endHour24 == safeEndH &&
                    it.endMinute == safeEndM
            }
            if (exists) return presets
            val shiftType = WorkShiftType.inferFromTime(safeStartH, safeStartM, safeEndH, safeEndM)
            val label = "${com.example.shiftly.utils.ShiftlyFormatters.formatCompact12h(safeStartH, safeStartM)} – ${com.example.shiftly.utils.ShiftlyFormatters.formatCompact12h(safeEndH, safeEndM)}"
            return normalizePresetNames(
                presets + ShiftTimePreset(
                    id = id,
                    label = label,
                    startHour24 = safeStartH,
                    startMinute = safeStartM,
                    endHour24 = safeEndH,
                    endMinute = safeEndM,
                    name = shiftType.label
                )
            )
        }

        /**
         * Combines saved shift time presets with unique times from logged shift history
         * (deduplicated by exact start and end hour/minute) and normalizes display names.
         */
        fun mergeWithLoggedTimes(
            presets: List<ShiftTimePreset>,
            loggedTimes: List<SavedShiftTime>
        ): List<ShiftTimePreset> {
            var merged = normalizePresetNames(presets)
            loggedTimes.forEach { logged ->
                merged = addIfAbsent(
                    presets = merged,
                    startHour24 = logged.startHour24,
                    startMinute = logged.startMinute,
                    endHour24 = logged.endHour24,
                    endMinute = logged.endMinute,
                    id = "logged_${logged.startHour24}_${logged.startMinute}_${logged.endHour24}_${logged.endMinute}"
                )
            }
            return merged
        }
    }
}

enum class PaydaySplitShareType {
    FIXED,
    PERCENT;

    companion object {
        fun fromStored(raw: String?): PaydaySplitShareType =
            if (raw?.trim()?.uppercase() == "PERCENT") PERCENT else FIXED
    }
}

@Immutable
data class PaydaySplitAllocation(
    val id: String = UUID.randomUUID().toString(),
    val walletKey: String,
    val shareType: PaydaySplitShareType = PaydaySplitShareType.FIXED,
    val value: Double = 0.0
)

@Immutable
data class PaydayAutoSplitRule(
    val enabled: Boolean = false,
    val remainderWalletKey: String = com.example.shiftly.utils.WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY,
    val allocations: List<PaydaySplitAllocation> = emptyList()
) {
    val hasActiveSplit: Boolean
        get() = enabled && allocations.any { it.walletKey.isNotBlank() && it.value.isFinite() && it.value > 0.0 }
}

@Immutable
data class ScheduledRepeatShift(
    val id: String = UUID.randomUUID().toString(),
    val dateEpochDay: Long,
    val startHour24: Int,
    val startMinute: Int,
    val endHour24: Int,
    val endMinute: Int,
    val templateName: String = "",
    val breakMinutes: Int = 0,
    val autoDetectHolidays: Boolean = true,
    val overtimeNote: String = "",
    val workdayCost: Double = 0.0,
    val triggerAtMillis: Long,
    val notified: Boolean = false
)

@Immutable
data class IouEntrySetting(
    val id: String = UUID.randomUUID().toString(),
    val personName: String,
    val amount: Double,
    val isLent: Boolean,
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    val note: String = "",
    val isSettled: Boolean = false,
    val paidAmount: Double = 0.0,
    val dueDateEpochDay: Long? = null
) {
    val safeTotalAmount: Double
        get() = amount.takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0

    val effectivePaidAmount: Double
        get() = if (isSettled) {
            safeTotalAmount
        } else {
            (paidAmount.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, safeTotalAmount)
        }

    val remainingAmount: Double
        get() = (safeTotalAmount - effectivePaidAmount).coerceAtLeast(0.0)

    val isEffectivelySettled: Boolean
        get() = isSettled || (safeTotalAmount > 0.0 && remainingAmount <= 0.009)
}

/**
 * Legacy DataStore loan model retained solely for one-time migration into Room
 * and tolerant decoding of pre-v7 backup files.
 */
@Immutable
data class InstallmentLoan(
    val id: String = UUID.randomUUID().toString(),
    val itemName: String,
    val lenderOrStore: String = "",
    val installmentAmount: Double,
    val totalInstallments: Int,
    val paidInstallments: Int = 0,
    val downPayment: Double = 0.0,
    val frequency: String = FREQ_MONTHLY,
    val dueDayLabel: String = "",
    val startDateMillis: Long = System.currentTimeMillis(),
    val autoLogExpense: Boolean = true
) {
    val totalFinancedAmount: Double
        get() = (installmentAmount.takeIf { it.isFinite() } ?: 0.0).coerceAtLeast(0.0) *
            totalInstallments.coerceAtLeast(0)

    val totalContractAmount: Double
        get() = totalFinancedAmount +
            (downPayment.takeIf { it.isFinite() } ?: 0.0).coerceAtLeast(0.0)

    companion object {
        const val FREQ_MONTHLY = "Monthly"
        const val FREQ_SEMI_MONTHLY = "Semi-Monthly"
        const val FREQ_WEEKLY = "Weekly"
        const val FREQ_EVERYDAY = "Everyday"

        fun normalizeFrequency(raw: String): String = when {
            raw.equals(FREQ_SEMI_MONTHLY, ignoreCase = true) -> FREQ_SEMI_MONTHLY
            raw.equals(FREQ_WEEKLY, ignoreCase = true) -> FREQ_WEEKLY
            raw.equals(FREQ_EVERYDAY, ignoreCase = true) -> FREQ_EVERYDAY
            else -> FREQ_MONTHLY
        }
    }
}

enum class DeductionCalculationMode {
    FIXED,
    AUTO_EARNINGS;

    companion object {
        fun fromStored(raw: String?): DeductionCalculationMode =
            if (raw?.trim()?.uppercase() == "AUTO_EARNINGS") AUTO_EARNINGS else FIXED
    }
}

enum class DeductionCutoffSplit {
    SPLIT_BOTH_CUTOFFS,
    SECOND_CUTOFF_ONLY;

    companion object {
        fun fromStored(raw: String?): DeductionCutoffSplit =
            if (raw?.trim()?.uppercase() == "SECOND_CUTOFF_ONLY") SECOND_CUTOFF_ONLY else SPLIT_BOTH_CUTOFFS
    }
}

@Immutable
data class GovernmentDeductionsConfig(
    val sss: Double = 0.0,
    val philHealth: Double = 0.0,
    val pagIbig: Double = 0.0,
    val withholdingTax: Double = 0.0,
    val customLabel: String = "Custom",
    val customAmount: Double = 0.0,
    val mode: DeductionCalculationMode = DeductionCalculationMode.FIXED,
    val cutoffSplit: DeductionCutoffSplit = DeductionCutoffSplit.SPLIT_BOTH_CUTOFFS,
    val isMinimumWageEarner: Boolean = true,
    val includeSss: Boolean = true,
    val includePhilHealth: Boolean = true,
    val includePagIbig: Boolean = true
) {
    val totalDeductions: Double
        get() = (sss.coerceAtLeast(0.0) +
            philHealth.coerceAtLeast(0.0) +
            pagIbig.coerceAtLeast(0.0) +
            withholdingTax.coerceAtLeast(0.0) +
            customAmount.coerceAtLeast(0.0))
}

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("Auto");

    companion object {
        fun fromStored(raw: String?): AppThemeMode = when (raw?.trim()?.uppercase()) {
            "LIGHT" -> LIGHT
            "SYSTEM", "AUTO" -> SYSTEM
            else -> DARK
        }
    }
}

@Immutable
data class SavedShiftTime(
    val startHour24: Int,
    val startMinute: Int,
    val endHour24: Int,
    val endMinute: Int
)

@Immutable
data class ShiftlySettingsSnapshot(
    val notificationsEnabled: Boolean = true,
    val shiftTimePresets: List<ShiftTimePreset> = DEFAULT_SHIFT_TIME_PRESETS,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val lastBackupMillis: Long = 0L,
    val cutoffSchedule: CutoffSchedule = CutoffSchedule.SEMI_MONTHLY_1_15,
    val customCutoffFirstDay: Int = 15,
    val customCutoffSecondDay: Int = 31,
    val defaultBreakMinutes: Int = 0,
    val shiftReminderHour: Int = 12,
    val shiftReminderMinute: Int = 0,
    val thirteenthMonthBasicPayOnly: Boolean = true,
    val appLockEnabled: Boolean = false,
    val customExpenseCategories: List<String> = emptyList(),
    val hiddenDefaultExpenseCategories: List<String> = emptyList(),
    val paydayAutoSplitRule: PaydayAutoSplitRule = PaydayAutoSplitRule(),
    val lastSavedShiftTime: SavedShiftTime? = null,
    val splitBillDefaultParticipants: List<String> = emptyList()
) {
    companion object {
        val DEFAULT_SHIFT_TIME_PRESETS: List<ShiftTimePreset> = emptyList()
    }
}

/**
 * Pure JSON serializer/deserializer for structured user preferences.
 * Uses single-entry raw-string caches so unrelated preference writes preserve List references.
 */
object PreferenceJsonCodec {
    private class CachedJsonDecode<T>(
        val raw: String,
        val value: List<T>
    )

    @Volatile
    private var cachedShiftTimePresets: CachedJsonDecode<ShiftTimePreset>? = null

    @Volatile
    private var cachedInAppNotifications: CachedJsonDecode<InAppNotificationItem>? = null

    @Volatile
    private var cachedInstallmentLoans: CachedJsonDecode<InstallmentLoan>? = null

    @Volatile
    private var cachedPaydayAutoSplitRule: Pair<String, PaydayAutoSplitRule>? = null

    @Volatile
    private var cachedScheduledRepeatShifts: CachedJsonDecode<ScheduledRepeatShift>? = null

    fun encodeShiftTimePresets(items: List<ShiftTimePreset>): String =
        JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("label", item.label.trim())
                        put("startHour24", item.startHour24.coerceIn(0, 23))
                        put("startMinute", item.startMinute.coerceIn(0, 59))
                        put("endHour24", item.endHour24.coerceIn(0, 23))
                        put("endMinute", item.endMinute.coerceIn(0, 59))
                        val cleanName = item.name.trim()
                        if (cleanName.isNotEmpty()) {
                            put("name", cleanName)
                        }
                    }
                )
            }
        }.toString()

    fun decodeShiftTimePresets(raw: String?): List<ShiftTimePreset> {
        if (raw.isNullOrBlank()) return ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS
        cachedShiftTimePresets?.takeIf { it.raw == raw }?.let { return it.value }

        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS
        val parsed = runCatching {
            val array = JSONArray(trimmed)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val label = obj.optString("label", "").trim()
                    val name = obj.optString("name", "").trim()
                    val startHour24 = obj.optInt("startHour24", 0).coerceIn(0, 23)
                    val startMinute = obj.optInt("startMinute", 0).coerceIn(0, 59)
                    val endHour24 = obj.optInt("endHour24", 6).coerceIn(0, 23)
                    val endMinute = obj.optInt("endMinute", 0).coerceIn(0, 59)
                    val resolvedLabel = label.ifEmpty {
                        "${com.example.shiftly.utils.ShiftlyFormatters.formatCompact12h(startHour24, startMinute)} – ${com.example.shiftly.utils.ShiftlyFormatters.formatCompact12h(endHour24, endMinute)}"
                    }
                    if (id.isNotEmpty() && (resolvedLabel.isNotEmpty() || name.isNotEmpty())) {
                        add(
                            ShiftTimePreset(
                                id = id,
                                label = resolvedLabel,
                                startHour24 = startHour24,
                                startMinute = startMinute,
                                endHour24 = endHour24,
                                endMinute = endMinute,
                                name = name
                            )
                        )
                    }
                }
            }
        }.getOrNull()
        val result = parsed ?: ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS
        cachedShiftTimePresets = CachedJsonDecode(raw, result)
        return result
    }

    fun encodePaydayAutoSplitRule(rule: PaydayAutoSplitRule): String =
        JSONObject().apply {
            put("enabled", rule.enabled)
            put(
                "remainderWalletKey",
                rule.remainderWalletKey.trim()
                    .ifBlank { com.example.shiftly.utils.WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY }
            )
            put(
                "allocations",
                JSONArray().apply {
                    rule.allocations.forEach { alloc ->
                        val walletKey = alloc.walletKey.trim()
                        val value = alloc.value.takeIf { it.isFinite() && it > 0.0 } ?: return@forEach
                        if (walletKey.isEmpty()) return@forEach
                        put(
                            JSONObject().apply {
                                put("id", alloc.id.trim().ifBlank { UUID.randomUUID().toString() })
                                put("walletKey", walletKey)
                                put("shareType", alloc.shareType.name)
                                put("value", value)
                            }
                        )
                    }
                }
            )
        }.toString()

    fun decodePaydayAutoSplitRule(raw: String?): PaydayAutoSplitRule {
        if (raw.isNullOrBlank()) return PaydayAutoSplitRule()
        cachedPaydayAutoSplitRule?.takeIf { it.first == raw }?.let { return it.second }

        val trimmed = raw.trim()
        if (!trimmed.startsWith("{")) return PaydayAutoSplitRule()
        val parsed = runCatching {
            val obj = JSONObject(trimmed)
            val enabled = obj.optBoolean("enabled", false)
            val remainderWalletKey = obj.optString("remainderWalletKey", "")
                .trim()
                .ifBlank { com.example.shiftly.utils.WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY }
            val allocArray = obj.optJSONArray("allocations")
            val allocations = buildList {
                if (allocArray != null) {
                    for (i in 0 until allocArray.length()) {
                        val item = allocArray.optJSONObject(i) ?: continue
                        val walletKey = item.optString("walletKey", "").trim()
                        val value = item.optDouble("value", Double.NaN)
                        if (walletKey.isEmpty() || !value.isFinite() || value <= 0.0) continue
                        val shareType = PaydaySplitShareType.fromStored(item.optString("shareType", ""))
                        val safeValue = if (shareType == PaydaySplitShareType.PERCENT) {
                            value.coerceIn(0.01, 100.0)
                        } else {
                            value
                        }
                        add(
                            PaydaySplitAllocation(
                                id = item.optString("id", "").trim().ifBlank { "split_$i" },
                                walletKey = walletKey,
                                shareType = shareType,
                                value = safeValue
                            )
                        )
                    }
                }
            }
            PaydayAutoSplitRule(
                enabled = enabled,
                remainderWalletKey = remainderWalletKey,
                allocations = allocations
            )
        }.getOrDefault(PaydayAutoSplitRule())
        cachedPaydayAutoSplitRule = raw to parsed
        return parsed
    }

    fun encodeScheduledRepeatShifts(items: List<ScheduledRepeatShift>): String =
        JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id.trim().ifBlank { UUID.randomUUID().toString() })
                        put("dateEpochDay", item.dateEpochDay)
                        put("startHour24", item.startHour24.coerceIn(0, 23))
                        put("startMinute", item.startMinute.coerceIn(0, 59))
                        put("endHour24", item.endHour24.coerceIn(0, 23))
                        put("endMinute", item.endMinute.coerceIn(0, 59))
                        val cleanName = item.templateName.trim()
                        if (cleanName.isNotEmpty()) put("templateName", cleanName)
                        put("breakMinutes", item.breakMinutes.coerceIn(0, 180))
                        put("autoDetectHolidays", item.autoDetectHolidays)
                        if (item.overtimeNote.isNotBlank()) put("overtimeNote", item.overtimeNote.trim())
                        if (item.workdayCost.isFinite() && item.workdayCost > 0.0) put("workdayCost", item.workdayCost)
                        put("triggerAtMillis", item.triggerAtMillis)
                        put("notified", item.notified)
                    }
                )
            }
        }.toString()

    fun decodeScheduledRepeatShifts(raw: String?): List<ScheduledRepeatShift> {
        if (raw.isNullOrBlank()) return emptyList()
        cachedScheduledRepeatShifts?.takeIf { it.raw == raw }?.let { return it.value }

        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val parsed = runCatching {
            val array = JSONArray(trimmed)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val epochDay = obj.optLong("dateEpochDay", Long.MIN_VALUE)
                    val triggerAt = obj.optLong("triggerAtMillis", 0L)
                    if (id.isEmpty() || epochDay == Long.MIN_VALUE || triggerAt <= 0L) continue
                    val cost = obj.optDouble("workdayCost", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                    add(
                        ScheduledRepeatShift(
                            id = id,
                            dateEpochDay = epochDay,
                            startHour24 = obj.optInt("startHour24", 9).coerceIn(0, 23),
                            startMinute = obj.optInt("startMinute", 0).coerceIn(0, 59),
                            endHour24 = obj.optInt("endHour24", 17).coerceIn(0, 23),
                            endMinute = obj.optInt("endMinute", 0).coerceIn(0, 59),
                            templateName = obj.optString("templateName", "").trim(),
                            breakMinutes = obj.optInt("breakMinutes", 0).coerceIn(0, 180),
                            autoDetectHolidays = obj.optBoolean("autoDetectHolidays", true),
                            overtimeNote = obj.optString("overtimeNote", "").trim(),
                            workdayCost = cost,
                            triggerAtMillis = triggerAt,
                            notified = obj.optBoolean("notified", false)
                        )
                    )
                }
            }.sortedBy { it.triggerAtMillis }
        }.getOrDefault(emptyList())
        cachedScheduledRepeatShifts = CachedJsonDecode(raw, parsed)
        return parsed
    }

    fun encodeInAppNotifications(items: List<InAppNotificationItem>): String =
        JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("eventKey", item.eventKey)
                        put("type", item.type.name)
                        put("title", item.title.trim())
                        put("message", item.message.trim())
                        put("timestampMillis", item.timestampMillis)
                        put("isRead", item.isRead)
                        put("hasShownToast", item.hasShownToast)
                    }
                )
            }
        }.toString()

    fun decodeInAppNotifications(raw: String?): List<InAppNotificationItem> {
        if (raw.isNullOrBlank()) return emptyList()
        cachedInAppNotifications?.takeIf { it.raw == raw }?.let { return it.value }

        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val parsed = runCatching {
            val array = JSONArray(trimmed)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val title = obj.optString("title", "").trim()
                    val message = obj.optString("message", "").trim()
                    val typeName = obj.optString("type", "")
                    // Gracefully skip notifications belonging to retired features
                    val type = runCatching { InAppNotificationType.valueOf(typeName) }.getOrNull()
                        ?: continue
                    val timestamp = obj.optLong("timestampMillis", 0L)
                    if (id.isNotEmpty() && title.isNotEmpty()) {
                        add(
                            InAppNotificationItem(
                                id = id,
                                eventKey = obj.optString("eventKey", id),
                                type = type,
                                title = title,
                                message = message,
                                timestampMillis = timestamp,
                                isRead = obj.optBoolean("isRead", false),
                                hasShownToast = obj.optBoolean("hasShownToast", false)
                            )
                        )
                    }
                }
            }.sortedByDescending { it.timestampMillis }
        }.getOrDefault(emptyList())

        cachedInAppNotifications = CachedJsonDecode(raw, parsed)
        return parsed
    }

    fun encodeIouEntries(items: List<IouEntrySetting>): String =
        JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("personName", item.personName.trim())
                        put("amount", item.amount)
                        put("isLent", item.isLent)
                        put("dateEpochDay", item.dateEpochDay)
                        put("note", item.note.trim())
                        put("isSettled", item.isSettled)
                        val cleanPaid = item.paidAmount.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
                        if (cleanPaid > 0.0) {
                            put("paidAmount", cleanPaid)
                        }
                        item.dueDateEpochDay?.let { put("dueDateEpochDay", it) }
                    }
                )
            }
        }.toString()

    fun decodeIouEntries(raw: String?): List<IouEntrySetting> {
        if (raw.isNullOrBlank()) return emptyList()
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        return runCatching {
            val array = JSONArray(trimmed)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val personName = obj.optString("personName", "").trim()
                    if (personName.isNotEmpty()) {
                        val totalAmt = obj.optDouble("amount", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                        val paidAmt = obj.optDouble("paidAmount", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                        val dueEpoch = if (obj.has("dueDateEpochDay") && !obj.isNull("dueDateEpochDay")) {
                            obj.optLong("dueDateEpochDay", Long.MIN_VALUE).takeIf { it != Long.MIN_VALUE }
                        } else {
                            null
                        }
                        add(
                            IouEntrySetting(
                                id = obj.optString("id", UUID.randomUUID().toString()),
                                personName = personName,
                                amount = totalAmt,
                                isLent = obj.optBoolean("isLent", true),
                                dateEpochDay = obj.optLong("dateEpochDay", LocalDate.now().toEpochDay()),
                                note = obj.optString("note", "").trim(),
                                isSettled = obj.optBoolean("isSettled", false),
                                paidAmount = paidAmt.coerceIn(0.0, totalAmt),
                                dueDateEpochDay = dueEpoch
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeInstallmentLoans(items: List<InstallmentLoan>): String =
        JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("itemName", item.itemName.trim())
                        put("lenderOrStore", item.lenderOrStore.trim())
                        put(
                            "installmentAmount",
                            item.installmentAmount.takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0
                        )
                        put("totalInstallments", item.totalInstallments.coerceAtLeast(1))
                        put("paidInstallments", item.paidInstallments.coerceIn(0, item.totalInstallments.coerceAtLeast(1)))
                        put(
                            "downPayment",
                            item.downPayment.takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0
                        )
                        put("frequency", InstallmentLoan.normalizeFrequency(item.frequency))
                        put("dueDayLabel", item.dueDayLabel.trim())
                        put("startDateMillis", item.startDateMillis)
                        put("autoLogExpense", item.autoLogExpense)
                    }
                )
            }
        }.toString()

    fun decodeInstallmentLoans(raw: String?): List<InstallmentLoan> {
        if (raw.isNullOrBlank()) return emptyList()
        cachedInstallmentLoans?.takeIf { it.raw == raw }?.let { return it.value }

        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val parsed = runCatching {
            val array = JSONArray(trimmed)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val itemName = obj.optString("itemName", "").trim()
                    val installmentAmount = obj.optDouble("installmentAmount", Double.NaN)
                    val totalInstallments = obj.optInt("totalInstallments", 0)
                    if (itemName.isNotEmpty() &&
                        installmentAmount.isFinite() && installmentAmount > 0.0 &&
                        totalInstallments > 0
                    ) {
                        val downPayment = obj.optDouble("downPayment", 0.0)
                            .takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                        add(
                            InstallmentLoan(
                                id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() },
                                itemName = itemName,
                                lenderOrStore = obj.optString("lenderOrStore", "").trim(),
                                installmentAmount = installmentAmount,
                                totalInstallments = totalInstallments,
                                paidInstallments = obj.optInt("paidInstallments", 0)
                                    .coerceIn(0, totalInstallments),
                                downPayment = downPayment,
                                frequency = InstallmentLoan.normalizeFrequency(
                                    obj.optString("frequency", InstallmentLoan.FREQ_MONTHLY)
                                ),
                                dueDayLabel = obj.optString("dueDayLabel", "").trim(),
                                startDateMillis = obj.optLong("startDateMillis", System.currentTimeMillis()),
                                autoLogExpense = obj.optBoolean("autoLogExpense", true)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())

        cachedInstallmentLoans = CachedJsonDecode(raw, parsed)
        return parsed
    }

    fun encodeStringList(items: List<String>): String =
        JSONArray().apply {
            items.forEach { put(it) }
        }.toString()

    fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        return runCatching {
            val array = JSONArray(trimmed)
            buildList {
                for (i in 0 until array.length()) {
                    val value = array.optString(i, "")
                    if (value.isNotBlank()) add(value)
                }
            }
        }.getOrDefault(emptyList())
    }
}

class UserPreferencesManager(private val context: Context) {

    companion object {
        private const val MAX_INBOX_ITEMS = 30
        private const val MAX_RECORDED_EVENT_KEYS = 80

        private val KEY_DEFAULT_HOURLY_RATE = doublePreferencesKey("default_hourly_rate")
        private val KEY_MINIMUM_WAGE_PER_DAY = doublePreferencesKey("minimum_wage_per_day")
        private val KEY_CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val KEY_SHIFT_TIME_PRESETS = stringPreferencesKey("shift_time_presets_serialized")
        private val KEY_LAST_SHIFT_NOTIFIED_DAY = longPreferencesKey("last_shift_notified_day")
        private val KEY_NOTIFICATION_INBOX = stringPreferencesKey("notification_inbox_serialized")
        private val KEY_RECORDED_NOTIFICATION_KEYS = stringPreferencesKey("recorded_notification_keys_serialized")
        private val KEY_IOU_ENTRIES = stringPreferencesKey("iou_entries_serialized")
        private val KEY_INSTALLMENT_LOANS = stringPreferencesKey("installment_loans_serialized")
        private val KEY_GOV_DEDUCTIONS = stringPreferencesKey("government_deductions_serialized")
        private val KEY_THEME_MODE = stringPreferencesKey("app_theme_mode")
        private val KEY_BALANCES_HIDDEN = booleanPreferencesKey("balances_hidden")
        private val KEY_CARD_LOCK_PIN_HASH = stringPreferencesKey("card_lock_pin_hash")
        private val KEY_CARD_LOCK_PIN_SALT = stringPreferencesKey("card_lock_pin_salt")
        private val KEY_LAST_BACKUP_MILLIS = longPreferencesKey("last_backup_millis")
        private val KEY_CUTOFF_SCHEDULE = stringPreferencesKey("cutoff_schedule")
        private val KEY_CUSTOM_CUTOFF_FIRST_DAY = intPreferencesKey("custom_cutoff_first_day")
        private val KEY_CUSTOM_CUTOFF_SECOND_DAY = intPreferencesKey("custom_cutoff_second_day")
        private val KEY_DEFAULT_BREAK_MINUTES = intPreferencesKey("default_break_minutes")
        private val KEY_SHIFT_REMINDER_HOUR = intPreferencesKey("shift_reminder_hour")
        private val KEY_SHIFT_REMINDER_MINUTE = intPreferencesKey("shift_reminder_minute")
        private val KEY_THIRTEENTH_BASIC_ONLY = booleanPreferencesKey("thirteenth_month_basic_only")
        private val KEY_APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        private val KEY_LAST_DUE_ALERT_DAY = longPreferencesKey("last_due_alert_notified_day")
        private val KEY_CUSTOM_EXPENSE_CATEGORIES = stringPreferencesKey("custom_expense_categories_serialized")
        private val KEY_HIDDEN_DEFAULT_EXPENSE_CATEGORIES = stringPreferencesKey("hidden_default_expense_categories_serialized")
        private val KEY_PAYDAY_AUTO_SPLIT_RULE = stringPreferencesKey("payday_auto_split_rule_serialized")
        private val KEY_SCHEDULED_REPEAT_SHIFTS = stringPreferencesKey("scheduled_repeat_shifts_serialized")
        private val KEY_LAST_SHIFT_START_HOUR = intPreferencesKey("last_shift_start_hour")
        private val KEY_LAST_SHIFT_START_MINUTE = intPreferencesKey("last_shift_start_minute")
        private val KEY_LAST_SHIFT_END_HOUR = intPreferencesKey("last_shift_end_hour")
        private val KEY_LAST_SHIFT_END_MINUTE = intPreferencesKey("last_shift_end_minute")
        private val KEY_SPLIT_BILL_DEFAULT_PARTICIPANTS = stringPreferencesKey("split_bill_default_participants_serialized")
    }

    private val safeData: Flow<Preferences> = context.dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    val defaultHourlyRate: Flow<Double> = safeData.map { prefs ->
        prefs[KEY_DEFAULT_HOURLY_RATE] ?: 0.0
    }.distinctUntilChanged()

    val minimumWagePerDay: Flow<Double> = safeData.map { prefs ->
        prefs[KEY_MINIMUM_WAGE_PER_DAY] ?: 0.0
    }.distinctUntilChanged()

    val governmentDeductions: Flow<GovernmentDeductionsConfig> = safeData.map { prefs ->
        val raw = prefs[KEY_GOV_DEDUCTIONS]
        if (raw.isNullOrBlank()) {
            GovernmentDeductionsConfig()
        } else {
            runCatching {
                val obj = JSONObject(raw)
                GovernmentDeductionsConfig(
                    sss = obj.optDouble("sss", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    philHealth = obj.optDouble("philHealth", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    pagIbig = obj.optDouble("pagIbig", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    withholdingTax = obj.optDouble("withholdingTax", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    customLabel = obj.optString("customLabel", "Custom").ifBlank { "Custom" },
                    customAmount = obj.optDouble("customAmount", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    mode = DeductionCalculationMode.fromStored(obj.optString("mode", "")),
                    cutoffSplit = DeductionCutoffSplit.fromStored(obj.optString("cutoffSplit", "")),
                    isMinimumWageEarner = obj.optBoolean("isMinimumWageEarner", true),
                    includeSss = obj.optBoolean("includeSss", true),
                    includePhilHealth = obj.optBoolean("includePhilHealth", true),
                    includePagIbig = obj.optBoolean("includePagIbig", true)
                )
            }.getOrDefault(GovernmentDeductionsConfig())
        }
    }.distinctUntilChanged()

    suspend fun saveGovernmentDeductions(config: GovernmentDeductionsConfig) {
        val json = JSONObject().apply {
            put("sss", config.sss.coerceAtLeast(0.0))
            put("philHealth", config.philHealth.coerceAtLeast(0.0))
            put("pagIbig", config.pagIbig.coerceAtLeast(0.0))
            put("withholdingTax", config.withholdingTax.coerceAtLeast(0.0))
            put("customLabel", config.customLabel.trim().ifBlank { "Custom" })
            put("customAmount", config.customAmount.coerceAtLeast(0.0))
            put("mode", config.mode.name)
            put("cutoffSplit", config.cutoffSplit.name)
            put("isMinimumWageEarner", config.isMinimumWageEarner)
            put("includeSss", config.includeSss)
            put("includePhilHealth", config.includePhilHealth)
            put("includePagIbig", config.includePagIbig)
        }.toString()
        context.dataStore.edit { prefs ->
            prefs[KEY_GOV_DEDUCTIONS] = json
        }
    }

    val currencySymbol: Flow<String> = safeData.map { prefs ->
        prefs[KEY_CURRENCY_SYMBOL] ?: "₱"
    }.distinctUntilChanged()

    val hasCompletedOnboarding: Flow<Boolean> = safeData.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }.distinctUntilChanged()

    val notificationInbox: Flow<List<InAppNotificationItem>> = safeData.map { prefs ->
        PreferenceJsonCodec.decodeInAppNotifications(prefs[KEY_NOTIFICATION_INBOX])
    }.distinctUntilChanged()

    val iouEntries: Flow<List<IouEntrySetting>> = safeData.map { prefs ->
        PreferenceJsonCodec.decodeIouEntries(prefs[KEY_IOU_ENTRIES])
    }.distinctUntilChanged()

    val scheduledRepeatShifts: Flow<List<ScheduledRepeatShift>> = safeData.map { prefs ->
        PreferenceJsonCodec.decodeScheduledRepeatShifts(prefs[KEY_SCHEDULED_REPEAT_SHIFTS])
    }.distinctUntilChanged()

    suspend fun setScheduledRepeatShifts(items: List<ScheduledRepeatShift>) {
        val serialized = PreferenceJsonCodec.encodeScheduledRepeatShifts(items.sortedBy { it.triggerAtMillis })
        context.dataStore.edit { prefs ->
            prefs[KEY_SCHEDULED_REPEAT_SHIFTS] = serialized
        }
    }

    suspend fun setIouEntries(items: List<IouEntrySetting>) {
        val serialized = PreferenceJsonCodec.encodeIouEntries(items)
        context.dataStore.edit { prefs ->
            prefs[KEY_IOU_ENTRIES] = serialized
        }
    }

    val legacyInstallmentLoans: Flow<List<InstallmentLoan>> = safeData.map { prefs ->
        PreferenceJsonCodec.decodeInstallmentLoans(prefs[KEY_INSTALLMENT_LOANS])
    }.distinctUntilChanged()

    suspend fun clearLegacyInstallmentLoans() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_INSTALLMENT_LOANS)
        }
    }

    val themeMode: Flow<AppThemeMode> = safeData.map { prefs ->
        AppThemeMode.fromStored(prefs[KEY_THEME_MODE])
    }.distinctUntilChanged()

    val settingsSnapshot: Flow<ShiftlySettingsSnapshot> = safeData.map { prefs ->
        val (safeFirstCutoff, safeSecondCutoff) = com.example.shiftly.utils.CutoffCalculator.normalizeCustomDays(
            firstEndDay = prefs[KEY_CUSTOM_CUTOFF_FIRST_DAY] ?: 15,
            secondEndDay = prefs[KEY_CUSTOM_CUTOFF_SECOND_DAY] ?: 31
        )
        val savedStartHour = prefs[KEY_LAST_SHIFT_START_HOUR]
        val savedEndHour = prefs[KEY_LAST_SHIFT_END_HOUR]
        val lastSavedShiftTime = if (savedStartHour != null && savedEndHour != null) {
            SavedShiftTime(
                startHour24 = savedStartHour.coerceIn(0, 23),
                startMinute = (prefs[KEY_LAST_SHIFT_START_MINUTE] ?: 0).coerceIn(0, 59),
                endHour24 = savedEndHour.coerceIn(0, 23),
                endMinute = (prefs[KEY_LAST_SHIFT_END_MINUTE] ?: 0).coerceIn(0, 59)
            )
        } else {
            null
        }
        ShiftlySettingsSnapshot(
            notificationsEnabled = prefs[KEY_NOTIFICATIONS_ENABLED] ?: true,
            shiftTimePresets = PreferenceJsonCodec.decodeShiftTimePresets(prefs[KEY_SHIFT_TIME_PRESETS]),
            themeMode = AppThemeMode.fromStored(prefs[KEY_THEME_MODE]),
            lastBackupMillis = prefs[KEY_LAST_BACKUP_MILLIS] ?: 0L,
            cutoffSchedule = CutoffSchedule.fromStored(prefs[KEY_CUTOFF_SCHEDULE]),
            customCutoffFirstDay = safeFirstCutoff,
            customCutoffSecondDay = safeSecondCutoff,
            defaultBreakMinutes = (prefs[KEY_DEFAULT_BREAK_MINUTES] ?: 0).coerceIn(0, 180),
            shiftReminderHour = (prefs[KEY_SHIFT_REMINDER_HOUR] ?: 12).coerceIn(0, 23),
            shiftReminderMinute = (prefs[KEY_SHIFT_REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            thirteenthMonthBasicPayOnly = prefs[KEY_THIRTEENTH_BASIC_ONLY] ?: true,
            appLockEnabled = prefs[KEY_APP_LOCK_ENABLED] ?: false,
            customExpenseCategories = ExpenseCategoryCatalog.sanitizeCustomCategories(
                PreferenceJsonCodec.decodeStringList(prefs[KEY_CUSTOM_EXPENSE_CATEGORIES])
            ),
            hiddenDefaultExpenseCategories = ExpenseCategoryCatalog.sanitizeHiddenDefaultCategories(
                PreferenceJsonCodec.decodeStringList(prefs[KEY_HIDDEN_DEFAULT_EXPENSE_CATEGORIES])
            ),
            paydayAutoSplitRule = PreferenceJsonCodec.decodePaydayAutoSplitRule(
                prefs[KEY_PAYDAY_AUTO_SPLIT_RULE]
            ),
            lastSavedShiftTime = lastSavedShiftTime,
            splitBillDefaultParticipants = com.example.shiftly.utils.SplitBillMath.sanitizeDefaultParticipantNames(
                PreferenceJsonCodec.decodeStringList(prefs[KEY_SPLIT_BILL_DEFAULT_PARTICIPANTS])
            )
        )
    }.distinctUntilChanged()

    suspend fun setLastBackupMillis(timestampMillis: Long) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_BACKUP_MILLIS] = timestampMillis
        }
    }

    suspend fun recordInAppNotification(
        eventKey: String,
        type: InAppNotificationType,
        title: String,
        message: String,
        timestampMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        val cleanKey = eventKey.trim()
        if (cleanKey.isEmpty() || cleanTitle.isEmpty()) return false

        var inserted = false
        context.dataStore.edit { prefs ->
            val recordedKeys = PreferenceJsonCodec.decodeStringList(prefs[KEY_RECORDED_NOTIFICATION_KEYS])
            val currentItems = PreferenceJsonCodec.decodeInAppNotifications(prefs[KEY_NOTIFICATION_INBOX])
            if (cleanKey in recordedKeys || currentItems.any { it.eventKey == cleanKey }) {
                return@edit
            }
            val newItem = InAppNotificationItem(
                id = UUID.randomUUID().toString(),
                eventKey = cleanKey,
                type = type,
                title = cleanTitle,
                message = cleanMessage,
                timestampMillis = timestampMillis,
                isRead = false,
                hasShownToast = false
            )
            val updatedItems = (listOf(newItem) + currentItems)
                .sortedByDescending { it.timestampMillis }
                .take(MAX_INBOX_ITEMS)
            val updatedKeys = (recordedKeys + cleanKey).takeLast(MAX_RECORDED_EVENT_KEYS)
            prefs[KEY_NOTIFICATION_INBOX] = PreferenceJsonCodec.encodeInAppNotifications(updatedItems)
            prefs[KEY_RECORDED_NOTIFICATION_KEYS] = PreferenceJsonCodec.encodeStringList(updatedKeys)
            inserted = true
        }
        return inserted
    }

    suspend fun markNotificationRead(id: String) {
        context.dataStore.edit { prefs ->
            val current = PreferenceJsonCodec.decodeInAppNotifications(prefs[KEY_NOTIFICATION_INBOX])
            var changed = false
            val updated = current.map { item ->
                if (item.id == id && (!item.isRead || !item.hasShownToast)) {
                    changed = true
                    item.copy(isRead = true, hasShownToast = true)
                } else {
                    item
                }
            }
            if (changed) {
                prefs[KEY_NOTIFICATION_INBOX] = PreferenceJsonCodec.encodeInAppNotifications(updated)
            }
        }
    }

    suspend fun markNotificationToastShown(id: String) {
        context.dataStore.edit { prefs ->
            val current = PreferenceJsonCodec.decodeInAppNotifications(prefs[KEY_NOTIFICATION_INBOX])
            var changed = false
            val updated = current.map { item ->
                if (item.id == id && !item.hasShownToast) {
                    changed = true
                    item.copy(hasShownToast = true)
                } else {
                    item
                }
            }
            if (changed) {
                prefs[KEY_NOTIFICATION_INBOX] = PreferenceJsonCodec.encodeInAppNotifications(updated)
            }
        }
    }

    suspend fun markAllNotificationsRead() {
        context.dataStore.edit { prefs ->
            val current = PreferenceJsonCodec.decodeInAppNotifications(prefs[KEY_NOTIFICATION_INBOX])
            if (current.any { !it.isRead || !it.hasShownToast }) {
                val updated = current.map { it.copy(isRead = true, hasShownToast = true) }
                prefs[KEY_NOTIFICATION_INBOX] = PreferenceJsonCodec.encodeInAppNotifications(updated)
            }
        }
    }

    suspend fun clearNotificationInbox() {
        context.dataStore.edit { prefs ->
            prefs[KEY_NOTIFICATION_INBOX] = "[]"
        }
    }

    suspend fun dismissNotification(id: String) {
        context.dataStore.edit { prefs ->
            val current = PreferenceJsonCodec.decodeInAppNotifications(prefs[KEY_NOTIFICATION_INBOX])
            val updated = current.filterNot { it.id == id }
            prefs[KEY_NOTIFICATION_INBOX] = PreferenceJsonCodec.encodeInAppNotifications(updated)
        }
    }

    suspend fun restoreNotification(item: InAppNotificationItem) {
        context.dataStore.edit { prefs ->
            val current = PreferenceJsonCodec.decodeInAppNotifications(prefs[KEY_NOTIFICATION_INBOX])
            if (current.none { it.id == item.id }) {
                val updated = (listOf(item) + current).sortedByDescending { it.timestampMillis }
                prefs[KEY_NOTIFICATION_INBOX] = PreferenceJsonCodec.encodeInAppNotifications(updated)
            }
        }
    }

    suspend fun getLastShiftNotifiedDay(): Long {
        val prefs = safeData.first()
        return prefs[KEY_LAST_SHIFT_NOTIFIED_DAY] ?: 0L
    }

    suspend fun markShiftNotified(epochDay: Long) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_SHIFT_NOTIFIED_DAY] = epochDay
        }
    }

    suspend fun getLastDueAlertDay(): Long {
        val prefs = safeData.first()
        return prefs[KEY_LAST_DUE_ALERT_DAY] ?: 0L
    }

    suspend fun markDueAlertNotified(epochDay: Long) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_DUE_ALERT_DAY] = epochDay
        }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        val clean = symbol.trim()
        if (clean.isEmpty()) return
        context.dataStore.edit { prefs ->
            prefs[KEY_CURRENCY_SYMBOL] = clean
        }
    }

    suspend fun setCutoffSchedule(schedule: CutoffSchedule) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CUTOFF_SCHEDULE] = schedule.key
        }
    }

    suspend fun setCustomCutoffDays(firstDay: Int, secondDay: Int) {
        val (safeFirst, safeSecond) = com.example.shiftly.utils.CutoffCalculator.normalizeCustomDays(firstDay, secondDay)
        context.dataStore.edit { prefs ->
            prefs[KEY_CUTOFF_SCHEDULE] = CutoffSchedule.CUSTOM.key
            prefs[KEY_CUSTOM_CUTOFF_FIRST_DAY] = safeFirst
            prefs[KEY_CUSTOM_CUTOFF_SECOND_DAY] = safeSecond
        }
    }

    suspend fun setDefaultBreakMinutes(minutes: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_BREAK_MINUTES] = minutes.coerceIn(0, 180)
        }
    }

    suspend fun setShiftReminderHour(hour24: Int) {
        setShiftReminderTime(hour24, 0)
    }

    suspend fun setShiftReminderTime(hour24: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SHIFT_REMINDER_HOUR] = hour24.coerceIn(0, 23)
            prefs[KEY_SHIFT_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setThirteenthMonthBasicPayOnly(basicOnly: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THIRTEENTH_BASIC_ONLY] = basicOnly
        }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_APP_LOCK_ENABLED] = enabled
        }
    }

    suspend fun setCustomExpenseCategories(categories: List<String>) {
        val sanitized = ExpenseCategoryCatalog.sanitizeCustomCategories(categories)
        context.dataStore.edit { prefs ->
            prefs[KEY_CUSTOM_EXPENSE_CATEGORIES] = PreferenceJsonCodec.encodeStringList(sanitized)
        }
    }

    suspend fun setHiddenDefaultExpenseCategories(categories: List<String>) {
        val sanitized = ExpenseCategoryCatalog.sanitizeHiddenDefaultCategories(categories)
        context.dataStore.edit { prefs ->
            prefs[KEY_HIDDEN_DEFAULT_EXPENSE_CATEGORIES] = PreferenceJsonCodec.encodeStringList(sanitized)
        }
    }

    suspend fun setDefaultHourlyRate(rate: Double) {
        if (!rate.isFinite()) return
        context.dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_HOURLY_RATE] = rate.coerceAtLeast(0.0)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    val balancesHidden: Flow<Boolean> = safeData.map { prefs ->
        prefs[KEY_BALANCES_HIDDEN] ?: false
    }.distinctUntilChanged()

    suspend fun setBalancesHidden(hidden: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_BALANCES_HIDDEN] = hidden
        }
    }

    val hasCardVaultPin: Flow<Boolean> = safeData.map { prefs ->
        !prefs[KEY_CARD_LOCK_PIN_HASH].isNullOrBlank() && !prefs[KEY_CARD_LOCK_PIN_SALT].isNullOrBlank()
    }.distinctUntilChanged()

    suspend fun saveCardVaultPin(pinHash: String, pinSalt: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CARD_LOCK_PIN_HASH] = pinHash
            prefs[KEY_CARD_LOCK_PIN_SALT] = pinSalt
        }
    }

    suspend fun getCardVaultPinCredentials(): Pair<String, String>? {
        val prefs = safeData.first()
        val hash = prefs[KEY_CARD_LOCK_PIN_HASH].orEmpty()
        val salt = prefs[KEY_CARD_LOCK_PIN_SALT].orEmpty()
        return if (hash.isNotBlank() && salt.isNotBlank()) hash to salt else null
    }

    suspend fun setShiftTimePresets(items: List<ShiftTimePreset>) {
        val serialized = PreferenceJsonCodec.encodeShiftTimePresets(items)
        context.dataStore.edit { prefs ->
            prefs[KEY_SHIFT_TIME_PRESETS] = serialized
        }
    }

    suspend fun setPaydayAutoSplitRule(rule: PaydayAutoSplitRule) {
        val serialized = PreferenceJsonCodec.encodePaydayAutoSplitRule(rule)
        context.dataStore.edit { prefs ->
            prefs[KEY_PAYDAY_AUTO_SPLIT_RULE] = serialized
        }
    }

    suspend fun setLastSavedShiftTime(
        startHour24: Int,
        startMinute: Int,
        endHour24: Int,
        endMinute: Int
    ) {
        recordLoggedShiftTime(startHour24, startMinute, endHour24, endMinute)
    }

    /**
     * Atomically remembers the logged shift time as the latest time AND appends it to
     * saved shift time choices if not already saved.
     */
    suspend fun recordLoggedShiftTime(
        startHour24: Int,
        startMinute: Int,
        endHour24: Int,
        endMinute: Int
    ) {
        val safeStartH = startHour24.coerceIn(0, 23)
        val safeStartM = startMinute.coerceIn(0, 59)
        val safeEndH = endHour24.coerceIn(0, 23)
        val safeEndM = endMinute.coerceIn(0, 59)
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_SHIFT_START_HOUR] = safeStartH
            prefs[KEY_LAST_SHIFT_START_MINUTE] = safeStartM
            prefs[KEY_LAST_SHIFT_END_HOUR] = safeEndH
            prefs[KEY_LAST_SHIFT_END_MINUTE] = safeEndM

            val existingPresets = PreferenceJsonCodec.decodeShiftTimePresets(prefs[KEY_SHIFT_TIME_PRESETS])
            val updatedPresets = ShiftTimePreset.addIfAbsent(
                presets = existingPresets,
                startHour24 = safeStartH,
                startMinute = safeStartM,
                endHour24 = safeEndH,
                endMinute = safeEndM
            )
            if (updatedPresets !== existingPresets) {
                prefs[KEY_SHIFT_TIME_PRESETS] = PreferenceJsonCodec.encodeShiftTimePresets(updatedPresets)
            }
        }
    }

    suspend fun setSplitBillDefaultParticipants(names: List<String>) {
        val sanitized = com.example.shiftly.utils.SplitBillMath.sanitizeDefaultParticipantNames(names)
        context.dataStore.edit { prefs ->
            prefs[KEY_SPLIT_BILL_DEFAULT_PARTICIPANTS] = PreferenceJsonCodec.encodeStringList(sanitized)
        }
    }

    suspend fun applyRestoredSettings(
        currencySymbol: String?,
        defaultHourlyRate: Double?,
        minimumWagePerDay: Double? = null,
        settings: ShiftlySettingsSnapshot?,
        iouEntries: List<IouEntrySetting>? = null,
        governmentDeductions: GovernmentDeductionsConfig? = null
    ) {
        context.dataStore.edit { prefs ->
            if (!currencySymbol.isNullOrBlank()) prefs[KEY_CURRENCY_SYMBOL] = currencySymbol.trim()
            if (defaultHourlyRate != null && defaultHourlyRate.isFinite() && defaultHourlyRate > 0.0) {
                prefs[KEY_DEFAULT_HOURLY_RATE] = defaultHourlyRate
            }
            if (minimumWagePerDay != null && minimumWagePerDay.isFinite() && minimumWagePerDay >= 0.0) {
                prefs[KEY_MINIMUM_WAGE_PER_DAY] = minimumWagePerDay
            }
            if (settings != null) {
                prefs[KEY_NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
                prefs[KEY_SHIFT_TIME_PRESETS] = PreferenceJsonCodec.encodeShiftTimePresets(settings.shiftTimePresets)
                prefs[KEY_THEME_MODE] = settings.themeMode.name
                prefs[KEY_CUTOFF_SCHEDULE] = settings.cutoffSchedule.key
                val (safeFirst, safeSecond) = com.example.shiftly.utils.CutoffCalculator.normalizeCustomDays(
                    settings.customCutoffFirstDay,
                    settings.customCutoffSecondDay
                )
                prefs[KEY_CUSTOM_CUTOFF_FIRST_DAY] = safeFirst
                prefs[KEY_CUSTOM_CUTOFF_SECOND_DAY] = safeSecond
                prefs[KEY_DEFAULT_BREAK_MINUTES] = settings.defaultBreakMinutes.coerceIn(0, 180)
                prefs[KEY_SHIFT_REMINDER_HOUR] = settings.shiftReminderHour.coerceIn(0, 23)
                prefs[KEY_SHIFT_REMINDER_MINUTE] = settings.shiftReminderMinute.coerceIn(0, 59)
                prefs[KEY_THIRTEENTH_BASIC_ONLY] = settings.thirteenthMonthBasicPayOnly
                val sanitizedCustom = ExpenseCategoryCatalog.sanitizeCustomCategories(settings.customExpenseCategories)
                if (sanitizedCustom.isNotEmpty()) {
                    val existing = PreferenceJsonCodec.decodeStringList(prefs[KEY_CUSTOM_EXPENSE_CATEGORIES])
                    val merged = ExpenseCategoryCatalog.sanitizeCustomCategories(existing + sanitizedCustom)
                    prefs[KEY_CUSTOM_EXPENSE_CATEGORIES] = PreferenceJsonCodec.encodeStringList(merged)
                }
                val sanitizedHidden = ExpenseCategoryCatalog.sanitizeHiddenDefaultCategories(settings.hiddenDefaultExpenseCategories)
                prefs[KEY_HIDDEN_DEFAULT_EXPENSE_CATEGORIES] = PreferenceJsonCodec.encodeStringList(sanitizedHidden)
                prefs[KEY_PAYDAY_AUTO_SPLIT_RULE] = PreferenceJsonCodec.encodePaydayAutoSplitRule(settings.paydayAutoSplitRule)
                settings.lastSavedShiftTime?.let { savedTime ->
                    prefs[KEY_LAST_SHIFT_START_HOUR] = savedTime.startHour24.coerceIn(0, 23)
                    prefs[KEY_LAST_SHIFT_START_MINUTE] = savedTime.startMinute.coerceIn(0, 59)
                    prefs[KEY_LAST_SHIFT_END_HOUR] = savedTime.endHour24.coerceIn(0, 23)
                    prefs[KEY_LAST_SHIFT_END_MINUTE] = savedTime.endMinute.coerceIn(0, 59)
                }
                val sanitizedSplitNames = com.example.shiftly.utils.SplitBillMath.sanitizeDefaultParticipantNames(
                    settings.splitBillDefaultParticipants
                )
                if (sanitizedSplitNames.isNotEmpty()) {
                    prefs[KEY_SPLIT_BILL_DEFAULT_PARTICIPANTS] = PreferenceJsonCodec.encodeStringList(sanitizedSplitNames)
                }
            }
            if (iouEntries != null) {
                prefs[KEY_IOU_ENTRIES] = PreferenceJsonCodec.encodeIouEntries(iouEntries)
            }
            if (governmentDeductions != null) {
                prefs[KEY_GOV_DEDUCTIONS] = JSONObject().apply {
                    put("sss", governmentDeductions.sss.coerceAtLeast(0.0))
                    put("philHealth", governmentDeductions.philHealth.coerceAtLeast(0.0))
                    put("pagIbig", governmentDeductions.pagIbig.coerceAtLeast(0.0))
                    put("withholdingTax", governmentDeductions.withholdingTax.coerceAtLeast(0.0))
                    put("customLabel", governmentDeductions.customLabel.trim().ifBlank { "Custom" })
                    put("customAmount", governmentDeductions.customAmount.coerceAtLeast(0.0))
                    put("mode", governmentDeductions.mode.name)
                    put("cutoffSplit", governmentDeductions.cutoffSplit.name)
                    put("isMinimumWageEarner", governmentDeductions.isMinimumWageEarner)
                    put("includeSss", governmentDeductions.includeSss)
                    put("includePhilHealth", governmentDeductions.includePhilHealth)
                    put("includePagIbig", governmentDeductions.includePagIbig)
                }.toString()
            }
        }
    }
}

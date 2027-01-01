package com.example.shiftly.data.backup

import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.local.DeductionCalculationMode
import com.example.shiftly.data.local.DeductionCutoffSplit
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.PreferenceJsonCodec
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.local.SavedShiftTime
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.data.local.WalletEntity
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.data.local.normalizedOrNull
import com.example.shiftly.data.local.toInstallmentLoanEntity
import com.example.shiftly.utils.CutoffSchedule
import com.example.shiftly.utils.ExpenseCategoryCatalog
import com.example.shiftly.utils.SplitBillMath
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.math.roundToLong
import org.json.JSONArray
import org.json.JSONObject

data class BackupSplitBill(
    val originalId: Long,
    val bill: SplitBillEntity,
    val participants: List<SplitParticipantEntity>
)

data class BackupInstallmentLoan(
    val originalId: Long,
    val loan: InstallmentLoanEntity,
    val payments: List<LoanPaymentEntity>
)

data class BackupExpenseRecord(
    val expense: ExpenseEntity,
    val receiptFileName: String? = null
)

data class BackupBankCardStyle(
    val bankName: String,
    val last4: String = "",
    val colorTheme: String = "NAVY",
    val styleMode: String = "GRADIENT",
    val primaryColorHex: String = "",
    val secondaryColorHex: String = "",
    val gradientDirection: String = "DIAGONAL",
    val cardFinish: String = "MATTE",
    val textColorMode: String = "AUTO"
)

data class BackupBankCardRecord(
    val bankName: String,
    val balance: Double = 0.0,
    val cardholderName: String = "",
    val last4: String = "",
    val colorTheme: String = "NAVY",
    val styleMode: String = "GRADIENT",
    val primaryColorHex: String = "",
    val secondaryColorHex: String = "",
    val gradientDirection: String = "DIAGONAL",
    val cardFinish: String = "MATTE",
    val textColorMode: String = "AUTO",
    val createdAtMillis: Long = 0L
)

data class BackupPayload(
    val version: Int = CURRENT_VERSION,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val currencySymbol: String? = null,
    val defaultHourlyRate: Double? = null,
    val minimumWagePerDay: Double? = null,
    val settings: ShiftlySettingsSnapshot? = null,
    val governmentDeductions: GovernmentDeductionsConfig? = null,
    val iouEntries: List<IouEntrySetting> = emptyList(),
    val installmentLoans: List<BackupInstallmentLoan> = emptyList(),
    val shifts: List<ShiftEntity> = emptyList(),
    val expenses: List<BackupExpenseRecord> = emptyList(),
    val splitBills: List<BackupSplitBill> = emptyList(),
    val recurringBills: List<RecurringBillEntity> = emptyList(),
    val wallets: List<WalletEntity> = emptyList(),
    val walletTransfers: List<WalletTransferEntity> = emptyList(),
    val bankCards: List<BackupBankCardRecord> = emptyList(),
    val cardStyles: List<BackupBankCardStyle> = emptyList(),
    val receiptFiles: Map<String, ByteArray> = emptyMap()
) {
    companion object {
        const val CURRENT_VERSION = 11
    }
}

/**
 * Pure Kotlin/JVM codec for ShiftPay JSON backups, legacy ZIP restore, and CSV exports.
 * Exports active v8 data only while remaining tolerant when restoring older v1–v7 JSON/ZIP backups.
 */
enum class CsvExportKind {
    SHIFTS,
    EXPENSES
}

data class CsvExportPreview(
    val kind: CsvExportKind,
    val title: String,
    val fileName: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val rawCsv: String,
    val sizeBytes: Long
)

object BackupCodec {
    private const val BACKUP_JSON_ENTRY = "shiftpay_backup.json"
    private const val LEGACY_BACKUP_JSON_ENTRY = "shiftly_backup.json"
    private const val RECEIPTS_DIR_PREFIX = "receipts/"
    private const val MAX_ZIP_ENTRY_BYTES = 15 * 1024 * 1024 // 15 MB per entry safety cap

    /** JSON key for Room-based installment loans (v7+). The legacy `installmentLoans` key is read-only. */
    private const val LOAN_CONTRACTS_KEY = "loanContracts"
    private const val LEGACY_LOANS_KEY = "installmentLoans"

    fun encodeJson(payload: BackupPayload): String {
        val root = JSONObject().apply {
            put("app", "ShiftPay")
            put("version", BackupPayload.CURRENT_VERSION)
            put("exportedAtMillis", payload.exportedAtMillis)
            if (!payload.currencySymbol.isNullOrBlank()) put("currencySymbol", payload.currencySymbol)
            payload.defaultHourlyRate?.takeIf { it.isFinite() && it > 0.0 }?.let {
                put("defaultHourlyRate", it)
            }
            payload.minimumWagePerDay?.takeIf { it.isFinite() && it >= 0.0 }?.let {
                put("minimumWagePerDay", it)
            }

            payload.settings?.let { s ->
                put(
                    "settings",
                    JSONObject().apply {
                        put("notificationsEnabled", s.notificationsEnabled)
                        put("shiftTimePresets", JSONArray(PreferenceJsonCodec.encodeShiftTimePresets(s.shiftTimePresets)))
                        put("themeMode", s.themeMode.name)
                        put("cutoffSchedule", s.cutoffSchedule.key)
                        val (safeFirst, safeSecond) = com.example.shiftly.utils.CutoffCalculator.normalizeCustomDays(
                            s.customCutoffFirstDay,
                            s.customCutoffSecondDay
                        )
                        put("customCutoffFirstDay", safeFirst)
                        put("customCutoffSecondDay", safeSecond)
                        put("defaultBreakMinutes", s.defaultBreakMinutes.coerceIn(0, 180))
                        put("shiftReminderHour", s.shiftReminderHour.coerceIn(0, 23))
                        put("shiftReminderMinute", s.shiftReminderMinute.coerceIn(0, 59))
                        put("thirteenthMonthBasicPayOnly", s.thirteenthMonthBasicPayOnly)
                        val customCats = ExpenseCategoryCatalog.sanitizeCustomCategories(s.customExpenseCategories)
                        if (customCats.isNotEmpty()) {
                            put("customExpenseCategories", JSONArray(PreferenceJsonCodec.encodeStringList(customCats)))
                        }
                        val hiddenCats = ExpenseCategoryCatalog.sanitizeHiddenDefaultCategories(s.hiddenDefaultExpenseCategories)
                        if (hiddenCats.isNotEmpty()) {
                            put("hiddenDefaultExpenseCategories", JSONArray(PreferenceJsonCodec.encodeStringList(hiddenCats)))
                        }
                        if (s.paydayAutoSplitRule.enabled || s.paydayAutoSplitRule.allocations.isNotEmpty()) {
                            put(
                                "paydayAutoSplitRule",
                                JSONObject(PreferenceJsonCodec.encodePaydayAutoSplitRule(s.paydayAutoSplitRule))
                            )
                        }
                        s.lastSavedShiftTime?.let { savedTime ->
                            put(
                                "lastSavedShiftTime",
                                JSONObject().apply {
                                    put("startHour24", savedTime.startHour24.coerceIn(0, 23))
                                    put("startMinute", savedTime.startMinute.coerceIn(0, 59))
                                    put("endHour24", savedTime.endHour24.coerceIn(0, 23))
                                    put("endMinute", savedTime.endMinute.coerceIn(0, 59))
                                }
                            )
                        }
                        val splitDefaults = SplitBillMath.sanitizeDefaultParticipantNames(s.splitBillDefaultParticipants)
                        if (splitDefaults.isNotEmpty()) {
                            put("splitBillDefaultParticipants", JSONArray(PreferenceJsonCodec.encodeStringList(splitDefaults)))
                        }
                    }
                )
            }

            payload.governmentDeductions?.let { g ->
                put(
                    "governmentDeductions",
                    JSONObject().apply {
                        put("sss", g.sss.coerceAtLeast(0.0))
                        put("philHealth", g.philHealth.coerceAtLeast(0.0))
                        put("pagIbig", g.pagIbig.coerceAtLeast(0.0))
                        put("withholdingTax", g.withholdingTax.coerceAtLeast(0.0))
                        put("customLabel", g.customLabel.trim().ifBlank { "Custom" })
                        put("customAmount", g.customAmount.coerceAtLeast(0.0))
                        put("mode", g.mode.name)
                        put("cutoffSplit", g.cutoffSplit.name)
                        put("isMinimumWageEarner", g.isMinimumWageEarner)
                        put("includeSss", g.includeSss)
                        put("includePhilHealth", g.includePhilHealth)
                        put("includePagIbig", g.includePagIbig)
                    }
                )
            }

            if (payload.iouEntries.isNotEmpty()) {
                put("iouEntries", JSONArray(PreferenceJsonCodec.encodeIouEntries(payload.iouEntries)))
            }

            if (payload.installmentLoans.isNotEmpty()) {
                put(
                    LOAN_CONTRACTS_KEY,
                    JSONArray().apply {
                        payload.installmentLoans.forEach { entry ->
                            val l = entry.loan
                            put(
                                JSONObject().apply {
                                    put("id", entry.originalId)
                                    put("gadgetName", l.gadgetName)
                                    put("cashPrice", l.cashPrice)
                                    put("downpayment", l.downpayment)
                                    put("installmentPerMonth", l.installmentPerMonth)
                                    put("termsInMonths", l.termsInMonths)
                                    put("paidMonths", l.paidMonths)
                                    put("startDateMillis", l.startDateMillis)
                                    put("monthlyDueDay", l.monthlyDueDay)
                                    put("firstDueDateMillis", l.firstDueDateMillis)
                                    put("interestRatePercent", l.interestRatePercent)
                                    put("isMonthlyInterestRate", l.isMonthlyInterestRate)
                                    put("note", l.note)
                                    put(
                                        "payments",
                                        JSONArray().apply {
                                            entry.payments.forEach { p ->
                                                put(
                                                    JSONObject().apply {
                                                        put("monthNumber", p.monthNumber)
                                                        put("amountPaid", p.amountPaid)
                                                        put("datePaidMillis", p.datePaidMillis)
                                                        put("walletName", p.walletName)
                                                    }
                                                )
                                            }
                                        }
                                    )
                                }
                            )
                        }
                    }
                )
            }

            put(
                "shifts",
                JSONArray().apply {
                    payload.shifts.forEach { s ->
                        put(
                            JSONObject().apply {
                                put("dateEpochDay", s.dateEpochDay)
                                put("timeInMillis", s.timeInMillis)
                                put("timeOutMillis", s.timeOutMillis)
                                put("durationMinutes", s.durationMinutes)
                                put("lockedHourlyRate", s.lockedHourlyRate)
                                put("totalEarned", s.totalEarned)
                                put("overtimeNote", s.overtimeNote)
                                put("dayType", s.dayType)
                                put("workdayCost", s.workdayCost)
                                put("breakMinutes", s.breakMinutes.coerceIn(0, 360))
                            }
                        )
                    }
                }
            )

            put(
                "expenses",
                JSONArray().apply {
                    payload.expenses.forEach { record ->
                        val e = record.expense
                        put(
                            JSONObject().apply {
                                put("title", e.title)
                                put("amount", e.amount)
                                put("category", e.category)
                                put("dateEpochDay", e.dateEpochDay)
                                put("createdAtMillis", e.createdAtMillis)
                                put("walletName", e.walletName)
                                if (e.linkedSplitBillId != null) {
                                    put("linkedSplitBillId", e.linkedSplitBillId)
                                }
                                val receiptName = sanitizeReceiptFileName(
                                    record.receiptFileName ?: e.receiptImagePath
                                )
                                if (!receiptName.isNullOrBlank()) {
                                    put("receiptFileName", receiptName)
                                }
                            }
                        )
                    }
                }
            )

            put(
                "splitBills",
                JSONArray().apply {
                    payload.splitBills.forEach { entry ->
                        val b = entry.bill
                        put(
                            JSONObject().apply {
                                put("id", entry.originalId)
                                put("title", b.title)
                                put("totalAmount", b.totalAmount)
                                put("personCount", b.personCount)
                                put("perPersonAmount", b.perPersonAmount)
                                put("dateEpochDay", b.dateEpochDay)
                                put("isLoggedToExpense", b.isLoggedToExpense)
                                put(
                                    "participants",
                                    JSONArray().apply {
                                        entry.participants.forEach { p ->
                                            put(
                                                JSONObject().apply {
                                                    put("personLabel", p.personLabel)
                                                    put("amountOwed", p.amountOwed)
                                                    put("hasPaid", p.hasPaid)
                                                    put("isCurrentUser", p.isCurrentUser)
                                                }
                                            )
                                        }
                                    }
                                )
                            }
                        )
                    }
                }
            )

            put(
                "recurringBills",
                JSONArray().apply {
                    payload.recurringBills.forEach { rb ->
                        put(
                            JSONObject().apply {
                                put("title", rb.title)
                                put("amount", rb.amount)
                                put("category", rb.category)
                                put("dueDayOfMonth", rb.dueDayOfMonth)
                                put("note", rb.note)
                                put("lastPaidMonthKey", rb.lastPaidMonthKey)
                                put("createdAtMillis", rb.createdAtMillis)
                            }
                        )
                    }
                }
            )

            put(
                "wallets",
                JSONArray().apply {
                    payload.wallets.forEach { w ->
                        put(
                            JSONObject().apply {
                                put("name", w.name)
                                put("initialBalance", w.initialBalance)
                                put("isDefault", w.isDefault)
                            }
                        )
                    }
                }
            )

            put(
                "walletTransfers",
                JSONArray().apply {
                    payload.walletTransfers.forEach { t ->
                        put(
                            JSONObject().apply {
                                put("fromWallet", t.fromWallet)
                                put("toWallet", t.toWallet)
                                put("amount", t.amount)
                                put("dateEpochDay", t.dateEpochDay)
                                put("note", t.note)
                            }
                        )
                    }
                }
            )

            if (payload.bankCards.isNotEmpty()) {
                put(
                    "bankCards",
                    JSONArray().apply {
                        payload.bankCards.forEach { card ->
                            put(
                                JSONObject().apply {
                                    put("bankName", card.bankName)
                                    put("balance", if (card.balance.isFinite()) card.balance else 0.0)
                                    put("cardholderName", card.cardholderName)
                                    put("last4", card.last4.takeLast(4))
                                    put("colorTheme", card.colorTheme)
                                    put("styleMode", card.styleMode)
                                    put("primaryColorHex", card.primaryColorHex)
                                    put("secondaryColorHex", card.secondaryColorHex)
                                    put("gradientDirection", card.gradientDirection)
                                    put("cardFinish", card.cardFinish)
                                    put("textColorMode", card.textColorMode)
                                    put("createdAtMillis", card.createdAtMillis)
                                }
                            )
                        }
                    }
                )
            }

            if (payload.cardStyles.isNotEmpty()) {
                put(
                    "bankCardStyles",
                    JSONArray().apply {
                        payload.cardStyles.forEach { cs ->
                            put(
                                JSONObject().apply {
                                    put("bankName", cs.bankName)
                                    put("last4", cs.last4.takeLast(4))
                                    put("colorTheme", cs.colorTheme)
                                    put("styleMode", cs.styleMode)
                                    put("primaryColorHex", cs.primaryColorHex)
                                    put("secondaryColorHex", cs.secondaryColorHex)
                                    put("gradientDirection", cs.gradientDirection)
                                    put("cardFinish", cs.cardFinish)
                                    put("textColorMode", cs.textColorMode)
                                }
                            )
                        }
                    }
                )
            }
        }
        return root.toString(2)
    }

    fun decodeJson(rawJson: String): BackupPayload {
        val root = JSONObject(rawJson.trim())
        val appMarker = root.optString("app", "")
        if (appMarker.isNotBlank() &&
            !appMarker.equals("Shifty", ignoreCase = true) &&
            !appMarker.equals("ShiftPay", ignoreCase = true) &&
            !appMarker.equals("Shiftly", ignoreCase = true)
        ) {
            throw IllegalArgumentException("File is not a Shifty backup.")
        }

        val version = root.optInt("version", 2)
        val exportedAt = root.optLong("exportedAtMillis", System.currentTimeMillis())
        val currency = root.optString("currencySymbol", "").trim().takeIf { it.isNotEmpty() }
        val rate = root.optDouble("defaultHourlyRate", Double.NaN)
            .takeIf { it.isFinite() && it > 0.0 }
        val minWage = root.optDouble("minimumWagePerDay", Double.NaN)
            .takeIf { it.isFinite() && it >= 0.0 }

        val settingsObj = root.optJSONObject("settings")
        val settings = settingsObj?.let { s ->
            ShiftlySettingsSnapshot(
                notificationsEnabled = s.optBoolean("notificationsEnabled", true),
                shiftTimePresets = PreferenceJsonCodec.decodeShiftTimePresets(
                    s.optJSONArray("shiftTimePresets")?.toString()
                ),
                themeMode = AppThemeMode.fromStored(s.optString("themeMode", AppThemeMode.DARK.name)),
                cutoffSchedule = CutoffSchedule.fromStored(s.optString("cutoffSchedule", CutoffSchedule.SEMI_MONTHLY_1_15.key)),
                customCutoffFirstDay = com.example.shiftly.utils.CutoffCalculator.normalizeCustomDays(
                    s.optInt("customCutoffFirstDay", 15),
                    s.optInt("customCutoffSecondDay", 31)
                ).first,
                customCutoffSecondDay = com.example.shiftly.utils.CutoffCalculator.normalizeCustomDays(
                    s.optInt("customCutoffFirstDay", 15),
                    s.optInt("customCutoffSecondDay", 31)
                ).second,
                defaultBreakMinutes = s.optInt("defaultBreakMinutes", 0).coerceIn(0, 180),
                shiftReminderHour = s.optInt("shiftReminderHour", 12).coerceIn(0, 23),
                shiftReminderMinute = s.optInt("shiftReminderMinute", 0).coerceIn(0, 59),
                thirteenthMonthBasicPayOnly = s.optBoolean("thirteenthMonthBasicPayOnly", true),
                customExpenseCategories = ExpenseCategoryCatalog.sanitizeCustomCategories(
                    PreferenceJsonCodec.decodeStringList(s.optJSONArray("customExpenseCategories")?.toString())
                ),
                hiddenDefaultExpenseCategories = ExpenseCategoryCatalog.sanitizeHiddenDefaultCategories(
                    PreferenceJsonCodec.decodeStringList(s.optJSONArray("hiddenDefaultExpenseCategories")?.toString())
                ),
                paydayAutoSplitRule = PreferenceJsonCodec.decodePaydayAutoSplitRule(
                    s.optJSONObject("paydayAutoSplitRule")?.toString()
                ),
                lastSavedShiftTime = s.optJSONObject("lastSavedShiftTime")?.let { t ->
                    val sH = t.optInt("startHour24", -1)
                    val eH = t.optInt("endHour24", -1)
                    if (sH in 0..23 && eH in 0..23) {
                        SavedShiftTime(
                            startHour24 = sH,
                            startMinute = t.optInt("startMinute", 0).coerceIn(0, 59),
                            endHour24 = eH,
                            endMinute = t.optInt("endMinute", 0).coerceIn(0, 59)
                        )
                    } else {
                        null
                    }
                },
                splitBillDefaultParticipants = SplitBillMath.sanitizeDefaultParticipantNames(
                    PreferenceJsonCodec.decodeStringList(s.optJSONArray("splitBillDefaultParticipants")?.toString())
                )
            )
        }

        val govObj = root.optJSONObject("governmentDeductions")
        val governmentDeductions = govObj?.let { g ->
            GovernmentDeductionsConfig(
                sss = g.optDouble("sss", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                philHealth = g.optDouble("philHealth", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                pagIbig = g.optDouble("pagIbig", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                withholdingTax = g.optDouble("withholdingTax", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                customLabel = g.optString("customLabel", "Custom").trim().ifBlank { "Custom" },
                customAmount = g.optDouble("customAmount", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                mode = DeductionCalculationMode.fromStored(g.optString("mode", "")),
                cutoffSplit = DeductionCutoffSplit.fromStored(g.optString("cutoffSplit", "")),
                isMinimumWageEarner = g.optBoolean("isMinimumWageEarner", true),
                includeSss = g.optBoolean("includeSss", true),
                includePhilHealth = g.optBoolean("includePhilHealth", true),
                includePagIbig = g.optBoolean("includePagIbig", true)
            )
        }

        val iouEntries = PreferenceJsonCodec.decodeIouEntries(root.optJSONArray("iouEntries")?.toString())

        val loanContractsArray = root.optJSONArray(LOAN_CONTRACTS_KEY) ?: JSONArray()
        val loanContracts = buildList {
            for (i in 0 until loanContractsArray.length()) {
                val obj = loanContractsArray.optJSONObject(i) ?: continue
                val rawLoan = InstallmentLoanEntity(
                    id = 0L,
                    gadgetName = obj.optString("gadgetName", ""),
                    cashPrice = obj.optDouble("cashPrice", 0.0),
                    downpayment = obj.optDouble("downpayment", 0.0),
                    installmentPerMonth = obj.optDouble("installmentPerMonth", Double.NaN),
                    termsInMonths = obj.optInt("termsInMonths", 0),
                    paidMonths = obj.optInt("paidMonths", 0),
                    startDateMillis = obj.optLong("startDateMillis", 0L),
                    monthlyDueDay = obj.optInt("monthlyDueDay", 1),
                    firstDueDateMillis = obj.optLong("firstDueDateMillis", 0L),
                    interestRatePercent = obj.optDouble("interestRatePercent", 0.0)
                        .takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    isMonthlyInterestRate = obj.optBoolean("isMonthlyInterestRate", true),
                    note = obj.optString("note", "")
                )
                val loan = rawLoan.normalizedOrNull() ?: continue
                val paymentsArray = obj.optJSONArray("payments") ?: JSONArray()
                val payments = buildList {
                    for (j in 0 until paymentsArray.length()) {
                        val pObj = paymentsArray.optJSONObject(j) ?: continue
                        val amount = pObj.optDouble("amountPaid", Double.NaN)
                        val month = pObj.optInt("monthNumber", 0)
                        if (!amount.isFinite() || amount < 0.0 || month <= 0) continue
                        add(
                            LoanPaymentEntity(
                                id = 0L,
                                loanId = 0L,
                                monthNumber = month,
                                amountPaid = amount,
                                datePaidMillis = pObj.optLong("datePaidMillis", 0L),
                                walletName = pObj.optString("walletName", "Cash").ifBlank { "Cash" }
                            )
                        )
                    }
                }
                add(
                    BackupInstallmentLoan(
                        originalId = obj.optLong("id", (i + 1).toLong()),
                        loan = loan,
                        payments = payments
                    )
                )
            }
        }

        // Backups made before the Room-based tracker stored loans in the older DataStore shape.
        val legacyLoans = PreferenceJsonCodec
            .decodeInstallmentLoans(root.optJSONArray(LEGACY_LOANS_KEY)?.toString())
            .mapIndexedNotNull { index, legacy ->
                legacy.toInstallmentLoanEntity().normalizedOrNull()?.let { loan ->
                    BackupInstallmentLoan(
                        originalId = -(index + 1).toLong(),
                        loan = loan,
                        payments = emptyList()
                    )
                }
            }
        val installmentLoans = loanContracts + legacyLoans

        val shiftsArray = root.optJSONArray("shifts") ?: JSONArray()
        val shifts = buildList {
            for (i in 0 until shiftsArray.length()) {
                val obj = shiftsArray.optJSONObject(i) ?: continue
                val durationMinutes = obj.getInt("durationMinutes")
                val lockedRate = obj.getDouble("lockedHourlyRate")
                val totalEarned = obj.getDouble("totalEarned")
                if (durationMinutes < 0 ||
                    !lockedRate.isFinite() || lockedRate < 0.0 ||
                    !totalEarned.isFinite() || totalEarned < 0.0
                ) {
                    continue
                }
                add(
                    ShiftEntity(
                        dateEpochDay = obj.getLong("dateEpochDay"),
                        timeInMillis = obj.getLong("timeInMillis"),
                        timeOutMillis = obj.getLong("timeOutMillis"),
                        durationMinutes = durationMinutes,
                        lockedHourlyRate = lockedRate,
                        totalEarned = totalEarned,
                        overtimeNote = obj.optString("overtimeNote", ""),
                        dayType = obj.optString("dayType", "ORDINARY"),
                        workdayCost = obj.optDouble("workdayCost", 0.0)
                            .takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                        breakMinutes = obj.optInt("breakMinutes", 0).coerceIn(0, 360)
                    )
                )
            }
        }

        val expensesArray = root.optJSONArray("expenses") ?: JSONArray()
        val expenses = buildList {
            for (i in 0 until expensesArray.length()) {
                val obj = expensesArray.optJSONObject(i) ?: continue
                val title = obj.getString("title").trim()
                val amount = obj.getDouble("amount")
                if (title.isEmpty() || !amount.isFinite() || amount <= 0.0) continue
                val linkedId = if (obj.has("linkedSplitBillId") && !obj.isNull("linkedSplitBillId")) {
                    obj.getLong("linkedSplitBillId")
                } else {
                    null
                }
                val receiptFileName = sanitizeReceiptFileName(obj.optString("receiptFileName", ""))
                add(
                    BackupExpenseRecord(
                        expense = ExpenseEntity(
                            title = title,
                            amount = amount,
                            category = obj.optString("category", "Other").ifBlank { "Other" },
                            dateEpochDay = obj.getLong("dateEpochDay"),
                            linkedSplitBillId = linkedId,
                            createdAtMillis = obj.optLong("createdAtMillis", 0L),
                            walletName = obj.optString("walletName", "Cash").ifBlank { "Cash" }
                        ),
                        receiptFileName = receiptFileName
                    )
                )
            }
        }

        val billsArray = root.optJSONArray("splitBills") ?: JSONArray()
        val splitBills = buildList {
            for (i in 0 until billsArray.length()) {
                val obj = billsArray.optJSONObject(i) ?: continue
                val totalAmount = obj.getDouble("totalAmount")
                val personCount = obj.getInt("personCount")
                val perPersonAmount = obj.getDouble("perPersonAmount")
                if (!totalAmount.isFinite() || totalAmount <= 0.0 ||
                    personCount < 2 ||
                    !perPersonAmount.isFinite() || perPersonAmount < 0.0
                ) {
                    continue
                }
                val origId = obj.optLong("id", (i + 1).toLong())
                val bill = SplitBillEntity(
                    title = obj.getString("title").trim().ifEmpty { "Split Bill" },
                    totalAmount = totalAmount,
                    personCount = personCount,
                    perPersonAmount = perPersonAmount,
                    dateEpochDay = obj.getLong("dateEpochDay"),
                    isLoggedToExpense = obj.optBoolean("isLoggedToExpense", false)
                )
                val pArray = obj.optJSONArray("participants") ?: JSONArray()
                val participants = buildList {
                    for (j in 0 until pArray.length()) {
                        val pObj = pArray.optJSONObject(j) ?: continue
                        val label = pObj.getString("personLabel").trim()
                        val amountOwed = pObj.getDouble("amountOwed")
                        if (label.isEmpty() || !amountOwed.isFinite() || amountOwed < 0.0) continue
                        val isSelf = if (pObj.has("isCurrentUser")) {
                            pObj.optBoolean("isCurrentUser", false)
                        } else {
                            label.equals("You", ignoreCase = true)
                        }
                        add(
                            SplitParticipantEntity(
                                billId = 0L,
                                personLabel = label,
                                amountOwed = amountOwed,
                                hasPaid = pObj.optBoolean("hasPaid", false),
                                isCurrentUser = isSelf
                            )
                        )
                    }
                }
                add(BackupSplitBill(originalId = origId, bill = bill, participants = participants))
            }
        }

        val recurringBillsArray = root.optJSONArray("recurringBills") ?: JSONArray()
        val recurringBills = buildList {
            for (i in 0 until recurringBillsArray.length()) {
                val obj = recurringBillsArray.optJSONObject(i) ?: continue
                val title = obj.optString("title", "").trim()
                val amount = obj.optDouble("amount", Double.NaN)
                if (title.isEmpty() || !amount.isFinite() || amount <= 0.0) continue
                add(
                    RecurringBillEntity(
                        id = 0L,
                        title = title,
                        amount = amount,
                        category = obj.optString("category", "Bills").ifBlank { "Bills" },
                        dueDayOfMonth = obj.optInt("dueDayOfMonth", 1).coerceIn(1, 31),
                        note = obj.optString("note", ""),
                        lastPaidMonthKey = obj.optString("lastPaidMonthKey", ""),
                        createdAtMillis = obj.optLong("createdAtMillis", 0L)
                    )
                )
            }
        }

        val walletsArray = root.optJSONArray("wallets") ?: JSONArray()
        val wallets = buildList {
            for (i in 0 until walletsArray.length()) {
                val obj = walletsArray.optJSONObject(i) ?: continue
                val name = obj.optString("name", "").trim()
                if (name.isEmpty()) continue
                add(
                    WalletEntity(
                        id = 0L,
                        name = name,
                        initialBalance = obj.optDouble("initialBalance", 0.0)
                            .takeIf { it.isFinite() } ?: 0.0,
                        isDefault = obj.optBoolean("isDefault", name.equals("Cash", ignoreCase = true))
                    )
                )
            }
        }

        val transfersArray = root.optJSONArray("walletTransfers") ?: JSONArray()
        val walletTransfers = buildList {
            for (i in 0 until transfersArray.length()) {
                val obj = transfersArray.optJSONObject(i) ?: continue
                val from = obj.optString("fromWallet", "").trim()
                val to = obj.optString("toWallet", "").trim()
                val amount = obj.optDouble("amount", Double.NaN)
                if (from.isEmpty() || to.isEmpty() || from == to || !amount.isFinite() || amount <= 0.0) continue
                add(
                    WalletTransferEntity(
                        id = 0L,
                        fromWallet = from,
                        toWallet = to,
                        amount = amount,
                        dateEpochDay = obj.optLong("dateEpochDay", 0L),
                        note = obj.optString("note", "")
                    )
                )
            }
        }

        val cardStylesArray = root.optJSONArray("bankCardStyles") ?: JSONArray()
        val cardStyles = buildList {
            for (i in 0 until cardStylesArray.length()) {
                val obj = cardStylesArray.optJSONObject(i) ?: continue
                val bankName = obj.optString("bankName", "").trim()
                if (bankName.isEmpty()) continue
                add(
                    BackupBankCardStyle(
                        bankName = bankName,
                        last4 = obj.optString("last4", "").filter { it.isDigit() }.takeLast(4),
                        colorTheme = obj.optString("colorTheme", "NAVY").trim().ifBlank { "NAVY" },
                        styleMode = obj.optString("styleMode", "GRADIENT").trim().uppercase(Locale.US)
                            .takeIf { it == "SOLID" || it == "GRADIENT" } ?: "GRADIENT",
                        primaryColorHex = sanitizeHexColor(obj.optString("primaryColorHex", "")),
                        secondaryColorHex = sanitizeHexColor(obj.optString("secondaryColorHex", "")),
                        gradientDirection = obj.optString("gradientDirection", "DIAGONAL").trim().uppercase(Locale.US)
                            .takeIf { it == "DIAGONAL" || it == "HORIZONTAL" || it == "VERTICAL" } ?: "DIAGONAL",
                        cardFinish = obj.optString("cardFinish", "MATTE").trim().uppercase(Locale.US)
                            .takeIf { it == "MATTE" || it == "GLASS" || it == "MINIMAL" } ?: "MATTE",
                        textColorMode = obj.optString("textColorMode", "AUTO").trim().uppercase(Locale.US)
                            .takeIf { it == "AUTO" || it == "LIGHT" || it == "DARK" } ?: "AUTO"
                    )
                )
            }
        }

        val bankCardsArray = root.optJSONArray("bankCards") ?: JSONArray()
        val bankCards = buildList {
            for (i in 0 until bankCardsArray.length()) {
                val obj = bankCardsArray.optJSONObject(i) ?: continue
                val bankName = obj.optString("bankName", "").trim()
                if (bankName.isEmpty()) continue
                val balance = obj.optDouble("balance", 0.0).takeIf { it.isFinite() } ?: 0.0
                add(
                    BackupBankCardRecord(
                        bankName = bankName,
                        balance = balance,
                        cardholderName = obj.optString("cardholderName", "").trim(),
                        last4 = obj.optString("last4", "").filter { it.isDigit() }.takeLast(4),
                        colorTheme = obj.optString("colorTheme", "NAVY").trim().ifBlank { "NAVY" },
                        styleMode = obj.optString("styleMode", "GRADIENT").trim().uppercase(Locale.US)
                            .takeIf { it == "SOLID" || it == "GRADIENT" } ?: "GRADIENT",
                        primaryColorHex = sanitizeHexColor(obj.optString("primaryColorHex", "")),
                        secondaryColorHex = sanitizeHexColor(obj.optString("secondaryColorHex", "")),
                        gradientDirection = obj.optString("gradientDirection", "DIAGONAL").trim().uppercase(Locale.US)
                            .takeIf { it == "DIAGONAL" || it == "HORIZONTAL" || it == "VERTICAL" } ?: "DIAGONAL",
                        cardFinish = obj.optString("cardFinish", "MATTE").trim().uppercase(Locale.US)
                            .takeIf { it == "MATTE" || it == "GLASS" || it == "MINIMAL" } ?: "MATTE",
                        textColorMode = obj.optString("textColorMode", "AUTO").trim().uppercase(Locale.US)
                            .takeIf { it == "AUTO" || it == "LIGHT" || it == "DARK" } ?: "AUTO",
                        createdAtMillis = obj.optLong("createdAtMillis", 0L).coerceAtLeast(0L)
                    )
                )
            }
        }

        return BackupPayload(
            version = version,
            exportedAtMillis = exportedAt,
            currencySymbol = currency,
            defaultHourlyRate = rate,
            minimumWagePerDay = minWage,
            settings = settings,
            governmentDeductions = governmentDeductions,
            iouEntries = iouEntries,
            installmentLoans = installmentLoans,
            shifts = shifts,
            expenses = expenses,
            splitBills = splitBills,
            recurringBills = recurringBills,
            wallets = wallets,
            walletTransfers = walletTransfers,
            bankCards = bankCards,
            cardStyles = cardStyles
        )
    }

    fun encodeZipBytes(payload: BackupPayload): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            val jsonBytes = encodeJson(payload).toByteArray(Charsets.UTF_8)
            zos.putNextEntry(ZipEntry(BACKUP_JSON_ENTRY))
            zos.write(jsonBytes)
            zos.closeEntry()

            val writtenNames = mutableSetOf<String>()
            payload.receiptFiles.forEach { (rawName, bytes) ->
                val safeName = sanitizeReceiptFileName(rawName)
                if (safeName != null &&
                    bytes.isNotEmpty() &&
                    bytes.size <= MAX_ZIP_ENTRY_BYTES &&
                    writtenNames.add(safeName)
                ) {
                    zos.putNextEntry(ZipEntry("$RECEIPTS_DIR_PREFIX$safeName"))
                    zos.write(bytes)
                    zos.closeEntry()
                }
            }
        }
        return out.toByteArray()
    }

    fun decodeZipOrJsonBytes(rawBytes: ByteArray): BackupPayload {
        if (rawBytes.size >= 2 && rawBytes[0] == 0x50.toByte() && rawBytes[1] == 0x4B.toByte()) {
            var jsonContent: String? = null
            val receipts = mutableMapOf<String, ByteArray>()
            ZipInputStream(ByteArrayInputStream(rawBytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val name = entry.name
                        if (name == BACKUP_JSON_ENTRY || name == LEGACY_BACKUP_JSON_ENTRY) {
                            jsonContent = readBoundedEntryBytes(zis).toString(Charsets.UTF_8)
                        } else if (name.startsWith(RECEIPTS_DIR_PREFIX)) {
                            val relative = name.removePrefix(RECEIPTS_DIR_PREFIX)
                            val safeName = sanitizeReceiptFileName(relative)
                            if (safeName != null) {
                                val bytes = readBoundedEntryBytes(zis)
                                if (bytes.isNotEmpty()) {
                                    receipts[safeName] = bytes
                                }
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            val parsedJson = jsonContent
                ?: throw IllegalArgumentException("Backup ZIP is missing $BACKUP_JSON_ENTRY.")
            return decodeJson(parsedJson).copy(receiptFiles = receipts)
        }
        val text = rawBytes.toString(Charsets.UTF_8)
        return decodeJson(text)
    }

    fun sanitizeHexColor(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val hex = raw.trim().removePrefix("#").uppercase(Locale.US)
        if (hex.length != 6 || !hex.all { it in '0'..'9' || it in 'A'..'F' }) return ""
        return "#$hex"
    }

    fun sanitizeReceiptFileName(rawName: String?): String? {
        if (rawName.isNullOrBlank()) return null
        val fileName = rawName.trim().replace('\\', '/').substringAfterLast('/').trim()
        if (fileName.isEmpty() || fileName == "." || fileName == "..") return null
        if (fileName.contains('\u0000')) return null
        return fileName
    }

    fun escapeCsvField(value: String): String {
        val needsQuotes = value.contains(',') ||
            value.contains('"') ||
            value.contains('\n') ||
            value.contains('\r')
        return if (needsQuotes) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }

    fun buildShiftsCsvExport(
        shifts: List<ShiftEntity>,
        currencySymbol: String,
        locale: Locale = Locale.US
    ): String = buildString {
        appendLine("Date,DayType,Duration_Min,Hourly_Rate(${escapeCsvField(currencySymbol)}),${escapeCsvField("Earned ($currencySymbol)")},Note")
        shifts.forEach { s ->
            val date = LocalDate.ofEpochDay(s.dateEpochDay)
            val dayType = escapeCsvField(s.dayType)
            val rate = String.format(locale, "%.2f", s.lockedHourlyRate)
            val earned = String.format(locale, "%.2f", s.totalEarned)
            val note = escapeCsvField(s.overtimeNote)
            appendLine("$date,$dayType,${s.durationMinutes},$rate,$earned,$note")
        }
    }

    fun buildExpensesCsvExport(
        expenses: List<ExpenseEntity>,
        currencySymbol: String,
        locale: Locale = Locale.US
    ): String = buildString {
        appendLine("Date,Title,Category,${escapeCsvField("Amount ($currencySymbol)")}")
        expenses.forEach { e ->
            val date = LocalDate.ofEpochDay(e.dateEpochDay)
            val title = escapeCsvField(e.title)
            val category = escapeCsvField(e.category)
            val amount = String.format(locale, "%.2f", e.amount)
            appendLine("$date,$title,$category,$amount")
        }
    }

    /**
     * Parses RFC 4180 CSV text (including quoted fields, embedded commas, escaped quotes, and
     * multi-line quoted values) into a list of rows.
     */
    fun parseCsvRows(csv: String): List<List<String>> {
        if (csv.isEmpty()) return emptyList()
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < csv.length) {
            val ch = csv[i]
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < csv.length && csv[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> inQuotes = true
                    ',' -> {
                        currentRow.add(field.toString())
                        field.setLength(0)
                    }
                    '\r' -> {
                        if (i + 1 < csv.length && csv[i + 1] == '\n') {
                            i++
                        }
                        currentRow.add(field.toString())
                        field.setLength(0)
                        if (currentRow.any { it.isNotEmpty() } || currentRow.size > 1) {
                            rows.add(currentRow.toList())
                        }
                        currentRow.clear()
                    }
                    '\n' -> {
                        currentRow.add(field.toString())
                        field.setLength(0)
                        if (currentRow.any { it.isNotEmpty() } || currentRow.size > 1) {
                            rows.add(currentRow.toList())
                        }
                        currentRow.clear()
                    }
                    else -> field.append(ch)
                }
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            if (currentRow.any { it.isNotEmpty() } || currentRow.size > 1) {
                rows.add(currentRow.toList())
            }
        }
        return rows
    }

    private fun readBoundedEntryBytes(zis: ZipInputStream): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var totalRead = 0
        while (true) {
            val read = zis.read(buffer)
            if (read <= 0) break
            totalRead += read
            if (totalRead > MAX_ZIP_ENTRY_BYTES) {
                throw IllegalArgumentException("Backup entry exceeds maximum allowed size.")
            }
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    fun shiftSignature(s: ShiftEntity): String =
        "${s.dateEpochDay}|${s.timeInMillis}|${s.timeOutMillis}"

    fun expenseSignature(e: ExpenseEntity): String =
        "${e.dateEpochDay}|${e.title.trim().lowercase()}|${(e.amount * 100.0).roundToLong()}|${e.category.trim().lowercase()}"

    fun splitBillSignature(b: SplitBillEntity): String =
        "${b.dateEpochDay}|${b.title.trim().lowercase()}|${(b.totalAmount * 100.0).roundToLong()}|${b.personCount}"

    fun installmentLoanSignature(l: InstallmentLoanEntity): String =
        "${l.gadgetName.trim().lowercase()}|${(l.cashPrice * 100.0).roundToLong()}|${(l.downpayment * 100.0).roundToLong()}|${(l.installmentPerMonth * 100.0).roundToLong()}|${l.termsInMonths}|${l.firstDueDateMillis}"

    fun recurringBillSignature(b: RecurringBillEntity): String =
        "${b.title.trim().lowercase()}|${(b.amount * 100.0).roundToLong()}|${b.dueDayOfMonth}|${b.category.trim().lowercase()}"

    fun walletTransferSignature(t: WalletTransferEntity): String =
        "${t.dateEpochDay}|${t.fromWallet.trim().lowercase()}|${t.toWallet.trim().lowercase()}|${(t.amount * 100.0).roundToLong()}"
}

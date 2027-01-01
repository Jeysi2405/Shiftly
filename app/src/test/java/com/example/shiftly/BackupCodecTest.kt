package com.example.shiftly

import com.example.shiftly.data.backup.BackupBankCardRecord
import com.example.shiftly.data.backup.BackupCodec
import com.example.shiftly.data.backup.BackupExpenseRecord
import com.example.shiftly.data.backup.BackupInstallmentLoan
import com.example.shiftly.data.backup.BackupPayload
import com.example.shiftly.data.backup.BackupSplitBill
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.data.local.toUtcMillis
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCodecTest {

    @Test
    fun jsonRoundTrip_preservesActiveEntitiesAndSettings() {
        val loanStartMillis = LocalDate.of(2026, 1, 15).toUtcMillis()
        val loanFirstDueMillis = LocalDate.of(2026, 2, 15).toUtcMillis()
        val payload = BackupPayload(
            exportedAtMillis = 1_763_000_000_000L,
            currencySymbol = "₱",
            defaultHourlyRate = 110.0,
            minimumWagePerDay = 645.0,
            settings = ShiftlySettingsSnapshot(
                notificationsEnabled = true,
                shiftTimePresets = listOf(
                    ShiftTimePreset("p1", "12 AM – 6 AM", 0, 0, 6, 0)
                ),
                themeMode = AppThemeMode.LIGHT
            ),
            iouEntries = listOf(
                IouEntrySetting("iou1", "Juan", 300.0, isLent = true, note = "Lunch", isSettled = false)
            ),
            shifts = listOf(
                ShiftEntity(
                    id = 1,
                    dateEpochDay = 20400L,
                    timeInMillis = 1000L,
                    timeOutMillis = 15400000L,
                    durationMinutes = 256,
                    lockedHourlyRate = 110.0,
                    totalEarned = 469.33,
                    overtimeNote = "Evening Café",
                    dayType = "ORDINARY"
                )
            ),
            expenses = listOf(
                BackupExpenseRecord(
                    expense = ExpenseEntity(
                        id = 1,
                        title = "Split: Group Dinner",
                        amount = 250.0,
                        category = "Split Bill",
                        dateEpochDay = 20400L,
                        linkedSplitBillId = 42L,
                        createdAtMillis = 1_763_000_123_000L
                    ),
                    receiptFileName = "receipt_dinner.jpg"
                )
            ),
            splitBills = listOf(
                BackupSplitBill(
                    originalId = 42L,
                    bill = SplitBillEntity(
                        id = 42L,
                        title = "Group Dinner",
                        totalAmount = 500.0,
                        personCount = 2,
                        perPersonAmount = 250.0,
                        dateEpochDay = 20400L,
                        isLoggedToExpense = true
                    ),
                    participants = listOf(
                        SplitParticipantEntity(billId = 42L, personLabel = "You", amountOwed = 250.0, hasPaid = true, isCurrentUser = true),
                        SplitParticipantEntity(billId = 42L, personLabel = "Alex", amountOwed = 250.0, hasPaid = false, isCurrentUser = false)
                    )
                )
            ),
            installmentLoans = listOf(
                BackupInstallmentLoan(
                    originalId = 5L,
                    loan = InstallmentLoanEntity(
                        id = 5L,
                        gadgetName = "MacBook Air M3",
                        cashPrice = 55000.0,
                        downpayment = 5000.0,
                        installmentPerMonth = 4500.0,
                        termsInMonths = 12,
                        paidMonths = 2,
                        startDateMillis = loanStartMillis,
                        monthlyDueDay = 15,
                        firstDueDateMillis = loanFirstDueMillis
                    ),
                    payments = listOf(
                        LoanPaymentEntity(
                            id = 11L,
                            loanId = 5L,
                            monthNumber = 1,
                            amountPaid = 4500.0,
                            datePaidMillis = 1_771_113_600_000L
                        ),
                        LoanPaymentEntity(
                            id = 12L,
                            loanId = 5L,
                            monthNumber = 2,
                            amountPaid = 4500.0,
                            datePaidMillis = 1_773_532_800_000L
                        )
                    )
                )
            )
        )

        val json = BackupCodec.encodeJson(payload)
        val decoded = BackupCodec.decodeZipOrJsonBytes(json.toByteArray(Charsets.UTF_8))

        assertEquals(BackupPayload.CURRENT_VERSION, decoded.version)
        assertEquals("₱", decoded.currencySymbol)
        assertEquals(645.0, decoded.minimumWagePerDay ?: 0.0, 0.001)
        assertNotNull(decoded.settings)
        assertTrue(decoded.settings?.notificationsEnabled == true)
        assertEquals(AppThemeMode.LIGHT, decoded.settings?.themeMode)
        assertEquals(1, decoded.settings?.shiftTimePresets?.size)
        assertEquals("12 AM – 6 AM", decoded.settings?.shiftTimePresets?.firstOrNull()?.label)
        assertEquals(1, decoded.iouEntries.size)
        assertEquals("Juan", decoded.iouEntries.first().personName)
        assertEquals(1, decoded.shifts.size)
        assertEquals("Evening Café", decoded.shifts.first().overtimeNote)
        assertEquals(1, decoded.expenses.size)
        assertEquals(42L, decoded.expenses[0].expense.linkedSplitBillId)
        assertEquals("receipt_dinner.jpg", decoded.expenses[0].receiptFileName)
        assertEquals(1, decoded.splitBills.size)
        assertEquals(2, decoded.splitBills.first().participants.size)
        assertTrue(decoded.splitBills.first().participants[0].isCurrentUser)
        assertEquals(1, decoded.installmentLoans.size)
        val decodedLoan = decoded.installmentLoans[0]
        assertEquals(5L, decodedLoan.originalId)
        assertEquals("MacBook Air M3", decodedLoan.loan.gadgetName)
        assertEquals(55000.0, decodedLoan.loan.cashPrice, 0.001)
        assertEquals(5000.0, decodedLoan.loan.downpayment, 0.001)
        assertEquals(4500.0, decodedLoan.loan.installmentPerMonth, 0.001)
        assertEquals(12, decodedLoan.loan.termsInMonths)
        assertEquals(2, decodedLoan.loan.paidMonths)
        assertEquals(loanStartMillis, decodedLoan.loan.startDateMillis)
        assertEquals(15, decodedLoan.loan.monthlyDueDay)
        assertEquals(loanFirstDueMillis, decodedLoan.loan.firstDueDateMillis)
        assertEquals(2, decodedLoan.payments.size)
        assertEquals(1, decodedLoan.payments[0].monthNumber)
        assertEquals(4500.0, decodedLoan.payments[0].amountPaid, 0.001)
        assertEquals(2, decodedLoan.payments[1].monthNumber)
    }

    @Test
    fun legacyInstallmentLoansJson_isConvertedIntoRoomLoanContracts() {
        val legacyJson = """
            {
              "app": "Shiftly",
              "version": 6,
              "savingsGoals": [{"title": "Retired Goal"}],
              "recurringBills": [{"title": "Retired Bill"}],
              "allowanceEntries": [{"title": "Retired Allowance"}],
              "installmentLoans": [
                {
                  "id": "loan-uuid-1",
                  "itemName": "Laptop",
                  "lenderOrStore": "Home Credit",
                  "installmentAmount": 2500.0,
                  "totalInstallments": 12,
                  "paidInstallments": 3,
                  "downPayment": 5000.0,
                  "frequency": "Monthly",
                  "dueDayLabel": "Every 15th",
                  "startDateMillis": 1763000000000,
                  "autoLogExpense": true
                }
              ]
            }
        """.trimIndent()

        val decoded = BackupCodec.decodeJson(legacyJson)
        assertEquals(1, decoded.installmentLoans.size)
        val loan = decoded.installmentLoans.first().loan
        assertEquals("Laptop (Home Credit)", loan.gadgetName)
        assertEquals(2500.0, loan.installmentPerMonth, 0.001)
        assertEquals(12, loan.termsInMonths)
        assertEquals(3, loan.paidMonths)
        assertEquals(5000.0, loan.downpayment, 0.001)
        assertEquals(15, loan.monthlyDueDay)
    }

    @Test
    fun legacyV2Json_decodesCleanlyAndSignaturesMatchDuplicates() {
        val v2Json = """
            {
              "app": "Shiftly",
              "version": 2,
              "userName": "Maya",
              "currencySymbol": "₱",
              "defaultHourlyRate": 96.38,
              "shifts": [
                {
                  "dateEpochDay": 20400,
                  "timeInMillis": 1000,
                  "timeOutMillis": 7201000,
                  "durationMinutes": 120,
                  "lockedHourlyRate": 96.38,
                  "totalEarned": 192.76,
                  "overtimeNote": "Desk"
                }
              ],
              "expenses": [
                {
                  "title": "Coffee",
                  "amount": 95.0,
                  "category": "Food",
                  "dateEpochDay": 20400
                }
              ]
            }
        """.trimIndent()

        val decoded = BackupCodec.decodeJson(v2Json)
        assertEquals(1, decoded.shifts.size)
        assertEquals(1, decoded.expenses.size)
        assertEquals(0, decoded.splitBills.size)
        assertEquals(0, decoded.installmentLoans.size)

        val e1 = decoded.expenses.first().expense
        val e2 = ExpenseEntity(title = " coffee ", amount = 95.00, category = "food", dateEpochDay = 20400L)
        assertEquals(BackupCodec.expenseSignature(e1), BackupCodec.expenseSignature(e2))
    }

    @Test(expected = IllegalArgumentException::class)
    fun nonShiftlyJson_throwsHelpfulError() {
        BackupCodec.decodeJson("""{"app":"OtherApp","shifts":[]}""")
    }

    @Test
    fun shiftsAndExpensesCsvExports_formatHeadersAndEscapeFields() {
        val shiftsCsv = BackupCodec.buildShiftsCsvExport(
            currencySymbol = "₱",
            shifts = listOf(
                ShiftEntity(
                    id = 1L,
                    dateEpochDay = 20400L,
                    timeInMillis = 1000L,
                    timeOutMillis = 7201000L,
                    durationMinutes = 120,
                    lockedHourlyRate = 96.38,
                    totalEarned = 192.76,
                    overtimeNote = "Campus, \"Cafe\"",
                    dayType = "ORDINARY"
                )
            )
        )
        assertTrue(shiftsCsv.contains("Date,DayType,Duration_Min,Hourly_Rate(₱),Earned (₱),Note"))
        assertTrue(shiftsCsv.contains("ORDINARY,120,96.38,192.76,\"Campus, \"\"Cafe\"\"\""))

        val expensesCsv = BackupCodec.buildExpensesCsvExport(
            currencySymbol = "₱",
            expenses = listOf(
                ExpenseEntity(
                    id = 2L,
                    title = "Lunch, \"Special\"",
                    amount = 145.5,
                    category = "Food",
                    dateEpochDay = 20400L
                )
            )
        )
        assertTrue(expensesCsv.contains("Date,Title,Category,Amount (₱)"))
        assertTrue(expensesCsv.contains("\"Lunch, \"\"Special\"\"\",Food,145.50"))
    }

    @Test
    fun decodeJson_filtersInvalidRecords() {
        val json = """
            {
              "app": "Shiftly",
              "version": 3,
              "currencySymbol": "$",
              "defaultHourlyRate": 15.0,
              "shifts": [
                { "dateEpochDay": 20400, "timeInMillis": 1000, "timeOutMillis": 7201000, "durationMinutes": 120, "lockedHourlyRate": 15.0, "totalEarned": 30.0 },
                { "dateEpochDay": 20400, "timeInMillis": 1000, "timeOutMillis": 2000, "durationMinutes": 60, "lockedHourlyRate": 15.0, "totalEarned": -10.0 }
              ],
              "expenses": [
                { "title": "Lunch", "amount": 12.5, "category": "Food", "dateEpochDay": 20400 },
                { "title": "Invalid", "amount": -50.0, "category": "Food", "dateEpochDay": 20400 }
              ],
              "splitBills": [
                { "originalId": 1, "title": "Bad", "totalAmount": 200.0, "personCount": 1, "perPersonAmount": 200.0, "dateEpochDay": 20400 }
              ]
            }
        """.trimIndent()

        val decoded = BackupCodec.decodeJson(json)
        assertEquals(1, decoded.shifts.size)
        assertEquals(1, decoded.expenses.size)
        assertEquals("Lunch", decoded.expenses.first().expense.title)
        assertEquals(0, decoded.splitBills.size)
    }

    @Test
    fun sanitizeReceiptFileName_andZipDecode_preventPathTraversal() {
        assertEquals("evil.jpg", BackupCodec.sanitizeReceiptFileName("../../evil.jpg"))
        assertEquals("photo.png", BackupCodec.sanitizeReceiptFileName("receipts\\nested\\photo.png"))
        assertNull(BackupCodec.sanitizeReceiptFileName(".."))
        assertNull(BackupCodec.sanitizeReceiptFileName("."))

        val jsonBytes = """{"app":"Shiftly","version":3}""".toByteArray(Charsets.UTF_8)
        val imageBytes = byteArrayOf(9, 8, 7)
        val zipBytes = ByteArrayOutputStream().use { baos ->
            ZipOutputStream(baos).use { zos ->
                zos.putNextEntry(ZipEntry("shiftly_backup.json"))
                zos.write(jsonBytes)
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("receipts/../../traversal.jpg"))
                zos.write(imageBytes)
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("receipts/.."))
                zos.write(imageBytes)
                zos.closeEntry()
            }
            baos.toByteArray()
        }

        val decoded = BackupCodec.decodeZipOrJsonBytes(zipBytes)
        assertEquals(setOf("traversal.jpg"), decoded.receiptFiles.keys)
        assertArrayEquals(imageBytes, decoded.receiptFiles["traversal.jpg"])
    }

    @Test
    fun zipRoundTrip_preservesGovernmentDeductionsBankCardsAndReceipts() {
        val receiptBytes = byteArrayOf(1, 2, 3, 4, 5)
        val payload = BackupPayload(
            currencySymbol = "₱",
            defaultHourlyRate = 125.0,
            governmentDeductions = GovernmentDeductionsConfig(
                sss = 675.0,
                philHealth = 500.0,
                pagIbig = 200.0,
                withholdingTax = 1_200.0,
                customLabel = "HMO",
                customAmount = 350.0
            ),
            bankCards = listOf(
                BackupBankCardRecord(
                    bankName = "BPI",
                    balance = 14_500.75,
                    cardholderName = "Alex Cruz",
                    last4 = "9876",
                    colorTheme = "EMERALD",
                    styleMode = "SOLID",
                    primaryColorHex = "#102A24",
                    secondaryColorHex = "#102A24",
                    gradientDirection = "DIAGONAL",
                    cardFinish = "MINIMAL",
                    textColorMode = "LIGHT",
                    createdAtMillis = 1_765_000_000_000L
                )
            ),
            receiptFiles = mapOf("receipt_01.jpg" to receiptBytes)
        )

        val zipBytes = BackupCodec.encodeZipBytes(payload)
        val decoded = BackupCodec.decodeZipOrJsonBytes(zipBytes)

        assertNotNull(decoded.governmentDeductions)
        assertEquals(675.0, decoded.governmentDeductions!!.sss, 0.001)
        assertEquals(500.0, decoded.governmentDeductions!!.philHealth, 0.001)
        assertEquals(200.0, decoded.governmentDeductions!!.pagIbig, 0.001)
        assertEquals(1_200.0, decoded.governmentDeductions!!.withholdingTax, 0.001)
        assertEquals("HMO", decoded.governmentDeductions!!.customLabel)
        assertEquals(350.0, decoded.governmentDeductions!!.customAmount, 0.001)

        assertEquals(1, decoded.bankCards.size)
        val card = decoded.bankCards.first()
        assertEquals("BPI", card.bankName)
        assertEquals(14_500.75, card.balance, 0.001)
        assertEquals("Alex Cruz", card.cardholderName)
        assertEquals("9876", card.last4)
        assertEquals("SOLID", card.styleMode)
        assertEquals("#102A24", card.primaryColorHex)

        assertArrayEquals(receiptBytes, decoded.receiptFiles["receipt_01.jpg"])
    }

    @Test
    fun parseCsvRows_roundTripsShiftsAndExpensesWithCommasAndQuotes() {
        val shifts = listOf(
            ShiftEntity(
                id = 1L,
                dateEpochDay = LocalDate.of(2026, 6, 12).toEpochDay(),
                timeInMillis = 0L,
                timeOutMillis = 0L,
                durationMinutes = 480,
                lockedHourlyRate = 100.5,
                totalEarned = 804.0,
                overtimeNote = "Holiday, \"Rush\" shift",
                dayType = "REGULAR_HOLIDAY"
            )
        )
        val shiftsCsv = BackupCodec.buildShiftsCsvExport(shifts, "₱")
        val parsedShifts = BackupCodec.parseCsvRows(shiftsCsv)
        assertEquals(2, parsedShifts.size)
        assertEquals(6, parsedShifts[0].size)
        assertEquals("2026-06-12", parsedShifts[1][0])
        assertEquals("REGULAR_HOLIDAY", parsedShifts[1][1])
        assertEquals("480", parsedShifts[1][2])
        assertEquals("100.50", parsedShifts[1][3])
        assertEquals("804.00", parsedShifts[1][4])
        assertEquals("Holiday, \"Rush\" shift", parsedShifts[1][5])

        val expenses = listOf(
            ExpenseEntity(
                id = 1L,
                title = "Coffee, Cake & \"Special\" Pastry",
                amount = 245.5,
                category = "Food, Dining",
                dateEpochDay = LocalDate.of(2026, 6, 12).toEpochDay()
            )
        )
        val expensesCsv = BackupCodec.buildExpensesCsvExport(expenses, "₱")
        val parsedExpenses = BackupCodec.parseCsvRows(expensesCsv)
        assertEquals(2, parsedExpenses.size)
        assertEquals(listOf("Date", "Title", "Category", "Amount (₱)"), parsedExpenses[0])
        assertEquals("Coffee, Cake & \"Special\" Pastry", parsedExpenses[1][1])
        assertEquals("Food, Dining", parsedExpenses[1][2])
        assertEquals("245.50", parsedExpenses[1][3])
    }

    @Test
    fun backupV11_roundTripsNamedShiftTemplatesAndPaydayAutoSplitRule() {
        val template = com.example.shiftly.data.local.ShiftTimePreset(
            id = "tpl_1",
            label = "8a – 5p",
            startHour24 = 8,
            startMinute = 0,
            endHour24 = 17,
            endMinute = 0,
            name = "Morning"
        )
        val splitRule = com.example.shiftly.data.local.PaydayAutoSplitRule(
            enabled = true,
            remainderWalletKey = "BDO",
            allocations = listOf(
                com.example.shiftly.data.local.PaydaySplitAllocation(
                    id = "a1",
                    walletKey = "GCash",
                    shareType = com.example.shiftly.data.local.PaydaySplitShareType.FIXED,
                    value = 2000.0
                ),
                com.example.shiftly.data.local.PaydaySplitAllocation(
                    id = "a2",
                    walletKey = "Maya",
                    shareType = com.example.shiftly.data.local.PaydaySplitShareType.PERCENT,
                    value = 25.0
                )
            )
        )
        val payload = BackupPayload(
            settings = ShiftlySettingsSnapshot(
                shiftTimePresets = listOf(template),
                paydayAutoSplitRule = splitRule,
                lastSavedShiftTime = com.example.shiftly.data.local.SavedShiftTime(14, 30, 22, 0),
                splitBillDefaultParticipants = listOf("Jeysi", "Alex", "Bea")
            )
        )

        val encoded = BackupCodec.encodeJson(payload)
        val decoded = BackupCodec.decodeJson(encoded)
        assertEquals(BackupPayload.CURRENT_VERSION, decoded.version)
        assertEquals(listOf(template), decoded.settings?.shiftTimePresets)
        assertEquals(splitRule, decoded.settings?.paydayAutoSplitRule)
        assertEquals(
            com.example.shiftly.data.local.SavedShiftTime(14, 30, 22, 0),
            decoded.settings?.lastSavedShiftTime
        )
        assertEquals(
            listOf("Jeysi", "Alex", "Bea"),
            decoded.settings?.splitBillDefaultParticipants
        )
    }
}

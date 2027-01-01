package com.example.shiftly

import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.InstallmentLoan
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.local.PaydayAutoSplitRule
import com.example.shiftly.data.local.PaydaySplitAllocation
import com.example.shiftly.data.local.PaydaySplitShareType
import com.example.shiftly.data.local.PreferenceJsonCodec
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferenceJsonCodecTest {

    @Test
    fun shiftTimePresets_defaultEmptyAndRoundTripViaJson() {
        assertTrue(ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS.isEmpty())
        assertTrue(PreferenceJsonCodec.decodeShiftTimePresets(null).isEmpty())
        assertTrue(PreferenceJsonCodec.decodeShiftTimePresets("[]").isEmpty())

        val input = listOf(
            ShiftTimePreset(
                id = "p_custom",
                label = "9 AM – 5 PM",
                startHour24 = 9,
                startMinute = 0,
                endHour24 = 17,
                endMinute = 0
            ),
            ShiftTimePreset(
                id = "p_named",
                label = "8a – 5p",
                startHour24 = 8,
                startMinute = 0,
                endHour24 = 17,
                endMinute = 0,
                name = "Morning"
            )
        )
        val encoded = PreferenceJsonCodec.encodeShiftTimePresets(input)
        val decoded = PreferenceJsonCodec.decodeShiftTimePresets(encoded)
        assertEquals(input, decoded)
        assertEquals("Morning", decoded[1].displayTitle)
        assertEquals("8 AM – 5 PM", decoded[1].displaySubtitle)
    }

    @Test
    fun workShiftType_infersFromTimeAndNumbersDuplicatesFromTwo() {
        assertEquals(
            com.example.shiftly.data.local.WorkShiftType.OPENING,
            com.example.shiftly.data.local.WorkShiftType.inferFromTime(8, 0, 17, 0)
        )
        assertEquals(
            com.example.shiftly.data.local.WorkShiftType.MID,
            com.example.shiftly.data.local.WorkShiftType.inferFromTime(12, 0, 21, 0)
        )
        assertEquals(
            com.example.shiftly.data.local.WorkShiftType.CLOSING,
            com.example.shiftly.data.local.WorkShiftType.inferFromTime(15, 0, 0, 0)
        )
        assertEquals(
            com.example.shiftly.data.local.WorkShiftType.GRAVEYARD,
            com.example.shiftly.data.local.WorkShiftType.inferFromTime(22, 0, 7, 0)
        )

        val normalized = ShiftTimePreset.normalizePresetNames(
            listOf(
                ShiftTimePreset("p1", "8 AM – 5 PM", 8, 0, 17, 0, "Opening"),
                ShiftTimePreset("p2", "7 AM – 4 PM", 7, 0, 16, 0, "Opening"),
                ShiftTimePreset("p3", "6 AM – 3 PM", 6, 0, 15, 0, ""),
                ShiftTimePreset("p4", "10 PM – 7 AM", 22, 0, 7, 0, "Graveyard"),
                ShiftTimePreset("p5", "11 PM – 8 AM", 23, 0, 8, 0, "Graveyard")
            )
        )
        assertEquals(
            listOf("Opening", "Opening 2", "Opening 3", "Graveyard", "Graveyard 2"),
            normalized.map { it.displayTitle }
        )
    }

    @Test
    fun shiftTimePresetAddIfAbsent_savesUniqueLoggedTimesAsChoicesAndSkipsDuplicates() {
        val afterFirst = ShiftTimePreset.addIfAbsent(
            presets = emptyList(),
            startHour24 = 8,
            startMinute = 0,
            endHour24 = 17,
            endMinute = 0,
            id = "p1"
        )
        assertEquals(1, afterFirst.size)
        assertEquals("Opening", afterFirst[0].displayTitle)
        assertEquals("8 AM – 5 PM", afterFirst[0].timeRangeLabel)

        // Logging the same time again must not create a duplicate choice
        val afterDuplicate = ShiftTimePreset.addIfAbsent(
            presets = afterFirst,
            startHour24 = 8,
            startMinute = 0,
            endHour24 = 17,
            endMinute = 0,
            id = "p_dup"
        )
        assertEquals(1, afterDuplicate.size)
        assertEquals("p1", afterDuplicate[0].id)

        // Logging a different opening time adds and numbers it cleanly
        val afterSecondOpening = ShiftTimePreset.addIfAbsent(
            presets = afterDuplicate,
            startHour24 = 7,
            startMinute = 30,
            endHour24 = 16,
            endMinute = 30,
            id = "p2"
        )
        assertEquals(listOf("Opening", "Opening 2"), afterSecondOpening.map { it.displayTitle })

        // Logging a closing shift adds Closing choice
        val afterClosing = ShiftTimePreset.addIfAbsent(
            presets = afterSecondOpening,
            startHour24 = 14,
            startMinute = 0,
            endHour24 = 22,
            endMinute = 0,
            id = "p3"
        )
        assertEquals(listOf("Opening", "Opening 2", "Closing"), afterClosing.map { it.displayTitle })
    }

    @Test
    fun shiftTimePresetMergeWithLoggedTimes_includesHistoricalTimesWithoutDuplicates() {
        val existingPresets = listOf(
            ShiftTimePreset(
                id = "p_existing",
                label = "8 AM – 5 PM",
                startHour24 = 8,
                startMinute = 0,
                endHour24 = 17,
                endMinute = 0,
                name = "Opening"
            )
        )
        val loggedHistory = listOf(
            com.example.shiftly.data.local.SavedShiftTime(8, 0, 17, 0),
            com.example.shiftly.data.local.SavedShiftTime(9, 0, 18, 0),
            com.example.shiftly.data.local.SavedShiftTime(22, 0, 7, 0),
            com.example.shiftly.data.local.SavedShiftTime(9, 0, 18, 0)
        )

        val merged = ShiftTimePreset.mergeWithLoggedTimes(existingPresets, loggedHistory)
        assertEquals(3, merged.size)
        assertEquals(listOf("Opening", "Opening 2", "Graveyard"), merged.map { it.displayTitle })
        assertEquals(
            listOf("8 AM – 5 PM", "9 AM – 6 PM", "10 PM – 7 AM"),
            merged.map { it.timeRangeLabel }
        )
    }

    @Test
    fun paydayAutoSplitRule_roundTripViaJsonAndHandlesMalformedInput() {
        assertEquals(PaydayAutoSplitRule(), PreferenceJsonCodec.decodePaydayAutoSplitRule(null))
        assertEquals(PaydayAutoSplitRule(), PreferenceJsonCodec.decodePaydayAutoSplitRule("bad"))

        val rule = PaydayAutoSplitRule(
            enabled = true,
            remainderWalletKey = "BDO",
            allocations = listOf(
                PaydaySplitAllocation(
                    id = "s1",
                    walletKey = "GCash",
                    shareType = PaydaySplitShareType.FIXED,
                    value = 2500.0
                ),
                PaydaySplitAllocation(
                    id = "s2",
                    walletKey = "Maya",
                    shareType = PaydaySplitShareType.PERCENT,
                    value = 25.0
                )
            )
        )
        val encoded = PreferenceJsonCodec.encodePaydayAutoSplitRule(rule)
        val decoded = PreferenceJsonCodec.decodePaydayAutoSplitRule(encoded)
        assertEquals(rule, decoded)
    }

    @Test
    fun scheduledRepeatShifts_roundTripViaJsonSortsByTriggerAndHandlesInvalid() {
        assertTrue(PreferenceJsonCodec.decodeScheduledRepeatShifts(null).isEmpty())
        assertTrue(PreferenceJsonCodec.decodeScheduledRepeatShifts("bad").isEmpty())

        val later = com.example.shiftly.data.local.ScheduledRepeatShift(
            id = "rep_2",
            dateEpochDay = 20452L,
            startHour24 = 8,
            startMinute = 0,
            endHour24 = 17,
            endMinute = 0,
            templateName = "Morning",
            breakMinutes = 60,
            autoDetectHolidays = true,
            triggerAtMillis = 1_800_086_400_000L,
            notified = false
        )
        val earlier = com.example.shiftly.data.local.ScheduledRepeatShift(
            id = "rep_1",
            dateEpochDay = 20451L,
            startHour24 = 22,
            startMinute = 0,
            endHour24 = 6,
            endMinute = 0,
            templateName = "Night",
            breakMinutes = 30,
            autoDetectHolidays = false,
            triggerAtMillis = 1_800_000_000_000L,
            notified = true
        )
        val encoded = PreferenceJsonCodec.encodeScheduledRepeatShifts(listOf(later, earlier))
        val decoded = PreferenceJsonCodec.decodeScheduledRepeatShifts(encoded)
        assertEquals(listOf(earlier, later), decoded)
    }

    @Test
    fun iouEntries_roundTripViaJsonAndHandlesInvalidInput() {
        assertTrue(PreferenceJsonCodec.decodeIouEntries(null).isEmpty())
        assertTrue(PreferenceJsonCodec.decodeIouEntries("bad-json").isEmpty())

        val input = listOf(
            IouEntrySetting(
                id = "iou-1",
                personName = "Juan",
                amount = 250.0,
                isLent = true,
                dateEpochDay = 20400L,
                note = "Lunch",
                isSettled = false
            ),
            IouEntrySetting(
                id = "iou-2",
                personName = "Maria",
                amount = 500.0,
                isLent = false,
                dateEpochDay = 20401L,
                note = "Fare",
                isSettled = true
            )
        )
        val encoded = PreferenceJsonCodec.encodeIouEntries(input)
        val decoded = PreferenceJsonCodec.decodeIouEntries(encoded)
        assertEquals(input, decoded)
    }

    @Test
    fun inAppNotifications_roundTripSortsNewestFirstAndHandlesInvalidInput() {
        assertTrue(PreferenceJsonCodec.decodeInAppNotifications(null).isEmpty())
        assertTrue(PreferenceJsonCodec.decodeInAppNotifications("").isEmpty())
        assertTrue(PreferenceJsonCodec.decodeInAppNotifications("not-json").isEmpty())

        val older = InAppNotificationItem(
            id = "n1",
            eventKey = "shift_2025_05_14",
            type = InAppNotificationType.SHIFT_REMINDER,
            title = "Log Your Shift",
            message = "Don't forget to log today's shift",
            timestampMillis = 1_700_000_000_000L,
            isRead = true,
            hasShownToast = true
        )
        val newer = InAppNotificationItem(
            id = "n2",
            eventKey = "split_42",
            type = InAppNotificationType.SPLIT_BILL,
            title = "Pending Split Bill",
            message = "Alex owes ₱250",
            timestampMillis = 1_700_005_000_000L,
            isRead = false,
            hasShownToast = false
        )

        val encoded = PreferenceJsonCodec.encodeInAppNotifications(listOf(older, newer))
        val decoded = PreferenceJsonCodec.decodeInAppNotifications(encoded)
        assertEquals(listOf(newer, older), decoded)
    }

    @Test
    fun inAppNotifications_retiredOrUnknownTypesAreSkippedGracefully() {
        val raw = """
            [
              {
                "id": "n_retired",
                "eventKey": "k1",
                "type": "LEGACY_UNKNOWN_ALERT",
                "title": "Retired Alert",
                "message": "Old type",
                "timestampMillis": 1700000000000,
                "isRead": false,
                "hasShownToast": true
              },
              {
                "id": "n_bill",
                "eventKey": "k_bill",
                "type": "BILL_DUE",
                "title": "Bill due",
                "message": "Internet due tomorrow",
                "timestampMillis": 1700000002000,
                "isRead": false,
                "hasShownToast": false
              },
              {
                "id": "n_valid",
                "eventKey": "k2",
                "type": "SHIFT_REMINDER",
                "title": "Shift Reminder",
                "message": "Log shift",
                "timestampMillis": 1700000001000,
                "isRead": false,
                "hasShownToast": false
              },
              {
                "id": "",
                "type": "SPLIT_BILL",
                "title": "Should Skip"
              }
            ]
        """.trimIndent()

        val decoded = PreferenceJsonCodec.decodeInAppNotifications(raw)
        assertEquals(2, decoded.size)
        assertEquals(InAppNotificationType.BILL_DUE, decoded[0].type)
        assertEquals(InAppNotificationType.SHIFT_REMINDER, decoded[1].type)
        assertEquals("Shift Reminder", decoded[1].title)
    }

    @Test
    fun stringList_roundTripAndHandlesInvalidInput() {
        assertTrue(PreferenceJsonCodec.decodeStringList(null).isEmpty())
        assertTrue(PreferenceJsonCodec.decodeStringList("malformed").isEmpty())

        val keys = listOf("shift_2025_05_20", "split_99")
        val encoded = PreferenceJsonCodec.encodeStringList(keys)
        val decoded = PreferenceJsonCodec.decodeStringList(encoded)
        assertEquals(keys, decoded)
    }

    @Test
    fun installmentLoans_roundTripViaJsonAndHandlesMalformed() {
        assertTrue(PreferenceJsonCodec.decodeInstallmentLoans(null).isEmpty())
        assertTrue(PreferenceJsonCodec.decodeInstallmentLoans("bad-json").isEmpty())

        val loans = listOf(
            InstallmentLoan(
                id = "loan-1",
                itemName = "MacBook Air",
                lenderOrStore = "Home Credit",
                installmentAmount = 2500.0,
                totalInstallments = 12,
                paidInstallments = 3,
                downPayment = 5000.0,
                frequency = InstallmentLoan.FREQ_MONTHLY,
                dueDayLabel = "Every 15th",
                startDateMillis = 1_760_000_000_000L,
                autoLogExpense = true
            ),
            InstallmentLoan(
                id = "loan-2",
                itemName = "Phone Plan",
                lenderOrStore = "SPayLater",
                installmentAmount = 950.0,
                totalInstallments = 6,
                paidInstallments = 6,
                downPayment = 0.0,
                frequency = InstallmentLoan.FREQ_SEMI_MONTHLY,
                dueDayLabel = "15th & 30th",
                startDateMillis = 1_750_000_000_000L,
                autoLogExpense = false
            )
        )

        val encoded = PreferenceJsonCodec.encodeInstallmentLoans(loans)
        val decoded = PreferenceJsonCodec.decodeInstallmentLoans(encoded)
        assertEquals(loans, decoded)
    }
}

package com.example.shiftly

import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.toUtcMillis
import com.example.shiftly.ui.screens.formatNotificationTime
import com.example.shiftly.ui.screens.toHomeActiveLoanItems
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelLogicTest {

    @Test
    fun formatNotificationTime_formatsRelativeYesterdayAndCalendarDates() {
        val zone = ZoneId.of("UTC")
        val reference = ZonedDateTime.of(2025, 5, 20, 18, 0, 0, 0, zone)
        val refMillis = reference.toInstant().toEpochMilli()

        assertEquals(
            "",
            formatNotificationTime(0L, referenceTimeMillis = refMillis, locale = Locale.ENGLISH, zoneId = zone)
        )
        assertEquals(
            "Just now",
            formatNotificationTime(refMillis - 30_000L, referenceTimeMillis = refMillis, locale = Locale.ENGLISH, zoneId = zone)
        )
        assertEquals(
            "15m ago",
            formatNotificationTime(refMillis - 15 * 60_000L, referenceTimeMillis = refMillis, locale = Locale.ENGLISH, zoneId = zone)
        )
        assertEquals(
            "3h ago",
            formatNotificationTime(refMillis - 3 * 3_600_000L, referenceTimeMillis = refMillis, locale = Locale.ENGLISH, zoneId = zone)
        )
        assertEquals(
            "8:00 AM",
            formatNotificationTime(
                ZonedDateTime.of(2025, 5, 20, 8, 0, 0, 0, zone).toInstant().toEpochMilli(),
                referenceTimeMillis = refMillis,
                locale = Locale.ENGLISH,
                zoneId = zone
            )
        )
        assertEquals(
            "Yesterday",
            formatNotificationTime(
                ZonedDateTime.of(2025, 5, 19, 14, 30, 0, 0, zone).toInstant().toEpochMilli(),
                referenceTimeMillis = refMillis,
                locale = Locale.ENGLISH,
                zoneId = zone
            )
        )
        assertEquals(
            "May 15",
            formatNotificationTime(
                ZonedDateTime.of(2025, 5, 15, 10, 0, 0, 0, zone).toInstant().toEpochMilli(),
                referenceTimeMillis = refMillis,
                locale = Locale.ENGLISH,
                zoneId = zone
            )
        )
    }

    @Test
    fun toHomeActiveLoanItems_usesStartsLabelForUntouchedUpcomingLoan_andDueLabelOncePaid() {
        val today = LocalDate.of(2026, 12, 15)
        val firstDue = LocalDate.of(2027, 1, 8)
        val formatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)

        val untouchedLoan = InstallmentLoanWithPayments(
            loan = InstallmentLoanEntity(
                id = 1L,
                gadgetName = "Phone",
                cashPrice = 36_000.0,
                downpayment = 0.0,
                installmentPerMonth = 1_000.0,
                termsInMonths = 36,
                paidMonths = 0,
                startDateMillis = today.toUtcMillis(),
                monthlyDueDay = 8,
                firstDueDateMillis = firstDue.toUtcMillis(),
                interestRatePercent = 0.0,
                isMonthlyInterestRate = true
            ),
            payments = emptyList()
        )
        val activePaidLoan = InstallmentLoanWithPayments(
            loan = untouchedLoan.loan.copy(id = 2L, gadgetName = "Laptop", paidMonths = 1),
            payments = listOf(
                LoanPaymentEntity(
                    id = 10L,
                    loanId = 2L,
                    monthNumber = 1,
                    amountPaid = 1_000.0,
                    datePaidMillis = today.toUtcMillis()
                )
            )
        )

        val items = listOf(untouchedLoan, activePaidLoan).toHomeActiveLoanItems(today, formatter)
        val untouchedItem = items.first { it.id == 1L }
        val paidItem = items.first { it.id == 2L }

        assertEquals("Starts Jan 8", untouchedItem.nextDueDateLabel)
        assertFalse(untouchedItem.hasPayments)
        assertEquals("Due Feb 8", paidItem.nextDueDateLabel)
        assertTrue(paidItem.hasPayments)
    }
}

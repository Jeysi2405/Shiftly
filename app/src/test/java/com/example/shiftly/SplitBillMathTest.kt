package com.example.shiftly

import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.utils.SplitBillMath
import org.junit.Assert.assertEquals
import org.junit.Test

class SplitBillMathTest {

    @Test
    fun distributeEqualShares_handlesRepeatingDecimalsExactToCents() {
        val shares = SplitBillMath.distributeEqualShares(100.0, 3)
        assertEquals(3, shares.size)
        assertEquals(33.34, shares[0], 0.0001)
        assertEquals(33.33, shares[1], 0.0001)
        assertEquals(33.33, shares[2], 0.0001)
        assertEquals(100.0, shares.sum(), 0.0001)
    }

    @Test
    fun summarizeFriendsOwed_excludesCurrentUserFromPendingAndCollected() {
        val bill = SplitBillEntity(
            id = 1L,
            title = "Group Dinner",
            totalAmount = 1200.0,
            personCount = 4,
            perPersonAmount = 300.0,
            dateEpochDay = 20500L,
            isLoggedToExpense = true
        )
        val participants = listOf(
            SplitParticipantEntity(1L, 1L, "You", 300.0, hasPaid = true, isCurrentUser = true),
            SplitParticipantEntity(2L, 1L, "Jules", 300.0, hasPaid = true, isCurrentUser = false),
            SplitParticipantEntity(3L, 1L, "Kian", 300.0, hasPaid = false, isCurrentUser = false),
            SplitParticipantEntity(4L, 1L, "Bea", 300.0, hasPaid = false, isCurrentUser = false)
        )

        val metrics = SplitBillMath.summarizeFriendsOwed(
            listOf(SplitBillWithParticipants(bill = bill, participants = participants))
        )

        assertEquals(600.0, metrics.pendingFriendsAmount, 0.001)
        assertEquals(300.0, metrics.collectedFriendsAmount, 0.001)
        assertEquals(1, metrics.paidFriendsCount)
        assertEquals(3, metrics.totalFriendsCount)
        assertEquals(1, metrics.pendingBillCount)
    }

    @Test
    fun summarizeAllParticipants_sumsAllUnpaidSharesAndActiveBills() {
        val bill = SplitBillEntity(
            id = 2L,
            title = "Snacks",
            totalAmount = 15.0,
            personCount = 3,
            perPersonAmount = 5.0,
            dateEpochDay = 20500L,
            isLoggedToExpense = true
        )
        val onlyYouPaid = listOf(
            SplitParticipantEntity(1L, 2L, "You", 5.0, hasPaid = true, isCurrentUser = true),
            SplitParticipantEntity(2L, 2L, "Person 2", 5.0, hasPaid = false, isCurrentUser = false),
            SplitParticipantEntity(3L, 2L, "Person 3", 5.0, hasPaid = false, isCurrentUser = false)
        )

        val summary = SplitBillMath.summarizeAllParticipants(
            listOf(SplitBillWithParticipants(bill = bill, participants = onlyYouPaid))
        )

        assertEquals(10.0, summary.pendingAmount, 0.001)
        assertEquals(5.0, summary.collectedAmount, 0.001)
        assertEquals(1, summary.paidParticipantsCount)
        assertEquals(3, summary.totalParticipantsCount)
        assertEquals(1, summary.activeSplitBillCount)

        val nobodyPaid = onlyYouPaid.map { it.copy(hasPaid = false) }
        val allUnpaidSummary = SplitBillMath.summarizeAllParticipants(
            listOf(SplitBillWithParticipants(bill = bill, participants = nobodyPaid))
        )
        assertEquals(15.0, allUnpaidSummary.pendingAmount, 0.001)
        assertEquals(1, allUnpaidSummary.activeSplitBillCount)
    }

    @Test
    fun summarizeCurrentUserShares_countsAndListsOnlyCurrentUserUnpaidShares() {
        val bill1 = SplitBillEntity(
            id = 10L,
            title = "Dinner",
            totalAmount = 1000.0,
            personCount = 2,
            perPersonAmount = 500.0,
            dateEpochDay = 20501L,
            isLoggedToExpense = false
        )
        val bill2 = SplitBillEntity(
            id = 11L,
            title = "Coffee",
            totalAmount = 300.0,
            personCount = 3,
            perPersonAmount = 100.0,
            dateEpochDay = 20502L,
            isLoggedToExpense = true
        )
        val bill3 = SplitBillEntity(
            id = 12L,
            title = "Grab",
            totalAmount = 240.0,
            personCount = 2,
            perPersonAmount = 120.0,
            dateEpochDay = 20503L,
            isLoggedToExpense = false
        )

        val bills = listOf(
            SplitBillWithParticipants(
                bill = bill1,
                participants = listOf(
                    SplitParticipantEntity(1L, 10L, "You", 500.0, hasPaid = false, isCurrentUser = true),
                    SplitParticipantEntity(2L, 10L, "Alex", 500.0, hasPaid = false, isCurrentUser = false)
                )
            ),
            SplitBillWithParticipants(
                bill = bill2,
                participants = listOf(
                    SplitParticipantEntity(3L, 11L, "You", 100.0, hasPaid = true, isCurrentUser = true),
                    SplitParticipantEntity(4L, 11L, "Alex", 100.0, hasPaid = false, isCurrentUser = false),
                    SplitParticipantEntity(5L, 11L, "Bea", 100.0, hasPaid = false, isCurrentUser = false)
                )
            ),
            SplitBillWithParticipants(
                bill = bill3,
                participants = listOf(
                    SplitParticipantEntity(6L, 12L, "Jeysi", 120.0, hasPaid = false, isCurrentUser = true),
                    SplitParticipantEntity(7L, 12L, "Alex", 120.0, hasPaid = true, isCurrentUser = false)
                )
            )
        )

        val summary = SplitBillMath.summarizeCurrentUserShares(bills)
        assertEquals(620.0, summary.pendingAmount, 0.001)
        assertEquals(100.0, summary.paidAmount, 0.001)
        assertEquals(1, summary.paidSharesCount)
        assertEquals(3, summary.totalSharesCount)
        assertEquals(listOf("Dinner", "Grab"), summary.pendingShares.map { it.bill.title })
        assertEquals(listOf(500.0, 120.0), summary.pendingShares.map { it.participant.amountOwed })
    }

    @Test
    fun defaultParticipantNames_sanitizesAndResolvesCleanly() {
        assertEquals(emptyList<String>(), SplitBillMath.sanitizeDefaultParticipantNames(emptyList()))
        assertEquals(emptyList<String>(), SplitBillMath.sanitizeDefaultParticipantNames(listOf("You", "  ")))
        assertEquals(listOf("Jeysi"), SplitBillMath.sanitizeDefaultParticipantNames(listOf("  Jeysi  ", "")))
        assertEquals(
            listOf("You", "Alex", "Bea"),
            SplitBillMath.sanitizeDefaultParticipantNames(listOf("", " Alex ", "", "Bea"))
        )
        assertEquals(
            listOf("Jeysi", "Alex", "Person 3"),
            SplitBillMath.resolveDefaultParticipantNames(listOf("Jeysi", "Alex"), personCount = 3)
        )
        assertEquals(
            listOf("You", "Person 2"),
            SplitBillMath.resolveDefaultParticipantNames(emptyList(), personCount = 2)
        )
    }
}

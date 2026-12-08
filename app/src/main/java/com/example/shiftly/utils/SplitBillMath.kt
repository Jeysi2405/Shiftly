package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import com.example.shiftly.data.local.SplitBillWithParticipants
import kotlin.math.roundToLong

@Immutable
data class SplitSummaryMetrics(
    val pendingFriendsAmount: Double = 0.0,
    val collectedFriendsAmount: Double = 0.0,
    val paidFriendsCount: Int = 0,
    val totalFriendsCount: Int = 0,
    val pendingBillCount: Int = 0
)

@Immutable
data class SplitAllParticipantsSummary(
    val pendingAmount: Double = 0.0,
    val collectedAmount: Double = 0.0,
    val paidParticipantsCount: Int = 0,
    val totalParticipantsCount: Int = 0,
    val activeSplitBillCount: Int = 0
)

object SplitBillMath {
    /**
     * Distributes [totalAmount] across [personCount] shares using exact integer-cent
     * division so the sum of all shares strictly equals [totalAmount] rounded to cents.
     * Any remainder cents (+0.01) are distributed one per share starting from index 0.
     */
    fun distributeEqualShares(totalAmount: Double, personCount: Int): List<Double> {
        if (personCount <= 0) return emptyList()
        if (totalAmount <= 0.0) return List(personCount) { 0.0 }

        val totalCents = (totalAmount * 100.0).roundToLong().coerceAtLeast(0L)
        val baseCents = totalCents / personCount
        val remainder = (totalCents % personCount).toInt()

        return List(personCount) { index ->
            val cents = baseCents + if (index < remainder) 1L else 0L
            cents / 100.0
        }
    }

    /**
     * Summarizes amounts owed by and collected from friends (participants where `!isCurrentUser`).
     */
    fun summarizeFriendsOwed(bills: List<SplitBillWithParticipants>): SplitSummaryMetrics {
        val friendParticipants = bills.flatMap { billWithParts ->
            billWithParts.participants.filter { !it.isCurrentUser }
        }
        val collected = friendParticipants.filter { it.hasPaid }.sumOf { it.amountOwed }
        val pending = friendParticipants.filter { !it.hasPaid }.sumOf { it.amountOwed }
        val paidCount = friendParticipants.count { it.hasPaid }
        val pendingBillCount = bills.count { billWithParts ->
            billWithParts.participants.any { !it.isCurrentUser && !it.hasPaid }
        }

        return SplitSummaryMetrics(
            pendingFriendsAmount = pending,
            collectedFriendsAmount = collected,
            paidFriendsCount = paidCount,
            totalFriendsCount = friendParticipants.size,
            pendingBillCount = pendingBillCount
        )
    }

    /**
     * Summarizes unpaid and paid shares across ALL participants (including the current user),
     * and counts how many split bills still have at least one unpaid participant.
     */
    fun summarizeAllParticipants(bills: List<SplitBillWithParticipants>): SplitAllParticipantsSummary {
        val allParticipants = bills.flatMap { it.participants }
        val collected = allParticipants.filter { it.hasPaid }.sumOf { it.amountOwed }
        val pending = allParticipants.filter { !it.hasPaid }.sumOf { it.amountOwed }
        val paidCount = allParticipants.count { it.hasPaid }
        val activeBillCount = bills.count { billWithParts ->
            billWithParts.participants.any { !it.hasPaid }
        }

        return SplitAllParticipantsSummary(
            pendingAmount = pending,
            collectedAmount = collected,
            paidParticipantsCount = paidCount,
            totalParticipantsCount = allParticipants.size,
            activeSplitBillCount = activeBillCount
        )
    }
}

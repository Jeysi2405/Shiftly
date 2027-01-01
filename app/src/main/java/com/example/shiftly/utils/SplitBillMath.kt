package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.SplitParticipantEntity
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

@Immutable
data class SplitMyPendingShare(
    val bill: SplitBillEntity,
    val participant: SplitParticipantEntity
)

@Immutable
data class SplitCurrentUserSummary(
    val pendingAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val paidSharesCount: Int = 0,
    val totalSharesCount: Int = 0,
    val pendingShares: List<SplitMyPendingShare> = emptyList()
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

    /**
     * Summarizes only the current user's shares (`participant.isCurrentUser`).
     * Lists only unpaid shares belonging to the current user in the order of [bills].
     */
    fun summarizeCurrentUserShares(bills: List<SplitBillWithParticipants>): SplitCurrentUserSummary {
        var pendingAmount = 0.0
        var paidAmount = 0.0
        var paidCount = 0
        var totalCount = 0
        val pendingShares = mutableListOf<SplitMyPendingShare>()

        bills.forEach { billWithParts ->
            billWithParts.participants
                .filter { it.isCurrentUser }
                .forEach { myPart ->
                    totalCount++
                    if (myPart.hasPaid) {
                        paidCount++
                        paidAmount += myPart.amountOwed
                    } else {
                        pendingAmount += myPart.amountOwed
                        pendingShares.add(SplitMyPendingShare(bill = billWithParts.bill, participant = myPart))
                    }
                }
        }

        return SplitCurrentUserSummary(
            pendingAmount = pendingAmount,
            paidAmount = paidAmount,
            paidSharesCount = paidCount,
            totalSharesCount = totalCount,
            pendingShares = pendingShares
        )
    }

    /**
     * Normalizes saved permanent Split Bill participant names:
     * - Index 0 represents the current user (defaults to "You" when blank if other names exist).
     * - Subsequent blank entries are omitted.
     * - Returns an empty list if no custom name (other than default "You") is configured.
     * - Caps at 20 participants and 40 characters per name.
     */
    fun sanitizeDefaultParticipantNames(rawNames: List<String>): List<String> {
        if (rawNames.isEmpty()) return emptyList()
        val firstCleaned = rawNames.first().trim().replace(Regex("\\s+"), " ").take(40)
        val othersCleaned = rawNames.drop(1)
            .map { it.trim().replace(Regex("\\s+"), " ").take(40) }
            .filter { it.isNotEmpty() }
            .take(19)
        if (othersCleaned.isEmpty()) {
            return if (firstCleaned.isEmpty() || firstCleaned.equals("You", ignoreCase = true)) {
                emptyList()
            } else {
                listOf(firstCleaned)
            }
        }
        val resolvedFirst = firstCleaned.ifEmpty { "You" }
        return listOf(resolvedFirst) + othersCleaned
    }

    /**
     * Resolves [personCount] participant names using saved permanent names first,
     * falling back to "You" (index 0) and "Person N" for remaining slots.
     */
    fun resolveDefaultParticipantNames(savedNames: List<String>, personCount: Int): List<String> {
        val safeCount = personCount.coerceAtLeast(0)
        val sanitized = sanitizeDefaultParticipantNames(savedNames)
        return List(safeCount) { index ->
            sanitized.getOrNull(index)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: if (index == 0) "You" else "Person ${index + 1}"
        }
    }
}

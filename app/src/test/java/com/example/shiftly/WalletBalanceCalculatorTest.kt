package com.example.shiftly

import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.WalletEntity
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.utils.WalletBalanceCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class WalletBalanceCalculatorTest {

    @Test
    fun compute_unifiesExpensesLoanPaymentsAndTransfersAcrossWalletsAndCards() {
        val wallets = listOf(
            WalletEntity(id = 1, name = "Cash In Hand", initialBalance = 5_000.0, isDefault = true),
            WalletEntity(id = 2, name = "GCash", initialBalance = 2_000.0, isDefault = false)
        )
        val cards = listOf(
            BankCardEntity(id = 10, bankName = "BDO", balance = 10_000.0, last4 = "4321")
        )
        val expenses = listOf(
            // Legacy "Cash" name must deduct from Cash In Hand
            ExpenseEntity(id = 1, title = "Lunch", amount = 250.0, category = "Food", dateEpochDay = 20500L, walletName = "Cash"),
            ExpenseEntity(id = 2, title = "Groceries", amount = 1_500.0, category = "Food", dateEpochDay = 20500L, walletName = "BDO")
        )
        val loanPayments = listOf(
            LoanPaymentEntity(id = 1, loanId = 1, monthNumber = 1, amountPaid = 500.0, datePaidMillis = 1_000L, walletName = "Cash In Hand"),
            LoanPaymentEntity(id = 2, loanId = 1, monthNumber = 2, amountPaid = 1_000.0, datePaidMillis = 2_000L, walletName = "BDO")
        )
        val transfers = listOf(
            WalletTransferEntity(id = 1, fromWallet = "BDO", toWallet = "GCash", amount = 1_200.0, dateEpochDay = 20500L),
            WalletTransferEntity(id = 2, fromWallet = "GCash", toWallet = "Cash", amount = 300.0, dateEpochDay = 20500L)
        )

        val summary = WalletBalanceCalculator.compute(
            wallets = wallets,
            bankCards = cards,
            expenses = expenses,
            loanPayments = loanPayments,
            transfers = transfers
        )

        assertEquals(3, summary.accounts.size)

        val cash = summary.accounts[0]
        assertEquals("Cash on hand", cash.displayName)
        // 5000 + 300 transfer in - 250 expense - 500 loan = 4550
        assertEquals(4_550.0, cash.currentBalance, 0.001)

        val gcash = summary.accounts[1]
        // 2000 + 1200 in - 300 out = 2900
        assertEquals(2_900.0, gcash.currentBalance, 0.001)

        val bdo = summary.accounts[2]
        // 10000 - 1500 expense - 1000 loan - 1200 out = 6300
        assertEquals(6_300.0, bdo.currentBalance, 0.001)
        assertEquals(6_300.0, summary.cardBalancesById[10L] ?: -1.0, 0.001)

        // Total balance = 4550 + 2900 + 6300 = 13750
        assertEquals(13_750.0, summary.totalBalance, 0.001)
    }

    @Test
    fun startingBalanceForTargetCurrent_landsOnExactTypedBalance() {
        // Suppose BDO started at 10,000 and had -3,700 net activity (current = 6,300).
        // User edits balance to 12,000 -> starting balance becomes 15,700 so 15,700 - 3,700 = 12,000.
        val adjustedStart = WalletBalanceCalculator.startingBalanceForTargetCurrent(
            targetCurrentBalance = 12_000.0,
            netActivityDelta = -3_700.0
        )
        assertEquals(15_700.0, adjustedStart, 0.001)
        assertEquals(12_000.0, adjustedStart + (-3_700.0), 0.001)
    }

    @Test
    fun compute_deduplicatesMatchingCardNamesDeterministically() {
        val wallets = listOf(
            WalletEntity(id = 1, name = "BDO", initialBalance = 1_000.0, isDefault = false)
        )
        val cards = listOf(
            BankCardEntity(id = 2, bankName = "BDO", balance = 5_000.0, last4 = "1111"),
            BankCardEntity(id = 3, bankName = "BDO", balance = 3_000.0, last4 = "1111")
        )

        val summary = WalletBalanceCalculator.compute(
            wallets = wallets,
            bankCards = cards,
            expenses = emptyList(),
            loanPayments = emptyList(),
            transfers = emptyList()
        )

        assertEquals(listOf("BDO", "BDO ××1111", "BDO ××1111 #3"), summary.accounts.map { it.key })
    }
}

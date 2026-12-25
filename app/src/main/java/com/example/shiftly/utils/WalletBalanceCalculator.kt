package com.example.shiftly.utils

import androidx.compose.runtime.Immutable
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.WalletEntity
import com.example.shiftly.data.local.WalletTransferEntity
import java.util.Locale

@Immutable
data class ComputedWalletAccount(
    val key: String,
    val displayName: String,
    val startingBalance: Double,
    val currentBalance: Double,
    val expensesTotal: Double = 0.0,
    val loanPaymentsTotal: Double = 0.0,
    val transfersIn: Double = 0.0,
    val transfersOut: Double = 0.0,
    val isCashInHand: Boolean = false,
    val wallet: WalletEntity? = null,
    val bankCard: BankCardEntity? = null
) {
    val isCard: Boolean get() = bankCard != null
    val netActivityDelta: Double get() = transfersIn - expensesTotal - loanPaymentsTotal - transfersOut
}

@Immutable
data class ComputedWalletSummary(
    val accounts: List<ComputedWalletAccount> = emptyList(),
    val totalBalance: Double = 0.0,
    val cardBalancesById: Map<Long, Double> = emptyMap()
)

/**
 * Single source of truth for wallet and bank card live balances across Home, Tools,
 * Wallets, and all wallet pickers.
 */
object WalletBalanceCalculator {

    const val DEFAULT_CASH_WALLET_KEY = "Cash In Hand"
    const val DEFAULT_CASH_DISPLAY_NAME = "Cash on hand"

    fun isCashInHandName(name: String): Boolean {
        val clean = name.trim()
        return clean.isEmpty() ||
            clean.equals(DEFAULT_CASH_WALLET_KEY, ignoreCase = true) ||
            clean.equals("Cash", ignoreCase = true) ||
            clean.equals(DEFAULT_CASH_DISPLAY_NAME, ignoreCase = true)
    }

    fun isCashInHandWallet(wallet: WalletEntity): Boolean =
        wallet.isDefault || isCashInHandName(wallet.name)

    fun matchesAccountKey(recordedName: String, accountKey: String, isCashInHand: Boolean): Boolean {
        val clean = recordedName.trim()
        if (clean.equals(accountKey, ignoreCase = true)) return true
        if (clean.replace('•', '×').equals(accountKey.replace('•', '×'), ignoreCase = true)) return true
        return isCashInHand && isCashInHandName(clean)
    }

    fun displayWalletLabel(recordedName: String): String {
        val clean = recordedName.trim()
        return if (isCashInHandName(clean)) DEFAULT_CASH_DISPLAY_NAME else clean
    }

    fun compute(
        wallets: List<WalletEntity>,
        bankCards: List<BankCardEntity>,
        expenses: List<ExpenseEntity>,
        loanPayments: List<LoanPaymentEntity>,
        transfers: List<WalletTransferEntity>
    ): ComputedWalletSummary {
        fun buildAccount(
            key: String,
            displayName: String,
            startingBalance: Double,
            isCashInHand: Boolean,
            wallet: WalletEntity? = null,
            bankCard: BankCardEntity? = null
        ): ComputedWalletAccount {
            val safeStart = if (startingBalance.isFinite()) startingBalance else 0.0
            val expOut = expenses
                .filter { matchesAccountKey(it.walletName, key, isCashInHand) }
                .sumOf { it.amount.takeIf { v -> v.isFinite() }?.coerceAtLeast(0.0) ?: 0.0 }
            val loanOut = loanPayments
                .filter { matchesAccountKey(it.walletName, key, isCashInHand) }
                .sumOf { it.amountPaid.takeIf { v -> v.isFinite() }?.coerceAtLeast(0.0) ?: 0.0 }
            val txIn = transfers
                .filter { matchesAccountKey(it.toWallet, key, isCashInHand) }
                .sumOf { it.amount.takeIf { v -> v.isFinite() }?.coerceAtLeast(0.0) ?: 0.0 }
            val txOut = transfers
                .filter { matchesAccountKey(it.fromWallet, key, isCashInHand) }
                .sumOf { it.amount.takeIf { v -> v.isFinite() }?.coerceAtLeast(0.0) ?: 0.0 }

            return ComputedWalletAccount(
                key = key,
                displayName = displayName,
                startingBalance = safeStart,
                currentBalance = safeStart + txIn - expOut - loanOut - txOut,
                expensesTotal = expOut,
                loanPaymentsTotal = loanOut,
                transfersIn = txIn,
                transfersOut = txOut,
                isCashInHand = isCashInHand,
                wallet = wallet,
                bankCard = bankCard
            )
        }

        val accounts = mutableListOf<ComputedWalletAccount>()
        val usedKeys = mutableSetOf<String>()

        if (wallets.isEmpty()) {
            accounts.add(
                buildAccount(
                    key = DEFAULT_CASH_WALLET_KEY,
                    displayName = DEFAULT_CASH_DISPLAY_NAME,
                    startingBalance = 0.0,
                    isCashInHand = true
                )
            )
            usedKeys.add(DEFAULT_CASH_WALLET_KEY.lowercase(Locale.ROOT))
        } else {
            wallets.forEach { wallet ->
                val key = wallet.name.trim().ifBlank { DEFAULT_CASH_WALLET_KEY }
                val isCash = isCashInHandWallet(wallet)
                accounts.add(
                    buildAccount(
                        key = key,
                        displayName = if (isCash) DEFAULT_CASH_DISPLAY_NAME else key,
                        startingBalance = wallet.initialBalance,
                        isCashInHand = isCash,
                        wallet = wallet
                    )
                )
                usedKeys.add(key.lowercase(Locale.ROOT))
            }
        }

        val cardBalances = LinkedHashMap<Long, Double>(bankCards.size)
        bankCards.forEach { card ->
            val baseName = card.bankName.trim().ifBlank { "Bank Card" }
            val last4 = card.last4.trim().takeLast(4)
            val candidateKey = if (usedKeys.contains(baseName.lowercase(Locale.ROOT)) && last4.isNotEmpty()) {
                "$baseName ××$last4"
            } else {
                baseName
            }
            val finalKey = if (usedKeys.contains(candidateKey.lowercase(Locale.ROOT))) {
                "$candidateKey #${card.id}"
            } else {
                candidateKey
            }
            usedKeys.add(finalKey.lowercase(Locale.ROOT))
            val computed = buildAccount(
                key = finalKey,
                displayName = baseName,
                startingBalance = card.balance,
                isCashInHand = false,
                bankCard = card
            )
            accounts.add(computed)
            cardBalances[card.id] = computed.currentBalance
        }

        return ComputedWalletSummary(
            accounts = accounts,
            totalBalance = accounts.sumOf { it.currentBalance },
            cardBalancesById = cardBalances
        )
    }

    /**
     * Converts a user-entered target current balance back to the stored starting balance so
     * editing a wallet or bank card's balance lands on the exact amount typed.
     */
    fun startingBalanceForTargetCurrent(
        targetCurrentBalance: Double,
        netActivityDelta: Double
    ): Double {
        val safeTarget = if (targetCurrentBalance.isFinite()) targetCurrentBalance else 0.0
        val safeDelta = if (netActivityDelta.isFinite()) netActivityDelta else 0.0
        return safeTarget - safeDelta
    }
}

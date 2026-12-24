package com.example.shiftly.data.local

import androidx.compose.runtime.Immutable
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Immutable
@Entity(
    tableName = "shifts",
    indices = [Index(value = ["dateEpochDay"])]
)
data class ShiftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val timeInMillis: Long,
    val timeOutMillis: Long,
    val durationMinutes: Int,
    val lockedHourlyRate: Double,
    val totalEarned: Double,
    val overtimeNote: String = "",
    val dayType: String = "ORDINARY",
    val workdayCost: Double = 0.0,
    val breakMinutes: Int = 0
)

@Immutable
@Entity(
    tableName = "expenses",
    indices = [Index(value = ["linkedRecurringBillId"])]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val dateEpochDay: Long,
    val receiptImagePath: String? = null,
    val linkedSplitBillId: Long? = null,
    val createdAtMillis: Long = 0L,
    val linkedSavingsDepositId: Long? = null,
    val linkedRecurringBillId: Long? = null,
    val recurringOccurrenceEpochDay: Long? = null,
    val walletName: String = "Cash"
)

@Immutable
@Entity(tableName = "split_bills")
data class SplitBillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val totalAmount: Double,
    val personCount: Int,
    val perPersonAmount: Double,
    val dateEpochDay: Long,
    val isLoggedToExpense: Boolean = false
)

@Immutable
@Entity(
    tableName = "split_participants",
    foreignKeys = [
        ForeignKey(
            entity = SplitBillEntity::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["billId"])]
)
data class SplitParticipantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long,
    val personLabel: String,
    val amountOwed: Double,
    val hasPaid: Boolean = false,
    val isCurrentUser: Boolean = false
)

data class SplitBillWithParticipants(
    @Embedded val bill: SplitBillEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "billId"
    )
    val participants: List<SplitParticipantEntity>
)

@Immutable
@Entity(tableName = "recurring_bills")
data class RecurringBillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val dueDayOfMonth: Int = 1,
    val note: String = "",
    val lastPaidMonthKey: String = "",
    val createdAtMillis: Long = 0L
)

@Immutable
@Entity(
    tableName = "wallets",
    indices = [Index(value = ["name"], unique = true)]
)
data class WalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val initialBalance: Double = 0.0,
    val isDefault: Boolean = false
)

@Immutable
@Entity(tableName = "wallet_transfers")
data class WalletTransferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromWallet: String,
    val toWallet: String,
    val amount: Double,
    val dateEpochDay: Long,
    val note: String = ""
)

@Immutable
@Entity(tableName = "bank_cards")
data class BankCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bankName: String,
    val balance: Double = 0.0,
    val cardholderName: String = "",
    val last4: String = "",
    val colorTheme: String = "NAVY",
    val encryptedCardNumber: String = "",
    val encryptedCvv: String = "",
    val encryptedValidThru: String = "",
    val createdAtMillis: Long = 0L,
    val styleMode: String = "GRADIENT",
    val primaryColorHex: String = "",
    val secondaryColorHex: String = "",
    val gradientDirection: String = "DIAGONAL",
    val cardFinish: String = "MATTE",
    val textColorMode: String = "AUTO"
)

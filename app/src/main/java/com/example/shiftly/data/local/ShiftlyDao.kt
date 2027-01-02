package com.example.shiftly.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts ORDER BY dateEpochDay DESC, timeInMillis DESC")
    fun getAllShifts(): Flow<List<ShiftEntity>>

    @Query("SELECT * FROM shifts ORDER BY dateEpochDay DESC, timeInMillis DESC")
    suspend fun getAllShiftsOnce(): List<ShiftEntity>

    @Query("SELECT * FROM shifts WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getShiftByDateOnce(dateEpochDay: Long): ShiftEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertShift(shift: ShiftEntity): Long

    @Update
    suspend fun updateShift(shift: ShiftEntity)

    @Delete
    suspend fun deleteShift(shift: ShiftEntity)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY dateEpochDay DESC, id DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY dateEpochDay DESC, id DESC")
    suspend fun getAllExpensesOnce(): List<ExpenseEntity>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getExpenseByIdOnce(id: Long): ExpenseEntity?

    @Query("SELECT * FROM expenses WHERE linkedSplitBillId = :billId")
    suspend fun getExpensesByLinkedSplitBillIdOnce(billId: Long): List<ExpenseEntity>

    @Query("SELECT receiptImagePath FROM expenses WHERE receiptImagePath IS NOT NULL")
    suspend fun getAllReferencedReceiptPathsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE linkedSplitBillId = :billId")
    suspend fun deleteExpensesByLinkedSplitBillId(billId: Long)

    @Query("UPDATE expenses SET linkedSplitBillId = NULL WHERE linkedSplitBillId = :billId")
    suspend fun unlinkExpensesBySplitBillId(billId: Long)

    @Query("UPDATE expenses SET category = :newCategory WHERE LOWER(category) = LOWER(:oldCategory)")
    suspend fun renameExpenseCategory(oldCategory: String, newCategory: String)
}

@Dao
interface SplitBillDao {
    @Transaction
    @Query("SELECT * FROM split_bills ORDER BY dateEpochDay DESC, id DESC")
    fun getAllBillsWithParticipants(): Flow<List<SplitBillWithParticipants>>

    @Transaction
    @Query("SELECT * FROM split_bills ORDER BY dateEpochDay DESC, id DESC")
    suspend fun getAllBillsWithParticipantsOnce(): List<SplitBillWithParticipants>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: SplitBillEntity): Long

    @Update
    suspend fun updateBill(bill: SplitBillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipants(participants: List<SplitParticipantEntity>)

    @Query("DELETE FROM split_participants WHERE billId = :billId")
    suspend fun deleteParticipantsForBill(billId: Long)

    @Query("UPDATE split_participants SET hasPaid = :hasPaid WHERE id = :participantId")
    suspend fun updateParticipantPaidStatus(participantId: Long, hasPaid: Boolean)

    @Query("UPDATE split_participants SET personLabel = :personLabel WHERE id = :participantId")
    suspend fun updateParticipantLabel(participantId: Long, personLabel: String)

    @Query("UPDATE split_bills SET isLoggedToExpense = :isLogged WHERE id = :billId")
    suspend fun setBillLoggedToExpense(billId: Long, isLogged: Boolean)

    @Delete
    suspend fun deleteBill(bill: SplitBillEntity)
}

@Dao
interface RecurringBillDao {
    @Query("SELECT * FROM recurring_bills ORDER BY dueDayOfMonth ASC, id DESC")
    fun getAllRecurringBills(): Flow<List<RecurringBillEntity>>

    @Query("SELECT * FROM recurring_bills ORDER BY dueDayOfMonth ASC, id DESC")
    suspend fun getAllRecurringBillsOnce(): List<RecurringBillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringBill(bill: RecurringBillEntity): Long

    @Update
    suspend fun updateRecurringBill(bill: RecurringBillEntity)

    @Delete
    suspend fun deleteRecurringBill(bill: RecurringBillEntity)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallets ORDER BY isDefault DESC, id ASC")
    fun getAllWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets ORDER BY isDefault DESC, id ASC")
    suspend fun getAllWalletsOnce(): List<WalletEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWallet(wallet: WalletEntity): Long

    @Update
    suspend fun updateWallet(wallet: WalletEntity)

    @Delete
    suspend fun deleteWallet(wallet: WalletEntity)

    @Query("SELECT * FROM wallet_transfers ORDER BY dateEpochDay DESC, id DESC")
    fun getAllTransfers(): Flow<List<WalletTransferEntity>>

    @Query("SELECT * FROM wallet_transfers ORDER BY dateEpochDay DESC, id DESC")
    suspend fun getAllTransfersOnce(): List<WalletTransferEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransfer(transfer: WalletTransferEntity): Long

    @Delete
    suspend fun deleteTransfer(transfer: WalletTransferEntity)
}

@Dao
interface BankCardDao {
    @Query("SELECT * FROM bank_cards ORDER BY id ASC")
    fun getAllBankCards(): Flow<List<BankCardEntity>>

    @Query("SELECT * FROM bank_cards ORDER BY id ASC")
    suspend fun getAllBankCardsOnce(): List<BankCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankCard(card: BankCardEntity): Long

    @Update
    suspend fun updateBankCard(card: BankCardEntity)

    @Delete
    suspend fun deleteBankCard(card: BankCardEntity)
}

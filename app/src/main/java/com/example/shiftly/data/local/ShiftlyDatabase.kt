package com.example.shiftly.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ShiftEntity::class,
        ExpenseEntity::class,
        SplitBillEntity::class,
        SplitParticipantEntity::class,
        InstallmentLoanEntity::class,
        LoanPaymentEntity::class,
        RecurringBillEntity::class,
        WalletEntity::class,
        WalletTransferEntity::class,
        BankCardEntity::class
    ],
    version = 16,
    exportSchema = true
)
abstract class ShiftlyDatabase : RoomDatabase() {
    abstract fun shiftDao(): ShiftDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun splitBillDao(): SplitBillDao
    abstract fun installmentLoanDao(): InstallmentLoanDao
    abstract fun recurringBillDao(): RecurringBillDao
    abstract fun walletDao(): WalletDao
    abstract fun bankCardDao(): BankCardDao

    companion object {
        @Volatile
        private var INSTANCE: ShiftlyDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE shifts ADD COLUMN dayType TEXT NOT NULL DEFAULT 'ORDINARY'")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN createdAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE split_participants ADD COLUMN isCurrentUser INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "UPDATE split_participants SET isCurrentUser = 1 WHERE LOWER(TRIM(personLabel)) = 'you'"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS extra_incomes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        amount REAL NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        sourceRuleId TEXT,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN linkedSavingsDepositId INTEGER")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS savings_goals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        targetAmount REAL NOT NULL,
                        targetDateEpochDay INTEGER NOT NULL,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS savings_deposits (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        goalId INTEGER NOT NULL,
                        amount REAL NOT NULL,
                        timestampMillis INTEGER NOT NULL,
                        note TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(goalId) REFERENCES savings_goals(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_savings_deposits_goalId ON savings_deposits(goalId)"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "DELETE FROM shifts WHERE id NOT IN (SELECT MAX(id) FROM shifts GROUP BY dateEpochDay)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_shifts_dateEpochDay ON shifts(dateEpochDay)"
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN linkedRecurringBillId INTEGER")
                db.execSQL("ALTER TABLE expenses ADD COLUMN recurringOccurrenceEpochDay INTEGER")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_expenses_linkedRecurringBillId ON expenses(linkedRecurringBillId)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recurring_bills (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        amount REAL NOT NULL,
                        category TEXT NOT NULL,
                        frequency TEXT NOT NULL,
                        dueEpochDay INTEGER NOT NULL,
                        dueHour INTEGER NOT NULL DEFAULT 9,
                        dueMinute INTEGER NOT NULL DEFAULT 0,
                        isEnabled INTEGER NOT NULL DEFAULT 1,
                        lastExecutedEpochDay INTEGER NOT NULL DEFAULT 0,
                        lastExecutedAtMillis INTEGER NOT NULL DEFAULT 0,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS allowance_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        amount REAL NOT NULL,
                        source TEXT NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        cutoffKey TEXT,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_allowance_entries_cutoffKey ON allowance_entries(cutoffKey)"
                )
            }
        }

        /**
         * Adds the Installment Loans tables. Purely additive: every existing table and row is left
         * untouched, so upgrading from v3.0.0 / v3.2.0 never loses data.
         */
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS installment_loans (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        gadgetName TEXT NOT NULL,
                        cashPrice REAL NOT NULL,
                        downpayment REAL NOT NULL,
                        installmentPerMonth REAL NOT NULL,
                        termsInMonths INTEGER NOT NULL,
                        paidMonths INTEGER NOT NULL,
                        startDateMillis INTEGER NOT NULL,
                        monthlyDueDay INTEGER NOT NULL,
                        firstDueDateMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS loan_payments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        loanId INTEGER NOT NULL,
                        monthNumber INTEGER NOT NULL,
                        amountPaid REAL NOT NULL,
                        datePaidMillis INTEGER NOT NULL,
                        FOREIGN KEY(loanId) REFERENCES installment_loans(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_loan_payments_loanId ON loan_payments(loanId)"
                )
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE installment_loans ADD COLUMN interestRatePercent REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE installment_loans ADD COLUMN isMonthlyInterestRate INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS extra_incomes")
                db.execSQL("DROP TABLE IF EXISTS recurring_bills")
                db.execSQL("DROP TABLE IF EXISTS allowance_entries")
                db.execSQL("DROP TABLE IF EXISTS savings_deposits")
                db.execSQL("DROP TABLE IF EXISTS savings_goals")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE installment_loans ADD COLUMN note TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recurring_bills (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        amount REAL NOT NULL,
                        category TEXT NOT NULL,
                        dueDayOfMonth INTEGER NOT NULL DEFAULT 1,
                        note TEXT NOT NULL DEFAULT '',
                        lastPaidMonthKey TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE shifts ADD COLUMN workdayCost REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE expenses ADD COLUMN walletName TEXT NOT NULL DEFAULT 'Cash'")
                db.execSQL("ALTER TABLE loan_payments ADD COLUMN walletName TEXT NOT NULL DEFAULT 'Cash'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wallets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        initialBalance REAL NOT NULL DEFAULT 0.0,
                        isDefault INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_wallets_name ON wallets(name)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wallet_transfers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fromWallet TEXT NOT NULL,
                        toWallet TEXT NOT NULL,
                        amount REAL NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        note TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL("INSERT OR IGNORE INTO wallets (name, initialBalance, isDefault) VALUES ('Cash', 0.0, 1)")
                db.execSQL("INSERT OR IGNORE INTO wallets (name, initialBalance, isDefault) VALUES ('GCash', 0.0, 0)")
                db.execSQL("INSERT OR IGNORE INTO wallets (name, initialBalance, isDefault) VALUES ('Maya', 0.0, 0)")
                db.execSQL("INSERT OR IGNORE INTO wallets (name, initialBalance, isDefault) VALUES ('Bank', 0.0, 0)")
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bank_cards (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        bankName TEXT NOT NULL,
                        balance REAL NOT NULL DEFAULT 0.0,
                        cardholderName TEXT NOT NULL DEFAULT '',
                        last4 TEXT NOT NULL DEFAULT '',
                        colorTheme TEXT NOT NULL DEFAULT 'NAVY',
                        encryptedCardNumber TEXT NOT NULL DEFAULT '',
                        encryptedCvv TEXT NOT NULL DEFAULT '',
                        encryptedValidThru TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bank_cards ADD COLUMN styleMode TEXT NOT NULL DEFAULT 'GRADIENT'")
                db.execSQL("ALTER TABLE bank_cards ADD COLUMN primaryColorHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE bank_cards ADD COLUMN secondaryColorHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE bank_cards ADD COLUMN gradientDirection TEXT NOT NULL DEFAULT 'DIAGONAL'")
                db.execSQL("ALTER TABLE bank_cards ADD COLUMN cardFinish TEXT NOT NULL DEFAULT 'MATTE'")
                db.execSQL("ALTER TABLE bank_cards ADD COLUMN textColorMode TEXT NOT NULL DEFAULT 'AUTO'")
            }
        }

        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS shifts_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        timeInMillis INTEGER NOT NULL,
                        timeOutMillis INTEGER NOT NULL,
                        durationMinutes INTEGER NOT NULL,
                        lockedHourlyRate REAL NOT NULL,
                        totalEarned REAL NOT NULL,
                        overtimeNote TEXT NOT NULL,
                        dayType TEXT NOT NULL,
                        workdayCost REAL NOT NULL DEFAULT 0.0,
                        breakMinutes INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO shifts_new (
                        id, dateEpochDay, timeInMillis, timeOutMillis, durationMinutes,
                        lockedHourlyRate, totalEarned, overtimeNote, dayType, workdayCost, breakMinutes
                    )
                    SELECT
                        id, dateEpochDay, timeInMillis, timeOutMillis, durationMinutes,
                        lockedHourlyRate, totalEarned, overtimeNote, dayType, workdayCost, 0
                    FROM shifts
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE shifts")
                db.execSQL("ALTER TABLE shifts_new RENAME TO shifts")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_shifts_dateEpochDay ON shifts(dateEpochDay)")
            }
        }

        fun getInstance(context: Context): ShiftlyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ShiftlyDatabase::class.java,
                    "shiftly_offline.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12,
                        MIGRATION_12_13,
                        MIGRATION_13_14,
                        MIGRATION_14_15,
                        MIGRATION_15_16
                    )
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

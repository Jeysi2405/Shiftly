package com.example.shiftly.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.CallSplit
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : Screen(
        route = "home",
        label = "Home",
        icon = Icons.Outlined.Home
    )

    data object Tools : Screen(
        route = "tools",
        label = "Tools",
        icon = Icons.Outlined.GridView
    )

    data object Duties : Screen(
        route = "duties",
        label = "Work Shift",
        icon = Icons.Outlined.Schedule
    )

    data object Expense : Screen(
        route = "expense",
        label = "Expense",
        icon = Icons.AutoMirrored.Outlined.ReceiptLong
    )

    data object RecentActivity : Screen(
        route = "recent_activity",
        label = "Recent Activity",
        icon = Icons.Outlined.History
    )

    data object SplitBill : Screen(
        route = "split_bill",
        label = "Split Bill",
        icon = Icons.AutoMirrored.Outlined.CallSplit
    )

    data object Profile : Screen(
        route = "profile",
        label = "Settings",
        icon = Icons.Outlined.Settings
    )

    data object ActiveLoans : Screen(
        route = "active_loans",
        label = "Active Loans",
        icon = Icons.Outlined.Savings
    )

    data object LoanDetail : Screen(
        route = "loan_detail/{loanId}",
        label = "Loan Detail",
        icon = Icons.Outlined.Savings
    ) {
        fun createRoute(loanId: Long) = "loan_detail/$loanId"
    }

    data object EditLoan : Screen(
        route = "edit_loan/{loanId}",
        label = "Edit Loan",
        icon = Icons.Outlined.Savings
    ) {
        fun createRoute(loanId: Long) = "edit_loan/$loanId"
    }

    data object RecurringBills : Screen(
        route = "recurring_bills",
        label = "Recurring Bills",
        icon = Icons.Outlined.EventRepeat
    )

    data object PayrollTracker : Screen(
        route = "payroll_tracker",
        label = "13th Month & Deductions",
        icon = Icons.AutoMirrored.Outlined.ReceiptLong
    )

    data object Wallets : Screen(
        route = "wallets",
        label = "Wallets",
        icon = Icons.Outlined.AccountBalanceWallet
    )

    data object Utang : Screen(
        route = "utang",
        label = "Utang",
        icon = Icons.Outlined.AccountBalanceWallet
    )

    companion object {
        val bottomNavItems: List<Screen> by lazy {
            listOf(Home, Tools)
        }
    }
}

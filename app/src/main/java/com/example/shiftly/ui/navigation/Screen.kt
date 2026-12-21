package com.example.shiftly.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.shiftly.ui.components.icons.PhosphorIcons

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector = icon
) {
    data object Home : Screen(
        route = "home",
        label = "Home",
        icon = PhosphorIcons.HomeInactive,
        activeIcon = PhosphorIcons.HomeActive
    )

    data object Tools : Screen(
        route = "tools",
        label = "Tools",
        icon = PhosphorIcons.ToolsInactive,
        activeIcon = PhosphorIcons.ToolsActive
    )

    data object Duties : Screen(
        route = "duties",
        label = "Work Shift",
        icon = PhosphorIcons.Schedule
    )

    data object Expense : Screen(
        route = "expense",
        label = "Expense",
        icon = PhosphorIcons.ReceiptLong
    )

    data object RecentActivity : Screen(
        route = "recent_activity",
        label = "Recent Activity",
        icon = PhosphorIcons.History
    )

    data object SplitBill : Screen(
        route = "split_bill",
        label = "Split Bill",
        icon = PhosphorIcons.CallSplit
    )

    data object Profile : Screen(
        route = "profile",
        label = "Settings",
        icon = PhosphorIcons.SettingsInactive,
        activeIcon = PhosphorIcons.SettingsActive
    )

    data object ActiveLoans : Screen(
        route = "active_loans",
        label = "Active Loans",
        icon = PhosphorIcons.Savings
    )

    data object LoanDetail : Screen(
        route = "loan_detail/{loanId}",
        label = "Loan Detail",
        icon = PhosphorIcons.Savings
    ) {
        fun createRoute(loanId: Long) = "loan_detail/$loanId"
    }

    data object EditLoan : Screen(
        route = "edit_loan/{loanId}",
        label = "Edit Loan",
        icon = PhosphorIcons.Savings
    ) {
        fun createRoute(loanId: Long) = "edit_loan/$loanId"
    }

    data object RecurringBills : Screen(
        route = "recurring_bills",
        label = "Recurring Bills",
        icon = PhosphorIcons.EventRepeat
    )

    data object PayrollTracker : Screen(
        route = "payroll_tracker",
        label = "13th Month & Deductions",
        icon = PhosphorIcons.ReceiptLong
    )

    data object Wallets : Screen(
        route = "wallets",
        label = "Wallets",
        icon = PhosphorIcons.AccountBalanceWallet
    )

    data object Utang : Screen(
        route = "utang",
        label = "Utang",
        icon = PhosphorIcons.AccountBalanceWallet
    )

    companion object {
        val bottomNavItems: List<Screen> by lazy {
            listOf(Home, Tools, Profile)
        }
    }
}

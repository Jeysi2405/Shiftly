package com.example.shiftly.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.shiftly.ui.components.icons.PhosphorIcons

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector = icon,
    val navLabel: String = label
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
        label = "Work shift",
        icon = PhosphorIcons.Schedule
    )

    data object Expense : Screen(
        route = "expense",
        label = "Expense",
        icon = PhosphorIcons.ReceiptLong
    )

    data object RecentActivity : Screen(
        route = "recent_activity",
        label = "Recent activity",
        icon = PhosphorIcons.History,
        activeIcon = PhosphorIcons.HistoryActive,
        navLabel = "Activity"
    )

    data object SplitBill : Screen(
        route = "split_bill",
        label = "Split bill",
        icon = PhosphorIcons.CallSplit
    )

    data object Profile : Screen(
        route = "profile",
        label = "Settings",
        icon = PhosphorIcons.SettingsInactive,
        activeIcon = PhosphorIcons.SettingsActive,
        navLabel = "Settings"
    )

    data object ActiveLoans : Screen(
        route = "active_loans",
        label = "Active loans",
        icon = PhosphorIcons.Savings
    )

    data object LoanDetail : Screen(
        route = "loan_detail/{loanId}",
        label = "Loan detail",
        icon = PhosphorIcons.Savings
    ) {
        fun createRoute(loanId: Long) = "loan_detail/$loanId"
    }

    data object EditLoan : Screen(
        route = "edit_loan/{loanId}",
        label = "Edit loan",
        icon = PhosphorIcons.Savings
    ) {
        fun createRoute(loanId: Long) = "edit_loan/$loanId"
    }

    data object RecurringBills : Screen(
        route = "recurring_bills",
        label = "Recurring bills",
        icon = PhosphorIcons.EventRepeat
    )

    data object PayrollTracker : Screen(
        route = "payroll_tracker",
        label = "13th month & deductions",
        icon = PhosphorIcons.ReceiptLong
    )

    data object Wallets : Screen(
        route = "wallets",
        label = "Wallets",
        icon = PhosphorIcons.AccountBalanceWallet
    )

    data object Utang : Screen(
        route = "utang",
        label = "IOU Tracker",
        icon = PhosphorIcons.AccountBalanceWallet
    )

    companion object {
        val bottomNavItems: List<Screen> by lazy {
            listOf(Home, RecentActivity, Tools, Profile)
        }
    }
}

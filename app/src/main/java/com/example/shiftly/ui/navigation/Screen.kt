package com.example.shiftly.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.shiftly.ui.components.icons.ShiftlyIcons

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector = icon
) {
    data object Home : Screen(
        route = "home",
        label = "Home",
        icon = ShiftlyIcons.HomeInactive,
        activeIcon = ShiftlyIcons.HomeActive
    )

    data object Tools : Screen(
        route = "tools",
        label = "Tools",
        icon = ShiftlyIcons.ToolsInactive,
        activeIcon = ShiftlyIcons.ToolsActive
    )

    data object Duties : Screen(
        route = "duties",
        label = "Work Shift",
        icon = ShiftlyIcons.Schedule
    )

    data object Expense : Screen(
        route = "expense",
        label = "Expense",
        icon = ShiftlyIcons.ReceiptLong
    )

    data object RecentActivity : Screen(
        route = "recent_activity",
        label = "Recent Activity",
        icon = ShiftlyIcons.History
    )

    data object SplitBill : Screen(
        route = "split_bill",
        label = "Split Bill",
        icon = ShiftlyIcons.CallSplit
    )

    data object Profile : Screen(
        route = "profile",
        label = "Settings",
        icon = ShiftlyIcons.SettingsInactive,
        activeIcon = ShiftlyIcons.SettingsActive
    )

    data object ActiveLoans : Screen(
        route = "active_loans",
        label = "Active Loans",
        icon = ShiftlyIcons.Savings
    )

    data object LoanDetail : Screen(
        route = "loan_detail/{loanId}",
        label = "Loan Detail",
        icon = ShiftlyIcons.Savings
    ) {
        fun createRoute(loanId: Long) = "loan_detail/$loanId"
    }

    data object EditLoan : Screen(
        route = "edit_loan/{loanId}",
        label = "Edit Loan",
        icon = ShiftlyIcons.Savings
    ) {
        fun createRoute(loanId: Long) = "edit_loan/$loanId"
    }

    data object RecurringBills : Screen(
        route = "recurring_bills",
        label = "Recurring Bills",
        icon = ShiftlyIcons.EventRepeat
    )

    data object PayrollTracker : Screen(
        route = "payroll_tracker",
        label = "13th Month & Deductions",
        icon = ShiftlyIcons.ReceiptLong
    )

    data object Wallets : Screen(
        route = "wallets",
        label = "Wallets",
        icon = ShiftlyIcons.AccountBalanceWallet
    )

    data object Utang : Screen(
        route = "utang",
        label = "Utang",
        icon = ShiftlyIcons.AccountBalanceWallet
    )

    companion object {
        val bottomNavItems: List<Screen> by lazy {
            listOf(Home, Tools, Profile)
        }
    }
}

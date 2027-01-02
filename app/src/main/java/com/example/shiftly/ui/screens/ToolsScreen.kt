package com.example.shiftly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyFrostedTabScreenHeader
import com.example.shiftly.ui.components.ShiftlyFrostedTabTopBarHeight
import com.example.shiftly.ui.components.ShiftlySectionHeader
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlySpacing
import com.example.shiftly.ui.theme.ShiftlyTheme
import java.time.LocalDate
import java.time.format.TextStyle
import com.example.shiftly.ui.components.icons.PhosphorIcons

@Composable
fun ToolsScreen(
    repository: ShiftlyRepository,
    onOpenExpense: () -> Unit,
    onOpenSplitBill: () -> Unit,
    onOpenDuties: () -> Unit = {},
    onOpenUtang: () -> Unit = {},
    onOpenLoans: () -> Unit = {},
    onOpenRecurringBills: () -> Unit = {},
    onOpenPayrollTracker: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onQuickAddExpense: () -> Unit = onOpenExpense,
    onToolFocusBounds: (Rect) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: ToolsViewModel = viewModel(factory = ToolsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val onOpenInstallmentLoans = remember(onOpenLoans) { { onOpenLoans() } }

    ToolsScreenContent(
        state = state,
        onOpenExpense = onOpenExpense,
        onOpenSplitBill = onOpenSplitBill,
        onOpenDuties = onOpenDuties,
        onOpenUtangTracker = onOpenUtang,
        onOpenInstallmentLoans = onOpenInstallmentLoans,
        onOpenRecurringBills = onOpenRecurringBills,
        onOpenPayrollTracker = onOpenPayrollTracker,
        onOpenWallets = onOpenWallets,
        onQuickAddExpense = onQuickAddExpense,
        onToolFocusBounds = onToolFocusBounds
    )
}

private data class ToolTileSpec(
    val key: String,
    val title: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconContainerColor: Color,
    val isActive: Boolean,
    val priority: Int,
    val primaryText: String,
    val maskedPrimaryText: String = primaryText,
    val secondaryText: String,
    val maskedSecondaryText: String = secondaryText,
    val primaryColor: Color,
    val secondaryColor: Color,
    val emptyHint: String,
    val needsAttention: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun ToolsScreenContent(
    state: ToolsUiState = ToolsUiState(),
    onOpenExpense: () -> Unit,
    onOpenSplitBill: () -> Unit,
    onOpenDuties: () -> Unit = {},
    onOpenUtangTracker: () -> Unit = {},
    onOpenInstallmentLoans: () -> Unit = {},
    onOpenRecurringBills: () -> Unit = {},
    onOpenPayrollTracker: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onQuickAddExpense: () -> Unit = onOpenExpense,
    onToolFocusBounds: (Rect) -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val locale = LocalConfiguration.current.locales[0]
    val monthShort = remember(locale) {
        LocalDate.now().month.getDisplayName(TextStyle.SHORT, locale)
    }
    val currency = state.currencySymbol
    val isHidden = state.balancesHidden
    val maskedAmount = "${currency.trim()} ••••"

    val hasExpenses = state.currentMonthExpensesTotal > 0.004 || state.currentMonthExpensesCount > 0
    val hasPendingSplit = state.pendingSplitAmount > 0.004 || state.pendingSplitBillCount > 0
    val hasUnpaidUtang = state.unpaidUtangCount > 0
    val hasActiveLoans = state.activeLoansCount > 0
    val hasRecurring = state.recurringBillsCount > 0
    val hasThirteenth = state.ytdThirteenthAccrued > 0.0005
    val hasCutoffShifts = state.currentCutoffDays > 0 || state.currentCutoffPay > 0.004
    val shortCutoffHours = remember(state.currentCutoffHours) {
        val h = state.currentCutoffHours
        if (h == h.toLong().toDouble()) "${h.toLong()}h" else String.format(java.util.Locale.US, "%.1fh", h)
    }
    val hasWallets = state.walletsCount > 0 || kotlin.math.abs(state.totalWalletBalance) > 0.004

    val loanNeedsAttention = state.overdueLoansCount > 0 || state.nextLoanDueLabel.startsWith("Due today") || state.nextLoanDueLabel.startsWith("Due tomorrow")
    val billNeedsAttention = state.overdueBillsCount > 0 || state.nextBillDueLabel.startsWith("Due today") || state.nextBillDueLabel.startsWith("Due tomorrow")

    val allTools = listOf(
        ToolTileSpec(
            key = "expenses",
            title = "Expenses",
            icon = PhosphorIcons.ReceiptLong,
            iconTint = colors.coralTextOnSurface,
            iconContainerColor = colors.coralContainer,
            isActive = hasExpenses,
            priority = 30,
            primaryText = formatHomeCurrency(currency, state.currentMonthExpensesTotal),
            maskedPrimaryText = maskedAmount,
            secondaryText = "$monthShort · ${state.currentMonthExpensesCount} ${if (state.currentMonthExpensesCount == 1) "entry" else "entries"}",
            primaryColor = colors.coralTextOnSurface,
            secondaryColor = colors.textSecondary,
            emptyHint = "Track daily spend",
            onClick = if (hasExpenses) onOpenExpense else onQuickAddExpense
        ),
        ToolTileSpec(
            key = "loans",
            title = "Loans",
            icon = PhosphorIcons.CreditCard,
            iconTint = if (state.overdueLoansCount > 0) colors.coralTextOnSurface else colors.nightDiffPurple,
            iconContainerColor = if (state.overdueLoansCount > 0) colors.coralContainer else colors.nightDiffPurple.copy(alpha = 0.13f),
            isActive = hasActiveLoans,
            priority = if (loanNeedsAttention) 5 else 25,
            primaryText = formatHomeCurrency(currency, state.activeLoansTotalRemaining),
            maskedPrimaryText = maskedAmount,
            secondaryText = state.nextLoanDueLabel.ifBlank { "${state.activeLoansCount} active" },
            primaryColor = colors.textPrimary,
            secondaryColor = if (state.overdueLoansCount > 0) colors.coralTextOnSurface else colors.textSecondary,
            emptyHint = "Installments & payoff",
            needsAttention = state.overdueLoansCount > 0,
            onClick = onOpenInstallmentLoans
        ),
        ToolTileSpec(
            key = "recurring",
            title = "Recurring bills",
            icon = PhosphorIcons.EventRepeat,
            iconTint = if (state.overdueBillsCount > 0) colors.coralTextOnSurface else colors.iosOrange,
            iconContainerColor = if (state.overdueBillsCount > 0) colors.coralContainer else colors.iosOrange.copy(alpha = 0.13f),
            isActive = hasRecurring,
            priority = if (billNeedsAttention) 4 else if (state.recurringBillsUnpaidCount > 0) 15 else 40,
            primaryText = if (state.recurringBillsUnpaidCount > 0) {
                formatHomeCurrency(currency, state.recurringBillsUnpaidTotal)
            } else {
                "All paid"
            },
            maskedPrimaryText = if (state.recurringBillsUnpaidCount > 0) maskedAmount else "All paid",
            secondaryText = when {
                state.nextBillDueLabel.isNotBlank() -> state.nextBillDueLabel
                else -> "${state.recurringBillsCount} monthly ${if (state.recurringBillsCount == 1) "bill" else "bills"}"
            },
            primaryColor = if (state.recurringBillsUnpaidCount > 0) colors.coralTextOnSurface else colors.mintTextOnSurface,
            secondaryColor = if (state.overdueBillsCount > 0) colors.coralTextOnSurface else colors.textSecondary,
            emptyHint = "Monthly bills & due dates",
            needsAttention = state.overdueBillsCount > 0,
            onClick = onOpenRecurringBills
        ),
        ToolTileSpec(
            key = "split",
            title = "Split bill",
            icon = PhosphorIcons.CallSplit,
            iconTint = colors.mintTextOnSurface,
            iconContainerColor = colors.mintContainer,
            isActive = hasPendingSplit,
            priority = if (hasPendingSplit) 20 else 60,
            primaryText = formatHomeCurrency(currency, state.pendingSplitAmount),
            maskedPrimaryText = maskedAmount,
            secondaryText = "${state.pendingSplitBillCount} pending ${if (state.pendingSplitBillCount == 1) "split" else "splits"}",
            primaryColor = colors.mintTextOnSurface,
            secondaryColor = colors.textSecondary,
            emptyHint = "Divide group expenses",
            onClick = onOpenSplitBill
        ),
        ToolTileSpec(
            key = "utang",
            title = "IOU tracker",
            icon = PhosphorIcons.Payments,
            iconTint = colors.iosOrange,
            iconContainerColor = colors.iosOrange.copy(alpha = 0.13f),
            isActive = hasUnpaidUtang,
            priority = if (hasUnpaidUtang) 22 else 65,
            primaryText = "${state.unpaidUtangCount} open",
            secondaryText = "${formatHomeCurrency(currency, state.unpaidUtangTotal)} left",
            maskedSecondaryText = "$maskedAmount left",
            primaryColor = colors.textPrimary,
            secondaryColor = colors.textSecondary,
            emptyHint = "Lent & borrowed",
            onClick = onOpenUtangTracker
        ),
        ToolTileSpec(
            key = "work_shift",
            title = "Work shift",
            icon = PhosphorIcons.Schedule,
            iconTint = colors.azureAccent,
            iconContainerColor = colors.azureAccent.copy(alpha = 0.12f),
            isActive = hasCutoffShifts,
            priority = 32,
            primaryText = formatHomeCurrency(currency, state.currentCutoffPay),
            maskedPrimaryText = maskedAmount,
            secondaryText = "${state.currentCutoffDays}d · $shortCutoffHours this cutoff",
            primaryColor = colors.azureAccent,
            secondaryColor = colors.textSecondary,
            emptyHint = "Log shifts & cutoff pay",
            onClick = onOpenDuties
        ),
        ToolTileSpec(
            key = "thirteenth",
            title = "13th month",
            icon = PhosphorIcons.CalendarMonth,
            iconTint = colors.mintTextOnSurface,
            iconContainerColor = colors.mintContainer,
            isActive = hasThirteenth,
            priority = 35,
            primaryText = formatHomeCurrency(currency, state.ytdThirteenthAccrued),
            maskedPrimaryText = maskedAmount,
            secondaryText = "Accrued YTD · Deductions",
            primaryColor = colors.mintTextOnSurface,
            secondaryColor = colors.textSecondary,
            emptyHint = "Pay & deductions",
            onClick = onOpenPayrollTracker
        ),
        ToolTileSpec(
            key = "wallets",
            title = "Wallets",
            icon = PhosphorIcons.AccountBalanceWallet,
            iconTint = colors.azureAccent,
            iconContainerColor = colors.azureAccent.copy(alpha = 0.12f),
            isActive = hasWallets,
            priority = 38,
            primaryText = formatHomeCurrency(currency, state.totalWalletBalance),
            maskedPrimaryText = maskedAmount,
            secondaryText = "${state.walletsCount} ${if (state.walletsCount == 1) "account" else "accounts"}",
            primaryColor = if (state.totalWalletBalance > 0.004) colors.textPrimary else colors.textMuted,
            secondaryColor = colors.textSecondary,
            emptyHint = "Accounts & transfers",
            onClick = onOpenWallets
        )
    )

    val toolByKey = allTools.associateBy { it.key }
    val toolGroups = listOf(
        "Money" to listOfNotNull(
            toolByKey["wallets"],
            toolByKey["expenses"],
            toolByKey["recurring"]
        ),
        "Debt & splits" to listOfNotNull(
            toolByKey["loans"],
            toolByKey["utang"],
            toolByKey["split"]
        ),
        "Pay" to listOfNotNull(
            toolByKey["work_shift"],
            toolByKey["thirteenth"]
        )
    )

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val backdropState = rememberShiftlyFrostedBackdropState()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shiftlyFrostedBackdropSource(backdropState, enabled = isScrolled)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentPadding = PaddingValues(
                    start = ShiftlySpacing.ScreenHorizontal,
                    top = statusBarTop + ShiftlyFrostedTabTopBarHeight + 12.dp,
                    end = ShiftlySpacing.ScreenHorizontal,
                    bottom = navBarBottomPadding + 108.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                toolGroups.forEach { (groupLabel, groupItems) ->
                    item(key = "group_$groupLabel", contentType = "tool_group") {
                        ToolGroupCard(label = groupLabel) {
                            groupItems.forEachIndexed { idx, spec ->
                                ToolGroupRow(
                                    title = spec.title,
                                    icon = spec.icon,
                                    iconTint = spec.iconTint,
                                    iconContainerColor = spec.iconContainerColor,
                                    isActive = spec.isActive,
                                    primaryText = spec.primaryText,
                                    maskedPrimaryText = spec.maskedPrimaryText,
                                    secondaryText = spec.secondaryText,
                                    maskedSecondaryText = spec.maskedSecondaryText,
                                    emptyHint = spec.emptyHint,
                                    primaryColor = spec.primaryColor,
                                    secondaryColor = spec.secondaryColor,
                                    isHidden = isHidden,
                                    needsAttention = spec.needsAttention,
                                    onClick = spec.onClick,
                                    onClickWithBounds = { bounds ->
                                        onToolFocusBounds(bounds)
                                        spec.onClick()
                                    }
                                )
                                if (idx < groupItems.lastIndex) {
                                    ToolGroupDivider()
                                }
                            }
                        }
                    }
                }
            }
        }

        ShiftlyFrostedTabScreenHeader(
            title = "Tools",
            backdropState = backdropState,
            isScrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Tools Trensit Monochrome OLED")
@Composable
private fun ToolsScreenPreview() {
    ShiftlyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ShiftlyColors.current.background)
        ) {
            ToolsScreenContent(
                state = ToolsUiState(
                    currencySymbol = "₱",
                    currentMonthExpensesTotal = 3450.50,
                    currentMonthExpensesCount = 9,
                    pendingSplitAmount = 620.0,
                    pendingSplitBillCount = 2,
                    unpaidUtangCount = 3,
                    unpaidUtangTotal = 1250.0,
                    activeLoansCount = 1,
                    activeLoansTotalRemaining = 45000.0
                ),
                onOpenExpense = {},
                onOpenSplitBill = {}
            )
            FloatingPillBottomBar(
                items = Screen.bottomNavItems,
                isSelected = { it == Screen.Tools },
                onSelect = {},
                onFabClick = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

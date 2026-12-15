package com.example.shiftly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.CallSplit
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.theme.MutedText
import com.example.shiftly.ui.theme.NegativeRed
import com.example.shiftly.ui.theme.OledCanvasBlack
import com.example.shiftly.ui.theme.OledFlatSurfaceElevated
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.PositiveGreen
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.SoraFontFamily
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.LocalDate
import java.time.format.TextStyle

@Composable
fun ToolsScreen(
    repository: ShiftlyRepository,
    onOpenExpense: () -> Unit,
    onOpenSplitBill: () -> Unit,
    onOpenLoans: () -> Unit = {},
    onOpenRecurringBills: () -> Unit = {},
    onOpenPayrollTracker: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: ToolsViewModel = viewModel(factory = ToolsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    var showUtangSheet by remember { mutableStateOf(false) }
    var showUtangHistorySheet by remember { mutableStateOf(false) }

    val onOpenUtangTracker = remember { { showUtangSheet = true } }
    val onOpenInstallmentLoans = remember(onOpenLoans) { { onOpenLoans() } }

    ToolsScreenContent(
        state = state,
        onOpenExpense = onOpenExpense,
        onOpenSplitBill = onOpenSplitBill,
        onOpenUtangTracker = onOpenUtangTracker,
        onOpenInstallmentLoans = onOpenInstallmentLoans,
        onOpenRecurringBills = onOpenRecurringBills,
        onOpenPayrollTracker = onOpenPayrollTracker,
        onOpenWallets = onOpenWallets
    )

    if (showUtangSheet) {
        ShiftlyToolSheetContainer(
            title = "Utang",
            onDismiss = { showUtangSheet = false },
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .oledFlatSurface(
                                shape = CircleShape,
                                backgroundColor = OledFlatSurfaceElevated,
                                borderColor = OledHairlineBorder
                            )
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showUtangHistorySheet = true
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = TrensitToolsPureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = TrensitToolsPureWhite,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { showUtangSheet = false },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = com.example.shiftly.ui.theme.ShiftlyColors.current.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        ) {
            UtangSheetContent(
                currencySymbol = state.currencySymbol,
                entries = state.iouEntries,
                onSaveEntries = { updated ->
                    viewModel.updateIouEntries(updated)
                    onShowMessage("Utang saved")
                },
                onDismiss = { showUtangSheet = false }
            )
        }
    }

    if (showUtangHistorySheet) {
        UtangHistoryBottomSheet(
            currencySymbol = state.currencySymbol,
            entries = state.iouEntries,
            onSaveEntries = { updated ->
                viewModel.updateIouEntries(updated)
            },
            onDismiss = { showUtangHistorySheet = false }
        )
    }
}

@Composable
fun ToolsScreenContent(
    state: ToolsUiState = ToolsUiState(),
    onOpenExpense: () -> Unit,
    onOpenSplitBill: () -> Unit,
    onOpenUtangTracker: () -> Unit = {},
    onOpenInstallmentLoans: () -> Unit = {},
    onOpenRecurringBills: () -> Unit = {},
    onOpenPayrollTracker: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val locale = LocalConfiguration.current.locales[0]
    val monthShort = remember(locale) {
        LocalDate.now().month.getDisplayName(TextStyle.SHORT, locale)
    }
    val currency = state.currencySymbol

    val hasExpenses = state.currentMonthExpensesTotal > 0.004 || state.currentMonthExpensesCount > 0
    val expensePrimary = if (hasExpenses) {
        ShiftlyFormatters.formatCurrency(currency, state.currentMonthExpensesTotal)
    } else {
        "No spend yet"
    }
    val expenseSecondary = if (state.currentMonthExpensesCount > 0) {
        "$monthShort · ${state.currentMonthExpensesCount} ${if (state.currentMonthExpensesCount == 1) "entry" else "entries"}"
    } else {
        "$monthShort spending"
    }

    val hasPendingSplit = state.pendingSplitAmount > 0.004 || state.pendingSplitBillCount > 0
    val splitPrimary = if (state.pendingSplitAmount > 0.004) {
        ShiftlyFormatters.formatCurrency(currency, state.pendingSplitAmount)
    } else {
        "All settled"
    }
    val splitSecondary = if (state.pendingSplitBillCount > 0) {
        "${state.pendingSplitBillCount} pending ${if (state.pendingSplitBillCount == 1) "split" else "splits"}"
    } else {
        "Split group bills fast"
    }

    val hasUnpaidUtang = state.unpaidUtangCount > 0
    val utangPrimary = if (hasUnpaidUtang) {
        "${state.unpaidUtangCount} unpaid"
    } else {
        "All settled"
    }
    val utangSecondary = if (hasUnpaidUtang) {
        "${ShiftlyFormatters.formatCurrency(currency, state.unpaidUtangTotal)} open"
    } else {
        "Pautang & Humiram"
    }

    val hasActiveLoans = state.activeLoansCount > 0
    val loansPrimary = if (hasActiveLoans) {
        ShiftlyFormatters.formatCurrency(currency, state.activeLoansTotalRemaining)
    } else {
        "No active loans"
    }
    val loansSecondary = when {
        state.overdueLoansCount > 0 -> "${state.overdueLoansCount} overdue · ${state.activeLoansCount} active"
        hasActiveLoans -> "${state.activeLoansCount} active ${if (state.activeLoansCount == 1) "plan" else "plans"}"
        else -> "Track installments"
    }

    val hasRecurring = state.recurringBillsCount > 0
    val recurringPrimary = when {
        state.recurringBillsUnpaidCount > 0 -> ShiftlyFormatters.formatCurrency(currency, state.recurringBillsUnpaidTotal)
        hasRecurring -> "All paid"
        else -> "No bills yet"
    }
    val recurringSecondary = when {
        state.recurringBillsUnpaidCount > 0 -> "${state.recurringBillsUnpaidCount} due in $monthShort"
        hasRecurring -> "${state.recurringBillsCount} monthly ${if (state.recurringBillsCount == 1) "bill" else "bills"}"
        else -> "Monthly bills & rent"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TrensitToolsPitchBlack)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TrensitToolsPitchBlack)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Tools",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 36.sp
                ),
                color = TrensitToolsPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 6.dp,
                end = 16.dp,
                bottom = navBarBottomPadding + 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "tools_trackers_group", contentType = "tool_group") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ToolActionCard(
                            title = "Expenses",
                            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                            summaryPrimary = expensePrimary,
                            summarySecondary = expenseSecondary,
                            summaryPrimaryColor = if (hasExpenses) NegativeRed else MutedText,
                            onClick = onOpenExpense,
                            modifier = Modifier.weight(1f)
                        )
                        ToolActionCard(
                            title = "Split Bill",
                            icon = Icons.AutoMirrored.Outlined.CallSplit,
                            summaryPrimary = splitPrimary,
                            summarySecondary = splitSecondary,
                            summaryPrimaryColor = if (hasPendingSplit) PositiveGreen else MutedText,
                            onClick = onOpenSplitBill,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ToolActionCard(
                            title = "Utang",
                            icon = Icons.Outlined.Payments,
                            summaryPrimary = utangPrimary,
                            summarySecondary = utangSecondary,
                            summaryPrimaryColor = if (hasUnpaidUtang) TrensitToolsPureWhite else MutedText,
                            onClick = onOpenUtangTracker,
                            modifier = Modifier.weight(1f)
                        )
                        ToolActionCard(
                            title = "Loans",
                            icon = Icons.Outlined.CreditCard,
                            summaryPrimary = loansPrimary,
                            summarySecondary = loansSecondary,
                            summaryPrimaryColor = if (hasActiveLoans) TrensitToolsPureWhite else MutedText,
                            summarySecondaryColor = if (state.overdueLoansCount > 0) NegativeRed else MutedText,
                            onClick = onOpenInstallmentLoans,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ToolActionCard(
                        title = "Recurring Bills",
                        icon = Icons.Outlined.EventRepeat,
                        summaryPrimary = recurringPrimary,
                        summarySecondary = recurringSecondary,
                        summaryPrimaryColor = when {
                            state.recurringBillsUnpaidCount > 0 -> NegativeRed
                            hasRecurring -> PositiveGreen
                            else -> MutedText
                        },
                        onClick = onOpenRecurringBills,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ToolActionCard(
                            title = "13th Month",
                            icon = Icons.Outlined.ReceiptLong,
                            summaryPrimary = if (state.ytdThirteenthAccrued > 0.0005) {
                                ShiftlyFormatters.formatCurrency(currency, state.ytdThirteenthAccrued)
                            } else {
                                "No accrual yet"
                            },
                            summarySecondary = "13th month & deductions",
                            summaryPrimaryColor = if (state.ytdThirteenthAccrued > 0.0005) PositiveGreen else MutedText,
                            onClick = onOpenPayrollTracker,
                            modifier = Modifier.weight(1f)
                        )
                        ToolActionCard(
                            title = "Wallets",
                            icon = Icons.Outlined.AccountBalanceWallet,
                            summaryPrimary = if (state.walletsCount > 0) {
                                ShiftlyFormatters.formatCurrency(currency, state.totalWalletBalance)
                            } else {
                                "Cash, GCash, Maya"
                            },
                            summarySecondary = if (state.walletsCount > 0) {
                                "${state.walletsCount} wallets"
                            } else {
                                "Track balances"
                            },
                            summaryPrimaryColor = if (state.totalWalletBalance > 0.0005) TrensitToolsPureWhite else MutedText,
                            onClick = onOpenWallets,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Tools Trensit Monochrome OLED")
@Composable
private fun ToolsScreenPreview() {
    ShiftlyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OledCanvasBlack)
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

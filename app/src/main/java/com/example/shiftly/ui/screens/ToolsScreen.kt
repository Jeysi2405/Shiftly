package com.example.shiftly.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.TikTokSansFontFamily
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
    onQuickAddExpense: () -> Unit = onOpenExpense,
    onShowMessage: (String) -> Unit = {}
) {
    val colors = ShiftlyColors.current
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
        onOpenWallets = onOpenWallets,
        onQuickAddExpense = onQuickAddExpense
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
                                backgroundColor = colors.cardElevated,
                                borderColor = colors.border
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
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textPrimary,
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
                            tint = colors.textSecondary,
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

private data class ToolTileSpec(
    val key: String,
    val title: String,
    val icon: ImageVector,
    val isActive: Boolean,
    val priority: Int,
    val primaryText: String,
    val secondaryText: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val emptyHint: String,
    val onClick: () -> Unit
)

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
    onQuickAddExpense: () -> Unit = onOpenExpense,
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
    val maskedAmount = "$currency ••••"

    val hasExpenses = state.currentMonthExpensesTotal > 0.004 || state.currentMonthExpensesCount > 0
    val hasPendingSplit = state.pendingSplitAmount > 0.004 || state.pendingSplitBillCount > 0
    val hasUnpaidUtang = state.unpaidUtangCount > 0
    val hasActiveLoans = state.activeLoansCount > 0
    val hasRecurring = state.recurringBillsCount > 0
    val hasThirteenth = state.ytdThirteenthAccrued > 0.0005
    val hasWallets = state.walletsCount > 0 || kotlin.math.abs(state.totalWalletBalance) > 0.004

    val loanNeedsAttention = state.overdueLoansCount > 0 || state.nextLoanDueLabel.startsWith("Due today") || state.nextLoanDueLabel.startsWith("Due tomorrow")
    val billNeedsAttention = state.overdueBillsCount > 0 || state.nextBillDueLabel.startsWith("Due today") || state.nextBillDueLabel.startsWith("Due tomorrow")

    val allTools = listOf(
        ToolTileSpec(
            key = "expenses",
            title = "Expenses",
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
            isActive = hasExpenses,
            priority = 30,
            primaryText = if (isHidden) maskedAmount else formatHomeCurrency(currency, state.currentMonthExpensesTotal),
            secondaryText = "$monthShort · ${state.currentMonthExpensesCount} ${if (state.currentMonthExpensesCount == 1) "entry" else "entries"}",
            primaryColor = colors.coralTextOnSurface,
            secondaryColor = colors.textSecondaryStrong,
            emptyHint = "Add spend",
            onClick = if (hasExpenses) onOpenExpense else onQuickAddExpense
        ),
        ToolTileSpec(
            key = "loans",
            title = "Loans",
            icon = Icons.Outlined.CreditCard,
            isActive = hasActiveLoans,
            priority = if (loanNeedsAttention) 5 else 25,
            primaryText = if (isHidden) maskedAmount else formatHomeCurrency(currency, state.activeLoansTotalRemaining),
            secondaryText = state.nextLoanDueLabel.ifBlank { "${state.activeLoansCount} active" },
            primaryColor = colors.textPrimary,
            secondaryColor = if (state.overdueLoansCount > 0) colors.coralTextOnSurface else colors.textSecondaryStrong,
            emptyHint = "Add loan",
            onClick = onOpenInstallmentLoans
        ),
        ToolTileSpec(
            key = "recurring",
            title = "Recurring bills",
            icon = Icons.Outlined.EventRepeat,
            isActive = hasRecurring,
            priority = if (billNeedsAttention) 4 else if (state.recurringBillsUnpaidCount > 0) 15 else 40,
            primaryText = when {
                state.recurringBillsUnpaidCount > 0 -> if (isHidden) maskedAmount else formatHomeCurrency(currency, state.recurringBillsUnpaidTotal)
                else -> "All paid"
            },
            secondaryText = when {
                state.nextBillDueLabel.isNotBlank() -> state.nextBillDueLabel
                else -> "${state.recurringBillsCount} monthly ${if (state.recurringBillsCount == 1) "bill" else "bills"}"
            },
            primaryColor = if (state.recurringBillsUnpaidCount > 0) colors.coralTextOnSurface else colors.mintTextOnSurface,
            secondaryColor = if (state.overdueBillsCount > 0) colors.coralTextOnSurface else colors.textSecondaryStrong,
            emptyHint = "Add bill",
            onClick = onOpenRecurringBills
        ),
        ToolTileSpec(
            key = "split",
            title = "Split bill",
            icon = Icons.AutoMirrored.Outlined.CallSplit,
            isActive = hasPendingSplit,
            priority = if (hasPendingSplit) 20 else 60,
            primaryText = if (isHidden) maskedAmount else formatHomeCurrency(currency, state.pendingSplitAmount),
            secondaryText = "${state.pendingSplitBillCount} pending ${if (state.pendingSplitBillCount == 1) "split" else "splits"}",
            primaryColor = colors.mintTextOnSurface,
            secondaryColor = colors.textSecondaryStrong,
            emptyHint = "Split a bill",
            onClick = onOpenSplitBill
        ),
        ToolTileSpec(
            key = "utang",
            title = "Utang",
            icon = Icons.Outlined.Payments,
            isActive = hasUnpaidUtang,
            priority = if (hasUnpaidUtang) 22 else 65,
            primaryText = "${state.unpaidUtangCount} unpaid",
            secondaryText = if (isHidden) "$currency •••• open" else "${formatHomeCurrency(currency, state.unpaidUtangTotal)} open",
            primaryColor = colors.textPrimary,
            secondaryColor = colors.textSecondaryStrong,
            emptyHint = "Borrowed & lent",
            onClick = onOpenUtangTracker
        ),
        ToolTileSpec(
            key = "thirteenth",
            title = "13th month",
            icon = Icons.Outlined.CalendarMonth,
            isActive = hasThirteenth,
            priority = 35,
            primaryText = if (isHidden) maskedAmount else formatHomeCurrency(currency, state.ytdThirteenthAccrued),
            secondaryText = "Pay & deductions",
            primaryColor = colors.mintTextOnSurface,
            secondaryColor = colors.textSecondaryStrong,
            emptyHint = "Pay & deductions",
            onClick = onOpenPayrollTracker
        ),
        ToolTileSpec(
            key = "wallets",
            title = "Wallets",
            icon = Icons.Outlined.AccountBalanceWallet,
            isActive = hasWallets,
            priority = 38,
            primaryText = if (isHidden) maskedAmount else formatHomeCurrency(currency, state.totalWalletBalance),
            secondaryText = "${state.walletsCount} ${if (state.walletsCount == 1) "wallet" else "wallets"}",
            primaryColor = if (state.totalWalletBalance > 0.004) colors.textPrimary else colors.textMuted,
            secondaryColor = colors.textSecondaryStrong,
            emptyHint = "Add wallet",
            onClick = onOpenWallets
        )
    )

    val activeTools = allTools.filter { it.isActive }.sortedBy { it.priority }
    val emptyTools = allTools.filter { !it.isActive }.sortedBy { it.priority }
    val activePairs = activeTools.chunked(2)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 74.dp,
                end = 16.dp,
                bottom = navBarBottomPadding + 148.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            activePairs.forEachIndexed { rowIndex, pair ->
                item(key = "active_row_$rowIndex", contentType = "active_pair") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { spec ->
                            ToolActionCard(
                                title = spec.title,
                                icon = spec.icon,
                                summaryPrimary = spec.primaryText,
                                summarySecondary = spec.secondaryText,
                                summaryPrimaryColor = spec.primaryColor,
                                summarySecondaryColor = spec.secondaryColor,
                                onClick = spec.onClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            emptyTools.forEach { spec ->
                item(key = "empty_${spec.key}", contentType = "empty_row") {
                    ToolCompactRow(
                        title = spec.title,
                        icon = spec.icon,
                        hint = spec.emptyHint,
                        onClick = spec.onClick
                    )
                }
            }
        }

        // Sticky header with smooth solid-to-clear black fade directly below
        Column(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Tools",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 36.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }
            val showTopFade by remember(listState) {
                derivedStateOf { listState.canScrollBackward }
            }
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
                label = "toolsTopFadeAlpha"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .graphicsLayer { alpha = topFadeAlpha }
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.background,
                                colors.background.copy(alpha = 0.7f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Bottom clear-to-black fade behind floating bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(navBarBottomPadding + 100.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            colors.background.copy(alpha = 0.78f),
                            colors.background
                        )
                    )
                )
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

package com.example.shiftly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.R
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.screens.loans.AddEditInstallmentLoanSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.utils.CutoffShiftSummary
import com.example.shiftly.utils.CutoffWindow
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.LocalDate
import java.time.ZoneId

@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeScreen(
    repository: ShiftlyRepository,
    onNavigateToDuties: () -> Unit = {},
    onNavigateToExpense: () -> Unit = {},
    onNavigateToSplitBill: () -> Unit = {},
    onNavigateToRecurringBills: () -> Unit = {},
    onNavigateToAllowance: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
) {
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var payingLoan by remember { mutableStateOf<HomeActiveLoanItem?>(null) }
    var showAddLoanSheet by remember { mutableStateOf(false) }
    var isHistoryOpen by remember { mutableStateOf(false) }
    var isInboxOpen by remember { mutableStateOf(false) }

    val handleNotificationItemClick: (InAppNotificationItem) -> Unit = { item ->
        viewModel.markNotificationRead(item.id)
        isInboxOpen = false
        when (item.type) {
            InAppNotificationType.BILL_DUE -> onNavigateToRecurringBills()
            InAppNotificationType.BILL_POSTED -> onNavigateToExpense()
            InAppNotificationType.SHIFT_REMINDER -> onNavigateToDuties()
            InAppNotificationType.SAVINGS_REMINDER -> onNavigateToAllowance()
            InAppNotificationType.PAYDAY_CUTOFF -> onNavigateToAllowance()
            InAppNotificationType.SPLIT_BILL -> onNavigateToSplitBill()
        }
    }

    HomeScreenContent(
        state = state,
        isHistoryOpen = isHistoryOpen,
        isInboxOpen = isInboxOpen,
        onHistoryClick = {
            isInboxOpen = false
            isHistoryOpen = !isHistoryOpen
        },
        onDismissHistory = {
            isHistoryOpen = false
        },
        onNotificationClick = {
            isHistoryOpen = false
            if (isInboxOpen) {
                isInboxOpen = false
                viewModel.markAllNotificationsRead()
            } else {
                state.pendingHeadsUpNotification?.let { viewModel.markNotificationToastShown(it.id) }
                isInboxOpen = true
            }
        },
        onDismissInbox = {
            isInboxOpen = false
            viewModel.markAllNotificationsRead()
        },
        onClearAllNotifications = {
            viewModel.clearAllNotifications()
        },
        onNotificationItemClick = handleNotificationItemClick,
        onDismissHeadsUpToast = { id ->
            viewModel.markNotificationToastShown(id)
        },
        onOpenPendingSplits = onNavigateToSplitBill,
        onToggleBalancePrivacy = { viewModel.toggleBalancePrivacy() },
        onNavigateToDuties = onNavigateToDuties,
        onNavigateToRecurringBills = onNavigateToRecurringBills,
        onNavigateToAllowance = onNavigateToAllowance,
        onPayLoan = { loan -> payingLoan = loan },
        onAddLoan = { showAddLoanSheet = true },
        onTimelineItemClick = { item ->
            isHistoryOpen = false
            when (item) {
                is TimelineActivityItem.ShiftActivity -> onNavigateToDuties()
                is TimelineActivityItem.ExpenseActivity -> onNavigateToExpense()
                is TimelineActivityItem.ExtraIncomeActivity -> onNavigateToAllowance()
                is TimelineActivityItem.LoanPaymentActivity -> {
                    state.activeLoans.firstOrNull { it.id == item.loanId }?.let { activeLoan ->
                        payingLoan = activeLoan
                    }
                }
            }
        }
    )

    payingLoan?.let { activeLoan ->
        HomeLoanPaymentBottomSheet(
            loan = activeLoan,
            currencySymbol = state.currencySymbol,
            onDismiss = { payingLoan = null },
            onSave = { amountPaid, datePaidMillis ->
                viewModel.recordLoanPayment(
                    loanId = activeLoan.id,
                    amountPaid = amountPaid,
                    datePaidMillis = datePaidMillis
                ) { saved ->
                    if (saved) {
                        onShowMessage(
                            "Paid ${ShiftlyFormatters.formatCurrency(state.currencySymbol, amountPaid)} for ${activeLoan.name}"
                        )
                    }
                }
                payingLoan = null
            }
        )
    }

    if (showAddLoanSheet) {
        AddEditInstallmentLoanSheet(
            currencySymbol = state.currencySymbol,
            editingLoan = null,
            onDismiss = { showAddLoanSheet = false },
            onSave = { newLoan ->
                viewModel.addInstallmentLoan(newLoan)
                showAddLoanSheet = false
                onShowMessage("Loan \"${newLoan.gadgetName}\" added")
            }
        )
    }
}

@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onHistoryClick: () -> Unit = {},
    onDismissHistory: () -> Unit = {},
    onNotificationClick: () -> Unit,
    onOpenPendingSplits: () -> Unit,
    isHistoryOpen: Boolean = false,
    isInboxOpen: Boolean = false,
    onDismissInbox: () -> Unit = {},
    onClearAllNotifications: () -> Unit = {},
    onNotificationItemClick: (InAppNotificationItem) -> Unit = {},
    onDismissHeadsUpToast: (String) -> Unit = {},
    onTimelineItemClick: (TimelineActivityItem) -> Unit = {},
    onToggleBalancePrivacy: () -> Unit = {},
    onNavigateToDuties: () -> Unit = {},
    onNavigateToRecurringBills: () -> Unit = {},
    onNavigateToAllowance: () -> Unit = {},
    onPayLoan: (HomeActiveLoanItem) -> Unit = {},
    onAddLoan: () -> Unit = {},
    notificationReferenceTimeMillis: Long? = null,
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val currency = state.currencySymbol
    val canvasBackground = if (colors.isDark) ObsidianBackground else colors.background

    val attentionItems = remember(
        state.upcomingBillBanner,
        state.pendingSplitsOwed,
        state.pendingSplitBillCount,
        state.paydayCutoffBanner,
        currency,
        colors.iosOrange,
        colors.azureAccent,
        colors.mintBright
    ) {
        buildList {
            state.upcomingBillBanner?.let { bill ->
                add(
                    HomeAttentionItem(
                        id = "upcoming_bill",
                        title = "Upcoming: ${bill.title}",
                        subtitle = "${ShiftlyFormatters.formatCurrency(currency, bill.amount)} • Due ${bill.dueDateLabel}",
                        iconRes = R.drawable.ic_lucide_repeat,
                        accentColor = colors.iosOrange,
                        onClick = onNavigateToRecurringBills
                    )
                )
            }
            if (state.pendingSplitsOwed > 0.0) {
                add(
                    HomeAttentionItem(
                        id = "pending_splits",
                        title = "${ShiftlyFormatters.formatCurrency(currency, state.pendingSplitsOwed)} owed to you",
                        subtitle = if (state.pendingSplitBillCount == 1) {
                            "1 split bill awaiting payment"
                        } else {
                            "${state.pendingSplitBillCount} split bills awaiting payment"
                        },
                        iconRes = R.drawable.ic_lucide_split,
                        accentColor = colors.azureAccent,
                        onClick = onOpenPendingSplits
                    )
                )
            }
            state.paydayCutoffBanner?.let { payday ->
                add(
                    HomeAttentionItem(
                        id = "payday_cutoff",
                        title = "Payday cutoff on day ${payday.cutoffDayOfMonth}",
                        subtitle = "Estimated +${ShiftlyFormatters.formatCurrency(currency, payday.estimatedEarnings)} this cutoff",
                        iconRes = R.drawable.ic_lucide_wallet,
                        accentColor = colors.mintBright,
                        onClick = onNavigateToAllowance
                    )
                )
            }
        }
    }

    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBackground)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = navBarBottomPadding + 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "app_bar_header", contentType = "app_bar_header") {
                HomeAppBarHeader(
                    unreadCount = state.unreadNotificationCount,
                    isHistoryOpen = isHistoryOpen,
                    isInboxOpen = isInboxOpen,
                    onHistoryClick = onHistoryClick,
                    onNotificationClick = onNotificationClick
                )
            }

            item(key = "cash_flow_hero_card", contentType = "cash_flow_hero_card") {
                HomeCashFlowHeroCard(
                    state = state,
                    onToggleBalancePrivacy = onToggleBalancePrivacy
                )
            }

            item(key = "shift_pay_card", contentType = "shift_pay_card") {
                HomeShiftPayCard(
                    cutoffSummary = state.cutoffSummary,
                    currencySymbol = currency,
                    isBalanceHidden = state.isBalanceHidden,
                    onNavigateToDuties = onNavigateToDuties
                )
            }

            item(key = "active_loans_card", contentType = "active_loans_card") {
                HomeActiveLoansCard(
                    activeLoans = state.activeLoans,
                    currencySymbol = currency,
                    isBalanceHidden = state.isBalanceHidden,
                    onPayLoan = onPayLoan,
                    onAddLoan = onAddLoan
                )
            }

            if (attentionItems.isNotEmpty()) {
                item(key = "attention_strip", contentType = "attention_strip") {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        HomeAttentionStrip(items = attentionItems)
                    }
                }
            }
        }

        if (isHistoryOpen) {
            HomeRecentActivityBottomSheet(
                timelineItems = state.timelineItems,
                currencySymbol = currency,
                onDismiss = onDismissHistory,
                onTimelineItemClick = onTimelineItemClick
            )
        }

        if (isInboxOpen) {
            NotificationInboxBottomSheet(
                notifications = state.notifications,
                onDismiss = onDismissInbox,
                onClearAll = onClearAllNotifications,
                onItemClick = onNotificationItemClick,
                referenceTimeMillis = notificationReferenceTimeMillis
            )
        }

        NotificationHeadsUpBanner(
            notification = if (isInboxOpen || isHistoryOpen) null else state.pendingHeadsUpNotification,
            onTap = onNotificationItemClick,
            onDismiss = onDismissHeadsUpToast,
            referenceTimeMillis = notificationReferenceTimeMillis
        )
    }
}

private fun sampleHomePreviewState(
    today: LocalDate,
    notifications: List<InAppNotificationItem> = emptyList(),
    pendingHeadsUp: InAppNotificationItem? = null
): HomeUiState {
    return HomeUiState(
        userName = "James",
        currencySymbol = "₱",
        hourlyRate = 96.38,
        netCashFlow = 3072.0,
        totalGain = 3072.0,
        totalLoss = 0.0,
        pendingSplitsOwed = 0.0,
        pendingSplitBillCount = 0,
        notifications = notifications,
        unreadNotificationCount = notifications.count { !it.isRead },
        pendingHeadsUpNotification = pendingHeadsUp,
        cutoffSummary = CutoffShiftSummary(
            window = CutoffWindow(
                startDate = LocalDate.of(2026, 12, 1),
                endDate = LocalDate.of(2026, 12, 15),
                isFirstCutoff = true,
                label = "1st Cutoff • Dec 1 to 15"
            ),
            totalEarnings = 3072.0,
            shiftDaysCount = 8,
            totalHours = 32.0
        ),
        activeLoans = listOf(
            HomeActiveLoanItem(
                id = 1L,
                name = "Laptop",
                remainingBalance = 45000.0,
                suggestedPayment = 3750.0,
                nextDueDateLabel = "Due Jan 7",
                nextDueEpochDay = LocalDate.of(2027, 1, 7).toEpochDay(),
                dueStatus = LoanDueStatus.UPCOMING
            )
        ),
        timelineItems = listOf(
            TimelineActivityItem.ShiftActivity(
                id = 1,
                title = "Duty Shift",
                timeRange = "2:00 PM to 6:00 PM",
                durationLabel = "4h",
                amount = 384.0,
                epochDay = today.toEpochDay(),
                timestamp = 3L,
                dateLabel = "Dec 8"
            )
        )
    )
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Home Adaptive Glass")
@Composable
private fun HomeScreenPreview() {
    val today = LocalDate.of(2026, 12, 8)
    val nowMillis = today.atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val sampleNotifications = listOf(
        InAppNotificationItem(
            id = "n1",
            eventKey = "bill_due_1",
            type = InAppNotificationType.BILL_DUE,
            title = "Bill Due Soon: Dorm Wi-Fi",
            message = "₱599.00 is due soon (6:00 PM).",
            timestampMillis = nowMillis - 5 * 60_000L,
            isRead = false,
            hasShownToast = true
        )
    )

    ShiftlyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBackground)
        ) {
            HomeScreenContent(
                state = sampleHomePreviewState(today, notifications = sampleNotifications),
                onNotificationClick = {},
                onOpenPendingSplits = {},
                notificationReferenceTimeMillis = nowMillis
            )
            FloatingPillBottomBar(
                items = Screen.bottomNavItems,
                isSelected = { it == Screen.Home },
                onSelect = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

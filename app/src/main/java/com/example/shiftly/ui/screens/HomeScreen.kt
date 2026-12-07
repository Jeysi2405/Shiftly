package com.example.shiftly.ui.screens

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.example.shiftly.ui.navigation.DockedBottomBarHeight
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
import kotlin.coroutines.cancellation.CancellationException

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
    var isInboxOpen by remember { mutableStateOf(false) }

    PredictiveBackHandler(enabled = isInboxOpen) { progress ->
        try {
            progress.collect { }
            isInboxOpen = false
            viewModel.markAllNotificationsRead()
        } catch (_: CancellationException) {
            // Back gesture cancelled: keep inbox open.
        }
    }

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
        isInboxOpen = isInboxOpen,
        onNotificationClick = {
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
    onNotificationClick: () -> Unit,
    onOpenPendingSplits: () -> Unit,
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
    todayOverride: LocalDate? = null,
    greetingHourOverride: Int? = null,
    notificationReferenceTimeMillis: Long? = null,
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val currency = state.currencySymbol

    var selectedActivityFilter by remember { mutableStateOf(ActivityFilter.ALL) }
    var isActivityExpanded by remember { mutableStateOf(false) }

    val filteredTimeline = remember(state.timelineItems, selectedActivityFilter) {
        when (selectedActivityFilter) {
            ActivityFilter.ALL -> state.timelineItems
            ActivityFilter.SHIFTS -> state.timelineItems.filterIsInstance<TimelineActivityItem.ShiftActivity>()
            ActivityFilter.EXPENSES -> state.timelineItems.filter {
                it is TimelineActivityItem.ExpenseActivity ||
                    it is TimelineActivityItem.LoanPaymentActivity
            }
        }
    }

    val displayedTimeline = remember(filteredTimeline, isActivityExpanded) {
        if (isActivityExpanded) filteredTimeline else filteredTimeline.take(5)
    }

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

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = navBarBottomPadding + DockedBottomBarHeight + 44.dp
            ),
            verticalArrangement = Arrangement.Top
        ) {
            item(key = "greeting_header", contentType = "greeting_header") {
                Box(modifier = Modifier.padding(bottom = 8.dp)) {
                    HomeGreetingHeader(
                        userName = state.userName,
                        unreadCount = state.unreadNotificationCount,
                        isInboxOpen = isInboxOpen,
                        todayOverride = todayOverride,
                        greetingHourOverride = greetingHourOverride,
                        onNotificationClick = onNotificationClick
                    )
                }
            }

            item(key = "balance_hero", contentType = "balance_hero") {
                Box(modifier = Modifier.padding(bottom = 16.dp)) {
                    HomeBalanceHero(
                        state = state,
                        onToggleBalancePrivacy = onToggleBalancePrivacy
                    )
                }
            }

            item(key = "shift_pay_card", contentType = "shift_pay_card") {
                Box(modifier = Modifier.padding(bottom = 12.dp)) {
                    HomeShiftPayCard(
                        cutoffSummary = state.cutoffSummary,
                        currencySymbol = currency,
                        isBalanceHidden = state.isBalanceHidden,
                        onNavigateToDuties = onNavigateToDuties
                    )
                }
            }

            item(key = "active_loans_card", contentType = "active_loans_card") {
                Box(modifier = Modifier.padding(bottom = 16.dp)) {
                    HomeActiveLoansCard(
                        activeLoans = state.activeLoans,
                        currencySymbol = currency,
                        isBalanceHidden = state.isBalanceHidden,
                        onPayLoan = onPayLoan,
                        onAddLoan = onAddLoan
                    )
                }
            }

            if (attentionItems.isNotEmpty()) {
                item(key = "attention_strip", contentType = "attention_strip") {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 16.dp)
                    ) {
                        HomeAttentionStrip(items = attentionItems)
                    }
                }
            }

            item(key = "recent_activity_header", contentType = "recent_activity_header") {
                Box(modifier = Modifier.padding(bottom = 4.dp)) {
                    HomeRecentActivityHeader(
                        totalCount = filteredTimeline.size,
                        selectedFilter = selectedActivityFilter,
                        onFilterSelected = { selectedActivityFilter = it },
                        isExpanded = isActivityExpanded,
                        onToggleExpand = { isActivityExpanded = !isActivityExpanded }
                    )
                }
            }

            if (displayedTimeline.isEmpty()) {
                item(key = "timeline_empty", contentType = "timeline_empty") {
                    Text(
                        text = if (selectedActivityFilter != ActivityFilter.ALL) {
                            "No ${selectedActivityFilter.label.lowercase()} yet."
                        } else {
                            "No activity yet."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    )
                }
            } else {
                itemsIndexed(
                    items = displayedTimeline,
                    key = { _, item ->
                        when (item) {
                            is TimelineActivityItem.ShiftActivity -> "shift_${item.id}"
                            is TimelineActivityItem.ExpenseActivity -> "expense_${item.id}"
                            is TimelineActivityItem.ExtraIncomeActivity ->
                                "extra_${item.subtitleTag}_${item.id}_${item.sortTimestamp}"
                            is TimelineActivityItem.LoanPaymentActivity ->
                                "loan_payment_${item.loanId}_${item.id}"
                        }
                    },
                    contentType = { _, item ->
                        when (item) {
                            is TimelineActivityItem.ShiftActivity -> "timeline_shift"
                            is TimelineActivityItem.ExpenseActivity -> "timeline_expense"
                            is TimelineActivityItem.ExtraIncomeActivity -> "timeline_extra"
                            is TimelineActivityItem.LoanPaymentActivity -> "timeline_loan_payment"
                        }
                    }
                ) { _, item ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        HomeTimelineRow(
                            item = item,
                            currencySymbol = currency
                        ) { onTimelineItemClick(item) }
                    }
                }
            }
        }

        NotificationInboxDropdown(
            visible = isInboxOpen,
            notifications = state.notifications,
            unreadCount = state.unreadNotificationCount,
            onDismiss = onDismissInbox,
            onClearAll = onClearAllNotifications,
            onItemClick = onNotificationItemClick,
            referenceTimeMillis = notificationReferenceTimeMillis
        )

        NotificationHeadsUpBanner(
            notification = if (isInboxOpen) null else state.pendingHeadsUpNotification,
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
        totalBalance = 2781.92,
        totalIncome = 3373.30,
        totalExpenses = 591.38,
        pendingSplitsOwed = 720.0,
        pendingSplitBillCount = 1,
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
            totalEarnings = 1493.89,
            shiftDaysCount = 4,
            totalHours = 15.5
        ),
        activeLoans = listOf(
            HomeActiveLoanItem(
                id = 1L,
                name = "Laptop Installment",
                remainingBalance = 12000.0,
                suggestedPayment = 2000.0,
                nextDueDateLabel = "Due Dec 15",
                nextDueEpochDay = today.plusDays(8).toEpochDay(),
                dueStatus = LoanDueStatus.UPCOMING
            ),
            HomeActiveLoanItem(
                id = 2L,
                name = "Phone Plan",
                remainingBalance = 3500.0,
                suggestedPayment = 1166.67,
                nextDueDateLabel = "Due Tomorrow",
                nextDueEpochDay = today.plusDays(1).toEpochDay(),
                dueStatus = LoanDueStatus.DUE_SOON
            )
        ),
        timelineItems = listOf(
            TimelineActivityItem.ShiftActivity(
                id = 1,
                title = "Campus Cafe Shift",
                timeRange = "2:00 PM to 6:00 PM",
                durationLabel = "4h",
                amount = 385.52,
                epochDay = today.toEpochDay(),
                timestamp = 3L,
                dateLabel = "Dec 7"
            ),
            TimelineActivityItem.LoanPaymentActivity(
                id = 10,
                loanId = 1L,
                title = "Laptop Installment",
                timeLabel = "Dec 7 • 02:15 PM",
                amount = 2000.0,
                epochDay = today.toEpochDay(),
                timestamp = 2L
            ),
            TimelineActivityItem.ExpenseActivity(
                id = 2,
                title = "Tapsilog and Iced Coffee",
                category = "Food",
                timeLabel = "Dec 7",
                amount = 145.0,
                epochDay = today.toEpochDay(),
                timestamp = 1L
            )
        )
    )
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Home Dashboard")
@Composable
private fun HomeScreenPreview() {
    val today = LocalDate.of(2026, 12, 7)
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
                .background(ShiftlyColors.current.background)
        ) {
            HomeScreenContent(
                state = sampleHomePreviewState(today, notifications = sampleNotifications),
                onNotificationClick = {},
                onOpenPendingSplits = {},
                todayOverride = today,
                greetingHourOverride = 10,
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

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Home Notification Inbox Open")
@Composable
private fun HomeScreenInboxOpenPreview() {
    val today = LocalDate.of(2026, 12, 7)
    val nowMillis = today.atTime(10, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val sampleNotifications = listOf(
        InAppNotificationItem(
            id = "n1",
            eventKey = "bill_due_1",
            type = InAppNotificationType.BILL_DUE,
            title = "Bill Due Soon: Dorm Wi-Fi",
            message = "₱599.00 is due soon (6:00 PM).",
            timestampMillis = nowMillis - 4 * 60_000L,
            isRead = false,
            hasShownToast = true
        ),
        InAppNotificationItem(
            id = "n2",
            eventKey = "split_1",
            type = InAppNotificationType.SPLIT_BILL,
            title = "1 Split Bill Pending",
            message = "₱720.00 awaiting payment from friends.",
            timestampMillis = nowMillis - 42 * 60_000L,
            isRead = false,
            hasShownToast = true
        )
    )

    ShiftlyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ShiftlyColors.current.background)
        ) {
            HomeScreenContent(
                state = sampleHomePreviewState(today, notifications = sampleNotifications),
                isInboxOpen = true,
                onNotificationClick = {},
                onOpenPendingSplits = {},
                todayOverride = today,
                greetingHourOverride = 10,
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

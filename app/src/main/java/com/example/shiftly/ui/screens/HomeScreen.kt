package com.example.shiftly.ui.screens

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import com.example.shiftly.data.local.SavingsGoalEntity
import com.example.shiftly.data.local.SavingsGoalWithDeposits
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyScreenTutorialSheet
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.navigation.DockedBottomBarHeight
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.screens.expense.CategorySpendSummary
import com.example.shiftly.ui.screens.profile.BudgetsEditorSheetContent
import com.example.shiftly.ui.screens.profile.ShiftlySheetActionState
import com.example.shiftly.ui.screens.savings.AddSavingsGoalSheet
import com.example.shiftly.ui.screens.savings.SavingsGoalDetailSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.utils.CutoffShiftSummary
import com.example.shiftly.utils.CutoffWindow
import com.example.shiftly.utils.SavingsGoalMath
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

    var showAddGoalSheet by remember { mutableStateOf(false) }
    var viewingGoalId by remember { mutableStateOf<Long?>(null) }
    var showGoalDetailSheet by remember { mutableStateOf(false) }
    var showBudgetsSheet by remember { mutableStateOf(false) }
    var showBudgetsTutorial by remember { mutableStateOf(false) }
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
            InAppNotificationType.SAVINGS_REMINDER -> {
                viewingGoalId = null
                showGoalDetailSheet = true
            }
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
        onViewInsights = onNavigateToAnalytics,
        onToggleBalancePrivacy = { viewModel.toggleBalancePrivacy() },
        onOpenBudgetSettings = { showBudgetsSheet = true },
        onNavigateToDuties = onNavigateToDuties,
        onNavigateToRecurringBills = onNavigateToRecurringBills,
        onNavigateToAllowance = onNavigateToAllowance,
        onOpenGoalDetail = { goalId ->
            viewingGoalId = goalId
            showGoalDetailSheet = true
        },
        onOpenAddGoal = { showAddGoalSheet = true },
        onSelectActiveGoal = { goalId -> viewModel.setActiveSavingsGoal(goalId) },
        onTimelineItemClick = { item ->
            when (item) {
                is TimelineActivityItem.ShiftActivity -> onNavigateToDuties()
                is TimelineActivityItem.ExpenseActivity -> onNavigateToExpense()
                is TimelineActivityItem.ExtraIncomeActivity -> onNavigateToAllowance()
            }
        }
    )

    if (showGoalDetailSheet) {
        val detailGoals = remember(state.savingsGoals) {
            state.savingsGoals.map { it.goalWithDeposits }
        }
        SavingsGoalDetailSheet(
            goals = detailGoals,
            initialGoalId = viewingGoalId,
            currencySymbol = state.currencySymbol,
            onDismiss = { showGoalDetailSheet = false },
            onSelectActiveGoal = { goalId -> viewModel.setActiveSavingsGoal(goalId) },
            onOpenAddNewGoal = {
                showGoalDetailSheet = false
                showAddGoalSheet = true
            },
            onAddDeposit = { goal, amount, note ->
                viewModel.addSavingsDeposit(goal, amount, note)
                onShowMessage("Saved ${ShiftlyFormatters.formatCurrency(state.currencySymbol, amount)} & logged expense")
            },
            onDeleteDeposit = { dep ->
                viewModel.deleteSavingsDeposit(dep)
                onShowMessage("Savings deposit removed")
            },
            onDeleteGoal = { goal ->
                viewModel.deleteSavingsGoal(goal)
                onShowMessage("Savings goal deleted")
            }
        )
    }

    if (showAddGoalSheet) {
        AddSavingsGoalSheet(
            currencySymbol = state.currencySymbol,
            onDismiss = { showAddGoalSheet = false },
            onCreateGoal = { title, targetAmount, targetDateEpochDay ->
                viewModel.createSavingsGoal(title, targetAmount, targetDateEpochDay)
                showAddGoalSheet = false
                onShowMessage("Savings goal \"$title\" added")
            }
        )
    }

    if (showBudgetsSheet) {
        val budgetsActionState = remember { ShiftlySheetActionState() }
        ShiftlyToolSheetContainer(
            title = "Monthly Limits",
            onDismiss = { showBudgetsSheet = false },
            onHelpClick = { showBudgetsTutorial = true }
        ) {
            BudgetsEditorSheetContent(
                currencySymbol = state.currencySymbol,
                currentMonthlyBudget = state.monthlyBudget,
                currentCategoryBudgets = state.categoryBudgets,
                managedCategories = state.managedCategories,
                onDismiss = { showBudgetsSheet = false },
                onSave = { monthly, categoryList, managedList ->
                    viewModel.updateBudgets(monthly, categoryList)
                    viewModel.updateManagedCategories(managedList)
                    showBudgetsSheet = false
                    onShowMessage("Budgets saved")
                },
                actionState = budgetsActionState
            )
        }
    }

    if (showBudgetsTutorial) {
        ShiftlyScreenTutorialSheet(
            title = "Budgets Guide",
            subtitle = null,
            steps = listOf(
                "Set monthly limit" to "Add an overall monthly spending cap.",
                "Assign category caps" to "Set optional limits per spending category.",
                "Manage categories" to "Enable or add custom expense categories."
            ),
            onDismiss = { showBudgetsTutorial = false }
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onNotificationClick: () -> Unit,
    onOpenPendingSplits: () -> Unit,
    onViewInsights: () -> Unit,
    isInboxOpen: Boolean = false,
    onDismissInbox: () -> Unit = {},
    onClearAllNotifications: () -> Unit = {},
    onNotificationItemClick: (InAppNotificationItem) -> Unit = {},
    onDismissHeadsUpToast: (String) -> Unit = {},
    onOpenGoalDetail: (Long?) -> Unit = {},
    onOpenAddGoal: () -> Unit = {},
    onSelectActiveGoal: (Long) -> Unit = {},
    onTimelineItemClick: (TimelineActivityItem) -> Unit = {},
    onToggleBalancePrivacy: () -> Unit = {},
    onOpenBudgetSettings: () -> Unit = {},
    onNavigateToDuties: () -> Unit = {},
    onNavigateToRecurringBills: () -> Unit = {},
    onNavigateToAllowance: () -> Unit = {},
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
            ActivityFilter.EXPENSES -> state.timelineItems
                .filterIsInstance<TimelineActivityItem.ExpenseActivity>()
                .filterNot { it.isSavings }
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
                        subtitle = "${ShiftlyFormatters.formatCurrency(currency, bill.amount)} · Due ${bill.dueDateLabel}",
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

            item(key = "hero_open_canvas", contentType = "hero_open_canvas") {
                Box(modifier = Modifier.padding(bottom = 16.dp)) {
                    HomeOpenCanvasHero(
                        state = state,
                        onOpenGoalDetail = onOpenGoalDetail,
                        onOpenAddGoal = onOpenAddGoal,
                        onToggleBalancePrivacy = onToggleBalancePrivacy
                    )
                }
            }

            item(key = "summary_tiles_row", contentType = "summary_tiles_row") {
                Box(modifier = Modifier.padding(bottom = 16.dp)) {
                    HomeSummaryTilesRow(
                        mtdExpenses = state.mtdExpenses,
                        monthlyBudget = state.monthlyBudget,
                        isBalanceHidden = state.isBalanceHidden,
                        cutoffSummary = state.cutoffSummary,
                        currencySymbol = currency,
                        onOpenBudgetSettings = onOpenBudgetSettings,
                        onNavigateToDuties = onNavigateToDuties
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
                Box(
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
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
                        }
                    },
                    contentType = { _, item ->
                        when (item) {
                            is TimelineActivityItem.ShiftActivity -> "timeline_shift"
                            is TimelineActivityItem.ExpenseActivity -> "timeline_expense"
                            is TimelineActivityItem.ExtraIncomeActivity -> "timeline_extra"
                        }
                    }
                ) { _, item ->
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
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
    val goal = SavingsGoalEntity(
        id = 1L,
        title = "Motor",
        targetAmount = 5000.0,
        targetDateEpochDay = today.plusDays(20).toEpochDay(),
        isActive = true
    )
    return HomeUiState(
        userName = "James",
        currencySymbol = "₱",
        hourlyRate = 96.38,
        totalBalance = 2781.92,
        totalIncome = 3373.30,
        totalExpenses = 591.38,
        mtdIncome = 3373.30,
        mtdExpenses = 591.38,
        monthlyBudget = 3000.0,
        pendingSplitsOwed = 720.0,
        pendingSplitBillCount = 1,
        notifications = notifications,
        unreadNotificationCount = notifications.count { !it.isRead },
        pendingHeadsUpNotification = pendingHeadsUp,
        cutoffSummary = CutoffShiftSummary(
            window = CutoffWindow(
                startDate = LocalDate.of(2026, 11, 16),
                endDate = LocalDate.of(2026, 11, 30),
                isFirstCutoff = false,
                label = "2nd Cutoff • Nov 16-30"
            ),
            totalEarnings = 1493.89,
            shiftDaysCount = 4,
            totalHours = 15.5
        ),
        savingsGoals = listOf(
            SavingsGoalCardItem(
                goalWithDeposits = SavingsGoalWithDeposits(goal = goal, deposits = emptyList()),
                progress = SavingsGoalMath.computeProgress(1500.0, 5000.0, today.plusDays(20), today),
                targetDate = today.plusDays(20)
            )
        ),
        currentMonthName = "November",
        monthlyTopCategories = listOf(
            CategorySpendSummary("Food", 320.0, 0.54f),
            CategorySpendSummary("Transport", 150.0, 0.25f),
            CategorySpendSummary("Supplies", 121.38, 0.21f)
        ),
        monthlyHoursSummary = MonthlyHoursSummary(
            totalHours = 42.5,
            nightDiffHours = 6.0,
            overtimeHours = 3.5
        ),
        timelineItems = listOf(
            TimelineActivityItem.ShiftActivity(
                id = 1,
                title = "Campus Café Shift",
                timeRange = "2:00 PM to 6:00 PM",
                durationLabel = "4h",
                amount = 385.52,
                epochDay = today.toEpochDay(),
                timestamp = 3L,
                dateLabel = "Nov 17"
            ),
            TimelineActivityItem.ExpenseActivity(
                id = 2,
                title = "Tapsilog & Iced Coffee",
                category = "Food",
                timeLabel = "Today",
                amount = 145.0,
                epochDay = today.toEpochDay(),
                timestamp = 2L
            )
        )
    )
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Home Dashboard")
@Composable
private fun HomeScreenPreview() {
    val today = LocalDate.of(2026, 11, 17)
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
                onViewInsights = {},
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
    val today = LocalDate.of(2026, 11, 17)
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
        ),
        InAppNotificationItem(
            id = "n3",
            eventKey = "cutoff_1",
            type = InAppNotificationType.PAYDAY_CUTOFF,
            title = "Payday Cutoff Credited",
            message = "₱1,493.89 from 1st Cutoff added to Allowance.",
            timestampMillis = nowMillis - 26 * 3_600_000L,
            isRead = true,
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
                onViewInsights = {},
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

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Home Heads-Up Toast Banner")
@Composable
private fun HomeScreenHeadsUpToastPreview() {
    val today = LocalDate.of(2026, 11, 17)
    val nowMillis = today.atTime(10, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val toastItem = InAppNotificationItem(
        id = "n_toast",
        eventKey = "bill_due_toast",
        type = InAppNotificationType.BILL_DUE,
        title = "Bill Due Soon: Dorm Wi-Fi",
        message = "₱599.00 is due soon (6:00 PM).",
        timestampMillis = nowMillis - 12_000L,
        isRead = false,
        hasShownToast = false
    )

    ShiftlyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ShiftlyColors.current.background)
        ) {
            HomeScreenContent(
                state = sampleHomePreviewState(
                    today = today,
                    notifications = listOf(toastItem),
                    pendingHeadsUp = toastItem
                ),
                onNotificationClick = {},
                onOpenPendingSplits = {},
                onViewInsights = {},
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

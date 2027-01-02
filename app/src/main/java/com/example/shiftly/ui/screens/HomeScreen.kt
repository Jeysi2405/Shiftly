package com.example.shiftly.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyFrostedGlassSurface
import com.example.shiftly.ui.components.ShiftlyFrostedTabTopBarHeight
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.screens.profile.UpdateState
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.utils.CutoffShiftSummary
import com.example.shiftly.utils.CutoffWindow
import java.time.LocalDate
import java.time.ZoneId
import com.example.shiftly.ui.components.icons.PhosphorIcons

@Composable
fun HomeScreen(
    repository: ShiftlyRepository,
    onNavigateToDuties: () -> Unit = {},
    onNavigateToExpense: () -> Unit = {},
    onNavigateToRecentActivity: () -> Unit = {},
    onNavigateToSplitBill: () -> Unit = {},
    onNavigateToRecurringBills: () -> Unit = {},
    onOpenLoans: () -> Unit = {},
    onOpenUtang: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onLogShiftClick: () -> Unit = onNavigateToDuties,
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) },
    updateState: UpdateState = UpdateState.Idle,
    installedVersion: String = "",
    onUpdateClick: (() -> Unit)? = null,
    onCardFocusBounds: (Rect) -> Unit = {}
) {
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var payingLoan by remember { mutableStateOf<HomeActiveLoanItem?>(null) }
    var isInboxOpen by remember { mutableStateOf(false) }

    val handleNotificationItemClick: (InAppNotificationItem) -> Unit = { item ->
        viewModel.markNotificationRead(item.id)
        isInboxOpen = false
        when (item.type) {
            InAppNotificationType.SHIFT_REMINDER -> onNavigateToDuties()
            InAppNotificationType.SPLIT_BILL -> onNavigateToSplitBill()
            InAppNotificationType.BILL_DUE -> onNavigateToRecurringBills()
            InAppNotificationType.LOAN_DUE -> onOpenLoans()
            InAppNotificationType.IOU_DUE -> onOpenUtang()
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
        onDismissNotification = { item ->
            viewModel.dismissNotification(item.id)
            onShowUndoMessage(
                "Notification dismissed",
                { viewModel.restoreNotification(item) },
                {}
            )
        },
        onNotificationItemClick = handleNotificationItemClick,
        onDismissHeadsUpToast = { id ->
            viewModel.markNotificationToastShown(id)
        },
        onOpenPendingSplits = onNavigateToSplitBill,
        onNavigateToDuties = onNavigateToDuties,
        onNavigateToExpense = onNavigateToExpense,
        onNavigateToRecentActivity = onNavigateToRecentActivity,
        onNavigateToRecurringBills = onNavigateToRecurringBills,
        onOpenLoans = onOpenLoans,
        onOpenUtang = onOpenUtang,
        onOpenSettings = onOpenSettings,
        onLogShiftClick = onLogShiftClick,
        onPreviousCalendarMonth = viewModel::previousCalendarMonth,
        onNextCalendarMonth = viewModel::nextCalendarMonth,
        onToggleBalancesHidden = { viewModel.toggleBalancesHidden(state.balancesHidden) },
        onSaveCard = { id, bank, balance, holder, number, cvv, validThru, style, existing ->
            viewModel.saveBankCard(id, bank, balance, holder, number, cvv, validThru, style, existing)
        },
        onDeleteCard = { card -> viewModel.deleteBankCard(card) },
        onRestoreCard = { card -> viewModel.restoreBankCard(card) },
        onDecryptCard = { card -> viewModel.decryptCardDetails(card) },
        onSetCardPin = { pin, onDone -> viewModel.setCardVaultPin(pin, onDone) },
        onVerifyCardPin = { pin, onResult -> viewModel.verifyCardVaultPin(pin, onResult) },
        onShowMessage = onShowMessage,
        onShowUndoMessage = onShowUndoMessage,
        updateState = updateState,
        installedVersion = installedVersion,
        onUpdateClick = onUpdateClick,
        onCardFocusBounds = onCardFocusBounds,
        onTimelineItemClick = { item ->
            when (item) {
                is TimelineActivityItem.ShiftActivity -> onNavigateToDuties()
                is TimelineActivityItem.ExpenseActivity -> onNavigateToExpense()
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
                            "Paid ${formatHomeCurrency(state.currencySymbol, amountPaid)} for ${activeLoan.name}"
                        )
                    }
                }
                payingLoan = null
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
    onDismissNotification: (InAppNotificationItem) -> Unit = {},
    onNotificationItemClick: (InAppNotificationItem) -> Unit = {},
    onDismissHeadsUpToast: (String) -> Unit = {},
    onTimelineItemClick: (TimelineActivityItem) -> Unit = {},
    onNavigateToDuties: () -> Unit = {},
    onNavigateToExpense: () -> Unit = {},
    onNavigateToRecentActivity: () -> Unit = {},
    onNavigateToRecurringBills: () -> Unit = {},
    onOpenLoans: () -> Unit = {},
    onOpenUtang: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onLogShiftClick: () -> Unit = onNavigateToDuties,
    onPreviousCalendarMonth: () -> Unit = {},
    onNextCalendarMonth: () -> Unit = {},
    onToggleBalancesHidden: () -> Unit = {},
    onSaveCard: (
        id: Long,
        bankName: String,
        balance: Double,
        cardholderName: String,
        plainCardNumber: String,
        plainCvv: String,
        plainValidThru: String,
        style: BankCardStyleSpec,
        existing: BankCardEntity?
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onDeleteCard: (BankCardEntity) -> Unit = {},
    onRestoreCard: (BankCardEntity) -> Unit = {},
    onDecryptCard: (BankCardEntity) -> Triple<String, String, String> = { Triple("", "", "") },
    onSetCardPin: (String, () -> Unit) -> Unit = { _, done -> done() },
    onVerifyCardPin: (String, (Boolean) -> Unit) -> Unit = { _, res -> res(false) },
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) },
    updateState: UpdateState = UpdateState.Idle,
    installedVersion: String = "",
    onUpdateClick: (() -> Unit)? = null,
    onCardFocusBounds: (Rect) -> Unit = {},
    notificationReferenceTimeMillis: Long? = null,
    listState: LazyListState = rememberLazyListState()
) {
    val currency = state.currencySymbol

    val hasOpenIous = state.openIouCount > 0 || state.owedToMeTotal > 0.004 || state.iOweTotal > 0.004
    val attentionItems = remember(
        state.pendingSplitsOwed,
        state.pendingSplitBillCount,
        state.balancesHidden,
        state.backupNudgeSubtitle,
        hasOpenIous,
        currency
    ) {
        buildList {
            if (state.pendingSplitsOwed > 0.0 && hasOpenIous) {
                add(
                    HomeAttentionItem(
                        id = "pending_splits",
                        title = if (state.balancesHidden) {
                            "${currency.trim()} •••• owed to you"
                        } else {
                            "${formatHomeCurrency(currency, state.pendingSplitsOwed)} owed to you"
                        },
                        subtitle = "",
                        icon = PhosphorIcons.CallSplit,
                        onClick = onOpenPendingSplits
                    )
                )
            }
            state.backupNudgeSubtitle?.let { nudgeSub ->
                add(
                    HomeAttentionItem(
                        id = "backup_nudge",
                        title = "Back up your data",
                        subtitle = nudgeSub,
                        icon = PhosphorIcons.CloudUpload,
                        onClick = onOpenSettings
                    )
                )
            }
        }
    }

    val colors = ShiftlyColors.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val backdropState = rememberShiftlyFrostedBackdropState()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }
    val frostProgressState = animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 140, easing = ShiftlyMotion.FluidEasing),
        label = "homeFrostedTopBarProgress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shiftlyFrostedBackdropSource(backdropState)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentPadding = PaddingValues(
                    top = statusBarTop + ShiftlyFrostedTabTopBarHeight + 12.dp,
                    bottom = navBarBottomPadding + 108.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item(key = "stacked_card_wallet", contentType = "stacked_card_wallet") {
                    HomeStackedCardWallet(
                        cards = state.bankCards,
                        cardLiveBalances = state.bankCardLiveBalances,
                        currencySymbol = currency,
                        balancesHidden = state.balancesHidden,
                        hasCardVaultPin = state.hasCardVaultPin,
                        onSaveCard = onSaveCard,
                        onDeleteCard = onDeleteCard,
                        onRestoreCard = onRestoreCard,
                        onDecryptCard = onDecryptCard,
                        onSetPin = onSetCardPin,
                        onVerifyPin = onVerifyCardPin,
                        onShowMessage = onShowMessage,
                        onShowUndoMessage = onShowUndoMessage
                    )
                }

                item(key = "cash_flow_hero_card", contentType = "cash_flow_hero_card") {
                    HomeCashFlowHeroCard(
                        state = state,
                        onCardClickWithBounds = { bounds ->
                            onCardFocusBounds(bounds)
                            onNavigateToExpense()
                        }
                    )
                }

                item(key = "pay_and_loans_row", contentType = "pay_and_loans_row") {
                    HomePayAndLoansRow(
                        cutoffSummary = state.cutoffSummary,
                        activeLoans = state.activeLoans,
                        openIouCount = state.openIouCount,
                        owedToMeTotal = state.owedToMeTotal,
                        iOweTotal = state.iOweTotal,
                        pendingSplitsOwed = state.pendingSplitsOwed,
                        currencySymbol = currency,
                        balancesHidden = state.balancesHidden,
                        currentMonth = state.currentMonth,
                        currentMonthShiftDays = state.currentMonthShiftDays,
                        loggedShiftEpochDays = state.loggedShiftEpochDays,
                        onPreviousMonth = onPreviousCalendarMonth,
                        onNextMonth = onNextCalendarMonth,
                        onPayClick = onNavigateToDuties,
                        onLoansClick = onOpenLoans,
                        onIouClick = onOpenUtang,
                        onPendingSplitsClick = onOpenPendingSplits,
                        onPayClickWithBounds = { bounds ->
                            onCardFocusBounds(bounds)
                            onNavigateToDuties()
                        },
                        onLoansClickWithBounds = { bounds ->
                            onCardFocusBounds(bounds)
                            onOpenLoans()
                        },
                        onIouClickWithBounds = { bounds ->
                            onCardFocusBounds(bounds)
                            onOpenUtang()
                        },
                        onPendingSplitsClickWithBounds = { bounds ->
                            onCardFocusBounds(bounds)
                            onOpenPendingSplits()
                        }
                    )
                }

                if (state.dueSoonBill != null || attentionItems.isNotEmpty()) {
                    item(key = "reminders_group", contentType = "reminders_group") {
                        HomeRemindersCard(
                            dueSoonBill = state.dueSoonBill,
                            attentionItems = attentionItems,
                            currencySymbol = currency,
                            balancesHidden = state.balancesHidden,
                            onBillClick = onNavigateToRecurringBills,
                            onCardBoundsClick = onCardFocusBounds
                        )
                    }
                }
            }
        }

        // Frosted glass top bar matching Tools screen
        ShiftlyFrostedGlassSurface(
            backdropState = backdropState,
            frostProgressProvider = { frostProgressState.value },
            showBottomHairline = true,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(statusBarTop + ShiftlyFrostedTabTopBarHeight)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(ShiftlyFrostedTabTopBarHeight),
                contentAlignment = Alignment.Center
            ) {
                HomeAppBarHeader(
                    unreadCount = state.unreadNotificationCount,
                    isInboxOpen = isInboxOpen,
                    balancesHidden = state.balancesHidden,
                    onNotificationClick = onNotificationClick,
                    onSettingsClick = onOpenSettings,
                    updateState = updateState,
                    installedVersion = installedVersion,
                    onUpdateClick = onUpdateClick
                )
            }
        }

        if (isInboxOpen) {
            NotificationInboxBottomSheet(
                notifications = state.notifications,
                onDismiss = onDismissInbox,
                onClearAll = onClearAllNotifications,
                onDismissItem = onDismissNotification,
                onItemClick = onNotificationItemClick,
                referenceTimeMillis = notificationReferenceTimeMillis
            )
        }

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
        currencySymbol = "₱",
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
                label = "1st Cutoff × Dec 1 to 15"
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
                monthlyInstallment = 3750.0,
                paidMonths = 2,
                totalMonths = 12,
                progressFraction = 2f / 12f,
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

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Home Trensit Monochrome OLED")
@Composable
private fun HomeScreenPreview() {
    val today = LocalDate.of(2026, 12, 8)
    val nowMillis = today.atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val sampleNotifications = listOf(
        InAppNotificationItem(
            id = "n1",
            eventKey = "shift_reminder_1",
            type = InAppNotificationType.SHIFT_REMINDER,
            title = "Log Shift Reminder",
            message = "Did you work today? Tap to log your shift hours.",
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

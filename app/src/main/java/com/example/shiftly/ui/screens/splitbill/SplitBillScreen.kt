package com.example.shiftly.ui.screens.splitbill

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.utils.WalletBalanceCalculator
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingAddBar
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingBarBottomClearance
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyMonthYearPickerSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyDialogEntrance
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SplitBillScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) }
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val viewModel: SplitBillViewModel = viewModel(factory = SplitBillViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val walletOptions = rememberQuickAddWalletOptions(repository)
    val haptics = rememberShiftlyHaptics()
    val listState = rememberLazyListState()

    var showNewSplitSheet by remember { mutableStateOf(false) }
    var pendingDeleteBill by remember { mutableStateOf<SplitBillEntity?>(null) }
    var pendingMySharePay by remember { mutableStateOf<Pair<SplitBillEntity, SplitParticipantEntity>?>(null) }

    SplitBillScreenContent(
        state = state,
        onBack = onBack,
        listState = listState,
        onSelectMonthYear = { year, month -> viewModel.selectMonthYear(year, month) },
        onOpenNewSplit = { showNewSplitSheet = true },
        onToggleParticipantPaid = { bill, participant ->
            haptics.lightTick()
            val willBePaid = !participant.hasPaid
            if (participant.isCurrentUser && willBePaid) {
                pendingMySharePay = bill to participant
            } else {
                viewModel.toggleParticipantPaid(bill, participant)
                val personName = if (participant.isCurrentUser && participant.personLabel.equals("You", ignoreCase = true)) {
                    "Your share"
                } else {
                    participant.personLabel
                }
                val statusMsg = if (willBePaid) "$personName marked paid" else "$personName marked unpaid"
                onShowUndoMessage(
                    statusMsg,
                    { viewModel.toggleParticipantPaid(bill, participant.copy(hasPaid = willBePaid)) },
                    {}
                )
            }
        },
        onRenameParticipant = { participant, newName ->
            haptics.lightTick()
            viewModel.renameParticipant(participant.id, newName)
        },
        onShareBill = { item ->
            val shareText = formatSplitBillShareText(item, state.currencySymbol)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, item.bill.title)
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            val launched = runCatching {
                context.startActivity(Intent.createChooser(sendIntent, "Share split breakdown"))
            }.isSuccess
            if (!launched) {
                onShowMessage("No app available to share")
            }
        },
        onDeleteBill = { pendingDeleteBill = it }
    )

    pendingMySharePay?.let { (bill, participant) ->
        val defaultWalletKey = walletOptions.firstOrNull()?.key ?: WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY
        QuickAddWalletPickerSheet(
            wallets = walletOptions,
            selectedWalletKey = defaultWalletKey,
            currencySymbol = state.currencySymbol,
            enteredAmount = participant.amountOwed,
            title = "Pay your share with",
            onSelect = { chosen ->
                viewModel.toggleParticipantPaid(bill, participant, walletName = chosen.key)
                pendingMySharePay = null
                onShowMessage(
                    "Logged ${formatHomeCurrency(state.currencySymbol, participant.amountOwed)} from ${chosen.displayName}"
                )
            },
            onAddWallet = {
                pendingMySharePay = null
                onOpenWallets()
            },
            onDismiss = { pendingMySharePay = null }
        )
    }

    if (showNewSplitSheet) {
        NewSplitBillBottomSheet(
            currencySymbol = state.currencySymbol,
            onDismiss = { showNewSplitSheet = false },
            onSaveSplitBill = { title, totalAmount, personCount, participantNames, customShares ->
                haptics.lightTick()
                viewModel.createSplitBill(
                    rawTitle = title,
                    totalAmount = totalAmount,
                    personCount = personCount,
                    participantNames = participantNames,
                    customShares = customShares
                )
                showNewSplitSheet = false
                onShowMessage("Split bill saved")
            }
        )
    }

    pendingDeleteBill?.let { billToDelete ->
        if (billToDelete.isLoggedToExpense) {
            val dismissDialog: () -> Unit = { pendingDeleteBill = null }
            val dividerColor = colors.divider
            Dialog(
                onDismissRequest = dismissDialog,
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(shiftlySheetScrimColor())
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = dismissDialog
                        )
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = ShiftlyShapes.Card,
                        color = colors.sheetSurface,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .widthIn(max = 340.dp)
                            .fillMaxWidth()
                            .shiftlyDialogEntrance()
                            .clip(ShiftlyShapes.Card)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Delete split bill?",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "\"${billToDelete.title}\" also logged an expense. Delete both or keep the expense?",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textSecondary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(dividerColor)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        viewModel.deleteSplitBill(billToDelete, deleteLinkedExpense = true)
                                        pendingDeleteBill = null
                                        onShowMessage("Split bill and expense deleted")
                                    }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Delete both",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.coralTextOnSurface
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(dividerColor)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        viewModel.deleteSplitBill(billToDelete, deleteLinkedExpense = false)
                                        pendingDeleteBill = null
                                        onShowMessage("Split bill deleted; expense kept")
                                    }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Keep expense",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(dividerColor)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        dismissDialog()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Cancel",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            ShiftlyDeleteConfirmDialog(
                title = "Delete split bill?",
                message = "Delete \"${billToDelete.title}\"?",
                onDismiss = { pendingDeleteBill = null },
                onConfirm = {
                    haptics.lightTick()
                    viewModel.deleteSplitBill(billToDelete, deleteLinkedExpense = false)
                    pendingDeleteBill = null
                    onShowMessage("Split bill deleted")
                }
            )
        }
    }
}

@Composable
fun SplitBillScreenContent(
    state: SplitBillUiState,
    onOpenNewSplit: () -> Unit,
    onToggleParticipantPaid: (SplitBillEntity, SplitParticipantEntity) -> Unit,
    onRenameParticipant: (SplitParticipantEntity, String) -> Unit,
    onDeleteBill: (SplitBillEntity) -> Unit,
    onShareBill: (SplitBillWithParticipants) -> Unit = {},
    onBack: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    onSelectMonthYear: (Int, Int) -> Unit = { _, _ -> }
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val dayHeaderFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMMM d, yyyy", locale) }
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var showMonthYearPicker by remember { mutableStateOf(false) }

    val groupedByDay = remember(state.billsWithParticipants) {
        state.billsWithParticipants
            .groupBy { LocalDate.ofEpochDay(it.bill.dateEpochDay) }
            .entries
            .sortedByDescending { it.key }
    }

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
                .shiftlyFrostedBackdropSource(backdropState)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 12.dp,
                    end = 16.dp,
                    bottom = navBarBottomPadding + ShiftlyFrostedFloatingBarBottomClearance
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // Flat Pending hero card
            item(key = "split_summary", contentType = "summary") {
                SplitBillSummaryCard(
                    currencySymbol = state.currencySymbol,
                    balancesHidden = state.balancesHidden,
                    totalPendingAmount = state.totalPendingAmount,
                    activeSplitBillCount = state.activeSplitBillCount,
                    paidParticipantsCount = state.paidParticipantsCount,
                    totalParticipantsCount = state.totalParticipantsCount
                )
            }

            if (groupedByDay.isEmpty()) {
                item(key = "sheet_empty", contentType = "sheet_empty") {
                    Box(
    modifier = Modifier
        .animateItem(
            fadeInSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeInSpec(),
            placementSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listPlacementSpec(),
            fadeOutSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeOutSpec()
        )
        .fillMaxWidth()
) {
                        SplitBillEmptyCard(onAddSplit = onOpenNewSplit)
                    }
                }
            } else {
                item(key = "split_history_collapsible", contentType = "split_history") {
                    var isHistoryExpanded by androidx.compose.runtime.saveable.rememberSaveable {
                        mutableStateOf(true)
                    }
                    val totalSplits = remember(groupedByDay) { groupedByDay.sumOf { it.value.size } }
                    val reduceMotionSplit = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader(
                            title = "Split history",
                            countLabel = if (totalSplits == 1) "1 bill" else "$totalSplits bills",
                            expanded = isHistoryExpanded,
                            onToggle = { isHistoryExpanded = !isHistoryExpanded }
                        )
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isHistoryExpanded,
                            enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionSplit),
                            exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionSplit)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                groupedByDay.forEach { (date, dayBills) ->
                                    val dayHeaderLabel = remember(date, dayHeaderFormatter) {
                                        date.format(dayHeaderFormatter)
                                    }
                                    var isDayExpanded by androidx.compose.runtime.saveable.rememberSaveable(date.toEpochDay()) {
                                        mutableStateOf(true)
                                    }
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader(
                                            title = dayHeaderLabel,
                                            countLabel = "${dayBills.size}",
                                            expanded = isDayExpanded,
                                            onToggle = { isDayExpanded = !isDayExpanded }
                                        )
                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = isDayExpanded,
                                            enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionSplit),
                                            exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionSplit)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                dayBills.forEach { billWithParticipants ->
                                                    SplitBillLogItemCard(
                                                        item = billWithParticipants,
                                                        currencySymbol = state.currencySymbol,
                                                        balancesHidden = state.balancesHidden,
                                                        onToggleParticipantPaid = { participant ->
                                                            onToggleParticipantPaid(billWithParticipants.bill, participant)
                                                        },
                                                        onRenameParticipant = onRenameParticipant,
                                                        onShareBill = onShareBill,
                                                        onDeleteBill = onDeleteBill
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        // Frosted glass top bar
        ShiftlyFrostedSubScreenTopBar(
            title = "Split bill",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = {
                        haptics.lightTick()
                        showMonthYearPicker = true
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.CalendarToday,
                        contentDescription = "Select month and year",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Borderless frosted glass floating bottom nav bar for + Split Bill
        ShiftlyFrostedFloatingAddBar(
            label = "Split Bill",
            onClick = onOpenNewSplit,
            backdropState = backdropState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showMonthYearPicker) {
        ShiftlyMonthYearPickerSheet(
            selectedMonth = state.selectedMonth,
            availableYears = state.availableYears,
            onSelectMonthYear = { year, month ->
                onSelectMonthYear(year, month)
                showMonthYearPicker = false
            },
            onDismiss = { showMonthYearPicker = false }
        )
    }
}

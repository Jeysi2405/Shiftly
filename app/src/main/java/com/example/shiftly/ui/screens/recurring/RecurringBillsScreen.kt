package com.example.shiftly.ui.screens.recurring

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingAddBar
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingBarBottomClearance
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.utils.WalletBalanceCalculator
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

@Composable
fun RecurringBillsScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) }
) {
    val viewModel: RecurringBillsViewModel = viewModel(factory = RecurringBillsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val walletOptions = rememberQuickAddWalletOptions(repository)
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    var showAddSheet by remember { mutableStateOf(false) }
    var editingBill by remember { mutableStateOf<RecurringBillEntity?>(null) }
    var pendingDeleteBill by remember { mutableStateOf<RecurringBillEntity?>(null) }
    var payingBillItem by remember { mutableStateOf<RecurringBillUiItem?>(null) }

    RecurringBillsScreenContent(
        state = state,
        onBack = onBack,
        onAddBillClick = { showAddSheet = true },
        onEditBillClick = { editingBill = it },
        onMarkPaidClick = { item ->
            haptics.lightTick()
            payingBillItem = item
        }
    )

    payingBillItem?.let { item ->
        val defaultWalletKey = walletOptions.firstOrNull()?.key ?: WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY
        QuickAddWalletPickerSheet(
            wallets = walletOptions,
            selectedWalletKey = defaultWalletKey,
            currencySymbol = state.currencySymbol,
            enteredAmount = item.entity.amount,
            title = "Pay ${item.entity.title} with",
            onSelect = { chosenWallet ->
                viewModel.markBillPaid(item.entity, chosenWallet.key)
                payingBillItem = null
                onShowMessage(
                    "Paid ${formatHomeCurrency(state.currencySymbol, item.entity.amount)} from ${chosenWallet.displayName}"
                )
            },
            onAddWallet = {
                payingBillItem = null
                onOpenWallets()
            },
            onDismiss = { payingBillItem = null }
        )
    }

    if (showAddSheet) {
        AddEditRecurringBillSheet(
            currencySymbol = state.currencySymbol,
            availableCategories = state.availableCategories,
            editingBill = null,
            onDismiss = { showAddSheet = false },
            onSave = { title, amount, category, dueDayOfMonth, note ->
                haptics.lightTick()
                var createdId = 0L
                viewModel.saveBill(
                    existing = null,
                    title = title,
                    amount = amount,
                    category = category,
                    dueDayOfMonth = dueDayOfMonth,
                    note = note,
                    onInserted = { id -> createdId = id }
                )
                showAddSheet = false
                onShowUndoMessage(
                    "Added $title",
                    { viewModel.deleteBillById(createdId) },
                    {}
                )
            }
        )
    }

    editingBill?.let { target ->
        AddEditRecurringBillSheet(
            currencySymbol = state.currencySymbol,
            availableCategories = state.availableCategories,
            editingBill = target,
            onDismiss = { editingBill = null },
            onSave = { title, amount, category, dueDayOfMonth, note ->
                haptics.lightTick()
                viewModel.saveBill(
                    existing = target,
                    title = title,
                    amount = amount,
                    category = category,
                    dueDayOfMonth = dueDayOfMonth,
                    note = note
                )
                editingBill = null
                onShowUndoMessage(
                    "Updated $title",
                    { viewModel.restoreBill(target) },
                    {}
                )
            },
            onDelete = {
                editingBill = null
                pendingDeleteBill = target
            }
        )
    }

    pendingDeleteBill?.let { target ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete recurring bill?",
            message = "Delete \"${target.title}\" (${formatHomeCurrency(state.currencySymbol, target.amount)})?",
            confirmLabel = "Delete",
            confirmButtonColor = colors.coralBright,
            onDismiss = { pendingDeleteBill = null },
            onConfirm = {
                haptics.lightTick()
                viewModel.deleteBill(target)
                pendingDeleteBill = null
                onShowUndoMessage(
                    "Deleted ${target.title}",
                    { viewModel.restoreBill(target) },
                    {}
                )
            }
        )
    }
}

@Composable
fun RecurringBillsScreenContent(
    state: RecurringBillsUiState,
    onBack: () -> Unit,
    onAddBillClick: () -> Unit,
    onEditBillClick: (RecurringBillEntity) -> Unit,
    onMarkPaidClick: (RecurringBillUiItem) -> Unit
) {
    val colors = ShiftlyColors.current
    val listState = rememberLazyListState()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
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
            item(key = "summary", contentType = "summary") {
                RecurringBillsSummaryCard(state = state)
            }

            if (state.unpaidBills.isEmpty() && state.paidBills.isEmpty()) {
                item(key = "empty_state", contentType = "empty_state") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyCard(ShiftlyShapes.Card)
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.EventRepeat,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "No recurring bills yet",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tap + Add Bill below to track monthly bills",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 13.sp
                            ),
                            color = colors.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                if (state.unpaidBills.isNotEmpty()) {
                    item(key = "unpaid_section", contentType = "bill_group") {
                        Box(
    modifier = Modifier
        .animateItem(
            fadeInSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeInSpec(),
            placementSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listPlacementSpec(),
            fadeOutSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeOutSpec()
        )
        .fillMaxWidth()
) {
                            RecurringBillsGroupSection(
                                header = "Due this month",
                                items = state.unpaidBills,
                                currencySymbol = state.currencySymbol,
                                balancesHidden = state.balancesHidden,
                                onItemClick = { onEditBillClick(it.entity) },
                                onMarkPaidClick = onMarkPaidClick
                            )
                        }
                    }
                }

                if (state.paidBills.isNotEmpty()) {
                    item(key = "paid_section", contentType = "bill_group") {
                        var isPaidExpanded by androidx.compose.runtime.saveable.rememberSaveable {
                            mutableStateOf(false)
                        }
                        val reduceMotionPaid = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                        Column(
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = com.example.shiftly.ui.theme.ShiftlyMotion.listFadeOutSpec()
                                )
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader(
                                title = "Paid this month",
                                countLabel = "${state.paidBills.size}",
                                expanded = isPaidExpanded,
                                onToggle = { isPaidExpanded = !isPaidExpanded }
                            )
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isPaidExpanded,
                                enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionPaid),
                                exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionPaid)
                            ) {
                                RecurringBillsGroupSection(
                                    header = "",
                                    items = state.paidBills,
                                    currencySymbol = state.currencySymbol,
                                    balancesHidden = state.balancesHidden,
                                    onItemClick = { onEditBillClick(it.entity) },
                                    onMarkPaidClick = onMarkPaidClick
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        // Frosted glass top bar
        ShiftlyFrostedSubScreenTopBar(
            title = "Recurring bills",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Borderless frosted glass floating bottom nav bar for + Add Bill
        ShiftlyFrostedFloatingAddBar(
            label = "Add Bill",
            onClick = onAddBillClick,
            backdropState = backdropState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun RecurringBillsGroupSection(
    header: String,
    items: List<RecurringBillUiItem>,
    currencySymbol: String,
    balancesHidden: Boolean,
    onItemClick: (RecurringBillUiItem) -> Unit,
    onMarkPaidClick: (RecurringBillUiItem) -> Unit
) {
    val colors = ShiftlyColors.current
    val dividerColor = colors.divider
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (header.isNotBlank()) {
            Text(
                text = header,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .semantics { heading() }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyCard(ShiftlyShapes.Card)
        ) {
            items.forEachIndexed { idx, item ->
                RecurringBillRowItem(
                    item = item,
                    currencySymbol = currencySymbol,
                    balancesHidden = balancesHidden,
                    onClick = { onItemClick(item) },
                    onMarkPaid = { onMarkPaidClick(item) }
                )
                if (idx < items.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(1.dp)
                            .background(dividerColor)
                    )
                }
            }
        }
    }
}

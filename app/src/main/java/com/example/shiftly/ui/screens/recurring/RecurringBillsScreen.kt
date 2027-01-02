package com.example.shiftly.ui.screens.recurring

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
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
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.utils.WalletBalanceCalculator
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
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
            title = "Delete bill?",
            message = "Remove \"${target.title}\"?",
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
                    val haptics = rememberShiftlyHaptics()
                    val cardShape = RoundedCornerShape(22.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyLightCardElevation(cardShape)
                            .clip(cardShape)
                            .background(colors.card, cardShape)
                            .border(0.5.dp, colors.divider, cardShape)
                            .padding(vertical = 32.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.EventRepeat,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "No recurring bills yet",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Track rent, utilities, and subscriptions so you never miss a due date",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            ),
                            color = colors.textMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(CircleShape)
                                .background(brush = colors.accentBrush(), shape = CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    onAddBillClick()
                                }
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Add bill",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.onAccent
                            )
                        }
                    }
                }
            } else {
                if (state.unpaidBills.isNotEmpty()) {
                    item(key = "unpaid_section", contentType = "bill_group") {
                        Box(
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = ShiftlyMotion.listFadeOutSpec()
                                )
                                .fillMaxWidth()
                        ) {
                            RecurringBillsGroupSection(
                                header = "Due",
                                items = state.unpaidBills,
                                subtotal = state.unpaidTotal,
                                subtotalColor = colors.coralTextOnSurface,
                                currencySymbol = state.currencySymbol,
                                balancesHidden = state.balancesHidden,
                                collapsible = false,
                                expanded = true,
                                onToggle = {},
                                onItemClick = { onEditBillClick(it.entity) },
                                onMarkPaidClick = onMarkPaidClick
                            )
                        }
                    }
                }

                if (state.paidBills.isNotEmpty()) {
                    item(key = "paid_section", contentType = "bill_group") {
                        var isPaidExpanded by rememberSaveable { mutableStateOf(state.unpaidBills.isEmpty()) }
                        val paidTotal = remember(state.paidBills) {
                            state.paidBills.sumOf { it.entity.amount.coerceAtLeast(0.0) }
                        }
                        Box(
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = ShiftlyMotion.listFadeOutSpec()
                                )
                                .fillMaxWidth()
                        ) {
                            RecurringBillsGroupSection(
                                header = "Paid this month",
                                items = state.paidBills,
                                subtotal = paidTotal,
                                subtotalColor = colors.mintTextOnSurface,
                                currencySymbol = state.currencySymbol,
                                balancesHidden = state.balancesHidden,
                                collapsible = true,
                                expanded = isPaidExpanded,
                                onToggle = { isPaidExpanded = !isPaidExpanded },
                                onItemClick = { onEditBillClick(it.entity) },
                                onMarkPaidClick = onMarkPaidClick
                            )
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
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

@Composable
private fun RecurringBillsGroupSection(
    header: String,
    items: List<RecurringBillUiItem>,
    subtotal: Double,
    subtotalColor: androidx.compose.ui.graphics.Color,
    currencySymbol: String,
    balancesHidden: Boolean,
    collapsible: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onItemClick: (RecurringBillUiItem) -> Unit,
    onMarkPaidClick: (RecurringBillUiItem) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val dividerColor = colors.divider
    val cardShape = RoundedCornerShape(22.dp)
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduceMotion) tween(0) else ShiftlyMotion.snappyControlSpring(),
        label = "billsGroupChevron"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .then(
                    if (collapsible) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button
                        ) {
                            haptics.lightTick()
                            onToggle()
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = header,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${items.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ).tabular(),
                        color = colors.textSecondary
                    )
                }
                if (collapsible) {
                    Icon(
                        imageVector = PhosphorIcons.ArrowDown,
                        contentDescription = if (expanded) "Collapse $header" else "Expand $header",
                        tint = colors.textMuted,
                        modifier = Modifier
                            .size(15.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }
            }

            Text(
                text = if (balancesHidden) "$cleanSymbol ••••" else formatHomeCurrency(cleanSymbol, subtotal),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ).tabular(),
                color = if (balancesHidden) colors.textMuted else subtotalColor
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = ShiftlyMotion.expandEnter(reduceMotion),
            exit = ShiftlyMotion.shrinkExit(reduceMotion)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shiftlyLightCardElevation(cardShape)
                    .clip(cardShape)
                    .background(colors.card, cardShape)
                    .border(0.5.dp, colors.divider, cardShape)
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
                                .padding(start = 68.dp, end = 16.dp)
                                .height(0.5.dp)
                                .background(dividerColor)
                        )
                    }
                }
            }
        }
    }
}

package com.example.shiftly.ui.screens.recurring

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.EventRepeat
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.rememberShiftlyHaptics

@Composable
fun RecurringBillsScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) }
) {
    val viewModel: RecurringBillsViewModel = viewModel(factory = RecurringBillsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    var showAddSheet by remember { mutableStateOf(false) }
    var editingBill by remember { mutableStateOf<RecurringBillEntity?>(null) }
    var pendingDeleteBill by remember { mutableStateOf<RecurringBillEntity?>(null) }

    RecurringBillsScreenContent(
        state = state,
        onBack = onBack,
        onAddBillClick = { showAddSheet = true },
        onEditBillClick = { editingBill = it },
        onMarkPaidClick = { item ->
            haptics.lightTick()
            viewModel.markBillPaid(item.entity)
            onShowMessage(
                "Logged ${formatHomeCurrency(state.currencySymbol, item.entity.amount)} for ${item.entity.title}"
            )
        }
    )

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
    val haptics = rememberShiftlyHaptics()
    val listState = rememberLazyListState()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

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
                bottom = navBarBottomPadding + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "summary", contentType = "summary") {
                RecurringBillsSummaryCard(state = state)
            }

            if (state.unpaidBills.isEmpty() && state.paidBills.isEmpty()) {
                item(key = "empty_state", contentType = "empty_state") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EventRepeat,
                            contentDescription = null,
                            tint = colors.textMuted.copy(alpha = 0.7f),
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "No recurring bills yet",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tap + New to track monthly bills.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TikTokSansFontFamily,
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

                if (state.paidBills.isNotEmpty()) {
                    item(key = "paid_section", contentType = "bill_group") {
                        RecurringBillsGroupSection(
                            header = "Paid this month",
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

        // Sticky header with black scroll fade
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onBack()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary
                        )
                    }
                    Text(
                        text = "Recurring bills",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                }

                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                        .clip(CircleShape)
                        .background(colors.navActivePillFill)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            onAddBillClick()
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = colors.azureAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "New",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.azureAccent
                    )
                }
            }

            val showTopFade by remember(listState) {
                derivedStateOf { listState.canScrollBackward }
            }
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
                label = "recurringTopFade"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .graphicsLayer { alpha = topFadeAlpha }
                    .background(
                        Brush.verticalGradient(
                            listOf(colors.background, colors.background.copy(alpha = 0.7f), Color.Transparent)
                        )
                    )
            )
        }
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
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = header,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = colors.textMuted,
            modifier = Modifier
                .padding(horizontal = 2.dp)
                .semantics { heading() }
        )

        // Unboxed rows directly on pure black, no dividers
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items.forEach { item ->
                RecurringBillRowItem(
                    item = item,
                    currencySymbol = currencySymbol,
                    balancesHidden = balancesHidden,
                    onClick = { onItemClick(item) },
                    onMarkPaid = { onMarkPaidClick(item) }
                )
            }
        }
    }
}

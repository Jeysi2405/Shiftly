package com.example.shiftly.ui.screens.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyEmptyState
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.theme.MutedText
import com.example.shiftly.ui.theme.NegativeRed
import com.example.shiftly.ui.theme.OledCanvasBlack
import com.example.shiftly.ui.theme.OledFlatSurface
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.SoraFontFamily
import com.example.shiftly.utils.ShiftlyFormatters

@Composable
fun RecurringBillsScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: RecurringBillsViewModel = viewModel(factory = RecurringBillsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    var showAddSheet by remember { mutableStateOf(false) }
    var editingBill by remember { mutableStateOf<RecurringBillEntity?>(null) }
    var pendingDeleteBill by remember { mutableStateOf<RecurringBillEntity?>(null) }

    RecurringBillsScreenContent(
        state = state,
        onBack = onBack,
        onAddBillClick = { showAddSheet = true },
        onEditBillClick = { editingBill = it },
        onMarkPaidClick = { item ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.markBillPaid(item.entity)
            onShowMessage(
                "Logged ${ShiftlyFormatters.formatCurrency(state.currencySymbol, item.entity.amount)} for ${item.entity.title}"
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
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.saveBill(
                    existing = null,
                    title = title,
                    amount = amount,
                    category = category,
                    dueDayOfMonth = dueDayOfMonth,
                    note = note
                )
                showAddSheet = false
                onShowMessage("Recurring bill added")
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
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.saveBill(
                    existing = target,
                    title = title,
                    amount = amount,
                    category = category,
                    dueDayOfMonth = dueDayOfMonth,
                    note = note
                )
                editingBill = null
                onShowMessage("Recurring bill updated")
            },
            onDelete = {
                editingBill = null
                pendingDeleteBill = target
            }
        )
    }

    pendingDeleteBill?.let { target ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Recurring Bill?",
            message = "Delete \"${target.title}\" (${ShiftlyFormatters.formatCurrency(state.currencySymbol, target.amount)})?",
            confirmLabel = "Delete",
            confirmButtonColor = NegativeRed,
            onDismiss = { pendingDeleteBill = null },
            onConfirm = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.deleteBill(target)
                pendingDeleteBill = null
                onShowMessage("Recurring bill deleted")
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledCanvasBlack)
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Recurring Bills",
            onBack = onBack,
            trailing = {
                ShiftlySecondaryTextButton(
                    text = "New",
                    onClick = onAddBillClick,
                    leadingIcon = {
                        ShiftlyAnimatedIcon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.azureAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "summary", contentType = "summary") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    RecurringBillsSummaryCard(state = state)
                }
            }

            if (state.unpaidBills.isEmpty() && state.paidBills.isEmpty()) {
                item(key = "empty_state", contentType = "empty_state") {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ShiftlyEmptyState(
                            imageVector = Icons.Outlined.EventRepeat,
                            title = "No recurring bills yet",
                            subtitle = "Track monthly rent, Wi-Fi, electricity, and subscriptions in one place.",
                            actionText = "Add Bill",
                            onAction = onAddBillClick
                        )
                    }
                }
            } else {
                if (state.unpaidBills.isNotEmpty()) {
                    item(key = "unpaid_section", contentType = "bill_group") {
                        RecurringBillsGroupSection(
                            header = "DUE THIS MONTH",
                            items = state.unpaidBills,
                            currencySymbol = state.currencySymbol,
                            onItemClick = { onEditBillClick(it.entity) },
                            onMarkPaidClick = onMarkPaidClick
                        )
                    }
                }

                if (state.paidBills.isNotEmpty()) {
                    item(key = "paid_section", contentType = "bill_group") {
                        RecurringBillsGroupSection(
                            header = "PAID THIS MONTH",
                            items = state.paidBills,
                            currencySymbol = state.currencySymbol,
                            onItemClick = { onEditBillClick(it.entity) },
                            onMarkPaidClick = onMarkPaidClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecurringBillsGroupSection(
    header: String,
    items: List<RecurringBillUiItem>,
    currencySymbol: String,
    onItemClick: (RecurringBillUiItem) -> Unit,
    onMarkPaidClick: (RecurringBillUiItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = header,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = SoraFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp
            ),
            color = MutedText,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .semantics { heading() }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .oledFlatSurface(
                    shape = RoundedCornerShape(24.dp),
                    backgroundColor = OledFlatSurface,
                    borderColor = OledHairlineBorder
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                items.forEachIndexed { index, item ->
                    RecurringBillRowItem(
                        item = item,
                        currencySymbol = currencySymbol,
                        onClick = { onItemClick(item) },
                        onMarkPaid = { onMarkPaidClick(item) }
                    )
                    if (index < items.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    }
                }
            }
        }
    }
}

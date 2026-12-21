package com.example.shiftly.ui.screens.splitbill

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyMonthYearPickerSheet
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SplitBillScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
) {
    val colors = ShiftlyColors.current
    val viewModel: SplitBillViewModel = viewModel(factory = SplitBillViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberShiftlyHaptics()
    val listState = rememberLazyListState()

    var showNewSplitSheet by remember { mutableStateOf(false) }
    var pendingDeleteBill by remember { mutableStateOf<SplitBillEntity?>(null) }

    SplitBillScreenContent(
        state = state,
        onBack = onBack,
        listState = listState,
        onSelectMonthYear = { year, month -> viewModel.selectMonthYear(year, month) },
        onOpenNewSplit = { showNewSplitSheet = true },
        onToggleParticipantPaid = { bill, participant ->
            haptics.lightTick()
            val willBePaid = !participant.hasPaid
            viewModel.toggleParticipantPaid(bill, participant)
            if (participant.isCurrentUser && willBePaid) {
                onShowMessage("Marked paid & logged to Expenses")
            }
        },
        onRenameParticipant = { participant, newName ->
            haptics.lightTick()
            viewModel.renameParticipant(participant.id, newName)
        },
        onDeleteBill = { pendingDeleteBill = it }
    )

    if (showNewSplitSheet) {
        NewSplitBillBottomSheet(
            currencySymbol = state.currencySymbol,
            onDismiss = { showNewSplitSheet = false },
            onSaveSplitBill = { title, totalAmount, personCount ->
                haptics.lightTick()
                viewModel.createSplitBill(
                    rawTitle = title,
                    totalAmount = totalAmount,
                    personCount = personCount
                )
                showNewSplitSheet = false
                onShowMessage("Split bill saved")
            }
        )
    }

    pendingDeleteBill?.let { billToDelete ->
        if (billToDelete.isLoggedToExpense) {
            val dismissDialog: () -> Unit = { pendingDeleteBill = null }
            val deleteBothAction: () -> Unit = {
                haptics.lightTick()
                viewModel.deleteSplitBill(billToDelete, deleteLinkedExpense = true)
                pendingDeleteBill = null
                onShowMessage("Split bill and expense deleted")
            }
            ShiftlyDialogShell(
                title = "Delete split bill?",
                onDismiss = dismissDialog,
                actionLabel = "Cancel",
                onAction = dismissDialog,
                maxWidth = 380.dp,
                horizontalOuterPadding = 24.dp,
                contentHorizontalPadding = 20.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShiftlyIosIconTile(
                        imageVector = PhosphorIcons.Delete,
                        backgroundColor = colors.coralBright,
                        size = 36.dp,
                        iconSize = 24.dp
                    )
                    Text(
                        text = "\"${billToDelete.title}\" also logged an expense. Delete both or keep it?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    val deleteBothInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = deleteBothAction,
                        interactionSource = deleteBothInteraction,
                        shape = ShiftlyShapes.Button,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.coralBright,
                            contentColor = colors.onAccent
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .shiftlyPressEffect(deleteBothInteraction)
                    ) {
                        Text(
                            text = "Delete both",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    ShiftlySecondaryTextButton(
                        text = "Keep expense",
                        onClick = {
                            haptics.lightTick()
                            viewModel.deleteSplitBill(billToDelete, deleteLinkedExpense = false)
                            pendingDeleteBill = null
                            onShowMessage("Split bill deleted; expense kept")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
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

            // History header (Sentence case)
            item(key = "sheet_header", contentType = "sheet_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "History",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.textMuted,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (state.totalBillsCount > 0) {
                        Text(
                            text = "${state.totalBillsCount}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textMuted
                        )
                    }
                }
            }

            if (groupedByDay.isEmpty()) {
                item(key = "sheet_empty", contentType = "sheet_empty") {
                    SplitBillEmptyCard()
                }
            } else {
                items(
                    items = groupedByDay,
                    key = { (date, _) -> "split_day_${date.toEpochDay()}" },
                    contentType = { "split_bill_day_group" }
                ) { (date, dayBills) ->
                    val dayHeaderLabel = remember(date, dayHeaderFormatter) {
                        date.format(dayHeaderFormatter)
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = dayHeaderLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .semantics { heading() }
                        )

                        dayBills.forEach { billWithParticipants ->
                            SplitBillLogItemCard(
                                item = billWithParticipants,
                                currencySymbol = state.currencySymbol,
                                balancesHidden = state.balancesHidden,
                                onToggleParticipantPaid = { participant ->
                                    onToggleParticipantPaid(billWithParticipants.bill, participant)
                                },
                                onRenameParticipant = onRenameParticipant,
                                onDeleteBill = onDeleteBill
                            )
                        }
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
            ShiftlySubScreenTopBar(
                title = "Split bill",
                onBack = onBack,
                modifier = Modifier.statusBarsPadding(),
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
                            tint = colors.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    ShiftlyTopBarActionPill(
                        label = "New",
                        leadingIcon = PhosphorIcons.Add,
                        onClick = onOpenNewSplit
                    )
                }
            )

            val showTopFade by remember(listState) {
                derivedStateOf { listState.canScrollBackward }
            }
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
                label = "splitTopFade"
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

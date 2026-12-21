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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.shiftly.ui.components.ShiftlyMonthPickerSheet
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as TimeTextStyle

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
        onSelectMonth = { viewModel.selectMonth(it) },
        onSelectYear = { viewModel.selectYear(it) },
        onOpenNewSplit = { showNewSplitSheet = true },
        onToggleParticipantPaid = { participant ->
            haptics.lightTick()
            viewModel.toggleParticipantPaid(participant)
        },
        onLogAsExpense = { bill ->
            haptics.lightTick()
            viewModel.logBillShareAsExpense(bill)
            onShowMessage("Share logged to Expenses")
        },
        onDeleteBill = { pendingDeleteBill = it }
    )

    if (showNewSplitSheet) {
        NewSplitBillBottomSheet(
            currencySymbol = state.currencySymbol,
            onDismiss = { showNewSplitSheet = false },
            onSaveSplitBill = { title, totalAmount, personCount, names, paidStates ->
                haptics.lightTick()
                viewModel.createSplitBill(
                    rawTitle = title,
                    totalAmount = totalAmount,
                    personCount = personCount,
                    participantNames = names,
                    participantPaidStates = paidStates,
                    alsoLogMyShareAsExpense = true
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
                        imageVector = Icons.Outlined.Delete,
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
                                fontFamily = TikTokSansFontFamily,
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
    onToggleParticipantPaid: (SplitParticipantEntity) -> Unit,
    onLogAsExpense: (SplitBillEntity) -> Unit,
    onDeleteBill: (SplitBillEntity) -> Unit,
    onBack: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    onSelectMonth: (Int) -> Unit = {},
    onSelectYear: (Int) -> Unit = {}
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val itemDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var showMonthPicker by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }

    val monthLabel = remember(state.selectedMonth, locale) {
        state.selectedMonth.month.getDisplayName(TimeTextStyle.SHORT, locale)
    }
    val yearOptions = remember(state.availableYears, state.selectedMonth) {
        (state.availableYears + state.selectedMonth.year).distinct().sortedDescending()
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
            // Flat borderless Month & Year chips (no trailing arrows)
            item(key = "month_filter", contentType = "month_filter") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.card,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                showMonthPicker = true
                            }
                            .semantics { contentDescription = "Select month" }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = monthLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.card,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                showYearPicker = true
                            }
                            .semantics { contentDescription = "Select year" }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = state.selectedMonth.year.toString(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ).tabular(),
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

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
                            fontFamily = TikTokSansFontFamily,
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
                                fontFamily = TikTokSansFontFamily,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textMuted
                        )
                    }
                }
            }

            if (state.billsWithParticipants.isEmpty()) {
                item(key = "sheet_empty", contentType = "sheet_empty") {
                    SplitBillEmptyCard()
                }
            } else {
                itemsIndexed(
                    items = state.billsWithParticipants,
                    key = { _, item -> "split_${item.bill.id}" },
                    contentType = { _, _ -> "split_bill_item" }
                ) { idx, billWithParticipants ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SplitBillLogItemCard(
                            item = billWithParticipants,
                            currencySymbol = state.currencySymbol,
                            balancesHidden = state.balancesHidden,
                            onToggleParticipantPaid = onToggleParticipantPaid,
                            onLogAsExpense = onLogAsExpense,
                            onDeleteBill = onDeleteBill,
                            dateFormatter = itemDateFormatter
                        )
                        if (idx < state.billsWithParticipants.lastIndex) {
                            Spacer(modifier = Modifier.height(18.dp))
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
                        text = "Split bill",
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
                            onOpenNewSplit()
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

    if (showMonthPicker) {
        ShiftlyMonthPickerSheet(
            selectedMonth = state.selectedMonth.monthValue,
            onSelectMonth = {
                onSelectMonth(it)
                showMonthPicker = false
            },
            onDismiss = { showMonthPicker = false }
        )
    }

    if (showYearPicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Select year",
            options = yearOptions,
            selectedOption = state.selectedMonth.year,
            optionLabel = { it.toString() },
            onSelect = {
                onSelectYear(it)
                showYearPicker = false
            },
            onDismiss = { showYearPicker = false }
        )
    }
}

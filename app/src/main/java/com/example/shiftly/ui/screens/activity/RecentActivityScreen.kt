package com.example.shiftly.ui.screens.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySheetCloseIconButton
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.theme.EmeraldSuccess
import com.example.shiftly.ui.theme.GlassHairlineRim
import com.example.shiftly.ui.theme.MutedText
import com.example.shiftly.ui.theme.OledCanvasBlack
import com.example.shiftly.ui.theme.OledFlatSurface
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.OledPureWhite
import com.example.shiftly.ui.theme.OledSecondaryFlat
import com.example.shiftly.ui.theme.RoseAlert
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.SoraFontFamily
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal

@Composable
fun RecentActivityScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onOpenQuickAdd: () -> Unit = {},
    onLogShiftClick: () -> Unit = onOpenQuickAdd,
    onAddExpenseClick: () -> Unit = onOpenQuickAdd,
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: RecentActivityViewModel = viewModel(factory = RecentActivityViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    var selectedItem by remember { mutableStateOf<RecentActivityItem?>(null) }
    var pendingDeleteItem by remember { mutableStateOf<RecentActivityItem?>(null) }

    RecentActivityScreenContent(
        state = state,
        onBack = onBack,
        onOpenNew = onOpenQuickAdd,
        onLogShiftClick = onLogShiftClick,
        onAddExpenseClick = onAddExpenseClick,
        onSearchQueryChange = viewModel::setSearchQuery,
        onSelectFilter = viewModel::selectFilter,
        onClearFilters = viewModel::clearFilters,
        onItemClick = { item ->
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            selectedItem = item
        }
    )

    selectedItem?.let { item ->
        RecentActivityDetailBottomSheet(
            item = item,
            currencySymbol = state.currencySymbol,
            onDismiss = { selectedItem = null },
            onRequestDelete = {
                selectedItem = null
                pendingDeleteItem = item
            }
        )
    }

    pendingDeleteItem?.let { itemToDelete ->
        val itemTypeLabel = when (itemToDelete) {
            is RecentActivityItem.Shift -> "Shift"
            is RecentActivityItem.Expense -> "Expense"
            is RecentActivityItem.LoanPayment -> "Loan Payment"
        }
        ShiftlyDeleteConfirmDialog(
            title = "Delete $itemTypeLabel?",
            message = "Delete \"${itemToDelete.title}\" (${ShiftlyFormatters.formatCurrency(state.currencySymbol, itemToDelete.amount)})?",
            onDismiss = { pendingDeleteItem = null },
            onConfirm = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.deleteActivity(itemToDelete)
                pendingDeleteItem = null
                onShowMessage("$itemTypeLabel deleted")
            }
        )
    }
}

@Composable
fun RecentActivityScreenContent(
    state: RecentActivityUiState,
    onBack: () -> Unit,
    onOpenNew: () -> Unit,
    onLogShiftClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ActivityFilterType) -> Unit,
    onClearFilters: () -> Unit,
    onItemClick: (RecentActivityItem) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledCanvasBlack)
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Recent Activity",
            onBack = onBack,
            trailing = {
                ShiftlySecondaryTextButton(
                    text = "New",
                    onClick = onOpenNew,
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
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "search_and_filters", contentType = "search_and_filters") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActivitySearchBox(
                        query = state.searchQuery,
                        onQueryChange = onSearchQueryChange
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ActivityFilterType.entries.forEach { filter ->
                            val selected = state.selectedFilter == filter
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) colors.azureAccent else OledFlatSurface)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) colors.azureAccent else OledHairlineBorder,
                                        shape = CircleShape
                                    )
                                    .shiftlyPressClickable(role = Role.Tab) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectFilter(filter)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = SoraFontFamily,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = if (selected) OledPureWhite else OledSecondaryFlat,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (state.groups.isEmpty()) {
                item(key = "empty_state", contentType = "empty_state") {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        if (state.totalCount == 0) {
                            RecentActivityEmptyState(
                                title = "No activity yet",
                                subtitle = "Log a shift or add an expense to see your cash flow timeline here.",
                                primaryActionText = "Log Shift",
                                onPrimaryAction = onLogShiftClick,
                                secondaryActionText = "Add Expense",
                                onSecondaryAction = onAddExpenseClick
                            )
                        } else {
                            RecentActivityEmptyState(
                                title = "No matching activity",
                                subtitle = "Try a different search term or clear your active filter.",
                                primaryActionText = "Clear Filters",
                                onPrimaryAction = onClearFilters
                            )
                        }
                    }
                }
            } else {
                items(
                    items = state.groups,
                    key = { it.monthKey.toString() },
                    contentType = { "activity_month_group" }
                ) { group ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = group.headerLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            ),
                            color = MutedText,
                            maxLines = 1,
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
                                group.items.forEachIndexed { index, item ->
                                    RecentActivityRow(
                                        item = item,
                                        currencySymbol = state.currencySymbol,
                                        onClick = { onItemClick(item) }
                                    )
                                    if (index < group.items.lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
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

@Composable
private fun ActivitySearchBox(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(OledFlatSurface)
            .border(1.dp, OledHairlineBorder, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = MutedText,
            modifier = Modifier.size(18.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search activity...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = SoraFontFamily,
                        fontSize = 14.sp
                    ),
                    color = MutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = SoraFontFamily,
                    fontSize = 14.sp,
                    color = OledPureWhite
                ),
                cursorBrush = SolidColor(colors.azureAccent),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear search",
                    tint = MutedText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentActivityRow(
    item: RecentActivityItem,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val truncatedAmount = remember(item.amount) { ShiftlyFormatters.truncate3(item.amount) }
    val isZero = truncatedAmount.compareTo(BigDecimal.ZERO) == 0
    val amountColor = when {
        isZero -> MutedText
        item.isInflow -> EmeraldSuccess
        else -> RoseAlert
    }
    val formattedAmount = remember(currencySymbol, item.amount, item.isInflow, isZero) {
        ShiftlyFormatters.formatCurrency(
            symbol = currencySymbol,
            amount = item.amount,
            showPlus = item.isInflow && !isZero,
            showMinus = !item.isInflow && !isZero
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = OledPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.metadataLine,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = SoraFontFamily,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = OledSecondaryFlat,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = formattedAmount,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = SoraFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                fontFeatureSettings = "tnum"
            ),
            color = amountColor,
            maxLines = 1
        )
    }
}

@Composable
private fun RecentActivityEmptyState(
    title: String,
    subtitle: String,
    primaryActionText: String,
    onPrimaryAction: () -> Unit,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = ShiftlyShapes.Card,
        color = OledFlatSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassHairlineRim),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(ShiftlyShapes.Control)
                    .background(colors.iconNeutralContainer),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = OledPureWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OledSecondaryFlat,
                textAlign = TextAlign.Center
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShiftlySecondaryTextButton(
                    text = primaryActionText,
                    onClick = onPrimaryAction
                )
                if (secondaryActionText != null && onSecondaryAction != null) {
                    ShiftlySecondaryTextButton(
                        text = secondaryActionText,
                        onClick = onSecondaryAction
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentActivityDetailBottomSheet(
    item: RecentActivityItem,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val typeLabel = when (item) {
        is RecentActivityItem.Shift -> "Duty Shift"
        is RecentActivityItem.Expense -> "Expense"
        is RecentActivityItem.LoanPayment -> "Loan Payment"
    }
    val truncatedAmount = remember(item.amount) { ShiftlyFormatters.truncate3(item.amount) }
    val isZero = truncatedAmount.compareTo(BigDecimal.ZERO) == 0
    val amountColor = when {
        isZero -> OledPureWhite
        item.isInflow -> EmeraldSuccess
        else -> RoseAlert
    }
    val formattedAmount = remember(currencySymbol, item.amount, item.isInflow, isZero) {
        ShiftlyFormatters.formatCurrency(
            symbol = currencySymbol,
            amount = item.amount,
            showPlus = item.isInflow && !isZero,
            showMinus = !item.isInflow && !isZero
        )
    }
    val amountStyle = MaterialTheme.typography.headlineMedium.copy(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    )

    ShiftlyToolSheetContainer(
        title = typeLabel,
        onDismiss = onDismiss,
        trailingContent = {
            ShiftlySheetCloseIconButton(onClick = onDismiss)
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = OledPureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildHeroCurrencyAnnotatedString(
                    formattedAmount = formattedAmount,
                    style = amountStyle,
                    decimalColor = MutedText
                ),
                style = amountStyle,
                color = amountColor,
                maxLines = 1
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .oledFlatSurface(
                    shape = RoundedCornerShape(24.dp),
                    backgroundColor = OledFlatSurface,
                    borderColor = OledHairlineBorder
                )
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            DetailRow(label = "Date", value = item.dateLabel)
            when (item) {
                is RecentActivityItem.Shift -> {
                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    DetailRow(label = "Time", value = item.timeRange)
                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    DetailRow(label = "Duration", value = item.durationLabel)
                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    DetailRow(label = "Day Type", value = item.dayTypeLabel)
                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    DetailRow(
                        label = "Hourly Rate",
                        value = ShiftlyFormatters.formatCurrency(currencySymbol, item.entity.lockedHourlyRate)
                    )
                }
                is RecentActivityItem.Expense -> {
                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    DetailRow(label = "Time", value = item.timeLabel)
                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    DetailRow(label = "Category", value = item.category)
                }
                is RecentActivityItem.LoanPayment -> {
                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    DetailRow(label = "Time", value = item.timeLabel)
                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                    DetailRow(label = "Loan", value = item.loan.gadgetName)
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Button(
            onClick = onRequestDelete,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = RoseAlert,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Delete $typeLabel",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = SoraFontFamily,
                fontSize = 13.sp
            ),
            color = MutedText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = SoraFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum"
            ),
            color = OledPureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

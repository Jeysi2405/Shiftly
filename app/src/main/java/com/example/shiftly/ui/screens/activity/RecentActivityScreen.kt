package com.example.shiftly.ui.screens.activity

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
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
import com.example.shiftly.ui.components.ShiftlyMonthPickerSheet
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySheetCloseIconButton
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.SpaceGroteskFontFamily
import com.example.shiftly.ui.theme.DmSansFontFamily

@Composable
fun RecentActivityScreen(
    repository: ShiftlyRepository,
    onBack: (() -> Unit)? = null,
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
    var showMonthPicker by remember { mutableStateOf(false) }

    RecentActivityScreenContent(
        state = state,
        onBack = onBack,
        onOpenNew = onOpenQuickAdd,
        onLogShiftClick = onLogShiftClick,
        onAddExpenseClick = onAddExpenseClick,
        onSearchQueryChange = viewModel::setSearchQuery,
        onSelectFilter = viewModel::selectFilter,
        onClearFilters = viewModel::clearFilters,
        onOpenMonthPicker = { showMonthPicker = true },
        onClearMonthFilter = { viewModel.selectMonth(null) },
        onItemClick = { item ->
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            selectedItem = item
        }
    )

    if (showMonthPicker) {
        val currentYm = state.selectedMonth ?: YearMonth.now()
        var pickerYear by remember(showMonthPicker) { mutableStateOf(currentYm.year) }
        ShiftlyMonthPickerSheet(
            selectedMonth = if (state.selectedMonth?.year == pickerYear) state.selectedMonth!!.monthValue else currentYm.monthValue,
            selectedYear = pickerYear,
            availableYears = state.availableYears.ifEmpty { listOf(LocalDate.now().year) },
            onSelectYear = { pickerYear = it },
            onSelectMonth = { month ->
                viewModel.selectMonth(YearMonth.of(pickerYear, month))
                showMonthPicker = false
            },
            onDismiss = { showMonthPicker = false }
        )
    }

    selectedItem?.let { item ->
        RecentActivityDetailBottomSheet(
            item = item,
            currencySymbol = state.currencySymbol,
            balancesHidden = state.balancesHidden,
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
            is RecentActivityItem.LoanPayment -> "Loan payment"
        }
        val deleteAmountText = if (state.balancesHidden) {
            "${state.currencySymbol} ••••"
        } else {
            formatHomeCurrency(state.currencySymbol, itemToDelete.amount)
        }
        ShiftlyDeleteConfirmDialog(
            title = "Delete ${itemTypeLabel.lowercase()}?",
            message = "Delete \"${itemToDelete.title}\" ($deleteAmountText)?",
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
    onBack: (() -> Unit)?,
    onOpenNew: () -> Unit,
    onLogShiftClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ActivityFilterType) -> Unit,
    onClearFilters: () -> Unit,
    onOpenMonthPicker: () -> Unit = {},
    onClearMonthFilter: () -> Unit = {},
    onItemClick: (RecentActivityItem) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        if (onBack != null) {
            ShiftlySubScreenTopBar(
                title = "Recent activity",
                onBack = onBack,
                trailing = {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(colors.azureAccent.copy(alpha = 0.14f), CircleShape)
                            .shiftlyPressClickable(role = Role.Button, onClick = onOpenNew)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.Add,
                            contentDescription = null,
                            tint = colors.azureAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "New",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.azureAccent
                        )
                    }
                }
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activity",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 36.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.selectedMonth?.let { ym ->
                        val monthLabel = remember(ym) {
                            ym.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()))
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(CircleShape)
                                .background(colors.azureAccent.copy(alpha = 0.16f), CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onClearMonthFilter()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = monthLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear month filter",
                                    tint = colors.azureAccent,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenMonthPicker()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.CalendarToday,
                            contentDescription = "Select month",
                            tint = if (state.selectedMonth != null) colors.azureAccent else colors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(if (onBack != null) Modifier.navigationBarsPadding() else Modifier),
            contentPadding = PaddingValues(
                top = if (onBack != null) 12.dp else 4.dp,
                bottom = if (onBack != null) 108.dp else navBarBottomPadding + 108.dp
            ),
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
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) colors.azurePrimary else colors.inputSurface)
                                    .shiftlyPressClickable(role = Role.Tab) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectFilter(filter)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = if (selected) colors.onAccent else colors.textSecondary,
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
                                primaryActionText = "Log shift",
                                onPrimaryAction = onLogShiftClick,
                                secondaryActionText = "Add expense",
                                onSecondaryAction = onAddExpenseClick
                            )
                        } else {
                            RecentActivityEmptyState(
                                title = "No matching activity",
                                subtitle = "Try a different search term or clear your active filter.",
                                primaryActionText = "Clear filters",
                                onPrimaryAction = onClearFilters
                            )
                        }
                    }
                }
            } else {
                items(
                    items = state.groups,
                    key = { it.dateKey.toString() },
                    contentType = { "activity_day_group" }
                ) { group ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = group.headerLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .semantics { heading() }
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .oledFlatSurface(
                                    shape = RoundedCornerShape(20.dp),
                                    backgroundColor = colors.card,
                                    borderColor = Color.Transparent
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                group.items.forEach { item ->
                                    RecentActivityRow(
                                        item = item,
                                        currencySymbol = state.currencySymbol,
                                        balancesHidden = state.balancesHidden,
                                        onClick = { onItemClick(item) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val showTopFade by remember(listState) {
            derivedStateOf { listState.canScrollBackward }
        }
        val topFadeAlpha by animateFloatAsState(
            targetValue = if (showTopFade) 1f else 0f,
            animationSpec = tween(durationMillis = 160),
            label = "activityTopFadeAlpha"
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(22.dp)
                .graphicsLayer { alpha = topFadeAlpha }
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(colors.background, Color.Transparent)
                    )
                )
        )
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
            .background(colors.inputSurface)
            .padding(start = 14.dp, end = if (query.isNotEmpty()) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = PhosphorIcons.Search,
            contentDescription = null,
            tint = colors.textMuted,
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
                        fontFamily = DmSansFontFamily,
                        fontSize = 14.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DmSansFontFamily,
                    fontSize = 14.sp,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.azureAccent),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            val haptics = rememberShiftlyHaptics()
            IconButton(
                onClick = {
                    haptics.lightTick()
                    onQueryChange("")
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Close,
                    contentDescription = "Clear search",
                    tint = colors.textMuted,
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
    balancesHidden: Boolean = false,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val truncatedAmount = remember(item.amount) {
        BigDecimal.valueOf(item.amount).setScale(2, RoundingMode.DOWN)
    }
    val isZero = truncatedAmount.compareTo(BigDecimal.ZERO) == 0
    val amountColor = when {
        balancesHidden -> colors.textMuted
        isZero -> colors.textMuted
        item.isInflow -> colors.mintTextOnSurface
        else -> colors.coralTextOnSurface
    }
    val formattedAmount = remember(currencySymbol, item.amount, item.isInflow, isZero, balancesHidden) {
        if (balancesHidden) {
            "$currencySymbol ••••"
        } else {
            formatHomeCurrency(
                symbol = currencySymbol,
                amount = item.amount,
                showPlus = item.isInflow && !isZero,
                showMinus = !item.isInflow && !isZero
            )
        }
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
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.metadataLine,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = formattedAmount,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = SpaceGroteskFontFamily,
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
        color = colors.card,
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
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
                    imageVector = PhosphorIcons.History,
                    contentDescription = null,
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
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
    balancesHidden: Boolean = false,
    onDismiss: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val colors = ShiftlyColors.current
    val typeLabel = when (item) {
        is RecentActivityItem.Shift -> "Duty shift"
        is RecentActivityItem.Expense -> "Expense"
        is RecentActivityItem.LoanPayment -> "Loan payment"
    }
    val truncatedAmount = remember(item.amount) {
        BigDecimal.valueOf(item.amount).setScale(2, RoundingMode.DOWN)
    }
    val isZero = truncatedAmount.compareTo(BigDecimal.ZERO) == 0
    val amountColor = when {
        balancesHidden -> colors.textPrimary
        isZero -> colors.textPrimary
        item.isInflow -> colors.mintTextOnSurface
        else -> colors.coralTextOnSurface
    }
    val formattedAmount = remember(currencySymbol, item.amount, item.isInflow, isZero, balancesHidden) {
        if (balancesHidden) {
            "$currencySymbol •••••"
        } else {
            formatHomeCurrency(
                symbol = currencySymbol,
                amount = item.amount,
                showPlus = item.isInflow && !isZero,
                showMinus = !item.isInflow && !isZero
            )
        }
    }
    val amountStyle = MaterialTheme.typography.headlineMedium.copy(
        fontFamily = SpaceGroteskFontFamily,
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
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (balancesHidden) {
                    AnnotatedString(formattedAmount)
                } else {
                    buildHeroCurrencyAnnotatedString(
                        formattedAmount = formattedAmount,
                        style = amountStyle,
                        decimalColor = colors.textMuted
                    )
                },
                style = amountStyle,
                color = amountColor,
                maxLines = 1
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .oledFlatSurface(
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = colors.inputSurface,
                    borderColor = Color.Transparent
                )
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            DetailRow(label = "Date", value = item.dateLabel)
            when (item) {
                is RecentActivityItem.Shift -> {
                    DetailRow(label = "Time", value = item.timeRange)
                    DetailRow(label = "Duration", value = item.durationLabel)
                    DetailRow(label = "Day type", value = item.dayTypeLabel)
                    DetailRow(
                        label = "Hourly rate",
                        value = if (balancesHidden) {
                            "$currencySymbol ••••"
                        } else {
                            formatHomeCurrency(currencySymbol, item.entity.lockedHourlyRate)
                        }
                    )
                }
                is RecentActivityItem.Expense -> {
                    DetailRow(label = "Time", value = item.timeLabel)
                    DetailRow(label = "Category", value = item.category)
                }
                is RecentActivityItem.LoanPayment -> {
                    DetailRow(label = "Time", value = item.timeLabel)
                    DetailRow(label = "Loan", value = item.loan.gadgetName)
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Button(
            onClick = onRequestDelete,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.coralBright,
                contentColor = colors.onAccent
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
                imageVector = PhosphorIcons.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Delete ${typeLabel.lowercase()}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = DmSansFontFamily,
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
    val colors = ShiftlyColors.current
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
                fontFamily = DmSansFontFamily,
                fontSize = 13.sp
            ),
            color = colors.textMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum"
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

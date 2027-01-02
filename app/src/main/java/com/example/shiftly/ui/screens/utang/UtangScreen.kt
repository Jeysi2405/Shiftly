package com.example.shiftly.ui.screens.utang

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFolderSectionCard
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingAddBar
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingBarBottomClearance
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.rememberAnimatedCurrencyAmount
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.navigation.QuickAddWalletOption
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WalletBalanceCalculator
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private enum class IouTab(val label: String, val isLent: Boolean) {
    OWED_TO_ME("Owed to me", true),
    I_OWE("I owe", false)
}

@Immutable
data class UtangUiState(
    val currencySymbol: String = "₱",
    val balancesHidden: Boolean = false,
    val entries: List<IouEntrySetting> = emptyList(),
    val owedToMeRemainingTotal: Double = 0.0,
    val iOweRemainingTotal: Double = 0.0,
    val owedToMeOpenCount: Int = 0,
    val iOweOpenCount: Int = 0
)

class UtangViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    val uiState: StateFlow<UtangUiState> = combine(
        repository.currencySymbol,
        repository.balancesHidden,
        repository.iouEntries
    ) { currency, hidden, entries ->
        val owedOpen = entries.filter { it.isLent && !it.isEffectivelySettled }
        val iOweOpen = entries.filter { !it.isLent && !it.isEffectivelySettled }
        UtangUiState(
            currencySymbol = currency,
            balancesHidden = hidden,
            entries = entries,
            owedToMeRemainingTotal = owedOpen.sumOf { it.remainingAmount },
            iOweRemainingTotal = iOweOpen.sumOf { it.remainingAmount },
            owedToMeOpenCount = owedOpen.size,
            iOweOpenCount = iOweOpen.size
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UtangUiState()
        )

    fun saveEntries(updated: List<IouEntrySetting>) {
        viewModelScope.launch {
            repository.updateIouEntries(updated)
        }
    }

    fun recordWalletAdjustment(
        walletKey: String,
        amount: Double,
        isCredit: Boolean,
        note: String
    ) {
        viewModelScope.launch {
            repository.recordIouWalletAdjustment(
                walletName = walletKey,
                amount = amount,
                isCredit = isCredit,
                note = note
            )
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UtangViewModel(repository) as T
        }
    }
}

private fun formatIouEditableAmount(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(3, RoundingMode.DOWN)
    if (truncated.compareTo(BigDecimal.ZERO) == 0) return ""
    val stripped = truncated.stripTrailingZeros()
    return if (stripped.scale() <= 0) stripped.toBigInteger().toString() else stripped.toPlainString()
}

private fun formatIouDueBadge(
    dueEpochDay: Long?,
    today: LocalDate,
    formatter: DateTimeFormatter
): Pair<String, Boolean>? {
    if (dueEpochDay == null) return null
    val dueDate = runCatching { LocalDate.ofEpochDay(dueEpochDay) }.getOrNull() ?: return null
    val days = ChronoUnit.DAYS.between(today, dueDate)
    return when {
        days < 0L -> "Overdue ${-days}d" to true
        days == 0L -> "Due today" to true
        days == 1L -> "Due tomorrow" to false
        else -> "Due ${dueDate.format(formatter)}" to false
    }
}

@Composable
fun UtangScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) }
) {
    val viewModel: UtangViewModel = viewModel(factory = UtangViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val walletOptions = rememberQuickAddWalletOptions(repository)
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val listState = rememberLazyListState()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()) }
    val today = remember { LocalDate.now() }

    var activeTab by remember { mutableStateOf(IouTab.OWED_TO_ME) }
    var showAddSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<IouEntrySetting?>(null) }
    var payingEntry by remember { mutableStateOf<IouEntrySetting?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<IouEntrySetting?>(null) }

    val filteredEntries = remember(state.entries, activeTab) {
        state.entries
            .filter { it.isLent == activeTab.isLent }
            .sortedWith(
                compareBy<IouEntrySetting> { it.isEffectivelySettled }
                    .thenBy { it.dueDateEpochDay ?: Long.MAX_VALUE }
                    .thenByDescending { it.dateEpochDay }
            )
    }

    val cleanSymbol = state.currencySymbol.trim().ifEmpty { "₱" }
    val maskedText = "$cleanSymbol ••••"
    val dividerColor = colors.divider
    val cardShape = RoundedCornerShape(22.dp)
    val netBalance = state.owedToMeRemainingTotal - state.iOweRemainingTotal
    val totalOpenCount = state.owedToMeOpenCount + state.iOweOpenCount
    val animatedNetBalance = rememberAnimatedCurrencyAmount(netBalance)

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
                // 1. Clean Net Balance Hero Card
                item(key = "iou_summary", contentType = "iou_summary") {
                    val allSettled = state.entries.isNotEmpty() && totalOpenCount == 0
                    val heroStyle = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        letterSpacing = (-0.8).sp
                    ).tabular()
                    val netColor = when {
                        state.balancesHidden -> colors.textMuted
                        netBalance > 0.004 -> colors.mintTextOnSurface
                        netBalance < -0.004 -> colors.coralTextOnSurface
                        else -> colors.textPrimary
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyLightCardElevation(cardShape)
                            .clip(cardShape)
                            .background(colors.card, cardShape)
                            .border(0.5.dp, colors.divider, cardShape)
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Net balance",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp
                                ),
                                color = colors.textSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        color = if (allSettled) colors.mintContainer else colors.inputSurface,
                                        shape = CircleShape
                                    )
                                    .border(
                                        width = 0.5.dp,
                                        color = if (allSettled) colors.mintTextOnSurface.copy(alpha = 0.25f) else colors.divider,
                                        shape = CircleShape
                                    )
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = when {
                                        allSettled -> "All settled"
                                        totalOpenCount == 1 -> "1 open"
                                        else -> "$totalOpenCount open"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ).tabular(),
                                    color = if (allSettled) colors.mintTextOnSurface else colors.textSecondary
                                )
                            }
                        }

                        ShiftlyPrivacyContent(hidden = state.balancesHidden) { hidden ->
                            if (hidden) {
                                Text(
                                    text = maskedText,
                                    style = heroStyle,
                                    color = colors.textMuted
                                )
                            } else {
                                val formatted = formatHomeCurrency(
                                    cleanSymbol,
                                    kotlin.math.abs(animatedNetBalance),
                                    showPlus = animatedNetBalance > 0.004,
                                    showMinus = animatedNetBalance < -0.004
                                )
                                Text(
                                    text = buildHeroCurrencyAnnotatedString(
                                        formattedAmount = formatted,
                                        style = heroStyle,
                                        decimalColor = netColor.copy(alpha = 0.62f)
                                    ),
                                    style = heroStyle,
                                    color = netColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.5.dp)
                                .background(dividerColor)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (state.owedToMeOpenCount > 0) "Owed to me (${state.owedToMeOpenCount})" else "Owed to me",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    color = colors.textMuted
                                )
                                Text(
                                    text = if (state.balancesHidden) {
                                        maskedText
                                    } else {
                                        formatHomeCurrency(cleanSymbol, state.owedToMeRemainingTotal)
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ).tabular(),
                                    color = when {
                                        state.balancesHidden -> colors.textMuted
                                        state.owedToMeRemainingTotal > 0.004 -> colors.mintTextOnSurface
                                        else -> colors.textSecondary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(0.5.dp)
                                    .height(30.dp)
                                    .background(dividerColor)
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (state.iOweOpenCount > 0) "I owe (${state.iOweOpenCount})" else "I owe",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    color = colors.textMuted
                                )
                                Text(
                                    text = if (state.balancesHidden) {
                                        maskedText
                                    } else {
                                        formatHomeCurrency(cleanSymbol, state.iOweRemainingTotal)
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ).tabular(),
                                    color = when {
                                        state.balancesHidden -> colors.textMuted
                                        state.iOweRemainingTotal > 0.004 -> colors.coralTextOnSurface
                                        else -> colors.textSecondary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 2. Calm monochrome capsule segmented toggle: Owed to me | I owe
                item(key = "iou_tabs", contentType = "iou_tabs") {
                    ShiftlySlidingSegmentedControl(
                        options = IouTab.entries,
                        selectedOption = activeTab,
                        labelProvider = { it.label },
                        onSelect = { activeTab = it },
                        height = 44.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (filteredEntries.isEmpty()) {
                    item(key = "iou_empty", contentType = "iou_empty") {
                        Column(
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = ShiftlyMotion.listFadeOutSpec()
                                )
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
                                    imageVector = PhosphorIcons.Payments,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = if (activeTab == IouTab.OWED_TO_ME) "No one owes you yet" else "You don't owe anyone",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (activeTab == IouTab.OWED_TO_ME) {
                                    "Record money lent to friends or family and track repayments"
                                } else {
                                    "Log money you borrowed so you can settle balances on time"
                                },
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
                                        showAddSheet = true
                                    }
                                    .padding(horizontal = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Add IOU",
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
                    item(key = "iou_list_group", contentType = "iou_list_group") {
                        val reduceMotionIou = rememberReduceMotionEnabled()
                        val tabRemainingTotal = if (activeTab == IouTab.OWED_TO_ME) {
                            state.owedToMeRemainingTotal
                        } else {
                            state.iOweRemainingTotal
                        }
                        val tabTotalColor = if (activeTab == IouTab.OWED_TO_ME) {
                            colors.mintTextOnSurface
                        } else {
                            colors.coralTextOnSurface
                        }

                        Column(
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = ShiftlyMotion.listFadeInSpec(),
                                    placementSpec = ShiftlyMotion.listPlacementSpec(),
                                    fadeOutSpec = ShiftlyMotion.listFadeOutSpec()
                                )
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text(
                                        text = activeTab.label,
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
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${filteredEntries.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ).tabular(),
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = if (state.balancesHidden) maskedText else formatHomeCurrency(cleanSymbol, tabRemainingTotal),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = if (state.balancesHidden) colors.textMuted else tabTotalColor
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyLightCardElevation(cardShape)
                                    .clip(cardShape)
                                    .background(colors.card, cardShape)
                                    .border(0.5.dp, colors.divider, cardShape)
                                    .animateContentSize(ShiftlyMotion.sizeSpring(reduceMotionIou))
                            ) {
                                filteredEntries.forEachIndexed { idx, entry ->
                                    val isSettled = entry.isEffectivelySettled
                                    val hasPartial = !isSettled && entry.effectivePaidAmount > 0.004
                                    val progress = if (entry.safeTotalAmount > 0.0) {
                                        (entry.effectivePaidAmount / entry.safeTotalAmount).toFloat().coerceIn(0f, 1f)
                                    } else {
                                        0f
                                    }
                                    val dateLabel = remember(entry.dateEpochDay, dateFormatter) {
                                        runCatching { LocalDate.ofEpochDay(entry.dateEpochDay).format(dateFormatter) }.getOrDefault("")
                                    }
                                    val dueInfo = remember(entry.dueDateEpochDay, today, dateFormatter, isSettled) {
                                        if (isSettled) null else formatIouDueBadge(entry.dueDateEpochDay, today, dateFormatter)
                                    }
                                    val avatarInitial = remember(entry.personName) {
                                        entry.personName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                                    }
                                    val avatarAccent = when {
                                        isSettled -> colors.mintBright
                                        entry.isLent -> colors.mintBright
                                        else -> colors.coralBright
                                    }

                                    ShiftlySwipeActionRow(
                                        shape = RoundedCornerShape(0.dp),
                                        startToEndAction = ShiftlySwipeAction(
                                            imageVector = if (isSettled) PhosphorIcons.Refresh else PhosphorIcons.Check,
                                            label = if (isSettled) "Reopen" else "Settle",
                                            backgroundColor = if (isSettled) colors.azurePrimary else colors.mintBright,
                                            onTrigger = {
                                                haptics.lightTick()
                                                val previous = state.entries
                                                val updated = previous.map {
                                                    if (it.id == entry.id) {
                                                        if (isSettled) {
                                                            it.copy(isSettled = false, paidAmount = 0.0)
                                                        } else {
                                                            it.copy(isSettled = true, paidAmount = it.safeTotalAmount)
                                                        }
                                                    } else it
                                                }
                                                viewModel.saveEntries(updated)
                                                onShowUndoMessage(
                                                    if (isSettled) "Reopened ${entry.personName}" else "Marked ${entry.personName} settled",
                                                    { viewModel.saveEntries(previous) },
                                                    {}
                                                )
                                            }
                                        ),
                                        endToStartAction = ShiftlySwipeAction(
                                            imageVector = PhosphorIcons.Delete,
                                            label = "Delete",
                                            backgroundColor = colors.coralBright,
                                            onTrigger = {
                                                haptics.lightTick()
                                                val previous = state.entries
                                                viewModel.saveEntries(previous.filterNot { it.id == entry.id })
                                                onShowUndoMessage(
                                                    "Removed ${entry.personName}",
                                                    { viewModel.saveEntries(previous) },
                                                    {}
                                                )
                                            }
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(colors.card)
                                                .shiftlyPressClickable(role = Role.Button) {
                                                    haptics.lightTick()
                                                    editingEntry = entry
                                                }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .padding(end = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSettled) colors.inputSurface else avatarAccent.copy(alpha = 0.14f),
                                                                CircleShape
                                                            )
                                                            .then(
                                                                if (isSettled) Modifier.border(0.5.dp, colors.divider, CircleShape) else Modifier
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (isSettled) {
                                                            Icon(
                                                                imageVector = PhosphorIcons.Check,
                                                                contentDescription = "Settled",
                                                                tint = colors.iconNeutral,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        } else {
                                                            Text(
                                                                text = avatarInitial,
                                                                style = MaterialTheme.typography.titleSmall.copy(
                                                                    fontFamily = GoogleSansFontFamily,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 15.sp
                                                                ),
                                                                color = avatarAccent
                                                            )
                                                        }
                                                    }

                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Text(
                                                                text = entry.personName,
                                                                style = MaterialTheme.typography.titleSmall.copy(
                                                                    fontFamily = GoogleSansFontFamily,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    fontSize = 15.sp,
                                                                    textDecoration = if (isSettled) TextDecoration.LineThrough else TextDecoration.None
                                                                ),
                                                                color = if (isSettled) colors.textSecondary else colors.textPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            if (isSettled) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .clip(CircleShape)
                                                                        .background(colors.mintContainer, CircleShape)
                                                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text(
                                                                        text = "Settled",
                                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                                            fontFamily = GoogleSansFontFamily,
                                                                            fontWeight = FontWeight.SemiBold,
                                                                            fontSize = 10.5.sp
                                                                        ),
                                                                        color = colors.mintTextOnSurface
                                                                    )
                                                                }
                                                            } else if (dueInfo != null) {
                                                                val dueColor = if (dueInfo.second) colors.coralTextOnSurface else colors.azureAccent
                                                                val dueBg = if (dueInfo.second) colors.coralContainer else colors.azureContainer
                                                                Box(
                                                                    modifier = Modifier
                                                                        .clip(CircleShape)
                                                                        .background(dueBg, CircleShape)
                                                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text(
                                                                        text = dueInfo.first,
                                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                                            fontFamily = GoogleSansFontFamily,
                                                                            fontWeight = FontWeight.SemiBold,
                                                                            fontSize = 10.5.sp
                                                                        ),
                                                                        color = dueColor
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        val sub = buildString {
                                                            if (hasPartial && !state.balancesHidden) {
                                                                append("${formatHomeCurrency(cleanSymbol, entry.effectivePaidAmount)} of ${formatHomeCurrency(cleanSymbol, entry.safeTotalAmount)} paid")
                                                            } else if (dateLabel.isNotBlank()) {
                                                                append(dateLabel)
                                                            }
                                                            if (entry.note.isNotBlank()) {
                                                                if (isNotEmpty()) append(" · ")
                                                                append(entry.note.trim())
                                                            }
                                                        }
                                                        if (sub.isNotBlank()) {
                                                            Text(
                                                                text = sub,
                                                                style = MaterialTheme.typography.bodySmall.copy(
                                                                    fontFamily = GoogleSansFontFamily,
                                                                    fontSize = 12.sp
                                                                ).tabular(),
                                                                color = colors.textMuted,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }

                                                Column(
                                                    horizontalAlignment = Alignment.End,
                                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Text(
                                                        text = if (state.balancesHidden) {
                                                            maskedText
                                                        } else {
                                                            formatHomeCurrency(
                                                                cleanSymbol,
                                                                if (isSettled) entry.safeTotalAmount else entry.remainingAmount
                                                            )
                                                        },
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.5.sp
                                                        ).tabular(),
                                                        color = when {
                                                            state.balancesHidden -> colors.textMuted
                                                            isSettled -> colors.textMuted
                                                            entry.isLent -> colors.mintTextOnSurface
                                                            else -> colors.coralTextOnSurface
                                                        },
                                                        maxLines = 1
                                                    )
                                                    if (!isSettled) {
                                                        Box(
                                                            modifier = Modifier
                                                                .height(28.dp)
                                                                .clip(CircleShape)
                                                                .background(colors.azureContainer, CircleShape)
                                                                .border(0.5.dp, colors.azureAccent.copy(alpha = 0.3f), CircleShape)
                                                                .shiftlyPressClickable(role = Role.Button) {
                                                                    haptics.lightTick()
                                                                    payingEntry = entry
                                                                }
                                                                .padding(horizontal = 11.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = "Pay",
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    fontFamily = GoogleSansFontFamily,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    fontSize = 11.5.sp
                                                                ),
                                                                color = colors.azureAccent
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            if (hasPartial) {
                                                ShiftlyProgressBar(
                                                    progress = progress,
                                                    color = if (entry.isLent) colors.mintBright else colors.azurePrimary,
                                                    trackColor = colors.progressTrack,
                                                    height = 4.dp
                                                )
                                            }
                                        }
                                    }

                                    if (idx < filteredEntries.lastIndex) {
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
            }
        }

        // Frosted glass top bar
        ShiftlyFrostedSubScreenTopBar(
            title = "IOU tracker",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Borderless frosted glass floating bottom nav bar for + Add IOU
        ShiftlyFrostedFloatingAddBar(
            label = "Add IOU",
            onClick = { showAddSheet = true },
            backdropState = backdropState,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }

    payingEntry?.let { entry ->
        RecordIouPaymentSheet(
            entry = entry,
            currencySymbol = cleanSymbol,
            walletOptions = walletOptions,
            onOpenWallets = {
                payingEntry = null
                onOpenWallets()
            },
            onDismiss = { payingEntry = null },
            onConfirmPayment = { paymentAmount, walletKey ->
                haptics.confirm()
                val previous = state.entries
                val newPaid = ShiftlyFormatters.round2(entry.effectivePaidAmount + paymentAmount)
                    .coerceAtMost(entry.safeTotalAmount)
                val nowSettled = (entry.safeTotalAmount - newPaid) <= 0.009
                val updated = previous.map {
                    if (it.id == entry.id) {
                        it.copy(
                            paidAmount = if (nowSettled) it.safeTotalAmount else newPaid,
                            isSettled = nowSettled
                        )
                    } else it
                }
                viewModel.saveEntries(updated)
                if (!walletKey.isNullOrBlank()) {
                    // Receiving repayment on "Owed to me" credits wallet; paying back "I owe" debits wallet
                    viewModel.recordWalletAdjustment(
                        walletKey = walletKey,
                        amount = paymentAmount,
                        isCredit = entry.isLent,
                        note = if (entry.isLent) "Repaid by ${entry.personName}" else "Paid ${entry.personName}"
                    )
                }
                payingEntry = null
                val msg = if (nowSettled) {
                    "${entry.personName} fully settled"
                } else {
                    "Recorded ${formatHomeCurrency(cleanSymbol, paymentAmount)} for ${entry.personName}"
                }
                onShowUndoMessage(
                    msg,
                    { viewModel.saveEntries(previous) },
                    {}
                )
            }
        )
    }

    if (showAddSheet || editingEntry != null) {
        val target = editingEntry
        AddEditIouSheet(
            currencySymbol = cleanSymbol,
            defaultTab = activeTab,
            existingEntry = target,
            walletOptions = walletOptions,
            onOpenWallets = {
                showAddSheet = false
                editingEntry = null
                onOpenWallets()
            },
            onDismiss = {
                showAddSheet = false
                editingEntry = null
            },
            onSave = { personName, amount, isLent, note, dueDateEpochDay, isSettled, walletKeyForNew ->
                haptics.lightTick()
                val previous = state.entries
                val updated = if (target == null) {
                    listOf(
                        IouEntrySetting(
                            id = UUID.randomUUID().toString(),
                            personName = personName,
                            amount = amount,
                            isLent = isLent,
                            dateEpochDay = LocalDate.now().toEpochDay(),
                            note = note,
                            isSettled = false,
                            paidAmount = 0.0,
                            dueDateEpochDay = dueDateEpochDay
                        )
                    ) + previous
                } else {
                    previous.map {
                        if (it.id == target.id) {
                            val clampedPaid = if (isSettled) amount else it.paidAmount.coerceIn(0.0, amount)
                            it.copy(
                                personName = personName,
                                amount = amount,
                                isLent = isLent,
                                note = note,
                                dueDateEpochDay = dueDateEpochDay,
                                isSettled = isSettled,
                                paidAmount = clampedPaid
                            )
                        } else it
                    }
                }
                viewModel.saveEntries(updated)
                if (target == null && !walletKeyForNew.isNullOrBlank()) {
                    // Lending ("Owed to me") takes cash out of wallet; borrowing ("I owe") puts cash into wallet
                    viewModel.recordWalletAdjustment(
                        walletKey = walletKeyForNew,
                        amount = amount,
                        isCredit = !isLent,
                        note = if (isLent) "Lent to $personName" else "Borrowed from $personName"
                    )
                }
                activeTab = if (isLent) IouTab.OWED_TO_ME else IouTab.I_OWE
                showAddSheet = false
                editingEntry = null
                onShowUndoMessage(
                    if (target == null) "Saved $personName" else "Updated $personName",
                    { viewModel.saveEntries(previous) },
                    {}
                )
            },
            onRequestDelete = target?.let { entry ->
                {
                    editingEntry = null
                    pendingDeleteEntry = entry
                }
            }
        )
    }

    pendingDeleteEntry?.let { entry ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete IOU?",
            message = "Remove ${entry.personName}?",
            confirmLabel = "Delete",
            onDismiss = { pendingDeleteEntry = null },
            onConfirm = {
                haptics.lightTick()
                val previous = state.entries
                viewModel.saveEntries(previous.filterNot { it.id == entry.id })
                pendingDeleteEntry = null
                onShowUndoMessage(
                    "Removed ${entry.personName}",
                    { viewModel.saveEntries(previous) },
                    {}
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordIouPaymentSheet(
    entry: IouEntrySetting,
    currencySymbol: String,
    walletOptions: List<QuickAddWalletOption>,
    onOpenWallets: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, walletKey: String?) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val flatFill = colors.inputSurface
    val remaining = entry.remainingAmount

    var amountText by remember(entry.id) { mutableStateOf(formatIouEditableAmount(remaining)) }
    var syncWallet by remember(entry.id) { mutableStateOf(false) }
    var selectedWalletKey by remember(entry.id) {
        mutableStateOf(walletOptions.firstOrNull()?.key ?: WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY)
    }
    var showWalletPicker by remember { mutableStateOf(false) }

    val selectedWalletOption = remember(walletOptions, selectedWalletKey) {
        walletOptions.firstOrNull { it.key.equals(selectedWalletKey, ignoreCase = true) } ?: walletOptions.firstOrNull()
    }
    val parsedAmount = remember(amountText, remaining) {
        amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
            ?.let { BigDecimal.valueOf(it).setScale(3, RoundingMode.DOWN).toDouble() }
            ?.coerceAtMost(remaining)
            ?: 0.0
    }

    ShiftlyModalBottomSheet(onDismiss = onDismiss, verticalSpacing = 14.dp) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(
            title = if (entry.isLent) "Record repayment" else "Record payment",
            subtitle = "${entry.personName} · ${formatHomeCurrency(currencySymbol, remaining)} remaining"
        )

        IouFlatInput(
            label = "Payment amount",
            value = amountText,
            onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0",
            prefix = currencySymbol,
            fillColor = flatFill,
            tabular = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(flatFill, RoundedCornerShape(16.dp))
                .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp))
                .clickable(role = Role.Switch) {
                    haptics.lightTick()
                    syncWallet = !syncWallet
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = if (entry.isLent) "Add to wallet" else "Deduct from wallet",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    ),
                    color = colors.textPrimary
                )
                if (syncWallet) {
                    Text(
                        text = selectedWalletOption?.displayName ?: WalletBalanceCalculator.DEFAULT_CASH_DISPLAY_NAME,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.azureAccent,
                        modifier = Modifier
                            .clickable(role = Role.Button) {
                                haptics.lightTick()
                                showWalletPicker = true
                            }
                            .padding(top = 2.dp)
                    )
                }
            }
            ShiftlyIosSwitch(
                checked = syncWallet,
                onCheckedChange = {
                    haptics.lightTick()
                    syncWallet = it
                }
            )
        }

        ShiftlyBlueSaveButton(
            text = if (parsedAmount >= remaining - 0.009) "Settle in full" else "Record payment",
            enabled = parsedAmount > 0.0,
            onClick = {
                if (parsedAmount > 0.0) {
                    onConfirmPayment(
                        parsedAmount,
                        if (syncWallet) (selectedWalletOption?.key ?: selectedWalletKey) else null
                    )
                }
            }
        )
    }

    if (showWalletPicker) {
        QuickAddWalletPickerSheet(
            wallets = walletOptions,
            selectedWalletKey = selectedWalletOption?.key ?: selectedWalletKey,
            currencySymbol = currencySymbol,
            enteredAmount = if (entry.isLent) 0.0 else parsedAmount,
            title = if (entry.isLent) "Add repayment to" else "Pay from wallet",
            onSelect = { chosen ->
                selectedWalletKey = chosen.key
                showWalletPicker = false
            },
            onAddWallet = {
                showWalletPicker = false
                onOpenWallets()
            },
            onDismiss = { showWalletPicker = false }
        )
    }
}

private fun nextOccurrenceOfDayOfMonth(today: LocalDate, targetDay: Int): LocalDate {
    val thisMonthDay = targetDay.coerceAtMost(today.lengthOfMonth())
    val candidate = today.withDayOfMonth(thisMonthDay)
    if (candidate.isAfter(today)) return candidate
    val nextMonth = today.plusMonths(1)
    return nextMonth.withDayOfMonth(targetDay.coerceAtMost(nextMonth.lengthOfMonth()))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditIouSheet(
    currencySymbol: String,
    defaultTab: IouTab,
    existingEntry: IouEntrySetting?,
    walletOptions: List<QuickAddWalletOption>,
    onOpenWallets: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        personName: String,
        amount: Double,
        isLent: Boolean,
        note: String,
        dueDateEpochDay: Long?,
        isSettled: Boolean,
        walletKeyForNew: String?
    ) -> Unit,
    onRequestDelete: (() -> Unit)?
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = colors.sheetSurface
    val flatFill = colors.inputSurface
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val dividerColor = colors.divider
    val today = remember { LocalDate.now() }
    val in7DaysEpoch = remember(today) { today.plusDays(7).toEpochDay() }
    val next15thEpoch = remember(today) { nextOccurrenceOfDayOfMonth(today, 15).toEpochDay() }
    val next30thEpoch = remember(today) { nextOccurrenceOfDayOfMonth(today, 30).toEpochDay() }
    val shortDateFormatter = remember { DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()) }

    var selectedTab by remember(existingEntry) {
        mutableStateOf(
            when {
                existingEntry == null -> defaultTab
                existingEntry.isLent -> IouTab.OWED_TO_ME
                else -> IouTab.I_OWE
            }
        )
    }
    var amountText by remember(existingEntry) {
        mutableStateOf(existingEntry?.let { formatIouEditableAmount(it.amount) }.orEmpty())
    }
    var personName by remember(existingEntry) { mutableStateOf(existingEntry?.personName.orEmpty()) }
    var noteText by remember(existingEntry) { mutableStateOf(existingEntry?.note.orEmpty()) }
    var showNoteField by remember(existingEntry) { mutableStateOf(!existingEntry?.note.isNullOrBlank()) }
    var dueDateEpochDay by remember(existingEntry) { mutableStateOf(existingEntry?.dueDateEpochDay) }
    var isSettled by remember(existingEntry) { mutableStateOf(existingEntry?.isEffectivelySettled ?: false) }
    var syncWalletOnCreate by remember(existingEntry) { mutableStateOf(false) }
    var selectedWalletKey by remember(existingEntry) {
        mutableStateOf(walletOptions.firstOrNull()?.key ?: WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY)
    }
    var showDueDatePicker by remember { mutableStateOf(false) }
    var showWalletPicker by remember { mutableStateOf(false) }

    val selectedWalletOption = remember(walletOptions, selectedWalletKey) {
        walletOptions.firstOrNull { it.key.equals(selectedWalletKey, ignoreCase = true) } ?: walletOptions.firstOrNull()
    }

    val parsedAmount = remember(amountText) {
        amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let {
            BigDecimal.valueOf(it).setScale(3, RoundingMode.DOWN).toDouble()
        } ?: 0.0
    }
    val isValid = parsedAmount > 0.0 && personName.trim().isNotEmpty()
    val heroAmountStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )
    val isCustomDueDate = dueDateEpochDay != null &&
        dueDateEpochDay != in7DaysEpoch &&
        dueDateEpochDay != next15thEpoch &&
        dueDateEpochDay != next30thEpoch

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = false,
        horizontalPadding = 0.dp,
        topPadding = 12.dp,
        bottomPadding = 0.dp,
        verticalSpacing = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            com.example.shiftly.ui.components.ShiftlySheetHeader(
                title = if (existingEntry == null) "Add IOU" else "Edit IOU",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                leadingContent = if (onRequestDelete != null) {
                    {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    onRequestDelete()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.DeleteOutline,
                                contentDescription = "Delete IOU",
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    null
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ShiftlySlidingSegmentedControl(
                    options = IouTab.entries,
                    selectedOption = selectedTab,
                    labelProvider = { it.label },
                    onSelect = { selectedTab = it },
                    height = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(flatFill, RoundedCornerShape(20.dp))
                        .border(0.5.dp, colors.divider, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Amount",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cleanSymbol,
                                style = heroAmountStyle,
                                color = if (amountText.isEmpty()) colors.textMuted else colors.textPrimary,
                                maxLines = 1
                            )
                            if (cleanSymbol.length > 1) {
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (amountText.isEmpty()) {
                                    Text(
                                        text = "0",
                                        style = heroAmountStyle,
                                        color = colors.textMuted,
                                        maxLines = 1
                                    )
                                }
                                BasicTextField(
                                    value = amountText,
                                    onValueChange = {
                                        amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3)
                                    },
                                    singleLine = true,
                                    textStyle = heroAmountStyle,
                                    cursorBrush = SolidColor(colors.azureAccent),
                                    visualTransformation = ShiftlyThousandsVisualTransformation,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (amountText.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button) {
                                            haptics.lightTick()
                                            amountText = ""
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Close,
                                        contentDescription = "Clear amount",
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(1.dp)
                            .background(dividerColor)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (personName.isEmpty()) {
                                Text(
                                    text = "Person name",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 15.sp
                                    ),
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = personName,
                                onValueChange = { personName = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                ),
                                cursorBrush = SolidColor(colors.azureAccent),
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (personName.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        haptics.lightTick()
                                        personName = ""
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear person name",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                // Due date options filling the bottom sheet
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IouQuickChip(
                            label = "None",
                            selected = dueDateEpochDay == null,
                            onClick = {
                                haptics.lightTick()
                                dueDateEpochDay = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                        val customLabel = dueDateEpochDay?.let {
                            runCatching { LocalDate.ofEpochDay(it).format(shortDateFormatter) }.getOrNull()
                        } ?: "Pick date"
                        IouQuickChip(
                            label = customLabel,
                            leadingIcon = PhosphorIcons.CalendarToday,
                            selected = dueDateEpochDay != null,
                            onClick = {
                                haptics.lightTick()
                                showDueDatePicker = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Wallet sync (new) or Mark settled (edit)
                if (existingEntry == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(flatFill, RoundedCornerShape(18.dp))
                            .shiftlyCardDepthOutline(RoundedCornerShape(18.dp), ShiftlyOutlineVariant.INPUT)
                            .clickable(role = Role.Switch) {
                                haptics.lightTick()
                                syncWalletOnCreate = !syncWalletOnCreate
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = if (selectedTab.isLent) "Deduct from wallet" else "Add to wallet",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = colors.textPrimary
                            )
                            if (syncWalletOnCreate) {
                                Text(
                                    text = selectedWalletOption?.displayName ?: WalletBalanceCalculator.DEFAULT_CASH_DISPLAY_NAME,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.azureAccent,
                                    modifier = Modifier
                                        .clickable(role = Role.Button) {
                                            haptics.lightTick()
                                            showWalletPicker = true
                                        }
                                        .padding(top = 2.dp)
                                )
                            }
                        }
                        ShiftlyIosSwitch(
                            checked = syncWalletOnCreate,
                            onCheckedChange = {
                                haptics.lightTick()
                                syncWalletOnCreate = it
                            }
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(flatFill, RoundedCornerShape(18.dp))
                            .shiftlyCardDepthOutline(RoundedCornerShape(18.dp), ShiftlyOutlineVariant.INPUT)
                            .clickable(role = Role.Switch) {
                                haptics.lightTick()
                                isSettled = !isSettled
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mark settled",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary
                        )
                        ShiftlyIosSwitch(
                            checked = isSettled,
                            onCheckedChange = {
                                haptics.lightTick()
                                isSettled = it
                            }
                        )
                    }
                }

                // Unified Note input field
                IouFlatInput(
                    label = "Note",
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = "Add note",
                    fillColor = flatFill,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sheetBg)
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 24.dp)
            ) {
                val saveLabel = when {
                    existingEntry != null -> "Save changes"
                    isValid -> "Save IOU · ${formatHomeCurrency(cleanSymbol, parsedAmount)}"
                    else -> "Save IOU"
                }
                Button(
                    onClick = {
                        if (isValid) {
                            haptics.confirm()
                            onSave(
                                personName.trim(),
                                parsedAmount,
                                selectedTab.isLent,
                                noteText.trim(),
                                dueDateEpochDay,
                                isSettled,
                                if (existingEntry == null && syncWalletOnCreate) {
                                    selectedWalletOption?.key ?: selectedWalletKey
                                } else {
                                    null
                                }
                            )
                        }
                    },
                    enabled = isValid,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAccent,
                        disabledContainerColor = colors.inputSurface,
                        disabledContentColor = colors.disabledContent
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = saveLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ).tabular()
                    )
                }
            }
        }
    }

    if (showDueDatePicker) {
        ShiftlyDatePickerDialog(
            initialDate = dueDateEpochDay?.let { runCatching { LocalDate.ofEpochDay(it) }.getOrNull() }
                ?: today.plusDays(7),
            onDismiss = { showDueDatePicker = false },
            onConfirm = { picked ->
                dueDateEpochDay = picked.toEpochDay()
                showDueDatePicker = false
            }
        )
    }

    if (showWalletPicker) {
        QuickAddWalletPickerSheet(
            wallets = walletOptions,
            selectedWalletKey = selectedWalletOption?.key ?: selectedWalletKey,
            currencySymbol = currencySymbol,
            enteredAmount = if (selectedTab.isLent) parsedAmount else 0.0,
            title = if (selectedTab.isLent) "Deduct from wallet" else "Add to wallet",
            onSelect = { chosen ->
                selectedWalletKey = chosen.key
                showWalletPicker = false
            },
            onAddWallet = {
                showWalletPicker = false
                onOpenWallets()
            },
            onDismiss = { showWalletPicker = false }
        )
    }
}

@Composable
private fun IouQuickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val colors = ShiftlyColors.current
    val reduceMotion = rememberReduceMotionEnabled()
    val shape = CircleShape
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.azurePrimary else colors.inputSurface,
        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
        label = "iouChipBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textPrimary,
        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
        label = "iouChipText"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.iconNeutral,
        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
        label = "iouChipIcon"
    )
    Row(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(shape)
            .background(bgColor, shape)
            .shiftlyPressClickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp
            ).tabular(),
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun IouFlatInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fillColor: Color,
    prefix: String? = null,
    tabular: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val colors = ShiftlyColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
            color = colors.textSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(fillColor, RoundedCornerShape(18.dp))
                .shiftlyCardDepthOutline(RoundedCornerShape(18.dp), ShiftlyOutlineVariant.INPUT)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!prefix.isNullOrEmpty()) {
                Text(
                    text = prefix.trim(),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        fontFeatureSettings = if (tabular) "tnum" else null
                    ),
                    color = if (value.isEmpty()) colors.textMuted else colors.textPrimary
                )
                if (prefix.trim().length > 1) {
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 15.sp,
                            fontFeatureSettings = if (tabular) "tnum" else null
                        ),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        fontFeatureSettings = if (tabular) "tnum" else null,
                        color = colors.textPrimary
                    ),
                    cursorBrush = SolidColor(colors.azureAccent),
                    keyboardOptions = keyboardOptions,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

package com.example.shiftly.ui.screens.utang

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.navigation.QuickAddWalletOption
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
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
    val truncated = BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN)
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
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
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
            // Summary card with outside top-left label
            item(key = "iou_summary") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Summary",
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyCard(ShiftlyShapes.Card)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Owed to me",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textMuted
                            )
                            Text(
                                text = if (state.balancesHidden) {
                                    maskedText
                                } else {
                                    formatHomeCurrency(cleanSymbol, state.owedToMeRemainingTotal)
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                ).tabular(),
                                color = if (state.owedToMeRemainingTotal > 0.004) colors.mintTextOnSurface else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${state.owedToMeOpenCount} open",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.textSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(46.dp)
                                .background(dividerColor)
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "I owe",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textMuted
                            )
                            Text(
                                text = if (state.balancesHidden) {
                                    maskedText
                                } else {
                                    formatHomeCurrency(cleanSymbol, state.iOweRemainingTotal)
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                ).tabular(),
                                color = if (state.iOweRemainingTotal > 0.004) colors.coralTextOnSurface else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${state.iOweOpenCount} open",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Segmented control: Owed to me | I owe
            item(key = "iou_tabs") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShiftlyShapes.Control)
                        .background(colors.card, ShiftlyShapes.Control)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    IouTab.entries.forEach { tab ->
                        val isSelected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (isSelected) colors.azurePrimary else Color.Transparent,
                                    RoundedCornerShape(9.dp)
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    if (!isSelected) {
                                        haptics.lightTick()
                                        activeTab = tab
                                    }
                                }
                                .semantics { selected = isSelected },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 13.sp
                                ),
                                color = if (isSelected) colors.onAccent else colors.textSecondary
                            )
                        }
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item(key = "iou_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyCard(ShiftlyShapes.Card)
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Payments,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (activeTab == IouTab.OWED_TO_ME) "No one owes you yet" else "You don't owe anyone",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        ShiftlyTopBarActionPill(
                            label = "Add IOU",
                            leadingIcon = PhosphorIcons.Add,
                            onClick = { showAddSheet = true }
                        )
                    }
                }
            } else {
                item(key = "iou_list_group") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyCard(ShiftlyShapes.Card)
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

                            ShiftlySwipeActionRow(
                                shape = ShiftlyShapes.Control,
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
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 10.dp),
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
                                                    Text(
                                                        text = "Settled",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontSize = 12.sp
                                                        ),
                                                        color = colors.mintTextOnSurface
                                                    )
                                                } else if (dueInfo != null) {
                                                    Text(
                                                        text = dueInfo.first,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.Medium,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = if (dueInfo.second) colors.coralTextOnSurface else colors.azureAccent
                                                    )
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

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                                    fontSize = 15.sp
                                                ).tabular(),
                                                color = when {
                                                    isSettled -> colors.textMuted
                                                    entry.isLent -> colors.mintTextOnSurface
                                                    else -> colors.coralTextOnSurface
                                                },
                                                maxLines = 1
                                            )
                                            if (!isSettled) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(ShiftlyShapes.Chip)
                                                        .background(colors.inputSurface, ShiftlyShapes.Chip)
                                                        .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                                                        .shiftlyPressClickable(role = Role.Button) {
                                                            haptics.lightTick()
                                                            payingEntry = entry
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Pay",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp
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
                                        .padding(horizontal = 16.dp)
                                        .height(1.dp)
                                        .background(dividerColor)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky header with smooth scroll fade
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            ShiftlySubScreenTopBar(
                title = "IOU tracker",
                onBack = onBack,
                modifier = Modifier.statusBarsPadding(),
                trailing = {
                    ShiftlyTopBarActionPill(
                        label = "Add",
                        leadingIcon = PhosphorIcons.Add,
                        onClick = { showAddSheet = true }
                    )
                }
            )

            val showTopFade by remember(listState) {
                derivedStateOf { listState.canScrollBackward }
            }
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
                label = "iouTopFade"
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
            message = "Remove ${entry.personName} from your IOU list?",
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
            ?.let { BigDecimal.valueOf(it).setScale(2, RoundingMode.DOWN).toDouble() }
            ?.coerceAtMost(remaining)
            ?: 0.0
    }

    ShiftlyModalBottomSheet(onDismiss = onDismiss, verticalSpacing = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (entry.isLent) "Record repayment" else "Record payment",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = "${entry.personName} · ${formatHomeCurrency(currencySymbol, remaining)} remaining",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 12.sp
                    ).tabular(),
                    color = colors.textMuted
                )
            }
            IconButton(
                onClick = {
                    haptics.lightTick()
                    onDismiss()
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Close,
                    contentDescription = "Close",
                    tint = colors.iconNeutral
                )
            }
        }

        IouFlatInput(
            label = "Payment amount",
            value = amountText,
            onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
            placeholder = "0",
            prefix = currencySymbol,
            fillColor = flatFill,
            tabular = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0.25 to "25%", 0.50 to "50%", 1.0 to "Full").forEach { (fraction, label) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .clip(ShiftlyShapes.Chip)
                        .background(flatFill, ShiftlyShapes.Chip)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            val amt = ShiftlyFormatters.round2(remaining * fraction)
                            amountText = formatIouEditableAmount(amt)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.textPrimary
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(flatFill, RoundedCornerShape(14.dp))
                .shiftlyCardDepthOutline(RoundedCornerShape(14.dp), ShiftlyOutlineVariant.INPUT)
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

        Button(
            onClick = {
                if (parsedAmount > 0.0) {
                    onConfirmPayment(
                        parsedAmount,
                        if (syncWallet) (selectedWalletOption?.key ?: selectedWalletKey) else null
                    )
                }
            },
            enabled = parsedAmount > 0.0,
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
                text = if (parsedAmount >= remaining - 0.009) "Settle in full" else "Record payment",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
        }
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
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }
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
            BigDecimal.valueOf(it).setScale(2, RoundingMode.DOWN).toDouble()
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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingEntry == null) "Add IOU" else "Edit IOU",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onRequestDelete != null) {
                        IconButton(
                            onClick = {
                                haptics.lightTick()
                                onRequestDelete()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.DeleteOutline,
                                contentDescription = "Delete IOU",
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Close",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Segmented toggle: Owed to me | I owe
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(ShiftlyShapes.Control)
                        .background(flatFill, ShiftlyShapes.Control)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    IouTab.entries.forEach { tab ->
                        val isSelected = tab == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (isSelected) colors.azurePrimary else Color.Transparent,
                                    RoundedCornerShape(9.dp)
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    if (!isSelected) {
                                        haptics.lightTick()
                                        selectedTab = tab
                                    }
                                }
                                .semantics { selected = isSelected },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 13.sp
                                ),
                                color = if (isSelected) colors.onAccent else colors.textSecondary
                            )
                        }
                    }
                }

                // Unified Hero Amount + Person Name card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(flatFill, RoundedCornerShape(16.dp))
                        .shiftlyCardDepthOutline(RoundedCornerShape(16.dp), ShiftlyOutlineVariant.INPUT)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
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
                            Text(
                                text = if (selectedTab.isLent) "Owed to you" else "You owe",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = when {
                                    parsedAmount <= 0.0 -> colors.textMuted
                                    selectedTab.isLent -> colors.mintTextOnSurface
                                    else -> colors.coralTextOnSurface
                                }
                            )
                        }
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
                                        amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2)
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
                                    text = "Person name (e.g. Alex)",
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

                // 1-tap Due date quick chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Due date",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IouQuickChip(
                            label = "None",
                            selected = dueDateEpochDay == null,
                            onClick = {
                                haptics.lightTick()
                                dueDateEpochDay = null
                            }
                        )
                        IouQuickChip(
                            label = "In 7 days",
                            selected = dueDateEpochDay == in7DaysEpoch,
                            onClick = {
                                haptics.lightTick()
                                dueDateEpochDay = in7DaysEpoch
                            }
                        )
                        IouQuickChip(
                            label = "15th",
                            selected = dueDateEpochDay == next15thEpoch,
                            onClick = {
                                haptics.lightTick()
                                dueDateEpochDay = next15thEpoch
                            }
                        )
                        IouQuickChip(
                            label = "30th",
                            selected = dueDateEpochDay == next30thEpoch,
                            onClick = {
                                haptics.lightTick()
                                dueDateEpochDay = next30thEpoch
                            }
                        )
                        val customLabel = if (isCustomDueDate) {
                            dueDateEpochDay?.let {
                                runCatching { LocalDate.ofEpochDay(it).format(shortDateFormatter) }.getOrNull()
                            } ?: "Pick date"
                        } else {
                            "Pick date"
                        }
                        IouQuickChip(
                            label = customLabel,
                            leadingIcon = PhosphorIcons.CalendarToday,
                            selected = isCustomDueDate,
                            onClick = {
                                haptics.lightTick()
                                showDueDatePicker = true
                            }
                        )
                    }
                }

                // Wallet sync (new) or Mark settled (edit)
                if (existingEntry == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(flatFill, RoundedCornerShape(14.dp))
                            .shiftlyCardDepthOutline(RoundedCornerShape(14.dp), ShiftlyOutlineVariant.INPUT)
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
                            .clip(RoundedCornerShape(14.dp))
                            .background(flatFill, RoundedCornerShape(14.dp))
                            .shiftlyCardDepthOutline(RoundedCornerShape(14.dp), ShiftlyOutlineVariant.INPUT)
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

                // Collapsible optional note
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(ShiftlyShapes.Chip)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                showNoteField = !showNoteField
                            }
                            .padding(horizontal = 2.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (showNoteField) PhosphorIcons.Remove else PhosphorIcons.Add,
                            contentDescription = null,
                            tint = colors.azureAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (showNoteField) {
                                "Hide note"
                            } else if (noteText.isNotBlank()) {
                                "Edit note"
                            } else {
                                "Add note"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = colors.azureAccent
                        )
                    }

                    AnimatedVisibility(
                        visible = showNoteField,
                        enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
                    ) {
                        IouFlatInput(
                            label = "Note",
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = "What is this for?",
                            fillColor = flatFill,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )
                    }
                }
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
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val colors = ShiftlyColors.current
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(shape)
            .background(if (selected) colors.azurePrimary else colors.inputSurface, shape)
            .then(
                if (selected) Modifier else Modifier.shiftlyCardDepthOutline(shape, ShiftlyOutlineVariant.INPUT)
            )
            .shiftlyPressClickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (selected) colors.onAccent else colors.iconNeutral,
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
            color = if (selected) colors.onAccent else colors.textPrimary,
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
                .clip(RoundedCornerShape(14.dp))
                .background(fillColor, RoundedCornerShape(14.dp))
                .shiftlyCardDepthOutline(RoundedCornerShape(14.dp), ShiftlyOutlineVariant.INPUT)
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

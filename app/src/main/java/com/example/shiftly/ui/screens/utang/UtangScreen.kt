package com.example.shiftly.ui.screens.utang

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.ModalBottomSheet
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
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.SpaceGroteskFontFamily
import com.example.shiftly.ui.theme.DmSansFontFamily

private enum class UtangTab(val label: String, val isLent: Boolean) {
    PAUTANG("Pautang", true),
    HUMIRAM("Humiram", false)
}

@Immutable
data class UtangUiState(
    val currencySymbol: String = "₱",
    val balancesHidden: Boolean = false,
    val entries: List<IouEntrySetting> = emptyList(),
    val pautangUnpaidTotal: Double = 0.0,
    val humiramUnpaidTotal: Double = 0.0,
    val pautangUnpaidCount: Int = 0,
    val humiramUnpaidCount: Int = 0
)

class UtangViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    val uiState: StateFlow<UtangUiState> = combine(
        repository.currencySymbol,
        repository.balancesHidden,
        repository.iouEntries
    ) { currency, hidden, entries ->
        val pautangUnpaid = entries.filter { it.isLent && !it.isSettled }
        val humiramUnpaid = entries.filter { !it.isLent && !it.isSettled }
        UtangUiState(
            currencySymbol = currency,
            balancesHidden = hidden,
            entries = entries,
            pautangUnpaidTotal = pautangUnpaid.sumOf { it.amount.coerceAtLeast(0.0) },
            humiramUnpaidTotal = humiramUnpaid.sumOf { it.amount.coerceAtLeast(0.0) },
            pautangUnpaidCount = pautangUnpaid.size,
            humiramUnpaidCount = humiramUnpaid.size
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

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UtangViewModel(repository) as T
        }
    }
}

private fun formatUtangEditableAmount(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN)
    if (truncated.compareTo(BigDecimal.ZERO) == 0) return ""
    val stripped = truncated.stripTrailingZeros()
    return if (stripped.scale() <= 0) stripped.toBigInteger().toString() else stripped.toPlainString()
}

@Composable
fun UtangScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) }
) {
    val viewModel: UtangViewModel = viewModel(factory = UtangViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val listState = rememberLazyListState()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()) }

    var activeTab by remember { mutableStateOf(UtangTab.PAUTANG) }
    var showAddSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<IouEntrySetting?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<IouEntrySetting?>(null) }

    val filteredEntries = remember(state.entries, activeTab) {
        state.entries
            .filter { it.isLent == activeTab.isLent }
            .sortedWith(compareBy<IouEntrySetting> { it.isSettled }.thenByDescending { it.dateEpochDay })
    }

    val cleanSymbol = state.currencySymbol.trim().ifEmpty { "₱" }
    val maskedText = "$cleanSymbol ••••"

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
            // Flat summary card
            item(key = "utang_summary") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shiftlyLightCardElevation(shape = RoundedCornerShape(22.dp), elevation = 4.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.card)
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Pautang",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textMuted
                        )
                        Text(
                            text = if (state.balancesHidden) {
                                maskedText
                            } else {
                                formatHomeCurrency(cleanSymbol, state.pautangUnpaidTotal)
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ).tabular(),
                            color = if (state.pautangUnpaidTotal > 0.004) colors.mintTextOnSurface else colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${state.pautangUnpaidCount} unpaid",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textSecondary
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Humiram",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textMuted
                        )
                        Text(
                            text = if (state.balancesHidden) {
                                maskedText
                            } else {
                                formatHomeCurrency(cleanSymbol, state.humiramUnpaidTotal)
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ).tabular(),
                            color = if (state.humiramUnpaidTotal > 0.004) colors.coralTextOnSurface else colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${state.humiramUnpaidCount} unpaid",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Single flat pill track toggle matching Settings theme bar
            item(key = "utang_tabs") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(colors.inputSurface)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    UtangTab.entries.forEach { tab ->
                        val isSelected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) colors.azurePrimary else Color.Transparent)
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
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = if (isSelected) colors.onAccent else colors.textSecondary
                            )
                        }
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item(key = "utang_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Payments,
                            contentDescription = null,
                            tint = colors.textSecondary.copy(alpha = 0.7f),
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (activeTab == UtangTab.PAUTANG) "No pautang yet" else "No humiram yet",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tap + New to record one.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontSize = 13.sp
                            ),
                            color = colors.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(
                    items = filteredEntries,
                    key = { it.id },
                    contentType = { "utang_row" }
                ) { entry ->
                    val dateLabel = remember(entry.dateEpochDay, dateFormatter) {
                        runCatching { LocalDate.ofEpochDay(entry.dateEpochDay).format(dateFormatter) }.getOrDefault("")
                    }
                    ShiftlySwipeActionRow(
                        shape = RoundedCornerShape(14.dp),
                        startToEndAction = ShiftlySwipeAction(
                            imageVector = if (entry.isSettled) PhosphorIcons.Refresh else PhosphorIcons.Check,
                            label = if (entry.isSettled) "Reopen" else "Settle",
                            backgroundColor = if (entry.isSettled) colors.azurePrimary else colors.mintBright,
                            onTrigger = {
                                haptics.lightTick()
                                val previous = state.entries
                                val updated = previous.map {
                                    if (it.id == entry.id) it.copy(isSettled = !it.isSettled) else it
                                }
                                viewModel.saveEntries(updated)
                                onShowUndoMessage(
                                    if (entry.isSettled) "Reopened ${entry.personName}" else "Marked ${entry.personName} settled",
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
                        // Unboxed row directly on pure black
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.background)
                                .defaultMinSize(minHeight = 56.dp)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    editingEntry = entry
                                }
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = entry.personName,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            textDecoration = if (entry.isSettled) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (entry.isSettled) colors.textSecondary else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (entry.isSettled) {
                                        Text(
                                            text = "Settled",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = DmSansFontFamily,
                                                fontSize = 11.sp
                                            ),
                                            color = colors.mintTextOnSurface
                                        )
                                    }
                                }
                                val sub = buildString {
                                    if (dateLabel.isNotBlank()) append(dateLabel)
                                    if (entry.note.isNotBlank()) {
                                        if (isNotEmpty()) append(" · ")
                                        append(entry.note.trim())
                                    }
                                }
                                if (sub.isNotBlank()) {
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = DmSansFontFamily,
                                            fontSize = 12.sp
                                        ),
                                        color = colors.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = if (state.balancesHidden) {
                                    maskedText
                                } else {
                                    formatHomeCurrency(cleanSymbol, entry.amount)
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ).tabular(),
                                color = when {
                                    entry.isSettled -> colors.textMuted
                                    entry.isLent -> colors.mintTextOnSurface
                                    else -> colors.coralTextOnSurface
                                },
                                maxLines = 1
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
                            imageVector = PhosphorIcons.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textSecondary
                        )
                    }
                    Text(
                        text = "Utang",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = SpaceGroteskFontFamily,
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
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(colors.navActivePillFill)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            showAddSheet = true
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Add,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "New",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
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
                label = "utangTopFade"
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

    if (showAddSheet || editingEntry != null) {
        val target = editingEntry
        AddEditUtangSheet(
            currencySymbol = cleanSymbol,
            defaultTab = activeTab,
            existingEntry = target,
            onDismiss = {
                showAddSheet = false
                editingEntry = null
            },
            onSave = { personName, amount, isLent, note, isSettled ->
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
                            isSettled = false
                        )
                    ) + previous
                } else {
                    previous.map {
                        if (it.id == target.id) {
                            it.copy(
                                personName = personName,
                                amount = amount,
                                isLent = isLent,
                                note = note,
                                isSettled = isSettled
                            )
                        } else it
                    }
                }
                viewModel.saveEntries(updated)
                activeTab = if (isLent) UtangTab.PAUTANG else UtangTab.HUMIRAM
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
            title = "Delete utang?",
            message = "Remove ${entry.personName} from your utang list?",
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
private fun AddEditUtangSheet(
    currencySymbol: String,
    defaultTab: UtangTab,
    existingEntry: IouEntrySetting?,
    onDismiss: () -> Unit,
    onSave: (personName: String, amount: Double, isLent: Boolean, note: String, isSettled: Boolean) -> Unit,
    onRequestDelete: (() -> Unit)?
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = colors.sheetSurface
    val flatFill = colors.inputSurface

    var selectedTab by remember(existingEntry) {
        mutableStateOf(
            when {
                existingEntry == null -> defaultTab
                existingEntry.isLent -> UtangTab.PAUTANG
                else -> UtangTab.HUMIRAM
            }
        )
    }
    var amountText by remember(existingEntry) {
        mutableStateOf(existingEntry?.let { formatUtangEditableAmount(it.amount) }.orEmpty())
    }
    var personName by remember(existingEntry) { mutableStateOf(existingEntry?.personName.orEmpty()) }
    var noteText by remember(existingEntry) { mutableStateOf(existingEntry?.note.orEmpty()) }
    var isSettled by remember(existingEntry) { mutableStateOf(existingEntry?.isSettled ?: false) }

    val parsedAmount = remember(amountText) {
        amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let {
            BigDecimal.valueOf(it).setScale(2, RoundingMode.DOWN).toDouble()
        } ?: 0.0
    }
    val isValid = parsedAmount > 0.0 && personName.trim().isNotEmpty()
    val clueText = when {
        parsedAmount <= 0.0 && personName.trim().isEmpty() -> "Enter an amount and person name to save."
        parsedAmount <= 0.0 -> "Enter an amount greater than 0."
        personName.trim().isEmpty() -> "Enter a person name."
        else -> null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.dragHandle)
            )
        },
        shape = SmokedSheetTopShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingEntry == null) "Add utang" else "Edit utang",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SpaceGroteskFontFamily,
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
                                contentDescription = "Delete utang",
                                tint = colors.coralBright,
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
                            tint = colors.textSecondary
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
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Segmented toggle matching shared corner radius
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(flatFill)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    UtangTab.entries.forEach { tab ->
                        val isSelected = tab == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) colors.azurePrimary else Color.Transparent)
                                .clickable(role = Role.RadioButton) {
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
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = if (isSelected) colors.onAccent else colors.textSecondary
                            )
                        }
                    }
                }

                // Amount starting at ₱0
                UtangFlatInput(
                    label = "Amount",
                    value = amountText,
                    onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                    placeholder = "0",
                    prefix = currencySymbol,
                    fillColor = flatFill,
                    tabular = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                UtangFlatInput(
                    label = "Person name",
                    value = personName,
                    onValueChange = { personName = it },
                    placeholder = "e.g. Juan",
                    fillColor = flatFill,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )

                UtangFlatInput(
                    label = "Note (optional)",
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = "What is this for?",
                    fillColor = flatFill,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )

                if (existingEntry != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(flatFill)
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
                                fontFamily = DmSansFontFamily,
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

                if (clueText != null) {
                    Text(
                        text = clueText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sheetBg)
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 24.dp)
            ) {
                Button(
                    onClick = {
                        if (isValid) {
                            haptics.confirm()
                            onSave(
                                personName.trim(),
                                parsedAmount,
                                selectedTab.isLent,
                                noteText.trim(),
                                isSettled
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
                        text = if (existingEntry == null) "Save utang" else "Save changes",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun UtangFlatInput(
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
                fontFamily = DmSansFontFamily,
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
                .background(fillColor)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!prefix.isNullOrEmpty()) {
                Text(
                    text = prefix.trim(),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = DmSansFontFamily,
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
                            fontFamily = DmSansFontFamily,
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
                        fontFamily = DmSansFontFamily,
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

package com.example.shiftly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.IouEntrySetting
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlySegmentedToggle
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetCloseButton
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.util.UUID
import kotlinx.coroutines.delay

private val ToolsGlassCardShape = RoundedCornerShape(22.dp)

@Composable
private fun Modifier.trensitToolGlassCard(
    shape: Shape = ToolsGlassCardShape
): Modifier {
    val colors = ShiftlyColors.current
    return this
        .clip(shape)
        .background(colors.card, shape)
}

@Composable
internal fun ToolActionCard(
    title: String,
    icon: ImageVector,
    summaryPrimary: String,
    summarySecondary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summaryPrimaryColor: Color = ShiftlyColors.current.textPrimary,
    summarySecondaryColor: Color = ShiftlyColors.current.textSecondaryStrong
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 114.dp)
            .trensitToolGlassCard(shape = ToolsGlassCardShape)
            .shiftlyPressClickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textSecondaryStrong,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp
                ),
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Text(
                text = summaryPrimary,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 22.sp
                ).tabular(),
                color = summaryPrimaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = summarySecondary,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ).tabular(),
                color = summarySecondaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun ToolCompactRow(
    title: String,
    icon: ImageVector,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .trensitToolGlassCard(shape = RoundedCornerShape(18.dp))
            .shiftlyPressClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 18.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = hint,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// =============================================================================
// Utang (Pautang / Humiram) Sheet & History Sheet
// =============================================================================

private enum class UtangType(val label: String, val isLent: Boolean) {
    PAUTANG(label = "Pautang", isLent = true),
    HUMIRAM(label = "Humiram", isLent = false)
}

@Composable
fun UtangSheetContent(
    currencySymbol: String,
    entries: List<IouEntrySetting>,
    onSaveEntries: (List<IouEntrySetting>) -> Unit,
    onDismiss: () -> Unit = {}
) {
    var personName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(UtangType.PAUTANG) }
    var noteText by remember { mutableStateOf("") }

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull() ?: 0.0 }
    val hasValidNewEntry = personName.isNotBlank() && parsedAmount.isFinite() && parsedAmount > 0.0
    val notePlaceholder = "What is this for? (optional)"
    val submitLabel = if (selectedType == UtangType.PAUTANG) "Save Pautang" else "Save Humiram"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ShiftlySegmentedToggle(
            options = UtangType.entries,
            selectedOption = selectedType,
            optionLabel = { it.label },
            onSelect = { selectedType = it }
        )

        UtangFormCard(
            currencySymbol = currencySymbol,
            personName = personName,
            onPersonNameChange = { personName = it },
            amountText = amountText,
            onAmountTextChange = { amountText = it },
            noteText = noteText,
            onNoteTextChange = { noteText = it },
            notePlaceholder = notePlaceholder
        )

        ShiftlyBlueSaveButton(
            text = submitLabel,
            enabled = hasValidNewEntry,
            onClick = {
                if (hasValidNewEntry) {
                    val newEntry = IouEntrySetting(
                        id = UUID.randomUUID().toString(),
                        personName = personName.trim(),
                        amount = parsedAmount,
                        isLent = selectedType.isLent,
                        note = noteText.trim(),
                        isSettled = false
                    )
                    onSaveEntries(listOf(newEntry) + entries)
                    onDismiss()
                }
            }
        )
    }
}

private enum class UtangHistoryFilter(val label: String) {
    ALL("All"),
    PAUTANG("Pautang"),
    HUMIRAM("Humiram")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtangHistoryBottomSheet(
    currencySymbol: String,
    entries: List<IouEntrySetting>,
    onSaveEntries: (List<IouEntrySetting>) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val itemList = remember(entries) {
        mutableStateListOf<IouEntrySetting>().apply { addAll(entries) }
    }

    var filter by remember { mutableStateOf(UtangHistoryFilter.ALL) }
    var pendingDeleteEntry by remember { mutableStateOf<IouEntrySetting?>(null) }
    var lastDeletedUtang by remember { mutableStateOf<Pair<Int, IouEntrySetting>?>(null) }

    LaunchedEffect(lastDeletedUtang) {
        if (lastDeletedUtang != null) {
            delay(4_000L)
            lastDeletedUtang = null
        }
    }

    val filteredItems = remember(itemList.toList(), filter) {
        when (filter) {
            UtangHistoryFilter.ALL -> itemList.toList()
            UtangHistoryFilter.PAUTANG -> itemList.filter { it.isLent }
            UtangHistoryFilter.HUMIRAM -> itemList.filter { !it.isLent }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SmokedSheetTopShape
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ShiftlySheetHeader(title = "Utang History")

                ShiftlySegmentedToggle(
                    options = UtangHistoryFilter.entries,
                    selectedOption = filter,
                    optionLabel = { it.label },
                    onSelect = { filter = it }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (filter) {
                                    UtangHistoryFilter.ALL -> "No Pautang or Humiram history yet"
                                    UtangHistoryFilter.PAUTANG -> "No Pautang records yet"
                                    UtangHistoryFilter.HUMIRAM -> "No Humiram records yet"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        filteredItems.forEach { entry ->
                            key(entry.id) {
                                val rowShape = RoundedCornerShape(14.dp)
                                ShiftlySwipeActionRow(
                                    shape = rowShape,
                                    startToEndAction = ShiftlySwipeAction(
                                        imageVector = if (entry.isSettled) Icons.Outlined.Refresh else Icons.Outlined.Check,
                                        label = if (entry.isSettled) "Reopen" else "Settle",
                                        backgroundColor = if (entry.isSettled) colors.azurePrimary else colors.mintBright,
                                        onTrigger = {
                                            val currentIdx = itemList.indexOfFirst { it.id == entry.id }
                                            if (currentIdx >= 0) {
                                                val currentEntry = itemList[currentIdx]
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                itemList[currentIdx] = currentEntry.copy(isSettled = !currentEntry.isSettled)
                                                onSaveEntries(itemList.toList())
                                            }
                                        }
                                    ),
                                    endToStartAction = ShiftlySwipeAction(
                                        imageVector = Icons.Outlined.Delete,
                                        label = "Delete",
                                        backgroundColor = colors.coralBright,
                                        onTrigger = {
                                            val currentIdx = itemList.indexOfFirst { it.id == entry.id }
                                            if (currentIdx >= 0) {
                                                val removed = itemList.removeAt(currentIdx)
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onSaveEntries(itemList.toList())
                                                lastDeletedUtang = currentIdx to removed
                                            }
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(rowShape)
                                            .background(colors.cardElevated)
                                            .heightIn(min = 56.dp)
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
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
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = TikTokSansFontFamily,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 15.sp
                                                    ),
                                                    color = if (entry.isSettled) colors.textSecondary else colors.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (entry.isSettled) {
                                                    Text(
                                                        text = "• Settled",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.mintInk
                                                    )
                                                }
                                            }

                                            val typeLabel = if (entry.isLent) "Pautang" else "Humiram"
                                            val subText = "$typeLabel • ${entry.note.ifBlank { "No note" }}"
                                            Text(
                                                text = subText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = ShiftlyFormatters.formatCurrency(
                                                    symbol = currencySymbol,
                                                    amount = entry.amount,
                                                    showPlus = entry.isLent,
                                                    showMinus = !entry.isLent
                                                ),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = TikTokSansFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ).tabular(),
                                                color = when {
                                                    entry.isSettled -> colors.textSecondary
                                                    entry.isLent -> colors.mintInk
                                                    else -> colors.coralInk
                                                }
                                            )

                                            ShiftlyIosSwitch(
                                                checked = entry.isSettled,
                                                onCheckedChange = { settled ->
                                                    val currentIdx = itemList.indexOfFirst { it.id == entry.id }
                                                    if (currentIdx >= 0) {
                                                        itemList[currentIdx] = itemList[currentIdx].copy(isSettled = settled)
                                                        onSaveEntries(itemList.toList())
                                                    }
                                                }
                                            )

                                            IconButton(
                                                onClick = { pendingDeleteEntry = entry },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                ShiftlyAnimatedIcon(
                                                    imageVector = Icons.Outlined.Delete,
                                                    contentDescription = "Delete entry",
                                                    tint = colors.coralInk,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    lastDeletedUtang?.let { (deletedIdx, deletedEntry) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.cardElevated,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Removed ${deletedEntry.personName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        val insertAt = deletedIdx.coerceIn(0, itemList.size)
                                        itemList.add(insertAt, deletedEntry)
                                        onSaveEntries(itemList.toList())
                                        lastDeletedUtang = null
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = "Undo",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = TikTokSansFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colors.azureAccent
                                    )
                                }
                            }
                        }
                    }
                }

                ShiftlySheetCloseButton(
                    label = "Close",
                    onClick = onDismiss
                )
            }
        }
    }

    pendingDeleteEntry?.let { entryToDelete ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Record?",
            message = "Delete Utang for ${entryToDelete.personName}?",
            onDismiss = { pendingDeleteEntry = null },
            onConfirm = {
                itemList.removeAll { it.id == entryToDelete.id }
                onSaveEntries(itemList.toList())
                pendingDeleteEntry = null
            }
        )
    }
}

@Composable
private fun UtangFormCard(
    currencySymbol: String,
    personName: String,
    onPersonNameChange: (String) -> Unit,
    amountText: String,
    onAmountTextChange: (String) -> Unit,
    noteText: String,
    onNoteTextChange: (String) -> Unit,
    notePlaceholder: String = "What is this for? (optional)"
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShiftlyHeroAmountField(
            value = amountText,
            onValueChange = { onAmountTextChange(ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3)) },
            currencySymbol = currencySymbol,
            label = "Amount",
            placeholder = "0.00"
        )
        ShiftlyFormTextField(
            label = "Person Name",
            value = personName,
            onValueChange = onPersonNameChange,
            placeholder = "e.g., Juan"
        )
        ShiftlyFormTextField(
            label = "Note",
            value = noteText,
            onValueChange = onNoteTextChange,
            placeholder = notePlaceholder
        )
    }
}

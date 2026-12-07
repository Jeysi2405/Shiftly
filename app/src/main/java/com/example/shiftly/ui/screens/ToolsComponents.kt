package com.example.shiftly.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.R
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
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.delay

internal val TrensitToolsPitchBlack = Color(0xFF000000)
internal val TrensitToolsCardSurface = Color(0xFF121215)
internal val TrensitToolsCardBorder = Color(0xFF2C2C30)
internal val TrensitToolsInnerBorder = Color(0xFF222226)
internal val TrensitToolsBadgeSurface = Color(0xFF1C1C21)
internal val TrensitToolsMutedGray = Color(0xFF8E8E93)
internal val TrensitToolsPureWhite = Color(0xFFFFFFFF)
internal val TrensitToolsGainGreen = Color(0xFF34D399)
internal val TrensitToolsLossCoral = Color(0xFFFB7185)

private val ToolsGlassCardShape = RoundedCornerShape(24.dp)

private fun Modifier.trensitToolGlassCard(
    shape: Shape = ToolsGlassCardShape
): Modifier = this
    .clip(shape)
    .background(TrensitToolsCardSurface, shape)
    .border(
        width = 1.dp,
        color = TrensitToolsCardBorder,
        shape = shape
    )

@Composable
internal fun ToolsSectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(Locale.ENGLISH),
        style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        ),
        color = TrensitToolsMutedGray,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
internal fun ToolActionCard(
    title: String,
    metric: String,
    @DrawableRes iconRes: Int,
    metricColor: Color = TrensitToolsPureWhite,
    isSpotlightHidden: Boolean = false,
    onClickWithBounds: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    var iconBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 112.dp)
            .trensitToolGlassCard(shape = ToolsGlassCardShape)
            .shiftlyPressClickable(onClick = { onClickWithBounds(iconBoundsInRoot) })
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ShiftlyAnimatedIcon(
                iconRes = iconRes,
                contentDescription = null,
                tint = TrensitToolsPureWhite,
                animateOnMount = false,
                repeatIntervalMillis = 0L,
                modifier = Modifier
                    .size(24.dp)
                    .onGloballyPositioned { iconBoundsInRoot = it.boundsInRoot() }
                    .graphicsLayer { alpha = if (isSpotlightHidden) 0f else 1f }
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = TrensitToolsPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metric,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = metricColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun ToolStandaloneCard(
    title: String,
    metric: String,
    @DrawableRes iconRes: Int,
    metricColor: Color = TrensitToolsPureWhite,
    isSpotlightHidden: Boolean = false,
    onClickWithBounds: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    var iconBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 72.dp)
            .trensitToolGlassCard(shape = ToolsGlassCardShape)
            .shiftlyPressClickable(onClick = { onClickWithBounds(iconBoundsInRoot) })
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShiftlyAnimatedIcon(
                iconRes = iconRes,
                contentDescription = null,
                tint = TrensitToolsPureWhite,
                animateOnMount = false,
                repeatIntervalMillis = 0L,
                modifier = Modifier
                    .size(24.dp)
                    .onGloballyPositioned { iconBoundsInRoot = it.boundsInRoot() }
                    .graphicsLayer { alpha = if (isSpotlightHidden) 0f else 1f }
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = TrensitToolsPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(TrensitToolsBadgeSurface, CircleShape)
                    .border(
                        width = 1.dp,
                        color = TrensitToolsCardBorder,
                        shape = CircleShape
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = metric,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = metricColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
            onNoteTextChange = { noteText = it }
        )

        ShiftlySheetBottomButtons(
            onCancel = onDismiss,
            onAction = {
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
            },
            cancelLabel = "Cancel",
            actionLabel = "Save Utang",
            actionEnabled = hasValidNewEntry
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
                                    fontFamily = UrbanistFontFamily,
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
                                        iconRes = if (entry.isSettled) R.drawable.ic_lucide_rotate_ccw else R.drawable.ic_lucide_check,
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
                                        iconRes = R.drawable.ic_lucide_trash_2,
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
                                                        fontFamily = UrbanistFontFamily,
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
                                                text = "${if (entry.isLent) "+" else "-"}${ShiftlyFormatters.formatCurrency(currencySymbol, entry.amount)}",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = UrbanistFontFamily,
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
                                                    iconRes = R.drawable.ic_lucide_trash_2,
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
                                            fontFamily = UrbanistFontFamily,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUtangBottomSheet(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (personName: String, amount: Double, isLent: Boolean, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var personName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(UtangType.PAUTANG) }
    var noteText by remember { mutableStateOf("") }

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull() ?: 0.0 }
    val isValid = personName.trim().isNotEmpty() && parsedAmount.isFinite() && parsedAmount > 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SmokedSheetTopShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ShiftlySheetHeader(title = "Add Utang")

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
                onNoteTextChange = { noteText = it }
            )

            Button(
                onClick = {
                    if (isValid) {
                        onSave(personName.trim(), parsedAmount, selectedType.isLent, noteText.trim())
                    }
                },
                enabled = isValid,
                shape = ShiftlyShapes.Button,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShiftlySaveBlue,
                    contentColor = PureWhite,
                    disabledContainerColor = ShiftlySaveBlue.copy(alpha = 0.35f),
                    disabledContentColor = PureWhite.copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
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
    onNoteTextChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShiftlyFormTextField(
            label = "Person Name",
            value = personName,
            onValueChange = onPersonNameChange,
            placeholder = "e.g., Juan"
        )
        ShiftlyFormTextField(
            label = "Amount",
            value = amountText,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() || it == '.' }
                if (filtered.count { it == '.' } <= 1) onAmountTextChange(filtered)
            },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )
        ShiftlyFormTextField(
            label = "Note",
            value = noteText,
            onValueChange = onNoteTextChange,
            placeholder = "Optional"
        )
    }
}

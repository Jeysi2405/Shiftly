package com.example.shiftly.ui.screens.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.expense.CategoryPromptSheet
import com.example.shiftly.ui.screens.expense.categoryMaterialIcon
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.loans.LoanDueDayPickerDialog
import com.example.shiftly.ui.screens.loans.formatOrdinalDayOfMonth
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal
import java.math.RoundingMode
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private fun formatBillEditableAmount(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN)
    if (truncated.compareTo(BigDecimal.ZERO) == 0) return ""
    val stripped = truncated.stripTrailingZeros()
    return if (stripped.scale() <= 0) stripped.toBigInteger().toString() else stripped.toPlainString()
}

@Composable
fun RecurringBillsSummaryCard(
    state: RecurringBillsUiState,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val cleanSymbol = state.currencySymbol.trim().ifEmpty { "₱" }
    val maskedText = "$cleanSymbol ••••"
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Monthly bills",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary
            )
            if (state.currentMonthLabel.isNotBlank()) {
                Text(
                    text = state.currentMonthLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .background(colors.card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (state.balancesHidden) {
                    maskedText
                } else {
                    formatHomeCurrency(cleanSymbol, state.monthlyTotal)
                },
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                ).tabular(),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Remaining unpaid",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = if (state.balancesHidden) {
                            maskedText
                        } else {
                            formatHomeCurrency(cleanSymbol, state.unpaidTotal)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ).tabular(),
                        color = if (state.unpaidTotal > 0.004) colors.coralTextOnSurface else colors.textMuted
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = "${state.paidCount} paid · ${state.unpaidCount} due",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = colors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun RecurringBillRowItem(
    item: RecurringBillUiItem,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    onClick: () -> Unit,
    onMarkPaid: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val bill = item.entity
    val meta = remember(bill.category, item.dueDayLabel, item.nextDueDateLabel, item.isPaidThisMonth) {
        if (item.isPaidThisMonth) {
            "${bill.category} · ${item.dueDayLabel} · Next ${item.nextDueDateLabel}"
        } else {
            "${bill.category} · ${item.dueDayLabel} · Due ${item.nextDueDateLabel}"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                text = bill.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 12.sp
                ).tabular(),
                color = if (item.isDueSoonOrOverdue) colors.coralTextOnSurface else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (bill.note.isNotBlank()) {
                Text(
                    text = bill.note,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (balancesHidden) {
                    "$cleanSymbol ••••"
                } else {
                    formatHomeCurrency(cleanSymbol, bill.amount)
                },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ).tabular(),
                color = colors.textPrimary,
                maxLines = 1
            )

            if (item.isPaidThisMonth) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.CheckCircle,
                        contentDescription = null,
                        tint = colors.mintTextOnSurface,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Paid",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.mintTextOnSurface
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(colors.navActivePillFill)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            onMarkPaid()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Mark paid",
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRecurringBillSheet(
    currencySymbol: String,
    availableCategories: List<String>,
    editingBill: RecurringBillEntity? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, category: String, dueDayOfMonth: Int, note: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = colors.sheetSurface
    val flatFill = colors.inputSurface
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }

    var titleText by remember(editingBill) { mutableStateOf(editingBill?.title.orEmpty()) }
    var amountText by remember(editingBill) {
        mutableStateOf(editingBill?.let { formatBillEditableAmount(it.amount) }.orEmpty())
    }
    var category by remember(editingBill) {
        mutableStateOf(editingBill?.category?.ifBlank { "Bills" } ?: "Bills")
    }
    var dueDayOfMonth by remember(editingBill) {
        mutableIntStateOf((editingBill?.dueDayOfMonth ?: 1).coerceIn(1, 31))
    }
    var noteText by remember(editingBill) { mutableStateOf(editingBill?.note.orEmpty()) }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showDueDayPicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) {
        amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let {
            BigDecimal.valueOf(it).setScale(2, RoundingMode.DOWN).toDouble()
        } ?: 0.0
    }
    val isValid = titleText.trim().isNotEmpty() && parsedAmount > 0.0
    val clueText = when {
        titleText.trim().isEmpty() && parsedAmount <= 0.0 -> "Enter a bill name and amount to save."
        titleText.trim().isEmpty() -> "Enter a bill name."
        parsedAmount <= 0.0 -> "Enter an amount greater than 0."
        else -> null
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = false,
        horizontalPadding = 0.dp,
        topPadding = 12.dp,
        bottomPadding = 0.dp,
        verticalSpacing = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingBill == null) "Add recurring bill" else "Edit recurring bill",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (editingBill != null && onDelete != null) {
                        IconButton(
                            onClick = {
                                haptics.lightTick()
                                onDelete()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.DeleteOutline,
                                contentDescription = "Delete bill",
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
                            tint = colors.iconNeutral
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
                RecurringFlatField(
                    label = "Bill name",
                    value = titleText,
                    onValueChange = { titleText = it },
                    placeholder = "e.g. Wi-Fi, Rent, Electricity",
                    fillColor = flatFill,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )

                RecurringFlatField(
                    label = "Amount",
                    value = amountText,
                    onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                    placeholder = "0",
                    prefix = cleanSymbol,
                    fillColor = flatFill,
                    tabular = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Category selector matching shared 2-col CategoryPromptSheet (no trailing arrow)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Category",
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
                                .background(flatFill)
                                .clickable(role = Role.Button) {
                                    haptics.lightTick()
                                    showCategoryPicker = true
                                }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = categoryMaterialIcon(category),
                                contentDescription = null,
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Due day selector reusing borderless Loans sheet (no trailing arrow)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Due day",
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
                                .background(flatFill)
                                .clickable(role = Role.Button) {
                                    haptics.lightTick()
                                    showDueDayPicker = true
                                }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.CalendarToday,
                                contentDescription = null,
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = formatOrdinalDayOfMonth(dueDayOfMonth),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ).tabular(),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Borderless Note (optional)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Note (optional)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = colors.textSecondary
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(flatFill)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        if (noteText.isEmpty()) {
                            Text(
                                text = "Account number, reference ID...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 15.sp
                                ),
                                color = colors.textMuted
                            )
                        }
                        BasicTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 14.sp,
                                color = colors.textPrimary
                            ),
                            cursorBrush = SolidColor(colors.azureAccent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (clueText != null) {
                    Text(
                        text = clueText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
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
                                titleText.trim(),
                                parsedAmount,
                                category,
                                dueDayOfMonth,
                                noteText.trim()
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
                        text = if (editingBill == null) "Save bill" else "Save changes",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }
    }

    if (showCategoryPicker) {
        CategoryPromptSheet(
            categoryOptions = availableCategories,
            selectedCategory = category,
            onSelectCategory = {
                category = it
                showCategoryPicker = false
            },
            onDismiss = { showCategoryPicker = false }
        )
    }

    if (showDueDayPicker) {
        LoanDueDayPickerDialog(
            selectedDay = dueDayOfMonth,
            onDismiss = { showDueDayPicker = false },
            onSelectDay = { day ->
                dueDayOfMonth = day
                showDueDayPicker = false
            }
        )
    }
}

@Composable
private fun RecurringFlatField(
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
                .background(fillColor)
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
                        maxLines = 1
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

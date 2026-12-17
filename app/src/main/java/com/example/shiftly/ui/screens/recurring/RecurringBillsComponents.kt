package com.example.shiftly.ui.screens.recurring

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.ui.components.ShiftlyAnimatedCurrencyText
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlySheetCloseIconButton
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.loans.LoanDueDayPickerDialog
import com.example.shiftly.ui.screens.loans.formatOrdinalDayOfMonth
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.theme.EmeraldSuccess
import com.example.shiftly.ui.theme.MutedText
import com.example.shiftly.ui.theme.OledFlatSurface
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.OledInputGray
import com.example.shiftly.ui.theme.OledInputGrayBorder
import com.example.shiftly.ui.theme.OledPureWhite
import com.example.shiftly.ui.theme.OledSecondaryFlat
import com.example.shiftly.ui.theme.RoseAlert
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.SoraFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters

@Composable
fun RecurringBillsSummaryCard(
    state: RecurringBillsUiState,
    modifier: Modifier = Modifier
) {
    val currency = state.currencySymbol
    Box(
        modifier = modifier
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MONTHLY BILLS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = MutedText
                )
                if (state.currentMonthLabel.isNotBlank()) {
                    Text(
                        text = state.currentMonthLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = MutedText
                    )
                }
            }

            ShiftlyAnimatedCurrencyText(
                currencySymbol = currency,
                amount = state.monthlyTotal,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = OledPureWhite,
                styleHeroDecimals = true,
                decimalColor = MutedText,
                maxLines = 1,
                softWrap = false
            )

            HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "REMAINING UNPAID",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MutedText
                    )
                    Text(
                        text = ShiftlyFormatters.formatCurrency(currency, state.unpaidTotal),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ).tabular(),
                        color = if (state.unpaidTotal > 0.0005) RoseAlert else MutedText
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "STATUS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MutedText
                    )
                    Text(
                        text = "${state.paidCount} paid · ${state.unpaidCount} due",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = OledPureWhite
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
    onClick: () -> Unit,
    onMarkPaid: () -> Unit
) {
    val colors = ShiftlyColors.current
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
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = bill.title,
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
                text = meta,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = SoraFontFamily,
                    fontSize = 12.sp
                ).tabular(),
                color = if (item.isDueSoonOrOverdue) RoseAlert else OledSecondaryFlat,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (bill.note.isNotBlank()) {
                Text(
                    text = bill.note,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = SoraFontFamily,
                        fontSize = 11.5.sp
                    ),
                    color = MutedText,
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
                text = ShiftlyFormatters.formatCurrency(currencySymbol, bill.amount),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ).tabular(),
                color = OledPureWhite,
                maxLines = 1
            )

            if (item.isPaidThisMonth) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Paid",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = EmeraldSuccess
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = colors.azureAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, colors.azureAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .shiftlyPressClickable(role = Role.Button, onClick = onMarkPaid)
                ) {
                    Text(
                        text = "Mark Paid",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = colors.azureAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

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
    var titleText by remember(editingBill) { mutableStateOf(editingBill?.title.orEmpty()) }
    var amountText by remember(editingBill) {
        mutableStateOf(editingBill?.let { ShiftlyFormatters.formatEditableDecimal(it.amount) }.orEmpty())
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
        (amountText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it > 0.0 } ?: 0.0
    }
    val isValid = titleText.trim().isNotEmpty() && parsedAmount > 0.0

    ShiftlyToolSheetContainer(
        title = if (editingBill == null) "Add Recurring Bill" else "Edit Recurring Bill",
        onDismiss = onDismiss,
        trailingContent = {
            ShiftlySheetCloseIconButton(onClick = onDismiss)
        }
    ) {
        ShiftlyFormTextField(
            label = "Bill Name",
            value = titleText,
            onValueChange = { titleText = it },
            placeholder = "e.g. Wi-Fi, Rent, Electricity"
        )

        ShiftlyFormTextField(
            label = "Amount",
            value = amountText,
            onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            ShiftlyFormSelectorField(
                label = "Category",
                value = category,
                onClick = { showCategoryPicker = true },
                leadingIcon = Icons.Outlined.Category,
                showTrailingIcon = false,
                horizontalPadding = 12.dp,
                iconSpacing = 8.dp,
                valueFontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            ShiftlyFormSelectorField(
                label = "Due Day",
                value = formatOrdinalDayOfMonth(dueDayOfMonth),
                onClick = { showDueDayPicker = true },
                leadingIcon = Icons.Outlined.CalendarToday,
                showTrailingIcon = false,
                isTabular = true,
                horizontalPadding = 12.dp,
                iconSpacing = 8.dp,
                valueFontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
        }

        RecurringBillNoteField(
            label = "Note (Optional)",
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = "Account number, reference ID..."
        )

        ShiftlyBlueSaveButton(
            text = if (editingBill == null) "Add Bill" else "Save",
            enabled = isValid,
            onClick = {
                if (isValid) {
                    onSave(titleText.trim(), parsedAmount, category, dueDayOfMonth, noteText.trim())
                }
            }
        )

        if (editingBill != null && onDelete != null) {
            Button(
                onClick = onDelete,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoseAlert.copy(alpha = 0.12f),
                    contentColor = RoseAlert
                ),
                border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.3f)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Delete Bill",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }

    if (showCategoryPicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Select Category",
            options = availableCategories,
            selectedOption = category,
            optionLabel = { it },
            onSelect = {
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
private fun RecurringBillNoteField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    val colors = ShiftlyColors.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = SoraFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
            color = colors.textSecondary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .clip(shape)
                .background(OledInputGray)
                .border(1.dp, OledInputGrayBorder, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = SoraFontFamily,
                        fontSize = 14.sp
                    ),
                    color = MutedText
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = false,
                minLines = 2,
                maxLines = 4,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = SoraFontFamily,
                    fontSize = 14.sp,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.azureAccent),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

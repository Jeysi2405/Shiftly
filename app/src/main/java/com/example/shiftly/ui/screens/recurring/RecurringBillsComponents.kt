package com.example.shiftly.ui.screens.recurring

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.RecurringBillEntity
import com.example.shiftly.ui.components.ShiftlyFolderSectionCard
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.rememberAnimatedCurrencyAmount
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.expense.categoryDisplayLabel
import com.example.shiftly.ui.screens.expense.categoryMaterialIcon
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.loans.LoanDueDayPickerDialog
import com.example.shiftly.ui.screens.loans.formatOrdinalDayOfMonth
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal
import java.math.RoundingMode

private fun formatBillEditableAmount(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(3, RoundingMode.DOWN)
    if (truncated.compareTo(BigDecimal.ZERO) == 0) return ""
    val stripped = truncated.stripTrailingZeros()
    return if (stripped.scale() <= 0) stripped.toBigInteger().toString() else stripped.toPlainString()
}

private fun billCategoryAccent(category: String, colors: ShiftlyColors): Color {
    return when (category.trim().lowercase()) {
        "rent" -> colors.azureAccent
        "utilities", "internet" -> colors.iosOrange
        "subscriptions", "bills" -> colors.nightDiffPurple
        "food" -> colors.iosOrange
        "transport" -> colors.azureAccent
        else -> colors.azureAccent
    }
}

@Composable
fun RecurringBillsSummaryCard(
    state: RecurringBillsUiState,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val cleanSymbol = state.currencySymbol.trim().ifEmpty { "₱" }
    val maskedText = "$cleanSymbol ••••"
    val cardShape = RoundedCornerShape(22.dp)
    val totalCount = state.paidCount + state.unpaidCount
    val paidTotal = (state.monthlyTotal - state.unpaidTotal).coerceAtLeast(0.0)
    val allPaid = totalCount > 0 && state.unpaidCount == 0
    val paidProgress = if (state.monthlyTotal > 0.004) {
        (paidTotal / state.monthlyTotal).toFloat().coerceIn(0f, 1f)
    } else if (totalCount > 0) {
        state.paidCount.toFloat() / totalCount.toFloat()
    } else {
        0f
    }
    val animatedMonthlyTotal = rememberAnimatedCurrencyAmount(state.monthlyTotal)
    val heroStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp
    ).tabular()

    Column(
        modifier = modifier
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
                text = state.currentMonthLabel.ifBlank { "Monthly bills" },
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        color = if (allPaid) colors.mintContainer else colors.inputSurface,
                        shape = CircleShape
                    )
                    .border(
                        width = 0.5.dp,
                        color = if (allPaid) colors.mintTextOnSurface.copy(alpha = 0.25f) else colors.divider,
                        shape = CircleShape
                    )
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = when {
                        totalCount == 0 -> "No bills"
                        allPaid -> "All paid"
                        else -> "${state.paidCount} of $totalCount paid"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ).tabular(),
                    color = if (allPaid) colors.mintTextOnSurface else colors.textSecondary,
                    maxLines = 1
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
                Text(
                    text = buildHeroCurrencyAnnotatedString(
                        formattedAmount = formatHomeCurrency(cleanSymbol, animatedMonthlyTotal),
                        style = heroStyle,
                        decimalColor = colors.textMuted
                    ),
                    style = heroStyle,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (totalCount > 0) {
            ShiftlyProgressBar(
                progress = paidProgress,
                color = if (allPaid) colors.mintBright else colors.azurePrimary,
                height = 6.dp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(colors.divider)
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
                        text = "Remaining due",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = if (state.balancesHidden) maskedText else formatHomeCurrency(cleanSymbol, state.unpaidTotal),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ).tabular(),
                        color = when {
                            state.balancesHidden -> colors.textMuted
                            state.unpaidTotal > 0.004 -> colors.coralTextOnSurface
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
                        .background(colors.divider)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Paid so far",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = if (state.balancesHidden) maskedText else formatHomeCurrency(cleanSymbol, paidTotal),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ).tabular(),
                        color = when {
                            state.balancesHidden -> colors.textMuted
                            paidTotal > 0.004 -> colors.mintTextOnSurface
                            else -> colors.textSecondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
    val iconAccent = if (item.isPaidThisMonth) {
        colors.mintBright
    } else if (item.isDueSoonOrOverdue) {
        colors.coralBright
    } else {
        billCategoryAccent(bill.category, colors)
    }
    val meta = remember(bill.category, item.nextDueDateLabel, item.isPaidThisMonth) {
        if (item.isPaidThisMonth) {
            "${categoryDisplayLabel(bill.category)} · Next ${item.nextDueDateLabel}"
        } else {
            "${categoryDisplayLabel(bill.category)} · Due ${item.nextDueDateLabel}"
        }
    }

    var rowTapCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 66.dp)
            .shiftlyPressClickable(role = Role.Button) {
                rowTapCount++
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(ShiftlyShapes.IconBadge)
                    .background(colors.inputSurface, ShiftlyShapes.IconBadge)
                    .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadge),
                contentAlignment = Alignment.Center
            ) {
                com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                    imageVector = if (item.isPaidThisMonth) PhosphorIcons.CheckCircle else categoryMaterialIcon(bill.category),
                    contentDescription = bill.category,
                    tint = colors.iconNeutral,
                    triggerKey = rowTapCount,
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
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
                        fontWeight = if (item.isDueSoonOrOverdue) FontWeight.Medium else FontWeight.Normal,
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
                            fontSize = 11.5.sp
                        ),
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
                text = if (balancesHidden) {
                    "$cleanSymbol ••••"
                } else {
                    formatHomeCurrency(cleanSymbol, bill.amount)
                },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                ).tabular(),
                color = if (balancesHidden) colors.textMuted else colors.textPrimary,
                maxLines = 1
            )

            if (item.isPaidThisMonth) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.mintContainer, CircleShape)
                        .border(0.5.dp, colors.mintTextOnSurface.copy(alpha = 0.25f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Check,
                        contentDescription = null,
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Paid",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = colors.mintTextOnSurface
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(CircleShape)
                        .background(colors.azureContainer, CircleShape)
                        .border(0.5.dp, colors.azureAccent.copy(alpha = 0.3f), CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            onMarkPaid()
                        }
                        .padding(horizontal = 12.dp),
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
}

private data class QuickBillTemplate(
    val title: String,
    val category: String
)

private val QUICK_BILL_TEMPLATES = listOf(
    QuickBillTemplate("Rent", "Rent"),
    QuickBillTemplate("Wi-Fi", "Internet"),
    QuickBillTemplate("Electricity", "Utilities"),
    QuickBillTemplate("Water", "Utilities"),
    QuickBillTemplate("Phone", "Bills"),
    QuickBillTemplate("Netflix", "Subscriptions"),
    QuickBillTemplate("Spotify", "Subscriptions")
)

private val QUICK_DUE_DAYS = listOf(1, 5, 15, 20, 30)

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
    val dividerColor = colors.divider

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
    var showNoteField by remember(editingBill) {
        mutableStateOf(!editingBill?.note.isNullOrBlank())
    }
    var showDueDayPicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) {
        amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let {
            BigDecimal.valueOf(it).setScale(3, RoundingMode.DOWN).toDouble()
        } ?: 0.0
    }
    val isValid = titleText.trim().isNotEmpty() && parsedAmount > 0.0
    val isCustomDueDay = dueDayOfMonth !in QUICK_DUE_DAYS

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
                title = if (editingBill == null) "Add bill" else "Edit bill",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                leadingContent = if (editingBill != null && onDelete != null) {
                    {
                        var delBillTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    delBillTap++
                                    haptics.lightTick()
                                    onDelete()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                                imageVector = PhosphorIcons.DeleteOutline,
                                contentDescription = "Delete bill",
                                tint = colors.iconNeutral,
                                triggerKey = delBillTap,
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
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monthly amount",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textSecondary
                            )
                            Text(
                                text = "Every ${formatOrdinalDayOfMonth(dueDayOfMonth)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.azureAccent
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cleanSymbol,
                                style = heroAmountStyle.copy(
                                    color = if (amountText.isEmpty()) colors.textMuted else colors.textPrimary
                                )
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            BasicTextField(
                                value = amountText,
                                onValueChange = {
                                    amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                visualTransformation = ShiftlyThousandsVisualTransformation,
                                cursorBrush = SolidColor(colors.azureAccent),
                                textStyle = heroAmountStyle,
                                decorationBox = { inner ->
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (amountText.isEmpty()) {
                                            Text(
                                                text = "0",
                                                style = heroAmountStyle.copy(color = colors.textMuted),
                                                maxLines = 1
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (amountText.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button) { amountText = "" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Close,
                                        contentDescription = "Clear amount",
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(dividerColor)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Bill name",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textSecondary
                            )
                            BasicTextField(
                                value = titleText,
                                onValueChange = { titleText = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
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
                        if (titleText.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { titleText = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear bill name",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Full-width Due day grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val dueDayCells: List<Int?> = remember { QUICK_DUE_DAYS.map { it as Int? } + listOf(null) }
                    dueDayCells.chunked(3).forEach { rowDays ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowDays.forEach { day ->
                                if (day != null) {
                                    RecurringSelectChip(
                                        label = formatOrdinalDayOfMonth(day),
                                        selected = dueDayOfMonth == day,
                                        tabular = true,
                                        onClick = {
                                            haptics.lightTick()
                                            dueDayOfMonth = day
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    RecurringSelectChip(
                                        label = if (isCustomDueDay) formatOrdinalDayOfMonth(dueDayOfMonth) else "Other",
                                        leadingIcon = PhosphorIcons.CalendarToday,
                                        selected = isCustomDueDay,
                                        tabular = isCustomDueDay,
                                        onClick = {
                                            haptics.lightTick()
                                            showDueDayPicker = true
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Full-width Category grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableCategories.chunked(3).forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowCats.forEach { cat ->
                                RecurringSelectChip(
                                    label = categoryDisplayLabel(cat),
                                    leadingIcon = categoryMaterialIcon(cat),
                                    selected = category.equals(cat, ignoreCase = true),
                                    onClick = {
                                        haptics.lightTick()
                                        category = cat
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 4. Unified Note input field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Note",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clip(ShiftlyShapes.Control)
                            .background(flatFill, ShiftlyShapes.Control)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        BasicTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            singleLine = false,
                            minLines = 1,
                            maxLines = 3,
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
            }

            // Sticky clean primary save button
            val saveLabel = when {
                editingBill != null -> "Save changes"
                isValid -> "Save bill · ${formatHomeCurrency(cleanSymbol, parsedAmount)}/mo"
                else -> "Save bill"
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
                        text = saveLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ).tabular(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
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
private fun RecurringSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    tabular: Boolean = false
) {
    val colors = ShiftlyColors.current
    val reduceMotion = rememberReduceMotionEnabled()
    val chipBg by animateColorAsState(
        targetValue = if (selected) colors.azurePrimary else colors.inputSurface,
        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
        label = "recurringChipBg"
    )
    val chipText by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textPrimary,
        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
        label = "recurringChipText"
    )
    val chipIcon by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.iconNeutral,
        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
        label = "recurringChipIcon"
    )
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(ShiftlyShapes.Chip)
            .background(color = chipBg, shape = ShiftlyShapes.Chip)
            .shiftlyPressClickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = chipIcon,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp,
                fontFeatureSettings = if (tabular) "tnum" else null
            ),
            color = chipText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

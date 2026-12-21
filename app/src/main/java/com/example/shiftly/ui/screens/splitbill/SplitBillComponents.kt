package com.example.shiftly.ui.screens.splitbill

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.ui.components.ShiftlyConfirmDialog
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.SplitBillMath
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private data class SplitParticipantSummary(
    val trackedCount: Int,
    val paidCount: Int,
    val allPaid: Boolean
)

@Composable
fun SplitBillSummaryCard(
    currencySymbol: String,
    balancesHidden: Boolean = false,
    totalPendingAmount: Double,
    activeSplitBillCount: Int,
    paidParticipantsCount: Int,
    totalParticipantsCount: Int,
) {
    val colors = ShiftlyColors.current
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val paidFraction = remember(paidParticipantsCount, totalParticipantsCount) {
        if (totalParticipantsCount > 0) {
            (paidParticipantsCount.toFloat() / totalParticipantsCount.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.card)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pending",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.textMuted
            )

            Text(
                text = "$activeSplitBillCount active",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ).tabular(),
                color = colors.textSecondary
            )
        }

        Text(
            text = if (balancesHidden) {
                "$cleanSymbol ••••"
            } else {
                formatHomeCurrency(cleanSymbol, totalPendingAmount)
            },
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            ).tabular(),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (totalPendingAmount > 0.0) {
            ShiftlyProgressBar(
                progress = paidFraction,
                color = colors.mintBright,
                trackColor = colors.progressTrack,
                height = 5.dp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSplitBillBottomSheet(
    currencySymbol: String,
    initialAmount: String = "",
    initialTitle: String = "",
    initialPersonCount: Int = 2,
    onDismiss: () -> Unit,
    onSaveSplitBill: (
        title: String,
        totalAmount: Double,
        personCount: Int,
        participantNames: List<String>,
        participantPaidStates: List<Boolean>
    ) -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = if (colors.isDark) Color(0xFF000000) else colors.sheetSurface

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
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
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        NewSplitBillSheetContent(
            currencySymbol = currencySymbol,
            initialAmount = initialAmount,
            initialTitle = initialTitle,
            initialPersonCount = initialPersonCount,
            onDismiss = onDismiss,
            onSaveSplitBill = onSaveSplitBill
        )
    }
}

@Composable
fun NewSplitBillSheetContent(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSaveSplitBill: (
        title: String,
        totalAmount: Double,
        personCount: Int,
        participantNames: List<String>,
        participantPaidStates: List<Boolean>
    ) -> Unit,
    initialAmount: String = "",
    initialTitle: String = "",
    initialPersonCount: Int = 2
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val flatFill = if (colors.isDark) Color(0xFF16161A) else colors.inputSurface
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }

    var titleInput by remember { mutableStateOf(initialTitle) }
    var amountInput by remember { mutableStateOf(initialAmount) }
    var personCount by remember {
        mutableIntStateOf(initialPersonCount.coerceIn(2, 20))
    }

    val customNames = remember {
        mutableStateListOf<String>().apply {
            val target = maxOf(6, initialPersonCount)
            for (i in 0 until target) {
                add(if (i == 0) "You" else "Person ${i + 1}")
            }
        }
    }

    val customPaidStates = remember {
        mutableStateListOf<Boolean>().apply {
            val target = maxOf(6, initialPersonCount)
            for (i in 0 until target) {
                add(i == 0)
            }
        }
    }

    fun ensureNameCapacity(count: Int) {
        while (customNames.size < count) {
            customNames.add("Person ${customNames.size + 1}")
        }
    }

    fun ensurePaidCapacity(count: Int) {
        while (customPaidStates.size < count) {
            customPaidStates.add(false)
        }
    }

    val totalAmount = remember(amountInput) {
        amountInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let {
            BigDecimal.valueOf(it).setScale(2, RoundingMode.DOWN).toDouble()
        } ?: 0.0
    }
    val perPersonShare = remember(totalAmount, personCount) {
        SplitBillMath.distributeEqualShares(totalAmount, personCount).firstOrNull() ?: 0.0
    }
    val isValid = remember(totalAmount, personCount) {
        totalAmount.isFinite() && totalAmount > 0.0 && personCount >= 2
    }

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
                text = "Add split bill",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = colors.textPrimary
            )
            IconButton(
                onClick = {
                    haptics.lightTick()
                    onDismiss()
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = colors.textSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Amount starting at ₱0
            SplitFlatField(
                label = "Total amount",
                value = amountInput,
                onValueChange = { amountInput = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                placeholder = "0",
                prefix = cleanSymbol,
                fillColor = flatFill,
                tabular = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            SplitFlatField(
                label = "Bill label",
                value = titleInput,
                onValueChange = { titleInput = it },
                placeholder = "e.g. Dinner",
                fillColor = flatFill,
                keyboardOptions = KeyboardCapitalization.Words.let { KeyboardOptions(capitalization = it) }
            )

            // Persons list (flat, zero borders, zero dividers)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Persons ($personCount)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        ).tabular(),
                        color = colors.textSecondary
                    )

                    Row(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .clip(CircleShape)
                            .background(flatFill)
                            .shiftlyPressClickable(enabled = personCount < 20) {
                                if (personCount < 20) {
                                    haptics.lightTick()
                                    personCount++
                                    ensureNameCapacity(personCount)
                                    ensurePaidCapacity(personCount)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = colors.azureAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Add person",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.azureAccent
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (index in 0 until personCount) {
                        val isSelf = index == 0
                        val nameValue = customNames.getOrElse(index) {
                            if (isSelf) "You" else "Person ${index + 1}"
                        }
                        val isPaid = customPaidStates.getOrElse(index) { isSelf }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(flatFill)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BasicTextField(
                                value = nameValue,
                                onValueChange = { updated ->
                                    ensureNameCapacity(index + 1)
                                    customNames[index] = updated
                                },
                                singleLine = true,
                                cursorBrush = SolidColor(colors.azureAccent),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                ),
                                decorationBox = { inner ->
                                    if (nameValue.isEmpty()) {
                                        Text(
                                            text = if (isSelf) "You" else "Person ${index + 1}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                color = colors.textMuted
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                    inner()
                                },
                                modifier = Modifier.weight(1f)
                            )

                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 32.dp)
                                    .clip(CircleShape)
                                    .background(if (isPaid) colors.mintContainer else colors.background)
                                    .clickable(role = Role.Switch) {
                                        haptics.lightTick()
                                        ensurePaidCapacity(index + 1)
                                        customPaidStates[index] = !isPaid
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPaid) Icons.Outlined.Check else Icons.Outlined.Close,
                                    contentDescription = null,
                                    tint = if (isPaid) colors.mintInk else colors.textSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isPaid) "Paid" else "Unpaid",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = if (isPaid) colors.mintInk else colors.textSecondary
                                )
                            }

                            if (index >= 2 && personCount > 2) {
                                IconButton(
                                    onClick = {
                                        haptics.lightTick()
                                        customNames.removeAt(index)
                                        customPaidStates.removeAt(index)
                                        personCount--
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove person",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Per person summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Per person",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary
                )
                Text(
                    text = formatHomeCurrency(cleanSymbol, perPersonShare),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ).tabular(),
                    color = if (totalAmount > 0.0) colors.mintTextOnSurface else colors.textPrimary
                )
            }

            if (!isValid) {
                Text(
                    text = "Enter a total amount greater than 0 to save.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = {
                    if (isValid) {
                        onSaveSplitBill(
                            titleInput,
                            totalAmount,
                            personCount,
                            customNames.take(personCount),
                            customPaidStates.take(personCount)
                        )
                    }
                },
                enabled = isValid,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.azurePrimary,
                    contentColor = colors.onAccent,
                    disabledContainerColor = flatFill,
                    disabledContentColor = colors.textMuted
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Save split",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun SplitFlatField(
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
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
            color = colors.textSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(fillColor)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!prefix.isNullOrEmpty()) {
                Text(
                    text = prefix,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        fontFeatureSettings = if (tabular) "tnum" else null
                    ),
                    color = if (value.isEmpty()) colors.textMuted else colors.textPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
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
                            fontFamily = TikTokSansFontFamily,
                            fontSize = 15.sp,
                            fontFeatureSettings = if (tabular) "tnum" else null
                        ),
                        color = colors.textMuted.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = TikTokSansFontFamily,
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

@Composable
fun SplitBillEmptyCard() {
    val colors = ShiftlyColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
            contentDescription = null,
            tint = colors.textMuted.copy(alpha = 0.7f),
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = "No split bills this month",
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Tap + New to split a bill.",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontSize = 13.sp
            ),
            color = colors.textMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SplitBillLogItemCard(
    item: SplitBillWithParticipants,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    onToggleParticipantPaid: (SplitParticipantEntity) -> Unit,
    onLogAsExpense: (SplitBillEntity) -> Unit,
    onDeleteBill: (SplitBillEntity) -> Unit,
    dateFormatter: DateTimeFormatter? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val maskedText = "$cleanSymbol ••••"
    val bill = item.bill
    val participants = item.participants
    val summary = remember(participants) {
        val paidCount = participants.count { it.hasPaid }
        SplitParticipantSummary(
            trackedCount = participants.size,
            paidCount = paidCount,
            allPaid = participants.isNotEmpty() && paidCount == participants.size
        )
    }
    val paidCount = summary.paidCount
    val allPaid = summary.allPaid

    val resolvedFormatter = dateFormatter ?: run {
        val locale = LocalConfiguration.current.locales[0]
        remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    }
    val dateLabel = remember(bill.dateEpochDay, resolvedFormatter) {
        LocalDate.ofEpochDay(bill.dateEpochDay).format(resolvedFormatter)
    }

    var selectedParticipantForPrompt by remember { mutableStateOf<SplitParticipantEntity?>(null) }

    // Unboxed history item directly on pure black
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = bill.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = if (allPaid) "Paid" else "$paidCount/${summary.trackedCount} paid",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ).tabular(),
                        color = if (allPaid) colors.mintTextOnSurface else colors.azureAccent,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (allPaid) colors.mintContainer else colors.azureContainer)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = if (balancesHidden) {
                        "$dateLabel · ${bill.personCount} people"
                    } else {
                        "$dateLabel · ${formatHomeCurrency(cleanSymbol, bill.totalAmount)} (${bill.personCount} people)"
                    },
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = colors.textMuted
                )
            }

            IconButton(
                onClick = {
                    haptics.lightTick()
                    onDeleteBill(bill)
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete ${bill.title}",
                    tint = colors.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            participants.forEach { participant ->
                val displayLabel = if (
                    participant.isCurrentUser &&
                    !participant.personLabel.equals("You", ignoreCase = true)
                ) {
                    "${participant.personLabel} (You)"
                } else if (participant.isCurrentUser) {
                    "You"
                } else {
                    participant.personLabel
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.card)
                        .heightIn(min = 52.dp)
                        .clickable(role = Role.Button) {
                            haptics.lightTick()
                            selectedParticipantForPrompt = participant
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (participant.hasPaid) colors.mintContainer else colors.inputSurface
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = if (participant.hasPaid) colors.mintTextOnSurface else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (balancesHidden) maskedText else formatHomeCurrency(cleanSymbol, participant.amountOwed),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ).tabular(),
                                color = if (participant.hasPaid) colors.mintTextOnSurface else colors.textMuted
                            )
                        }
                    }

                    Text(
                        text = if (participant.hasPaid) "Paid" else "Mark paid",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = if (participant.hasPaid) colors.mintTextOnSurface else colors.azureAccent,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (participant.hasPaid) colors.mintContainer else colors.navActivePillFill)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (bill.isLoggedToExpense) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.mintContainer)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = colors.mintTextOnSurface,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (balancesHidden) {
                        "Logged to expenses"
                    } else {
                        "Logged to expenses (${formatHomeCurrency(cleanSymbol, bill.perPersonAmount)})"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ).tabular(),
                    color = colors.mintTextOnSurface
                )
            }
        } else {
            Button(
                onClick = {
                    haptics.lightTick()
                    onLogAsExpense(bill)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.azurePrimary,
                    contentColor = colors.onAzurePrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = if (balancesHidden) {
                        "Log share to expenses"
                    } else {
                        "Log share to expenses (${formatHomeCurrency(cleanSymbol, bill.perPersonAmount)})"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ).tabular(),
                    color = colors.onAzurePrimary
                )
            }
        }
    }

    selectedParticipantForPrompt?.let { participant ->
        val personName = if (participant.isCurrentUser && participant.personLabel.equals("You", ignoreCase = true)) {
            "You"
        } else {
            participant.personLabel
        }
        val targetStatus = if (participant.hasPaid) "unpaid" else "paid"

        ShiftlyConfirmDialog(
            title = "Payment status",
            message = "Mark $personName as $targetStatus?",
            imageVector = if (participant.hasPaid) Icons.Outlined.Close else Icons.Outlined.Check,
            iconBgColor = if (participant.hasPaid) colors.textSecondary else colors.mintBright,
            iconTint = if (participant.hasPaid) colors.textSecondary else colors.mintBright,
            noLabel = "No",
            yesLabel = "Yes",
            isDestructive = false,
            onDismiss = { selectedParticipantForPrompt = null },
            onConfirm = {
                onToggleParticipantPaid(participant)
                selectedParticipantForPrompt = null
            }
        )
    }
}

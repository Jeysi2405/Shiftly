package com.example.shiftly.ui.screens.splitbill

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.SplitBillEntity
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.local.SplitParticipantEntity
import com.example.shiftly.ui.components.ShiftlyConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyGlassCard
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.theme.GlassHairlineRim
import com.example.shiftly.ui.theme.MutedText
import com.example.shiftly.ui.theme.NavActivePillFill
import com.example.shiftly.ui.theme.OledFlatSurface
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.OledPureWhite
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.SoftBlue
import com.example.shiftly.ui.theme.SoraFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.SplitBillMath
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val SplitPillShape = RoundedCornerShape(14.dp)
private val SplitPrimaryButtonShape = CircleShape
private val SplitItemShape = RoundedCornerShape(20.dp)
private val SplitRowShape = RoundedCornerShape(14.dp)
private val SplitSheetTopShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

private data class SplitParticipantSummary(
    val trackedCount: Int,
    val paidCount: Int,
    val allPaid: Boolean
)

@Composable
fun SplitBillSummaryCard(
    currencySymbol: String,
    totalPendingAmount: Double,
    activeSplitBillCount: Int,
    paidParticipantsCount: Int,
    totalParticipantsCount: Int,
) {
    val colors = ShiftlyColors.current
    val paidFraction = remember(paidParticipantsCount, totalParticipantsCount) {
        if (totalParticipantsCount > 0) {
            (paidParticipantsCount.toFloat() / totalParticipantsCount.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    ShiftlyGlassCard(
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pending",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.textSecondary
                    )

                    Text(
                        text = "$activeSplitBillCount active",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = MutedText
                    )
                }

                val heroStyle = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                ).tabular()
                Text(
                    text = buildHeroCurrencyAnnotatedString(
                        formattedAmount = ShiftlyFormatters.formatCurrency(currencySymbol, totalPendingAmount),
                        style = heroStyle,
                        decimalColor = MutedText
                    ),
                    style = heroStyle,
                    color = colors.textPrimary
                )
            }

            if (totalPendingAmount > 0.0) {
                ShiftlyProgressBar(
                    progress = paidFraction,
                    color = colors.mintBright,
                    trackColor = colors.cardElevated,
                    height = 5.dp
                )
            }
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
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SplitSheetTopShape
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

    val totalAmount = remember(amountInput) { amountInput.toDoubleOrNull() ?: 0.0 }
    val perPersonShare = remember(totalAmount, personCount) {
        SplitBillMath.distributeEqualShares(totalAmount, personCount).firstOrNull() ?: 0.0
    }
    val isValid = remember(totalAmount, personCount) {
        totalAmount.isFinite() && (totalAmount > 0.0) && (personCount >= 2)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ShiftlySheetHeader(title = "Add Split Bill")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                ShiftlyFormTextField(
                    label = "Total Amount",
                    value = amountInput,
                    onValueChange = { amountInput = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                    placeholder = "0.00",
                    leadingPrefix = currencySymbol,
                    prefixColor = colors.azureAccent,
                    keyboardType = KeyboardType.Decimal,
                    isTabular = true,
                    modifier = Modifier.weight(1f)
                )

                ShiftlyFormTextField(
                    label = "Bill Label",
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    placeholder = "e.g., Dinner",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Add Person button & 2-Column Participant Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Persons ($personCount)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SoraFontFamily,
                        letterSpacing = 0.5.sp
                    ).tabular(),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    shape = CircleShape,
                    color = colors.cardElevated,
                    border = BorderStroke(1.dp, OledHairlineBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                        .clip(CircleShape)
                        .shiftlyPressClickable(enabled = personCount < 20) {
                            if (personCount < 20) {
                                personCount++
                                ensureNameCapacity(personCount)
                                ensurePaidCapacity(personCount)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = if (personCount < 20) OledPureWhite else colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Add Person",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = if (personCount < 20) OledPureWhite else colors.textSecondary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val indices = (0 until personCount).toList()
                indices.chunked(2).forEach { rowIndices ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowIndices.forEach { index ->
                            val isSelf = index == 0
                            val nameValue = customNames.getOrElse(index) {
                                if (isSelf) "You" else "Person ${index + 1}"
                            }
                            val isPaid = customPaidStates.getOrElse(index) { isSelf }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.cardElevated,
                                border = BorderStroke(1.dp, GlassHairlineRim),
                                shadowElevation = 0.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(colors.surface)
                                                .padding(horizontal = 10.dp, vertical = 9.dp)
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
                                                    fontFamily = SoraFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colors.textPrimary,
                                                    textAlign = TextAlign.Start
                                                ),
                                                decorationBox = { inner ->
                                                    if (nameValue.isEmpty()) {
                                                        Text(
                                                            text = if (isSelf) "You" else "Person ${index + 1}",
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontFamily = SoraFontFamily,
                                                                color = colors.textSecondary
                                                            ),
                                                            maxLines = 1
                                                        )
                                                    }
                                                    inner()
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        if (index >= 2 && personCount > 2) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .shiftlyPressClickable {
                                                        customNames.removeAt(index)
                                                        customPaidStates.removeAt(index)
                                                        personCount--
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Remove person",
                                                    tint = colors.textSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isPaid) colors.mintContainer else colors.surface,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isPaid) colors.mintInk.copy(alpha = 0.45f) else GlassHairlineRim
                                        ),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .shiftlyPressClickable {
                                                ensurePaidCapacity(index + 1)
                                                customPaidStates[index] = !isPaid
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ShiftlyAnimatedIcon(
                                                imageVector = if (isPaid) Icons.Outlined.Check else Icons.Outlined.Close,
                                                contentDescription = null,
                                                tint = if (isPaid) colors.mintInk else colors.textSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = if (isPaid) "Paid" else "Unpaid",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = SoraFontFamily,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = if (isPaid) colors.mintInk else colors.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (rowIndices.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Separate Outlined "Per Person" Box above Save button
        val hasPositiveAmount = totalAmount > 0.0
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = OledFlatSurface,
            border = BorderStroke(1.dp, OledHairlineBorder),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Per Person",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary
                )
                Text(
                    text = ShiftlyFormatters.formatCurrency(currencySymbol, perPersonShare),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ).tabular(),
                    color = if (hasPositiveAmount) colors.mintTextOnSurface else colors.textPrimary
                )
            }
        }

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
            shape = ShiftlyShapes.Button,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.azurePrimary,
                contentColor = PureWhite,
                disabledContainerColor = colors.azurePrimary.copy(alpha = 0.4f),
                disabledContentColor = PureWhite.copy(alpha = 0.7f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Save",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
fun SplitBillEmptyCard(
    onNewSplitBill: () -> Unit = {}
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = ShiftlyShapes.Card,
        color = colors.card,
        border = BorderStroke(1.dp, GlassHairlineRim),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                contentDescription = null,
                tint = MutedText.copy(alpha = 0.72f),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "No split bill history yet.",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                    .clip(CircleShape)
                    .background(NavActivePillFill, CircleShape)
                    .shiftlyPressClickable(role = Role.Button, onClick = onNewSplitBill)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = SoftBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "New Split Bill",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = SoftBlue,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SplitBillLogItemCard(
    item: SplitBillWithParticipants,
    currencySymbol: String,
    onToggleParticipantPaid: (SplitParticipantEntity) -> Unit,
    onLogAsExpense: (SplitBillEntity) -> Unit,
    onDeleteBill: (SplitBillEntity) -> Unit,
    dateFormatter: DateTimeFormatter? = null
) {
    val colors = ShiftlyColors.current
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

    Surface(
        shape = SplitItemShape,
        color = colors.card,
        border = BorderStroke(1.dp, GlassHairlineRim),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bill Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = bill.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = SplitPillShape,
                            color = if (allPaid) colors.mintContainer else colors.azureContainer,
                            shadowElevation = 0.dp
                        ) {
                            Text(
                                text = if (allPaid) "Paid" else "Pending ($paidCount/${summary.trackedCount})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SoraFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ).tabular(),
                                color = if (allPaid) colors.mintInk else colors.azureInk,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "$dateLabel  •  ${ShiftlyFormatters.formatCurrency(currencySymbol, bill.totalAmount)} (${bill.personCount} people)",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = colors.textSecondary
                    )
                }

                var deleteTapCount by remember { mutableIntStateOf(0) }
                IconButton(
                    onClick = {
                        deleteTapCount++
                        onDeleteBill(bill)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete Split Bill ${bill.title}",
                        tint = colors.coralInk,
                        triggerKey = deleteTapCount,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Inset-grouped Participant Rows
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SplitRowShape),
                verticalArrangement = Arrangement.spacedBy(2.dp)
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
                            .background(colors.surface)
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            ShiftlyIosIconTile(
                                imageVector = Icons.Outlined.Person,
                                backgroundColor = if (participant.hasPaid) colors.mintBright else colors.azurePrimary,
                                size = 28.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = displayLabel,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = SoraFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = ShiftlyFormatters.formatCurrency(currencySymbol, participant.amountOwed),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SoraFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ).tabular(),
                                    color = if (participant.hasPaid) colors.mintInk else colors.textSecondary
                                )
                            }
                        }

                        if (participant.hasPaid) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(SplitPillShape)
                                    .clickable(onClickLabel = "Change payment status for $displayLabel") {
                                        selectedParticipantForPrompt = participant
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = SplitPillShape,
                                    color = colors.mintContainer,
                                    shadowElevation = 0.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ShiftlyAnimatedIcon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = colors.mintInk,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Paid",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = SoraFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = colors.mintInk
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(SplitPillShape)
                                    .clickable(onClickLabel = "Mark $displayLabel as paid") {
                                        selectedParticipantForPrompt = participant
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = SplitPillShape,
                                    color = colors.azureContainer,
                                    shadowElevation = 0.dp
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Mark Paid",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = SoraFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = colors.azureInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // One-Tap "Log Share as Expense" Action or Logged Confirmation Banner
            if (bill.isLoggedToExpense) {
                Surface(
                    shape = SplitPillShape,
                    color = colors.mintContainer,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = colors.mintInk,
                            animateOnMount = true,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Logged to Expenses (${ShiftlyFormatters.formatCurrency(currencySymbol, bill.perPersonAmount)})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ).tabular(),
                            color = colors.mintInk
                        )
                    }
                }
            } else {
                Button(
                    onClick = { onLogAsExpense(bill) },
                    shape = SplitPrimaryButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAzurePrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Log Share to Expenses (${ShiftlyFormatters.formatCurrency(currencySymbol, bill.perPersonAmount)})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ).tabular(),
                        color = colors.onAzurePrimary
                    )
                }
            }
        }
    }

    // Payment Status Confirmation Prompt Dialog
    selectedParticipantForPrompt?.let { participant ->
        val personName = if (participant.isCurrentUser && participant.personLabel.equals("You", ignoreCase = true)) {
            "You"
        } else {
            participant.personLabel
        }
        val targetStatus = if (participant.hasPaid) "Unpaid" else "Paid"

        ShiftlyConfirmDialog(
            title = "Payment Status",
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

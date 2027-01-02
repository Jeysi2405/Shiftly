package com.example.shiftly.ui.screens.splitbill

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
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
import com.example.shiftly.ui.components.ShiftlyFolderSectionCard
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.rememberAnimatedCurrencyAmount
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.SplitBillMath
import com.example.shiftly.utils.SplitMyPendingShare
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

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
    myPendingShares: List<SplitMyPendingShare> = emptyList(),
    onPayShare: ((SplitBillEntity, SplitParticipantEntity) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val dayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE, MMM d", locale) }
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val maskedText = "$cleanSymbol ••••"
    val cardShape = RoundedCornerShape(22.dp)
    val paidFraction = remember(paidParticipantsCount, totalParticipantsCount) {
        if (totalParticipantsCount > 0) {
            (paidParticipantsCount.toFloat() / totalParticipantsCount.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }
    val allSettled = totalParticipantsCount > 0 && totalPendingAmount <= 0.004 && paidParticipantsCount == totalParticipantsCount
    val animatedPending = rememberAnimatedCurrencyAmount(totalPendingAmount)
    val heroStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp
    ).tabular()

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
                text = "Your pending share",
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
                        totalParticipantsCount == 0 -> "No splits"
                        allSettled -> "All settled"
                        else -> "$paidParticipantsCount/$totalParticipantsCount paid"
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

        ShiftlyPrivacyContent(hidden = balancesHidden) { hidden ->
            if (hidden) {
                Text(
                    text = maskedText,
                    style = heroStyle,
                    color = colors.textMuted
                )
            } else {
                val amountColor = if (totalPendingAmount > 0.004) colors.coralTextOnSurface else colors.textPrimary
                Text(
                    text = buildHeroCurrencyAnnotatedString(
                        formattedAmount = formatHomeCurrency(cleanSymbol, animatedPending),
                        style = heroStyle,
                        decimalColor = if (totalPendingAmount > 0.004) colors.coralTextOnSurface.copy(alpha = 0.62f) else colors.textMuted
                    ),
                    style = heroStyle,
                    color = amountColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (totalParticipantsCount > 0) {
            ShiftlyProgressBar(
                progress = paidFraction,
                color = if (allSettled) colors.mintBright else colors.azurePrimary,
                trackColor = colors.progressTrack,
                height = 6.dp
            )
        }

        if (myPendingShares.isNotEmpty()) {
            val innerShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(innerShape)
                    .background(colors.inputSurface, innerShape)
                    .border(0.5.dp, colors.divider, innerShape)
            ) {
                myPendingShares.forEachIndexed { idx, entry ->
                    val dateLabel = remember(entry.bill.dateEpochDay, dayFormatter) {
                        LocalDate.ofEpochDay(entry.bill.dateEpochDay).format(dayFormatter)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .then(
                                if (onPayShare != null) {
                                    Modifier.shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        onPayShare(entry.bill, entry.participant)
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = entry.bill.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ).tabular(),
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (balancesHidden) {
                                    maskedText
                                } else {
                                    formatHomeCurrency(cleanSymbol, entry.participant.amountOwed)
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                ).tabular(),
                                color = if (balancesHidden) colors.textMuted else colors.coralTextOnSurface,
                                maxLines = 1
                            )
                            if (onPayShare != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.azureContainer, CircleShape)
                                        .border(0.5.dp, colors.azureAccent.copy(alpha = 0.3f), CircleShape)
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Pay",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = colors.azureAccent
                                    )
                                }
                            }
                        }
                    }
                    if (idx < myPendingShares.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 13.dp)
                                .height(0.5.dp)
                                .background(colors.divider)
                        )
                    }
                }
            }
        }
    }
}

fun formatSplitBillShareText(
    item: SplitBillWithParticipants,
    currencySymbol: String
): String {
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val bill = item.bill
    return buildString {
        appendLine("${bill.title} · Total ${formatHomeCurrency(cleanSymbol, bill.totalAmount)}")
        item.participants.forEach { p ->
            val name = if (p.isCurrentUser && p.personLabel.equals("You", ignoreCase = true)) {
                "You"
            } else {
                p.personLabel
            }
            val status = if (p.hasPaid) "Paid" else "Unpaid"
            appendLine("- $name: ${formatHomeCurrency(cleanSymbol, p.amountOwed)} ($status)")
        }
    }.trim()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSplitBillBottomSheet(
    currencySymbol: String,
    initialAmount: String = "",
    initialTitle: String = "",
    initialPersonCount: Int = 2,
    defaultParticipantNames: List<String> = emptyList(),
    editingBill: SplitBillWithParticipants? = null,
    onDismiss: () -> Unit,
    onSaveSplitBill: (
        title: String,
        totalAmount: Double,
        personCount: Int,
        participantNames: List<String>,
        customShares: List<Double>
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = false,
        horizontalPadding = 0.dp,
        topPadding = 12.dp,
        bottomPadding = 0.dp,
        verticalSpacing = 0.dp
    ) {
        NewSplitBillSheetContent(
            currencySymbol = currencySymbol,
            initialAmount = initialAmount,
            initialTitle = initialTitle,
            initialPersonCount = initialPersonCount,
            defaultParticipantNames = defaultParticipantNames,
            editingBill = editingBill,
            onDismiss = onDismiss,
            onSaveSplitBill = onSaveSplitBill
        )
    }
}

private val QUICK_SPLIT_LABELS = listOf("Dinner", "Lunch", "Grab", "Groceries", "Coffee", "Drinks")

@Composable
fun NewSplitBillSheetContent(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSaveSplitBill: (
        title: String,
        totalAmount: Double,
        personCount: Int,
        participantNames: List<String>,
        customShares: List<Double>
    ) -> Unit,
    initialAmount: String = "",
    initialTitle: String = "",
    initialPersonCount: Int = 2,
    defaultParticipantNames: List<String> = emptyList(),
    editingBill: SplitBillWithParticipants? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val flatFill = colors.inputSurface
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val dividerColor = colors.divider

    val savedPermanentNames = remember(defaultParticipantNames) {
        SplitBillMath.sanitizeDefaultParticipantNames(defaultParticipantNames)
    }
    val existingParticipants = editingBill?.participants.orEmpty()
    val initialIsCustom = remember(editingBill) {
        if (editingBill == null || existingParticipants.size < 2) {
            false
        } else {
            val minAmt = existingParticipants.minOfOrNull { it.amountOwed } ?: 0.0
            val maxAmt = existingParticipants.maxOfOrNull { it.amountOwed } ?: 0.0
            (maxAmt - minAmt) > 0.02
        }
    }
    val resolvedInitialPersonCount = remember(editingBill, savedPermanentNames, initialPersonCount) {
        when {
            editingBill != null -> existingParticipants.size.coerceAtLeast(editingBill.bill.personCount).coerceIn(2, 20)
            savedPermanentNames.size >= 2 -> savedPermanentNames.size.coerceIn(2, 20)
            else -> initialPersonCount.coerceIn(2, 20)
        }
    }

    var titleInput by remember(editingBill) {
        mutableStateOf(editingBill?.bill?.title ?: initialTitle)
    }
    var amountInput by remember(editingBill) {
        mutableStateOf(
            editingBill?.bill?.totalAmount?.let { ShiftlyFormatters.formatEditableDecimal(it) }
                ?: initialAmount
        )
    }
    var personCount by remember(editingBill) {
        mutableIntStateOf(resolvedInitialPersonCount)
    }
    var isCustomMode by remember(editingBill) { mutableStateOf(initialIsCustom) }
    var customNames by remember(editingBill) {
        mutableStateOf(
            if (editingBill != null && existingParticipants.isNotEmpty()) {
                existingParticipants.map { it.personLabel }
            } else {
                SplitBillMath.resolveDefaultParticipantNames(savedPermanentNames, resolvedInitialPersonCount)
            }
        )
    }
    var customAmounts by remember(editingBill) {
        mutableStateOf(
            if (editingBill != null && existingParticipants.isNotEmpty()) {
                existingParticipants.map { ShiftlyFormatters.formatEditableDecimal(it.amountOwed) }
            } else {
                List(resolvedInitialPersonCount) { "" }
            }
        )
    }

    LaunchedEffect(personCount, savedPermanentNames) {
        if (customNames.size < personCount) {
            val extra = (customNames.size until personCount).map { idx ->
                savedPermanentNames.getOrNull(idx)?.trim()?.takeIf { it.isNotEmpty() }
                    ?: if (idx == 0) "You" else "Person ${idx + 1}"
            }
            customNames = customNames + extra
            customAmounts = customAmounts + List(personCount - customAmounts.size) { "" }
        } else if (customNames.size > personCount) {
            customNames = customNames.take(personCount)
            customAmounts = customAmounts.take(personCount)
        }
    }

    val equalParticipantNames = remember(savedPermanentNames, personCount) {
        SplitBillMath.resolveDefaultParticipantNames(savedPermanentNames, personCount)
    }

    val parsedCustomShares = remember(customAmounts, personCount) {
        (0 until personCount).map { idx ->
            customAmounts.getOrNull(idx)?.toDoubleOrNull()
                ?.takeIf { it.isFinite() && it > 0.0 }
                ?.let { BigDecimal.valueOf(it).setScale(3, RoundingMode.DOWN).toDouble() }
                ?: 0.0
        }
    }
    val customSum = remember(parsedCustomShares) { parsedCustomShares.sum() }

    val equalTotalAmount = remember(amountInput) {
        amountInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let {
            BigDecimal.valueOf(it).setScale(3, RoundingMode.DOWN).toDouble()
        } ?: 0.0
    }
    val totalAmount = if (isCustomMode) customSum else equalTotalAmount
    val perPersonShare = remember(equalTotalAmount, personCount) {
        SplitBillMath.distributeEqualShares(equalTotalAmount, personCount).firstOrNull() ?: 0.0
    }
    val isValid = remember(isCustomMode, equalTotalAmount, parsedCustomShares, personCount) {
        if (isCustomMode) {
            personCount >= 2 && parsedCustomShares.size == personCount && parsedCustomShares.all { it > 0.0 }
        } else {
            equalTotalAmount.isFinite() && equalTotalAmount > 0.0 && personCount >= 2
        }
    }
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(
            title = if (editingBill == null) "Add split bill" else "Edit split bill",
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Equal | Custom mode toggle
            ShiftlySlidingSegmentedControl(
                options = listOf(false, true),
                selectedOption = isCustomMode,
                labelProvider = { custom -> if (custom) "Custom shares" else "Equal split" },
                onSelect = { custom ->
                    if (custom && equalTotalAmount > 0.0 && customAmounts.all { it.isBlank() }) {
                        val eq = SplitBillMath.distributeEqualShares(equalTotalAmount, personCount)
                        customAmounts = eq.map { ShiftlyFormatters.formatEditableDecimal(it) }
                    }
                    isCustomMode = custom
                },
                height = 44.dp,
                modifier = Modifier.fillMaxWidth()
            )

            if (!isCustomMode) {
                // Unified thin-outlined Hero Amount + Bill Label card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShiftlyShapes.Card)
                        .background(flatFill, ShiftlyShapes.Card)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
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
                                text = "Total amount",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textSecondary
                            )
                            if (equalTotalAmount > 0.0) {
                                Text(
                                    text = "${formatHomeCurrency(cleanSymbol, perPersonShare)} each",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ).tabular(),
                                    color = colors.mintTextOnSurface
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cleanSymbol,
                                style = heroAmountStyle,
                                color = if (amountInput.isEmpty()) colors.textMuted else colors.textPrimary,
                                maxLines = 1
                            )
                            if (cleanSymbol.length > 1) {
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            BasicTextField(
                                value = amountInput,
                                onValueChange = {
                                    amountInput = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3)
                                },
                                singleLine = true,
                                textStyle = heroAmountStyle,
                                cursorBrush = SolidColor(colors.azureAccent),
                                visualTransformation = ShiftlyThousandsVisualTransformation,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                decorationBox = { inner ->
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (amountInput.isEmpty()) {
                                            Text(
                                                text = "0",
                                                style = heroAmountStyle,
                                                color = colors.textMuted,
                                                maxLines = 1
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (amountInput.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button) {
                                            haptics.lightTick()
                                            amountInput = ""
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
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Bill label",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textSecondary
                            )
                            BasicTextField(
                                value = titleInput,
                                onValueChange = { titleInput = it },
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
                        if (titleInput.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        haptics.lightTick()
                                        titleInput = ""
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear bill label",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                // Side-by-side thin-outlined People stepper + Per person preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .clip(ShiftlyShapes.Card)
                            .background(flatFill, ShiftlyShapes.Card)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "People",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            var decTapCount by remember { mutableIntStateOf(0) }
                            var incTapCount by remember { mutableIntStateOf(0) }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.sheetSurface, CircleShape)
                                    .border(0.5.dp, colors.divider, CircleShape)
                                    .shiftlyPressClickable(
                                        enabled = personCount > 2,
                                        role = Role.Button
                                    ) {
                                        if (personCount > 2) {
                                            decTapCount++
                                            haptics.lightTick()
                                            personCount--
                                        }
                                    }
                                    .semantics { contentDescription = "Decrease people" },
                                contentAlignment = Alignment.Center
                            ) {
                                ShiftlyAnimatedIcon(
                                    imageVector = PhosphorIcons.Remove,
                                    contentDescription = null,
                                    tint = if (personCount > 2) colors.iconNeutral else colors.iconNeutral.copy(alpha = 0.35f),
                                    triggerKey = decTapCount,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Text(
                                text = personCount.toString(),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 26.sp
                                ).tabular(),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.sheetSurface, CircleShape)
                                    .border(0.5.dp, colors.divider, CircleShape)
                                    .shiftlyPressClickable(
                                        enabled = personCount < 20,
                                        role = Role.Button
                                    ) {
                                        if (personCount < 20) {
                                            incTapCount++
                                            haptics.lightTick()
                                            personCount++
                                        }
                                    }
                                    .semantics { contentDescription = "Increase people" },
                                contentAlignment = Alignment.Center
                            ) {
                                ShiftlyAnimatedIcon(
                                    imageVector = PhosphorIcons.Add,
                                    contentDescription = null,
                                    tint = if (personCount < 20) colors.iconNeutral else colors.iconNeutral.copy(alpha = 0.35f),
                                    triggerKey = incTapCount,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .clip(ShiftlyShapes.Card)
                            .background(flatFill, ShiftlyShapes.Card)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Per person",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formatHomeCurrency(cleanSymbol, perPersonShare),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                ).tabular(),
                                color = if (totalAmount > 0.0) colors.mintTextOnSurface else colors.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                // Custom shares mode: bill label + people count + live total + thin-outlined rows
                ShiftlyFormTextField(
                    label = "Bill label",
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    placeholder = "e.g. Dinner",
                    capitalization = KeyboardCapitalization.Words
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "People",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            var customDecTapCount by remember { mutableIntStateOf(0) }
                            var customIncTapCount by remember { mutableIntStateOf(0) }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(flatFill, CircleShape)
                                    .border(0.5.dp, colors.divider, CircleShape)
                                    .shiftlyPressClickable(enabled = personCount > 2, role = Role.Button) {
                                        if (personCount > 2) {
                                            customDecTapCount++
                                            haptics.lightTick()
                                            personCount--
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                ShiftlyAnimatedIcon(
                                    imageVector = PhosphorIcons.Remove,
                                    contentDescription = "Decrease people",
                                    tint = if (personCount > 2) colors.iconNeutral else colors.iconNeutral.copy(alpha = 0.35f),
                                    triggerKey = customDecTapCount,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = personCount.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ).tabular(),
                                color = colors.textPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(flatFill, CircleShape)
                                    .border(0.5.dp, colors.divider, CircleShape)
                                    .shiftlyPressClickable(enabled = personCount < 20, role = Role.Button) {
                                        if (personCount < 20) {
                                            customIncTapCount++
                                            haptics.lightTick()
                                            personCount++
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                ShiftlyAnimatedIcon(
                                    imageVector = PhosphorIcons.Add,
                                    contentDescription = "Increase people",
                                    tint = if (personCount < 20) colors.iconNeutral else colors.iconNeutral.copy(alpha = 0.35f),
                                    triggerKey = customIncTapCount,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Total ${formatHomeCurrency(cleanSymbol, customSum)}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = if (customSum > 0.0) colors.mintTextOnSurface else colors.textMuted
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0 until personCount).forEach { idx ->
                        val nameVal = customNames.getOrElse(idx) { if (idx == 0) "You" else "Person ${idx + 1}" }
                        val amtVal = customAmounts.getOrElse(idx) { "" }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ShiftlyShapes.Control)
                                .background(flatFill, ShiftlyShapes.Control)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicTextField(
                                value = nameVal,
                                onValueChange = { updated ->
                                    customNames = customNames.toMutableList().also { list ->
                                        while (list.size <= idx) list.add("Person ${list.size + 1}")
                                        list[idx] = updated
                                    }
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = colors.textPrimary
                                ),
                                cursorBrush = SolidColor(colors.azureAccent),
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = cleanSymbol,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    ),
                                    color = if (amtVal.isEmpty()) colors.textMuted else colors.textPrimary
                                )
                                BasicTextField(
                                    value = amtVal,
                                    onValueChange = { raw ->
                                        val filtered = ShiftlyFormatters.filterDecimalInput(raw, maxDecimalPlaces = 3)
                                        customAmounts = customAmounts.toMutableList().also { list ->
                                            while (list.size <= idx) list.add("")
                                            list[idx] = filtered
                                        }
                                    },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        textAlign = TextAlign.End,
                                        color = colors.textPrimary
                                    ).tabular(),
                                    cursorBrush = SolidColor(colors.azureAccent),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    decorationBox = { inner ->
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            if (amtVal.isEmpty()) {
                                                Text(
                                                    text = "0",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontFamily = GoogleSansFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp
                                                    ).tabular(),
                                                    color = colors.textMuted,
                                                    maxLines = 1
                                                )
                                            }
                                            inner()
                                        }
                                    },
                                    modifier = Modifier.width(84.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
            val savePrefix = if (editingBill == null) "Save split" else "Save changes"
            val saveLabel = when {
                !isValid -> savePrefix
                isCustomMode -> "$savePrefix · ${formatHomeCurrency(cleanSymbol, customSum)}"
                else -> "$savePrefix · ${formatHomeCurrency(cleanSymbol, perPersonShare)} each"
            }
            Button(
                onClick = {
                    if (isValid) {
                        haptics.confirm()
                        onSaveSplitBill(
                            titleInput,
                            totalAmount,
                            personCount,
                            if (isCustomMode) customNames.take(personCount) else equalParticipantNames,
                            if (isCustomMode) parsedCustomShares else emptyList()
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

@Composable
fun SplitBillEmptyCard(
    onAddSplit: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val cardShape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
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
                .clip(ShiftlyShapes.IconBadgeLarge)
                .background(colors.inputSurface, ShiftlyShapes.IconBadgeLarge)
                .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadgeLarge),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = PhosphorIcons.CallSplit,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = "No split bills yet",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ),
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        if (onAddSplit != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(brush = colors.accentBrush(), shape = CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onAddSplit()
                    }
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Split bill",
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
}

@Composable
fun SplitBillLogItemCard(
    item: SplitBillWithParticipants,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    onToggleParticipantPaid: (SplitParticipantEntity) -> Unit,
    onRenameParticipant: (SplitParticipantEntity, String) -> Unit,
    onEditBill: (SplitBillWithParticipants) -> Unit = {},
    onShareBill: (SplitBillWithParticipants) -> Unit = {},
    onDeleteBill: (SplitBillEntity) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val billDayLabel = remember(item.bill.dateEpochDay, locale) {
        LocalDate.ofEpochDay(item.bill.dateEpochDay)
            .format(DateTimeFormatter.ofPattern("EEE, MMM d", locale))
    }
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
    val cardShape = RoundedCornerShape(22.dp)
    val badgeAccent = if (allPaid) colors.mintBright else colors.azureAccent

    var editingParticipantName by remember { mutableStateOf<SplitParticipantEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(cardShape)
            .clip(cardShape)
            .background(colors.card, cardShape)
            .border(0.5.dp, colors.divider, cardShape)
            .animateContentSize(
                com.example.shiftly.ui.theme.ShiftlyMotion.sizeSpring(
                    rememberReduceMotionEnabled()
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header row: circular badge + title/date + status pill + circular tonal actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onEditBill(item)
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(ShiftlyShapes.IconBadge)
                        .background(colors.inputSurface, ShiftlyShapes.IconBadge)
                        .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadge),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (allPaid) PhosphorIcons.CheckCircle else PhosphorIcons.CallSplit,
                        contentDescription = null,
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = bill.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (allPaid) colors.mintContainer else colors.azureContainer, CircleShape)
                                .border(
                                    width = 0.5.dp,
                                    color = (if (allPaid) colors.mintTextOnSurface else colors.azureAccent).copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (allPaid) "Paid" else "$paidCount/${summary.trackedCount}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                ).tabular(),
                                color = if (allPaid) colors.mintTextOnSurface else colors.azureAccent
                            )
                        }
                    }
                    Text(
                        text = billDayLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Normal,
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                var editTapCount by remember { mutableIntStateOf(0) }
                var shareTapCount by remember { mutableIntStateOf(0) }
                var deleteTapCount by remember { mutableIntStateOf(0) }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            editTapCount++
                            haptics.lightTick()
                            onEditBill(item)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = PhosphorIcons.Edit,
                        contentDescription = "Edit ${bill.title}",
                        tint = colors.textSecondary,
                        triggerKey = editTapCount,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            shareTapCount++
                            haptics.lightTick()
                            onShareBill(item)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = PhosphorIcons.Copy,
                        contentDescription = "Share ${bill.title} breakdown",
                        tint = colors.textSecondary,
                        triggerKey = shareTapCount,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            deleteTapCount++
                            haptics.lightTick()
                            onDeleteBill(bill)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = PhosphorIcons.DeleteOutline,
                        contentDescription = "Delete ${bill.title}",
                        tint = colors.textMuted,
                        triggerKey = deleteTapCount,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Open-canvas centered share amount with muted decimals
        val isCustomSplit = remember(participants) {
            val minAmt = participants.minOfOrNull { it.amountOwed } ?: 0.0
            val maxAmt = participants.maxOfOrNull { it.amountOwed } ?: 0.0
            (maxAmt - minAmt) > 0.02
        }
        val shareHeroStyle = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = GoogleSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            letterSpacing = (-0.5).sp
        ).tabular()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (balancesHidden) {
                Text(
                    text = maskedText,
                    style = shareHeroStyle,
                    color = colors.textMuted,
                    maxLines = 1
                )
            } else {
                Text(
                    text = buildHeroCurrencyAnnotatedString(
                        formattedAmount = formatHomeCurrency(
                            cleanSymbol,
                            if (isCustomSplit) bill.totalAmount else bill.perPersonAmount
                        ),
                        style = shareHeroStyle,
                        decimalColor = colors.textMuted
                    ),
                    style = shareHeroStyle,
                    color = colors.textPrimary,
                    maxLines = 1
                )
            }
            Text(
                text = if (isCustomSplit) {
                    "custom split · ${participants.size} people"
                } else {
                    val totalText = if (balancesHidden) maskedText else formatHomeCurrency(cleanSymbol, bill.totalAmount)
                    "per person · Total $totalText"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                ).tabular(),
                color = colors.textMuted
            )
        }

        // Hairline-framed participant list
        val innerShape = RoundedCornerShape(16.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(innerShape)
                .background(colors.inputSurface, innerShape)
                .border(0.5.dp, colors.divider, innerShape)
        ) {
            participants.forEachIndexed { idx, participant ->
                SplitParticipantRow(
                    participant = participant,
                    currencySymbol = cleanSymbol,
                    balancesHidden = balancesHidden,
                    maskedText = maskedText,
                    onEditName = {
                        haptics.lightTick()
                        editingParticipantName = participant
                    },
                    onToggleClick = {
                        haptics.lightTick()
                        onToggleParticipantPaid(participant)
                    }
                )
                if (idx < participants.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 54.dp, end = 14.dp)
                            .height(0.5.dp)
                            .background(colors.divider)
                    )
                }
            }
        }
    }

    editingParticipantName?.let { participant ->
        EditParticipantNameSheet(
            initialName = participant.personLabel,
            onDismiss = { editingParticipantName = null },
            onSave = { updatedName ->
                onRenameParticipant(participant, updatedName)
                editingParticipantName = null
            }
        )
    }
}

@Composable
private fun SplitParticipantRow(
    participant: SplitParticipantEntity,
    currencySymbol: String,
    balancesHidden: Boolean,
    maskedText: String,
    onEditName: () -> Unit,
    onToggleClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val reduceMotion = rememberReduceMotionEnabled()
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
    val initialChar = remember(participant.personLabel) {
        participant.personLabel.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    }

    val amountColor = if (participant.hasPaid) colors.mintTextOnSurface else colors.textSecondary
    val avatarBg = if (participant.hasPaid) colors.mintContainer else colors.card
    val avatarFg = if (participant.hasPaid) colors.mintTextOnSurface else colors.textSecondary

    // Firework burst animation when transitioning from unpaid -> paid
    var previousPaid by remember(participant.id) { mutableStateOf(participant.hasPaid) }
    val burstProgress = remember(participant.id) { Animatable(0f) }
    val checkScale = remember(participant.id) { Animatable(1f) }

    LaunchedEffect(participant.hasPaid) {
        if (participant.hasPaid && !previousPaid && !reduceMotion) {
            launch {
                burstProgress.snapTo(0f)
                burstProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 380, easing = com.example.shiftly.ui.theme.ShiftlyMotion.FluidEasing)
                )
            }
            launch {
                checkScale.snapTo(0.76f)
                checkScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.54f, stiffness = 680f)
                )
            }
        }
        previousPaid = participant.hasPaid
    }

    val sparkColors = listOf(
        colors.mintBright,
        colors.azureAccent,
        colors.iosOrange,
        colors.mintTextOnSurface
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Edit $displayLabel name",
                    onClick = onEditName
                )
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(avatarBg, CircleShape)
                    .border(
                        width = 0.5.dp,
                        color = if (participant.hasPaid) colors.mintTextOnSurface.copy(alpha = 0.25f) else colors.divider,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initialChar,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = avatarFg
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = displayLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (balancesHidden) maskedText else formatHomeCurrency(currencySymbol, participant.amountOwed),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ).tabular(),
                    color = if (balancesHidden) colors.textMuted else amountColor
                )
            }
        }

        // Clean circular status toggle with mini firework burst
        Box(
            modifier = Modifier
                .size(44.dp)
                .clickable(
                    role = Role.Button,
                    onClickLabel = if (participant.hasPaid) "Mark $displayLabel unpaid" else "Mark $displayLabel paid",
                    onClick = onToggleClick
                ),
            contentAlignment = Alignment.Center
        ) {
            val progress = burstProgress.value
            if (progress > 0f && progress < 1f) {
                Canvas(modifier = Modifier.size(44.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val sparkCount = 10
                    val alpha = (1f - progress).coerceIn(0f, 1f)
                    val innerRadius = (12.dp.toPx()) + (progress * 7.dp.toPx())
                    val outerRadius = (15.dp.toPx()) + (progress * 11.dp.toPx())
                    for (i in 0 until sparkCount) {
                        val angleRad = (i * (360.0 / sparkCount) - 90.0) * PI / 180.0
                        val cosA = cos(angleRad).toFloat()
                        val sinA = sin(angleRad).toFloat()
                        val start = Offset(center.x + cosA * innerRadius, center.y + sinA * innerRadius)
                        val end = Offset(center.x + cosA * outerRadius, center.y + sinA * outerRadius)
                        val sparkColor = sparkColors[i % sparkColors.size].copy(alpha = alpha)
                        drawLine(
                            color = sparkColor,
                            start = start,
                            end = end,
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = sparkColor,
                            radius = 1.6.dp.toPx(),
                            center = end
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .graphicsLayer {
                        scaleX = checkScale.value
                        scaleY = checkScale.value
                    }
                    .clip(CircleShape)
                    .background(
                        color = if (participant.hasPaid) colors.mintBright else colors.card,
                        shape = CircleShape
                    )
                    .then(
                        if (!participant.hasPaid) {
                            Modifier.border(0.75.dp, colors.divider, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (participant.hasPaid) PhosphorIcons.Check else PhosphorIcons.Close,
                    contentDescription = if (participant.hasPaid) "Paid" else "Unpaid",
                    tint = if (participant.hasPaid) colors.onAccent else colors.coralTextOnSurface,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditParticipantNameSheet(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    val canSave = nameInput.trim().isNotEmpty()

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        ShiftlySheetHeader(title = "Edit name")
        ShiftlyFormTextField(
            label = "Person name",
            value = nameInput,
            onValueChange = { nameInput = it },
            placeholder = "Enter name",
            capitalization = KeyboardCapitalization.Words
        )
        ShiftlySheetBottomButtons(
            onCancel = onDismiss,
            onAction = {
                if (canSave) {
                    onSave(nameInput.trim())
                }
            },
            actionLabel = "Save",
            actionEnabled = canSave
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitBillSettingsBottomSheet(
    savedNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nameInputs by remember(savedNames) {
        val sanitized = SplitBillMath.sanitizeDefaultParticipantNames(savedNames)
        val initialFirst = sanitized.firstOrNull()
            ?.takeUnless { it.equals("You", ignoreCase = true) }
            .orEmpty()
        val initial = when {
            sanitized.isEmpty() -> listOf("", "")
            sanitized.size == 1 -> listOf(initialFirst, "")
            else -> listOf(initialFirst) + sanitized.drop(1)
        }
        mutableStateOf(initial)
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(title = "Split bill settings")

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Permanent people",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.textSecondary
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
            ) {
                nameInputs.forEachIndexed { idx, value ->
                    val placeholderText = if (idx == 0) "You" else "Person ${idx + 1}"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = placeholderText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                            BasicTextField(
                                value = value,
                                onValueChange = { updated ->
                                    nameInputs = nameInputs.toMutableList().also { list ->
                                        list[idx] = updated.take(40)
                                    }
                                },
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

                        if (idx == 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (value.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            haptics.lightTick()
                                            nameInputs = nameInputs.toMutableList().also { it[0] = "" }
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.Close,
                                            contentDescription = "Clear your name",
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "You",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = colors.azureAccent,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .clip(CircleShape)
                                        .background(colors.azureContainer)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else if (nameInputs.size > 2) {
                            IconButton(
                                onClick = {
                                    haptics.lightTick()
                                    nameInputs = nameInputs.toMutableList().also { it.removeAt(idx) }
                                },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.DeleteOutline,
                                    contentDescription = "Remove person",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        } else if (value.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    haptics.lightTick()
                                    nameInputs = nameInputs.toMutableList().also { it[idx] = "" }
                                },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear name",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    if (idx < nameInputs.lastIndex || nameInputs.size < 20) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(1.dp)
                                .background(colors.divider)
                        )
                    }
                }

                if (nameInputs.size < 20) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                nameInputs = nameInputs + ""
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Add,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add person",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = colors.azureAccent
                        )
                    }
                }
            }
        }

        ShiftlyBlueSaveButton(
            text = "Save",
            onClick = {
                haptics.confirm()
                onSave(SplitBillMath.sanitizeDefaultParticipantNames(nameInputs))
            }
        )
    }
}

package com.example.shiftly.ui.screens.duties

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.ui.components.ShiftlyDirectionalSlideContent
import com.example.shiftly.ui.components.ShiftlyFolderSectionCard
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyMonthYearPickerSheet
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.rememberAnimatedCurrencyAmount
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.CutoffPayComparison
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.PayVarianceCalculator
import com.example.shiftly.utils.PayVarianceStatus
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import kotlin.math.abs
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private val WEEK_HEADERS = listOf("M", "T", "W", "T", "F", "S", "S")
private val CalendarCellShape = RoundedCornerShape(16.dp)
private val DutiesCardShape = RoundedCornerShape(22.dp)
private val DutiesInnerTileShape = RoundedCornerShape(16.dp)

private fun dutiesMaskedCurrency(currencySymbol: String): String {
    val clean = currencySymbol.trim()
    return if (clean.isEmpty()) "••••" else "$clean ••••"
}

private data class CalendarMonthLayout(
    val startOffset: Int,
    val rowCount: Int,
    val days: List<LocalDate>,
    val epochDays: LongArray
)

internal fun formatDurationCompact(totalMinutes: Long): String {
    val safe = totalMinutes.coerceAtLeast(0L)
    val h = safe / 60L
    val m = safe % 60L
    return when {
        h > 0L && m > 0L -> "${h}h ${m}m"
        h > 0L -> "${h}h"
        else -> "${m}m"
    }
}

@Composable
fun TimeBreakdownCard(
    monthlyTotalEarnings: Double,
    timeBreakdown: TimeBreakdown,
    currencySymbol: String,
    displayedMonth: YearMonth = YearMonth.now(),
    defaultHourlyRate: Double = 0.0,
    monthlyWorkdayCost: Double = 0.0,
    governmentDeductionsTotal: Double = 0.0,
    showNetAfterDeductions: Boolean = false,
    balancesHidden: Boolean = false,
    onToggleNetDeductions: ((Boolean) -> Unit)? = null,
    onEditHourlyRate: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val monthLabel = remember(displayedMonth, locale) {
        displayedMonth.month.getDisplayName(TextStyle.FULL, locale)
    }
    val displayedAmount = if (showNetAfterDeductions) {
        (monthlyTotalEarnings - monthlyWorkdayCost - governmentDeductionsTotal).coerceAtLeast(0.0)
    } else {
        monthlyTotalEarnings
    }
    val hasEarnings = displayedAmount > 0.004
    val earningsColor = if (hasEarnings) colors.mintTextOnSurface else colors.textPrimary
    val decimalColor = if (hasEarnings) colors.mintTextOnSurface.copy(alpha = 0.62f) else colors.textMuted
    val maskedText = remember(currencySymbol) { dutiesMaskedCurrency(currencySymbol) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(DutiesCardShape)
            .clip(DutiesCardShape)
            .background(colors.card, DutiesCardShape)
            .border(0.5.dp, colors.divider, DutiesCardShape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row: Month pay context + calm monochrome Gross / Net capsule switcher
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
                Text(
                    text = if (showNetAfterDeductions) "$monthLabel net pay" else "$monthLabel gross pay",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onToggleNetDeductions != null) {
                val reduceMotion = rememberReduceMotionEnabled()

                Box(
                    modifier = Modifier.selectableGroup(),
                    contentAlignment = Alignment.Center
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .width(106.dp)
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(colors.inputSurface, CircleShape)
                            .border(0.5.dp, colors.divider, CircleShape)
                            .padding(3.dp)
                    ) {
                        val segmentWidth = maxWidth / 2
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val targetOffsetPx = with(density) { (if (showNetAfterDeductions) segmentWidth else 0.dp).toPx() }
                        val thumbOffsetPxState = androidx.compose.animation.core.animateFloatAsState(
                            targetValue = targetOffsetPx,
                            animationSpec = if (reduceMotion) {
                                tween(0)
                            } else {
                                com.example.shiftly.ui.theme.ShiftlyMotion.snappyControlSpring()
                            },
                            label = "grossNetToggleThumbPx"
                        )

                        Box(
                            modifier = Modifier
                                .graphicsLayer { translationX = thumbOffsetPxState.value }
                                .width(segmentWidth)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(colors.card, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape)
                        )

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(false to "Gross", true to "Net").forEach { (isNet, label) ->
                                val selected = showNetAfterDeductions == isNet
                                val textColor by animateColorAsState(
                                    targetValue = if (selected) colors.textPrimary else colors.textMuted,
                                    animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
                                    label = "grossNetLabelColor"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            role = Role.Tab
                                        ) {
                                            if (!selected) {
                                                haptics.lightTick()
                                                onToggleNetDeductions(isNet)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ),
                                        color = textColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Open-canvas hero currency readout + rate pill / deductions meta
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val heroStyle = MaterialTheme.typography.displaySmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                letterSpacing = (-0.6).sp
            ).tabular()
            val animatedDisplayedAmount = rememberAnimatedCurrencyAmount(displayedAmount)

            ShiftlyPrivacyContent(
                hidden = balancesHidden,
                modifier = Modifier.fillMaxWidth()
            ) { hidden ->
                Text(
                    text = if (hidden) {
                        AnnotatedString(maskedText)
                    } else {
                        buildHeroCurrencyAnnotatedString(
                            formattedAmount = formatHomeCurrency(currencySymbol, animatedDisplayedAmount),
                            style = heroStyle,
                            decimalColor = decimalColor
                        )
                    },
                    style = heroStyle,
                    color = earningsColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val showDeductionNote = monthlyWorkdayCost > 0.0005 || (showNetAfterDeductions && governmentDeductionsTotal > 0.0005)
            if (onEditHourlyRate != null || showDeductionNote) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onEditHourlyRate != null) {
                        val rateLabel = when {
                            balancesHidden && defaultHourlyRate > 0.0 -> "${currencySymbol.trim()} ••• / hr"
                            defaultHourlyRate > 0.0 -> "${formatHomeCurrency(currencySymbol, defaultHourlyRate)} / hr"
                            else -> "Set hourly rate"
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    onEditHourlyRate()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = rateLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ).tabular(),
                                color = if (defaultHourlyRate > 0.0) colors.textPrimary else colors.azureAccent,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = PhosphorIcons.Edit,
                                contentDescription = "Edit hourly rate",
                                tint = if (defaultHourlyRate > 0.0) colors.textMuted else colors.azureAccent,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }

                    if (showDeductionNote) {
                        val subtitle = if (balancesHidden) {
                            if (showNetAfterDeductions) "After deductions" else "Has costs"
                        } else if (showNetAfterDeductions) {
                            "-${formatHomeCurrency(currencySymbol, monthlyWorkdayCost + governmentDeductionsTotal)} deducted"
                        } else {
                            "Costs ${formatHomeCurrency(currencySymbol, monthlyWorkdayCost)}"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ).tabular(),
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        // Tonal 3-column hours breakdown strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DutiesInnerTileShape)
                .background(colors.inputSurface, DutiesInnerTileShape)
                .border(0.5.dp, colors.divider, DutiesInnerTileShape)
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeBreakdownTile(
                label = "Regular",
                hours = timeBreakdown.regularHours,
                dotColor = if (timeBreakdown.regularHours > 0.0) colors.textPrimary else colors.textMuted.copy(alpha = 0.4f),
                valueColor = if (timeBreakdown.regularHours > 0.0) colors.textPrimary else colors.textMuted,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(28.dp)
                    .background(colors.divider)
            )
            TimeBreakdownTile(
                label = "Night diff",
                hours = timeBreakdown.nightDiffHours,
                dotColor = if (timeBreakdown.nightDiffHours > 0.0) colors.nightDiffPurple else colors.textMuted.copy(alpha = 0.4f),
                valueColor = if (timeBreakdown.nightDiffHours > 0.0) colors.nightDiffPurple else colors.textMuted,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(28.dp)
                    .background(colors.divider)
            )
            TimeBreakdownTile(
                label = "Overtime",
                hours = timeBreakdown.overtimeHours,
                dotColor = if (timeBreakdown.overtimeHours > 0.0) colors.azureAccent else colors.textMuted.copy(alpha = 0.4f),
                valueColor = if (timeBreakdown.overtimeHours > 0.0) colors.azureAccent else colors.textMuted,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun CutoffSalaryIncomeCard(
    firstCutoff: DutiesCutoffIncome,
    secondCutoff: DutiesCutoffIncome,
    currencySymbol: String,
    displayedMonth: YearMonth = YearMonth.now(),
    governmentDeductionsTotal: Double = 0.0,
    showNetAfterDeductions: Boolean = false,
    balancesHidden: Boolean = false,
    onDepositCutoff: ((PendingPaydayDeposit) -> Unit)? = null,
    onUndoDepositCutoff: ((List<com.example.shiftly.data.local.WalletTransferEntity>) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val monthShort = remember(displayedMonth, locale) {
        displayedMonth.month.getDisplayName(TextStyle.SHORT, locale)
    }
    val endDay = displayedMonth.lengthOfMonth()
    val hasPerCutoff = firstCutoff.governmentDeduction > 0.0005 || secondCutoff.governmentDeduction > 0.0005
    val firstGovDeduction = if (hasPerCutoff) firstCutoff.governmentDeduction else governmentDeductionsTotal / 2.0
    val secondGovDeduction = if (hasPerCutoff) secondCutoff.governmentDeduction else governmentDeductionsTotal / 2.0

    val firstTitle = firstCutoff.title.ifBlank { "1st cutoff" }
    val secondTitle = secondCutoff.title.ifBlank { "2nd cutoff" }
    val firstRange = firstCutoff.dateRange.ifBlank { "$monthShort 1–15" }
    val secondRange = secondCutoff.dateRange.ifBlank { "$monthShort 16–$endDay" }

    val firstAmount = PayVarianceCalculator.cutoffEstimatedPay(
        earnings = firstCutoff.earnings,
        workdayCost = firstCutoff.workdayCost,
        halfGovernmentDeductions = firstGovDeduction,
        showNetAfterDeductions = showNetAfterDeductions
    )
    val secondAmount = PayVarianceCalculator.cutoffEstimatedPay(
        earnings = secondCutoff.earnings,
        workdayCost = secondCutoff.workdayCost,
        halfGovernmentDeductions = secondGovDeduction,
        showNetAfterDeductions = showNetAfterDeductions
    )

    val firstDepositTxs = firstCutoff.depositedTransfers
    val secondDepositTxs = secondCutoff.depositedTransfers
    val firstNote = firstCutoff.depositNote.ifBlank { "$firstTitle · $firstRange" }
    val secondNote = secondCutoff.depositNote.ifBlank { "$secondTitle · $secondRange" }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CutoffIncomeTileCard(
            title = firstTitle,
            dateRange = firstRange,
            amount = firstAmount,
            shiftDaysCount = firstCutoff.shiftDaysCount,
            totalHours = firstCutoff.totalHours,
            currencySymbol = currencySymbol,
            accentColor = colors.azureAccent,
            accentFill = colors.azureAccent.copy(alpha = 0.12f),
            balancesHidden = balancesHidden,
            depositedTransfers = firstDepositTxs,
            onDeposit = if (onDepositCutoff != null && firstAmount > 0.004 && firstDepositTxs.isEmpty()) {
                {
                    haptics.lightTick()
                    onDepositCutoff(
                        PendingPaydayDeposit(
                            title = firstTitle,
                            dateRange = firstRange,
                            estimatedAmount = firstAmount,
                            depositNote = firstNote,
                            isNetAfterDeductions = showNetAfterDeductions
                        )
                    )
                }
            } else null,
            onUndoDeposit = if (firstDepositTxs.isNotEmpty() && onUndoDepositCutoff != null) {
                {
                    haptics.lightTick()
                    onUndoDepositCutoff(firstDepositTxs)
                }
            } else null,
            modifier = Modifier.weight(1f)
        )

        CutoffIncomeTileCard(
            title = secondTitle,
            dateRange = secondRange,
            amount = secondAmount,
            shiftDaysCount = secondCutoff.shiftDaysCount,
            totalHours = secondCutoff.totalHours,
            currencySymbol = currencySymbol,
            accentColor = colors.mintTextOnSurface,
            accentFill = colors.mintContainer.copy(alpha = 0.72f),
            balancesHidden = balancesHidden,
            depositedTransfers = secondDepositTxs,
            onDeposit = if (onDepositCutoff != null && secondAmount > 0.004 && secondDepositTxs.isEmpty()) {
                {
                    haptics.lightTick()
                    onDepositCutoff(
                        PendingPaydayDeposit(
                            title = secondTitle,
                            dateRange = secondRange,
                            estimatedAmount = secondAmount,
                            depositNote = secondNote,
                            isNetAfterDeductions = showNetAfterDeductions
                        )
                    )
                }
            } else null,
            onUndoDeposit = if (secondDepositTxs.isNotEmpty() && onUndoDepositCutoff != null) {
                {
                    haptics.lightTick()
                    onUndoDepositCutoff(secondDepositTxs)
                }
            } else null,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CutoffIncomeTileCard(
    title: String,
    dateRange: String,
    amount: Double,
    shiftDaysCount: Int,
    totalHours: Double,
    currencySymbol: String,
    accentColor: Color,
    accentFill: Color,
    balancesHidden: Boolean,
    depositedTransfers: List<com.example.shiftly.data.local.WalletTransferEntity>,
    onDeposit: (() -> Unit)?,
    onUndoDeposit: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val hasEarnings = amount > 0.004
    val valueColor = if (hasEarnings) accentColor else colors.textPrimary
    val decimalColor = if (hasEarnings) accentColor.copy(alpha = 0.62f) else colors.textMuted
    val amountStyle = MaterialTheme.typography.titleLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp
    ).tabular()
    val maskedText = remember(currencySymbol) { dutiesMaskedCurrency(currencySymbol) }
    val metaText = if (shiftDaysCount > 0) {
        val dayLabel = if (shiftDaysCount == 1) "1d" else "${shiftDaysCount}d"
        "$dayLabel · ${ShiftlyFormatters.formatHours(totalHours, compact = true)}"
    } else {
        dateRange
    }

    Column(
        modifier = modifier
            .shiftlyLightCardElevation(DutiesCardShape)
            .clip(DutiesCardShape)
            .background(colors.card, DutiesCardShape)
            .border(0.5.dp, colors.divider, DutiesCardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor, CircleShape)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = if (balancesHidden) {
                    AnnotatedString(maskedText)
                } else {
                    buildHeroCurrencyAnnotatedString(
                        formattedAmount = formatHomeCurrency(currencySymbol, amount),
                        style = amountStyle,
                        decimalColor = decimalColor
                    )
                },
                style = amountStyle,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = metaText,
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

        when {
            depositedTransfers.isNotEmpty() -> {
                val depositedLabel = if (depositedTransfers.size == 1) {
                    com.example.shiftly.utils.WalletBalanceCalculator.displayWalletLabel(depositedTransfers.first().toWallet)
                } else {
                    "Split (${depositedTransfers.size})"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(colors.mintContainer.copy(alpha = 0.65f), CircleShape)
                        .border(0.5.dp, colors.mintTextOnSurface.copy(alpha = 0.22f), CircleShape)
                        .shiftlyPressClickable(enabled = onUndoDeposit != null, role = Role.Button) {
                            onUndoDeposit?.invoke()
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = PhosphorIcons.CheckCircle,
                        contentDescription = null,
                        tint = colors.mintTextOnSurface,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "$depositedLabel · Undo",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        color = colors.mintTextOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            onDeposit != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(accentFill, CircleShape)
                        .border(0.5.dp, accentColor.copy(alpha = 0.22f), CircleShape)
                        .shiftlyPressClickable(role = Role.Button, onClick = onDeposit)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Deposit",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = accentColor,
                        maxLines = 1
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dateRange,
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
            }
        }
    }
}

@Composable
fun PayComparisonVarianceCard(
    firstCutoff: DutiesCutoffIncome,
    secondCutoff: DutiesCutoffIncome,
    currencySymbol: String,
    displayedMonth: YearMonth = YearMonth.now(),
    governmentDeductionsTotal: Double = 0.0,
    showNetAfterDeductions: Boolean = false,
    balancesHidden: Boolean = false,
    onDepositCutoff: ((PendingPaydayDeposit) -> Unit)? = null,
    onUndoDepositCutoff: ((List<com.example.shiftly.data.local.WalletTransferEntity>) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val monthShort = remember(displayedMonth, locale) {
        displayedMonth.month.getDisplayName(TextStyle.SHORT, locale)
    }
    val endDay = displayedMonth.lengthOfMonth()
    val hasPerCutoff = firstCutoff.governmentDeduction > 0.0005 || secondCutoff.governmentDeduction > 0.0005
    val firstGovDeduction = if (hasPerCutoff) firstCutoff.governmentDeduction else governmentDeductionsTotal / 2.0
    val secondGovDeduction = if (hasPerCutoff) secondCutoff.governmentDeduction else governmentDeductionsTotal / 2.0

    val firstTitle = firstCutoff.title.ifBlank { "1st cutoff" }
    val secondTitle = secondCutoff.title.ifBlank { "2nd cutoff" }
    val firstRange = firstCutoff.dateRange.ifBlank { "$monthShort 1–15" }
    val secondRange = secondCutoff.dateRange.ifBlank { "$monthShort 16–$endDay" }
    val firstNote = firstCutoff.depositNote.ifBlank { "$firstTitle · $firstRange" }
    val secondNote = secondCutoff.depositNote.ifBlank { "$secondTitle · $secondRange" }

    val firstEst = PayVarianceCalculator.cutoffEstimatedPay(
        earnings = firstCutoff.earnings,
        workdayCost = firstCutoff.workdayCost,
        halfGovernmentDeductions = firstGovDeduction,
        showNetAfterDeductions = showNetAfterDeductions
    )
    val secondEst = PayVarianceCalculator.cutoffEstimatedPay(
        earnings = secondCutoff.earnings,
        workdayCost = secondCutoff.workdayCost,
        halfGovernmentDeductions = secondGovDeduction,
        showNetAfterDeductions = showNetAfterDeductions
    )
    val firstDepositTxs = firstCutoff.depositedTransfers
    val secondDepositTxs = secondCutoff.depositedTransfers

    val summary = remember(firstEst, firstCutoff.totalDepositedAmount, secondEst, secondCutoff.totalDepositedAmount) {
        PayVarianceCalculator.summarizeMonth(
            firstEstimated = firstEst,
            firstActual = firstCutoff.totalDepositedAmount,
            secondEstimated = secondEst,
            secondActual = secondCutoff.totalDepositedAmount
        )
    }

    val masked = remember(currencySymbol) { dutiesMaskedCurrency(currencySymbol) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyLightCardElevation(DutiesCardShape)
                .clip(DutiesCardShape)
                .background(colors.card, DutiesCardShape)
                .border(0.5.dp, colors.divider, DutiesCardShape)
        ) {
            // Summary strip
            if (summary.depositedCount > 0) {
                val totalVariance = summary.totalVariance ?: 0.0
                val varianceColor = when (summary.overallStatus) {
                    PayVarianceStatus.POSITIVE -> colors.mintTextOnSurface
                    PayVarianceStatus.NEGATIVE -> colors.coralTextOnSurface
                    else -> colors.textPrimary
                }
                val varianceText = when {
                    balancesHidden -> masked
                    summary.overallStatus == PayVarianceStatus.POSITIVE ->
                        "+${formatHomeCurrency(currencySymbol, totalVariance)}"
                    summary.overallStatus == PayVarianceStatus.NEGATIVE ->
                        "-${formatHomeCurrency(currencySymbol, abs(totalVariance))}"
                    else -> "${currencySymbol}0"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Total difference",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )
                        Text(
                            text = varianceText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ).tabular(),
                            color = varianceColor,
                            maxLines = 1
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Est. ${if (balancesHidden) masked else formatHomeCurrency(currencySymbol, summary.totalEstimatedDeposited)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textMuted,
                            maxLines = 1
                        )
                        Text(
                            text = "Act. ${if (balancesHidden) masked else formatHomeCurrency(currencySymbol, summary.totalActualDeposited)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "No deposits yet",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Deposit a cutoff to compare actual vs. estimated pay",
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
                    .height(1.dp)
                    .background(colors.divider)
            )

            PayVarianceCutoffRow(
                title = firstTitle,
                dateRange = firstRange,
                comparison = summary.first,
                currencySymbol = currencySymbol,
                balancesHidden = balancesHidden,
                isDeposited = firstDepositTxs.isNotEmpty(),
                onCompareClick = if (onDepositCutoff != null && firstEst > 0.004 && firstDepositTxs.isEmpty()) {
                    {
                        haptics.lightTick()
                        onDepositCutoff(
                            PendingPaydayDeposit(
                                title = firstTitle,
                                dateRange = firstRange,
                                estimatedAmount = firstEst,
                                depositNote = firstNote,
                                isNetAfterDeductions = showNetAfterDeductions
                            )
                        )
                    }
                } else {
                    null
                },
                onUndoClick = if (firstDepositTxs.isNotEmpty() && onUndoDepositCutoff != null) {
                    {
                        haptics.lightTick()
                        onUndoDepositCutoff(firstDepositTxs)
                    }
                } else {
                    null
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(1.dp)
                    .background(colors.divider)
            )

            PayVarianceCutoffRow(
                title = secondTitle,
                dateRange = secondRange,
                comparison = summary.second,
                currencySymbol = currencySymbol,
                balancesHidden = balancesHidden,
                isDeposited = secondDepositTxs.isNotEmpty(),
                onCompareClick = if (onDepositCutoff != null && secondEst > 0.004 && secondDepositTxs.isEmpty()) {
                    {
                        haptics.lightTick()
                        onDepositCutoff(
                            PendingPaydayDeposit(
                                title = secondTitle,
                                dateRange = secondRange,
                                estimatedAmount = secondEst,
                                depositNote = secondNote,
                                isNetAfterDeductions = showNetAfterDeductions
                            )
                        )
                    }
                } else {
                    null
                },
                onUndoClick = if (secondDepositTxs.isNotEmpty() && onUndoDepositCutoff != null) {
                    {
                        haptics.lightTick()
                        onUndoDepositCutoff(secondDepositTxs)
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Composable
private fun PayVarianceCutoffRow(
    title: String,
    dateRange: String,
    comparison: CutoffPayComparison,
    currencySymbol: String,
    balancesHidden: Boolean,
    isDeposited: Boolean,
    onCompareClick: (() -> Unit)?,
    onUndoClick: (() -> Unit)?
) {
    val colors = ShiftlyColors.current
    val masked = remember(currencySymbol) { dutiesMaskedCurrency(currencySymbol) }
    val estText = if (balancesHidden) masked else formatHomeCurrency(currencySymbol, comparison.estimatedPay)
    val subText = if (comparison.actualPay != null) {
        val actText = if (balancesHidden) masked else formatHomeCurrency(currencySymbol, comparison.actualPay)
        "Est. $estText · Act. $actText"
    } else {
        "Est. $estText · Not deposited"
    }
    val rowClick = if (isDeposited) onUndoClick else onCompareClick

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .then(
                if (rowClick != null) {
                    Modifier.shiftlyPressClickable(role = Role.Button, onClick = rowClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                text = "$title · $dateRange",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 12.sp
                ).tabular(),
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        when {
            comparison.actualPay != null -> {
                val diff = comparison.variance ?: 0.0
                val (bg, fg, label) = when (comparison.status) {
                    PayVarianceStatus.POSITIVE -> Triple(
                        colors.mintContainer,
                        colors.mintTextOnSurface,
                        if (balancesHidden) "+$masked" else "+${formatHomeCurrency(currencySymbol, diff)}"
                    )
                    PayVarianceStatus.NEGATIVE -> Triple(
                        colors.coralContainer,
                        colors.coralTextOnSurface,
                        if (balancesHidden) "-$masked" else "-${formatHomeCurrency(currencySymbol, abs(diff))}"
                    )
                    else -> Triple(
                        colors.inputSurface,
                        colors.textSecondary,
                        "Match"
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bg, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ).tabular(),
                        color = fg,
                        maxLines = 1
                    )
                }
            }
            comparison.estimatedPay > 0.004 && onCompareClick != null -> {
                Text(
                    text = "Compare",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = colors.azureAccent,
                    maxLines = 1
                )
            }
            else -> {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 13.sp
                    ),
                    color = colors.textMuted
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHourlyRateBottomSheet(
    currentHourlyRate: Double,
    currencySymbol: String,
    onSaveHourlyRate: (Double) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rateInput by remember(currentHourlyRate) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(currentHourlyRate))
    }
    val parsedRate = remember(rateInput) { rateInput.toDoubleOrNull() }
    val isValid = parsedRate != null && parsedRate.isFinite() && parsedRate > 0.0
    val dailyEquivalent = remember(parsedRate) {
        parsedRate?.takeIf { it.isFinite() && it > 0.0 }?.let { it * 8.0 }
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(title = "Hourly rate")

        ShiftlyFormTextField(
            label = "Rate per hour",
            value = rateInput,
            onValueChange = { rateInput = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0",
            leadingPrefix = currencySymbol,
            trailingSuffix = "/ hr",
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        if (dailyEquivalent != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.inputSurface, RoundedCornerShape(14.dp))
                    .border(0.5.dp, colors.divider, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "8-hour shift equivalent",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = colors.textSecondary
                )
                Text(
                    text = formatHomeCurrency(currencySymbol, dailyEquivalent),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = colors.mintTextOnSurface
                )
            }
        }

        ShiftlyBlueSaveButton(
            text = "Save rate",
            enabled = isValid,
            onClick = {
                val validRate = parsedRate?.takeIf { it.isFinite() && it > 0.0 }
                if (validRate == null) {
                    onShowMessage("Enter an hourly rate above 0")
                    return@ShiftlyBlueSaveButton
                }
                haptics.confirm()
                onSaveHourlyRate(validRate)
                onDismiss()
            }
        )
    }
}

@Composable
private fun TimeBreakdownTile(
    label: String,
    hours: Double,
    dotColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = ShiftlyFormatters.formatHours(hours, compact = true),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.5.sp
            ).tabular(),
            color = valueColor,
            maxLines = 1
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.5.dp)
                    .clip(CircleShape)
                    .background(dotColor, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ShiftCalendarCard(
    displayedMonth: YearMonth,
    loggedEpochDays: Set<Long>,
    scheduledEpochDays: Set<Long> = emptySet(),
    availableYears: List<Int> = ShiftlyFormatters.defaultSelectableYears(),
    onSelectMonth: (Int) -> Unit = {},
    onSelectYear: (Int) -> Unit = {},
    onSelectMonthYear: ((year: Int, monthValue: Int) -> Unit)? = null,
    onSelectDate: (LocalDate) -> Unit,
    todayOverride: LocalDate? = null
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val today = remember(todayOverride) { todayOverride ?: LocalDate.now() }
    val todayMonth = remember(today) { YearMonth.from(today) }
    val isCurrentMonth = displayedMonth == todayMonth
    val fullDateFormatter = remember(locale) {
        DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", locale)
    }

    var showMonthPicker by remember { mutableStateOf(false) }
    val haptics = rememberShiftlyHaptics()
    val calendarReduceMotion = rememberReduceMotionEnabled()
    val monthYearLabel = remember(displayedMonth, locale) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(DutiesCardShape)
            .clip(DutiesCardShape)
            .background(colors.card, DutiesCardShape)
            .border(0.5.dp, colors.divider, DutiesCardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        showMonthPicker = true
                    }
                    .padding(start = 2.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                AnimatedContent(
                    targetState = monthYearLabel,
                    transitionSpec = {
                        if (calendarReduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            fadeIn(tween(180, easing = com.example.shiftly.ui.theme.ShiftlyMotion.FluidEasing)) togetherWith
                                fadeOut(tween(120, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedAccelerate))
                        }
                    },
                    label = "shiftCalendarMonthLabelFade"
                ) { labelText ->
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 20.sp
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = PhosphorIcons.ArrowDown,
                    contentDescription = "Choose month and year",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.inputSurface, CircleShape)
                            .border(0.5.dp, colors.divider, CircleShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                if (onSelectMonthYear != null) {
                                    onSelectMonthYear(todayMonth.year, todayMonth.monthValue)
                                } else {
                                    onSelectYear(todayMonth.year)
                                    onSelectMonth(todayMonth.monthValue)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = colors.textPrimary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            val prev = displayedMonth.minusMonths(1)
                            if (onSelectMonthYear != null) {
                                onSelectMonthYear(prev.year, prev.monthValue)
                            } else {
                                onSelectYear(prev.year)
                                onSelectMonth(prev.monthValue)
                            }
                        }
                        .semantics { contentDescription = "Previous month" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.ChevronLeft,
                        contentDescription = null,
                        tint = colors.textSecondary,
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
                            haptics.lightTick()
                            val next = displayedMonth.plusMonths(1)
                            if (onSelectMonthYear != null) {
                                onSelectMonthYear(next.year, next.monthValue)
                            } else {
                                onSelectYear(next.year)
                                onSelectMonth(next.monthValue)
                            }
                        }
                        .semantics { contentDescription = "Next month" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            WEEK_HEADERS.forEach { day ->
                Text(
                    text = day,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = colors.textMuted,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        AnimatedContent(
            targetState = displayedMonth,
            transitionSpec = {
                if (calendarReduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(180, easing = com.example.shiftly.ui.theme.ShiftlyMotion.FluidEasing)) togetherWith
                        fadeOut(tween(120, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedAccelerate))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(com.example.shiftly.ui.theme.ShiftlyMotion.sizeSpring(calendarReduceMotion)),
            label = "shiftCalendarMonthFade"
        ) { month ->
            val monthLayout = remember(month) {
                val firstDayOfMonth = month.atDay(1)
                val offset = firstDayOfMonth.dayOfWeek.value - 1
                val daysCount = month.lengthOfMonth()
                val total = offset + daysCount
                val rows = (total + 6) / 7
                val dayList = List(daysCount) { idx -> month.atDay(idx + 1) }
                val epochs = LongArray(daysCount) { idx -> dayList[idx].toEpochDay() }
                CalendarMonthLayout(
                    startOffset = offset,
                    rowCount = rows,
                    days = dayList,
                    epochDays = epochs
                )
            }
            val daysInMonth = monthLayout.days.size
            val startOffset = monthLayout.startOffset

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (row in 0 until monthLayout.rowCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (col in 0..6) {
                            val cellIndex = row * 7 + col
                            val dayIdx = cellIndex - startOffset

                            if (dayIdx in 0 until daysInMonth) {
                                val dayNumber = dayIdx + 1
                                val cellDate = monthLayout.days[dayIdx]
                                val epochDay = monthLayout.epochDays[dayIdx]
                                val hasLoggedShift = loggedEpochDays.contains(epochDay)
                                val hasScheduledShift = !hasLoggedShift && scheduledEpochDays.contains(epochDay)
                                val isToday = cellDate == today
                                val cellDescription = remember(cellDate, hasLoggedShift, hasScheduledShift, isToday, fullDateFormatter) {
                                    val base = cellDate.format(fullDateFormatter)
                                    when {
                                        isToday && hasLoggedShift -> "$base, today, shift logged"
                                        isToday && hasScheduledShift -> "$base, today, shift scheduled"
                                        isToday -> "$base, today"
                                        hasLoggedShift -> "$base, shift logged"
                                        hasScheduledShift -> "$base, shift scheduled"
                                        else -> base
                                    }
                                }

                                val loggedFill = if (dayNumber <= 15) {
                                    colors.azureAccent.copy(alpha = 0.14f)
                                } else {
                                    colors.mintContainer.copy(alpha = 0.85f)
                                }
                                val dayTextColor = when {
                                    isToday -> colors.onAccent
                                    hasLoggedShift && dayNumber <= 15 -> colors.azureAccent
                                    hasLoggedShift -> colors.mintTextOnSurface
                                    hasScheduledShift -> colors.azureAccent
                                    else -> colors.textSecondary
                                }
                                val dayCircleBg = when {
                                    isToday -> colors.azurePrimary
                                    hasLoggedShift -> loggedFill
                                    else -> Color.Transparent
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .clip(CalendarCellShape)
                                        .clickable {
                                            haptics.lightTick()
                                            onSelectDate(cellDate)
                                        }
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = cellDescription
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(dayCircleBg, CircleShape)
                                            .then(
                                                if (hasScheduledShift && !isToday) {
                                                    Modifier.border(
                                                        width = 1.25.dp,
                                                        color = colors.azureAccent.copy(alpha = 0.60f),
                                                        shape = CircleShape
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNumber.toString(),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (hasLoggedShift || hasScheduledShift || isToday) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Medium
                                                },
                                                fontSize = 13.sp
                                            ).tabular(),
                                            color = dayTextColor
                                        )
                                        if (isToday && hasLoggedShift) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 3.dp)
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.onAccent, CircleShape)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Compact legend footer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(colors.divider)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalendarLegendItem(
                label = "1st cutoff",
                dotColor = colors.azureAccent,
                outlined = false
            )
            CalendarLegendItem(
                label = "2nd cutoff",
                dotColor = colors.mintTextOnSurface,
                outlined = false
            )
            CalendarLegendItem(
                label = "Scheduled",
                dotColor = colors.azureAccent,
                outlined = true
            )
        }
    }

    if (showMonthPicker) {
        ShiftlyMonthYearPickerSheet(
            selectedMonth = displayedMonth,
            availableYears = (availableYears + displayedMonth.year).distinct().sortedDescending(),
            onSelectMonthYear = { year, month ->
                if (onSelectMonthYear != null) {
                    onSelectMonthYear(year, month)
                } else {
                    onSelectYear(year)
                    onSelectMonth(month)
                }
            },
            onDismiss = { showMonthPicker = false }
        )
    }
}

@Composable
private fun CalendarLegendItem(
    label: String,
    dotColor: Color,
    outlined: Boolean
) {
    val colors = ShiftlyColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .then(
                    if (outlined) {
                        Modifier.border(1.25.dp, dotColor.copy(alpha = 0.75f), CircleShape)
                    } else {
                        Modifier.background(dotColor, CircleShape)
                    }
                )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            ),
            color = colors.textMuted
        )
    }
}

@Composable
fun ShiftHistoryEmptyCard(
    onLogShift: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(DutiesCardShape)
            .clip(DutiesCardShape)
            .background(colors.card, DutiesCardShape)
            .border(0.5.dp, colors.divider, DutiesCardShape)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(colors.azureAccent.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = PhosphorIcons.Schedule,
                contentDescription = null,
                tint = colors.azureAccent,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "No shifts logged this month",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Tap any date on the calendar or log a shift to start tracking pay.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                color = colors.textMuted,
                textAlign = TextAlign.Center
            )
        }
        if (onLogShift != null) {
            Row(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(CircleShape)
                    .background(colors.azureAccent.copy(alpha = 0.12f), CircleShape)
                    .border(0.5.dp, colors.azureAccent.copy(alpha = 0.25f), CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onLogShift()
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Add,
                    contentDescription = null,
                    tint = colors.azureAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Log shift",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = colors.azureAccent
                )
            }
        }
    }
}

@Composable
fun ShiftHistoryItemCard(
    shift: ShiftEntity,
    currencySymbol: String,
    onEditNote: () -> Unit,
    onDelete: () -> Unit,
    balancesHidden: Boolean = false,
    containerColor: Color = ShiftlyColors.current.card,
    shape: Shape = RoundedCornerShape(18.dp)
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val zone = remember { ZoneId.systemDefault() }
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val shortWeekdayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("h:mm a", locale) }

    val shiftLocalDate = remember(shift.dateEpochDay) {
        LocalDate.ofEpochDay(shift.dateEpochDay)
    }
    val dayOfMonthText = remember(shiftLocalDate) { shiftLocalDate.dayOfMonth.toString() }
    val shortWeekdayText = remember(shiftLocalDate, shortWeekdayFormatter) {
        shiftLocalDate.format(shortWeekdayFormatter)
    }
    val fullDateText = remember(shiftLocalDate, shortDateFormatter) {
        shiftLocalDate.format(shortDateFormatter)
    }
    val isFirstHalf = shiftLocalDate.dayOfMonth <= 15
    val badgeTint = if (isFirstHalf) colors.azureAccent else colors.mintTextOnSurface
    val badgeFill = if (isFirstHalf) colors.azureAccent.copy(alpha = 0.12f) else colors.mintContainer.copy(alpha = 0.72f)

    val timeRangeText = remember(shift.timeInMillis, shift.timeOutMillis, timeFormatter) {
        val start = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime().format(timeFormatter)
        val end = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime().format(timeFormatter)
        "$start – $end"
    }
    val dayTypeLabel = remember(shift.dayType) {
        runCatching { DayType.valueOf(shift.dayType).shortLabel }.getOrNull() ?: shift.dayType
    }
    val totalShiftMinutes = remember(shift.timeInMillis, shift.timeOutMillis) {
        ((shift.timeOutMillis - shift.timeInMillis) / 60_000L).coerceAtLeast(0L)
    }
    val durationTitleText = remember(totalShiftMinutes) {
        ShiftlyFormatters.formatHours(totalShiftMinutes / 60.0, compact = true)
    }
    val wageBreakdown = remember(shift.timeInMillis, shift.timeOutMillis, shift.lockedHourlyRate, shift.dayType) {
        WageCalculator.calculateTotalEarned(
            startMillis = shift.timeInMillis,
            endMillis = shift.timeOutMillis,
            hourlyRate = shift.lockedHourlyRate,
            dayTypeStr = shift.dayType
        )
    }
    val ndHoursLabel = remember(wageBreakdown.nightDiffMinutes) {
        if (wageBreakdown.nightDiffMinutes > 0L) {
            "${ShiftlyFormatters.formatHours(wageBreakdown.nightDiffMinutes / 60.0, compact = true)} ND"
        } else {
            null
        }
    }
    val otHoursLabel = remember(wageBreakdown.overtimeMinutes) {
        if (wageBreakdown.overtimeMinutes > 0L) {
            "${ShiftlyFormatters.formatHours(wageBreakdown.overtimeMinutes / 60.0, compact = true)} OT"
        } else {
            null
        }
    }
    val maskedText = remember(currencySymbol) { dutiesMaskedCurrency(currencySymbol) }

    ShiftlySwipeActionRow(
        shape = shape,
        startToEndAction = ShiftlySwipeAction(
            imageVector = PhosphorIcons.Edit,
            label = "Edit",
            backgroundColor = colors.azureAccent,
            onTrigger = onEditNote
        ),
        endToStartAction = ShiftlySwipeAction(
            imageVector = PhosphorIcons.Delete,
            label = "Delete",
            backgroundColor = colors.coralBright,
            onTrigger = onDelete
        )
    ) {
        val isOrdinaryDay = shift.dayType == DayType.ORDINARY.name
        val payStyle = MaterialTheme.typography.titleMedium.copy(
            fontFamily = GoogleSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.5.sp
        ).tabular()
        val hasNote = shift.overtimeNote.isNotBlank()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyLightCardElevation(shape)
                .clip(shape)
                .background(containerColor, shape)
                .border(0.5.dp, colors.divider, shape)
                .clickable(onClick = onEditNote)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular date badge tinted by cutoff half
            Column(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(badgeFill, CircleShape),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = dayOfMonthText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 14.sp
                    ).tabular(),
                    color = badgeTint
                )
                Text(
                    text = shortWeekdayText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        lineHeight = 10.sp
                    ),
                    color = badgeTint.copy(alpha = 0.80f)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (hasNote) shift.overtimeNote.trim() else fullDateText,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "$timeRangeText · $durationTitleText",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ).tabular(),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (ndHoursLabel != null || otHoursLabel != null || !isOrdinaryDay || (shift.workdayCost > 0.0005 && !balancesHidden)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (!isOrdinaryDay) {
                            ShiftMicroBadge(
                                text = dayTypeLabel,
                                textColor = colors.iosOrange,
                                bgColor = colors.iosOrange.copy(alpha = 0.12f)
                            )
                        }
                        if (ndHoursLabel != null) {
                            ShiftMicroBadge(
                                text = ndHoursLabel,
                                textColor = colors.nightDiffPurple,
                                bgColor = colors.nightDiffPurple.copy(alpha = 0.12f)
                            )
                        }
                        if (otHoursLabel != null) {
                            ShiftMicroBadge(
                                text = otHoursLabel,
                                textColor = colors.azureAccent,
                                bgColor = colors.azureAccent.copy(alpha = 0.12f)
                            )
                        }
                        if (shift.workdayCost > 0.0005 && !balancesHidden) {
                            ShiftMicroBadge(
                                text = "Net ${formatHomeCurrency(currencySymbol, shift.totalEarned - shift.workdayCost)}",
                                textColor = colors.textSecondary,
                                bgColor = colors.inputSurface
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (balancesHidden) {
                        AnnotatedString(maskedText)
                    } else {
                        buildHeroCurrencyAnnotatedString(
                            formattedAmount = formatHomeCurrency(currencySymbol, shift.totalEarned, showPlus = true),
                            style = payStyle,
                            decimalColor = colors.mintTextOnSurface.copy(alpha = 0.62f)
                        )
                    },
                    style = payStyle,
                    color = colors.mintTextOnSurface,
                    maxLines = 1
                )
                if (hasNote) {
                    Text(
                        text = fullDateText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        ).tabular(),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ShiftMicroBadge(
    text: String,
    textColor: Color,
    bgColor: Color
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp
            ).tabular(),
            color = textColor,
            maxLines = 1
        )
    }
}

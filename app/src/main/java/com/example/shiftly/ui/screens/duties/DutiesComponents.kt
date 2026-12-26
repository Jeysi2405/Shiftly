package com.example.shiftly.ui.screens.duties

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyDirectionalSlideContent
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
    val dividerColor = colors.divider

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$monthLabel summary",
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = colors.textSecondary,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .semantics { heading() }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyCard(ShiftlyShapes.Card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val heroStyle = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    letterSpacing = (-0.6).sp
                ).tabular()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val animatedDisplayedAmount = rememberAnimatedCurrencyAmount(displayedAmount)
                    ShiftlyPrivacyContent(
                        hidden = balancesHidden,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) { hidden ->
                        Text(
                            text = if (hidden) {
                                AnnotatedString("$currencySymbol ×××××")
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

                    if (onToggleNetDeductions != null) {
                        val haptics = rememberShiftlyHaptics()
                        val reduceMotion = rememberReduceMotionEnabled()

                        Box(
                            modifier = Modifier.selectableGroup(),
                            contentAlignment = Alignment.Center
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .width(108.dp)
                                    .height(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.controlTrack, CircleShape)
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
                                        .background(colors.azurePrimary, CircleShape)
                                )

                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(false to "Gross", true to "Net").forEach { (isNet, label) ->
                                        val selected = showNetAfterDeductions == isNet
                                        val textColor by animateColorAsState(
                                            targetValue = if (selected) colors.onAccent else colors.textSecondary,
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
                                                    fontSize = 12.sp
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (monthlyWorkdayCost > 0.0005 || (showNetAfterDeductions && governmentDeductionsTotal > 0.0005)) {
                        val subtitle = if (balancesHidden) {
                            if (showNetAfterDeductions) "After costs & deductions" else "Includes workday costs"
                        } else if (showNetAfterDeductions) {
                            "After ${formatHomeCurrency(currencySymbol, monthlyWorkdayCost + governmentDeductionsTotal)} deductions"
                        } else {
                            "Workday costs · ${formatHomeCurrency(currencySymbol, monthlyWorkdayCost)}"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (defaultHourlyRate > 0.0 || onEditHourlyRate != null) {
                        val hasRate = defaultHourlyRate > 0.0
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 30.dp)
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape)
                                .then(
                                    if (onEditHourlyRate != null) {
                                        Modifier.shiftlyPressClickable(role = Role.Button, onClick = onEditHourlyRate)
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = if (balancesHidden && hasRate) {
                                    "${currencySymbol}××××/hr"
                                } else if (hasRate) {
                                    "${formatHomeCurrency(currencySymbol, defaultHourlyRate)}/hr"
                                } else {
                                    "Set rate"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = if (hasRate) colors.textPrimary else colors.azureAccent
                            )
                            if (onEditHourlyRate != null) {
                                Icon(
                                    imageVector = PhosphorIcons.Edit,
                                    contentDescription = "Edit hourly rate",
                                    tint = colors.iconNeutral,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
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
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimeBreakdownTile(
                    label = "Regular",
                    hours = timeBreakdown.regularHours,
                    valueColor = if (timeBreakdown.regularHours > 0.0) colors.textPrimary else colors.textMuted,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(dividerColor)
                )
                TimeBreakdownTile(
                    label = "Night diff",
                    hours = timeBreakdown.nightDiffHours,
                    valueColor = if (timeBreakdown.nightDiffHours > 0.0) colors.nightDiffPurple else colors.textMuted,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(dividerColor)
                )
                TimeBreakdownTile(
                    label = "Overtime",
                    hours = timeBreakdown.overtimeHours,
                    valueColor = if (timeBreakdown.overtimeHours > 0.0) colors.azureAccent else colors.textMuted,
                    modifier = Modifier.weight(1f)
                )
            }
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
    onUndoDepositCutoff: ((com.example.shiftly.data.local.WalletTransferEntity) -> Unit)? = null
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
    val dividerColor = colors.divider

    Column(
        modifier = Modifier.fillMaxWidth(),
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
                text = if (showNetAfterDeductions) "Cutoff net pay" else "Cutoff pay",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier.semantics { heading() }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyCard(ShiftlyShapes.Card)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CutoffIncomeColumn(
                    title = firstTitle,
                    dateRange = firstRange,
                    amount = firstAmount,
                    shiftDaysCount = firstCutoff.shiftDaysCount,
                    totalHours = firstCutoff.totalHours,
                    currencySymbol = currencySymbol,
                    accentColor = colors.azureAccent,
                    balancesHidden = balancesHidden,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp)
                        .background(dividerColor)
                )

                CutoffIncomeColumn(
                    title = secondTitle,
                    dateRange = secondRange,
                    amount = secondAmount,
                    shiftDaysCount = secondCutoff.shiftDaysCount,
                    totalHours = secondCutoff.totalHours,
                    currencySymbol = currencySymbol,
                    accentColor = colors.mintTextOnSurface,
                    balancesHidden = balancesHidden,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                )
            }

            val firstDepositTx = firstCutoff.depositedTransfer
            val secondDepositTx = secondCutoff.depositedTransfer
            val showFirstAction = firstAmount > 0.004 || firstDepositTx != null
            val showSecondAction = secondAmount > 0.004 || secondDepositTx != null
            val firstNote = firstCutoff.depositNote.ifBlank { "$firstTitle · $firstRange" }
            val secondNote = secondCutoff.depositNote.ifBlank { "$secondTitle · $secondRange" }

            if (onDepositCutoff != null && (showFirstAction || showSecondAction)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(dividerColor)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showFirstAction) {
                        if (firstDepositTx != null) {
                            val walletLabel = com.example.shiftly.utils.WalletBalanceCalculator.displayWalletLabel(firstDepositTx.toWallet)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .shiftlyPressClickable(
                                        enabled = onUndoDepositCutoff != null,
                                        role = Role.Button
                                    ) {
                                        haptics.lightTick()
                                        onUndoDepositCutoff?.invoke(firstDepositTx)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.mintTextOnSurface,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "$walletLabel · Undo",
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
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .shiftlyPressClickable(role = Role.Button) {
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
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (showSecondAction) "Deposit $firstTitle" else "Deposit to wallet",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.azureAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (showFirstAction && showSecondAction) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(20.dp)
                                .background(dividerColor)
                        )
                    }

                    if (showSecondAction) {
                        if (secondDepositTx != null) {
                            val walletLabel = com.example.shiftly.utils.WalletBalanceCalculator.displayWalletLabel(secondDepositTx.toWallet)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .shiftlyPressClickable(
                                        enabled = onUndoDepositCutoff != null,
                                        role = Role.Button
                                    ) {
                                        haptics.lightTick()
                                        onUndoDepositCutoff?.invoke(secondDepositTx)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.mintTextOnSurface,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "$walletLabel · Undo",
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
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .shiftlyPressClickable(role = Role.Button) {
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
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (showFirstAction) "Deposit $secondTitle" else "Deposit to wallet",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.mintTextOnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CutoffIncomeColumn(
    title: String,
    dateRange: String,
    amount: Double,
    shiftDaysCount: Int,
    totalHours: Double,
    currencySymbol: String,
    accentColor: Color,
    balancesHidden: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val hasEarnings = amount > 0.004
    val valueColor = if (hasEarnings) accentColor else colors.textPrimary
    val decimalColor = if (hasEarnings) accentColor.copy(alpha = 0.62f) else colors.textMuted
    val amountStyle = MaterialTheme.typography.titleLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ).tabular()
    val metaText = if (shiftDaysCount > 0) {
        val dayLabel = if (shiftDaysCount == 1) "1d" else "${shiftDaysCount}d"
        "$dayLabel · ${ShiftlyFormatters.formatHours(totalHours, compact = true)}"
    } else {
        dateRange
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = if (balancesHidden) {
                AnnotatedString("$currencySymbol ×××××")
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
                fontSize = 12.sp
            ).tabular(),
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
    onUndoDepositCutoff: ((com.example.shiftly.data.local.WalletTransferEntity) -> Unit)? = null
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
    val firstDepositTx = firstCutoff.depositedTransfer
    val secondDepositTx = secondCutoff.depositedTransfer

    val summary = remember(firstEst, firstDepositTx?.amount, secondEst, secondDepositTx?.amount) {
        PayVarianceCalculator.summarizeMonth(
            firstEstimated = firstEst,
            firstActual = firstDepositTx?.amount,
            secondEstimated = secondEst,
            secondActual = secondDepositTx?.amount
        )
    }

    val masked = "$currencySymbol ××××"

    Column(
        modifier = Modifier.fillMaxWidth(),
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
                text = "Actual vs. estimated",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier.semantics { heading() }
            )
            if (summary.depositedCount > 0) {
                val (pillBg, pillFg, pillText) = when (summary.overallStatus) {
                    PayVarianceStatus.POSITIVE -> Triple(
                        colors.mintContainer,
                        colors.mintTextOnSurface,
                        if (balancesHidden) "+$currencySymbol ××××" else "+${formatHomeCurrency(currencySymbol, summary.totalVariance ?: 0.0)}"
                    )
                    PayVarianceStatus.NEGATIVE -> Triple(
                        colors.coralContainer,
                        colors.coralTextOnSurface,
                        if (balancesHidden) "-$currencySymbol ××××" else "-${formatHomeCurrency(currencySymbol, abs(summary.totalVariance ?: 0.0))}"
                    )
                    else -> Triple(
                        colors.inputSurface,
                        colors.textSecondary,
                        "Exact"
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(pillBg, CircleShape)
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ).tabular(),
                        color = pillFg,
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyCard(ShiftlyShapes.Card)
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
                depositedTransfer = firstDepositTx,
                onCompareClick = if (onDepositCutoff != null && firstEst > 0.004 && firstDepositTx == null) {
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
                onUndoClick = firstDepositTx?.let { tx ->
                    if (onUndoDepositCutoff != null) {
                        {
                            haptics.lightTick()
                            onUndoDepositCutoff(tx)
                        }
                    } else {
                        null
                    }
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
                depositedTransfer = secondDepositTx,
                onCompareClick = if (onDepositCutoff != null && secondEst > 0.004 && secondDepositTx == null) {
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
                onUndoClick = secondDepositTx?.let { tx ->
                    if (onUndoDepositCutoff != null) {
                        {
                            haptics.lightTick()
                            onUndoDepositCutoff(tx)
                        }
                    } else {
                        null
                    }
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
    depositedTransfer: com.example.shiftly.data.local.WalletTransferEntity?,
    onCompareClick: (() -> Unit)?,
    onUndoClick: (() -> Unit)?
) {
    val colors = ShiftlyColors.current
    val masked = "$currencySymbol ××××"
    val estText = if (balancesHidden) masked else formatHomeCurrency(currencySymbol, comparison.estimatedPay)
    val subText = if (comparison.actualPay != null) {
        val actText = if (balancesHidden) masked else formatHomeCurrency(currencySymbol, comparison.actualPay)
        "Est. $estText × Act. $actText"
    } else {
        "Est. $estText × Not deposited"
    }
    val rowClick = if (depositedTransfer != null) onUndoClick else onCompareClick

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
                text = "$title × $dateRange",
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
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rateInput by remember(currentHourlyRate) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(currentHourlyRate))
    }
    val parsedRate = remember(rateInput) { rateInput.toDoubleOrNull() }
    val isValid = parsedRate != null && parsedRate.isFinite() && parsedRate > 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val colors = ShiftlyColors.current
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.dragHandle)
                    )
                }
                ShiftlySheetHeader(
                    title = "Edit hourly rate",
                    trailingContent = {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Close,
                                contentDescription = "Close",
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )

                ShiftlyFormTextField(
                    label = "Hourly rate",
                    value = rateInput,
                    onValueChange = { rateInput = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                    placeholder = "0",
                    leadingPrefix = currencySymbol,
                    trailingSuffix = "/hour",
                    keyboardType = KeyboardType.Decimal,
                    isTabular = true
                )

                val dailyEquivalent = remember(parsedRate) {
                    parsedRate?.takeIf { it.isFinite() && it > 0.0 }?.let { it * 8.0 }
                }
                if (dailyEquivalent != null) {
                    Text(
                        text = "≈ ${formatHomeCurrency(currencySymbol, dailyEquivalent)} / day (8h)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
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
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSaveHourlyRate(validRate)
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun TimeBreakdownTile(
    label: String,
    hours: Double,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = ShiftlyFormatters.formatHours(hours, compact = true),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            ).tabular(),
            color = valueColor,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ShiftCalendarCard(
    displayedMonth: YearMonth,
    loggedEpochDays: Set<Long>,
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
    val fullDateFormatter = remember(locale) {
        DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", locale)
    }
    val calendarLayout = remember(displayedMonth) {
        val firstDayOfMonth = displayedMonth.atDay(1)
        val startOffset = firstDayOfMonth.dayOfWeek.value - 1
        val daysInMonth = displayedMonth.lengthOfMonth()
        val totalCells = startOffset + daysInMonth
        val rowCount = (totalCells + 6) / 7
        val days = List(daysInMonth) { idx -> displayedMonth.atDay(idx + 1) }
        val epochDays = LongArray(daysInMonth) { idx -> days[idx].toEpochDay() }
        CalendarMonthLayout(
            startOffset = startOffset,
            rowCount = rowCount,
            days = days,
            epochDays = epochDays
        )
    }
    val monthLoggedCount = remember(calendarLayout, loggedEpochDays) {
        calendarLayout.epochDays.count { it in loggedEpochDays }
    }
    val cellDescriptions = remember(calendarLayout, loggedEpochDays, today, fullDateFormatter) {
        List(calendarLayout.days.size) { idx ->
            val cellDate = calendarLayout.days[idx]
            val hasLoggedShift = loggedEpochDays.contains(calendarLayout.epochDays[idx])
            val isToday = cellDate == today
            buildString {
                append(cellDate.format(fullDateFormatter))
                if (isToday) append(", today")
                if (hasLoggedShift) append(", tap to view logged shift")
                else append(", tap to log shift")
            }
        }
    }

    var showMonthPicker by remember { mutableStateOf(false) }
    val monthYearLabel = remember(displayedMonth, locale) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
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
                text = "Shift calendar",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier.semantics { heading() }
            )
            if (monthLoggedCount > 0) {
                Text(
                    text = if (monthLoggedCount == 1) "1 shift" else "$monthLoggedCount shifts",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ).tabular(),
                    color = colors.textMuted
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyCard(ShiftlyShapes.Card)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            showMonthPicker = true
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = monthYearLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ).tabular(),
                        color = colors.textPrimary
                    )
                    Icon(
                        imageVector = PhosphorIcons.ArrowDown,
                        contentDescription = "Choose month and year",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(14.dp)
                    )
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

            ShiftlyDirectionalSlideContent(
                targetState = displayedMonth,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(com.example.shiftly.ui.theme.ShiftlyMotion.sizeSpring(rememberReduceMotionEnabled()))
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
                                    val hasLoggedShift = loggedEpochDays.contains(monthLayout.epochDays[dayIdx])
                                    val isToday = cellDate == today
                                    val cellDescription = remember(cellDate, hasLoggedShift, isToday, fullDateFormatter) {
                                        val base = cellDate.format(fullDateFormatter)
                                        when {
                                            isToday && hasLoggedShift -> "$base, today, shift logged"
                                            isToday -> "$base, today"
                                            hasLoggedShift -> "$base, shift logged"
                                            else -> base
                                        }
                                    }

                                    val loggedFill = if (dayNumber <= 15) {
                                        colors.azureAccent.copy(alpha = 0.16f)
                                    } else {
                                        colors.mintBright.copy(alpha = 0.16f)
                                    }
                                    val dayTextColor = when {
                                        isToday -> colors.onAccent
                                        hasLoggedShift && dayNumber <= 15 -> colors.azureAccent
                                        hasLoggedShift -> colors.mintTextOnSurface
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
                                            .clickable { onSelectDate(cellDate) }
                                            .semantics(mergeDescendants = true) {
                                                contentDescription = cellDescription
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(dayCircleBg, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dayNumber.toString(),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = if (hasLoggedShift || isToday) {
                                                        FontWeight.Bold
                                                    } else {
                                                        FontWeight.Medium
                                                    },
                                                    fontSize = 13.sp
                                                ).tabular(),
                                                color = dayTextColor
                                            )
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
fun ShiftHistoryEmptyCard() {
    val colors = ShiftlyColors.current
    Surface(
        shape = ShiftlyShapes.Card,
        color = colors.card,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(ShiftlyShapes.Card)
            .clip(ShiftlyShapes.Card)
            .shiftlyCardDepthOutline(ShiftlyShapes.Card)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No shifts logged this month",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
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
    shape: Shape = ShiftlyShapes.Card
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
    val dateWeekdayText = remember(shiftLocalDate, shortDateFormatter, shortWeekdayFormatter) {
        "${shiftLocalDate.format(shortDateFormatter)} · ${shiftLocalDate.format(shortWeekdayFormatter)}"
    }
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
        Surface(
            shape = shape,
            color = containerColor,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .then(
                    if (containerColor == colors.card) {
                        Modifier.shiftlyCardDepthOutline(shape)
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onEditNote)
        ) {
            val isOrdinaryDay = shift.dayType == DayType.ORDINARY.name
            val payStyle = MaterialTheme.typography.titleMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ).tabular()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dateWeekdayText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    )

                    Text(
                        text = if (balancesHidden) {
                            AnnotatedString("$currencySymbol ×××××")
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
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$timeRangeText · $durationTitleText",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (ndHoursLabel != null) {
                            Text(
                                text = ndHoursLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ).tabular(),
                                color = colors.nightDiffPurple
                            )
                        }
                        if (otHoursLabel != null) {
                            Text(
                                text = otHoursLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ).tabular(),
                                color = colors.azureAccent
                            )
                        }
                        if (!isOrdinaryDay || (shift.workdayCost > 0.0005 && !balancesHidden)) {
                            Text(
                                text = if (shift.workdayCost > 0.0005 && !balancesHidden) {
                                    "Net ${formatHomeCurrency(currencySymbol, shift.totalEarned - shift.workdayCost)}"
                                } else {
                                    dayTypeLabel
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                ).tabular(),
                                color = colors.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

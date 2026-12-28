package com.example.shiftly.ui.screens.loans

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.actualIsCompleted
import com.example.shiftly.data.local.actualProgressFraction
import com.example.shiftly.data.local.actualRemainingBalance
import com.example.shiftly.data.local.actualTotalPaid
import com.example.shiftly.data.local.contractEndDate
import com.example.shiftly.data.local.daysUntilNextDue
import com.example.shiftly.data.local.dueStatus
import com.example.shiftly.data.local.finalPrice
import com.example.shiftly.data.local.firstDueDate
import com.example.shiftly.data.local.interestPercent
import com.example.shiftly.data.local.isCompleted
import com.example.shiftly.data.local.monthlyPay
import com.example.shiftly.data.local.needsDueAttention
import com.example.shiftly.data.local.nextDueDate
import com.example.shiftly.data.local.paidMonthsClamped
import com.example.shiftly.data.local.principal
import com.example.shiftly.data.local.remainingMonths
import com.example.shiftly.data.local.startDate
import com.example.shiftly.data.local.toUtcMillis
import com.example.shiftly.data.local.totalInterest
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingAddBar
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingBarBottomClearance
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyScreenEntrance
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.navigation.QuickAddWalletOption
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily
internal const val LOAN_MASKED_AMOUNT = "×××××"

internal fun formatLoanAmount(symbol: String, amount: Double, hidden: Boolean = false): String {
    return if (hidden) LOAN_MASKED_AMOUNT else formatHomeCurrency(symbol, amount)
}

internal fun formatLoanPercent(value: Double): String {
    val safe = if (value.isFinite() && value >= 0.0) value else 0.0
    val truncated = BigDecimal.valueOf(safe).setScale(3, RoundingMode.DOWN).stripTrailingZeros()
    val pattern = when {
        truncated.scale() <= 0 -> "#,##0"
        truncated.scale() == 1 -> "#,##0.0"
        truncated.scale() == 2 -> "#,##0.00"
        else -> "#,##0.000"
    }
    return DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(truncated)
}

internal fun formatLoanEditable(value: Double): String {
    if (!value.isFinite() || value <= 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(3, RoundingMode.DOWN).stripTrailingZeros()
    return truncated.toPlainString()
}

@Composable
internal fun LoanDueReminderBanner(
    attentionLoans: List<InstallmentLoanWithPayments>,
    currencySymbol: String,
    balancesHidden: Boolean,
    today: LocalDate,
    dateFormatter: DateTimeFormatter,
    onSelectLoan: (InstallmentLoanWithPayments) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val overdue = attentionLoans.filter { it.loan.dueStatus(today) == LoanDueStatus.OVERDUE }
    val hasOverdue = overdue.isNotEmpty()
    val lead = overdue.firstOrNull() ?: attentionLoans.first()
    val accentColor = if (hasOverdue) colors.coralTextOnSurface else colors.iosOrange

    val headline = when {
        overdue.size == 1 -> "${lead.loan.gadgetName} is overdue"
        overdue.size > 1 -> "${overdue.size} loans overdue"
        attentionLoans.size == 1 && lead.loan.dueStatus(today) == LoanDueStatus.DUE_TODAY ->
            "${lead.loan.gadgetName} is due today"
        attentionLoans.size == 1 ->
            "${lead.loan.gadgetName} due in ${lead.loan.daysUntilNextDue(today)}d"
        else -> "${attentionLoans.size} loans due soon"
    }
    val subline = "${formatLoanAmount(currencySymbol, lead.loan.monthlyPay, balancesHidden)} · Due ${lead.loan.nextDueDate().format(dateFormatter)}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .shiftlyCard(ShiftlyShapes.Card)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onSelectLoan(lead)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = headline,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subline,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 12.sp
                ).tabular(),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = PhosphorIcons.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
internal fun InstallmentLoanSummaryCard(
    entry: InstallmentLoanWithPayments,
    currencySymbol: String,
    balancesHidden: Boolean,
    today: LocalDate,
    onClick: () -> Unit,
    onPayClick: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val loan = entry.loan
    val isCompleted = entry.actualIsCompleted
    val remaining = entry.actualRemainingBalance
    val status = if (isCompleted) LoanDueStatus.COMPLETED else loan.dueStatus(today)
    val monthsLeft = loan.remainingMonths
    val barColor = when (status) {
        LoanDueStatus.COMPLETED -> colors.mintBright
        LoanDueStatus.OVERDUE -> colors.coralBright
        LoanDueStatus.DUE_TODAY, LoanDueStatus.DUE_SOON -> colors.iosOrange
        LoanDueStatus.UPCOMING -> colors.azureAccent
    }
    val statusTextColor = when (status) {
        LoanDueStatus.COMPLETED -> colors.mintTextOnSurface
        LoanDueStatus.OVERDUE -> colors.coralTextOnSurface
        LoanDueStatus.DUE_TODAY, LoanDueStatus.DUE_SOON -> colors.iosOrange
        LoanDueStatus.UPCOMING -> colors.textSecondary
    }
    val dividerColor = colors.divider
    val shortDateFormatter = remember { DateTimeFormatter.ofPattern("MMM d") }
    val statusLabel = when (status) {
        LoanDueStatus.COMPLETED -> "Paid off"
        LoanDueStatus.OVERDUE -> "Overdue"
        LoanDueStatus.DUE_TODAY -> "Due today"
        LoanDueStatus.DUE_SOON -> "Due ${loan.nextDueDate().format(shortDateFormatter)}"
        LoanDueStatus.UPCOMING -> "Due ${loan.nextDueDate().format(shortDateFormatter)}"
    }
    val remainingAmountStyle = MaterialTheme.typography.titleLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ).tabular()
    val progressPct = (entry.actualProgressFraction * 100f).roundToInt().coerceIn(0, 100)
    val paidCount = if (isCompleted) loan.termsInMonths else loan.paidMonthsClamped

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyCard(ShiftlyShapes.Card)
            .animateContentSize(
                com.example.shiftly.ui.theme.ShiftlyMotion.sizeSpring(
                    com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    onClick()
                }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Loan name + clean text due status + chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = loan.gadgetName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = statusTextColor,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = PhosphorIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Balance + Monthly pay
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                if (isCompleted) {
                    Text(
                        text = "Fully paid",
                        style = remainingAmountStyle,
                        color = colors.mintTextOnSurface
                    )
                } else if (balancesHidden) {
                    Text(
                        text = "$LOAN_MASKED_AMOUNT left",
                        style = remainingAmountStyle,
                        color = colors.textPrimary
                    )
                } else {
                    val remainingAnnotated = buildAnnotatedString {
                        append(
                            buildHeroCurrencyAnnotatedString(
                                formattedAmount = formatHomeCurrency(currencySymbol, remaining),
                                style = remainingAmountStyle,
                                decimalColor = colors.textMuted
                            )
                        )
                        withStyle(
                            SpanStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textMuted
                            )
                        ) {
                            append(" left")
                        }
                    }
                    Text(
                        text = remainingAnnotated,
                        style = remainingAmountStyle,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    )
                }

                Text(
                    text = "${formatLoanAmount(currencySymbol, loan.monthlyPay, balancesHidden)}/mo",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ).tabular(),
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }

            // Thin progress bar + single compact progress row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShiftlyProgressBar(
                    progress = entry.actualProgressFraction,
                    color = barColor,
                    trackColor = colors.progressTrack,
                    height = 4.dp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$paidCount of ${loan.termsInMonths} paid · $progressPct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textMuted,
                        maxLines = 1
                    )

                    Text(
                        text = if (isCompleted) {
                            "Completed"
                        } else {
                            "$monthsLeft mo${if (monthsLeft == 1) "" else "s"} left"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }
        }

        if (!isCompleted && onPayClick != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 46.dp)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onPayClick()
                    }
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Log payment",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = colors.azureAccent,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun LoanStatusBadge(
    loan: InstallmentLoanEntity,
    isCompleted: Boolean = loan.isCompleted,
    today: LocalDate,
    dateFormatter: DateTimeFormatter
) {
    val colors = ShiftlyColors.current
    val status = if (isCompleted) LoanDueStatus.COMPLETED else loan.dueStatus(today)
    val days = loan.daysUntilNextDue(today)

    val (label, textColor, bgColor) = when (status) {
        LoanDueStatus.COMPLETED -> Triple(
            "Fully paid",
            colors.mintInk,
            colors.mintContainer
        )
        LoanDueStatus.OVERDUE -> Triple(
            "Overdue",
            colors.coralInk,
            colors.coralContainer
        )
        LoanDueStatus.DUE_TODAY -> Triple(
            "Due today",
            colors.iosOrange,
            colors.orangeContainer
        )
        LoanDueStatus.DUE_SOON -> Triple(
            "Due in ${days}d",
            colors.iosOrange,
            colors.orangeContainer
        )
        LoanDueStatus.UPCOMING -> Triple(
            loan.nextDueDate().format(dateFormatter),
            colors.textSecondary,
            colors.inputSurface
        )
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ).tabular(),
            color = textColor,
            maxLines = 1
        )
    }
}

internal data class LoanBreakdownItem(
    val label: String,
    val value: String,
    val valueColor: Color,
    val singleLine: Boolean = false
)

@Composable
internal fun LoanBreakdownCell(
    item: LoanBreakdownItem,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (item.singleLine) 13.sp else 14.sp
            ).tabular(),
            color = item.valueColor,
            maxLines = if (item.singleLine) 1 else 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ActiveLoansScreen(
    repository: ShiftlyRepository,
    currencySymbol: String,
    onBack: () -> Unit,
    onSelectLoan: (InstallmentLoanWithPayments) -> Unit,
    onEditLoan: (InstallmentLoanEntity) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val loans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val balancesHidden by repository.balancesHidden.collectAsStateWithLifecycle(initialValue = false)
    val walletOptions = rememberQuickAddWalletOptions(repository)
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    var showAddLoanSheet by remember { mutableStateOf(false) }
    var payingLoanEntry by remember { mutableStateOf<InstallmentLoanWithPayments?>(null) }
    var loanToDelete by remember { mutableStateOf<InstallmentLoanWithPayments?>(null) }

    val sortedLoans = remember(loans, today) {
        loans.sortedWith(
            compareBy<InstallmentLoanWithPayments> { it.actualIsCompleted }
                .thenBy { it.loan.nextDueDate() }
                .thenByDescending { it.loan.id }
        )
    }
    val attentionLoans = remember(sortedLoans, today) {
        sortedLoans.filter { !it.actualIsCompleted && it.loan.needsDueAttention(today) }
    }
    val activeLoans = remember(sortedLoans) {
        sortedLoans.filter { !it.actualIsCompleted }
    }
    val completedLoans = remember(sortedLoans) {
        sortedLoans.filter { it.actualIsCompleted }
    }
    val totalRemaining = remember(activeLoans) {
        activeLoans.sumOf { it.actualRemainingBalance }
    }
    val totalMonthlyCommitment = remember(activeLoans) {
        activeLoans.sumOf { it.loan.monthlyPay }
    }
    val nextDueLoan = remember(activeLoans) { activeLoans.firstOrNull() }
    val shortDateFormatter = remember { DateTimeFormatter.ofPattern("MMM d") }
    val dividerColor = colors.divider

    val listScrollState = rememberScrollState()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val backdropState = rememberShiftlyFrostedBackdropState()
    val isScrolled by remember(listScrollState) {
        derivedStateOf { listScrollState.value > 0 }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shiftlyFrostedBackdropSource(backdropState)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .verticalScroll(listScrollState)
                    .padding(horizontal = 16.dp)
                    .padding(
                        top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 10.dp,
                        bottom = navBarBottomPadding + ShiftlyFrostedFloatingBarBottomClearance
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Clean flat summary card with section label outside top-left
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total remaining",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (activeLoans.isNotEmpty()) {
                            Text(
                                text = "${activeLoans.size} active",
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val heroStyle = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp,
                            letterSpacing = (-0.6).sp
                        ).tabular()
                        if (balancesHidden) {
                            Text(
                                text = LOAN_MASKED_AMOUNT,
                                style = heroStyle,
                                color = colors.textPrimary
                            )
                        } else {
                            Text(
                                text = buildHeroCurrencyAnnotatedString(
                                    formattedAmount = formatHomeCurrency(currencySymbol, totalRemaining),
                                    style = heroStyle,
                                    decimalColor = colors.textMuted
                                ),
                                style = heroStyle,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Monthly total",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textMuted
                                )
                                Text(
                                    text = "${formatLoanAmount(currencySymbol, totalMonthlyCommitment, balancesHidden)}/mo",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ).tabular(),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(30.dp)
                                    .background(dividerColor)
                            )

                            val nextDueStatus = nextDueLoan?.loan?.dueStatus(today)
                            val nextDueText = when {
                                nextDueLoan == null -> "All clear"
                                nextDueStatus == LoanDueStatus.OVERDUE -> "Overdue"
                                nextDueStatus == LoanDueStatus.DUE_TODAY -> "Today"
                                else -> nextDueLoan.loan.nextDueDate().format(shortDateFormatter)
                            }
                            val nextDueColor = when (nextDueStatus) {
                                null -> colors.mintTextOnSurface
                                LoanDueStatus.OVERDUE -> colors.coralTextOnSurface
                                LoanDueStatus.DUE_TODAY, LoanDueStatus.DUE_SOON -> colors.iosOrange
                                else -> colors.textPrimary
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Next due",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textMuted
                                )
                                Text(
                                    text = nextDueText,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ).tabular(),
                                    color = nextDueColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (attentionLoans.isNotEmpty()) {
                    LoanDueReminderBanner(
                        attentionLoans = attentionLoans,
                        currencySymbol = currencySymbol,
                        balancesHidden = balancesHidden,
                        today = today,
                        dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") },
                        onSelectLoan = onSelectLoan
                    )
                }

                if (sortedLoans.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyCard(ShiftlyShapes.Card)
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.CreditCard,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "No loans yet",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Add a loan to track monthly due dates.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        ShiftlyTopBarActionPill(
                            label = "Add loan",
                            leadingIcon = PhosphorIcons.Add,
                            onClick = { showAddLoanSheet = true }
                        )
                    }
                } else {
                    if (activeLoans.isNotEmpty()) {
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .padding(top = 2.dp)
                                .semantics { heading() }
                        )
                        activeLoans.forEach { entry ->
                            ShiftlySwipeActionRow(
                                shape = ShiftlyShapes.Card,
                                startToEndAction = ShiftlySwipeAction(
                                    imageVector = PhosphorIcons.Edit,
                                    label = "Edit",
                                    backgroundColor = colors.azurePrimary,
                                    onTrigger = { onEditLoan(entry.loan) }
                                ),
                                endToStartAction = ShiftlySwipeAction(
                                    imageVector = PhosphorIcons.Delete,
                                    label = "Delete",
                                    backgroundColor = colors.coralBright,
                                    onTrigger = { loanToDelete = entry }
                                )
                            ) {
                                InstallmentLoanSummaryCard(
                                    entry = entry,
                                    currencySymbol = currencySymbol,
                                    balancesHidden = balancesHidden,
                                    today = today,
                                    onClick = { onSelectLoan(entry) },
                                    onPayClick = { payingLoanEntry = entry }
                                )
                            }
                        }
                    }

                    if (completedLoans.isNotEmpty()) {
                        var isCompletedExpanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
                        val reduceMotionCompleted = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                        com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader(
                            title = "Completed",
                            countLabel = "${completedLoans.size}",
                            expanded = isCompletedExpanded,
                            onToggle = { isCompletedExpanded = !isCompletedExpanded },
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        AnimatedVisibility(
                            visible = isCompletedExpanded,
                            enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionCompleted),
                            exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionCompleted)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                completedLoans.forEach { entry ->
                                    ShiftlySwipeActionRow(
                                        shape = ShiftlyShapes.Card,
                                        startToEndAction = ShiftlySwipeAction(
                                            imageVector = PhosphorIcons.Edit,
                                            label = "Edit",
                                            backgroundColor = colors.azurePrimary,
                                            onTrigger = { onEditLoan(entry.loan) }
                                        ),
                                        endToStartAction = ShiftlySwipeAction(
                                            imageVector = PhosphorIcons.Delete,
                                            label = "Delete",
                                            backgroundColor = colors.coralBright,
                                            onTrigger = { loanToDelete = entry }
                                        )
                                    ) {
                                        InstallmentLoanSummaryCard(
                                            entry = entry,
                                            currencySymbol = currencySymbol,
                                            balancesHidden = balancesHidden,
                                            today = today,
                                            onClick = { onSelectLoan(entry) },
                                            onPayClick = { payingLoanEntry = entry }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Frosted glass top bar
        ShiftlyFrostedSubScreenTopBar(
            title = "Active loans",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Borderless frosted glass floating bottom nav bar for + Add Loan
        ShiftlyFrostedFloatingAddBar(
            label = "Add Loan",
            onClick = { showAddLoanSheet = true },
            backdropState = backdropState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showAddLoanSheet) {
        AddEditInstallmentLoanSheet(
            currencySymbol = currencySymbol,
            editingLoan = null,
            onDismiss = { showAddLoanSheet = false },
            onSave = { savedLoan ->
                scope.launch {
                    repository.addOrUpdateInstallmentLoan(savedLoan)
                }
                showAddLoanSheet = false
                onShowMessage("Loan contract saved")
            }
        )
    }

    payingLoanEntry?.let { entry ->
        val loan = entry.loan
        val remaining = entry.actualRemainingBalance
        val suggestedAmount = minOf(loan.monthlyPay, remaining).takeIf { it > 0.0 } ?: loan.monthlyPay
        val defaultWallet = walletOptions.firstOrNull()?.key ?: "Cash In Hand"
        LoanPaymentEditorBottomSheet(
            title = "Log payment",
            actionLabel = "Log payment",
            currencySymbol = currencySymbol,
            initialAmount = suggestedAmount,
            initialDateTimeMillis = System.currentTimeMillis(),
            walletOptions = walletOptions,
            initialWalletName = defaultWallet,
            loanName = loan.gadgetName,
            monthlyAmount = loan.monthlyPay,
            remainingBalance = remaining,
            onAddWallet = {},
            onDismiss = { payingLoanEntry = null },
            onSave = { amountPaid, datePaidMillis, walletName ->
                payingLoanEntry = null
                scope.launch {
                    val saved = repository.recordLoanPayment(loan.id, amountPaid, datePaidMillis, walletName)
                    if (saved) {
                        onShowMessage("Paid ${formatHomeCurrency(currencySymbol, amountPaid)} for ${loan.gadgetName}")
                    }
                }
            }
        )
    }

    loanToDelete?.let { entry ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete loan contract?",
            message = "This will delete ${entry.loan.gadgetName} and all payment history.",
            confirmLabel = "Delete loan",
            confirmButtonColor = colors.coralBright,
            onConfirm = {
                scope.launch {
                    repository.deleteInstallmentLoan(entry.loan)
                }
                loanToDelete = null
                onShowMessage("Loan contract deleted")
            },
            onDismiss = { loanToDelete = null }
        )
    }
}

@Composable
internal fun LoanPaymentRowItem(
    payment: LoanPaymentEntity,
    currencySymbol: String,
    balancesHidden: Boolean,
    dateFormatter: DateTimeFormatter,
    timeFormatter: DateTimeFormatter,
    zone: ZoneId,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val paidZoned = remember(payment.datePaidMillis, zone) {
        Instant.ofEpochMilli(payment.datePaidMillis).atZone(zone)
    }
    val walletLabel = payment.walletName.trim().ifBlank { "Cash In Hand" }

    ShiftlySwipeActionRow(
        shape = RoundedCornerShape(18.dp),
        startToEndAction = ShiftlySwipeAction(
            imageVector = PhosphorIcons.Edit,
            label = "Edit",
            backgroundColor = colors.azurePrimary,
            onTrigger = onEdit
        ),
        endToStartAction = ShiftlySwipeAction(
            imageVector = PhosphorIcons.Delete,
            label = "Delete",
            backgroundColor = colors.coralBright,
            onTrigger = onDelete
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.card, RoundedCornerShape(18.dp))
                .shiftlyCardDepthOutline(RoundedCornerShape(18.dp))
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    onEdit()
                }
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatLoanAmount(currencySymbol, payment.amountPaid, balancesHidden),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ).tabular(),
                        color = colors.mintInk
                    )
                    Text(
                        text = walletLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${paidZoned.format(dateFormatter)} · ${paidZoned.format(timeFormatter)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 12.sp
                    ).tabular(),
                    color = colors.textSecondary
                )
            }
            IconButton(
                onClick = {
                    haptics.lightTick()
                    onDelete()
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Delete,
                    contentDescription = "Delete payment",
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

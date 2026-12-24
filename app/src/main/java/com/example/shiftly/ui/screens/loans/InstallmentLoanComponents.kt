package com.example.shiftly.ui.screens.loans

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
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

private const val LOAN_MASKED_AMOUNT = "•••••"

private fun formatLoanAmount(symbol: String, amount: Double, hidden: Boolean = false): String {
    return if (hidden) LOAN_MASKED_AMOUNT else formatHomeCurrency(symbol, amount)
}

private fun formatLoanPercent(value: Double): String {
    val safe = if (value.isFinite() && value >= 0.0) value else 0.0
    val truncated = BigDecimal.valueOf(safe).setScale(2, RoundingMode.DOWN).stripTrailingZeros()
    val pattern = when {
        truncated.scale() <= 0 -> "#,##0"
        truncated.scale() == 1 -> "#,##0.0"
        else -> "#,##0.00"
    }
    return DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(truncated)
}

private fun formatLoanEditable(value: Double): String {
    if (!value.isFinite() || value <= 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN).stripTrailingZeros()
    return truncated.toPlainString()
}

@Composable
private fun LoanDueReminderBanner(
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
private fun InstallmentLoanSummaryCard(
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
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            onPayClick()
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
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

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(20.dp)
                        .background(dividerColor)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            onClick()
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Details",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = colors.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LoanStatusBadge(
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

private data class LoanBreakdownItem(
    val label: String,
    val value: String,
    val valueColor: Color,
    val singleLine: Boolean = false
)

@Composable
private fun LoanBreakdownCell(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanPaymentEditorBottomSheet(
    title: String,
    actionLabel: String = "Log payment",
    currencySymbol: String,
    initialAmount: Double,
    initialDateTimeMillis: Long,
    walletOptions: List<QuickAddWalletOption>,
    initialWalletName: String,
    loanName: String? = null,
    monthlyAmount: Double? = null,
    remainingBalance: Double? = null,
    onAddWallet: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (amountPaid: Double, datePaidMillis: Long, walletName: String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }
    val yesterday = remember(today) { today.minusDays(1) }
    val initialZoned = remember(initialDateTimeMillis) {
        Instant.ofEpochMilli(initialDateTimeMillis).atZone(zone)
    }

    var amountText by remember(initialAmount) {
        mutableStateOf(formatLoanEditable(initialAmount))
    }
    var selectedDate by remember { mutableStateOf(initialZoned.toLocalDate()) }
    var selectedWalletKey by remember(initialWalletName, walletOptions) {
        val matched = walletOptions.firstOrNull {
            it.key.equals(initialWalletName, ignoreCase = true) ||
                it.displayName.equals(initialWalletName, ignoreCase = true)
        }
        mutableStateOf(matched?.key ?: walletOptions.firstOrNull()?.key ?: "Cash In Hand")
    }
    val selectedWalletOption = remember(walletOptions, selectedWalletKey) {
        walletOptions.firstOrNull { it.key.equals(selectedWalletKey, ignoreCase = true) } ?: walletOptions.firstOrNull()
    }
    val preservedTime = remember(initialDateTimeMillis) { initialZoned.toLocalTime() }

    var showDatePicker by remember { mutableStateOf(false) }
    var showWalletPicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull()?.takeIf { it.isFinite() } }
    val isAmountValid = parsedAmount != null && parsedAmount > 0.0

    val heroStyle = MaterialTheme.typography.displaySmall.copy(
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
        verticalSpacing = 12.dp
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                if (!loanName.isNullOrBlank()) {
                    Text(
                        text = loanName,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Hero Amount Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .background(colors.inputSurface, ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Payment amount",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondary
                )
                if (remainingBalance != null && remainingBalance > 0.004) {
                    Text(
                        text = "${formatHomeCurrency(cleanSymbol, remainingBalance)} left",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cleanSymbol,
                    style = heroStyle.copy(
                        color = if (amountText.isEmpty()) colors.textMuted else colors.textPrimary
                    )
                )
                Spacer(modifier = Modifier.width(3.dp))
                BasicTextField(
                    value = amountText,
                    onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                    singleLine = true,
                    textStyle = heroStyle,
                    cursorBrush = SolidColor(colors.azureAccent),
                    visualTransformation = ShiftlyThousandsVisualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (amountText.isEmpty()) {
                                Text(
                                    text = "0",
                                    style = heroStyle.copy(color = colors.textMuted),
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
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { amountText = "" },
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

        // 1-tap quick-fill amount chips (Monthly / Full)
        val hasQuickAmounts = (monthlyAmount != null && monthlyAmount > 0.004) ||
            (remainingBalance != null && remainingBalance > 0.004)
        if (hasQuickAmounts) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (monthlyAmount != null && monthlyAmount > 0.004) {
                    val effectiveMonthly = remainingBalance?.let { minOf(monthlyAmount, it) } ?: monthlyAmount
                    val isSelected = parsedAmount != null && kotlin.math.abs(parsedAmount - effectiveMonthly) < 0.01
                    LoanQuickPill(
                        label = "Monthly · ${formatHomeCurrency(cleanSymbol, effectiveMonthly)}",
                        selected = isSelected,
                        onClick = {
                            haptics.lightTick()
                            amountText = formatLoanEditable(effectiveMonthly)
                        }
                    )
                }
                if (remainingBalance != null && remainingBalance > 0.004 &&
                    (monthlyAmount == null || remainingBalance > monthlyAmount + 0.01)
                ) {
                    val isSelected = parsedAmount != null && kotlin.math.abs(parsedAmount - remainingBalance) < 0.01
                    LoanQuickPill(
                        label = "Full · ${formatHomeCurrency(cleanSymbol, remainingBalance)}",
                        selected = isSelected,
                        onClick = {
                            haptics.lightTick()
                            amountText = formatLoanEditable(remainingBalance)
                        }
                    )
                }
            }
        }

        // Clean grouped Date + Wallet card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .background(colors.inputSurface, ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
        ) {
            val dateLabel = when (selectedDate) {
                today -> "Today"
                yesterday -> "Yesterday"
                else -> selectedDate.format(shortDateFormatter)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        showDatePicker = true
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.CalendarToday,
                        contentDescription = null,
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Date",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = colors.textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = colors.textPrimary
                    )
                    Icon(
                        imageVector = PhosphorIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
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
                    .defaultMinSize(minHeight = 56.dp)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        showWalletPicker = true
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.AccountBalanceWallet,
                        contentDescription = null,
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Wallet",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = colors.textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = selectedWalletOption?.displayName ?: selectedWalletKey,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        selectedWalletOption?.let { w ->
                            Text(
                                text = formatHomeCurrency(cleanSymbol, w.balance),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 11.sp
                                ).tabular(),
                                color = colors.textMuted
                            )
                        }
                    }
                    Icon(
                        imageVector = PhosphorIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        val ctaText = parsedAmount?.takeIf { isAmountValid }?.let {
            if (actionLabel.startsWith("Update", ignoreCase = true)) {
                "Update · ${formatHomeCurrency(cleanSymbol, it)}"
            } else {
                "Pay ${formatHomeCurrency(cleanSymbol, it)}"
            }
        } ?: actionLabel

        ShiftlyBlueSaveButton(
            text = ctaText,
            enabled = isAmountValid,
            onClick = {
                val amount = parsedAmount ?: return@ShiftlyBlueSaveButton
                haptics.confirm()
                val newZoned = ZonedDateTime.of(selectedDate, preservedTime, zone)
                onSave(
                    amount,
                    newZoned.toInstant().toEpochMilli(),
                    selectedWalletOption?.key ?: selectedWalletKey
                )
            }
        )
    }

    if (showDatePicker) {
        ShiftlyDatePickerDialog(
            title = "Select date",
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { pickedDate ->
                selectedDate = pickedDate
                showDatePicker = false
            }
        )
    }

    if (showWalletPicker) {
        QuickAddWalletPickerSheet(
            wallets = walletOptions,
            selectedWalletKey = selectedWalletOption?.key ?: selectedWalletKey,
            currencySymbol = cleanSymbol,
            enteredAmount = parsedAmount ?: 0.0,
            onSelect = { option ->
                selectedWalletKey = option.key
                showWalletPicker = false
            },
            onAddWallet = {
                showWalletPicker = false
                onDismiss()
                onAddWallet()
            },
            onDismiss = { showWalletPicker = false }
        )
    }
}

@Composable
private fun LoanQuickPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(ShiftlyShapes.Chip)
            .background(
                if (selected) colors.azurePrimary else colors.inputSurface,
                ShiftlyShapes.Chip
            )
            .then(
                if (!selected) {
                    Modifier.shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                } else {
                    Modifier
                }
            )
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp
            ).tabular(),
            color = if (selected) colors.onAccent else colors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
fun AddEditInstallmentLoanSheet(
    currencySymbol: String,
    editingLoan: InstallmentLoanEntity? = null,
    editingLoanPayments: List<LoanPaymentEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (InstallmentLoanEntity) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val scrollState = rememberScrollState()
    val showTopFade by remember(scrollState) {
        derivedStateOf { scrollState.value > 0 }
    }
    val topFadeAlpha by animateFloatAsState(
        targetValue = if (showTopFade) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "addLoanTopFadeAlpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val view = LocalView.current
        val isDark = colors.isDark
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setDimAmount(0f)
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .shiftlyScreenEntrance()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                ShiftlySubScreenTopBar(
                    title = if (editingLoan == null) "Add loan" else "Edit loan",
                    onBack = {
                        haptics.lightTick()
                        onDismiss()
                    }
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LoanEditorFormContent(
                        currencySymbol = currencySymbol,
                        editingLoan = editingLoan,
                        editingLoanPayments = editingLoanPayments,
                        saveButtonText = if (editingLoan == null) "Add loan" else "Save changes",
                        onSave = onSave,
                        scrollState = scrollState
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(20.dp)
                            .graphicsLayer { alpha = topFadeAlpha }
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(colors.background, Color.Transparent)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun EditLoanScreen(
    loanId: Long,
    repository: ShiftlyRepository,
    currencySymbol: String,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val loans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val entry = remember(loans, loanId) { loans.firstOrNull { it.loan.id == loanId } }
    val scope = rememberCoroutineScope()
    val colors = ShiftlyColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Edit loan",
            onBack = onBack
        )

        if (entry == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Loan not found", color = colors.textSecondary)
            }
        } else {
            val editScrollState = rememberScrollState()
            val showTopFade by remember(editScrollState) {
                derivedStateOf { editScrollState.value > 0 }
            }
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
                label = "editLoanTopFadeAlpha"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LoanEditorFormContent(
                    currencySymbol = currencySymbol,
                    editingLoan = entry.loan,
                    editingLoanPayments = entry.payments,
                    saveButtonText = "Save changes",
                    onSave = { savedLoan ->
                        scope.launch {
                            repository.addOrUpdateInstallmentLoan(savedLoan)
                        }
                        onShowMessage("Loan contract updated")
                        onBack()
                    },
                    scrollState = editScrollState
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(20.dp)
                        .graphicsLayer { alpha = topFadeAlpha }
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(colors.background, Color.Transparent)
                            )
                        )
                )
            }
        }
    }
}

private val LOAN_QUICK_TERMS = listOf(3, 6, 12, 18, 24)

@Composable
private fun LoanEditorFormContent(
    currencySymbol: String,
    editingLoan: InstallmentLoanEntity?,
    editingLoanPayments: List<LoanPaymentEntity>,
    saveButtonText: String,
    onSave: (InstallmentLoanEntity) -> Unit,
    scrollState: ScrollState = rememberScrollState()
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    val today = remember { LocalDate.now() }
    var gadgetName by remember(editingLoan) { mutableStateOf(editingLoan?.gadgetName.orEmpty()) }
    var totalPriceText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.cashPrice?.let { formatLoanEditable(it) }.orEmpty()
        )
    }
    var downpaymentText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.downpayment?.let { formatLoanEditable(it) }.orEmpty()
        )
    }
    var monthlyInstallmentText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.let { formatLoanEditable(it.monthlyPay) }.orEmpty()
        )
    }
    var termsText by remember(editingLoan) {
        mutableStateOf(editingLoan?.termsInMonths?.toString() ?: "12")
    }
    var noteText by remember(editingLoan) {
        mutableStateOf(editingLoan?.note.orEmpty())
    }
    var showNoteField by remember(editingLoan) {
        mutableStateOf(!editingLoan?.note.isNullOrBlank())
    }
    var startDate by remember(editingLoan) {
        mutableStateOf(editingLoan?.startDate ?: today)
    }
    var dueDayOfMonth by remember(editingLoan) {
        mutableStateOf((editingLoan?.monthlyDueDay ?: today.dayOfMonth).coerceIn(1, 31))
    }
    var dueDayEditedManually by remember(editingLoan) { mutableStateOf(editingLoan != null) }
    val firstDueDate = remember(editingLoan, startDate, dueDayOfMonth) {
        if (editingLoan != null &&
            startDate == editingLoan.startDate &&
            dueDayOfMonth == editingLoan.monthlyDueDay
        ) {
            editingLoan.firstDueDate
        } else {
            val nextMonth = startDate.plusMonths(1)
            nextMonth.withDayOfMonth(dueDayOfMonth.coerceIn(1, nextMonth.lengthOfMonth()))
        }
    }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showDueDatePicker by remember { mutableStateOf(false) }

    val parsedTotalPrice = remember(totalPriceText) {
        (totalPriceText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    }
    val parsedDownpayment = remember(downpaymentText) {
        (downpaymentText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    }
    val parsedMonthlyInstallment = remember(monthlyInstallmentText) {
        (monthlyInstallmentText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    }
    val parsedTerms = remember(termsText) {
        (termsText.toIntOrNull() ?: 0).coerceAtLeast(0)
    }

    val principal = remember(parsedTotalPrice, parsedDownpayment) {
        (parsedTotalPrice - parsedDownpayment).coerceAtLeast(0.0)
    }
    val zeroInterestMonthly = remember(principal, parsedTerms) {
        if (principal > 0.0 && parsedTerms > 0) {
            BigDecimal.valueOf(principal / parsedTerms.toDouble())
                .setScale(2, RoundingMode.HALF_UP)
                .toDouble()
        } else {
            0.0
        }
    }
    val totalPayable = remember(parsedMonthlyInstallment, parsedTerms) {
        parsedMonthlyInstallment * parsedTerms
    }
    val totalInterest = remember(totalPayable, principal) {
        (totalPayable - principal).coerceAtLeast(0.0)
    }
    val totalRatePercent = remember(principal, totalInterest) {
        if (principal > 0.0) (totalInterest / principal) * 100.0 else 0.0
    }
    val monthlyRatePercent = remember(totalRatePercent, parsedTerms) {
        if (parsedTerms > 0) totalRatePercent / parsedTerms else 0.0
    }
    val finalPrice = remember(totalPayable, principal, parsedMonthlyInstallment) {
        if (parsedMonthlyInstallment > 0.0 && parsedTerms > 0) totalPayable else principal
    }
    val totalPaid = remember(editingLoan, editingLoanPayments, parsedMonthlyInstallment, parsedTerms) {
        when {
            editingLoan == null -> 0.0
            editingLoanPayments.isNotEmpty() -> editingLoanPayments.sumOf { it.amountPaid.coerceAtLeast(0.0) }
            else -> parsedMonthlyInstallment * editingLoan.paidMonths.coerceIn(0, parsedTerms)
        }
    }
    val remainingBalance = remember(finalPrice, totalPaid) {
        (finalPrice - totalPaid).coerceAtLeast(0.0)
    }

    val isValid = gadgetName.trim().isNotEmpty() &&
        parsedTotalPrice > parsedDownpayment &&
        parsedMonthlyInstallment > 0.0 &&
        parsedTerms > 0

    val previewLoan = remember(
        editingLoan,
        gadgetName,
        parsedTotalPrice,
        parsedDownpayment,
        parsedMonthlyInstallment,
        parsedTerms,
        startDate,
        firstDueDate,
        monthlyRatePercent,
        noteText
    ) {
        InstallmentLoanEntity(
            id = editingLoan?.id ?: 0L,
            gadgetName = gadgetName.trim().ifEmpty { "Loan" },
            cashPrice = parsedTotalPrice,
            downpayment = parsedDownpayment,
            installmentPerMonth = parsedMonthlyInstallment,
            termsInMonths = parsedTerms.coerceAtLeast(1),
            paidMonths = (editingLoan?.paidMonths ?: 0).coerceIn(0, parsedTerms.coerceAtLeast(1)),
            startDateMillis = startDate.toUtcMillis(),
            monthlyDueDay = dueDayOfMonth.coerceIn(1, 31),
            firstDueDateMillis = firstDueDate.toUtcMillis(),
            interestRatePercent = monthlyRatePercent,
            isMonthlyInterestRate = true,
            note = noteText.trim()
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Group 1: Loan item + Total price & Down payment
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shiftlyCard(ShiftlyShapes.Card)
            ) {
                LoanFlatInputRow(
                    label = "Item or loan name",
                    value = gadgetName,
                    onValueChange = { gadgetName = it },
                    placeholder = "e.g. Laptop, Phone, Appliance",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    trailingContent = if (gadgetName.isNotEmpty()) {
                        {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { gadgetName = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear name",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    } else {
                        null
                    }
                )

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
                    LoanFlatInputRow(
                        label = "Total price",
                        value = totalPriceText,
                        onValueChange = {
                            totalPriceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2)
                        },
                        placeholder = "0",
                        prefix = cleanSymbol,
                        tabularNumbers = true,
                        visualTransformation = ShiftlyThousandsVisualTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(44.dp)
                            .background(dividerColor)
                    )

                    LoanFlatInputRow(
                        label = "Down payment",
                        value = downpaymentText,
                        onValueChange = {
                            downpaymentText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2)
                        },
                        placeholder = "0",
                        prefix = cleanSymbol,
                        tabularNumbers = true,
                        visualTransformation = ShiftlyThousandsVisualTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Group 2: Payment plan (Monthly installment + 1-tap 0% autofill + Quick term chips)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shiftlyCard(ShiftlyShapes.Card)
            ) {
                val showZeroInterestFill = zeroInterestMonthly > 0.004 &&
                    kotlin.math.abs(parsedMonthlyInstallment - zeroInterestMonthly) > 0.01
                val heroMonthlyStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    letterSpacing = (-0.4).sp,
                    fontFeatureSettings = "tnum",
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    color = colors.textPrimary
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Monthly installment",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )

                        if (showZeroInterestFill) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.navActivePillFill, CircleShape)
                                    .shiftlyCardDepthOutline(CircleShape, ShiftlyOutlineVariant.INPUT)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        monthlyInstallmentText = formatLoanEditable(zeroInterestMonthly)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "0% · ${formatHomeCurrency(cleanSymbol, zeroInterestMonthly)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ).tabular(),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cleanSymbol,
                            style = heroMonthlyStyle.copy(
                                color = if (monthlyInstallmentText.isEmpty()) colors.textMuted else colors.textPrimary
                            )
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        BasicTextField(
                            value = monthlyInstallmentText,
                            onValueChange = {
                                monthlyInstallmentText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2)
                            },
                            singleLine = true,
                            textStyle = heroMonthlyStyle,
                            cursorBrush = SolidColor(colors.azureAccent),
                            visualTransformation = ShiftlyThousandsVisualTransformation,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (monthlyInstallmentText.isEmpty()) {
                                        Text(
                                            text = "0",
                                            style = heroMonthlyStyle.copy(color = colors.textMuted),
                                            maxLines = 1
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (monthlyInstallmentText.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { monthlyInstallmentText = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear monthly installment",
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

                // Terms selector: 1-tap preset chips + custom inline months input
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Terms",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(ShiftlyShapes.Chip)
                                .background(colors.inputSurface, ShiftlyShapes.Chip)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            BasicTextField(
                                value = termsText,
                                onValueChange = { termsText = it.filter { ch -> ch.isDigit() }.take(3) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                cursorBrush = SolidColor(colors.azureAccent),
                                textStyle = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.End,
                                    fontFeatureSettings = "tnum",
                                    color = colors.textPrimary
                                ),
                                modifier = Modifier.width(34.dp)
                            )
                            Text(
                                text = "mos",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LOAN_QUICK_TERMS.forEach { months ->
                            val isSelected = parsedTerms == months
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 52.dp, minHeight = 36.dp)
                                    .clip(ShiftlyShapes.Chip)
                                    .background(
                                        if (isSelected) colors.azurePrimary else colors.inputSurface,
                                        ShiftlyShapes.Chip
                                    )
                                    .then(
                                        if (!isSelected) {
                                            Modifier.shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .shiftlyPressClickable(role = Role.RadioButton) {
                                        haptics.lightTick()
                                        termsText = months.toString()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${months}m",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = if (isSelected) colors.onAccent else colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Group 3: Schedule (Start date + Due day)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shiftlyCard(ShiftlyShapes.Card),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LoanFlatSelectorCell(
                    label = "Start date",
                    value = startDate.format(dateFormatter),
                    onClick = {
                        haptics.lightTick()
                        showStartDatePicker = true
                    },
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(44.dp)
                        .background(dividerColor)
                )

                LoanFlatSelectorCell(
                    label = "Due day",
                    value = formatOrdinalDayOfMonth(dueDayOfMonth),
                    onClick = {
                        haptics.lightTick()
                        showDueDatePicker = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Live Summary Card (auto-appears when pricing & terms are valid)
            AnimatedVisibility(
                visible = parsedTotalPrice > parsedDownpayment && parsedMonthlyInstallment > 0.0 && parsedTerms > 0,
                enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
            ) {
                val hasInterest = totalInterest > 0.005
                val showRemainingBalance = editingLoan != null || parsedDownpayment > 0.0
                val interestSummary = if (hasInterest) {
                    "${formatHomeCurrency(cleanSymbol, totalInterest)} · ${formatLoanPercent(monthlyRatePercent)}%/mo"
                } else {
                    "0% interest"
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shiftlyCard(ShiftlyShapes.Card)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Total payable",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textSecondary
                            )
                            Text(
                                text = formatHomeCurrency(cleanSymbol, totalPayable),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ).tabular(),
                                color = colors.textPrimary
                            )
                        }
                        Text(
                            text = "Ends ${previewLoan.contractEndDate().format(dateFormatter)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textMuted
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
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Interest",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 12.sp
                                ),
                                color = colors.textMuted
                            )
                            Text(
                                text = interestSummary,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ).tabular(),
                                color = if (hasInterest) colors.iosOrange else colors.mintTextOnSurface,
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

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (showRemainingBalance) "Remaining" else "Principal",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 12.sp
                                ),
                                color = colors.textMuted
                            )
                            Text(
                                text = formatHomeCurrency(
                                    cleanSymbol,
                                    if (showRemainingBalance) remainingBalance else principal
                                ),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ).tabular(),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Optional Note toggle & clean flat note field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Control)
                    .background(colors.card, ShiftlyShapes.Control)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        showNoteField = !showNoteField
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showNoteField) {
                        "Hide note"
                    } else if (noteText.isNotBlank()) {
                        "Note added"
                    } else {
                        "+ Add note (optional)"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = if (noteText.isNotBlank() && !showNoteField) colors.azureAccent else colors.textSecondary
                )
                Icon(
                    imageVector = PhosphorIcons.ArrowDown,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = if (showNoteField) 180f else 0f }
                )
            }

            AnimatedVisibility(
                visible = showNoteField,
                enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
            ) {
                LoanMultilineNoteField(
                    label = "Note",
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = "Account number, reference ID, or lender..."
                )
            }
        }

        // Pinned Save Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (parsedTotalPrice > 0.0 && parsedDownpayment >= parsedTotalPrice) {
                    Text(
                        text = "Total price must be higher than down payment.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.coralTextOnSurface,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                val ctaLabel = if (isValid) {
                    "$saveButtonText · ${formatHomeCurrency(cleanSymbol, parsedMonthlyInstallment)}/mo"
                } else {
                    saveButtonText
                }
                ShiftlyBlueSaveButton(
                    text = ctaLabel,
                    enabled = isValid,
                    onClick = {
                        if (isValid) {
                            haptics.confirm()
                            onSave(previewLoan)
                        }
                    }
                )
            }
        }
    }

    if (showStartDatePicker) {
        ShiftlyDatePickerDialog(
            title = "Start date",
            initialDate = startDate,
            onDismiss = { showStartDatePicker = false },
            onConfirm = { picked ->
                startDate = picked
                if (!dueDayEditedManually) {
                    dueDayOfMonth = picked.dayOfMonth
                }
                showStartDatePicker = false
            }
        )
    }

    if (showDueDatePicker) {
        LoanDueDayPickerDialog(
            selectedDay = dueDayOfMonth,
            onDismiss = { showDueDatePicker = false },
            onSelectDay = { day ->
                dueDayOfMonth = day
                dueDayEditedManually = true
                showDueDatePicker = false
            }
        )
    }
}

@Composable
private fun LoanFlatInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    tabularNumbers: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val inputStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = if (tabularNumbers) "tnum" else null,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = if (trailingContent != null) 8.dp else 16.dp,
                top = 12.dp,
                bottom = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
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

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!prefix.isNullOrEmpty()) {
                    Text(
                        text = prefix,
                        style = inputStyle.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (value.isEmpty()) colors.textMuted else colors.textPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = inputStyle.copy(
                                fontWeight = FontWeight.Normal,
                                color = colors.textMuted
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = inputStyle,
                        cursorBrush = SolidColor(colors.azureAccent),
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (trailingContent != null) {
            trailingContent()
        }
    }
}

@Composable
private fun LoanFlatSelectorCell(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 62.dp)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = colors.textSecondary,
            maxLines = 1
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = PhosphorIcons.CalendarToday,
                contentDescription = null,
                tint = colors.iconNeutral,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ).tabular(),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Active loans",
            onBack = onBack,
            trailing = {
                ShiftlyTopBarActionPill(
                    label = "Add",
                    leadingIcon = PhosphorIcons.Add,
                    onClick = { showAddLoanSheet = true }
                )
            }
        )

        val listScrollState = rememberScrollState()
        val showTopFade by remember(listScrollState) {
            derivedStateOf { listScrollState.value > 0 }
        }
        val topFadeAlpha by animateFloatAsState(
            targetValue = if (showTopFade) 1f else 0f,
            animationSpec = tween(durationMillis = 160),
            label = "activeLoansTopFadeAlpha"
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .verticalScroll(listScrollState)
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 36.dp),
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
                            text = "No active loans yet",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Track gadgets, installments, and monthly due dates in one place.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        ShiftlyBlueSaveButton(
                            text = "Add loan",
                            onClick = {
                                haptics.lightTick()
                                showAddLoanSheet = true
                            }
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
                        Text(
                            text = "Completed · ${completedLoans.size}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .padding(top = 6.dp)
                                .semantics { heading() }
                        )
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

            // Sticky header black fade (only visible when scrolled)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(22.dp)
                    .graphicsLayer { alpha = topFadeAlpha }
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.background, Color.Transparent)
                        )
                    )
            )
        }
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
private fun LoanPaymentRowItem(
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
        shape = RoundedCornerShape(14.dp),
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
                .clip(RoundedCornerShape(14.dp))
                .background(colors.card, RoundedCornerShape(14.dp))
                .shiftlyCardDepthOutline(RoundedCornerShape(14.dp))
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

@Composable
fun LoanDetailScreen(
    loanId: Long,
    repository: ShiftlyRepository,
    currencySymbol: String,
    onBack: () -> Unit,
    onEditLoan: (InstallmentLoanEntity) -> Unit = {},
    onOpenWallets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) }
) {
    val loans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val balancesHidden by repository.balancesHidden.collectAsStateWithLifecycle(initialValue = false)
    val walletOptions = rememberQuickAddWalletOptions(repository)
    val entry = remember(loans, loanId) { loans.firstOrNull { it.loan.id == loanId } }
    val activeLoans = remember(loans) { loans.filter { !it.actualIsCompleted && it.actualRemainingBalance > 0.009 } }
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    var loanToDelete by remember { mutableStateOf<InstallmentLoanEntity?>(null) }
    var showPayLoanSheet by remember { mutableStateOf(false) }
    var showPayoffSimulator by remember { mutableStateOf(false) }
    var paymentToEdit by remember { mutableStateOf<LoanPaymentEntity?>(null) }
    var paymentToDelete by remember { mutableStateOf<LoanPaymentEntity?>(null) }

    if (entry == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background),
            contentAlignment = Alignment.Center
        ) {
            Text("Loan not found", color = colors.textSecondary)
        }
        return
    }

    val loan = entry.loan
    val isCompleted = entry.actualIsCompleted
    val remaining = entry.actualRemainingBalance
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = loan.gadgetName,
            onBack = onBack,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onEditLoan(loan)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.Edit,
                            contentDescription = "Edit loan",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            loanToDelete = loan
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.Delete,
                            contentDescription = "Delete loan",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        val detailScrollState = rememberScrollState()
        val showTopFade by remember(detailScrollState) {
            derivedStateOf { detailScrollState.value > 0 }
        }
        val topFadeAlpha by animateFloatAsState(
            targetValue = if (showTopFade) 1f else 0f,
            animationSpec = tween(durationMillis = 160),
            label = "loanDetailTopFadeAlpha"
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .verticalScroll(detailScrollState)
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero card (Remaining + Next due + Progress bar)
                Surface(
                    shape = ShiftlyShapes.Card,
                    color = colors.card,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShiftlyShapes.Card)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isCompleted) "Status" else "Remaining",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textMuted
                            )
                            Text(
                                text = if (isCompleted) "Completed" else "Next due",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.textMuted
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val heroStyle = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp
                            ).tabular()
                            val heroColor = if (isCompleted) colors.mintInk else colors.textPrimary
                            if (balancesHidden) {
                                Text(
                                    text = LOAN_MASKED_AMOUNT,
                                    style = heroStyle,
                                    color = heroColor
                                )
                            } else {
                                Text(
                                    text = buildHeroCurrencyAnnotatedString(
                                        formattedAmount = formatHomeCurrency(currencySymbol, remaining),
                                        style = heroStyle,
                                        decimalColor = if (isCompleted) colors.mintInk.copy(alpha = 0.62f) else colors.textMuted
                                    ),
                                    style = heroStyle,
                                    color = heroColor
                                )
                            }
                            LoanStatusBadge(
                                loan = loan,
                                isCompleted = isCompleted,
                                today = today,
                                dateFormatter = dateFormatter
                            )
                        }

                        ShiftlyProgressBar(
                            progress = entry.actualProgressFraction,
                            color = if (isCompleted) colors.mintInk else colors.azureAccent,
                            trackColor = colors.progressTrack,
                            height = 6.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${loan.paidMonthsClamped} of ${loan.termsInMonths} months paid",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ).tabular(),
                                color = colors.textSecondary
                            )
                            Text(
                                text = if (isCompleted) {
                                    "Ended ${loan.contractEndDate().format(dateFormatter)}"
                                } else {
                                    "Ends ${loan.contractEndDate().format(dateFormatter)}"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = GoogleSansFontFamily).tabular(),
                                color = colors.textMuted
                            )
                        }
                    }
                }

                // Side-by-side Pay loan & Payoff simulator so Payment history sits higher
                if (!isCompleted) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                haptics.lightTick()
                                showPayLoanSheet = true
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.azurePrimary,
                                contentColor = colors.onAccent
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = "Pay loan",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                haptics.lightTick()
                                showPayoffSimulator = true
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.card,
                                contentColor = colors.azureAccent
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .shiftlyCardDepthOutline(CircleShape)
                        ) {
                            Text(
                                text = "Payoff simulator",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Financial breakdown (no duplicate End of contract, single-line Interest rate)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Financial breakdown",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Surface(
                        shape = ShiftlyShapes.Card,
                        color = colors.card,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ShiftlyShapes.Card)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Card)
                    ) {
                        val breakdownItems = remember(loan, entry.actualTotalPaid, balancesHidden, colors) {
                            buildList {
                                add(LoanBreakdownItem("Principal", formatLoanAmount(currencySymbol, loan.principal, balancesHidden), colors.textPrimary))
                                if (loan.downpayment > 0.0) {
                                    add(LoanBreakdownItem("Down payment", formatLoanAmount(currencySymbol, loan.downpayment, balancesHidden), colors.textPrimary))
                                }
                                add(
                                    LoanBreakdownItem(
                                        "Interest rate",
                                        if (loan.interestRatePercent > 0.0) {
                                            val totalPct = loan.interestPercent ?: 0.0
                                            "${formatLoanPercent(loan.interestRatePercent)}%/mo · ${formatLoanPercent(totalPct)}%"
                                        } else {
                                            "0%"
                                        },
                                        colors.textPrimary,
                                        singleLine = true
                                    )
                                )
                                add(LoanBreakdownItem("Monthly pay", formatLoanAmount(currencySymbol, loan.monthlyPay, balancesHidden), colors.textPrimary))
                                add(LoanBreakdownItem("Terms", "${loan.termsInMonths} months", colors.textPrimary))
                                add(LoanBreakdownItem("Final price", formatLoanAmount(currencySymbol, loan.finalPrice, balancesHidden), colors.textPrimary))
                                add(
                                    LoanBreakdownItem(
                                        "Total interest",
                                        formatLoanAmount(currencySymbol, loan.totalInterest.coerceAtLeast(0.0), balancesHidden),
                                        if (loan.totalInterest > 0.0) colors.iosOrange else colors.mintInk
                                    )
                                )
                                add(LoanBreakdownItem("Total paid", formatLoanAmount(currencySymbol, entry.actualTotalPaid, balancesHidden), colors.mintInk))
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            breakdownItems.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    LoanBreakdownCell(item = pair[0], modifier = Modifier.weight(1f))
                                    if (pair.size > 1) {
                                        LoanBreakdownCell(item = pair[1], modifier = Modifier.weight(1f))
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                if (loan.note.isNotBlank()) {
                    LoanDetailNoteSection(note = loan.note)
                }

                // Payment history (unboxed flat rows, showing wallet used + delete with Undo)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Payment history",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    if (entry.payments.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.card, RoundedCornerShape(16.dp))
                                .shiftlyCardDepthOutline(RoundedCornerShape(16.dp))
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No payments recorded yet",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = GoogleSansFontFamily),
                                color = colors.textSecondary
                            )
                        }
                    } else {
                        entry.payments.sortedByDescending { it.datePaidMillis }.forEach { payment ->
                            LoanPaymentRowItem(
                                payment = payment,
                                currencySymbol = currencySymbol,
                                balancesHidden = balancesHidden,
                                dateFormatter = dateFormatter,
                                timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") },
                                zone = remember { ZoneId.systemDefault() },
                                onEdit = { paymentToEdit = payment },
                                onDelete = { paymentToDelete = payment }
                            )
                        }
                    }
                }
            }

            // Sticky header black fade (only visible when scrolled)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(22.dp)
                    .graphicsLayer { alpha = topFadeAlpha }
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.background, Color.Transparent)
                        )
                    )
            )
        }
    }

    if (showPayLoanSheet) {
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
            onAddWallet = onOpenWallets,
            onDismiss = { showPayLoanSheet = false },
            onSave = { amountPaid, datePaidMillis, walletName ->
                showPayLoanSheet = false
                scope.launch {
                    val saved = repository.recordLoanPayment(loan.id, amountPaid, datePaidMillis, walletName)
                    if (saved) {
                        onShowUndoMessage(
                            "Payment recorded ($walletName)",
                            {
                                scope.launch {
                                    val latest = repository.allInstallmentLoans.first()
                                        .firstOrNull { it.loan.id == loan.id }
                                    val match = latest?.payments?.maxByOrNull { it.id }
                                    if (latest != null && match != null) {
                                        repository.deleteLoanPayment(latest.loan, match)
                                    }
                                }
                            },
                            {}
                        )
                    }
                }
            }
        )
    }

    if (showPayoffSimulator) {
        LoanPayoffSimulatorSheet(
            entry = entry,
            activeLoans = activeLoans,
            currencySymbol = currencySymbol,
            onDismiss = { showPayoffSimulator = false }
        )
    }

    paymentToEdit?.let { payment ->
        LoanPaymentEditorBottomSheet(
            title = "Edit payment",
            actionLabel = "Update payment",
            currencySymbol = currencySymbol,
            initialAmount = payment.amountPaid,
            initialDateTimeMillis = payment.datePaidMillis,
            walletOptions = walletOptions,
            initialWalletName = payment.walletName,
            loanName = loan.gadgetName,
            onAddWallet = onOpenWallets,
            onDismiss = { paymentToEdit = null },
            onSave = { newAmount, newTime, walletName ->
                scope.launch {
                    repository.updateLoanPayment(
                        payment.copy(
                            amountPaid = newAmount,
                            datePaidMillis = newTime,
                            walletName = walletName
                        )
                    )
                }
                paymentToEdit = null
                onShowMessage("Payment updated")
            }
        )
    }

    paymentToDelete?.let { payment ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete payment?",
            message = "Delete this payment record?",
            confirmLabel = "Delete",
            confirmButtonColor = colors.coralBright,
            onConfirm = {
                val backupPayment = payment
                scope.launch {
                    repository.deleteLoanPayment(loan, payment)
                }
                paymentToDelete = null
                onShowUndoMessage(
                    "Payment deleted",
                    {
                        scope.launch {
                            repository.restoreLoanPayment(loan.id, backupPayment)
                        }
                    },
                    {}
                )
            },
            onDismiss = { paymentToDelete = null }
        )
    }

    loanToDelete?.let { targetLoan ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete loan contract?",
            message = "This will delete ${targetLoan.gadgetName} and all payment history.",
            confirmLabel = "Delete loan",
            confirmButtonColor = colors.coralBright,
            onConfirm = {
                scope.launch {
                    repository.deleteInstallmentLoan(targetLoan)
                }
                loanToDelete = null
                onBack()
                onShowMessage("Loan contract deleted")
            },
            onDismiss = { loanToDelete = null }
        )
    }
}

@Composable
private fun LoanMultilineNoteField(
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
                .heightIn(min = 76.dp)
                .shiftlyCard(ShiftlyShapes.Card)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 15.sp
                    ),
                    color = colors.textMuted
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = false,
                minLines = 2,
                maxLines = 4,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 15.sp,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.azureAccent),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LoanDetailNoteSection(note: String) {
    val colors = ShiftlyColors.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Note",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary
            )

            val haptics = rememberShiftlyHaptics()
            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        clipboardManager.setText(AnnotatedString(note))
                        copied = true
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = if (copied) PhosphorIcons.Check else PhosphorIcons.Copy,
                    contentDescription = if (copied) "Copied" else "Copy note",
                    tint = colors.iconNeutral,
                    triggerKey = copied,
                    animateOnMount = true,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (copied) "Copied" else "Copy",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = if (copied) colors.mintInk else colors.azureAccent
                )
            }
        }

        Surface(
            shape = ShiftlyShapes.Card,
            color = colors.card,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card)
        ) {
            SelectionContainer {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }
}

internal fun formatOrdinalDayOfMonth(day: Int): String {
    val d = day.coerceIn(1, 31)
    val suffix = if (d in 11..13) {
        "th"
    } else {
        when (d % 10) {
            1 -> "st"
            2 -> "nd"
            3 -> "rd"
            else -> "th"
        }
    }
    return "Every $d$suffix"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoanDueDayPickerDialog(
    selectedDay: Int,
    onDismiss: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Due day of month",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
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
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                val rows = (1..31).toList().chunked(7)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            week.forEach { day ->
                                val isSelected = day == selectedDay
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSelected) colors.azurePrimary else colors.inputSurface
                                        )
                                        .shiftlyPressClickable(role = Role.RadioButton) {
                                            haptics.lightTick()
                                            onSelectDay(day)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp
                                        ).tabular(),
                                        color = if (isSelected) colors.onAccent else colors.textPrimary
                                    )
                                }
                            }
                            repeat(7 - week.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanPayoffSimulatorSheet(
    entry: InstallmentLoanWithPayments,
    activeLoans: List<InstallmentLoanWithPayments>,
    currencySymbol: String,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val loan = entry.loan
    val remaining = entry.actualRemainingBalance
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    var extraMonthlyText by remember { mutableStateOf("") }
    var lumpSumText by remember { mutableStateOf("") }

    val extraMonthly = (extraMonthlyText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    val lumpSum = (lumpSumText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    val maxSliderExtra = remember(loan.monthlyPay) {
        maxOf(loan.monthlyPay.toFloat() * 2f, 5000f)
    }

    val baseMonthly = loan.monthlyPay.coerceAtLeast(1.0)
    val baseMonths = kotlin.math.ceil(remaining / baseMonthly).toInt().coerceAtLeast(0)
    val afterLumpSum = (remaining - lumpSum).coerceAtLeast(0.0)
    val effectiveMonthly = (baseMonthly + extraMonthly).coerceAtLeast(1.0)
    val simMonths = if (afterLumpSum <= 0.0005) {
        0
    } else {
        kotlin.math.ceil(afterLumpSum / effectiveMonthly).toInt().coerceAtLeast(1)
    }
    val monthsSaved = (baseMonths - simMonths).coerceAtLeast(0)
    val updatedEndDate = if (simMonths == 0) {
        LocalDate.now()
    } else {
        loan.nextDueDate().plusMonths((simMonths - 1).coerceAtLeast(0).toLong())
    }
    val estInterestSaved = if (loan.termsInMonths > 0 && loan.totalInterest > 0.0) {
        (loan.totalInterest * (monthsSaved.toDouble() / loan.termsInMonths)).coerceAtMost(loan.totalInterest)
    } else {
        0.0
    }
    val balanceReduced = (remaining - afterLumpSum).coerceAtLeast(0.0)
    val totalImpact = estInterestSaved + balanceReduced
    val hasSimulation = extraMonthly > 0.0 || lumpSum > 0.0

    val headlineText = when {
        simMonths == 0 && remaining > 0.0 -> "Paid off today"
        monthsSaved == 1 -> "1 month faster"
        monthsSaved > 1 -> "$monthsSaved months faster"
        else -> "Current schedule"
    }
    val headlineColor = if (simMonths == 0 || monthsSaved > 0) colors.mintTextOnSurface else colors.textPrimary

    ShiftlyToolSheetContainer(
        title = "Payoff simulator",
        onDismiss = onDismiss,
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasSimulation) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.azureAccent,
                        modifier = Modifier
                            .clip(ShiftlyShapes.Chip)
                            .clickable(role = Role.Button) {
                                haptics.lightTick()
                                extraMonthlyText = ""
                                lumpSumText = ""
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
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
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    ) {
        // Live outcome hero card right at the top
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .background(colors.inputSurface, ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = loan.gadgetName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = headlineText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ).tabular(),
                    color = headlineColor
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
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "New end date",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = updatedEndDate.format(dateFormatter),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(dividerColor)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Est. saved",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = formatHomeCurrency(cleanSymbol, totalImpact),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = if (totalImpact > 0.004) colors.mintTextOnSurface else colors.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        // Clean grouped simulation controls card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .background(colors.inputSurface, ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
        ) {
            // Extra monthly payment + quick chips + slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LoanSimulatorAmountRow(
                    label = "Extra monthly",
                    currencySymbol = cleanSymbol,
                    value = extraMonthlyText,
                    onValueChange = { extraMonthlyText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(500, 1000, 2000).forEach { delta ->
                        val chipLabel = if (delta >= 1000) "+${delta / 1000},000" else "+$delta"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .clip(ShiftlyShapes.Chip)
                                .background(colors.card, ShiftlyShapes.Chip)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    val next = (extraMonthly + delta).coerceAtLeast(0.0)
                                    extraMonthlyText = formatLoanEditable(next)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.azureAccent,
                                maxLines = 1
                            )
                        }
                    }
                }

                val sliderFraction = (extraMonthly.toFloat() / maxSliderExtra).coerceIn(0f, 1f)
                Slider(
                    value = extraMonthly.toFloat().coerceIn(0f, maxSliderExtra),
                    onValueChange = { value ->
                        extraMonthlyText = if (value <= 0.5f) "" else value.toInt().toString()
                    },
                    valueRange = 0f..maxSliderExtra,
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(colors.azurePrimary, CircleShape)
                        )
                    },
                    track = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(colors.progressTrack, CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(sliderFraction)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(colors.azurePrimary, CircleShape)
                            )
                        }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = colors.azurePrimary,
                        activeTrackColor = colors.azurePrimary,
                        inactiveTrackColor = colors.progressTrack
                    )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )

            // One-time lump sum + Half/Full quick fill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LoanSimulatorAmountRow(
                    label = "One-time payment",
                    currencySymbol = cleanSymbol,
                    value = lumpSumText,
                    onValueChange = { lumpSumText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) }
                )

                if (remaining > 0.004) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("25%" to remaining * 0.25, "50%" to remaining * 0.5, "Full" to remaining).forEach { (label, amt) ->
                            val isSelected = kotlin.math.abs(lumpSum - amt) < 0.05
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 38.dp)
                                    .clip(ShiftlyShapes.Chip)
                                    .background(
                                        if (isSelected) colors.azurePrimary else colors.card,
                                        ShiftlyShapes.Chip
                                    )
                                    .then(
                                        if (!isSelected) {
                                            Modifier.shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        lumpSumText = formatLoanEditable(amt)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = if (isSelected) colors.onAccent else colors.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeLoans.size > 1) {
            val snowballOrder = remember(activeLoans) {
                activeLoans.sortedBy { it.actualRemainingBalance }.joinToString(" → ") { it.loan.gadgetName }
            }
            val avalancheOrder = remember(activeLoans) {
                activeLoans.sortedByDescending { it.loan.interestRatePercent }.joinToString(" → ") { it.loan.gadgetName }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Payoff order",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShiftlyShapes.Card)
                        .background(colors.inputSurface, ShiftlyShapes.Card)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Smallest first: $snowballOrder",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = GoogleSansFontFamily),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Highest rate first: $avalancheOrder",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = GoogleSansFontFamily),
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun LoanSimulatorAmountRow(
    label: String,
    currencySymbol: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val style = MaterialTheme.typography.titleLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontFeatureSettings = "tnum",
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = colors.textSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currencySymbol,
                style = style.copy(color = if (value.isEmpty()) colors.textMuted else colors.textPrimary)
            )
            Spacer(modifier = Modifier.width(3.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = style,
                cursorBrush = SolidColor(colors.azureAccent),
                visualTransformation = ShiftlyThousandsVisualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = "0",
                                style = style.copy(color = colors.textMuted),
                                maxLines = 1
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier.weight(1f)
            )
            if (value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { onValueChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Clear",
                        tint = colors.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

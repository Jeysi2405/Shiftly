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
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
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
                        .shiftlyLightCardElevation(ShiftlyShapes.Card)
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
                            .shiftlyLightCardElevation(ShiftlyShapes.Card)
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

                // Collapsible Payment history (unboxed flat rows, showing wallet used + delete with Undo)
                var isPaymentHistoryExpanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
                val reduceMotionHistory = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader(
                        title = "Payment history",
                        countLabel = when (entry.payments.size) {
                            0 -> "No payments"
                            1 -> "1 payment"
                            else -> "${entry.payments.size} payments"
                        },
                        expanded = isPaymentHistoryExpanded,
                        onToggle = { isPaymentHistoryExpanded = !isPaymentHistoryExpanded }
                    )

                    AnimatedVisibility(
                        visible = isPaymentHistoryExpanded,
                        enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionHistory),
                        exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionHistory)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (entry.payments.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shiftlyLightCardElevation(RoundedCornerShape(16.dp))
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
internal fun LoanMultilineNoteField(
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
                .shiftlyLightCardElevation(ShiftlyShapes.Card)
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
    val dividerColor = colors.divider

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

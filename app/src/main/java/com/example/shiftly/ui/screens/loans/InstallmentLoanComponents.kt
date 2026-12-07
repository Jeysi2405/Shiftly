package com.example.shiftly.ui.screens.loans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.R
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
import com.example.shiftly.data.local.remainingMonths
import com.example.shiftly.data.local.startDate
import com.example.shiftly.data.local.toUtcMillis
import com.example.shiftly.data.local.totalInterest
import com.example.shiftly.ui.components.ShiftlyConfettiOverlay
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetCloseButton
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.OledFlatSurfaceElevated
import com.example.shiftly.ui.screens.OledHairlineBorder
import com.example.shiftly.ui.screens.OledPureWhite
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Installment Loans entry point: opens directly to the Add Loan bottom sheet with a button
 * to check and select active loans before proceeding to a specific loan's detail screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstallmentLoansBottomSheet(
    currencySymbol: String,
    loans: List<InstallmentLoanWithPayments>,
    onAddOrUpdateLoan: (InstallmentLoanEntity) -> Unit,
    onMarkMonthPaid: (InstallmentLoanEntity, Double, Long) -> Unit,
    onUpdateLoanPayment: (LoanPaymentEntity, Double, Long) -> Unit = { _, _, _ -> },
    onDeleteLoanPayment: (InstallmentLoanEntity, LoanPaymentEntity) -> Unit = { _, _ -> },
    onDeleteLoan: (InstallmentLoanEntity) -> Unit,
    onHelpClick: (() -> Unit)? = null,
    startOnActiveLoans: Boolean = false,
    onDismiss: () -> Unit
) {
    val today = remember { LocalDate.now() }

    var showActiveLoansSelector by remember { mutableStateOf(false) }
    var editingLoan by remember { mutableStateOf<InstallmentLoanEntity?>(null) }
    var selectedLoanId by remember { mutableStateOf<Long?>(null) }

    val activeLoanCount = remember(loans) {
        loans.count { !it.actualIsCompleted }
    }
    val selectedLoanEntry = remember(loans, selectedLoanId) {
        selectedLoanId?.let { id -> loans.firstOrNull { it.loan.id == id } }
    }

    if (startOnActiveLoans) {
        ActiveLoansSelectionBottomSheet(
            currencySymbol = currencySymbol,
            loans = loans,
            today = today,
            onSelectLoan = { entry ->
                selectedLoanId = entry.loan.id
            },
            onDismiss = onDismiss
        )
    } else {
        AddEditInstallmentLoanSheet(
            currencySymbol = currencySymbol,
            editingLoan = null,
            activeLoanCount = activeLoanCount,
            totalLoanCount = loans.size,
            onOpenActiveLoans = { showActiveLoansSelector = true },
            onHelpClick = onHelpClick,
            onDismiss = onDismiss,
            onSave = { savedLoan ->
                onAddOrUpdateLoan(savedLoan)
                onDismiss()
            }
        )

        if (showActiveLoansSelector) {
            ActiveLoansSelectionBottomSheet(
                currencySymbol = currencySymbol,
                loans = loans,
                today = today,
                onSelectLoan = { entry ->
                    selectedLoanId = entry.loan.id
                },
                onDismiss = { showActiveLoansSelector = false }
            )
        }
    }

    selectedLoanEntry?.let { entry ->
        InstallmentLoanDetailsSheet(
            entry = entry,
            currencySymbol = currencySymbol,
            today = today,
            onRecordPayment = { amountPaid, datePaidMillis ->
                onMarkMonthPaid(entry.loan, amountPaid, datePaidMillis)
            },
            onUpdateLoanPayment = onUpdateLoanPayment,
            onDeleteLoanPayment = { payment -> onDeleteLoanPayment(entry.loan, payment) },
            onEdit = {
                editingLoan = entry.loan
            },
            onDelete = {
                selectedLoanId = null
                onDeleteLoan(entry.loan)
            },
            onDismiss = { selectedLoanId = null }
        )
    }

    editingLoan?.let { targetLoan ->
        val editingPayments = remember(loans, targetLoan.id) {
            loans.firstOrNull { it.loan.id == targetLoan.id }?.payments.orEmpty()
        }
        AddEditInstallmentLoanSheet(
            currencySymbol = currencySymbol,
            editingLoan = targetLoan,
            editingLoanPayments = editingPayments,
            onDismiss = { editingLoan = null },
            onSave = { savedLoan ->
                onAddOrUpdateLoan(savedLoan)
                editingLoan = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveLoansSelectionBottomSheet(
    currencySymbol: String,
    loans: List<InstallmentLoanWithPayments>,
    today: LocalDate,
    onSelectLoan: (InstallmentLoanWithPayments) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                ShiftlySheetHeader(title = "Active Loans")

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (attentionLoans.isNotEmpty()) {
                        LoanDueReminderBanner(
                            attentionLoans = attentionLoans,
                            currencySymbol = currencySymbol,
                            today = today,
                            dateFormatter = dateFormatter,
                            onSelectLoan = onSelectLoan
                        )
                    }

                    if (sortedLoans.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No active loans yet",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        val activeTotal = remember(sortedLoans) {
                            sortedLoans.filter { !it.actualIsCompleted }.sumOf { it.actualRemainingBalance }
                        }
                        val activeCount = remember(sortedLoans) {
                            sortedLoans.count { !it.actualIsCompleted }
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colors.cardElevated,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Remaining balance",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = colors.textSecondary
                                    )
                                    Text(
                                        text = ShiftlyFormatters.formatCurrency(currencySymbol, activeTotal),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ).tabular(),
                                        color = if (activeCount == 0) colors.mintInk else colors.textPrimary
                                    )
                                }
                                Text(
                                    text = if (activeCount == 0) "All paid" else "$activeCount active",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ).tabular(),
                                    color = if (activeCount == 0) colors.mintInk else colors.textSecondary
                                )
                            }
                        }

                        sortedLoans.forEach { entry ->
                            InstallmentLoanSummaryCard(
                                entry = entry,
                                currencySymbol = currencySymbol,
                                today = today,
                                dateFormatter = dateFormatter,
                                onClick = { onSelectLoan(entry) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ShiftlySheetCloseButton(
                    label = "Close",
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
private fun LoanDueReminderBanner(
    attentionLoans: List<InstallmentLoanWithPayments>,
    currencySymbol: String,
    today: LocalDate,
    dateFormatter: DateTimeFormatter,
    onSelectLoan: (InstallmentLoanWithPayments) -> Unit
) {
    val colors = ShiftlyColors.current
    val overdue = attentionLoans.filter { it.loan.dueStatus(today) == LoanDueStatus.OVERDUE }
    val hasOverdue = overdue.isNotEmpty()
    val lead = overdue.firstOrNull() ?: attentionLoans.first()
    val accent = if (hasOverdue) colors.coralInk else colors.iosOrange
    val container = if (hasOverdue) colors.coralContainer else colors.orangeContainer

    val headline = when {
        overdue.size == 1 -> "${lead.loan.gadgetName} is overdue"
        overdue.size > 1 -> "${overdue.size} loans are overdue"
        attentionLoans.size == 1 && lead.loan.dueStatus(today) == LoanDueStatus.DUE_TODAY ->
            "${lead.loan.gadgetName} is due today"
        attentionLoans.size == 1 ->
            "${lead.loan.gadgetName} is due in ${lead.loan.daysUntilNextDue(today)} day(s)"
        else -> "${attentionLoans.size} loans due soon"
    }
    val subline = "${ShiftlyFormatters.formatCurrency(currencySymbol, lead.loan.monthlyPay)} • Due ${lead.loan.nextDueDate().format(dateFormatter)}"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = container,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .shiftlyPressClickable { onSelectLoan(lead) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_bell,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subline,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily).tabular(),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_chevron_right,
                contentDescription = "Open loan",
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun InstallmentLoanSummaryCard(
    entry: InstallmentLoanWithPayments,
    currencySymbol: String,
    today: LocalDate,
    dateFormatter: DateTimeFormatter,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val loan = entry.loan
    val isCompleted = entry.actualIsCompleted
    val remaining = entry.actualRemainingBalance
    val status = if (isCompleted) LoanDueStatus.COMPLETED else loan.dueStatus(today)
    val monthsLeft = loan.remainingMonths
    val progressColor = when (status) {
        LoanDueStatus.COMPLETED -> colors.mintInk
        LoanDueStatus.OVERDUE -> colors.coralBright
        LoanDueStatus.DUE_TODAY, LoanDueStatus.DUE_SOON -> colors.iosOrange
        LoanDueStatus.UPCOMING -> colors.azureAccent
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardElevated,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .shiftlyPressClickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                        text = loan.gadgetName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${ShiftlyFormatters.formatCurrency(currencySymbol, loan.monthlyPay)} / mo",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily).tabular(),
                        color = colors.textSecondary
                    )
                }

                LoanStatusBadge(
                    loan = loan,
                    isCompleted = isCompleted,
                    today = today,
                    dateFormatter = dateFormatter
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isCompleted) {
                        "Balance settled"
                    } else {
                        "${ShiftlyFormatters.formatCurrency(currencySymbol, remaining)} left"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ).tabular(),
                    color = if (isCompleted) colors.mintInk else colors.textPrimary
                )

                Text(
                    text = if (isCompleted) {
                        "Completed"
                    } else {
                        "$monthsLeft mo${if (monthsLeft == 1) "" else "s"} left"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium
                    ).tabular(),
                    color = colors.textSecondary
                )
            }

            ShiftlyProgressBar(
                progress = entry.actualProgressFraction,
                color = progressColor,
                trackColor = colors.surface,
                height = 6.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${loan.paidMonthsClamped} / ${loan.termsInMonths} months paid",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = UrbanistFontFamily).tabular(),
                    color = colors.textSecondary
                )

                Text(
                    text = if (isCompleted) {
                        "Ended ${loan.contractEndDate().format(dateFormatter)}"
                    } else {
                        "Next due ${loan.nextDueDate().format(dateFormatter)}"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = UrbanistFontFamily).tabular(),
                    color = colors.textSecondary
                )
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
            "Fully Paid ✓",
            colors.mintInk,
            colors.mintContainer
        )
        LoanDueStatus.OVERDUE -> Triple(
            "Overdue",
            colors.coralInk,
            colors.coralContainer
        )
        LoanDueStatus.DUE_TODAY -> Triple(
            "Due Today",
            colors.iosOrange,
            colors.orangeContainer
        )
        LoanDueStatus.DUE_SOON -> Triple(
            "Due Soon • in ${days}d",
            colors.iosOrange,
            colors.orangeContainer
        )
        LoanDueStatus.UPCOMING -> Triple(
            loan.nextDueDate().format(dateFormatter),
            colors.textSecondary,
            colors.surface
        )
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ).tabular(),
            color = textColor,
            maxLines = 1
        )
    }
}

private data class LoanBreakdownItem(
    val label: String,
    val value: String,
    val valueColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstallmentLoanDetailsSheet(
    entry: InstallmentLoanWithPayments,
    currencySymbol: String,
    today: LocalDate = LocalDate.now(),
    onRecordPayment: (Double, Long) -> Unit,
    onUpdateLoanPayment: (LoanPaymentEntity, Double, Long) -> Unit = { _, _, _ -> },
    onDeleteLoanPayment: (LoanPaymentEntity) -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPayLoanSheet by remember { mutableStateOf(false) }
    var showPaymentHistorySheet by remember { mutableStateOf(false) }
    var paymentToEdit by remember { mutableStateOf<LoanPaymentEntity?>(null) }
    var paymentToDelete by remember { mutableStateOf<LoanPaymentEntity?>(null) }
    var editLoanTapCount by remember { mutableIntStateOf(0) }
    var deleteLoanTapCount by remember { mutableIntStateOf(0) }

    val loan = entry.loan
    val isCompleted = entry.actualIsCompleted
    val totalPaid = entry.actualTotalPaid
    val remaining = entry.actualRemainingBalance
    val sortedPayments = remember(entry.payments) {
        entry.payments.sortedByDescending { it.monthNumber }
    }
    val status = if (isCompleted) LoanDueStatus.COMPLETED else loan.dueStatus(today)
    val progressColor = when (status) {
        LoanDueStatus.COMPLETED -> colors.mintInk
        LoanDueStatus.OVERDUE -> colors.coralBright
        LoanDueStatus.DUE_TODAY, LoanDueStatus.DUE_SOON -> colors.iosOrange
        LoanDueStatus.UPCOMING -> colors.azureAccent
    }
    val interestPctText = loan.interestPercent?.let { pct ->
        " (${String.format(locale, "%.1f", pct)}%)"
    }.orEmpty()

    val breakdownItems = remember(
        loan,
        currencySymbol,
        totalPaid,
        remaining,
        isCompleted,
        interestPctText,
        dateFormatter,
        colors
    ) {
        buildList {
            add(
                LoanBreakdownItem(
                    label = "Total Price",
                    value = ShiftlyFormatters.formatCurrency(currencySymbol, loan.cashPrice),
                    valueColor = colors.textPrimary
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Downpayment",
                    value = ShiftlyFormatters.formatCurrency(currencySymbol, loan.downpayment),
                    valueColor = colors.textPrimary
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Interest Rate",
                    value = if (loan.interestRatePercent > 0.0) {
                        "${formatEditableAmount(loan.interestRatePercent)}% / mo"
                    } else {
                        "0%"
                    },
                    valueColor = colors.textPrimary
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Monthly Pay",
                    value = ShiftlyFormatters.formatCurrency(currencySymbol, loan.monthlyPay),
                    valueColor = colors.textPrimary
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Terms",
                    value = "${loan.termsInMonths} months",
                    valueColor = colors.textPrimary
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Final Price",
                    value = ShiftlyFormatters.formatCurrency(currencySymbol, loan.finalPrice),
                    valueColor = colors.textPrimary
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Total Interest",
                    value = if (loan.totalInterest > 0.0) {
                        "${ShiftlyFormatters.formatCurrency(currencySymbol, loan.totalInterest)}$interestPctText"
                    } else {
                        ShiftlyFormatters.formatCurrency(currencySymbol, 0.0)
                    },
                    valueColor = if (loan.totalInterest > 0.0) colors.iosOrange else colors.mintInk
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Total Paid",
                    value = ShiftlyFormatters.formatCurrency(currencySymbol, totalPaid),
                    valueColor = colors.mintInk
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Remaining Balance",
                    value = ShiftlyFormatters.formatCurrency(currencySymbol, remaining),
                    valueColor = if (isCompleted) colors.mintInk else colors.textPrimary
                )
            )
            add(
                LoanBreakdownItem(
                    label = "Remaining Months",
                    value = "${loan.remainingMonths} mo${if (loan.remainingMonths == 1) "" else "s"}",
                    valueColor = colors.textPrimary
                )
            )
            if (!isCompleted) {
                add(
                    LoanBreakdownItem(
                        label = "Next Due Date",
                        value = loan.nextDueDate().format(dateFormatter),
                        valueColor = colors.textPrimary
                    )
                )
            }
        }
    }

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
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = loan.gadgetName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .semantics { heading() }
                        )
                        val deleteInteraction = remember { MutableInteractionSource() }
                        val deleteRed = Color(0xFFF44336)
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .shiftlyPressEffect(deleteInteraction)
                                .clickable(
                                    interactionSource = deleteInteraction,
                                    indication = null,
                                    role = Role.Button
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    deleteLoanTapCount++
                                    showDeleteConfirm = true
                                }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ShiftlyAnimatedIcon(
                                iconRes = R.drawable.ic_lucide_trash_2,
                                contentDescription = null,
                                tint = deleteRed,
                                triggerKey = deleteLoanTapCount,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Delete",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = deleteRed,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    val historyInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .shiftlyPressEffect(historyInteraction)
                            .clickable(
                                interactionSource = historyInteraction,
                                indication = null,
                                role = Role.Button
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showPaymentHistorySheet = true
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Remaining Balance",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.cardElevated,
                            border = BorderStroke(1.dp, Color(0xFF2C2C35)),
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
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
                                        text = ShiftlyFormatters.formatCurrency(currencySymbol, remaining),
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 32.sp
                                        ).tabular(),
                                        color = if (isCompleted) colors.mintInk else colors.textPrimary,
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .padding(end = 8.dp)
                                    )
                                    LoanStatusBadge(
                                        loan = loan,
                                        isCompleted = isCompleted,
                                        today = today,
                                        dateFormatter = dateFormatter
                                    )
                                }

                                ShiftlyProgressBar(
                                    progress = entry.actualProgressFraction,
                                    color = progressColor,
                                    trackColor = colors.surface,
                                    height = 8.dp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${loan.paidMonthsClamped} of ${loan.termsInMonths} months paid",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.Medium
                                        ).tabular(),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = if (isCompleted) {
                                            "Ended ${loan.contractEndDate().format(dateFormatter)}"
                                        } else {
                                            "Ends ${loan.contractEndDate().format(dateFormatter)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily).tabular(),
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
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
                                text = "Financial breakdown",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary
                            )

                            val editPillInteraction = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 32.dp)
                                    .oledFlatSurface(
                                        shape = CircleShape,
                                        backgroundColor = OledFlatSurfaceElevated,
                                        borderColor = OledHairlineBorder
                                    )
                                    .shiftlyPressEffect(editPillInteraction)
                                    .clickable(
                                        interactionSource = editPillInteraction,
                                        indication = null,
                                        role = Role.Button
                                    ) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        editLoanTapCount++
                                        onEdit()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ShiftlyAnimatedIcon(
                                    iconRes = R.drawable.ic_lucide_pencil,
                                    contentDescription = null,
                                    tint = colors.azureInk,
                                    triggerKey = editLoanTapCount,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Edit",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = OledPureWhite,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.cardElevated,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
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
                                        LoanBreakdownCell(
                                            item = pair[0],
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (pair.size > 1) {
                                            LoanBreakdownCell(
                                                item = pair[1],
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ShiftlySheetBottomButtons(
                    onCancel = onDismiss,
                    onAction = { showPayLoanSheet = true },
                    cancelLabel = "Cancel",
                    actionLabel = "Pay Loan",
                    actionEnabled = !isCompleted
                )
            }
            ShiftlyConfettiOverlay(
                triggerCount = confettiTrigger,
                modifier = Modifier.matchParentSize()
            )
        }
    }

    if (showPaymentHistorySheet) {
        LoanPaymentHistoryBottomSheet(
            loan = loan,
            payments = sortedPayments,
            currencySymbol = currencySymbol,
            onEditPayment = { payment -> paymentToEdit = payment },
            onDeletePayment = { payment -> paymentToDelete = payment },
            onDismiss = { showPaymentHistorySheet = false }
        )
    }

    if (showPayLoanSheet) {
        val suggestedAmount = minOf(loan.monthlyPay, remaining).takeIf { it > 0.0 }
            ?: loan.monthlyPay
        LoanPaymentEditorBottomSheet(
            title = "Pay Loan for ${loan.gadgetName}",
            actionLabel = "Pay Loan",
            currencySymbol = currencySymbol,
            initialAmount = suggestedAmount,
            initialDateTimeMillis = System.currentTimeMillis(),
            onDismiss = { showPayLoanSheet = false },
            onSave = { amountPaid, datePaidMillis ->
                if ((totalPaid + amountPaid) >= loan.finalPrice || (loan.paidMonthsClamped + 1) >= loan.termsInMonths) {
                    confettiTrigger++
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                onRecordPayment(amountPaid, datePaidMillis)
                showPayLoanSheet = false
            }
        )
    }

    if (showDeleteConfirm) {
        ShiftlyDeleteConfirmDialog(
            title = "Delete Loan Contract?",
            message = "Delete ${loan.gadgetName} loan?",
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            }
        )
    }

    if (paymentToEdit != null) {
        val targetPayment = paymentToEdit!!
        LoanPaymentEditorBottomSheet(
            title = "Edit Payment",
            actionLabel = "Save",
            currencySymbol = currencySymbol,
            initialAmount = targetPayment.amountPaid,
            initialDateTimeMillis = targetPayment.datePaidMillis,
            onDismiss = { paymentToEdit = null },
            onSave = { newAmount, newMillis ->
                onUpdateLoanPayment(targetPayment, newAmount, newMillis)
                paymentToEdit = null
            }
        )
    }

    if (paymentToDelete != null) {
        ShiftlyDeleteConfirmDialog(
            title = "Delete Payment?",
            message = "Delete this payment record?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteLoanPayment(paymentToDelete!!)
                paymentToDelete = null
            },
            onDismiss = { paymentToDelete = null }
        )
    }
}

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
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            ),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ).tabular(),
            color = item.valueColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanPaymentHistoryBottomSheet(
    loan: InstallmentLoanEntity,
    payments: List<LoanPaymentEntity>,
    currencySymbol: String,
    onEditPayment: (LoanPaymentEntity) -> Unit,
    onDeletePayment: (LoanPaymentEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateTimeFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val zone = remember { ZoneId.systemDefault() }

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
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ShiftlySheetHeader(title = "Payment History")

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (payments.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (loan.paidMonthsClamped > 0) {
                                    "${loan.paidMonthsClamped} prior month(s) marked paid"
                                } else {
                                    "No payments recorded yet"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium
                                ).tabular(),
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        payments.forEach { payment ->
                            val paidZoned = Instant.ofEpochMilli(payment.datePaidMillis).atZone(zone)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.cardElevated,
                                shadowElevation = 0.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEditPayment(payment) }
                                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Month ${payment.monthNumber}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = UrbanistFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ).tabular(),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "Paid on ${paidZoned.format(dateTimeFormatter)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily).tabular(),
                                            color = colors.textSecondary
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = ShiftlyFormatters.formatCurrency(currencySymbol, payment.amountPaid),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = UrbanistFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ).tabular(),
                                            color = colors.mintInk,
                                            modifier = Modifier.padding(end = 4.dp)
                                        )
                                        var editPayTapCount by remember { mutableIntStateOf(0) }
                                        var delPayTapCount by remember { mutableIntStateOf(0) }
                                        IconButton(
                                            onClick = {
                                                editPayTapCount++
                                                onEditPayment(payment)
                                            },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            ShiftlyAnimatedIcon(
                                                iconRes = R.drawable.ic_lucide_pencil,
                                                contentDescription = "Edit Payment",
                                                tint = colors.azureInk,
                                                triggerKey = editPayTapCount,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                delPayTapCount++
                                                onDeletePayment(payment)
                                            },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            ShiftlyAnimatedIcon(
                                                iconRes = R.drawable.ic_lucide_trash_2,
                                                contentDescription = "Delete Payment",
                                                tint = colors.coralBright,
                                                triggerKey = delPayTapCount,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ShiftlySheetCloseButton(
                    label = "Close",
                    onClick = onDismiss
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanPaymentEditorBottomSheet(
    title: String,
    actionLabel: String = "Pay Loan",
    currencySymbol: String,
    initialAmount: Double,
    initialDateTimeMillis: Long,
    onDismiss: () -> Unit,
    onSave: (amountPaid: Double, datePaidMillis: Long) -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val zone = remember { ZoneId.systemDefault() }
    val initialZoned = remember(initialDateTimeMillis) {
        Instant.ofEpochMilli(initialDateTimeMillis).atZone(zone)
    }

    var amountText by remember(initialAmount) {
        mutableStateOf(if (initialAmount > 0.0) formatEditableAmount(initialAmount) else "")
    }
    var selectedDate by remember { mutableStateOf(initialZoned.toLocalDate()) }
    var selectedTime by remember { mutableStateOf(initialZoned.toLocalTime()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull() }
    val isAmountValid = parsedAmount != null && parsedAmount.isFinite() && parsedAmount > 0.0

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
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )

                ShiftlyBoldTextField(
                    label = "Amount",
                    value = amountText,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '.' }
                        if (filtered.count { it == '.' } <= 1) amountText = filtered
                    },
                    placeholder = "0.00",
                    leadingPrefix = currencySymbol,
                    keyboardType = KeyboardType.Decimal,
                    isTabular = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ShiftlyBoldSelectorField(
                        label = "Payment Date",
                        value = selectedDate.format(dateFormatter),
                        onClick = { showDatePicker = true },
                        leadingIconRes = R.drawable.ic_lucide_calendar,
                        isTabular = true,
                        showChevron = false,
                        modifier = Modifier.weight(1f)
                    )
                    ShiftlyBoldSelectorField(
                        label = "Payment Time",
                        value = selectedTime.format(timeFormatter),
                        onClick = { showTimePicker = true },
                        leadingIconRes = R.drawable.ic_lucide_clock,
                        isTabular = true,
                        showChevron = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                ShiftlySheetBottomButtons(
                    onCancel = onDismiss,
                    onAction = {
                        val amount = parsedAmount ?: return@ShiftlySheetBottomButtons
                        val newZoned = ZonedDateTime.of(selectedDate, selectedTime, zone)
                        onSave(amount, newZoned.toInstant().toEpochMilli())
                    },
                    cancelLabel = "Cancel",
                    actionLabel = actionLabel,
                    actionEnabled = isAmountValid
                )
            }
        }
    }

    if (showDatePicker) {
        LoanDatePickerDialog(
            title = "Date Paid",
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { pickedDate ->
                selectedDate = pickedDate
                showDatePicker = false
            }
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            is24Hour = false
        )
        ShiftlyDialogShell(
            title = "Select Time",
            onDismiss = { showTimePicker = false },
            actionLabel = "Done",
            onAction = {
                selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                showTimePicker = false
            }
        ) {
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = colors.cardElevated,
                        clockDialSelectedContentColor = colors.onAzurePrimary,
                        clockDialUnselectedContentColor = colors.textSecondary,
                        selectorColor = colors.azurePrimary,
                        containerColor = colors.surface,
                        periodSelectorBorderColor = Color.Transparent,
                        periodSelectorSelectedContainerColor = colors.azurePrimary,
                        periodSelectorUnselectedContainerColor = colors.cardElevated,
                        periodSelectorSelectedContentColor = colors.onAzurePrimary,
                        periodSelectorUnselectedContentColor = colors.textPrimary,
                        timeSelectorSelectedContainerColor = colors.azurePrimary,
                        timeSelectorUnselectedContainerColor = colors.cardElevated,
                        timeSelectorSelectedContentColor = colors.onAzurePrimary,
                        timeSelectorUnselectedContentColor = colors.textPrimary
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditInstallmentLoanSheet(
    currencySymbol: String,
    editingLoan: InstallmentLoanEntity? = null,
    editingLoanPayments: List<LoanPaymentEntity> = emptyList(),
    activeLoanCount: Int? = null,
    totalLoanCount: Int? = null,
    onOpenActiveLoans: (() -> Unit)? = null,
    onHelpClick: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (InstallmentLoanEntity) -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current

    val today = remember { LocalDate.now() }
    var gadgetName by remember(editingLoan) { mutableStateOf(editingLoan?.gadgetName.orEmpty()) }
    var totalPriceText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.cashPrice?.takeIf { it > 0.0 }?.let { formatEditableAmount(it) }.orEmpty()
        )
    }
    var downpaymentText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.downpayment?.takeIf { it > 0.0 }?.let { formatEditableAmount(it) }.orEmpty()
        )
    }
    var interestRateText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.let { formatEditableAmount(it.interestRatePercent) }.orEmpty()
        )
    }
    var termsText by remember(editingLoan) {
        mutableStateOf(editingLoan?.termsInMonths?.toString() ?: "12")
    }
    var startDate by remember(editingLoan) {
        mutableStateOf(editingLoan?.startDate ?: today)
    }
    var firstDueDate by remember(editingLoan) {
        mutableStateOf(editingLoan?.firstDueDate ?: today.plusMonths(1))
    }
    var dueDateEditedManually by remember(editingLoan) { mutableStateOf(editingLoan != null) }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showDueDatePicker by remember { mutableStateOf(false) }

    val parsedTotalPrice = remember(totalPriceText) {
        (totalPriceText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    }
    val parsedDownpayment = remember(downpaymentText) {
        (downpaymentText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    }
    val parsedRatePercent = remember(interestRateText) {
        (interestRateText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    }
    val parsedTerms = remember(termsText) {
        (termsText.toIntOrNull() ?: 0).coerceAtLeast(0)
    }

    val principal = remember(parsedTotalPrice, parsedDownpayment) {
        (parsedTotalPrice - parsedDownpayment).coerceAtLeast(0.0)
    }
    val totalInterest = remember(principal, parsedRatePercent, parsedTerms) {
        principal * (parsedRatePercent / 100.0) * parsedTerms
    }
    val finalPrice = remember(principal, totalInterest) {
        principal + totalInterest
    }
    val monthlyPay = remember(finalPrice, parsedTerms) {
        if (parsedTerms > 0) finalPrice / parsedTerms else 0.0
    }
    val totalPaid = remember(editingLoan, editingLoanPayments, monthlyPay, parsedTerms) {
        when {
            editingLoan == null -> 0.0
            editingLoanPayments.isNotEmpty() -> editingLoanPayments.sumOf { it.amountPaid.coerceAtLeast(0.0) }
            else -> monthlyPay * editingLoan.paidMonths.coerceIn(0, parsedTerms)
        }
    }
    val remainingBalance = remember(finalPrice, totalPaid) {
        (finalPrice - totalPaid).coerceAtLeast(0.0)
    }
    val interestPct = remember(principal, totalInterest) {
        principal.takeIf { it > 0.0 }?.let { totalInterest / it * 100.0 }
    }

    val isValid = gadgetName.trim().isNotEmpty() && parsedTotalPrice > parsedDownpayment && parsedTerms > 0

    val previewLoan = remember(
        editingLoan,
        gadgetName,
        parsedTotalPrice,
        parsedDownpayment,
        monthlyPay,
        parsedTerms,
        startDate,
        firstDueDate,
        parsedRatePercent
    ) {
        InstallmentLoanEntity(
            id = editingLoan?.id ?: 0L,
            gadgetName = gadgetName.trim().ifEmpty { "Loan" },
            cashPrice = parsedTotalPrice,
            downpayment = parsedDownpayment,
            installmentPerMonth = monthlyPay,
            termsInMonths = parsedTerms.coerceAtLeast(1),
            paidMonths = (editingLoan?.paidMonths ?: 0).coerceIn(0, parsedTerms.coerceAtLeast(1)),
            startDateMillis = startDate.toUtcMillis(),
            monthlyDueDay = firstDueDate.dayOfMonth,
            firstDueDateMillis = firstDueDate.toUtcMillis(),
            interestRatePercent = parsedRatePercent,
            isMonthlyInterestRate = true
        )
    }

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
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                ShiftlySheetHeader(
                    title = if (editingLoan == null) "Add Loan" else "Edit Loan",
                    onHelpClick = onHelpClick,
                    trailingContent = if (editingLoan == null && onOpenActiveLoans != null) {
                        {
                            val badgeCount = activeLoanCount ?: totalLoanCount ?: 0
                            val pillLabel = if (badgeCount > 0) "Active ($badgeCount)" else "Active Loans"
                            val pillInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                                    .oledFlatSurface(
                                        shape = CircleShape,
                                        backgroundColor = OledFlatSurfaceElevated,
                                        borderColor = OledHairlineBorder
                                    )
                                    .shiftlyPressEffect(pillInteraction)
                                    .clickable(
                                        interactionSource = pillInteraction,
                                        indication = null,
                                        role = Role.Button
                                    ) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenActiveLoans()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = pillLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = OledPureWhite,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    } else {
                        null
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShiftlyFormTextField(
                        label = "Product Name",
                        value = gadgetName,
                        onValueChange = { gadgetName = it },
                        placeholder = "e.g. Laptop"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ShiftlyFormTextField(
                            label = "Total Price",
                            value = totalPriceText,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() || it == '.' }
                                if (filtered.count { it == '.' } <= 1) totalPriceText = filtered
                            },
                            placeholder = "0.00",
                            leadingPrefix = currencySymbol,
                            keyboardType = KeyboardType.Decimal,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )

                        ShiftlyFormTextField(
                            label = "Down Payment",
                            value = downpaymentText,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() || it == '.' }
                                if (filtered.count { it == '.' } <= 1) downpaymentText = filtered
                            },
                            placeholder = "0.00",
                            leadingPrefix = currencySymbol,
                            keyboardType = KeyboardType.Decimal,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ShiftlyFormTextField(
                            label = "Interest Rate (% / mo)",
                            value = interestRateText,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() || it == '.' }
                                if (filtered.count { it == '.' } <= 1) interestRateText = filtered
                            },
                            placeholder = "0",
                            keyboardType = KeyboardType.Decimal,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )

                        ShiftlyFormTextField(
                            label = "Total Terms (Months)",
                            value = termsText,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() }.take(3)
                                termsText = filtered
                            },
                            placeholder = "12",
                            keyboardType = KeyboardType.Number,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ShiftlyFormSelectorField(
                            label = "Avail Date",
                            value = startDate.format(dateFormatter),
                            onClick = { showStartDatePicker = true },
                            leadingIconRes = R.drawable.ic_lucide_calendar,
                            showTrailingIcon = false,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )

                        ShiftlyFormSelectorField(
                            label = "Due Date",
                            value = firstDueDate.format(dateFormatter),
                            onClick = { showDueDatePicker = true },
                            leadingIconRes = R.drawable.ic_lucide_calendar,
                            showTrailingIcon = false,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (parsedTotalPrice > 0.0) {
                        val summaryItems = buildList {
                            add(
                                LoanBreakdownItem(
                                    label = "Monthly Pay",
                                    value = ShiftlyFormatters.formatCurrency(currencySymbol, monthlyPay),
                                    valueColor = Color(0xFFFF9800)
                                )
                            )
                            add(
                                LoanBreakdownItem(
                                    label = "Final Price",
                                    value = ShiftlyFormatters.formatCurrency(currencySymbol, finalPrice),
                                    valueColor = Color(0xFF4CAF50)
                                )
                            )
                            add(
                                LoanBreakdownItem(
                                    label = "Total Interest",
                                    value = run {
                                        val amt = ShiftlyFormatters.formatCurrency(currencySymbol, totalInterest)
                                        if (totalInterest > 0.0 && interestPct != null) {
                                            "$amt (${String.format(locale, "%.1f", interestPct)}%)"
                                        } else {
                                            amt
                                        }
                                    },
                                    valueColor = Color(0xFFFFEB3B)
                                )
                            )
                            add(
                                LoanBreakdownItem(
                                    label = "Remaining Balance",
                                    value = ShiftlyFormatters.formatCurrency(currencySymbol, remainingBalance),
                                    valueColor = Color(0xFFF44336)
                                )
                            )
                            if (parsedTerms > 0) {
                                add(
                                    LoanBreakdownItem(
                                        label = "Estimated End Date",
                                        value = previewLoan.contractEndDate().format(dateFormatter),
                                        valueColor = Color(0xFFFFFFFF)
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.cardElevated,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Summary",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textSecondary
                                )
                                summaryItems.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        LoanSummaryGridCell(
                                            item = pair[0],
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (pair.size > 1) {
                                            LoanSummaryGridCell(
                                                item = pair[1],
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ShiftlyBlueSaveButton(
                    text = "Save",
                    enabled = isValid,
                    onClick = {
                        if (isValid) {
                            onSave(previewLoan)
                        }
                    }
                )
            }
        }
    }

    if (showStartDatePicker) {
        LoanDatePickerDialog(
            title = "Avail Date",
            initialDate = startDate,
            onDismiss = { showStartDatePicker = false },
            onConfirm = { picked ->
                startDate = picked
                if (!dueDateEditedManually) {
                    firstDueDate = picked.plusMonths(1)
                }
                showStartDatePicker = false
            }
        )
    }

    if (showDueDatePicker) {
        LoanDatePickerDialog(
            title = "Due Date",
            initialDate = firstDueDate,
            onDismiss = { showDueDatePicker = false },
            onConfirm = { picked ->
                firstDueDate = picked
                dueDateEditedManually = true
                showDueDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanDatePickerDialog(
    title: String,
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val colors = ShiftlyColors.current
    val initialMillis = remember(initialDate) {
        initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    ShiftlyDialogShell(
        title = title,
        onDismiss = onDismiss,
        actionLabel = "Done",
        onAction = {
            val selected = pickerState.selectedDateMillis?.let { millis ->
                Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            } ?: initialDate
            onConfirm(selected)
        },
        horizontalOuterPadding = 12.dp,
        contentHorizontalPadding = 8.dp
    ) {
        DatePicker(
            state = pickerState,
            title = null,
            headline = null,
            showModeToggle = false,
            colors = DatePickerDefaults.colors(
                containerColor = colors.surface,
                titleContentColor = colors.textPrimary,
                headlineContentColor = colors.textPrimary,
                weekdayContentColor = colors.textSecondary,
                subheadContentColor = colors.textSecondary,
                yearContentColor = colors.textPrimary,
                currentYearContentColor = colors.azureAccent,
                selectedYearContentColor = colors.onAzurePrimary,
                selectedYearContainerColor = colors.azurePrimary,
                dayContentColor = colors.textPrimary,
                disabledDayContentColor = colors.textSecondary.copy(alpha = 0.45f),
                selectedDayContentColor = colors.onAzurePrimary,
                selectedDayContainerColor = colors.azurePrimary,
                todayContentColor = colors.azureAccent,
                todayDateBorderColor = colors.azureAccent
            )
        )
    }
}

@Composable
private fun LoanSummaryGridCell(
    item: LoanBreakdownItem,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = item.label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ).tabular(),
            color = item.valueColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatEditableAmount(value: Double): String {
    val rounded = value.toLong()
    return if (value == rounded.toDouble()) {
        rounded.toString()
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}

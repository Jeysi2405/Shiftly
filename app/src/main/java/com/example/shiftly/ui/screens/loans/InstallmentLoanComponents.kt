package com.example.shiftly.ui.screens.loans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.IosOrange
import com.example.shiftly.ui.theme.MutedText
import com.example.shiftly.ui.theme.NegativeRed
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.OledPureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.SoraFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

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
                imageVector = Icons.Outlined.Notifications,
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
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subline,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = SoraFontFamily).tabular(),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ShiftlyAnimatedIcon(
                imageVector = Icons.Outlined.ChevronRight,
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
    val pillLabel = if (isCompleted) {
        "Completed"
    } else {
        "$monthsLeft mo${if (monthsLeft == 1) "" else "s"} left"
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardElevated,
        border = BorderStroke(1.dp, OledHairlineBorder),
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
                Text(
                    text = loan.gadgetName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Text(
                    text = pillLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ).tabular(),
                    color = if (isCompleted) colors.mintInk else MutedText,
                    maxLines = 1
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
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold
                    ).tabular(),
                    color = if (isCompleted) colors.mintInk else colors.textPrimary
                )

                Text(
                    text = "${ShiftlyFormatters.formatCurrency(currencySymbol, loan.monthlyPay)} / mo",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = SoraFontFamily,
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

    if (status == LoanDueStatus.UPCOMING) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = SoraFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            ).tabular(),
            color = MutedText,
            maxLines = 1
        )
    } else {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(bgColor)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ).tabular(),
                color = textColor,
                maxLines = 1
            )
        }
    }
}

private data class LoanBreakdownItem(
    val label: String,
    val value: String,
    val valueColor: Color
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
                fontFamily = SoraFontFamily,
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
                fontFamily = SoraFontFamily,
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
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(initialAmount))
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
                        fontFamily = SoraFontFamily,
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
                    onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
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
                        leadingIconVector = Icons.Rounded.CalendarToday,
                        leadingIconTint = OledPureWhite,
                        isTabular = true,
                        showChevron = false,
                        modifier = Modifier.weight(1f)
                    )
                    ShiftlyBoldSelectorField(
                        label = "Payment Time",
                        value = selectedTime.format(timeFormatter),
                        onClick = { showTimePicker = true },
                        leadingIconVector = Icons.Rounded.AccessTime,
                        leadingIconTint = OledPureWhite,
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
        ShiftlyDatePickerDialog(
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
        ShiftlyTimePickerDialog(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                selectedTime = LocalTime.of(h, m)
                showTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditInstallmentLoanSheet(
    currencySymbol: String,
    editingLoan: InstallmentLoanEntity? = null,
    editingLoanPayments: List<LoanPaymentEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (InstallmentLoanEntity) -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val today = remember { LocalDate.now() }
    var gadgetName by remember(editingLoan) { mutableStateOf(editingLoan?.gadgetName.orEmpty()) }
    var totalPriceText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.cashPrice?.let { ShiftlyFormatters.formatEditableDecimal(it) }.orEmpty()
        )
    }
    var downpaymentText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.downpayment?.let { ShiftlyFormatters.formatEditableDecimal(it) }.orEmpty()
        )
    }
    var interestRateText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.let { ShiftlyFormatters.formatEditableDecimal(it.interestRatePercent) }.orEmpty()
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
                ShiftlySheetHeader(title = if (editingLoan == null) "Add Loan" else "Edit Loan")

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
                            onValueChange = { totalPriceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                            placeholder = "0.00",
                            leadingPrefix = currencySymbol,
                            keyboardType = KeyboardType.Decimal,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )

                        ShiftlyFormTextField(
                            label = "Down Payment",
                            value = downpaymentText,
                            onValueChange = { downpaymentText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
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
                            onValueChange = { interestRateText = ShiftlyFormatters.filterDecimalInput(it) },
                            placeholder = "0",
                            keyboardType = KeyboardType.Decimal,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )

                        ShiftlyFormTextField(
                            label = "Total Terms (Months)",
                            value = termsText,
                            onValueChange = { termsText = it.filter { ch -> ch.isDigit() }.take(3) },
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
                            leadingIcon = Icons.Outlined.CalendarToday,
                            showTrailingIcon = false,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )

                        ShiftlyFormSelectorField(
                            label = "Due Date",
                            value = firstDueDate.format(dateFormatter),
                            onClick = { showDueDatePicker = true },
                            leadingIcon = Icons.Outlined.CalendarToday,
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
                                    valueColor = Color.White
                                )
                            )
                            add(
                                LoanBreakdownItem(
                                    label = "Final Price",
                                    value = ShiftlyFormatters.formatCurrency(currencySymbol, finalPrice),
                                    valueColor = Color.White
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
                                    valueColor = IosOrange
                                )
                            )
                            add(
                                LoanBreakdownItem(
                                    label = "Remaining Balance",
                                    value = ShiftlyFormatters.formatCurrency(currencySymbol, remainingBalance),
                                    valueColor = Color.White
                                )
                            )
                            if (parsedTerms > 0) {
                                add(
                                    LoanBreakdownItem(
                                        label = "Estimated End Date",
                                        value = previewLoan.contractEndDate().format(dateFormatter),
                                        valueColor = Color.White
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
                                        fontFamily = SoraFontFamily,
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
        ShiftlyDatePickerDialog(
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
        ShiftlyDatePickerDialog(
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
                fontFamily = SoraFontFamily,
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
                fontFamily = SoraFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ).tabular(),
            color = item.valueColor,
            maxLines = 2,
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
    onShowMessage: (String) -> Unit = {}
) {
    val loans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val colors = ShiftlyColors.current

    var showAddLoanSheet by remember { mutableStateOf(false) }
    var editingLoan by remember { mutableStateOf<InstallmentLoanEntity?>(null) }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Active Loans",
            onBack = onBack,
            trailing = {
                ShiftlySecondaryTextButton(
                    text = "New",
                    onClick = { showAddLoanSheet = true },
                    leadingIcon = {
                        ShiftlyAnimatedIcon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.azureAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (attentionLoans.isNotEmpty()) {
                LoanDueReminderBanner(
                    attentionLoans = attentionLoans,
                    currencySymbol = currencySymbol,
                    today = today,
                    dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") },
                    onSelectLoan = onSelectLoan
                )
            }

            if (sortedLoans.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No active loans yet",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                sortedLoans.forEach { entry ->
                    ShiftlySwipeActionRow(
                        shape = RoundedCornerShape(20.dp),
                        startToEndAction = ShiftlySwipeAction(
                            imageVector = Icons.Outlined.Edit,
                            label = "Edit",
                            backgroundColor = colors.azurePrimary,
                            onTrigger = { editingLoan = entry.loan }
                        ),
                        endToStartAction = ShiftlySwipeAction(
                            imageVector = Icons.Outlined.Delete,
                            label = "Delete",
                            backgroundColor = NegativeRed,
                            onTrigger = { loanToDelete = entry }
                        )
                    ) {
                        InstallmentLoanSummaryCard(
                            entry = entry,
                            currencySymbol = currencySymbol,
                            today = today,
                            onClick = { onSelectLoan(entry) }
                        )
                    }
                }
            }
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
                scope.launch {
                    repository.addOrUpdateInstallmentLoan(savedLoan)
                }
                editingLoan = null
                onShowMessage("Loan contract updated")
            }
        )
    }

    loanToDelete?.let { entry ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Loan Contract?",
            message = "This will delete ${entry.loan.gadgetName} and all payment history.",
            confirmLabel = "Delete Contract",
            confirmButtonColor = NegativeRed,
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
    dateFormatter: DateTimeFormatter,
    timeFormatter: DateTimeFormatter,
    zone: ZoneId,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val paidZoned = remember(payment.datePaidMillis, zone) {
        Instant.ofEpochMilli(payment.datePaidMillis).atZone(zone)
    }

    ShiftlySwipeActionRow(
        shape = RoundedCornerShape(14.dp),
        startToEndAction = ShiftlySwipeAction(
            imageVector = Icons.Outlined.Edit,
            label = "Edit",
            backgroundColor = colors.azurePrimary,
            onTrigger = onEdit
        ),
        endToStartAction = ShiftlySwipeAction(
            imageVector = Icons.Outlined.Delete,
            label = "Delete",
            backgroundColor = NegativeRed,
            onTrigger = onDelete
        ),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.cardElevated,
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
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = ShiftlyFormatters.formatCurrency(currencySymbol, payment.amountPaid),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ).tabular(),
                        color = colors.mintInk
                    )
                    Text(
                        text = "${paidZoned.format(dateFormatter)} · ${paidZoned.format(timeFormatter)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = SoraFontFamily).tabular(),
                        color = colors.textSecondary
                    )
                }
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
    onShowMessage: (String) -> Unit = {}
) {
    val loans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val entry = remember(loans, loanId) { loans.firstOrNull { it.loan.id == loanId } }
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val colors = ShiftlyColors.current

    var editingLoan by remember { mutableStateOf<InstallmentLoanEntity?>(null) }
    var loanToDelete by remember { mutableStateOf<InstallmentLoanEntity?>(null) }
    var showPayLoanSheet by remember { mutableStateOf(false) }
    var paymentToEdit by remember { mutableStateOf<LoanPaymentEntity?>(null) }
    var paymentToDelete by remember { mutableStateOf<LoanPaymentEntity?>(null) }

    if (entry == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Loan not found", color = colors.textSecondary)
        }
        return
    }

    val loan = entry.loan
    val isCompleted = entry.actualIsCompleted
    val remaining = entry.actualRemainingBalance

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = loan.gadgetName,
            onBack = onBack,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { editingLoan = loan }) {
                        ShiftlyAnimatedIcon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit Loan",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { loanToDelete = loan }) {
                        ShiftlyAnimatedIcon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Loan",
                            tint = NegativeRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardElevated,
                border = BorderStroke(1.dp, OledHairlineBorder),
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
                        val heroStyle = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        ).tabular()
                        val heroColor = if (isCompleted) colors.mintInk else colors.textPrimary
                        Text(
                            text = buildHeroCurrencyAnnotatedString(
                                formattedAmount = ShiftlyFormatters.formatCurrency(currencySymbol, remaining),
                                style = heroStyle,
                                decimalColor = if (isCompleted) colors.mintInk.copy(alpha = 0.62f) else MutedText
                            ),
                            style = heroStyle,
                            color = heroColor
                        )
                        LoanStatusBadge(
                            loan = loan,
                            isCompleted = isCompleted,
                            today = today,
                            dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
                        )
                    }

                    ShiftlyProgressBar(
                        progress = entry.actualProgressFraction,
                        color = if (isCompleted) colors.mintInk else colors.azureAccent,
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
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.Medium
                            ).tabular(),
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (isCompleted) {
                                "Ended ${loan.contractEndDate().format(remember { DateTimeFormatter.ofPattern("MMM d, yyyy") })}"
                            } else {
                                "Ends ${loan.contractEndDate().format(remember { DateTimeFormatter.ofPattern("MMM d, yyyy") })}"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = SoraFontFamily).tabular(),
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Financial breakdown",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardElevated,
                    border = BorderStroke(1.dp, OledHairlineBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val breakdownItems = remember(loan, entry.actualTotalPaid) {
                        buildList {
                            add(LoanBreakdownItem("Principal", ShiftlyFormatters.formatCurrency(currencySymbol, loan.principal), colors.textPrimary))
                            if (loan.downpayment > 0.0) {
                                add(LoanBreakdownItem("Downpayment", ShiftlyFormatters.formatCurrency(currencySymbol, loan.downpayment), colors.textPrimary))
                            }
                            add(
                                LoanBreakdownItem(
                                    "Interest Rate",
                                    if (loan.interestRatePercent > 0.0) {
                                        "${ShiftlyFormatters.formatEditableDecimal(loan.interestRatePercent)}% / mo"
                                    } else {
                                        "0%"
                                    },
                                    colors.textPrimary
                                )
                            )
                            add(LoanBreakdownItem("Monthly Pay", ShiftlyFormatters.formatCurrency(currencySymbol, loan.monthlyPay), colors.textPrimary))
                            add(LoanBreakdownItem("Terms", "${loan.termsInMonths} months", colors.textPrimary))
                            add(LoanBreakdownItem("Final Price", ShiftlyFormatters.formatCurrency(currencySymbol, loan.finalPrice), colors.textPrimary))
                            add(
                                LoanBreakdownItem(
                                    "Total Interest",
                                    if (loan.totalInterest > 0.0) ShiftlyFormatters.formatCurrency(currencySymbol, loan.totalInterest) else ShiftlyFormatters.formatCurrency(currencySymbol, 0.0),
                                    if (loan.totalInterest > 0.0) colors.iosOrange else colors.mintInk
                                )
                            )
                            add(LoanBreakdownItem("Total Paid", ShiftlyFormatters.formatCurrency(currencySymbol, entry.actualTotalPaid), colors.mintInk))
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

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Payment History",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                if (entry.payments.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.cardElevated,
                        border = BorderStroke(1.dp, OledHairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No payments recorded yet",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = SoraFontFamily),
                                color = colors.textSecondary
                            )
                        }
                    }
                } else {
                    entry.payments.sortedByDescending { it.datePaidMillis }.forEach { payment ->
                        LoanPaymentRowItem(
                            payment = payment,
                            currencySymbol = currencySymbol,
                            dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") },
                            timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") },
                            zone = remember { ZoneId.systemDefault() },
                            onEdit = { paymentToEdit = payment },
                            onDelete = { paymentToDelete = payment }
                        )
                    }
                }
            }

            if (!isCompleted) {
                Button(
                    onClick = { showPayLoanSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = OledPureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Pay Loan",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }
    }

    if (showPayLoanSheet) {
        val suggestedAmount = minOf(loan.monthlyPay, remaining).takeIf { it > 0.0 } ?: loan.monthlyPay
        LoanPaymentEditorBottomSheet(
            title = "Pay Loan for ${loan.gadgetName}",
            actionLabel = "Pay Loan",
            currencySymbol = currencySymbol,
            initialAmount = suggestedAmount,
            initialDateTimeMillis = System.currentTimeMillis(),
            onDismiss = { showPayLoanSheet = false },
            onSave = { amountPaid, datePaidMillis ->
                scope.launch {
                    repository.markLoanMonthAsPaid(loan.id, amountPaid, datePaidMillis)
                }
                showPayLoanSheet = false
                onShowMessage("Payment recorded")
            }
        )
    }

    paymentToEdit?.let { payment ->
        LoanPaymentEditorBottomSheet(
            title = "Edit Payment",
            actionLabel = "Update Payment",
            currencySymbol = currencySymbol,
            initialAmount = payment.amountPaid,
            initialDateTimeMillis = payment.datePaidMillis,
            onDismiss = { paymentToEdit = null },
            onSave = { newAmount, newTime ->
                scope.launch {
                    repository.updateLoanPayment(payment.copy(amountPaid = newAmount, datePaidMillis = newTime))
                }
                paymentToEdit = null
                onShowMessage("Payment updated")
            }
        )
    }

    paymentToDelete?.let { payment ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Payment?",
            message = "Delete this payment record?",
            confirmLabel = "Delete",
            confirmButtonColor = NegativeRed,
            onConfirm = {
                scope.launch {
                    repository.deleteLoanPayment(loan, payment)
                }
                paymentToDelete = null
                onShowMessage("Payment record deleted")
            },
            onDismiss = { paymentToDelete = null }
        )
    }

    loanToDelete?.let { targetLoan ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Loan Contract?",
            message = "This will delete ${targetLoan.gadgetName} and all payment history.",
            confirmLabel = "Delete Contract",
            confirmButtonColor = NegativeRed,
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

    editingLoan?.let { targetLoan ->
        AddEditInstallmentLoanSheet(
            currencySymbol = currencySymbol,
            editingLoan = targetLoan,
            editingLoanPayments = entry.payments,
            onDismiss = { editingLoan = null },
            onSave = { savedLoan ->
                scope.launch {
                    repository.addOrUpdateInstallmentLoan(savedLoan)
                }
                editingLoan = null
                onShowMessage("Loan contract updated")
            }
        )
    }
}

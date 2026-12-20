package com.example.shiftly.ui.screens.loans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyGlassCard
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetCloseIconButton
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.ShiftlyHeroAmountField
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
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
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subline,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily).tabular(),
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
        border = BorderStroke(1.dp, colors.border),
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
                        fontFamily = TikTokSansFontFamily,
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
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ).tabular(),
                    color = if (isCompleted) colors.mintInk else colors.textMuted,
                    maxLines = 1
                )
            }

            val remainingAmountStyle = MaterialTheme.typography.titleSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Bold
            ).tabular()
            val progressPct = (entry.actualProgressFraction * 100f).roundToInt().coerceIn(0, 100)
            val paidCount = if (isCompleted) loan.termsInMonths else loan.paidMonthsClamped
            val progressContext = "${paidCount} of ${loan.termsInMonths} paid · ${progressPct}%"
            val nextDueLabel = if (isCompleted) {
                "Paid off"
            } else {
                "Due ${loan.nextDueDate().format(remember { DateTimeFormatter.ofPattern("MMM d") })}"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isCompleted) {
                    Text(
                        text = "Balance settled",
                        style = remainingAmountStyle,
                        color = colors.mintInk
                    )
                } else {
                    val remainingAnnotated = buildAnnotatedString {
                        append(
                            buildHeroCurrencyAnnotatedString(
                                formattedAmount = ShiftlyFormatters.formatCurrency(currencySymbol, remaining),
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
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = "${ShiftlyFormatters.formatCurrency(currencySymbol, loan.monthlyPay)}/mo",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium
                    ).tabular(),
                    color = colors.textSecondary
                )
            }

            ShiftlyProgressBar(
                progress = entry.actualProgressFraction,
                color = progressColor,
                trackColor = colors.progressTrack,
                height = 6.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = progressContext,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ).tabular(),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = nextDueLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ).tabular(),
                    color = if (status == LoanDueStatus.OVERDUE) colors.coralInk else colors.textMuted,
                    maxLines = 1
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

    if (status == LoanDueStatus.UPCOMING) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            ).tabular(),
            color = colors.textMuted,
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
                    fontFamily = TikTokSansFontFamily,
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
                fontFamily = TikTokSansFontFamily,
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
                fontFamily = TikTokSansFontFamily,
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
    actionLabel: String = "Log Payment",
    currencySymbol: String,
    initialAmount: Double,
    initialDateTimeMillis: Long,
    availableWallets: List<String> = listOf("Cash"),
    initialWalletName: String = "Cash",
    onDismiss: () -> Unit,
    onSave: (amountPaid: Double, datePaidMillis: Long, walletName: String) -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val zone = remember { ZoneId.systemDefault() }
    val initialZoned = remember(initialDateTimeMillis) {
        Instant.ofEpochMilli(initialDateTimeMillis).atZone(zone)
    }

    var amountText by remember(initialAmount) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(initialAmount))
    }
    var selectedDate by remember { mutableStateOf(initialZoned.toLocalDate()) }
    var selectedWallet by remember(initialWalletName) {
        mutableStateOf(initialWalletName.ifBlank { "Cash" })
    }
    val preservedTime = remember(initialDateTimeMillis) { initialZoned.toLocalTime() }

    var showDatePicker by remember { mutableStateOf(false) }
    var showWalletPicker by remember { mutableStateOf(false) }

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
                .shiftlySheetEntrance()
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
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )

                ShiftlyHeroAmountField(
                    label = "Payment Amount",
                    value = amountText,
                    onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                    currencySymbol = currencySymbol,
                    placeholder = "0.00"
                )

                ShiftlyBoldSelectorField(
                    label = "Payment Date",
                    value = selectedDate.format(dateFormatter),
                    onClick = { showDatePicker = true },
                    leadingIconVector = Icons.Rounded.CalendarToday,
                    leadingIconTint = colors.textPrimary,
                    isTabular = true,
                    showChevron = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ShiftlyFormSelectorField(
                    label = "Wallet",
                    value = selectedWallet,
                    onClick = { showWalletPicker = true },
                    showTrailingIcon = true
                )

                Spacer(modifier = Modifier.height(2.dp))

                ShiftlySheetBottomButtons(
                    onCancel = onDismiss,
                    onAction = {
                        val amount = parsedAmount ?: return@ShiftlySheetBottomButtons
                        val newZoned = ZonedDateTime.of(selectedDate, preservedTime, zone)
                        onSave(amount, newZoned.toInstant().toEpochMilli(), selectedWallet)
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

    if (showWalletPicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Select Wallet",
            options = availableWallets.ifEmpty { listOf("Cash") },
            selectedOption = selectedWallet,
            optionLabel = { it },
            onSelect = {
                selectedWallet = it
                showWalletPicker = false
            },
            onDismiss = { showWalletPicker = false }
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
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                ShiftlySheetHeader(
                    title = if (editingLoan == null) "Add Loan" else "Edit Loan",
                    trailingContent = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                LoanEditorFormContent(
                    currencySymbol = currencySymbol,
                    editingLoan = editingLoan,
                    editingLoanPayments = editingLoanPayments,
                    saveButtonText = if (editingLoan == null) "Add Loan" else "Save",
                    onSave = onSave,
                    scrollModifier = Modifier.weight(1f, fill = false)
                )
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
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Edit Loan",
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                LoanEditorFormContent(
                    currencySymbol = currencySymbol,
                    editingLoan = entry.loan,
                    editingLoanPayments = entry.payments,
                    saveButtonText = "Save",
                    onSave = { savedLoan ->
                        scope.launch {
                            repository.addOrUpdateInstallmentLoan(savedLoan)
                        }
                        onShowMessage("Loan contract updated")
                        onBack()
                    },
                    scrollModifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LoanEditorFormContent(
    currencySymbol: String,
    editingLoan: InstallmentLoanEntity?,
    editingLoanPayments: List<LoanPaymentEntity>,
    saveButtonText: String,
    onSave: (InstallmentLoanEntity) -> Unit,
    scrollModifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }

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
    var monthlyInstallmentText by remember(editingLoan) {
        mutableStateOf(
            editingLoan?.let { ShiftlyFormatters.formatEditableDecimal(it.monthlyPay) }.orEmpty()
        )
    }
    var termsText by remember(editingLoan) {
        mutableStateOf(editingLoan?.termsInMonths?.toString() ?: "12")
    }
    var noteText by remember(editingLoan) {
        mutableStateOf(editingLoan?.note.orEmpty())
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

                Column(
                    modifier = scrollModifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShiftlyFormTextField(
                        label = "Product Name",
                        value = gadgetName,
                        onValueChange = { gadgetName = it },
                        placeholder = "e.g., Laptop"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ShiftlyFormTextField(
                            label = "Total Price",
                            value = totalPriceText,
                            onValueChange = { totalPriceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                            placeholder = "0.00",
                            leadingPrefix = currencySymbol,
                            keyboardType = KeyboardType.Decimal,
                            isTabular = true,
                            modifier = Modifier.weight(1f)
                        )

                        ShiftlyFormTextField(
                            label = "Down Payment",
                            value = downpaymentText,
                            onValueChange = { downpaymentText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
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
                            label = "Monthly Installment",
                            value = monthlyInstallmentText,
                            onValueChange = { monthlyInstallmentText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                            placeholder = "0.00",
                            leadingPrefix = currencySymbol,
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

                    LoanMultilineNoteField(
                        label = "Note (Optional)",
                        value = noteText,
                        onValueChange = { noteText = it },
                        placeholder = "Account number, reference ID, lender info..."
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ShiftlyFormSelectorField(
                            label = "Start Date",
                            value = startDate.format(dateFormatter),
                            onClick = { showStartDatePicker = true },
                            leadingIcon = Icons.Outlined.CalendarToday,
                            showTrailingIcon = false,
                            isTabular = true,
                            horizontalPadding = 12.dp,
                            iconSpacing = 8.dp,
                            valueFontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )

                        ShiftlyFormSelectorField(
                            label = "Due Date",
                            value = formatOrdinalDayOfMonth(dueDayOfMonth),
                            onClick = { showDueDatePicker = true },
                            leadingIcon = Icons.Outlined.CalendarToday,
                            showTrailingIcon = false,
                            isTabular = true,
                            horizontalPadding = 12.dp,
                            iconSpacing = 8.dp,
                            valueFontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (parsedTotalPrice > parsedDownpayment && parsedMonthlyInstallment > 0.0 && parsedTerms > 0) {
                        val hasInterest = totalInterest > 0.0005
                        val showRemainingBalance = editingLoan != null || parsedDownpayment > 0.0
                        val endDateInGrid = !showRemainingBalance && parsedTerms > 0
                        val derivedRateLabel = if (hasInterest) {
                            "${ShiftlyFormatters.formatEditableDecimal(monthlyRatePercent)}%/mo · ${ShiftlyFormatters.formatEditableDecimal(totalRatePercent)}% total"
                        } else {
                            "0%"
                        }
                        val summaryItems = buildList {
                            add(
                                LoanBreakdownItem(
                                    label = "Total Payable",
                                    value = ShiftlyFormatters.formatCurrency(currencySymbol, totalPayable),
                                    valueColor = colors.textPrimary
                                )
                            )
                            add(
                                LoanBreakdownItem(
                                    label = "Total Interest",
                                    value = ShiftlyFormatters.formatCurrency(currencySymbol, totalInterest),
                                    valueColor = if (hasInterest) colors.iosOrange else colors.textPrimary
                                )
                            )
                            add(
                                LoanBreakdownItem(
                                    label = "Interest Rate",
                                    value = derivedRateLabel,
                                    valueColor = if (hasInterest) colors.iosOrange else colors.textPrimary
                                )
                            )
                            if (showRemainingBalance) {
                                add(
                                    LoanBreakdownItem(
                                        label = "Remaining Balance",
                                        value = ShiftlyFormatters.formatCurrency(currencySymbol, remainingBalance),
                                        valueColor = colors.textPrimary
                                    )
                                )
                            } else if (endDateInGrid) {
                                add(
                                    LoanBreakdownItem(
                                        label = "End of Contract",
                                        value = previewLoan.contractEndDate().format(dateFormatter),
                                        valueColor = colors.textPrimary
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
                                        fontFamily = TikTokSansFontFamily,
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
                                            currencySymbol = currencySymbol,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (pair.size > 1) {
                                            LoanSummaryGridCell(
                                                item = pair[1],
                                                currencySymbol = currencySymbol,
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                                if (showRemainingBalance && parsedTerms > 0) {
                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = colors.border
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "End of Contract",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            ),
                                            color = colors.textSecondary
                                        )
                                        Text(
                                            text = previewLoan.contractEndDate().format(dateFormatter),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ).tabular(),
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ShiftlyBlueSaveButton(
                    text = saveButtonText,
                    enabled = isValid,
                    onClick = {
                        if (isValid) {
                            onSave(previewLoan)
                        }
                    }
                )

    if (showStartDatePicker) {
        ShiftlyDatePickerDialog(
            title = "Start Date",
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
private fun LoanSummaryGridCell(
    item: LoanBreakdownItem,
    currencySymbol: String = "",
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val valueStyle = MaterialTheme.typography.titleMedium.copy(
        fontFamily = TikTokSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ).tabular()
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = item.label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        val isPlainCurrency = currencySymbol.isNotEmpty() &&
            item.value.startsWith(currencySymbol) &&
            !item.value.contains('(')
        if (isPlainCurrency) {
            Text(
                text = buildHeroCurrencyAnnotatedString(
                    formattedAmount = item.value,
                    style = valueStyle,
                    decimalColor = colors.textMuted
                ),
                style = valueStyle,
                color = item.valueColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Text(
                text = item.value,
                style = valueStyle,
                color = item.valueColor,
                maxLines = 2,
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
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val colors = ShiftlyColors.current

    var showAddLoanSheet by remember { mutableStateOf(false) }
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
    val totalRemaining = remember(activeLoans) {
        activeLoans.sumOf { it.actualRemainingBalance }
    }
    val totalMonthlyCommitment = remember(activeLoans) {
        activeLoans.sumOf { it.loan.monthlyPay }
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
            ShiftlyGlassCard(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Remaining",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )
                        Text(
                            text = "${activeLoans.size} active",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textMuted
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val heroStyle = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp
                        ).tabular()
                        Text(
                            text = buildHeroCurrencyAnnotatedString(
                                formattedAmount = ShiftlyFormatters.formatCurrency(currencySymbol, totalRemaining),
                                style = heroStyle,
                                decimalColor = colors.textMuted
                            ),
                            style = heroStyle,
                            color = colors.textPrimary
                        )

                        Text(
                            text = "${ShiftlyFormatters.formatCurrency(currencySymbol, totalMonthlyCommitment)}/mo",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ).tabular(),
                            color = colors.textSecondary
                        )
                    }
                }
            }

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
                            fontFamily = TikTokSansFontFamily,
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
                            onTrigger = { onEditLoan(entry.loan) }
                        ),
                        endToStartAction = ShiftlySwipeAction(
                            imageVector = Icons.Outlined.Delete,
                            label = "Delete",
                            backgroundColor = colors.coralBright,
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

    loanToDelete?.let { entry ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Loan Contract?",
            message = "This will delete ${entry.loan.gadgetName} and all payment history.",
            confirmLabel = "Delete Contract",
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
            backgroundColor = colors.coralBright,
            onTrigger = onDelete
        ),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.cardElevated,
            border = BorderStroke(1.dp, colors.border),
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
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ).tabular(),
                        color = colors.mintInk
                    )
                    Text(
                        text = "${paidZoned.format(dateFormatter)} · ${paidZoned.format(timeFormatter)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily).tabular(),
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
    onEditLoan: (InstallmentLoanEntity) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val loans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val wallets by repository.allWallets.collectAsStateWithLifecycle(initialValue = emptyList())
    val walletNames = remember(wallets) {
        wallets.map { it.name }.ifEmpty { listOf("Cash", "GCash", "Maya", "Bank") }
    }
    val entry = remember(loans, loanId) { loans.firstOrNull { it.loan.id == loanId } }
    val activeLoans = remember(loans) { loans.filter { !it.actualIsCompleted && it.actualRemainingBalance > 0.009 } }
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val colors = ShiftlyColors.current

    var loanToDelete by remember { mutableStateOf<InstallmentLoanEntity?>(null) }
    var showPayLoanSheet by remember { mutableStateOf(false) }
    var showPayoffSimulator by remember { mutableStateOf(false) }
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
                    IconButton(onClick = { onEditLoan(loan) }) {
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
                            tint = colors.coralInk,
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
                border = BorderStroke(1.dp, colors.border),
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
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        ).tabular()
                        val heroColor = if (isCompleted) colors.mintInk else colors.textPrimary
                        Text(
                            text = buildHeroCurrencyAnnotatedString(
                                formattedAmount = ShiftlyFormatters.formatCurrency(currencySymbol, remaining),
                                style = heroStyle,
                                decimalColor = if (isCompleted) colors.mintInk.copy(alpha = 0.62f) else colors.textMuted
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
                        trackColor = colors.progressTrack,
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
                                fontFamily = TikTokSansFontFamily,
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
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily).tabular(),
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
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardElevated,
                    border = BorderStroke(1.dp, colors.border),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val breakdownItems = remember(loan, entry.actualTotalPaid, colors) {
                        buildList {
                            add(LoanBreakdownItem("Principal", ShiftlyFormatters.formatCurrency(currencySymbol, loan.principal), colors.textPrimary))
                            if (loan.downpayment > 0.0) {
                                add(LoanBreakdownItem("Downpayment", ShiftlyFormatters.formatCurrency(currencySymbol, loan.downpayment), colors.textPrimary))
                            }
                            add(
                                LoanBreakdownItem(
                                    "Interest Rate",
                                    if (loan.interestRatePercent > 0.0) {
                                        val totalPct = loan.interestPercent ?: 0.0
                                        "${ShiftlyFormatters.formatEditableDecimal(loan.interestRatePercent)}%/mo · ${ShiftlyFormatters.formatEditableDecimal(totalPct)}% total"
                                    } else {
                                        "0%"
                                    },
                                    colors.textPrimary
                                )
                            )
                            add(LoanBreakdownItem("Monthly Pay", ShiftlyFormatters.formatCurrency(currencySymbol, loan.monthlyPay), colors.textPrimary))
                            add(LoanBreakdownItem("Terms", "${loan.termsInMonths} months", colors.textPrimary))
                            add(
                                LoanBreakdownItem(
                                    "End of Contract",
                                    loan.contractEndDate().format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                                    colors.textPrimary
                                )
                            )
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

            if (!isCompleted) {
                Button(
                    onClick = { showPayLoanSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Pay Loan",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )
                }

                Button(
                    onClick = { showPayoffSimulator = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.cardElevated,
                        contentColor = colors.azureAccent
                    ),
                    border = BorderStroke(1.dp, colors.border),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Payoff Simulator",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    )
                }
            }

            if (loan.note.isNotBlank()) {
                LoanDetailNoteSection(note = loan.note)
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Payment History",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = TikTokSansFontFamily,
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
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No payments recorded yet",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TikTokSansFontFamily),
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
        }
    }

    if (showPayLoanSheet) {
        val suggestedAmount = minOf(loan.monthlyPay, remaining).takeIf { it > 0.0 } ?: loan.monthlyPay
        LoanPaymentEditorBottomSheet(
            title = "Log Payment · ${loan.gadgetName}",
            actionLabel = "Log Payment",
            currencySymbol = currencySymbol,
            initialAmount = suggestedAmount,
            initialDateTimeMillis = System.currentTimeMillis(),
            availableWallets = walletNames,
            initialWalletName = "Cash",
            onDismiss = { showPayLoanSheet = false },
            onSave = { amountPaid, datePaidMillis, walletName ->
                scope.launch {
                    repository.markLoanMonthAsPaid(loan.id, amountPaid, datePaidMillis, walletName)
                }
                showPayLoanSheet = false
                onShowMessage("Payment recorded ($walletName)")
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
            title = "Edit Payment",
            actionLabel = "Update Payment",
            currencySymbol = currencySymbol,
            initialAmount = payment.amountPaid,
            initialDateTimeMillis = payment.datePaidMillis,
            availableWallets = walletNames,
            initialWalletName = payment.walletName,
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
            title = "Delete Payment?",
            message = "Delete this payment record?",
            confirmLabel = "Delete",
            confirmButtonColor = colors.coralBright,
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
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
            color = colors.textSecondary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .clip(shape)
                .background(colors.inputSurface)
                .border(1.dp, colors.inputBorder, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontSize = 14.sp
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
                    fontFamily = TikTokSansFontFamily,
                    fontSize = 14.sp,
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
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .shiftlyPressClickable {
                        clipboardManager.setText(AnnotatedString(note))
                        copied = true
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                    contentDescription = if (copied) "Copied" else "Copy note",
                    tint = if (copied) colors.mintInk else colors.azureAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (copied) "Copied" else "Copy",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = if (copied) colors.mintInk else colors.azureAccent
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardElevated,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            SelectionContainer {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = TikTokSansFontFamily,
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

@Composable
internal fun LoanDueDayPickerDialog(
    selectedDay: Int,
    onDismiss: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    val colors = ShiftlyColors.current
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.cardElevated,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Due Day of Month",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                val rows = (1..31).toList().chunked(7)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                        .heightIn(min = 40.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) colors.azurePrimary else Color.Transparent)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) colors.azurePrimary else colors.border,
                                            shape = CircleShape
                                        )
                                        .shiftlyPressClickable { onSelectDay(day) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = TikTokSansFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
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

@Composable
private fun LoanPayoffSimulatorSheet(
    entry: InstallmentLoanWithPayments,
    activeLoans: List<InstallmentLoanWithPayments>,
    currencySymbol: String,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val loan = entry.loan
    val remaining = entry.actualRemainingBalance
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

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

    ShiftlyToolSheetContainer(
        title = "Payoff Simulator",
        onDismiss = onDismiss,
        trailingContent = {
            ShiftlySheetCloseIconButton(onClick = onDismiss)
        }
    ) {
        Text(
            text = "Simulate extra payments for ${loan.gadgetName} without changing saved records.",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
            color = colors.textSecondary
        )

        ShiftlyFormTextField(
            label = "Extra Monthly Payment (+/mo)",
            value = extraMonthlyText,
            onValueChange = { extraMonthlyText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        Slider(
            value = extraMonthly.toFloat().coerceIn(0f, maxSliderExtra),
            onValueChange = { value ->
                extraMonthlyText = if (value <= 0.5f) "" else value.toInt().toString()
            },
            valueRange = 0f..maxSliderExtra,
            colors = SliderDefaults.colors(
                thumbColor = colors.azureAccent,
                activeTrackColor = colors.azureAccent,
                inactiveTrackColor = colors.border
            )
        )

        ShiftlyFormTextField(
            label = "One-Time Lump Sum",
            value = lumpSumText,
            onValueChange = { lumpSumText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardElevated,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SimulatorMetricRow(
                    label = "Months Saved",
                    value = if (monthsSaved == 1) "1 month" else "$monthsSaved months",
                    valueColor = if (monthsSaved > 0) colors.mintInk else colors.textPrimary
                )
                HorizontalDivider(thickness = 1.dp, color = colors.border)
                SimulatorMetricRow(
                    label = "Updated End of Contract",
                    value = updatedEndDate.format(dateFormatter),
                    valueColor = colors.textPrimary
                )
                HorizontalDivider(thickness = 1.dp, color = colors.border)
                SimulatorMetricRow(
                    label = "Est. Interest / Balance Reduced",
                    value = ShiftlyFormatters.formatCurrency(currencySymbol, estInterestSaved + balanceReduced),
                    valueColor = if (estInterestSaved + balanceReduced > 0.0005) colors.mintInk else colors.textPrimary
                )
            }
        }

        if (activeLoans.size > 1) {
            val snowballOrder = remember(activeLoans) {
                activeLoans.sortedBy { it.actualRemainingBalance }.joinToString(" → ") { it.loan.gadgetName }
            }
            val avalancheOrder = remember(activeLoans) {
                activeLoans.sortedByDescending { it.loan.interestRatePercent }.joinToString(" → ") { it.loan.gadgetName }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.cardElevated,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SNOWBALL VS. AVALANCHE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = "Snowball (smallest first): $snowballOrder",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Avalanche (highest rate first): $avalancheOrder",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SimulatorMetricRow(
    label: String,
    value: String,
    valueColor: Color
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
            color = colors.textMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Bold
            ).tabular(),
            color = valueColor
        )
    }
}

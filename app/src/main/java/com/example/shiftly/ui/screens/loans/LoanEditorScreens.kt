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
    val dividerColor = colors.divider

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
                enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(
                    com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                ),
                exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(
                    com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                )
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
                enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(
                    com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                ),
                exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(
                    com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                )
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
internal fun LoanFlatInputRow(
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
internal fun LoanFlatSelectorCell(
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
                                        .clip(RoundedCornerShape(18.dp))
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

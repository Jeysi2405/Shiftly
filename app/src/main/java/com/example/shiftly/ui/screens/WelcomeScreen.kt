package com.example.shiftly.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.content.ContextCompat
import com.example.shiftly.R
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.toUtcMillis
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.screens.profile.LegalInfoBottomSheet
import com.example.shiftly.ui.screens.profile.LegalTopic
import com.example.shiftly.ui.theme.ObsidianBackground
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class FirstLaunchSetupResult(
    val hourlyRate: Double,
    val scheduledTimePreset: ShiftTimePreset,
    val activeLoans: List<InstallmentLoanEntity>,
    val notificationsEnabled: Boolean
)

private enum class FirstLaunchStep(val index: Int) {
    RATE_AND_SCHEDULE(0),
    ACTIVE_LOANS(1),
    NOTIFICATIONS(2),
    LEGAL_AGREEMENTS(3),
    WELCOME_ANIMATION(4)
}

private fun filterDecimal(raw: String, current: String): String {
    val filtered = raw.filter { it.isDigit() || it == '.' }
    return if (filtered.count { it == '.' } <= 1) filtered else current
}

private fun formatCompact12h(hour24: Int, minute: Int): String {
    val h24 = hour24.coerceIn(0, 23)
    val m = minute.coerceIn(0, 59)
    val isPm = h24 >= 12
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    val amPm = if (isPm) "PM" else "AM"
    return if (m == 0) "$h12 $amPm" else "$h12:${m.toString().padStart(2, '0')} $amPm"
}

@Composable
fun FirstLaunchFlowScreen(
    onPersistSetup: (FirstLaunchSetupResult) -> Unit,
    onFlowCompleted: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val today = remember { LocalDate.now() }

    var currentStep by rememberSaveable { mutableStateOf(FirstLaunchStep.RATE_AND_SCHEDULE) }

    // Step 1 state: Hourly Rate & Scheduled Time
    var rateInput by rememberSaveable { mutableStateOf("") }
    var startHour by rememberSaveable { mutableIntStateOf(9) }
    var startMinute by rememberSaveable { mutableIntStateOf(0) }
    var endHour by rememberSaveable { mutableIntStateOf(17) }
    var endMinute by rememberSaveable { mutableIntStateOf(0) }
    var step1Error by remember { mutableStateOf<String?>(null) }

    // Step 2 state: Active Loans
    val addedLoans = remember { mutableStateListOf<InstallmentLoanEntity>() }
    var loanName by rememberSaveable { mutableStateOf("") }
    var loanTotalPrice by rememberSaveable { mutableStateOf("") }
    var loanDownpayment by rememberSaveable { mutableStateOf("") }
    var loanInterestRate by rememberSaveable { mutableStateOf("") }
    var loanTerms by rememberSaveable { mutableStateOf("12") }
    var loanStartEpochDay by rememberSaveable { mutableStateOf(today.toEpochDay()) }
    var loanDueEpochDay by rememberSaveable { mutableStateOf(today.plusMonths(1).toEpochDay()) }
    var loanDueManuallyEdited by rememberSaveable { mutableStateOf(false) }

    // Step 3 state: Notifications
    val initialNotificationsGranted = remember(context) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }
    var notificationsEnabled by rememberSaveable { mutableStateOf(false) }
    var notificationStatusNote by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
        notificationStatusNote = if (granted) {
            "Notifications enabled"
        } else {
            "Permission not granted. You can enable this later in Settings."
        }
    }

    // Step 4 state: Legal Agreements sheet viewer
    var activeLegalTopic by remember { mutableStateOf<LegalTopic?>(null) }

    // Step 1/2 pickers
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var showLoanStartDatePicker by remember { mutableStateOf(false) }
    var showLoanDueDatePicker by remember { mutableStateOf(false) }

    fun buildCurrentLoanDraft(): InstallmentLoanEntity? {
        val cleanName = loanName.trim()
        val total = loanTotalPrice.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
        val down = loanDownpayment.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        val terms = loanTerms.toIntOrNull()?.takeIf { it > 0 } ?: return null
        if (cleanName.isEmpty() || total <= down) return null

        val rate = loanInterestRate.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        val principal = (total - down).coerceAtLeast(0.0)
        val totalInterest = principal * (rate / 100.0) * terms
        val finalPrice = principal + totalInterest
        val monthlyPay = finalPrice / terms
        val startDate = LocalDate.ofEpochDay(loanStartEpochDay)
        val firstDue = LocalDate.ofEpochDay(loanDueEpochDay)

        return InstallmentLoanEntity(
            id = 0L,
            gadgetName = cleanName,
            cashPrice = total,
            downpayment = down,
            installmentPerMonth = monthlyPay,
            termsInMonths = terms,
            paidMonths = 0,
            startDateMillis = startDate.toUtcMillis(),
            monthlyDueDay = firstDue.dayOfMonth,
            firstDueDateMillis = firstDue.toUtcMillis(),
            interestRatePercent = rate,
            isMonthlyInterestRate = true
        )
    }

    fun clearLoanDraft() {
        loanName = ""
        loanTotalPrice = ""
        loanDownpayment = ""
        loanInterestRate = ""
        loanTerms = "12"
        loanStartEpochDay = today.toEpochDay()
        loanDueEpochDay = today.plusMonths(1).toEpochDay()
        loanDueManuallyEdited = false
    }

    BackHandler(enabled = currentStep != FirstLaunchStep.WELCOME_ANIMATION) {
        when (currentStep) {
            FirstLaunchStep.ACTIVE_LOANS -> currentStep = FirstLaunchStep.RATE_AND_SCHEDULE
            FirstLaunchStep.NOTIFICATIONS -> currentStep = FirstLaunchStep.ACTIVE_LOANS
            FirstLaunchStep.LEGAL_AGREEMENTS -> currentStep = FirstLaunchStep.NOTIFICATIONS
            else -> Unit
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WelcomeDarkNavyBackdrop()

        if (currentStep == FirstLaunchStep.WELCOME_ANIMATION) {
            ShiftlyClockMorphWelcomeOverlay(
                onFinished = onFlowCompleted
            )
        } else {
            // Sequential bottom sheet anchored to the bottom of the OLED canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.48f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .smokedGlassSheet(shape = SmokedSheetTopShape)
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(top = 12.dp, bottom = 22.dp)
                    ) {
                        // Subtle drag pill + step indicator
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 36.dp, height = 4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.28f))
                            )
                            FirstLaunchStepIndicator(
                                currentStep = currentStep.index,
                                totalSteps = 4
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        AnimatedContent(
                            targetState = currentStep,
                            transitionSpec = {
                                val forward = targetState.index >= initialState.index
                                if (forward) {
                                    (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                        slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 6 }) togetherWith
                                        (fadeOut(tween(150)) +
                                            slideOutHorizontally(tween(180)) { -it / 8 })
                                } else {
                                    (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                        slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 6 }) togetherWith
                                        (fadeOut(tween(150)) +
                                            slideOutHorizontally(tween(180)) { it / 8 })
                                }
                            },
                            label = "firstLaunchSheetStep"
                        ) { step ->
                            when (step) {
                                FirstLaunchStep.RATE_AND_SCHEDULE -> {
                                    RateAndScheduleStepContent(
                                        rateInput = rateInput,
                                        onRateInputChange = {
                                            rateInput = filterDecimal(it, rateInput)
                                            step1Error = null
                                        },
                                        startHour = startHour,
                                        startMinute = startMinute,
                                        endHour = endHour,
                                        endMinute = endMinute,
                                        validationError = step1Error,
                                        onPickStartTime = { showStartTimePicker = true },
                                        onPickEndTime = { showEndTimePicker = true },
                                        onNext = {
                                            val parsedRate = rateInput.toDoubleOrNull()
                                            if (parsedRate == null || !parsedRate.isFinite() || parsedRate <= 0.0) {
                                                step1Error = "Please enter a valid hourly rate above 0."
                                            } else {
                                                step1Error = null
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                currentStep = FirstLaunchStep.ACTIVE_LOANS
                                            }
                                        }
                                    )
                                }

                                FirstLaunchStep.ACTIVE_LOANS -> {
                                    val draftLoan = buildCurrentLoanDraft()
                                    ActiveLoansStepContent(
                                        addedLoansCount = addedLoans.size,
                                        loanName = loanName,
                                        onLoanNameChange = { loanName = it },
                                        totalPriceText = loanTotalPrice,
                                        onTotalPriceChange = { loanTotalPrice = filterDecimal(it, loanTotalPrice) },
                                        downpaymentText = loanDownpayment,
                                        onDownpaymentChange = { loanDownpayment = filterDecimal(it, loanDownpayment) },
                                        interestRateText = loanInterestRate,
                                        onInterestRateChange = { loanInterestRate = filterDecimal(it, loanInterestRate) },
                                        termsText = loanTerms,
                                        onTermsChange = { loanTerms = it.filter { ch -> ch.isDigit() }.take(3) },
                                        startDate = LocalDate.ofEpochDay(loanStartEpochDay),
                                        dueDate = LocalDate.ofEpochDay(loanDueEpochDay),
                                        canAddCurrentLoan = draftLoan != null,
                                        onPickStartDate = { showLoanStartDatePicker = true },
                                        onPickDueDate = { showLoanDueDatePicker = true },
                                        onAddAnotherLoan = {
                                            draftLoan?.let {
                                                addedLoans.add(it)
                                                clearLoanDraft()
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        },
                                        onBack = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            currentStep = FirstLaunchStep.RATE_AND_SCHEDULE
                                        },
                                        onSkipOrNext = {
                                            draftLoan?.let {
                                                addedLoans.add(it)
                                                clearLoanDraft()
                                            }
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            currentStep = FirstLaunchStep.NOTIFICATIONS
                                        }
                                    )
                                }

                                FirstLaunchStep.NOTIFICATIONS -> {
                                    NotificationsStepContent(
                                        notificationsEnabled = notificationsEnabled,
                                        statusNote = notificationStatusNote,
                                        onToggleNotifications = { enable ->
                                            if (enable) {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                    ContextCompat.checkSelfPermission(
                                                        context,
                                                        Manifest.permission.POST_NOTIFICATIONS
                                                    ) != PackageManager.PERMISSION_GRANTED
                                                ) {
                                                    notificationPermissionLauncher.launch(
                                                        Manifest.permission.POST_NOTIFICATIONS
                                                    )
                                                } else {
                                                    notificationsEnabled = true
                                                    notificationStatusNote = "Notifications enabled"
                                                }
                                            } else {
                                                notificationsEnabled = false
                                                notificationStatusNote = null
                                            }
                                        },
                                        onBack = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            currentStep = FirstLaunchStep.ACTIVE_LOANS
                                        },
                                        onNext = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            currentStep = FirstLaunchStep.LEGAL_AGREEMENTS
                                        }
                                    )
                                }

                                FirstLaunchStep.LEGAL_AGREEMENTS -> {
                                    LegalAgreementsStepContent(
                                        onOpenLegalTopic = { activeLegalTopic = it },
                                        onBack = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            currentStep = FirstLaunchStep.NOTIFICATIONS
                                        },
                                        onAgree = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            val parsedRate = rateInput.toDoubleOrNull()?.takeIf {
                                                it.isFinite() && it > 0.0
                                            } ?: 0.0
                                            val presetLabel = "${formatCompact12h(startHour, startMinute)} to ${formatCompact12h(endHour, endMinute)}"
                                            val preset = ShiftTimePreset(
                                                id = "p_${System.currentTimeMillis()}",
                                                label = presetLabel,
                                                startHour24 = startHour,
                                                startMinute = startMinute,
                                                endHour24 = endHour,
                                                endMinute = endMinute
                                            )
                                            onPersistSetup(
                                                FirstLaunchSetupResult(
                                                    hourlyRate = parsedRate,
                                                    scheduledTimePreset = preset,
                                                    activeLoans = addedLoans.toList(),
                                                    notificationsEnabled = notificationsEnabled &&
                                                        (initialNotificationsGranted ||
                                                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                                                            ContextCompat.checkSelfPermission(
                                                                context,
                                                                Manifest.permission.POST_NOTIFICATIONS
                                                            ) == PackageManager.PERMISSION_GRANTED)
                                                )
                                            )
                                            currentStep = FirstLaunchStep.WELCOME_ANIMATION
                                        }
                                    )
                                }

                                FirstLaunchStep.WELCOME_ANIMATION -> Unit
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStartTimePicker) {
        FirstLaunchTimePickerDialog(
            title = "Start Time",
            initialHour = startHour,
            initialMinute = startMinute,
            onDismiss = { showStartTimePicker = false },
            onConfirm = { h, m ->
                startHour = h
                startMinute = m
                showStartTimePicker = false
            }
        )
    }

    if (showEndTimePicker) {
        FirstLaunchTimePickerDialog(
            title = "End Time",
            initialHour = endHour,
            initialMinute = endMinute,
            onDismiss = { showEndTimePicker = false },
            onConfirm = { h, m ->
                endHour = h
                endMinute = m
                showEndTimePicker = false
            }
        )
    }

    if (showLoanStartDatePicker) {
        FirstLaunchDatePickerDialog(
            initialDate = LocalDate.ofEpochDay(loanStartEpochDay),
            onDismiss = { showLoanStartDatePicker = false },
            onConfirm = { picked ->
                loanStartEpochDay = picked.toEpochDay()
                if (!loanDueManuallyEdited) {
                    loanDueEpochDay = picked.plusMonths(1).toEpochDay()
                }
                showLoanStartDatePicker = false
            }
        )
    }

    if (showLoanDueDatePicker) {
        FirstLaunchDatePickerDialog(
            initialDate = LocalDate.ofEpochDay(loanDueEpochDay),
            onDismiss = { showLoanDueDatePicker = false },
            onConfirm = { picked ->
                loanDueEpochDay = picked.toEpochDay()
                loanDueManuallyEdited = true
                showLoanDueDatePicker = false
            }
        )
    }

    activeLegalTopic?.let { topic ->
        LegalInfoBottomSheet(
            topic = topic,
            onDismiss = { activeLegalTopic = null }
        )
    }
}

@Composable
private fun FirstLaunchStepIndicator(
    currentStep: Int,
    totalSteps: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until totalSteps) {
            val isActive = i == currentStep
            val isPassed = i < currentStep
            Box(
                modifier = Modifier
                    .height(4.dp)
                    .width(if (isActive) 24.dp else 10.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isActive -> ShiftlySaveBlue
                            isPassed -> ShiftlySaveBlue.copy(alpha = 0.55f)
                            else -> Color.White.copy(alpha = 0.2f)
                        }
                    )
            )
        }
    }
}

@Composable
private fun RateAndScheduleStepContent(
    rateInput: String,
    onRateInputChange: (String) -> Unit,
    startHour: Int,
    startMinute: Int,
    endHour: Int,
    endMinute: Int,
    validationError: String?,
    onPickStartTime: () -> Unit,
    onPickEndTime: () -> Unit,
    onNext: () -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val startLocal = remember(startHour, startMinute) { LocalTime.of(startHour, startMinute) }
    val endLocal = remember(endHour, endMinute) { LocalTime.of(endHour, endMinute) }
    val endsNextDay = !endLocal.isAfter(startLocal)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Set Up Shiftly",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = OledPureWhite,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Enter your hourly rate and regular shift schedule.",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily),
                color = OledSecondaryFlat
            )
        }

        ShiftlyBoldTextField(
            label = "Hourly Rate",
            value = rateInput,
            onValueChange = onRateInputChange,
            placeholder = "0.00",
            leadingPrefix = "₱",
            prefixColor = OledPureWhite,
            keyboardType = KeyboardType.Decimal,
            isTabular = true,
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Scheduled Time",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = OledPureWhite
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                ShiftlyBoldSelectorField(
                    label = "Start Time",
                    value = startLocal.format(timeFormatter),
                    onClick = onPickStartTime,
                    leadingIconVector = Icons.Rounded.AccessTime,
                    leadingIconTint = OledPureWhite,
                    isTabular = true,
                    showChevron = false,
                    centerContent = true,
                    modifier = Modifier.weight(1f)
                )
                ShiftlyBoldSelectorField(
                    label = if (endsNextDay) "End Time (+1 day)" else "End Time",
                    value = endLocal.format(timeFormatter),
                    onClick = onPickEndTime,
                    labelColor = if (endsNextDay) OledPureWhite else OledSecondaryGlass,
                    leadingIconVector = Icons.Rounded.AccessTime,
                    leadingIconTint = OledPureWhite,
                    isTabular = true,
                    showChevron = false,
                    centerContent = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (!validationError.isNullOrBlank()) {
            Text(
                text = validationError,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily),
                color = colors.coralTextOnSurface
            )
        }

        ShiftlyBlueSaveButton(
            text = "Next",
            onClick = onNext
        )
    }
}

@Composable
private fun ActiveLoansStepContent(
    addedLoansCount: Int,
    loanName: String,
    onLoanNameChange: (String) -> Unit,
    totalPriceText: String,
    onTotalPriceChange: (String) -> Unit,
    downpaymentText: String,
    onDownpaymentChange: (String) -> Unit,
    interestRateText: String,
    onInterestRateChange: (String) -> Unit,
    termsText: String,
    onTermsChange: (String) -> Unit,
    startDate: LocalDate,
    dueDate: LocalDate,
    canAddCurrentLoan: Boolean,
    onPickStartDate: () -> Unit,
    onPickDueDate: () -> Unit,
    onAddAnotherLoan: () -> Unit,
    onBack: () -> Unit,
    onSkipOrNext: () -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }

    val parsedTotal = totalPriceText.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    val parsedDown = downpaymentText.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    val parsedRate = interestRateText.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    val parsedTerms = termsText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val principal = (parsedTotal - parsedDown).coerceAtLeast(0.0)
    val finalPrice = principal + (principal * (parsedRate / 100.0) * parsedTerms)
    val monthlyPay = if (parsedTerms > 0) finalPrice / parsedTerms else 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "You have active loans?",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = OledPureWhite,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            if (addedLoansCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = ShiftlyActionGreen.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, ShiftlyActionGreen.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "$addedLoansCount added",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ).tabular(),
                        color = EmeraldSuccess,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        ShiftlyFormTextField(
            label = "Product Name",
            value = loanName,
            onValueChange = onLoanNameChange,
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
                onValueChange = onTotalPriceChange,
                placeholder = "0.00",
                leadingPrefix = "₱",
                keyboardType = KeyboardType.Decimal,
                isTabular = true,
                modifier = Modifier.weight(1f)
            )
            ShiftlyFormTextField(
                label = "Down Payment",
                value = downpaymentText,
                onValueChange = onDownpaymentChange,
                placeholder = "0.00",
                leadingPrefix = "₱",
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
                onValueChange = onInterestRateChange,
                placeholder = "0",
                keyboardType = KeyboardType.Decimal,
                isTabular = true,
                modifier = Modifier.weight(1f)
            )
            ShiftlyFormTextField(
                label = "Total Terms (Months)",
                value = termsText,
                onValueChange = onTermsChange,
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
                onClick = onPickStartDate,
                leadingIconRes = R.drawable.ic_lucide_calendar,
                showTrailingIcon = false,
                isTabular = true,
                modifier = Modifier.weight(1f)
            )
            ShiftlyFormSelectorField(
                label = "Due Date",
                value = dueDate.format(dateFormatter),
                onClick = onPickDueDate,
                leadingIconRes = R.drawable.ic_lucide_calendar,
                showTrailingIcon = false,
                isTabular = true,
                modifier = Modifier.weight(1f)
            )
        }

        if (parsedTotal > parsedDown && parsedTerms > 0) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = OledFlatSurfaceElevated,
                border = BorderStroke(1.dp, OledHairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Est. Monthly Pay",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily),
                        color = OledSecondaryFlat
                    )
                    Text(
                        text = ShiftlyFormatters.formatCurrency("₱", monthlyPay),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold
                        ).tabular(),
                        color = OledPureWhite
                    )
                }
            }
        }

        if (canAddCurrentLoan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onAddAnotherLoan,
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = SoftBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Save & Add Another",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = SoftBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        val rightButtonLabel = when {
            canAddCurrentLoan -> "Save & Next"
            addedLoansCount > 0 -> "Next"
            else -> "Skip"
        }
        val rightButtonColor = if (canAddCurrentLoan || addedLoansCount > 0) {
            ShiftlySaveBlue
        } else {
            OledFlatSurfaceElevated
        }

        FirstLaunchBottomButtonRow(
            leftLabel = "Back",
            onLeftClick = onBack,
            rightLabel = rightButtonLabel,
            onRightClick = onSkipOrNext,
            rightContainerColor = rightButtonColor,
            rightBorderColor = if (!canAddCurrentLoan && addedLoansCount == 0) OledHairlineBorder else null
        )
    }
}

@Composable
private fun NotificationsStepContent(
    notificationsEnabled: Boolean,
    statusNote: String?,
    onToggleNotifications: (Boolean) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = OledPureWhite,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Stay on top of work shifts, upcoming loan due dates, and pending split bills with local reminders.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    lineHeight = 20.sp
                ),
                color = OledSecondaryFlat
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = OledFlatSurfaceElevated,
            border = BorderStroke(
                width = 1.dp,
                color = if (notificationsEnabled) ShiftlySaveBlue.copy(alpha = 0.65f) else OledHairlineBorder
            ),
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .shiftlyPressClickable(role = Role.Switch) {
                    onToggleNotifications(!notificationsEnabled)
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (notificationsEnabled) ShiftlySaveBlue.copy(alpha = 0.22f)
                            else OledFlatSurface
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (notificationsEnabled) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Rounded.NotificationsNone
                        },
                        contentDescription = null,
                        tint = if (notificationsEnabled) SoftBlue else OledPureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Enable Notifications",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = OledPureWhite
                    )
                    Text(
                        text = statusNote ?: if (notificationsEnabled) {
                            "Local reminders are turned on."
                        } else {
                            "Offline reminders only. Never sent to servers."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily),
                        color = if (notificationsEnabled) EmeraldSuccess else OledSecondaryFlat
                    )
                }

                ShiftlyIosSwitch(
                    checked = notificationsEnabled,
                    onCheckedChange = onToggleNotifications
                )
            }
        }

        FirstLaunchBottomButtonRow(
            leftLabel = "Back",
            onLeftClick = onBack,
            rightLabel = "Next",
            onRightClick = onNext,
            rightContainerColor = ShiftlySaveBlue
        )
    }
}

@Composable
private fun LegalAgreementsStepContent(
    onOpenLegalTopic: (LegalTopic) -> Unit,
    onBack: () -> Unit,
    onAgree: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Legal Agreements",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = OledPureWhite,
            modifier = Modifier.semantics { heading() }
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LegalPreviewBox(
                sectionLabel = "Terms and Conditions",
                previewSentence = "Shiftly is provided as a personal offline finance and shift tracker. You are responsible for reviewing your entries and keeping backups. ",
                linkText = "View Terms and Conditions",
                onLinkClick = { onOpenLegalTopic(LegalTopic.TERMS) }
            )

            LegalPreviewBox(
                sectionLabel = "Disclaimer",
                previewSentence = "All shift pay, cash flow summaries, and loan computations are personal estimates and not official payroll or financial advice. ",
                linkText = "View Disclaimer",
                onLinkClick = { onOpenLegalTopic(LegalTopic.DISCLAIMER) }
            )

            LegalPreviewBox(
                sectionLabel = "Privacy Policy",
                previewSentence = "Shiftly works offline and stores your records and receipts privately on your device with no accounts or cloud tracking. ",
                linkText = "View Privacy Policy",
                onLinkClick = { onOpenLegalTopic(LegalTopic.PRIVACY) }
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        FirstLaunchBottomButtonRow(
            leftLabel = "Back",
            onLeftClick = onBack,
            rightLabel = "Agree",
            onRightClick = onAgree,
            rightContainerColor = ShiftlyActionGreen
        )
    }
}

@Composable
private fun LegalPreviewBox(
    sectionLabel: String,
    previewSentence: String,
    linkText: String,
    onLinkClick: () -> Unit
) {
    val linkStyle = TextLinkStyles(
        style = SpanStyle(
            color = SoftBlue,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            textDecoration = TextDecoration.Underline
        )
    )
    val annotated = remember(previewSentence, linkText, onLinkClick) {
        buildAnnotatedString {
            append(previewSentence)
            withLink(
                LinkAnnotation.Clickable(
                    tag = linkText,
                    styles = linkStyle,
                    linkInteractionListener = { onLinkClick() }
                )
            ) {
                append(linkText)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = sectionLabel,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = OledPureWhite,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = OledFlatSurface,
            border = BorderStroke(1.dp, OledHairlineBorder),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = annotated,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                color = OledSecondaryFlat,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun FirstLaunchBottomButtonRow(
    leftLabel: String,
    onLeftClick: () -> Unit,
    rightLabel: String,
    onRightClick: () -> Unit,
    rightContainerColor: Color,
    rightBorderColor: Color? = null
) {
    val leftInteraction = remember { MutableInteractionSource() }
    val rightInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onLeftClick,
            interactionSource = leftInteraction,
            shape = CircleShape,
            border = BorderStroke(1.dp, OledHairlineBorder),
            colors = ButtonDefaults.buttonColors(
                containerColor = OledFlatSurfaceElevated,
                contentColor = OledPureWhite
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minWidth = 48.dp, minHeight = 50.dp)
                .height(50.dp)
                .shiftlyPressEffect(leftInteraction)
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                maxLines = 1
            )
        }

        Button(
            onClick = onRightClick,
            interactionSource = rightInteraction,
            shape = CircleShape,
            border = rightBorderColor?.let { BorderStroke(1.dp, it) },
            colors = ButtonDefaults.buttonColors(
                containerColor = rightContainerColor,
                contentColor = PureWhite
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minWidth = 48.dp, minHeight = 50.dp)
                .height(50.dp)
                .shiftlyPressEffect(rightInteraction)
        ) {
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Step 5: Full-screen transition animation where the Shiftly open-ring icon
 * smoothly morphs into a circular clock with tick marks and animated hands.
 */
@Composable
private fun ShiftlyClockMorphWelcomeOverlay(
    onFinished: () -> Unit
) {
    val latestOnFinished by rememberUpdatedState(onFinished)

    val introAlpha = remember { Animatable(0f) }
    val introScale = remember { Animatable(0.84f) }
    val morphProgress = remember { Animatable(0f) }
    val handSweepProgress = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Reveal Shiftly open-ring icon
        coroutineScope {
            launch { introAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
            launch { introScale.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
        }
        delay(220L)

        // Phase 2: Morph open-ring arc into a complete clock face, retract protruding arm into minute hand,
        // fade in clock ticks, and sweep hands smoothly into crisp 10:10 clock pose.
        coroutineScope {
            launch {
                morphProgress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
            }
            launch {
                delay(180L)
                handSweepProgress.animateTo(1f, tween(920, easing = FastOutSlowInEasing))
            }
            launch {
                delay(320L)
                titleAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            }
        }

        delay(420L)

        // Phase 3: Smooth transition out into Home + Interactive Spotlight Tutorial
        coroutineScope {
            launch { exitAlpha.animateTo(0f, tween(340, easing = FastOutSlowInEasing)) }
            launch { exitScale.animateTo(1.12f, tween(340, easing = FastOutSlowInEasing)) }
        }
        latestOnFinished()
    }

    val morph = morphProgress.value.coerceIn(0f, 1f)
    val sweep = handSweepProgress.value.coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        WelcomeDarkNavyBackdrop()

        Column(
            modifier = Modifier.graphicsLayer {
                alpha = introAlpha.value * exitAlpha.value
                val s = introScale.value * exitScale.value
                scaleX = s
                scaleY = s
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Canvas(modifier = Modifier.size(128.dp)) {
                val unit = size.minDimension / 64f
                val center = Offset(size.width / 2f, size.height / 2f)
                val ringRadius = 23f * unit
                val ringStroke = 5.2f * unit

                // Subtle clock face fill emerging as ring closes
                if (morph > 0.01f) {
                    drawCircle(
                        color = Color(0xFF0E172A).copy(alpha = 0.72f * morph),
                        radius = ringRadius - ringStroke * 0.25f,
                        center = center
                    )
                }

                // Shiftly open-ring arc (-7.5 deg, sweep 315 deg) closing into a full 360 deg clock ring
                val ringSweep = lerp(315f, 360f, morph)
                drawArc(
                    color = ElectricBlue,
                    startAngle = -7.5f,
                    sweepAngle = ringSweep,
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = ringStroke, cap = StrokeCap.Round)
                )

                // 12 clock tick marks fading in smoothly around the interior of the clock dial
                val tickAlpha = ((morph - 0.30f) / 0.70f).coerceIn(0f, 1f)
                if (tickAlpha > 0.01f) {
                    for (i in 0 until 12) {
                        val isCardinal = i % 3 == 0
                        val angleRad = Math.toRadians((i * 30.0) - 90.0)
                        val outerR = (if (isCardinal) 18.6f else 18.4f) * unit
                        val innerR = (if (isCardinal) 15.2f else 16.5f) * unit
                        val start = Offset(
                            x = center.x + (cos(angleRad) * innerR).toFloat(),
                            y = center.y + (sin(angleRad) * innerR).toFloat()
                        )
                        val end = Offset(
                            x = center.x + (cos(angleRad) * outerR).toFloat(),
                            y = center.y + (sin(angleRad) * outerR).toFloat()
                        )
                        drawLine(
                            color = if (isCardinal) {
                                PureWhite.copy(alpha = 0.85f * tickAlpha)
                            } else {
                                PureWhite.copy(alpha = 0.36f * tickAlpha)
                            },
                            start = start,
                            end = end,
                            strokeWidth = (if (isCardinal) 1.9f else 1.3f) * unit,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Hour hand: starts at Shiftly left V-arm (-150 deg, length 11.53) and eases to -145 deg (10 o'clock)
                val hourAngleDeg = lerp(-150.1f, -145f, sweep)
                val hourAngleRad = Math.toRadians(hourAngleDeg.toDouble())
                val hourLen = lerp(11.53f, 10.6f, morph) * unit
                val hourEnd = Offset(
                    x = center.x + (cos(hourAngleRad) * hourLen).toFloat(),
                    y = center.y + (sin(hourAngleRad) * hourLen).toFloat()
                )
                drawLine(
                    color = Color(0xFFF8FAFC),
                    start = center,
                    end = hourEnd,
                    strokeWidth = lerp(4.6f, 3.8f, morph) * unit,
                    cap = StrokeCap.Round
                )

                // Minute hand: starts at Shiftly right protruding arm (-30 deg, length 24.01),
                // retracts cleanly inside the clock ring (length 15.2) and sweeps a full 360 deg revolution to 10:10 (-30 deg)
                val minuteAngleDeg = lerp(-30f, 330f, sweep)
                val minuteAngleRad = Math.toRadians(minuteAngleDeg.toDouble())
                val minuteLen = lerp(24.01f, 14.8f, morph) * unit
                val minuteEnd = Offset(
                    x = center.x + (cos(minuteAngleRad) * minuteLen).toFloat(),
                    y = center.y + (sin(minuteAngleRad) * minuteLen).toFloat()
                )
                drawLine(
                    color = Color(0xFFF8FAFC),
                    start = center,
                    end = minuteEnd,
                    strokeWidth = lerp(4.6f, 3.2f, morph) * unit,
                    cap = StrokeCap.Round
                )

                // Crisp clock center pivot cap
                if (morph > 0.1f) {
                    drawCircle(
                        color = ElectricBlue,
                        radius = 3.0f * unit * morph,
                        center = center
                    )
                    drawCircle(
                        color = PureWhite,
                        radius = 1.4f * unit * morph,
                        center = center
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
            ) {
                Text(
                    text = "Welcome to Shiftly",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Your workspace is ready.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = UrbanistFontFamily
                    ),
                    color = OledSecondaryFlat,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun WelcomeDarkNavyBackdrop(modifier: Modifier = Modifier) {
    val primaryGlow = ShiftlyColors.current.azurePrimary
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowRadius = size.maxDimension * 0.65f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.22f, size.height * 0.28f),
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = Offset(size.width * 0.22f, size.height * 0.28f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.84f, size.height * 0.72f),
                    radius = glowRadius * 0.8f
                ),
                radius = glowRadius * 0.8f,
                center = Offset(size.width * 0.84f, size.height * 0.72f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FirstLaunchTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )
    ShiftlyDialogShell(
        title = title,
        onDismiss = onDismiss,
        actionLabel = "Done",
        onAction = { onConfirm(timePickerState.hour, timePickerState.minute) }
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
                    clockDialColor = OledFlatSurfaceElevated,
                    clockDialSelectedContentColor = OledCanvasBlack,
                    clockDialUnselectedContentColor = OledSecondaryFlat,
                    selectorColor = OledPureWhite,
                    containerColor = OledFlatSurface,
                    periodSelectorBorderColor = OledHairlineBorder,
                    periodSelectorSelectedContainerColor = OledPureWhite,
                    periodSelectorUnselectedContainerColor = OledFlatSurfaceElevated,
                    periodSelectorSelectedContentColor = OledCanvasBlack,
                    periodSelectorUnselectedContentColor = OledPureWhite,
                    timeSelectorSelectedContainerColor = OledPureWhite,
                    timeSelectorUnselectedContainerColor = OledFlatSurfaceElevated,
                    timeSelectorSelectedContentColor = OledCanvasBlack,
                    timeSelectorUnselectedContentColor = OledPureWhite
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FirstLaunchDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val initialMillis = remember(initialDate) {
        initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val picked = datePickerState.selectedDateMillis?.let { millis ->
                        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    } ?: initialDate
                    onConfirm(picked)
                },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = OledPureWhite
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    ),
                    color = OledSecondaryFlat
                )
            }
        },
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 0.dp,
        colors = DatePickerDefaults.colors(containerColor = OledFlatSurface)
    ) {
        DatePicker(
            state = datePickerState,
            title = null,
            headline = null,
            showModeToggle = false,
            colors = DatePickerDefaults.colors(
                containerColor = OledFlatSurface,
                titleContentColor = OledPureWhite,
                headlineContentColor = OledPureWhite,
                weekdayContentColor = OledSecondaryFlat,
                subheadContentColor = OledSecondaryFlat,
                yearContentColor = OledPureWhite,
                currentYearContentColor = OledPureWhite,
                selectedYearContentColor = OledCanvasBlack,
                selectedYearContainerColor = OledPureWhite,
                dayContentColor = OledPureWhite,
                disabledDayContentColor = OledSecondaryFlat.copy(alpha = 0.45f),
                selectedDayContentColor = OledCanvasBlack,
                selectedDayContainerColor = OledPureWhite,
                todayContentColor = OledPureWhite,
                todayDateBorderColor = OledHairlineBorder
            )
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852, name = "First Launch Flow")
@Composable
private fun FirstLaunchFlowPreview() {
    ShiftlyTheme {
        FirstLaunchFlowScreen(
            onPersistSetup = {},
            onFlowCompleted = {}
        )
    }
}

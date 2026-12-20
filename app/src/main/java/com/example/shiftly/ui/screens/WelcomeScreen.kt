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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.toUtcMillis
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.screens.loans.LoanDueDayPickerDialog
import com.example.shiftly.ui.screens.loans.formatOrdinalDayOfMonth
import com.example.shiftly.ui.screens.profile.LegalInfoBottomSheet
import com.example.shiftly.ui.screens.profile.LegalTopic
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.LocalDate
import java.time.LocalTime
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

@Composable
fun FirstLaunchFlowScreen(
    onPersistSetup: (FirstLaunchSetupResult) -> Unit,
    onFlowCompleted: () -> Unit
) {
    val colors = ShiftlyColors.current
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
    var loanMonthlyInstallment by rememberSaveable { mutableStateOf("") }
    var loanTerms by rememberSaveable { mutableStateOf("12") }
    var loanStartEpochDay by rememberSaveable { mutableStateOf(today.toEpochDay()) }
    var loanDueDayOfMonth by rememberSaveable { mutableIntStateOf(today.dayOfMonth) }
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
        val monthlyInstallment = loanMonthlyInstallment.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
        val terms = loanTerms.toIntOrNull()?.takeIf { it > 0 } ?: return null
        if (cleanName.isEmpty() || total <= down) return null

        val principal = (total - down).coerceAtLeast(0.0)
        val totalPayable = monthlyInstallment * terms
        val totalInterest = (totalPayable - principal).coerceAtLeast(0.0)
        val totalRatePercent = if (principal > 0.0) (totalInterest / principal) * 100.0 else 0.0
        val monthlyRatePercent = if (terms > 0) totalRatePercent / terms else 0.0
        val startDate = LocalDate.ofEpochDay(loanStartEpochDay)
        val nextMonth = startDate.plusMonths(1)
        val clampedDay = loanDueDayOfMonth.coerceIn(1, nextMonth.lengthOfMonth())
        val firstDue = nextMonth.withDayOfMonth(clampedDay)

        return InstallmentLoanEntity(
            id = 0L,
            gadgetName = cleanName,
            cashPrice = total,
            downpayment = down,
            installmentPerMonth = monthlyInstallment,
            termsInMonths = terms,
            paidMonths = 0,
            startDateMillis = startDate.toUtcMillis(),
            monthlyDueDay = loanDueDayOfMonth.coerceIn(1, 31),
            firstDueDateMillis = firstDue.toUtcMillis(),
            interestRatePercent = monthlyRatePercent,
            isMonthlyInterestRate = true
        )
    }

    fun clearLoanDraft() {
        loanName = ""
        loanTotalPrice = ""
        loanDownpayment = ""
        loanMonthlyInstallment = ""
        loanTerms = "12"
        loanStartEpochDay = today.toEpochDay()
        loanDueDayOfMonth = today.dayOfMonth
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
            // Sequential bottom sheet anchored to the bottom of the canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.scrim),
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
                                    .background(colors.dragHandle)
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
                                            rateInput = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3)
                                            step1Error = null
                                        },
                                        startHour = startHour,
                                        startMinute = startMinute,
                                        endHour = endHour,
                                        endMinute = endMinute,
                                        validationError = step1Error,
                                        onPickStartTime = { showStartTimePicker = true },
                                        onPickEndTime = { showEndTimePicker = true },
                                        onSkip = {
                                            rateInput = ""
                                            step1Error = null
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            currentStep = FirstLaunchStep.ACTIVE_LOANS
                                        },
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
                                        onTotalPriceChange = { loanTotalPrice = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                                        downpaymentText = loanDownpayment,
                                        onDownpaymentChange = { loanDownpayment = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                                        monthlyInstallmentText = loanMonthlyInstallment,
                                        onMonthlyInstallmentChange = { loanMonthlyInstallment = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                                        termsText = loanTerms,
                                        onTermsChange = { loanTerms = it.filter { ch -> ch.isDigit() }.take(3) },
                                        startDate = LocalDate.ofEpochDay(loanStartEpochDay),
                                        dueDayOfMonth = loanDueDayOfMonth,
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
                                            val presetLabel = "${ShiftlyFormatters.formatCompact12h(startHour, startMinute)} to ${ShiftlyFormatters.formatCompact12h(endHour, endMinute)}"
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
        ShiftlyTimePickerDialog(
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
        ShiftlyTimePickerDialog(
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
        ShiftlyDatePickerDialog(
            initialDate = LocalDate.ofEpochDay(loanStartEpochDay),
            onDismiss = { showLoanStartDatePicker = false },
            onConfirm = { picked ->
                loanStartEpochDay = picked.toEpochDay()
                if (!loanDueManuallyEdited) {
                    loanDueDayOfMonth = picked.dayOfMonth
                }
                showLoanStartDatePicker = false
            }
        )
    }

    if (showLoanDueDatePicker) {
        LoanDueDayPickerDialog(
            selectedDay = loanDueDayOfMonth,
            onDismiss = { showLoanDueDatePicker = false },
            onSelectDay = { day ->
                loanDueDayOfMonth = day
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
    val colors = ShiftlyColors.current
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
                            isActive -> colors.azurePrimary
                            isPassed -> colors.azurePrimary.copy(alpha = 0.55f)
                            else -> colors.dragHandle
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
    onSkip: () -> Unit,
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
                text = "Set Up Shifty",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Enter your hourly rate and regular shift schedule.",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                color = colors.textSecondary
            )
        }

        ShiftlyBoldTextField(
            label = "Hourly Rate",
            value = rateInput,
            onValueChange = onRateInputChange,
            placeholder = "0.00",
            leadingPrefix = "₱",
            prefixColor = colors.textPrimary,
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
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = colors.textPrimary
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
                    leadingIconTint = colors.textPrimary,
                    isTabular = true,
                    showChevron = false,
                    centerContent = true,
                    modifier = Modifier.weight(1f)
                )
                ShiftlyBoldSelectorField(
                    label = if (endsNextDay) "End Time (+1 day)" else "End Time",
                    value = endLocal.format(timeFormatter),
                    onClick = onPickEndTime,
                    labelColor = if (endsNextDay) colors.textPrimary else colors.textSecondaryStrong,
                    leadingIconVector = Icons.Rounded.AccessTime,
                    leadingIconTint = colors.textPrimary,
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
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                color = colors.coralTextOnSurface
            )
        }

        FirstLaunchBottomButtonRow(
            leftLabel = "Skip",
            onLeftClick = onSkip,
            rightLabel = "Next",
            onRightClick = onNext,
            rightContainerColor = colors.azurePrimary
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
    monthlyInstallmentText: String,
    onMonthlyInstallmentChange: (String) -> Unit,
    termsText: String,
    onTermsChange: (String) -> Unit,
    startDate: LocalDate,
    dueDayOfMonth: Int,
    canAddCurrentLoan: Boolean,
    onPickStartDate: () -> Unit,
    onPickDueDate: () -> Unit,
    onAddAnotherLoan: () -> Unit,
    onBack: () -> Unit,
    onSkipOrNext: () -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }

    val parsedTotal = totalPriceText.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    val parsedDown = downpaymentText.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    val parsedMonthlyInstallment = monthlyInstallmentText.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    val parsedTerms = termsText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val principal = (parsedTotal - parsedDown).coerceAtLeast(0.0)
    val totalPayable = parsedMonthlyInstallment * parsedTerms
    val totalInterest = (totalPayable - principal).coerceAtLeast(0.0)
    val totalRatePercent = if (principal > 0.0) (totalInterest / principal) * 100.0 else 0.0
    val monthlyRatePercent = if (parsedTerms > 0) totalRatePercent / parsedTerms else 0.0
    val endOfContractDate = remember(startDate, dueDayOfMonth, parsedTerms) {
        val nextMonth = startDate.plusMonths(1)
        val firstDue = nextMonth.withDayOfMonth(dueDayOfMonth.coerceIn(1, nextMonth.lengthOfMonth()))
        val monthsAfterFirst = (parsedTerms - 1).coerceAtLeast(0).toLong()
        val shifted = firstDue.plusMonths(monthsAfterFirst)
        shifted.withDayOfMonth(dueDayOfMonth.coerceIn(1, shifted.lengthOfMonth()))
    }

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
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            if (addedLoansCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = colors.azureAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, colors.azureAccent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "$addedLoansCount added",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ).tabular(),
                        color = colors.azureAccent,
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
                label = "Monthly Installment",
                value = monthlyInstallmentText,
                onValueChange = onMonthlyInstallmentChange,
                placeholder = "0.00",
                leadingPrefix = "₱",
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
                onClick = onPickDueDate,
                leadingIcon = Icons.Outlined.CalendarToday,
                showTrailingIcon = false,
                isTabular = true,
                horizontalPadding = 12.dp,
                iconSpacing = 8.dp,
                valueFontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
        }

        if (parsedTotal > parsedDown && parsedMonthlyInstallment > 0.0 && parsedTerms > 0) {
            val hasInterest = totalInterest > 0.0005
            val rateSummary = if (hasInterest) {
                "${ShiftlyFormatters.formatEditableDecimal(monthlyRatePercent)}%/mo · ${ShiftlyFormatters.formatEditableDecimal(totalRatePercent)}% total"
            } else {
                "0%"
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.cardElevated,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Payable",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                            color = colors.textSecondary
                        )
                        Text(
                            text = ShiftlyFormatters.formatCurrency("₱", totalPayable),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold
                            ).tabular(),
                            color = colors.textPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Interest",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = ShiftlyFormatters.formatCurrency("₱", totalInterest),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ).tabular(),
                            color = colors.textPrimary,
                            textAlign = TextAlign.End
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Interest Rate",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = rateSummary,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Medium
                            ).tabular(),
                            color = colors.textSecondary,
                            textAlign = TextAlign.End
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "End of Contract",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = endOfContractDate.format(dateFormatter),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Medium
                            ).tabular(),
                            color = colors.textPrimary,
                            textAlign = TextAlign.End
                        )
                    }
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
                        tint = colors.azureAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Save & Add Another",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.azureAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        val isRightPrimary = canAddCurrentLoan || addedLoansCount > 0
        val rightButtonLabel = when {
            canAddCurrentLoan -> "Save & Next"
            addedLoansCount > 0 -> "Next"
            else -> "Skip"
        }
        val rightButtonColor = if (isRightPrimary) {
            colors.azurePrimary
        } else {
            colors.cardElevated
        }

        FirstLaunchBottomButtonRow(
            leftLabel = "Back",
            onLeftClick = onBack,
            rightLabel = rightButtonLabel,
            onRightClick = onSkipOrNext,
            rightContainerColor = rightButtonColor,
            rightContentColor = if (isRightPrimary) colors.onAccent else colors.textPrimary,
            rightBorderColor = if (!isRightPrimary) colors.border else null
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
    val colors = ShiftlyColors.current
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
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Stay on top of work shifts, upcoming loan due dates, and pending split bills with local reminders.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = TikTokSansFontFamily,
                    lineHeight = 20.sp
                ),
                color = colors.textSecondary
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardElevated,
            border = BorderStroke(
                width = 1.dp,
                color = if (notificationsEnabled) colors.azurePrimary.copy(alpha = 0.65f) else colors.border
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
                            if (notificationsEnabled) colors.azureContainer
                            else colors.surface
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
                        tint = if (notificationsEnabled) colors.azureAccent else colors.textPrimary,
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
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = statusNote ?: if (notificationsEnabled) {
                            "Local reminders are turned on."
                        } else {
                            "Offline reminders only. Never sent to servers."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
                        color = if (notificationsEnabled) colors.mintTextOnSurface else colors.textSecondary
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
            rightContainerColor = colors.azurePrimary
        )
    }
}

@Composable
private fun LegalAgreementsStepContent(
    onOpenLegalTopic: (LegalTopic) -> Unit,
    onBack: () -> Unit,
    onAgree: () -> Unit
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Legal Agreements",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LegalPreviewBox(
                sectionLabel = "Terms and Conditions",
                previewSentence = "Shifty is provided as a personal offline finance and shift tracker. You are responsible for reviewing your entries and keeping backups. ",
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
                previewSentence = "Shifty works offline and stores your records and receipts privately on your device with no accounts or cloud tracking. ",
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
            rightContainerColor = colors.mintBright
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
    val colors = ShiftlyColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = sectionLabel,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = previewSentence.trim(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp
                    ),
                    color = colors.textSecondary
                )
                Text(
                    text = linkText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = colors.azureAccent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .shiftlyPressClickable(role = Role.Button, onClick = onLinkClick)
                        .padding(vertical = 2.dp)
                )
            }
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
    rightContentColor: Color = ShiftlyColors.current.onAccent,
    rightBorderColor: Color? = null
) {
    val colors = ShiftlyColors.current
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
            border = BorderStroke(1.dp, colors.border),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.cardElevated,
                contentColor = colors.textPrimary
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
                    fontFamily = TikTokSansFontFamily,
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
                contentColor = rightContentColor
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
                    fontFamily = TikTokSansFontFamily,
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
    val colors = ShiftlyColors.current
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
    val clockDialFillBase = if (colors.isDark) colors.azureContainer else colors.surface
    val clockDialFillAlpha = if (colors.isDark) 0.82f else 0.94f
    val clockRingColor = colors.azurePrimary
    val clockInkColor = colors.textPrimary
    val clockPivotInnerColor = colors.onAccent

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
                        color = clockDialFillBase.copy(alpha = clockDialFillAlpha * morph),
                        radius = ringRadius - ringStroke * 0.25f,
                        center = center
                    )
                }

                // Shiftly open-ring arc (-7.5 deg, sweep 315 deg) closing into a full 360 deg clock ring
                val ringSweep = lerp(315f, 360f, morph)
                drawArc(
                    color = clockRingColor,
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
                    val cardinalTickAlpha = if (colors.isDark) 0.85f else 0.78f
                    val minorTickAlpha = if (colors.isDark) 0.36f else 0.30f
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
                                clockInkColor.copy(alpha = cardinalTickAlpha * tickAlpha)
                            } else {
                                clockInkColor.copy(alpha = minorTickAlpha * tickAlpha)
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
                    color = clockInkColor,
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
                    color = clockInkColor,
                    start = center,
                    end = minuteEnd,
                    strokeWidth = lerp(4.6f, 3.2f, morph) * unit,
                    cap = StrokeCap.Round
                )

                // Crisp clock center pivot cap
                if (morph > 0.1f) {
                    drawCircle(
                        color = clockRingColor,
                        radius = 3.0f * unit * morph,
                        center = center
                    )
                    drawCircle(
                        color = clockPivotInnerColor,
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
                    text = "Welcome to Shifty",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Your workspace is ready.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = TikTokSansFontFamily
                    ),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun WelcomeDarkNavyBackdrop(modifier: Modifier = Modifier) {
    val colors = ShiftlyColors.current
    val primaryGlow = colors.azurePrimary
    val secondaryGlow = colors.azureAccent
    val glowScale = if (colors.isDark) 1f else 0.72f
    val infiniteTransition = rememberInfiniteTransition(label = "welcomeBackdrop")
    val driftProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbDrift"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.11f,
        targetValue = 0.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowRadius = size.maxDimension * 0.62f
            val topOrbCenter = Offset(
                x = size.width * lerp(0.18f, 0.42f, driftProgress),
                y = size.height * lerp(0.16f, 0.26f, driftProgress)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = pulseAlpha * glowScale),
                        Color.Transparent
                    ),
                    center = topOrbCenter,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = topOrbCenter
            )

            val secondaryOrbCenter = Offset(
                x = size.width * lerp(0.86f, 0.66f, driftProgress),
                y = size.height * lerp(0.24f, 0.14f, driftProgress)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlow.copy(alpha = pulseAlpha * 0.55f * glowScale),
                        Color.Transparent
                    ),
                    center = secondaryOrbCenter,
                    radius = glowRadius * 0.72f
                ),
                radius = glowRadius * 0.72f,
                center = secondaryOrbCenter
            )

            val arcDiameter = size.width * 1.15f
            val arcTopLeft = Offset(
                x = (size.width - arcDiameter) / 2f,
                y = size.height * lerp(-0.22f, -0.18f, driftProgress)
            )
            drawArc(
                color = primaryGlow.copy(alpha = if (colors.isDark) 0.08f else 0.12f),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = Size(arcDiameter, arcDiameter),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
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

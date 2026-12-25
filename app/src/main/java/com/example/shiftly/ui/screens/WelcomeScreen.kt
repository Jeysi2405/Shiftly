package com.example.shiftly.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.profile.LegalInfoBottomSheet
import com.example.shiftly.ui.screens.profile.LegalTopic
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class FirstLaunchSetupResult(
    val hourlyRate: Double,
    val scheduledTimePreset: ShiftTimePreset,
    val activeLoans: List<InstallmentLoanEntity> = emptyList(),
    val notificationsEnabled: Boolean = false,
    val currencySymbol: String = "₱"
)

private data class OnboardingCurrencyChoice(
    val symbol: String,
    val label: String
)

private val ONBOARDING_CURRENCIES = listOf(
    OnboardingCurrencyChoice("₱", "₱ PHP"),
    OnboardingCurrencyChoice("$", "$ USD"),
    OnboardingCurrencyChoice("€", "€ EUR"),
    OnboardingCurrencyChoice("£", "£ GBP"),
    OnboardingCurrencyChoice("¥", "¥ JPY"),
    OnboardingCurrencyChoice("S$", "S$ SGD"),
    OnboardingCurrencyChoice("A$", "A$ AUD")
)

private data class OnboardingShiftPreset(
    val label: String,
    val startHour: Int,
    val startMin: Int,
    val endHour: Int,
    val endMin: Int
)

private val ONBOARDING_SHIFT_PRESETS = listOf(
    OnboardingShiftPreset("9 AM – 5 PM", 9, 0, 17, 0),
    OnboardingShiftPreset("8 AM – 5 PM", 8, 0, 17, 0),
    OnboardingShiftPreset("2 PM – 10 PM", 14, 0, 22, 0),
    OnboardingShiftPreset("10 PM – 6 AM", 22, 0, 6, 0)
)

private enum class OnboardingStep(val index: Int) {
    RATE_AND_CURRENCY(0),
    SHIFT_SCHEDULE(1)
}

@Composable
fun FirstLaunchFlowScreen(
    onPersistSetup: (FirstLaunchSetupResult) -> Unit,
    onFlowCompleted: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a", Locale.US) }

    var currentStep by rememberSaveable { mutableStateOf(OnboardingStep.RATE_AND_CURRENCY) }
    var currencySymbol by rememberSaveable { mutableStateOf("₱") }
    var rateInput by rememberSaveable { mutableStateOf("") }
    var startHour by rememberSaveable { mutableIntStateOf(9) }
    var startMinute by rememberSaveable { mutableIntStateOf(0) }
    var endHour by rememberSaveable { mutableIntStateOf(17) }
    var endMinute by rememberSaveable { mutableIntStateOf(0) }

    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var activeLegalTopic by remember { mutableStateOf<LegalTopic?>(null) }

    fun finishSetup() {
        val parsedRate = rateInput.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        val presetLabel = "${ShiftlyFormatters.formatCompact12h(startHour, startMinute)} – ${ShiftlyFormatters.formatCompact12h(endHour, endMinute)}"
        val preset = ShiftTimePreset(
            id = "preset_${startHour}_${startMinute}_${endHour}_${endMinute}",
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
                activeLoans = emptyList(),
                notificationsEnabled = false,
                currencySymbol = currencySymbol
            )
        )
        onFlowCompleted()
    }

    BackHandler(enabled = currentStep == OnboardingStep.SHIFT_SCHEDULE) {
        currentStep = OnboardingStep.RATE_AND_CURRENCY
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top bar: 2-step flat progress + Skip
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step ${currentStep.index + 1} of 2",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ).tabular(),
                    color = colors.textSecondary
                )
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier
                        .clip(ShiftlyShapes.Chip)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            finishSetup()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(2) { stepIdx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (stepIdx <= currentStep.index) colors.azurePrimary else colors.inputSurface
                            )
                    )
                }
            }
        }

        // Middle step content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val forward = targetState.index >= initialState.index
                    val slideEnter = com.example.shiftly.ui.theme.ShiftlyMotion.silkySpatialSpring(
                        visibilityThreshold = androidx.compose.ui.unit.IntOffset(1, 1)
                    )
                    val slideExit = tween<androidx.compose.ui.unit.IntOffset>(
                        200,
                        easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedAccelerate
                    )
                    if (forward) {
                        (fadeIn(tween(280, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedDecelerate)) +
                            slideInHorizontally(slideEnter) { it / 8 }) togetherWith
                            (fadeOut(tween(170, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedAccelerate)) +
                                slideOutHorizontally(slideExit) { -it / 10 })
                    } else {
                        (fadeIn(tween(280, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedDecelerate)) +
                            slideInHorizontally(slideEnter) { -it / 8 }) togetherWith
                            (fadeOut(tween(170, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedAccelerate)) +
                                slideOutHorizontally(slideExit) { it / 10 })
                    }
                },
                label = "onboardingStep"
            ) { step ->
                when (step) {
                    OnboardingStep.RATE_AND_CURRENCY -> {
                        val parsedRate = rateInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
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

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Welcome to Shifty",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp
                                    ),
                                    color = colors.textPrimary,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Text(
                                    text = "Pick your currency and hourly rate. You can change these anytime in Settings.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    ),
                                    color = colors.textSecondary
                                )
                            }

                            // Currency chips
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Currency",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ONBOARDING_CURRENCIES.forEach { option ->
                                        val selected = option.symbol == currencySymbol
                                        val chipShape = RoundedCornerShape(10.dp)
                                        Box(
                                            modifier = Modifier
                                                .heightIn(min = 40.dp)
                                                .clip(chipShape)
                                                .background(
                                                    if (selected) colors.azurePrimary else colors.inputSurface,
                                                    chipShape
                                                )
                                                .then(
                                                    if (selected) Modifier else Modifier.shiftlyCardDepthOutline(
                                                        chipShape,
                                                        ShiftlyOutlineVariant.INPUT
                                                    )
                                                )
                                                .shiftlyPressClickable(role = Role.RadioButton) {
                                                    haptics.lightTick()
                                                    currencySymbol = option.symbol
                                                }
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                    fontSize = 13.sp
                                                ),
                                                color = if (selected) colors.onAccent else colors.textPrimary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            // Hourly rate hero card
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyCard(com.example.shiftly.ui.theme.ShiftlyShapes.Card)
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Hourly rate (optional)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = colors.textSecondary
                                    )
                                    if (parsedRate > 0.0) {
                                        Text(
                                            text = "${formatHomeCurrency(currencySymbol, parsedRate * 8.0)} / 8h day",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp
                                            ).tabular(),
                                            color = colors.mintTextOnSurface
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currencySymbol,
                                        style = heroStyle,
                                        color = if (rateInput.isEmpty()) colors.textMuted else colors.textPrimary
                                    )
                                    if (currencySymbol.length > 1) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (rateInput.isEmpty()) {
                                            Text(
                                                text = "0",
                                                style = heroStyle,
                                                color = colors.textMuted
                                            )
                                        }
                                        BasicTextField(
                                            value = rateInput,
                                            onValueChange = {
                                                rateInput = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2)
                                            },
                                            singleLine = true,
                                            textStyle = heroStyle,
                                            cursorBrush = SolidColor(colors.azureAccent),
                                            visualTransformation = ShiftlyThousandsVisualTransformation,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Text(
                                        text = "/ hr",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        ),
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }
                    }

                    OnboardingStep.SHIFT_SCHEDULE -> {
                        val startFormatted = remember(startHour, startMinute) {
                            LocalTime.of(startHour, startMinute).format(timeFormatter)
                        }
                        val endFormatted = remember(endHour, endMinute) {
                            LocalTime.of(endHour, endMinute).format(timeFormatter)
                        }
                        val durationMinutes = remember(startHour, startMinute, endHour, endMinute) {
                            val s = startHour * 60 + startMinute
                            val e = endHour * 60 + endMinute
                            if (e > s) e - s else (24 * 60 - s) + e
                        }
                        val durationLabel = remember(durationMinutes) {
                            val h = durationMinutes / 60
                            val m = durationMinutes % 60
                            if (m == 0) "${h}h shift" else "${h}h ${m}m shift"
                        }
                        val dividerColor = colors.divider

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Usual shift schedule",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp
                                    ),
                                    color = colors.textPrimary,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Text(
                                    text = "Saved as your 1-tap preset when logging shifts.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    ),
                                    color = colors.textSecondary
                                )
                            }

                            // 1-tap shift preset chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ONBOARDING_SHIFT_PRESETS.forEach { preset ->
                                    val selected = startHour == preset.startHour &&
                                        startMinute == preset.startMin &&
                                        endHour == preset.endHour &&
                                        endMinute == preset.endMin
                                    val chipShape = RoundedCornerShape(10.dp)
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = 40.dp)
                                            .clip(chipShape)
                                            .background(
                                                if (selected) colors.azurePrimary else colors.inputSurface,
                                                chipShape
                                            )
                                            .then(
                                                if (selected) Modifier else Modifier.shiftlyCardDepthOutline(
                                                    chipShape,
                                                    ShiftlyOutlineVariant.INPUT
                                                )
                                            )
                                            .shiftlyPressClickable(role = Role.RadioButton) {
                                                haptics.lightTick()
                                                startHour = preset.startHour
                                                startMinute = preset.startMin
                                                endHour = preset.endHour
                                                endMinute = preset.endMin
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                fontSize = 13.sp
                                            ).tabular(),
                                            color = if (selected) colors.onAccent else colors.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // Grouped Start / End time selector card
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyCard(com.example.shiftly.ui.theme.ShiftlyShapes.Card)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 56.dp)
                                        .shiftlyPressClickable(role = Role.Button) {
                                            haptics.lightTick()
                                            showStartTimePicker = true
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Start time",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        ),
                                        color = colors.textSecondary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = startFormatted,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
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
                                            showEndTimePicker = true
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "End time",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        ),
                                        color = colors.textSecondary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = endFormatted,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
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
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Duration",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 13.sp
                                        ),
                                        color = colors.textMuted
                                    )
                                    Text(
                                        text = durationLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        ).tabular(),
                                        color = colors.azureAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom CTA + optional Back + compact legal links
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep == OnboardingStep.SHIFT_SCHEDULE) {
                    Box(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(CircleShape)
                            .background(colors.inputSurface, CircleShape)
                            .shiftlyCardDepthOutline(CircleShape, ShiftlyOutlineVariant.INPUT)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                currentStep = OnboardingStep.RATE_AND_CURRENCY
                            }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Back",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary
                        )
                    }
                }

                Button(
                    onClick = {
                        if (currentStep == OnboardingStep.RATE_AND_CURRENCY) {
                            haptics.lightTick()
                            currentStep = OnboardingStep.SHIFT_SCHEDULE
                        } else {
                            haptics.confirm()
                            finishSetup()
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAccent
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(
                        text = if (currentStep == OnboardingStep.RATE_AND_CURRENCY) "Next" else "Get started",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    "Terms" to LegalTopic.TERMS,
                    "Privacy" to LegalTopic.PRIVACY,
                    "Disclaimer" to LegalTopic.DISCLAIMER
                ).forEachIndexed { idx, (label, topic) ->
                    if (idx > 0) {
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.Underline
                        ),
                        color = colors.textMuted,
                        modifier = Modifier
                            .clickable(role = Role.Button) { activeLegalTopic = topic }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }

    if (showStartTimePicker) {
        ShiftlyTimePickerDialog(
            initialHour = startHour,
            initialMinute = startMinute,
            title = "Start time",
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
            initialHour = endHour,
            initialMinute = endMinute,
            title = "End time",
            onDismiss = { showEndTimePicker = false },
            onConfirm = { h, m ->
                endHour = h
                endMinute = m
                showEndTimePicker = false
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

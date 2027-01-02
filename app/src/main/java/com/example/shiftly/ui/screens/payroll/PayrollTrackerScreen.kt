package com.example.shiftly.ui.screens.payroll

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.DeductionCalculationMode
import com.example.shiftly.data.local.DeductionCutoffSplit
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyFolderSectionCard
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.rememberAnimatedCurrencyAmount
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.PhDeductionsCalculator
import com.example.shiftly.utils.ResolvedMonthDeductions
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private const val PAYROLL_MASKED_AMOUNT = "••••"

private fun formatPayrollAmount(symbol: String, amount: Double, hidden: Boolean): String {
    val cleanSymbol = symbol.trim().ifEmpty { "₱" }
    return if (hidden) "$cleanSymbol $PAYROLL_MASKED_AMOUNT" else formatHomeCurrency(cleanSymbol, amount)
}

private fun formatPayrollEditable(value: Double): String {
    if (!value.isFinite() || value <= 0.0) return ""
    return BigDecimal.valueOf(value).setScale(3, RoundingMode.DOWN).stripTrailingZeros().toPlainString()
}

@Immutable
data class MonthlyThirteenthItem(
    val monthNumber: Int,
    val monthName: String,
    val basicPay: Double,
    val accruedShare: Double
)

@Immutable
data class PayrollTrackerUiState(
    val currencySymbol: String = "₱",
    val selectedYear: Int = LocalDate.now().year,
    val availableYears: List<Int> = ShiftlyFormatters.defaultSelectableYears(),
    val ytdBasicPay: Double = 0.0,
    val accruedThirteenthMonth: Double = 0.0,
    val projectedYearEndPayout: Double = 0.0,
    val useBasicPayOnly: Boolean = true,
    val monthlyBreakdown: List<MonthlyThirteenthItem> = emptyList(),
    val deductions: GovernmentDeductionsConfig = GovernmentDeductionsConfig(),
    val currentMonthDeductions: ResolvedMonthDeductions = ResolvedMonthDeductions(),
    val currentMonthGross: Double = 0.0,
    val currentMonthBasic: Double = 0.0
)

class PayrollTrackerViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    private val selectedYearFlow = MutableStateFlow(LocalDate.now().year)

    val uiState: StateFlow<PayrollTrackerUiState> = combine(
        repository.currencySymbol,
        repository.allShifts,
        repository.governmentDeductions,
        repository.settingsSnapshot,
        selectedYearFlow
    ) { currency, shifts, deductions, settings, year ->
        val locale = Locale.getDefault()
        val basicOnly = settings.thirteenthMonthBasicPayOnly
        val yearShifts = shifts.filter { LocalDate.ofEpochDay(it.dateEpochDay).year == year }
        fun shiftPayContribution(shift: com.example.shiftly.data.local.ShiftEntity): Double =
            if (basicOnly) {
                WageCalculator.computeBasicPayForShift(shift.durationMinutes, shift.lockedHourlyRate)
            } else {
                shift.totalEarned.coerceAtLeast(0.0)
            }

        val ytdBasic = yearShifts.sumOf(::shiftPayContribution)
        val accrued = ytdBasic / 12.0

        val monthlyTotals = DoubleArray(13)
        yearShifts.forEach { shift ->
            val m = LocalDate.ofEpochDay(shift.dateEpochDay).monthValue
            if (m in 1..12) {
                monthlyTotals[m] += shiftPayContribution(shift)
            }
        }
        val activeMonths = (1..12).count { monthlyTotals[it] > 0.0 }
        val projected = if (activeMonths > 0) {
            (ytdBasic / activeMonths)
        } else {
            0.0
        }

        val breakdown = (1..12).map { m ->
            MonthlyThirteenthItem(
                monthNumber = m,
                monthName = Month.of(m).getDisplayName(TextStyle.FULL, locale),
                basicPay = monthlyTotals[m],
                accruedShare = monthlyTotals[m] / 12.0
            )
        }
        val dataYears = shifts.map { LocalDate.ofEpochDay(it.dateEpochDay).year }
        val availableYears = (ShiftlyFormatters.defaultSelectableYears() + dataYears + year)
            .distinct()
            .sortedDescending()

        val currentMonth = YearMonth.now()
        val (firstWindow, secondWindow) = CutoffCalculator.resolveDisplayedPair(
            month = currentMonth,
            schedule = settings.cutoffSchedule,
            customFirstDay = settings.customCutoffFirstDay,
            customSecondDay = settings.customCutoffSecondDay
        )
        val firstStartEpoch = firstWindow.startDate.toEpochDay()
        val firstEndEpoch = firstWindow.endDate.toEpochDay()
        val secondStartEpoch = secondWindow.startDate.toEpochDay()
        val secondEndEpoch = secondWindow.endDate.toEpochDay()
        val firstShifts = shifts.filter { it.dateEpochDay in firstStartEpoch..firstEndEpoch }
        val secondShifts = shifts.filter { it.dateEpochDay in secondStartEpoch..secondEndEpoch }
        val firstGross = firstShifts.sumOf { it.totalEarned.coerceAtLeast(0.0) }
        val secondGross = secondShifts.sumOf { it.totalEarned.coerceAtLeast(0.0) }
        val firstBasic = firstShifts.sumOf {
            WageCalculator.computeBasicPayForShift(it.durationMinutes, it.lockedHourlyRate)
        }
        val secondBasic = secondShifts.sumOf {
            WageCalculator.computeBasicPayForShift(it.durationMinutes, it.lockedHourlyRate)
        }
        val resolvedCurrentMonth = PhDeductionsCalculator.resolveMonthDeductions(
            config = deductions,
            firstCutoffGross = firstGross,
            firstCutoffBasic = firstBasic,
            secondCutoffGross = secondGross,
            secondCutoffBasic = secondBasic
        )

        PayrollTrackerUiState(
            currencySymbol = currency,
            selectedYear = year,
            availableYears = availableYears,
            ytdBasicPay = ytdBasic,
            accruedThirteenthMonth = accrued,
            projectedYearEndPayout = projected,
            useBasicPayOnly = basicOnly,
            monthlyBreakdown = breakdown,
            deductions = deductions,
            currentMonthDeductions = resolvedCurrentMonth,
            currentMonthGross = firstGross + secondGross,
            currentMonthBasic = firstBasic + secondBasic
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PayrollTrackerUiState()
        )

    fun selectYear(year: Int) {
        selectedYearFlow.value = year
    }

    fun setUseBasicPayOnly(basicOnly: Boolean) {
        viewModelScope.launch {
            repository.updateThirteenthMonthBasicPayOnly(basicOnly)
        }
    }

    fun saveDeductions(config: GovernmentDeductionsConfig) {
        viewModelScope.launch {
            repository.saveGovernmentDeductions(config)
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PayrollTrackerViewModel(repository) as T
        }
    }
}

@Composable
fun PayrollTrackerScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: PayrollTrackerViewModel = viewModel(factory = PayrollTrackerViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val balancesHidden by repository.balancesHidden.collectAsStateWithLifecycle(initialValue = false)
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val listState = rememberLazyListState()

    var showYearPicker by remember { mutableStateOf(false) }
    var showAllMonths by remember { mutableStateOf(false) }
    var showEditDeductionsSheet by remember { mutableStateOf(false) }

    val isAutoMode = state.deductions.mode == DeductionCalculationMode.AUTO_EARNINGS
    val splitLabel = if (state.deductions.cutoffSplit == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
        "2nd cutoff only"
    } else {
        "Split per cutoff"
    }
    val modeSubtitle = if (isAutoMode) {
        buildString {
            append("Auto (PH) · $splitLabel")
            if (state.deductions.isMinimumWageEarner) append(" · Tax-exempt")
        }
    } else if (state.deductions.cutoffSplit == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
        "Fixed · $splitLabel"
    } else {
        "Fixed · $splitLabel"
    }
    val deductionRows = remember(state.deductions, state.currentMonthDeductions) {
        val active = if (isAutoMode) {
            state.currentMonthDeductions
        } else {
            ResolvedMonthDeductions(
                sss = state.deductions.sss,
                philHealth = state.deductions.philHealth,
                pagIbig = state.deductions.pagIbig,
                withholdingTax = state.deductions.withholdingTax,
                customAmount = state.deductions.customAmount,
                totalMonthly = state.deductions.totalDeductions
            )
        }
        buildList {
            if (active.sss > 0.004) add("SSS" to active.sss)
            if (active.philHealth > 0.004) add("PhilHealth" to active.philHealth)
            if (active.pagIbig > 0.004) add("Pag-IBIG" to active.pagIbig)
            if (active.withholdingTax > 0.004) add("Withholding tax" to active.withholdingTax)
            if (active.customAmount > 0.004) {
                add(state.deductions.customLabel.trim().ifBlank { "Custom" } to active.customAmount)
            }
        }
    }
    val savedDeductionsTotal = remember(isAutoMode, state.deductions, state.currentMonthDeductions) {
        if (isAutoMode) state.currentMonthDeductions.totalMonthly else state.deductions.totalDeductions
    }

    val activeMonths = remember(state.monthlyBreakdown) {
        state.monthlyBreakdown.filter { it.basicPay > 0.0005 || it.accruedShare > 0.0005 }
    }
    val visibleMonths = if (showAllMonths) state.monthlyBreakdown else activeMonths

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val backdropState = rememberShiftlyFrostedBackdropState()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }

    val dividerColor = colors.divider
    val cardShape = RoundedCornerShape(22.dp)
    val cleanSymbol = state.currencySymbol.trim().ifEmpty { "₱" }
    val activeMonthCount = activeMonths.size
    val yearProgressFraction = (activeMonthCount / 12f).coerceIn(0f, 1f)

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
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 12.dp,
                    bottom = navBarBottomPadding + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Hero summary card
                item(key = "thirteenth_summary") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyLightCardElevation(cardShape)
                            .clip(cardShape)
                            .background(colors.card, cardShape)
                            .border(0.5.dp, dividerColor, cardShape)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "13th month accrued",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = if (activeMonthCount == 0) {
                                        "No months logged in ${state.selectedYear}"
                                    } else {
                                        "$activeMonthCount of 12 months logged"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 11.5.sp
                                    ).tabular(),
                                    color = colors.textMuted
                                )
                            }

                            ShiftlySlidingSegmentedControl(
                                options = listOf(true, false),
                                selectedOption = state.useBasicPayOnly,
                                labelProvider = { isBasic -> if (isBasic) "Basic" else "Total" },
                                onSelect = { viewModel.setUseBasicPayOnly(it) },
                                height = 34.dp,
                                containerShape = CircleShape,
                                thumbShape = CircleShape,
                                withOutline = false,
                                fontSize = 12.sp,
                                modifier = Modifier.width(116.dp)
                            )
                        }

                        val heroStyle = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp,
                            lineHeight = 40.sp,
                            letterSpacing = (-0.8).sp
                        ).tabular()
                        val animatedAccrued = rememberAnimatedCurrencyAmount(state.accruedThirteenthMonth)
                        ShiftlyPrivacyContent(
                            hidden = balancesHidden,
                            modifier = Modifier.fillMaxWidth()
                        ) { hidden ->
                            if (hidden) {
                                Text(
                                    text = "$cleanSymbol $PAYROLL_MASKED_AMOUNT",
                                    style = heroStyle,
                                    color = colors.textPrimary,
                                    maxLines = 1
                                )
                            } else {
                                Text(
                                    text = buildHeroCurrencyAnnotatedString(
                                        formattedAmount = formatHomeCurrency(
                                            cleanSymbol,
                                            animatedAccrued
                                        ),
                                        style = heroStyle,
                                        decimalColor = colors.textMuted
                                    ),
                                    style = heroStyle,
                                    color = if (state.accruedThirteenthMonth > 0.004) colors.mintInk else colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        ShiftlyProgressBar(
                            progress = yearProgressFraction,
                            height = 6.dp,
                            trackColor = colors.inputSurface,
                            color = if (state.accruedThirteenthMonth > 0.004) colors.mintInk else colors.azureAccent
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.5.dp)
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
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = if (state.useBasicPayOnly) "YTD basic pay" else "YTD total pay",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textMuted
                                )
                                Text(
                                    text = formatPayrollAmount(cleanSymbol, state.ytdBasicPay, balancesHidden),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp
                                    ).tabular(),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(0.5.dp)
                                    .height(30.dp)
                                    .background(dividerColor)
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Projected year-end",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textMuted
                                )
                                Text(
                                    text = formatPayrollAmount(cleanSymbol, state.projectedYearEndPayout, balancesHidden),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp
                                    ).tabular(),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Government & payroll deductions
                item(key = "gov_deductions") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Deductions",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = colors.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.azureAccent.copy(alpha = 0.12f), CircleShape)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        showEditDeductionsSheet = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "Configure",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.azureAccent
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(cardShape)
                                .clip(cardShape)
                                .background(colors.card, cardShape)
                                .border(0.5.dp, dividerColor, cardShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    showEditDeductionsSheet = true
                                }
                        ) {
                            if (deductionRows.isEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(colors.inputSurface, CircleShape)
                                            .border(0.5.dp, colors.divider, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.RequestQuote,
                                            contentDescription = null,
                                            tint = colors.iconNeutral,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (isAutoMode) "Auto (PH) active" else "No deductions saved",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.5.sp
                                            ),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "Tap to set SSS, PhilHealth, Pag-IBIG & tax",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontSize = 12.sp
                                            ),
                                            color = colors.textMuted,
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
                            } else {
                                if (modeSubtitle.isNotBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(colors.inputSurface, CircleShape)
                                                .border(0.5.dp, dividerColor, CircleShape)
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = modeSubtitle,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = PhosphorIcons.ChevronRight,
                                            contentDescription = null,
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                deductionRows.forEachIndexed { idx, (label, amount) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.azureAccent.copy(alpha = 0.65f), CircleShape)
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 14.5.sp
                                                ),
                                                color = colors.textSecondaryStrong,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = formatPayrollAmount(cleanSymbol, amount, balancesHidden),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.5.sp
                                            ).tabular(),
                                            color = colors.textPrimary
                                        )
                                    }
                                    if (idx < deductionRows.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 33.dp, end = 16.dp)
                                                .height(0.5.dp)
                                                .background(dividerColor)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(0.5.dp)
                                        .background(dividerColor)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(colors.inputSurface.copy(alpha = 0.65f))
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isAutoMode) "Estimated this month" else "Total per month",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        ),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = formatPayrollAmount(cleanSymbol, savedDeductionsTotal, balancesHidden),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp
                                        ).tabular(),
                                        color = colors.azureAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // Monthly breakdown with "Show all" / "Hide empty" pill
                item(key = "monthly_breakdown") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Monthly breakdown",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    ),
                                    color = colors.textPrimary,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.inputSurface, CircleShape)
                                        .border(0.5.dp, dividerColor, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = visibleMonths.size.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp
                                        ).tabular(),
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.card, CircleShape)
                                    .border(0.5.dp, dividerColor, CircleShape)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        showAllMonths = !showAllMonths
                                    }
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (showAllMonths) "Hide empty" else "Show all",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        if (visibleMonths.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyLightCardElevation(cardShape)
                                    .clip(cardShape)
                                    .background(colors.card, cardShape)
                                    .border(0.5.dp, dividerColor, cardShape)
                                    .padding(horizontal = 24.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(colors.inputSurface, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.CalendarMonth,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = "No shifts in ${state.selectedYear} yet",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ).tabular(),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Log shifts to see your monthly 13th month accrual",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colors.textMuted
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyLightCardElevation(cardShape)
                                    .clip(cardShape)
                                    .background(colors.card, cardShape)
                                    .border(0.5.dp, dividerColor, cardShape)
                                    .animateContentSize(
                                        com.example.shiftly.ui.theme.ShiftlyMotion.sizeSpring(
                                            com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                                        )
                                    )
                            ) {
                                visibleMonths.forEachIndexed { idx, item ->
                                    val hasAccrual = item.accruedShare > 0.004
                                    val shortMonth = remember(item.monthNumber) {
                                        Month.of(item.monthNumber).getDisplayName(TextStyle.SHORT, Locale.getDefault())
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 13.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (hasAccrual) colors.mintContainer.copy(alpha = 0.72f) else colors.inputSurface,
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = shortMonth,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = if (hasAccrual) colors.mintTextOnSurface else colors.textMuted,
                                                maxLines = 1
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = item.monthName,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.5.sp
                                                ),
                                                color = if (hasAccrual) colors.textPrimary else colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${if (state.useBasicPayOnly) "Basic" else "Total"} pay ${formatPayrollAmount(cleanSymbol, item.basicPay, balancesHidden)}",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontSize = 12.sp
                                                ).tabular(),
                                                color = colors.textMuted
                                            )
                                        }
                                        Text(
                                            text = if (hasAccrual && !balancesHidden) {
                                                "+${formatPayrollAmount(cleanSymbol, item.accruedShare, false)}"
                                            } else {
                                                formatPayrollAmount(cleanSymbol, item.accruedShare, balancesHidden)
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.5.sp
                                            ).tabular(),
                                            color = if (hasAccrual) colors.mintInk else colors.textMuted
                                        )
                                    }
                                    if (idx < visibleMonths.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 66.dp, end = 16.dp)
                                                .height(0.5.dp)
                                                .background(dividerColor)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Frosted glass top bar with capsule year pill
        ShiftlyFrostedSubScreenTopBar(
            title = "13th month & deductions",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(CircleShape)
                        .background(colors.card, CircleShape)
                        .border(0.5.dp, dividerColor, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            showYearPicker = true
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.CalendarToday,
                        contentDescription = null,
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(13.dp)
                    )
                    androidx.compose.animation.AnimatedContent(
                        targetState = state.selectedYear,
                        transitionSpec = {
                            androidx.compose.animation.fadeIn(
                                androidx.compose.animation.core.tween(180)
                            ) togetherWith androidx.compose.animation.fadeOut(
                                androidx.compose.animation.core.tween(120)
                            )
                        },
                        label = "payrollYearFade"
                    ) { yr ->
                        Text(
                            text = yr.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ).tabular(),
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = PhosphorIcons.ArrowDown,
                        contentDescription = "Select year",
                        tint = colors.textMuted,
                        modifier = Modifier.size(13.dp)
                    )
                }
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    if (showEditDeductionsSheet) {
        EditDeductionsBottomSheet(
            currencySymbol = state.currencySymbol,
            initialConfig = state.deductions,
            currentMonthGross = state.currentMonthGross,
            currentMonthBasic = state.currentMonthBasic,
            onDismiss = { showEditDeductionsSheet = false },
            onSave = { updated ->
                viewModel.saveDeductions(updated)
                showEditDeductionsSheet = false
                onShowMessage("Monthly deductions saved")
            }
        )
    }

    if (showYearPicker) {
        com.example.shiftly.ui.components.ShiftlyYearPickerSheet(
            selectedYear = state.selectedYear,
            availableYears = state.availableYears,
            onSelectYear = {
                viewModel.selectYear(it)
                showYearPicker = false
            },
            onDismiss = { showYearPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditDeductionsBottomSheet(
    currencySymbol: String,
    initialConfig: GovernmentDeductionsConfig,
    currentMonthGross: Double,
    currentMonthBasic: Double,
    onDismiss: () -> Unit,
    onSave: (GovernmentDeductionsConfig) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedMode by remember(initialConfig) { mutableStateOf(initialConfig.mode) }
    var selectedSplit by remember(initialConfig) { mutableStateOf(initialConfig.cutoffSplit) }
    var includeSss by remember(initialConfig) { mutableStateOf(initialConfig.includeSss) }
    var includePhilHealth by remember(initialConfig) { mutableStateOf(initialConfig.includePhilHealth) }
    var includePagIbig by remember(initialConfig) { mutableStateOf(initialConfig.includePagIbig) }
    var isMinimumWageEarner by remember(initialConfig) { mutableStateOf(initialConfig.isMinimumWageEarner) }

    var sssText by remember(initialConfig) { mutableStateOf(formatPayrollEditable(initialConfig.sss)) }
    var philHealthText by remember(initialConfig) { mutableStateOf(formatPayrollEditable(initialConfig.philHealth)) }
    var pagIbigText by remember(initialConfig) { mutableStateOf(formatPayrollEditable(initialConfig.pagIbig)) }
    var taxText by remember(initialConfig) { mutableStateOf(formatPayrollEditable(initialConfig.withholdingTax)) }
    var customLabelText by remember(initialConfig) { mutableStateOf(initialConfig.customLabel) }
    var customAmountText by remember(initialConfig) { mutableStateOf(formatPayrollEditable(initialConfig.customAmount)) }

    val draftConfig = remember(
        selectedMode,
        selectedSplit,
        includeSss,
        includePhilHealth,
        includePagIbig,
        isMinimumWageEarner,
        sssText,
        philHealthText,
        pagIbigText,
        taxText,
        customLabelText,
        customAmountText
    ) {
        GovernmentDeductionsConfig(
            sss = sssText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
            philHealth = philHealthText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
            pagIbig = pagIbigText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
            withholdingTax = taxText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
            customLabel = customLabelText.trim().ifBlank { "Custom" },
            customAmount = customAmountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
            mode = selectedMode,
            cutoffSplit = selectedSplit,
            isMinimumWageEarner = isMinimumWageEarner,
            includeSss = includeSss,
            includePhilHealth = includePhilHealth,
            includePagIbig = includePagIbig
        )
    }

    val usingSample = currentMonthGross <= 0.004
    val previewGross = if (usingSample) 18_000.0 else currentMonthGross
    val previewBasic = if (usingSample) 18_000.0 else currentMonthBasic.coerceAtLeast(0.0)
    val autoPreview = remember(draftConfig, previewGross, previewBasic) {
        PhDeductionsCalculator.estimateForMonthlyEarnings(
            config = draftConfig,
            monthlyGross = previewGross,
            monthlyBasic = previewBasic
        )
    }
    val liveTotal = if (selectedMode == DeductionCalculationMode.AUTO_EARNINGS) {
        autoPreview.totalMonthly
    } else {
        draftConfig.totalDeductions
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(
            title = "Monthly deductions",
            subtitle = if (selectedMode == DeductionCalculationMode.AUTO_EARNINGS && usingSample) {
                "Preview based on ${formatHomeCurrency(currencySymbol, previewGross)}/mo sample"
            } else {
                "Applied to cutoff pay summaries"
            }
        )

        // Live preview summary banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.inputSurface, RoundedCornerShape(18.dp))
                .border(0.5.dp, colors.divider, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (selectedMode == DeductionCalculationMode.AUTO_EARNINGS) "Estimated monthly" else "Monthly total",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondary
                )
                Text(
                    text = if (selectedSplit == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
                        "Deducted on 2nd cutoff"
                    } else {
                        "${formatHomeCurrency(currencySymbol, liveTotal / 2.0)} per cutoff"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 11.5.sp
                    ).tabular(),
                    color = colors.textMuted
                )
            }
            Text(
                text = formatHomeCurrency(currencySymbol, liveTotal),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ).tabular(),
                color = colors.azureAccent
            )
        }

        ShiftlySlidingSegmentedControl(
            options = listOf(DeductionCalculationMode.FIXED, DeductionCalculationMode.AUTO_EARNINGS),
            selectedOption = selectedMode,
            labelProvider = { mode ->
                if (mode == DeductionCalculationMode.FIXED) "Fixed" else "Auto (PH)"
            },
            onSelect = { selectedMode = it },
            height = 42.dp,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )

        ShiftlySlidingSegmentedControl(
            options = listOf(DeductionCutoffSplit.SPLIT_BOTH_CUTOFFS, DeductionCutoffSplit.SECOND_CUTOFF_ONLY),
            selectedOption = selectedSplit,
            labelProvider = { split ->
                if (split == DeductionCutoffSplit.SPLIT_BOTH_CUTOFFS) "Split per cutoff" else "2nd cutoff only"
            },
            onSelect = { selectedSplit = it },
            height = 40.dp,
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth()
        )

        if (selectedMode == DeductionCalculationMode.FIXED) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShiftlyFormTextField(
                    label = "SSS",
                    value = sssText,
                    onValueChange = { sssText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                    placeholder = "0",
                    leadingPrefix = currencySymbol,
                    keyboardType = KeyboardType.Decimal,
                    isTabular = true,
                    modifier = Modifier.weight(1f)
                )
                ShiftlyFormTextField(
                    label = "PhilHealth",
                    value = philHealthText,
                    onValueChange = { philHealthText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                    placeholder = "0",
                    leadingPrefix = currencySymbol,
                    keyboardType = KeyboardType.Decimal,
                    isTabular = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShiftlyFormTextField(
                    label = "Pag-IBIG",
                    value = pagIbigText,
                    onValueChange = { pagIbigText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                    placeholder = "0",
                    leadingPrefix = currencySymbol,
                    keyboardType = KeyboardType.Decimal,
                    isTabular = true,
                    modifier = Modifier.weight(1f)
                )
                ShiftlyFormTextField(
                    label = "Withholding tax",
                    value = taxText,
                    onValueChange = { taxText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                    placeholder = "0",
                    leadingPrefix = currencySymbol,
                    keyboardType = KeyboardType.Decimal,
                    isTabular = true,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            val toggleCardShape = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(toggleCardShape)
                    .background(colors.inputSurface, toggleCardShape)
                    .border(0.5.dp, colors.divider, toggleCardShape)
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                DeductionToggleRow(
                    title = "SSS",
                    subtitle = "Social Security System",
                    checked = includeSss,
                    onCheckedChange = { includeSss = it }
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(colors.divider))
                DeductionToggleRow(
                    title = "PhilHealth",
                    subtitle = "Health insurance contribution",
                    checked = includePhilHealth,
                    onCheckedChange = { includePhilHealth = it }
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(colors.divider))
                DeductionToggleRow(
                    title = "Pag-IBIG",
                    subtitle = "HDMF housing fund",
                    checked = includePagIbig,
                    onCheckedChange = { includePagIbig = it }
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(colors.divider))
                DeductionToggleRow(
                    title = "Minimum wage / Tax-exempt",
                    subtitle = "Excludes BIR withholding tax",
                    checked = isMinimumWageEarner,
                    onCheckedChange = { isMinimumWageEarner = it }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ShiftlyFormTextField(
                label = "Custom label",
                value = customLabelText,
                onValueChange = { customLabelText = it },
                placeholder = "Label",
                modifier = Modifier.weight(1f)
            )
            ShiftlyFormTextField(
                label = "Custom amount",
                value = customAmountText,
                onValueChange = { customAmountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                placeholder = "0",
                leadingPrefix = currencySymbol,
                keyboardType = KeyboardType.Decimal,
                isTabular = true,
                modifier = Modifier.weight(1f)
            )
        }

        ShiftlyBlueSaveButton(
            text = "Save deductions",
            onClick = {
                haptics.confirm()
                onSave(draftConfig)
            }
        )
    }
}

@Composable
private fun DeductionToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyPressClickable(role = Role.Switch) {
                haptics.lightTick()
                onCheckedChange(!checked)
            }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 11.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        ShiftlyIosSwitch(
            checked = checked,
            onCheckedChange = {
                haptics.lightTick()
                onCheckedChange(it)
            }
        )
    }
}

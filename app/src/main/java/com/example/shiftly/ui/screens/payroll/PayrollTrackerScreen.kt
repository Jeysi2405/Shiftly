package com.example.shiftly.ui.screens.payroll

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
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

private const val PAYROLL_MASKED_AMOUNT = "×××××"

private fun formatPayrollAmount(symbol: String, amount: Double, hidden: Boolean): String {
    return if (hidden) PAYROLL_MASKED_AMOUNT else formatHomeCurrency(symbol, amount)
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
            append("Auto (PH) × $splitLabel")
            if (state.deductions.isMinimumWageEarner) append(" × Tax-exempt")
        }
    } else if (state.deductions.cutoffSplit == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
        splitLabel
    } else {
        ""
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero summary card with label outside top-left
                item(key = "thirteenth_summary") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Accrued 13th month × ${state.selectedYear}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ).tabular(),
                                color = colors.textSecondary,
                                modifier = Modifier.semantics { heading() }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyCard(ShiftlyShapes.Card)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val heroStyle = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    lineHeight = 38.sp
                                ).tabular()
                                val animatedAccrued = rememberAnimatedCurrencyAmount(state.accruedThirteenthMonth)
                                ShiftlyPrivacyContent(
                                    hidden = balancesHidden,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp)
                                ) { hidden ->
                                    if (hidden) {
                                        Text(
                                            text = PAYROLL_MASKED_AMOUNT,
                                            style = heroStyle,
                                            color = colors.textPrimary,
                                            maxLines = 1
                                        )
                                    } else {
                                        Text(
                                            text = buildHeroCurrencyAnnotatedString(
                                                formattedAmount = formatHomeCurrency(
                                                    state.currencySymbol,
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
                                    modifier = Modifier.width(114.dp)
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
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (state.useBasicPayOnly) "YTD basic pay" else "YTD total pay",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 12.sp
                                        ),
                                        color = colors.textMuted
                                    )
                                    Text(
                                        text = formatPayrollAmount(state.currencySymbol, state.ytdBasicPay, balancesHidden),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ).tabular(),
                                        color = colors.textPrimary
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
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
                                        text = formatPayrollAmount(state.currencySymbol, state.projectedYearEndPayout, balancesHidden),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ).tabular(),
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Government & payroll deductions (clean flat summary; tap to edit in sheet)
                item(key = "gov_deductions") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monthly deductions",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = if (deductionRows.isEmpty()) "Set up" else "Edit",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = colors.azureAccent,
                                modifier = Modifier
                                    .clip(ShiftlyShapes.Chip)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        showEditDeductionsSheet = true
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyCard(ShiftlyShapes.Card)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    showEditDeductionsSheet = true
                                }
                        ) {
                            if (modeSubtitle.isNotEmpty() && deductionRows.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = modeSubtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = colors.azureAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (deductionRows.isEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (isAutoMode) "Auto (PH) active" else "No deductions saved",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = if (isAutoMode) {
                                                "Log shifts this month to auto-compute"
                                            } else {
                                                "Tap to add SSS, PhilHealth, Pag-IBIG, or tax"
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontSize = 12.sp
                                            ),
                                            color = colors.textMuted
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
                                deductionRows.forEachIndexed { idx, (label, amount) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = colors.textSecondaryStrong,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatPayrollAmount(state.currencySymbol, amount, balancesHidden),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ).tabular(),
                                            color = colors.textPrimary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                            .height(1.dp)
                                            .background(dividerColor)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isAutoMode) "Est. this month" else "Total per month",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        ),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = formatPayrollAmount(state.currencySymbol, savedDeductionsTotal, balancesHidden),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ).tabular(),
                                        color = colors.azureAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // Monthly breakdown with "Show all months" toggle
                item(key = "monthly_breakdown") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monthly breakdown",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = if (showAllMonths) "Hide empty" else "Show all",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = colors.azureAccent,
                                maxLines = 1,
                                modifier = Modifier
                                    .clip(ShiftlyShapes.Chip)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        showAllMonths = !showAllMonths
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }

                        if (visibleMonths.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyCard(ShiftlyShapes.Card)
                                    .padding(vertical = 24.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No shifts recorded in ${state.selectedYear} yet",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ).tabular(),
                                    color = colors.textMuted
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyCard(ShiftlyShapes.Card)
                                    .animateContentSize(
                com.example.shiftly.ui.theme.ShiftlyMotion.sizeSpring(
                    com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                )
            )
                            ) {
                                visibleMonths.forEachIndexed { idx, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = item.monthName,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp
                                                ),
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${if (state.useBasicPayOnly) "Basic" else "Total"} pay ${formatPayrollAmount(state.currencySymbol, item.basicPay, balancesHidden)}",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontSize = 12.sp
                                                ).tabular(),
                                                color = colors.textMuted
                                            )
                                        }
                                        Text(
                                            text = formatPayrollAmount(state.currencySymbol, item.accruedShare, balancesHidden),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            ).tabular(),
                                            color = if (item.accruedShare > 0.004) colors.mintInk else colors.textMuted
                                        )
                                    }
                                    if (idx < visibleMonths.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp)
                                                .height(1.dp)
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

        // Frosted glass top bar
        ShiftlyFrostedSubScreenTopBar(
            title = "13th month & deductions",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            trailing = {
                ShiftlyTopBarActionPill(
                    label = state.selectedYear.toString(),
                    trailingIcon = PhosphorIcons.ArrowDown,
                    isAccent = false,
                    onClick = { showYearPicker = true }
                )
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
        verticalSpacing = 12.dp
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
                    text = "Monthly deductions",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = if (selectedMode == DeductionCalculationMode.AUTO_EARNINGS) {
                        if (usingSample) {
                            "Sample ${formatHomeCurrency(currencySymbol, liveTotal)}/mo at ${formatHomeCurrency(currencySymbol, 18_000.0)}/mo"
                        } else {
                            "Est. ${formatHomeCurrency(currencySymbol, liveTotal)}/mo"
                        }
                    } else {
                        "Total ${formatHomeCurrency(currencySymbol, liveTotal)}/mo"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ).tabular(),
                    color = if (liveTotal > 0.004) colors.azureAccent else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                DeductionToggleRow(
                    title = "SSS",
                    subtitle = "5% employee share, ₱250–₱1,750",
                    checked = includeSss,
                    onCheckedChange = { includeSss = it }
                )
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                DeductionToggleRow(
                    title = "PhilHealth",
                    subtitle = "2.5% basic pay, ₱250–₱2,500",
                    checked = includePhilHealth,
                    onCheckedChange = { includePhilHealth = it }
                )
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                DeductionToggleRow(
                    title = "Pag-IBIG",
                    subtitle = "2% capped at ₱200/mo",
                    checked = includePagIbig,
                    onCheckedChange = { includePagIbig = it }
                )
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
                DeductionToggleRow(
                    title = "Minimum wage / Tax-exempt",
                    subtitle = "Exempt from BIR withholding tax",
                    checked = isMinimumWageEarner,
                    onCheckedChange = { isMinimumWageEarner = it }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (usingSample) {
                        "Sample at ${formatHomeCurrency(currencySymbol, 18_000.0)}/mo"
                    } else {
                        "This month preview (${formatHomeCurrency(currencySymbol, currentMonthGross)})"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ).tabular(),
                    color = colors.textSecondary
                )
                val previewParts = buildList {
                    if (autoPreview.sss > 0.004) add("SSS ${formatHomeCurrency(currencySymbol, autoPreview.sss)}")
                    if (autoPreview.philHealth > 0.004) add("PhilHealth ${formatHomeCurrency(currencySymbol, autoPreview.philHealth)}")
                    if (autoPreview.pagIbig > 0.004) add("Pag-IBIG ${formatHomeCurrency(currencySymbol, autoPreview.pagIbig)}")
                    if (autoPreview.withholdingTax > 0.004) add("Tax ${formatHomeCurrency(currencySymbol, autoPreview.withholdingTax)}")
                    if (autoPreview.customAmount > 0.004) add("${draftConfig.customLabel} ${formatHomeCurrency(currencySymbol, autoPreview.customAmount)}")
                }
                if (previewParts.isNotEmpty()) {
                    Text(
                        text = previewParts.joinToString(" × "),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textMuted
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedSplit == DeductionCutoffSplit.SECOND_CUTOFF_ONLY) {
                            "2nd cutoff: ${formatHomeCurrency(currencySymbol, autoPreview.secondCutoffDeduction)}"
                        } else {
                            "Per cutoff: ${formatHomeCurrency(currencySymbol, autoPreview.firstCutoffDeduction)}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textSecondary
                    )
                    Text(
                        text = "${formatHomeCurrency(currencySymbol, autoPreview.totalMonthly)}/mo",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = colors.azureAccent
                    )
                }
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
                placeholder = "e.g. Union",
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
        ShiftlyIosSwitch(
            checked = checked,
            onCheckedChange = {
                haptics.lightTick()
                onCheckedChange(it)
            }
        )
    }
}

package com.example.shiftly.ui.screens.payroll

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.Month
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

private const val PAYROLL_MASKED_AMOUNT = "•••••"

private fun formatPayrollAmount(symbol: String, amount: Double, hidden: Boolean): String {
    return if (hidden) PAYROLL_MASKED_AMOUNT else formatHomeCurrency(symbol, amount)
}

private fun formatPayrollEditable(value: Double): String {
    if (!value.isFinite() || value <= 0.0) return ""
    return BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN).stripTrailingZeros().toPlainString()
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
    val deductions: GovernmentDeductionsConfig = GovernmentDeductionsConfig()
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

        PayrollTrackerUiState(
            currencySymbol = currency,
            selectedYear = year,
            availableYears = availableYears,
            ytdBasicPay = ytdBasic,
            accruedThirteenthMonth = accrued,
            projectedYearEndPayout = projected,
            useBasicPayOnly = basicOnly,
            monthlyBreakdown = breakdown,
            deductions = deductions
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

    var sssText by remember(state.deductions) {
        mutableStateOf(formatPayrollEditable(state.deductions.sss))
    }
    var philHealthText by remember(state.deductions) {
        mutableStateOf(formatPayrollEditable(state.deductions.philHealth))
    }
    var pagIbigText by remember(state.deductions) {
        mutableStateOf(formatPayrollEditable(state.deductions.pagIbig))
    }
    var taxText by remember(state.deductions) {
        mutableStateOf(formatPayrollEditable(state.deductions.withholdingTax))
    }
    var customLabelText by remember(state.deductions) {
        mutableStateOf(state.deductions.customLabel)
    }
    var customAmountText by remember(state.deductions) {
        mutableStateOf(formatPayrollEditable(state.deductions.customAmount))
    }

    val liveDeductionsTotal = remember(sssText, philHealthText, pagIbigText, taxText, customAmountText) {
        val sss = sssText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val ph = philHealthText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val pi = pagIbigText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val tx = taxText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val cu = customAmountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        sss + ph + pi + tx + cu
    }

    val activeMonths = remember(state.monthlyBreakdown) {
        state.monthlyBreakdown.filter { it.basicPay > 0.0005 || it.accruedShare > 0.0005 }
    }
    val visibleMonths = if (showAllMonths) state.monthlyBreakdown else activeMonths

    val showTopFade by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }
    val topFadeAlpha by animateFloatAsState(
        targetValue = if (showTopFade) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "payrollTopFadeAlpha"
    )

    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "13th month & deductions",
            onBack = onBack,
            trailing = {
                ShiftlyTopBarActionPill(
                    label = state.selectedYear.toString(),
                    trailingIcon = PhosphorIcons.ArrowDown,
                    isAccent = false,
                    onClick = { showYearPicker = true }
                )
            }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 28.dp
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
                                text = "Accrued 13th month · ${state.selectedYear}",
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
                                if (balancesHidden) {
                                    Text(
                                        text = PAYROLL_MASKED_AMOUNT,
                                        style = heroStyle,
                                        color = colors.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Text(
                                        text = buildHeroCurrencyAnnotatedString(
                                            formattedAmount = formatHomeCurrency(
                                                state.currencySymbol,
                                                state.accruedThirteenthMonth
                                            ),
                                            style = heroStyle,
                                            decimalColor = colors.textMuted
                                        ),
                                        style = heroStyle,
                                        color = if (state.accruedThirteenthMonth > 0.004) colors.mintInk else colors.textPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 10.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.inputSurface, CircleShape)
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    listOf(true to "Basic", false to "Total").forEach { (isBasic, label) ->
                                        val selected = state.useBasicPayOnly == isBasic
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) colors.azurePrimary else Color.Transparent,
                                                    CircleShape
                                                )
                                                .shiftlyPressClickable(role = Role.RadioButton) {
                                                    if (!selected) {
                                                        haptics.lightTick()
                                                        viewModel.setUseBasicPayOnly(isBasic)
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ),
                                                color = if (selected) colors.onAccent else colors.textSecondary,
                                                maxLines = 1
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

                // Government & payroll deductions (flat 2-col grid + live total)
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
                                text = "Deductions",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = "Total ${formatPayrollAmount(state.currencySymbol, liveDeductionsTotal, balancesHidden)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = if (liveDeductionsTotal > 0.004) colors.azureAccent else colors.textMuted
                            )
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShiftlyFormTextField(
                                    label = "SSS",
                                    value = sssText,
                                    onValueChange = { sssText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                                    placeholder = "0",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    showBorder = false,
                                    modifier = Modifier.weight(1f)
                                )
                                ShiftlyFormTextField(
                                    label = "PhilHealth",
                                    value = philHealthText,
                                    onValueChange = { philHealthText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                                    placeholder = "0",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    showBorder = false,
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
                                    onValueChange = { pagIbigText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                                    placeholder = "0",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    showBorder = false,
                                    modifier = Modifier.weight(1f)
                                )
                                ShiftlyFormTextField(
                                    label = "Withholding tax",
                                    value = taxText,
                                    onValueChange = { taxText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                                    placeholder = "0",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    showBorder = false,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShiftlyFormTextField(
                                    label = "Custom label",
                                    value = customLabelText,
                                    onValueChange = { customLabelText = it },
                                    placeholder = "e.g., Union",
                                    showBorder = false,
                                    modifier = Modifier.weight(1f)
                                )
                                ShiftlyFormTextField(
                                    label = "Custom amount",
                                    value = customAmountText,
                                    onValueChange = { customAmountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                                    placeholder = "0",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    showBorder = false,
                                    modifier = Modifier.weight(1f)
                                )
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

            // Scroll-aware top black fade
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

        // Sticky bottom Save presets button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            ShiftlyBlueSaveButton(
                text = "Save presets",
                onClick = {
                    haptics.lightTick()
                    viewModel.saveDeductions(
                        GovernmentDeductionsConfig(
                            sss = sssText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            philHealth = philHealthText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            pagIbig = pagIbigText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            withholdingTax = taxText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            customLabel = customLabelText.trim().ifBlank { "Custom" },
                            customAmount = customAmountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        )
                    )
                    onShowMessage("Deduction presets saved")
                }
            )
        }
    }

    if (showYearPicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Select year",
            options = state.availableYears,
            selectedOption = state.selectedYear,
            optionLabel = { it.toString() },
            onSelect = {
                viewModel.selectYear(it)
                showYearPicker = false
            },
            onDismiss = { showYearPicker = false }
        )
    }
}

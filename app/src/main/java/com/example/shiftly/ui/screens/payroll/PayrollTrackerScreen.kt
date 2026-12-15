package com.example.shiftly.ui.screens.payroll

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyAnimatedCurrencyText
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.theme.EmeraldSuccess
import com.example.shiftly.ui.theme.MutedText
import com.example.shiftly.ui.theme.OledCanvasBlack
import com.example.shiftly.ui.theme.OledFlatSurface
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.OledPureWhite
import com.example.shiftly.ui.theme.OledSecondaryFlat
import com.example.shiftly.ui.theme.SoraFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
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
        selectedYearFlow
    ) { currency, shifts, deductions, year ->
        val locale = Locale.getDefault()
        val yearShifts = shifts.filter { LocalDate.ofEpochDay(it.dateEpochDay).year == year }
        val ytdBasic = yearShifts.sumOf { it.totalEarned.coerceAtLeast(0.0) }
        val accrued = ytdBasic / 12.0

        val monthlyTotals = DoubleArray(13)
        yearShifts.forEach { shift ->
            val m = LocalDate.ofEpochDay(shift.dateEpochDay).monthValue
            if (m in 1..12) {
                monthlyTotals[m] += shift.totalEarned.coerceAtLeast(0.0)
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
    val haptics = LocalHapticFeedback.current

    var showYearPicker by remember { mutableStateOf(false) }

    var sssText by remember(state.deductions) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(state.deductions.sss))
    }
    var philHealthText by remember(state.deductions) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(state.deductions.philHealth))
    }
    var pagIbigText by remember(state.deductions) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(state.deductions.pagIbig))
    }
    var taxText by remember(state.deductions) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(state.deductions.withholdingTax))
    }
    var customLabelText by remember(state.deductions) {
        mutableStateOf(state.deductions.customLabel)
    }
    var customAmountText by remember(state.deductions) {
        mutableStateOf(ShiftlyFormatters.formatEditableDecimal(state.deductions.customAmount))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledCanvasBlack)
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "13th Month & Deductions",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "year_selector") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ShiftlyFormSelectorField(
                        label = "Tax / Payroll Year",
                        value = state.selectedYear.toString(),
                        onClick = { showYearPicker = true },
                        leadingIcon = Icons.Outlined.CalendarToday,
                        isTabular = true
                    )
                }
            }

            item(key = "thirteenth_summary") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .oledFlatSurface(
                            shape = RoundedCornerShape(24.dp),
                            backgroundColor = OledFlatSurface,
                            borderColor = OledHairlineBorder
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "13TH MONTH PAY ACCRUED (${state.selectedYear})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.7.sp
                            ),
                            color = MutedText
                        )

                        ShiftlyAnimatedCurrencyText(
                            currencySymbol = state.currencySymbol,
                            amount = state.accruedThirteenthMonth,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                lineHeight = 38.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (state.accruedThirteenthMonth > 0.0005) EmeraldSuccess else OledPureWhite,
                            styleHeroDecimals = true,
                            decimalColor = MutedText,
                            maxLines = 1,
                            softWrap = false
                        )

                        HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "YTD SHIFT PAY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SoraFontFamily,
                                        fontSize = 10.sp
                                    ),
                                    color = MutedText
                                )
                                Text(
                                    text = ShiftlyFormatters.formatCurrency(state.currencySymbol, state.ytdBasicPay),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SoraFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ).tabular(),
                                    color = OledPureWhite
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "PROJECTED YEAR-END",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SoraFontFamily,
                                        fontSize = 10.sp
                                    ),
                                    color = MutedText
                                )
                                Text(
                                    text = ShiftlyFormatters.formatCurrency(state.currencySymbol, state.projectedYearEndPayout),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SoraFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ).tabular(),
                                    color = OledPureWhite
                                )
                            }
                        }
                    }
                }
            }

            item(key = "gov_deductions") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "GOVERNMENT & PAYROLL DEDUCTIONS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = MutedText,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .semantics { heading() }
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .oledFlatSurface(
                                shape = RoundedCornerShape(24.dp),
                                backgroundColor = OledFlatSurface,
                                borderColor = OledHairlineBorder
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ShiftlyFormTextField(
                                    label = "SSS",
                                    value = sssText,
                                    onValueChange = { sssText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                                    placeholder = "0.00",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    modifier = Modifier.weight(1f)
                                )
                                ShiftlyFormTextField(
                                    label = "PhilHealth",
                                    value = philHealthText,
                                    onValueChange = { philHealthText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                                    placeholder = "0.00",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ShiftlyFormTextField(
                                    label = "Pag-IBIG",
                                    value = pagIbigText,
                                    onValueChange = { pagIbigText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                                    placeholder = "0.00",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    modifier = Modifier.weight(1f)
                                )
                                ShiftlyFormTextField(
                                    label = "Withholding Tax",
                                    value = taxText,
                                    onValueChange = { taxText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                                    placeholder = "0.00",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ShiftlyFormTextField(
                                    label = "Custom Label",
                                    value = customLabelText,
                                    onValueChange = { customLabelText = it },
                                    placeholder = "e.g. Union / Loan",
                                    modifier = Modifier.weight(1f)
                                )
                                ShiftlyFormTextField(
                                    label = "Custom Amount",
                                    value = customAmountText,
                                    onValueChange = { customAmountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
                                    placeholder = "0.00",
                                    leadingPrefix = state.currencySymbol,
                                    keyboardType = KeyboardType.Decimal,
                                    isTabular = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            ShiftlyBlueSaveButton(
                                text = "Save Deduction Presets",
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
                }
            }

            item(key = "monthly_breakdown") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "MONTHLY ACCRUAL BREAKDOWN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = MutedText,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .semantics { heading() }
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .oledFlatSurface(
                                shape = RoundedCornerShape(24.dp),
                                backgroundColor = OledFlatSurface,
                                borderColor = OledHairlineBorder
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            state.monthlyBreakdown.forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = item.monthName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = SoraFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ),
                                            color = OledPureWhite
                                        )
                                        Text(
                                            text = "Basic pay ${ShiftlyFormatters.formatCurrency(state.currencySymbol, item.basicPay)}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = SoraFontFamily,
                                                fontSize = 11.5.sp
                                            ).tabular(),
                                            color = OledSecondaryFlat
                                        )
                                    }
                                    Text(
                                        text = ShiftlyFormatters.formatCurrency(state.currencySymbol, item.accruedShare),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = SoraFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ).tabular(),
                                        color = if (item.accruedShare > 0.0005) EmeraldSuccess else MutedText
                                    )
                                }
                                if (index < state.monthlyBreakdown.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showYearPicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Select Year",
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

package com.example.shiftly.ui.screens.duties

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.GovernmentDeductionsConfig
import com.example.shiftly.data.local.PaydayAutoSplitRule
import com.example.shiftly.data.local.SavedShiftTime
import com.example.shiftly.data.local.ScheduledRepeatShift
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.CutoffDepositTracker
import com.example.shiftly.utils.CutoffSchedule
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.PhDeductionsCalculator
import com.example.shiftly.utils.PhilippineHolidayCalendar
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class TimeBreakdown(
    val regularHours: Double = 0.0,
    val nightDiffHours: Double = 0.0,
    val overtimeHours: Double = 0.0
)

@Immutable
data class DutiesCutoffIncome(
    val title: String = "",
    val dateRange: String = "",
    val earnings: Double = 0.0,
    val workdayCost: Double = 0.0,
    val shiftDaysCount: Int = 0,
    val totalHours: Double = 0.0,
    val governmentDeduction: Double = 0.0,
    val depositNote: String = "",
    val depositedTransfers: List<WalletTransferEntity> = emptyList()
) {
    val depositedTransfer: WalletTransferEntity?
        get() = depositedTransfers.firstOrNull()

    val isDeposited: Boolean
        get() = depositedTransfers.isNotEmpty()

    val totalDepositedAmount: Double?
        get() = if (depositedTransfers.isEmpty()) null else depositedTransfers.sumOf { it.amount }
}

@Immutable
data class DutiesUiState(
    val defaultHourlyRate: Double = 0.0,
    val currencySymbol: String = "₱",
    val cutoffSchedule: CutoffSchedule = CutoffSchedule.SEMI_MONTHLY_1_15,
    val defaultBreakMinutes: Int = 0,
    val shiftTimePresets: List<ShiftTimePreset> = ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS,
    val loggedShiftTimeChoices: List<ShiftTimePreset> = ShiftlySettingsSnapshot.DEFAULT_SHIFT_TIME_PRESETS,
    val paydayAutoSplitRule: PaydayAutoSplitRule = PaydayAutoSplitRule(),
    val selectedDutyDate: LocalDate = LocalDate.now(),
    val displayedMonth: YearMonth = YearMonth.now(),
    val availableYears: List<Int> = ShiftlyFormatters.defaultSelectableYears(),
    val monthlyTotalEarnings: Double = 0.0,
    val monthlyWorkdayCost: Double = 0.0,
    val monthlyNetProfit: Double = 0.0,
    val governmentDeductionsTotal: Double = 0.0,
    val showNetAfterDeductions: Boolean = false,
    val balancesHidden: Boolean = false,
    val monthlyTimeBreakdown: TimeBreakdown = TimeBreakdown(),
    val firstCutoffIncome: DutiesCutoffIncome = DutiesCutoffIncome(),
    val secondCutoffIncome: DutiesCutoffIncome = DutiesCutoffIncome(),
    val loggedEpochDays: Set<Long> = emptySet(),
    val scheduledRepeatShifts: List<ScheduledRepeatShift> = emptyList(),
    val scheduledEpochDays: Set<Long> = emptySet(),
    val shiftsByEpochDay: Map<Long, List<ShiftEntity>> = emptyMap(),
    val displayedShifts: List<ShiftEntity> = emptyList(),
    val lastLoggedShift: ShiftEntity? = null,
    val lastSavedShiftTime: SavedShiftTime? = null
)

class DutiesViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    private val _selectedDutyDate = MutableStateFlow(LocalDate.now())
    private val _displayedMonth = MutableStateFlow(YearMonth.now())
    private val _showNetAfterDeductions = MutableStateFlow(false)

    private val prefsFlow = combine(
        repository.defaultHourlyRate,
        repository.currencySymbol,
        repository.settingsSnapshot,
        repository.governmentDeductions,
        repository.balancesHidden
    ) { rate, currency, settings, govDeductions, balancesHidden ->
        listOf(rate, currency, settings, govDeductions, balancesHidden)
    }

    private val transfersAndScheduledFlow = combine(
        repository.allWalletTransfers,
        repository.scheduledRepeatShifts
    ) { transfers, scheduled -> transfers to scheduled }

    val uiState: StateFlow<DutiesUiState> = combine(
        prefsFlow,
        repository.allShifts,
        transfersAndScheduledFlow,
        _selectedDutyDate,
        _displayedMonth,
        _showNetAfterDeductions
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val prefsList = values[0] as List<Any>
        val defaultRate = prefsList[0] as Double
        val currency = prefsList[1] as String
        val settings = prefsList[2] as ShiftlySettingsSnapshot
        val govDeductions = prefsList[3] as GovernmentDeductionsConfig
        val balancesHidden = prefsList[4] as Boolean
        @Suppress("UNCHECKED_CAST")
        val allShifts = values[1] as List<ShiftEntity>
        @Suppress("UNCHECKED_CAST")
        val transfersAndScheduled = values[2] as Pair<List<WalletTransferEntity>, List<ScheduledRepeatShift>>
        val allTransfers = transfersAndScheduled.first
        val allScheduled = transfersAndScheduled.second
        val dutyDate = values[3] as LocalDate
        val month = values[4] as YearMonth
        val showNet = values[5] as Boolean

        val shiftsByEpochDay = allShifts.groupBy { it.dateEpochDay }
        val monthShifts = allShifts.filter { shift ->
            YearMonth.from(LocalDate.ofEpochDay(shift.dateEpochDay)) == month
        }

        var monthTotalEarned = 0.0
        var monthWorkdayCost = 0.0
        var monthRegMins = 0L
        var monthNightMins = 0L
        var monthOtMins = 0L

        monthShifts.forEach { shift ->
            val details = WageCalculator.calculateTotalEarned(
                startMillis = shift.timeInMillis,
                endMillis = shift.timeOutMillis,
                hourlyRate = shift.lockedHourlyRate,
                dayTypeStr = shift.dayType,
                breakMinutes = shift.breakMinutes
            )
            val safeWorkdayCost = shift.workdayCost.coerceAtLeast(0.0)
            monthTotalEarned += shift.totalEarned
            monthWorkdayCost += safeWorkdayCost
            monthRegMins += details.regularBaseMinutes
            monthNightMins += details.nightDiffMinutes
            monthOtMins += details.overtimeMinutes
        }

        val (firstWindow, secondWindow) = CutoffCalculator.resolveDisplayedPair(
            month = month,
            schedule = settings.cutoffSchedule,
            customFirstDay = settings.customCutoffFirstDay,
            customSecondDay = settings.customCutoffSecondDay
        )
        val firstCutoffSummary = CutoffCalculator.summarizeWindow(allShifts, firstWindow)
        val secondCutoffSummary = CutoffCalculator.summarizeWindow(allShifts, secondWindow)
        val firstStartEpoch = firstWindow.startDate.toEpochDay()
        val firstEndEpoch = firstWindow.endDate.toEpochDay()
        val secondStartEpoch = secondWindow.startDate.toEpochDay()
        val secondEndEpoch = secondWindow.endDate.toEpochDay()
        val firstCutoffShifts = allShifts.filter { it.dateEpochDay in firstStartEpoch..firstEndEpoch }
        val secondCutoffShifts = allShifts.filter { it.dateEpochDay in secondStartEpoch..secondEndEpoch }
        val firstCutoffWorkdayCost = firstCutoffShifts.sumOf { it.workdayCost.coerceAtLeast(0.0) }
        val secondCutoffWorkdayCost = secondCutoffShifts.sumOf { it.workdayCost.coerceAtLeast(0.0) }
        val firstCutoffBasic = firstCutoffShifts.sumOf {
            WageCalculator.computeBasicPayForShift(it.durationMinutes, it.lockedHourlyRate)
        }
        val secondCutoffBasic = secondCutoffShifts.sumOf {
            WageCalculator.computeBasicPayForShift(it.durationMinutes, it.lockedHourlyRate)
        }
        val resolvedDeductions = PhDeductionsCalculator.resolveMonthDeductions(
            config = govDeductions,
            firstCutoffGross = firstCutoffSummary.totalEarnings,
            firstCutoffBasic = firstCutoffBasic,
            secondCutoffGross = secondCutoffSummary.totalEarnings,
            secondCutoffBasic = secondCutoffBasic
        )

        val monthlyTimeBreakdown = TimeBreakdown(
            regularHours = monthRegMins / 60.0,
            nightDiffHours = monthNightMins / 60.0,
            overtimeHours = monthOtMins / 60.0
        )
        val dataYears = allShifts.map { LocalDate.ofEpochDay(it.dateEpochDay).year }
        val availableYears = (ShiftlyFormatters.defaultSelectableYears() + dataYears + month.year).distinct().sortedDescending()

        val firstDepositNote = CutoffDepositTracker.buildDepositNote(firstWindow)
        val secondDepositNote = CutoffDepositTracker.buildDepositNote(secondWindow)
        val firstDepositedTransfers = CutoffDepositTracker.filterWindowTransfers(
            transfers = allTransfers,
            window = firstWindow,
            payrollSource = ShiftlyRepository.PAYROLL_DEPOSIT_SOURCE
        )
        val secondDepositedTransfers = CutoffDepositTracker.filterWindowTransfers(
            transfers = allTransfers,
            window = secondWindow,
            payrollSource = ShiftlyRepository.PAYROLL_DEPOSIT_SOURCE
        )

        val zone = ZoneId.systemDefault()
        val latestLoggedShift = allShifts.maxWithOrNull(
            compareBy<ShiftEntity> { it.dateEpochDay }.thenBy { it.timeInMillis }
        )
        val resolvedLastSavedShiftTime = settings.lastSavedShiftTime ?: latestLoggedShift?.let { latest ->
            val s = Instant.ofEpochMilli(latest.timeInMillis).atZone(zone).toLocalTime()
            val e = Instant.ofEpochMilli(latest.timeOutMillis).atZone(zone).toLocalTime()
            SavedShiftTime(s.hour, s.minute, e.hour, e.minute)
        }
        val historicalLoggedTimes = allShifts
            .sortedWith(compareByDescending<ShiftEntity> { it.dateEpochDay }.thenByDescending { it.timeInMillis })
            .map { shift ->
                val s = Instant.ofEpochMilli(shift.timeInMillis).atZone(zone).toLocalTime()
                val e = Instant.ofEpochMilli(shift.timeOutMillis).atZone(zone).toLocalTime()
                SavedShiftTime(s.hour, s.minute, e.hour, e.minute)
            }
        val loggedShiftTimeChoices = ShiftTimePreset.mergeWithLoggedTimes(
            presets = settings.shiftTimePresets,
            loggedTimes = buildList {
                addAll(historicalLoggedTimes)
                if (resolvedLastSavedShiftTime != null) add(resolvedLastSavedShiftTime)
            }
        )

        DutiesUiState(
            defaultHourlyRate = defaultRate,
            currencySymbol = currency,
            cutoffSchedule = settings.cutoffSchedule,
            defaultBreakMinutes = settings.defaultBreakMinutes,
            shiftTimePresets = settings.shiftTimePresets,
            loggedShiftTimeChoices = loggedShiftTimeChoices,
            paydayAutoSplitRule = settings.paydayAutoSplitRule,
            selectedDutyDate = dutyDate,
            displayedMonth = month,
            availableYears = availableYears,
            monthlyTotalEarnings = monthTotalEarned,
            monthlyWorkdayCost = monthWorkdayCost,
            monthlyNetProfit = monthTotalEarned - monthWorkdayCost,
            governmentDeductionsTotal = resolvedDeductions.totalMonthly,
            showNetAfterDeductions = showNet,
            balancesHidden = balancesHidden,
            monthlyTimeBreakdown = monthlyTimeBreakdown,
            firstCutoffIncome = DutiesCutoffIncome(
                title = firstWindow.shortTitle,
                dateRange = firstWindow.shortRange,
                earnings = firstCutoffSummary.totalEarnings,
                workdayCost = firstCutoffWorkdayCost,
                shiftDaysCount = firstCutoffSummary.shiftDaysCount,
                totalHours = firstCutoffSummary.totalHours,
                governmentDeduction = resolvedDeductions.firstCutoffDeduction,
                depositNote = firstDepositNote,
                depositedTransfers = firstDepositedTransfers
            ),
            secondCutoffIncome = DutiesCutoffIncome(
                title = secondWindow.shortTitle,
                dateRange = secondWindow.shortRange,
                earnings = secondCutoffSummary.totalEarnings,
                workdayCost = secondCutoffWorkdayCost,
                shiftDaysCount = secondCutoffSummary.shiftDaysCount,
                totalHours = secondCutoffSummary.totalHours,
                governmentDeduction = resolvedDeductions.secondCutoffDeduction,
                depositNote = secondDepositNote,
                depositedTransfers = secondDepositedTransfers
            ),
            loggedEpochDays = shiftsByEpochDay.keys,
            scheduledRepeatShifts = allScheduled.filterNot { it.dateEpochDay in shiftsByEpochDay.keys },
            scheduledEpochDays = allScheduled
                .map { it.dateEpochDay }
                .filterNot { it in shiftsByEpochDay.keys }
                .toSet(),
            shiftsByEpochDay = shiftsByEpochDay,
            displayedShifts = monthShifts,
            lastLoggedShift = latestLoggedShift,
            lastSavedShiftTime = resolvedLastSavedShiftTime
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DutiesUiState()
        )

    fun setDutyDate(date: LocalDate) {
        _selectedDutyDate.value = date
    }

    fun updateHourlyRate(hourlyRate: Double) {
        viewModelScope.launch {
            if (hourlyRate.isFinite() && hourlyRate > 0.0) {
                repository.updateDefaultHourlyRate(hourlyRate)
            }
        }
    }

    fun toggleShowNetAfterDeductions(showNet: Boolean) {
        _showNetAfterDeductions.value = showNet
    }

    fun logManualShift(
        date: LocalDate,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        overtimeNote: String,
        dayType: DayType,
        workdayCost: Double = 0.0,
        breakMinutes: Int = 0,
        onResult: (Boolean) -> Unit = {}
    ) {
        val current = uiState.value
        val epochDay = date.toEpochDay()

        val zone = ZoneId.systemDefault()
        val startDateTime = date.atTime(LocalTime.of(startHour, startMinute))
        var endDateTime = date.atTime(LocalTime.of(endHour, endMinute))
        // Handle overnight shifts crossing midnight
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }

        val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
        val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()
        val rawMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(1L)
        val safeBreak = breakMinutes.coerceIn(0, (rawMinutes - 1L).coerceAtLeast(0L).toInt())
        val paidMinutes = (rawMinutes - safeBreak).toInt().coerceAtLeast(1)
        val lockedRate = current.defaultHourlyRate
            .takeIf { it.isFinite() && it > 0.0 }
            ?: current.lastLoggedShift?.lockedHourlyRate?.takeIf { it.isFinite() && it > 0.0 }
            ?: 0.0

        val totalEarned = WageCalculator.calculateTotalEarned(
            startMillis = startMillis,
            endMillis = endMillis,
            hourlyRate = lockedRate,
            dayTypeStr = dayType.name,
            breakMinutes = safeBreak
        ).totalEarned

        viewModelScope.launch {
            val insertedId = repository.insertShift(
                ShiftEntity(
                    dateEpochDay = epochDay,
                    timeInMillis = startMillis,
                    timeOutMillis = endMillis,
                    durationMinutes = paidMinutes,
                    lockedHourlyRate = lockedRate,
                    totalEarned = totalEarned,
                    overtimeNote = overtimeNote.trim(),
                    dayType = dayType.name,
                    workdayCost = workdayCost.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    breakMinutes = safeBreak
                )
            )
            onResult(insertedId > 0L)
        }
    }

    fun bulkLogShifts(
        dates: List<LocalDate>,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        overtimeNote: String = "",
        workdayCost: Double = 0.0,
        breakMinutes: Int = 0,
        autoDetectHolidays: Boolean = true,
        onResult: (Int) -> Unit = {}
    ) {
        val uniqueDates = dates.distinct().sorted()
        if (uniqueDates.isEmpty()) {
            onResult(0)
            return
        }
        val current = uiState.value
        val lockedRate = current.defaultHourlyRate
            .takeIf { it.isFinite() && it > 0.0 }
            ?: current.lastLoggedShift?.lockedHourlyRate?.takeIf { it.isFinite() && it > 0.0 }
            ?: 0.0
        val safeWorkdayCost = workdayCost.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        val cleanNote = overtimeNote.trim()
        val zone = ZoneId.systemDefault()

        viewModelScope.launch {
            var count = 0
            uniqueDates.forEach { date ->
                val startDateTime = date.atTime(LocalTime.of(startHour, startMinute))
                var endDateTime = date.atTime(LocalTime.of(endHour, endMinute))
                if (!endDateTime.isAfter(startDateTime)) {
                    endDateTime = endDateTime.plusDays(1)
                }
                val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
                val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()
                val rawMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(1L)
                val safeBreak = breakMinutes.coerceIn(0, (rawMinutes - 1L).coerceAtLeast(0L).toInt())
                val paidMinutes = (rawMinutes - safeBreak).toInt().coerceAtLeast(1)
                val dayType = if (autoDetectHolidays) {
                    PhilippineHolidayCalendar.findHoliday(date)?.dayType ?: DayType.ORDINARY
                } else {
                    DayType.ORDINARY
                }
                val totalEarned = WageCalculator.calculateTotalEarned(
                    startMillis = startMillis,
                    endMillis = endMillis,
                    hourlyRate = lockedRate,
                    dayTypeStr = dayType.name,
                    breakMinutes = safeBreak
                ).totalEarned
                val insertedId = repository.insertShift(
                    ShiftEntity(
                        dateEpochDay = date.toEpochDay(),
                        timeInMillis = startMillis,
                        timeOutMillis = endMillis,
                        durationMinutes = paidMinutes,
                        lockedHourlyRate = lockedRate,
                        totalEarned = totalEarned,
                        overtimeNote = cleanNote,
                        dayType = dayType.name,
                        workdayCost = safeWorkdayCost,
                        breakMinutes = safeBreak
                    )
                )
                if (insertedId > 0L) count++
            }
            onResult(count)
        }
    }

    fun scheduleOrLogRepeatShifts(
        context: android.content.Context,
        dates: List<LocalDate>,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        templateName: String = "",
        overtimeNote: String = "",
        workdayCost: Double = 0.0,
        breakMinutes: Int = 0,
        autoDetectHolidays: Boolean = true,
        onResult: (loggedCount: Int, scheduledCount: Int) -> Unit = { _, _ -> }
    ) {
        val uniqueDates = dates.distinct().sorted()
        if (uniqueDates.isEmpty()) {
            onResult(0, 0)
            return
        }
        val current = uiState.value
        val lockedRate = current.defaultHourlyRate
            .takeIf { it.isFinite() && it > 0.0 }
            ?: current.lastLoggedShift?.lockedHourlyRate?.takeIf { it.isFinite() && it > 0.0 }
            ?: 0.0
        val safeWorkdayCost = workdayCost.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        val cleanNote = overtimeNote.trim()
        val cleanTemplateName = templateName.trim()
        val zone = ZoneId.systemDefault()
        val nowMillis = System.currentTimeMillis()

        viewModelScope.launch {
            var loggedCount = 0
            val toSchedule = mutableListOf<ScheduledRepeatShift>()

            uniqueDates.forEach { date ->
                val startDateTime = date.atTime(LocalTime.of(startHour, startMinute))
                var endDateTime = date.atTime(LocalTime.of(endHour, endMinute))
                if (!endDateTime.isAfter(startDateTime)) {
                    endDateTime = endDateTime.plusDays(1)
                }
                val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
                val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()

                if (endMillis > nowMillis) {
                    toSchedule.add(
                        ScheduledRepeatShift(
                            id = "rep_${date.toEpochDay()}_${System.currentTimeMillis()}_${toSchedule.size}",
                            dateEpochDay = date.toEpochDay(),
                            startHour24 = startHour,
                            startMinute = startMinute,
                            endHour24 = endHour,
                            endMinute = endMinute,
                            templateName = cleanTemplateName,
                            breakMinutes = breakMinutes.coerceIn(0, 180),
                            autoDetectHolidays = autoDetectHolidays,
                            overtimeNote = cleanNote,
                            workdayCost = safeWorkdayCost,
                            triggerAtMillis = endMillis,
                            notified = false
                        )
                    )
                } else {
                    val rawMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(1L)
                    val safeBreak = breakMinutes.coerceIn(0, (rawMinutes - 1L).coerceAtLeast(0L).toInt())
                    val paidMinutes = (rawMinutes - safeBreak).toInt().coerceAtLeast(1)
                    val dayType = if (autoDetectHolidays) {
                        PhilippineHolidayCalendar.findHoliday(date)?.dayType ?: DayType.ORDINARY
                    } else {
                        DayType.ORDINARY
                    }
                    val totalEarned = WageCalculator.calculateTotalEarned(
                        startMillis = startMillis,
                        endMillis = endMillis,
                        hourlyRate = lockedRate,
                        dayTypeStr = dayType.name,
                        breakMinutes = safeBreak
                    ).totalEarned
                    val insertedId = repository.insertShift(
                        ShiftEntity(
                            dateEpochDay = date.toEpochDay(),
                            timeInMillis = startMillis,
                            timeOutMillis = endMillis,
                            durationMinutes = paidMinutes,
                            lockedHourlyRate = lockedRate,
                            totalEarned = totalEarned,
                            overtimeNote = cleanNote,
                            dayType = dayType.name,
                            workdayCost = safeWorkdayCost,
                            breakMinutes = safeBreak
                        )
                    )
                    if (insertedId > 0L) loggedCount++
                }
            }

            if (toSchedule.isNotEmpty()) {
                repository.addScheduledRepeatShifts(toSchedule)
                repository.updateLastSavedShiftTime(startHour, startMinute, endHour, endMinute)
                val earliestTrigger = toSchedule.minOf { it.triggerAtMillis }
                com.example.shiftly.workers.ShiftlyDailyWorker.scheduleRepeatShiftCheck(
                    context = context,
                    triggerAtMillis = earliestTrigger
                )
            }

            onResult(loggedCount, toSchedule.size)
        }
    }

    fun confirmScheduledShift(
        scheduled: ScheduledRepeatShift,
        onResult: (Boolean) -> Unit = {}
    ) {
        val date = LocalDate.ofEpochDay(scheduled.dateEpochDay)
        val dayType = if (scheduled.autoDetectHolidays) {
            PhilippineHolidayCalendar.findHoliday(date)?.dayType ?: DayType.ORDINARY
        } else {
            DayType.ORDINARY
        }
        logManualShift(
            date = date,
            startHour = scheduled.startHour24,
            startMinute = scheduled.startMinute,
            endHour = scheduled.endHour24,
            endMinute = scheduled.endMinute,
            overtimeNote = scheduled.overtimeNote,
            dayType = dayType,
            workdayCost = scheduled.workdayCost,
            breakMinutes = scheduled.breakMinutes,
            onResult = { saved ->
                viewModelScope.launch {
                    repository.removeScheduledRepeatShift(scheduled.id)
                }
                onResult(saved)
            }
        )
    }

    fun skipScheduledShift(scheduledId: String) {
        viewModelScope.launch {
            repository.removeScheduledRepeatShift(scheduledId)
        }
    }

    fun editShift(
        shift: ShiftEntity,
        date: LocalDate = LocalDate.ofEpochDay(shift.dateEpochDay),
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        dayType: DayType,
        overtimeNote: String,
        workdayCost: Double = shift.workdayCost,
        breakMinutes: Int = shift.breakMinutes,
        onResult: (Boolean) -> Unit = {}
    ) {
        val epochDay = date.toEpochDay()
        val zone = ZoneId.systemDefault()

        val startDateTime = date.atTime(LocalTime.of(startHour, startMinute))
        var endDateTime = date.atTime(LocalTime.of(endHour, endMinute))
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }

        val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
        val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()
        val rawMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(1L)
        val safeBreak = breakMinutes.coerceIn(0, (rawMinutes - 1L).coerceAtLeast(0L).toInt())
        val paidMinutes = (rawMinutes - safeBreak).toInt().coerceAtLeast(1)

        val totalEarned = WageCalculator.calculateTotalEarned(
            startMillis = startMillis,
            endMillis = endMillis,
            hourlyRate = shift.lockedHourlyRate,
            dayTypeStr = dayType.name,
            breakMinutes = safeBreak
        ).totalEarned

        viewModelScope.launch {
            val updated = repository.updateShift(
                shift.copy(
                    dateEpochDay = epochDay,
                    timeInMillis = startMillis,
                    timeOutMillis = endMillis,
                    durationMinutes = paidMinutes,
                    totalEarned = totalEarned,
                    dayType = dayType.name,
                    overtimeNote = overtimeNote.trim(),
                    workdayCost = workdayCost.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                    breakMinutes = safeBreak
                )
            )
            onResult(updated)
        }
    }

    fun depositPaydayToWallet(
        toWallet: String,
        amount: Double,
        label: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val insertedId = repository.depositPaydayToWallet(
                toWallet = toWallet,
                amount = amount,
                note = label
            )
            onResult(insertedId > 0L)
        }
    }

    fun depositPaydaySplitToWallets(
        splits: List<Pair<String, Double>>,
        label: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val saved = repository.depositPaydaySplitToWallets(
                splits = splits,
                note = label
            )
            onResult(saved)
        }
    }

    fun updatePaydayAutoSplitRule(rule: PaydayAutoSplitRule) {
        viewModelScope.launch {
            repository.updatePaydayAutoSplitRule(rule)
        }
    }

    fun undoPaydayDeposit(transfer: WalletTransferEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteWalletTransfer(transfer)
            onDone()
        }
    }

    fun undoPaydayDeposits(transfers: List<WalletTransferEntity>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteWalletTransfers(transfers)
            onDone()
        }
    }

    fun deleteShift(shift: ShiftEntity) {
        viewModelScope.launch {
            repository.deleteShift(shift)
        }
    }

    fun saveShiftTimePreset(
        startHour24: Int,
        startMinute: Int,
        endHour24: Int,
        endMinute: Int,
        name: String = ""
    ) {
        val safeStartH = startHour24.coerceIn(0, 23)
        val safeStartM = startMinute.coerceIn(0, 59)
        val safeEndH = endHour24.coerceIn(0, 23)
        val safeEndM = endMinute.coerceIn(0, 59)
        val shiftType = com.example.shiftly.data.local.WorkShiftType.fromSavedName(name)
            ?: com.example.shiftly.data.local.WorkShiftType.inferFromTime(safeStartH, safeStartM, safeEndH, safeEndM)
        val currentPresets = uiState.value.shiftTimePresets
        val exists = currentPresets.any {
            it.resolvedWorkShiftType == shiftType &&
                it.startHour24 == safeStartH &&
                it.startMinute == safeStartM &&
                it.endHour24 == safeEndH &&
                it.endMinute == safeEndM
        }
        if (exists) return

        val label = "${ShiftlyFormatters.formatCompact12h(safeStartH, safeStartM)} – ${ShiftlyFormatters.formatCompact12h(safeEndH, safeEndM)}"
        val updated = ShiftTimePreset.normalizePresetNames(
            currentPresets + ShiftTimePreset(
                id = "p_${System.currentTimeMillis()}",
                label = label,
                startHour24 = safeStartH,
                startMinute = safeStartM,
                endHour24 = safeEndH,
                endMinute = safeEndM,
                name = shiftType.label
            )
        )
        viewModelScope.launch {
            repository.updateShiftTimePresets(updated)
        }
    }

    fun updateShiftTimePreset(
        presetId: String,
        startHour24: Int,
        startMinute: Int,
        endHour24: Int,
        endMinute: Int,
        name: String
    ) {
        val safeStartH = startHour24.coerceIn(0, 23)
        val safeStartM = startMinute.coerceIn(0, 59)
        val safeEndH = endHour24.coerceIn(0, 23)
        val safeEndM = endMinute.coerceIn(0, 59)
        val shiftType = com.example.shiftly.data.local.WorkShiftType.fromSavedName(name)
            ?: com.example.shiftly.data.local.WorkShiftType.inferFromTime(safeStartH, safeStartM, safeEndH, safeEndM)
        val label = "${ShiftlyFormatters.formatCompact12h(safeStartH, safeStartM)} – ${ShiftlyFormatters.formatCompact12h(safeEndH, safeEndM)}"
        val updated = ShiftTimePreset.normalizePresetNames(
            uiState.value.shiftTimePresets.map { preset ->
                if (preset.id == presetId) {
                    preset.copy(
                        label = label,
                        startHour24 = safeStartH,
                        startMinute = safeStartM,
                        endHour24 = safeEndH,
                        endMinute = safeEndM,
                        name = shiftType.label
                    )
                } else {
                    preset
                }
            }
        )
        viewModelScope.launch {
            repository.updateShiftTimePresets(updated)
        }
    }

    fun deleteShiftTimePreset(presetId: String) {
        val currentPresets = uiState.value.shiftTimePresets
        val updated = ShiftTimePreset.normalizePresetNames(currentPresets.filterNot { it.id == presetId })
        viewModelScope.launch {
            repository.updateShiftTimePresets(updated)
        }
    }

    fun selectCalendarMonth(monthValue: Int) {
        val current = _displayedMonth.value
        _displayedMonth.value = YearMonth.of(current.year, monthValue.coerceIn(1, 12))
    }

    fun selectCalendarYear(year: Int) {
        val current = _displayedMonth.value
        _displayedMonth.value = YearMonth.of(year, current.monthValue)
    }

    fun selectCalendarMonthYear(year: Int, monthValue: Int) {
        _displayedMonth.value = YearMonth.of(year, monthValue.coerceIn(1, 12))
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DutiesViewModel(repository) as T
        }
    }
}

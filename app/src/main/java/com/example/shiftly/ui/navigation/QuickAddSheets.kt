package com.example.shiftly.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.ReceiptStorageHelper
import com.example.shiftly.data.local.SavedShiftTime
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyManualTimeRangeDialog
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.BankCardStyleSpec
import com.example.shiftly.ui.screens.CardVaultPinSheet
import com.example.shiftly.ui.screens.FirstLaunchFlowScreen
import com.example.shiftly.ui.screens.HomeActiveLoanItem
import com.example.shiftly.ui.screens.HomeScreen
import com.example.shiftly.ui.screens.canUseBiometrics
import com.example.shiftly.ui.screens.launchBiometricPrompt
import com.example.shiftly.ui.screens.activity.RecentActivityScreen
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.ToolsScreen
import com.example.shiftly.ui.screens.duties.DayTypePickerBottomSheet
import com.example.shiftly.ui.screens.duties.DutiesScreen
import com.example.shiftly.ui.screens.duties.DutiesViewModel
import com.example.shiftly.ui.screens.duties.EstimatedPayBreakdownCard
import com.example.shiftly.ui.screens.duties.ManualTimeEntryBottomSheet
import com.example.shiftly.ui.screens.duties.ScheduledTimePickerBottomSheet
import com.example.shiftly.ui.screens.expense.ExpenseScreen
import com.example.shiftly.ui.screens.expense.ExpenseViewModel
import com.example.shiftly.ui.screens.expense.categoryDisplayLabel
import com.example.shiftly.ui.screens.expense.categoryMaterialIcon
import com.example.shiftly.ui.screens.loans.ActiveLoansScreen
import com.example.shiftly.ui.screens.loans.AddEditInstallmentLoanSheet
import com.example.shiftly.ui.screens.loans.EditLoanScreen
import com.example.shiftly.ui.screens.loans.LoanDetailScreen
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.payroll.PayrollTrackerScreen
import com.example.shiftly.ui.screens.profile.ProfileScreen
import com.example.shiftly.ui.screens.recurring.RecurringBillsScreen
import com.example.shiftly.ui.screens.utang.UtangScreen
import com.example.shiftly.ui.screens.wallets.WalletsScreen
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.screens.splitbill.SplitBillScreen
import com.example.shiftly.ui.screens.toHomeActiveLoanItems
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.PhilippineHolidayCalendar
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
import com.example.shiftly.utils.WalletBalanceCalculator
import com.example.shiftly.workers.ShiftlyDailyWorker
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

internal enum class QuickActionTab(
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector
) {
    EXPENSE(
        label = "Expense",
        icon = PhosphorIcons.ReceiptLong,
        activeIcon = PhosphorIcons.ReceiptLongFill
    ),
    SHIFT(
        label = "Shift",
        icon = PhosphorIcons.Schedule,
        activeIcon = PhosphorIcons.ScheduleFill
    ),
    LOAN(
        label = "Loan",
        icon = PhosphorIcons.CreditCard,
        activeIcon = PhosphorIcons.CreditCardFill
    )
}

internal val QuickActionSheetShape = SmokedSheetTopShape
internal val QuickAddCardShape = ShiftlyShapes.Card
internal val QuickAddChipShape = ShiftlyShapes.Chip

internal fun formatQuickDateLabel(date: LocalDate, formatter: DateTimeFormatter): String {
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        today.plusDays(1) -> "Tomorrow"
        else -> date.format(formatter)
    }
}

internal fun formatQuickShiftDuration(totalMinutes: Long): String {
    val safe = totalMinutes.coerceAtLeast(0L)
    val h = safe / 60L
    val m = safe % 60L
    return when {
        h > 0L && m > 0L -> "${h}h ${m}m"
        h > 0L -> "${h}h"
        else -> "${m}m"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UnifiedQuickActionBottomSheet(
    repository: ShiftlyRepository,
    selectedTab: QuickActionTab,
    onSelectTab: (QuickActionTab) -> Unit,
    onOpenAddLoan: () -> Unit,
    onOpenWallets: () -> Unit,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit,
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) }
) {
    val colors = ShiftlyColors.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val expenseViewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory(repository))
    val dutiesViewModel: DutiesViewModel = viewModel(factory = DutiesViewModel.Factory(repository))
    val expenseState by expenseViewModel.uiState.collectAsStateWithLifecycle()
    val dutiesState by dutiesViewModel.uiState.collectAsStateWithLifecycle()
    val allLoans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val allWallets by repository.allWallets.collectAsStateWithLifecycle(initialValue = emptyList())
    val allBankCards by repository.allBankCards.collectAsStateWithLifecycle(initialValue = emptyList())
    val allExpenses by repository.allExpenses.collectAsStateWithLifecycle(initialValue = emptyList())
    val allTransfers by repository.allWalletTransfers.collectAsStateWithLifecycle(initialValue = emptyList())
    val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")

    val walletOptions = remember(allWallets, allBankCards, allExpenses, allLoans, allTransfers) {
        val allPayments = allLoans.flatMap { it.payments }
        fun netBalanceFor(key: String, startingBalance: Double, isCash: Boolean = false): Double {
            val expOut = allExpenses.filter { WalletBalanceCalculator.matchesAccountKey(it.walletName, key, isCash) }.sumOf { it.amount.coerceAtLeast(0.0) }
            val loanOut = allPayments.filter { WalletBalanceCalculator.matchesAccountKey(it.walletName, key, isCash) }.sumOf { it.amountPaid.coerceAtLeast(0.0) }
            val txIn = allTransfers.filter { WalletBalanceCalculator.matchesAccountKey(it.toWallet, key, isCash) }.sumOf { it.amount.coerceAtLeast(0.0) }
            val txOut = allTransfers.filter { WalletBalanceCalculator.matchesAccountKey(it.fromWallet, key, isCash) }.sumOf { it.amount.coerceAtLeast(0.0) }
            return startingBalance + txIn - expOut - loanOut - txOut
        }

        val list = mutableListOf<QuickAddWalletOption>()
        val usedKeys = mutableSetOf<String>()

        if (allWallets.isEmpty()) {
            val fallbackName = "Cash In Hand"
            list.add(
                QuickAddWalletOption(
                    key = fallbackName,
                    displayName = fallbackName,
                    balance = netBalanceFor(fallbackName, 0.0, isCash = true),
                    isCard = false
                )
            )
            usedKeys.add(fallbackName.lowercase(Locale.ROOT))
        } else {
            allWallets.forEach { w ->
                val cleanName = w.name.trim().ifBlank { "Cash In Hand" }
                val isCash = WalletBalanceCalculator.isCashInHandWallet(w)
                list.add(
                    QuickAddWalletOption(
                        key = cleanName,
                        displayName = cleanName,
                        balance = netBalanceFor(cleanName, w.initialBalance, isCash = isCash),
                        isCard = false
                    )
                )
                usedKeys.add(cleanName.lowercase(Locale.ROOT))
            }
        }

        allBankCards.forEach { card ->
            val baseName = card.bankName.trim().ifBlank { "Bank Card" }
            val last4 = card.last4.trim().takeLast(4)
            val candidateKey = if (usedKeys.contains(baseName.lowercase(Locale.ROOT)) && last4.isNotEmpty()) {
                "$baseName ××$last4"
            } else {
                baseName
            }
            val finalKey = if (usedKeys.contains(candidateKey.lowercase(Locale.ROOT))) {
                "$candidateKey #${card.id}"
            } else {
                candidateKey
            }
            usedKeys.add(finalKey.lowercase(Locale.ROOT))
            val style = BankCardStyleSpec.fromCard(card)
            list.add(
                QuickAddWalletOption(
                    key = finalKey,
                    displayName = baseName,
                    balance = netBalanceFor(finalKey, card.balance),
                    isCard = true,
                    last4 = last4,
                    cardAccentColor = style.accentColor(),
                    cardStyle = style
                )
            )
        }

        list
    }

    val reduceMotion = rememberReduceMotionEnabled()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = QuickActionSheetShape,
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = QuickActionSheetShape)
        ) {
            var expensePickerOpen by remember { mutableStateOf(false) }
            var shiftPickerOpen by remember { mutableStateOf(false) }
            var loanPickerOpen by remember { mutableStateOf(false) }
            val hasChildPickerOpen = expensePickerOpen || shiftPickerOpen || loanPickerOpen
            val dragHandleAlphaState = animateFloatAsState(
                targetValue = if (hasChildPickerOpen) 0f else 1f,
                animationSpec = tween(durationMillis = 140, easing = ShiftlyMotion.FluidEasing),
                label = "quickActionDragHandleAlpha"
            )
            val focusManager = LocalFocusManager.current
            val screenHeightDp = LocalConfiguration.current.screenHeightDp.dp
            val uniformPagerHeight = (screenHeightDp * 0.41f).coerceIn(330.dp, 352.dp)
            val pagerState = rememberPagerState(
                initialPage = selectedTab.ordinal,
                pageCount = { QuickActionTab.entries.size }
            )
            val latestSelectedTab by rememberUpdatedState(selectedTab)
            val tabSlideSpring = remember {
                spring<Float>(
                    dampingRatio = 0.92f,
                    stiffness = 440f
                )
            }

            LaunchedEffect(selectedTab) {
                val target = selectedTab.ordinal
                if (selectedTab == QuickActionTab.SHIFT) {
                    focusManager.clearFocus()
                }
                if (pagerState.currentPage != target && pagerState.targetPage != target) {
                    if (reduceMotion) {
                        pagerState.scrollToPage(target)
                    } else {
                        pagerState.animateScrollToPage(
                            page = target,
                            animationSpec = tabSlideSpring
                        )
                    }
                }
            }

            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.settledPage }
                    .drop(1)
                    .collect { settled ->
                        val settledTab = QuickActionTab.entries.getOrNull(settled)
                        if (settledTab != null) {
                            if (settledTab == QuickActionTab.SHIFT) {
                                focusManager.clearFocus()
                            }
                            if (settledTab != latestSelectedTab) {
                                onSelectTab(settledTab)
                            }
                        }
                    }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Anchored fixed header (drag handle + title + tab toggle never jump)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .graphicsLayer { alpha = dragHandleAlphaState.value }
                            .clip(CircleShape)
                            .background(colors.dragHandle)
                    )
                }

                ShiftlySheetHeader(
                    title = "Quick add",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                QuickActionSegmentedSwitcher(
                    selectedTab = selectedTab,
                    pageOffsetProvider = {
                        (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                            .coerceIn(0f, (QuickActionTab.entries.size - 1).toFloat())
                    },
                    onSelect = { tab ->
                        onSelectTab(tab)
                        if (tab == QuickActionTab.SHIFT) {
                            focusManager.clearFocus()
                        }
                        scope.launch {
                            if (reduceMotion) {
                                pagerState.scrollToPage(tab.ordinal)
                            } else {
                                pagerState.animateScrollToPage(
                                    page = tab.ordinal,
                                    animationSpec = tabSlideSpring
                                )
                            }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 2,
                    key = { QuickActionTab.entries[it].name },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .height(uniformPagerHeight)
                ) { pageIndex ->
                    val tab = QuickActionTab.entries[pageIndex]
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (!reduceMotion) {
                                    val pageOffset = abs(
                                        (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                                    ).coerceIn(0f, 1f)
                                    alpha = 1f - 0.30f * pageOffset
                                    val scale = 1f - 0.024f * pageOffset
                                    scaleX = scale
                                    scaleY = scale
                                }
                            }
                    ) {
                        when (tab) {
                            QuickActionTab.EXPENSE -> {
                                QuickExpenseFormContent(
                                    currencySymbol = expenseState.currencySymbol,
                                    availableCategories = expenseState.availableCategories,
                                    walletOptions = walletOptions,
                                    onAddWallet = onOpenWallets,
                                    onAddCustomCategory = { name ->
                                        expenseViewModel.addCustomCategory(name) { added ->
                                            if (added) onShowMessage("Added category \"$name\"")
                                        }
                                    },
                                    fillUniformHeight = true,
                                    onChildPickerVisibleChange = { expensePickerOpen = it },
                                    onSave = { title, amount, category, date, timestampMillis, receiptPath, walletName ->
                                        val expense = ExpenseEntity(
                                            title = title,
                                            amount = amount,
                                            category = category,
                                            dateEpochDay = date.toEpochDay(),
                                            receiptImagePath = receiptPath,
                                            createdAtMillis = timestampMillis,
                                            walletName = walletName
                                        )
                                        scope.launch {
                                            val insertedId = repository.insertExpense(expense)
                                            onDismiss()
                                            onShowUndoMessage(
                                                "Expense saved",
                                                {
                                                    scope.launch {
                                                        repository.deleteExpense(expense.copy(id = insertedId), deleteReceiptFile = false)
                                                    }
                                                },
                                                {}
                                            )
                                        }
                                    }
                                )
                            }

                            QuickActionTab.SHIFT -> {
                                QuickAddShiftTemplateListContent(
                                    templates = dutiesState.shiftTimePresets,
                                    lastSavedShiftTime = dutiesState.lastSavedShiftTime,
                                    hourlyRate = dutiesState.defaultHourlyRate,
                                    currencySymbol = dutiesState.currencySymbol,
                                    defaultBreakMinutes = dutiesState.defaultBreakMinutes,
                                    loggedEpochDays = dutiesState.loggedEpochDays,
                                    onChildPickerVisibleChange = { shiftPickerOpen = it },
                                    onAddTemplate = { name, startH, startM, endH, endM ->
                                        dutiesViewModel.saveShiftTimePreset(startH, startM, endH, endM, name)
                                        onShowMessage("Template saved")
                                    },
                                    onLogShift = { date, startH, startM, endH, endM ->
                                        val detectedDayType = PhilippineHolidayCalendar.findHoliday(date)?.dayType
                                            ?: DayType.ORDINARY
                                        dutiesViewModel.logManualShift(
                                            date = date,
                                            startHour = startH,
                                            startMinute = startM,
                                            endHour = endH,
                                            endMinute = endM,
                                            overtimeNote = "",
                                            dayType = detectedDayType,
                                            workdayCost = 0.0,
                                            breakMinutes = dutiesState.defaultBreakMinutes,
                                            onResult = { saved ->
                                                if (saved) {
                                                    onDismiss()
                                                    onShowUndoMessage(
                                                        "Shift logged",
                                                        {
                                                            scope.launch {
                                                                val match = repository.allShifts.first()
                                                                    .firstOrNull { it.dateEpochDay == date.toEpochDay() }
                                                                if (match != null) {
                                                                    repository.deleteShift(match)
                                                                }
                                                            }
                                                        },
                                                        {}
                                                    )
                                                } else {
                                                    onShowMessage("Shift already logged on that date")
                                                }
                                            }
                                        )
                                    }
                                )
                            }

                            QuickActionTab.LOAN -> {
                                QuickLoanFormContent(
                                    repository = repository,
                                    allLoans = allLoans,
                                    currencySymbol = currencySymbol,
                                    walletOptions = walletOptions,
                                    onAddWallet = onOpenWallets,
                                    onOpenAddLoan = onOpenAddLoan,
                                    onChildPickerVisibleChange = { loanPickerOpen = it },
                                    onPaid = { loanId, loanName, amountPaid ->
                                        onDismiss()
                                        onShowUndoMessage(
                                            "Paid ${formatHomeCurrency(currencySymbol, amountPaid)} for $loanName",
                                            {
                                                scope.launch {
                                                    val entry = repository.allInstallmentLoans.first()
                                                        .firstOrNull { it.loan.id == loanId }
                                                    val latestPayment = entry?.payments?.maxByOrNull { it.id }
                                                    if (entry != null && latestPayment != null) {
                                                        repository.deleteLoanPayment(entry.loan, latestPayment)
                                                    }
                                                }
                                            },
                                            {}
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionSegmentedSwitcher(
    selectedTab: QuickActionTab,
    onSelect: (QuickActionTab) -> Unit,
    modifier: Modifier = Modifier,
    pageOffsetProvider: (() -> Float)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val tabs = QuickActionTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .oledFlatSurface(
                shape = ShiftlyShapes.Control,
                backgroundColor = colors.controlTrack,
                borderColor = Color.Transparent
            )
            .padding(3.dp)
            .selectableGroup()
    ) {
        val slotWidth = maxWidth / tabs.size
        val density = LocalDensity.current
        val slotWidthPx = with(density) { slotWidth.toPx() }
        val targetOffsetPx = slotWidthPx * selectedIndex
        val fallbackOffsetPxState = animateFloatAsState(
            targetValue = targetOffsetPx,
            animationSpec = if (reduceMotion) {
                tween(0)
            } else {
                ShiftlyMotion.snappyControlSpring()
            },
            label = "quickSegmentedThumbOffsetPx"
        )

        // GPU-translated silky thumb locked 1:1 with the HorizontalPager offset
        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationX = if (pageOffsetProvider != null) {
                        slotWidthPx * pageOffsetProvider()
                    } else {
                        fallbackOffsetPxState.value
                    }
                }
                .width(slotWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(brush = colors.accentBrush(), shape = RoundedCornerShape(14.dp))
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val interactionSource = remember { MutableInteractionSource() }
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) colors.onAccent else colors.textSecondary,
                    animationSpec = ShiftlyMotion.colorTween(reduceMotion, ShiftlyMotion.TAB_SWITCH_DURATION_MS),
                    label = "quickSwitcherContent"
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .shiftlyPressEffect(interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (!isSelected) {
                                haptics.lightTick()
                                onSelect(tab)
                            }
                        }
                        .padding(horizontal = 8.dp)
                        .semantics(mergeDescendants = true) {
                            selected = isSelected
                            contentDescription = tab.label
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = if (isSelected) tab.activeIcon else tab.icon,
                        contentDescription = null,
                        tint = if (isSelected) colors.onAccent else colors.textSecondary,
                        triggerKey = isSelected,
                        animateOnMount = true,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        ),
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddShiftTemplateListContent(
    templates: List<ShiftTimePreset>,
    lastSavedShiftTime: SavedShiftTime? = null,
    hourlyRate: Double,
    currencySymbol: String,
    defaultBreakMinutes: Int,
    loggedEpochDays: Set<Long>,
    onChildPickerVisibleChange: (Boolean) -> Unit = {},
    onAddTemplate: (name: String, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit,
    onLogShift: (date: LocalDate, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val locale = LocalConfiguration.current.locales[0]
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val today = remember { LocalDate.now() }
    val zone = remember { ZoneId.systemDefault() }
    val isTodayLogged = remember(today, loggedEpochDays) { today.toEpochDay() in loggedEpochDays }
    val displayTemplates = remember(templates) { ShiftTimePreset.normalizePresetNames(templates) }

    data class PendingShiftSelection(
        val id: String,
        val title: String,
        val date: LocalDate,
        val startHour24: Int,
        val startMinute: Int,
        val endHour24: Int,
        val endMinute: Int,
        val isCustom: Boolean
    ) {
        val timeRangeLabel: String
            get() = "${ShiftlyFormatters.formatCompact12h(startHour24, startMinute)} – ${ShiftlyFormatters.formatCompact12h(endHour24, endMinute)}"
    }

    var selectedShift by remember(displayTemplates, isTodayLogged) {
        mutableStateOf(
            if (!isTodayLogged && displayTemplates.size == 1) {
                val only = displayTemplates.first()
                PendingShiftSelection(
                    id = only.id,
                    title = only.displayTitle,
                    date = today,
                    startHour24 = only.startHour24,
                    startMinute = only.startMinute,
                    endHour24 = only.endHour24,
                    endMinute = only.endMinute,
                    isCustom = false
                )
            } else {
                null
            }
        )
    }
    var isPayExpanded by remember(selectedShift?.id, selectedShift?.date) { mutableStateOf(false) }
    var showAddTemplateSheet by remember { mutableStateOf(false) }

    // Custom time -> Time picker then Date picker flow (defaults to auto-saved shift time)
    val defaultCustomStartH = lastSavedShiftTime?.startHour24 ?: displayTemplates.firstOrNull()?.startHour24 ?: 8
    val defaultCustomStartM = lastSavedShiftTime?.startMinute ?: displayTemplates.firstOrNull()?.startMinute ?: 0
    val defaultCustomEndH = lastSavedShiftTime?.endHour24 ?: displayTemplates.firstOrNull()?.endHour24 ?: 17
    val defaultCustomEndM = lastSavedShiftTime?.endMinute ?: displayTemplates.firstOrNull()?.endMinute ?: 0
    var userPickedCustomTime by remember { mutableStateOf(false) }
    var customStartHour by remember { mutableIntStateOf(defaultCustomStartH) }
    var customStartMinute by remember { mutableIntStateOf(defaultCustomStartM) }
    var customEndHour by remember { mutableIntStateOf(defaultCustomEndH) }
    var customEndMinute by remember { mutableIntStateOf(defaultCustomEndM) }
    LaunchedEffect(lastSavedShiftTime) {
        if (!userPickedCustomTime && lastSavedShiftTime != null) {
            customStartHour = lastSavedShiftTime.startHour24.coerceIn(0, 23)
            customStartMinute = lastSavedShiftTime.startMinute.coerceIn(0, 59)
            customEndHour = lastSavedShiftTime.endHour24.coerceIn(0, 23)
            customEndMinute = lastSavedShiftTime.endMinute.coerceIn(0, 59)
        }
    }
    var customDate by remember { mutableStateOf(today) }
    var pendingTemplateTitle by remember { mutableStateOf<String?>(null) }
    var showCustomTimePicker by remember { mutableStateOf(false) }
    var showCustomDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(showAddTemplateSheet, showCustomTimePicker, showCustomDatePicker) {
        onChildPickerVisibleChange(showAddTemplateSheet || showCustomTimePicker || showCustomDatePicker)
    }

    val listScrollState = rememberScrollState()
    val detailScrollState = rememberScrollState()
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val activeShiftForFooter = selectedShift
    val activeShiftAlreadyLogged = remember(activeShiftForFooter?.date, loggedEpochDays) {
        activeShiftForFooter?.let { it.date.toEpochDay() in loggedEpochDays } ?: false
    }
    val showShiftFooterDivider = if (activeShiftForFooter == null) {
        listScrollState.canScrollForward
    } else {
        detailScrollState.canScrollForward
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = selectedShift,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            transitionSpec = {
                if (reduceMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    val forward = targetState != null && initialState == null
                    val slideOffset: (Int) -> Int = { full -> if (forward) full / 7 else -full / 7 }
                    val exitOffset: (Int) -> Int = { full -> if (forward) -full / 7 else full / 7 }
                    (slideInHorizontally(
                        animationSpec = tween(200, easing = ShiftlyMotion.FluidEasing),
                        initialOffsetX = slideOffset
                    ) + fadeIn(tween(180, easing = ShiftlyMotion.FluidEasing))) togetherWith
                        (slideOutHorizontally(
                            animationSpec = tween(150, easing = ShiftlyMotion.EmphasizedAccelerate),
                            targetOffsetX = exitOffset
                        ) + fadeOut(tween(130)))
                }
            },
            label = "quickAddShiftStep"
        ) { activeShift ->
            if (activeShift == null) {
                if (displayTemplates.isEmpty() && isTodayLogged) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp)
                            .clip(ShiftlyShapes.Card)
                            .background(colors.inputSurface, ShiftlyShapes.Card)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Shift already logged today",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp
                            ),
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else if (displayTemplates.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(ShiftlyShapes.Card)
                                .background(colors.inputSurface, ShiftlyShapes.Card)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No templates yet",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .clip(ShiftlyShapes.Control)
                                .background(colors.inputSurface, ShiftlyShapes.Control)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    customDate = today
                                    showCustomTimePicker = true
                                }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.AccessTime,
                                contentDescription = null,
                                tint = colors.azureAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Custom time",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.azureAccent
                            )
                        }
                    }
                } else {
                    // 2-column grid of shift templates filling available vertical space cleanly
                    val templateRows = remember(displayTemplates) { displayTemplates.chunked(2) }
                    val fillRowsToSpace = templateRows.size <= 2
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (fillRowsToSpace) Modifier else Modifier.verticalScroll(listScrollState))
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        templateRows.forEach { rowTemplates ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (fillRowsToSpace) Modifier.weight(1f) else Modifier),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowTemplates.forEach { template ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(
                                                if (fillRowsToSpace) Modifier.fillMaxHeight() else Modifier.heightIn(min = 96.dp)
                                            )
                                            .clip(ShiftlyShapes.Card)
                                            .background(colors.inputSurface, ShiftlyShapes.Card)
                                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                                            .shiftlyPressClickable(role = Role.Button) {
                                                haptics.lightTick()
                                                if (isTodayLogged) {
                                                    customStartHour = template.startHour24
                                                    customStartMinute = template.startMinute
                                                    customEndHour = template.endHour24
                                                    customEndMinute = template.endMinute
                                                    userPickedCustomTime = true
                                                    pendingTemplateTitle = template.displayTitle
                                                    customDate = today.minusDays(1)
                                                    showCustomDatePicker = true
                                                } else {
                                                    selectedShift = PendingShiftSelection(
                                                        id = template.id,
                                                        title = template.displayTitle,
                                                        date = today,
                                                        startHour24 = template.startHour24,
                                                        startMinute = template.startMinute,
                                                        endHour24 = template.endHour24,
                                                        endMinute = template.endMinute,
                                                        isCustom = false
                                                    )
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                                    ) {
                                        Text(
                                            text = template.displayTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ),
                                            color = colors.textPrimary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = template.timeRangeLabel,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp
                                            ).tabular(),
                                            color = colors.textSecondary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val detectedDayType = remember(activeShift.date) {
                    PhilippineHolidayCalendar.findHoliday(activeShift.date)?.dayType ?: DayType.ORDINARY
                }
                val wageDetails = remember(
                    activeShift,
                    hourlyRate,
                    defaultBreakMinutes,
                    detectedDayType,
                    zone
                ) {
                    val startDt = activeShift.date.atTime(LocalTime.of(activeShift.startHour24, activeShift.startMinute))
                    var endDt = activeShift.date.atTime(LocalTime.of(activeShift.endHour24, activeShift.endMinute))
                    if (!endDt.isAfter(startDt)) endDt = endDt.plusDays(1)
                    WageCalculator.calculateTotalEarned(
                        startMillis = startDt.atZone(zone).toInstant().toEpochMilli(),
                        endMillis = endDt.atZone(zone).toInstant().toEpochMilli(),
                        hourlyRate = hourlyRate,
                        dayTypeStr = detectedDayType.name,
                        breakMinutes = defaultBreakMinutes
                    )
                }
                val payChevronRotation by animateFloatAsState(
                    targetValue = if (isPayExpanded) 180f else 0f,
                    animationSpec = if (reduceMotion) tween(0) else ShiftlyMotion.snappyControlSpring(),
                    label = "quickShiftPayChevron"
                )
                val showBackButton = activeShift.isCustom || displayTemplates.size > 1 || isTodayLogged
                val timeSubtitle = if (activeShift.isCustom || activeShift.date != today) {
                    "${activeShift.timeRangeLabel} · ${formatQuickDateLabel(activeShift.date, shortDateFormatter)}"
                } else {
                    activeShift.timeRangeLabel
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (isPayExpanded) Modifier.verticalScroll(detailScrollState) else Modifier)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (!isPayExpanded) Modifier.weight(1f) else Modifier)
                            .clip(ShiftlyShapes.Card)
                            .background(colors.inputSurface, ShiftlyShapes.Card)
                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = if (!isPayExpanded) Arrangement.SpaceBetween else Arrangement.spacedBy(14.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (showBackButton) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(colors.card, CircleShape)
                                        .clickable(role = Role.Button) {
                                            haptics.lightTick()
                                            selectedShift = if (activeShift.isCustom && !isTodayLogged && displayTemplates.size == 1) {
                                                val only = displayTemplates.first()
                                                PendingShiftSelection(
                                                    id = only.id,
                                                    title = only.displayTitle,
                                                    date = today,
                                                    startHour24 = only.startHour24,
                                                    startMinute = only.startMinute,
                                                    endHour24 = only.endHour24,
                                                    endMinute = only.endMinute,
                                                    isCustom = false
                                                )
                                            } else {
                                                null
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.ChevronLeft,
                                        contentDescription = "Back",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = if (showBackButton) 42.dp else 0.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = activeShift.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    ),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = timeSubtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.5.sp
                                    ).tabular(),
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }

                        if (hourlyRate > 0.0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(colors.divider)
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(ShiftlyShapes.Control)
                                    .background(colors.card, ShiftlyShapes.Control)
                                    .clickable(role = Role.Button) {
                                        haptics.lightTick()
                                        isPayExpanded = !isPayExpanded
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Estimated pay",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.5.sp
                                        ),
                                        color = colors.textSecondary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = formatHomeCurrency(currencySymbol, wageDetails.totalEarned),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ).tabular(),
                                            color = colors.mintTextOnSurface
                                        )
                                        Icon(
                                            imageVector = PhosphorIcons.ArrowDown,
                                            contentDescription = if (isPayExpanded) "Collapse pay" else "Expand pay",
                                            tint = colors.textMuted,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .graphicsLayer { rotationZ = payChevronRotation }
                                        )
                                    }
                                }

                                AnimatedVisibility(
                                    visible = isPayExpanded,
                                    enter = ShiftlyMotion.expandEnter(reduceMotion),
                                    exit = ShiftlyMotion.shrinkExit(reduceMotion)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(1.dp)
                                                .background(colors.divider)
                                        )
                                        val totalPaidHours = (wageDetails.regularBaseMinutes.takeIf { it > 0L }
                                            ?: (wageDetails.regularMinutes + wageDetails.nightDiffMinutes + wageDetails.overtimeMinutes)) / 60.0
                                        QuickShiftPayBreakdownRow(
                                            label = "Regular (${ShiftlyFormatters.formatHours(totalPaidHours, compact = true)})",
                                            value = formatHomeCurrency(currencySymbol, wageDetails.regularPay)
                                        )
                                        if (wageDetails.nightDiffMinutes > 0L && wageDetails.nightDiffPay > 0.004) {
                                            QuickShiftPayBreakdownRow(
                                                label = "Night diff (${ShiftlyFormatters.formatHours(wageDetails.nightDiffMinutes / 60.0, compact = true)})",
                                                value = formatHomeCurrency(currencySymbol, wageDetails.nightDiffPay, showPlus = true)
                                            )
                                        }
                                        if (wageDetails.overtimeMinutes > 0L && wageDetails.overtimePay > 0.004) {
                                            QuickShiftPayBreakdownRow(
                                                label = "Overtime (${ShiftlyFormatters.formatHours(wageDetails.overtimeMinutes / 60.0, compact = true)})",
                                                value = formatHomeCurrency(currencySymbol, wageDetails.overtimePay, showPlus = true)
                                            )
                                        }
                                        if (detectedDayType != DayType.ORDINARY) {
                                            QuickShiftPayBreakdownRow(
                                                label = detectedDayType.shortLabel,
                                                value = detectedDayType.multiplierLabel
                                            )
                                        }
                                        if (defaultBreakMinutes > 0) {
                                            QuickShiftPayBreakdownRow(
                                                label = "Meal break",
                                                value = "${defaultBreakMinutes}m"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!activeShift.isCustom && displayTemplates.size == 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .clip(ShiftlyShapes.Control)
                                .background(colors.inputSurface, ShiftlyShapes.Control)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    customDate = today
                                    showCustomTimePicker = true
                                }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.AccessTime,
                                contentDescription = null,
                                tint = colors.azureAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Custom time",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.azureAccent
                            )
                        }
                    }
                }
            }
        }

        // Pinned action button displayed right away at the same bottom anchor as Expense and Loan
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.sheetSurface)
        ) {
            if (showShiftFooterDivider) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.divider)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(
                        top = if (showShiftFooterDivider) 10.dp else 4.dp,
                        bottom = if (imeVisible) 10.dp else 20.dp
                    )
            ) {
                when {
                    activeShiftForFooter != null -> {
                        ShiftlyBlueSaveButton(
                            text = if (activeShiftAlreadyLogged) "Already logged on this date" else "Log shift",
                            enabled = !activeShiftAlreadyLogged,
                            onClick = {
                                haptics.confirm()
                                onLogShift(
                                    activeShiftForFooter.date,
                                    activeShiftForFooter.startHour24,
                                    activeShiftForFooter.startMinute,
                                    activeShiftForFooter.endHour24,
                                    activeShiftForFooter.endMinute
                                )
                            }
                        )
                    }

                    !isTodayLogged && displayTemplates.isEmpty() -> {
                        ShiftlyBlueSaveButton(
                            text = "Add template",
                            onClick = {
                                haptics.lightTick()
                                showAddTemplateSheet = true
                            }
                        )
                    }

                    else -> {
                        ShiftlyBlueSaveButton(
                            text = "Custom time",
                            onClick = {
                                haptics.lightTick()
                                customDate = today
                                showCustomTimePicker = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showCustomTimePicker) {
        ShiftlyManualTimeRangeDialog(
            initialStartHour = customStartHour,
            initialStartMinute = customStartMinute,
            initialEndHour = customEndHour,
            initialEndMinute = customEndMinute,
            onDismiss = { showCustomTimePicker = false },
            onConfirm = { sH, sM, eH, eM ->
                customStartHour = sH
                customStartMinute = sM
                customEndHour = eH
                customEndMinute = eM
                userPickedCustomTime = true
                pendingTemplateTitle = null
                showCustomTimePicker = false
                showCustomDatePicker = true
            }
        )
    }

    if (showCustomDatePicker) {
        ShiftlyDatePickerDialog(
            initialDate = customDate,
            onDismiss = {
                pendingTemplateTitle = null
                showCustomDatePicker = false
            },
            onConfirm = { pickedDate ->
                customDate = pickedDate
                showCustomDatePicker = false
                val pickedTitle = pendingTemplateTitle ?: com.example.shiftly.data.local.WorkShiftType.inferFromTime(
                    customStartHour,
                    customStartMinute,
                    customEndHour,
                    customEndMinute
                ).label
                val isFromCustom = pendingTemplateTitle == null
                pendingTemplateTitle = null
                selectedShift = PendingShiftSelection(
                    id = "custom_${pickedDate.toEpochDay()}_${customStartHour}_${customStartMinute}_${customEndHour}_${customEndMinute}",
                    title = pickedTitle,
                    date = pickedDate,
                    startHour24 = customStartHour,
                    startMinute = customStartMinute,
                    endHour24 = customEndHour,
                    endMinute = customEndMinute,
                    isCustom = isFromCustom
                )
            }
        )
    }

    if (showAddTemplateSheet) {
        com.example.shiftly.ui.screens.duties.AddEditShiftTemplateBottomSheet(
            editingPreset = null,
            onDismiss = { showAddTemplateSheet = false },
            onSave = { name, sH, sM, eH, eM ->
                onAddTemplate(name, sH, sM, eH, eM)
                showAddTemplateSheet = false
            }
        )
    }
}

@Composable
private fun QuickShiftPayBreakdownRow(
    label: String,
    value: String
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontSize = 12.5.sp
            ).tabular(),
            color = colors.textMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp
            ).tabular(),
            color = colors.textPrimary
        )
    }
}

@Composable
internal fun QuickAddSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    subtitle: String? = null,
    stackSubtitle: Boolean = false,
    unselectedContainerColor: Color = ShiftlyColors.current.inputSurface
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val containerColor by animateColorAsState(
        targetValue = if (selected) colors.azurePrimary else unselectedContainerColor,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "quickAddChipBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textPrimary,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "quickAddChipText"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textSecondary,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "quickAddChipIcon"
    )
    val subColor = if (selected) colors.onAccent.copy(alpha = 0.82f) else colors.textSecondary

    if (stackSubtitle && !subtitle.isNullOrBlank()) {
        Column(
            modifier = modifier
                .heightIn(min = 48.dp)
                .clip(QuickAddChipShape)
                .background(containerColor, QuickAddChipShape)
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    onClick()
                }
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .semantics(mergeDescendants = true) { this.selected = selected },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp
                ),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                ).tabular(),
                color = subColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(QuickAddChipShape)
            .background(containerColor, QuickAddChipShape)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .semantics(mergeDescendants = true) { this.selected = selected },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 16.sp
            ).tabular(),
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ).tabular(),
                color = subColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
internal fun QuickAddSectionLabel(
    text: String,
    trailingAction: String? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = colors.textSecondary
        )
        if (!trailingAction.isNullOrBlank() && onTrailingClick != null) {
            Text(
                text = trailingAction,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = colors.azureAccent,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) {
                        haptics.lightTick()
                        onTrailingClick()
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
internal fun QuickAddGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(QuickAddCardShape)
            .background(colors.inputSurface, QuickAddCardShape),
        content = content
    )
}

@Composable
internal fun QuickAddDetailDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(1.dp)
            .background(ShiftlyColors.current.divider)
    )
}

@Composable
internal fun QuickAddDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryValue: String? = null,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    trailingIcon: ImageVector? = PhosphorIcons.ChevronRight,
    trailingIconRotation: Float = 0f
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(end = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.card, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                ),
                color = colors.textSecondary,
                maxLines = 1
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!secondaryValue.isNullOrBlank()) {
                    Text(
                        text = secondaryValue,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 11.sp
                        ).tabular(),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier
                        .size(15.dp)
                        .graphicsLayer { rotationZ = trailingIconRotation }
                )
            }
        }
    }
}

@Composable
internal fun QuickAddMetaPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    secondaryText: String? = null,
    trailingIcon: ImageVector? = null,
    accented: Boolean = false,
    containerColor: Color = ShiftlyColors.current.inputSurface
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val contentColor = if (accented) colors.azureAccent else colors.textPrimary

    Row(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(QuickAddChipShape)
            .background(containerColor, QuickAddChipShape)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (accented) colors.azureAccent else colors.textSecondary,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 16.sp
            ).tabular(),
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (!secondaryText.isNullOrBlank()) {
            Text(
                text = secondaryText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ).tabular(),
                color = colors.textSecondary,
                maxLines = 1,
                softWrap = false
            )
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
internal fun QuickAddHeroAmountCard(
    value: String,
    onValueChange: (String) -> Unit,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    topLabel: String = "Amount",
    trailingHint: String? = null,
    trailingHintColor: Color = ShiftlyColors.current.textSecondary,
    isError: Boolean = false,
    fillAvailableHeight: Boolean = false,
    focusRequester: FocusRequester? = null,
    footerContent: (@Composable () -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val valueColor = if (isError) colors.coralTextOnSurface else colors.textPrimary
    val heroStyle = MaterialTheme.typography.displayMedium.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.6).sp,
        color = valueColor,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = "tnum"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(QuickAddCardShape)
            .background(colors.inputSurface, QuickAddCardShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillAvailableHeight) Modifier.weight(1f) else Modifier)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = if (fillAvailableHeight) Arrangement.spacedBy(6.dp, Alignment.CenterVertically) else Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = if (isError) colors.coralTextOnSurface else colors.textSecondary
                )
                if (!trailingHint.isNullOrBlank()) {
                    Text(
                        text = trailingHint,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = trailingHintColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currencySymbol.trim(),
                    style = heroStyle.copy(
                        color = if (value.isEmpty()) colors.textMuted else valueColor
                    )
                )
                Spacer(modifier = Modifier.width(2.dp))
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = ShiftlyThousandsVisualTransformation,
                    cursorBrush = SolidColor(colors.azureAccent),
                    textStyle = heroStyle,
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = "0",
                                    style = heroStyle.copy(color = colors.textMuted),
                                    maxLines = 1
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                )
                if (value.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { onValueChange("") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Clear amount",
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        if (footerContent != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.divider)
            )
            footerContent()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickAddExpenseBottomSheet(
    currencySymbol: String,
    availableCategories: List<String>,
    walletOptions: List<QuickAddWalletOption>,
    onAddWallet: () -> Unit,
    onAddCustomCategory: ((String) -> Unit)? = null,
    editingExpense: ExpenseEntity? = null,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, category: String, date: LocalDate, timestampMillis: Long, receiptPath: String?, walletName: String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var hasChildPickerOpen by remember { mutableStateOf(false) }
    val dragHandleAlphaState = animateFloatAsState(
        targetValue = if (hasChildPickerOpen) 0f else 1f,
        animationSpec = tween(durationMillis = 140, easing = ShiftlyMotion.FluidEasing),
        label = "quickExpenseDragHandleAlpha"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = QuickActionSheetShape,
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = QuickActionSheetShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .graphicsLayer { alpha = dragHandleAlphaState.value }
                            .clip(CircleShape)
                            .background(colors.dragHandle)
                    )
                }

                ShiftlySheetHeader(
                    title = if (editingExpense != null) "Edit expense" else "Add expense",
                    modifier = Modifier.padding(horizontal = 20.dp),
                    trailingContent = if (editingExpense != null && onDelete != null) {
                        {
                            IconButton(
                                onClick = {
                                    haptics.lightTick()
                                    onDelete()
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Delete,
                                    contentDescription = "Delete expense",
                                    tint = colors.iconNeutral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        null
                    }
                )

                QuickExpenseFormContent(
                    currencySymbol = currencySymbol,
                    availableCategories = availableCategories,
                    walletOptions = walletOptions,
                    onAddWallet = {
                        onDismiss()
                        onAddWallet()
                    },
                    onAddCustomCategory = onAddCustomCategory,
                    editingExpense = editingExpense,
                    onChildPickerVisibleChange = { hasChildPickerOpen = it },
                    onSave = { title, amount, category, date, timestampMillis, receiptPath, walletName ->
                        onSave(title, amount, category, date, timestampMillis, receiptPath, walletName)
                        onDismiss()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickExpenseFormContent(
    currencySymbol: String,
    availableCategories: List<String>,
    walletOptions: List<QuickAddWalletOption>,
    onAddWallet: () -> Unit,
    onAddCustomCategory: ((String) -> Unit)? = null,
    editingExpense: ExpenseEntity? = null,
    fillUniformHeight: Boolean = false,
    onChildPickerVisibleChange: (Boolean) -> Unit = {},
    onSave: (title: String, amount: Double, category: String, date: LocalDate, timestampMillis: Long, receiptPath: String?, walletName: String) -> Unit
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("h:mm a", locale) }
    val zone = remember { ZoneId.systemDefault() }
    val categoryOptions = remember(availableCategories, editingExpense?.category) {
        val base = availableCategories.ifEmpty { ExpenseViewModel.EXPENSE_CATEGORIES }
        val existingCat = editingExpense?.category?.trim().orEmpty()
        if (existingCat.isNotEmpty() && base.none { it.equals(existingCat, ignoreCase = true) }) {
            base + existingCat
        } else {
            base
        }
    }
    val scope = rememberCoroutineScope()

    var amountText by remember(editingExpense?.id) {
        mutableStateOf(
            editingExpense?.let { ShiftlyFormatters.formatEditableDecimal(it.amount) }.orEmpty()
        )
    }
    var description by remember(editingExpense?.id) {
        mutableStateOf(editingExpense?.title.orEmpty())
    }
    var selectedCategory by remember(editingExpense?.id, categoryOptions) {
        mutableStateOf(
            editingExpense?.category?.takeIf { it.isNotBlank() }
                ?: categoryOptions.firstOrNull()
                ?: "Food"
        )
    }
    var selectedWalletKey by remember(editingExpense?.id) {
        mutableStateOf(
            editingExpense?.walletName?.takeIf { it.isNotBlank() }
                ?: walletOptions.firstOrNull()?.key
                ?: "Cash In Hand"
        )
    }
    LaunchedEffect(walletOptions) {
        if (walletOptions.isNotEmpty() && walletOptions.none { it.key.equals(selectedWalletKey, ignoreCase = true) }) {
            selectedWalletKey = walletOptions.first().key
        }
    }
    val selectedWalletOption = remember(walletOptions, selectedWalletKey) {
        walletOptions.firstOrNull { it.key.equals(selectedWalletKey, ignoreCase = true) } ?: walletOptions.firstOrNull()
    }
    var selectedDate by remember(editingExpense?.id) {
        mutableStateOf(
            editingExpense?.let { LocalDate.ofEpochDay(it.dateEpochDay) } ?: LocalDate.now()
        )
    }
    var selectedTime by remember(editingExpense?.id) {
        mutableStateOf(
            editingExpense?.createdAtMillis?.takeIf { it > 0L }?.let { millis ->
                java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalTime()
            } ?: LocalTime.now()
        )
    }
    var savedReceiptPath by remember(editingExpense?.id) {
        mutableStateOf(editingExpense?.receiptImagePath)
    }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isProcessingCameraPhoto by remember { mutableStateOf(false) }

    var showDetailsSheet by remember { mutableStateOf(false) }
    var showReceiptActions by remember { mutableStateOf(false) }
    var showWalletPrompt by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showNewCategoryInput by remember { mutableStateOf(false) }
    var newCategoryDraft by remember { mutableStateOf("") }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val previousPath = savedReceiptPath
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    if (!previousPath.isNullOrBlank()) {
                        ReceiptStorageHelper.deleteReceiptFile(previousPath)
                    }
                    ReceiptStorageHelper.saveUriToLocalReceipts(context, uri)
                }
                savedReceiptPath = savedPath
                showReceiptActions = false
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null) {
            isProcessingCameraPhoto = true
            val previousPath = savedReceiptPath
            scope.launch {
                try {
                    val savedPath = withContext(Dispatchers.IO) {
                        if (file.exists() && file.length() > 0L) {
                            ReceiptStorageHelper.applyTimestampWatermark(file)
                            if (!previousPath.isNullOrBlank()) {
                                ReceiptStorageHelper.deleteReceiptFile(previousPath)
                            }
                            file.absolutePath
                        } else {
                            file.delete()
                            null
                        }
                    }
                    if (savedPath != null) {
                        savedReceiptPath = savedPath
                        showReceiptActions = false
                    }
                } finally {
                    isProcessingCameraPhoto = false
                }
            }
        } else if (file != null) {
            scope.launch(Dispatchers.IO) { file.delete() }
        }
    }

    val thumbSizePx = with(LocalDensity.current) { 40.dp.roundToPx() }
    val receiptThumbRequest = remember(savedReceiptPath, thumbSizePx, context) {
        savedReceiptPath?.let { path ->
            ImageRequest.Builder(context)
                .data(File(path))
                .size(thumbSizePx, thumbSizePx)
                .scale(Scale.FILL)
                .crossfade(true)
                .build()
        }
    }

    val anyPickerOpen = showDetailsSheet || showWalletPrompt || showDatePicker || showTimePicker
    LaunchedEffect(anyPickerOpen) {
        onChildPickerVisibleChange(anyPickerOpen)
    }

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull() ?: 0.0 }
    val canSubmit = parsedAmount.isFinite() &&
        parsedAmount > 0.0 &&
        !isProcessingCameraPhoto
    val saveLabel = if (canSubmit) {
        "Save expense × ${formatHomeCurrency(currencySymbol, parsedAmount)}"
    } else {
        "Save expense"
    }

    val formScrollState = rememberScrollState()
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showFooterDivider = imeVisible || formScrollState.canScrollForward
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    val categoryChevronRotation by animateFloatAsState(
        targetValue = if (categoryMenuExpanded) 180f else 0f,
        animationSpec = if (rememberReduceMotionEnabled()) tween(0) else ShiftlyMotion.snappyControlSpring(),
        label = "expenseCategoryDropdownChevron"
    )

    val stretchExpenseHero = fillUniformHeight && !showNewCategoryInput && !imeVisible

    Column(
        modifier = if (fillUniformHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = fillUniformHeight)
                .then(if (stretchExpenseHero) Modifier else Modifier.verticalScroll(formScrollState))
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Hero Amount + clear optional note card (expands smoothly to fill Quick Add gap)
            QuickAddHeroAmountCard(
                value = amountText,
                onValueChange = { input ->
                    amountText = ShiftlyFormatters.filterDecimalInput(input, maxDecimalPlaces = 3)
                },
                currencySymbol = currencySymbol,
                topLabel = "Amount",
                trailingHint = null,
                fillAvailableHeight = stretchExpenseHero,
                modifier = if (stretchExpenseHero) Modifier.weight(1f) else Modifier,
                footerContent = {
                    val noteStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = colors.textPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BasicTextField(
                            value = description,
                            onValueChange = { description = it },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            cursorBrush = SolidColor(colors.azureAccent),
                            textStyle = noteStyle,
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (description.isEmpty()) {
                                        Text(
                                            text = "Add note",
                                            style = noteStyle.copy(
                                                fontWeight = FontWeight.Normal,
                                                color = colors.textMuted
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (description.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { description = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Clear note",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            )

            // 2. Details button (left) + Category dropdown menu (right, beside Details)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .clip(ShiftlyShapes.Control)
                            .background(colors.inputSurface, ShiftlyShapes.Control)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showDetailsSheet = true
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Edit,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Details",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = PhosphorIcons.ChevronRight,
                            contentDescription = "Edit expense details",
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Box {
                        Row(
                            modifier = Modifier
                                .wrapContentWidth()
                                .widthIn(max = 196.dp)
                                .defaultMinSize(minHeight = 46.dp)
                                .clip(ShiftlyShapes.Control)
                                .background(colors.inputSurface, ShiftlyShapes.Control)
                                .shiftlyPressClickable(role = Role.DropdownList) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    categoryMenuExpanded = true
                                }
                                .padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.card, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryMaterialIcon(selectedCategory),
                                    contentDescription = null,
                                    tint = colors.azureAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = categoryDisplayLabel(selectedCategory),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = PhosphorIcons.ArrowDown,
                                contentDescription = "Choose category",
                                tint = colors.textMuted,
                                modifier = Modifier
                                    .size(15.dp)
                                    .graphicsLayer { rotationZ = categoryChevronRotation }
                            )
                        }

                        DropdownMenu(
                            expanded = categoryMenuExpanded,
                            onDismissRequest = { categoryMenuExpanded = false },
                            offset = DpOffset(x = 0.dp, y = 8.dp),
                            containerColor = colors.card,
                            shape = ShiftlyShapes.Card,
                            tonalElevation = 0.dp,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .wrapContentWidth()
                                .heightIn(max = 280.dp)
                        ) {
                            categoryOptions.forEachIndexed { idx, category ->
                                val isSelected = selectedCategory.equals(category, ignoreCase = true)
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = categoryDisplayLabel(category),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = categoryMaterialIcon(category),
                                            contentDescription = null,
                                            tint = if (isSelected) colors.azureAccent else colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = PhosphorIcons.Check,
                                                contentDescription = "Selected",
                                                tint = colors.azureAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedCategory = category
                                        categoryMenuExpanded = false
                                    }
                                )
                                if (idx < categoryOptions.lastIndex || onAddCustomCategory != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
                                            .height(1.dp)
                                            .background(colors.divider)
                                    )
                                }
                            }

                            if (onAddCustomCategory != null) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "New category",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ),
                                            color = colors.azureAccent
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = PhosphorIcons.Add,
                                            contentDescription = null,
                                            tint = colors.azureAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        categoryMenuExpanded = false
                                        showNewCategoryInput = true
                                    }
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showNewCategoryInput && onAddCustomCategory != null,
                    enter = ShiftlyMotion.expandEnter(rememberReduceMotionEnabled()),
                    exit = ShiftlyMotion.shrinkExit(rememberReduceMotionEnabled())
                ) {
                    val cleanDraft = newCategoryDraft.trim().replace(Regex("\\s+"), " ").take(24)
                    val canAddCat = cleanDraft.isNotEmpty() &&
                        categoryOptions.none { it.equals(cleanDraft, ignoreCase = true) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShiftlyFormTextField(
                            label = "New category name",
                            value = newCategoryDraft,
                            onValueChange = { if (it.length <= 24) newCategoryDraft = it },
                            placeholder = "Category name",
                            capitalization = KeyboardCapitalization.Words,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (canAddCat && onAddCustomCategory != null) {
                                    onAddCustomCategory(cleanDraft)
                                    selectedCategory = cleanDraft
                                    newCategoryDraft = ""
                                    showNewCategoryInput = false
                                }
                            },
                            enabled = canAddCat,
                            shape = ShiftlyShapes.Control,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.azurePrimary,
                                contentColor = colors.onAccent,
                                disabledContainerColor = colors.inputSurface,
                                disabledContentColor = colors.disabledContent
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                            modifier = Modifier
                                .padding(top = 20.dp)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // Pinned Save Expense footer always displayed directly above the keyboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.sheetSurface)
        ) {
            if (showFooterDivider) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.divider)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(
                        top = if (showFooterDivider) 10.dp else 4.dp,
                        bottom = if (imeVisible) 10.dp else 20.dp
                    )
            ) {
                ShiftlyBlueSaveButton(
                    text = if (editingExpense != null) "Save changes" else saveLabel,
                    enabled = canSubmit,
                    onClick = {
                        if (canSubmit) {
                            val finalTitle = description.trim().ifBlank { categoryDisplayLabel(selectedCategory) }
                            val timestampMillis = ZonedDateTime.of(selectedDate, selectedTime, zone)
                                .toInstant()
                                .toEpochMilli()
                            onSave(
                                finalTitle,
                                parsedAmount,
                                selectedCategory,
                                selectedDate,
                                timestampMillis,
                                savedReceiptPath,
                                selectedWalletOption?.key ?: selectedWalletKey
                            )
                        }
                    }
                )
            }
        }
    }

    if (showDetailsSheet) {
        val detailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ShiftlyModalBottomSheet(
            onDismiss = { showDetailsSheet = false },
            sheetState = detailsSheetState,
            verticalSpacing = 14.dp
        ) {
            ShiftlySheetHeader(title = "Expense details")

            QuickAddGroupedCard {
                QuickAddDetailRow(
                    icon = PhosphorIcons.AccountBalanceWallet,
                    label = "Pay from",
                    value = selectedWalletOption?.displayName ?: selectedWalletKey,
                    secondaryValue = selectedWalletOption?.let {
                        "Balance ${formatHomeCurrency(currencySymbol, it.balance)}"
                    },
                    onClick = { showWalletPrompt = true }
                )
                QuickAddDetailDivider()
                QuickAddDetailRow(
                    icon = PhosphorIcons.CalendarToday,
                    label = "Date",
                    value = formatQuickDateLabel(selectedDate, shortDateFormatter),
                    onClick = { showDatePicker = true }
                )
                QuickAddDetailDivider()
                QuickAddDetailRow(
                    icon = PhosphorIcons.AccessTime,
                    label = "Time",
                    value = selectedTime.format(timeFormatter),
                    onClick = { showTimePicker = true }
                )
                QuickAddDetailDivider()
                if (receiptThumbRequest != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AsyncImage(
                                model = receiptThumbRequest,
                                contentDescription = "Receipt preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column {
                                Text(
                                    text = "Receipt photo",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Attached",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 11.sp
                                    ),
                                    color = colors.mintTextOnSurface
                                )
                            }
                        }
                        Text(
                            text = "Remove",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colors.coralTextOnSurface,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val oldPath = savedReceiptPath
                                    savedReceiptPath = null
                                    if (!oldPath.isNullOrBlank()) {
                                        scope.launch(Dispatchers.IO) {
                                            ReceiptStorageHelper.deleteReceiptFile(oldPath)
                                        }
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    val receiptChevronRotation by animateFloatAsState(
                        targetValue = if (showReceiptActions) 180f else 0f,
                        animationSpec = if (rememberReduceMotionEnabled()) tween(0) else ShiftlyMotion.snappyControlSpring(),
                        label = "receiptChevronRotation"
                    )
                    QuickAddDetailRow(
                        icon = PhosphorIcons.Camera,
                        label = "Receipt",
                        value = if (isProcessingCameraPhoto) "Saving..." else if (showReceiptActions) "Choose below" else "Add photo",
                        valueColor = if (showReceiptActions) colors.azureAccent else colors.textMuted,
                        trailingIcon = PhosphorIcons.ArrowDown,
                        trailingIconRotation = receiptChevronRotation,
                        onClick = { showReceiptActions = !showReceiptActions }
                    )
                }

                AnimatedVisibility(
                    visible = showReceiptActions && receiptThumbRequest == null,
                    enter = ShiftlyMotion.expandEnter(rememberReduceMotionEnabled()),
                    exit = ShiftlyMotion.shrinkExit(rememberReduceMotionEnabled())
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickAddMetaPill(
                            label = "Take photo",
                            leadingIcon = PhosphorIcons.Camera,
                            containerColor = colors.card,
                            onClick = {
                                if (isProcessingCameraPhoto) return@QuickAddMetaPill
                                scope.launch {
                                    val created = withContext(Dispatchers.IO) {
                                        runCatching {
                                            ReceiptStorageHelper.createCameraReceiptTarget(context)
                                        }.getOrNull()
                                    } ?: return@launch
                                    pendingCameraFile = created.first
                                    val launched = runCatching {
                                        cameraLauncher.launch(created.second)
                                    }.isSuccess
                                    if (!launched) {
                                        pendingCameraFile = null
                                        withContext(Dispatchers.IO) { created.first.delete() }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickAddMetaPill(
                            label = "From gallery",
                            leadingIcon = PhosphorIcons.Gallery,
                            containerColor = colors.card,
                            onClick = {
                                if (!isProcessingCameraPhoto) {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            ShiftlyBlueSaveButton(
                text = "Done",
                onClick = { showDetailsSheet = false }
            )
        }
    }

    if (showWalletPrompt) {
        QuickAddWalletPickerSheet(
            wallets = walletOptions,
            selectedWalletKey = selectedWalletOption?.key ?: selectedWalletKey,
            currencySymbol = currencySymbol,
            enteredAmount = parsedAmount,
            onSelect = { option ->
                selectedWalletKey = option.key
                showWalletPrompt = false
            },
            onAddWallet = {
                showWalletPrompt = false
                onAddWallet()
            },
            onDismiss = { showWalletPrompt = false }
        )
    }

    if (showDatePicker) {
        ShiftlyDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                selectedDate = picked
                showDatePicker = false
            }
        )
    }

    if (showTimePicker) {
        ShiftlyTimePickerDialog(
            title = "Select time",
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                selectedTime = LocalTime.of(h, m)
                showTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickLoanFormContent(
    repository: ShiftlyRepository,
    allLoans: List<InstallmentLoanWithPayments>,
    currencySymbol: String,
    walletOptions: List<QuickAddWalletOption>,
    onAddWallet: () -> Unit,
    onOpenAddLoan: () -> Unit,
    onChildPickerVisibleChange: (Boolean) -> Unit = {},
    onPaid: (loanId: Long, loanName: String, amountPaid: Double) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotionEnabled()
    val scope = rememberCoroutineScope()
    val locale = LocalConfiguration.current.locales[0]
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("h:mm a", locale) }
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }
    val monthDayFormatter = remember { DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH) }

    val activeLoans = remember(allLoans, today) {
        allLoans.toHomeActiveLoanItems(today, monthDayFormatter)
    }

    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    if (activeLoans.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp)
                    .clip(QuickAddCardShape)
                    .background(colors.inputSurface, QuickAddCardShape)
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = PhosphorIcons.CreditCard,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "No active loans",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = colors.textPrimary
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.sheetSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 4.dp, bottom = if (imeVisible) 10.dp else 20.dp)
                ) {
                    ShiftlyBlueSaveButton(
                        text = "Add loan",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenAddLoan()
                        }
                    )
                }
            }
        }
    } else {
        var selectedLoanId by remember(activeLoans) {
            mutableStateOf<Long?>(if (activeLoans.size == 1) activeLoans.first().id else null)
        }
        val selectedLoan = remember(activeLoans, selectedLoanId) {
            when {
                activeLoans.size == 1 -> activeLoans.first()
                selectedLoanId != null -> activeLoans.firstOrNull { it.id == selectedLoanId }
                else -> null
            }
        }
        var amountText by remember(selectedLoan?.id) {
            mutableStateOf(
                selectedLoan?.let { ShiftlyFormatters.formatEditableDecimal(it.suggestedPayment) }.orEmpty()
            )
        }
        var selectedDate by remember(selectedLoan?.id) { mutableStateOf(today) }
        var selectedTime by remember(selectedLoan?.id) { mutableStateOf(LocalTime.now()) }
        var selectedWalletKey by remember {
            mutableStateOf(walletOptions.firstOrNull()?.key ?: "Cash In Hand")
        }
        LaunchedEffect(walletOptions) {
            if (walletOptions.isNotEmpty() && walletOptions.none { it.key.equals(selectedWalletKey, ignoreCase = true) }) {
                selectedWalletKey = walletOptions.first().key
            }
        }
        val selectedWalletOption = remember(walletOptions, selectedWalletKey) {
            walletOptions.firstOrNull { it.key.equals(selectedWalletKey, ignoreCase = true) } ?: walletOptions.firstOrNull()
        }
        var showDetailsSheet by remember { mutableStateOf(false) }
        var showWalletPicker by remember { mutableStateOf(false) }
        var showDatePicker by remember { mutableStateOf(false) }
        var showTimePicker by remember { mutableStateOf(false) }

        LaunchedEffect(showDetailsSheet, showWalletPicker, showDatePicker, showTimePicker) {
            onChildPickerVisibleChange(showDetailsSheet || showWalletPicker || showDatePicker || showTimePicker)
        }

        val parsedAmount = remember(amountText) {
            val trimmed = amountText.trim()
            if (trimmed.isEmpty() || trimmed == ".") null
            else (if (trimmed.startsWith(".")) "0$trimmed" else trimmed).toDoubleOrNull()?.takeIf { it.isFinite() }
        }
        val isOverRemaining = selectedLoan != null && parsedAmount != null && parsedAmount > selectedLoan.remainingBalance + 0.009
        val canPay = selectedLoan != null && parsedAmount != null && parsedAmount > 0.0 && !isOverRemaining
        val payLabel = parsedAmount?.takeIf { canPay }?.let {
            "Pay ${formatHomeCurrency(currencySymbol, it)}"
        } ?: "Log payment"

        val gridScrollState = rememberScrollState()
        val detailScrollState = rememberScrollState()
        val showLoanFooterDivider = if (selectedLoan == null) {
            gridScrollState.canScrollForward
        } else {
            imeVisible || detailScrollState.canScrollForward
        }

        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = selectedLoan,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                transitionSpec = {
                    if (reduceMotion) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        val forward = targetState != null && initialState == null
                        val slideOffset: (Int) -> Int = { full -> if (forward) full / 7 else -full / 7 }
                        val exitOffset: (Int) -> Int = { full -> if (forward) -full / 7 else full / 7 }
                        (slideInHorizontally(
                            animationSpec = tween(200, easing = ShiftlyMotion.FluidEasing),
                            initialOffsetX = slideOffset
                        ) + fadeIn(tween(180, easing = ShiftlyMotion.FluidEasing))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(150, easing = ShiftlyMotion.EmphasizedAccelerate),
                                targetOffsetX = exitOffset
                            ) + fadeOut(tween(130)))
                    }
                },
                label = "quickAddLoanStep"
            ) { activeLoan ->
                if (activeLoan == null) {
                    // Step 1 (multiple loans): 2-column grid filling space cleanly
                    val loanRows = remember(activeLoans) { activeLoans.chunked(2) }
                    val fillLoanRows = loanRows.size <= 2
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (fillLoanRows) Modifier else Modifier.verticalScroll(gridScrollState))
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        loanRows.forEach { rowLoans ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (fillLoanRows) Modifier.weight(1f) else Modifier),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                rowLoans.forEach { loanItem ->
                                    val isOverdue = loanItem.dueStatus == LoanDueStatus.OVERDUE
                                    val cleanDueLabel = loanItem.nextDueDateLabel.replaceFirst("Starts ", "Due ")
                                    val monthsLeftLabel = if (loanItem.monthsLeft == 1) {
                                        "1 month left"
                                    } else {
                                        "${loanItem.monthsLeft} months left"
                                    }
                                    val priceDisplay = formatHomeCurrency(
                                        currencySymbol,
                                        loanItem.finalPrice.takeIf { it > 0.004 } ?: loanItem.remainingBalance
                                    )

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(if (fillLoanRows) Modifier.fillMaxHeight() else Modifier)
                                            .clip(QuickAddCardShape)
                                            .background(colors.inputSurface, QuickAddCardShape)
                                            .shiftlyPressClickable(role = Role.Button) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedLoanId = loanItem.id
                                            }
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalArrangement = if (fillLoanRows) Arrangement.SpaceBetween else Arrangement.spacedBy(4.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = loanItem.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.5.sp
                                                ),
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = priceDisplay,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp
                                                ).tabular(),
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = cleanDueLabel,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ),
                                                color = if (isOverdue) colors.coralTextOnSurface else colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = monthsLeftLabel,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.5.sp
                                                ).tabular(),
                                                color = colors.textMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Step 2 (single loan directly, or after selecting a loan): summary + editable monthly pay + Details button
                    val isOverdue = activeLoan.dueStatus == LoanDueStatus.OVERDUE
                    val cleanDueLabel = activeLoan.nextDueDateLabel.replaceFirst("Starts ", "Due ")
                    val monthsLeftLabel = if (activeLoan.monthsLeft == 1) {
                        "1 month left"
                    } else {
                        "${activeLoan.monthsLeft} months left"
                    }
                    val priceDisplay = formatHomeCurrency(
                        currencySymbol,
                        activeLoan.finalPrice.takeIf { it > 0.004 } ?: activeLoan.remainingBalance
                    )
                    val stretchLoanHero = !imeVisible

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (stretchLoanHero) Modifier else Modifier.verticalScroll(detailScrollState))
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Compact loan summary card (Name, Price, Due date, Months left)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(QuickAddCardShape)
                                .background(colors.inputSurface, QuickAddCardShape)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (activeLoans.size > 1) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(colors.card, CircleShape)
                                        .clickable(role = Role.Button) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedLoanId = null
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.ChevronLeft,
                                        contentDescription = "Back to loans",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activeLoan.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp)
                                    )
                                    Text(
                                        text = priceDisplay,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        ).tabular(),
                                        color = colors.textPrimary,
                                        maxLines = 1
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = cleanDueLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isOverdue) colors.coralTextOnSurface else colors.textSecondary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = monthsLeftLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        ).tabular(),
                                        color = colors.textMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Editable monthly pay amount (fills vertical gap cleanly)
                        QuickAddHeroAmountCard(
                            value = amountText,
                            onValueChange = { input ->
                                amountText = ShiftlyFormatters.filterDecimalInput(input, maxDecimalPlaces = 3)
                            },
                            currencySymbol = currencySymbol,
                            topLabel = "Monthly pay",
                            trailingHint = if (isOverRemaining) {
                                "Exceeds ${formatHomeCurrency(currencySymbol, activeLoan.remainingBalance)}"
                            } else {
                                null
                            },
                            trailingHintColor = if (isOverRemaining) colors.coralTextOnSurface else colors.textSecondary,
                            isError = isOverRemaining,
                            fillAvailableHeight = stretchLoanHero,
                            modifier = if (stretchLoanHero) Modifier.weight(1f) else Modifier
                        )

                        // Details button opening secondary bottom sheet for Pay from, Time, Date
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .clip(ShiftlyShapes.Control)
                                .background(colors.inputSurface, ShiftlyShapes.Control)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showDetailsSheet = true
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Edit,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Details",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = PhosphorIcons.ChevronRight,
                                contentDescription = "Edit loan payment details",
                                tint = colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Pinned action button displayed right away at the same bottom anchor as Expense and Shift
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.sheetSurface)
            ) {
                if (showLoanFooterDivider) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.divider)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(
                            top = if (showLoanFooterDivider) 10.dp else 4.dp,
                            bottom = if (imeVisible) 10.dp else 20.dp
                        )
                ) {
                    if (selectedLoan == null) {
                        ShiftlyBlueSaveButton(
                            text = "Add loan",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenAddLoan()
                            }
                        )
                    } else {
                        ShiftlyBlueSaveButton(
                            text = payLabel,
                            enabled = canPay,
                            onClick = {
                                val amountPaid = parsedAmount ?: return@ShiftlyBlueSaveButton
                                if (!canPay) return@ShiftlyBlueSaveButton
                                val paymentMillis = ZonedDateTime.of(selectedDate, selectedTime, zone)
                                    .toInstant()
                                    .toEpochMilli()
                                scope.launch {
                                    val saved = repository.recordLoanPayment(
                                        loanId = selectedLoan.id,
                                        amountPaid = amountPaid,
                                        datePaidMillis = paymentMillis,
                                        walletName = selectedWalletOption?.key ?: selectedWalletKey
                                    )
                                    if (saved) {
                                        onPaid(selectedLoan.id, selectedLoan.name, amountPaid)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        if (showDetailsSheet) {
            val loanDetailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ShiftlyModalBottomSheet(
                onDismiss = { showDetailsSheet = false },
                sheetState = loanDetailsSheetState,
                verticalSpacing = 14.dp
            ) {
                ShiftlySheetHeader(title = "Loan details")

                QuickAddGroupedCard {
                    QuickAddDetailRow(
                        icon = PhosphorIcons.AccountBalanceWallet,
                        label = "Pay from",
                        value = selectedWalletOption?.displayName ?: selectedWalletKey,
                        secondaryValue = selectedWalletOption?.let {
                            "Balance ${formatHomeCurrency(currencySymbol, it.balance)}"
                        },
                        onClick = { showWalletPicker = true }
                    )
                    QuickAddDetailDivider()
                    QuickAddDetailRow(
                        icon = PhosphorIcons.AccessTime,
                        label = "Time",
                        value = selectedTime.format(timeFormatter),
                        onClick = { showTimePicker = true }
                    )
                    QuickAddDetailDivider()
                    QuickAddDetailRow(
                        icon = PhosphorIcons.CalendarToday,
                        label = "Date",
                        value = formatQuickDateLabel(selectedDate, shortDateFormatter),
                        onClick = { showDatePicker = true }
                    )
                }

                ShiftlyBlueSaveButton(
                    text = "Done",
                    onClick = { showDetailsSheet = false }
                )
            }
        }

        if (showWalletPicker) {
            QuickAddWalletPickerSheet(
                wallets = walletOptions,
                selectedWalletKey = selectedWalletOption?.key ?: selectedWalletKey,
                currencySymbol = currencySymbol,
                enteredAmount = parsedAmount ?: 0.0,
                onSelect = { option ->
                    selectedWalletKey = option.key
                    showWalletPicker = false
                },
                onAddWallet = {
                    showWalletPicker = false
                    onAddWallet()
                },
                onDismiss = { showWalletPicker = false }
            )
        }

        if (showDatePicker) {
            ShiftlyDatePickerDialog(
                initialDate = selectedDate,
                onDismiss = { showDatePicker = false },
                onConfirm = { picked ->
                    selectedDate = picked
                    showDatePicker = false
                }
            )
        }

        if (showTimePicker) {
            ShiftlyTimePickerDialog(
                title = "Select time",
                initialHour = selectedTime.hour,
                initialMinute = selectedTime.minute,
                onDismiss = { showTimePicker = false },
                onConfirm = { h, m ->
                    selectedTime = LocalTime.of(h, m)
                    showTimePicker = false
                }
            )
        }
    }
}

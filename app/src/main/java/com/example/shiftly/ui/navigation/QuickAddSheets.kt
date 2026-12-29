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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
            var hasChildPickerOpen by remember { mutableStateOf(false) }
            LaunchedEffect(selectedTab) {
                hasChildPickerOpen = false
            }
            val dragHandleAlphaState = animateFloatAsState(
                targetValue = if (hasChildPickerOpen) 0f else 1f,
                animationSpec = tween(durationMillis = 140, easing = ShiftlyMotion.FluidEasing),
                label = "quickActionDragHandleAlpha"
            )
            val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Anchored fixed header (drag handle + tab toggle never jump)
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
                    onSelect = onSelectTab,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .animateContentSize(
                            animationSpec = ShiftlyMotion.sizeSpring(reduceMotion)
                        )
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            if (reduceMotion) {
                                (EnterTransition.None togetherWith ExitTransition.None)
                                    .using(SizeTransform(clip = false))
                            } else {
                                val enter = fadeIn(
                                    tween(ShiftlyMotion.TAB_SWITCH_DURATION_MS, easing = ShiftlyMotion.FluidEasing)
                                )
                                val exit = fadeOut(
                                    tween(ShiftlyMotion.TAB_EXIT_DURATION_MS, easing = ShiftlyMotion.EmphasizedAccelerate)
                                )
                                (enter togetherWith exit).using(SizeTransform(clip = false))
                            }
                        },
                        label = "quickActionTabContent"
                    ) { tab ->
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
                                    onChildPickerVisibleChange = { hasChildPickerOpen = it },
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
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 20.dp)
                                        .padding(bottom = if (imeVisible) 12.dp else 24.dp)
                                ) {
                                    QuickAddShiftTemplateListContent(
                                        templates = dutiesState.shiftTimePresets,
                                        hourlyRate = dutiesState.defaultHourlyRate,
                                        currencySymbol = dutiesState.currencySymbol,
                                        defaultBreakMinutes = dutiesState.defaultBreakMinutes,
                                        loggedEpochDays = dutiesState.loggedEpochDays,
                                        onChildPickerVisibleChange = { hasChildPickerOpen = it },
                                        onAddTemplate = { name, startH, startM, endH, endM ->
                                            dutiesViewModel.saveShiftTimePreset(startH, startM, endH, endM, name)
                                            onShowMessage("Template saved")
                                        },
                                        onLogTemplate = { template ->
                                            val today = LocalDate.now()
                                            val detectedDayType = PhilippineHolidayCalendar.findHoliday(today)?.dayType
                                                ?: DayType.ORDINARY
                                            dutiesViewModel.logManualShift(
                                                date = today,
                                                startHour = template.startHour24,
                                                startMinute = template.startMinute,
                                                endHour = template.endHour24,
                                                endMinute = template.endMinute,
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
                                                                        .firstOrNull { it.dateEpochDay == today.toEpochDay() }
                                                                    if (match != null) {
                                                                        repository.deleteShift(match)
                                                                    }
                                                                }
                                                            },
                                                            {}
                                                        )
                                                    } else {
                                                        onShowMessage("Shift already logged today")
                                                    }
                                                }
                                            )
                                        }
                                    )
                                }
                            }

                            QuickActionTab.LOAN -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 20.dp)
                                        .padding(bottom = if (imeVisible) 12.dp else 24.dp)
                                ) {
                                    QuickLoanFormContent(
                                        repository = repository,
                                        allLoans = allLoans,
                                        currencySymbol = currencySymbol,
                                        walletOptions = walletOptions,
                                        onAddWallet = onOpenWallets,
                                        onOpenAddLoan = onOpenAddLoan,
                                        onChildPickerVisibleChange = { hasChildPickerOpen = it },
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
}

@Composable
private fun QuickActionSegmentedSwitcher(
    selectedTab: QuickActionTab,
    onSelect: (QuickActionTab) -> Unit,
    modifier: Modifier = Modifier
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
        val targetOffsetPx = with(density) { (slotWidth * selectedIndex).toPx() }
        val thumbOffsetPxState = animateFloatAsState(
            targetValue = targetOffsetPx,
            animationSpec = if (reduceMotion) {
                tween(0)
            } else {
                ShiftlyMotion.snappyControlSpring()
            },
            label = "quickSegmentedThumbOffsetPx"
        )

        // GPU-translated silky spring thumb matching shared flat control corners
        Box(
            modifier = Modifier
                .graphicsLayer { translationX = thumbOffsetPxState.value }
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
    hourlyRate: Double,
    currencySymbol: String,
    defaultBreakMinutes: Int,
    loggedEpochDays: Set<Long>,
    onChildPickerVisibleChange: (Boolean) -> Unit = {},
    onAddTemplate: (name: String, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit,
    onLogTemplate: (ShiftTimePreset) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val today = remember { LocalDate.now() }
    val zone = remember { ZoneId.systemDefault() }
    val isTodayLogged = remember(today, loggedEpochDays) { today.toEpochDay() in loggedEpochDays }
    val detectedDayType = remember(today) {
        PhilippineHolidayCalendar.findHoliday(today)?.dayType ?: DayType.ORDINARY
    }
    val displayTemplates = remember(templates) { ShiftTimePreset.normalizePresetNames(templates) }
    var selectedTemplateId by remember(displayTemplates) {
        mutableStateOf<String?>(if (displayTemplates.size == 1) displayTemplates.first().id else null)
    }
    val selectedTemplate = remember(displayTemplates, selectedTemplateId) {
        when {
            displayTemplates.size == 1 -> displayTemplates.first()
            selectedTemplateId != null -> displayTemplates.firstOrNull { it.id == selectedTemplateId }
            else -> null
        }
    }
    var isPayExpanded by remember(selectedTemplate?.id) { mutableStateOf(false) }
    var showAddTemplateSheet by remember { mutableStateOf(false) }

    LaunchedEffect(showAddTemplateSheet) {
        onChildPickerVisibleChange(showAddTemplateSheet)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isTodayLogged) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                    .padding(horizontal = 16.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Shift already logged today",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else if (displayTemplates.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                    .padding(horizontal = 16.dp, vertical = 24.dp),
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
            ShiftlyBlueSaveButton(
                text = "Add template",
                onClick = {
                    haptics.lightTick()
                    showAddTemplateSheet = true
                }
            )
        } else {
            AnimatedContent(
                targetState = selectedTemplate,
                transitionSpec = {
                    val animDuration = if (reduceMotion) 0 else 180
                    fadeIn(tween(animDuration)) togetherWith fadeOut(tween(animDuration))
                },
                label = "quickAddShiftStep"
            ) { activeTemplate ->
                if (activeTemplate == null) {
                    // 2-column grid of shift templates (name in middle, time below)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        displayTemplates.chunked(2).forEach { rowTemplates ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowTemplates.forEach { template ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 80.dp)
                                            .clip(ShiftlyShapes.Card)
                                            .background(colors.inputSurface, ShiftlyShapes.Card)
                                            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                                            .shiftlyPressClickable(role = Role.Button) {
                                                haptics.lightTick()
                                                selectedTemplateId = template.id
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
                } else {
                    val wageDetails = remember(
                        activeTemplate,
                        hourlyRate,
                        defaultBreakMinutes,
                        today,
                        detectedDayType,
                        zone
                    ) {
                        val startDt = today.atTime(LocalTime.of(activeTemplate.startHour24, activeTemplate.startMinute))
                        var endDt = today.atTime(LocalTime.of(activeTemplate.endHour24, activeTemplate.endMinute))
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

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ShiftlyShapes.Card)
                                .background(colors.inputSurface, ShiftlyShapes.Card)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (displayTemplates.size > 1) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(colors.card, CircleShape)
                                            .clickable(role = Role.Button) {
                                                haptics.lightTick()
                                                selectedTemplateId = null
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.ChevronLeft,
                                            contentDescription = "Back to templates",
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = if (displayTemplates.size > 1) 42.dp else 0.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = activeTemplate.displayTitle,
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
                                        text = activeTemplate.timeRangeLabel,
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

                        ShiftlyBlueSaveButton(
                            text = "Log shift",
                            onClick = {
                                haptics.confirm()
                                onLogTemplate(activeTemplate)
                            }
                        )
                    }
                }
            }
        }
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
    // Dividers intentionally omitted across the app.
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
    val amountFocusRequester = remember { FocusRequester() }

    LaunchedEffect(editingExpense?.id) {
        if (editingExpense == null) {
            delay(120L)
            runCatching { amountFocusRequester.requestFocus() }
        }
    }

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

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(formScrollState)
                .padding(horizontal = 20.dp)
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero Amount + clear optional note card
        QuickAddHeroAmountCard(
            value = amountText,
            onValueChange = { input ->
                amountText = ShiftlyFormatters.filterDecimalInput(input, maxDecimalPlaces = 3)
            },
            currencySymbol = currencySymbol,
            topLabel = "Amount",
            trailingHint = categoryDisplayLabel(selectedCategory),
            focusRequester = amountFocusRequester,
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

        // 2. Category picker filling the full bottom sheet width
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allCategoryTiles = remember(categoryOptions, onAddCustomCategory) {
                buildList {
                    categoryOptions.forEach { add(it as String?) }
                    if (onAddCustomCategory != null) add(null)
                }
            }
            allCategoryTiles.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowItems.forEach { category ->
                        if (category != null) {
                            QuickAddSelectChip(
                                label = categoryDisplayLabel(category),
                                leadingIcon = categoryMaterialIcon(category),
                                selected = selectedCategory.equals(category, ignoreCase = true),
                                onClick = { selectedCategory = category },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            QuickAddSelectChip(
                                label = if (showNewCategoryInput) "Cancel" else "New",
                                leadingIcon = if (showNewCategoryInput) PhosphorIcons.Close else PhosphorIcons.Add,
                                selected = showNewCategoryInput,
                                onClick = { showNewCategoryInput = !showNewCategoryInput },
                                modifier = Modifier.weight(1f)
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

        // 3. Button to open secondary bottom sheet for Pay from, Date, Time & Receipt
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(ShiftlyShapes.Control)
                .background(colors.inputSurface, ShiftlyShapes.Control)
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showDetailsSheet = true
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    color = colors.textPrimary
                )
            }
            Icon(
                imageVector = PhosphorIcons.ChevronRight,
                contentDescription = "Edit expense details",
                tint = colors.textMuted,
                modifier = Modifier.size(16.dp)
            )
        }
        }

        // Pinned Save Expense footer always displayed directly above the keyboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.sheetSurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(
                        top = 6.dp,
                        bottom = if (imeVisible) 10.dp else 24.dp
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
                QuickAddDetailRow(
                    icon = PhosphorIcons.CalendarToday,
                    label = "Date",
                    value = formatQuickDateLabel(selectedDate, shortDateFormatter),
                    onClick = { showDatePicker = true }
                )
                QuickAddDetailRow(
                    icon = PhosphorIcons.AccessTime,
                    label = "Time",
                    value = selectedTime.format(timeFormatter),
                    onClick = { showTimePicker = true }
                )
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

    if (activeLoans.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(QuickAddCardShape)
                    .background(colors.inputSurface, QuickAddCardShape)
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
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

            ShiftlyBlueSaveButton(
                text = "Add loan",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenAddLoan()
                }
            )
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
        var showWalletPicker by remember { mutableStateOf(false) }
        var showDatePicker by remember { mutableStateOf(false) }
        var showTimePicker by remember { mutableStateOf(false) }

        LaunchedEffect(showWalletPicker, showDatePicker, showTimePicker) {
            onChildPickerVisibleChange(showWalletPicker || showDatePicker || showTimePicker)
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

        AnimatedContent(
            targetState = selectedLoan,
            transitionSpec = {
                val animDuration = if (reduceMotion) 0 else 180
                fadeIn(tween(animDuration)) togetherWith fadeOut(tween(animDuration))
            },
            label = "quickAddLoanStep"
        ) { activeLoan ->
            if (activeLoan == null) {
                // Step 1 (multiple loans): show each loan's name, price, due date, and months left
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    activeLoans.forEach { loanItem ->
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
                                .fillMaxWidth()
                                .clip(QuickAddCardShape)
                                .background(colors.inputSurface, QuickAddCardShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedLoanId = loanItem.id
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = loanItem.name,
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
                                        .padding(end = 10.dp)
                                )
                                Text(
                                    text = priceDisplay,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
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
                                        fontSize = 12.5.sp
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
                                        fontSize = 12.5.sp
                                    ).tabular(),
                                    color = colors.textMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            } else {
                // Step 2 (single loan directly, or after selecting a loan): summary + editable monthly pay + pay from + time + date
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

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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

                    // Editable monthly pay amount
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
                        isError = isOverRemaining
                    )

                    // Pay from, Time, Date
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
                        QuickAddDetailRow(
                            icon = PhosphorIcons.AccessTime,
                            label = "Time",
                            value = selectedTime.format(timeFormatter),
                            onClick = { showTimePicker = true }
                        )
                        QuickAddDetailRow(
                            icon = PhosphorIcons.CalendarToday,
                            label = "Date",
                            value = formatQuickDateLabel(selectedDate, shortDateFormatter),
                            onClick = { showDatePicker = true }
                        )
                    }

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
                                    loanId = activeLoan.id,
                                    amountPaid = amountPaid,
                                    datePaidMillis = paymentMillis,
                                    walletName = selectedWalletOption?.key ?: selectedWalletKey
                                )
                                if (saved) {
                                    onPaid(activeLoan.id, activeLoan.name, amountPaid)
                                }
                            }
                        }
                    )
                }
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

package com.example.shiftly.ui.navigation

import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.shiftly.R
import com.example.shiftly.data.local.CutoffScheduleConfig
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.ReceiptStorageHelper
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.local.actualIsCompleted
import com.example.shiftly.data.local.actualProgressFraction
import com.example.shiftly.data.local.actualRemainingBalance
import com.example.shiftly.data.local.dueStatus
import com.example.shiftly.data.local.nextDueDate
import com.example.shiftly.data.local.paidMonthsClamped
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyMainTabTourOverlay
import com.example.shiftly.ui.components.ShiftlyOptionPickerBottomSheet
import com.example.shiftly.ui.components.icons.QuickExpenseIcon
import com.example.shiftly.ui.components.icons.QuickLoanIcon
import com.example.shiftly.ui.components.icons.QuickShiftIcon
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.AnalyticsScreen
import com.example.shiftly.ui.screens.HomeActiveLoanItem
import com.example.shiftly.ui.screens.HomeLoanPaymentFormContent
import com.example.shiftly.ui.screens.HomeScreen
import com.example.shiftly.ui.screens.OledCanvasBlack
import com.example.shiftly.ui.screens.OledFlatSurface
import com.example.shiftly.ui.screens.OledFlatSurfaceElevated
import com.example.shiftly.ui.screens.OledHairlineBorder
import com.example.shiftly.ui.screens.OledPureWhite
import com.example.shiftly.ui.screens.OledSecondaryFlat
import com.example.shiftly.ui.screens.OledSecondaryGlass
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.smokedDarkGlass
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.screens.ToolsScreen
import com.example.shiftly.ui.screens.WelcomeScreen
import com.example.shiftly.ui.screens.allowance.AllowanceScreen
import com.example.shiftly.ui.screens.duties.DutiesScreen
import com.example.shiftly.ui.screens.duties.DutiesViewModel
import com.example.shiftly.ui.screens.expense.CategoryPromptSheet
import com.example.shiftly.ui.screens.expense.ExpenseScreen
import com.example.shiftly.ui.screens.expense.ExpenseViewModel
import com.example.shiftly.ui.screens.expense.categoryIcon
import com.example.shiftly.ui.screens.loans.AddEditInstallmentLoanSheet
import com.example.shiftly.ui.screens.lock.AppLockGateScreen
import com.example.shiftly.ui.screens.lock.LocalSuppressNextRelock
import com.example.shiftly.ui.screens.profile.ProfileScreen
import com.example.shiftly.ui.screens.recurring.RecurringBillsScreen
import com.example.shiftly.ui.screens.splitbill.SplitBillScreen
import com.example.shiftly.ui.theme.GlassHairlineRim
import com.example.shiftly.ui.theme.IosOrange
import com.example.shiftly.ui.theme.NavBarHairlineRim
import com.example.shiftly.ui.theme.ObsidianBackground
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.SlateSurface
import com.example.shiftly.ui.theme.TextPrimary
import com.example.shiftly.ui.theme.TextSecondary
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.RecurringEngine
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.workers.ShiftlyDailyWorker
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class QuickActionTab(
    val label: String,
    val icon: ImageVector
) {
    EXPENSE(
        label = "Expense",
        icon = QuickExpenseIcon
    ),
    SHIFT(
        label = "Shift",
        icon = QuickShiftIcon
    ),
    LOAN(
        label = "Loan",
        icon = QuickLoanIcon
    )
}

private data class MainTourStep(
    val title: String,
    val description: String,
    val targetScreen: Screen,
    val highlightQuickAddFab: Boolean = false
)

private val MAIN_TAB_TOUR_STEPS by lazy {
    listOf(
        MainTourStep(
            title = "Home Overview",
            description = "Check your net balance, cutoff shift earnings, budget cap, and recent activity at a glance.",
            targetScreen = Screen.Home,
            highlightQuickAddFab = false
        ),
        MainTourStep(
            title = "Quick Actions",
            description = "Tap the + button at the far right of the bottom bar to open quick actions for Expense, Shift, and Loan.",
            targetScreen = Screen.Home,
            highlightQuickAddFab = true
        ),
        MainTourStep(
            title = "Tools",
            description = "Open trackers and planning tools: Duties, Expenses, Split Bill, IOUs, Loans, Budgets, Goals, Recurring, Allowance, Paycheck, and Calendar.",
            targetScreen = Screen.Tools,
            highlightQuickAddFab = false
        ),
        MainTourStep(
            title = "Profile & Settings",
            description = "Tap your profile card to edit name or rate, and manage currency, budgets, app lock, theme, backups, or replay this tutorial.",
            targetScreen = Screen.Profile,
            highlightQuickAddFab = false
        )
    )
}

@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val repository = remember { ShiftlyRepository.getInstance(context) }
    val hasCompletedOnboarding by repository.hasCompletedOnboarding
        .collectAsStateWithLifecycle(initialValue = null)
    val settings by repository.settingsSnapshot
        .collectAsStateWithLifecycle(initialValue = null)
    val userName by repository.userName
        .collectAsStateWithLifecycle(initialValue = "")
    val scope = rememberCoroutineScope()

    var hasInitializedLock by rememberSaveable { mutableStateOf(false) }
    var isSessionUnlocked by rememberSaveable { mutableStateOf(false) }
    var suppressRelockOnce by remember { mutableStateOf(false) }
    var lastBackgroundElapsedRealtime by rememberSaveable { mutableLongStateOf(-1L) }

    LaunchedEffect(settings) {
        val loaded = settings ?: return@LaunchedEffect
        if (!hasInitializedLock) {
            hasInitializedLock = true
            isSessionUnlocked = !loaded.appLockEnabled
        } else if (!loaded.appLockEnabled) {
            isSessionUnlocked = true
            lastBackgroundElapsedRealtime = -1L
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(
        lifecycleOwner,
        settings?.appLockEnabled,
        settings?.appLockTimeoutSeconds
    ) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    val enabled = settings?.appLockEnabled == true
                    val timeoutSec = (settings?.appLockTimeoutSeconds ?: 0).coerceAtLeast(0)
                    val bgTimestamp = lastBackgroundElapsedRealtime
                    if (enabled && !suppressRelockOnce && bgTimestamp >= 0L) {
                        val elapsedMs = SystemClock.elapsedRealtime() - bgTimestamp
                        if (elapsedMs >= timeoutSec * 1000L) {
                            isSessionUnlocked = false
                        }
                    }
                    lastBackgroundElapsedRealtime = -1L
                    suppressRelockOnce = false
                }
                Lifecycle.Event.ON_STOP -> {
                    val isConfigChange = (context as? Activity)?.isChangingConfigurations == true
                    val enabled = settings?.appLockEnabled == true
                    val timeoutSec = (settings?.appLockTimeoutSeconds ?: 0).coerceAtLeast(0)
                    if (enabled && !suppressRelockOnce && !isConfigChange) {
                        if (timeoutSec <= 0) {
                            isSessionUnlocked = false
                            lastBackgroundElapsedRealtime = -1L
                        } else if (isSessionUnlocked) {
                            lastBackgroundElapsedRealtime = SystemClock.elapsedRealtime()
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val loadedSettings = settings
    val isReady = hasCompletedOnboarding != null && loadedSettings != null
    val shouldShowLockGate = isReady && loadedSettings.appLockEnabled && !isSessionUnlocked

    CompositionLocalProvider(
        LocalSuppressNextRelock provides { suppressRelockOnce = true },
    ) {
        ShiftlyTheme {
            val colors = ShiftlyColors.current
            if (!isReady) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                )
            } else {
                val isLocked = shouldShowLockGate
                if (isLocked) {
                        AppLockGateScreen(
                            method = loadedSettings.appLockMethod,
                            pinHash = loadedSettings.appLockPinHash,
                            userName = userName.ifBlank { "Shiftly" },
                            onUnlocked = {
                                lastBackgroundElapsedRealtime = -1L
                                isSessionUnlocked = true
                            },
                            onUpgradeLegacyPin = { rawPin ->
                                scope.launch {
                                    repository.updateAppLock(
                                        enabled = loadedSettings.appLockEnabled,
                                        method = loadedSettings.appLockMethod,
                                        newPin = rawPin,
                                        timeoutSeconds = loadedSettings.appLockTimeoutSeconds
                                    )
                                }
                            }
                        )
                    } else {
                        when (val completed = hasCompletedOnboarding) {
                                null -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(colors.background)
                                    )
                                }

                                false -> {
                                    WelcomeScreen(
                                        onSaveSetupProfile = { name, rate, monthlyBudget, currencySymbol, cutoffSchedule ->
                                            scope.launch {
                                                repository.updateUserName(name)
                                                repository.changeCurrency(currencySymbol, null)
                                                repository.updateCutoffSchedule(
                                                    CutoffScheduleConfig.fromLegacySchedule(cutoffSchedule)
                                                )
                                                repository.updateDefaultHourlyRate(rate)
                                                repository.updateMonthlyBudget(monthlyBudget)
                                            }
                                        },
                                        onGetStartedComplete = { _, _, _ ->
                                            scope.launch {
                                                repository.setOnboardingCompleted(completed = true)
                                            }
                                        }
                                    )
                                }

                                true -> {
                                    MainDashboardShell(repository = repository)
                                }
                            }
                    }
            }
        }
    }
}

@Composable
private fun MainDashboardShell(
    repository: ShiftlyRepository
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val isSubScreen = currentRoute == Screen.Duties.route ||
        currentRoute == Screen.Expense.route ||
        currentRoute == Screen.SplitBill.route ||
        currentRoute == Screen.RecurringBills.route ||
        currentRoute == Screen.Allowance.route

    val hasSeenAppTutorial by repository.hasSeenAppTutorial
        .collectAsStateWithLifecycle(initialValue = null)
    var tourStep by rememberSaveable { mutableIntStateOf(0) }

    var isQuickActionSheetOpen by remember { mutableStateOf(false) }
    var selectedQuickTab by remember { mutableStateOf(QuickActionTab.EXPENSE) }
    var showAddLoanSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            ShiftlyDailyWorker.scheduleDailyMaintenance(context)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch(Dispatchers.IO) {
                    repository.processDueRecurringEntries()
                    repository.processDueCutoffAllowances()
                    repository.syncInAppNotifications()
                    val bills = repository.allRecurringBills.first()
                    ShiftlyDailyWorker.scheduleNextRecurringCheck(
                        context = context,
                        nextDue = RecurringEngine.earliestNextDueDateTime(bills)
                    )
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val showMessage: (String) -> Unit = remember(scope, snackbarHostState) {
        { message: String ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val showUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = remember(scope, snackbarHostState) {
        { message: String, onUndo: () -> Unit, onDismissed: () -> Unit ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    onUndo()
                } else {
                    onDismissed()
                }
            }
        }
    }

    val navigateToTab: (Screen) -> Unit = remember(navController) {
        { screen: Screen ->
            navController.navigate(screen.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    LaunchedEffect(hasSeenAppTutorial, tourStep, isSubScreen) {
        if (hasSeenAppTutorial == false && !isSubScreen) {
            val safeIndex = tourStep.coerceIn(0, MAIN_TAB_TOUR_STEPS.lastIndex)
            if (safeIndex != tourStep) {
                tourStep = safeIndex
            }
            val target = MAIN_TAB_TOUR_STEPS[safeIndex].targetScreen
            if (currentRoute != target.route) {
                navigateToTab(target)
            }
        }
    }

    val completeTour: () -> Unit = remember(scope, repository, navigateToTab) {
        {
            scope.launch {
                repository.setHasSeenAppTutorial(true)
            }
            tourStep = 0
            navigateToTab(Screen.Home)
        }
    }

    val onBottomBarSelect: (Screen) -> Unit = remember(navController, currentRoute, navigateToTab) {
        { screen: Screen ->
            if (screen == Screen.Tools && (
                    currentRoute == Screen.Duties.route ||
                    currentRoute == Screen.Expense.route ||
                    currentRoute == Screen.SplitBill.route ||
                    currentRoute == Screen.RecurringBills.route ||
                    currentRoute == Screen.Allowance.route
                )
            ) {
                val popped = navController.popBackStack(Screen.Tools.route, inclusive = false)
                if (!popped) {
                    navigateToTab(Screen.Tools)
                }
            } else {
                navigateToTab(screen)
            }
        }
    }

    val isNavItemSelected: (Screen) -> Boolean = remember(currentDestination) {
        { screen: Screen ->
            currentDestination?.hierarchy?.any { it.route == screen.route } == true
        }
    }
    val onFabClick = remember { { isQuickActionSheetOpen = true } }

    val onNavigateToDuties = remember(navigateToTab) { { navigateToTab(Screen.Duties) } }
    val onNavigateToExpense = remember(navigateToTab) { { navigateToTab(Screen.Expense) } }
    val onNavigateToSplitBill = remember(navigateToTab) { { navigateToTab(Screen.SplitBill) } }
    val onNavigateToProfile = remember(navigateToTab) { { navigateToTab(Screen.Profile) } }
    val onNavigateToAnalytics = remember(navigateToTab) { { navigateToTab(Screen.Analytics) } }
    val onPopBack: () -> Unit = remember(navController) { { navController.popBackStack() } }
    val onOpenDuties = remember(navController) {
        { navController.navigate(Screen.Duties.route) { launchSingleTop = true } }
    }
    val onOpenExpense = remember(navController) {
        { navController.navigate(Screen.Expense.route) { launchSingleTop = true } }
    }
    val onOpenSplitBill = remember(navController) {
        { navController.navigate(Screen.SplitBill.route) { launchSingleTop = true } }
    }
    val onOpenRecurringBills = remember(navController) {
        { navController.navigate(Screen.RecurringBills.route) { launchSingleTop = true } }
    }
    val onOpenAllowance = remember(navController) {
        { navController.navigate(Screen.Allowance.route) { launchSingleTop = true } }
    }

    ShiftlyBlueGradientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .then(if (isSubScreen) Modifier.navigationBarsPadding() else Modifier)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) { data ->
                        Surface(
                            shape = ShiftlyShapes.Card,
                            color = colors.cardElevated,
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                            modifier = Modifier.widthIn(max = 420.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    start = 14.dp,
                                    end = if (data.visuals.actionLabel != null) 10.dp else 18.dp,
                                    top = 11.dp,
                                    bottom = 11.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShiftlyIosIconTile(
                                    iconRes = R.drawable.ic_lucide_circle_check,
                                    backgroundColor = colors.mintBright,
                                    size = 24.dp,
                                    cornerRadius = 7.dp,
                                    iconSize = 20.dp,
                                    triggerKey = data.visuals.message,
                                    animateOnMount = true
                                )
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                data.visuals.actionLabel?.let { actionLabel ->
                                    val actionInteraction = remember { MutableInteractionSource() }
                                    TextButton(
                                        onClick = { data.performAction() },
                                        interactionSource = actionInteraction,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            .shiftlyPressEffect(actionInteraction)
                                    ) {
                                        Text(
                                            text = actionLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = UrbanistFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = colors.azureAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!isSubScreen) {
                        FloatingPillBottomBar(
                            items = Screen.bottomNavItems,
                            isSelected = isNavItemSelected,
                            onSelect = onBottomBarSelect,
                            isFabActive = isQuickActionSheetOpen,
                            onFabClick = onFabClick
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .consumeWindowInsets(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 16 }
                        },
                        exitTransition = {
                            fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { -it / 24 }
                        },
                        popEnterTransition = {
                            fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 16 }
                        },
                        popExitTransition = {
                            fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { it / 24 }
                        }
                    ) {
                    composable(Screen.Home.route) {
                        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
                            HomeScreen(
                                repository = repository,
                                onNavigateToDuties = onNavigateToDuties,
                                onNavigateToExpense = onNavigateToExpense,
                                onNavigateToSplitBill = onNavigateToSplitBill,
                                onNavigateToRecurringBills = onOpenRecurringBills,
                                onNavigateToAllowance = onOpenAllowance,
                                onNavigateToProfile = onNavigateToProfile,
                                onNavigateToAnalytics = onNavigateToAnalytics,
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(Screen.Analytics.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            AnalyticsScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onNavigateToSplitBill = onNavigateToSplitBill,
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(Screen.Tools.route) {
                        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
                            ToolsScreen(
                                repository = repository,
                                onOpenDuties = onOpenDuties,
                                onOpenExpense = onOpenExpense,
                                onOpenSplitBill = onOpenSplitBill,
                                onOpenRecurringBills = onOpenRecurringBills,
                                onOpenAllowance = onOpenAllowance,
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(Screen.Duties.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            DutiesScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(Screen.Expense.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            ExpenseScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage
                            )
                        }
                    }
                    composable(Screen.SplitBill.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            SplitBillScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(Screen.RecurringBills.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            RecurringBillsScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage
                            )
                        }
                    }
                    composable(Screen.Allowance.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            AllowanceScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(Screen.Profile.route) {
                        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
                            ProfileScreen(
                                repository = repository,
                                onShowMessage = showMessage,
                                onReplayTutorial = {
                                    tourStep = 0
                                    navigateToTab(Screen.Home)
                                    scope.launch {
                                        repository.setHasSeenAppTutorial(false)
                                    }
                                }
                            )
                        }
                    }
                }
            }
            }

            if (hasSeenAppTutorial == false && !isSubScreen) {
                val safeIndex = tourStep.coerceIn(0, MAIN_TAB_TOUR_STEPS.lastIndex)
                val currentStep = MAIN_TAB_TOUR_STEPS[safeIndex]
                ShiftlyMainTabTourOverlay(
                    stepIndex = safeIndex,
                    totalSteps = MAIN_TAB_TOUR_STEPS.size,
                    title = currentStep.title,
                    description = currentStep.description,
                    onBack = {
                        if (safeIndex > 0) {
                            tourStep = safeIndex - 1
                        }
                    },
                    onNextOrFinish = {
                        if (safeIndex < MAIN_TAB_TOUR_STEPS.lastIndex) {
                            tourStep = safeIndex + 1
                        } else {
                            completeTour()
                        }
                    },
                    onSkip = completeTour,
                    highlightedBottomBar = {
                        TourHighlightedBottomBar(
                            items = Screen.bottomNavItems,
                            activeScreen = currentStep.targetScreen,
                            highlightQuickAddFab = currentStep.highlightQuickAddFab
                        )
                    }
                )
            }
        }
    }

    if (isQuickActionSheetOpen) {
        UnifiedQuickActionBottomSheet(
            repository = repository,
            selectedTab = selectedQuickTab,
            onSelectTab = { selectedQuickTab = it },
            onOpenAddLoan = {
                isQuickActionSheetOpen = false
                showAddLoanSheet = true
            },
            onDismiss = { isQuickActionSheetOpen = false },
            onShowMessage = showMessage
        )
    }

    if (showAddLoanSheet) {
        val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")
        AddEditInstallmentLoanSheet(
            currencySymbol = currencySymbol,
            editingLoan = null,
            onDismiss = { showAddLoanSheet = false },
            onSave = { newLoan ->
                scope.launch {
                    repository.addOrUpdateInstallmentLoan(newLoan)
                }
                showAddLoanSheet = false
                showMessage("Loan \"${newLoan.gadgetName}\" added")
            }
        )
    }
}

@Composable
private fun TourHighlightedBottomBar(
    items: List<Screen>,
    activeScreen: Screen,
    highlightQuickAddFab: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(FloatingGlassNavBarHeight)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { screen ->
                val isHighlighted = screen == activeScreen && !highlightQuickAddFab
                TourBottomBarSlot(
                    screen = screen,
                    highlighted = isHighlighted,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        if (highlightQuickAddFab) {
            Box(
                modifier = Modifier
                    .size(FloatingGlassNavBarHeight)
                    .trensitPureWhiteFab(),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = R.drawable.ic_lucide_plus,
                    contentDescription = "Quick add action",
                    tint = TrensitPitchBlack,
                    animateOnMount = false,
                    repeatIntervalMillis = 0L,
                    modifier = Modifier.size(26.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.size(FloatingGlassNavBarHeight))
        }
    }
}

@Composable
private fun TourBottomBarSlot(
    screen: Screen,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    if (highlighted) {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .height(FloatingGlassNavBarHeight - 10.dp)
                .clip(FloatingGlassNavIndicatorShape)
                .background(TrensitPureWhite, FloatingGlassNavIndicatorShape),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = screen.selectedIconRes,
                    contentDescription = screen.label,
                    tint = TrensitPitchBlack,
                    animateOnMount = false,
                    repeatIntervalMillis = 0L,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = screen.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = TrensitPitchBlack,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .height(FloatingGlassNavBarHeight)
        )
    }
}

private val QuickReceiptThumbShape = RoundedCornerShape(14.dp)
private val QuickLoanCardShape = RoundedCornerShape(16.dp)
private val QuickActionSheetShape = SmokedSheetTopShape

// Deep tinted smoked glass accents for the Quick Action (+) bottom sheet (94–96% frosted opacity)
private val CrimsonRubyGlassTop = Color(0xFF2B1018).copy(alpha = 0.94f)
private val CrimsonRubyGlassBottom = Color(0xFF12080B).copy(alpha = 0.96f)
private val BurntAmberGlassTop = Color(0xFF281A0E).copy(alpha = 0.94f)
private val BurntAmberGlassBottom = Color(0xFF110B07).copy(alpha = 0.96f)
private val DeepCobaltGlassTop = Color(0xFF111C33).copy(alpha = 0.94f)
private val DeepCobaltGlassBottom = Color(0xFF090D16).copy(alpha = 0.96f)

private val QUICK_BUILTIN_SHIFT_PRESETS = listOf(
    ShiftTimePreset(
        id = "builtin_morning",
        label = "Morning (8:00 AM to 4:00 PM)",
        startHour24 = 8,
        startMinute = 0,
        endHour24 = 16,
        endMinute = 0
    ),
    ShiftTimePreset(
        id = "builtin_mid",
        label = "Mid (12:00 PM to 8:00 PM)",
        startHour24 = 12,
        startMinute = 0,
        endHour24 = 20,
        endMinute = 0
    ),
    ShiftTimePreset(
        id = "builtin_night",
        label = "Night (10:00 PM to 6:00 AM)",
        startHour24 = 22,
        startMinute = 0,
        endHour24 = 6,
        endMinute = 0
    )
)

private fun sanitizePresetLabel(raw: String): String = raw
    .replace(" \u2014 ", " to ")
    .replace(" \u2013 ", " to ")
    .replace("\u2014", " to ")
    .replace("\u2013", " to ")
    .replace(" - ", " to ")
    .trim()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnifiedQuickActionBottomSheet(
    repository: ShiftlyRepository,
    selectedTab: QuickActionTab,
    onSelectTab: (QuickActionTab) -> Unit,
    onOpenAddLoan: () -> Unit,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val expenseViewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory(repository))
    val dutiesViewModel: DutiesViewModel = viewModel(factory = DutiesViewModel.Factory(repository))
    val expenseState by expenseViewModel.uiState.collectAsStateWithLifecycle()
    val dutiesState by dutiesViewModel.uiState.collectAsStateWithLifecycle()
    val allLoans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")
    val settingsSnapshot by repository.settingsSnapshot.collectAsStateWithLifecycle(initialValue = ShiftlySettingsSnapshot())

    val sheetTopColor by animateColorAsState(
        targetValue = when (selectedTab) {
            QuickActionTab.EXPENSE -> CrimsonRubyGlassTop
            QuickActionTab.SHIFT -> BurntAmberGlassTop
            QuickActionTab.LOAN -> DeepCobaltGlassTop
        },
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "quickSheetTopColor"
    )
    val sheetBottomColor by animateColorAsState(
        targetValue = when (selectedTab) {
            QuickActionTab.EXPENSE -> CrimsonRubyGlassBottom
            QuickActionTab.SHIFT -> BurntAmberGlassBottom
            QuickActionTab.LOAN -> DeepCobaltGlassBottom
        },
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "quickSheetBottomColor"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = QuickActionSheetShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(
                    shape = QuickActionSheetShape,
                    topColor = sheetTopColor,
                    bottomColor = sheetBottomColor
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }

                QuickActionSegmentedSwitcher(
                    selectedTab = selectedTab,
                    onSelect = onSelectTab
                )

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(180, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(120, easing = FastOutSlowInEasing))
                    },
                    label = "quickActionTabContent"
                ) { tab ->
                    when (tab) {
                        QuickActionTab.EXPENSE -> {
                            QuickExpenseFormContent(
                                currencySymbol = expenseState.currencySymbol,
                                availableCategories = expenseState.availableCategories,
                                onSave = { title, amount, category, date, receiptPath ->
                                    expenseViewModel.addExpense(
                                        title = title,
                                        amount = amount,
                                        category = category,
                                        date = date,
                                        receiptImagePath = receiptPath
                                    )
                                    onDismiss()
                                    onShowMessage("Expense saved")
                                }
                            )
                        }

                        QuickActionTab.SHIFT -> {
                            QuickShiftFormContent(
                                defaultDate = dutiesState.selectedDutyDate,
                                savedPresets = settingsSnapshot.shiftTimePresets,
                                onSave = { date, startHour, startMinute, endHour, endMinute, note, dayType ->
                                    dutiesViewModel.logManualShift(
                                        date = date,
                                        startHour = startHour,
                                        startMinute = startMinute,
                                        endHour = endHour,
                                        endMinute = endMinute,
                                        overtimeNote = note,
                                        dayType = dayType,
                                        onResult = { saved ->
                                            if (saved) {
                                                onDismiss()
                                                onShowMessage("Shift logged")
                                            } else {
                                                onShowMessage("A shift is already logged for this date")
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
                                onOpenAddLoan = onOpenAddLoan,
                                onPaid = { loanName, amountPaid ->
                                    onDismiss()
                                    onShowMessage(
                                        "Paid ${ShiftlyFormatters.formatCurrency(currencySymbol, amountPaid)} for $loanName"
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

@Composable
private fun QuickActionSegmentedSwitcher(
    selectedTab: QuickActionTab,
    onSelect: (QuickActionTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val tabs = QuickActionTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .oledFlatSurface(
                shape = CircleShape,
                backgroundColor = OledFlatSurface,
                borderColor = OledHairlineBorder
            )
            .padding(4.dp)
            .selectableGroup()
    ) {
        val slotWidth = maxWidth / tabs.size
        val thumbOffsetX by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = 540f
            ),
            label = "quickSegmentedThumbOffset"
        )

        // Sliding solid #FFFFFF pill thumb (4dp inset from track edge)
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(OledPureWhite, CircleShape)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val interactionSource = remember { MutableInteractionSource() }
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) OledCanvasBlack else OledSecondaryFlat,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                    label = "quickSwitcherContent"
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .shiftlyPressEffect(interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (!isSelected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickExpenseFormContent(
    currencySymbol: String,
    availableCategories: List<String>,
    onSave: (title: String, amount: Double, category: String, date: LocalDate, receiptPath: String?) -> Unit
) {
    val context = LocalContext.current
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val suppressNextRelock = LocalSuppressNextRelock.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val categoryOptions = remember(availableCategories) {
        availableCategories.ifEmpty { ExpenseViewModel.EXPENSE_CATEGORIES }
    }
    val scope = rememberCoroutineScope()

    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember(categoryOptions) {
        mutableStateOf(categoryOptions.firstOrNull() ?: "Food")
    }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var savedReceiptPath by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isProcessingCameraPhoto by remember { mutableStateOf(false) }

    var showCategoryPrompt by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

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
                    }
                } finally {
                    isProcessingCameraPhoto = false
                }
            }
        } else if (file != null) {
            scope.launch(Dispatchers.IO) { file.delete() }
        }
    }

    val thumbSizePx = with(LocalDensity.current) { 52.dp.roundToPx() }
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

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull() ?: 0.0 }
    val canSubmit = description.isNotBlank() && parsedAmount.isFinite() && parsedAmount > 0.0 && !isProcessingCameraPhoto

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShiftlyBoldTextField(
            label = "Amount",
            value = amountText,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() || it == '.' }
                if (filtered.count { it == '.' } <= 1) amountText = filtered
            },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            prefixColor = OledPureWhite,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        ShiftlyBoldTextField(
            label = "Description",
            value = description,
            onValueChange = { description = it },
            placeholder = "Coffee, lunch, or groceries"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Category",
                value = selectedCategory,
                onClick = { showCategoryPrompt = true },
                leadingIconRes = categoryIcon(selectedCategory),
                leadingIconTint = OledPureWhite,
                modifier = Modifier.weight(1f)
            )
            ShiftlyBoldSelectorField(
                label = "Date",
                value = selectedDate.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconRes = R.drawable.ic_lucide_calendar,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "RECEIPT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.5.sp
                ),
                color = OledSecondaryGlass
            )

            if (receiptThumbRequest != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .oledFlatSurface(QuickLoanCardShape, backgroundColor = OledFlatSurface)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = receiptThumbRequest,
                        contentDescription = "Receipt preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(QuickReceiptThumbShape)
                    )
                    Text(
                        text = "Receipt attached",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = OledPureWhite,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val oldPath = savedReceiptPath
                            savedReceiptPath = null
                            if (!oldPath.isNullOrBlank()) {
                                scope.launch(Dispatchers.IO) {
                                    ReceiptStorageHelper.deleteReceiptFile(oldPath)
                                }
                            }
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            iconRes = R.drawable.ic_lucide_x,
                            contentDescription = "Remove receipt",
                            tint = OledPureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val galleryInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            suppressNextRelock()
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessingCameraPhoto,
                        interactionSource = galleryInteraction,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, OledHairlineBorder),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OledFlatSurfaceElevated,
                            contentColor = OledPureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .shiftlyPressEffect(galleryInteraction)
                    ) {
                        ShiftlyAnimatedIcon(
                            iconRes = R.drawable.ic_lucide_image,
                            contentDescription = null,
                            tint = OledPureWhite,
                            animateOnMount = false,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gallery",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        )
                    }

                    val cameraInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            suppressNextRelock()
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
                        enabled = !isProcessingCameraPhoto,
                        interactionSource = cameraInteraction,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, OledHairlineBorder),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OledFlatSurfaceElevated,
                            contentColor = OledPureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .shiftlyPressEffect(cameraInteraction)
                    ) {
                        ShiftlyAnimatedIcon(
                            iconRes = R.drawable.ic_lucide_camera,
                            contentDescription = null,
                            tint = OledPureWhite,
                            animateOnMount = false,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isProcessingCameraPhoto) "Saving..." else "Camera",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        ShiftlyBlueSaveButton(
            text = "Save",
            enabled = canSubmit,
            onClick = {
                if (canSubmit) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(description.trim(), parsedAmount, selectedCategory, selectedDate, savedReceiptPath)
                }
            }
        )
    }

    if (showCategoryPrompt) {
        CategoryPromptSheet(
            categoryOptions = categoryOptions,
            selectedCategory = selectedCategory,
            onSelectCategory = { selectedCategory = it },
            onDismiss = { showCategoryPrompt = false }
        )
    }

    if (showDatePicker) {
        QuickDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                selectedDate = picked
                showDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickShiftFormContent(
    defaultDate: LocalDate,
    savedPresets: List<ShiftTimePreset>,
    onSave: (
        date: LocalDate,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        note: String,
        dayType: DayType
    ) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }

    var selectedDate by remember { mutableStateOf(defaultDate) }
    var startHour by remember { mutableIntStateOf(9) }
    var startMinute by remember { mutableIntStateOf(0) }
    var endHour by remember { mutableIntStateOf(17) }
    var endMinute by remember { mutableIntStateOf(0) }
    var selectedDayType by remember { mutableStateOf(DayType.ORDINARY) }
    var shiftNote by remember { mutableStateOf("") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var showDayTypePicker by remember { mutableStateOf(false) }
    var showPresetTimePicker by remember { mutableStateOf(false) }

    val availablePresets = remember(savedPresets) {
        if (savedPresets.isNotEmpty()) {
            savedPresets.map { it.copy(label = sanitizePresetLabel(it.label)) }
        } else {
            QUICK_BUILTIN_SHIFT_PRESETS
        }
    }
    val matchedPreset = remember(availablePresets, startHour, startMinute, endHour, endMinute) {
        availablePresets.firstOrNull {
            it.startHour24 == startHour &&
                it.startMinute == startMinute &&
                it.endHour24 == endHour &&
                it.endMinute == endMinute
        }
    }

    val startLocal = remember(startHour, startMinute) { LocalTime.of(startHour, startMinute) }
    val endLocal = remember(endHour, endMinute) { LocalTime.of(endHour, endMinute) }
    val endsNextDay = !endLocal.isAfter(startLocal)
    val dayTypeLabel = remember(selectedDayType) {
        selectedDayType.holidayBadge?.let { "${selectedDayType.shortLabel} ($it)" }
            ?: selectedDayType.shortLabel
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShiftlyBoldSelectorField(
            label = "Date",
            value = selectedDate.format(dateFormatter),
            onClick = { showDatePicker = true },
            leadingIconRes = R.drawable.ic_lucide_calendar,
            leadingIconTint = PureWhite,
            isTabular = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Start Time",
                value = startLocal.format(timeFormatter),
                onClick = { showStartTimePicker = true },
                leadingIconRes = R.drawable.ic_lucide_clock,
                leadingIconTint = PureWhite,
                isTabular = true,
                showChevron = false,
                modifier = Modifier.weight(1f)
            )
            ShiftlyBoldSelectorField(
                label = if (endsNextDay) "End Time (+1 day)" else "End Time",
                value = endLocal.format(timeFormatter),
                onClick = { showEndTimePicker = true },
                labelColor = if (endsNextDay) OledPureWhite else OledSecondaryGlass,
                leadingIconRes = R.drawable.ic_lucide_clock,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Day Type",
                value = dayTypeLabel,
                onClick = { showDayTypePicker = true },
                modifier = Modifier.weight(1f)
            )
            ShiftlyBoldSelectorField(
                label = "Preset Time",
                value = matchedPreset?.label ?: "Select preset",
                valueColor = if (matchedPreset != null) OledPureWhite else OledSecondaryFlat,
                onClick = { showPresetTimePicker = true },
                isTabular = true,
                modifier = Modifier.weight(1f)
            )
        }

        ShiftlyBoldTextField(
            label = "Shift Note",
            value = shiftNote,
            onValueChange = { shiftNote = it },
            placeholder = "Optional note"
        )

        Spacer(modifier = Modifier.height(4.dp))

        ShiftlyBlueSaveButton(
            text = "Save",
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onSave(
                    selectedDate,
                    startHour,
                    startMinute,
                    endHour,
                    endMinute,
                    shiftNote.trim(),
                    selectedDayType
                )
            }
        )
    }

    if (showDatePicker) {
        QuickDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                selectedDate = picked
                showDatePicker = false
            }
        )
    }

    if (showStartTimePicker) {
        QuickTimePickerDialog(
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
        QuickTimePickerDialog(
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

    if (showDayTypePicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Day Type",
            options = DayType.orderedForSelection,
            selectedOption = selectedDayType,
            optionLabel = { option -> option.label },
            optionSubtitle = { option -> option.holidayBadge },
            onSelect = { selectedDayType = it },
            onDismiss = { showDayTypePicker = false }
        )
    }

    if (showPresetTimePicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Preset Time",
            options = availablePresets,
            selectedOption = matchedPreset,
            optionLabel = { preset -> preset.label },
            equalsPredicate = { a, b ->
                a.startHour24 == b.startHour24 &&
                    a.startMinute == b.startMinute &&
                    a.endHour24 == b.endHour24 &&
                    a.endMinute == b.endMinute
            },
            onSelect = { preset ->
                startHour = preset.startHour24
                startMinute = preset.startMinute
                endHour = preset.endHour24
                endMinute = preset.endMinute
            },
            onDismiss = { showPresetTimePicker = false }
        )
    }
}

@Composable
private fun QuickLoanFormContent(
    repository: ShiftlyRepository,
    allLoans: List<InstallmentLoanWithPayments>,
    currencySymbol: String,
    onOpenAddLoan: () -> Unit,
    onPaid: (loanName: String, amountPaid: Double) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val monthDayFormatter = remember { DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH) }

    val activeLoans = remember(allLoans, today) {
        allLoans
            .filter { !it.actualIsCompleted && it.actualRemainingBalance > 0.009 }
            .sortedWith(
                compareBy<InstallmentLoanWithPayments> { it.loan.nextDueDate() }
                    .thenByDescending { it.loan.id }
            )
            .map { entry ->
                val remaining = entry.actualRemainingBalance
                val suggested = minOf(entry.loan.installmentPerMonth, remaining)
                    .takeIf { it > 0.0 } ?: remaining
                val nextDue = entry.loan.nextDueDate()
                val daysUntil = ChronoUnit.DAYS.between(today, nextDue)
                val dueLabel = when {
                    daysUntil < 0L -> "Overdue ${nextDue.format(monthDayFormatter)}"
                    daysUntil == 0L -> "Due Today"
                    daysUntil == 1L -> "Due Tomorrow"
                    else -> "Due ${nextDue.format(monthDayFormatter)}"
                }
                HomeActiveLoanItem(
                    id = entry.loan.id,
                    name = entry.loan.gadgetName,
                    remainingBalance = remaining,
                    suggestedPayment = suggested,
                    monthlyInstallment = entry.loan.installmentPerMonth,
                    paidMonths = entry.loan.paidMonthsClamped,
                    totalMonths = entry.loan.termsInMonths,
                    progressFraction = entry.actualProgressFraction,
                    nextDueDateLabel = dueLabel,
                    nextDueEpochDay = nextDue.toEpochDay(),
                    dueStatus = entry.loan.dueStatus(today)
                )
            }
    }

    if (activeLoans.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .oledFlatSurface(QuickLoanCardShape, backgroundColor = OledFlatSurface)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No active loans",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = OledSecondaryFlat
                )
            }

            ShiftlyBlueSaveButton(
                text = "Add Loan",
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
            selectedLoanId?.let { id -> activeLoans.firstOrNull { it.id == id } }
        }
        var showLoanPicker by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeLoans.size > 1) {
                ShiftlyBoldSelectorField(
                    label = "Select Loan",
                    value = if (selectedLoan != null) {
                        "${selectedLoan.name} · ${ShiftlyFormatters.formatCurrency(currencySymbol, selectedLoan.remainingBalance)}"
                    } else {
                        "Choose a loan to pay"
                    },
                    valueColor = if (selectedLoan != null) OledPureWhite else OledSecondaryFlat,
                    onClick = { showLoanPicker = true },
                    leadingIconRes = R.drawable.ic_lucide_file_text,
                    leadingIconTint = OledPureWhite,
                    isTabular = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                val singleLoan = activeLoans.first()
                val isOverdue = singleLoan.dueStatus == LoanDueStatus.OVERDUE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .oledFlatSurface(QuickLoanCardShape, backgroundColor = OledFlatSurface)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = singleLoan.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = OledPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Remaining ${ShiftlyFormatters.formatCurrency(currencySymbol, singleLoan.remainingBalance)}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = OledSecondaryFlat,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .then(
                                if (isOverdue) {
                                    Modifier
                                        .clip(CircleShape)
                                        .background(OledPureWhite, CircleShape)
                                } else {
                                    Modifier.oledFlatSurface(
                                        shape = CircleShape,
                                        backgroundColor = OledFlatSurfaceElevated,
                                        borderColor = OledHairlineBorder
                                    )
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = singleLoan.nextDueDateLabel.uppercase(Locale.ENGLISH),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isOverdue) OledCanvasBlack else OledSecondaryGlass
                        )
                    }
                }
            }

            HomeLoanPaymentFormContent(
                loan = selectedLoan,
                currencySymbol = currencySymbol,
                showLoanHeader = false,
                fieldContainerColor = OledFlatSurface,
                onSave = { amountPaid, datePaidMillis ->
                    val targetLoan = selectedLoan ?: return@HomeLoanPaymentFormContent
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    scope.launch {
                        val saved = repository.recordLoanPayment(
                            loanId = targetLoan.id,
                            amountPaid = amountPaid,
                            datePaidMillis = datePaidMillis
                        )
                        if (saved) {
                            onPaid(targetLoan.name, amountPaid)
                        }
                    }
                }
            )
        }

        if (showLoanPicker) {
            ShiftlyBoldOptionPickerSheet(
                title = "Select Loan",
                options = activeLoans,
                selectedOption = selectedLoan,
                optionLabel = { loan -> loan.name },
                optionSubtitle = { loan ->
                    "Remaining ${ShiftlyFormatters.formatCurrency(currencySymbol, loan.remainingBalance)} · ${loan.nextDueDateLabel}"
                },
                equalsPredicate = { a, b -> a.id == b.id },
                onSelect = { selectedLoanId = it.id },
                onDismiss = { showLoanPicker = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickDatePickerDialog(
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
        shape = ShiftlyShapes.Dialog,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickTimePickerDialog(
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

val FloatingGlassNavBarHeight = 66.dp
val DockedBottomBarHeight = 76.dp
private val FloatingGlassNavBarShape = CircleShape
private val FloatingGlassNavIndicatorShape = CircleShape
private val TrensitPitchBlack = OledCanvasBlack
private val TrensitPureWhite = OledPureWhite

private fun Modifier.trensitFrostedNavBarGlass(): Modifier = this
    .shadow(
        elevation = 14.dp,
        shape = FloatingGlassNavBarShape,
        ambientColor = Color.Black.copy(alpha = 0.70f),
        spotColor = Color.Black.copy(alpha = 0.80f)
    )
    .smokedDarkGlass(shape = FloatingGlassNavBarShape)

private fun Modifier.trensitPureWhiteFab(): Modifier = this
    .shadow(
        elevation = 14.dp,
        shape = CircleShape,
        ambientColor = Color.Black.copy(alpha = 0.60f),
        spotColor = Color.Black.copy(alpha = 0.75f)
    )
    .clip(CircleShape)
    .background(
        color = OledPureWhite,
        shape = CircleShape
    )

/**
 * Split floating 66dp OLED Monochrome + 3-layer Smoked Dark Glass navigation bar with a
 * spring-sliding solid #FFFFFF active pill indicator on the left and a high-contrast pure white
 * circular Quick Add (+) FAB on the right.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun FloatingPillBottomBar(
    items: List<Screen>,
    isSelected: (Screen) -> Boolean,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    isFabActive: Boolean = false,
    isFabHidden: Boolean = false,
    onFabBoundsChanged: (Rect) -> Unit = {},
    onFabClick: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val selectedIndex = items.indexOfFirst { isSelected(it) }.coerceAtLeast(0)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Floating 66dp Smoked Dark Glass Capsule Nav Bar with sliding solid #FFFFFF active indicator
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(FloatingGlassNavBarHeight)
                .trensitFrostedNavBarGlass()
                .padding(5.dp)
                .selectableGroup()
        ) {
            val itemCount = items.size.coerceAtLeast(1)
            val slotWidth = maxWidth / itemCount
            val indicatorOffsetX by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = 540f
                ),
                label = "floatingNavIndicatorSlide"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffsetX)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(FloatingGlassNavIndicatorShape)
                    .background(OledPureWhite, FloatingGlassNavIndicatorShape)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { screen ->
                    val onClick = remember(screen, onSelect) { { onSelect(screen) } }
                    BottomNavItemSlot(
                        screen = screen,
                        selected = isSelected(screen),
                        onClick = onClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right Floating Pure White 66dp + FAB with snappy 0.96x spring press bounce
        val fabInteraction = remember { MutableInteractionSource() }
        val fabPressed by fabInteraction.collectIsPressedAsState()
        val fabScale by animateFloatAsState(
            targetValue = if (fabPressed) 0.96f else 1f,
            animationSpec = spring(
                dampingRatio = 0.65f,
                stiffness = 550f
            ),
            label = "trensitWhiteFabScale"
        )
        val fabRotation by animateFloatAsState(
            targetValue = if (isFabActive) 45f else 0f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = 520f
            ),
            label = "trensitWhiteFabRotate"
        )

        Box(
            modifier = Modifier
                .size(FloatingGlassNavBarHeight)
                .onGloballyPositioned { onFabBoundsChanged(it.boundsInRoot()) }
                .graphicsLayer {
                    scaleX = fabScale
                    scaleY = fabScale
                    alpha = if (isFabHidden) 0f else 1f
                }
                .trensitPureWhiteFab()
                .clickable(
                    interactionSource = fabInteraction,
                    indication = null,
                    role = Role.Button
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onFabClick()
                }
                .semantics(mergeDescendants = true) {
                    contentDescription = if (isFabActive) "Close quick actions" else "Open quick actions"
                },
            contentAlignment = Alignment.Center
        ) {
            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_plus,
                contentDescription = null,
                tint = OledCanvasBlack,
                animateOnMount = false,
                repeatIntervalMillis = 0L,
                modifier = Modifier
                    .size(25.dp)
                    .graphicsLayer { rotationZ = fabRotation }
            )
        }
    }
}

@Composable
private fun BottomNavItemSlot(
    screen: Screen,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val slotScale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 550f
        ),
        label = "navItemSlotScale"
    )
    val itemTint by animateColorAsState(
        targetValue = if (selected) OledCanvasBlack else OledSecondaryGlass,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "navItemContentTint"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = slotScale
                scaleY = slotScale
            }
            .clip(FloatingGlassNavIndicatorShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab
            ) {
                if (!selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics(mergeDescendants = true) {
                this.selected = selected
                contentDescription = screen.label
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ShiftlyAnimatedIcon(
                iconRes = if (selected) screen.selectedIconRes else screen.unselectedIconRes,
                contentDescription = null,
                tint = itemTint,
                triggerKey = selected,
                animateOnMount = false,
                repeatIntervalMillis = 0L,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = screen.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 0.5.sp
                ),
                color = itemTint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Trensit Frosted Floating Bottom Bar")
@Composable
private fun FloatingPillBottomBarPreview() {
    ShiftlyTheme {
        Box(
            modifier = Modifier
                .background(TrensitPitchBlack)
                .padding(vertical = 8.dp)
        ) {
            FloatingPillBottomBar(
                items = Screen.bottomNavItems,
                isSelected = { it == Screen.Home },
                onSelect = {}
            )
        }
    }
}

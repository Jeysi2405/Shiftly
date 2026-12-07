package com.example.shiftly.ui.navigation

import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlin.math.roundToInt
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
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyMainTabTourOverlay
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.AddIouBottomSheet
import com.example.shiftly.ui.screens.AnalyticsScreen
import com.example.shiftly.ui.screens.HomeScreen
import com.example.shiftly.ui.screens.SoftBlue
import com.example.shiftly.ui.screens.ToolsScreen
import com.example.shiftly.ui.screens.ToolsViewModel
import com.example.shiftly.ui.screens.WelcomeScreen
import com.example.shiftly.ui.screens.allowance.AddAllowanceBottomSheet
import com.example.shiftly.ui.screens.allowance.AllowanceScreen
import com.example.shiftly.ui.screens.allowance.AllowanceViewModel
import com.example.shiftly.ui.screens.duties.DutiesScreen
import com.example.shiftly.ui.screens.duties.DutiesViewModel
import com.example.shiftly.ui.screens.duties.ManualShiftBottomSheet
import com.example.shiftly.ui.screens.expense.AddExpenseBottomSheet
import com.example.shiftly.ui.screens.expense.ExpenseScreen
import com.example.shiftly.ui.screens.expense.ExpenseViewModel
import com.example.shiftly.ui.screens.loans.AddEditInstallmentLoanSheet
import com.example.shiftly.ui.screens.lock.AppLockGateScreen
import com.example.shiftly.ui.screens.lock.LocalSuppressNextRelock
import com.example.shiftly.ui.screens.profile.ProfileScreen
import com.example.shiftly.ui.screens.recurring.AddEditRecurringBillBottomSheet
import com.example.shiftly.ui.screens.recurring.RecurringBillsScreen
import com.example.shiftly.ui.screens.recurring.RecurringBillsViewModel
import com.example.shiftly.ui.screens.savings.AddSavingsGoalSheet
import com.example.shiftly.ui.screens.splitbill.NewSplitBillBottomSheet
import com.example.shiftly.ui.screens.splitbill.SplitBillScreen
import com.example.shiftly.ui.screens.splitbill.SplitBillViewModel
import com.example.shiftly.ui.theme.InterFontFamily
import com.example.shiftly.ui.theme.ObsidianBackground
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.RecurringEngine
import com.example.shiftly.workers.ShiftlyDailyWorker
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ActiveQuickAddSheet {
    LOG_SHIFT,
    ADD_EXPENSE,
    ADD_ALLOWANCE,
    SPLIT_BILL,
    NEW_RECURRING_BILL,
    NEW_INSTALLMENT_LOAN,
    NEW_SAVINGS_GOAL,
    ADD_IOU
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
            title = "Quick Add Modal",
            description = "Tap the + button at the far right of the bottom bar to open Quick Add for shifts, expenses, allowance, split bills, recurring bills, loans, goals, and IOUs.",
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

    var showQuickActionSheet by remember { mutableStateOf(false) }
    var activeQuickAddSheet by remember { mutableStateOf<ActiveQuickAddSheet?>(null) }
    var quickEditingShift by remember { mutableStateOf<ShiftEntity?>(null) }
    var quickSplitTrigger by remember { mutableIntStateOf(0) }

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
    val onFabClick = remember { { showQuickActionSheet = true } }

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
                            .padding(horizontal = 20.dp, vertical = 8.dp)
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
                                        fontFamily = InterFontFamily,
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
                                            .heightIn(min = 48.dp)
                                            .shiftlyPressEffect(actionInteraction)
                                    ) {
                                        Text(
                                            text = actionLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = InterFontFamily,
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
                            isFabActive = showQuickActionSheet,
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
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            HomeScreen(
                                repository = repository,
                                onNavigateToDuties = onNavigateToDuties,
                                onLogShift = { activeQuickAddSheet = ActiveQuickAddSheet.LOG_SHIFT },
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
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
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
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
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
            if (showQuickActionSheet) {
                QuickAddBottomSheet(
                    onDismiss = { showQuickActionSheet = false },
                    onSelectAction = { action ->
                        showQuickActionSheet = false
                        if (action == ActiveQuickAddSheet.SPLIT_BILL) {
                            quickSplitTrigger++
                        }
                        activeQuickAddSheet = action
                    }
                )
            }
        }
    }

    if (activeQuickAddSheet == ActiveQuickAddSheet.LOG_SHIFT || quickEditingShift != null) {
        QuickShiftSheetsHost(
            repository = repository,
            showLogSheet = activeQuickAddSheet == ActiveQuickAddSheet.LOG_SHIFT,
            editingShift = quickEditingShift,
            onDismissLog = {
                if (activeQuickAddSheet == ActiveQuickAddSheet.LOG_SHIFT) {
                    activeQuickAddSheet = null
                }
            },
            onSwitchToEdit = { existing ->
                activeQuickAddSheet = null
                quickEditingShift = existing
            },
            onDismissEdit = { quickEditingShift = null },
            onShowMessage = showMessage
        )
    }

    when (activeQuickAddSheet) {
        ActiveQuickAddSheet.ADD_EXPENSE -> {
            QuickExpenseSheetHost(
                repository = repository,
                onDismiss = { activeQuickAddSheet = null },
                onShowMessage = showMessage
            )
        }

        ActiveQuickAddSheet.ADD_ALLOWANCE -> {
            QuickAllowanceSheetHost(
                repository = repository,
                onDismiss = { activeQuickAddSheet = null },
                onShowMessage = showMessage
            )
        }

        ActiveQuickAddSheet.SPLIT_BILL -> {
            QuickSplitSheetHost(
                repository = repository,
                prefillTrigger = quickSplitTrigger,
                onDismiss = { activeQuickAddSheet = null },
                onShowMessage = showMessage
            )
        }

        ActiveQuickAddSheet.NEW_RECURRING_BILL -> {
            QuickRecurringBillSheetHost(
                repository = repository,
                onDismiss = { activeQuickAddSheet = null },
                onShowMessage = showMessage
            )
        }

        ActiveQuickAddSheet.NEW_INSTALLMENT_LOAN -> {
            QuickInstallmentLoanSheetHost(
                repository = repository,
                onDismiss = { activeQuickAddSheet = null },
                onShowMessage = showMessage
            )
        }

        ActiveQuickAddSheet.NEW_SAVINGS_GOAL -> {
            QuickSavingsGoalSheetHost(
                repository = repository,
                onDismiss = { activeQuickAddSheet = null },
                onShowMessage = showMessage
            )
        }

        ActiveQuickAddSheet.ADD_IOU -> {
            QuickIouSheetHost(
                repository = repository,
                onDismiss = { activeQuickAddSheet = null },
                onShowMessage = showMessage
            )
        }

        ActiveQuickAddSheet.LOG_SHIFT, null -> Unit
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
                    .adaptiveBlueFabGlass(),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = R.drawable.ic_lucide_plus,
                    contentDescription = "Quick add action",
                    tint = PureWhite,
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
    val colors = ShiftlyColors.current

    if (highlighted) {
        Column(
            modifier = modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .height(FloatingGlassNavBarHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ShiftlyAnimatedIcon(
                iconRes = screen.selectedIconRes,
                contentDescription = screen.label,
                tint = PureWhite,
                animateOnMount = false,
                repeatIntervalMillis = 0L,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = screen.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                ),
                color = PureWhite,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .height(FloatingGlassNavBarHeight)
        )
    }
}

@Composable
private fun QuickShiftSheetsHost(
    repository: ShiftlyRepository,
    showLogSheet: Boolean,
    editingShift: ShiftEntity?,
    onDismissLog: () -> Unit,
    onSwitchToEdit: (ShiftEntity) -> Unit,
    onDismissEdit: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val dutiesViewModel: DutiesViewModel = viewModel(factory = DutiesViewModel.Factory(repository))
    val dutiesState by dutiesViewModel.uiState.collectAsStateWithLifecycle()

    if (showLogSheet) {
        ManualShiftBottomSheet(
            selectedDate = dutiesState.selectedDutyDate,
            hourlyRate = dutiesState.defaultHourlyRate,
            currencySymbol = dutiesState.currencySymbol,
            presets = dutiesState.shiftTimePresets,
            title = "Log Shift",
            confirmButtonText = "Save Shift",
            blockedEpochDays = dutiesState.loggedEpochDays,
            onSwitchToEdit = { duplicateDate ->
                dutiesState.shiftsByEpochDay[duplicateDate.toEpochDay()]?.let(onSwitchToEdit)
            },
            onSavePreset = { sH, sM, eH, eM ->
                dutiesViewModel.saveShiftTimePreset(sH, sM, eH, eM)
                onShowMessage("Preset saved")
            },
            onDeletePreset = { presetId ->
                dutiesViewModel.deleteShiftTimePreset(presetId)
            },
            onDismiss = onDismissLog,
            onSave = { date, sH, sM, eH, eM, note, dayType ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                dutiesViewModel.logManualShift(
                    date = date,
                    startHour = sH,
                    startMinute = sM,
                    endHour = eH,
                    endMinute = eM,
                    overtimeNote = note,
                    dayType = dayType,
                    onResult = { saved ->
                        if (saved) {
                            onDismissLog()
                            onShowMessage("Shift logged")
                        } else {
                            onShowMessage("A shift is already logged for this date")
                        }
                    }
                )
            }
        )
    }

    editingShift?.let { targetShift ->
        val zone = remember { ZoneId.systemDefault() }
        val startLocalTime = remember(targetShift.id, targetShift.timeInMillis) {
            Instant.ofEpochMilli(targetShift.timeInMillis).atZone(zone).toLocalTime()
        }
        val endLocalTime = remember(targetShift.id, targetShift.timeOutMillis) {
            Instant.ofEpochMilli(targetShift.timeOutMillis).atZone(zone).toLocalTime()
        }
        val initialDayType = remember(targetShift.id, targetShift.dayType) {
            runCatching { DayType.valueOf(targetShift.dayType) }.getOrNull() ?: DayType.ORDINARY
        }

        ManualShiftBottomSheet(
            selectedDate = LocalDate.ofEpochDay(targetShift.dateEpochDay),
            hourlyRate = targetShift.lockedHourlyRate,
            currencySymbol = dutiesState.currencySymbol,
            presets = dutiesState.shiftTimePresets,
            title = "Edit Shift",
            confirmButtonText = "Update Shift",
            initialStartHour24 = startLocalTime.hour,
            initialStartMinute = startLocalTime.minute,
            initialEndHour24 = endLocalTime.hour,
            initialEndMinute = endLocalTime.minute,
            initialNote = targetShift.overtimeNote,
            initialDayType = initialDayType,
            showPresets = false,
            blockedEpochDays = dutiesState.loggedEpochDays - targetShift.dateEpochDay,
            onDismiss = onDismissEdit,
            onSave = { date, sH, sM, eH, eM, note, dayType ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                dutiesViewModel.editShift(
                    shift = targetShift,
                    date = date,
                    startHour = sH,
                    startMinute = sM,
                    endHour = eH,
                    endMinute = eM,
                    dayType = dayType,
                    overtimeNote = note,
                    onResult = { updated ->
                        if (updated) {
                            onDismissEdit()
                            onShowMessage("Shift updated")
                        } else {
                            onShowMessage("A shift is already logged for that date")
                        }
                    }
                )
            }
        )
    }
}

@Composable
private fun QuickExpenseSheetHost(
    repository: ShiftlyRepository,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val expenseViewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory(repository))
    val expenseState by expenseViewModel.uiState.collectAsStateWithLifecycle()

    AddExpenseBottomSheet(
        currencySymbol = expenseState.currencySymbol,
        availableCategories = expenseState.availableCategories,
        onDismiss = onDismiss,
        onSaveExpense = { title, amount, category, date, receiptPath ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            expenseViewModel.addExpense(title, amount, category, date, receiptPath)
            onShowMessage("Expense saved")
        }
    )
}

@Composable
private fun QuickAllowanceSheetHost(
    repository: ShiftlyRepository,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val allowanceViewModel: AllowanceViewModel = viewModel(factory = AllowanceViewModel.Factory(repository))
    val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")

    AddAllowanceBottomSheet(
        currencySymbol = currencySymbol,
        onDismiss = onDismiss,
        onSave = { title, amount, source, date ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            allowanceViewModel.addManualAllowance(title, amount, source, date)
            onDismiss()
            onShowMessage("Allowance added")
        }
    )
}

@Composable
private fun QuickSplitSheetHost(
    repository: ShiftlyRepository,
    prefillTrigger: Int,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val splitBillViewModel: SplitBillViewModel = viewModel(factory = SplitBillViewModel.Factory(repository))
    val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")

    NewSplitBillBottomSheet(
        currencySymbol = currencySymbol,
        prefillTrigger = prefillTrigger,
        onDismiss = onDismiss,
        onSaveSplitBill = { title, totalAmount, personCount, names, paidStates, alsoLogAsExpense ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            splitBillViewModel.createSplitBill(
                rawTitle = title,
                totalAmount = totalAmount,
                personCount = personCount,
                participantNames = names,
                participantPaidStates = paidStates,
                alsoLogMyShareAsExpense = alsoLogAsExpense
            )
            onDismiss()
            onShowMessage(
                if (alsoLogAsExpense) "Split bill saved & share logged to Expenses"
                else "Split bill saved as pending"
            )
        }
    )
}

@Composable
private fun QuickRecurringBillSheetHost(
    repository: ShiftlyRepository,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val recurringViewModel: RecurringBillsViewModel = viewModel(factory = RecurringBillsViewModel.Factory(repository))
    val recurringState by recurringViewModel.uiState.collectAsStateWithLifecycle()

    AddEditRecurringBillBottomSheet(
        currencySymbol = recurringState.currencySymbol,
        availableCategories = recurringState.availableCategories,
        editingBill = null,
        onDismiss = onDismiss,
        onSave = { title, amount, category, frequency, dueDate, dueHour, dueMinute, isEnabled ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            recurringViewModel.saveBill(
                existing = null,
                title = title,
                amount = amount,
                category = category,
                frequency = frequency,
                dueDate = dueDate,
                dueHour = dueHour,
                dueMinute = dueMinute,
                isEnabled = isEnabled
            ) { posted ->
                scope.launch(Dispatchers.IO) {
                    val bills = repository.allRecurringBills.first()
                    ShiftlyDailyWorker.scheduleNextRecurringCheck(
                        context = context,
                        nextDue = RecurringEngine.earliestNextDueDateTime(bills)
                    )
                }
                onDismiss()
                onShowMessage(
                    if (posted > 0) "Saved & posted $posted due bill(s) to Expenses"
                    else "Recurring bill added"
                )
            }
        }
    )
}

@Composable
private fun QuickInstallmentLoanSheetHost(
    repository: ShiftlyRepository,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val toolsViewModel: ToolsViewModel = viewModel(factory = ToolsViewModel.Factory(repository))
    val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")

    AddEditInstallmentLoanSheet(
        currencySymbol = currencySymbol,
        editingLoan = null,
        onDismiss = onDismiss,
        onSave = { loan ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            toolsViewModel.addOrUpdateInstallmentLoan(loan)
            onDismiss()
            onShowMessage("Loan contract saved")
        }
    )
}

@Composable
private fun QuickSavingsGoalSheetHost(
    repository: ShiftlyRepository,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val toolsViewModel: ToolsViewModel = viewModel(factory = ToolsViewModel.Factory(repository))
    val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")

    AddSavingsGoalSheet(
        currencySymbol = currencySymbol,
        onDismiss = onDismiss,
        onCreateGoal = { title, targetAmount, targetDateEpochDay ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            toolsViewModel.createSavingsGoal(title, targetAmount, targetDateEpochDay)
            onDismiss()
            onShowMessage("Savings goal \"$title\" added")
        }
    )
}

@Composable
private fun QuickIouSheetHost(
    repository: ShiftlyRepository,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val toolsViewModel: ToolsViewModel = viewModel(factory = ToolsViewModel.Factory(repository))
    val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")

    AddIouBottomSheet(
        currencySymbol = currencySymbol,
        onDismiss = onDismiss,
        onSave = { personName, amount, isLent, note ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            toolsViewModel.addIouEntry(
                personName = personName,
                amount = amount,
                isLent = isLent,
                note = note
            )
            onDismiss()
            onShowMessage("IOU entry added")
        }
    )
}

private val QuickAddTileShape = RoundedCornerShape(14.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAddBottomSheet(
    onDismiss: () -> Unit,
    onSelectAction: (ActiveQuickAddSheet) -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = ShiftlyShapes.Sheet,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.separator)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Quick Add",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() }
            )

            // Primary Actions Row: 2 prominent equal-width tiles (64.dp min height)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAddHeroActionTile(
                    title = "Log Shift",
                    iconRes = R.drawable.ic_lucide_clock,
                    onClick = { onSelectAction(ActiveQuickAddSheet.LOG_SHIFT) },
                    modifier = Modifier.weight(1f)
                )
                QuickAddHeroActionTile(
                    title = "Add Expense",
                    iconRes = R.drawable.ic_lucide_receipt_text,
                    onClick = { onSelectAction(ActiveQuickAddSheet.ADD_EXPENSE) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Secondary Actions Grid: 2-column grid of uniform 56.dp min height tiles (10.dp spacing)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAddSecondaryActionTile(
                        title = "Allowance",
                        iconRes = R.drawable.ic_lucide_wallet,
                        onClick = { onSelectAction(ActiveQuickAddSheet.ADD_ALLOWANCE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickAddSecondaryActionTile(
                        title = "Split Bill",
                        iconRes = R.drawable.ic_lucide_split,
                        onClick = { onSelectAction(ActiveQuickAddSheet.SPLIT_BILL) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAddSecondaryActionTile(
                        title = "Recurring",
                        iconRes = R.drawable.ic_lucide_repeat,
                        onClick = { onSelectAction(ActiveQuickAddSheet.NEW_RECURRING_BILL) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickAddSecondaryActionTile(
                        title = "Loan",
                        iconRes = R.drawable.ic_lucide_file_text,
                        onClick = { onSelectAction(ActiveQuickAddSheet.NEW_INSTALLMENT_LOAN) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAddSecondaryActionTile(
                        title = "Goal",
                        iconRes = R.drawable.ic_lucide_piggy_bank,
                        onClick = { onSelectAction(ActiveQuickAddSheet.NEW_SAVINGS_GOAL) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickAddSecondaryActionTile(
                        title = "IOU",
                        iconRes = R.drawable.ic_lucide_banknote,
                        onClick = { onSelectAction(ActiveQuickAddSheet.ADD_IOU) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddHeroActionTile(
    title: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    Surface(
        shape = QuickAddTileShape,
        color = colors.cardElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(QuickAddTileShape)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(colors.azurePrimary),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    tint = PureWhite,
                    animateOnMount = false,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickAddSecondaryActionTile(
    title: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    Surface(
        shape = QuickAddTileShape,
        color = colors.cardElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(QuickAddTileShape)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.azureContainer),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    tint = colors.azureAccent,
                    animateOnMount = false,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

val FloatingGlassNavBarHeight = 64.dp
val DockedBottomBarHeight = 76.dp
private val FloatingGlassNavBarShape = RoundedCornerShape(32.dp)
private val FloatingGlassNavIndicatorShape = RoundedCornerShape(24.dp)
private val NavInactiveGray = Color(0xFF8E8E93)
private val SaturatedBlueTop = Color(0xFF2563EB)
private val SaturatedBlueBottom = Color(0xFF1D4ED8)

private fun Modifier.blackWhiteNavBarGlass(): Modifier = this
    .shadow(
        elevation = 12.dp,
        shape = FloatingGlassNavBarShape,
        ambientColor = Color.Black.copy(alpha = 0.55f),
        spotColor = Color.Black.copy(alpha = 0.65f)
    )
    .clip(FloatingGlassNavBarShape)
    .background(
        color = Color(0xFF0D0D0F).copy(alpha = 0.92f),
        shape = FloatingGlassNavBarShape
    )
    .drawWithContent {
        drawContent()
        val strokePx = 1.5.dp.toPx()
        val inset = strokePx / 2f
        val outline = FloatingGlassNavBarShape.createOutline(
            size = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
            ),
            layoutDirection = layoutDirection,
            density = this
        )
        translate(left = inset, top = inset) {
            drawOutline(
                outline = outline,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.26f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                style = Stroke(width = strokePx)
            )
        }
    }

private fun Modifier.adaptiveBlueFabGlass(): Modifier = this
    .shadow(
        elevation = 14.dp,
        shape = CircleShape,
        ambientColor = SaturatedBlueTop.copy(alpha = 0.45f),
        spotColor = SaturatedBlueBottom.copy(alpha = 0.55f)
    )
    .clip(CircleShape)
    .background(
        brush = Brush.verticalGradient(
            listOf(SaturatedBlueTop, SaturatedBlueBottom)
        ),
        shape = CircleShape
    )
    .drawWithContent {
        drawContent()
        val strokePx = 1.5.dp.toPx()
        val inset = strokePx / 2f
        val outline = CircleShape.createOutline(
            size = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
            ),
            layoutDirection = layoutDirection,
            density = this
        )
        translate(left = inset, top = inset) {
            drawOutline(
                outline = outline,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.55f),
                        SoftBlue.copy(alpha = 0.24f)
                    )
                ),
                style = Stroke(width = strokePx)
            )
        }
    }

/**
 * Split floating Black & White glass navigation bar with 3 destinations
 * (Home, Tools, Profile) on the left and a separate saturated Blue circular Quick Add (+) FAB on the right.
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Floating Pure Black & White Glass Nav Bar
        Row(
            modifier = Modifier
                .weight(1f)
                .height(FloatingGlassNavBarHeight)
                .blackWhiteNavBarGlass()
                .selectableGroup()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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

        Spacer(modifier = Modifier.width(12.dp))

        // Right Floating Saturated Blue + FAB
        val fabInteraction = remember { MutableInteractionSource() }
        val fabPressed by fabInteraction.collectIsPressedAsState()
        val fabScale by animateFloatAsState(
            targetValue = if (fabPressed) 0.85f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "blueGlassFabScale"
        )
        val fabRotation by animateFloatAsState(
            targetValue = if (isFabActive) 45f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "blueGlassFabRotate"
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
                .adaptiveBlueFabGlass()
                .clickable(
                    interactionSource = fabInteraction,
                    indication = null,
                    role = Role.Button
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onFabClick()
                }
                .semantics(mergeDescendants = true) {
                    contentDescription = "Quick add action"
                },
            contentAlignment = Alignment.Center
        ) {
            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_plus,
                contentDescription = null,
                tint = PureWhite,
                animateOnMount = false,
                repeatIntervalMillis = 0L,
                modifier = Modifier
                    .size(26.dp)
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
    val iconScale by animateFloatAsState(
        targetValue = if (pressed) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navItemIconScale"
    )
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "navItemIndicatorAlpha"
    )

    val itemTint = if (selected) PureWhite else NavInactiveGray

    Box(
        modifier = modifier
            .fillMaxHeight()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(FloatingGlassNavIndicatorShape)
            .background(Color.White.copy(alpha = 0.14f * indicatorAlpha))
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
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = screen.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                ),
                color = itemTint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Split Floating Glass Bottom Bar")
@Composable
private fun FloatingPillBottomBarPreview() {
    ShiftlyTheme {
        Box(
            modifier = Modifier
                .background(ObsidianBackground)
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

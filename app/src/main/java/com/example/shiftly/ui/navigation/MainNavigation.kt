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
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.ReceiptStorageHelper
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.BankCardStyleSpec
import com.example.shiftly.ui.screens.BankCardTheme
import com.example.shiftly.ui.screens.CardFinishOverlay
import com.example.shiftly.ui.screens.FirstLaunchFlowScreen
import com.example.shiftly.ui.screens.HomeActiveLoanItem
import com.example.shiftly.ui.screens.HomeLoanPaymentFormContent
import com.example.shiftly.ui.screens.HomeScreen
import com.example.shiftly.ui.screens.activity.RecentActivityScreen
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.ShiftlyHeroAmountField
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.ToolsScreen
import com.example.shiftly.ui.screens.duties.AddScheduledTimeBottomSheet
import com.example.shiftly.ui.screens.duties.DutiesScreen
import com.example.shiftly.ui.screens.duties.DutiesViewModel
import com.example.shiftly.ui.screens.duties.EstimatedPayBreakdownCard
import com.example.shiftly.ui.screens.duties.ManualTimeEntryBottomSheet
import com.example.shiftly.ui.screens.duties.ScheduledTimePickerBottomSheet
import com.example.shiftly.ui.screens.expense.CategoryPromptSheet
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
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.screens.payroll.PayrollTrackerScreen
import com.example.shiftly.ui.screens.profile.ProfileScreen
import com.example.shiftly.ui.screens.recurring.RecurringBillsScreen
import com.example.shiftly.ui.screens.utang.UtangScreen
import com.example.shiftly.ui.screens.wallets.WalletsScreen
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.screens.splitbill.SplitBillScreen
import com.example.shiftly.ui.screens.toHomeActiveLoanItems
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.DayType
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WageCalculator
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
import com.example.shiftly.ui.theme.SpaceGroteskFontFamily
import com.example.shiftly.ui.theme.DmSansFontFamily

private enum class QuickActionTab(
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

@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val repository = remember { ShiftlyRepository.getInstance(context) }
    val hasCompletedOnboarding by repository.hasCompletedOnboarding
        .collectAsStateWithLifecycle(initialValue = null)
    val themeMode by repository.themeMode
        .collectAsStateWithLifecycle(initialValue = AppThemeMode.DARK)
    val scope = rememberCoroutineScope()
    var pendingSpotlightTutorial by rememberSaveable { mutableStateOf(false) }

    ShiftlyTheme(themeMode = themeMode) {
        val colors = ShiftlyColors.current
        when (hasCompletedOnboarding) {
            null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                )
            }

            false -> {
                FirstLaunchFlowScreen(
                    onPersistSetup = { setup ->
                        scope.launch {
                            repository.updateDefaultHourlyRate(setup.hourlyRate)
                            val existingPresets = repository.settingsSnapshot.first().shiftTimePresets
                            val presetExists = existingPresets.any {
                                it.startHour24 == setup.scheduledTimePreset.startHour24 &&
                                    it.startMinute == setup.scheduledTimePreset.startMinute &&
                                    it.endHour24 == setup.scheduledTimePreset.endHour24 &&
                                    it.endMinute == setup.scheduledTimePreset.endMinute
                            }
                            if (!presetExists) {
                                repository.updateShiftTimePresets(existingPresets + setup.scheduledTimePreset)
                            }
                            setup.activeLoans.forEach { loan ->
                                repository.addOrUpdateInstallmentLoan(loan)
                            }
                            repository.updateNotificationsEnabled(setup.notificationsEnabled)
                        }
                    },
                    onFlowCompleted = {
                        pendingSpotlightTutorial = true
                        scope.launch {
                            repository.setOnboardingCompleted(completed = true)
                        }
                    }
                )
            }

            true -> {
                MainDashboardShell(
                    repository = repository,
                    showSpotlightTutorial = pendingSpotlightTutorial,
                    onSpotlightTutorialFinished = {
                        pendingSpotlightTutorial = false
                    }
                )
            }
        }
    }
}

@Composable
private fun MainDashboardShell(
    repository: ShiftlyRepository,
    showSpotlightTutorial: Boolean = false,
    onSpotlightTutorialFinished: () -> Unit = {}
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
        currentRoute == Screen.ActiveLoans.route ||
        currentRoute == Screen.RecurringBills.route ||
        currentRoute == Screen.PayrollTracker.route ||
        currentRoute == Screen.Wallets.route ||
        currentRoute == Screen.Utang.route ||
        currentRoute?.startsWith("loan_detail") == true ||
        currentRoute?.startsWith("edit_loan") == true

    val currencySymbol by repository.currencySymbol.collectAsStateWithLifecycle(initialValue = "₱")

    var isQuickActionSheetOpen by remember { mutableStateOf(false) }
    var selectedQuickTab by remember { mutableStateOf(QuickActionTab.EXPENSE) }
    var showAddLoanSheet by remember { mutableStateOf(false) }

    var homeNavBounds by remember { mutableStateOf(Rect.Zero) }
    var toolsNavBounds by remember { mutableStateOf(Rect.Zero) }
    var activityNavBounds by remember { mutableStateOf(Rect.Zero) }
    var settingsNavBounds by remember { mutableStateOf(Rect.Zero) }
    var fabNavBounds by remember { mutableStateOf(Rect.Zero) }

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
                    repository.syncInAppNotifications()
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

    val onBottomBarSelect: (Screen) -> Unit = remember(navController, currentRoute, navigateToTab) {
        { screen: Screen ->
            if (screen == Screen.Tools && (
                    currentRoute == Screen.Duties.route ||
                    currentRoute == Screen.Expense.route ||
                    currentRoute == Screen.SplitBill.route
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
    val onPopBack: () -> Unit = remember(navController) { { navController.popBackStack() } }
    val onOpenExpense = remember(navController) {
        { navController.navigate(Screen.Expense.route) { launchSingleTop = true } }
    }
    val onOpenSplitBill = remember(navController) {
        { navController.navigate(Screen.SplitBill.route) { launchSingleTop = true } }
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
                                    imageVector = PhosphorIcons.CheckCircle,
                                    backgroundColor = colors.azureAccent,
                                    size = 24.dp,
                                    iconSize = 20.dp,
                                    triggerKey = data.visuals.message,
                                    animateOnMount = true
                                )
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = DmSansFontFamily,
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
                                                fontFamily = DmSansFontFamily,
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
                            onItemBoundsChanged = { screen, bounds ->
                                when (screen) {
                                    Screen.Home -> homeNavBounds = bounds
                                    Screen.Tools -> toolsNavBounds = bounds
                                    Screen.RecentActivity -> activityNavBounds = bounds
                                    Screen.Profile -> settingsNavBounds = bounds
                                    else -> Unit
                                }
                            },
                            onFabBoundsChanged = { fabNavBounds = it },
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
                                onNavigateToExpense = onNavigateToExpense,
                                onNavigateToRecentActivity = {
                                    navigateToTab(Screen.RecentActivity)
                                },
                                onNavigateToSplitBill = onNavigateToSplitBill,
                                onNavigateToRecurringBills = {
                                    navController.navigate(Screen.RecurringBills.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenLoans = { navController.navigate(Screen.ActiveLoans.route) },
                                onOpenSettings = {
                                    navController.navigate(Screen.Profile.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onLogShiftClick = {
                                    selectedQuickTab = QuickActionTab.SHIFT
                                    isQuickActionSheetOpen = true
                                },
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage
                            )
                        }
                    }
                    composable(Screen.Tools.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            ToolsScreen(
                                repository = repository,
                                onOpenExpense = onOpenExpense,
                                onQuickAddExpense = {
                                    selectedQuickTab = QuickActionTab.EXPENSE
                                    isQuickActionSheetOpen = true
                                },
                                onOpenSplitBill = onOpenSplitBill,
                                onOpenUtang = {
                                    navController.navigate(Screen.Utang.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenLoans = { navController.navigate(Screen.ActiveLoans.route) },
                                onOpenRecurringBills = {
                                    navController.navigate(Screen.RecurringBills.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenPayrollTracker = {
                                    navController.navigate(Screen.PayrollTracker.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenWallets = {
                                    navController.navigate(Screen.Wallets.route) {
                                        launchSingleTop = true
                                    }
                                },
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
                                onOpenWallets = {
                                    navController.navigate(Screen.Wallets.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage
                            )
                        }
                    }
                    composable(route = Screen.RecentActivity.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            RecentActivityScreen(
                                repository = repository,
                                onBack = null,
                                onOpenQuickAdd = {
                                    selectedQuickTab = QuickActionTab.EXPENSE
                                    isQuickActionSheetOpen = true
                                },
                                onLogShiftClick = {
                                    selectedQuickTab = QuickActionTab.SHIFT
                                    isQuickActionSheetOpen = true
                                },
                                onAddExpenseClick = {
                                    selectedQuickTab = QuickActionTab.EXPENSE
                                    isQuickActionSheetOpen = true
                                },
                                onShowMessage = showMessage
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
                    composable(Screen.Profile.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            ProfileScreen(
                                repository = repository,
                                onBack = null,
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(Screen.ActiveLoans.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            ActiveLoansScreen(
                                repository = repository,
                                currencySymbol = currencySymbol,
                                onBack = onPopBack,
                                onSelectLoan = { entry ->
                                    navController.navigate(Screen.LoanDetail.createRoute(entry.loan.id))
                                },
                                onEditLoan = { loan ->
                                    navController.navigate(Screen.EditLoan.createRoute(loan.id))
                                },
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(
                        route = Screen.LoanDetail.route,
                        arguments = listOf(navArgument("loanId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val loanId = backStackEntry.arguments?.getLong("loanId") ?: -1L
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            LoanDetailScreen(
                                loanId = loanId,
                                repository = repository,
                                currencySymbol = currencySymbol,
                                onBack = onPopBack,
                                onEditLoan = { loan ->
                                    navController.navigate(Screen.EditLoan.createRoute(loan.id))
                                },
                                onOpenWallets = {
                                    navController.navigate(Screen.Wallets.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage
                            )
                        }
                    }
                    composable(
                        route = Screen.EditLoan.route,
                        arguments = listOf(navArgument("loanId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val loanId = backStackEntry.arguments?.getLong("loanId") ?: -1L
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            EditLoanScreen(
                                loanId = loanId,
                                repository = repository,
                                currencySymbol = currencySymbol,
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
                    composable(Screen.PayrollTracker.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            PayrollTrackerScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onShowMessage = showMessage
                            )
                        }
                    }
                    composable(Screen.Wallets.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            WalletsScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage
                            )
                        }
                    }
                    composable(Screen.Utang.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            UtangScreen(
                                repository = repository,
                                onBack = onPopBack,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage
                            )
                        }
                    }
                }
            }
            }

            if (showSpotlightTutorial && !isSubScreen) {
                BottomNavSpotlightTutorialOverlay(
                    homeBounds = homeNavBounds,
                    toolsBounds = toolsNavBounds,
                    activityBounds = activityNavBounds,
                    settingsBounds = settingsNavBounds,
                    fabBounds = fabNavBounds,
                    onFinish = onSpotlightTutorialFinished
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
            onOpenWallets = {
                isQuickActionSheetOpen = false
                navController.navigate(Screen.Wallets.route) {
                    launchSingleTop = true
                }
            },
            onDismiss = { isQuickActionSheetOpen = false },
            onShowMessage = showMessage,
            onShowUndoMessage = showUndoMessage
        )
    }

    if (showAddLoanSheet) {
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

private val QuickActionSheetShape = SmokedSheetTopShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnifiedQuickActionBottomSheet(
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
        fun netBalanceFor(key: String, startingBalance: Double): Double {
            val expOut = allExpenses.filter { it.walletName.equals(key, ignoreCase = true) }.sumOf { it.amount.coerceAtLeast(0.0) }
            val loanOut = allPayments.filter { it.walletName.equals(key, ignoreCase = true) }.sumOf { it.amountPaid.coerceAtLeast(0.0) }
            val txIn = allTransfers.filter { it.toWallet.equals(key, ignoreCase = true) }.sumOf { it.amount.coerceAtLeast(0.0) }
            val txOut = allTransfers.filter { it.fromWallet.equals(key, ignoreCase = true) }.sumOf { it.amount.coerceAtLeast(0.0) }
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
                    balance = netBalanceFor(fallbackName, 0.0),
                    isCard = false
                )
            )
            usedKeys.add(fallbackName.lowercase(Locale.ROOT))
        } else {
            allWallets.forEach { w ->
                val cleanName = w.name.trim().ifBlank { "Cash In Hand" }
                list.add(
                    QuickAddWalletOption(
                        key = cleanName,
                        displayName = cleanName,
                        balance = netBalanceFor(cleanName, w.initialBalance),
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
                "$baseName ••$last4"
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
        dragHandle = null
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
            val dragHandleAlpha by animateFloatAsState(
                targetValue = if (hasChildPickerOpen) 0f else 1f,
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                label = "quickActionDragHandleAlpha"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Anchored fixed header (drag handle + tab toggle never jump)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.dragHandle.copy(alpha = colors.dragHandle.alpha * dragHandleAlpha))
                    )
                }

                QuickActionSegmentedSwitcher(
                    selectedTab = selectedTab,
                    onSelect = onSelectTab
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 528.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            if (reduceMotion) {
                                (EnterTransition.None togetherWith ExitTransition.None)
                                    .using(SizeTransform(clip = false))
                            } else {
                                val movingForward = targetState.ordinal >= initialState.ordinal
                                val slideSpec = tween<IntOffset>(
                                    durationMillis = ShiftlyMotion.TAB_SWITCH_DURATION_MS,
                                    easing = FastOutSlowInEasing
                                )
                                val enter = fadeIn(
                                    tween(ShiftlyMotion.TAB_SWITCH_DURATION_MS, easing = FastOutSlowInEasing)
                                ) + slideInHorizontally(slideSpec) { fullWidth ->
                                    if (movingForward) fullWidth / 14 else -fullWidth / 14
                                }
                                val exit = fadeOut(
                                    tween(ShiftlyMotion.TAB_EXIT_DURATION_MS, easing = FastOutSlowInEasing)
                                ) + slideOutHorizontally(slideSpec) { fullWidth ->
                                    if (movingForward) -fullWidth / 18 else fullWidth / 18
                                }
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
                                QuickShiftFormContent(
                                    defaultDate = dutiesState.selectedDutyDate,
                                    hourlyRate = dutiesState.defaultHourlyRate,
                                    currencySymbol = dutiesState.currencySymbol,
                                    savedPresets = dutiesState.shiftTimePresets,
                                    onChildPickerVisibleChange = { hasChildPickerOpen = it },
                                    onSavePreset = { startH, startM, endH, endM ->
                                        dutiesViewModel.saveShiftTimePreset(startH, startM, endH, endM)
                                        onShowMessage("Scheduled time saved")
                                    },
                                    onDeletePreset = { presetId ->
                                        dutiesViewModel.deleteShiftTimePreset(presetId)
                                        onShowMessage("Scheduled time deleted")
                                    },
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
            .height(50.dp)
            .oledFlatSurface(
                shape = CircleShape,
                backgroundColor = colors.card,
                borderColor = Color.Transparent
            )
            .padding(4.dp)
            .selectableGroup()
    ) {
        val slotWidth = maxWidth / tabs.size
        val thumbOffsetX by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = tween(
                durationMillis = if (reduceMotion) 0 else ShiftlyMotion.TAB_SWITCH_DURATION_MS,
                easing = FastOutSlowInEasing
            ),
            label = "quickSegmentedThumbOffset"
        )

        // Sliding single-color blue pill thumb (4dp inset from track edge)
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(colors.azurePrimary, CircleShape)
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
                    animationSpec = tween(
                        durationMillis = if (reduceMotion) 0 else ShiftlyMotion.TAB_SWITCH_DURATION_MS,
                        easing = FastOutSlowInEasing
                    ),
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
                    Icon(
                        imageVector = if (isSelected) tab.activeIcon else tab.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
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
    walletOptions: List<QuickAddWalletOption>,
    onAddWallet: () -> Unit,
    onChildPickerVisibleChange: (Boolean) -> Unit = {},
    onSave: (title: String, amount: Double, category: String, date: LocalDate, timestampMillis: Long, receiptPath: String?, walletName: String) -> Unit
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val zone = remember { ZoneId.systemDefault() }
    val categoryOptions = remember(availableCategories) {
        availableCategories.ifEmpty { ExpenseViewModel.EXPENSE_CATEGORIES }
    }
    val scope = rememberCoroutineScope()
    val amountFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(120L)
        runCatching { amountFocusRequester.requestFocus() }
    }

    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember(categoryOptions) {
        mutableStateOf(categoryOptions.firstOrNull() ?: "Food")
    }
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
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedTime by remember { mutableStateOf(LocalTime.now()) }
    var savedReceiptPath by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isProcessingCameraPhoto by remember { mutableStateOf(false) }

    var showCategoryPrompt by remember { mutableStateOf(false) }
    var showWalletPrompt by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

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

    val anyPickerOpen = showCategoryPrompt || showWalletPrompt || showDatePicker || showTimePicker
    LaunchedEffect(anyPickerOpen) {
        onChildPickerVisibleChange(anyPickerOpen)
    }

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull() ?: 0.0 }
    val canSubmit = description.trim().length >= 3 &&
        parsedAmount.isFinite() &&
        parsedAmount > 0.0 &&
        !isProcessingCameraPhoto

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 528.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        ShiftlyHeroAmountField(
            label = "Amount",
            value = amountText,
            onValueChange = { input ->
                amountText = ShiftlyFormatters.filterDecimalInput(input, maxDecimalPlaces = 2)
            },
            currencySymbol = currencySymbol,
            placeholder = "0",
            focusRequester = amountFocusRequester
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(50, 100, 500).forEach { delta ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val updated = (parsedAmount.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0) + delta
                            amountText = ShiftlyFormatters.formatEditableDecimal(updated)
                                .let { s ->
                                    val dot = s.indexOf('.')
                                    if (dot >= 0 && s.length - dot - 1 > 2) s.take(dot + 3) else s
                                }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+$delta",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.azureAccent,
                        maxLines = 1
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Category",
                value = categoryDisplayLabel(selectedCategory),
                onClick = { showCategoryPrompt = true },
                leadingIconVector = categoryMaterialIcon(selectedCategory),
                leadingIconTint = colors.textPrimary,
                showChevron = true,
                centerContent = false,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Wallet",
                value = selectedWalletOption?.displayName ?: selectedWalletKey,
                subtitle = selectedWalletOption?.let { formatHomeCurrency(currencySymbol, it.balance) },
                subtitleColor = if ((selectedWalletOption?.balance ?: 0.0) <= 0.0) colors.textMuted else colors.textSecondary,
                onClick = { showWalletPrompt = true },
                isTabular = true,
                showChevron = true,
                centerContent = false,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Date",
                value = selectedDate.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconVector = PhosphorIcons.CalendarToday,
                leadingIconTint = colors.textPrimary,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Time",
                value = selectedTime.format(timeFormatter),
                onClick = { showTimePicker = true },
                leadingIconVector = PhosphorIcons.AccessTime,
                leadingIconTint = colors.textPrimary,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
        }

        ShiftlyBoldTextField(
            label = "Description",
            value = description,
            onValueChange = { description = it },
            placeholder = "What's this for?",
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Receipt",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ),
                color = colors.textSecondaryStrong
            )

            if (receiptThumbRequest != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = receiptThumbRequest,
                        contentDescription = "Receipt preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = "Attached",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.mintTextOnSurface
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
                        Icon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Remove receipt",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val galleryInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessingCameraPhoto,
                        interactionSource = galleryInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.inputSurface,
                            contentColor = colors.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .shiftlyPressEffect(galleryInteraction)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Gallery,
                            contentDescription = null,
                            tint = colors.textSecondaryStrong,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Gallery",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        )
                    }

                    val cameraInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.inputSurface,
                            contentColor = colors.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .shiftlyPressEffect(cameraInteraction)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Camera,
                            contentDescription = null,
                            tint = colors.textSecondaryStrong,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isProcessingCameraPhoto) "Saving..." else "Camera",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }

        if (!canSubmit && !isProcessingCameraPhoto) {
            val clue = when {
                parsedAmount <= 0.0 -> "Enter an amount above ${currencySymbol}0"
                description.trim().length < 3 -> "Add a short description (3+ characters)"
                else -> ""
            }
            if (clue.isNotEmpty()) {
                Text(
                    text = clue,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
        }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
        ShiftlyBlueSaveButton(
            text = "Save",
            enabled = canSubmit,
            onClick = {
                if (canSubmit) {
                    val timestampMillis = ZonedDateTime.of(selectedDate, selectedTime, zone)
                        .toInstant()
                        .toEpochMilli()
                    onSave(
                        description.trim(),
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

    if (showCategoryPrompt) {
        CategoryPromptSheet(
            categoryOptions = categoryOptions,
            selectedCategory = selectedCategory,
            onSelectCategory = { selectedCategory = it },
            onDismiss = { showCategoryPrompt = false }
        )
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
private fun QuickShiftFormContent(
    defaultDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    savedPresets: List<ShiftTimePreset>,
    onChildPickerVisibleChange: (Boolean) -> Unit = {},
    onSavePreset: (startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _ -> },
    onDeletePreset: (String) -> Unit = {},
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
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val zone = remember { ZoneId.systemDefault() }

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
    var showAddPresetSheet by remember { mutableStateOf(false) }

    val anyChildPickerOpen = showDatePicker || showStartTimePicker || showEndTimePicker ||
        showDayTypePicker || showPresetTimePicker || showAddPresetSheet
    LaunchedEffect(anyChildPickerOpen) {
        onChildPickerVisibleChange(anyChildPickerOpen)
    }

    var hasSelectedPreset by remember { mutableStateOf(false) }
    var hasPickedTime by remember { mutableStateOf(false) }
    val hasChosenTime = hasSelectedPreset || hasPickedTime
    val canSaveShift = hasChosenTime

    val availablePresets = remember(savedPresets) {
        savedPresets.map { it.copy(label = ShiftlyFormatters.sanitizePresetLabel(it.label)) }
    }
    val matchedPreset = remember(availablePresets, startHour, startMinute, endHour, endMinute) {
        availablePresets.firstOrNull {
            it.startHour24 == startHour &&
                it.startMinute == startMinute &&
                it.endHour24 == endHour &&
                it.endMinute == endMinute
        }
    }
    val displayedMatchedPreset = if (hasChosenTime) matchedPreset else null

    val startLocal = remember(startHour, startMinute) { LocalTime.of(startHour, startMinute) }
    val endLocal = remember(endHour, endMinute) { LocalTime.of(endHour, endMinute) }

    val computedShiftPreview = remember(
        selectedDate,
        startHour,
        startMinute,
        endHour,
        endMinute,
        hourlyRate,
        selectedDayType,
        zone
    ) {
        val startDateTime = selectedDate.atTime(LocalTime.of(startHour, startMinute))
        var endDateTime = selectedDate.atTime(LocalTime.of(endHour, endMinute))
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }
        val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
        val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()
        val totalMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(0L)
        val wageDetails = WageCalculator.calculateTotalEarned(
            startMillis = startMillis,
            endMillis = endMillis,
            hourlyRate = hourlyRate,
            dayTypeStr = selectedDayType.name
        )
        totalMinutes to wageDetails
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 528.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Date",
                value = selectedDate.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconVector = PhosphorIcons.CalendarToday,
                leadingIconTint = colors.textPrimary,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Shift time",
                value = when {
                    displayedMatchedPreset != null -> displayedMatchedPreset.label
                    hasChosenTime -> "${startLocal.format(timeFormatter)} to ${endLocal.format(timeFormatter)}"
                    else -> "Pick time"
                },
                valueColor = if (hasChosenTime) colors.textPrimary else colors.textSecondary,
                onClick = { showPresetTimePicker = true },
                leadingIconVector = PhosphorIcons.Schedule,
                leadingIconTint = colors.textPrimary,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Saved presets & + Save preset moved directly onto the Shift quick-add tab
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved presets",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                TextButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showAddPresetSheet = true
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                ) {
                    Text(
                        text = "+ Save preset",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.azureAccent
                    )
                }
            }

            if (availablePresets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.inputSurface)
                        .shiftlyPressClickable(role = Role.Button) { showAddPresetSheet = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "No saved shift times yet — tap to add one",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    availablePresets.forEach { preset ->
                        val isSelected = displayedMatchedPreset?.id == preset.id
                        Row(
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) colors.navActivePillFill else colors.inputSurface
                                )
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    startHour = preset.startHour24
                                    startMinute = preset.startMinute
                                    endHour = preset.endHour24
                                    endMinute = preset.endMinute
                                    hasSelectedPreset = true
                                }
                                .padding(start = 12.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                maxLines = 1
                            )
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDeletePreset(preset.id)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.Close,
                                    contentDescription = "Delete preset",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val shiftDurationLabel = remember(computedShiftPreview.first) {
            ShiftlyFormatters.formatHours(computedShiftPreview.first / 60.0, compact = true)
        }
        val cleanDayTypeLabel = remember(selectedDayType) {
            "${selectedDayType.label} (${selectedDayType.multiplierLabel})"
        }

        ShiftlyBoldSelectorField(
            label = "Day type",
            value = cleanDayTypeLabel,
            onClick = { showDayTypePicker = true },
            showChevron = true,
            centerContent = false,
            modifier = Modifier.fillMaxWidth()
        )

        ShiftlyBoldTextField(
            label = "Shift note",
            value = shiftNote,
            onValueChange = { shiftNote = it },
            placeholder = "Optional note",
            modifier = Modifier.fillMaxWidth()
        )

        if (hasChosenTime) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .oledFlatSurface(
                        shape = RoundedCornerShape(14.dp),
                        backgroundColor = colors.card,
                        borderColor = Color.Transparent
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$shiftDurationLabel estimated",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textSecondaryStrong
                )
                Text(
                    text = formatHomeCurrency(currencySymbol, computedShiftPreview.second.totalEarned),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.mintTextOnSurface
                )
            }
        } else {
            Text(
                text = "Pick a shift time to preview hours and pay",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp
                ),
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
        ShiftlyBlueSaveButton(
            text = "Save shift",
            enabled = canSaveShift,
            onClick = {
                if (canSaveShift) {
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
            }
        )
        }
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

    if (showStartTimePicker) {
        ShiftlyTimePickerDialog(
            initialHour = startHour,
            initialMinute = startMinute,
            title = "Start time",
            onDismiss = { showStartTimePicker = false },
            onConfirm = { h, m ->
                startHour = h
                startMinute = m
                hasPickedTime = true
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
                hasPickedTime = true
                showEndTimePicker = false
            }
        )
    }

    if (showDayTypePicker) {
        QuickAddDayTypePickerSheet(
            selectedDayType = selectedDayType,
            hourlyRate = hourlyRate,
            currencySymbol = currencySymbol,
            shiftDate = selectedDate,
            startHour = startHour,
            startMinute = startMinute,
            endHour = endHour,
            endMinute = endMinute,
            hasChosenTime = hasChosenTime,
            onSelect = { selectedDayType = it },
            onDismiss = { showDayTypePicker = false }
        )
    }

    if (showPresetTimePicker) {
        QuickShiftTimeSheet(
            startHour = startHour,
            startMinute = startMinute,
            endHour = endHour,
            endMinute = endMinute,
            onPickManualStart = {
                showPresetTimePicker = false
                showStartTimePicker = true
            },
            onPickManualEnd = {
                showPresetTimePicker = false
                showEndTimePicker = true
            },
            onApplyManual = {
                hasPickedTime = true
                showPresetTimePicker = false
            },
            onDismiss = { showPresetTimePicker = false }
        )
    }

    if (showAddPresetSheet) {
        AddScheduledTimeBottomSheet(
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            onDismiss = { showAddPresetSheet = false },
            onConfirm = { sH, sM, eH, eM ->
                onSavePreset(sH, sM, eH, eM)
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                hasSelectedPreset = true
                showAddPresetSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickShiftTimeSheet(
    startHour: Int,
    startMinute: Int,
    endHour: Int,
    endMinute: Int,
    onPickManualStart: () -> Unit,
    onPickManualEnd: () -> Unit,
    onApplyManual: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = QuickActionSheetShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.dragHandle)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Shift time",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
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
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "Manual time",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShiftlyBoldSelectorField(
                        label = "Start",
                        value = LocalTime.of(startHour, startMinute).format(timeFormatter),
                        onClick = onPickManualStart,
                        isTabular = true,
                        showChevron = false,
                        centerContent = true,
                        modifier = Modifier.weight(1f)
                    )
                    ShiftlyBoldSelectorField(
                        label = "End",
                        value = LocalTime.of(endHour, endMinute).format(timeFormatter),
                        onClick = onPickManualEnd,
                        isTabular = true,
                        showChevron = false,
                        centerContent = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                ShiftlyBlueSaveButton(
                    text = "Use manual time",
                    onClick = onApplyManual
                )
            }
        }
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
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val monthDayFormatter = remember { DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH) }

    val activeLoans = remember(allLoans, today) {
        allLoans.toHomeActiveLoanItems(today, monthDayFormatter)
    }

    if (activeLoans.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 528.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(1.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No active loans",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textSecondary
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
            mutableStateOf<Long?>(activeLoans.firstOrNull()?.id)
        }
        val selectedLoan = remember(activeLoans, selectedLoanId) {
            selectedLoanId?.let { id -> activeLoans.firstOrNull { it.id == id } } ?: activeLoans.firstOrNull()
        }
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
        var enteredLoanAmount by remember { mutableStateOf(0.0) }
        var showLoanPicker by remember { mutableStateOf(false) }
        var showWalletPicker by remember { mutableStateOf(false) }

        LaunchedEffect(showLoanPicker, showWalletPicker) {
            onChildPickerVisibleChange(showLoanPicker || showWalletPicker)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 528.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Log loan payment",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 15.sp
                    ),
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                selectedLoan?.let { loanItem ->
                    val isOverdue = loanItem.dueStatus == LoanDueStatus.OVERDUE
                    val cleanDueLabel = loanItem.nextDueDateLabel.replaceFirst("Starts ", "Due ")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .oledFlatSurface(
                                shape = RoundedCornerShape(14.dp),
                                backgroundColor = colors.inputSurface,
                                borderColor = Color.Transparent
                            )
                            .then(
                                if (activeLoans.size > 1) {
                                    Modifier.shiftlyPressClickable(role = Role.Button) { showLoanPicker = true }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = loanItem.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (activeLoans.size > 1) {
                                    Icon(
                                        imageVector = PhosphorIcons.ArrowDown,
                                        contentDescription = "Switch loan",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Remaining ${formatHomeCurrency(currencySymbol, loanItem.remainingBalance)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = cleanDueLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isOverdue) colors.coralBright else colors.textSecondaryStrong
                        )
                    }
                }

                ShiftlyBoldSelectorField(
                    label = "Wallet",
                    value = selectedWalletOption?.displayName ?: selectedWalletKey,
                    subtitle = selectedWalletOption?.let { formatHomeCurrency(currencySymbol, it.balance) },
                    subtitleColor = if ((selectedWalletOption?.balance ?: 0.0) <= 0.0) colors.textMuted else colors.textSecondary,
                    onClick = { showWalletPicker = true },
                    isTabular = true,
                    showChevron = true,
                    centerContent = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HomeLoanPaymentFormContent(
                loan = selectedLoan,
                currencySymbol = currencySymbol,
                showLoanHeader = false,
                submitLabel = "Log payment",
                minHeight = 332.dp,
                onAmountChange = { enteredLoanAmount = it },
                onSave = { amountPaid, datePaidMillis ->
                    val targetLoan = selectedLoan ?: return@HomeLoanPaymentFormContent
                    scope.launch {
                        val saved = repository.recordLoanPayment(
                            loanId = targetLoan.id,
                            amountPaid = amountPaid,
                            datePaidMillis = datePaidMillis,
                            walletName = selectedWalletOption?.key ?: selectedWalletKey
                        )
                        if (saved) {
                            onPaid(targetLoan.id, targetLoan.name, amountPaid)
                        }
                    }
                }
            )
        }

        if (showWalletPicker) {
            QuickAddWalletPickerSheet(
                wallets = walletOptions,
                selectedWalletKey = selectedWalletOption?.key ?: selectedWalletKey,
                currencySymbol = currencySymbol,
                enteredAmount = enteredLoanAmount,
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

        if (showLoanPicker) {
            SelectLoanGridBottomSheet(
                loans = activeLoans,
                currencySymbol = currencySymbol,
                selectedLoanId = selectedLoan?.id,
                onSelect = { loan ->
                    selectedLoanId = loan.id
                    showLoanPicker = false
                },
                onDismiss = { showLoanPicker = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectLoanGridBottomSheet(
    loans: List<HomeActiveLoanItem>,
    currencySymbol: String,
    selectedLoanId: Long?,
    onSelect: (HomeActiveLoanItem) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = QuickActionSheetShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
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
                            .background(colors.dragHandle)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select loan",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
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
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    loans.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { loan ->
                                val isSelected = loan.id == selectedLoanId
                                val cardInteraction = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 68.dp)
                                        .oledFlatSurface(
                                            shape = RoundedCornerShape(14.dp),
                                            backgroundColor = if (isSelected) colors.navActivePillFill else colors.inputSurface,
                                            borderColor = Color.Transparent
                                        )
                                        .shiftlyPressEffect(cardInteraction)
                                        .clickable(
                                            interactionSource = cardInteraction,
                                            indication = null,
                                            role = Role.Button
                                        ) {
                                            haptics.lightTick()
                                            onSelect(loan)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = loan.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ),
                                            color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = formatHomeCurrency(currencySymbol, loan.remainingBalance),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = DmSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp
                                            ).tabular(),
                                            color = colors.textMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

data class QuickAddWalletOption(
    val key: String,
    val displayName: String,
    val balance: Double,
    val isCard: Boolean = false,
    val last4: String = "",
    val cardAccentColor: Color? = null,
    val cardStyle: BankCardStyleSpec? = null
)

@Composable
internal fun rememberQuickAddWalletOptions(repository: ShiftlyRepository): List<QuickAddWalletOption> {
    val allLoans by repository.allInstallmentLoans.collectAsStateWithLifecycle(initialValue = emptyList())
    val allWallets by repository.allWallets.collectAsStateWithLifecycle(initialValue = emptyList())
    val allBankCards by repository.allBankCards.collectAsStateWithLifecycle(initialValue = emptyList())
    val allExpenses by repository.allExpenses.collectAsStateWithLifecycle(initialValue = emptyList())
    val allTransfers by repository.allWalletTransfers.collectAsStateWithLifecycle(initialValue = emptyList())

    return remember(allWallets, allBankCards, allExpenses, allLoans, allTransfers) {
        val allPayments = allLoans.flatMap { it.payments }
        fun netBalanceFor(key: String, startingBalance: Double): Double {
            val expOut = allExpenses.filter { it.walletName.equals(key, ignoreCase = true) }.sumOf { it.amount.coerceAtLeast(0.0) }
            val loanOut = allPayments.filter { it.walletName.equals(key, ignoreCase = true) }.sumOf { it.amountPaid.coerceAtLeast(0.0) }
            val txIn = allTransfers.filter { it.toWallet.equals(key, ignoreCase = true) }.sumOf { it.amount.coerceAtLeast(0.0) }
            val txOut = allTransfers.filter { it.fromWallet.equals(key, ignoreCase = true) }.sumOf { it.amount.coerceAtLeast(0.0) }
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
                    balance = netBalanceFor(fallbackName, 0.0),
                    isCard = false
                )
            )
            usedKeys.add(fallbackName.lowercase(Locale.ROOT))
        } else {
            allWallets.forEach { w ->
                val cleanName = w.name.trim().ifBlank { "Cash In Hand" }
                list.add(
                    QuickAddWalletOption(
                        key = cleanName,
                        displayName = cleanName,
                        balance = netBalanceFor(cleanName, w.initialBalance),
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
                "$baseName ••$last4"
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
}

private fun walletIconFor(option: QuickAddWalletOption): ImageVector {
    if (option.isCard) return PhosphorIcons.CreditCard
    val n = option.displayName.lowercase(Locale.ROOT)
    return when {
        "cash" in n -> PhosphorIcons.Payments
        "gcash" in n || "maya" in n || "pay" in n || "wallet" in n -> PhosphorIcons.Smartphone
        "bank" in n || "bdo" in n || "bpi" in n || "union" in n || "metro" in n -> PhosphorIcons.AccountBalance
        else -> PhosphorIcons.AccountBalanceWallet
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickAddWalletPickerSheet(
    wallets: List<QuickAddWalletOption>,
    selectedWalletKey: String,
    currencySymbol: String,
    enteredAmount: Double,
    onSelect: (QuickAddWalletOption) -> Unit,
    onAddWallet: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.dragHandle)
                    )
                }

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select wallet",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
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
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    wallets.forEach { option ->
                        val isSelected = option.key.equals(selectedWalletKey, ignoreCase = true)
                        val isZeroOrNegative = option.balance <= 0.0
                        val isShortForAmount = enteredAmount > 0.0 && option.balance < enteredAmount - 0.004
                        val lowBalanceNote = when {
                            isZeroOrNegative -> "No balance"
                            isShortForAmount -> "Low balance"
                            else -> null
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    color = if (isSelected) colors.azureAccent.copy(alpha = 0.14f) else colors.inputSurface,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.lightTick()
                                    onSelect(option)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .semantics(mergeDescendants = true) {
                                    selected = isSelected
                                    contentDescription = option.displayName
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (option.isCard && option.cardStyle != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 38.dp, height = 26.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(option.cardStyle.resolvedBrush()),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CardFinishOverlay(
                                            finish = option.cardStyle.cardFinish,
                                            useDarkText = option.cardStyle.useDarkText()
                                        )
                                    }
                                } else if (option.isCard && option.cardAccentColor != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(option.cardAccentColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(option.cardAccentColor)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) colors.azureAccent.copy(alpha = 0.22f)
                                                else colors.cardElevated
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = walletIconFor(option),
                                            contentDescription = null,
                                            tint = if (isSelected) colors.azureAccent else colors.textSecondaryStrong,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = option.displayName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (option.isCard && option.last4.isNotEmpty()) {
                                            Text(
                                                text = "•••• ${option.last4}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = DmSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.sp
                                                ).tabular(),
                                                color = colors.textMuted,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (lowBalanceNote != null) {
                                        Text(
                                            text = lowBalanceNote,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = DmSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp
                                            ),
                                            color = if (isShortForAmount) colors.iosOrange else colors.textMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = formatHomeCurrency(currencySymbol, option.balance),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = when {
                                        isSelected -> colors.azureAccent
                                        isShortForAmount -> colors.iosOrange
                                        isZeroOrNegative -> colors.textMuted
                                        else -> colors.textPrimary
                                    },
                                    maxLines = 1
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = PhosphorIcons.Check,
                                        contentDescription = "Selected",
                                        tint = colors.azureAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact "+ Add wallet" row at bottom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.card, RoundedCornerShape(14.dp))
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            onAddWallet()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Add,
                        contentDescription = null,
                        tint = colors.azureAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add wallet",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAddDayTypePickerSheet(
    selectedDayType: DayType,
    hourlyRate: Double,
    currencySymbol: String,
    shiftDate: LocalDate,
    startHour: Int,
    startMinute: Int,
    endHour: Int,
    endMinute: Int,
    hasChosenTime: Boolean,
    onSelect: (DayType) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val zone = remember { ZoneId.systemDefault() }
    val hasRate = hourlyRate.isFinite() && hourlyRate > 0.0

    val timeBoundsMillis = remember(shiftDate, startHour, startMinute, endHour, endMinute, zone) {
        val startDt = shiftDate.atTime(LocalTime.of(startHour, startMinute))
        var endDt = shiftDate.atTime(LocalTime.of(endHour, endMinute))
        if (!endDt.isAfter(startDt)) {
            endDt = endDt.plusDays(1)
        }
        startDt.atZone(zone).toInstant().toEpochMilli() to endDt.atZone(zone).toInstant().toEpochMilli()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.dragHandle)
                    )
                }

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Day type",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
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
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayType.orderedForSelection.forEach { option ->
                        val isSelected = option == selectedDayType
                        val multiplier = option.baseMultiplier
                        val badgeTint = when {
                            multiplier >= 2.5 -> colors.nightDiffPurple
                            multiplier >= 2.0 -> colors.iosOrange
                            multiplier > 1.0 -> colors.azureAccent
                            else -> colors.textSecondary
                        }
                        val badgeBg = when {
                            multiplier > 1.0 -> badgeTint.copy(alpha = if (isSelected) 0.22f else 0.14f)
                            isSelected -> colors.azureAccent.copy(alpha = 0.16f)
                            else -> colors.cardElevated
                        }

                        val rateSubtitle = remember(option, hourlyRate, hasRate, hasChosenTime, timeBoundsMillis, currencySymbol) {
                            if (!hasRate) {
                                null
                            } else {
                                val effectiveHourly = hourlyRate * multiplier
                                val hourlyStr = "${formatHomeCurrency(currencySymbol, effectiveHourly)}/hr"
                                if (hasChosenTime) {
                                    val wage = WageCalculator.calculateTotalEarned(
                                        startMillis = timeBoundsMillis.first,
                                        endMillis = timeBoundsMillis.second,
                                        hourlyRate = hourlyRate,
                                        dayTypeStr = option.name
                                    )
                                    "$hourlyStr · Est. ${formatHomeCurrency(currencySymbol, wage.totalEarned)}"
                                } else {
                                    hourlyStr
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    color = if (isSelected) colors.azureAccent.copy(alpha = 0.14f) else colors.inputSurface,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.lightTick()
                                    onSelect(option)
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .semantics(mergeDescendants = true) {
                                    selected = isSelected
                                    contentDescription = option.label
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!rateSubtitle.isNullOrBlank()) {
                                    Text(
                                        text = rateSubtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = DmSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        ).tabular(),
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(badgeBg, CircleShape)
                                        .padding(horizontal = 9.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option.multiplierLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = DmSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ).tabular(),
                                        color = if (isSelected && multiplier == 1.0) colors.azureAccent else badgeTint,
                                        maxLines = 1
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = PhosphorIcons.Check,
                                        contentDescription = "Selected",
                                        tint = colors.azureAccent,
                                        modifier = Modifier.size(18.dp)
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

val FloatingGlassNavBarHeight = 84.dp
private val NavActiveItemShape = RoundedCornerShape(14.dp)

/**
 * Full-width docked bottom navigation bar with subtle top divider:
 * 5 even slots (Home, Tools, center dark circular +, Activity, Profile).
 * Active tab sits inside a soft neutral rounded rectangle pill with filled/bold icon and bold label.
 */
@Composable
fun FloatingPillBottomBar(
    items: List<Screen>,
    isSelected: (Screen) -> Boolean,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    isFabActive: Boolean = false,
    onItemBoundsChanged: (Screen, Rect) -> Unit = { _, _ -> },
    onFabBoundsChanged: (Rect) -> Unit = {},
    onFabClick: () -> Unit = {}
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val splitIndex = (items.size / 2).coerceAtLeast(1)
    val leftItems = remember(items, splitIndex) { items.take(splitIndex) }
    val rightItems = remember(items, splitIndex) { items.drop(splitIndex) }

    val fabInteraction = remember { MutableInteractionSource() }
    val fabPressed by fabInteraction.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (!reduceMotion && fabPressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 620f
        ),
        label = "centerFabScale"
    )
    val fabRotation by animateFloatAsState(
        targetValue = if (isFabActive) 45f else 0f,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = 0)
        } else {
            spring(
                dampingRatio = 0.72f,
                stiffness = 520f
            )
        },
        label = "centerFabRotate"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.card,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle hairline top divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.border.copy(alpha = if (colors.isDark) 0.7f else 0.65f))
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .height(FloatingGlassNavBarHeight)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .selectableGroup(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leftItems.forEach { screen ->
                        val onClick = remember(screen, onSelect) { { onSelect(screen) } }
                        BottomNavItemSlot(
                            screen = screen,
                            selected = isSelected(screen),
                            onClick = onClick,
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { onItemBoundsChanged(screen, it.boundsInRoot()) }
                        )
                    }

                    // Center solid circular Quick Add (+) button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .onGloballyPositioned { onFabBoundsChanged(it.boundsInRoot()) }
                                .graphicsLayer {
                                    scaleX = fabScale
                                    scaleY = fabScale
                                }
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF0B1F4D),
                                            Color(0xFF1D4ED8)
                                        )
                                    ),
                                    shape = CircleShape
                                )
                                .clickable(
                                    interactionSource = fabInteraction,
                                    indication = null,
                                    role = Role.Button
                                ) {
                                    haptics.lightTick()
                                    onFabClick()
                                }
                                .semantics(mergeDescendants = true) {
                                    contentDescription = if (isFabActive) "Close quick actions" else "Open quick actions"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            ShiftlyAnimatedIcon(
                                imageVector = PhosphorIcons.Add,
                                contentDescription = null,
                                tint = Color.White,
                                animateOnMount = false,
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer { rotationZ = fabRotation }
                            )
                        }
                    }

                    rightItems.forEach { screen ->
                        val onClick = remember(screen, onSelect) { { onSelect(screen) } }
                        BottomNavItemSlot(
                            screen = screen,
                            selected = isSelected(screen),
                            onClick = onClick,
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { onItemBoundsChanged(screen, it.boundsInRoot()) }
                        )
                    }
                }
            }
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
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val slotScale by animateFloatAsState(
        targetValue = if (!reduceMotion && pressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 620f
        ),
        label = "navItemSlotScale"
    )
    val animDuration = if (reduceMotion) 0 else ShiftlyMotion.TAB_SWITCH_DURATION_MS
    val itemTint by animateColorAsState(
        targetValue = if (selected) colors.textPrimary else colors.textSecondary,
        animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
        label = "navItemContentTint"
    )
    val activePillFill = if (colors.isDark) colors.inputSurface else Color(0xFFEBEFF5)
    val containerColor by animateColorAsState(
        targetValue = if (selected) activePillFill else Color.Transparent,
        animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
        label = "navItemContainerColor"
    )
    val displayIcon = if (selected) screen.activeIcon else screen.icon

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 4.dp)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = slotScale
                scaleY = slotScale
            }
            .clip(NavActiveItemShape)
            .background(containerColor, NavActiveItemShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab
            ) {
                haptics.lightTick()
                onClick()
            }
            .semantics(mergeDescendants = true) {
                this.selected = selected
                contentDescription = screen.navLabel
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = displayIcon,
                contentDescription = null,
                tint = itemTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = screen.navLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSansFontFamily,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 0.1.sp
                ),
                color = itemTint,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 120, name = "Docked 5-Slot Bottom Bar")
@Composable
private fun FloatingPillBottomBarPreview() {
    ShiftlyTheme {
        val colors = ShiftlyColors.current
        Box(
            modifier = Modifier
                .background(colors.background)
                .padding(top = 16.dp)
        ) {
            FloatingPillBottomBar(
                items = Screen.bottomNavItems,
                isSelected = { it == Screen.Home },
                onSelect = {}
            )
        }
    }
}

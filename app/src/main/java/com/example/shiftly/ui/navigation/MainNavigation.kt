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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.text.style.TextAlign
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
import com.example.shiftly.data.local.monthlyPay
import com.example.shiftly.data.local.nextDueDate
import com.example.shiftly.data.local.paidMonthsClamped
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyBlueGradientBackground
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyOptionPickerBottomSheet
import com.example.shiftly.ui.components.icons.QuickExpenseIcon
import com.example.shiftly.ui.components.icons.QuickLoanIcon
import com.example.shiftly.ui.components.icons.QuickShiftIcon
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.HomeActiveLoanItem
import com.example.shiftly.ui.screens.HomeLoanPaymentFormContent
import com.example.shiftly.ui.screens.HomeScreen
import com.example.shiftly.ui.screens.OledCanvasBlack
import com.example.shiftly.ui.screens.OledFlatSurface
import com.example.shiftly.ui.screens.OledFlatSurfaceElevated
import com.example.shiftly.ui.screens.OledHairlineBorder
import com.example.shiftly.ui.screens.OledInputGray
import com.example.shiftly.ui.screens.OledInputGrayBorder
import com.example.shiftly.ui.screens.OledPureWhite
import com.example.shiftly.ui.screens.OledSecondaryFlat
import com.example.shiftly.ui.screens.OledSecondaryGlass
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.ShiftlyRedCloseButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.smokedDarkGlass
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.screens.FirstLaunchFlowScreen
import com.example.shiftly.ui.screens.ToolsScreen
import com.example.shiftly.ui.screens.duties.DutiesScreen
import com.example.shiftly.ui.screens.duties.DutiesViewModel
import com.example.shiftly.ui.screens.duties.EstimatedPayBreakdownCard
import com.example.shiftly.ui.screens.duties.ScheduledTimePickerBottomSheet
import com.example.shiftly.utils.WageCalculator
import com.example.shiftly.ui.screens.expense.CategoryPromptSheet
import com.example.shiftly.ui.screens.expense.ExpenseScreen
import com.example.shiftly.ui.screens.expense.ExpenseViewModel
import com.example.shiftly.ui.screens.expense.categoryMaterialIcon
import com.example.shiftly.ui.screens.loans.AddEditInstallmentLoanSheet
import com.example.shiftly.ui.screens.profile.ProfileScreen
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
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.workers.ShiftlyDailyWorker
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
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
        icon = Icons.Rounded.ReceiptLong
    ),
    SHIFT(
        label = "Shift",
        icon = Icons.Rounded.Schedule
    ),
    LOAN(
        label = "Loan",
        icon = Icons.Rounded.AccountBalanceWallet
    )
}

@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val repository = remember { ShiftlyRepository.getInstance(context) }
    val hasCompletedOnboarding by repository.hasCompletedOnboarding
        .collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()
    var pendingSpotlightTutorial by rememberSaveable { mutableStateOf(false) }

    ShiftlyTheme {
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
                            repository.updateUserName("Shiftly")
                            repository.changeCurrency("₱", null)
                            repository.updateDefaultHourlyRate(setup.hourlyRate)
                            repository.updateMonthlyBudget(0.0)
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
                            repository.updateNotificationPreferences(
                                notificationsEnabled = setup.notificationsEnabled,
                                billReminderEnabled = setup.notificationsEnabled,
                                shiftReminderEnabled = setup.notificationsEnabled,
                                savingsReminderEnabled = setup.notificationsEnabled
                            )
                        }
                    },
                    onFlowCompleted = {
                        pendingSpotlightTutorial = true
                        scope.launch {
                            repository.setHasSeenAppTutorial(false)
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
                        scope.launch {
                            repository.setHasSeenAppTutorial(true)
                        }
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
        currentRoute == Screen.SplitBill.route

    var isQuickActionSheetOpen by remember { mutableStateOf(false) }
    var selectedQuickTab by remember { mutableStateOf(QuickActionTab.EXPENSE) }
    var showAddLoanSheet by remember { mutableStateOf(false) }

    var homeNavBounds by remember { mutableStateOf(Rect.Zero) }
    var toolsNavBounds by remember { mutableStateOf(Rect.Zero) }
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
    val onNavigateToProfile = remember(navigateToTab) { { navigateToTab(Screen.Profile) } }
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
                            onItemBoundsChanged = { screen, bounds ->
                                when (screen) {
                                    Screen.Home -> homeNavBounds = bounds
                                    Screen.Tools -> toolsNavBounds = bounds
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
                        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
                            HomeScreen(
                                repository = repository,
                                onNavigateToDuties = onNavigateToDuties,
                                onNavigateToExpense = onNavigateToExpense,
                                onNavigateToSplitBill = onNavigateToSplitBill,
                                onNavigateToProfile = onNavigateToProfile,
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
                    composable(Screen.Profile.route) {
                        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
                            ProfileScreen(
                                repository = repository,
                                onShowMessage = showMessage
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

private val QuickReceiptThumbShape = RoundedCornerShape(14.dp)
private val QuickLoanCardShape = RoundedCornerShape(16.dp)
private val QuickActionSheetShape = SmokedSheetTopShape

// Saturated electric-royal blue palette for the floating Quick Add (+) FAB
private val SaturatedBlueFabTop = Color(0xFF3B82F6)
private val SaturatedBlueFabBottom = Color(0xFF1D4ED8)
private val SaturatedBlueFabGlow = Color(0xFF2563EB)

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
                .smokedGlassSheet(shape = QuickActionSheetShape)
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
                                onSave = { title, amount, category, date, timestampMillis, receiptPath ->
                                    expenseViewModel.addExpense(
                                        title = title,
                                        amount = amount,
                                        category = category,
                                        date = date,
                                        receiptImagePath = receiptPath,
                                        createdAtMillis = timestampMillis
                                    )
                                    onDismiss()
                                    onShowMessage("Expense saved")
                                }
                            )
                        }

                        QuickActionTab.SHIFT -> {
                            QuickShiftFormContent(
                                defaultDate = dutiesState.selectedDutyDate,
                                hourlyRate = dutiesState.defaultHourlyRate,
                                currencySymbol = dutiesState.currencySymbol,
                                savedPresets = dutiesState.shiftTimePresets,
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
    onSave: (title: String, amount: Double, category: String, date: LocalDate, timestampMillis: Long, receiptPath: String?) -> Unit
) {
    val context = LocalContext.current
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val zone = remember { ZoneId.systemDefault() }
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
    var selectedTime by remember { mutableStateOf(LocalTime.now()) }
    var savedReceiptPath by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isProcessingCameraPhoto by remember { mutableStateOf(false) }

    var showCategoryPrompt by remember { mutableStateOf(false) }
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

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull() ?: 0.0 }
    val canSubmit = description.trim().length >= 3 &&
        parsedAmount.isFinite() &&
        parsedAmount > 0.0 &&
        !isProcessingCameraPhoto

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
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
                isTabular = true,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Category",
                value = selectedCategory,
                onClick = { showCategoryPrompt = true },
                leadingIconVector = categoryMaterialIcon(selectedCategory),
                leadingIconTint = OledPureWhite,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Date",
                value = selectedDate.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconVector = Icons.Rounded.CalendarToday,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Time",
                value = selectedTime.format(timeFormatter),
                onClick = { showTimePicker = true },
                leadingIconVector = Icons.Rounded.AccessTime,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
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
                        .oledFlatSurface(
                            shape = QuickLoanCardShape,
                            backgroundColor = OledInputGray,
                            borderColor = OledInputGrayBorder
                        )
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
                        Icon(
                            imageVector = Icons.Rounded.Close,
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
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessingCameraPhoto,
                        interactionSource = galleryInteraction,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, OledInputGrayBorder),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OledInputGray,
                            contentColor = OledPureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .shiftlyPressEffect(galleryInteraction)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = OledPureWhite,
                            modifier = Modifier.size(18.dp)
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
                        border = BorderStroke(1.dp, OledInputGrayBorder),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OledInputGray,
                            contentColor = OledPureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .shiftlyPressEffect(cameraInteraction)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            tint = OledPureWhite,
                            modifier = Modifier.size(18.dp)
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

        ShiftlyBoldTextField(
            label = "Description",
            value = description,
            onValueChange = { description = it },
            placeholder = "What your expenses for?",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        ShiftlyBlueSaveButton(
            text = "Save",
            enabled = canSubmit,
            onClick = {
                if (canSubmit) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val timestampMillis = ZonedDateTime.of(selectedDate, selectedTime, zone)
                        .toInstant()
                        .toEpochMilli()
                    onSave(description.trim(), parsedAmount, selectedCategory, selectedDate, timestampMillis, savedReceiptPath)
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

    if (showTimePicker) {
        QuickTimePickerDialog(
            title = "Time",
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

    var hasSelectedPreset by remember { mutableStateOf(false) }
    var hasPickedTime by remember { mutableStateOf(false) }
    var hasPickedDate by remember { mutableStateOf(false) }
    val canSaveShift = hasSelectedPreset || (hasPickedTime && hasPickedDate)

    val availablePresets = remember(savedPresets) {
        savedPresets.map { it.copy(label = sanitizePresetLabel(it.label)) }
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
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShiftlyBoldTextField(
            label = "Shift Note",
            value = shiftNote,
            onValueChange = { shiftNote = it },
            placeholder = "Optional note"
        )

        if (availablePresets.isNotEmpty()) {
            ShiftlyBoldSelectorField(
                label = "Scheduled Time",
                value = matchedPreset?.label ?: "Select scheduled time",
                valueColor = if (matchedPreset != null) OledPureWhite else OledSecondaryFlat,
                onClick = { showPresetTimePicker = true },
                leadingIconVector = Icons.Rounded.Schedule,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "SCHEDULED TIME",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = OledSecondaryGlass,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                        .heightIn(min = 52.dp)
                        .oledFlatSurface(
                            shape = QuickLoanCardShape,
                            backgroundColor = OledInputGray,
                            borderColor = OledInputGrayBorder
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val addPresetInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showAddPresetSheet = true
                        },
                        interactionSource = addPresetInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OledFlatSurfaceElevated,
                            contentColor = OledPureWhite
                        ),
                        border = BorderStroke(1.dp, OledHairlineBorder),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .shiftlyPressEffect(addPresetInteraction)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = OledPureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Scheduled Time",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Start Time",
                value = startLocal.format(timeFormatter),
                onClick = { showStartTimePicker = true },
                leadingIconVector = Icons.Rounded.AccessTime,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
            ShiftlyBoldSelectorField(
                label = if (endsNextDay) "End Time (+1 day)" else "End Time",
                value = endLocal.format(timeFormatter),
                onClick = { showEndTimePicker = true },
                labelColor = if (endsNextDay) OledPureWhite else OledSecondaryGlass,
                leadingIconVector = Icons.Rounded.AccessTime,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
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
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
            ShiftlyBoldSelectorField(
                label = "Date",
                value = selectedDate.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconVector = Icons.Rounded.CalendarToday,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
        }

        EstimatedPayBreakdownCard(
            totalMinutes = computedShiftPreview.first,
            currencySymbol = currencySymbol,
            wageDetails = computedShiftPreview.second
        )

        ShiftlyBlueSaveButton(
            text = "Save",
            enabled = canSaveShift,
            onClick = {
                if (canSaveShift) {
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
            }
        )
    }

    if (showDatePicker) {
        QuickDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                selectedDate = picked
                hasPickedDate = true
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
                hasPickedTime = true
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
                hasPickedTime = true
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
        ScheduledTimePickerBottomSheet(
            presets = availablePresets,
            selectedPreset = matchedPreset,
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            onSelect = { preset ->
                startHour = preset.startHour24
                startMinute = preset.startMinute
                endHour = preset.endHour24
                endMinute = preset.endMinute
                hasSelectedPreset = true
            },
            onAddPreset = { sH, sM, eH, eM ->
                onSavePreset(sH, sM, eH, eM)
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                hasSelectedPreset = true
            },
            onDeletePreset = onDeletePreset,
            onDismiss = { showPresetTimePicker = false }
        )
    }

    if (showAddPresetSheet) {
        AddPresetTimeBottomSheet(
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            onDismiss = { showAddPresetSheet = false },
            onSave = { sH, sM, eH, eM ->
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
private fun AddPresetTimeBottomSheet(
    initialStartHour: Int,
    initialStartMinute: Int,
    initialEndHour: Int,
    initialEndMinute: Int,
    onDismiss: () -> Unit,
    onSave: (startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val locale = LocalConfiguration.current.locales[0]
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }

    var startHour by remember { mutableIntStateOf(initialStartHour) }
    var startMinute by remember { mutableIntStateOf(initialStartMinute) }
    var endHour by remember { mutableIntStateOf(initialEndHour) }
    var endMinute by remember { mutableIntStateOf(initialEndMinute) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val startLocal = remember(startHour, startMinute) { LocalTime.of(startHour, startMinute) }
    val endLocal = remember(endHour, endMinute) { LocalTime.of(endHour, endMinute) }
    val endsNextDay = !endLocal.isAfter(startLocal)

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
                .smokedGlassSheet(shape = QuickActionSheetShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Add Scheduled Time",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = OledPureWhite,
                    modifier = Modifier.semantics { heading() }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ShiftlyBoldSelectorField(
                        label = "Start Time",
                        value = startLocal.format(timeFormatter),
                        onClick = { showStartPicker = true },
                        leadingIconVector = Icons.Rounded.AccessTime,
                        leadingIconTint = OledPureWhite,
                        isTabular = true,
                        showChevron = false,
                        centerContent = true,
                        modifier = Modifier.weight(1f)
                    )
                    ShiftlyBoldSelectorField(
                        label = if (endsNextDay) "End Time (+1 day)" else "End Time",
                        value = endLocal.format(timeFormatter),
                        onClick = { showEndPicker = true },
                        labelColor = if (endsNextDay) OledPureWhite else OledSecondaryGlass,
                        leadingIconVector = Icons.Rounded.AccessTime,
                        leadingIconTint = OledPureWhite,
                        isTabular = true,
                        showChevron = false,
                        centerContent = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                ShiftlyBlueSaveButton(
                    text = "Save",
                    onClick = { onSave(startHour, startMinute, endHour, endMinute) }
                )
            }
        }
    }

    if (showStartPicker) {
        QuickTimePickerDialog(
            title = "Start Time",
            initialHour = startHour,
            initialMinute = startMinute,
            onDismiss = { showStartPicker = false },
            onConfirm = { h, m ->
                startHour = h
                startMinute = m
                showStartPicker = false
            }
        )
    }

    if (showEndPicker) {
        QuickTimePickerDialog(
            title = "End Time",
            initialHour = endHour,
            initialMinute = endMinute,
            onDismiss = { showEndPicker = false },
            onConfirm = { h, m ->
                endHour = h
                endMinute = m
                showEndPicker = false
            }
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
                val suggested = minOf(entry.loan.monthlyPay, remaining)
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
                    monthlyInstallment = entry.loan.monthlyPay,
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
                    .padding(horizontal = 16.dp, vertical = 18.dp),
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
                    leadingIconVector = Icons.Rounded.AccountBalanceWallet,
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
                        .padding(horizontal = 4.dp, vertical = 8.dp),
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
                    Text(
                        text = singleLoan.nextDueDateLabel.uppercase(Locale.ENGLISH),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isOverdue) com.example.shiftly.ui.screens.RoseAlert else OledSecondaryGlass
                    )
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
            SelectLoanGridBottomSheet(
                loans = activeLoans,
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
    selectedLoanId: Long?,
    onSelect: (HomeActiveLoanItem) -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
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
                .smokedGlassSheet(shape = QuickActionSheetShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Select Loan",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = OledPureWhite,
                    modifier = Modifier.semantics { heading() }
                )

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
                                        .defaultMinSize(minHeight = 60.dp)
                                        .oledFlatSurface(
                                            shape = RoundedCornerShape(14.dp),
                                            backgroundColor = if (isSelected) OledFlatSurfaceElevated else OledInputGray,
                                            borderColor = Color(0xFF2C2C35)
                                        )
                                        .shiftlyPressEffect(cardInteraction)
                                        .clickable(
                                            interactionSource = cardInteraction,
                                            indication = null,
                                            role = Role.Button
                                        ) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelect(loan)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = loan.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        ),
                                        color = OledPureWhite,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                ShiftlyRedCloseButton(
                    text = "Close",
                    onClick = onDismiss
                )
            }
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
    .oledFlatSurface(
        shape = FloatingGlassNavBarShape,
        backgroundColor = OledFlatSurface,
        borderColor = OledHairlineBorder
    )

private fun Modifier.saturatedBlueFab(): Modifier = this
    .shadow(
        elevation = 16.dp,
        shape = CircleShape,
        ambientColor = SaturatedBlueFabGlow.copy(alpha = 0.55f),
        spotColor = SaturatedBlueFabGlow.copy(alpha = 0.85f)
    )
    .clip(CircleShape)
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(SaturatedBlueFabTop, SaturatedBlueFabBottom)
        ),
        shape = CircleShape
    )
    .border(
        width = 1.25.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.08f)
            )
        ),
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
    onItemBoundsChanged: (Screen, Rect) -> Unit = { _, _ -> },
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
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { onItemBoundsChanged(screen, it.boundsInRoot()) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right Floating Saturated Blue 66dp + FAB with snappy 0.96x spring press bounce
        val fabInteraction = remember { MutableInteractionSource() }
        val fabPressed by fabInteraction.collectIsPressedAsState()
        val fabScale by animateFloatAsState(
            targetValue = if (fabPressed) 0.96f else 1f,
            animationSpec = spring(
                dampingRatio = 0.65f,
                stiffness = 550f
            ),
            label = "saturatedBlueFabScale"
        )
        val fabRotation by animateFloatAsState(
            targetValue = if (isFabActive) 45f else 0f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = 520f
            ),
            label = "saturatedBlueFabRotate"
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
                .saturatedBlueFab()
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
                tint = OledPureWhite,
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

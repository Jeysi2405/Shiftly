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
fun MainAppScreen(
    pendingDeepLinkRoute: String? = null,
    onConsumeDeepLinkRoute: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { ShiftlyRepository.getInstance(context) }
    val hasCompletedOnboarding by repository.hasCompletedOnboarding
        .collectAsStateWithLifecycle(initialValue = null)
    val themeMode by repository.themeMode
        .collectAsStateWithLifecycle(initialValue = AppThemeMode.DARK)
    val settingsSnapshot by repository.settingsSnapshot
        .collectAsStateWithLifecycle(initialValue = null)
    val hasAppPin by repository.hasCardVaultPin
        .collectAsStateWithLifecycle(initialValue = false)
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var pendingSpotlightTutorial by rememberSaveable { mutableStateOf(false) }
    var isAppUnlocked by rememberSaveable { mutableStateOf(false) }

    val appLockEnabled = settingsSnapshot?.appLockEnabled == true

    LaunchedEffect(appLockEnabled, hasAppPin) {
        if (!appLockEnabled) {
            isAppUnlocked = true
        }
    }

    DisposableEffect(lifecycleOwner, appLockEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && appLockEnabled) {
                isAppUnlocked = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ShiftlyTheme(themeMode = themeMode) {
        val colors = ShiftlyColors.current
        Box(modifier = Modifier.fillMaxSize()) {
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
                        },
                        pendingDeepLinkRoute = pendingDeepLinkRoute,
                        onConsumeDeepLinkRoute = onConsumeDeepLinkRoute
                    )
                }
            }

            if (hasCompletedOnboarding == true && appLockEnabled && !isAppUnlocked) {
                AppLockOverlay(
                    hasPin = hasAppPin,
                    onUnlocked = { isAppUnlocked = true },
                    onVerifyPin = { pin, onResult ->
                        scope.launch {
                            onResult(repository.verifyCardVaultPin(pin))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AppLockOverlay(
    hasPin: Boolean,
    onUnlocked: () -> Unit,
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val haptics = rememberShiftlyHaptics()
    val biometricsAvailable = remember(context) { canUseBiometrics(context) }
    var showPinSheet by remember { mutableStateOf(false) }

    val triggerBiometric: () -> Unit = {
        launchBiometricPrompt(
            context = context,
            title = "Unlock Shifty",
            subtitle = "Verify to access your finances",
            onSuccess = onUnlocked,
            onFallbackPin = {
                if (hasPin) showPinSheet = true
            }
        )
    }

    LaunchedEffect(biometricsAvailable, hasPin) {
        when {
            biometricsAvailable -> triggerBiometric()
            hasPin -> showPinSheet = true
            else -> onUnlocked()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Icon(
                imageVector = PhosphorIcons.Lock,
                contentDescription = null,
                tint = colors.azureAccent,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "Shifty is locked",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = colors.textPrimary
            )
            Text(
                text = "Verify your identity to continue.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 13.sp
                ),
                color = colors.textMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (biometricsAvailable) {
                ShiftlyBlueSaveButton(
                    text = "Unlock with biometrics",
                    onClick = {
                        haptics.lightTick()
                        triggerBiometric()
                    }
                )
            }
            if (hasPin) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(ShiftlyShapes.Button)
                        .background(colors.card, ShiftlyShapes.Button)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Button, ShiftlyOutlineVariant.INPUT)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            showPinSheet = true
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Enter PIN",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = colors.textPrimary
                    )
                }
            }
        }
    }

    if (showPinSheet) {
        CardVaultPinSheet(
            hasExistingPin = true,
            onDismiss = { showPinSheet = false },
            onCreatePin = {},
            onVerifyPin = { entered, onResult ->
                onVerifyPin(entered) { ok ->
                    if (ok) {
                        showPinSheet = false
                        onUnlocked()
                    }
                    onResult(ok)
                }
            },
            onUseBiometrics = if (biometricsAvailable) {
                {
                    showPinSheet = false
                    triggerBiometric()
                }
            } else null
        )
    }
}

@Composable
private fun MainDashboardShell(
    repository: ShiftlyRepository,
    showSpotlightTutorial: Boolean = false,
    onSpotlightTutorialFinished: () -> Unit = {},
    pendingDeepLinkRoute: String? = null,
    onConsumeDeepLinkRoute: () -> Unit = {}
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

    LaunchedEffect(pendingDeepLinkRoute) {
        val target = pendingDeepLinkRoute?.trim().orEmpty()
        if (target.isNotEmpty()) {
            val allowed = setOf(
                Screen.Duties.route,
                Screen.RecurringBills.route,
                Screen.ActiveLoans.route,
                Screen.Expense.route,
                Screen.SplitBill.route,
                Screen.Wallets.route
            )
            if (target in allowed) {
                navController.navigate(target) {
                    launchSingleTop = true
                }
            }
            onConsumeDeepLinkRoute()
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
                            modifier = Modifier
                                .widthIn(max = 420.dp)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Card)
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
                                Icon(
                                    imageVector = PhosphorIcons.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.azureAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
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
                                                fontFamily = GoogleSansFontFamily,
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
                    val reduceMotionNav = rememberReduceMotionEnabled()
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            if (reduceMotionNav) {
                                EnterTransition.None
                            } else {
                                fadeIn(tween(ShiftlyMotion.SCREEN_ENTER_MS, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = ShiftlyMotion.SCREEN_ENTER_SCALE,
                                        animationSpec = tween(ShiftlyMotion.SCREEN_ENTER_MS, easing = FastOutSlowInEasing)
                                    ) +
                                    slideInHorizontally(tween(ShiftlyMotion.SCREEN_ENTER_MS, easing = FastOutSlowInEasing)) { it / 20 }
                            }
                        },
                        exitTransition = {
                            if (reduceMotionNav) {
                                ExitTransition.None
                            } else {
                                fadeOut(tween(ShiftlyMotion.SCREEN_EXIT_MS, easing = FastOutSlowInEasing)) +
                                    scaleOut(
                                        targetScale = ShiftlyMotion.SCREEN_EXIT_SCALE,
                                        animationSpec = tween(ShiftlyMotion.SCREEN_EXIT_MS, easing = FastOutSlowInEasing)
                                    ) +
                                    slideOutHorizontally(tween(ShiftlyMotion.SCREEN_EXIT_MS, easing = FastOutSlowInEasing)) { -it / 28 }
                            }
                        },
                        popEnterTransition = {
                            if (reduceMotionNav) {
                                EnterTransition.None
                            } else {
                                fadeIn(tween(ShiftlyMotion.SCREEN_ENTER_MS, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = ShiftlyMotion.SCREEN_ENTER_SCALE,
                                        animationSpec = tween(ShiftlyMotion.SCREEN_ENTER_MS, easing = FastOutSlowInEasing)
                                    ) +
                                    slideInHorizontally(tween(ShiftlyMotion.SCREEN_ENTER_MS, easing = FastOutSlowInEasing)) { -it / 20 }
                            }
                        },
                        popExitTransition = {
                            if (reduceMotionNav) {
                                ExitTransition.None
                            } else {
                                fadeOut(tween(ShiftlyMotion.SCREEN_EXIT_MS, easing = FastOutSlowInEasing)) +
                                    scaleOut(
                                        targetScale = ShiftlyMotion.SCREEN_EXIT_SCALE,
                                        animationSpec = tween(ShiftlyMotion.SCREEN_EXIT_MS, easing = FastOutSlowInEasing)
                                    ) +
                                    slideOutHorizontally(tween(ShiftlyMotion.SCREEN_EXIT_MS, easing = FastOutSlowInEasing)) { it / 28 }
                            }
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
                                onOpenWallets = {
                                    navController.navigate(Screen.Wallets.route) {
                                        launchSingleTop = true
                                    }
                                },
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
                                onOpenWallets = {
                                    navController.navigate(Screen.Wallets.route) {
                                        launchSingleTop = true
                                    }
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
private val QuickAddCardShape = ShiftlyShapes.Card
private val QuickAddChipShape = ShiftlyShapes.Chip

private fun formatQuickDateLabel(date: LocalDate, formatter: DateTimeFormatter): String {
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        today.plusDays(1) -> "Tomorrow"
        else -> date.format(formatter)
    }
}

private fun formatQuickShiftDuration(totalMinutes: Long): String {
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
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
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
                        .animateContentSize(
                            animationSpec = tween(
                                durationMillis = if (reduceMotion) 0 else 180,
                                easing = FastOutSlowInEasing
                            )
                        )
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
                                    defaultBreakMinutes = dutiesState.defaultBreakMinutes,
                                    onChildPickerVisibleChange = { hasChildPickerOpen = it },
                                    onSavePreset = { startH, startM, endH, endM ->
                                        dutiesViewModel.saveShiftTimePreset(startH, startM, endH, endM)
                                        onShowMessage("Scheduled time saved")
                                    },
                                    onDeletePreset = { presetId ->
                                        dutiesViewModel.deleteShiftTimePreset(presetId)
                                        onShowMessage("Scheduled time deleted")
                                    },
                                    onSave = { date, startHour, startMinute, endHour, endMinute, note, dayType, workdayCost, breakMins ->
                                        dutiesViewModel.logManualShift(
                                            date = date,
                                            startHour = startHour,
                                            startMinute = startMinute,
                                            endHour = endHour,
                                            endMinute = endMinute,
                                            overtimeNote = note,
                                            dayType = dayType,
                                            workdayCost = workdayCost,
                                            breakMinutes = breakMins,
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
            .height(46.dp)
            .oledFlatSurface(
                shape = ShiftlyShapes.Control,
                backgroundColor = colors.inputSurface,
                borderColor = Color.Transparent
            )
            .padding(3.dp)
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

        // Sliding active thumb matching shared flat control corners
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(9.dp))
                .background(colors.azurePrimary, RoundedCornerShape(9.dp))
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
                        .clip(RoundedCornerShape(9.dp))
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
private fun QuickAddSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    subtitle: String? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val containerColor = if (selected) colors.azurePrimary else colors.inputSurface
    val contentColor = if (selected) colors.onAccent else colors.textPrimary
    val subColor = if (selected) colors.onAccent.copy(alpha = 0.82f) else colors.textSecondary

    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(QuickAddChipShape)
            .background(containerColor, QuickAddChipShape)
            .then(
                if (!selected) {
                    Modifier.shiftlyCardDepthOutline(QuickAddChipShape, ShiftlyOutlineVariant.INPUT)
                } else {
                    Modifier
                }
            )
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .semantics(mergeDescendants = true) { this.selected = selected },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (selected) colors.onAccent else colors.textSecondary,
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
private fun QuickAddMetaPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    secondaryText: String? = null,
    trailingIcon: ImageVector? = null,
    accented: Boolean = false
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val contentColor = if (accented) colors.azureAccent else colors.textPrimary

    Row(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(QuickAddChipShape)
            .background(colors.inputSurface, QuickAddChipShape)
            .shiftlyCardDepthOutline(QuickAddChipShape, ShiftlyOutlineVariant.INPUT)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
private fun QuickAddHeroAmountCard(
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
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        colors.border.copy(alpha = 0.7f)
    }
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
            .shiftlyCardDepthOutline(QuickAddCardShape, ShiftlyOutlineVariant.CARD)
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )
            footerContent()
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
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("h:mm a", locale) }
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

    var showReceiptActions by remember { mutableStateOf(false) }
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

    val anyPickerOpen = showWalletPrompt || showDatePicker || showTimePicker
    LaunchedEffect(anyPickerOpen) {
        onChildPickerVisibleChange(anyPickerOpen)
    }

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull() ?: 0.0 }
    val canSubmit = parsedAmount.isFinite() &&
        parsedAmount > 0.0 &&
        !isProcessingCameraPhoto
    val saveLabel = if (canSubmit) {
        "Save ${formatHomeCurrency(currencySymbol, parsedAmount)}"
    } else {
        "Save expense"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Unified Hero Amount + inline optional note card
        QuickAddHeroAmountCard(
            value = amountText,
            onValueChange = { input ->
                amountText = ShiftlyFormatters.filterDecimalInput(input, maxDecimalPlaces = 2)
            },
            currencySymbol = currencySymbol,
            topLabel = "Expense amount",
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
                                        text = "Note (optional)",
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

        // 1-tap horizontal category strip (zero modal sheets!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            categoryOptions.forEach { category ->
                QuickAddSelectChip(
                    label = categoryDisplayLabel(category),
                    leadingIcon = categoryMaterialIcon(category),
                    selected = selectedCategory.equals(category, ignoreCase = true),
                    onClick = { selectedCategory = category }
                )
            }
        }

        // Compact Wallet + Date/Time + Receipt bar
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickAddMetaPill(
                    label = selectedWalletOption?.displayName ?: selectedWalletKey,
                    secondaryText = selectedWalletOption?.let { formatHomeCurrency(currencySymbol, it.balance) },
                    leadingIcon = PhosphorIcons.AccountBalanceWallet,
                    trailingIcon = PhosphorIcons.ChevronRight,
                    onClick = { showWalletPrompt = true },
                    modifier = Modifier.weight(1f)
                )

                QuickAddMetaPill(
                    label = formatQuickDateLabel(selectedDate, shortDateFormatter),
                    leadingIcon = PhosphorIcons.CalendarToday,
                    onClick = { showDatePicker = true }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickAddMetaPill(
                    label = selectedTime.format(timeFormatter),
                    leadingIcon = PhosphorIcons.AccessTime,
                    onClick = { showTimePicker = true }
                )

                if (receiptThumbRequest != null) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(QuickAddChipShape)
                            .background(colors.inputSurface, QuickAddChipShape)
                            .shiftlyCardDepthOutline(QuickAddChipShape, ShiftlyOutlineVariant.INPUT)
                            .padding(start = 8.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AsyncImage(
                                model = receiptThumbRequest,
                                contentDescription = "Receipt preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Text(
                                text = "Receipt attached",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                ),
                                color = colors.mintTextOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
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
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Close,
                                contentDescription = "Remove receipt",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                } else {
                    QuickAddMetaPill(
                        label = if (isProcessingCameraPhoto) "Saving photo..." else "Add receipt",
                        leadingIcon = PhosphorIcons.Camera,
                        accented = showReceiptActions,
                        onClick = { showReceiptActions = !showReceiptActions },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AnimatedVisibility(
                visible = showReceiptActions && receiptThumbRequest == null,
                enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickAddMetaPill(
                        label = "Camera",
                        leadingIcon = PhosphorIcons.Camera,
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
                        label = "Gallery",
                        leadingIcon = PhosphorIcons.Gallery,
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

        Spacer(modifier = Modifier.height(2.dp))

        ShiftlyBlueSaveButton(
            text = saveLabel,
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
internal fun QuickLogShiftBottomSheet(
    defaultDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    savedPresets: List<ShiftTimePreset>,
    defaultBreakMinutes: Int = 0,
    blockedEpochDays: Set<Long> = emptySet(),
    onSwitchToEdit: ((LocalDate) -> Unit)? = null,
    onSavePreset: (startHour24: Int, startMinute: Int, endHour24: Int, endMinute: Int) -> Unit = { _, _, _, _ -> },
    onDeletePreset: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (
        date: LocalDate,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        note: String,
        dayType: DayType,
        workdayCost: Double,
        breakMinutes: Int
    ) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var hasChildPickerOpen by remember { mutableStateOf(false) }
    val dragHandleAlpha by animateFloatAsState(
        targetValue = if (hasChildPickerOpen) 0f else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "quickLogShiftDragHandleAlpha"
    )

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        dragHandleAlpha = dragHandleAlpha,
        verticalSpacing = 12.dp
    ) {
        ShiftlySheetHeader(
            title = "Log shift",
            trailingContent = {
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
        )

        QuickShiftFormContent(
            defaultDate = defaultDate,
            hourlyRate = hourlyRate,
            currencySymbol = currencySymbol,
            savedPresets = savedPresets,
            defaultBreakMinutes = defaultBreakMinutes,
            blockedEpochDays = blockedEpochDays,
            onSwitchToEdit = onSwitchToEdit,
            onChildPickerVisibleChange = { hasChildPickerOpen = it },
            onSavePreset = onSavePreset,
            onDeletePreset = onDeletePreset,
            onSave = onSave
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickShiftFormContent(
    defaultDate: LocalDate,
    hourlyRate: Double,
    currencySymbol: String,
    savedPresets: List<ShiftTimePreset>,
    defaultBreakMinutes: Int = 0,
    blockedEpochDays: Set<Long> = emptySet(),
    onSwitchToEdit: ((LocalDate) -> Unit)? = null,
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
        dayType: DayType,
        workdayCost: Double,
        breakMinutes: Int
    ) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }
    val yesterday = remember(today) { today.minusDays(1) }

    val availablePresets = remember(savedPresets) {
        savedPresets.map { it.copy(label = ShiftlyFormatters.sanitizePresetLabel(it.label)) }
    }
    val initialPreset = remember(availablePresets) { availablePresets.firstOrNull() }

    var selectedDate by remember(defaultDate) { mutableStateOf(defaultDate) }
    var startHour by remember { mutableIntStateOf(initialPreset?.startHour24 ?: 9) }
    var startMinute by remember { mutableIntStateOf(initialPreset?.startMinute ?: 0) }
    var endHour by remember { mutableIntStateOf(initialPreset?.endHour24 ?: 17) }
    var endMinute by remember { mutableIntStateOf(initialPreset?.endMinute ?: 0) }
    var selectedDayType by remember { mutableStateOf(DayType.ORDINARY) }
    var breakMinutes by remember(defaultBreakMinutes) { mutableIntStateOf(defaultBreakMinutes.coerceIn(0, 180)) }
    var shiftNote by remember { mutableStateOf("") }
    var workdayCostText by remember { mutableStateOf("") }
    var hasChosenTime by remember { mutableStateOf(initialPreset != null) }
    var showPayDetails by remember { mutableStateOf(false) }
    var showExtraFields by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showManualTimeSheet by remember { mutableStateOf(false) }
    var showDayTypePicker by remember { mutableStateOf(false) }
    var showPresetTimePicker by remember { mutableStateOf(false) }

    // If presets load asynchronously after sheet opens, auto-select the first preset for 1-tap logging
    LaunchedEffect(availablePresets) {
        if (!hasChosenTime && availablePresets.isNotEmpty()) {
            val first = availablePresets.first()
            startHour = first.startHour24
            startMinute = first.startMinute
            endHour = first.endHour24
            endMinute = first.endMinute
            hasChosenTime = true
        }
    }

    val anyChildPickerOpen = showDatePicker || showManualTimeSheet || showDayTypePicker || showPresetTimePicker
    LaunchedEffect(anyChildPickerOpen) {
        onChildPickerVisibleChange(anyChildPickerOpen)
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
    val hasCustomTime = hasChosenTime && displayedMatchedPreset == null
    val compactTimeRange = remember(startHour, startMinute, endHour, endMinute) {
        "${ShiftlyFormatters.formatCompact12h(startHour, startMinute)} – ${ShiftlyFormatters.formatCompact12h(endHour, endMinute)}"
    }

    val computedShiftPreview = remember(
        selectedDate,
        startHour,
        startMinute,
        endHour,
        endMinute,
        hourlyRate,
        selectedDayType,
        breakMinutes,
        zone
    ) {
        val startDateTime = selectedDate.atTime(LocalTime.of(startHour, startMinute))
        var endDateTime = selectedDate.atTime(LocalTime.of(endHour, endMinute))
        if (!endDateTime.isAfter(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }
        val startMillis = startDateTime.atZone(zone).toInstant().toEpochMilli()
        val endMillis = endDateTime.atZone(zone).toInstant().toEpochMilli()
        val wageDetails = WageCalculator.calculateTotalEarned(
            startMillis = startMillis,
            endMillis = endMillis,
            hourlyRate = hourlyRate,
            dayTypeStr = selectedDayType.name,
            breakMinutes = breakMinutes
        )
        wageDetails.regularBaseMinutes to wageDetails
    }

    val isDateAlreadyLogged = remember(selectedDate, blockedEpochDays) {
        selectedDate.toEpochDay() in blockedEpochDays
    }
    val canSaveShift = hasChosenTime && !isDateAlreadyLogged
    val estTotalPay = computedShiftPreview.second.totalEarned
    val saveLabel = if (canSaveShift && estTotalPay > 0.004) {
        "Save shift · ${formatHomeCurrency(currencySymbol, estTotalPay)}"
    } else {
        "Save shift"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1-tap Shift Schedule strip (saved presets + Custom + Manage)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Schedule",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondary
                )
                Text(
                    text = if (availablePresets.isEmpty()) "+ Save preset" else "Manage",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = colors.azureAccent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(role = Role.Button) {
                            haptics.lightTick()
                            showPresetTimePicker = true
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                availablePresets.forEach { preset ->
                    val isSelected = displayedMatchedPreset?.id == preset.id
                    QuickAddSelectChip(
                        label = preset.label,
                        leadingIcon = PhosphorIcons.AccessTime,
                        selected = isSelected,
                        onClick = {
                            startHour = preset.startHour24
                            startMinute = preset.startMinute
                            endHour = preset.endHour24
                            endMinute = preset.endMinute
                            hasChosenTime = true
                        }
                    )
                }

                QuickAddSelectChip(
                    label = if (hasCustomTime) compactTimeRange else "Custom time",
                    leadingIcon = PhosphorIcons.AccessTime,
                    selected = hasCustomTime,
                    onClick = { showManualTimeSheet = true }
                )
            }
        }

        // Fast 1-tap Date + Day Type row
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Date & day type",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            val isCustomDate = selectedDate != today && selectedDate != yesterday
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickAddSelectChip(
                    label = "Today",
                    selected = selectedDate == today,
                    onClick = { selectedDate = today }
                )
                QuickAddSelectChip(
                    label = "Yesterday",
                    selected = selectedDate == yesterday,
                    onClick = { selectedDate = yesterday }
                )
                QuickAddSelectChip(
                    label = if (isCustomDate) selectedDate.format(shortDateFormatter) else "Pick date",
                    leadingIcon = PhosphorIcons.CalendarToday,
                    selected = isCustomDate,
                    onClick = { showDatePicker = true }
                )
                QuickAddMetaPill(
                    label = selectedDayType.shortLabel,
                    trailingIcon = PhosphorIcons.ArrowDown,
                    accented = selectedDayType != DayType.ORDINARY,
                    onClick = { showDayTypePicker = true }
                )
            }
        }

        // 1-tap Unpaid meal break selector
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Meal break (unpaid)",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "None", 30 to "30m", 45 to "45m", 60 to "60m").forEach { (mins, label) ->
                    QuickAddSelectChip(
                        label = label,
                        selected = breakMinutes == mins,
                        onClick = { breakMinutes = mins },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (isDateAlreadyLogged) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(QuickAddChipShape)
                    .background(colors.coralContainer, QuickAddChipShape)
                    .shiftlyCardDepthOutline(QuickAddChipShape, ShiftlyOutlineVariant.INPUT)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Shift already logged for ${formatQuickDateLabel(selectedDate, shortDateFormatter)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.coralInk,
                    modifier = Modifier.weight(1f)
                )
                if (onSwitchToEdit != null) {
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.coralInk,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) {
                                haptics.lightTick()
                                onSwitchToEdit(selectedDate)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Compact live estimated pay bar (tap to expand full DOLE breakdown)
        AnimatedVisibility(
            visible = hasChosenTime,
            enter = fadeIn(tween(150)) + expandVertically(tween(180)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(QuickAddCardShape)
                        .background(colors.inputSurface, QuickAddCardShape)
                        .shiftlyCardDepthOutline(QuickAddCardShape, ShiftlyOutlineVariant.CARD)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            showPayDetails = !showPayDetails
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "$compactTimeRange · ${formatQuickShiftDuration(computedShiftPreview.first)}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ).tabular(),
                            color = colors.textPrimary
                        )
                        val meta = buildList {
                            add(selectedDayType.shortLabel)
                            if (breakMinutes > 0) add("${breakMinutes}m break")
                            if (computedShiftPreview.second.nightDiffPay > 0.004) add("Night diff")
                            if (computedShiftPreview.second.overtimePay > 0.004) add("OT")
                        }.joinToString(" · ")
                        Text(
                            text = if (hourlyRate <= 0.0) "$meta · Set hourly rate in Work Shift" else meta,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = formatHomeCurrency(currencySymbol, estTotalPay),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ).tabular(),
                            color = if (estTotalPay > 0.004) colors.mintTextOnSurface else colors.textMuted
                        )
                        Icon(
                            imageVector = PhosphorIcons.ArrowDown,
                            contentDescription = if (showPayDetails) "Hide breakdown" else "Show breakdown",
                            tint = colors.textMuted,
                            modifier = Modifier
                                .size(15.dp)
                                .graphicsLayer { rotationZ = if (showPayDetails) 180f else 0f }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showPayDetails,
                    enter = fadeIn(tween(150)) + expandVertically(tween(180)),
                    exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
                ) {
                    EstimatedPayBreakdownCard(
                        totalMinutes = computedShiftPreview.first,
                        currencySymbol = currencySymbol,
                        wageDetails = computedShiftPreview.second
                    )
                }
            }
        }

        // Optional Note & Workday cost tucked neatly behind 1-tap toggle
        val hasOptionalData = shiftNote.isNotBlank() || workdayCostText.isNotBlank()
        QuickAddMetaPill(
            label = if (showExtraFields) "Hide note & workday cost" else if (hasOptionalData) "Note & cost added" else "+ Note & workday cost",
            accented = hasOptionalData && !showExtraFields,
            trailingIcon = PhosphorIcons.ArrowDown,
            onClick = { showExtraFields = !showExtraFields },
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(
            visible = showExtraFields,
            enter = fadeIn(tween(150)) + expandVertically(tween(180)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                ShiftlyFormTextField(
                    label = "Shift note",
                    value = shiftNote,
                    onValueChange = { shiftNote = it },
                    placeholder = "Optional",
                    capitalization = KeyboardCapitalization.Sentences,
                    modifier = Modifier.weight(1f)
                )
                ShiftlyFormTextField(
                    label = "Workday cost",
                    value = workdayCostText,
                    onValueChange = { workdayCostText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                    placeholder = "0",
                    leadingPrefix = currencySymbol,
                    keyboardType = KeyboardType.Decimal,
                    isTabular = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        ShiftlyBlueSaveButton(
            text = saveLabel,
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
                        selectedDayType,
                        (workdayCostText.toDoubleOrNull() ?: 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                        breakMinutes
                    )
                }
            }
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

    if (showManualTimeSheet) {
        ManualTimeEntryBottomSheet(
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            title = "Custom shift time",
            onDismiss = { showManualTimeSheet = false },
            onConfirm = { sH, sM, eH, eM ->
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                hasChosenTime = true
                showManualTimeSheet = false
            }
        )
    }

    if (showDayTypePicker) {
        DayTypePickerBottomSheet(
            selectedDayType = selectedDayType,
            onSelect = { selectedDayType = it },
            onDismiss = { showDayTypePicker = false }
        )
    }

    if (showPresetTimePicker) {
        ScheduledTimePickerBottomSheet(
            presets = availablePresets,
            selectedPreset = displayedMatchedPreset,
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            onSelect = { preset ->
                startHour = preset.startHour24
                startMinute = preset.startMinute
                endHour = preset.endHour24
                endMinute = preset.endMinute
                hasChosenTime = true
            },
            onAddPreset = { sH, sM, eH, eM ->
                onSavePreset(sH, sM, eH, eM)
                startHour = sH
                startMinute = sM
                endHour = eH
                endMinute = eM
                hasChosenTime = true
            },
            onDeletePreset = onDeletePreset,
            onDismiss = { showPresetTimePicker = false }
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
    val scope = rememberCoroutineScope()
    val locale = LocalConfiguration.current.locales[0]
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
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
                    .shiftlyCardDepthOutline(QuickAddCardShape, ShiftlyOutlineVariant.CARD)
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
            mutableStateOf<Long?>(activeLoans.firstOrNull()?.id)
        }
        val selectedLoan = remember(activeLoans, selectedLoanId) {
            selectedLoanId?.let { id -> activeLoans.firstOrNull { it.id == id } } ?: activeLoans.firstOrNull()
        }
        var amountText by remember(selectedLoan?.id) {
            mutableStateOf(
                selectedLoan?.let { ShiftlyFormatters.formatEditableDecimal(it.suggestedPayment) }.orEmpty()
            )
        }
        var selectedDate by remember(selectedLoan?.id) { mutableStateOf(today) }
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

        LaunchedEffect(showWalletPicker, showDatePicker) {
            onChildPickerVisibleChange(showWalletPicker || showDatePicker)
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

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1-tap Loan switcher strip when multiple active loans exist
            if (activeLoans.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    activeLoans.forEach { loanItem ->
                        QuickAddSelectChip(
                            label = loanItem.name,
                            selected = loanItem.id == selectedLoan?.id,
                            onClick = { selectedLoanId = loanItem.id }
                        )
                    }
                }
            }

            selectedLoan?.let { loanItem ->
                val isOverdue = loanItem.dueStatus == LoanDueStatus.OVERDUE
                val cleanDueLabel = loanItem.nextDueDateLabel.replaceFirst("Starts ", "Due ")
                val headerHint = if (isOverRemaining) {
                    "Exceeds ${formatHomeCurrency(currencySymbol, loanItem.remainingBalance)}"
                } else {
                    "Left ${formatHomeCurrency(currencySymbol, loanItem.remainingBalance)} · $cleanDueLabel"
                }

                // Hero Payment Amount card
                QuickAddHeroAmountCard(
                    value = amountText,
                    onValueChange = { input ->
                        amountText = ShiftlyFormatters.filterDecimalInput(input, maxDecimalPlaces = 2)
                    },
                    currencySymbol = currencySymbol,
                    topLabel = if (activeLoans.size == 1) loanItem.name else "Payment amount",
                    trailingHint = headerHint,
                    trailingHintColor = if (isOverRemaining || isOverdue) colors.coralTextOnSurface else colors.textSecondary,
                    isError = isOverRemaining
                )

                // 1-tap Monthly / Full payoff quick chips
                val hasFullOption = loanItem.remainingBalance > loanItem.suggestedPayment + 0.01
                if (hasFullOption) {
                    val monthlyFormatted = ShiftlyFormatters.formatEditableDecimal(loanItem.suggestedPayment)
                    val fullFormatted = ShiftlyFormatters.formatEditableDecimal(loanItem.remainingBalance)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickAddSelectChip(
                            label = "Monthly",
                            subtitle = formatHomeCurrency(currencySymbol, loanItem.suggestedPayment),
                            selected = amountText == monthlyFormatted,
                            onClick = { amountText = monthlyFormatted },
                            modifier = Modifier.weight(1f)
                        )
                        QuickAddSelectChip(
                            label = "Full payoff",
                            subtitle = formatHomeCurrency(currencySymbol, loanItem.remainingBalance),
                            selected = amountText == fullFormatted,
                            onClick = { amountText = fullFormatted },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Compact Wallet + Date row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickAddMetaPill(
                    label = selectedWalletOption?.displayName ?: selectedWalletKey,
                    secondaryText = selectedWalletOption?.let { formatHomeCurrency(currencySymbol, it.balance) },
                    leadingIcon = PhosphorIcons.AccountBalanceWallet,
                    trailingIcon = PhosphorIcons.ChevronRight,
                    onClick = { showWalletPicker = true },
                    modifier = Modifier.weight(1f)
                )

                QuickAddMetaPill(
                    label = formatQuickDateLabel(selectedDate, shortDateFormatter),
                    leadingIcon = PhosphorIcons.CalendarToday,
                    onClick = { showDatePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            ShiftlyBlueSaveButton(
                text = payLabel,
                enabled = canPay,
                onClick = {
                    val targetLoan = selectedLoan ?: return@ShiftlyBlueSaveButton
                    val amountPaid = parsedAmount ?: return@ShiftlyBlueSaveButton
                    if (!canPay) return@ShiftlyBlueSaveButton
                    val paymentMillis = ZonedDateTime.of(selectedDate, LocalTime.now(), zone)
                        .toInstant()
                        .toEpochMilli()
                    scope.launch {
                        val saved = repository.recordLoanPayment(
                            loanId = targetLoan.id,
                            amountPaid = amountPaid,
                            datePaidMillis = paymentMillis,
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
        val summary = WalletBalanceCalculator.compute(
            wallets = allWallets,
            bankCards = allBankCards,
            expenses = allExpenses,
            loanPayments = allPayments,
            transfers = allTransfers
        )
        summary.accounts.map { acc ->
            val card = acc.bankCard
            if (card != null) {
                val style = BankCardStyleSpec.fromCard(card)
                QuickAddWalletOption(
                    key = acc.key,
                    displayName = acc.displayName,
                    balance = acc.currentBalance,
                    isCard = true,
                    last4 = card.last4.trim().takeLast(4),
                    cardAccentColor = style.accentColor(),
                    cardStyle = style
                )
            } else {
                QuickAddWalletOption(
                    key = acc.key,
                    displayName = acc.displayName,
                    balance = acc.currentBalance,
                    isCard = false
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickAddWalletPickerSheet(
    wallets: List<QuickAddWalletOption>,
    selectedWalletKey: String,
    currencySymbol: String,
    enteredAmount: Double,
    title: String = "Select wallet",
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
                    .padding(top = 12.dp, bottom = 24.dp),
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
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
                            tint = if (colors.isDark) PureWhite else colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = ShiftlyShapes.Card,
                    color = colors.inputSurface,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShiftlyShapes.Card)
                        .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(6.dp)
                    ) {
                        wallets.forEach { option ->
                            val isSelected = option.key.equals(selectedWalletKey, ignoreCase = true)
                            val isZeroOrNegative = option.balance <= 0.0
                            val isShortForAmount = enteredAmount > 0.0 && option.balance < enteredAmount - 0.004
                            val lowBalanceNote = if (isShortForAmount && !isZeroOrNegative) "Low balance" else null

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                    .clip(ShiftlyShapes.Control)
                                    .background(
                                        color = if (isSelected) colors.azurePrimary else Color.Transparent,
                                        shape = ShiftlyShapes.Control
                                    )
                                    .shiftlyPressClickable(role = Role.RadioButton) {
                                        haptics.lightTick()
                                        onSelect(option)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .semantics(mergeDescendants = true) {
                                        selected = isSelected
                                        contentDescription = option.displayName
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = option.displayName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 15.sp
                                            ),
                                            color = if (isSelected) colors.onAccent else colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (option.isCard && option.last4.isNotEmpty()) {
                                            Text(
                                                text = "•••• ${option.last4}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ).tabular(),
                                                color = if (isSelected) colors.onAccent.copy(alpha = 0.8f) else colors.textMuted,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (lowBalanceNote != null) {
                                        Text(
                                            text = lowBalanceNote,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = if (isSelected) colors.onAccent.copy(alpha = 0.9f) else colors.iosOrange,
                                            maxLines = 1
                                        )
                                    }
                                }

                                Text(
                                    text = formatHomeCurrency(currencySymbol, option.balance),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ).tabular(),
                                    color = when {
                                        isSelected -> colors.onAccent
                                        isShortForAmount -> colors.iosOrange
                                        isZeroOrNegative -> colors.textMuted
                                        else -> colors.textPrimary
                                    },
                                    maxLines = 1
                                )
                            }
                        }

                        // Compact "+ Add wallet" row inside unified box
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                .clip(ShiftlyShapes.Control)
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
                                tint = if (colors.isDark) PureWhite else colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add wallet",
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
    }
}

val FloatingGlassNavBarHeight = 76.dp
private val NavActiveItemShape = ShiftlyShapes.Control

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
        color = if (colors.isDark) colors.sheetSurface else colors.card,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Crisp uniform 1dp flat top outline matching the app-wide thin outline system
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        if (colors.isDark) Color.White.copy(alpha = 0.11f)
                        else Color(0xFF1A2233).copy(alpha = 0.11f)
                    )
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
                        .padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 10.dp)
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
                                .size(54.dp)
                                .onGloballyPositioned { onFabBoundsChanged(it.boundsInRoot()) }
                                .graphicsLayer {
                                    scaleX = fabScale
                                    scaleY = fabScale
                                }
                                .clip(CircleShape)
                                .background(
                                    color = colors.azurePrimary,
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
                                    .size(25.dp)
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
    val activePillFill = colors.navBarActivePill
    val containerColor by animateColorAsState(
        targetValue = if (selected) activePillFill else Color.Transparent,
        animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
        label = "navItemContainerColor"
    )
    val displayIcon = if (selected) screen.activeIcon else screen.icon

    Box(
        modifier = modifier
            .fillMaxHeight()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .graphicsLayer {
                    scaleX = slotScale
                    scaleY = slotScale
                }
                .clip(NavActiveItemShape)
                .background(containerColor, NavActiveItemShape)
                .then(
                    if (selected) {
                        Modifier.shiftlyCardDepthOutline(NavActiveItemShape, ShiftlyOutlineVariant.INPUT)
                    } else {
                        Modifier
                    }
                )
                .padding(vertical = 6.dp, horizontal = 4.dp),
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
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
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

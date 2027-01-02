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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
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
import androidx.compose.ui.unit.IntSize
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
import com.example.shiftly.ui.components.ShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.ShiftlyFrostedGlassSurface
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.ShiftlyThemeRevealHost
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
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
import com.example.shiftly.ui.screens.profile.AppUpdateBottomSheet
import com.example.shiftly.ui.screens.profile.ProfileScreen
import com.example.shiftly.ui.screens.profile.ProfileViewModel
import com.example.shiftly.ui.screens.profile.UpdateState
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
import com.example.shiftly.utils.AppUpdateManager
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

    ShiftlyThemeRevealHost(
        currentThemeMode = themeMode,
        onCommitThemeMode = { nextMode ->
            scope.launch {
                repository.updateThemeMode(nextMode)
            }
        }
    ) {
        ShiftlyTheme(themeMode = themeMode) {
            val colors = ShiftlyColors.current
            val reduceMotion = rememberReduceMotionEnabled()
            val launchScale = remember { androidx.compose.animation.core.Animatable(if (reduceMotion) 1f else 0.90f) }
            val launchAlpha = remember { androidx.compose.animation.core.Animatable(if (reduceMotion) 1f else 0f) }
            val contentReady = hasCompletedOnboarding != null
            LaunchedEffect(contentReady, reduceMotion) {
                if (contentReady) {
                    if (reduceMotion) {
                        launchScale.snapTo(1f)
                        launchAlpha.snapTo(1f)
                    } else {
                        launch {
                            launchScale.animateTo(
                                targetValue = 1f,
                                animationSpec = androidx.compose.animation.core.spring(
                                    dampingRatio = 0.84f,
                                    stiffness = 380f
                                )
                            )
                        }
                        launch {
                            launchAlpha.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(
                                    durationMillis = 220,
                                    easing = ShiftlyMotion.EmphasizedDecelerate
                                )
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
            ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = launchScale.value
                        scaleX = s
                        scaleY = s
                        alpha = launchAlpha.value
                    }
            ) {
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
                                repository.updateCurrencySymbol(setup.currencySymbol)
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
                        pendingDeepLinkRoute = if (!appLockEnabled || isAppUnlocked) pendingDeepLinkRoute else null,
                        onConsumeDeepLinkRoute = onConsumeDeepLinkRoute
                    )
                }
            }
            }

            AnimatedVisibility(
                visible = hasCompletedOnboarding == true && appLockEnabled && !isAppUnlocked,
                enter = fadeIn(tween(ShiftlyMotion.SCREEN_ENTER_MS, easing = ShiftlyMotion.FluidEasing)),
                exit = fadeOut(tween(ShiftlyMotion.SCREEN_EXIT_MS, easing = ShiftlyMotion.EmphasizedAccelerate))
            ) {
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
                tint = colors.textPrimary,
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
    val defaultHourlyRate by repository.defaultHourlyRate.collectAsStateWithLifecycle(initialValue = 0.0)
    val mainSettingsSnapshot by repository.settingsSnapshot.collectAsStateWithLifecycle(initialValue = null)
    val scheduledRepeatShifts by repository.scheduledRepeatShifts.collectAsStateWithLifecycle(initialValue = emptyList())
    val allMainShifts by repository.allShifts.collectAsStateWithLifecycle(initialValue = emptyList())
    val loggedMainEpochDays = remember(allMainShifts) { allMainShifts.map { it.dateEpochDay }.toSet() }

    var isQuickActionSheetOpen by remember { mutableStateOf(false) }
    var selectedQuickTab by remember { mutableStateOf(QuickActionTab.EXPENSE) }
    var showAddLoanSheet by remember { mutableStateOf(false) }
    var activeDueScheduledShift by remember { mutableStateOf<com.example.shiftly.data.local.ScheduledRepeatShift?>(null) }
    var editingDueScheduledShift by remember { mutableStateOf<com.example.shiftly.data.local.ScheduledRepeatShift?>(null) }
    var dismissedPromptIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var resumeTick by remember { mutableIntStateOf(0) }

    var homeNavBounds by remember { mutableStateOf(Rect.Zero) }
    var toolsNavBounds by remember { mutableStateOf(Rect.Zero) }
    var activityNavBounds by remember { mutableStateOf(Rect.Zero) }
    var settingsNavBounds by remember { mutableStateOf(Rect.Zero) }
    var fabNavBounds by remember { mutableStateOf(Rect.Zero) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        delay(1_200L)
        withContext(Dispatchers.IO) {
            ShiftlyDailyWorker.scheduleDailyMaintenance(context)
        }
    }

    LaunchedEffect(pendingDeepLinkRoute) {
        val target = pendingDeepLinkRoute?.trim().orEmpty()
        if (target.isNotEmpty()) {
            when (target) {
                com.example.shiftly.notifications.ShiftlyNotificationHelper.ROUTE_CONFIRM_SCHEDULED_SHIFT -> {
                    dismissedPromptIds = emptySet()
                    resumeTick++
                }
                com.example.shiftly.notifications.ShiftlyNotificationHelper.ROUTE_QUICK_ADD_SHIFT -> {
                    selectedQuickTab = QuickActionTab.SHIFT
                    isQuickActionSheetOpen = true
                }
                com.example.shiftly.notifications.ShiftlyNotificationHelper.ROUTE_QUICK_ADD_EXPENSE -> {
                    selectedQuickTab = QuickActionTab.EXPENSE
                    isQuickActionSheetOpen = true
                }
                Screen.Home.route -> {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                else -> {
                    val allowed = setOf(
                        Screen.Duties.route,
                        Screen.RecurringBills.route,
                        Screen.ActiveLoans.route,
                        Screen.Expense.route,
                        Screen.SplitBill.route,
                        Screen.Wallets.route,
                        Screen.Utang.route
                    )
                    if (target in allowed) {
                        navController.navigate(target) {
                            launchSingleTop = true
                        }
                    }
                }
            }
            onConsumeDeepLinkRoute()
        }
    }

    val lastNotificationSyncRef = remember { longArrayOf(0L) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTick++
                val nowElapsed = android.os.SystemClock.elapsedRealtime()
                if (lastNotificationSyncRef[0] == 0L || (nowElapsed - lastNotificationSyncRef[0]) >= 60_000L) {
                    lastNotificationSyncRef[0] = nowElapsed
                    scope.launch(Dispatchers.IO) {
                        delay(250L)
                        repository.syncInAppNotifications()
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(scheduledRepeatShifts, loggedMainEpochDays, dismissedPromptIds, resumeTick, editingDueScheduledShift) {
        val stale = scheduledRepeatShifts.filter { it.dateEpochDay in loggedMainEpochDays }
        if (stale.isNotEmpty()) {
            repository.updateScheduledRepeatShifts(
                scheduledRepeatShifts.filterNot { it.dateEpochDay in loggedMainEpochDays }
            )
            return@LaunchedEffect
        }
        if (editingDueScheduledShift != null) return@LaunchedEffect

        while (true) {
            val nowMillis = System.currentTimeMillis()
            val pending = scheduledRepeatShifts.filterNot { it.dateEpochDay in loggedMainEpochDays }
            val due = pending.firstOrNull { it.triggerAtMillis <= nowMillis && it.id !in dismissedPromptIds }
            if (due != null) {
                activeDueScheduledShift = due
                break
            }
            val nextTrigger = pending
                .filter { it.triggerAtMillis > nowMillis }
                .minOfOrNull { it.triggerAtMillis }
                ?: break
            val waitMs = (nextTrigger - nowMillis).coerceIn(1_000L, 60_000L)
            delay(waitMs)
        }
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

    val sharedProfileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory(repository))
    val sharedUpdateState by sharedProfileViewModel.updateState.collectAsStateWithLifecycle()
    val installedVersion = remember(context) { AppUpdateManager.getInstalledVersionName(context) }
    var showHomeUpdateSheet by remember { mutableStateOf(false) }

    LaunchedEffect(installedVersion) {
        sharedProfileViewModel.checkForUpdates(installedVersion, silent = true)
    }

    DisposableEffect(lifecycleOwner, installedVersion) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                sharedProfileViewModel.checkForUpdates(installedVersion, silent = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var rootViewportSize by remember { mutableStateOf(IntSize.Zero) }
    var navZoomOrigin by remember { mutableStateOf(TransformOrigin.Center) }
    var navZoomMode by remember { mutableStateOf(0) } // 0 = default, 1 = Home card expand, 2 = Tool map focus

    fun captureZoomOrigin(bounds: Rect, mode: Int) {
        val w = rootViewportSize.width.toFloat()
        val h = rootViewportSize.height.toFloat()
        navZoomOrigin = if (w > 0f && h > 0f) {
            TransformOrigin(
                pivotFractionX = (bounds.center.x / w).coerceIn(0.08f, 0.92f),
                pivotFractionY = (bounds.center.y / h).coerceIn(0.08f, 0.92f)
            )
        } else {
            TransformOrigin.Center
        }
        navZoomMode = mode
    }

    val navigateToTab: (Screen) -> Unit = remember(navController) {
        { screen: Screen ->
            navZoomMode = 0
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

    val navBackdropState = rememberShiftlyFrostedBackdropState()

    ShiftlyBlueGradientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { if (rootViewportSize != it) rootViewportSize = it }
                    .shiftlyFrostedBackdropSource(navBackdropState, enabled = !isSubScreen)
            ) {
                    val reduceMotionNav = rememberReduceMotionEnabled()
                    val topLevelRoutes = remember {
                        setOf(
                            Screen.Home.route,
                            Screen.Tools.route,
                            Screen.RecentActivity.route,
                            Screen.Profile.route
                        )
                    }
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            if (reduceMotionNav) {
                                EnterTransition.None
                            } else {
                                val isTabSwitch = initialState.destination.route in topLevelRoutes &&
                                    targetState.destination.route in topLevelRoutes
                                fadeIn(
                                    tween(
                                        durationMillis = if (isTabSwitch) {
                                            ShiftlyMotion.TAB_SWITCH_DURATION_MS
                                        } else {
                                            ShiftlyMotion.SCREEN_ENTER_MS
                                        },
                                        easing = ShiftlyMotion.FluidEasing
                                    )
                                )
                            }
                        },
                        exitTransition = {
                            if (reduceMotionNav) {
                                ExitTransition.None
                            } else {
                                val isTabSwitch = initialState.destination.route in topLevelRoutes &&
                                    targetState.destination.route in topLevelRoutes
                                fadeOut(
                                    tween(
                                        durationMillis = if (isTabSwitch) {
                                            ShiftlyMotion.TAB_EXIT_DURATION_MS
                                        } else {
                                            ShiftlyMotion.SCREEN_EXIT_MS
                                        },
                                        easing = ShiftlyMotion.EmphasizedAccelerate
                                    )
                                )
                            }
                        },
                        popEnterTransition = {
                            if (reduceMotionNav) {
                                EnterTransition.None
                            } else {
                                fadeIn(
                                    tween(
                                        durationMillis = ShiftlyMotion.SCREEN_ENTER_MS,
                                        easing = ShiftlyMotion.FluidEasing
                                    )
                                )
                            }
                        },
                        popExitTransition = {
                            if (reduceMotionNav) {
                                ExitTransition.None
                            } else {
                                fadeOut(
                                    tween(
                                        durationMillis = ShiftlyMotion.SCREEN_EXIT_MS,
                                        easing = ShiftlyMotion.EmphasizedAccelerate
                                    )
                                )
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
                                onOpenUtang = {
                                    navController.navigate(Screen.Utang.route) {
                                        launchSingleTop = true
                                    }
                                },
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
                                onShowUndoMessage = showUndoMessage,
                                updateState = sharedUpdateState,
                                installedVersion = installedVersion,
                                onUpdateClick = {
                                    if (sharedUpdateState !is UpdateState.Downloading &&
                                        sharedUpdateState !is UpdateState.ReadyToInstall
                                    ) {
                                        sharedProfileViewModel.checkForUpdates(installedVersion)
                                    }
                                    showHomeUpdateSheet = true
                                },
                                onCardFocusBounds = { bounds -> captureZoomOrigin(bounds, mode = 1) }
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
                                onOpenDuties = onNavigateToDuties,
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
                                onToolFocusBounds = { bounds -> captureZoomOrigin(bounds, mode = 2) },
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
                    composable(Screen.Profile.route) {
                        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                            ProfileScreen(
                                repository = repository,
                                onBack = null,
                                onShowMessage = showMessage,
                                viewModel = sharedProfileViewModel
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
                }
            }

            // Frosted glass bottom navigation bar overlapping top-level tab content
            val reduceMotionBar = rememberReduceMotionEnabled()
            AnimatedVisibility(
                visible = !isSubScreen,
                enter = if (reduceMotionBar) {
                    fadeIn(tween(0))
                } else {
                    fadeIn(tween(ShiftlyMotion.TAB_SWITCH_DURATION_MS, easing = ShiftlyMotion.FluidEasing))
                },
                exit = if (reduceMotionBar) {
                    fadeOut(tween(0))
                } else {
                    fadeOut(tween(ShiftlyMotion.TAB_EXIT_DURATION_MS, easing = ShiftlyMotion.EmphasizedAccelerate))
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                FloatingPillBottomBar(
                    items = Screen.bottomNavItems,
                    isSelected = isNavItemSelected,
                    onSelect = onBottomBarSelect,
                    backdropState = navBackdropState,
                    isFabActive = isQuickActionSheetOpen,
                    onItemBoundsChanged = { screen, bounds ->
                        if (showSpotlightTutorial) {
                            when (screen) {
                                Screen.Home -> if (homeNavBounds != bounds) homeNavBounds = bounds
                                Screen.Tools -> if (toolsNavBounds != bounds) toolsNavBounds = bounds
                                Screen.RecentActivity -> if (activityNavBounds != bounds) activityNavBounds = bounds
                                Screen.Profile -> if (settingsNavBounds != bounds) settingsNavBounds = bounds
                                else -> Unit
                            }
                        }
                    },
                    onFabBoundsChanged = { bounds ->
                        if (showSpotlightTutorial && fabNavBounds != bounds) {
                            fabNavBounds = bounds
                        }
                    },
                    onFabClick = onFabClick
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = if (isSubScreen) 92.dp else FloatingGlassNavBarHeight + 8.dp
                    )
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
                            tint = colors.textPrimary,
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

    activeDueScheduledShift?.let { scheduled ->
        com.example.shiftly.ui.screens.duties.ConfirmScheduledShiftBottomSheet(
            scheduled = scheduled,
            hourlyRate = defaultHourlyRate,
            currencySymbol = currencySymbol,
            isEarlyPreview = false,
            onConfirm = {
                scope.launch {
                    val shiftDate = LocalDate.ofEpochDay(scheduled.dateEpochDay)
                    val zone = ZoneId.systemDefault()
                    val startDt = shiftDate.atTime(LocalTime.of(scheduled.startHour24, scheduled.startMinute))
                    var endDt = shiftDate.atTime(LocalTime.of(scheduled.endHour24, scheduled.endMinute))
                    if (!endDt.isAfter(startDt)) endDt = endDt.plusDays(1)
                    val startMillis = startDt.atZone(zone).toInstant().toEpochMilli()
                    val endMillis = endDt.atZone(zone).toInstant().toEpochMilli()
                    val rawMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(1L)
                    val safeBreak = scheduled.breakMinutes.coerceIn(0, (rawMinutes - 1L).coerceAtLeast(0L).toInt())
                    val paidMinutes = (rawMinutes - safeBreak).toInt().coerceAtLeast(1)
                    val dayType = if (scheduled.autoDetectHolidays) {
                        PhilippineHolidayCalendar.findHoliday(shiftDate)?.dayType ?: DayType.ORDINARY
                    } else {
                        DayType.ORDINARY
                    }
                    val totalEarned = WageCalculator.calculateTotalEarned(
                        startMillis = startMillis,
                        endMillis = endMillis,
                        hourlyRate = defaultHourlyRate,
                        dayTypeStr = dayType.name,
                        breakMinutes = safeBreak
                    ).totalEarned
                    val insertedId = repository.insertShift(
                        com.example.shiftly.data.local.ShiftEntity(
                            dateEpochDay = scheduled.dateEpochDay,
                            timeInMillis = startMillis,
                            timeOutMillis = endMillis,
                            durationMinutes = paidMinutes,
                            lockedHourlyRate = defaultHourlyRate,
                            totalEarned = totalEarned,
                            overtimeNote = scheduled.overtimeNote,
                            dayType = dayType.name,
                            workdayCost = scheduled.workdayCost,
                            breakMinutes = safeBreak
                        )
                    )
                    repository.removeScheduledRepeatShift(scheduled.id)
                    activeDueScheduledShift = null
                    if (insertedId > 0L) showMessage("Shift confirmed")
                }
            },
            onEdit = {
                activeDueScheduledShift = null
                editingDueScheduledShift = scheduled
            },
            onSkip = {
                scope.launch {
                    repository.removeScheduledRepeatShift(scheduled.id)
                    activeDueScheduledShift = null
                    showMessage("Shift skipped")
                }
            },
            onDismiss = {
                dismissedPromptIds = dismissedPromptIds + scheduled.id
                activeDueScheduledShift = null
            }
        )
    }

    editingDueScheduledShift?.let { scheduled ->
        val shiftDate = remember(scheduled.dateEpochDay) { LocalDate.ofEpochDay(scheduled.dateEpochDay) }
        val initialDayType = remember(shiftDate, scheduled.autoDetectHolidays) {
            if (scheduled.autoDetectHolidays) {
                PhilippineHolidayCalendar.findHoliday(shiftDate)?.dayType ?: DayType.ORDINARY
            } else {
                DayType.ORDINARY
            }
        }
        com.example.shiftly.ui.screens.duties.ManualShiftBottomSheet(
            selectedDate = shiftDate,
            hourlyRate = defaultHourlyRate,
            currencySymbol = currencySymbol,
            presets = mainSettingsSnapshot?.shiftTimePresets.orEmpty(),
            title = "Edit shift",
            confirmButtonText = "Save shift",
            initialStartHour24 = scheduled.startHour24,
            initialStartMinute = scheduled.startMinute,
            initialEndHour24 = scheduled.endHour24,
            initialEndMinute = scheduled.endMinute,
            initialNote = scheduled.overtimeNote,
            initialDayType = initialDayType,
            initialWorkdayCost = scheduled.workdayCost,
            initialBreakMinutes = scheduled.breakMinutes,
            isEditing = true,
            showPresets = true,
            blockedEpochDays = loggedMainEpochDays,
            onDismiss = { editingDueScheduledShift = null },
            onSave = { date, sH, sM, eH, eM, note, dayType, workdayCost, breakMins ->
                scope.launch {
                    val zone = ZoneId.systemDefault()
                    val startDt = date.atTime(LocalTime.of(sH, sM))
                    var endDt = date.atTime(LocalTime.of(eH, eM))
                    if (!endDt.isAfter(startDt)) endDt = endDt.plusDays(1)
                    val startMillis = startDt.atZone(zone).toInstant().toEpochMilli()
                    val endMillis = endDt.atZone(zone).toInstant().toEpochMilli()
                    val rawMinutes = ((endMillis - startMillis) / 60_000L).coerceAtLeast(1L)
                    val safeBreak = breakMins.coerceIn(0, (rawMinutes - 1L).coerceAtLeast(0L).toInt())
                    val paidMinutes = (rawMinutes - safeBreak).toInt().coerceAtLeast(1)
                    val totalEarned = WageCalculator.calculateTotalEarned(
                        startMillis = startMillis,
                        endMillis = endMillis,
                        hourlyRate = defaultHourlyRate,
                        dayTypeStr = dayType.name,
                        breakMinutes = safeBreak
                    ).totalEarned
                    val insertedId = repository.insertShift(
                        com.example.shiftly.data.local.ShiftEntity(
                            dateEpochDay = date.toEpochDay(),
                            timeInMillis = startMillis,
                            timeOutMillis = endMillis,
                            durationMinutes = paidMinutes,
                            lockedHourlyRate = defaultHourlyRate,
                            totalEarned = totalEarned,
                            overtimeNote = note,
                            dayType = dayType.name,
                            workdayCost = workdayCost,
                            breakMinutes = safeBreak
                        )
                    )
                    repository.removeScheduledRepeatShift(scheduled.id)
                    editingDueScheduledShift = null
                    if (insertedId > 0L) {
                        showMessage("Shift logged")
                    } else {
                        showMessage("Shift already logged for this date")
                    }
                }
            }
        )
    }

    if (showHomeUpdateSheet) {
        AppUpdateBottomSheet(
            state = sharedUpdateState,
            onDismiss = {
                showHomeUpdateSheet = false
                sharedProfileViewModel.dismissUpdateSheet(context)
            },
            onDownload = { sharedProfileViewModel.startUpdateDownload(context) },
            onCancelDownload = { sharedProfileViewModel.cancelUpdateDownload(context) },
            onInstall = { apkFile ->
                val launched = runCatching {
                    AppUpdateManager.installApk(context, apkFile)
                }.getOrElse { false }
                if (!launched) {
                    showMessage("Allow Shifty to install apps, then tap Install again")
                }
            },
            onRetry = { sharedProfileViewModel.checkForUpdates(installedVersion) }
        )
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
    backdropState: ShiftlyFrostedBackdropState? = null,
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
    var fabTapCount by remember { mutableIntStateOf(0) }
    val fabScaleState = animateFloatAsState(
        targetValue = if (!reduceMotion && fabPressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = ShiftlyMotion.tactilePressSpring(),
        label = "centerFabScale"
    )
    val fabRotationState = animateFloatAsState(
        targetValue = if (isFabActive) 45f else 0f,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = 0)
        } else {
            ShiftlyMotion.snappyControlSpring()
        },
        label = "centerFabRotate"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        ShiftlyFrostedGlassSurface(
            backdropState = backdropState,
            frostProgress = 1f,
            showTopHairline = false,
            showBottomHairline = false,
            modifier = Modifier.fillMaxWidth()
        ) {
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
                                    val s = fabScaleState.value
                                    scaleX = s
                                    scaleY = s
                                }
                                .shadow(
                                    elevation = if (colors.isDark) 4.dp else 8.dp,
                                    shape = CircleShape,
                                    clip = false,
                                    ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.25f else 0.14f),
                                    spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.35f else 0.22f)
                                )
                                .clip(CircleShape)
                                .background(
                                    brush = colors.accentBrush(),
                                    shape = CircleShape
                                )
                                .clickable(
                                    interactionSource = fabInteraction,
                                    indication = null,
                                    role = Role.Button
                                ) {
                                    fabTapCount++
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
                                triggerKey = fabTapCount,
                                animateOnMount = false,
                                modifier = Modifier
                                    .size(25.dp)
                                    .graphicsLayer { rotationZ = fabRotationState.value }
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
    val slotScaleState = animateFloatAsState(
        targetValue = if (!reduceMotion && pressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = ShiftlyMotion.tactilePressSpring(),
        label = "navItemSlotScale"
    )
    val iconScaleState = animateFloatAsState(
        targetValue = if (!reduceMotion && selected) 1.06f else 1f,
        animationSpec = ShiftlyMotion.snappyControlSpring(),
        label = "navItemIconScale"
    )
    val itemTint by animateColorAsState(
        targetValue = if (selected) colors.textPrimary else colors.textMuted,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion, ShiftlyMotion.TAB_SWITCH_DURATION_MS),
        label = "navItemContentTint"
    )
    val displayIcon = if (selected) screen.activeIcon else screen.icon
    var tapCount by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab
            ) {
                tapCount++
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
                    val s = slotScaleState.value
                    scaleX = s
                    scaleY = s
                }
                .clip(NavActiveItemShape)
                .padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ShiftlyAnimatedIcon(
                imageVector = displayIcon,
                contentDescription = null,
                tint = itemTint,
                triggerKey = tapCount,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        val s = iconScaleState.value
                        scaleX = s
                        scaleY = s
                    }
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

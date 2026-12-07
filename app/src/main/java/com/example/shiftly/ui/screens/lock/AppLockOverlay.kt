package com.example.shiftly.ui.screens.lock

import android.content.Context
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.shiftly.R
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.icons.isSystemAnimationEnabled
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.theme.GlassHairlineRim
import com.example.shiftly.ui.theme.ObsidianBackground
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.PinSecurity
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val KEYPAD_ROWS = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("BIO", "0", "DEL")
)

private const val MAX_PIN_ATTEMPTS_BEFORE_COOLDOWN = 5
private const val COOLDOWN_DURATION_SECONDS = 30

/**
 * Call right before launching an external chooser/document/camera picker so Android's
 * lifecycle transition does not immediately re-lock an already-unlocked session.
 */
val LocalSuppressNextRelock = staticCompositionLocalOf<() -> Unit> { {} }

fun canUseBiometrics(context: Context): Boolean {
    val manager = BiometricManager.from(context)
    val result = manager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
    )
    return result == BiometricManager.BIOMETRIC_SUCCESS
}

fun launchBiometricUnlockPrompt(
    activity: FragmentActivity,
    allowDeviceCredentialFallback: Boolean,
    title: String = "Unlock Shiftly",
    subtitle: String = "Verify your identity to view your balances",
    onSuccess: () -> Unit,
    onErrorMessage: (String) -> Unit
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                    errorCode != BiometricPrompt.ERROR_CANCELED
                ) {
                    onErrorMessage(errString.toString())
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onErrorMessage("Biometric didn't match. Try again.")
            }
        }
    )

    val builder = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)

    if (allowDeviceCredentialFallback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else {
            @Suppress("DEPRECATION")
            builder.setDeviceCredentialAllowed(true)
        }
    } else {
        builder.setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        builder.setNegativeButtonText("Use PIN")
    }

    prompt.authenticate(builder.build())
}

@Composable
fun AppLockGateScreen(
    method: String,
    pinHash: String,
    userName: String,
    onUnlocked: () -> Unit,
    onUpgradeLegacyPin: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val biometricsSupported = remember(context) { canUseBiometrics(context) }
    val supportsBiometric = method != "4-Digit PIN" && biometricsSupported
    val supportsPin = method != "Fingerprint Only" && pinHash.isNotBlank()

    val density = LocalDensity.current
    val animationsEnabled = remember(context) { isSystemAnimationEnabled(context) }
    val latestOnUnlocked by rememberUpdatedState(onUnlocked)

    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPinErrorFlash by remember { mutableStateOf(false) }
    var failedAttempts by rememberSaveable { mutableIntStateOf(0) }
    var cooldownRemainingSeconds by rememberSaveable { mutableIntStateOf(0) }
    val shakeOffsetX = remember { Animatable(0f) }

    var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var logoBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var isUnlockingZoom by remember { mutableStateOf(false) }
    val flightProgress = remember { Animatable(0f) }
    val slowExpandProgress = remember { Animatable(0f) }
    val zoomThroughProgress = remember { Animatable(0f) }

    fun startUnlockTransition() {
        if (isUnlockingZoom) return
        failedAttempts = 0
        cooldownRemainingSeconds = 0
        latestOnUnlocked()
    }

    LaunchedEffect(isUnlockingZoom) {
        if (!isUnlockingZoom) return@LaunchedEffect
        flightProgress.snapTo(0f)
        slowExpandProgress.snapTo(0f)
        zoomThroughProgress.snapTo(0f)
        flightProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 300,
                easing = FastOutSlowInEasing
            )
        )
        slowExpandProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1_100,
                easing = LinearEasing
            )
        )
        zoomThroughProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 600,
                easing = FastOutLinearInEasing
            )
        )
        latestOnUnlocked()
    }

    fun triggerBiometric() {
        if (activity == null || isUnlockingZoom) return
        launchBiometricUnlockPrompt(
            activity = activity,
            allowDeviceCredentialFallback = method == "Fingerprint Only" || !supportsPin,
            onSuccess = { startUnlockTransition() },
            onErrorMessage = { msg -> errorMessage = msg }
        )
    }

    LaunchedEffect(cooldownRemainingSeconds) {
        if (cooldownRemainingSeconds > 0) {
            delay(1_000L)
            cooldownRemainingSeconds = (cooldownRemainingSeconds - 1).coerceAtLeast(0)
            if (cooldownRemainingSeconds == 0) {
                errorMessage = null
            }
        }
    }

    LaunchedEffect(method, pinHash) {
        if (supportsBiometric || (!supportsPin && activity != null)) {
            triggerBiometric()
        }
    }

    fun submitDigit(digit: String) {
        if (isUnlockingZoom || cooldownRemainingSeconds > 0 || isPinErrorFlash || enteredPin.length >= 4) return
        errorMessage = null
        val updated = enteredPin + digit
        enteredPin = updated
        if (updated.length == 4) {
            if (PinSecurity.verifyPin(updated, pinHash)) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                enteredPin = ""
                if (!PinSecurity.isHashed(pinHash)) {
                    onUpgradeLegacyPin?.invoke(updated)
                }
                startUnlockTransition()
            } else {
                isPinErrorFlash = true
                failedAttempts += 1
                val isCooldownTriggered = failedAttempts % MAX_PIN_ATTEMPTS_BEFORE_COOLDOWN == 0
                if (isCooldownTriggered) {
                    cooldownRemainingSeconds = COOLDOWN_DURATION_SECONDS
                    errorMessage = null
                } else {
                    val remainingTries = MAX_PIN_ATTEMPTS_BEFORE_COOLDOWN -
                        (failedAttempts % MAX_PIN_ATTEMPTS_BEFORE_COOLDOWN)
                    errorMessage = "Incorrect 4-digit PIN ($remainingTries ${if (remainingTries == 1) "try" else "tries"} left)."
                }
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                scope.launch {
                    val steps = listOf(-26f, 26f, -18f, 18f, -10f, 10f, 0f)
                    steps.forEach { target ->
                        shakeOffsetX.animateTo(
                            targetValue = target,
                            animationSpec = tween(durationMillis = 45)
                        )
                    }
                    enteredPin = ""
                    isPinErrorFlash = false
                }
            }
        }
    }

    val activeStatusMessage = when {
        cooldownRemainingSeconds > 0 ->
            "Too many failed attempts. Try again in ${cooldownRemainingSeconds}s."
        else -> errorMessage
    }

    val flightP = flightProgress.value
    val clampedFlightP = flightP.coerceIn(0f, 1f)
    val z = zoomThroughProgress.value.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .onGloballyPositioned { containerOriginInRoot = it.positionInRoot() }
            .onSizeChanged { containerSize = it }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && clampedFlightP > 0f) {
                        Modifier.blur((16f * clampedFlightP).dp)
                    } else {
                        Modifier
                    }
                )
                .graphicsLayer {
                    val s = lerp(1f, 0.96f, clampedFlightP)
                    scaleX = s
                    scaleY = s
                    alpha = 1f - clampedFlightP
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_shiftly_logo_mark),
                    contentDescription = "Shiftly locked",
                    modifier = Modifier
                        .size(64.dp)
                        .onGloballyPositioned { logoBoundsInRoot = it.boundsInRoot() }
                        .graphicsLayer { alpha = if (isUnlockingZoom) 0f else 1f }
                )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Shiftly Locked",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = "Welcome back, $userName. Verify to continue.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }

            if (supportsPin) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .graphicsLayer { translationX = shakeOffsetX.value }
                ) {
                    repeat(4) { idx ->
                        val filled = idx < enteredPin.length
                        val dotScale = if (filled) 1.2f else 1f
                        val dotColor = when {
                            isPinErrorFlash -> colors.coralBright
                            filled -> colors.azurePrimary
                            else -> if (colors.isDark) {
                                colors.cardElevated
                            } else {
                                colors.textSecondary.copy(alpha = 0.22f)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }

            if (!activeStatusMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.coralContainer,
                    shadowElevation = 0.dp
                ) {
                    Text(
                        text = activeStatusMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ).tabular(),
                        color = colors.coralTextOnSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            if (supportsPin) {
                Spacer(modifier = Modifier.height(2.dp))
                val keypadEnabled = cooldownRemainingSeconds == 0
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.alpha(if (keypadEnabled) 1f else 0.45f)
                ) {
                    KEYPAD_ROWS.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "BIO" -> {
                                        if (supportsBiometric) {
                                            KeypadIconKey(
                                                iconRes = R.drawable.ic_lucide_fingerprint,
                                                description = "Unlock with fingerprint",
                                                tint = colors.azureAccent,
                                                enabled = true,
                                                onClick = { triggerBiometric() }
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.size(72.dp))
                                        }
                                    }

                                    "DEL" -> {
                                        KeypadIconKey(
                                            iconRes = R.drawable.ic_lucide_delete,
                                            description = "Delete digit",
                                            tint = colors.textSecondary,
                                            enabled = keypadEnabled,
                                            onClick = {
                                                errorMessage = null
                                                if (enteredPin.isNotEmpty()) {
                                                    enteredPin = enteredPin.dropLast(1)
                                                }
                                            }
                                        )
                                    }

                                    else -> {
                                        KeypadDigitKey(
                                            digit = key,
                                            enabled = keypadEnabled,
                                            onClick = { submitDigit(key) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val bioInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = { triggerBiometric() },
                    interactionSource = bioInteraction,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAzurePrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .shiftlyPressEffect(bioInteraction)
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = R.drawable.ic_lucide_fingerprint,
                        contentDescription = null,
                        tint = colors.onAzurePrimary,
                        animateOnMount = true,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Unlock with Biometrics",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.onAzurePrimary
                    )
                }
                if (!biometricsSupported && method == "Fingerprint Only") {
                    Text(
                        text = "No biometrics detected. Verify using your device screen lock.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        }

        if (isUnlockingZoom) {
            val currentBaseDp = lerp(64.dp, 88.dp, clampedFlightP)
            val currentBasePx = with(density) { currentBaseDp.toPx() }
            val startCenter = if (!logoBoundsInRoot.isEmpty) {
                logoBoundsInRoot.center - containerOriginInRoot
            } else {
                Offset(containerSize.width / 2f, containerSize.height / 2f)
            }
            val visualCenter = Offset(containerSize.width / 2f, containerSize.height / 2f)
            val currentCenter = Offset(
                x = lerp(startCenter.x, visualCenter.x, flightP),
                y = lerp(startCenter.y, visualCenter.y, flightP)
            )
            val currentTopLeft = Offset(
                x = currentCenter.x - currentBasePx / 2f,
                y = currentCenter.y - currentBasePx / 2f
            )
            val slowScale = lerp(1f, 1.55f, slowExpandProgress.value.coerceIn(0f, 1f))
            val zoomScale = slowScale * lerp(1f, 18f, z * z * z)
            val zoomFade = 1f - ((z - 0.60f) / 0.40f).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isUnlockingZoom) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_shiftly_logo_mark),
                    contentDescription = "Unlocking Shiftly",
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = currentTopLeft.x.roundToInt(),
                                y = currentTopLeft.y.roundToInt()
                            )
                        }
                        .size(currentBaseDp)
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            alpha = zoomFade
                        }
                )
            }
        }
    }
}

@Composable
private fun KeypadDigitKey(
    digit: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .shiftlyPressClickable(enabled = enabled, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics { contentDescription = "Digit $digit" },
        shape = CircleShape,
        color = colors.card,
        border = BorderStroke(1.dp, GlassHairlineRim),
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp
                ).tabular(),
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun KeypadIconKey(
    @DrawableRes iconRes: Int,
    description: String,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var tapCount by remember { mutableIntStateOf(0) }
    Surface(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .shiftlyPressClickable(enabled = enabled, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                tapCount++
                onClick()
            }
            .semantics { contentDescription = description },
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            ShiftlyAnimatedIcon(
                iconRes = iconRes,
                contentDescription = description,
                tint = tint,
                triggerKey = tapCount,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

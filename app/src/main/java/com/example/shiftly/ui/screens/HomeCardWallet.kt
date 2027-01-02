package com.example.shiftly.ui.screens

import android.content.Context
import android.content.ContextWrapper
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.CardCrypto
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFrostedGlassSurface
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyScreenEntrance
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WalletBalanceCalculator
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.theme.GoogleSansFontFamily

enum class BankCardTheme(
    val key: String,
    val label: String,
    val start: Color,
    val end: Color,
    val accent: Color
) {
    NAVY("NAVY", "Navy", Color(0xFF14243D), Color(0xFF1D3557), Color(0xFF60A5FA)),
    EMERALD("EMERALD", "Emerald", Color(0xFF102A24), Color(0xFF1A4338), Color(0xFF34D399)),
    PLUM("PLUM", "Plum", Color(0xFF281A38), Color(0xFF3B2452), Color(0xFFC084FC)),
    TEAL("TEAL", "Teal", Color(0xFF102A30), Color(0xFF1B454F), Color(0xFF2DD4BF)),
    SLATE("SLATE", "Slate", Color(0xFF1C222B), Color(0xFF2A323F), Color(0xFF94A3B8)),
    CRIMSON("CRIMSON", "Crimson", Color(0xFF33181F), Color(0xFF4F222E), Color(0xFFFB7185)),
    AMBER("AMBER", "Amber", Color(0xFF2F2312), Color(0xFF4A361A), Color(0xFFFBBF24)),
    CHARCOAL("CHARCOAL", "Graphite", Color(0xFF18191D), Color(0xFF272A30), Color(0xFFD1D5DB));

    companion object {
        fun fromKey(key: String?): BankCardTheme =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: NAVY
    }
}

private val BankCardShape = RoundedCornerShape(22.dp)
private val CompactCardHeight = 158.dp
private val StackPeekOffset = 46.dp
private const val MASKED_BALANCE = "••••"

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}

internal fun canUseBiometrics(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
    val manager = context.getSystemService(BiometricManager::class.java) ?: return false
    return manager.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS
}

internal fun launchBiometricPrompt(
    context: Context,
    title: String,
    subtitle: String,
    onSuccess: () -> Unit,
    onFallbackPin: () -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onFallbackPin()
        return
    }
    val activity = context.findComponentActivity()
    if (activity == null) {
        onFallbackPin()
        return
    }
    runCatching {
        val cancellation = CancellationSignal()
        val prompt = BiometricPrompt.Builder(activity)
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButton("Use PIN", activity.mainExecutor) { _, _ ->
                onFallbackPin()
            }
            .build()
        prompt.authenticate(
            cancellation,
            activity.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED) {
                        onFallbackPin()
                    }
                }
            }
        )
    }.onFailure { onFallbackPin() }
}

private enum class PendingCardActionType { REVEAL, COPY_NUMBER, COPY_CVV, COPY_EXPIRY }

private data class PendingCardAction(
    val card: BankCardEntity,
    val type: PendingCardActionType
)

private val CardNumberVisualTransformation = VisualTransformation { text ->
    val digits = text.text
    val formatted = digits.chunked(4).joinToString(" ")
    val mapping = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
            val c = offset.coerceIn(0, digits.length)
            val spaces = if (c == 0) 0 else (c - 1) / 4
            return (c + spaces).coerceIn(0, formatted.length)
        }

        override fun transformedToOriginal(offset: Int): Int {
            val c = offset.coerceIn(0, formatted.length)
            return formatted.take(c).count { it != ' ' }.coerceIn(0, digits.length)
        }
    }
    TransformedText(AnnotatedString(formatted), mapping)
}

private val ExpiryVisualTransformation = VisualTransformation { text ->
    val digits = text.text
    val formatted = if (digits.length <= 2) digits else "${digits.take(2)}/${digits.drop(2)}"
    val mapping = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
            val c = offset.coerceIn(0, digits.length)
            val out = if (c <= 2) c else c + 1
            return out.coerceIn(0, formatted.length)
        }

        override fun transformedToOriginal(offset: Int): Int {
            val c = offset.coerceIn(0, formatted.length)
            val out = if (c <= 2) c else c - 1
            return out.coerceIn(0, digits.length)
        }
    }
    TransformedText(AnnotatedString(formatted), mapping)
}

private fun formatEditableBalance2(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(3, RoundingMode.DOWN)
    if (truncated.compareTo(BigDecimal.ZERO) == 0) return ""
    val stripped = truncated.stripTrailingZeros()
    return if (stripped.scale() <= 0) {
        stripped.toBigInteger().toString()
    } else {
        stripped.toPlainString()
    }
}

@Composable
fun HomeStackedCardWallet(
    cards: List<BankCardEntity>,
    cardLiveBalances: Map<Long, Double> = emptyMap(),
    currencySymbol: String,
    balancesHidden: Boolean,
    hasCardVaultPin: Boolean,
    onSaveCard: (
        id: Long,
        bankName: String,
        balance: Double,
        cardholderName: String,
        plainCardNumber: String,
        plainCvv: String,
        plainValidThru: String,
        style: BankCardStyleSpec,
        existing: BankCardEntity?
    ) -> Unit,
    onDeleteCard: (BankCardEntity) -> Unit,
    onRestoreCard: (BankCardEntity) -> Unit = {},
    onDecryptCard: (BankCardEntity) -> Triple<String, String, String>,
    onSetPin: (String, () -> Unit) -> Unit,
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) },
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = rememberShiftlyHaptics()

    var activeCardIndex by rememberSaveable { mutableIntStateOf(0) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var flippedCardId by remember { mutableStateOf<Long?>(null) }
    var revealedCardId by remember { mutableStateOf<Long?>(null) }
    var editingCard by remember { mutableStateOf<BankCardEntity?>(null) }
    var showAddEditSheet by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<PendingCardAction?>(null) }
    var showPinSheet by remember { mutableStateOf(false) }

    val safeActiveIndex = if (cards.isNotEmpty()) {
        ((activeCardIndex % cards.size) + cards.size) % cards.size
    } else {
        0
    }
    val latestActiveIndex by rememberUpdatedState(safeActiveIndex)
    val latestCardCount by rememberUpdatedState(cards.size)

    val switchToCard: (Int) -> Unit = { newIndex ->
        if (cards.isNotEmpty()) {
            val wrapped = ((newIndex % cards.size) + cards.size) % cards.size
            if (wrapped != safeActiveIndex) {
                activeCardIndex = wrapped
                flippedCardId = null
                revealedCardId = null
                haptics.lightTick()
            }
        }
    }

    val executeCardAction: (PendingCardAction) -> Unit = { action ->
        val (number, cvv, validThru) = onDecryptCard(action.card)
        when (action.type) {
            PendingCardActionType.REVEAL -> {
                revealedCardId = action.card.id
                flippedCardId = action.card.id
            }
            PendingCardActionType.COPY_NUMBER -> {
                if (number.isNotBlank()) {
                    clipboard.setText(AnnotatedString(CardCrypto.formatCardNumber(number)))
                    onShowMessage("Card number copied")
                } else {
                    onShowMessage("No card number saved")
                }
            }
            PendingCardActionType.COPY_CVV -> {
                if (cvv.isNotBlank()) {
                    clipboard.setText(AnnotatedString(cvv))
                    onShowMessage("CVV copied")
                } else {
                    onShowMessage("No CVV saved")
                }
            }
            PendingCardActionType.COPY_EXPIRY -> {
                if (validThru.isNotBlank()) {
                    clipboard.setText(AnnotatedString(validThru))
                    onShowMessage("Valid thru copied")
                } else {
                    onShowMessage("No valid thru saved")
                }
            }
        }
    }

    val requestProtectedAction: (BankCardEntity, PendingCardActionType) -> Unit = { card, type ->
        val action = PendingCardAction(card, type)
        if (type == PendingCardActionType.REVEAL && revealedCardId == card.id) {
            revealedCardId = null
        } else if (revealedCardId == card.id && type != PendingCardActionType.REVEAL) {
            executeCardAction(action)
        } else {
            pendingAction = action
            if (canUseBiometrics(context)) {
                launchBiometricPrompt(
                    context = context,
                    title = "Unlock card details",
                    subtitle = "Verify to view or copy protected card info",
                    onSuccess = {
                        executeCardAction(action)
                        pendingAction = null
                    },
                    onFallbackPin = { showPinSheet = true }
                )
            } else {
                showPinSheet = true
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (cards.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 82.dp)
                    .shiftlyLightCardElevation(shape = BankCardShape)
                    .clip(BankCardShape)
                    .background(colors.card, BankCardShape)
                    .border(0.5.dp, colors.divider, BankCardShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        editingCard = null
                        showAddEditSheet = true
                    }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(ShiftlyShapes.IconBadge)
                            .background(colors.inputSurface, ShiftlyShapes.IconBadge)
                            .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadge),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.CreditCard,
                            contentDescription = null,
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Text(
                        text = "Add bank or wallet card",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            lineHeight = 19.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Add,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        } else {
            val density = LocalDensity.current
            val swipeThresholdPx = remember(density) { with(density) { 42.dp.toPx() } }
            val maxDragUpPx = remember(density) { with(density) { 154.dp.toPx() } }
            val maxDragDownPx = remember(density) { with(density) { 48.dp.toPx() } }

            val visibleCount = cards.size.coerceAtMost(3)
            val totalHeight = CompactCardHeight + StackPeekOffset * (visibleCount - 1)
            val dragProgress = if (cards.size > 1 && dragOffsetY < 0f) {
                (-dragOffsetY / (swipeThresholdPx * 2f)).coerceIn(0f, 1f)
            } else {
                0f
            }

            // Build visible deck ordered from back (highest depth) to front (depth = 0)
            val deckEntries = remember(cards, safeActiveIndex, visibleCount) {
                (visibleCount - 1 downTo 0).map { depth ->
                    val actualIndex = (safeActiveIndex + depth) % cards.size
                    Triple(depth, actualIndex, cards[actualIndex])
                }
            }

            val animatedReleaseOffsetY by animateFloatAsState(
                targetValue = if (isDragging) dragOffsetY else 0f,
                animationSpec = if (isDragging) {
                    spring(dampingRatio = 1f, stiffness = 2000f)
                } else {
                    ShiftlyMotion.silkySpatialSpring()
                },
                label = "cardSwipeOffsetY"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeight)
                    .then(
                        if (cards.size > 1) {
                            Modifier.pointerInput(cards.size) {
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        isDragging = true
                                    },
                                    onDragEnd = {
                                        val count = latestCardCount
                                        val current = latestActiveIndex
                                        if (count > 1) {
                                            when {
                                                dragOffsetY <= -swipeThresholdPx -> {
                                                    activeCardIndex = (current + 1) % count
                                                    flippedCardId = null
                                                    revealedCardId = null
                                                    haptics.lightTick()
                                                }
                                                dragOffsetY >= swipeThresholdPx -> {
                                                    activeCardIndex = (current - 1 + count) % count
                                                    flippedCardId = null
                                                    revealedCardId = null
                                                    haptics.lightTick()
                                                }
                                            }
                                        }
                                        dragOffsetY = 0f
                                        isDragging = false
                                    },
                                    onDragCancel = {
                                        dragOffsetY = 0f
                                        isDragging = false
                                    },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY = (dragOffsetY + dragAmount)
                                            .coerceIn(-maxDragUpPx, maxDragDownPx)
                                    }
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
            ) {
                deckEntries.forEach { (depth, actualIndex, card) ->
                    key(card.id) {
                        val isFrontCard = depth == 0
                        val targetBaseOffsetY = StackPeekOffset * (visibleCount - 1 - depth)
                        val animatedBaseOffsetY by animateDpAsState(
                            targetValue = targetBaseOffsetY,
                            animationSpec = ShiftlyMotion.silkySpatialSpring(),
                            label = "cardStackOffset"
                        )
                        val targetScale = 1f - (depth * 0.035f)
                        val animatedBaseScale by animateFloatAsState(
                            targetValue = targetScale,
                            animationSpec = ShiftlyMotion.silkySpatialSpring(),
                            label = "cardStackScale"
                        )

                        val peekLiftPx = if (!isFrontCard) {
                            dragProgress * with(density) { StackPeekOffset.toPx() }
                        } else {
                            0f
                        }
                        val effectiveScale = when {
                            isFrontCard && animatedReleaseOffsetY < 0f -> {
                                (animatedBaseScale - dragProgress * 0.05f).coerceAtLeast(0.90f)
                            }
                            !isFrontCard -> {
                                (animatedBaseScale + dragProgress * 0.035f).coerceAtMost(1f)
                            }
                            else -> animatedBaseScale
                        }
                        val effectiveAlpha = if (isFrontCard && animatedReleaseOffsetY < 0f) {
                            (1f - dragProgress * 0.25f).coerceAtLeast(0.75f)
                        } else {
                            1f
                        }

                        val isFlipped = isFrontCard && flippedCardId == card.id
                        val isRevealed = isFrontCard && revealedCardId == card.id
                        val decrypted = remember(card, isRevealed) {
                            if (isRevealed) onDecryptCard(card) else Triple("", "", "")
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = animatedBaseOffsetY)
                                .zIndex((visibleCount - depth).toFloat())
                                .graphicsLayer {
                                    translationY = if (isFrontCard) animatedReleaseOffsetY else peekLiftPx
                                    scaleX = effectiveScale
                                    scaleY = effectiveScale
                                    alpha = effectiveAlpha
                                }
                        ) {
                            FlippableBankCard(
                                card = card,
                                displayBalance = cardLiveBalances[card.id] ?: card.balance,
                                currencySymbol = currencySymbol,
                                balancesHidden = balancesHidden,
                                isFrontCard = isFrontCard,
                                isFlipped = isFlipped,
                                isRevealed = isRevealed,
                                revealedNumber = decrypted.first,
                                revealedCvv = decrypted.second,
                                revealedValidThru = decrypted.third,
                                onTapCard = {
                                    if (!isFrontCard && cards.size > 1) {
                                        switchToCard(actualIndex)
                                    } else {
                                        haptics.lightTick()
                                        if (flippedCardId == card.id) {
                                            flippedCardId = null
                                            revealedCardId = null
                                        } else {
                                            flippedCardId = card.id
                                        }
                                    }
                                },
                                onEditClick = {
                                    haptics.lightTick()
                                    editingCard = card
                                    showAddEditSheet = true
                                },
                                onRevealToggle = {
                                    requestProtectedAction(card, PendingCardActionType.REVEAL)
                                },
                                onCopyNumber = {
                                    requestProtectedAction(card, PendingCardActionType.COPY_NUMBER)
                                },
                                onCopyCvv = {
                                    requestProtectedAction(card, PendingCardActionType.COPY_CVV)
                                },
                                onCopyExpiry = {
                                    requestProtectedAction(card, PendingCardActionType.COPY_EXPIRY)
                                }
                            )
                        }
                    }
                }
            }

            if (cards.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    cards.indices.forEach { idx ->
                        val isCurrent = idx == safeActiveIndex
                        val pillWidth by animateDpAsState(
                            targetValue = if (isCurrent) 18.dp else 5.dp,
                            animationSpec = ShiftlyMotion.silkySpatialSpring(),
                            label = "cardPagerDotWidth"
                        )
                        Box(
                            modifier = Modifier
                                .height(5.dp)
                                .width(pillWidth)
                                .clip(CircleShape)
                                .background(
                                    if (isCurrent) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f),
                                    CircleShape
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button
                                ) { switchToCard(idx) }
                        )
                    }
                }
            }
        }
    }

    if (showAddEditSheet) {
        val editingLiveBalance = editingCard?.let { cardLiveBalances[it.id] ?: it.balance }
        AddEditBankCardSheet(
            currencySymbol = currencySymbol,
            existingCard = editingCard,
            currentBalanceOverride = editingLiveBalance,
            onDismiss = { showAddEditSheet = false },
            onSave = { bank, balance, holder, number, cvv, validThru, style ->
                val adjustedBalance = if (editingCard != null && editingLiveBalance != null) {
                    val netDelta = editingLiveBalance - editingCard!!.balance
                    WalletBalanceCalculator.startingBalanceForTargetCurrent(
                        targetCurrentBalance = balance,
                        netActivityDelta = netDelta
                    )
                } else {
                    balance
                }
                onSaveCard(
                    editingCard?.id ?: 0L,
                    bank,
                    adjustedBalance,
                    holder,
                    number,
                    cvv,
                    validThru,
                    style,
                    editingCard
                )
                showAddEditSheet = false
                onShowMessage(if (editingCard == null) "Card added" else "Card updated")
            },
            onConfirmDelete = editingCard?.let { card ->
                {
                    onDeleteCard(card)
                    showAddEditSheet = false
                    if (flippedCardId == card.id) flippedCardId = null
                    if (revealedCardId == card.id) revealedCardId = null
                    onShowUndoMessage(
                        "Removed ${card.bankName}",
                        { onRestoreCard(card) },
                        {}
                    )
                }
            },
            onShowMessage = onShowMessage
        )
    }

    if (showPinSheet) {
        CardVaultPinSheet(
            hasExistingPin = hasCardVaultPin,
            onDismiss = {
                showPinSheet = false
                pendingAction = null
            },
            onCreatePin = { newPin ->
                onSetPin(newPin) {
                    showPinSheet = false
                    pendingAction?.let(executeCardAction)
                    pendingAction = null
                }
            },
            onVerifyPin = { enteredPin, onResult ->
                onVerifyPin(enteredPin) { ok ->
                    if (ok) {
                        showPinSheet = false
                        pendingAction?.let(executeCardAction)
                        pendingAction = null
                    }
                    onResult(ok)
                }
            },
            onUseBiometrics = if (canUseBiometrics(context)) {
                {
                    val action = pendingAction
                    if (action != null) {
                        showPinSheet = false
                        launchBiometricPrompt(
                            context = context,
                            title = "Unlock card details",
                            subtitle = "Verify to view or copy protected card info",
                            onSuccess = {
                                executeCardAction(action)
                                pendingAction = null
                            },
                            onFallbackPin = { showPinSheet = true }
                        )
                    }
                }
            } else null
        )
    }
}

@Composable
private fun FlippableBankCard(
    card: BankCardEntity,
    displayBalance: Double = card.balance,
    currencySymbol: String,
    balancesHidden: Boolean,
    isFrontCard: Boolean = true,
    isFlipped: Boolean,
    isRevealed: Boolean,
    revealedNumber: String,
    revealedCvv: String,
    revealedValidThru: String,
    onTapCard: () -> Unit,
    onEditClick: () -> Unit,
    onRevealToggle: () -> Unit,
    onCopyNumber: () -> Unit,
    onCopyCvv: () -> Unit,
    onCopyExpiry: () -> Unit
) {
    val style = remember(card) { BankCardStyleSpec.fromCard(card) }
    val contentColor = style.contentColor()
    val secondaryColor = style.secondaryContentColor()
    val chipFill = style.chipSurfaceColor()
    val pillFill = style.pillSurfaceColor()
    val accentColor = style.accentColor()

    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 440f),
        label = "cardFlipRotation"
    )
    val showBack = rotation > 90f

    val cardBorderColor = if (style.useDarkText()) {
        Color.Black.copy(alpha = 0.08f)
    } else {
        Color.White.copy(alpha = 0.16f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(CompactCardHeight)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(BankCardShape)
            .background(brush = style.resolvedBrush())
            .border(0.75.dp, cardBorderColor, BankCardShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onTapCard
            )
    ) {
        CardFinishOverlay(finish = style.cardFinish, useDarkText = style.useDarkText())

        if (!showBack) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 18.dp,
                        top = if (isFrontCard) 6.dp else 10.dp,
                        end = if (isFrontCard) 6.dp else 18.dp,
                        bottom = 18.dp
                    ),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val matchedFrontBrand = remember(card.bankName) { BankBrandCatalog.match(card.bankName) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (matchedFrontBrand != null) {
                            BankBrandLogo(
                                bankName = card.bankName,
                                size = if (isFrontCard) 26.dp else 24.dp,
                                cornerRadius = 7.dp
                            )
                        }
                        Text(
                            text = card.bankName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (isFrontCard) 15.5.sp else 14.5.sp,
                                lineHeight = 19.sp
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isFrontCard) {
                        var editCardTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                        IconButton(
                            onClick = {
                                editCardTap++
                                onEditClick()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(pillFill, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                ShiftlyAnimatedIcon(
                                    imageVector = PhosphorIcons.Edit,
                                    contentDescription = "Edit ${card.bankName}",
                                    tint = contentColor,
                                    triggerKey = editCardTap,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = if (balancesHidden) {
                                "•••• ${card.last4.ifBlank { "****" }}"
                            } else {
                                formatHomeCurrency(currencySymbol, displayBalance)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = secondaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val balanceStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        letterSpacing = (-0.4).sp,
                        fontFeatureSettings = "tnum"
                    )
                    ShiftlyPrivacyContent(
                        hidden = balancesHidden,
                        modifier = Modifier.weight(1f)
                    ) { hidden ->
                        if (hidden) {
                            Text(
                                text = "${currencySymbol.trim()} $MASKED_BALANCE",
                                style = balanceStyle,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            val formattedBalance = formatHomeCurrency(currencySymbol, displayBalance)
                            Text(
                                text = buildHeroCurrencyAnnotatedString(
                                    formattedAmount = formattedBalance,
                                    style = balanceStyle,
                                    decimalColor = secondaryColor
                                ),
                                style = balanceStyle,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = "•••• ${card.last4.ifBlank { "****" }}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            letterSpacing = 0.4.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = secondaryColor
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val matchedBackBrand = remember(card.bankName) { BankBrandCatalog.match(card.bankName) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (matchedBackBrand != null) {
                            BankBrandLogo(
                                bankName = card.bankName,
                                size = 18.dp,
                                cornerRadius = 5.dp
                            )
                        } else {
                            Icon(
                                imageVector = PhosphorIcons.Lock,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = card.bankName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                lineHeight = 16.sp
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 26.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(pillFill)
                            .clickable(role = Role.Button, onClick = onRevealToggle)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isRevealed) PhosphorIcons.EyeOff else PhosphorIcons.Eye,
                            contentDescription = if (isRevealed) "Hide details" else "Unlock details",
                            tint = contentColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (isRevealed) "Hide" else "Unlock",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = contentColor
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    CardSecretRow(
                        label = "Card number",
                        value = if (isRevealed && revealedNumber.isNotBlank()) {
                            CardCrypto.formatCardNumber(revealedNumber)
                        } else {
                            CardCrypto.maskCardNumber(card.last4)
                        },
                        contentColor = contentColor,
                        secondaryColor = secondaryColor,
                        containerColor = chipFill,
                        onCopy = onCopyNumber
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CardSecretRow(
                            label = "Valid thru",
                            value = if (isRevealed && revealedValidThru.isNotBlank()) {
                                revealedValidThru
                            } else {
                                CardCrypto.maskValidThru()
                            },
                            contentColor = contentColor,
                            secondaryColor = secondaryColor,
                            containerColor = chipFill,
                            onCopy = onCopyExpiry,
                            modifier = Modifier.weight(1f)
                        )
                        CardSecretRow(
                            label = "CVV",
                            value = if (isRevealed && revealedCvv.isNotBlank()) {
                                revealedCvv
                            } else {
                                CardCrypto.maskCvv()
                            },
                            contentColor = contentColor,
                            secondaryColor = secondaryColor,
                            containerColor = chipFill,
                            onCopy = onCopyCvv,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardSecretRow(
    label: String,
    value: String,
    contentColor: Color,
    secondaryColor: Color,
    containerColor: Color,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .clickable(role = Role.Button, onClick = onCopy)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ),
                color = secondaryColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = PhosphorIcons.Copy,
            contentDescription = "Copy $label",
            tint = secondaryColor,
            modifier = Modifier
                .padding(start = 5.dp)
                .size(12.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddEditBankCardSheet(
    currencySymbol: String,
    existingCard: BankCardEntity?,
    currentBalanceOverride: Double? = null,
    onDismiss: () -> Unit,
    onSave: (
        bank: String,
        balance: Double,
        holder: String,
        number: String,
        cvv: String,
        validThru: String,
        style: BankCardStyleSpec
    ) -> Unit,
    onConfirmDelete: (() -> Unit)?,
    onShowMessage: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val scrollState = rememberScrollState()
    val showTopFade by remember { derivedStateOf { scrollState.value > 4 } }

    val baseLiveBalance = currentBalanceOverride ?: existingCard?.balance ?: 0.0
    var isSetBalanceMode by remember(existingCard) { mutableStateOf(existingCard == null) }
    var addAmountText by remember(existingCard) { mutableStateOf("") }
    var bankName by remember(existingCard) { mutableStateOf(existingCard?.bankName.orEmpty()) }
    var balanceText by remember(existingCard, currentBalanceOverride) {
        val seedBalance = currentBalanceOverride ?: existingCard?.balance
        mutableStateOf(
            seedBalance?.let { formatEditableBalance2(it) }.orEmpty()
        )
    }
    val parsedAddAmount = addAmountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let {
        BigDecimal.valueOf(it).setScale(3, RoundingMode.DOWN).toDouble()
    } ?: 0.0
    var cardholder by remember(existingCard) { mutableStateOf(existingCard?.cardholderName.orEmpty()) }
    var cardNumberDigits by remember(existingCard) { mutableStateOf("") }
    var validThruDigits by remember(existingCard) { mutableStateOf("") }
    var cvv by remember(existingCard) { mutableStateOf("") }
    var cvvVisible by remember { mutableStateOf(false) }
    var expiryError by remember { mutableStateOf<String?>(null) }

    var cardStyle by remember(existingCard) {
        mutableStateOf(
            existingCard?.let { BankCardStyleSpec.fromCard(it) }
                ?: run {
                    val defaultHex = STANDARD_CARD_COLORS.first().toHexString()
                    BankCardStyleSpec(
                        themeKey = BankCardTheme.NAVY.key,
                        styleMode = CardStyleMode.SOLID,
                        primaryColorHex = defaultHex,
                        secondaryColorHex = defaultHex,
                        gradientDirection = CardGradientDirection.DIAGONAL,
                        cardFinish = CardFinish.MINIMAL,
                        textColorMode = CardTextColorMode.AUTO
                    )
                }
        )
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showBankPicker by remember { mutableStateOf(false) }

    val matchedBrand = remember(bankName) { BankBrandCatalog.match(bankName) }
    var lastAppliedBrandId by remember(existingCard) {
        mutableStateOf(existingCard?.let { BankBrandCatalog.match(it.bankName)?.id })
    }
    LaunchedEffect(matchedBrand?.id) {
        val brand = matchedBrand
        if (brand != null && brand.id != lastAppliedBrandId) {
            cardStyle = brand.defaultCardStyle()
            lastAppliedBrandId = brand.id
        } else if (brand == null) {
            lastAppliedBrandId = null
        }
    }
    val effectiveCardStyle = remember(matchedBrand, cardStyle) {
        if (matchedBrand != null && !matchedBrand.allowsColorCustomization) {
            matchedBrand.defaultCardStyle()
        } else {
            cardStyle
        }
    }
    val canCustomizeColor = matchedBrand == null || matchedBrand.allowsColorCustomization

    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val previewBalanceDisplay = remember(cleanSymbol, balanceText, existingCard, isSetBalanceMode, baseLiveBalance, parsedAddAmount) {
        if (existingCard != null && !isSetBalanceMode) {
            formatHomeCurrency(cleanSymbol, baseLiveBalance + parsedAddAmount)
        } else if (balanceText.isBlank()) {
            "${cleanSymbol}0"
        } else {
            val parsed = balanceText.toDoubleOrNull() ?: 0.0
            formatHomeCurrency(cleanSymbol, parsed)
        }
    }
    val previewLast4 = remember(cardNumberDigits, existingCard) {
        when {
            cardNumberDigits.isNotEmpty() -> cardNumberDigits.takeLast(4)
            !existingCard?.last4.isNullOrBlank() -> existingCard.last4
            else -> ""
        }
    }
    val dividerColor = colors.divider

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val view = LocalView.current
        val isDark = colors.isDark
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setDimAmount(0f)
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }

        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val backdropState = rememberShiftlyFrostedBackdropState()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .imePadding()
                .shiftlyScreenEntrance()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shiftlyFrostedBackdropSource(backdropState)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp)
                        .padding(
                            top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 8.dp,
                            bottom = navBarBottom + 96.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                        // Live preview + dedicated or customizable card colors
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BankCardPreviewFace(
                                bankName = bankName,
                                balanceDisplay = previewBalanceDisplay,
                                cardholderName = cardholder,
                                last4 = previewLast4,
                                style = effectiveCardStyle
                            )

                            if (canCustomizeColor) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val brandVariants = matchedBrand?.colorVariants.orEmpty()
                                    brandVariants.forEach { variant ->
                                        val startHex = variant.startColor.toHexString()
                                        val endHex = variant.endColor.toHexString()
                                        val isSelected = effectiveCardStyle.startColor.toHexString()
                                            .equals(startHex, ignoreCase = true) &&
                                            effectiveCardStyle.endColor.toHexString()
                                                .equals(endHex, ignoreCase = true)
                                        val checkTint = if (variant.startColor.luminance() > 0.55f) {
                                            Color(0xFF0E1015)
                                        } else {
                                            Color.White
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .clickable(role = Role.RadioButton) {
                                                    haptics.lightTick()
                                                    cardStyle = variant.toCardStyle(
                                                        themeKey = cardStyle.themeKey,
                                                        cardFinish = matchedBrand?.cardFinish ?: CardFinish.MATTE
                                                    )
                                                }
                                                .semantics {
                                                    selected = isSelected
                                                    contentDescription = variant.label
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isSelected) 32.dp else 28.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        brush = Brush.linearGradient(
                                                            listOf(variant.startColor, variant.endColor)
                                                        )
                                                    )
                                                    .border(
                                                        width = if (isSelected) 1.5.dp else 1.dp,
                                                        color = if (isSelected) {
                                                            colors.textPrimary.copy(alpha = 0.72f)
                                                        } else if (colors.isDark) {
                                                            Color.White.copy(alpha = 0.16f)
                                                        } else {
                                                            Color(0xFF1A2233).copy(alpha = 0.14f)
                                                        },
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = PhosphorIcons.Check,
                                                        contentDescription = null,
                                                        tint = checkTint,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (brandVariants.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .width(1.dp)
                                                .height(20.dp)
                                                .background(dividerColor)
                                        )
                                    }

                                    STANDARD_CARD_COLORS.forEach { swatch ->
                                        val hex = swatch.toHexString()
                                        val isSelected = effectiveCardStyle.styleMode == CardStyleMode.SOLID &&
                                            effectiveCardStyle.startColor.toHexString().equals(hex, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .clickable(role = Role.RadioButton) {
                                                    haptics.lightTick()
                                                    cardStyle = cardStyle.copy(
                                                        styleMode = CardStyleMode.SOLID,
                                                        primaryColorHex = hex,
                                                        secondaryColorHex = hex,
                                                        cardFinish = CardFinish.MINIMAL,
                                                        textColorMode = CardTextColorMode.AUTO
                                                    )
                                                }
                                                .semantics {
                                                    selected = isSelected
                                                    contentDescription = hex
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isSelected) 32.dp else 28.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch)
                                                    .border(
                                                        width = if (isSelected) 1.5.dp else 1.dp,
                                                        color = if (isSelected) {
                                                            colors.textPrimary.copy(alpha = 0.72f)
                                                        } else if (colors.isDark) {
                                                            Color.White.copy(alpha = 0.16f)
                                                        } else {
                                                            Color(0xFF1A2233).copy(alpha = 0.14f)
                                                        },
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = PhosphorIcons.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 1-tap clean bank & wallet quick picker + full bank catalog button
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(
                                    items = BankBrandCatalog.popularQuickPicks,
                                    key = { it.id }
                                ) { brand ->
                                    val isSelected = matchedBrand?.id == brand.id
                                    Row(
                                        modifier = Modifier
                                            .heightIn(min = 40.dp)
                                            .clip(ShiftlyShapes.Control)
                                            .background(
                                                color = if (isSelected) colors.azureContainer else colors.card,
                                                shape = ShiftlyShapes.Control
                                            )
                                            .clickable(role = Role.Button) {
                                                haptics.lightTick()
                                                bankName = brand.displayName
                                                cardStyle = brand.defaultCardStyle()
                                                lastAppliedBrandId = brand.id
                                            }
                                            .padding(start = 8.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        BankBrandLogo(
                                            profile = brand,
                                            size = 24.dp,
                                            cornerRadius = 6.dp
                                        )
                                        Text(
                                            text = brand.displayName,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                fontSize = 13.sp
                                            ),
                                            color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                                item(key = "all_banks_picker") {
                                    Row(
                                        modifier = Modifier
                                            .heightIn(min = 40.dp)
                                            .clip(ShiftlyShapes.Control)
                                            .background(colors.inputSurface, ShiftlyShapes.Control)
                                            .clickable(role = Role.Button) {
                                                haptics.lightTick()
                                                showBankPicker = true
                                            }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "All banks",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            ),
                                            color = colors.azureAccent,
                                            maxLines = 1
                                        )
                                        Icon(
                                            imageVector = PhosphorIcons.ChevronRight,
                                            contentDescription = null,
                                            tint = colors.iconNeutral,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Group 1: Essentials (Bank or wallet + Balance)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                .clip(ShiftlyShapes.Card)
                                .background(colors.card, ShiftlyShapes.Card)
                        ) {
                            FlatCardFieldRow(
                                label = "Bank or wallet",
                                value = bankName,
                                onValueChange = { bankName = it },
                                placeholder = "Bank or wallet",
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                trailingIcon = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (bankName.isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .clickable(role = Role.Button) { bankName = "" },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = PhosphorIcons.Close,
                                                    contentDescription = "Clear bank name",
                                                    tint = colors.textMuted,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(ShiftlyShapes.Control)
                                                .background(colors.inputSurface, ShiftlyShapes.Control)
                                                .clickable(role = Role.Button) {
                                                    haptics.lightTick()
                                                    showBankPicker = true
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Banks",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp
                                                ),
                                                color = colors.azureAccent
                                            )
                                        }
                                    }
                                }
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(dividerColor)
                            )

                            if (existingCard != null) {
                                ShiftlySlidingSegmentedControl(
                                    options = listOf(false, true),
                                    selectedOption = isSetBalanceMode,
                                    labelProvider = { setMode -> if (setMode) "Set balance" else "Add amount" },
                                    onSelect = { isSetBalanceMode = it },
                                    height = 38.dp,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                                )
                            }

                            FlatCardBalanceRow(
                                label = if (existingCard != null && !isSetBalanceMode) "Amount to add" else "Balance",
                                trailingHint = null,
                                currencySymbol = cleanSymbol,
                                value = if (existingCard != null && !isSetBalanceMode) addAmountText else balanceText,
                                onValueChange = { raw ->
                                    val filtered = ShiftlyFormatters.filterDecimalInput(raw, maxDecimalPlaces = 3)
                                    if (existingCard != null && !isSetBalanceMode) {
                                        addAmountText = filtered
                                    } else {
                                        balanceText = filtered
                                    }
                                }
                            )
                        }

                        // Group 2: Card Details
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                    .clip(ShiftlyShapes.Card)
                                    .background(colors.card, ShiftlyShapes.Card)
                            ) {
                                FlatCardFieldRow(
                                    label = "Card number",
                                    value = cardNumberDigits,
                                    onValueChange = { cardNumberDigits = CardCrypto.digitsOnly(it).take(19) },
                                    placeholder = if (existingCard != null && existingCard.last4.isNotBlank()) {
                                        "Keep ×××× ${existingCard.last4}"
                                    } else {
                                        "0000 0000 0000 0000"
                                    },
                                    tabularNumbers = true,
                                    visualTransformation = CardNumberVisualTransformation,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(dividerColor)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FlatCardFieldRow(
                                        label = "Valid thru",
                                        value = validThruDigits,
                                        onValueChange = { raw ->
                                            val d = CardCrypto.digitsOnly(raw).take(4)
                                            validThruDigits = d
                                            expiryError = if (d.length >= 2) {
                                                val mm = d.take(2).toIntOrNull() ?: 0
                                                if (mm !in 1..12) "Use month 01 to 12" else null
                                            } else {
                                                null
                                            }
                                        },
                                        placeholder = "MM/YY",
                                        errorText = expiryError,
                                        tabularNumbers = true,
                                        visualTransformation = ExpiryVisualTransformation,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(44.dp)
                                            .background(dividerColor)
                                    )

                                    FlatCardFieldRow(
                                        label = "CVV",
                                        value = cvv,
                                        onValueChange = { cvv = CardCrypto.digitsOnly(it).take(4) },
                                        placeholder = if (existingCard != null && existingCard.encryptedCvv.isNotBlank()) {
                                            "Keep ×××"
                                        } else {
                                            "×××"
                                        },
                                        tabularNumbers = true,
                                        visualTransformation = if (cvvVisible) {
                                            VisualTransformation.None
                                        } else {
                                            PasswordVisualTransformation()
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        trailingIcon = {
                                            var cvvTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .clickable(role = Role.Button) {
                                                        cvvTap++
                                                        haptics.lightTick()
                                                        cvvVisible = !cvvVisible
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                ShiftlyAnimatedIcon(
                                                    imageVector = if (cvvVisible) {
                                                        PhosphorIcons.EyeOff
                                                    } else {
                                                        PhosphorIcons.Eye
                                                    },
                                                    contentDescription = if (cvvVisible) "Hide CVV" else "Show CVV",
                                                    tint = colors.iconNeutral,
                                                    triggerKey = cvvTap,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(dividerColor)
                                )

                                FlatCardFieldRow(
                                    label = "Cardholder",
                                    value = cardholder,
                                    onValueChange = { cardholder = it },
                                    placeholder = "Full name",
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                                )
                            }
                        }
                }
            }

            // Frosted glass top bar matching Tools/Home/Activity screens
            ShiftlyFrostedSubScreenTopBar(
                title = if (existingCard == null) "Add card" else "Edit card",
                backdropState = backdropState,
                isScrolled = showTopFade,
                onBack = {
                    haptics.lightTick()
                    onDismiss()
                },
                trailing = if (onConfirmDelete != null) {
                    {
                        IconButton(
                            onClick = {
                                haptics.lightTick()
                                showDeleteConfirm = true
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.DeleteOutline,
                                contentDescription = "Delete card",
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                } else {
                    null
                },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Frosted glass pinned bottom save bar
            ShiftlyFrostedGlassSurface(
                backdropState = backdropState,
                frostProgress = 1f,
                showTopHairline = true,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                        ShiftlyBlueSaveButton(
                            text = when {
                                existingCard == null -> "Save card"
                                !isSetBalanceMode && parsedAddAmount > 0.0 -> "Add ${formatHomeCurrency(cleanSymbol, parsedAddAmount)}"
                                else -> "Save changes"
                            },
                            onClick = {
                                if (validThruDigits.isNotEmpty()) {
                                    if (validThruDigits.length < 4) {
                                        expiryError = "Enter MM/YY"
                                        onShowMessage("Enter a valid expiry date (MM/YY)")
                                        return@ShiftlyBlueSaveButton
                                    }
                                    val mm = validThruDigits.take(2).toIntOrNull() ?: 0
                                    if (mm !in 1..12) {
                                        expiryError = "Use month 01 to 12"
                                        onShowMessage("Use month 01 to 12")
                                        return@ShiftlyBlueSaveButton
                                    }
                                }
                                haptics.confirm()
                                val formattedExpiry = if (validThruDigits.length == 4) {
                                    "${validThruDigits.take(2)}/${validThruDigits.drop(2)}"
                                } else {
                                    ""
                                }
                                val parsedBalance = if (existingCard != null && !isSetBalanceMode) {
                                    BigDecimal.valueOf(baseLiveBalance + parsedAddAmount)
                                        .setScale(3, RoundingMode.DOWN)
                                        .toDouble()
                                } else {
                                    balanceText.toDoubleOrNull()?.let {
                                        BigDecimal.valueOf(it).setScale(3, RoundingMode.DOWN).toDouble()
                                    } ?: 0.0
                                }

                                onSave(
                                    bankName.trim().ifBlank { "Bank Card" },
                                    parsedBalance,
                                    cardholder.trim(),
                                    cardNumberDigits,
                                    cvv,
                                    formattedExpiry,
                                    effectiveCardStyle
                                )
                            }
                        )
                    }
                }
            }
        }

    if (showBankPicker) {
        BankBrandPickerSheet(
            selectedBrandId = matchedBrand?.id,
            onSelect = { brand ->
                haptics.lightTick()
                bankName = brand.displayName
                cardStyle = brand.defaultCardStyle()
                lastAppliedBrandId = brand.id
                showBankPicker = false
            },
            onDismiss = { showBankPicker = false }
        )
    }

    if (showDeleteConfirm && existingCard != null && onConfirmDelete != null) {
        ShiftlyDeleteConfirmDialog(
            title = "Delete card?",
            message = "Remove ${existingCard.bankName}?",
            confirmLabel = "Delete",
            onConfirm = {
                showDeleteConfirm = false
                onConfirmDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BankBrandPickerSheet(
    selectedBrandId: String?,
    onSelect: (BankBrandProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filteredBrands = remember(query) {
        val needle = query.trim().lowercase(Locale.ROOT)
        if (needle.isEmpty()) {
            BankBrandCatalog.allOrderedForPicker
        } else {
            BankBrandCatalog.allOrderedForPicker.filter { brand ->
                brand.displayName.lowercase(Locale.ROOT).contains(needle) ||
                    brand.aliases.any { it.contains(needle) }
            }
        }
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = false,
        verticalSpacing = 12.dp
    ) {
        com.example.shiftly.ui.components.ShiftlySheetHeader(title = "Select bank")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .clip(CircleShape)
                .background(colors.inputSurface, CircleShape)
                .border(0.5.dp, colors.divider, CircleShape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = PhosphorIcons.Search,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(18.dp)
            )
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.azureAccent),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search bank or wallet",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 14.sp
                                ),
                                color = colors.textMuted,
                                maxLines = 1
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier.weight(1f)
            )
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { query = "" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Clear search",
                        tint = colors.textMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (filteredBrands.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matching bank",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 14.sp
                    ),
                    color = colors.textMuted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(
                    items = filteredBrands,
                    key = { it.id }
                ) { brand ->
                    val isSelected = brand.id == selectedBrandId
                    val swatchColors = remember(brand.id) {
                        if (brand.colorVariants.isNotEmpty()) {
                            brand.colorVariants.take(4).map { it.startColor to it.endColor }
                        } else {
                            listOf(brand.primaryColor to brand.secondaryColor)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ShiftlyShapes.Control)
                            .background(
                                color = if (isSelected) colors.azureContainer else Color.Transparent,
                                shape = ShiftlyShapes.Control
                            )
                            .clickable(role = Role.Button) { onSelect(brand) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BankBrandLogo(
                            profile = brand,
                            size = 34.dp,
                            cornerRadius = 9.dp
                        )
                        Text(
                            text = brand.displayName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 15.sp
                            ),
                            color = if (isSelected) colors.azureAccent else colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            swatchColors.forEach { (start, end) ->
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(start, end)))
                                        .border(
                                            width = 0.75.dp,
                                            color = colors.textPrimary.copy(alpha = 0.14f),
                                            shape = CircleShape
                                        )
                                )
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = PhosphorIcons.Check,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(16.dp)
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
private fun FlatCardFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    tabularNumbers: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val inputStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = if (tabularNumbers) "tnum" else null,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = if (trailingIcon != null) 8.dp else 16.dp,
                top = 12.dp,
                bottom = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = if (errorText != null) colors.coralTextOnSurface else colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = inputStyle,
                cursorBrush = SolidColor(colors.azureAccent),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty() && placeholder.isNotBlank()) {
                            Text(
                                text = placeholder,
                                style = inputStyle.copy(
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
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 11.sp
                    ),
                    color = colors.coralTextOnSurface
                )
            }
        }

        if (trailingIcon != null) {
            trailingIcon()
        }
    }
}

@Composable
private fun FlatCardBalanceRow(
    label: String,
    currencySymbol: String,
    value: String,
    onValueChange: (String) -> Unit,
    trailingHint: String? = null
) {
    val colors = ShiftlyColors.current
    val balanceStyle = MaterialTheme.typography.headlineSmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum",
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.textSecondary
            )
            if (trailingHint != null) {
                Text(
                    text = trailingHint,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (trailingHint.startsWith("New total")) colors.azureAccent else colors.textMuted,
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
                text = currencySymbol,
                style = balanceStyle.copy(
                    color = if (value.isEmpty()) colors.textMuted else colors.textPrimary
                )
            )
            Spacer(modifier = Modifier.width(3.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = balanceStyle,
                cursorBrush = SolidColor(colors.azureAccent),
                visualTransformation = ShiftlyThousandsVisualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = "0",
                                style = balanceStyle.copy(color = colors.textMuted),
                                maxLines = 1
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier.weight(1f)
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
                        contentDescription = "Clear balance",
                        tint = colors.textMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CardVaultPinSheet(
    hasExistingPin: Boolean,
    onDismiss: () -> Unit,
    onCreatePin: (String) -> Unit,
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit,
    onUseBiometrics: (() -> Unit)?
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = rememberShiftlyHaptics()

    val sheetBackground = colors.sheetSurface
    val keyFill = colors.inputSurface

    var enteredPin by remember { mutableStateOf("") }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val title = when {
        !hasExistingPin && firstSetupPin == null -> "Create 4-digit PIN"
        !hasExistingPin -> "Confirm PIN"
        else -> "Enter PIN"
    }

    val handleDigit: (String) -> Unit = { digit ->
        if (enteredPin.length < 4) {
            errorText = null
            val next = enteredPin + digit
            enteredPin = next
            haptics.lightTick()
            if (next.length == 4) {
                if (!hasExistingPin) {
                    if (firstSetupPin == null) {
                        firstSetupPin = next
                        enteredPin = ""
                    } else if (firstSetupPin == next) {
                        onCreatePin(next)
                    } else {
                        errorText = "PINs do not match"
                        firstSetupPin = null
                        enteredPin = ""
                    }
                } else {
                    onVerifyPin(next) { ok ->
                        if (!ok) {
                            errorText = "Incorrect PIN"
                            enteredPin = ""
                        }
                    }
                }
            }
        }
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = false,
        verticalSpacing = 16.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            com.example.shiftly.ui.components.ShiftlySheetHeader(title = title)

            val pinShakeX = remember { androidx.compose.animation.core.Animatable(0f) }
            LaunchedEffect(errorText) {
                if (errorText != null) {
                    pinShakeX.snapTo(0f)
                    pinShakeX.animateTo(-14f, tween(55, easing = ShiftlyMotion.FluidEasing))
                    pinShakeX.animateTo(12f, tween(60, easing = ShiftlyMotion.FluidEasing))
                    pinShakeX.animateTo(-7f, tween(55, easing = ShiftlyMotion.FluidEasing))
                    pinShakeX.animateTo(0f, ShiftlyMotion.fluidSpring())
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.graphicsLayer { translationX = pinShakeX.value }
            ) {
                repeat(4) { index ->
                    val filled = index < enteredPin.length
                    val dotScaleState = animateFloatAsState(
                        targetValue = if (filled) 1.18f else 1f,
                        animationSpec = ShiftlyMotion.snappyControlSpring(),
                        label = "pinDotScale_$index"
                    )
                    val dotColor by androidx.compose.animation.animateColorAsState(
                        targetValue = if (filled) colors.azureAccent else colors.progressTrack,
                        animationSpec = ShiftlyMotion.colorTween(),
                        label = "pinDotColor_$index"
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .graphicsLayer {
                                val s = dotScaleState.value
                                scaleX = s
                                scaleY = s
                            }
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = GoogleSansFontFamily),
                    color = colors.coralBright
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("BIO", "0", "DEL")
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row.forEach { key ->
                            when (key) {
                                "BIO" -> {
                                    if (onUseBiometrics != null && hasExistingPin) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .background(colors.navActivePillFill)
                                                .clickable(role = Role.Button, onClick = onUseBiometrics),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = PhosphorIcons.Fingerprint,
                                                contentDescription = "Use biometrics",
                                                tint = colors.iconNeutral,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(64.dp))
                                    }
                                }
                                "DEL" -> {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .clickable(role = Role.Button) {
                                                if (enteredPin.isNotEmpty()) {
                                                    haptics.lightTick()
                                                    enteredPin = enteredPin.dropLast(1)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.Backspace,
                                            contentDescription = "Backspace",
                                            tint = colors.iconNeutral,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                else -> {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(keyFill)
                                            .clickable(role = Role.Button) { handleDigit(key) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colors.textPrimary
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
}

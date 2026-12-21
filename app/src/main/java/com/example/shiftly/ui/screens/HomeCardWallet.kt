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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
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
import androidx.compose.ui.zIndex
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.CardCrypto
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal
import java.math.RoundingMode
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.SpaceGroteskFontFamily
import com.example.shiftly.ui.theme.DmSansFontFamily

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

private val BankCardShape = RoundedCornerShape(18.dp)
private val CompactCardHeight = 132.dp
private val StackPeekOffset = 11.dp
private const val MASKED_BALANCE = "•••••"

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}

private fun canUseBiometrics(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
    val manager = context.getSystemService(BiometricManager::class.java) ?: return false
    return manager.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS
}

private fun launchBiometricPrompt(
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
    val truncated = BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN)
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Wallet",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 16.sp
                    ),
                    color = colors.textMuted,
                    modifier = Modifier.semantics { heading() }
                )
                if (cards.size > 1) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.inputSurface)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${safeActiveIndex + 1} / ${cards.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        editingCard = null
                        showAddEditSheet = true
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Add,
                    contentDescription = "Add card",
                    tint = colors.azureAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Add",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = colors.azureAccent
                )
            }
        }

        if (cards.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .oledFlatSurface(
                        shape = RoundedCornerShape(24.dp),
                        backgroundColor = colors.card,
                        borderColor = Color.Transparent
                    )
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        editingCard = null
                        showAddEditSheet = true
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.CreditCard,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Add bank or wallet card",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Encrypted",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontSize = 11.sp
                    ),
                    color = colors.textSecondary
                )
            }
        } else {
            val density = LocalDensity.current
            val swipeThresholdPx = remember(density) { with(density) { 42.dp.toPx() } }
            val maxDragUpPx = remember(density) { with(density) { 128.dp.toPx() } }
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
                    spring(dampingRatio = 1f, stiffness = 1800f)
                } else {
                    spring(dampingRatio = 0.78f, stiffness = 460f)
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
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                            label = "cardStackOffset"
                        )
                        val targetScale = 1f - (depth * 0.045f)
                        val animatedBaseScale by animateFloatAsState(
                            targetValue = targetScale,
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                            label = "cardStackScale"
                        )

                        val peekLiftPx = if (!isFrontCard) {
                            dragProgress * with(density) { StackPeekOffset.toPx() }
                        } else {
                            0f
                        }
                        val effectiveScale = when {
                            isFrontCard && animatedReleaseOffsetY < 0f -> {
                                (animatedBaseScale - dragProgress * 0.06f).coerceAtLeast(0.88f)
                            }
                            !isFrontCard -> {
                                (animatedBaseScale + dragProgress * 0.045f).coerceAtMost(1f)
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
                                currencySymbol = currencySymbol,
                                balancesHidden = balancesHidden,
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
        }
    }

    if (showAddEditSheet) {
        AddEditBankCardSheet(
            currencySymbol = currencySymbol,
            existingCard = editingCard,
            onDismiss = { showAddEditSheet = false },
            onSave = { bank, balance, holder, number, cvv, validThru, style ->
                onSaveCard(
                    editingCard?.id ?: 0L,
                    bank,
                    balance,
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
    currencySymbol: String,
    balancesHidden: Boolean,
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
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "cardFlipRotation"
    )
    val showBack = rotation > 90f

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
                    .padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = card.bankName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 18.sp
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Edit,
                            contentDescription = "Edit ${card.bankName}",
                            tint = secondaryColor,
                            modifier = Modifier.size(16.dp)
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
                    Text(
                        text = if (balancesHidden) {
                            "$currencySymbol $MASKED_BALANCE"
                        } else {
                            formatHomeCurrency(currencySymbol, card.balance)
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "•••• ${card.last4.ifBlank { "****" }}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Lock,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = card.bankName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SpaceGroteskFontFamily,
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
                            .clip(RoundedCornerShape(8.dp))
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
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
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
            .clip(RoundedCornerShape(8.dp))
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
                    fontFamily = DmSansFontFamily,
                    fontSize = 9.sp,
                    lineHeight = 11.sp
                ),
                color = secondaryColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val showTopFade by remember { derivedStateOf { scrollState.value > 4 } }

    val sheetBackground = colors.sheetSurface
    val flatInputFill = colors.inputSurface

    var bankName by remember(existingCard) { mutableStateOf(existingCard?.bankName.orEmpty()) }
    var balanceText by remember(existingCard) {
        mutableStateOf(
            existingCard?.balance?.let { formatEditableBalance2(it) }.orEmpty()
        )
    }
    var cardholder by remember(existingCard) { mutableStateOf(existingCard?.cardholderName.orEmpty()) }
    var cardNumberDigits by remember(existingCard) { mutableStateOf("") }
    var validThruDigits by remember(existingCard) { mutableStateOf("") }
    var cvv by remember(existingCard) { mutableStateOf("") }
    var cvvVisible by remember { mutableStateOf(false) }
    var expiryError by remember { mutableStateOf<String?>(null) }

    var cardStyle by remember(existingCard) {
        mutableStateOf(
            existingCard?.let { BankCardStyleSpec.fromCard(it) }
                ?: BankCardStyleSpec.fromPreset(BankCardTheme.NAVY)
        )
    }
    var showColorPicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val previewBalanceDisplay = remember(cleanSymbol, balanceText) {
        if (balanceText.isBlank()) {
            "${cleanSymbol}0"
        } else {
            val parsed = balanceText.toDoubleOrNull() ?: 0.0
            formatHomeCurrency(cleanSymbol, parsed)
        }
    }
    val previewLast4 = remember(cardNumberDigits, existingCard) {
        when {
            cardNumberDigits.isNotEmpty() -> cardNumberDigits.takeLast(4)
            !existingCard?.last4.isNullOrBlank() -> existingCard!!.last4
            else -> ""
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBackground,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.dragHandle)
            )
        },
        shape = SmokedSheetTopShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Sticky Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingCard == null) "Add card" else "Edit card",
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onConfirmDelete != null) {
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
                                tint = colors.coralBright.copy(alpha = 0.85f),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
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
                            tint = colors.textSecondary
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Live preview
                    BankCardPreviewFace(
                        bankName = bankName,
                        balanceDisplay = previewBalanceDisplay,
                        cardholderName = cardholder,
                        last4 = previewLast4,
                        style = cardStyle
                    )

                    // Bank or wallet name
                    FlatLabeledField(
                        label = "Bank or wallet name",
                        value = bankName,
                        onValueChange = { bankName = it },
                        placeholder = "e.g. GCash, BDO, Maya",
                        fillColor = flatInputFill,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )

                    // Balance
                    FlatLabeledField(
                        label = "Balance",
                        value = balanceText,
                        onValueChange = {
                            balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2)
                        },
                        placeholder = "0",
                        prefix = cleanSymbol,
                        fillColor = flatInputFill,
                        tabularNumbers = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    // Cardholder name
                    FlatLabeledField(
                        label = "Cardholder name",
                        value = cardholder,
                        onValueChange = { cardholder = it },
                        placeholder = "Optional",
                        fillColor = flatInputFill,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )

                    // Card number
                    FlatLabeledField(
                        label = "Card number",
                        value = cardNumberDigits,
                        onValueChange = { cardNumberDigits = CardCrypto.digitsOnly(it).take(19) },
                        placeholder = if (existingCard != null && existingCard.last4.isNotBlank()) {
                            "Keep •••• ${existingCard.last4}"
                        } else {
                            "0000 0000 0000 0000"
                        },
                        fillColor = flatInputFill,
                        tabularNumbers = true,
                        visualTransformation = CardNumberVisualTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Valid thru & CVV row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        FlatLabeledField(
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
                            fillColor = flatInputFill,
                            tabularNumbers = true,
                            visualTransformation = ExpiryVisualTransformation,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )

                        FlatLabeledField(
                            label = "CVV",
                            value = cvv,
                            onValueChange = { cvv = CardCrypto.digitsOnly(it).take(4) },
                            placeholder = if (existingCard != null && existingCard.encryptedCvv.isNotBlank()) {
                                "Keep •••"
                            } else {
                                "•••"
                            },
                            fillColor = flatInputFill,
                            tabularNumbers = true,
                            visualTransformation = if (cvvVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        haptics.lightTick()
                                        cvvVisible = !cvvVisible
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (cvvVisible) {
                                            PhosphorIcons.EyeOff
                                        } else {
                                            PhosphorIcons.Eye
                                        },
                                        contentDescription = if (cvvVisible) "Hide CVV" else "Show CVV",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Card color swatches + "+" custom picker
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Card color",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BankCardTheme.entries.forEach { theme ->
                                val isSelected = !cardStyle.isCustom && cardStyle.themeKey.equals(theme.key, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.RadioButton) {
                                            haptics.lightTick()
                                            cardStyle = BankCardStyleSpec.fromPreset(theme)
                                        }
                                        .semantics {
                                            selected = isSelected
                                            contentDescription = theme.label
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (isSelected) 38.dp else 34.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(theme.start, theme.end))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = PhosphorIcons.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Custom "+" swatch button
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        haptics.lightTick()
                                        showColorPicker = true
                                    }
                                    .semantics { contentDescription = "Custom color picker" },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (cardStyle.isCustom) flatInputFill else flatInputFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (cardStyle.isCustom) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(cardStyle.resolvedBrush()),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = PhosphorIcons.Add,
                                                contentDescription = null,
                                                tint = cardStyle.contentColor(),
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = PhosphorIcons.Add,
                                            contentDescription = null,
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (cardStyle.isCustom) {
                            val modeLabel = cardStyle.styleMode.label
                            val finishLabel = cardStyle.cardFinish.label
                            val hexSummary = if (cardStyle.styleMode == CardStyleMode.SOLID) {
                                cardStyle.startColor.toHexString()
                            } else {
                                "${cardStyle.startColor.toHexString()} → ${cardStyle.endColor.toHexString()}"
                            }
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(flatInputFill)
                                    .clickable(role = Role.Button) {
                                        haptics.lightTick()
                                        showColorPicker = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(cardStyle.resolvedBrush())
                                )
                                Text(
                                    text = "$modeLabel · $finishLabel · $hexSummary",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = DmSansFontFamily,
                                        fontSize = 11.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Text(
                        text = "Card number, valid thru, and CVV stay encrypted on your device and are never included in plain JSON backups.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = colors.textMuted
                    )
                }

                // Sticky top fade when scrolling
                if (showTopFade) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(sheetBackground, Color.Transparent)
                                )
                            )
                    )
                }
            }

            // Pinned Save button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sheetBackground)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = {
                        if (validThruDigits.isNotEmpty()) {
                            if (validThruDigits.length < 4) {
                                expiryError = "Enter MM/YY"
                                return@Button
                            }
                            val mm = validThruDigits.take(2).toIntOrNull() ?: 0
                            if (mm !in 1..12) {
                                expiryError = "Use month 01 to 12"
                                return@Button
                            }
                        }
                        haptics.lightTick()
                        val formattedExpiry = if (validThruDigits.length == 4) {
                            "${validThruDigits.take(2)}/${validThruDigits.drop(2)}"
                        } else {
                            ""
                        }
                        val parsedBalance = balanceText.toDoubleOrNull()?.let {
                            BigDecimal.valueOf(it).setScale(2, RoundingMode.DOWN).toDouble()
                        } ?: 0.0

                        onSave(
                            bankName.trim().ifBlank { "Bank Card" },
                            parsedBalance,
                            cardholder.trim(),
                            cardNumberDigits,
                            cvv,
                            formattedExpiry,
                            cardStyle
                        )
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAccent
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Save card",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }
    }

    if (showColorPicker) {
        CardColorPickerSheet(
            initialStyle = cardStyle,
            previewBankName = bankName,
            previewBalanceDisplay = previewBalanceDisplay,
            previewCardholderName = cardholder,
            previewLast4 = previewLast4,
            onDismiss = { showColorPicker = false },
            onApply = { updated ->
                cardStyle = updated
                showColorPicker = false
            },
            onShowMessage = onShowMessage
        )
    }

    if (showDeleteConfirm && existingCard != null && onConfirmDelete != null) {
        ShiftlyDeleteConfirmDialog(
            title = "Delete card?",
            message = "Remove ${existingCard.bankName} from your wallet? You can undo right after.",
            confirmLabel = "Delete",
            onConfirm = {
                showDeleteConfirm = false
                onConfirmDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun FlatLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fillColor: Color,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    errorText: String? = null,
    tabularNumbers: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
            color = if (errorText != null) colors.coralBright else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(fillColor)
                .padding(start = 14.dp, end = if (trailingIcon != null) 2.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!prefix.isNullOrEmpty()) {
                Text(
                    text = prefix,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        fontFeatureSettings = if (tabularNumbers) "tnum" else null
                    ),
                    color = if (value.isEmpty()) colors.textMuted else colors.textPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = DmSansFontFamily,
                            fontSize = 15.sp,
                            fontFeatureSettings = if (tabularNumbers) "tnum" else null
                        ),
                        color = colors.textMuted.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        fontFeatureSettings = if (tabularNumbers) "tnum" else null,
                        color = colors.textPrimary
                    ),
                    cursorBrush = SolidColor(colors.azureAccent),
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (trailingIcon != null) {
                trailingIcon()
            }
        }

        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSansFontFamily,
                    fontSize = 11.sp
                ),
                color = colors.coralBright
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardVaultPinSheet(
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
        !hasExistingPin && firstSetupPin == null -> "Create 4-digit card PIN"
        !hasExistingPin -> "Confirm card PIN"
        else -> "Enter card PIN"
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBackground,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.dragHandle)
            )
        },
        shape = SmokedSheetTopShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { index ->
                    val filled = index < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (filled) colors.azureAccent else colors.progressTrack)
                    )
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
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
                                                tint = colors.azureAccent,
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
                                            tint = colors.textSecondaryStrong,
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
                                                fontFamily = SpaceGroteskFontFamily,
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

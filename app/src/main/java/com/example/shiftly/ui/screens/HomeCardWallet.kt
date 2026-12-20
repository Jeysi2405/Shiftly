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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.CardCrypto
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.utils.ShiftlyFormatters
import kotlinx.coroutines.launch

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
        colorTheme: String,
        existing: BankCardEntity?
    ) -> Unit,
    onDeleteCard: (BankCardEntity) -> Unit,
    onDecryptCard: (BankCardEntity) -> Triple<String, String, String>,
    onSetPin: (String, () -> Unit) -> Unit,
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = rememberShiftlyHaptics()

    var isFanned by remember { mutableStateOf(false) }
    var flippedCardId by remember { mutableStateOf<Long?>(null) }
    var revealedCardId by remember { mutableStateOf<Long?>(null) }
    var editingCard by remember { mutableStateOf<BankCardEntity?>(null) }
    var showAddEditSheet by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<PendingCardAction?>(null) }
    var showPinSheet by remember { mutableStateOf(false) }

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
                    title = "Unlock Card Details",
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
                    text = "CARD WALLET",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = colors.textMuted,
                    modifier = Modifier.semantics { heading() }
                )
                if (cards.size > 1) {
                    Text(
                        text = if (isFanned) "Tap to stack" else "${cards.size} cards",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontSize = 11.sp
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) {
                                haptics.lightTick()
                                isFanned = !isFanned
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 32.dp)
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
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Add card",
                    tint = colors.azureAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Add",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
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
                        borderColor = colors.border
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
                        imageVector = Icons.Outlined.CreditCard,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Add bank or wallet card",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = TikTokSansFontFamily,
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
                        fontFamily = TikTokSansFontFamily,
                        fontSize = 11.sp
                    ),
                    color = colors.textSecondary
                )
            }
        } else if (isFanned && cards.size > 1) {
            val pagerState = rememberPagerState(pageCount = { cards.size })
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(end = 24.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { index ->
                    val card = cards[index]
                    val isFlipped = flippedCardId == card.id
                    val isRevealed = revealedCardId == card.id
                    val decrypted = remember(card, isRevealed) {
                        if (isRevealed) onDecryptCard(card) else Triple("", "", "")
                    }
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
                            haptics.lightTick()
                            if (flippedCardId == card.id) {
                                flippedCardId = null
                                revealedCardId = null
                            } else {
                                flippedCardId = card.id
                            }
                        },
                        onEditClick = {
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    cards.forEachIndexed { i, _ ->
                        val active = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(5.dp)
                                .width(if (active) 16.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (active) colors.azureAccent else colors.textMuted.copy(alpha = 0.35f))
                        )
                    }
                }
            }
        } else {
            val topIndex = cards.lastIndex
            val stackCount = cards.size.coerceAtMost(4)
            val peekOffset = 18.dp
            val totalHeight = 186.dp + peekOffset * (stackCount - 1)
            val visibleCards = cards.takeLast(stackCount)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeight)
                    .pointerInput(cards.size) {
                        if (cards.size > 1) {
                            var dragged = 0f
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (kotlin.math.abs(dragged) > 48f) {
                                        isFanned = true
                                    }
                                    dragged = 0f
                                },
                                onDragCancel = { dragged = 0f }
                            ) { _, dragAmount ->
                                dragged += dragAmount
                            }
                        }
                    }
            ) {
                visibleCards.forEachIndexed { stackPos, card ->
                    val reversePos = visibleCards.lastIndex - stackPos
                    val isTopCard = stackPos == visibleCards.lastIndex
                    val yOffset by animateDpAsState(
                        targetValue = peekOffset * reversePos,
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                        label = "cardStackOffset"
                    )
                    val scale by animateFloatAsState(
                        targetValue = 1f - (reversePos * 0.035f),
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                        label = "cardStackScale"
                    )
                    val isFlipped = isTopCard && flippedCardId == card.id
                    val isRevealed = isTopCard && revealedCardId == card.id
                    val decrypted = remember(card, isRevealed) {
                        if (isRevealed) onDecryptCard(card) else Triple("", "", "")
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = yOffset)
                            .zIndex(stackPos.toFloat())
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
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
                                haptics.lightTick()
                                if (cards.size > 1 && !isTopCard) {
                                    isFanned = true
                                } else if (flippedCardId == card.id) {
                                    flippedCardId = null
                                    revealedCardId = null
                                } else {
                                    flippedCardId = card.id
                                }
                            },
                            onEditClick = {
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
            if (topIndex > 0 && !isFanned) {
                Text(
                    text = "Swipe or tap stack to fan out ${cards.size} cards",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontSize = 11.sp
                    ),
                    color = colors.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) {
                            haptics.lightTick()
                            isFanned = true
                        }
                )
            }
        }
    }

    if (showAddEditSheet) {
        AddEditBankCardSheet(
            currencySymbol = currencySymbol,
            existingCard = editingCard,
            onDismiss = { showAddEditSheet = false },
            onSave = { bank, balance, holder, number, cvv, validThru, themeKey ->
                onSaveCard(
                    editingCard?.id ?: 0L,
                    bank,
                    balance,
                    holder,
                    number,
                    cvv,
                    validThru,
                    themeKey,
                    editingCard
                )
                showAddEditSheet = false
                onShowMessage(if (editingCard == null) "Card added" else "Card updated")
            },
            onDelete = editingCard?.let { card ->
                {
                    onDeleteCard(card)
                    showAddEditSheet = false
                    if (flippedCardId == card.id) flippedCardId = null
                    if (revealedCardId == card.id) revealedCardId = null
                    onShowMessage("Card removed")
                }
            }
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
                            title = "Unlock Card Details",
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
    val theme = BankCardTheme.fromKey(card.colorTheme)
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
            .height(186.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(BankCardShape)
            .background(
                brush = Brush.linearGradient(colors = listOf(theme.start, theme.end))
            )
            .border(1.dp, theme.accent.copy(alpha = 0.28f), BankCardShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onTapCard
            )
    ) {
        if (!showBack) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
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
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit ${card.bankName}",
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "BALANCE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White.copy(alpha = 0.65f)
                    )
                    Text(
                        text = if (balancesHidden) {
                            "$currencySymbol $MASKED_BALANCE"
                        } else {
                            ShiftlyFormatters.formatCurrency(currencySymbol, card.balance)
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = card.cardholderName.ifBlank { "Cardholder" },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tap to flip for details",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontSize = 10.sp
                            ),
                            color = theme.accent.copy(alpha = 0.9f)
                        )
                    }
                    Text(
                        text = "•••• ${card.last4.ifBlank { "****" }}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = theme.accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = card.bankName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(role = Role.Button, onClick = onRevealToggle)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isRevealed) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (isRevealed) "Hide details" else "Unlock details",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isRevealed) "Hide" else "Unlock",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CardSecretRow(
                        label = "CARD NUMBER",
                        value = if (isRevealed && revealedNumber.isNotBlank()) {
                            CardCrypto.formatCardNumber(revealedNumber)
                        } else {
                            CardCrypto.maskCardNumber(card.last4)
                        },
                        onCopy = onCopyNumber
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CardSecretRow(
                            label = "VALID THRU",
                            value = if (isRevealed && revealedValidThru.isNotBlank()) {
                                revealedValidThru
                            } else {
                                CardCrypto.maskValidThru()
                            },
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
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.22f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontSize = 9.sp,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = onCopy,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = "Copy $label",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditBankCardSheet(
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
        themeKey: String
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var bankName by remember(existingCard) { mutableStateOf(existingCard?.bankName.orEmpty()) }
    var balanceText by remember(existingCard) {
        mutableStateOf(
            existingCard?.balance?.takeIf { it != 0.0 }
                ?.let { ShiftlyFormatters.formatEditableDecimal(it) }.orEmpty()
        )
    }
    var cardholder by remember(existingCard) { mutableStateOf(existingCard?.cardholderName.orEmpty()) }
    var cardNumber by remember(existingCard) { mutableStateOf("") }
    var cvv by remember(existingCard) { mutableStateOf("") }
    var validThru by remember(existingCard) { mutableStateOf("") }
    var selectedTheme by remember(existingCard) {
        mutableStateOf(BankCardTheme.fromKey(existingCard?.colorTheme))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingCard == null) "Add Bank Card" else "Edit Card",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = colors.textSecondary
                    )
                }
            }

            OutlinedTextField(
                value = bankName,
                onValueChange = { bankName = it },
                label = { Text("Bank or Wallet Name", fontFamily = TikTokSansFontFamily) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.azureAccent,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = balanceText,
                onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it) },
                label = { Text("Balance ($currencySymbol)", fontFamily = TikTokSansFontFamily) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.azureAccent,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = cardholder,
                onValueChange = { cardholder = it },
                label = { Text("Cardholder Name", fontFamily = TikTokSansFontFamily) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.azureAccent,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = cardNumber,
                onValueChange = { cardNumber = CardCrypto.digitsOnly(it).take(19) },
                label = {
                    Text(
                        if (existingCard != null && existingCard.last4.isNotBlank()) {
                            "Card Number (leave blank to keep •••• ${existingCard.last4})"
                        } else {
                            "Card Number (encrypted on device)"
                        },
                        fontFamily = TikTokSansFontFamily
                    )
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.azureAccent,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = validThru,
                    onValueChange = { raw ->
                        val d = CardCrypto.digitsOnly(raw).take(4)
                        validThru = if (d.length > 2) "${d.take(2)}/${d.drop(2)}" else d
                    },
                    label = { Text("MM/YY", fontFamily = TikTokSansFontFamily) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.azureAccent,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cvv,
                    onValueChange = { cvv = CardCrypto.digitsOnly(it).take(4) },
                    label = { Text("CVV", fontFamily = TikTokSansFontFamily) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.azureAccent,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Card Theme",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BankCardTheme.entries.forEach { theme ->
                        val selected = theme == selectedTheme
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(theme.start, theme.end)))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) theme.accent else colors.border,
                                    shape = CircleShape
                                )
                                .clickable { selectedTheme = theme }
                        )
                    }
                }
            }

            Text(
                text = "Card number, valid thru, and CVV stay encrypted on your device and are never included in plain JSON backups.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontSize = 11.sp
                ),
                color = colors.textMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        border = BorderStroke(1.dp, colors.coralBright.copy(alpha = 0.5f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete card",
                            tint = colors.coralBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Button(
                    onClick = {
                        onSave(
                            bankName.trim().ifBlank { "Bank Card" },
                            balanceText.toDoubleOrNull() ?: 0.0,
                            cardholder.trim(),
                            cardNumber,
                            cvv,
                            validThru,
                            selectedTheme.key
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = if (existingCard == null) "Save Card" else "Update Card",
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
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

    var enteredPin by remember { mutableStateOf("") }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val title = when {
        !hasExistingPin && firstSetupPin == null -> "Create 4-Digit Card PIN"
        !hasExistingPin -> "Confirm Card PIN"
        else -> "Enter Card PIN"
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
        containerColor = colors.cardElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TikTokSansFontFamily,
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
                            .background(if (filled) colors.azureAccent else colors.border)
                    )
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = TikTokSansFontFamily),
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
                                                imageVector = Icons.Outlined.Fingerprint,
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
                                                    enteredPin = enteredPin.dropLast(1)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Backspace,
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
                                            .background(colors.card)
                                            .border(1.dp, colors.border, CircleShape)
                                            .clickable(role = Role.Button) { handleDigit(key) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                fontWeight = FontWeight.SemiBold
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

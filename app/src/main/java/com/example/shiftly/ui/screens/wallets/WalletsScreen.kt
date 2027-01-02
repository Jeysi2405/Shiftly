package com.example.shiftly.ui.screens.wallets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.data.local.WalletEntity
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFolderSectionCard
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingAddBar
import com.example.shiftly.ui.components.ShiftlyFrostedFloatingBarBottomClearance
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.rememberAnimatedCurrencyAmount
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.AddEditBankCardSheet
import com.example.shiftly.ui.screens.BankBrandCatalog
import com.example.shiftly.ui.screens.BankBrandLogo
import com.example.shiftly.ui.screens.BankCardStyleSpec
import com.example.shiftly.ui.screens.CardFinishOverlay
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WalletBalanceCalculator
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

internal fun formatWalletEditableAmount(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(3, RoundingMode.DOWN)
    if (truncated.compareTo(BigDecimal.ZERO) == 0) return ""
    val stripped = truncated.stripTrailingZeros()
    return if (stripped.scale() <= 0) stripped.toBigInteger().toString() else stripped.toPlainString()
}

internal fun truncate2(value: Double): Double {
    if (!value.isFinite()) return 0.0
    return BigDecimal.valueOf(value).setScale(3, RoundingMode.DOWN).toDouble()
}

@Composable
fun WalletsScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShowUndoMessage: (String, () -> Unit, () -> Unit) -> Unit = { msg, _, _ -> onShowMessage(msg) }
) {
    val viewModel: WalletsViewModel = viewModel(factory = WalletsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val listState = rememberLazyListState()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()) }

    val cleanSymbol = state.currencySymbol.trim().ifEmpty { "₱" }
    val maskedText = "$cleanSymbol ••••"
    val dividerColor = colors.divider
    val cashInHandAccount = remember(state.accounts) {
        state.accounts.firstOrNull { it.isCashInHand && it.wallet != null }
    }
    val cardsTotal = remember(state.accounts) {
        state.accounts.filter { it.isCard }.sumOf { it.currentBalance }
    }
    val walletsTotal = remember(state.accounts) {
        state.accounts.filter { !it.isCard }.sumOf { it.currentBalance }
    }
    val cardsCount = remember(state.accounts) { state.accounts.count { it.isCard } }
    val walletsCount = remember(state.accounts) { state.accounts.count { !it.isCard } }

    var showNewChoiceSheet by remember { mutableStateOf(false) }
    var showAddWalletSheet by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<WalletEntity?>(null) }
    var showCardSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<BankCardEntity?>(null) }
    var showTransferSheet by remember { mutableStateOf(false) }
    var pendingDeleteWallet by remember { mutableStateOf<WalletEntity?>(null) }
    var pendingDeleteTransfer by remember { mutableStateOf<WalletTransferEntity?>(null) }

    LaunchedEffect(Unit) {
        repository.ensureDefaultWallets()
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val backdropState = rememberShiftlyFrostedBackdropState()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.canScrollBackward }
    }
    val cardShape = RoundedCornerShape(22.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shiftlyFrostedBackdropSource(backdropState)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 12.dp,
                    end = 16.dp,
                    bottom = navBarBottomPadding + ShiftlyFrostedFloatingBarBottomClearance
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Clean Total Balance Hero Card
                item(key = "wallets_hero", contentType = "wallets_hero") {
                    WalletsBalanceHeroCard(
                        totalBalance = state.totalBalance,
                        accountCount = state.accounts.size,
                        walletsTotal = walletsTotal,
                        walletsCount = walletsCount,
                        cardsTotal = cardsTotal,
                        cardsCount = cardsCount,
                        currencySymbol = cleanSymbol,
                        balancesHidden = state.balancesHidden
                    )
                }

                // 2. Clean Accounts & Wallets section (editorial header + hairline-framed card)
                item(key = "accounts_section", contentType = "accounts_section") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Accounts",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.inputSurface, CircleShape)
                                        .border(0.5.dp, colors.divider, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${state.accounts.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ).tabular(),
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            Text(
                                text = "Tap to manage",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                color = colors.textMuted
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(shape = cardShape)
                                .clip(cardShape)
                                .background(colors.card, cardShape)
                                .border(0.5.dp, colors.divider, cardShape)
                        ) {
                            state.accounts.forEachIndexed { idx, item ->
                                val card = item.bankCard
                                val wallet = item.wallet
                                val balColor = when {
                                    state.balancesHidden -> colors.textMuted
                                    item.currentBalance > 0.004 -> colors.mintTextOnSurface
                                    item.currentBalance < -0.004 -> colors.coralTextOnSurface
                                    else -> colors.textSecondary
                                }
                                val accountSubtitle = remember(item.isCashInHand, card?.last4) {
                                    when {
                                        item.isCashInHand -> "Cash on hand"
                                        card != null -> {
                                            val digits = card.last4.trim()
                                            if (digits.isNotEmpty()) "Bank card · •••• $digits" else "Bank card"
                                        }
                                        else -> "Wallet"
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 66.dp)
                                        .shiftlyPressClickable(role = Role.Button) {
                                            haptics.lightTick()
                                            if (card != null) {
                                                editingCard = card
                                                showCardSheet = true
                                            } else if (wallet != null) {
                                                editingWallet = wallet
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 12.dp)
                                    ) {
                                        val matchedBrand = remember(item.displayName) {
                                            BankBrandCatalog.match(item.displayName)
                                        }
                                        if (matchedBrand != null) {
                                            BankBrandLogo(
                                                bankName = item.displayName,
                                                size = 40.dp,
                                                cornerRadius = 12.dp
                                            )
                                        } else if (card != null) {
                                            val style = remember(card) { BankCardStyleSpec.fromCard(card) }
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 40.dp, height = 28.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(style.resolvedBrush())
                                                    .border(0.5.dp, colors.divider, RoundedCornerShape(8.dp))
                                            ) {
                                                CardFinishOverlay(
                                                    finish = style.cardFinish,
                                                    useDarkText = style.useDarkText()
                                                )
                                            }
                                        } else {
                                            val n = item.displayName.lowercase(Locale.ROOT)
                                            val icon = when {
                                                item.isCashInHand || "cash" in n -> PhosphorIcons.Payments
                                                "gcash" in n || "maya" in n || "pay" in n -> PhosphorIcons.Smartphone
                                                "bank" in n || "bdo" in n || "bpi" in n -> PhosphorIcons.AccountBalance
                                                else -> PhosphorIcons.AccountBalanceWallet
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.inputSurface, CircleShape)
                                                    .border(0.5.dp, colors.divider, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    tint = colors.iconNeutral,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }

                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = item.displayName,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.sp
                                                ),
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = accountSubtitle,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Normal,
                                                    fontSize = 12.sp
                                                ).tabular(),
                                                color = colors.textMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (state.balancesHidden) {
                                            maskedText
                                        } else {
                                            formatHomeCurrency(cleanSymbol, item.currentBalance)
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ).tabular(),
                                        color = balColor,
                                        maxLines = 1
                                    )
                                }

                                if (idx < state.accounts.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 68.dp, end = 16.dp)
                                            .height(0.5.dp)
                                            .background(dividerColor)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Recent transfers collapsible section
                if (state.transfers.isNotEmpty()) {
                    item(key = "transfers_section", contentType = "transfers_section") {
                        var isTransfersExpanded by rememberSaveable { mutableStateOf(false) }
                        val reduceMotionTx = rememberReduceMotionEnabled()
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (isTransfersExpanded) 180f else 0f,
                            animationSpec = if (reduceMotionTx) tween(0) else ShiftlyMotion.snappyControlSpring(),
                            label = "transfersChevron"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Button
                                    ) {
                                        haptics.lightTick()
                                        isTransfersExpanded = !isTransfersExpanded
                                    }
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Recent transfers",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        ),
                                        color = colors.textPrimary,
                                        modifier = Modifier.semantics { heading() }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(colors.inputSurface, CircleShape)
                                            .border(0.5.dp, colors.divider, CircleShape)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${state.transfers.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ).tabular(),
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = PhosphorIcons.ArrowDown,
                                    contentDescription = if (isTransfersExpanded) "Collapse transfers" else "Expand transfers",
                                    tint = colors.textMuted,
                                    modifier = Modifier
                                        .size(17.dp)
                                        .graphicsLayer { rotationZ = chevronRotation }
                                )
                            }

                            AnimatedVisibility(
                                visible = isTransfersExpanded,
                                enter = ShiftlyMotion.expandEnter(reduceMotionTx),
                                exit = ShiftlyMotion.shrinkExit(reduceMotionTx)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shiftlyLightCardElevation(shape = cardShape)
                                        .clip(cardShape)
                                        .background(colors.card, cardShape)
                                        .border(0.5.dp, colors.divider, cardShape)
                                ) {
                                    state.transfers.forEachIndexed { idx, tx ->
                                        val dateStr = LocalDate.ofEpochDay(tx.dateEpochDay).format(dateFormatter)
                                        val isPayrollDeposit = tx.fromWallet.equals(
                                            ShiftlyRepository.PAYROLL_DEPOSIT_SOURCE,
                                            ignoreCase = true
                                        )
                                        val isIouCredit = tx.fromWallet.equals(
                                            ShiftlyRepository.IOU_TRANSFER_PARTY,
                                            ignoreCase = true
                                        )
                                        val isIouDebit = tx.toWallet.equals(
                                            ShiftlyRepository.IOU_TRANSFER_PARTY,
                                            ignoreCase = true
                                        )
                                        val isCreditFlow = isPayrollDeposit || isIouCredit
                                        val isDebitFlow = isIouDebit
                                        val transferTitle = when {
                                            isPayrollDeposit ->
                                                "Payday → ${WalletBalanceCalculator.displayWalletLabel(tx.toWallet)}"
                                            isIouCredit ->
                                                "IOU → ${WalletBalanceCalculator.displayWalletLabel(tx.toWallet)}"
                                            isIouDebit ->
                                                "${WalletBalanceCalculator.displayWalletLabel(tx.fromWallet)} → IOU"
                                            else ->
                                                "${WalletBalanceCalculator.displayWalletLabel(tx.fromWallet)} → ${WalletBalanceCalculator.displayWalletLabel(tx.toWallet)}"
                                        }
                                        val flowAccent = when {
                                            isCreditFlow -> colors.mintBright
                                            isDebitFlow -> colors.coralBright
                                            else -> colors.azureAccent
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 60.dp)
                                                .shiftlyPressClickable(role = Role.Button) {
                                                    haptics.lightTick()
                                                    pendingDeleteTransfer = tx
                                                }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.inputSurface, CircleShape)
                                                        .border(0.5.dp, colors.divider, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = PhosphorIcons.SwapHoriz,
                                                        contentDescription = null,
                                                        tint = colors.iconNeutral,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                                Column(
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = transferTitle,
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 14.sp
                                                        ),
                                                        color = colors.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = if (tx.note.isNotBlank()) "$dateStr · ${tx.note}" else dateStr,
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontFamily = GoogleSansFontFamily,
                                                            fontSize = 12.sp
                                                        ),
                                                        color = colors.textMuted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (state.balancesHidden) {
                                                    maskedText
                                                } else {
                                                    formatHomeCurrency(
                                                        cleanSymbol,
                                                        tx.amount,
                                                        showPlus = isCreditFlow,
                                                        showMinus = isDebitFlow
                                                    )
                                                },
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                ).tabular(),
                                                color = when {
                                                    state.balancesHidden -> colors.textMuted
                                                    isCreditFlow -> colors.mintTextOnSurface
                                                    isDebitFlow -> colors.coralTextOnSurface
                                                    else -> colors.textPrimary
                                                }
                                            )
                                        }

                                        if (idx < state.transfers.lastIndex) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 64.dp, end = 16.dp)
                                                    .height(0.5.dp)
                                                    .background(dividerColor)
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

        // Frosted glass top bar with clean Transfer tonal pill
        ShiftlyFrostedSubScreenTopBar(
            title = "Wallets",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            trailing = if (state.accounts.size >= 2) {
                {
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(colors.card, CircleShape)
                            .border(0.5.dp, colors.divider, CircleShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                showTransferSheet = true
                            }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.SwapHoriz,
                            contentDescription = "Transfer between wallets",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Transfer",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            } else {
                null
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Borderless frosted glass floating bottom nav bar for + Add Wallet
        ShiftlyFrostedFloatingAddBar(
            label = "Add Wallet",
            onClick = { showNewChoiceSheet = true },
            backdropState = backdropState,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }

    // "+ Add" choice sheet: Bank card, New wallet, or Cash on hand
    if (showNewChoiceSheet) {
        NewAccountChoiceSheet(
            cashInHandBalanceLabel = cashInHandAccount?.let { cashItem ->
                if (state.balancesHidden) maskedText else formatHomeCurrency(cleanSymbol, cashItem.currentBalance)
            },
            onDismiss = { showNewChoiceSheet = false },
            onAddCard = {
                showNewChoiceSheet = false
                editingCard = null
                showCardSheet = true
            },
            onAddWallet = {
                showNewChoiceSheet = false
                editingWallet = null
                showAddWalletSheet = true
            },
            onOpenCashInHand = cashInHandAccount?.wallet?.let { cashWallet ->
                {
                    showNewChoiceSheet = false
                    editingWallet = cashWallet
                }
            }
        )
    }

    // Shared Add / Edit Bank Card sheet (with live preview & custom color picker)
    if (showCardSheet) {
        val targetCard = editingCard
        val targetCardAccount = targetCard?.let { c ->
            state.accounts.firstOrNull { it.bankCard?.id == c.id }
        }
        AddEditBankCardSheet(
            currencySymbol = cleanSymbol,
            existingCard = targetCard,
            currentBalanceOverride = targetCardAccount?.currentBalance,
            onDismiss = {
                showCardSheet = false
                editingCard = null
            },
            onSave = { bank, balance, holder, number, cvv, validThru, style ->
                val adjustedBalance = if (targetCard != null && targetCardAccount != null) {
                    WalletBalanceCalculator.startingBalanceForTargetCurrent(
                        targetCurrentBalance = balance,
                        netActivityDelta = targetCardAccount.netActivityDelta
                    )
                } else {
                    balance
                }
                viewModel.saveBankCard(
                    id = targetCard?.id ?: 0L,
                    bankName = bank,
                    balance = adjustedBalance,
                    cardholderName = holder,
                    plainCardNumber = number,
                    plainCvv = cvv,
                    plainValidThru = validThru,
                    style = style,
                    existing = targetCard
                )
                showCardSheet = false
                editingCard = null
                onShowMessage(if (targetCard == null) "Card added" else "Card updated")
            },
            onConfirmDelete = targetCard?.let { card ->
                {
                    viewModel.deleteBankCard(card)
                    showCardSheet = false
                    editingCard = null
                    onShowUndoMessage(
                        "Removed ${card.bankName}",
                        { viewModel.restoreBankCard(card) },
                        {}
                    )
                }
            },
            onShowMessage = onShowMessage
        )
    }

    // Cash in hand or regular wallet sheet
    if (showAddWalletSheet || editingWallet != null) {
        val target = editingWallet
        val targetBalanceItem = target?.let { t ->
            state.accounts.firstOrNull { it.wallet?.id == t.id }
        }
        if (target != null && target.isCashInHandWallet()) {
            CashInHandSheet(
                currencySymbol = cleanSymbol,
                balancesHidden = state.balancesHidden,
                wallet = target,
                currentBalance = targetBalanceItem?.currentBalance ?: target.initialBalance,
                onDismiss = {
                    showAddWalletSheet = false
                    editingWallet = null
                },
                onAddCash = { amountToAdd ->
                    haptics.lightTick()
                    viewModel.addCashInHand(target, amountToAdd)
                    editingWallet = null
                    onShowMessage("Added ${formatHomeCurrency(cleanSymbol, amountToAdd)} to cash on hand")
                },
                onSaveBalance = { newTargetBalance ->
                    haptics.lightTick()
                    val adjustedInitial = WalletBalanceCalculator.startingBalanceForTargetCurrent(
                        targetCurrentBalance = newTargetBalance,
                        netActivityDelta = targetBalanceItem?.netActivityDelta ?: 0.0
                    )
                    viewModel.saveWallet(target, "Cash In Hand", adjustedInitial)
                    editingWallet = null
                    onShowMessage("Cash on hand updated")
                }
            )
        } else {
            AddEditWalletSheet(
                currencySymbol = cleanSymbol,
                balancesHidden = state.balancesHidden,
                editingWallet = target,
                currentBalanceOverride = targetBalanceItem?.currentBalance,
                onDismiss = {
                    showAddWalletSheet = false
                    editingWallet = null
                },
                onAddAmount = target?.let { wallet ->
                    { amountToAdd ->
                        haptics.lightTick()
                        viewModel.addWalletAmount(wallet, amountToAdd)
                        showAddWalletSheet = false
                        editingWallet = null
                        onShowMessage("Added ${formatHomeCurrency(cleanSymbol, amountToAdd)} to ${wallet.name}")
                    }
                },
                onSave = { name, enteredBalance ->
                    haptics.lightTick()
                    val adjustedInitial = if (target != null && targetBalanceItem != null) {
                        WalletBalanceCalculator.startingBalanceForTargetCurrent(
                            targetCurrentBalance = enteredBalance,
                            netActivityDelta = targetBalanceItem.netActivityDelta
                        )
                    } else {
                        enteredBalance
                    }
                    viewModel.saveWallet(target, name, adjustedInitial)
                    showAddWalletSheet = false
                    editingWallet = null
                    onShowMessage(if (target == null) "Wallet added" else "Wallet updated")
                },
                onDelete = target?.takeIf { !it.isDefault }?.let { w ->
                    {
                        editingWallet = null
                        pendingDeleteWallet = w
                    }
                }
            )
        }
    }

    if (showTransferSheet && state.accounts.size >= 2) {
        WalletTransferSheet(
            currencySymbol = cleanSymbol,
            walletNames = state.accounts.map { it.key },
            onDismiss = { showTransferSheet = false },
            onTransfer = { from, to, amount, note ->
                haptics.lightTick()
                viewModel.transfer(from, to, amount, note)
                showTransferSheet = false
                onShowMessage("Transferred ${formatHomeCurrency(cleanSymbol, amount)}")
            }
        )
    }

    pendingDeleteWallet?.let { wallet ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete wallet?",
            message = "Remove \"${wallet.name}\"?",
            confirmLabel = "Delete",
            confirmButtonColor = colors.coralBright,
            onDismiss = { pendingDeleteWallet = null },
            onConfirm = {
                haptics.lightTick()
                viewModel.deleteWallet(wallet)
                pendingDeleteWallet = null
                onShowUndoMessage(
                    "Deleted ${wallet.name}",
                    { viewModel.restoreWallet(wallet) },
                    {}
                )
            }
        )
    }

    pendingDeleteTransfer?.let { tx ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete transfer?",
            message = "Remove this transfer?",
            confirmLabel = "Delete",
            confirmButtonColor = colors.coralBright,
            onDismiss = { pendingDeleteTransfer = null },
            onConfirm = {
                haptics.lightTick()
                viewModel.deleteTransfer(tx)
                pendingDeleteTransfer = null
                onShowMessage("Transfer deleted")
            }
        )
    }
}

@Composable
private fun WalletsBalanceHeroCard(
    totalBalance: Double,
    accountCount: Int,
    walletsTotal: Double,
    walletsCount: Int,
    cardsTotal: Double,
    cardsCount: Int,
    currencySymbol: String,
    balancesHidden: Boolean
) {
    val colors = ShiftlyColors.current
    val cardShape = RoundedCornerShape(22.dp)
    val animatedTotal = rememberAnimatedCurrencyAmount(totalBalance)
    val heroStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp
    ).tabular()
    val balanceColor = when {
        balancesHidden -> colors.textPrimary
        totalBalance < -0.004 -> colors.coralTextOnSurface
        else -> colors.textPrimary
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(shape = cardShape)
            .clip(cardShape)
            .background(colors.card, cardShape)
            .border(0.5.dp, colors.divider, cardShape)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total balance",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp
                ),
                color = colors.textSecondary
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .border(0.5.dp, colors.divider, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (accountCount == 1) "1 account" else "$accountCount accounts",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ).tabular(),
                    color = colors.textSecondary
                )
            }
        }

        ShiftlyPrivacyContent(hidden = balancesHidden) { hidden ->
            if (hidden) {
                Text(
                    text = "$currencySymbol ••••",
                    style = heroStyle,
                    color = colors.textMuted
                )
            } else {
                Text(
                    text = buildHeroCurrencyAnnotatedString(
                        formattedAmount = formatHomeCurrency(currencySymbol, animatedTotal),
                        style = heroStyle,
                        decimalColor = colors.textMuted
                    ),
                    style = heroStyle,
                    color = balanceColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (cardsCount > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(colors.divider)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (walletsCount == 1) "Wallets (1)" else "Wallets ($walletsCount)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = if (balancesHidden) "$currencySymbol ••••" else formatHomeCurrency(currencySymbol, walletsTotal),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        ).tabular(),
                        color = if (balancesHidden) colors.textMuted else colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .width(0.5.dp)
                        .height(30.dp)
                        .background(colors.divider)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (cardsCount == 1) "Bank cards (1)" else "Bank cards ($cardsCount)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = if (balancesHidden) "$currencySymbol ••••" else formatHomeCurrency(currencySymbol, cardsTotal),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        ).tabular(),
                        color = if (balancesHidden) colors.textMuted else colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

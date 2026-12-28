package com.example.shiftly.ui.screens.wallets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import com.example.shiftly.ui.theme.ShiftlyColors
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
    val maskedText = "$cleanSymbol ××××"
    val dividerColor = colors.divider
    val cashInHandAccount = remember(state.accounts) {
        state.accounts.firstOrNull { it.isCashInHand && it.wallet != null }
    }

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Total balance hero card with label outside top-left
            item(key = "total_balance_card") {
                val heroStyle = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    letterSpacing = (-0.6).sp
                ).tabular()

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total balance",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (state.accounts.size > 1) {
                            Text(
                                text = "${state.accounts.size} accounts",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.textMuted
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyCard(ShiftlyShapes.Card)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                        ) {
                            val animatedTotalBalance = rememberAnimatedCurrencyAmount(state.totalBalance)
                            ShiftlyPrivacyContent(hidden = state.balancesHidden) { hidden ->
                                Text(
                                    text = if (hidden) {
                                        AnnotatedString(maskedText)
                                    } else {
                                        buildHeroCurrencyAnnotatedString(
                                            formattedAmount = formatHomeCurrency(cleanSymbol, animatedTotalBalance),
                                            style = heroStyle,
                                            decimalColor = colors.textMuted
                                        )
                                    },
                                    style = heroStyle,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (state.accounts.size >= 2) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(dividerColor)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 46.dp)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        showTransferSheet = true
                                    }
                                    .padding(horizontal = 16.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.SwapHoriz,
                                    contentDescription = null,
                                    tint = colors.azureAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Transfer between wallets",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Accounts & wallets grouped card
            item(key = "accounts_section") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Accounts",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .semantics { heading() }
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shiftlyCard(shape = ShiftlyShapes.Card)
                    ) {
                        state.accounts.forEachIndexed { idx, item ->
                            val card = item.bankCard
                            val wallet = item.wallet
                            val balColor = when {
                                item.currentBalance > 0.004 -> colors.mintTextOnSurface
                                item.currentBalance < -0.004 -> colors.coralTextOnSurface
                                else -> colors.textMuted
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 64.dp)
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
                                        .padding(end = 10.dp)
                                ) {
                                    val matchedBrand = remember(item.displayName) {
                                        BankBrandCatalog.match(item.displayName)
                                    }
                                    if (matchedBrand != null) {
                                        BankBrandLogo(
                                            bankName = item.displayName,
                                            size = 36.dp,
                                            cornerRadius = 10.dp
                                        )
                                    } else if (card != null) {
                                        val style = remember(card) { BankCardStyleSpec.fromCard(card) }
                                        Box(
                                            modifier = Modifier
                                                .size(width = 38.dp, height = 26.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(style.resolvedBrush())
                                                .shiftlyCardDepthOutline(
                                                    RoundedCornerShape(10.dp),
                                                    ShiftlyOutlineVariant.INPUT
                                                )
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
                                            modifier = Modifier.width(38.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = colors.iconNeutral,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                        val subtitle = when {
                                            card != null && card.last4.isNotBlank() -> "×××× ${card.last4}"
                                            card != null -> "Bank card"
                                            item.isCashInHand -> "Cash"
                                            else -> "Wallet"
                                        }
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontSize = 12.sp
                                            ).tabular(),
                                            color = colors.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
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
                                    Icon(
                                        imageVector = PhosphorIcons.ChevronRight,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            if (idx < state.accounts.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .height(1.dp)
                                        .background(dividerColor)
                                )
                            }
                        }
                    }
                }
            }

            // Recent transfers inside clean flat card
            if (state.transfers.isNotEmpty()) {
                item(key = "transfers_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        var isTransfersExpanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
                        val reduceMotionTx = com.example.shiftly.ui.theme.rememberReduceMotionEnabled()
                        com.example.shiftly.ui.components.ShiftlyCollapsibleSectionHeader(
                            title = "Recent transfers",
                            countLabel = "${state.transfers.size}",
                            expanded = isTransfersExpanded,
                            onToggle = { isTransfersExpanded = !isTransfersExpanded }
                        )

                        androidx.compose.animation.AnimatedVisibility(
                            visible = isTransfersExpanded,
                            enter = com.example.shiftly.ui.theme.ShiftlyMotion.expandEnter(reduceMotionTx),
                            exit = com.example.shiftly.ui.theme.ShiftlyMotion.shrinkExit(reduceMotionTx)
                        ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyCard(ShiftlyShapes.Card)
                        ) {
                            state.transfers.forEachIndexed { idx, tx ->
                                val dateStr = LocalDate.ofEpochDay(tx.dateEpochDay).format(dateFormatter)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 58.dp)
                                        .shiftlyPressClickable(role = Role.Button) {
                                            haptics.lightTick()
                                            pendingDeleteTransfer = tx
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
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
                                    val isCreditFlow = tx.fromWallet.equals(
                                        ShiftlyRepository.PAYROLL_DEPOSIT_SOURCE,
                                        ignoreCase = true
                                    ) || tx.fromWallet.equals(
                                        ShiftlyRepository.IOU_TRANSFER_PARTY,
                                        ignoreCase = true
                                    )
                                    val isDebitFlow = tx.toWallet.equals(
                                        ShiftlyRepository.IOU_TRANSFER_PARTY,
                                        ignoreCase = true
                                    )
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
                                            .padding(horizontal = 16.dp)
                                            .height(1.dp)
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

        // Frosted glass top bar
        ShiftlyFrostedSubScreenTopBar(
            title = "Wallets",
            backdropState = backdropState,
            isScrolled = isScrolled,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Borderless frosted glass floating bottom nav bar for + Add Wallet
        ShiftlyFrostedFloatingAddBar(
            label = "Add Wallet",
            onClick = { showNewChoiceSheet = true },
            backdropState = backdropState,
            modifier = Modifier.align(Alignment.BottomCenter)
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
            message = "Delete \"${wallet.name}\"? Existing expenses will keep their history.",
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
            message = "Delete transfer ${tx.fromWallet} to ${tx.toWallet} (${formatHomeCurrency(cleanSymbol, tx.amount)})?",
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

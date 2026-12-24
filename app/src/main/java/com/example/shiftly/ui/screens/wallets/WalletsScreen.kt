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
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.AddEditBankCardSheet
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

@Immutable
data class WalletBalanceItem(
    val key: String,
    val displayName: String,
    val currentBalance: Double,
    val expensesTotal: Double = 0.0,
    val loanPaymentsTotal: Double = 0.0,
    val transfersIn: Double = 0.0,
    val transfersOut: Double = 0.0,
    val isCashInHand: Boolean = false,
    val wallet: WalletEntity? = null,
    val bankCard: BankCardEntity? = null
) {
    val isCard: Boolean get() = bankCard != null
}

internal fun WalletEntity.isCashInHandWallet(): Boolean =
    isDefault || name.equals("Cash In Hand", ignoreCase = true) || name.equals("Cash", ignoreCase = true)

@Immutable
data class WalletsUiState(
    val currencySymbol: String = "₱",
    val balancesHidden: Boolean = false,
    val totalBalance: Double = 0.0,
    val accounts: List<WalletBalanceItem> = emptyList(),
    val transfers: List<WalletTransferEntity> = emptyList()
)

class WalletsViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    private data class WalletsMeta(
        val currency: String,
        val balancesHidden: Boolean,
        val transfers: List<WalletTransferEntity>
    )

    private val metaFlow = combine(
        repository.currencySymbol,
        repository.balancesHidden,
        repository.allWalletTransfers
    ) { currency, hidden, transfers ->
        WalletsMeta(currency, hidden, transfers)
    }

    init {
        viewModelScope.launch {
            repository.ensureDefaultWallets()
        }
    }

    val uiState: StateFlow<WalletsUiState> = combine(
        metaFlow,
        repository.allWallets,
        repository.allBankCards,
        repository.allExpenses,
        repository.allInstallmentLoans
    ) { meta, wallets, bankCards, expenses, loans ->
        val allPayments = loans.flatMap { it.payments }
        val transfers = meta.transfers

        fun netFor(key: String, startingBalance: Double, isCashInHand: Boolean): WalletBalanceItem {
            val expOut = if (isCashInHand) {
                0.0
            } else {
                expenses
                    .filter { it.walletName.equals(key, ignoreCase = true) }
                    .sumOf { it.amount.coerceAtLeast(0.0) }
            }
            val loanOut = if (isCashInHand) {
                0.0
            } else {
                allPayments
                    .filter { it.walletName.equals(key, ignoreCase = true) }
                    .sumOf { it.amountPaid.coerceAtLeast(0.0) }
            }
            val txIn = transfers
                .filter {
                    it.toWallet.equals(key, ignoreCase = true) ||
                        (isCashInHand && it.toWallet.equals("Cash", ignoreCase = true))
                }
                .sumOf { it.amount.coerceAtLeast(0.0) }
            val txOut = transfers
                .filter {
                    it.fromWallet.equals(key, ignoreCase = true) ||
                        (isCashInHand && it.fromWallet.equals("Cash", ignoreCase = true))
                }
                .sumOf { it.amount.coerceAtLeast(0.0) }
            return WalletBalanceItem(
                key = key,
                displayName = if (isCashInHand) "Cash on hand" else key,
                currentBalance = startingBalance + txIn - expOut - loanOut - txOut,
                expensesTotal = expOut,
                loanPaymentsTotal = loanOut,
                transfersIn = txIn,
                transfersOut = txOut,
                isCashInHand = isCashInHand
            )
        }

        val combined = mutableListOf<WalletBalanceItem>()
        val usedKeys = mutableSetOf<String>()

        wallets.forEach { wallet ->
            val key = wallet.name.trim().ifBlank { "Cash In Hand" }
            val isCash = wallet.isCashInHandWallet()
            val calc = netFor(key, wallet.initialBalance, isCash)
            combined.add(calc.copy(wallet = wallet))
            usedKeys.add(key.lowercase(Locale.ROOT))
        }

        // Exact same bank card source & key deduplication as Home card stack, Tools tile, and Select wallet sheet
        bankCards.forEach { card ->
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
            val calc = netFor(finalKey, card.balance, isCashInHand = false)
            combined.add(calc.copy(displayName = baseName, bankCard = card))
        }

        WalletsUiState(
            currencySymbol = meta.currency,
            balancesHidden = meta.balancesHidden,
            totalBalance = combined.sumOf { it.currentBalance },
            accounts = combined,
            transfers = transfers
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WalletsUiState()
        )

    fun saveWallet(existing: WalletEntity?, name: String, initialBalance: Double) {
        viewModelScope.launch {
            repository.upsertWallet(
                existing?.copy(name = name, initialBalance = initialBalance)
                    ?: WalletEntity(name = name, initialBalance = initialBalance, isDefault = false)
            )
        }
    }

    fun restoreWallet(wallet: WalletEntity) {
        viewModelScope.launch {
            repository.upsertWallet(wallet)
        }
    }

    fun addCashInHand(wallet: WalletEntity, amountToAdd: Double) {
        if (!amountToAdd.isFinite() || amountToAdd <= 0.0) return
        viewModelScope.launch {
            repository.upsertWallet(
                wallet.copy(initialBalance = wallet.initialBalance + amountToAdd)
            )
        }
    }

    fun deleteWallet(wallet: WalletEntity) {
        viewModelScope.launch {
            repository.deleteWallet(wallet)
        }
    }

    fun saveBankCard(
        id: Long,
        bankName: String,
        balance: Double,
        cardholderName: String,
        plainCardNumber: String,
        plainCvv: String,
        plainValidThru: String,
        style: BankCardStyleSpec,
        existing: BankCardEntity?
    ) {
        viewModelScope.launch {
            repository.saveBankCard(
                id = id,
                bankName = bankName,
                balance = balance,
                cardholderName = cardholderName,
                plainCardNumber = plainCardNumber,
                plainCvv = plainCvv,
                plainValidThru = plainValidThru,
                colorTheme = style.themeKey,
                styleMode = style.styleMode.key,
                primaryColorHex = style.primaryColorHex,
                secondaryColorHex = style.secondaryColorHex,
                gradientDirection = style.gradientDirection.key,
                cardFinish = style.cardFinish.key,
                textColorMode = style.textColorMode.key,
                existing = existing
            )
        }
    }

    fun deleteBankCard(card: BankCardEntity) {
        viewModelScope.launch {
            repository.deleteBankCard(card)
        }
    }

    fun restoreBankCard(card: BankCardEntity) {
        viewModelScope.launch {
            repository.restoreBankCard(card)
        }
    }

    fun transfer(fromWallet: String, toWallet: String, amount: Double, note: String) {
        viewModelScope.launch {
            repository.transferBetweenWallets(
                fromWallet = fromWallet,
                toWallet = toWallet,
                amount = amount,
                note = note
            )
        }
    }

    fun deleteTransfer(transfer: WalletTransferEntity) {
        viewModelScope.launch {
            repository.deleteWalletTransfer(transfer)
        }
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WalletsViewModel(repository) as T
        }
    }
}

private fun formatWalletEditableAmount(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    val truncated = BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN)
    if (truncated.compareTo(BigDecimal.ZERO) == 0) return ""
    val stripped = truncated.stripTrailingZeros()
    return if (stripped.scale() <= 0) stripped.toBigInteger().toString() else stripped.toPlainString()
}

private fun truncate2(value: Double): Double {
    if (!value.isFinite()) return 0.0
    return BigDecimal.valueOf(value).setScale(2, RoundingMode.DOWN).toDouble()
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
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 68.dp,
                end = 16.dp,
                bottom = navBarBottomPadding + 96.dp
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
                        Text(
                            text = "${state.accounts.size} ${if (state.accounts.size == 1) "account" else "accounts"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.textMuted
                        )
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
                            Text(
                                text = if (state.balancesHidden) {
                                    AnnotatedString(maskedText)
                                } else {
                                    buildHeroCurrencyAnnotatedString(
                                        formattedAmount = formatHomeCurrency(cleanSymbol, state.totalBalance),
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
                        if (state.accounts.size >= 2) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        showTransferSheet = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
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
                                    text = "Transfer",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(dividerColor)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    showNewChoiceSheet = true
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Add,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add to wallets",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textPrimary,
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
                                    if (card != null) {
                                        val style = remember(card) { BankCardStyleSpec.fromCard(card) }
                                        Box(
                                            modifier = Modifier
                                                .size(width = 38.dp, height = 26.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(style.resolvedBrush())
                                                .shiftlyCardDepthOutline(
                                                    RoundedCornerShape(6.dp),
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
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(ShiftlyShapes.Chip)
                                                .background(colors.inputSurface, ShiftlyShapes.Chip)
                                                .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT),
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
                                            card != null && card.last4.isNotBlank() -> "•••• ${card.last4}"
                                            card != null -> "Bank card"
                                            item.isCashInHand -> "Add or update cash"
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
                        Text(
                            text = "Recent transfers",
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
                                        Text(
                                            text = "${tx.fromWallet} → ${tx.toWallet}",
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
                                    Text(
                                        text = if (state.balancesHidden) {
                                            maskedText
                                        } else {
                                            formatHomeCurrency(cleanSymbol, tx.amount)
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ).tabular(),
                                        color = colors.textPrimary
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

        // Sticky header with smooth scroll fade
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            ShiftlySubScreenTopBar(
                title = "Wallets",
                onBack = onBack,
                modifier = Modifier.statusBarsPadding(),
                trailing = {
                    ShiftlyTopBarActionPill(
                        label = "Add",
                        leadingIcon = PhosphorIcons.Add,
                        onClick = { showNewChoiceSheet = true }
                    )
                }
            )

            val showTopFade by remember(listState) {
                derivedStateOf { listState.canScrollBackward }
            }
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
                label = "walletsTopFade"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .graphicsLayer { alpha = topFadeAlpha }
                    .background(
                        Brush.verticalGradient(
                            listOf(colors.background, colors.background.copy(alpha = 0.7f), Color.Transparent)
                        )
                    )
            )
        }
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
        AddEditBankCardSheet(
            currencySymbol = cleanSymbol,
            existingCard = targetCard,
            onDismiss = {
                showCardSheet = false
                editingCard = null
            },
            onSave = { bank, balance, holder, number, cvv, validThru, style ->
                viewModel.saveBankCard(
                    id = targetCard?.id ?: 0L,
                    bankName = bank,
                    balance = balance,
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
                onSaveBalance = { newInitialBalance ->
                    haptics.lightTick()
                    viewModel.saveWallet(target, "Cash In Hand", newInitialBalance)
                    editingWallet = null
                    onShowMessage("Cash on hand updated")
                }
            )
        } else {
            AddEditWalletSheet(
                currencySymbol = cleanSymbol,
                editingWallet = target,
                onDismiss = {
                    showAddWalletSheet = false
                    editingWallet = null
                },
                onSave = { name, initialBalance ->
                    haptics.lightTick()
                    viewModel.saveWallet(target, name, initialBalance)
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

private val WALLET_NAME_SUGGESTIONS = listOf("Savings", "GCash", "Maya", "Emergency", "Allowance")
private val CASH_QUICK_ADD_AMOUNTS = listOf(100, 500, 1000, 2000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewAccountChoiceSheet(
    cashInHandBalanceLabel: String? = null,
    onDismiss: () -> Unit,
    onAddCard: () -> Unit,
    onAddWallet: () -> Unit,
    onOpenCashInHand: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = false
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Add to wallets",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() }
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
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
            ) {
                AddWalletChoiceRow(
                    icon = PhosphorIcons.CreditCard,
                    title = "Bank card",
                    subtitle = "Card preview, color & secure details",
                    onClick = {
                        haptics.lightTick()
                        onAddCard()
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(1.dp)
                        .background(dividerColor)
                )

                AddWalletChoiceRow(
                    icon = PhosphorIcons.AccountBalanceWallet,
                    title = "New wallet",
                    subtitle = "Track e-wallets, savings, or cash",
                    onClick = {
                        haptics.lightTick()
                        onAddWallet()
                    }
                )

                if (onOpenCashInHand != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(1.dp)
                            .background(dividerColor)
                    )

                    AddWalletChoiceRow(
                        icon = PhosphorIcons.Payments,
                        title = "Cash on hand",
                        subtitle = if (cashInHandBalanceLabel != null) {
                            "Current balance · $cashInHandBalanceLabel"
                        } else {
                            "Add cash or update balance"
                        },
                        onClick = {
                            haptics.lightTick()
                            onOpenCashInHand()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddWalletChoiceRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 66.dp)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(ShiftlyShapes.Chip)
                .background(colors.card, ShiftlyShapes.Chip)
                .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.iconNeutral,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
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
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 12.sp
                ).tabular(),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = PhosphorIcons.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CashInHandSheet(
    currencySymbol: String,
    balancesHidden: Boolean,
    wallet: WalletEntity,
    currentBalance: Double,
    onDismiss: () -> Unit,
    onAddCash: (amountToAdd: Double) -> Unit,
    onSaveBalance: (newBalance: Double) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isSetMode by remember(wallet.id) { mutableStateOf(false) }
    var addAmountText by remember(wallet.id) { mutableStateOf("") }
    var balanceText by remember(wallet.id, wallet.initialBalance) {
        mutableStateOf(formatWalletEditableAmount(wallet.initialBalance))
    }

    val parsedAddAmount = addAmountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let(::truncate2) ?: 0.0
    val parsedBalance = balanceText.toDoubleOrNull()?.takeIf { it.isFinite() }?.let(::truncate2) ?: 0.0
    val projectedBalance = currentBalance + parsedAddAmount

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cash on hand",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() }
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
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Compact current balance strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Current balance",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = colors.textSecondary
                )
                Text(
                    text = if (balancesHidden) "$currencySymbol ••••" else formatHomeCurrency(currencySymbol, currentBalance),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ).tabular(),
                    color = if (currentBalance > 0.004) colors.mintTextOnSurface else colors.textPrimary
                )
            }

            // Clean 2-mode segmented toggle (Add cash | Set balance)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(ShiftlyShapes.Control)
                    .background(colors.inputSurface, ShiftlyShapes.Control)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Control, ShiftlyOutlineVariant.INPUT)
                    .padding(3.dp)
                    .selectableGroup()
            ) {
                val segmentWidth = maxWidth / 2
                val thumbOffsetX by animateDpAsState(
                    targetValue = if (isSetMode) segmentWidth else 0.dp,
                    animationSpec = if (reduceMotion) {
                        tween(0)
                    } else {
                        spring(dampingRatio = 0.80f, stiffness = 540f)
                    },
                    label = "cashModeThumb"
                )
                Box(
                    modifier = Modifier
                        .offset(x = thumbOffsetX)
                        .width(segmentWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(9.dp))
                        .background(colors.azurePrimary, RoundedCornerShape(9.dp))
                )
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(false to "Add cash", true to "Set balance").forEach { (setMode, label) ->
                        val selected = isSetMode == setMode
                        val labelColor by animateColorAsState(
                            targetValue = if (selected) colors.onAccent else colors.textSecondary,
                            animationSpec = tween(durationMillis = if (reduceMotion) 0 else 150),
                            label = "cashModeLabelColor"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(9.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Tab
                                ) {
                                    if (!selected) {
                                        haptics.lightTick()
                                        isSetMode = setMode
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = labelColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Unified Hero Amount Card
            val activeValue = if (isSetMode) balanceText else addAmountText
            WalletHeroAmountCard(
                label = if (isSetMode) "New balance" else "Amount to add",
                trailingHint = if (!isSetMode && parsedAddAmount > 0.0 && !balancesHidden) {
                    "New total · ${formatHomeCurrency(currencySymbol, projectedBalance)}"
                } else {
                    null
                },
                currencySymbol = currencySymbol,
                value = activeValue,
                onValueChange = { raw ->
                    val filtered = ShiftlyFormatters.filterDecimalInput(raw, maxDecimalPlaces = 2)
                    if (isSetMode) balanceText = filtered else addAmountText = filtered
                }
            )

            // 1-tap quick-add chips in Add cash mode
            if (!isSetMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CASH_QUICK_ADD_AMOUNTS.forEach { delta ->
                        val chipLabel = if (delta >= 1000) "+${delta / 1000},000" else "+$delta"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                                .clip(ShiftlyShapes.Chip)
                                .background(colors.inputSurface, ShiftlyShapes.Chip)
                                .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    addAmountText = formatWalletEditableAmount(parsedAddAmount + delta)
                                }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.azureAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            val canSubmit = if (isSetMode) true else parsedAddAmount > 0.0
            val buttonLabel = if (isSetMode) {
                "Update balance"
            } else if (parsedAddAmount > 0.0) {
                "Add ${formatHomeCurrency(currencySymbol, parsedAddAmount)}"
            } else {
                "Add cash"
            }

            ShiftlyBlueSaveButton(
                text = buttonLabel,
                enabled = canSubmit,
                onClick = {
                    if (isSetMode) {
                        haptics.confirm()
                        onSaveBalance(parsedBalance)
                    } else if (parsedAddAmount > 0.0) {
                        haptics.confirm()
                        onAddCash(parsedAddAmount)
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditWalletSheet(
    currencySymbol: String,
    editingWallet: WalletEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, initialBalance: Double) -> Unit,
    onDelete: (() -> Unit)?
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    var nameText by remember(editingWallet) { mutableStateOf(editingWallet?.name.orEmpty()) }
    var balanceText by remember(editingWallet) {
        mutableStateOf(editingWallet?.let { formatWalletEditableAmount(it.initialBalance) }.orEmpty())
    }
    val parsedBalance = balanceText.toDoubleOrNull()?.takeIf { it.isFinite() }?.let(::truncate2) ?: 0.0
    val isValid = nameText.trim().isNotEmpty()

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingWallet == null) "Add wallet" else "Edit wallet",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDelete != null) {
                        IconButton(
                            onClick = {
                                haptics.lightTick()
                                onDelete()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.DeleteOutline,
                                contentDescription = "Delete wallet",
                                tint = colors.iconNeutral,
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
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 1-tap quick wallet name presets when adding a new wallet
            if (editingWallet == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WALLET_NAME_SUGGESTIONS.forEach { preset ->
                        val isSelected = nameText.trim().equals(preset, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(ShiftlyShapes.Chip)
                                .background(
                                    if (isSelected) colors.azurePrimary else colors.inputSurface,
                                    ShiftlyShapes.Chip
                                )
                                .then(
                                    if (!isSelected) {
                                        Modifier.shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                                    } else {
                                        Modifier
                                    }
                                )
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    nameText = preset
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 13.sp
                                ),
                                color = if (isSelected) colors.onAccent else colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Clean grouped wallet name + starting balance card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
            ) {
                WalletGroupedTextRow(
                    label = "Wallet name",
                    value = nameText,
                    onValueChange = { nameText = it },
                    placeholder = "e.g. Savings, BPI, ShopeePay",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(dividerColor)
                )

                WalletGroupedAmountRow(
                    label = "Starting balance",
                    currencySymbol = currencySymbol,
                    value = balanceText,
                    onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) }
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            ShiftlyBlueSaveButton(
                text = if (editingWallet == null) "Save wallet" else "Save changes",
                enabled = isValid,
                onClick = {
                    if (isValid) {
                        haptics.confirm()
                        onSave(nameText.trim(), parsedBalance)
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WalletTransferSheet(
    currencySymbol: String,
    walletNames: List<String>,
    onDismiss: () -> Unit,
    onTransfer: (from: String, to: String, amount: Double, note: String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    var fromWallet by remember { mutableStateOf(walletNames.first()) }
    var toWallet by remember { mutableStateOf(walletNames.getOrElse(1) { walletNames.first() }) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var pickingFrom by remember { mutableStateOf(false) }
    var pickingTo by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let(::truncate2) ?: 0.0
    val isValid = fromWallet != toWallet && parsedAmount > 0.0

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transfer",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() }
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
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Compact From <-> To bar with 1-tap swap
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WalletTransferEndpointCell(
                    label = "From",
                    value = fromWallet,
                    onClick = {
                        haptics.lightTick()
                        pickingFrom = true
                    },
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.card, CircleShape)
                        .shiftlyCardDepthOutline(CircleShape, ShiftlyOutlineVariant.INPUT)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            val prev = fromWallet
                            fromWallet = toWallet
                            toWallet = prev
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.SwapHoriz,
                        contentDescription = "Swap wallets",
                        tint = colors.azureAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }

                WalletTransferEndpointCell(
                    label = "To",
                    value = toWallet,
                    onClick = {
                        haptics.lightTick()
                        pickingTo = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Grouped Amount + Note card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
            ) {
                WalletGroupedAmountRow(
                    label = "Amount",
                    currencySymbol = currencySymbol,
                    value = amountText,
                    onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(dividerColor)
                )

                WalletGroupedTextRow(
                    label = "Note (optional)",
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = "e.g. Cash-in, ATM withdrawal",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
            }

            if (fromWallet == toWallet) {
                Text(
                    text = "Choose two different wallets.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 12.sp
                    ),
                    color = colors.coralTextOnSurface,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            ShiftlyBlueSaveButton(
                text = if (isValid) "Transfer ${formatHomeCurrency(currencySymbol, parsedAmount)}" else "Transfer",
                enabled = isValid,
                onClick = {
                    if (isValid) {
                        haptics.confirm()
                        onTransfer(fromWallet, toWallet, parsedAmount, noteText.trim())
                    }
                }
            )
        }
    }

    if (pickingFrom) {
        ShiftlyBoldOptionPickerSheet(
            title = "From wallet",
            options = walletNames,
            selectedOption = fromWallet,
            optionLabel = { it },
            onSelect = {
                fromWallet = it
                pickingFrom = false
            },
            onDismiss = { pickingFrom = false }
        )
    }

    if (pickingTo) {
        ShiftlyBoldOptionPickerSheet(
            title = "To wallet",
            options = walletNames,
            selectedOption = toWallet,
            optionLabel = { it },
            onSelect = {
                toWallet = it
                pickingTo = false
            },
            onDismiss = { pickingTo = false }
        )
    }
}

@Composable
private fun WalletTransferEndpointCell(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 62.dp)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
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
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WalletHeroAmountCard(
    label: String,
    currencySymbol: String,
    value: String,
    onValueChange: (String) -> Unit,
    trailingHint: String? = null
) {
    val colors = ShiftlyColors.current
    val heroStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShiftlyShapes.Card)
            .background(colors.inputSurface, ShiftlyShapes.Card)
            .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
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
            if (!trailingHint.isNullOrBlank()) {
                Text(
                    text = trailingHint,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ).tabular(),
                    color = colors.mintTextOnSurface,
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
                    color = if (value.isEmpty()) colors.textMuted else colors.textPrimary
                )
            )
            Spacer(modifier = Modifier.width(3.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = heroStyle,
                cursorBrush = SolidColor(colors.azureAccent),
                visualTransformation = ShiftlyThousandsVisualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                        contentDescription = "Clear amount",
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletGroupedTextRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val colors = ShiftlyColors.current
    val inputStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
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
                color = colors.textSecondary
            )
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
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
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = inputStyle,
                    cursorBrush = SolidColor(colors.azureAccent),
                    keyboardOptions = keyboardOptions,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.Close,
                    contentDescription = "Clear",
                    tint = colors.textMuted,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun WalletGroupedAmountRow(
    label: String,
    currencySymbol: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val amountStyle = MaterialTheme.typography.headlineSmall.copy(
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
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = colors.textSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currencySymbol.trim(),
                style = amountStyle.copy(
                    color = if (value.isEmpty()) colors.textMuted else colors.textPrimary
                )
            )
            Spacer(modifier = Modifier.width(3.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = amountStyle,
                cursorBrush = SolidColor(colors.azureAccent),
                visualTransformation = ShiftlyThousandsVisualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = "0",
                                style = amountStyle.copy(color = colors.textMuted),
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
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { onValueChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Clear",
                        tint = colors.textMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

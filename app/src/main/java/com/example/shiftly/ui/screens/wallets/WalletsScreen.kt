package com.example.shiftly.ui.screens.wallets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.AddEditBankCardSheet
import com.example.shiftly.ui.screens.BankCardStyleSpec
import com.example.shiftly.ui.screens.CardFinishOverlay
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.theme.ShiftlyColors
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
import com.example.shiftly.ui.theme.SpaceGroteskFontFamily
import com.example.shiftly.ui.theme.DmSansFontFamily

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
                displayName = if (isCashInHand) "Cash in hand" else key,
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
                top = 74.dp,
                end = 16.dp,
                bottom = navBarBottomPadding + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Flat hero card (no border, no divider)
            item(key = "total_balance_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shiftlyLightCardElevation(shape = RoundedCornerShape(22.dp), elevation = 4.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.card)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Total wallet balance",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )

                    Text(
                        text = if (state.balancesHidden) {
                            maskedText
                        } else {
                            formatHomeCurrency(cleanSymbol, state.totalBalance)
                        },
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            lineHeight = 38.sp
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (state.accounts.size >= 2) {
                        Button(
                            onClick = {
                                haptics.lightTick()
                                showTransferSheet = true
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.navActivePillFill,
                                contentColor = colors.azureAccent
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Transfer between wallets",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }
                }
            }

            // Unboxed accounts and wallets list directly on pure black
            item(key = "accounts_header") {
                Text(
                    text = "Accounts and wallets",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = colors.textMuted,
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .semantics { heading() }
                )
            }

            item(key = "accounts_list") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    state.accounts.forEach { item ->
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
                                .defaultMinSize(minHeight = 58.dp)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    if (card != null) {
                                        editingCard = card
                                        showCardSheet = true
                                    } else if (wallet != null) {
                                        editingWallet = wallet
                                    }
                                }
                                .padding(horizontal = 2.dp, vertical = 10.dp),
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
                                if (card != null) {
                                    val style = remember(card) { BankCardStyleSpec.fromCard(card) }
                                    Box(
                                        modifier = Modifier
                                            .size(width = 38.dp, height = 26.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(style.resolvedBrush())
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
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.card),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = item.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = SpaceGroteskFontFamily,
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
                                        item.isCashInHand -> "Tap to update cash"
                                        else -> "Wallet"
                                    }
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = DmSansFontFamily,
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
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ).tabular(),
                                color = balColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Recent transfers (unboxed, zero dividers)
            if (state.transfers.isNotEmpty()) {
                item(key = "transfers_header") {
                    Text(
                        text = "Recent transfers",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.textMuted,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .semantics { heading() }
                    )
                }

                item(key = "transfers_list") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        state.transfers.forEach { tx ->
                            val dateStr = LocalDate.ofEpochDay(tx.dateEpochDay).format(dateFormatter)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        pendingDeleteTransfer = tx
                                    }
                                    .padding(horizontal = 2.dp, vertical = 10.dp),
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
                                        text = "${tx.fromWallet} to ${tx.toWallet}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = SpaceGroteskFontFamily,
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
                                            fontFamily = DmSansFontFamily,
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
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    ).tabular(),
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky header with black scroll fade
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onBack()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textSecondary
                        )
                    }
                    Text(
                        text = "Wallets",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                }

                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(colors.navActivePillFill)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            showNewChoiceSheet = true
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Add,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "New",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = colors.azureAccent
                    )
                }
            }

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
                    .height(22.dp)
                    .graphicsLayer { alpha = topFadeAlpha }
                    .background(
                        Brush.verticalGradient(
                            listOf(colors.background, colors.background.copy(alpha = 0.7f), Color.Transparent)
                        )
                    )
            )
        }
    }

    // "+ New" choice sheet: Bank card vs Cash / wallet
    if (showNewChoiceSheet) {
        NewAccountChoiceSheet(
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
                    onShowMessage("Added ${formatHomeCurrency(cleanSymbol, amountToAdd)} to cash in hand")
                },
                onSaveBalance = { newInitialBalance ->
                    haptics.lightTick()
                    viewModel.saveWallet(target, "Cash In Hand", newInitialBalance)
                    editingWallet = null
                    onShowMessage("Cash in hand updated")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewAccountChoiceSheet(
    onDismiss: () -> Unit,
    onAddCard: () -> Unit,
    onAddWallet: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = colors.sheetSurface
    val flatFill = colors.inputSurface

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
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
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 24.dp),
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
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary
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
                        tint = colors.textSecondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(flatFill)
                    .clickable(role = Role.Button) {
                        haptics.lightTick()
                        onAddCard()
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.CreditCard,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Bank card",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Custom color, balance, encrypted details",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(flatFill)
                    .clickable(role = Role.Button) {
                        haptics.lightTick()
                        onAddWallet()
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.AccountBalanceWallet,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Cash or wallet",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Track savings, e-wallets, or cash",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                }
            }
        }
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = colors.sheetSurface
    val flatFill = colors.inputSurface

    var addAmountText by remember(wallet.id) { mutableStateOf("") }
    var balanceText by remember(wallet.id, wallet.initialBalance) {
        mutableStateOf(formatWalletEditableAmount(wallet.initialBalance))
    }
    val parsedAddAmount = addAmountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let(::truncate2) ?: 0.0
    val parsedBalance = balanceText.toDoubleOrNull()?.takeIf { it.isFinite() }?.let(::truncate2) ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cash in hand",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary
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
                        tint = colors.textSecondary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Current balance",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted
                )
                Text(
                    text = if (balancesHidden) "$currencySymbol ••••" else formatHomeCurrency(currencySymbol, currentBalance),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp
                    ).tabular(),
                    color = if (currentBalance > 0.004) colors.mintTextOnSurface else colors.textPrimary
                )
            }

            WalletFlatField(
                label = "Add cash",
                value = addAmountText,
                onValueChange = { addAmountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                placeholder = "0",
                prefix = currencySymbol,
                fillColor = flatFill,
                tabular = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Button(
                onClick = {
                    if (parsedAddAmount > 0.0) {
                        haptics.confirm()
                        onAddCash(parsedAddAmount)
                    }
                },
                enabled = parsedAddAmount > 0.0,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.azurePrimary,
                    contentColor = colors.onAccent,
                    disabledContainerColor = colors.inputSurface,
                    disabledContentColor = colors.disabledContent
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Add cash",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            WalletFlatField(
                label = "Set balance directly",
                value = balanceText,
                onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                placeholder = "0",
                prefix = currencySymbol,
                fillColor = flatFill,
                tabular = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Button(
                onClick = {
                    haptics.confirm()
                    onSaveBalance(parsedBalance)
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.azurePrimary,
                    contentColor = colors.onAccent
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Update balance",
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
    val sheetBg = colors.sheetSurface
    val flatFill = colors.inputSurface

    var nameText by remember(editingWallet) { mutableStateOf(editingWallet?.name.orEmpty()) }
    var balanceText by remember(editingWallet) {
        mutableStateOf(editingWallet?.let { formatWalletEditableAmount(it.initialBalance) }.orEmpty())
    }
    val parsedBalance = balanceText.toDoubleOrNull()?.takeIf { it.isFinite() }?.let(::truncate2) ?: 0.0
    val isValid = nameText.trim().isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingWallet == null) "Add wallet" else "Edit wallet",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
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
                                tint = colors.coralBright,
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

            WalletFlatField(
                label = "Wallet name",
                value = nameText,
                onValueChange = { nameText = it },
                placeholder = "e.g. Savings, BPI, ShopeePay",
                fillColor = flatFill,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )

            WalletFlatField(
                label = "Starting balance",
                value = balanceText,
                onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                placeholder = "0",
                prefix = currencySymbol,
                fillColor = flatFill,
                tabular = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            if (!isValid) {
                Text(
                    text = "Enter a wallet name to save.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted
                )
            }

            Button(
                onClick = {
                    if (isValid) {
                        haptics.confirm()
                        onSave(nameText.trim(), parsedBalance)
                    }
                },
                enabled = isValid,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.azurePrimary,
                    contentColor = colors.onAccent,
                    disabledContainerColor = colors.inputSurface,
                    disabledContentColor = colors.disabledContent
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (editingWallet == null) "Save wallet" else "Save changes",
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
    val sheetBg = colors.sheetSurface
    val flatFill = colors.inputSurface

    var fromWallet by remember { mutableStateOf(walletNames.first()) }
    var toWallet by remember { mutableStateOf(walletNames.getOrElse(1) { walletNames.first() }) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var pickingFrom by remember { mutableStateOf(false) }
    var pickingTo by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let(::truncate2) ?: 0.0
    val isValid = fromWallet != toWallet && parsedAmount > 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transfer between wallets",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary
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
                        tint = colors.textSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WalletSelectorChip(
                    label = "From",
                    value = fromWallet,
                    fillColor = flatFill,
                    onClick = {
                        haptics.lightTick()
                        pickingFrom = true
                    },
                    modifier = Modifier.weight(1f)
                )
                WalletSelectorChip(
                    label = "To",
                    value = toWallet,
                    fillColor = flatFill,
                    onClick = {
                        haptics.lightTick()
                        pickingTo = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            WalletFlatField(
                label = "Amount",
                value = amountText,
                onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                placeholder = "0",
                prefix = currencySymbol,
                fillColor = flatFill,
                tabular = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            WalletFlatField(
                label = "Note (optional)",
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = "e.g. Cash-in, ATM withdrawal",
                fillColor = flatFill
            )

            if (!isValid) {
                Text(
                    text = if (fromWallet == toWallet) "Choose two different wallets." else "Enter an amount greater than 0.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted
                )
            }

            Button(
                onClick = {
                    if (isValid) {
                        haptics.confirm()
                        onTransfer(fromWallet, toWallet, parsedAmount, noteText.trim())
                    }
                },
                enabled = isValid,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.azurePrimary,
                    contentColor = colors.onAccent,
                    disabledContainerColor = colors.inputSurface,
                    disabledContentColor = colors.disabledContent
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Transfer",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                )
            }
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
private fun WalletSelectorChip(
    label: String,
    value: String,
    fillColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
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
            color = colors.textSecondary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(fillColor)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WalletFlatField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fillColor: Color,
    prefix: String? = null,
    tabular: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val colors = ShiftlyColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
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
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(fillColor)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!prefix.isNullOrEmpty()) {
                Text(
                    text = prefix.trim(),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        fontFeatureSettings = if (tabular) "tnum" else null
                    ),
                    color = if (value.isEmpty()) colors.textMuted else colors.textPrimary
                )
                if (prefix.trim().length > 1) {
                    Spacer(modifier = Modifier.width(4.dp))
                }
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
                            fontFeatureSettings = if (tabular) "tnum" else null
                        ),
                        color = colors.textMuted,
                        maxLines = 1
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
                        fontFeatureSettings = if (tabular) "tnum" else null,
                        color = colors.textPrimary
                    ),
                    cursorBrush = SolidColor(colors.azureAccent),
                    keyboardOptions = keyboardOptions,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

package com.example.shiftly.ui.screens.wallets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.WalletEntity
import com.example.shiftly.data.local.WalletTransferEntity
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyAnimatedCurrencyText
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySheetCloseIconButton
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.theme.EmeraldSuccess
import com.example.shiftly.ui.theme.MutedText
import com.example.shiftly.ui.theme.NegativeRed
import com.example.shiftly.ui.theme.OledCanvasBlack
import com.example.shiftly.ui.theme.OledFlatSurface
import com.example.shiftly.ui.theme.OledHairlineBorder
import com.example.shiftly.ui.theme.OledPureWhite
import com.example.shiftly.ui.theme.OledSecondaryFlat
import com.example.shiftly.ui.theme.RoseAlert
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.SoraFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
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

@Immutable
data class WalletBalanceItem(
    val wallet: WalletEntity,
    val currentBalance: Double,
    val expensesTotal: Double,
    val loanPaymentsTotal: Double,
    val transfersIn: Double,
    val transfersOut: Double,
    val isCashInHand: Boolean = false
)

internal fun WalletEntity.isCashInHandWallet(): Boolean =
    isDefault || name.equals("Cash In Hand", ignoreCase = true) || name.equals("Cash", ignoreCase = true)

@Immutable
data class WalletsUiState(
    val currencySymbol: String = "₱",
    val totalBalance: Double = 0.0,
    val wallets: List<WalletBalanceItem> = emptyList(),
    val transfers: List<WalletTransferEntity> = emptyList()
)

class WalletsViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureDefaultWallets()
        }
    }

    val uiState: StateFlow<WalletsUiState> = combine(
        repository.currencySymbol,
        repository.allWallets,
        repository.allExpenses,
        repository.allInstallmentLoans,
        repository.allWalletTransfers
    ) { currency, wallets, expenses, loans, transfers ->
        val allPayments = loans.flatMap { it.payments }

        val items = wallets.map { wallet ->
            val key = wallet.name.trim()
            val isCashInHand = wallet.isCashInHandWallet()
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
            val balance = wallet.initialBalance + txIn - expOut - loanOut - txOut
            WalletBalanceItem(
                wallet = wallet,
                currentBalance = balance,
                expensesTotal = expOut,
                loanPaymentsTotal = loanOut,
                transfersIn = txIn,
                transfersOut = txOut,
                isCashInHand = isCashInHand
            )
        }

        WalletsUiState(
            currencySymbol = currency,
            totalBalance = items.sumOf { it.currentBalance },
            wallets = items,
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

@Composable
fun WalletsScreen(
    repository: ShiftlyRepository,
    onBack: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: WalletsViewModel = viewModel(factory = WalletsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()) }

    var showAddWalletSheet by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<WalletEntity?>(null) }
    var showTransferSheet by remember { mutableStateOf(false) }
    var pendingDeleteWallet by remember { mutableStateOf<WalletEntity?>(null) }
    var pendingDeleteTransfer by remember { mutableStateOf<WalletTransferEntity?>(null) }

    LaunchedEffect(Unit) {
        repository.ensureDefaultWallets()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledCanvasBlack)
            .statusBarsPadding()
    ) {
        ShiftlySubScreenTopBar(
            title = "Wallets",
            onBack = onBack,
            trailing = {
                ShiftlySecondaryTextButton(
                    text = "New",
                    onClick = { showAddWalletSheet = true },
                    leadingIcon = {
                        ShiftlyAnimatedIcon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.azureAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "total_balance_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .oledFlatSurface(
                            shape = RoundedCornerShape(24.dp),
                            backgroundColor = OledFlatSurface,
                            borderColor = OledHairlineBorder
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "TOTAL WALLET BALANCE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            ),
                            color = MutedText
                        )

                        ShiftlyAnimatedCurrencyText(
                            currencySymbol = state.currencySymbol,
                            amount = state.totalBalance,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                lineHeight = 38.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = OledPureWhite,
                            styleHeroDecimals = true,
                            decimalColor = MutedText,
                            maxLines = 1,
                            softWrap = false
                        )

                        if (state.wallets.size >= 2) {
                            HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                            Button(
                                onClick = { showTransferSheet = true },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.azureAccent.copy(alpha = 0.12f),
                                    contentColor = colors.azureAccent
                                ),
                                border = BorderStroke(1.dp, colors.azureAccent.copy(alpha = 0.3f)),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Transfer Between Wallets",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = SoraFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item(key = "wallets_list") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ACCOUNTS & WALLETS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = MutedText,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .semantics { heading() }
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .oledFlatSurface(
                                shape = RoundedCornerShape(24.dp),
                                backgroundColor = OledFlatSurface,
                                borderColor = OledHairlineBorder
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            state.wallets.forEachIndexed { index, item ->
                                val balColor = when {
                                    item.currentBalance > 0.0005 -> EmeraldSuccess
                                    item.currentBalance < -0.0005 -> RoseAlert
                                    else -> MutedText
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shiftlyPressClickable(role = Role.Button) {
                                            editingWallet = item.wallet
                                        }
                                        .padding(vertical = 12.dp),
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
                                            text = item.wallet.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = SoraFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ),
                                            color = OledPureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (item.isCashInHand) {
                                                val netTransfers = item.transfersIn - item.transfersOut
                                                if (kotlin.math.abs(netTransfers) > 0.0005) {
                                                    "Cash ${ShiftlyFormatters.formatCurrency(state.currencySymbol, item.wallet.initialBalance)} · Transfers ${ShiftlyFormatters.formatCurrency(state.currencySymbol, netTransfers, showPlus = netTransfers > 0.0)}"
                                                } else {
                                                    "Tap to add or update cash"
                                                }
                                            } else {
                                                "Start ${ShiftlyFormatters.formatCurrency(state.currencySymbol, item.wallet.initialBalance)} · Spent ${ShiftlyFormatters.formatCurrency(state.currencySymbol, item.expensesTotal + item.loanPaymentsTotal)}"
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = SoraFontFamily,
                                                fontSize = 11.5.sp
                                            ).tabular(),
                                            color = OledSecondaryFlat,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = ShiftlyFormatters.formatCurrency(state.currencySymbol, item.currentBalance),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = SoraFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ).tabular(),
                                        color = balColor
                                    )
                                }
                                if (index < state.wallets.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                                }
                            }
                        }
                    }
                }
            }

            if (state.transfers.isNotEmpty()) {
                item(key = "transfers_list") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "RECENT TRANSFERS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            ),
                            color = MutedText,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .semantics { heading() }
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .oledFlatSurface(
                                    shape = RoundedCornerShape(24.dp),
                                    backgroundColor = OledFlatSurface,
                                    borderColor = OledHairlineBorder
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                state.transfers.forEachIndexed { index, tx ->
                                    val dateStr = LocalDate.ofEpochDay(tx.dateEpochDay).format(dateFormatter)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shiftlyPressClickable(role = Role.Button) {
                                                pendingDeleteTransfer = tx
                                            }
                                            .padding(vertical = 12.dp),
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
                                                    fontFamily = SoraFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp
                                                ),
                                                color = OledPureWhite
                                            )
                                            Text(
                                                text = if (tx.note.isNotBlank()) "$dateStr · ${tx.note}" else dateStr,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = SoraFontFamily,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = OledSecondaryFlat,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = ShiftlyFormatters.formatCurrency(state.currencySymbol, tx.amount),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = SoraFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            ).tabular(),
                                            color = OledPureWhite
                                        )
                                    }
                                    if (index < state.transfers.lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddWalletSheet || editingWallet != null) {
        val target = editingWallet
        val targetBalanceItem = target?.let { t ->
            state.wallets.firstOrNull { it.wallet.id == t.id }
        }
        if (target != null && target.isCashInHandWallet()) {
            CashInHandSheet(
                currencySymbol = state.currencySymbol,
                wallet = target,
                currentBalance = targetBalanceItem?.currentBalance ?: target.initialBalance,
                onDismiss = {
                    showAddWalletSheet = false
                    editingWallet = null
                },
                onAddCash = { amountToAdd ->
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.addCashInHand(target, amountToAdd)
                    editingWallet = null
                    onShowMessage("Added ${ShiftlyFormatters.formatCurrency(state.currencySymbol, amountToAdd)} to Cash In Hand")
                },
                onSaveBalance = { newInitialBalance ->
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.saveWallet(target, "Cash In Hand", newInitialBalance)
                    editingWallet = null
                    onShowMessage("Cash In Hand updated")
                }
            )
        } else {
            AddEditWalletSheet(
                currencySymbol = state.currencySymbol,
                editingWallet = target,
                onDismiss = {
                    showAddWalletSheet = false
                    editingWallet = null
                },
                onSave = { name, initialBalance ->
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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

    if (showTransferSheet && state.wallets.size >= 2) {
        WalletTransferSheet(
            currencySymbol = state.currencySymbol,
            walletNames = state.wallets.map { it.wallet.name },
            onDismiss = { showTransferSheet = false },
            onTransfer = { from, to, amount, note ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.transfer(from, to, amount, note)
                showTransferSheet = false
                onShowMessage("Transferred ${ShiftlyFormatters.formatCurrency(state.currencySymbol, amount)}")
            }
        )
    }

    pendingDeleteWallet?.let { wallet ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Wallet?",
            message = "Delete \"${wallet.name}\"? Existing expenses will keep their history.",
            confirmLabel = "Delete",
            confirmButtonColor = NegativeRed,
            onDismiss = { pendingDeleteWallet = null },
            onConfirm = {
                viewModel.deleteWallet(wallet)
                pendingDeleteWallet = null
                onShowMessage("Wallet deleted")
            }
        )
    }

    pendingDeleteTransfer?.let { tx ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Transfer?",
            message = "Delete transfer ${tx.fromWallet} → ${tx.toWallet} (${ShiftlyFormatters.formatCurrency(state.currencySymbol, tx.amount)})?",
            confirmLabel = "Delete",
            confirmButtonColor = NegativeRed,
            onDismiss = { pendingDeleteTransfer = null },
            onConfirm = {
                viewModel.deleteTransfer(tx)
                pendingDeleteTransfer = null
                onShowMessage("Transfer deleted")
            }
        )
    }
}

@Composable
private fun CashInHandSheet(
    currencySymbol: String,
    wallet: WalletEntity,
    currentBalance: Double,
    onDismiss: () -> Unit,
    onAddCash: (amountToAdd: Double) -> Unit,
    onSaveBalance: (newBalance: Double) -> Unit
) {
    var addAmountText by remember(wallet.id) { mutableStateOf("") }
    var balanceText by remember(wallet.id, wallet.initialBalance) {
        mutableStateOf(
            if (wallet.initialBalance == 0.0) "" else ShiftlyFormatters.formatEditableDecimal(wallet.initialBalance)
        )
    }
    val parsedAddAmount = addAmountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
    val parsedBalance = balanceText.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0

    ShiftlyToolSheetContainer(
        title = "Cash In Hand",
        onDismiss = onDismiss,
        trailingContent = { ShiftlySheetCloseIconButton(onClick = onDismiss) }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "CURRENT BALANCE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp
                ),
                color = MutedText
            )
            Text(
                text = ShiftlyFormatters.formatCurrency(currencySymbol, currentBalance),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ).tabular(),
                color = if (currentBalance > 0.0005) EmeraldSuccess else OledPureWhite
            )
        }

        ShiftlyFormTextField(
            label = "Add Cash In Hand",
            value = addAmountText,
            onValueChange = { addAmountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        Button(
            onClick = { if (parsedAddAmount > 0.0) onAddCash(parsedAddAmount) },
            enabled = parsedAddAmount > 0.0,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldSuccess,
                contentColor = OledPureWhite,
                disabledContainerColor = EmeraldSuccess.copy(alpha = 0.25f),
                disabledContentColor = OledPureWhite.copy(alpha = 0.5f)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Add Cash In Hand",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            )
        }

        HorizontalDivider(thickness = 1.dp, color = OledHairlineBorder)

        ShiftlyFormTextField(
            label = "Set Cash Balance Directly",
            value = balanceText,
            onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        ShiftlyBlueSaveButton(
            text = "Update Balance",
            enabled = true,
            onClick = { onSaveBalance(parsedBalance) }
        )
    }
}

@Composable
private fun AddEditWalletSheet(
    currencySymbol: String,
    editingWallet: WalletEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, initialBalance: Double) -> Unit,
    onDelete: (() -> Unit)?
) {
    var nameText by remember(editingWallet) { mutableStateOf(editingWallet?.name.orEmpty()) }
    var balanceText by remember(editingWallet) {
        mutableStateOf(
            editingWallet?.initialBalance?.let {
                if (it == 0.0) "" else ShiftlyFormatters.formatEditableDecimal(it)
            }.orEmpty()
        )
    }
    val parsedBalance = balanceText.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0
    val isValid = nameText.trim().isNotEmpty()

    ShiftlyToolSheetContainer(
        title = if (editingWallet == null) "Add Wallet" else "Edit Wallet",
        onDismiss = onDismiss,
        trailingContent = { ShiftlySheetCloseIconButton(onClick = onDismiss) }
    ) {
        ShiftlyFormTextField(
            label = "Wallet Name",
            value = nameText,
            onValueChange = { nameText = it },
            placeholder = "e.g. Savings, BPI, ShopeePay"
        )

        ShiftlyFormTextField(
            label = "Starting Balance",
            value = balanceText,
            onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        ShiftlyBlueSaveButton(
            text = if (editingWallet == null) "Add Wallet" else "Save",
            enabled = isValid,
            onClick = { if (isValid) onSave(nameText.trim(), parsedBalance) }
        )

        if (onDelete != null) {
            Button(
                onClick = onDelete,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoseAlert.copy(alpha = 0.12f),
                    contentColor = RoseAlert
                ),
                border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.3f)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(imageVector = Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete Wallet", style = MaterialTheme.typography.labelLarge.copy(fontFamily = SoraFontFamily))
            }
        }
    }
}

@Composable
private fun WalletTransferSheet(
    currencySymbol: String,
    walletNames: List<String>,
    onDismiss: () -> Unit,
    onTransfer: (from: String, to: String, amount: Double, note: String) -> Unit
) {
    var fromWallet by remember { mutableStateOf(walletNames.first()) }
    var toWallet by remember { mutableStateOf(walletNames.getOrElse(1) { walletNames.first() }) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var pickingFrom by remember { mutableStateOf(false) }
    var pickingTo by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
    val isValid = fromWallet != toWallet && parsedAmount > 0.0

    ShiftlyToolSheetContainer(
        title = "Transfer Between Wallets",
        onDismiss = onDismiss,
        trailingContent = { ShiftlySheetCloseIconButton(onClick = onDismiss) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShiftlyFormSelectorField(
                label = "From",
                value = fromWallet,
                onClick = { pickingFrom = true },
                modifier = Modifier.weight(1f)
            )
            ShiftlyFormSelectorField(
                label = "To",
                value = toWallet,
                onClick = { pickingTo = true },
                modifier = Modifier.weight(1f)
            )
        }

        ShiftlyFormTextField(
            label = "Amount",
            value = amountText,
            onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        ShiftlyFormTextField(
            label = "Note (Optional)",
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = "e.g. Cash-in, ATM withdrawal"
        )

        ShiftlyBlueSaveButton(
            text = "Transfer",
            enabled = isValid,
            onClick = { if (isValid) onTransfer(fromWallet, toWallet, parsedAmount, noteText.trim()) }
        )
    }

    if (pickingFrom) {
        ShiftlyBoldOptionPickerSheet(
            title = "From Wallet",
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
            title = "To Wallet",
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

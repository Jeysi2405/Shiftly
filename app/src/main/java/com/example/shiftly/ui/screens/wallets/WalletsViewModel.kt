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
    val netActivityDelta: Double get() = transfersIn - expensesTotal - loanPaymentsTotal - transfersOut
}

internal fun WalletEntity.isCashInHandWallet(): Boolean =
    WalletBalanceCalculator.isCashInHandWallet(this)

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
        val summary = WalletBalanceCalculator.compute(
            wallets = wallets,
            bankCards = bankCards,
            expenses = expenses,
            loanPayments = allPayments,
            transfers = transfers
        )
        val combined = summary.accounts.map { acc ->
            WalletBalanceItem(
                key = acc.key,
                displayName = acc.displayName,
                currentBalance = acc.currentBalance,
                expensesTotal = acc.expensesTotal,
                loanPaymentsTotal = acc.loanPaymentsTotal,
                transfersIn = acc.transfersIn,
                transfersOut = acc.transfersOut,
                isCashInHand = acc.isCashInHand,
                wallet = acc.wallet,
                bankCard = acc.bankCard
            )
        }

        WalletsUiState(
            currencySymbol = meta.currency,
            balancesHidden = meta.balancesHidden,
            totalBalance = summary.totalBalance,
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

    fun addWalletAmount(wallet: WalletEntity, amountToAdd: Double) {
        if (!amountToAdd.isFinite() || amountToAdd <= 0.0) return
        viewModelScope.launch {
            repository.upsertWallet(
                wallet.copy(initialBalance = wallet.initialBalance + amountToAdd)
            )
        }
    }

    fun addCashInHand(wallet: WalletEntity, amountToAdd: Double) {
        addWalletAmount(wallet, amountToAdd)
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

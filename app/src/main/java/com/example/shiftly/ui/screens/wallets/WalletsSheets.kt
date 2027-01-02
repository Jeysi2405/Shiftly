package com.example.shiftly.ui.screens.wallets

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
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
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlySheetSectionCard
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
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

private val WALLET_NAME_SUGGESTIONS = listOf("GCash", "Maya", "MariBank", "GoTyme", "ShopeePay", "GrabPay", "Savings", "Emergency")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NewAccountChoiceSheet(
    cashInHandBalanceLabel: String? = null,
    onDismiss: () -> Unit,
    onAddCard: () -> Unit,
    onAddWallet: () -> Unit,
    onOpenCashInHand: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dividerColor = colors.divider

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = false,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(title = "Add to wallets")

        ShiftlySheetSectionCard {
            AddWalletChoiceRow(
                icon = PhosphorIcons.CreditCard,
                iconAccent = colors.azureAccent,
                title = "Bank card",
                subtitle = "",
                onClick = {
                    haptics.lightTick()
                    onAddCard()
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(0.5.dp)
                    .background(dividerColor)
            )

            AddWalletChoiceRow(
                icon = PhosphorIcons.AccountBalanceWallet,
                iconAccent = colors.mintBright,
                title = "New wallet",
                subtitle = "",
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
                        .height(0.5.dp)
                        .background(dividerColor)
                )

                AddWalletChoiceRow(
                    icon = PhosphorIcons.Payments,
                    iconAccent = colors.iosOrange,
                    title = "Cash on hand",
                    subtitle = cashInHandBalanceLabel.orEmpty(),
                    onClick = {
                        haptics.lightTick()
                        onOpenCashInHand()
                    }
                )
            }
        }
    }
}

@Composable
private fun AddWalletChoiceRow(
    icon: ImageVector,
    iconAccent: Color = ShiftlyColors.current.azureAccent,
    title: String,
    subtitle: String = "",
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(ShiftlyShapes.IconBadge)
                .background(colors.card, ShiftlyShapes.IconBadge)
                .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadge),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.iconNeutral,
                modifier = Modifier.size(18.dp)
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
            if (subtitle.isNotBlank()) {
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
        }
        Icon(
            imageVector = PhosphorIcons.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CashInHandSheet(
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
    var balanceText by remember(wallet.id, currentBalance) {
        mutableStateOf(formatWalletEditableAmount(currentBalance))
    }

    val parsedAddAmount = addAmountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let(::truncate2) ?: 0.0
    val parsedBalance = balanceText.toDoubleOrNull()?.takeIf { it.isFinite() }?.let(::truncate2) ?: 0.0
    val projectedBalance = currentBalance + parsedAddAmount

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(
            title = "Cash on hand",
            subtitle = if (balancesHidden) {
                "Balance · $currencySymbol ••••"
            } else {
                "Balance · ${formatHomeCurrency(currencySymbol, currentBalance)}"
            }
        )

        ShiftlySlidingSegmentedControl(
            options = listOf(false, true),
            selectedOption = isSetMode,
            labelProvider = { setMode -> if (setMode) "Set balance" else "Add cash" },
            onSelect = { isSetMode = it },
            height = 42.dp,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )

        val activeValue = if (isSetMode) balanceText else addAmountText
        androidx.compose.runtime.key(isSetMode) {
            WalletHeroAmountCard(
                label = if (isSetMode) "New balance" else "Amount to add",
                trailingHint = if (!isSetMode && parsedAddAmount > 0.0 && !balancesHidden) {
                    "New total ${formatHomeCurrency(currencySymbol, projectedBalance)}"
                } else {
                    null
                },
                currencySymbol = currencySymbol,
                value = activeValue,
                onValueChange = { raw ->
                    val filtered = ShiftlyFormatters.filterDecimalInput(raw, maxDecimalPlaces = 3)
                    if (isSetMode) balanceText = filtered else addAmountText = filtered
                }
            )
        }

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddEditWalletSheet(
    currencySymbol: String,
    editingWallet: WalletEntity?,
    currentBalanceOverride: Double? = null,
    balancesHidden: Boolean = false,
    onAddAmount: ((amountToAdd: Double) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, initialBalance: Double) -> Unit,
    onDelete: (() -> Unit)?
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dividerColor = colors.divider

    val isExistingWithAdd = editingWallet != null && onAddAmount != null
    val currentBalance = currentBalanceOverride ?: editingWallet?.initialBalance ?: 0.0
    var isSetMode by remember(editingWallet?.id) { mutableStateOf(false) }
    var addAmountText by remember(editingWallet?.id) { mutableStateOf("") }
    var nameText by remember(editingWallet) { mutableStateOf(editingWallet?.name.orEmpty()) }
    var balanceText by remember(editingWallet, currentBalanceOverride) {
        val seedBalance = currentBalanceOverride ?: editingWallet?.initialBalance
        mutableStateOf(seedBalance?.let { formatWalletEditableAmount(it) }.orEmpty())
    }
    val parsedAddAmount = addAmountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }?.let(::truncate2) ?: 0.0
    val parsedBalance = balanceText.toDoubleOrNull()?.takeIf { it.isFinite() }?.let(::truncate2) ?: 0.0
    val projectedBalance = currentBalance + parsedAddAmount
    val isValid = nameText.trim().isNotEmpty()

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(
            title = when {
                editingWallet == null -> "Add wallet"
                isExistingWithAdd -> editingWallet.name
                else -> "Edit wallet"
            },
            subtitle = if (isExistingWithAdd) {
                if (balancesHidden) {
                    "Balance · $currencySymbol ••••"
                } else {
                    "Balance · ${formatHomeCurrency(currencySymbol, currentBalance)}"
                }
            } else {
                null
            },
            leadingContent = if (onDelete != null) {
                {
                    var delWalletTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.inputSurface, CircleShape)
                            .border(0.5.dp, colors.divider, CircleShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                delWalletTap++
                                haptics.lightTick()
                                onDelete()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.DeleteOutline,
                            contentDescription = "Delete wallet",
                            tint = colors.iconNeutral,
                            triggerKey = delWalletTap,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                null
            }
        )

        if (isExistingWithAdd) {
            ShiftlySlidingSegmentedControl(
                options = listOf(false, true),
                selectedOption = isSetMode,
                labelProvider = { setMode -> if (setMode) "Set balance" else "Add amount" },
                onSelect = { isSetMode = it },
                height = 42.dp,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )

            if (!isSetMode) {
                WalletHeroAmountCard(
                    label = "Amount to add",
                    trailingHint = if (parsedAddAmount > 0.0 && !balancesHidden) {
                        "New total ${formatHomeCurrency(currencySymbol, projectedBalance)}"
                    } else {
                        null
                    },
                    currencySymbol = currencySymbol,
                    value = addAmountText,
                    onValueChange = { addAmountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) }
                )

                ShiftlyBlueSaveButton(
                    text = if (parsedAddAmount > 0.0) {
                        "Add ${formatHomeCurrency(currencySymbol, parsedAddAmount)}"
                    } else {
                        "Add amount"
                    },
                    enabled = parsedAddAmount > 0.0,
                    onClick = {
                        if (parsedAddAmount > 0.0) {
                            haptics.confirm()
                            onAddAmount?.invoke(parsedAddAmount)
                        }
                    }
                )
            } else {
                WalletHeroAmountCard(
                    label = "New balance",
                    trailingHint = null,
                    currencySymbol = currencySymbol,
                    value = balanceText,
                    onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) }
                )

                ShiftlySheetSectionCard {
                    WalletGroupedTextRow(
                        label = "Wallet name",
                        value = nameText,
                        onValueChange = { nameText = it },
                        placeholder = "e.g. Savings, BPI, ShopeePay",
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                }

                ShiftlyBlueSaveButton(
                    text = "Update wallet",
                    enabled = isValid,
                    onClick = {
                        if (isValid) {
                            haptics.confirm()
                            onSave(nameText.trim(), parsedBalance)
                        }
                    }
                )
            }
        } else {
            ShiftlySheetSectionCard {
                WalletGroupedTextRow(
                    label = "Wallet name",
                    value = nameText,
                    onValueChange = { nameText = it },
                    placeholder = "Wallet name",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(0.5.dp)
                        .background(dividerColor)
                )

                WalletGroupedAmountRow(
                    label = "Starting balance",
                    currencySymbol = currencySymbol,
                    value = balanceText,
                    onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) }
                )
            }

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
internal fun WalletTransferSheet(
    currencySymbol: String,
    walletNames: List<String>,
    onDismiss: () -> Unit,
    onTransfer: (from: String, to: String, amount: Double, note: String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dividerColor = colors.divider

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
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(title = "Transfer")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.inputSurface, RoundedCornerShape(20.dp))
                .border(0.5.dp, colors.divider, RoundedCornerShape(20.dp)),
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

            var swapTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.card, CircleShape)
                    .border(0.5.dp, colors.divider, CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        swapTap++
                        haptics.lightTick()
                        val prev = fromWallet
                        fromWallet = toWallet
                        toWallet = prev
                    },
                contentAlignment = Alignment.Center
            ) {
                com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                    imageVector = PhosphorIcons.SwapHoriz,
                    contentDescription = "Swap wallets",
                    tint = colors.iconNeutral,
                    triggerKey = swapTap,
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

        ShiftlySheetSectionCard {
            WalletGroupedAmountRow(
                label = "Amount",
                currencySymbol = currencySymbol,
                value = amountText,
                onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(0.5.dp)
                    .background(dividerColor)
            )

            WalletGroupedTextRow(
                label = "Note",
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = "",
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
    val haptics = rememberShiftlyHaptics()
    val digitFontSize = when {
        value.length >= 11 -> 28.sp
        value.length >= 8 -> 32.sp
        else -> 36.sp
    }
    val heroStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = digitFontSize,
        lineHeight = (digitFontSize.value + 6f).sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum",
        textAlign = androidx.compose.ui.text.style.TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )

    val inputFocusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }
    val boxShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp
            ),
            color = if (isFocused) colors.azureAccent else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .clip(boxShape)
                .background(colors.inputSurface, boxShape)
                .border(
                    width = if (isFocused) 1.dp else 0.5.dp,
                    color = if (isFocused) colors.azureAccent.copy(alpha = 0.65f) else colors.divider,
                    shape = boxShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    runCatching { inputFocusRequester.requestFocus() }
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = currencySymbol.trim(),
                style = heroStyle.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (value.isEmpty()) colors.textMuted else colors.textPrimary.copy(alpha = 0.72f)
                )
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = heroStyle,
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
                                style = heroStyle.copy(color = colors.textMuted.copy(alpha = 0.55f)),
                                maxLines = 1
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { isFocused = it.isFocused }
                    .focusRequester(inputFocusRequester)
            )

            if (value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colors.card, CircleShape)
                        .border(0.5.dp, colors.divider, CircleShape)
                        .clickable(role = Role.Button) {
                            haptics.lightTick()
                            onValueChange("")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Clear amount",
                        tint = colors.textMuted,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        if (!trailingHint.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.mintContainer, CircleShape)
                    .border(0.5.dp, colors.mintTextOnSurface.copy(alpha = 0.25f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = trailingHint,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ).tabular(),
                    color = colors.mintTextOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = inputStyle,
                cursorBrush = SolidColor(colors.azureAccent),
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
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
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

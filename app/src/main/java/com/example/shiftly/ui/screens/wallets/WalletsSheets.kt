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
                    subtitle = "Debit, credit, or e-wallet card",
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
                    subtitle = "Savings, e-wallet, or allowance",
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
                        subtitle = cashInHandBalanceLabel ?: "Update cash balance",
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
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.iconNeutral,
            modifier = Modifier.size(20.dp)
        )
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
                    text = if (balancesHidden) "$currencySymbol ××××" else formatHomeCurrency(currencySymbol, currentBalance),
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
                    .padding(3.dp)
                    .selectableGroup()
            ) {
                val segmentWidth = maxWidth / 2
                val density = androidx.compose.ui.platform.LocalDensity.current
                val targetOffsetPx = with(density) { (if (isSetMode) segmentWidth else 0.dp).toPx() }
                val thumbOffsetPxState = animateFloatAsState(
                    targetValue = targetOffsetPx,
                    animationSpec = if (reduceMotion) {
                        tween(0)
                    } else {
                        com.example.shiftly.ui.theme.ShiftlyMotion.snappyControlSpring()
                    },
                    label = "cashModeThumbPx"
                )
                Box(
                    modifier = Modifier
                        .graphicsLayer { translationX = thumbOffsetPxState.value }
                        .width(segmentWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(brush = colors.accentBrush(), shape = RoundedCornerShape(14.dp))
                )
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(false to "Add cash", true to "Set balance").forEach { (setMode, label) ->
                        val selected = isSetMode == setMode
                        val labelColor by animateColorAsState(
                            targetValue = if (selected) colors.onAccent else colors.textSecondary,
                            animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
                            label = "cashModeLabelColor"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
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
                    "New total × ${formatHomeCurrency(currencySymbol, projectedBalance)}"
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
                    text = when {
                        editingWallet == null -> "Add wallet"
                        isExistingWithAdd -> editingWallet.name
                        else -> "Edit wallet"
                    },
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

            if (isExistingWithAdd) {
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
                        text = if (balancesHidden) "$currencySymbol ××××" else formatHomeCurrency(currencySymbol, currentBalance),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ).tabular(),
                        color = if (currentBalance > 0.004) colors.mintTextOnSurface else colors.textPrimary
                    )
                }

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
                            "New total × ${formatHomeCurrency(currencySymbol, projectedBalance)}"
                        } else {
                            null
                        },
                        currencySymbol = currencySymbol,
                        value = addAmountText,
                        onValueChange = { addAmountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) }
                    )

                    Spacer(modifier = Modifier.height(2.dp))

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
                    }

                    Spacer(modifier = Modifier.height(2.dp))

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
                            val presetBrand = remember(preset) { BankBrandCatalog.match(preset) }
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 36.dp)
                                    .clip(ShiftlyShapes.Chip)
                                    .background(
                                        if (isSelected) colors.azurePrimary else colors.inputSurface,
                                        ShiftlyShapes.Chip
                                    )
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        nameText = preset
                                    }
                                    .padding(
                                        start = if (presetBrand != null) 8.dp else 12.dp,
                                        end = 12.dp,
                                        top = 7.dp,
                                        bottom = 7.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (presetBrand != null) {
                                    BankBrandLogo(
                                        bankName = preset,
                                        size = 18.dp,
                                        cornerRadius = 5.dp
                                    )
                                }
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
                        onValueChange = { balanceText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) }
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
                    onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) }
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

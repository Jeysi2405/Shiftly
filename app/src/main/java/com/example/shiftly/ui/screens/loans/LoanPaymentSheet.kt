package com.example.shiftly.ui.screens.loans

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shiftly.data.local.InstallmentLoanEntity
import com.example.shiftly.data.local.InstallmentLoanWithPayments
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.data.local.LoanPaymentEntity
import com.example.shiftly.data.local.actualIsCompleted
import com.example.shiftly.data.local.actualProgressFraction
import com.example.shiftly.data.local.actualRemainingBalance
import com.example.shiftly.data.local.actualTotalPaid
import com.example.shiftly.data.local.contractEndDate
import com.example.shiftly.data.local.daysUntilNextDue
import com.example.shiftly.data.local.dueStatus
import com.example.shiftly.data.local.finalPrice
import com.example.shiftly.data.local.firstDueDate
import com.example.shiftly.data.local.interestPercent
import com.example.shiftly.data.local.isCompleted
import com.example.shiftly.data.local.monthlyPay
import com.example.shiftly.data.local.needsDueAttention
import com.example.shiftly.data.local.nextDueDate
import com.example.shiftly.data.local.paidMonthsClamped
import com.example.shiftly.data.local.principal
import com.example.shiftly.data.local.remainingMonths
import com.example.shiftly.data.local.startDate
import com.example.shiftly.data.local.toUtcMillis
import com.example.shiftly.data.local.totalInterest
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTopBarActionPill
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyScreenEntrance
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.navigation.QuickAddWalletOption
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.navigation.rememberQuickAddWalletOptions
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoanPaymentEditorBottomSheet(
    title: String,
    actionLabel: String = "Log payment",
    currencySymbol: String,
    initialAmount: Double,
    initialDateTimeMillis: Long,
    walletOptions: List<QuickAddWalletOption>,
    initialWalletName: String,
    loanName: String? = null,
    monthlyAmount: Double? = null,
    remainingBalance: Double? = null,
    onAddWallet: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (amountPaid: Double, datePaidMillis: Long, walletName: String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }

    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }
    val yesterday = remember(today) { today.minusDays(1) }
    val initialZoned = remember(initialDateTimeMillis) {
        Instant.ofEpochMilli(initialDateTimeMillis).atZone(zone)
    }

    var amountText by remember(initialAmount) {
        mutableStateOf(formatLoanEditable(initialAmount))
    }
    var selectedDate by remember { mutableStateOf(initialZoned.toLocalDate()) }
    var selectedWalletKey by remember(initialWalletName, walletOptions) {
        val matched = walletOptions.firstOrNull {
            it.key.equals(initialWalletName, ignoreCase = true) ||
                it.displayName.equals(initialWalletName, ignoreCase = true)
        }
        mutableStateOf(matched?.key ?: walletOptions.firstOrNull()?.key ?: "Cash In Hand")
    }
    val selectedWalletOption = remember(walletOptions, selectedWalletKey) {
        walletOptions.firstOrNull { it.key.equals(selectedWalletKey, ignoreCase = true) } ?: walletOptions.firstOrNull()
    }
    val preservedTime = remember(initialDateTimeMillis) { initialZoned.toLocalTime() }

    var showDatePicker by remember { mutableStateOf(false) }
    var showWalletPicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) { amountText.toDoubleOrNull()?.takeIf { it.isFinite() } }
    val isAmountValid = parsedAmount != null && parsedAmount > 0.0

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

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 12.dp
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                if (!loanName.isNullOrBlank()) {
                    Text(
                        text = loanName,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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

        // Hero Amount Card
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
                    text = "Payment amount",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondary
                )
                if (remainingBalance != null && remainingBalance > 0.004) {
                    Text(
                        text = "${formatHomeCurrency(cleanSymbol, remainingBalance)} left",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cleanSymbol,
                    style = heroStyle.copy(
                        color = if (amountText.isEmpty()) colors.textMuted else colors.textPrimary
                    )
                )
                Spacer(modifier = Modifier.width(3.dp))
                BasicTextField(
                    value = amountText,
                    onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 2) },
                    singleLine = true,
                    textStyle = heroStyle,
                    cursorBrush = SolidColor(colors.azureAccent),
                    visualTransformation = ShiftlyThousandsVisualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (amountText.isEmpty()) {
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
                if (amountText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { amountText = "" },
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

        // 1-tap quick-fill amount chips (Monthly / Full)
        val hasQuickAmounts = (monthlyAmount != null && monthlyAmount > 0.004) ||
            (remainingBalance != null && remainingBalance > 0.004)
        if (hasQuickAmounts) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (monthlyAmount != null && monthlyAmount > 0.004) {
                    val effectiveMonthly = remainingBalance?.let { minOf(monthlyAmount, it) } ?: monthlyAmount
                    val isSelected = parsedAmount != null && kotlin.math.abs(parsedAmount - effectiveMonthly) < 0.01
                    LoanQuickPill(
                        label = "Monthly · ${formatHomeCurrency(cleanSymbol, effectiveMonthly)}",
                        selected = isSelected,
                        onClick = {
                            haptics.lightTick()
                            amountText = formatLoanEditable(effectiveMonthly)
                        }
                    )
                }
                if (remainingBalance != null && remainingBalance > 0.004 &&
                    (monthlyAmount == null || remainingBalance > monthlyAmount + 0.01)
                ) {
                    val isSelected = parsedAmount != null && kotlin.math.abs(parsedAmount - remainingBalance) < 0.01
                    LoanQuickPill(
                        label = "Full · ${formatHomeCurrency(cleanSymbol, remainingBalance)}",
                        selected = isSelected,
                        onClick = {
                            haptics.lightTick()
                            amountText = formatLoanEditable(remainingBalance)
                        }
                    )
                }
            }
        }

        // Clean grouped Date + Wallet card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShiftlyShapes.Card)
                .background(colors.inputSurface, ShiftlyShapes.Card)
                .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
        ) {
            val dateLabel = when (selectedDate) {
                today -> "Today"
                yesterday -> "Yesterday"
                else -> selectedDate.format(shortDateFormatter)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        showDatePicker = true
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.CalendarToday,
                        contentDescription = null,
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Date",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = colors.textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = colors.textPrimary
                    )
                    Icon(
                        imageVector = PhosphorIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(1.dp)
                    .background(dividerColor)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        showWalletPicker = true
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = PhosphorIcons.AccountBalanceWallet,
                        contentDescription = null,
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Wallet",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = colors.textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = selectedWalletOption?.displayName ?: selectedWalletKey,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        selectedWalletOption?.let { w ->
                            Text(
                                text = formatHomeCurrency(cleanSymbol, w.balance),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 11.sp
                                ).tabular(),
                                color = colors.textMuted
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
        }

        Spacer(modifier = Modifier.height(2.dp))

        val ctaText = parsedAmount?.takeIf { isAmountValid }?.let {
            if (actionLabel.startsWith("Update", ignoreCase = true)) {
                "Update · ${formatHomeCurrency(cleanSymbol, it)}"
            } else {
                "Pay ${formatHomeCurrency(cleanSymbol, it)}"
            }
        } ?: actionLabel

        ShiftlyBlueSaveButton(
            text = ctaText,
            enabled = isAmountValid,
            onClick = {
                val amount = parsedAmount ?: return@ShiftlyBlueSaveButton
                haptics.confirm()
                val newZoned = ZonedDateTime.of(selectedDate, preservedTime, zone)
                onSave(
                    amount,
                    newZoned.toInstant().toEpochMilli(),
                    selectedWalletOption?.key ?: selectedWalletKey
                )
            }
        )
    }

    if (showDatePicker) {
        ShiftlyDatePickerDialog(
            title = "Select date",
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { pickedDate ->
                selectedDate = pickedDate
                showDatePicker = false
            }
        )
    }

    if (showWalletPicker) {
        QuickAddWalletPickerSheet(
            wallets = walletOptions,
            selectedWalletKey = selectedWalletOption?.key ?: selectedWalletKey,
            currencySymbol = cleanSymbol,
            enteredAmount = parsedAmount ?: 0.0,
            onSelect = { option ->
                selectedWalletKey = option.key
                showWalletPicker = false
            },
            onAddWallet = {
                showWalletPicker = false
                onDismiss()
                onAddWallet()
            },
            onDismiss = { showWalletPicker = false }
        )
    }
}

@Composable
internal fun LoanQuickPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(ShiftlyShapes.Chip)
            .background(
                if (selected) colors.azurePrimary else colors.inputSurface,
                ShiftlyShapes.Chip
            )
            .then(
                if (!selected) {
                    Modifier.shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT)
                } else {
                    Modifier
                }
            )
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp
            ).tabular(),
            color = if (selected) colors.onAccent else colors.textPrimary,
            maxLines = 1
        )
    }
}

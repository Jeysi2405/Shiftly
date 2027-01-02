package com.example.shiftly.ui.screens.duties

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.PaydayAutoSplitRule
import com.example.shiftly.data.local.PaydaySplitAllocation
import com.example.shiftly.data.local.PaydaySplitShareType
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.navigation.QuickAddWalletOption
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.screens.BankBrandCatalog
import com.example.shiftly.ui.screens.BankBrandLogo
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.utils.WalletBalanceCalculator
import java.util.UUID

private data class EditableSplitRow(
    val id: String,
    val walletKey: String,
    val shareType: PaydaySplitShareType,
    val valueText: String
)

private enum class SplitWalletPickerTargetKind {
    REMAINDER,
    ALLOCATION
}

private data class SplitWalletPickerTarget(
    val kind: SplitWalletPickerTargetKind,
    val allocationId: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaydayAutoSplitRuleSheet(
    rule: PaydayAutoSplitRule,
    currencySymbol: String,
    wallets: List<QuickAddWalletOption>,
    onSave: (PaydayAutoSplitRule) -> Unit,
    onAddWallet: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }

    val fallbackWalletKey = remember(wallets) {
        wallets.firstOrNull { it.isCard }?.key
            ?: wallets.firstOrNull()?.key
            ?: WalletBalanceCalculator.DEFAULT_CASH_WALLET_KEY
    }

    var enabled by remember(rule) { mutableStateOf(rule.enabled) }
    var remainderWalletKey by remember(rule, fallbackWalletKey) {
        mutableStateOf(
            rule.remainderWalletKey.trim().ifBlank { fallbackWalletKey }
        )
    }
    var rows by remember(rule) {
        mutableStateOf(
            rule.allocations.map { alloc ->
                EditableSplitRow(
                    id = alloc.id.ifBlank { UUID.randomUUID().toString() },
                    walletKey = alloc.walletKey,
                    shareType = alloc.shareType,
                    valueText = ShiftlyFormatters.formatEditableDecimal(alloc.value)
                )
            }
        )
    }
    var walletPickerTarget by remember { mutableStateOf<SplitWalletPickerTarget?>(null) }

    fun displayWalletName(key: String): String {
        val matched = wallets.firstOrNull { option ->
            WalletBalanceCalculator.matchesAccountKey(
                recordedName = key,
                accountKey = option.key,
                isCashInHand = WalletBalanceCalculator.isCashInHandName(option.key)
            )
        }
        return matched?.displayName ?: WalletBalanceCalculator.displayWalletLabel(key)
    }

    fun pickNextWalletKey(): String {
        val used = (rows.map { it.walletKey.lowercase() } + remainderWalletKey.lowercase()).toSet()
        return wallets.firstOrNull { it.key.lowercase() !in used }?.key
            ?: wallets.firstOrNull { !it.key.equals(remainderWalletKey, ignoreCase = true) }?.key
            ?: fallbackWalletKey
    }

    val parsedAllocations = remember(rows) {
        rows.mapNotNull { row ->
            val numeric = row.valueText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
                ?: return@mapNotNull null
            PaydaySplitAllocation(
                id = row.id,
                walletKey = row.walletKey,
                shareType = row.shareType,
                value = numeric
            )
        }
    }
    val totalPercent = remember(parsedAllocations) {
        parsedAllocations
            .filter { it.shareType == PaydaySplitShareType.PERCENT }
            .sumOf { it.value }
    }
    val percentOverLimit = totalPercent > 100.004
    val missingRowsWhenEnabled = enabled && parsedAllocations.isEmpty()
    val canSave = !percentOverLimit && !missingRowsWhenEnabled

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(title = "Payday auto-split")

        // Enable switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.inputSurface, RoundedCornerShape(20.dp))
                .border(0.5.dp, colors.divider, RoundedCornerShape(20.dp))
                .clickable(role = Role.Switch) {
                    haptics.lightTick()
                    enabled = !enabled
                    if (enabled && rows.isEmpty()) {
                        rows = listOf(
                            EditableSplitRow(
                                id = UUID.randomUUID().toString(),
                                walletKey = pickNextWalletKey(),
                                shareType = PaydaySplitShareType.PERCENT,
                                valueText = ""
                            )
                        )
                    }
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Auto-split payday",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary
            )
            ShiftlyIosSwitch(
                checked = enabled,
                onCheckedChange = { checked ->
                    haptics.lightTick()
                    enabled = checked
                    if (checked && rows.isEmpty()) {
                        rows = listOf(
                            EditableSplitRow(
                                id = UUID.randomUUID().toString(),
                                walletKey = pickNextWalletKey(),
                                shareType = PaydaySplitShareType.PERCENT,
                                valueText = ""
                            )
                        )
                    }
                }
            )
        }

        // Remainder wallet selector
        val remainderLabel = displayWalletName(remainderWalletKey)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 58.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.inputSurface, RoundedCornerShape(20.dp))
                .border(0.5.dp, colors.divider, RoundedCornerShape(20.dp))
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    walletPickerTarget = SplitWalletPickerTarget(SplitWalletPickerTargetKind.REMAINDER)
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                SplitWalletAvatar(walletName = remainderLabel)
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "Remaining goes to",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted
                    )
                    Text(
                        text = remainderLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = PhosphorIcons.ChevronRight,
                contentDescription = "Choose remainder wallet",
                tint = colors.textMuted,
                modifier = Modifier.size(17.dp)
            )
        }

        // Split rows card
        if (rows.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShiftlyShapes.Card)
                    .background(colors.inputSurface, ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.INPUT)
            ) {
                rows.forEachIndexed { idx, row ->
                    val walletLabel = displayWalletName(row.walletKey)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(ShiftlyShapes.Control)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        walletPickerTarget = SplitWalletPickerTarget(
                                            kind = SplitWalletPickerTargetKind.ALLOCATION,
                                            allocationId = row.id
                                        )
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SplitWalletAvatar(walletName = walletLabel, sizeDp = 26)
                                Text(
                                    text = walletLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = PhosphorIcons.ChevronRight,
                                    contentDescription = "Choose wallet",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    haptics.lightTick()
                                    rows = rows.filterNot { it.id == row.id }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.DeleteOutline,
                                    contentDescription = "Remove split",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SplitShareTypeToggle(
                                shareType = row.shareType,
                                currencySymbol = cleanSymbol,
                                onSelect = { nextType ->
                                    haptics.lightTick()
                                    rows = rows.map {
                                        if (it.id == row.id) it.copy(shareType = nextType, valueText = "") else it
                                    }
                                }
                            )

                            SplitValueInputField(
                                value = row.valueText,
                                shareType = row.shareType,
                                currencySymbol = cleanSymbol,
                                onValueChange = { raw ->
                                    val filtered = ShiftlyFormatters.filterDecimalInput(raw, maxDecimalPlaces = 2)
                                    rows = rows.map {
                                        if (it.id == row.id) it.copy(valueText = filtered) else it
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (idx < rows.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .height(1.dp)
                                .background(colors.divider)
                        )
                    }
                }
            }
        }

        // Full-width Add wallet split button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .clip(CircleShape)
                .background(colors.inputSurface, CircleShape)
                .shiftlyCardDepthOutline(CircleShape, ShiftlyOutlineVariant.INPUT)
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    enabled = true
                    rows = rows + EditableSplitRow(
                        id = UUID.randomUUID().toString(),
                        walletKey = pickNextWalletKey(),
                        shareType = PaydaySplitShareType.PERCENT,
                        valueText = ""
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Add,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "Add wallet split",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.azureAccent
                )
            }
        }

        if (percentOverLimit) {
            Text(
                text = "Percentages exceed 100%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.coralTextOnSurface,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else if (missingRowsWhenEnabled) {
            Text(
                text = "Add at least one split amount",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = colors.coralTextOnSurface,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        ShiftlyBlueSaveButton(
            text = "Save rule",
            enabled = canSave,
            onClick = {
                if (canSave) {
                    haptics.confirm()
                    onSave(
                        PaydayAutoSplitRule(
                            enabled = enabled && parsedAllocations.isNotEmpty(),
                            remainderWalletKey = remainderWalletKey,
                            allocations = parsedAllocations
                        )
                    )
                    onDismiss()
                }
            }
        )
    }

    walletPickerTarget?.let { target ->
        val currentKey = when (target.kind) {
            SplitWalletPickerTargetKind.REMAINDER -> remainderWalletKey
            SplitWalletPickerTargetKind.ALLOCATION ->
                rows.firstOrNull { it.id == target.allocationId }?.walletKey ?: fallbackWalletKey
        }
        QuickAddWalletPickerSheet(
            wallets = wallets,
            selectedWalletKey = currentKey,
            currencySymbol = currencySymbol,
            enteredAmount = 0.0,
            title = if (target.kind == SplitWalletPickerTargetKind.REMAINDER) {
                "Remaining wallet"
            } else {
                "Split wallet"
            },
            onSelect = { chosen ->
                when (target.kind) {
                    SplitWalletPickerTargetKind.REMAINDER -> {
                        remainderWalletKey = chosen.key
                    }
                    SplitWalletPickerTargetKind.ALLOCATION -> {
                        val id = target.allocationId
                        rows = rows.map { if (it.id == id) it.copy(walletKey = chosen.key) else it }
                    }
                }
                walletPickerTarget = null
            },
            onAddWallet = {
                walletPickerTarget = null
                onAddWallet?.invoke()
            },
            onDismiss = { walletPickerTarget = null }
        )
    }
}

@Composable
internal fun SplitWalletAvatar(
    walletName: String,
    sizeDp: Int = 30
) {
    val colors = ShiftlyColors.current
    val matchedBrand = remember(walletName) { BankBrandCatalog.match(walletName) }
    if (matchedBrand != null) {
        BankBrandLogo(
            bankName = walletName,
            size = sizeDp.dp,
            cornerRadius = 8.dp
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.card),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = PhosphorIcons.AccountBalanceWallet,
                contentDescription = null,
                tint = colors.iconNeutral,
                modifier = Modifier.size((sizeDp * 0.56f).dp)
            )
        }
    }
}

@Composable
private fun SplitShareTypeToggle(
    shareType: PaydaySplitShareType,
    currencySymbol: String,
    onSelect: (PaydaySplitShareType) -> Unit
) {
    val colors = ShiftlyColors.current
    val reduceMotion = rememberReduceMotionEnabled()
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.card, CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            PaydaySplitShareType.PERCENT to "%",
            PaydaySplitShareType.FIXED to currencySymbol
        ).forEach { (option, label) ->
            val selected = shareType == option
            val bg by animateColorAsState(
                targetValue = if (selected) colors.azurePrimary else colors.card,
                animationSpec = ShiftlyMotion.colorTween(reduceMotion),
                label = "splitTypeBg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) colors.onAccent else colors.textSecondary,
                animationSpec = ShiftlyMotion.colorTween(reduceMotion),
                label = "splitTypeFg"
            )
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 42.dp, minHeight = 36.dp)
                    .clip(CircleShape)
                    .background(bg, CircleShape)
                    .clickable(role = Role.RadioButton) { onSelect(option) }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SplitValueInputField(
    value: String,
    shareType: PaydaySplitShareType,
    currencySymbol: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val textStyle = MaterialTheme.typography.titleSmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        fontFeatureSettings = "tnum",
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        color = colors.textPrimary
    )
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.card, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (shareType == PaydaySplitShareType.FIXED) {
            Text(
                text = currencySymbol,
                style = textStyle,
                color = if (value.isEmpty()) colors.textMuted else colors.textSecondary
            )
            Spacer(modifier = Modifier.width(3.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(colors.azureAccent),
            visualTransformation = if (shareType == PaydaySplitShareType.FIXED) {
                ShiftlyThousandsVisualTransformation
            } else {
                androidx.compose.ui.text.input.VisualTransformation.None
            },
            decorationBox = { inner ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "0",
                            style = textStyle,
                            color = colors.textMuted,
                            maxLines = 1
                        )
                    }
                    inner()
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f)
        )
        if (shareType == PaydaySplitShareType.PERCENT) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "%",
                style = textStyle,
                color = if (value.isEmpty()) colors.textMuted else colors.textSecondary
            )
        }
    }
}

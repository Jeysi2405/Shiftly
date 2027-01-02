package com.example.shiftly.ui.screens.expense

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.ReceiptStorageHelper
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
import com.example.shiftly.ui.components.rememberAnimatedCurrencyAmount
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyDialogEntrance
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.navigation.QuickAddWalletOption
import com.example.shiftly.ui.navigation.QuickAddWalletPickerSheet
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.ShiftlyHeroAmountField
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.formatHomeCurrency
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private val ExpensePillShape = CircleShape
private val ExpenseItemShape = ShiftlyShapes.Card

fun categoryMaterialIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "all" -> PhosphorIcons.ToolsActive
        "food" -> PhosphorIcons.Restaurant
        "transport" -> PhosphorIcons.DirectionsCar
        "bills" -> PhosphorIcons.RequestQuote
        "supplies" -> PhosphorIcons.Inventory2
        "savings" -> PhosphorIcons.Savings
        "split bill" -> PhosphorIcons.CallSplit
        else -> PhosphorIcons.ShoppingBag
    }
}

fun categoryDisplayLabel(category: String): String {
    return if (category.equals("Split Bill", ignoreCase = true)) "Split bill" else category
}

private fun categoryAccentColor(category: String, colors: ShiftlyColors): Color {
    return when (category.lowercase()) {
        "all" -> colors.azureAccent
        "food" -> colors.iosOrange
        "transport" -> colors.azureAccent
        "bills" -> colors.nightDiffPurple
        "supplies" -> colors.azureAccent
        "savings" -> colors.mintBright
        "split bill" -> colors.azurePrimary
        else -> colors.coralBright
    }
}

@Composable
fun ExpenseSummaryCard(
    monthlyTotal: Double,
    expenseCount: Int = 0,
    totalReceiptCount: Int,
    categoryBreakdown: List<CategorySpendSummary>,
    currencySymbol: String,
    selectedMonth: YearMonth? = null,
    selectedCategory: String = "All",
    balancesHidden: Boolean = false,
    onSelectCategory: (String) -> Unit = {}
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }
    val cardShape = RoundedCornerShape(22.dp)
    val periodCaption = remember(selectedMonth, selectedCategory, locale) {
        val period = selectedMonth?.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))
        when {
            !selectedCategory.equals("All", ignoreCase = true) && period != null ->
                "${categoryDisplayLabel(selectedCategory)} · $period"
            !selectedCategory.equals("All", ignoreCase = true) ->
                "${categoryDisplayLabel(selectedCategory)} spend"
            period != null ->
                "Spent in $period"
            else ->
                "Total spent"
        }
    }
    val hasSpend = monthlyTotal > 0.004
    val amountColor = if (hasSpend) colors.coralTextOnSurface else colors.textPrimary
    val decimalColor = if (hasSpend) colors.coralTextOnSurface.copy(alpha = 0.62f) else colors.textMuted
    val countLabel = remember(expenseCount, totalReceiptCount) {
        val base = if (expenseCount == 1) "1 item" else "$expenseCount items"
        if (totalReceiptCount > 0) "$base · $totalReceiptCount receipt${if (totalReceiptCount == 1) "" else "s"}" else base
    }
    val reduceMotion = rememberReduceMotionEnabled()
    val animatedMonthlyTotal = rememberAnimatedCurrencyAmount(monthlyTotal)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(cardShape)
            .clip(cardShape)
            .background(colors.card, cardShape)
            .border(0.5.dp, colors.divider, cardShape)
            .animateContentSize(com.example.shiftly.ui.theme.ShiftlyMotion.sizeSpring(reduceMotion))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = periodCaption,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.inputSurface, CircleShape)
                    .border(0.5.dp, colors.divider, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ).tabular(),
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
        }

        val heroStyle = MaterialTheme.typography.displaySmall.copy(
            fontFamily = GoogleSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.8).sp
        ).tabular()
        ShiftlyPrivacyContent(hidden = balancesHidden) { hidden ->
            if (hidden) {
                Text(
                    text = "$cleanSymbol ••••",
                    style = heroStyle,
                    color = colors.textMuted
                )
            } else {
                Text(
                    text = buildHeroCurrencyAnnotatedString(
                        formattedAmount = formatHomeCurrency(cleanSymbol, animatedMonthlyTotal),
                        style = heroStyle,
                        decimalColor = decimalColor
                    ),
                    style = heroStyle,
                    color = amountColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (categoryBreakdown.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(ExpensePillShape)
                    .background(colors.progressTrack),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                categoryBreakdown.forEach { item ->
                    if (item.fraction > 0f) {
                        val animatedWeight by animateFloatAsState(
                            targetValue = item.fraction.coerceAtLeast(0.05f),
                            animationSpec = if (reduceMotion) tween(0) else com.example.shiftly.ui.theme.ShiftlyMotion.gentleFloatSpring(),
                            label = "expenseCategoryBarWeight"
                        )
                        Box(
                            modifier = Modifier
                                .weight(animatedWeight.coerceAtLeast(0.01f))
                                .fillMaxHeight()
                                .clip(ExpensePillShape)
                                .background(categoryAccentColor(item.category, colors))
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                categoryBreakdown.forEach { item ->
                    val pct = (item.fraction * 100f).roundToInt().coerceIn(0, 100)
                    val accentColor = categoryAccentColor(item.category, colors)
                    val isActive = selectedCategory.equals(item.category, ignoreCase = true)
                    val amountText = if (balancesHidden) "$cleanSymbol ••••" else formatHomeCurrency(cleanSymbol, item.totalAmount)
                    val pillBg by animateColorAsState(
                        targetValue = if (isActive) accentColor.copy(alpha = 0.16f) else colors.inputSurface,
                        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
                        label = "expenseLegendBg"
                    )
                    val pillText by animateColorAsState(
                        targetValue = if (isActive) accentColor else colors.textSecondary,
                        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.colorTween(reduceMotion),
                        label = "expenseLegendText"
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(color = pillBg, shape = CircleShape)
                            .border(
                                width = 0.5.dp,
                                color = if (isActive) accentColor.copy(alpha = 0.35f) else colors.divider,
                                shape = CircleShape
                            )
                            .shiftlyPressClickable(role = Role.Button) {
                                haptics.lightTick()
                                if (isActive) onSelectCategory("All") else onSelectCategory(item.category)
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(accentColor, CircleShape)
                        )
                        Text(
                            text = "${categoryDisplayLabel(item.category)} · $amountText ($pct%)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 11.5.sp
                            ).tabular(),
                            color = pillText,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseEmptyCard(
    selectedCategory: String,
    selectedMonth: YearMonth? = null,
    isCompletelyEmpty: Boolean = false,
    onClearFilters: (() -> Unit)? = null,
    onAddExpense: () -> Unit = {}
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val cardShape = RoundedCornerShape(22.dp)
    val emptyTitle = if (isCompletelyEmpty) {
        "No expenses yet"
    } else {
        "No matching expenses"
    }
    val emptySubtitle = ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(cardShape)
            .clip(cardShape)
            .background(colors.card, cardShape)
            .border(0.5.dp, colors.divider, cardShape)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(ShiftlyShapes.IconBadgeLarge)
                .background(colors.inputSurface, ShiftlyShapes.IconBadgeLarge)
                .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadgeLarge),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = PhosphorIcons.ReceiptLong,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = emptyTitle,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ),
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = emptySubtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp
            ),
            color = colors.textMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        if (isCompletelyEmpty) {
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(brush = colors.accentBrush(), shape = CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onAddExpense()
                    }
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Add expense",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = colors.onAccent
                )
            }
        } else if (onClearFilters != null) {
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(colors.azureContainer, CircleShape)
                    .border(0.5.dp, colors.azureAccent.copy(alpha = 0.25f), CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        onClearFilters()
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Clear filters",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = colors.azureAccent
                )
            }
        }
    }
}

@Composable
fun ExpenseDayGroupRow(
    expense: ExpenseEntity,
    currencySymbol: String,
    onViewReceipt: (ExpenseEntity) -> Unit,
    onClick: () -> Unit = {},
    balancesHidden: Boolean = false
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val currentYear = remember { LocalDate.now().year }
    val shortDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val fullDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val dateLabel = remember(expense.dateEpochDay, currentYear, shortDateFormatter, fullDateFormatter) {
        val localDate = LocalDate.ofEpochDay(expense.dateEpochDay)
        localDate.format(if (localDate.year == currentYear) shortDateFormatter else fullDateFormatter)
    }
    val hasReceipt by produceState(initialValue = false, expense.receiptImagePath) {
        value = withContext(Dispatchers.IO) {
            val path = expense.receiptImagePath
            !path.isNullOrBlank() && File(path).exists()
        }
    }
    val accent = categoryAccentColor(expense.category, colors)
    val walletLabel = remember(expense.walletName) {
        com.example.shiftly.utils.WalletBalanceCalculator.displayWalletLabel(expense.walletName)
    }
    val metaText = remember(expense.category, walletLabel) {
        "${categoryDisplayLabel(expense.category)} · $walletLabel"
    }
    val cleanSymbol = currencySymbol.trim().ifEmpty { "₱" }

    var rowTapCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card)
            .shiftlyPressClickable(role = Role.Button, onClickLabel = "Edit ${expense.title}") {
                rowTapCount++
                haptics.lightTick()
                onClick()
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
                    .size(40.dp)
                    .clip(ShiftlyShapes.IconBadge)
                    .background(colors.inputSurface, ShiftlyShapes.IconBadge)
                    .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadge),
                contentAlignment = Alignment.Center
            ) {
                com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                    imageVector = categoryMaterialIcon(expense.category),
                    contentDescription = expense.category,
                    tint = colors.iconNeutral,
                    triggerKey = rowTapCount,
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = expense.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (hasReceipt) {
                        var receiptTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape)
                                .shiftlyPressClickable(onClickLabel = "View receipt for ${expense.title}") {
                                    receiptTap++
                                    haptics.lightTick()
                                    onViewReceipt(expense)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                                imageVector = PhosphorIcons.AttachFile,
                                contentDescription = "View receipt",
                                tint = colors.iconNeutral,
                                triggerKey = receiptTap,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = if (balancesHidden) {
                    "$cleanSymbol ••••"
                } else {
                    formatHomeCurrency(cleanSymbol, expense.amount, showMinus = true)
                },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                ).tabular(),
                color = if (balancesHidden) colors.textMuted else colors.coralTextOnSurface,
                maxLines = 1
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                ).tabular(),
                color = colors.textMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ExpenseItemCard(
    expense: ExpenseEntity,
    currencySymbol: String,
    onViewReceipt: (ExpenseEntity) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit = {},
    dateFormatter: DateTimeFormatter? = null,
    containerColor: Color = ShiftlyColors.current.card,
    shape: Shape = ShiftlyShapes.Card,
    balancesHidden: Boolean = false
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val resolvedFormatter = dateFormatter ?: run {
        val locale = LocalConfiguration.current.locales[0]
        remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    }
    val dateLabel = remember(expense.dateEpochDay, resolvedFormatter) {
        LocalDate.ofEpochDay(expense.dateEpochDay).format(resolvedFormatter)
    }
    val hasReceipt by produceState(initialValue = false, expense.receiptImagePath) {
        value = withContext(Dispatchers.IO) {
            val path = expense.receiptImagePath
            !path.isNullOrBlank() && File(path).exists()
        }
    }
    val walletLabel = expense.walletName.trim().ifBlank { "Cash In Hand" }

    Surface(
        shape = shape,
        color = containerColor,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (containerColor == colors.card) {
                    Modifier.shiftlyCardDepthOutline(shape)
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp)
                .shiftlyPressClickable(onClickLabel = "Edit ${expense.title}") {
                    haptics.lightTick()
                    onClick()
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = categoryMaterialIcon(expense.category),
                contentDescription = expense.category,
                tint = colors.iconNeutral,
                modifier = Modifier.size(20.dp)
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${categoryDisplayLabel(expense.category)} · $walletLabel · $dateLabel",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (hasReceipt) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.azureAccent.copy(alpha = 0.12f), CircleShape)
                                .shiftlyPressClickable(onClickLabel = "View receipt for ${expense.title}") {
                                    haptics.lightTick()
                                    onViewReceipt(expense)
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "View receipt for ${expense.title}"
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.AttachFile,
                                contentDescription = null,
                                tint = colors.iconNeutral,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "Receipt",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = colors.azureAccent
                            )
                        }
                    }
                }
            }

            Text(
                text = if (balancesHidden) "••••" else formatHomeCurrency(currencySymbol, expense.amount, showMinus = true),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ).tabular(),
                color = colors.coralTextOnSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    currencySymbol: String,
    availableCategories: List<String> = ExpenseViewModel.EXPENSE_CATEGORIES,
    walletOptions: List<QuickAddWalletOption> = emptyList(),
    onAddWallet: () -> Unit = {},
    onAddCustomCategory: ((String) -> Unit)? = null,
    onDeleteCustomCategory: ((String) -> Unit)? = null,
    editingExpense: ExpenseEntity? = null,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onSaveExpense: (
        title: String,
        amount: Double,
        category: String,
        date: LocalDate,
        time: LocalTime,
        receiptPath: String?,
        walletName: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val originalReceiptPath = editingExpense?.receiptImagePath
    var savedReceiptPath by remember(editingExpense?.id) {
        mutableStateOf(originalReceiptPath)
    }

    val effectiveCategories = remember(availableCategories, editingExpense) {
        val base = availableCategories.ifEmpty { ExpenseViewModel.EXPENSE_CATEGORIES }
        val existingCat = editingExpense?.category?.trim().orEmpty()
        if (existingCat.isNotBlank() && base.none { it.equals(existingCat, ignoreCase = true) }) {
            base + existingCat
        } else {
            base
        }
    }

    val initialAmount = remember(editingExpense?.id) {
        editingExpense?.let {
            java.math.BigDecimal.valueOf(it.amount).setScale(3, java.math.RoundingMode.DOWN).stripTrailingZeros().toPlainString()
        }.orEmpty()
    }
    val initialDate = remember(editingExpense?.id) {
        editingExpense?.let { LocalDate.ofEpochDay(it.dateEpochDay) } ?: LocalDate.now()
    }
    val initialTime = remember(editingExpense?.id) {
        editingExpense?.createdAtMillis
            ?.takeIf { it > 0L }
            ?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalTime() }
            ?: LocalTime.now()
    }

    val dismissWithoutSaving: () -> Unit = {
        val draftPath = savedReceiptPath
        if (!draftPath.isNullOrBlank() && draftPath != originalReceiptPath) {
            scope.launch(Dispatchers.IO) {
                ReceiptStorageHelper.deleteReceiptFile(draftPath)
            }
        }
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = dismissWithoutSaving,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            AddExpenseSheetContent(
                currencySymbol = currencySymbol,
                savedReceiptPath = savedReceiptPath,
                onReceiptChanged = { savedReceiptPath = it },
                onDismiss = dismissWithoutSaving,
                onSaveExpense = { title, amount, category, date, time, path, walletName ->
                    onSaveExpense(title, amount, category, date, time, path, walletName)
                    onDismiss()
                },
                availableCategories = effectiveCategories,
                walletOptions = walletOptions,
                onAddWallet = {
                    dismissWithoutSaving()
                    onAddWallet()
                },
                onAddCustomCategory = onAddCustomCategory,
                onDeleteCustomCategory = onDeleteCustomCategory,
                initialAmount = initialAmount,
                initialTitle = editingExpense?.title.orEmpty(),
                initialCategory = editingExpense?.category ?: "Food",
                initialWalletName = editingExpense?.walletName ?: (walletOptions.firstOrNull()?.key ?: "Cash In Hand"),
                initialDate = initialDate,
                initialTime = initialTime,
                isEditing = editingExpense != null,
                onDelete = onDelete,
                editKey = editingExpense?.id,
                originalReceiptPath = originalReceiptPath
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseSheetContent(
    currencySymbol: String,
    savedReceiptPath: String?,
    onReceiptChanged: (String?) -> Unit,
    onDismiss: () -> Unit,
    onSaveExpense: (
        title: String,
        amount: Double,
        category: String,
        date: LocalDate,
        time: LocalTime,
        receiptPath: String?,
        walletName: String
    ) -> Unit,
    availableCategories: List<String> = ExpenseViewModel.EXPENSE_CATEGORIES,
    walletOptions: List<QuickAddWalletOption> = emptyList(),
    onAddWallet: () -> Unit = {},
    onAddCustomCategory: ((String) -> Unit)? = null,
    onDeleteCustomCategory: ((String) -> Unit)? = null,
    initialAmount: String = "",
    initialTitle: String = "",
    initialCategory: String = "Food",
    initialWalletName: String = "Cash In Hand",
    initialDate: LocalDate = LocalDate.now(),
    initialTime: LocalTime = LocalTime.now(),
    isEditing: Boolean = false,
    onDelete: (() -> Unit)? = null,
    editKey: Any? = null,
    originalReceiptPath: String? = null
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val categoryOptions = remember(availableCategories) {
        availableCategories.ifEmpty { ExpenseViewModel.EXPENSE_CATEGORIES }
    }
    val initialResolvedCategory = remember(editKey, categoryOptions, initialCategory) {
        categoryOptions.firstOrNull { it.equals(initialCategory, ignoreCase = true) }
            ?: categoryOptions.firstOrNull()
            ?: "Other"
    }
    val initialParsedAmount = remember(editKey, initialAmount) {
        initialAmount.toDoubleOrNull() ?: 0.0
    }

    var title by remember(editKey) { mutableStateOf(initialTitle) }
    var amountText by remember(editKey) { mutableStateOf(initialAmount) }
    var selectedCategory by remember(editKey, categoryOptions) {
        mutableStateOf(initialResolvedCategory)
    }
    var selectedWalletKey by remember(editKey, walletOptions) {
        val matched = walletOptions.firstOrNull {
            it.key.equals(initialWalletName, ignoreCase = true) ||
                it.displayName.equals(initialWalletName, ignoreCase = true)
        }
        mutableStateOf(matched?.key ?: walletOptions.firstOrNull()?.key ?: initialWalletName.ifBlank { "Cash In Hand" })
    }
    val selectedWalletOption = remember(walletOptions, selectedWalletKey) {
        walletOptions.firstOrNull { it.key.equals(selectedWalletKey, ignoreCase = true) } ?: walletOptions.firstOrNull()
    }
    var selectedDate by remember(editKey) { mutableStateOf(initialDate) }
    var selectedTime by remember(editKey) { mutableStateOf(initialTime) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCategoryPrompt by remember { mutableStateOf(false) }
    var showWalletPrompt by remember { mutableStateOf(false) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isProcessingCameraPhoto by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val previousPath = savedReceiptPath
            coroutineScope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    if (!previousPath.isNullOrBlank() && previousPath != originalReceiptPath) {
                        ReceiptStorageHelper.deleteReceiptFile(previousPath)
                    }
                    ReceiptStorageHelper.saveUriToLocalReceipts(context, uri)
                }
                onReceiptChanged(savedPath)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null) {
            isProcessingCameraPhoto = true
            val previousPath = savedReceiptPath
            coroutineScope.launch {
                try {
                    val savedPath = withContext(Dispatchers.IO) {
                        if (file.exists() && file.length() > 0L) {
                            ReceiptStorageHelper.applyTimestampWatermark(file)
                            if (!previousPath.isNullOrBlank() && previousPath != originalReceiptPath) {
                                ReceiptStorageHelper.deleteReceiptFile(previousPath)
                            }
                            file.absolutePath
                        } else {
                            file.delete()
                            null
                        }
                    }
                    if (savedPath != null) {
                        onReceiptChanged(savedPath)
                    }
                } finally {
                    isProcessingCameraPhoto = false
                }
            }
        } else if (file != null) {
            coroutineScope.launch(Dispatchers.IO) {
                file.delete()
            }
        }
    }

    val thumbSizePx = with(LocalDensity.current) { 40.dp.roundToPx() }
    val receiptThumbRequest = remember(savedReceiptPath, thumbSizePx, context) {
        savedReceiptPath?.let { path ->
            ImageRequest.Builder(context)
                .data(File(path))
                .size(thumbSizePx, thumbSizePx)
                .scale(Scale.FILL)
                .crossfade(true)
                .build()
        }
    }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val isValid = title.trim().isNotBlank() && parsedAmount.isFinite() && parsedAmount > 0.0
    val canSubmit = isValid && !isProcessingCameraPhoto

    val anyChildPickerOpen = showCategoryPrompt || showWalletPrompt || showTimePicker || showDatePicker
    val dragHandleAlpha by animateFloatAsState(
        targetValue = if (anyChildPickerOpen) 0f else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "expenseDragHandleAlpha"
    )

    val formScrollState = rememberScrollState()
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showFooterDivider = imeVisible || formScrollState.canScrollForward

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 38.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(colors.dragHandle.copy(alpha = 0.72f * dragHandleAlpha))
                )
            }

            ShiftlySheetHeader(
                title = if (isEditing) "Edit expense" else "Add expense",
                onClose = onDismiss,
                leadingContent = if (isEditing && onDelete != null) {
                    {
                        var delExpTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape)
                                .border(0.5.dp, colors.divider, CircleShape)
                                .shiftlyPressClickable(role = Role.Button) {
                                    delExpTap++
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDelete()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                                imageVector = PhosphorIcons.DeleteOutline,
                                contentDescription = "Delete expense",
                                tint = colors.iconNeutral,
                                triggerKey = delExpTap,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    null
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(formScrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShiftlyHeroAmountField(
            label = "Amount",
            value = amountText,
            onValueChange = { amountText = ShiftlyFormatters.filterDecimalInput(it, maxDecimalPlaces = 3) },
            currencySymbol = currencySymbol,
            placeholder = "0"
        )

        // Quick amount chips (+50, +100, +500) matching Quick Add
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(50, 100, 500).forEach { delta ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val updated = (parsedAmount.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0) + delta
                            amountText = java.math.BigDecimal.valueOf(updated)
                                .setScale(3, java.math.RoundingMode.DOWN)
                                .stripTrailingZeros()
                                .toPlainString()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+$delta",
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Category",
                value = categoryDisplayLabel(selectedCategory),
                onClick = { showCategoryPrompt = true },
                leadingIconVector = categoryMaterialIcon(selectedCategory),
                leadingIconTint = colors.textSecondary,
                showChevron = true,
                centerContent = false,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Wallet",
                value = selectedWalletOption?.displayName ?: selectedWalletKey,
                subtitle = selectedWalletOption?.let { formatHomeCurrency(currencySymbol, it.balance) },
                subtitleColor = if ((selectedWalletOption?.balance ?: 0.0) <= 0.0) colors.textMuted else colors.textSecondary,
                onClick = { showWalletPrompt = true },
                isTabular = true,
                showChevron = true,
                centerContent = false,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Date",
                value = selectedDate.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconVector = PhosphorIcons.CalendarToday,
                leadingIconTint = colors.textSecondary,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Time",
                value = selectedTime.format(timeFormatter),
                onClick = { showTimePicker = true },
                leadingIconVector = PhosphorIcons.AccessTime,
                leadingIconTint = colors.textSecondary,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
        }

        ShiftlyBoldTextField(
            label = "Description",
            value = title,
            onValueChange = { title = it },
            placeholder = "What's this for?",
            modifier = Modifier.fillMaxWidth()
        )

        // Compact receipt row matching Quick Add (flat borderless pills)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Receipt",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = colors.textSecondaryStrong
            )

            if (receiptThumbRequest != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = receiptThumbRequest,
                        contentDescription = "Receipt preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Text(
                        text = "Attached",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.mintTextOnSurface
                    )
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val oldPath = savedReceiptPath
                            onReceiptChanged(null)
                            if (!oldPath.isNullOrBlank() && oldPath != originalReceiptPath) {
                                coroutineScope.launch(Dispatchers.IO) {
                                    ReceiptStorageHelper.deleteReceiptFile(oldPath)
                                }
                            }
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Remove receipt",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val galleryInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessingCameraPhoto,
                        interactionSource = galleryInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.inputSurface,
                            contentColor = colors.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .shiftlyPressEffect(galleryInteraction)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Gallery,
                            contentDescription = null,
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Gallery",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        )
                    }

                    val cameraInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            coroutineScope.launch {
                                val created = withContext(Dispatchers.IO) {
                                    runCatching {
                                        ReceiptStorageHelper.createCameraReceiptTarget(context)
                                    }.getOrNull()
                                } ?: return@launch
                                pendingCameraFile = created.first
                                val launched = runCatching {
                                    cameraLauncher.launch(created.second)
                                }.isSuccess
                                if (!launched) {
                                    pendingCameraFile = null
                                    withContext(Dispatchers.IO) { created.first.delete() }
                                }
                            }
                        },
                        enabled = !isProcessingCameraPhoto,
                        interactionSource = cameraInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.inputSurface,
                            contentColor = colors.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .shiftlyPressEffect(cameraInteraction)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Camera,
                            contentDescription = null,
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isProcessingCameraPhoto) "Saving..." else "Camera",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }
        }

        // Pinned Save Expense footer always displayed directly above the keyboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.sheetSurface)
        ) {
            if (showFooterDivider) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.divider)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(
                        top = if (showFooterDivider) 10.dp else 4.dp,
                        bottom = if (imeVisible) 10.dp else 24.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!canSubmit && !isProcessingCameraPhoto && !imeVisible) {
                    val clue = when {
                        parsedAmount <= 0.0 -> "Enter an amount above ${currencySymbol}0"
                        title.trim().isBlank() -> "Add a short description"
                        else -> ""
                    }
                    if (clue.isNotEmpty()) {
                        Text(
                            text = clue,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 12.sp
                            ),
                            color = colors.textMuted,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }

                val saveLabel = when {
                    isEditing -> "Save changes"
                    canSubmit -> "Save expense × ${formatHomeCurrency(currencySymbol, parsedAmount)}"
                    else -> "Save expense"
                }

                ShiftlyBlueSaveButton(
                    text = saveLabel,
                    enabled = canSubmit,
                    onClick = {
                        if (canSubmit) {
                            onSaveExpense(
                                title.trim(),
                                parsedAmount,
                                selectedCategory,
                                selectedDate,
                                selectedTime,
                                savedReceiptPath,
                                selectedWalletOption?.key ?: selectedWalletKey
                            )
                        }
                    }
                )
            }
        }
    }

    if (showCategoryPrompt) {
        CategoryPromptSheet(
            categoryOptions = categoryOptions,
            selectedCategory = selectedCategory,
            onSelectCategory = { selectedCategory = it },
            onAddCustomCategory = onAddCustomCategory?.let { adder ->
                { name ->
                    adder(name)
                    selectedCategory = name
                }
            },
            onDeleteCustomCategory = onDeleteCustomCategory,
            onDismiss = { showCategoryPrompt = false }
        )
    }

    if (showWalletPrompt) {
        QuickAddWalletPickerSheet(
            wallets = walletOptions,
            selectedWalletKey = selectedWalletOption?.key ?: selectedWalletKey,
            currencySymbol = currencySymbol,
            enteredAmount = parsedAmount,
            onSelect = { option ->
                selectedWalletKey = option.key
                showWalletPrompt = false
            },
            onAddWallet = {
                showWalletPrompt = false
                onAddWallet()
            },
            onDismiss = { showWalletPrompt = false }
        )
    }

    if (showTimePicker) {
        ShiftlyTimePickerDialog(
            title = "Select time",
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                selectedTime = LocalTime.of(h, m)
                showTimePicker = false
            }
        )
    }

    if (showDatePicker) {
        ShiftlyDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                selectedDate = picked
                showDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPromptSheet(
    categoryOptions: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onAddCustomCategory: ((String) -> Unit)? = null,
    onDeleteCustomCategory: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newCategoryInput by remember { mutableStateOf("") }
    val tileShape = RoundedCornerShape(16.dp)

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(title = "Category")

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categoryOptions.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { category ->
                        val isSelected = category.equals(selectedCategory, ignoreCase = true)
                        val displayLabel = categoryDisplayLabel(category)
                        val accent = when (category.trim().lowercase()) {
                            "food" -> colors.iosOrange
                            "transport" -> colors.azureAccent
                            "bills" -> colors.nightDiffPurple
                            "savings" -> colors.mintBright
                            "other" -> colors.textSecondary
                            else -> colors.azureAccent
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                .clip(tileShape)
                                .background(
                                    color = if (isSelected) colors.azureContainer.copy(alpha = 0.72f) else colors.inputSurface,
                                    shape = tileShape
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.5.dp,
                                    color = if (isSelected) colors.azureAccent.copy(alpha = 0.4f) else colors.divider,
                                    shape = tileShape
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.lightTick()
                                    onSelectCategory(category)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .semantics(mergeDescendants = true) {
                                    selected = isSelected
                                    contentDescription = displayLabel
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(ShiftlyShapes.IconBadgeCompact)
                                    .background(
                                        color = if (isSelected) colors.textPrimary else colors.inputSurface,
                                        shape = ShiftlyShapes.IconBadgeCompact
                                    )
                                    .then(
                                        if (!isSelected) Modifier.border(0.5.dp, colors.divider, ShiftlyShapes.IconBadgeCompact) else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryMaterialIcon(category),
                                    contentDescription = null,
                                    tint = if (isSelected) colors.background else colors.iconNeutral,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 13.5.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            val isCustom = !com.example.shiftly.utils.ExpenseCategoryCatalog.isDefaultCategory(category)
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(colors.azurePrimary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Check,
                                        contentDescription = "Selected",
                                        tint = colors.onAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            } else if (isCustom && onDeleteCustomCategory != null) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .shiftlyPressClickable(role = Role.Button) {
                                            haptics.lightTick()
                                            onDeleteCustomCategory(category)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Close,
                                        contentDescription = "Remove $displayLabel",
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            if (onAddCustomCategory != null) {
                val cleanNew = newCategoryInput.trim().replace(Regex("\\s+"), " ").take(24)
                val canAdd = cleanNew.isNotEmpty() &&
                    categoryOptions.none { it.equals(cleanNew, ignoreCase = true) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    ShiftlyFormTextField(
                        label = "New category",
                        value = newCategoryInput,
                        onValueChange = { if (it.length <= 24) newCategoryInput = it },
                        placeholder = "e.g. Coffee, Groceries",
                        capitalization = KeyboardCapitalization.Words,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (canAdd) {
                                haptics.confirm()
                                onAddCustomCategory(cleanNew)
                                newCategoryInput = ""
                                onDismiss()
                            }
                        },
                        enabled = canAdd,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = colors.onAccent,
                            disabledContainerColor = colors.inputSurface,
                            disabledContentColor = colors.disabledContent
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptViewerDialog(
    expense: ExpenseEntity,
    currencySymbol: String,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val context = LocalContext.current
    val path = expense.receiptImagePath ?: return
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val dateLabel = remember(expense.dateEpochDay, dateFormatter) {
        LocalDate.ofEpochDay(expense.dateEpochDay).format(dateFormatter)
    }
    val receiptRequest = remember(path, context) {
        ImageRequest.Builder(context)
            .data(File(path))
            .size(1440, 1440)
            .scale(Scale.FIT)
            .crossfade(true)
            .build()
    }

    var targetZoom by remember { mutableStateOf(1f) }
    val animatedZoom by animateFloatAsState(
        targetValue = targetZoom,
        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.fluidSpring(),
        label = "receiptZoom"
    )
    var panOffsetX by remember { mutableStateOf(0f) }
    var panOffsetY by remember { mutableStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = ShiftlyShapes.Dialog,
            color = colors.surface,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shiftlyDialogEntrance()
                .clip(ShiftlyShapes.Dialog)
                .shiftlyCardDepthOutline(ShiftlyShapes.Dialog, ShiftlyOutlineVariant.CARD)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                            text = expense.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitleAnnotated = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = colors.coralTextOnSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            ) {
                                append(formatHomeCurrency(currencySymbol, expense.amount))
                            }
                            withStyle(SpanStyle(color = colors.textMuted)) {
                                append(" · $dateLabel")
                            }
                        }
                        Text(
                            text = subtitleAnnotated,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = GoogleSansFontFamily).tabular()
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .clip(ExpenseItemShape)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (targetZoom > 1.05f) {
                                        targetZoom = 1f
                                        panOffsetX = 0f
                                        panOffsetY = 0f
                                    } else {
                                        targetZoom = 2.2f
                                    }
                                },
                                onTap = {
                                    if (targetZoom > 1.05f) {
                                        targetZoom = 1f
                                        panOffsetX = 0f
                                        panOffsetY = 0f
                                    } else {
                                        targetZoom = 1.8f
                                    }
                                }
                            )
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (targetZoom * zoom).coerceIn(1f, 4f)
                                targetZoom = nextScale
                                if (nextScale <= 1.02f) {
                                    panOffsetX = 0f
                                    panOffsetY = 0f
                                } else {
                                    panOffsetX += pan.x
                                    panOffsetY += pan.y
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = receiptRequest,
                        contentDescription = "Receipt Proof",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = animatedZoom
                                scaleY = animatedZoom
                                translationX = panOffsetX
                                translationY = panOffsetY
                            }
                    )
                }
            }
        }
    }
}

package com.example.shiftly.ui.screens.expense

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextAlign
import com.example.shiftly.ui.theme.GlassHairlineRim
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import com.example.shiftly.R
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.ReceiptStorageHelper
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyEmptyState
import com.example.shiftly.ui.components.ShiftlyFormSelectorField
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyGlassCard
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyOptionPickerBottomSheet
import com.example.shiftly.ui.components.ShiftlyProgressBar
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetCloseButton
import com.example.shiftly.ui.components.ShiftlySheetDragHandle
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.OledInputGray
import com.example.shiftly.ui.screens.OledInputGrayBorder
import com.example.shiftly.ui.screens.OledPureWhite
import com.example.shiftly.ui.screens.OledSecondaryGlass
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.ShiftlyBoldSelectorField
import com.example.shiftly.ui.screens.ShiftlyBoldTextField
import com.example.shiftly.ui.screens.ShiftlyRedCloseButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val ExpensePillShape = RoundedCornerShape(14.dp)
private val ExpenseItemShape = ShiftlyShapes.Card
private val ExpenseFieldShape = ShiftlyShapes.Control
private val ExpenseChipShape = RoundedCornerShape(14.dp)
private val ExpenseThumbShape = RoundedCornerShape(14.dp)
private val ExpenseSheetTopShape = ShiftlyShapes.Sheet
private val ExpenseCategorySheetTopShape = ShiftlyShapes.Sheet

@DrawableRes
fun categoryIcon(category: String): Int {
    return when (category.lowercase()) {
        "food" -> R.drawable.ic_lucide_utensils
        "transport" -> R.drawable.ic_lucide_car
        "bills" -> R.drawable.ic_lucide_receipt
        "supplies" -> R.drawable.ic_lucide_package
        "savings" -> R.drawable.ic_lucide_piggy_bank
        "split bill" -> R.drawable.ic_lucide_split
        else -> R.drawable.ic_lucide_shopping_bag
    }
}

fun categoryMaterialIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "food" -> Icons.Rounded.Restaurant
        "transport" -> Icons.Rounded.DirectionsCar
        "bills" -> Icons.Rounded.Receipt
        "supplies" -> Icons.Rounded.Inventory2
        "savings" -> Icons.Rounded.Savings
        "split bill" -> Icons.Rounded.CallSplit
        else -> Icons.Rounded.ShoppingBag
    }
}

@Composable
fun ExpenseSummaryCard(
    monthlyTotal: Double,
    monthlyBudget: Double = 0.0,
    totalReceiptCount: Int,
    categoryBreakdown: List<CategorySpendSummary>,
    currencySymbol: String,
    selectedMonth: YearMonth = YearMonth.now()
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val periodLabel = remember(selectedMonth, locale) {
        selectedMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))
    }
    val topLegendCategories = remember(categoryBreakdown) { categoryBreakdown.take(4) }
    val segmentPalette = remember(
        colors.coralBright,
        colors.azureAccent,
        colors.mintBright,
        colors.nightDiffPurple,
        colors.iosOrange
    ) {
        listOf(
            colors.coralBright,
            colors.azureAccent,
            colors.mintBright,
            colors.nightDiffPurple,
            colors.iosOrange
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = periodLabel,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = colors.textSecondary,
            modifier = Modifier.padding(start = 4.dp)
        )

        ShiftlyGlassCard(contentPadding = PaddingValues(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ShiftlyFormatters.formatCurrency(currencySymbol, monthlyTotal),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp
                        ).tabular(),
                        color = colors.coralTextOnSurface
                    )

                    if (totalReceiptCount > 0) {
                        Text(
                            text = "$totalReceiptCount receipt(s) saved",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium
                            ).tabular(),
                            color = colors.textSecondary
                        )
                    }
                }

                if (categoryBreakdown.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(ExpensePillShape)
                            .background(colors.cardElevated),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        categoryBreakdown.forEachIndexed { index, item ->
                            if (item.fraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .weight(item.fraction.coerceAtLeast(0.05f))
                                        .fillMaxHeight()
                                        .clip(ExpensePillShape)
                                        .background(segmentPalette[index % segmentPalette.size])
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        topLegendCategories.forEachIndexed { index, item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(segmentPalette[index % segmentPalette.size])
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${item.category} (${ShiftlyFormatters.formatCurrency(currencySymbol, item.totalAmount)})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ).tabular(),
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseCategoryFilterRow(
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithCache {
                val fadeBrush = Brush.horizontalGradient(
                    0.0f to Color.Black,
                    0.88f to Color.Black,
                    1.0f to Color.Transparent
                )
                onDrawWithContent {
                    drawContent()
                    drawRect(
                        brush = fadeBrush,
                        blendMode = BlendMode.DstIn
                    )
                }
            }
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(start = 16.dp, end = 36.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            val isSelected = selectedCategory == category
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(ExpensePillShape)
                    .background(if (isSelected) colors.azurePrimary else colors.card)
                    .shiftlyPressClickable(role = Role.Tab) {
                        if (!isSelected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectCategory(category)
                    }
                    .semantics(mergeDescendants = true) {
                        selected = isSelected
                        contentDescription = "$category expenses filter"
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) colors.onAzurePrimary else colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun ExpenseEmptyCard(
    selectedCategory: String,
    selectedMonth: YearMonth = YearMonth.now()
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val monthLabel = remember(selectedMonth, locale) {
        selectedMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))
    }
    val emptyTitle = if (selectedCategory != "All") {
        "No $selectedCategory expenses in $monthLabel"
    } else {
        "No expenses in $monthLabel"
    }

    Surface(
        shape = ShiftlyShapes.Card,
        color = colors.card,
        border = BorderStroke(1.dp, GlassHairlineRim),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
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
    shape: Shape = ExpenseItemShape
) {
    val colors = ShiftlyColors.current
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
    val isSplitItem = expense.category.equals("Split Bill", ignoreCase = true)
    val isSavingsItem = expense.category.equals("Savings", ignoreCase = true)

    Surface(
        shape = shape,
        color = containerColor,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyPressClickable(onClickLabel = "Edit ${expense.title}", onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShiftlyIosIconTile(
                iconRes = categoryIcon(expense.category),
                backgroundColor = when {
                    isSavingsItem -> colors.mintBright
                    isSplitItem -> colors.azurePrimary
                    else -> colors.coralBright
                },
                size = 28.dp,
                cornerRadius = 9.dp,
                iconSize = 22.dp,
                contentDescription = expense.category
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${expense.category}  •  $dateLabel",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily),
                    color = colors.textSecondary
                )

                if (hasReceipt) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(ExpenseChipShape)
                            .shiftlyPressClickable(onClickLabel = "View receipt for ${expense.title}") {
                                onViewReceipt(expense)
                            }
                            .semantics(mergeDescendants = true) {
                                contentDescription = "View receipt for ${expense.title}"
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Surface(
                            shape = ExpensePillShape,
                            color = colors.azureContainer,
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShiftlyAnimatedIcon(
                                    iconRes = R.drawable.ic_lucide_paperclip,
                                    contentDescription = null,
                                    tint = colors.azureInk,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Receipt",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.azureInk
                                )
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = ShiftlyFormatters.formatCurrency(currencySymbol, expense.amount, showMinus = true),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ).tabular(),
                    color = colors.coralInk
                )
                val deleteInteraction = remember { MutableInteractionSource() }
                var deleteTapCount by remember { mutableIntStateOf(0) }
                IconButton(
                    onClick = {
                        deleteTapCount++
                        onDelete()
                    },
                    interactionSource = deleteInteraction,
                    modifier = Modifier
                        .size(48.dp)
                        .shiftlyPressEffect(deleteInteraction)
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = R.drawable.ic_lucide_trash_2,
                        contentDescription = "Delete Expense ${expense.title}",
                        tint = colors.coralInk.copy(alpha = 0.85f),
                        triggerKey = deleteTapCount,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    currencySymbol: String,
    availableCategories: List<String> = ExpenseViewModel.EXPENSE_CATEGORIES,
    editingExpense: ExpenseEntity? = null,
    onDismiss: () -> Unit,
    onSaveExpense: (title: String, amount: Double, category: String, date: LocalDate, receiptPath: String?) -> Unit
) {
    val colors = ShiftlyColors.current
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
            val rounded = (it.amount * 100.0).roundToLong()
            if (rounded % 100L == 0L) (rounded / 100L).toString()
            else "%.2f".format(Locale.US, it.amount)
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
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            AddExpenseSheetContent(
                currencySymbol = currencySymbol,
                savedReceiptPath = savedReceiptPath,
                onReceiptChanged = { savedReceiptPath = it },
                onDismiss = dismissWithoutSaving,
                onSaveExpense = { title, amount, category, date, path ->
                    onSaveExpense(title, amount, category, date, path)
                    onDismiss()
                },
                availableCategories = effectiveCategories,
                initialAmount = initialAmount,
                initialTitle = editingExpense?.title.orEmpty(),
                initialCategory = editingExpense?.category ?: "Food",
                initialDate = initialDate,
                initialTime = initialTime,
                isEditing = editingExpense != null,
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
    onSaveExpense: (title: String, amount: Double, category: String, date: LocalDate, receiptPath: String?) -> Unit,
    availableCategories: List<String> = ExpenseViewModel.EXPENSE_CATEGORIES,
    initialAmount: String = "",
    initialTitle: String = "",
    initialCategory: String = "Food",
    initialDate: LocalDate = LocalDate.now(),
    initialTime: LocalTime = LocalTime.now(),
    isEditing: Boolean = false,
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
    var selectedDate by remember(editKey) { mutableStateOf(initialDate) }
    var selectedTime by remember(editKey) { mutableStateOf(initialTime) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCategoryPrompt by remember { mutableStateOf(false) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isProcessingCameraPhoto by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val amountFocusRequester = remember { FocusRequester() }
    LaunchedEffect(editKey, isEditing) {
        if (!isEditing) {
            amountFocusRequester.requestFocus()
        }
    }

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

    val thumbSizePx = with(LocalDensity.current) { 52.dp.roundToPx() }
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
    val hasChanges = remember(
        isEditing,
        title,
        initialTitle,
        amountText,
        initialAmount,
        parsedAmount,
        initialParsedAmount,
        selectedCategory,
        initialResolvedCategory,
        selectedDate,
        initialDate,
        selectedTime,
        initialTime,
        savedReceiptPath,
        originalReceiptPath
    ) {
        if (!isEditing) {
            true
        } else {
            title.trim() != initialTitle.trim() ||
                kotlin.math.abs(parsedAmount - initialParsedAmount) > 0.0001 ||
                amountText.isBlank() != initialAmount.isBlank() ||
                !selectedCategory.equals(initialResolvedCategory, ignoreCase = true) ||
                selectedDate != initialDate ||
                selectedTime.hour != initialTime.hour ||
                selectedTime.minute != initialTime.minute ||
                savedReceiptPath != originalReceiptPath
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.28f))
            )
        }

        ShiftlySheetHeader(title = if (isEditing) "Edit Expense" else "Add Expense")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldTextField(
                label = "Amount",
                value = amountText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) amountText = filtered
                },
                placeholder = "0.00",
                leadingPrefix = currencySymbol,
                prefixColor = OledPureWhite,
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
                isTabular = true,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Category",
                value = selectedCategory,
                onClick = { showCategoryPrompt = true },
                leadingIconVector = categoryMaterialIcon(selectedCategory),
                leadingIconTint = OledPureWhite,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Date",
                value = selectedDate.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconVector = Icons.Rounded.CalendarToday,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )

            ShiftlyBoldSelectorField(
                label = "Time",
                value = selectedTime.format(timeFormatter),
                onClick = { showTimePicker = true },
                leadingIconVector = Icons.Rounded.AccessTime,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "RECEIPT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.5.sp
                ),
                color = OledSecondaryGlass
            )

            if (receiptThumbRequest != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .oledFlatSurface(
                            shape = RoundedCornerShape(16.dp),
                            backgroundColor = OledInputGray,
                            borderColor = OledInputGrayBorder
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = receiptThumbRequest,
                        contentDescription = "Receipt preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Text(
                        text = "Receipt attached",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = OledPureWhite,
                        modifier = Modifier.weight(1f)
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
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove receipt",
                            tint = OledPureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                        border = BorderStroke(1.dp, OledInputGrayBorder),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OledInputGray,
                            contentColor = OledPureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .shiftlyPressEffect(galleryInteraction)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = OledPureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gallery",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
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
                        border = BorderStroke(1.dp, OledInputGrayBorder),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OledInputGray,
                            contentColor = OledPureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .shiftlyPressEffect(cameraInteraction)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            tint = OledPureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isProcessingCameraPhoto) "Saving..." else "Camera",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }

        ShiftlyBoldTextField(
            label = "Description",
            value = title,
            onValueChange = { title = it },
            placeholder = "What your expenses for?",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        AnimatedContent(
            targetState = isEditing && !hasChanges,
            transitionSpec = {
                fadeIn(tween(160, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(120, easing = FastOutSlowInEasing))
            },
            label = "editExpenseActionButton"
        ) { showCloseButton ->
            if (showCloseButton) {
                ShiftlyRedCloseButton(
                    text = "Close",
                    onClick = onDismiss
                )
            } else {
                ShiftlyBlueSaveButton(
                    text = "Save",
                    enabled = canSubmit,
                    onClick = {
                        if (canSubmit) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSaveExpense(title.trim(), parsedAmount, selectedCategory, selectedDate, savedReceiptPath)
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
            onDismiss = { showCategoryPrompt = false }
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            is24Hour = false
        )
        ShiftlyDialogShell(
            title = "Select Time",
            onDismiss = { showTimePicker = false },
            actionLabel = "Done",
            onAction = {
                selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                showTimePicker = false
            }
        ) {
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = colors.cardElevated,
                        clockDialSelectedContentColor = colors.onAzurePrimary,
                        clockDialUnselectedContentColor = colors.textSecondary,
                        selectorColor = colors.azurePrimary,
                        containerColor = colors.surface,
                        periodSelectorBorderColor = Color.Transparent,
                        periodSelectorSelectedContainerColor = colors.azurePrimary,
                        periodSelectorUnselectedContainerColor = colors.cardElevated,
                        periodSelectorSelectedContentColor = colors.onAzurePrimary,
                        periodSelectorUnselectedContentColor = colors.textSecondary,
                        timeSelectorSelectedContainerColor = colors.cardElevated,
                        timeSelectorUnselectedContainerColor = colors.cardElevated,
                        timeSelectorSelectedContentColor = colors.textPrimary,
                        timeSelectorUnselectedContentColor = colors.textSecondary
                    )
                )
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        ShiftlyDialogShell(
            title = "Select Date",
            onDismiss = { showDatePicker = false },
            actionLabel = "Done",
            onAction = {
                datePickerState.selectedDateMillis?.let { millis ->
                    selectedDate = Instant.ofEpochMilli(millis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                }
                showDatePicker = false
            },
            horizontalOuterPadding = 12.dp,
            contentHorizontalPadding = 8.dp
        ) {
            DatePicker(
                state = datePickerState,
                title = null,
                headline = null,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = colors.surface,
                    titleContentColor = colors.textPrimary,
                    headlineContentColor = colors.textPrimary,
                    weekdayContentColor = colors.textSecondary,
                    subheadContentColor = colors.textSecondary,
                    yearContentColor = colors.textPrimary,
                    currentYearContentColor = colors.azureAccent,
                    selectedYearContentColor = colors.onAzurePrimary,
                    selectedYearContainerColor = colors.azurePrimary,
                    dayContentColor = colors.textPrimary,
                    disabledDayContentColor = colors.textSecondary.copy(alpha = 0.45f),
                    selectedDayContentColor = colors.onAzurePrimary,
                    selectedDayContainerColor = colors.azurePrimary,
                    todayContentColor = colors.azureAccent,
                    todayDateBorderColor = colors.azureAccent
                )
            )
        }
    }
}

@Composable
fun CategoryPromptSheet(
    categoryOptions: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ShiftlyBoldOptionPickerSheet(
        title = "Select Category",
        options = categoryOptions,
        selectedOption = selectedCategory,
        optionLabel = { it },
        optionIconVector = { categoryMaterialIcon(it) },
        equalsPredicate = { a, b -> a.equals(b, ignoreCase = true) },
        onSelect = onSelectCategory,
        onDismiss = onDismiss
    )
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

    ShiftlyDialogShell(
        title = expense.title,
        onDismiss = onDismiss,
        actionLabel = "Done",
        onAction = onDismiss,
        maxWidth = 420.dp,
        horizontalOuterPadding = 16.dp,
        contentHorizontalPadding = 16.dp
    ) {
        Text(
            text = "${ShiftlyFormatters.formatCurrency(currencySymbol, expense.amount)}  •  $dateLabel",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily).tabular(),
            color = colors.coralTextOnSurface
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp, max = 460.dp)
                .clip(ExpenseItemShape)
                .background(colors.cardElevated),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = receiptRequest,
                contentDescription = "Receipt Proof",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

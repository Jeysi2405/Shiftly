package com.example.shiftly.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.WorkShiftType
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.expense.categoryDisplayLabel
import com.example.shiftly.ui.screens.expense.categoryMaterialIcon
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ExpenseCategoryCatalog
import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal val QuickActionSheetShape = SmokedSheetTopShape
internal val QuickAddCardShape = RoundedCornerShape(20.dp)
internal val QuickAddTileShape = RoundedCornerShape(16.dp)
internal val QuickAddChipShape = CircleShape

internal fun formatQuickDateLabel(date: LocalDate, formatter: DateTimeFormatter): String {
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        today.plusDays(1) -> "Tomorrow"
        else -> date.format(formatter)
    }
}

internal fun formatQuickShiftDuration(totalMinutes: Long): String {
    val safe = totalMinutes.coerceAtLeast(0L)
    val h = safe / 60L
    val m = safe % 60L
    return when {
        h > 0L && m > 0L -> "${h}h ${m}m"
        h > 0L -> "${h}h"
        else -> "${m}m"
    }
}

internal fun quickAddCategoryAccent(category: String, colors: ShiftlyColors): Color {
    return when (category.trim().lowercase()) {
        "food" -> colors.iosOrange
        "transport" -> colors.azureAccent
        "bills" -> colors.nightDiffPurple
        "supplies" -> colors.azureAccent
        "savings" -> colors.mintBright
        "split bill" -> colors.azurePrimary
        "other" -> colors.textSecondary
        else -> colors.azureAccent
    }
}

internal fun quickAddWorkShiftIcon(type: WorkShiftType): ImageVector = when (type) {
    WorkShiftType.OPENING -> PhosphorIcons.LightMode
    WorkShiftType.MID -> PhosphorIcons.BrightnessAuto
    WorkShiftType.CLOSING -> PhosphorIcons.AccessTime
    WorkShiftType.GRAVEYARD -> PhosphorIcons.DarkMode
}

internal fun quickAddWorkShiftAccent(type: WorkShiftType, colors: ShiftlyColors): Color = when (type) {
    WorkShiftType.OPENING -> colors.iosOrange
    WorkShiftType.MID -> colors.azureAccent
    WorkShiftType.CLOSING -> colors.azurePrimary
    WorkShiftType.GRAVEYARD -> colors.nightDiffPurple
}

/**
 * Airy, borderless open-canvas hero amount display that floats directly on the sheet surface.
 * Uses auto-scaling tabular numerals with a hugging currency symbol and optional ghost note/preset slot.
 */
@Composable
internal fun QuickAddOpenHeroAmount(
    value: String,
    onValueChange: (String) -> Unit,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    errorText: String? = null,
    isError: Boolean = false,
    focusRequester: FocusRequester? = null,
    belowAmountContent: (@Composable () -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val valueColor = if (isError) colors.coralTextOnSurface else colors.textPrimary
    val digitFontSize = when {
        value.length >= 11 -> 30.sp
        value.length >= 8 -> 38.sp
        else -> 48.sp
    }
    val currencyFontSize = when {
        value.length >= 11 -> 19.sp
        value.length >= 8 -> 23.sp
        else -> 28.sp
    }
    val heroStyle = MaterialTheme.typography.displayMedium.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = digitFontSize,
        lineHeight = (digitFontSize.value + 6f).sp,
        letterSpacing = (-1.2).sp,
        color = valueColor,
        textAlign = TextAlign.Center,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = "tnum"
    )

    val textMeasurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val effectiveFocusRequester = focusRequester ?: remember { FocusRequester() }
    val formattedForSizing = remember(value) {
        if (value.isEmpty()) "0" else com.example.shiftly.utils.ShiftlyFormatters.formatDecimalGrouping(value)
    }
    val measuredInputWidth = remember(formattedForSizing, heroStyle, density) {
        val textPx = textMeasurer.measure(
            text = androidx.compose.ui.text.AnnotatedString(formattedForSizing),
            style = heroStyle,
            maxLines = 1,
            softWrap = false
        ).size.width
        (with(density) { textPx.toDp() } + 12.dp).coerceIn(32.dp, 260.dp)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
    ) {
        if (isError && !errorText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.coralContainer, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ).tabular(),
                    color = colors.coralTextOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else if (!caption.isNullOrBlank()) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    letterSpacing = 0.2.sp
                ),
                color = colors.textMuted,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) {
                    runCatching { effectiveFocusRequester.requestFocus() }
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 36.dp)
            ) {
                Text(
                    text = currencySymbol.trim(),
                    style = heroStyle.copy(
                        fontSize = currencyFontSize,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.sp,
                        color = if (value.isEmpty()) colors.textMuted.copy(alpha = 0.55f) else valueColor.copy(alpha = 0.6f)
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = ShiftlyThousandsVisualTransformation,
                    cursorBrush = SolidColor(colors.azureAccent),
                    textStyle = heroStyle,
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            inner()
                        }
                    },
                    modifier = Modifier
                        .width(measuredInputWidth)
                        .focusRequester(effectiveFocusRequester)
                )
            }

            if (value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colors.inputSurface, CircleShape)
                        .clickable(role = Role.Button) {
                            haptics.lightTick()
                            onValueChange("")
                        }
                        .semantics { contentDescription = "Clear amount" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Close,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        if (belowAmountContent != null) {
            belowAmountContent()
        }
    }
}

/**
 * Balanced modern selector tile (used in 2-column selector docks for Category & Wallet).
 */
@Composable
internal fun QuickAddSelectorTile(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: @Composable () -> Unit,
    trailingIcon: ImageVector = PhosphorIcons.ArrowDown
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var tapCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }

    androidx.compose.runtime.CompositionLocalProvider(
        com.example.shiftly.ui.components.icons.LocalShiftlyIconTapTrigger provides tapCount
    ) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(QuickAddTileShape)
            .background(colors.inputSurface, QuickAddTileShape)
            .border(0.5.dp, colors.divider, QuickAddTileShape)
            .shiftlyPressClickable(role = Role.Button) {
                tapCount++
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        leadingContent()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp
                ),
                color = colors.textMuted,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    lineHeight = 17.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = colors.textMuted,
            triggerKey = tapCount,
            modifier = Modifier.size(14.dp)
        )
    }
    }
}

/**
 * Ultra-clean minimal utility pill for quick metadata actions (Date, Time, Receipt/Details).
 */
@Composable
internal fun QuickAddSubtlePill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color = ShiftlyColors.current.textSecondary,
    showBadgeDot: Boolean = false,
    accented: Boolean = false
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val bg = if (accented) colors.azureContainer else colors.inputSurface.copy(alpha = 0.72f)
    val fg = if (accented) colors.azureAccent else colors.textSecondary

    Row(
        modifier = modifier
            .height(32.dp)
            .clip(CircleShape)
            .background(bg, CircleShape)
            .border(
                width = 0.5.dp,
                color = if (accented) colors.azureAccent.copy(alpha = 0.25f) else colors.divider,
                shape = CircleShape
            )
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (accented) colors.textPrimary else leadingIconTint,
                modifier = Modifier.size(13.5.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (accented) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp
            ).tabular(),
            color = fg,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(colors.mintBright, CircleShape)
            )
        }
    }
}

/**
 * Minimalist 3-column aesthetic Category Picker bottom sheet.
 * Clean icon-first circular badges, soft selection state, and 1-tap custom category creation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickAddCategoryPickerSheet(
    categories: List<String>,
    selectedCategory: String,
    onSelect: (String) -> Unit,
    onAddCustomCategory: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showNewCreator by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }
    val inputFocusRequester = remember { FocusRequester() }

    val availableSuggestions = remember(categories) {
        val existingLower = categories.map { it.trim().lowercase() }.toSet()
        ExpenseCategoryCatalog.QUICK_SUGGESTIONS.filter { it.lowercase() !in existingLower }
    }

    LaunchedEffect(showNewCreator) {
        if (showNewCreator) {
            runCatching { inputFocusRequester.requestFocus() }
        }
    }

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 16.dp
    ) {
        ShiftlySheetHeader(title = "Category")

        val tileItems: List<String?> = remember(categories, onAddCustomCategory) {
            if (onAddCustomCategory != null) categories + listOf(null) else categories
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            tileItems.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { category ->
                        if (category == null) {
                            val isActive = showNewCreator
                            var newCatTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(QuickAddTileShape)
                                    .background(
                                        color = if (isActive) colors.azureContainer.copy(alpha = 0.7f) else Color.Transparent,
                                        shape = QuickAddTileShape
                                    )
                                    .shiftlyPressClickable(role = Role.Button) {
                                        newCatTap++
                                        haptics.lightTick()
                                        showNewCreator = !showNewCreator
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(ShiftlyShapes.IconBadgeLarge)
                                        .background(colors.inputSurface, ShiftlyShapes.IconBadgeLarge)
                                        .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadgeLarge),
                                    contentAlignment = Alignment.Center
                                ) {
                                    com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                                        imageVector = PhosphorIcons.Add,
                                        contentDescription = null,
                                        tint = colors.iconNeutral,
                                        triggerKey = newCatTap,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "New",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                            }
                        } else {
                            val isSelected = selectedCategory.equals(category, ignoreCase = true)
                            val accent = quickAddCategoryAccent(category, colors)
                            var catTap by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(QuickAddTileShape)
                                    .background(
                                        color = if (isSelected) colors.inputSurface else Color.Transparent,
                                        shape = QuickAddTileShape
                                    )
                                    .shiftlyPressClickable(role = Role.RadioButton) {
                                        catTap++
                                        haptics.lightTick()
                                        onSelect(category)
                                        onDismiss()
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                                    .semantics(mergeDescendants = true) {
                                        selected = isSelected
                                        contentDescription = categoryDisplayLabel(category)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(ShiftlyShapes.IconBadgeLarge)
                                            .background(
                                                color = if (isSelected) colors.textPrimary else colors.inputSurface,
                                                shape = ShiftlyShapes.IconBadgeLarge
                                            )
                                            .then(
                                                if (!isSelected) Modifier.border(0.5.dp, colors.divider, ShiftlyShapes.IconBadgeLarge) else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                                            imageVector = categoryMaterialIcon(category),
                                            contentDescription = null,
                                            tint = if (isSelected) colors.background else colors.iconNeutral,
                                            triggerKey = catTap,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(colors.sheetSurface, CircleShape)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(colors.azurePrimary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = PhosphorIcons.Check,
                                                contentDescription = "Selected",
                                                tint = colors.onAccent,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = categoryDisplayLabel(category),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.5.sp
                                    ),
                                    color = if (isSelected) colors.textPrimary else colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showNewCreator && onAddCustomCategory != null,
            enter = ShiftlyMotion.expandEnter(reduceMotion),
            exit = ShiftlyMotion.shrinkExit(reduceMotion)
        ) {
            val cleanDraft = draftName.trim().replace(Regex("\\s+"), " ").take(24)
            val canAdd = cleanDraft.isNotEmpty() &&
                categories.none { it.equals(cleanDraft, ignoreCase = true) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(QuickAddCardShape)
                    .background(colors.inputSurface, QuickAddCardShape)
                    .border(0.5.dp, colors.divider, QuickAddCardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (availableSuggestions.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableSuggestions.forEach { suggestion ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.card, CircleShape)
                                    .border(0.5.dp, colors.divider, CircleShape)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        onAddCustomCategory?.invoke(suggestion)
                                        onSelect(suggestion)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "+ $suggestion",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    ShiftlyFormTextField(
                        label = "Custom category",
                        value = draftName,
                        onValueChange = { if (it.length <= 24) draftName = it },
                        placeholder = "e.g. Coffee, Gym",
                        capitalization = KeyboardCapitalization.Words,
                        containerColor = colors.card,
                        focusRequester = inputFocusRequester,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (canAdd) {
                                haptics.confirm()
                                onAddCustomCategory?.invoke(cleanDraft)
                                onSelect(cleanDraft)
                                onDismiss()
                            }
                        },
                        enabled = canAdd,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = colors.onAccent,
                            disabledContainerColor = colors.card,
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
internal fun QuickAddSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    subtitle: String? = null,
    stackSubtitle: Boolean = false,
    unselectedContainerColor: Color = ShiftlyColors.current.inputSurface
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val containerColor by animateColorAsState(
        targetValue = if (selected) colors.azurePrimary else unselectedContainerColor,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "quickAddChipBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textPrimary,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "quickAddChipText"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textSecondary,
        animationSpec = ShiftlyMotion.colorTween(reduceMotion),
        label = "quickAddChipIcon"
    )
    val subColor = if (selected) colors.onAccent.copy(alpha = 0.82f) else colors.textSecondary

    if (stackSubtitle && !subtitle.isNullOrBlank()) {
        Column(
            modifier = modifier
                .heightIn(min = 52.dp)
                .clip(QuickAddTileShape)
                .background(containerColor, QuickAddTileShape)
                .then(
                    if (!selected) Modifier.border(0.5.dp, colors.divider, QuickAddTileShape) else Modifier
                )
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.lightTick()
                    onClick()
                }
                .padding(horizontal = 12.dp, vertical = 9.dp)
                .semantics(mergeDescendants = true) { this.selected = selected },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp
                ),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                ).tabular(),
                color = subColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(QuickAddChipShape)
            .background(containerColor, QuickAddChipShape)
            .then(
                if (!selected) Modifier.border(0.5.dp, colors.divider, QuickAddChipShape) else Modifier
            )
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .semantics(mergeDescendants = true) { this.selected = selected },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 16.sp
            ).tabular(),
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ).tabular(),
                color = subColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
internal fun QuickAddSectionLabel(
    text: String,
    trailingAction: String? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = colors.textSecondary
        )
        if (!trailingAction.isNullOrBlank() && onTrailingClick != null) {
            Text(
                text = trailingAction,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = colors.azureAccent,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) {
                        haptics.lightTick()
                        onTrailingClick()
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
internal fun QuickAddGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(QuickAddCardShape)
            .background(colors.inputSurface, QuickAddCardShape)
            .border(0.5.dp, colors.divider, QuickAddCardShape),
        content = content
    )
}

@Composable
internal fun QuickAddDetailDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(0.5.dp)
            .background(ShiftlyColors.current.divider)
    )
}

@Composable
internal fun QuickAddDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    secondaryValue: String? = null,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    trailingIcon: ImageVector? = PhosphorIcons.ChevronRight,
    trailingIconRotation: Float = 0f
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var tapCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .shiftlyPressClickable(role = Role.Button) {
                tapCount++
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(end = 10.dp)
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(ShiftlyShapes.IconBadgeCompact)
                        .background(colors.card, ShiftlyShapes.IconBadgeCompact)
                        .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadgeCompact),
                    contentAlignment = Alignment.Center
                ) {
                    com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        triggerKey = tapCount,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                ),
                color = colors.textSecondary,
                maxLines = 1
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!secondaryValue.isNullOrBlank()) {
                    Text(
                        text = secondaryValue,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 11.5.sp
                        ).tabular(),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier
                        .size(14.dp)
                        .graphicsLayer { rotationZ = trailingIconRotation }
                )
            }
        }
    }
}

@Composable
internal fun QuickAddMetaPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    secondaryText: String? = null,
    trailingIcon: ImageVector? = null,
    accented: Boolean = false,
    containerColor: Color = ShiftlyColors.current.inputSurface
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val contentColor = if (accented) colors.azureAccent else colors.textPrimary

    Row(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(QuickAddChipShape)
            .background(containerColor, QuickAddChipShape)
            .border(0.5.dp, colors.divider, QuickAddChipShape)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (accented) colors.textPrimary else colors.textSecondary,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 16.sp
            ).tabular(),
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (!secondaryText.isNullOrBlank()) {
            Text(
                text = secondaryText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ).tabular(),
                color = colors.textSecondary,
                maxLines = 1,
                softWrap = false
            )
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

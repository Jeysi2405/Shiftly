package com.example.shiftly.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.CutoffShiftSummary
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

@Composable
fun ShiftlyBlueSaveButton(
    text: String = "Save",
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val interaction = remember { MutableInteractionSource() }
    val haptics = rememberShiftlyHaptics()
    Button(
        onClick = {
            haptics.confirm()
            onClick()
        },
        enabled = enabled,
        interactionSource = interaction,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = colors.onAccent,
            disabledContainerColor = colors.inputSurface,
            disabledContentColor = colors.disabledContent
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
            .height(52.dp)
            .shiftlyPressEffect(interaction, enabled = enabled)
            .clip(CircleShape)
            .then(
                if (enabled) {
                    Modifier
                        .background(brush = colors.accentBrush(), shape = CircleShape)
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.18f),
                            shape = CircleShape
                        )
                } else {
                    Modifier
                }
            )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
fun ShiftlyBoldSelectorField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleColor: Color = ShiftlyColors.current.textSecondary,
    leadingIconVector: ImageVector? = null,
    leadingIconTint: Color = ShiftlyColors.current.iconNeutral,
    labelColor: Color = ShiftlyColors.current.textSecondaryStrong,
    labelFontSize: TextUnit = 13.sp,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    isTabular: Boolean = false,
    showChevron: Boolean = true,
    trailingIconVector: ImageVector = PhosphorIcons.ChevronRight,
    trailingIconTint: Color = ShiftlyColors.current.iconNeutral,
    centerContent: Boolean = false,
    minBoxHeight: Dp = 52.dp,
    animateValueKey: Any? = null
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelFontSize,
                lineHeight = (labelFontSize.value + 5f).sp
            ),
            color = if (labelColor == colors.textSecondaryStrong) colors.textSecondary else labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = minBoxHeight)
                .heightIn(min = minBoxHeight)
                .oledFlatSurface(
                    shape = HomeInputBoxShape,
                    backgroundColor = colors.inputSurface,
                    borderColor = Color.Transparent
                )
                .shiftlyPressClickable(role = Role.Button, onClick = onClick),
            contentAlignment = if (centerContent) Alignment.Center else Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minBoxHeight)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = if (centerContent && !showChevron) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = if (centerContent && !showChevron) Modifier else Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, if (centerContent) Alignment.CenterHorizontally else Alignment.Start)
                ) {
                    if (leadingIconVector != null) {
                        ShiftlyAnimatedIcon(
                            imageVector = leadingIconVector,
                            contentDescription = null,
                            tint = leadingIconTint,
                            triggerKey = animateValueKey ?: leadingIconVector,
                            animateOnMount = true,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    val contentBody: @Composable (Pair<String, String?>) -> Unit = { (curValue, curSubtitle) ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                            horizontalAlignment = if (centerContent) Alignment.CenterHorizontally else Alignment.Start
                        ) {
                            Text(
                                text = curValue,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    textAlign = if (centerContent) TextAlign.Center else TextAlign.Start,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    fontFeatureSettings = if (isTabular) "tnum" else null
                                ),
                                color = valueColor,
                                textAlign = if (centerContent) TextAlign.Center else TextAlign.Start,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!curSubtitle.isNullOrBlank()) {
                                Text(
                                    text = curSubtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        textAlign = if (centerContent) TextAlign.Center else TextAlign.Start,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = subtitleColor,
                                    textAlign = if (centerContent) TextAlign.Center else TextAlign.Start,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (animateValueKey != null) {
                        AnimatedContent(
                            targetState = Triple(animateValueKey, value, subtitle),
                            transitionSpec = {
                                (fadeIn(tween(240, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedDecelerate)) +
                                    slideInVertically(
                                        animationSpec = com.example.shiftly.ui.theme.ShiftlyMotion.silkySpatialSpring(
                                            visibilityThreshold = androidx.compose.ui.unit.IntOffset(1, 1)
                                        )
                                    ) { it / 3 }) togetherWith
                                    (fadeOut(tween(150, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedAccelerate)) +
                                        slideOutVertically(
                                            animationSpec = tween(170, easing = com.example.shiftly.ui.theme.ShiftlyMotion.EmphasizedAccelerate)
                                        ) { -it / 3 })
                            },
                            label = "selectorFieldValueTransition"
                        ) { (_, curValue, curSubtitle) ->
                            contentBody(curValue to curSubtitle)
                        }
                    } else {
                        contentBody(value to subtitle)
                    }
                }
                if (showChevron) {
                    Spacer(modifier = Modifier.width(4.dp))
                    ShiftlyAnimatedIcon(
                        imageVector = trailingIconVector,
                        contentDescription = "Select $label",
                        tint = trailingIconTint,
                        animateOnMount = true,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ShiftlyBoldTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingPrefix: String? = null,
    prefixColor: Color = ShiftlyColors.current.textPrimary,
    labelColor: Color = ShiftlyColors.current.textSecondary,
    labelFontSize: TextUnit = 13.sp,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    keyboardType: KeyboardType = KeyboardType.Text,
    isTabular: Boolean = false,
    formatThousands: Boolean = (keyboardType == KeyboardType.Decimal && !leadingPrefix.isNullOrEmpty())
) {
    val colors = ShiftlyColors.current
    ShiftlyFormTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        leadingPrefix = leadingPrefix,
        prefixColor = prefixColor,
        labelColor = if (labelColor == colors.textSecondaryStrong) colors.textSecondary else labelColor,
        labelFontSize = labelFontSize,
        valueColor = valueColor,
        keyboardType = keyboardType,
        isTabular = isTabular,
        formatThousands = formatThousands
    )
}

/**
 * Full-width prominent Amount input in a 14dp rounded rectangle with large, high-contrast
 * tabular numerals, live thousands commas, and numeric decimal keypad.
 */
@Composable
fun ShiftlyHeroAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    label: String = "Amount",
    placeholder: String = "0",
    labelColor: Color = ShiftlyColors.current.textSecondaryStrong,
    labelFontSize: TextUnit = 13.sp,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    focusRequester: FocusRequester? = null
) {
    val colors = ShiftlyColors.current
    val amountTextStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = valueColor,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = "tnum"
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelFontSize,
                lineHeight = (labelFontSize.value + 5f).sp
            ),
            color = if (labelColor == colors.textSecondaryStrong) colors.textSecondary else labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .oledFlatSurface(
                    shape = HomeInputBoxShape,
                    backgroundColor = colors.inputSurface,
                    borderColor = Color.Transparent
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currencySymbol.trim(),
                    style = amountTextStyle.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = if (value.isEmpty()) colors.textMuted else valueColor
                    )
                )
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    visualTransformation = ShiftlyThousandsVisualTransformation,
                    cursorBrush = SolidColor(colors.azureAccent),
                    textStyle = amountTextStyle,
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = amountTextStyle.copy(
                                        fontWeight = FontWeight.Normal,
                                        color = colors.textMuted
                                    ),
                                    textAlign = TextAlign.Start,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ShiftlyBoldOptionPickerSheet(
    title: String,
    options: List<T>,
    selectedOption: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    optionSubtitle: ((T) -> String?)? = null,
    optionIconVector: ((T) -> ImageVector)? = null,
    equalsPredicate: (T, T) -> Boolean = { a, b -> a == b },
    showSubtitleAsPill: Boolean = false
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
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
                            .background(colors.dragHandle)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Close",
                            tint = colors.iconNeutral,
                            animateOnMount = true,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    options.forEach { option ->
                        val isSelected = selectedOption != null && equalsPredicate(option, selectedOption)
                        val label = optionLabel(option)
                        val subtitle = optionSubtitle?.invoke(option)
                        val iconVector = optionIconVector?.invoke(option)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                .heightIn(min = 52.dp)
                                .clip(HomeInputBoxShape)
                                .background(
                                    color = if (isSelected) colors.azurePrimary else colors.inputSurface,
                                    shape = HomeInputBoxShape
                                )
                                .then(
                                    if (!isSelected) {
                                        Modifier.shiftlyCardDepthOutline(HomeInputBoxShape, ShiftlyOutlineVariant.INPUT)
                                    } else {
                                        Modifier
                                    }
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(option)
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .semantics(mergeDescendants = true) {
                                    selected = isSelected
                                    contentDescription = label
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (iconVector != null) {
                                    ShiftlyAnimatedIcon(
                                        imageVector = iconVector,
                                        contentDescription = null,
                                        tint = if (isSelected) colors.onAccent else colors.iconNeutral,
                                        triggerKey = isSelected,
                                        animateOnMount = true,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 15.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (isSelected) colors.onAccent else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!showSubtitleAsPill && !subtitle.isNullOrBlank()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp,
                                                letterSpacing = 0.3.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (isSelected) colors.onAccent.copy(alpha = 0.85f) else colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (showSubtitleAsPill && !subtitle.isNullOrBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                color = if (isSelected) colors.onAccent.copy(alpha = 0.18f) else colors.sheetSurface,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (isSelected) colors.onAccent else colors.textSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = PhosphorIcons.Check,
                                        contentDescription = "Selected",
                                        tint = colors.onAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

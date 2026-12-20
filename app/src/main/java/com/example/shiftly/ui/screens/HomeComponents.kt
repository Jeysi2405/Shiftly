package com.example.shiftly.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.CallSplit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.R
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.ui.components.ShiftlyAnimatedCurrencyText
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyRollingNumericText
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.ShiftlyTimePickerDialog
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.TikTokSansFontFamily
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
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay

private val CashFlowHeroShape = RoundedCornerShape(24.dp)
private val GlassCardShape = RoundedCornerShape(24.dp)
private val CompactGlassCardShape = RoundedCornerShape(20.dp)
private val GlassSubMetricShape = RoundedCornerShape(16.dp)
private val HomeInputBoxShape = RoundedCornerShape(14.dp)
private val HeadsUpBannerShape = RoundedCornerShape(20.dp)
internal val SmokedSheetTopShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
private const val HEADS_UP_AUTO_DISMISS_MS = 4_200L

/**
 * Flat modal bottom sheet surface adapting to Dark/Light theme with 24dp top radii and zero outline.
 */
@Composable
fun Modifier.smokedGlassSheet(
    shape: Shape = SmokedSheetTopShape
): Modifier = this
    .clip(shape)
    .background(ShiftlyColors.current.sheetSurface, shape)

/**
 * Flat themed surface card with a crisp 1dp hairline border.
 */
@Composable
fun Modifier.oledFlatSurface(
    shape: Shape = GlassSubMetricShape,
    backgroundColor: Color = ShiftlyColors.current.card,
    borderColor: Color = ShiftlyColors.current.border
): Modifier = this
    .clip(shape)
    .background(backgroundColor, shape)
    .border(
        width = 1.dp,
        color = borderColor,
        shape = shape
    )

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
            containerColor = colors.azurePrimary,
            contentColor = colors.onAccent,
            disabledContainerColor = colors.azurePrimary.copy(alpha = 0.35f),
            disabledContentColor = colors.onAccent.copy(alpha = 0.65f)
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
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .height(50.dp)
            .shiftlyPressEffect(interaction, enabled = enabled)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 18.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
fun ShiftlyRedCloseButton(
    text: String = "Close",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val interaction = remember { MutableInteractionSource() }
    val haptics = rememberShiftlyHaptics()
    Button(
        onClick = {
            haptics.lightTick()
            onClick()
        },
        interactionSource = interaction,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.inputSurface,
            contentColor = colors.textPrimary
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .height(50.dp)
            .shiftlyPressEffect(interaction)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 18.sp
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
    leadingIconTint: Color = ShiftlyColors.current.textPrimary,
    labelColor: Color = ShiftlyColors.current.textSecondaryStrong,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    isTabular: Boolean = false,
    showChevron: Boolean = true,
    trailingIconVector: ImageVector = Icons.Rounded.ChevronRight,
    centerContent: Boolean = false
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .heightIn(min = 48.dp)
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
                    .heightIn(min = 48.dp)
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
                        Icon(
                            imageVector = leadingIconVector,
                            contentDescription = null,
                            tint = leadingIconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                        horizontalAlignment = if (centerContent) Alignment.CenterHorizontally else Alignment.Start
                    ) {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                textAlign = if (centerContent) TextAlign.Center else TextAlign.Start,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                fontFeatureSettings = if (isTabular) "tnum" else null
                            ),
                            color = valueColor,
                            textAlign = if (centerContent) TextAlign.Center else TextAlign.Start,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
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
                if (showChevron) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = trailingIconVector,
                        contentDescription = "Select $label",
                        tint = colors.textSecondary,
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
    labelColor: Color = ShiftlyColors.current.textSecondaryStrong,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    keyboardType: KeyboardType = KeyboardType.Text,
    isTabular: Boolean = false,
    formatThousands: Boolean = (keyboardType == KeyboardType.Decimal && !leadingPrefix.isNullOrEmpty())
) {
    val colors = ShiftlyColors.current
    val inputTextStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = TikTokSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = valueColor,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = if (isTabular) "tnum" else null
    )
    val prefixSpacing = if (formatThousands) 1.dp else 6.dp
    val visualTransformation = if (formatThousands) {
        ShiftlyThousandsVisualTransformation
    } else {
        VisualTransformation.None
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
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
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!leadingPrefix.isNullOrEmpty()) {
                    Text(
                        text = leadingPrefix.trim(),
                        style = inputTextStyle.copy(
                            fontWeight = FontWeight.Bold,
                            color = prefixColor
                        )
                    )
                    Spacer(modifier = Modifier.width(prefixSpacing))
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    visualTransformation = visualTransformation,
                    cursorBrush = SolidColor(colors.azureAccent),
                    textStyle = inputTextStyle,
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = inputTextStyle.copy(
                                        fontWeight = FontWeight.Normal,
                                        color = colors.textSecondary
                                    ),
                                    textAlign = TextAlign.Start,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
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
    valueColor: Color = ShiftlyColors.current.textPrimary,
    focusRequester: FocusRequester? = null
) {
    val colors = ShiftlyColors.current
    val amountTextStyle = MaterialTheme.typography.headlineMedium.copy(
        fontFamily = TikTokSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
        color = valueColor,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = "tnum"
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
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
                    .heightIn(min = 60.dp)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currencySymbol.trim(),
                    style = amountTextStyle.copy(
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        color = if (value.isEmpty()) colors.textSecondary else valueColor
                    )
                )
                Spacer(modifier = Modifier.width(2.dp))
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
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textSecondary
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
                            fontFamily = TikTokSansFontFamily,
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
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    color = if (isSelected) colors.azureAccent.copy(alpha = 0.12f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(option)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (iconVector != null) {
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = null,
                                        tint = if (isSelected) colors.azureAccent else colors.textPrimary,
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
                                            fontFamily = TikTokSansFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 15.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!showSubtitleAsPill && !subtitle.isNullOrBlank()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp,
                                                letterSpacing = 0.3.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colors.textSecondary,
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
                                            .clip(CircleShape)
                                            .background(
                                                color = if (isSelected) colors.azureAccent.copy(alpha = 0.16f) else colors.inputSurface,
                                                shape = CircleShape
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (isSelected) colors.azureAccent else colors.textSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = colors.azureAccent,
                                        modifier = Modifier.size(20.dp)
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

@Composable
private fun Modifier.iconTapScale(interactionSource: MutableInteractionSource): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reduceMotion && pressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 620f
        ),
        label = "iconTapScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

internal fun formatNotificationTime(
    timestampMillis: Long,
    referenceTimeMillis: Long? = null,
    locale: Locale = Locale.ENGLISH,
    zoneId: ZoneId = ZoneId.systemDefault()
): String {
    if (timestampMillis <= 0L) return ""
    val nowMillis = referenceTimeMillis ?: System.currentTimeMillis()
    val diffMillis = (nowMillis - timestampMillis).coerceAtLeast(0L)
    if (diffMillis < 60_000L) return "Just now"
    val diffMins = diffMillis / 60_000L
    if (diffMins < 60L) return "${diffMins}m ago"

    val itemZoned = Instant.ofEpochMilli(timestampMillis).atZone(zoneId)
    val nowZoned = Instant.ofEpochMilli(nowMillis).atZone(zoneId)
    val itemDate = itemZoned.toLocalDate()
    val nowDate = nowZoned.toLocalDate()

    return when {
        itemDate == nowDate -> {
            val diffHours = diffMillis / 3_600_000L
            if (diffHours < 6L) "${diffHours}h ago"
            else itemZoned.format(DateTimeFormatter.ofPattern("h:mm a", locale))
        }
        itemDate == nowDate.minusDays(1) -> "Yesterday"
        else -> itemZoned.format(DateTimeFormatter.ofPattern("MMM d", locale))
    }
}

private fun notificationIconFor(type: InAppNotificationType): ImageVector = when (type) {
    InAppNotificationType.SHIFT_REMINDER -> Icons.Outlined.Schedule
    InAppNotificationType.SPLIT_BILL -> Icons.AutoMirrored.Outlined.CallSplit
}

/**
 * Top app bar featuring the crisp pure white Shifty mark and 20sp bold title on the upper-left,
 * and a 48dp Notifications button on the upper-right.
 */
/**
 * Formats Home currency amounts without rounding up: truncates to at most 2 decimal places,
 * drops `.00` on whole numbers, and strips trailing zeros.
 */
fun formatHomeCurrency(
    symbol: String,
    amount: Double,
    showPlus: Boolean = false,
    showMinus: Boolean = false
): String {
    val cleanSymbol = symbol.trim()
    val safe = if (amount.isFinite()) amount else 0.0
    val truncated = BigDecimal.valueOf(safe).setScale(2, RoundingMode.DOWN)
    val absTruncated = truncated.abs()
    val prefix = when {
        truncated.compareTo(BigDecimal.ZERO) < 0 -> "-"
        showMinus && absTruncated.compareTo(BigDecimal.ZERO) > 0 -> "-"
        showPlus && absTruncated.compareTo(BigDecimal.ZERO) > 0 -> "+"
        else -> ""
    }
    val stripped = absTruncated.stripTrailingZeros()
    val pattern = when {
        stripped.scale() <= 0 -> "#,##0"
        stripped.scale() == 1 -> "#,##0.0"
        else -> "#,##0.00"
    }
    val formatted = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(stripped)
    return "$prefix$cleanSymbol$formatted"
}

@Composable
fun HomeAppBarHeader(
    unreadCount: Int = 0,
    isInboxOpen: Boolean = false,
    onNotificationClick: () -> Unit,
    onSettingsClick: () -> Unit = {}
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current

    val notificationDescription = remember(unreadCount, isInboxOpen) {
        when {
            isInboxOpen -> "Close notifications"
            unreadCount > 0 -> "Notifications, $unreadCount unread"
            else -> "Notifications"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.semantics { heading() }
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_shiftly_logo_mark),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.textPrimary),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Shifty",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            val bellInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .iconTapScale(bellInteraction)
                    .clickable(
                        interactionSource = bellInteraction,
                        indication = null,
                        role = Role.Button
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNotificationClick()
                    }
                    .semantics { contentDescription = notificationDescription },
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    triggerKey = isInboxOpen,
                    modifier = Modifier.size(22.dp)
                )
                if (unreadCount > 0 && !isInboxOpen) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 11.dp, end = 11.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colors.azureAccent)
                    )
                }
            }

            val settingsInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .iconTapScale(settingsInteraction)
                    .clickable(
                        interactionSource = settingsInteraction,
                        indication = null,
                        role = Role.Button
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSettingsClick()
                    }
                    .semantics { contentDescription = "Settings" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeCardViewPill(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 28.dp)
            .shiftlyPressEffect(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .semantics { this.contentDescription = contentDescription },
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "View",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 0.2.sp
            ),
            color = colors.textMuted,
            maxLines = 1,
            softWrap = false
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted.copy(alpha = 0.8f),
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun HomeSectionHeaderLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(
            fontFamily = TikTokSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 16.sp
        ),
        color = ShiftlyColors.current.textMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
private fun HomeHeaderDateLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = TikTokSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontFeatureSettings = "tnum"
        ),
        color = ShiftlyColors.current.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Single clean outer Cash Flow hero container with muted uppercase section header,
 * tabular Hero balance with muted smaller decimals, and Gain/Loss separated by 1dp hairline dividers.
 */
@Composable
fun HomeCashFlowHeroCard(
    state: HomeUiState,
    modifier: Modifier = Modifier,
    onToggleBalancesHidden: () -> Unit = {},
    onViewClick: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val currency = state.currencySymbol
    val isHidden = state.balancesHidden
    val hasGain = state.totalGain > 0.004
    val hasLoss = state.totalLoss > 0.004
    val hasAnyMovement = hasGain || hasLoss

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .oledFlatSurface(
                shape = CashFlowHeroShape,
                backgroundColor = colors.card,
                borderColor = Color.Transparent
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSectionHeaderLabel(text = "Cash flow")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onToggleBalancesHidden,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (isHidden) "Show balances" else "Hide balances",
                                tint = colors.textSecondaryStrong,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (onViewClick != null) {
                            HomeCardViewPill(
                                onClick = onViewClick,
                                contentDescription = "View Cash Flow"
                            )
                        }
                    }
                }

                if (!hasAnyMovement) {
                    Text(
                        text = if (isHidden) "$currency •••••" else "${currency}0",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            lineHeight = 38.sp,
                            letterSpacing = (-0.5).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "1. Tap + to add a shift or expense",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "2. Watch your totals update here",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontSize = 13.sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    if (isHidden) {
                        Text(
                            text = "$currency •••••",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                lineHeight = 42.sp,
                                letterSpacing = (-0.5).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    } else {
                        Text(
                            text = formatHomeCurrency(currency, state.netCashFlow),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                lineHeight = 42.sp,
                                letterSpacing = (-0.5).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (hasAnyMovement) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Gain",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                lineHeight = 16.sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1
                        )
                        if (hasGain) {
                            if (isHidden) {
                                Text(
                                    text = "$currency ••••",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.mintTextOnSurface,
                                    maxLines = 1
                                )
                            } else {
                                Text(
                                    text = formatHomeCurrency(
                                        symbol = currency,
                                        amount = state.totalGain.coerceAtLeast(0.0),
                                        showPlus = true
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.mintTextOnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = "None yet",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp
                                ),
                                color = colors.textMuted,
                                maxLines = 1
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Loss",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                lineHeight = 16.sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1
                        )
                        if (hasLoss) {
                            if (isHidden) {
                                Text(
                                    text = "$currency ••••",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.coralTextOnSurface,
                                    maxLines = 1
                                )
                            } else {
                                Text(
                                    text = formatHomeCurrency(
                                        symbol = currency,
                                        amount = state.totalLoss.coerceAtLeast(0.0),
                                        showMinus = true
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.coralTextOnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = "None yet",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp
                                ),
                                color = colors.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact 2-column Pay and Loans tiles with soft flat dark fill and no borders or View links.
 */
@Composable
fun HomePayAndLoansRow(
    cutoffSummary: CutoffShiftSummary,
    activeLoans: List<HomeActiveLoanItem>,
    currencySymbol: String,
    balancesHidden: Boolean,
    onPayClick: () -> Unit,
    onLoansClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val hasCutoffShifts = cutoffSummary.shiftDaysCount > 0 || cutoffSummary.totalEarnings > 0.004
    val shortHours = remember(cutoffSummary.totalHours) {
        val h = cutoffSummary.totalHours
        if (h == h.toLong().toDouble()) "${h.toLong()}h" else String.format(Locale.US, "%.1fh", h)
    }
    val payMeta = if (hasCutoffShifts) "${cutoffSummary.shiftDaysCount}d · $shortHours" else "Add shift"
    val topLoan = activeLoans.firstOrNull()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pay tile
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .oledFlatSurface(
                    shape = RoundedCornerShape(22.dp),
                    backgroundColor = colors.card,
                    borderColor = Color.Transparent
                )
                .shiftlyPressClickable(role = Role.Button, onClick = onPayClick)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Pay",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp
                ),
                color = colors.textMuted,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (balancesHidden) {
                    "$currencySymbol ••••"
                } else {
                    formatHomeCurrency(currencySymbol, cutoffSummary.totalEarnings)
                },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = if (hasCutoffShifts) colors.textPrimary else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = payMeta,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textSecondaryStrong,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Loans tile
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .oledFlatSurface(
                    shape = RoundedCornerShape(22.dp),
                    backgroundColor = colors.card,
                    borderColor = Color.Transparent
                )
                .shiftlyPressClickable(role = Role.Button, onClick = onLoansClick)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Loans",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp
                ),
                color = colors.textMuted,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (topLoan != null) {
                val monthly = if (topLoan.monthlyInstallment > 0.0) {
                    topLoan.monthlyInstallment
                } else {
                    topLoan.suggestedPayment
                }
                val isOverdue = topLoan.dueStatus == LoanDueStatus.OVERDUE
                Text(
                    text = topLoan.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (balancesHidden) {
                        "$currencySymbol •••/mo"
                    } else {
                        "${formatHomeCurrency(currencySymbol, monthly)}/mo"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textSecondaryStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.progressTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = topLoan.progressFraction.coerceIn(0f, 1f))
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (isOverdue) colors.coralBright else colors.azureAccent)
                    )
                }
            } else {
                Text(
                    text = "No loans",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Track in Tools",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontSize = 12.sp
                    ),
                    color = colors.textSecondaryStrong,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Slim borderless interactive strip for active shifts (running pay/timer) or bills due soon.
 */
@Composable
fun HomeLiveActionStrip(
    liveShiftStartMillis: Long,
    defaultHourlyRate: Double,
    dueSoonBill: HomeUpcomingBillItem?,
    currencySymbol: String,
    balancesHidden: Boolean,
    onClockInClick: () -> Unit,
    onStopShiftClick: () -> Unit,
    onBillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val isShiftLive = liveShiftStartMillis > 0L

    var nowMillis by remember(liveShiftStartMillis) { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(isShiftLive) {
        while (isShiftLive) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    if (isShiftLive) {
        val elapsedSeconds = ((nowMillis - liveShiftStartMillis).coerceAtLeast(0L)) / 1_000L
        val hrs = elapsedSeconds / 3_600L
        val mins = (elapsedSeconds % 3_600L) / 60L
        val secs = elapsedSeconds % 60L
        val timerLabel = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
        val runningPay = (elapsedSeconds / 3_600.0) * defaultHourlyRate.coerceAtLeast(0.0)

        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .oledFlatSurface(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = colors.card,
                    borderColor = Color.Transparent
                )
                .shiftlyPressClickable(role = Role.Button, onClick = onStopShiftClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.mintBright)
                )
                Text(
                    text = "Live shift · $timerLabel",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (balancesHidden) {
                    "$currencySymbol ••• · End"
                } else {
                    "${formatHomeCurrency(currencySymbol, runningPay)} · End"
                },
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.mintTextOnSurface,
                maxLines = 1
            )
        }
    } else if (dueSoonBill != null) {
        val accent = if (dueSoonBill.isOverdue) colors.coralBright else colors.azureAccent
        val textAccent = if (dueSoonBill.isOverdue) colors.coralTextOnSurface else colors.azureAccent
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .oledFlatSurface(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = colors.card,
                    borderColor = Color.Transparent
                )
                .shiftlyPressClickable(role = Role.Button, onClick = onBillClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = "${dueSoonBill.title} · ${dueSoonBill.dueLabel}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (balancesHidden) {
                    "$currencySymbol ••• · Pay"
                } else {
                    "${formatHomeCurrency(currencySymbol, dueSoonBill.amount)} · Pay"
                },
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = textAccent,
                maxLines = 1
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .oledFlatSurface(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = colors.card,
                    borderColor = Color.Transparent
                )
                .shiftlyPressClickable(role = Role.Button, onClick = onClockInClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = colors.azureAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Shift timer",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = colors.textSecondaryStrong,
                    maxLines = 1
                )
            }
            Text(
                text = "Clock in",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = colors.azureAccent,
                maxLines = 1
            )
        }
    }
}

/**
 * Single clean outer Estimated Pay container with muted uppercase header, quiet View link when
 * shifts exist, shift-aware empty state, or tabular Hero cutoff earnings.
 */
@Composable
fun HomeShiftPayCard(
    cutoffSummary: CutoffShiftSummary,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    onViewClick: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onLogShiftClick: () -> Unit = onViewClick,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val hoursLabel = remember(cutoffSummary.totalHours) {
        ShiftlyFormatters.formatHours(cutoffSummary.totalHours, compact = false)
    }
    val cutoffRangeLabel = remember(cutoffSummary.window.startDate, locale) {
        val ref = cutoffSummary.window.startDate
        val monthShort = ref.month.getDisplayName(TextStyle.SHORT, locale)
        if (ref.dayOfMonth <= 15) {
            "$monthShort 1 to 15"
        } else {
            "$monthShort 16 to ${ref.lengthOfMonth()}"
        }
    }
    val daysCountLabel = if (cutoffSummary.shiftDaysCount == 1) {
        "1 day"
    } else {
        "${cutoffSummary.shiftDaysCount} days"
    }
    val hasCutoffShifts = cutoffSummary.shiftDaysCount > 0 || cutoffSummary.totalEarnings > 0.004

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .oledFlatSurface(
                shape = GlassCardShape,
                backgroundColor = colors.card,
                borderColor = colors.border
            )
            .shiftlyPressClickable(role = Role.Button, onClick = onViewClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        HomeSectionHeaderLabel(text = "ESTIMATED PAY")
                        HomeHeaderDateLabel(text = cutoffRangeLabel)
                    }

                    if (hasCutoffShifts) {
                        HomeCardViewPill(
                            onClick = onViewClick,
                            contentDescription = "View Work Shift"
                        )
                    }
                }

                if (hasCutoffShifts) {
                    if (balancesHidden) {
                        Text(
                            text = "$currencySymbol •••••",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                lineHeight = 32.sp,
                                letterSpacing = (-0.4).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    } else {
                        ShiftlyAnimatedCurrencyText(
                            currencySymbol = currencySymbol,
                            amount = cutoffSummary.totalEarnings,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                lineHeight = 32.sp,
                                letterSpacing = (-0.4).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary,
                            styleHeroDecimals = true,
                            decimalColor = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = "${currencySymbol}0 estimated · Add a shift with +",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            if (hasCutoffShifts) {
                HorizontalDivider(thickness = 1.dp, color = colors.border)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 14.dp, top = 2.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "WORK DAYS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1
                        )
                        ShiftlyRollingNumericText(
                            text = daysCountLabel,
                            numericOrderKey = cutoffSummary.shiftDaysCount.toDouble(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(colors.border)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 14.dp, top = 2.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "HOURS WORKED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1
                        )
                        ShiftlyRollingNumericText(
                            text = hoursLabel,
                            numericOrderKey = cutoffSummary.totalHours,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Single clean outer Active Loans container with muted uppercase header, accented View CTA,
 * and flat loan rows separated by subtle 1dp hairline dividers.
 */
@Composable
fun HomeActiveLoansCard(
    activeLoans: List<HomeActiveLoanItem>,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    onViewClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .oledFlatSurface(
                shape = GlassCardShape,
                backgroundColor = colors.card,
                borderColor = colors.border
            )
            .shiftlyPressClickable(role = Role.Button, onClick = onViewClick)
    ) {
        if (activeLoans.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeSectionHeaderLabel(text = "LOANS")

                Text(
                    text = "Track loans in Tools",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeSectionHeaderLabel(text = "LOANS")
                        ShiftlyRollingNumericText(
                            text = "${activeLoans.size} ACTIVE",
                            numericOrderKey = activeLoans.size.toDouble(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                letterSpacing = 0.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    HomeCardViewPill(
                        onClick = onViewClick,
                        contentDescription = "View Loans"
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = colors.border)

                Column(modifier = Modifier.fillMaxWidth()) {
                    activeLoans.forEachIndexed { index, loan ->
                        HomeActiveLoanPreviewBlock(
                            loan = loan,
                            currencySymbol = currencySymbol,
                            balancesHidden = balancesHidden,
                            modifier = Modifier.padding(
                                top = if (index == 0) 0.dp else 14.dp,
                                bottom = if (index == activeLoans.lastIndex) 0.dp else 14.dp
                            )
                        )
                        if (index < activeLoans.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = colors.border)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeActiveLoanPreviewBlock(
    loan: HomeActiveLoanItem,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val monthlyAmount = if (loan.monthlyInstallment > 0.0) {
        loan.monthlyInstallment
    } else {
        loan.suggestedPayment
    }
    val monthlyLabel = if (balancesHidden) {
        "$currencySymbol •••/mo"
    } else {
        "${ShiftlyFormatters.formatCurrency(currencySymbol, monthlyAmount)}/mo"
    }
    val isOverdue = loan.dueStatus == LoanDueStatus.OVERDUE
    val clampedProgress = loan.progressFraction.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
        label = "homeLoanProgress"
    )
    val progressPercent = (clampedProgress * 100f).toInt().coerceIn(0, 100)
    val isUntouched = !loan.hasPayments && loan.paidMonths == 0 && clampedProgress <= 0.0001f
    val progressText = if (loan.totalMonths > 0) {
        "${loan.paidMonths} of ${loan.totalMonths} paid"
    } else if (isUntouched) {
        "No payments yet"
    } else {
        "$progressPercent% paid"
    }
    val progressFillColor = if (isOverdue) colors.coralBright else colors.azureAccent

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = loan.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (loan.nextDueDateLabel.isNotBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = loan.nextDueDateLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isOverdue) colors.coralTextOnSurface else colors.textMuted,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            if (balancesHidden) {
                Text(
                    text = "$currencySymbol •••••",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1
                )
            } else {
                ShiftlyAnimatedCurrencyText(
                    currencySymbol = currencySymbol,
                    amount = loan.remainingBalance,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.3).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textPrimary,
                    styleHeroDecimals = true,
                    decimalColor = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = monthlyLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textSecondary,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(colors.progressTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedProgress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(progressFillColor)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = progressText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textMuted,
                maxLines = 1
            )
            if (!isUntouched) {
                ShiftlyRollingNumericText(
                    text = "$progressPercent%",
                    numericOrderKey = progressPercent.toDouble(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun HomeRecentActivityCard(
    timelineItems: List<TimelineActivityItem>,
    currencySymbol: String,
    balancesHidden: Boolean = false,
    onViewClick: () -> Unit,
    onItemClick: (TimelineActivityItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val recentThree = remember(timelineItems) { timelineItems.take(3) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeSectionHeaderLabel(text = "Recent activity")

            if (recentThree.isNotEmpty()) {
                HomeCardViewPill(
                    onClick = onViewClick,
                    contentDescription = "View Recent Activity"
                )
            }
        }

        if (recentThree.isEmpty()) {
            Text(
                text = "New entries appear here",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                ),
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                recentThree.forEach { item ->
                    val title = when (item) {
                        is TimelineActivityItem.ShiftActivity -> item.title
                        is TimelineActivityItem.ExpenseActivity -> item.title
                        is TimelineActivityItem.LoanPaymentActivity -> item.title
                    }
                    val isPositive = when (item) {
                        is TimelineActivityItem.ShiftActivity -> true
                        is TimelineActivityItem.ExpenseActivity,
                        is TimelineActivityItem.LoanPaymentActivity -> false
                    }
                    val amount = when (item) {
                        is TimelineActivityItem.ShiftActivity -> item.amount
                        is TimelineActivityItem.ExpenseActivity -> item.amount
                        is TimelineActivityItem.LoanPaymentActivity -> item.amount
                    }
                    val subtitle = when (item) {
                        is TimelineActivityItem.ShiftActivity -> item.durationLabel.ifBlank { "Shift" }
                        is TimelineActivityItem.ExpenseActivity -> item.category.ifBlank { "Expense" }
                        is TimelineActivityItem.LoanPaymentActivity -> "Loan payment"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .shiftlyPressClickable(role = Role.Button) { onItemClick(item) }
                            .padding(vertical = 10.dp),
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
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontSize = 12.sp
                                ),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = if (balancesHidden) {
                                "$currencySymbol ••••"
                            } else {
                                formatHomeCurrency(
                                    symbol = currencySymbol,
                                    amount = amount,
                                    showPlus = isPositive,
                                    showMinus = !isPositive
                                )
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isPositive) colors.mintTextOnSurface else colors.coralTextOnSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Smoked dark glass ModalBottomSheet (24dp top radii, 94–96% frosted opacity) for Notifications.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationInboxBottomSheet(
    notifications: List<InAppNotificationItem>,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit,
    onItemClick: (InAppNotificationItem) -> Unit,
    onDismissItem: (InAppNotificationItem) -> Unit = {},
    referenceTimeMillis: Long? = null
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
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
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )

                    if (notifications.isNotEmpty()) {
                        val clearInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape)
                                .shiftlyPressEffect(clearInteraction)
                                .clickable(
                                    interactionSource = clearInteraction,
                                    indication = null,
                                    role = Role.Button
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onClearAll()
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Clear all",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondaryStrong
                            )
                        }
                    }
                }

                if (notifications.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colors.inputSurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.azureAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "All caught up",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "You have no new reminders or alerts.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontSize = 13.sp
                            ),
                            color = colors.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = notifications,
                            key = { _, item -> item.id },
                            contentType = { _, _ -> "inbox_notification" }
                        ) { _, item ->
                            com.example.shiftly.ui.components.ShiftlySwipeActionRow(
                                shape = RoundedCornerShape(16.dp),
                                endToStartAction = com.example.shiftly.ui.components.ShiftlySwipeAction(
                                    imageVector = Icons.Rounded.Close,
                                    label = "Dismiss",
                                    backgroundColor = colors.coralBright,
                                    onTrigger = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDismissItem(item)
                                    }
                                )
                            ) {
                                NotificationSheetItem(
                                    item = item,
                                    locale = locale,
                                    referenceTimeMillis = referenceTimeMillis,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onItemClick(item)
                                    }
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
private fun NotificationSheetItem(
    item: InAppNotificationItem,
    locale: Locale,
    referenceTimeMillis: Long?,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val iconVector = notificationIconFor(item.type)
    val timeLabel = remember(item.timestampMillis, referenceTimeMillis, locale) {
        formatNotificationTime(
            timestampMillis = item.timestampMillis,
            referenceTimeMillis = referenceTimeMillis,
            locale = locale
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card, RoundedCornerShape(16.dp))
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (!item.isRead) colors.azureAccent.copy(alpha = 0.14f) else colors.inputSurface,
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = if (!item.isRead) colors.azureAccent else colors.textSecondaryStrong,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = if (!item.isRead) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (timeLabel.isNotEmpty() || !item.isRead) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (timeLabel.isNotEmpty()) {
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                ).tabular(),
                                color = colors.textMuted
                            )
                        }
                        if (!item.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.azureAccent)
                            )
                        }
                    }
                }
            }
            Text(
                text = item.message,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Top heads-up toast-style notification card that auto-dismisses and supports swipe dismissal.
 */
@Composable
fun NotificationHeadsUpBanner(
    notification: InAppNotificationItem?,
    onTap: (InAppNotificationItem) -> Unit,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier,
    referenceTimeMillis: Long? = null
) {
    var displayedItem by remember { mutableStateOf(notification) }
    if (notification != null) {
        displayedItem = notification
    }

    LaunchedEffect(notification?.id) {
        val active = notification ?: return@LaunchedEffect
        delay(HEADS_UP_AUTO_DISMISS_MS)
        onDismiss(active.id)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        if (notification != null) {
            val item = displayedItem
            if (item != null) {
                key(item.id) {
                    NotificationHeadsUpCard(
                        item = item,
                        referenceTimeMillis = referenceTimeMillis,
                        onTap = { onTap(item) },
                        onDismiss = { onDismiss(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationHeadsUpCard(
    item: InAppNotificationItem,
    referenceTimeMillis: Long?,
    onTap: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val iconVector = notificationIconFor(item.type)
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var dismissedBySwipe by remember { mutableStateOf(false) }

    val timeLabel = remember(item.timestampMillis, referenceTimeMillis, locale) {
        formatNotificationTime(
            timestampMillis = item.timestampMillis,
            referenceTimeMillis = referenceTimeMillis,
            locale = locale
        )
    }

    Box(
        modifier = Modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .graphicsLayer {
                translationX = offsetX
                translationY = offsetY
                val dismissProgress = maxOf(
                    abs(offsetX) / 260f,
                    (-offsetY) / 140f
                ).coerceIn(0f, 1f)
                alpha = 1f - dismissProgress * 0.85f
            }
            .pointerInput(item.id) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY = (offsetY + dragAmount.y).coerceAtMost(16f)
                    },
                    onDragEnd = {
                        if (dismissedBySwipe) return@detectDragGestures
                        if (offsetY < -54f || abs(offsetX) > 130f) {
                            dismissedBySwipe = true
                            onDismiss()
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    },
                    onDragCancel = {
                        offsetX = 0f
                        offsetY = 0f
                    }
                )
            }
            .oledFlatSurface(
                shape = HeadsUpBannerShape,
                backgroundColor = colors.card,
                borderColor = colors.border
            )
            .shiftlyPressClickable(onClick = onTap)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    animateOnMount = false,
                    modifier = Modifier.size(20.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (timeLabel.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                ).tabular(),
                                color = colors.textSecondaryStrong
                            )
                        }
                    }
                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontSize = 13.sp
                        ),
                        color = colors.textSecondaryStrong,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 28.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(colors.dragHandle)
                )
            }
        }
    }
}

private fun parseDecimalAmountInput(text: String): Double? {
    val trimmed = text.trim()
    if (trimmed.isEmpty() || trimmed == ".") return null
    val normalized = if (trimmed.startsWith(".")) "0$trimmed" else trimmed
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}

/**
 * Reusable loan payment form content with prominent full-width Amount input,
 * full-width Payment Date selector, and a clear Log Payment CTA.
 */
@Composable
fun HomeLoanPaymentFormContent(
    loan: HomeActiveLoanItem?,
    currencySymbol: String,
    onSave: (amountPaid: Double, datePaidMillis: Long) -> Unit,
    showLoanHeader: Boolean = true,
    submitLabel: String = "Log Payment",
    onAmountChange: (Double) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val zone = remember { ZoneId.systemDefault() }

    var amountText by remember(loan?.id) {
        mutableStateOf(
            loan?.let { ShiftlyFormatters.formatEditableDecimal(it.suggestedPayment) }.orEmpty()
        )
    }
    var selectedDate by remember(loan?.id) { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) { parseDecimalAmountInput(amountText) }
    androidx.compose.runtime.LaunchedEffect(parsedAmount) {
        onAmountChange(parsedAmount ?: 0.0)
    }
    val isOverRemaining = loan != null && parsedAmount != null && parsedAmount > loan.remainingBalance + 0.009
    val isValid = loan != null && parsedAmount != null && parsedAmount > 0.0 && !isOverRemaining

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showLoanHeader && loan != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Log loan payment",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 15.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1
                )
                Text(
                    text = loan.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "Remaining balance: ${formatHomeCurrency(currencySymbol, loan.remainingBalance)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        ShiftlyHeroAmountField(
            label = "Payment amount",
            value = amountText,
            onValueChange = { input ->
                amountText = ShiftlyFormatters.filterDecimalInput(input, maxDecimalPlaces = 2)
            },
            currencySymbol = currencySymbol,
            placeholder = "0",
            labelColor = if (isOverRemaining) colors.coralTextOnSurface else colors.textSecondaryStrong,
            valueColor = if (isOverRemaining) colors.coralTextOnSurface else colors.textPrimary
        )

        ShiftlyBoldSelectorField(
            label = "Payment date",
            value = selectedDate.format(dateFormatter),
            onClick = { showDatePicker = true },
            leadingIconVector = Icons.Rounded.CalendarToday,
            leadingIconTint = colors.textPrimary,
            isTabular = true,
            showChevron = true,
            centerContent = false,
            modifier = Modifier.fillMaxWidth()
        )

        if (!isValid) {
            val clue = when {
                loan == null -> "Select a loan first"
                isOverRemaining -> "Amount exceeds remaining balance"
                else -> "Enter a payment amount above ${currencySymbol}0"
            }
            Text(
                text = clue,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontSize = 12.sp
                ),
                color = if (isOverRemaining) colors.coralTextOnSurface else colors.textMuted,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        ShiftlyBlueSaveButton(
            text = submitLabel,
            enabled = isValid,
            onClick = {
                val amount = parsedAmount ?: return@ShiftlyBlueSaveButton
                if (loan == null) return@ShiftlyBlueSaveButton
                val paymentMillis = ZonedDateTime.of(selectedDate, LocalTime.now(), zone)
                    .toInstant()
                    .toEpochMilli()
                onSave(amount, paymentMillis)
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

/**
 * Smoked dark glass ModalBottomSheet (24dp top radii, 94–96% frosted opacity) for recording a loan payment.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeLoanPaymentBottomSheet(
    loan: HomeActiveLoanItem,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (amountPaid: Double, datePaidMillis: Long) -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                    .imePadding()
                    .verticalScroll(rememberScrollState())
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

                HomeLoanPaymentFormContent(
                    loan = loan,
                    currencySymbol = currencySymbol,
                    onSave = onSave,
                    showLoanHeader = true
                )
            }
        }
    }
}

data class HomeAttentionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

/**
 * Attention banner showing high-priority alerts in strict monochrome.
 */
@Composable
fun HomeAttentionStrip(
    items: List<HomeAttentionItem>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val colors = ShiftlyColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val primary = items.first()
    val secondaryItems = remember(items) { items.drop(1) }
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .oledFlatSurface(
                shape = CompactGlassCardShape,
                backgroundColor = colors.card,
                borderColor = colors.border
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .shiftlyPressClickable(onClick = primary.onClick)
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = primary.icon,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(19.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = primary.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = primary.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textSecondaryStrong,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (secondaryItems.isNotEmpty()) {
                    val expandInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 32.dp)
                            .clip(CircleShape)
                            .background(colors.navActivePillFill, CircleShape)
                            .shiftlyPressEffect(expandInteraction)
                            .clickable(
                                interactionSource = expandInteraction,
                                indication = null,
                                role = Role.Button
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                expanded = !expanded
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .semantics {
                                contentDescription = if (expanded) "Collapse alerts" else "Show ${secondaryItems.size} more alerts"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (expanded) "Hide" else "+${secondaryItems.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.4.sp
                            ).tabular(),
                            color = colors.azureAccent
                        )
                    }
                }
            }

            if (expanded && secondaryItems.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    secondaryItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .shiftlyPressClickable(onClick = item.onClick)
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ShiftlyAnimatedIcon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ).tabular(),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontSize = 12.sp
                                    ).tabular(),
                                    color = colors.textSecondaryStrong,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

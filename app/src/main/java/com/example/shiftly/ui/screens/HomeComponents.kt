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
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.SpaceGroteskFontFamily
import com.example.shiftly.ui.theme.DmSansFontFamily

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
 * Subtle soft elevation applied only in Light mode so crisp white cards lift off the
 * soft off-white canvas while Dark mode stays completely flat.
 */
@Composable
fun Modifier.shiftlyLightCardElevation(
    shape: Shape,
    elevation: Dp = 4.dp
): Modifier {
    val colors = ShiftlyColors.current
    return if (!colors.isDark && elevation > 0.dp) {
        this.shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color(0x1C1A1F2B),
            spotColor = Color(0x281A1F2B)
        )
    } else {
        this
    }
}

/**
 * Flat themed surface card (crisp white with soft elevation in Light mode, distinct dark slate in Dark mode).
 */
@Composable
fun Modifier.oledFlatSurface(
    shape: Shape = GlassSubMetricShape,
    backgroundColor: Color = ShiftlyColors.current.card,
    borderColor: Color = Color.Transparent,
    shadowElevation: Dp = if (!ShiftlyColors.current.isDark && backgroundColor == ShiftlyColors.current.card) 4.dp else 0.dp
): Modifier = this
    .shiftlyLightCardElevation(shape = shape, elevation = shadowElevation)
    .clip(shape)
    .background(backgroundColor, shape)
    .then(
        if (borderColor != Color.Transparent) {
            Modifier.border(
                width = 1.dp,
                color = borderColor,
                shape = shape
            )
        } else {
            Modifier
        }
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
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = DmSansFontFamily,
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
    leadingIconTint: Color = ShiftlyColors.current.textPrimary,
    labelColor: Color = ShiftlyColors.current.textSecondaryStrong,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    isTabular: Boolean = false,
    showChevron: Boolean = true,
    trailingIconVector: ImageVector = PhosphorIcons.ChevronRight,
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
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp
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
                        Icon(
                            imageVector = leadingIconVector,
                            contentDescription = null,
                            tint = leadingIconTint,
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
                                    fontFamily = DmSansFontFamily,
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
                                        fontFamily = DmSansFontFamily,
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
                    if (animateValueKey != null) {
                        AnimatedContent(
                            targetState = Triple(animateValueKey, value, subtitle),
                            transitionSpec = {
                                (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 3 }) togetherWith
                                    (fadeOut(tween(120)) + slideOutVertically(tween(150)) { -it / 3 })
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
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = valueColor,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = if (isTabular) "tnum" else null
    )
    val prefixSpacing = if (formatThousands || leadingPrefix?.trim()?.length == 1) 0.dp else 4.dp
    val visualTransformation = if (formatThousands) {
        ShiftlyThousandsVisualTransformation
    } else {
        VisualTransformation.None
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp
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
                if (!leadingPrefix.isNullOrEmpty()) {
                    Text(
                        text = leadingPrefix.trim(),
                        style = inputTextStyle.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (value.isEmpty()) colors.textMuted else prefixColor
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
    val amountTextStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = DmSansFontFamily,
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
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp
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
                            fontFamily = SpaceGroteskFontFamily,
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
                            imageVector = PhosphorIcons.Close,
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
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = null,
                                        tint = if (isSelected) colors.onAccent else colors.textSecondary,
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
                                            fontFamily = DmSansFontFamily,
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
                                                fontFamily = DmSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp,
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
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                color = if (isSelected) colors.onAccent.copy(alpha = 0.18f) else colors.sheetSurface,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = DmSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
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
    InAppNotificationType.SHIFT_REMINDER -> PhosphorIcons.Schedule
    InAppNotificationType.SPLIT_BILL -> PhosphorIcons.CallSplit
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
        Text(
            text = "Shifty",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )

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
                    imageVector = if (unreadCount > 0 && !isInboxOpen) PhosphorIcons.NotificationsActive else PhosphorIcons.Notifications,
                    contentDescription = null,
                    tint = colors.textSecondary,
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
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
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
                fontFamily = DmSansFontFamily,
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
            imageVector = PhosphorIcons.ChevronRight,
            contentDescription = null,
            tint = colors.textSecondary.copy(alpha = 0.8f),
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
            fontFamily = DmSansFontFamily,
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
            fontFamily = DmSansFontFamily,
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
                        val haptics = rememberShiftlyHaptics()
                        IconButton(
                            onClick = {
                                haptics.lightTick()
                                onToggleBalancesHidden()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isHidden) PhosphorIcons.EyeOff else PhosphorIcons.Eye,
                                contentDescription = if (isHidden) "Show balances" else "Hide balances",
                                tint = colors.textSecondary,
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
                            fontFamily = SpaceGroteskFontFamily,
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
                                fontFamily = DmSansFontFamily,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "2. Watch your totals update here",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = DmSansFontFamily,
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
                                fontFamily = SpaceGroteskFontFamily,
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
                                fontFamily = SpaceGroteskFontFamily,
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
                                fontFamily = DmSansFontFamily,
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
                                        fontFamily = SpaceGroteskFontFamily,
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
                                        fontFamily = SpaceGroteskFontFamily,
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
                                    fontFamily = SpaceGroteskFontFamily,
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
                                fontFamily = DmSansFontFamily,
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
                                        fontFamily = SpaceGroteskFontFamily,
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
                                        fontFamily = SpaceGroteskFontFamily,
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
                                    fontFamily = SpaceGroteskFontFamily,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pay",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 16.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1
                )
                Text(
                    text = "View",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (balancesHidden) {
                    "$currencySymbol ••••"
                } else {
                    formatHomeCurrency(currencySymbol, cutoffSummary.totalEarnings)
                },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = SpaceGroteskFontFamily,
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
                    fontFamily = DmSansFontFamily,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Loans",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 16.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1
                )
                Text(
                    text = "View",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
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
                        fontFamily = SpaceGroteskFontFamily,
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
                        fontFamily = DmSansFontFamily,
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
                        fontFamily = SpaceGroteskFontFamily,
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
                        fontFamily = DmSansFontFamily,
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
 * Slim borderless interactive strip for bills due soon.
 */
@Composable
fun HomeLiveActionStrip(
    dueSoonBill: HomeUpcomingBillItem?,
    currencySymbol: String,
    balancesHidden: Boolean,
    onBillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bill = dueSoonBill ?: return
    val colors = ShiftlyColors.current
    val accent = if (bill.isOverdue) colors.coralBright else colors.azureAccent
    val textAccent = if (bill.isOverdue) colors.coralTextOnSurface else colors.azureAccent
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
                text = "${bill.title} · ${bill.dueLabel}",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = DmSansFontFamily,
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
                "${formatHomeCurrency(currencySymbol, bill.amount)} · Pay"
            },
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                fontFeatureSettings = "tnum"
            ),
            color = textAccent,
            maxLines = 1
        )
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
                    fontFamily = DmSansFontFamily,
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
                                    fontFamily = SpaceGroteskFontFamily,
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
                                    fontFamily = DmSansFontFamily,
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
                                fontFamily = SpaceGroteskFontFamily,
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
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (notifications.isNotEmpty()) {
                            val clearInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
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
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = colors.textSecondaryStrong
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.Close,
                                contentDescription = "Close",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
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
                                imageVector = PhosphorIcons.Check,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "All caught up",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "You have no new reminders or alerts.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = DmSansFontFamily,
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
                                    imageVector = PhosphorIcons.Close,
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
            .clip(RoundedCornerShape(14.dp))
            .background(colors.inputSurface, RoundedCornerShape(14.dp))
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
                tint = colors.textSecondary,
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
                        fontFamily = SpaceGroteskFontFamily,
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
                                    fontFamily = DmSansFontFamily,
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
                    fontFamily = DmSansFontFamily,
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
                borderColor = Color.Transparent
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
                    tint = colors.textSecondary,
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
                                fontFamily = SpaceGroteskFontFamily,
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
                                    fontFamily = DmSansFontFamily,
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
                            fontFamily = DmSansFontFamily,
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
    submitLabel: String = "Log payment",
    minHeight: Dp = 0.dp,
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
        modifier = modifier
            .fillMaxWidth()
            .then(if (minHeight > 0.dp) Modifier.heightIn(min = minHeight) else Modifier),
        verticalArrangement = if (minHeight > 0.dp) Arrangement.SpaceBetween else Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        if (showLoanHeader && loan != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HomeInputBoxShape)
                    .background(colors.inputSurface, HomeInputBoxShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = loan.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Remaining balance: ${formatHomeCurrency(currencySymbol, loan.remainingBalance)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = DmSansFontFamily,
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
            leadingIconVector = PhosphorIcons.CalendarToday,
            leadingIconTint = colors.textSecondary,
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
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp
                ),
                color = if (isOverRemaining) colors.coralTextOnSurface else colors.textMuted,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (minHeight > 0.dp) 12.dp else 4.dp)
        ) {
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
    val haptics = rememberShiftlyHaptics()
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Log payment",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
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
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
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
                borderColor = Color.Transparent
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
                    tint = colors.textSecondary,
                    modifier = Modifier.size(19.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = primary.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SpaceGroteskFontFamily,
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
                            fontFamily = DmSansFontFamily,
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
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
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
                                fontFamily = DmSansFontFamily,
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
                                tint = colors.textSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SpaceGroteskFontFamily,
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
                                        fontFamily = DmSansFontFamily,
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

package com.example.shiftly.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.DarkShiftlyColors
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.ShiftlySpacing
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as TimeTextStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily
/**
 * Standardized clean flat confirmation prompt dialog.
 */
@Composable
fun ShiftlyConfirmDialog(
    title: String,
    message: String,
    imageVector: ImageVector = PhosphorIcons.Delete,
    iconBgColor: Color = ShiftlyColors.current.coralBright,
    iconTint: Color = iconBgColor,
    noLabel: String = "Cancel",
    yesLabel: String = "Confirm",
    isDestructive: Boolean = true,
    confirmButtonColor: Color = if (isDestructive) ShiftlyColors.current.coralBright else ShiftlyColors.current.azurePrimary,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    ShiftlyFlatConfirmPrompt(
        title = title,
        message = message,
        cancelLabel = noLabel,
        confirmLabel = yesLabel,
        confirmButtonColor = confirmButtonColor,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

/**
 * Clean flat delete confirmation prompt preventing accidental record deletions.
 */
@Composable
fun ShiftlyDeleteConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Delete",
    confirmButtonColor: Color = ShiftlyColors.current.coralBright,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    ShiftlyFlatConfirmPrompt(
        title = title,
        message = message,
        cancelLabel = "Cancel",
        confirmLabel = confirmLabel,
        confirmButtonColor = confirmButtonColor,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
private fun ShiftlyFlatConfirmPrompt(
    title: String,
    message: String,
    cancelLabel: String,
    confirmLabel: String,
    confirmButtonColor: Color,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val dividerColor = colors.divider

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(shiftlySheetScrimColor())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = ShiftlyShapes.Card,
                color = colors.sheetSurface,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .shiftlyDialogEntrance()
                    .clip(ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Card, ShiftlyOutlineVariant.CARD)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                lineHeight = 22.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (message.isNotBlank()) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(dividerColor)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 46.dp)
                                .clip(ShiftlyShapes.Control)
                                .background(colors.inputSurface, ShiftlyShapes.Control)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cancelLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 46.dp)
                                .clip(ShiftlyShapes.Control)
                                .background(confirmButtonColor, ShiftlyShapes.Control)
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.confirm()
                                    onConfirm()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = confirmLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = colors.onAccent,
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

/**
 * Action descriptor for horizontal swipe gestures in [ShiftlySwipeActionRow].
 */
data class ShiftlySwipeAction(
    val imageVector: ImageVector,
    val label: String,
    val backgroundColor: Color,
    val contentColor: Color = PureWhite,
    val onTrigger: () -> Unit
)

/**
 * Horizontal swipe-to-act wrapper that reveals a tinted action strip with spring snap-back.
 */
@Composable
fun ShiftlySwipeActionRow(
    modifier: Modifier = Modifier,
    shape: Shape = ShiftlyShapes.Card,
    startToEndAction: ShiftlySwipeAction? = null,
    endToStartAction: ShiftlySwipeAction? = null,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentStartAction by rememberUpdatedState(startToEndAction)
    val currentEndAction by rememberUpdatedState(endToStartAction)

    val maxSwipePx = remember(density) { with(density) { 112.dp.toPx() } }
    val triggerThresholdPx = remember(density) { with(density) { 72.dp.toPx() } }
    val offsetX = remember { Animatable(0f) }
    var crossedThreshold by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
    ) {
        val currentOffset = offsetX.value
        if (currentOffset > 2f && startToEndAction != null) {
            val isArmed = currentOffset >= triggerThresholdPx
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(startToEndAction.backgroundColor)
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = startToEndAction.imageVector,
                        contentDescription = null,
                        tint = startToEndAction.contentColor,
                        triggerKey = if (isArmed) true else null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = startToEndAction.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = startToEndAction.contentColor
                    )
                }
            }
        } else if (currentOffset < -2f && endToStartAction != null) {
            val isArmed = -currentOffset >= triggerThresholdPx
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(endToStartAction.backgroundColor)
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = endToStartAction.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = endToStartAction.contentColor
                    )
                    ShiftlyAnimatedIcon(
                        imageVector = endToStartAction.imageVector,
                        contentDescription = null,
                        tint = endToStartAction.contentColor,
                        triggerKey = if (isArmed) true else null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = offsetX.value }
                .pointerInput(startToEndAction != null, endToStartAction != null) {
                    detectHorizontalDragGestures(
                        onDragStart = { crossedThreshold = false },
                        onHorizontalDrag = { change, dragAmount ->
                            val minBound = if (currentEndAction != null) -maxSwipePx else 0f
                            val maxBound = if (currentStartAction != null) maxSwipePx else 0f
                            val next = (offsetX.value + dragAmount).coerceIn(minBound, maxBound)
                            if (abs(next) > 0f) {
                                change.consume()
                            }
                            scope.launch { offsetX.snapTo(next) }
                            if (abs(next) >= triggerThresholdPx && !crossedThreshold) {
                                crossedThreshold = true
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else if (abs(next) < triggerThresholdPx * 0.85f) {
                                crossedThreshold = false
                            }
                        },
                        onDragEnd = {
                            val finalOffset = offsetX.value
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = ShiftlyMotion.fluidSpring()
                                )
                            }
                            val startAction = currentStartAction
                            val endAction = currentEndAction
                            if (finalOffset >= triggerThresholdPx && startAction != null) {
                                startAction.onTrigger()
                            } else if (finalOffset <= -triggerThresholdPx && endAction != null) {
                                endAction.onTrigger()
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = ShiftlyMotion.fluidSpring()
                                )
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

/**
 * Modern hairline-framed filled input box with focus-reactive border, top label, and optional prefix/suffix.
 */
@Composable
fun ShiftlyFormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingPrefix: String? = null,
    prefixColor: Color = ShiftlyColors.current.textSecondary,
    labelColor: Color = ShiftlyColors.current.textSecondary,
    labelFontSize: TextUnit = 12.5.sp,
    valueColor: Color = ShiftlyColors.current.textPrimary,
    trailingSuffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    singleLine: Boolean = true,
    isTabular: Boolean = keyboardType != KeyboardType.Text,
    formatThousands: Boolean = (keyboardType == KeyboardType.Decimal && !leadingPrefix.isNullOrEmpty()),
    cursorColor: Color = ShiftlyColors.current.azureAccent,
    containerColor: Color = ShiftlyColors.current.inputSurface,
    focusRequester: FocusRequester? = null,
    showBorder: Boolean = false
) {
    val colors = ShiftlyColors.current
    var isFocused by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(16.dp)
    val baseStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = valueColor,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    )
    val resolvedStyle = if (isTabular) {
        baseStyle.copy(fontFeatureSettings = "tnum")
    } else {
        baseStyle
    }
    val prefixSpacing = if (formatThousands || leadingPrefix?.trim()?.length == 1) 2.dp else 4.dp
    val visualTransformation = if (formatThousands) {
        ShiftlyThousandsVisualTransformation
    } else {
        VisualTransformation.None
    }
    val borderColor = if (isFocused) colors.azureAccent.copy(alpha = 0.65f) else colors.divider
    val borderWidth = if (isFocused) 1.dp else 0.5.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SheetFieldLabelSpacing)
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = labelFontSize,
                    lineHeight = (labelFontSize.value + 4f).sp
                ),
                color = if (isFocused) colors.azureAccent else labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SheetInputHeight)
                .clip(fieldShape)
                .background(containerColor, fieldShape)
                .border(borderWidth, borderColor, fieldShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = SheetInputHeight)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingPrefix != null) {
                    Text(
                        text = leadingPrefix.trim(),
                        style = resolvedStyle.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (value.isEmpty()) colors.textMuted else prefixColor
                        )
                    )
                    Spacer(modifier = Modifier.width(prefixSpacing))
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        capitalization = capitalization
                    ),
                    visualTransformation = visualTransformation,
                    cursorBrush = SolidColor(cursorColor),
                    textStyle = resolvedStyle,
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isEmpty() && placeholder.isNotBlank()) {
                                Text(
                                    text = placeholder,
                                    style = resolvedStyle.copy(
                                        fontWeight = FontWeight.Normal,
                                        color = colors.textMuted
                                    ),
                                    textAlign = TextAlign.Start,
                                    maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { isFocused = it.isFocused }
                        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                )
                if (trailingSuffix != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = trailingSuffix,
                        style = resolvedStyle.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.5.sp,
                            color = colors.textMuted
                        )
                    )
                }
            }
        }
    }
}

/**
 * Modern hairline-framed Selection Box with top label, selected value on the left, and subtle trailing chevron.
 */
@Composable
fun ShiftlyFormSelectorField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelColor: Color = ShiftlyColors.current.textSecondary,
    labelFontSize: TextUnit = 12.5.sp,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color = ShiftlyColors.current.iconNeutral,
    trailingIcon: ImageVector = PhosphorIcons.ChevronRight,
    trailingIconTint: Color = ShiftlyColors.current.textMuted,
    showTrailingIcon: Boolean = true,
    isTabular: Boolean = false,
    containerColor: Color = ShiftlyColors.current.inputSurface,
    horizontalPadding: Dp = 14.dp,
    iconSpacing: Dp = 8.dp,
    valueFontSize: TextUnit = 15.sp,
    showBorder: Boolean = false
) {
    val colors = ShiftlyColors.current
    val fieldShape = RoundedCornerShape(16.dp)
    val valueStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = valueFontSize,
        lineHeight = 20.sp,
        color = colors.textPrimary,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    ).let { if (isTabular) it.copy(fontFeatureSettings = "tnum") else it }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SheetFieldLabelSpacing)
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = labelFontSize,
                    lineHeight = (labelFontSize.value + 4f).sp
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SheetInputHeight)
                .clip(fieldShape)
                .background(containerColor, fieldShape)
                .border(0.5.dp, colors.divider, fieldShape)
                .shiftlyPressClickable(role = Role.Button, onClick = onClick)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = SheetInputHeight)
                    .padding(horizontal = horizontalPadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(iconSpacing)
                ) {
                    if (leadingIcon != null) {
                        ShiftlyAnimatedIcon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = leadingIconTint,
                            animateOnMount = false,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = value,
                        style = valueStyle,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showTrailingIcon) {
                    ShiftlyAnimatedIcon(
                        imageVector = trailingIcon,
                        contentDescription = "Select $label",
                        tint = trailingIconTint,
                        animateOnMount = false,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

package com.example.shiftly.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shiftly.R
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.screens.OledCanvasBlack
import com.example.shiftly.ui.screens.OledFlatSurface
import com.example.shiftly.ui.screens.OledHairlineBorder
import com.example.shiftly.ui.screens.OledInputGray
import com.example.shiftly.ui.screens.OledInputGrayBorder
import com.example.shiftly.ui.screens.OledPureWhite
import com.example.shiftly.ui.screens.OledSecondaryFlat
import com.example.shiftly.ui.screens.ShiftlyCloseRed
import com.example.shiftly.ui.screens.ShiftlySaveBlue
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.GlassHairlineRim
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.YearMonth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import com.example.shiftly.ui.screens.ShiftlyBoldOptionPickerSheet
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as TimeTextStyle
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

private val ControlBoxShape = CircleShape
private val PrimaryButtonShape = CircleShape
private val SheetTopShape = ShiftlyShapes.Sheet
private val DialogCardShape = ShiftlyShapes.Dialog

/**
 * Tactile spring press micro-interaction: crisp 0.96x scale bounce and subtle opacity feedback
 * with snappy spring restore.
 */
@Composable
fun Modifier.shiftlyPressEffect(
    interactionSource: InteractionSource,
    enabled: Boolean = true
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 550f
        ),
        label = "shiftlyPressScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.90f else 1f,
        animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing),
        label = "shiftlyPressAlpha"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}

/**
 * Ripple-free clickable with shared tactile spring press and subtle haptic feedback.
 */
@Composable
fun Modifier.shiftlyPressClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    return this
        .shiftlyPressEffect(interactionSource = interactionSource, enabled = enabled)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
}

/**
 * Material 3 collapsed top bar shown once a large screen title scrolls out of view.
 */
@Composable
fun ShiftlyCollapsedTopBar(
    title: String,
    isCollapsed: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    if (isCollapsed) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(colors.collapsedTopBar)
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
        }
    }
}

@Composable
fun shiftlySheetScrimColor(): Color {
    val colors = ShiftlyColors.current
    return Color.Black.copy(alpha = if (colors.isDark) 0.6f else 0.4f)
}

/**
 * Full-bleed screen backdrop reacting to the active Shiftly theme.
 */
@Composable
fun ShiftlyBlueGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = ShiftlyColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        content()
    }
}

/**
 * Clean top spacing spacer for Material 3 modal bottom sheets (zero pill drag handles).
 */
@Composable
fun ShiftlySheetDragHandle(modifier: Modifier = Modifier) {
    Spacer(modifier = modifier.height(12.dp))
}

/**
 * Subtle transparent `?` quick tutorial icon button for headers and tool sheets.
 */
@Composable
fun ShiftlyHelpIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Quick guide",
    tint: Color = ShiftlyColors.current.textSecondary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    var tapCount by remember { mutableIntStateOf(0) }
    IconButton(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            tapCount++
            onClick()
        },
        interactionSource = interactionSource,
        modifier = modifier
            .size(48.dp)
            .shiftlyPressEffect(interactionSource)
    ) {
        ShiftlyAnimatedIcon(
            iconRes = R.drawable.ic_lucide_circle_help,
            contentDescription = contentDescription,
            tint = tint,
            triggerKey = tapCount,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Material 3 modal sheet header: left-aligned bold Urbanist title with optional trailing help icon.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ShiftlySheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    onCancel: (() -> Unit)? = null,
    cancelLabel: String = "Cancel",
    actionLabel: String? = "Done",
    actionEnabled: Boolean = true,
    onAction: (() -> Unit)? = null,
    onHelpClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        if (trailingContent != null || onHelpClick != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                trailingContent?.invoke(this)
                if (onHelpClick != null) {
                    ShiftlyHelpIconButton(onClick = onHelpClick)
                }
            }
        }
    }
}

/**
 * Standardized Material 3 modal bottom sheet shell supporting optional trailing header actions and help button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyToolSheetContainer(
    title: String,
    onDismiss: () -> Unit,
    onHelpClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SmokedSheetTopShape
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ShiftlySheetHeader(
                    title = title,
                    onHelpClick = onHelpClick,
                    trailingContent = trailingContent
                )
                content()
            }
        }
    }
}

/**
 * Sliding pill segmented toggle matching the Quick Action (+) bottom sheet switcher style.
 */
@Composable
fun <T> ShiftlySegmentedToggle(
    options: List<T>,
    selectedOption: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionIconVector: ((T) -> ImageVector?)? = null
) {
    if (options.isEmpty()) return
    val haptics = LocalHapticFeedback.current
    val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .oledFlatSurface(
                shape = CircleShape,
                backgroundColor = OledFlatSurface,
                borderColor = OledHairlineBorder
            )
            .padding(4.dp)
            .selectableGroup()
    ) {
        val slotWidth = maxWidth / options.size
        val thumbOffsetX by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = 540f
            ),
            label = "shiftlySegmentedThumbOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(OledPureWhite, CircleShape)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                val label = optionLabel(option)
                val iconVector = optionIconVector?.invoke(option)
                val interactionSource = remember { MutableInteractionSource() }
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) OledCanvasBlack else OledSecondaryFlat,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                    label = "shiftlySegmentedContentColor"
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .shiftlyPressEffect(interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (!isSelected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(option)
                            }
                        }
                        .padding(horizontal = 8.dp)
                        .semantics(mergeDescendants = true) {
                            selected = isSelected
                            contentDescription = label
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (iconVector != null) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Material 3 sheet bottom action buttons (52dp height, 14dp corners, zero borders).
 */
@Composable
fun ShiftlySheetBottomButtons(
    onCancel: () -> Unit,
    onAction: () -> Unit,
    cancelLabel: String = "Cancel",
    actionLabel: String = "Save",
    actionEnabled: Boolean = true,
    actionContainerColor: Color = ShiftlySaveBlue,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = PrimaryButtonShape,
            color = ShiftlyCloseRed,
            shadowElevation = 0.dp,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(PrimaryButtonShape)
                .shiftlyPressClickable(role = Role.Button, onClick = onCancel)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = cancelLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = PureWhite
                )
            }
        }

        Surface(
            shape = PrimaryButtonShape,
            color = if (actionEnabled) actionContainerColor else actionContainerColor.copy(alpha = 0.35f),
            shadowElevation = 0.dp,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(PrimaryButtonShape)
                .shiftlyPressClickable(enabled = actionEnabled, role = Role.Button, onClick = onAction)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = if (actionEnabled) PureWhite else PureWhite.copy(alpha = 0.65f)
                )
            }
        }
    }
}

/**
 * Standardized full-width red close button for read-only or utility sheets.
 */
@Composable
fun ShiftlySheetCloseButton(
    label: String = "Close",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = PrimaryButtonShape,
        color = ShiftlyCloseRed,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(PrimaryButtonShape)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = PureWhite
            )
        }
    }
}

/**
 * Standardized modal dialog wrapper with dimmed scrim, 20dp radius,
 * centered bold title, and bottom action row.
 */
@Composable
fun ShiftlyDialogShell(
    title: String,
    onDismiss: () -> Unit,
    actionLabel: String? = "Done",
    actionEnabled: Boolean = true,
    onAction: (() -> Unit)? = onDismiss,
    maxWidth: Dp = 392.dp,
    horizontalOuterPadding: Dp = 16.dp,
    contentHorizontalPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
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
                .padding(horizontal = horizontalOuterPadding, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = DialogCardShape,
                color = colors.surface,
                border = BorderStroke(1.dp, GlassHairlineRim),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .widthIn(max = maxWidth)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = contentHorizontalPadding)
                        .padding(top = 16.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShiftlySheetHeader(title = title)
                    content()
                    if (onAction != null && actionLabel != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        if (onAction === onDismiss) {
                            ShiftlySheetCloseButton(
                                label = actionLabel,
                                onClick = onDismiss
                            )
                        } else {
                            ShiftlySheetBottomButtons(
                                onCancel = onDismiss,
                                onAction = onAction,
                                cancelLabel = "Cancel",
                                actionLabel = actionLabel,
                                actionEnabled = actionEnabled
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Native Material 3 Switch with Electric Blue checked track and zero border outline.
 */
@Composable
fun ShiftlyIosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current

    Switch(
        checked = checked,
        onCheckedChange = { next ->
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCheckedChange(next)
        },
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = PureWhite,
            checkedTrackColor = colors.azurePrimary,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = PureWhite,
            uncheckedTrackColor = colors.switchOffTrack,
            uncheckedBorderColor = Color.Transparent,
            disabledCheckedThumbColor = PureWhite.copy(alpha = 0.7f),
            disabledCheckedTrackColor = colors.azurePrimary.copy(alpha = 0.45f),
            disabledCheckedBorderColor = Color.Transparent,
            disabledUncheckedThumbColor = PureWhite.copy(alpha = 0.6f),
            disabledUncheckedTrackColor = colors.switchOffTrack.copy(alpha = 0.45f),
            disabledUncheckedBorderColor = Color.Transparent
        ),
        modifier = modifier.heightIn(min = 48.dp)
    )
}

/**
 * Uniform Material 3 Selection Box backed by a clean ModalBottomSheet option picker.
 * Replaces legacy inline segmented controls.
 */
@Composable
fun ShiftlyIosSegmentedControl(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ShiftlyColors.current.cardElevated,
    label: String? = null,
    pickerTitle: String = label ?: "Select Option"
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    var showPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = UrbanistFontFamily
                ),
                color = colors.textSecondary
            )
        }
        Surface(
            shape = ControlBoxShape,
            color = containerColor,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(ControlBoxShape)
                .shiftlyPressClickable(role = Role.Button) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showPicker = true
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedOption,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Start,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                ShiftlyAnimatedIcon(
                    iconRes = R.drawable.ic_lucide_chevron_right,
                    contentDescription = "Choose option",
                    tint = colors.textSecondary,
                    animateOnMount = false,
                    repeatIntervalMillis = 0L,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (showPicker) {
        ShiftlyOptionPickerBottomSheet(
            title = pickerTitle,
            options = options,
            selectedOption = selectedOption,
            optionLabel = { it },
            onSelect = { chosen ->
                if (chosen != selectedOption) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOptionSelected(chosen)
                }
            },
            onDismiss = { showPicker = false }
        )
    }
}

/**
 * Elevated OLED dark container with neutral graphite surface and refined 1.dp hairline glass rim.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ShiftlyGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    showBorder: Boolean = true,
    animateSize: Boolean = false,
    containerColor: Color = ShiftlyColors.current.card,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .then(
                if (showBorder) {
                    Modifier.border(width = 1.dp, color = GlassHairlineRim, shape = shape)
                } else {
                    Modifier
                }
            )
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

/**
 * Standardized Shiftly card container with 20.dp corners and a subtle 1.dp hairline glass rim.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ShiftlyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = ShiftlyColors.current.card,
    borderColor: Color = GlassHairlineRim,
    cornerRadius: Dp = 20.dp,
    contentPadding: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Transparent iOS-style icon layout box holding an accent-tinted glyph.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ShiftlyIosIconTile(
    @DrawableRes iconRes: Int,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    cornerRadius: Dp = 9.dp,
    iconSize: Dp = 22.dp,
    iconTint: Color = backgroundColor,
    contentDescription: String? = null,
    triggerKey: Any? = null,
    animateOnMount: Boolean = false
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        ShiftlyAnimatedIcon(
            iconRes = iconRes,
            contentDescription = contentDescription,
            tint = iconTint,
            triggerKey = triggerKey,
            animateOnMount = animateOnMount,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Hairline divider kept as a no-op spacer for clean borderless card separation.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ShiftlyHairlineDivider(
    modifier: Modifier = Modifier,
    startInset: Dp = 0.dp,
    endInset: Dp = 0.dp
) {
    // Intentionally empty: clean borderless UI uses spacing and tone instead of thin dividers.
}

/**
 * Vertical spacing placeholder preserving column padding without drawing a hairline rule.
 */
@Composable
fun ShiftlyVerticalHairlineDivider(
    modifier: Modifier = Modifier
) {
    Spacer(modifier = modifier.width(0.dp))
}

/**
 * Thin, fully rounded, dotless iOS-style progress bar (4–6dp height) with spring animation.
 */
@Composable
fun ShiftlyProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = ShiftlyColors.current.cardElevated,
    height: Dp = 5.dp
) {
    val clampedTarget = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "shiftlyProgress"
    )
    LinearProgressIndicator(
        progress = { animatedProgress },
        color = color,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(4.dp))
    )
}

/**
 * Tabular currency text with snappy rolling vertical numeric transitions.
 */
@Composable
fun ShiftlyAnimatedCurrencyText(
    currencySymbol: String,
    amount: Double,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    showPlus: Boolean = false,
    showMinus: Boolean = false,
    maxLines: Int = 1,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val safeTarget = if (amount.isFinite()) amount else 0.0
    val formattedAmount = ShiftlyFormatters.formatCurrency(
        symbol = currencySymbol,
        amount = safeTarget,
        showPlus = showPlus,
        showMinus = showMinus
    )

    ShiftlyRollingNumericText(
        text = formattedAmount,
        numericOrderKey = safeTarget,
        style = style,
        color = color,
        modifier = modifier,
        maxLines = maxLines,
        softWrap = softWrap,
        overflow = overflow
    )
}

/**
 * Tabular numeric readout with direction-aware rolling vertical spring transition.
 */
@Composable
fun ShiftlyRollingNumericText(
    text: String,
    numericOrderKey: Double,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    AnimatedContent(
        targetState = Pair(text, numericOrderKey),
        contentKey = { it.first },
        transitionSpec = {
            val rollingUp = targetState.second >= initialState.second
            val enterOffset: (Int) -> Int = { fullHeight ->
                if (rollingUp) (fullHeight * 0.55f).roundToInt() else -(fullHeight * 0.55f).roundToInt()
            }
            val exitOffset: (Int) -> Int = { fullHeight ->
                if (rollingUp) -(fullHeight * 0.55f).roundToInt() else (fullHeight * 0.55f).roundToInt()
            }
            (fadeIn(animationSpec = tween(160, easing = FastOutSlowInEasing)) +
                slideInVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f),
                    initialOffsetY = enterOffset
                ))
                .togetherWith(
                    fadeOut(animationSpec = tween(120, easing = FastOutSlowInEasing)) +
                        slideOutVertically(
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 560f),
                            targetOffsetY = exitOffset
                        )
                )
                .using(SizeTransform(clip = true))
        },
        modifier = modifier,
        label = "shiftlyRollingNumericText"
    ) { (displayText, _) ->
        Text(
            text = displayText,
            style = style.tabular(),
            color = color,
            maxLines = maxLines,
            softWrap = softWrap,
            overflow = overflow
        )
    }
}

/**
 * Full-width primary action button with 14dp corner radius and tactile spring feedback.
 */
@Composable
fun ShiftlyPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = PrimaryButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ShiftlySaveBlue,
            contentColor = PureWhite,
            disabledContainerColor = ShiftlySaveBlue.copy(alpha = 0.35f),
            disabledContentColor = PureWhite.copy(alpha = 0.65f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .shiftlyPressEffect(interactionSource = interactionSource, enabled = enabled)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = if (enabled) colors.onAzurePrimary else colors.disabledContent
        )
    }
}

/**
 * Plain iOS-style blue text secondary button.
 */
@Composable
fun ShiftlySecondaryTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val interactionSource = remember { MutableInteractionSource() }
    TextButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .shiftlyPressEffect(interactionSource = interactionSource, enabled = enabled)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = if (enabled) colors.azureAccent else colors.disabledContent
        )
    }
}

/**
 * Centered empty state: subtle neutral icon badge, bold title, optional subtitle, and one clear action.
 */
@Composable
fun ShiftlyEmptyState(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String? = null,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    iconBackgroundColor: Color = ShiftlyColors.current.iconNeutral,
    containerColor: Color = ShiftlyColors.current.card
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = ShiftlyShapes.Card,
        color = containerColor,
        border = BorderStroke(1.dp, GlassHairlineRim),
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(ShiftlyShapes.Control)
                    .background(colors.iconNeutralContainer),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    tint = iconBackgroundColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
            ShiftlySecondaryTextButton(
                text = actionText,
                onClick = onAction
            )
        }
    }
}

/**
 * Calm sentence-case section label replacing ALL-CAPS eyebrow labels.
 */
@Composable
fun ShiftlyGroupLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        ),
        color = colors.textSecondary,
        modifier = modifier
            .padding(horizontal = 4.dp)
            .semantics { heading() }
    )
}

/**
 * Unified pinned sticky top app bar for sub-screens with back navigation,
 * optional trailing actions, and a scroll-reactive bottom hairline divider.
 */
@Composable
fun ShiftlySubScreenTopBar(
    title: String,
    onBack: () -> Unit,
    showDivider: Boolean = false,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val backInteraction = remember { MutableInteractionSource() }
    var backTapCount by remember { mutableIntStateOf(0) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 8.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    backTapCount++
                    onBack()
                },
                interactionSource = backInteraction,
                modifier = Modifier
                    .size(48.dp)
                    .shiftlyPressEffect(backInteraction)
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = R.drawable.ic_lucide_arrow_left,
                    contentDescription = "Back",
                    tint = colors.textPrimary,
                    triggerKey = backTapCount,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            if (trailing != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    content = trailing
                )
            }
        }
        if (showDivider) {
            ShiftlyHairlineDivider()
        }
    }
}

/**
 * Screen-level header rendered over the active Shiftly backdrop.
 */
@Composable
fun ShiftlyScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = "",
    eyebrow: String? = null,
    largeTitle: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (onBackClick != null) {
                val backInteraction = remember { MutableInteractionSource() }
                var backTapCount by remember { mutableIntStateOf(0) }
                IconButton(
                    onClick = {
                        backTapCount++
                        onBackClick()
                    },
                    interactionSource = backInteraction,
                    modifier = Modifier
                        .size(48.dp)
                        .shiftlyPressEffect(backInteraction)
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = R.drawable.ic_lucide_chevron_left,
                        contentDescription = "Back",
                        tint = colors.azureAccent,
                        triggerKey = backTapCount,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                if (!eyebrow.isNullOrBlank()) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = title,
                    style = if (largeTitle) {
                        MaterialTheme.typography.displaySmall
                    } else {
                        MaterialTheme.typography.headlineSmall
                    },
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

/**
 * Separate Month and Year selectors, with an optional third trailing selector (e.g., Category).
 */
@Composable
fun ShiftlyMonthYearFilterBar(
    selectedMonth: YearMonth,
    availableYears: List<Int>,
    onSelectMonth: (Int) -> Unit,
    onSelectYear: (Int) -> Unit,
    modifier: Modifier = Modifier,
    trailingSelectorLabel: String? = null,
    onTrailingSelectorClick: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]

    var showMonthPicker by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }

    val hasTrailing = !trailingSelectorLabel.isNullOrBlank() && onTrailingSelectorClick != null
    val monthText = remember(selectedMonth, locale, hasTrailing) {
        selectedMonth.month.getDisplayName(
            if (hasTrailing) TimeTextStyle.SHORT else TimeTextStyle.FULL,
            locale
        )
    }
    val yearOptions = remember(availableYears, selectedMonth) {
        (availableYears + selectedMonth.year).distinct().sortedDescending()
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShiftlyFilterDropdownPill(
            text = monthText,
            contentDescription = "Select month",
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                showMonthPicker = true
            },
            modifier = Modifier.weight(1f)
        )

        ShiftlyFilterDropdownPill(
            text = selectedMonth.year.toString(),
            contentDescription = "Select year",
            isTabular = true,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                showYearPicker = true
            },
            modifier = Modifier.weight(if (hasTrailing) 0.9f else 1f)
        )

        if (hasTrailing) {
            ShiftlyFilterDropdownPill(
                text = trailingSelectorLabel.orEmpty(),
                contentDescription = "Select category",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTrailingSelectorClick?.invoke()
                },
                modifier = Modifier.weight(1.2f)
            )
        }
    }

    if (showMonthPicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Month",
            options = (1..12).toList(),
            selectedOption = selectedMonth.monthValue,
            optionLabel = { monthNum -> Month.of(monthNum).getDisplayName(TimeTextStyle.FULL, locale) },
            onSelect = { onSelectMonth(it) },
            onDismiss = { showMonthPicker = false }
        )
    }

    if (showYearPicker) {
        ShiftlyBoldOptionPickerSheet(
            title = "Year",
            options = yearOptions,
            selectedOption = selectedMonth.year,
            optionLabel = { it.toString() },
            onSelect = { onSelectYear(it) },
            onDismiss = { showYearPicker = false }
        )
    }
}

@Composable
private fun ShiftlyFilterDropdownPill(
    text: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTabular: Boolean = false
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = ControlBoxShape,
        color = colors.card,
        border = BorderStroke(1.dp, GlassHairlineRim),
        shadowElevation = 0.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(ControlBoxShape)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ).let { if (isTabular) it.tabular() else it },
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Reusable `< MMM yyyy >` + `"All"` month filter bar for legacy previews.
 */
@Composable
fun ShiftlyMonthFilterBar(
    selectedMonth: YearMonth?,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleAllMonths: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]
    val monthFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM yyyy", locale) }
    val monthLabel = remember(selectedMonth, monthFormatter) {
        selectedMonth?.format(monthFormatter) ?: "All Months"
    }
    val isAllSelected = selectedMonth == null
    val prevInteraction = remember { MutableInteractionSource() }
    val nextInteraction = remember { MutableInteractionSource() }
    var prevTapCount by remember { mutableIntStateOf(0) }
    var nextTapCount by remember { mutableIntStateOf(0) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = ControlBoxShape,
            color = colors.card,
            border = BorderStroke(1.dp, GlassHairlineRim),
            shadowElevation = 0.dp,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        prevTapCount++
                        onPreviousMonth()
                    },
                    interactionSource = prevInteraction,
                    modifier = Modifier
                        .size(48.dp)
                        .shiftlyPressEffect(prevInteraction)
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = R.drawable.ic_lucide_chevron_left,
                        contentDescription = "Previous month",
                        tint = colors.textPrimary,
                        triggerKey = prevTapCount,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ).tabular(),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                IconButton(
                    onClick = {
                        nextTapCount++
                        onNextMonth()
                    },
                    interactionSource = nextInteraction,
                    modifier = Modifier
                        .size(48.dp)
                        .shiftlyPressEffect(nextInteraction)
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = R.drawable.ic_lucide_chevron_right,
                        contentDescription = "Next month",
                        tint = colors.textPrimary,
                        triggerKey = nextTapCount,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(ControlBoxShape)
                .background(if (isAllSelected) colors.azurePrimary else colors.card)
                .then(
                    if (!isAllSelected) {
                        Modifier.border(width = 1.dp, color = GlassHairlineRim, shape = ControlBoxShape)
                    } else {
                        Modifier
                    }
                )
                .shiftlyPressClickable(role = Role.Tab) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleAllMonths()
                }
                .semantics { selected = isAllSelected }
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "All",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = if (isAllSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (isAllSelected) colors.onAzurePrimary else colors.textSecondary
            )
        }
    }
}

/**
 * Consistent section header with optional count badge or trailing label/action.
 */
@Composable
fun ShiftlySectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    onLightSurface: Boolean = false
) {
    val colors = ShiftlyColors.current
    val titleColor = colors.textPrimary
    val countBg = if (onLightSurface) colors.cardElevated else colors.card
    val countTextColor = colors.textSecondary

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                modifier = Modifier.semantics { heading() }
            )
            if (count != null) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ).tabular(),
                    color = countTextColor
                )
            }
        }
        if (trailingText != null) {
            if (onTrailingClick != null) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .shiftlyPressClickable(onClick = onTrailingClick)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.azureInk
                    )
                }
            } else {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }
        }
    }
}

/**
 * Standardized confirmation & delete prompt dialog without top header buttons.
 * Displays centered bold title, icon, question text, and a bottom row of No / Yes buttons.
 */
@Composable
fun ShiftlyConfirmDialog(
    title: String,
    message: String,
    iconRes: Int = R.drawable.ic_lucide_trash_2,
    iconBgColor: Color = ShiftlyColors.current.coralBright,
    iconTint: Color = iconBgColor,
    noLabel: String = "No",
    yesLabel: String = "Yes",
    isDestructive: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = ShiftlyColors.current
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
                shape = DialogCardShape,
                color = colors.surface,
                border = BorderStroke(1.dp, GlassHairlineRim),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 16.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ShiftlyIosIconTile(
                        iconRes = iconRes,
                        backgroundColor = iconBgColor,
                        size = 36.dp,
                        cornerRadius = 11.dp,
                        iconSize = 28.dp,
                        iconTint = iconTint
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = UrbanistFontFamily),
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = PrimaryButtonShape,
                            color = colors.cardElevated,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(PrimaryButtonShape)
                                .shiftlyPressClickable(onClick = onDismiss)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = noLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp
                                    ),
                                    color = colors.textPrimary
                                )
                            }
                        }
                        Surface(
                            shape = PrimaryButtonShape,
                            color = if (isDestructive) colors.coralBright else colors.azurePrimary,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(PrimaryButtonShape)
                                .shiftlyPressClickable(onClick = onConfirm)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = yesLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ),
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean iOS-style delete confirmation dialog preventing accidental record deletions.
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
    val colors = ShiftlyColors.current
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
                shape = DialogCardShape,
                color = colors.surface,
                border = BorderStroke(1.dp, GlassHairlineRim),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        ),
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = PrimaryButtonShape,
                            color = colors.cardElevated,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(PrimaryButtonShape)
                                .shiftlyPressClickable(onClick = onDismiss)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Cancel",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp
                                    ),
                                    color = colors.textPrimary
                                )
                            }
                        }
                        Surface(
                            shape = PrimaryButtonShape,
                            color = confirmButtonColor,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(PrimaryButtonShape)
                                .shiftlyPressClickable(onClick = onConfirm)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = confirmLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class FeatureGuideItem(
    val title: String,
    val description: String
)

private data class FeatureGuideCategory(
    val title: String,
    @DrawableRes val iconRes: Int,
    val features: List<FeatureGuideItem>
)

private val SHIFTLY_FEATURE_GUIDE_CATEGORIES = listOf(
    FeatureGuideCategory(
        title = "Shifts & Work Pay",
        iconRes = R.drawable.ic_lucide_clock,
        features = listOf(
            FeatureGuideItem(
                title = "Easy Shift Logging",
                description = "Tap Log Shift or a date with quick time presets."
            ),
            FeatureGuideItem(
                title = "Automatic Pay Computation",
                description = "Auto-computes Regular Day, Rest Day, Holiday, OT & ND pay."
            ),
            FeatureGuideItem(
                title = "Upcoming Shift Reminders",
                description = "Get reminders before upcoming shifts."
            )
        )
    ),
    FeatureGuideCategory(
        title = "Daily Spending",
        iconRes = R.drawable.ic_lucide_wallet,
        features = listOf(
            FeatureGuideItem(
                title = "Simple Expense Tracking",
                description = "Log expenses with receipt photos; swipe to edit or delete."
            )
        )
    ),
    FeatureGuideCategory(
        title = "Shared Bills, Utang & Loans",
        iconRes = R.drawable.ic_lucide_split,
        features = listOf(
            FeatureGuideItem(
                title = "Fair Bill Splitting",
                description = "Split group bills cleanly and track who paid."
            ),
            FeatureGuideItem(
                title = "Utang Tracker (Pautang & Humiram)",
                description = "Track Pautang and Humiram entries with dedicated history."
            ),
            FeatureGuideItem(
                title = "Installment Loan Tracker",
                description = "Add loans with Monthly % or Total % interest and pay loans easily."
            )
        )
    ),
    FeatureGuideCategory(
        title = "Home Overview & Quick Add",
        iconRes = R.drawable.ic_lucide_house,
        features = listOf(
            FeatureGuideItem(
                title = "Calm Home Overview",
                description = "View cash flow, cutoff pay, active loans, and recent activity."
            ),
            FeatureGuideItem(
                title = "Quick Add & Docked Navigation",
                description = "Tap the plus button on the right of the bottom bar for fast logging from any screen."
            )
        )
    ),
    FeatureGuideCategory(
        title = "Privacy & Peace of Mind",
        iconRes = R.drawable.ic_lucide_lock,
        features = listOf(
            FeatureGuideItem(
                title = "Private & Works Offline",
                description = "Works 100% offline on your device."
            ),
            FeatureGuideItem(
                title = "PIN & Biometric App Lock",
                description = "Protect your app with PIN keypad, biometrics, and smooth unlock transition."
            ),
            FeatureGuideItem(
                title = "Easy Backup & Spreadsheet Export",
                description = "Back up JSON or export CSV spreadsheets anytime."
            )
        )
    )
)

/**
 * 6-category expandable feature guide sheet shown post-setup and from Profile Settings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyFeatureGuideSheet(
    onDismiss: () -> Unit,
    primaryButtonText: String = "Start Exploring"
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var expandedIndices by remember { mutableStateOf(emptySet<Int>()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SmokedSheetTopShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "What You Can Do Here",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .semantics { heading() }
                )

                SHIFTLY_FEATURE_GUIDE_CATEGORIES.forEachIndexed { index, category ->
                    val isExpanded = index in expandedIndices
                    FeatureGuideCategoryCard(
                        category = category,
                        isExpanded = isExpanded,
                        onToggle = {
                            expandedIndices = if (isExpanded) {
                                expandedIndices - index
                            } else {
                                expandedIndices + index
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = PrimaryButtonShape,
                color = colors.azurePrimary,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(PrimaryButtonShape)
                    .shiftlyPressClickable(onClick = onDismiss)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = primaryButtonText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureGuideCategoryCard(
    category: FeatureGuideCategory,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    val colors = ShiftlyColors.current
    val chevronRotation = if (isExpanded) 90f else 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onToggle)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShiftlyAnimatedIcon(
                iconRes = category.iconRes,
                contentDescription = null,
                tint = if (isExpanded) colors.azureAccent else colors.iconNeutral,
                triggerKey = isExpanded,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_chevron_right,
                contentDescription = if (isExpanded) "Collapse ${category.title}" else "Expand ${category.title}",
                tint = colors.textSecondary,
                triggerKey = isExpanded,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = chevronRotation }
            )
        }

        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                category.features.forEach { feature ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = feature.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textPrimary
                        )
                        Text(
                            text = feature.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            ),
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable quick tutorial bottom sheet opened from `?` buttons on tool screens & utility sheets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyScreenTutorialSheet(
    title: String,
    subtitle: String? = null,
    steps: List<Pair<String, String>>,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SmokedSheetTopShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = UrbanistFontFamily
                            ),
                            color = colors.textSecondary
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    steps.forEachIndexed { index, (stepTitle, stepDescription) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                ).tabular(),
                                color = ShiftlySaveBlue
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = stepTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = stepDescription,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    ),
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = PrimaryButtonShape,
                color = colors.azurePrimary,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(PrimaryButtonShape)
                    .shiftlyPressClickable(onClick = onDismiss)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Got It",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = PureWhite
                    )
                }
            }
        }
    }
}

/**
 * 5-step guided Coachmark / Tour overlay rendered above the main navigation shell.
 */
@Composable
fun ShiftlyMainTabTourOverlay(
    stepIndex: Int,
    totalSteps: Int = 5,
    title: String,
    description: String,
    onBack: () -> Unit,
    onNextOrFinish: () -> Unit,
    onSkip: () -> Unit,
    highlightedBottomBar: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val cardColor = if (colors.isDark) colors.card else colors.surface
    val isLastStep = stepIndex >= totalSteps - 1

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = DialogCardShape,
                    color = cardColor,
                    border = BorderStroke(1.dp, GlassHairlineRim),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .widthIn(max = 392.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${stepIndex + 1} of $totalSteps",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ).tabular(),
                                color = colors.azureAccent
                            )

                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .shiftlyPressClickable(onClick = onSkip)
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Skip",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textSecondary
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = colors.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                ),
                                color = colors.textSecondary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (stepIndex > 0) {
                                Surface(
                                    shape = PrimaryButtonShape,
                                    color = colors.cardElevated,
                                    shadowElevation = 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(PrimaryButtonShape)
                                        .shiftlyPressClickable(onClick = onBack)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Back",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = UrbanistFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 15.sp
                                            ),
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = PrimaryButtonShape,
                                color = colors.azurePrimary,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(PrimaryButtonShape)
                                    .shiftlyPressClickable(onClick = onNextOrFinish)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isLastStep) "Finish" else "Next",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp
                                        ),
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            highlightedBottomBar()
        }
    }
}

/**
 * Action descriptor for horizontal swipe gestures in [ShiftlySwipeActionRow].
 */
data class ShiftlySwipeAction(
    @DrawableRes val iconRes: Int,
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
                        iconRes = startToEndAction.iconRes,
                        contentDescription = null,
                        tint = startToEndAction.contentColor,
                        triggerKey = if (isArmed) true else null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = startToEndAction.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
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
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = endToStartAction.contentColor
                    )
                    ShiftlyAnimatedIcon(
                        iconRes = endToStartAction.iconRes,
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
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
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
                                offsetX.snapTo(0f)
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
                                offsetX.snapTo(0f)
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

private data class ConfettiParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val aspectRatio: Float,
    val isCircle: Boolean,
    val rotationOffsetDeg: Float,
    val rotationSpeedDeg: Float,
    val colorIndex: Int
)

/**
 * Pure-Compose celebratory confetti particle burst triggered whenever [triggerCount] increments above 0.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ShiftlyConfettiOverlay(
    triggerCount: Int,
    modifier: Modifier = Modifier
) {
    // Animations disabled: confetti burst overlay is a no-op.
}

/**
 * Modern Material 3 stacked filled input box with top label, `SlateSurfaceVariant` fill,
 * 14.dp corners, minimum 56.dp height, zero borders, zero dividers, and optional leading prefix / trailing suffix.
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
    trailingSuffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isTabular: Boolean = keyboardType != KeyboardType.Text,
    cursorColor: Color = ShiftlyColors.current.azureAccent,
    containerColor: Color = OledInputGray,
    focusRequester: FocusRequester? = null
) {
    val colors = ShiftlyColors.current
    val baseStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Medium,
        color = colors.textPrimary,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    )
    val resolvedStyle = if (isTabular) {
        baseStyle.copy(fontFeatureSettings = "tnum")
    } else {
        baseStyle
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = UrbanistFontFamily
            ),
            color = colors.textSecondary
        )
        Surface(
            shape = ControlBoxShape,
            color = containerColor,
            border = BorderStroke(1.dp, OledInputGrayBorder),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (leadingPrefix != null) {
                    Text(
                        text = leadingPrefix,
                        style = resolvedStyle.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = prefixColor
                        )
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    cursorBrush = SolidColor(cursorColor),
                    textStyle = resolvedStyle,
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = resolvedStyle.copy(color = colors.textMuted),
                                    textAlign = TextAlign.Start
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                )
                if (trailingSuffix != null) {
                    Text(
                        text = trailingSuffix,
                        style = resolvedStyle.copy(
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary
                        )
                    )
                }
            }
        }
    }
}

/**
 * Uniform Material 3 Selection Box with top label, `SlateSurfaceVariant` fill,
 * 14.dp corners, minimum 56.dp height, selected value on the left, and trailing chevron.
 */
@Composable
fun ShiftlyFormSelectorField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelColor: Color = ShiftlyColors.current.textSecondary,
    @DrawableRes leadingIconRes: Int? = null,
    leadingIconTint: Color = ShiftlyColors.current.azureInk,
    @DrawableRes trailingIconRes: Int = R.drawable.ic_lucide_chevron_right,
    trailingIconTint: Color = ShiftlyColors.current.textSecondary,
    showTrailingIcon: Boolean = true,
    isTabular: Boolean = false,
    containerColor: Color = OledInputGray
) {
    val colors = ShiftlyColors.current
    val valueStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Medium,
        color = colors.textPrimary,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    ).let { if (isTabular) it.copy(fontFeatureSettings = "tnum") else it }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = UrbanistFontFamily
            ),
            color = labelColor
        )
        Surface(
            shape = ControlBoxShape,
            color = containerColor,
            border = BorderStroke(1.dp, OledInputGrayBorder),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(ControlBoxShape)
                .shiftlyPressClickable(role = Role.Button, onClick = onClick)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (leadingIconRes != null) {
                        ShiftlyAnimatedIcon(
                            iconRes = leadingIconRes,
                            contentDescription = null,
                            tint = leadingIconTint,
                            animateOnMount = false,
                            repeatIntervalMillis = 0L,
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
                        iconRes = trailingIconRes,
                        contentDescription = "Select $label",
                        tint = trailingIconTint,
                        animateOnMount = false,
                        repeatIntervalMillis = 0L,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Clean Material 3 `ModalBottomSheet` option picker with >= 48.dp row height, `ElectricBlue` highlight +
 * checkmark for the active option, zero borders, zero dividers, zero pills.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ShiftlyOptionPickerBottomSheet(
    title: String,
    options: List<T>,
    selectedOption: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    optionIconRes: ((T) -> Int?)? = null,
    optionSubtitle: ((T) -> String?)? = null,
    equalsPredicate: (T, T) -> Boolean = { a, b -> a == b }
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SmokedSheetTopShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ShiftlySheetHeader(title = title)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup()
            ) {
                options.forEachIndexed { index, option ->
                    val isSelected = equalsPredicate(option, selectedOption)
                    val iconRes = optionIconRes?.invoke(option)
                    val subtitle = optionSubtitle?.invoke(option)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .shiftlyPressClickable(role = Role.RadioButton) {
                                onSelect(option)
                                onDismiss()
                            }
                            .semantics(mergeDescendants = true) {
                                selected = isSelected
                            }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (iconRes != null) {
                                ShiftlyAnimatedIcon(
                                    iconRes = iconRes,
                                    contentDescription = null,
                                    tint = if (isSelected) ShiftlySaveBlue else colors.textPrimary,
                                    animateOnMount = false,
                                    repeatIntervalMillis = 0L,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = optionLabel(option),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 15.sp
                                    ),
                                    color = if (isSelected) ShiftlySaveBlue else colors.textPrimary
                                )
                                if (!subtitle.isNullOrBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                        if (isSelected) {
                            ShiftlyAnimatedIcon(
                                iconRes = R.drawable.ic_lucide_check,
                                contentDescription = "Selected",
                                tint = ShiftlySaveBlue,
                                animateOnMount = false,
                                repeatIntervalMillis = 0L,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            ShiftlySheetCloseButton(
                label = "Close",
                onClick = onDismiss
            )
        }
    }
}

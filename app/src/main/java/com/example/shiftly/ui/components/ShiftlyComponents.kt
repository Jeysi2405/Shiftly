package com.example.shiftly.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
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
import com.example.shiftly.ui.screens.oledFlatSurface
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.DarkShiftlyColors
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as TimeTextStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

private val ControlBoxShape = ShiftlyShapes.Control
private val PrimaryButtonShape = CircleShape
private val DialogCardShape = ShiftlyShapes.Dialog

/**
 * Tactile spring press micro-interaction: subtle 0.97x scale bounce and opacity feedback
 * respecting system Reduce Motion settings.
 */
@Composable
fun Modifier.shiftlyPressEffect(
    interactionSource: InteractionSource,
    enabled: Boolean = true
): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reduceMotion && enabled && isPressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 620f
        ),
        label = "shiftlyPressScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 80, easing = FastOutSlowInEasing),
        label = "shiftlyPressAlpha"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}

/**
 * Subtle spring entrance modifier for modal bottom sheet content, bypassed when Reduce Motion is enabled.
 */
@Composable
fun Modifier.shiftlySheetEntrance(): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val density = LocalDensity.current
    val initialOffsetPx = remember(density) { with(density) { 20.dp.toPx() } }
    val offsetY = remember { Animatable(if (reduceMotion) 0f else initialOffsetPx) }
    val alpha = remember { Animatable(if (reduceMotion) 1f else 0.90f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            offsetY.snapTo(0f)
            alpha.snapTo(1f)
        } else {
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 540f)
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = ShiftlyMotion.SHEET_ENTER_ALPHA_MS, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    return this.graphicsLayer {
        translationY = offsetY.value
        this.alpha = alpha.value
    }
}

/**
 * Ripple-free clickable with shared tactile spring press and light system-respecting haptic tick.
 */
@Composable
fun Modifier.shiftlyPressClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = rememberShiftlyHaptics()
    return this
        .shiftlyPressEffect(interactionSource = interactionSource, enabled = enabled)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onClick = {
                haptics.lightTick()
                onClick()
            }
        )
}

@Composable
fun shiftlySheetScrimColor(): Color = ShiftlyColors.current.scrim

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
 * Material 3 modal sheet header: left-aligned bold Sora title with optional trailing content.
 */
@Composable
fun ShiftlySheetHeader(
    title: String,
    modifier: Modifier = Modifier,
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
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        if (trailingContent != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = trailingContent
            )
        }
    }
}

/**
 * Standardized Material 3 modal bottom sheet shell supporting optional trailing header actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyToolSheetContainer(
    title: String,
    onDismiss: () -> Unit,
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
                    .padding(top = 12.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(ShiftlyColors.current.dragHandle)
                    )
                }
                ShiftlySheetHeader(
                    title = title,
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
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .oledFlatSurface(
                shape = CircleShape,
                backgroundColor = colors.surface,
                borderColor = colors.border
            )
            .padding(4.dp)
            .selectableGroup()
    ) {
        val slotWidth = maxWidth / options.size
        val thumbOffsetX by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = tween(
                durationMillis = if (reduceMotion) 0 else ShiftlyMotion.TAB_SWITCH_DURATION_MS,
                easing = FastOutSlowInEasing
            ),
            label = "shiftlySegmentedThumbOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(colors.azurePrimary, CircleShape)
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
                    targetValue = if (isSelected) colors.onAccent else colors.textSecondary,
                    animationSpec = tween(
                        durationMillis = if (reduceMotion) 0 else ShiftlyMotion.TAB_SWITCH_DURATION_MS,
                        easing = FastOutSlowInEasing
                    ),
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
                                haptics.lightTick()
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
                            fontFamily = TikTokSansFontFamily,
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
 * Material 3 sheet bottom action buttons (52dp height, pill corners, zero borders).
 */
@Composable
fun ShiftlySheetBottomButtons(
    onCancel: () -> Unit,
    onAction: () -> Unit,
    cancelLabel: String = "Cancel",
    actionLabel: String = "Save",
    actionEnabled: Boolean = true,
    actionContainerColor: Color = ShiftlyColors.current.azurePrimary,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = PrimaryButtonShape,
            color = colors.inputSurface,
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
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = colors.textPrimary
                )
            }
        }

        val actionInteraction = remember { MutableInteractionSource() }
        Surface(
            shape = PrimaryButtonShape,
            color = if (actionEnabled) actionContainerColor else actionContainerColor.copy(alpha = 0.35f),
            shadowElevation = 0.dp,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(PrimaryButtonShape)
                .shiftlyPressEffect(interactionSource = actionInteraction, enabled = actionEnabled)
                .clickable(
                    interactionSource = actionInteraction,
                    indication = null,
                    enabled = actionEnabled,
                    role = Role.Button
                ) {
                    haptics.confirm()
                    onAction()
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = if (actionEnabled) colors.onAccent else colors.onAccent.copy(alpha = 0.55f)
                )
            }
        }
    }
}

/**
 * Compact header X icon button for dismissing modal bottom sheets.
 */
@Composable
fun ShiftlySheetCloseIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    IconButton(
        onClick = onClick,
        modifier = modifier.size(40.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close",
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Standardized full-width neutral dark gray close button for read-only or utility sheets.
 */
@Composable
fun ShiftlySheetCloseButton(
    label: String = "Close",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = PrimaryButtonShape,
        color = colors.inputSurface,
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
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = colors.textPrimary
            )
        }
    }
}

/**
 * Standardized modal dialog wrapper with dimmed scrim, 20dp radius,
 * bold title, and bottom action row.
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
                border = BorderStroke(1.dp, colors.hairlineRim),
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
 * Shared OLED picker dialog shell used by Date and Time pickers:
 * Shared rounded dark bottom-sheet shell used by ShiftlyDatePickerDialog and ShiftlyTimePickerDialog.
 * Drag handle, Sentence case title, single subtle top-right 48.dp close button,
 * flat borderless surface, and one clean full-width Done button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShiftlyPickerBottomSheetShell(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmLabel: String = "Done",
    headerExtra: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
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
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Drag handle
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

                // Title + optional extras + single subtle top-right 48.dp close button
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        headerExtra?.invoke(this)
                        IconButton(
                            onClick = {
                                haptics.lightTick()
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
                }

                content()

                // One clean full-width Done button (no redundant Cancel button)
                Button(
                    onClick = {
                        haptics.lightTick()
                        onConfirm()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAzurePrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    Text(
                        text = confirmLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * Unified OLED bottom-sheet date picker shared across all screens and sheets.
 */
@Composable
fun ShiftlyDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
    title: String? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { LocalDate.now() }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var displayedMonth by remember(initialDate) { mutableStateOf(YearMonth.from(initialDate)) }
    var showYearSelector by remember { mutableStateOf(false) }

    val monthYearLabel = remember(displayedMonth, locale) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }
    val weekdayLabels = remember {
        listOf("S", "M", "T", "W", "T", "F", "S")
    }
    val yearOptions = remember(today, displayedMonth) {
        val minY = minOf(today.year - 10, displayedMonth.year - 5)
        val maxY = maxOf(today.year + 10, displayedMonth.year + 5)
        (minY..maxY).toList()
    }
    val quickChips = remember(today) {
        listOf(
            "Today" to today,
            "Yesterday" to today.minusDays(1),
            "Tomorrow" to today.plusDays(1)
        )
    }

    ShiftlyPickerBottomSheetShell(
        title = title ?: "Select date",
        onDismiss = onDismiss,
        onConfirm = { onConfirm(selectedDate) }
    ) {
        // One-tap quick date chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickChips.forEach { (chipLabel, chipDate) ->
                val isChipSelected = selectedDate == chipDate
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            color = if (isChipSelected) colors.azureAccent.copy(alpha = 0.14f) else colors.inputSurface,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.lightTick()
                            selectedDate = chipDate
                            displayedMonth = YearMonth.from(chipDate)
                            showYearSelector = false
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chipLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = if (isChipSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = if (isChipSelected) colors.azureAccent else colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Month & year switcher + 48.dp arrows
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        showYearSelector = !showYearSelector
                    }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = monthYearLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ).tabular(),
                    color = colors.textPrimary
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Select year",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (!showYearSelector) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            displayedMonth = displayedMonth.minusMonths(1)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            displayedMonth = displayedMonth.plusMonths(1)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Next month",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        if (showYearSelector) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 264.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                yearOptions.chunked(3).forEach { rowYears ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowYears.forEach { year ->
                            val isSelectedYear = year == displayedMonth.year
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        color = if (isSelectedYear) colors.azurePrimary else colors.inputSurface,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        displayedMonth = displayedMonth.withYear(year)
                                        showYearSelector = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = year.toString(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = if (isSelectedYear) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp
                                    ).tabular(),
                                    color = if (isSelectedYear) colors.onAccent else colors.textPrimary
                                )
                            }
                        }
                        repeat(3 - rowYears.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekdayLabels.forEach { dayLabel ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                val firstOfMonth = displayedMonth.atDay(1)
                val leadingEmpty = firstOfMonth.dayOfWeek.value % 7 // Sun = 0 .. Sat = 6
                val daysInMonth = displayedMonth.lengthOfMonth()
                val totalCells = leadingEmpty + daysInMonth
                val rowCount = (totalCells + 6) / 7

                for (row in 0 until rowCount) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - leadingEmpty + 1
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = displayedMonth.atDay(dayNum)
                                val isSelected = cellDate == selectedDate
                                val isToday = cellDate == today
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(CircleShape)
                                        .shiftlyPressClickable(role = Role.Button) {
                                            haptics.lightTick()
                                            selectedDate = cellDate
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                color = if (isSelected) colors.azurePrimary else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .then(
                                                if (isToday && !isSelected) {
                                                    Modifier.border(
                                                        width = 1.dp,
                                                        color = colors.azureAccent.copy(alpha = 0.72f),
                                                        shape = CircleShape
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 14.sp
                                            ).tabular(),
                                            color = when {
                                                isSelected -> colors.onAccent
                                                isToday -> colors.azureAccent
                                                else -> colors.textPrimary
                                            }
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Unified OLED bottom-sheet time picker shared across all screens and sheets.
 * Features a one-tap "Now" chip, calm rounded flat hour/minute blocks with active indicator bar,
 * balanced AM/PM pill toggle, interactive radial dial, and direct keyboard input mode.
 */
@Composable
fun ShiftlyTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
    title: String = "Select time"
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    val safeInitHour = initialHour.coerceIn(0, 23)
    val safeInitMinute = initialMinute.coerceIn(0, 59)

    var hour24 by remember(safeInitHour, safeInitMinute) { mutableIntStateOf(safeInitHour) }
    var minute by remember(safeInitHour, safeInitMinute) { mutableIntStateOf(safeInitMinute) }
    var editingHour by remember { mutableStateOf(true) }
    var useKeyboardInput by remember { mutableStateOf(false) }

    val isPm = hour24 >= 12
    val hour12 = when {
        hour24 % 12 == 0 -> 12
        else -> hour24 % 12
    }

    var hourInputText by remember { mutableStateOf(hour12.toString().padStart(2, '0')) }
    var minuteInputText by remember { mutableStateOf(minute.toString().padStart(2, '0')) }

    fun syncInputsFromValues(h24: Int, m: Int) {
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        hourInputText = h12.toString().padStart(2, '0')
        minuteInputText = m.toString().padStart(2, '0')
    }

    fun setHour12(h12: Int, pm: Boolean) {
        val clamped = h12.coerceIn(1, 12)
        hour24 = when {
            pm && clamped == 12 -> 12
            pm -> clamped + 12
            !pm && clamped == 12 -> 0
            else -> clamped
        }
    }

    fun setPeriod(targetPm: Boolean) {
        if (targetPm == isPm) return
        haptics.lightTick()
        hour24 = if (targetPm) (hour24 + 12).coerceAtMost(23) else (hour24 - 12).coerceAtLeast(0)
        syncInputsFromValues(hour24, minute)
    }

    val hourFocusRequester = remember { FocusRequester() }

    LaunchedEffect(useKeyboardInput) {
        if (useKeyboardInput) {
            syncInputsFromValues(hour24, minute)
            runCatching { hourFocusRequester.requestFocus() }
        }
    }

    ShiftlyPickerBottomSheetShell(
        title = title,
        onDismiss = onDismiss,
        onConfirm = {
            if (useKeyboardInput) {
                val parsedH = hourInputText.toIntOrNull()?.coerceIn(1, 12) ?: hour12
                val parsedM = minuteInputText.toIntOrNull()?.coerceIn(0, 59) ?: minute
                setHour12(parsedH, isPm)
                minute = parsedM
            }
            onConfirm(hour24, minute)
        },
        headerExtra = {
            Box(
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        val now = LocalTime.now()
                        hour24 = now.hour
                        minute = now.minute
                        syncInputsFromValues(hour24, minute)
                    }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.azureAccent.copy(alpha = 0.14f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Now",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colors.azureAccent
                    )
                }
            }

            IconButton(
                onClick = {
                    haptics.lightTick()
                    useKeyboardInput = !useKeyboardInput
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (useKeyboardInput) Icons.Rounded.Schedule else Icons.Outlined.Keyboard,
                    contentDescription = if (useKeyboardInput) "Switch to clock" else "Type time",
                    tint = colors.textSecondaryStrong,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    ) {
        // Calm rounded flat hour / minute selector + balanced AM/PM pill toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeValueBlock(
                text = if (useKeyboardInput) hourInputText else hour12.toString().padStart(2, '0'),
                isActive = editingHour,
                isKeyboardMode = useKeyboardInput,
                focusRequester = hourFocusRequester,
                onClick = {
                    if (!editingHour) {
                        haptics.lightTick()
                        editingHour = true
                    }
                },
                onFocus = { editingHour = true },
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(2)
                    hourInputText = digits
                    val num = digits.toIntOrNull()
                    if (num != null && num in 1..12) {
                        setHour12(num, isPm)
                    }
                }
            )

            Text(
                text = ":",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                ).tabular(),
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            TimeValueBlock(
                text = if (useKeyboardInput) minuteInputText else minute.toString().padStart(2, '0'),
                isActive = !editingHour,
                isKeyboardMode = useKeyboardInput,
                onClick = {
                    if (editingHour) {
                        haptics.lightTick()
                        editingHour = false
                    }
                },
                onFocus = { editingHour = false },
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(2)
                    minuteInputText = digits
                    val num = digits.toIntOrNull()
                    if (num != null && num in 0..59) {
                        minute = num
                    }
                }
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Balanced AM / PM pill toggle
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.inputSurface, RoundedCornerShape(16.dp))
                    .padding(3.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf("AM" to false, "PM" to true).forEach { (periodLabel, targetPm) ->
                    val selectedPeriod = isPm == targetPm
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 52.dp, minHeight = 36.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                color = if (selectedPeriod) colors.azurePrimary else Color.Transparent,
                                shape = RoundedCornerShape(13.dp)
                            )
                            .shiftlyPressClickable(role = Role.RadioButton) {
                                setPeriod(targetPm)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .semantics { selected = selectedPeriod },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = periodLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = if (selectedPeriod) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = if (selectedPeriod) colors.onAccent else colors.textSecondary
                        )
                    }
                }
            }
        }

        if (useKeyboardInput) {
            Text(
                text = "Tap hours or minutes to type (1–12 and 00–59)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontSize = 12.sp
                ).tabular(),
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                CalmRadialClockDial(
                    value = if (editingHour) hour12 else minute,
                    isHourMode = editingHour,
                    onValueChange = { newVal ->
                        if (editingHour) {
                            if (newVal != hour12) {
                                haptics.lightTick()
                                setHour12(newVal, isPm)
                                syncInputsFromValues(hour24, minute)
                            }
                        } else {
                            if (newVal != minute) {
                                haptics.lightTick()
                                minute = newVal
                                syncInputsFromValues(hour24, minute)
                            }
                        }
                    },
                    onInteractionEnd = {
                        if (editingHour) {
                            editingHour = false
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TimeValueBlock(
    text: String,
    isActive: Boolean,
    isKeyboardMode: Boolean,
    onClick: () -> Unit,
    onFocus: () -> Unit,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester? = null
) {
    val colors = ShiftlyColors.current
    val bgColor = if (isActive) colors.azureAccent.copy(alpha = 0.14f) else colors.inputSurface
    val contentColor = if (isActive) colors.azureAccent else colors.textPrimary

    Box(
        modifier = Modifier
            .size(width = 86.dp, height = 74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor, RoundedCornerShape(18.dp))
            .then(
                if (!isKeyboardMode) {
                    Modifier.shiftlyPressClickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isKeyboardMode) {
            BasicTextField(
                value = text,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    textAlign = TextAlign.Center,
                    color = contentColor
                ).tabular(),
                cursorBrush = SolidColor(colors.azureAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
                    .onFocusChanged { if (it.isFocused) onFocus() }
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = TikTokSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp
                ).tabular(),
                color = contentColor
            )
        }

        // Subtle active indicator bar so hour vs minute selection is unmistakable
        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .size(width = 24.dp, height = 3.dp)
                    .clip(CircleShape)
                    .background(colors.azureAccent)
            )
        }
    }
}

@Composable
private fun CalmRadialClockDial(
    value: Int,
    isHourMode: Boolean,
    onValueChange: (Int) -> Unit,
    onInteractionEnd: () -> Unit
) {
    val colors = ShiftlyColors.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnInteractionEnd by rememberUpdatedState(onInteractionEnd)
    val currentIsHourMode by rememberUpdatedState(isHourMode)

    val dialSize = 236.dp
    val dialColor = colors.inputSurface
    val handColor = colors.azurePrimary
    val selectedTextColor = colors.onAccent
    val unselectedTextColor = colors.textSecondaryStrong

    val markerLabels = remember(isHourMode) {
        if (isHourMode) {
            (0 until 12).map { i -> if (i == 0) "12" else i.toString() }
        } else {
            (0 until 12).map { i -> (i * 5).toString().padStart(2, '0') }
        }
    }

    val selectedAngleDeg = if (isHourMode) {
        (value % 12) * 30.0 - 90.0
    } else {
        (value % 60) * 6.0 - 90.0
    }

    fun pickFromOffset(offset: Offset, center: Offset) {
        val dx = offset.x - center.x
        val dy = offset.y - center.y
        var angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0
        if (angleDeg < 0.0) angleDeg += 360.0
        if (currentIsHourMode) {
            val step = ((angleDeg / 30.0).roundToInt()) % 12
            currentOnValueChange(if (step == 0) 12 else step)
        } else {
            val step = ((angleDeg / 6.0).roundToInt()) % 60
            currentOnValueChange(step)
        }
    }

    Box(
        modifier = Modifier
            .size(dialSize)
            .clip(CircleShape)
            .background(dialColor, CircleShape)
            .pointerInput(Unit) {
                val center = Offset(size.width / 2f, size.height / 2f)
                detectTapGestures { pos ->
                    pickFromOffset(pos, center)
                    currentOnInteractionEnd()
                }
            }
            .pointerInput(Unit) {
                val center = Offset(size.width / 2f, size.height / 2f)
                detectDragGestures(
                    onDragStart = { pos -> pickFromOffset(pos, center) },
                    onDrag = { change, _ ->
                        change.consume()
                        pickFromOffset(change.position, center)
                    },
                    onDragEnd = { currentOnInteractionEnd() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        val markerRadius = 86.dp
        val markerRadiusPx = with(LocalDensity.current) { markerRadius.toPx() }
        val handleRadiusPx = with(LocalDensity.current) { 20.dp.toPx() }
        val centerDotPx = with(LocalDensity.current) { 4.dp.toPx() }
        val lineWidthPx = with(LocalDensity.current) { 2.dp.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val rad = Math.toRadians(selectedAngleDeg)
            val tip = Offset(
                x = center.x + (cos(rad) * markerRadiusPx).toFloat(),
                y = center.y + (sin(rad) * markerRadiusPx).toFloat()
            )
            drawLine(
                color = handColor,
                start = center,
                end = tip,
                strokeWidth = lineWidthPx,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = handColor,
                radius = centerDotPx,
                center = center
            )
            drawCircle(
                color = handColor,
                radius = handleRadiusPx,
                center = tip
            )
        }

        markerLabels.forEachIndexed { index, label ->
            val angleRad = (index * 30.0 - 90.0) * (PI / 180.0)
            val xDp = (cos(angleRad) * markerRadius.value).dp
            val yDp = (sin(angleRad) * markerRadius.value).dp
            val isMarkerSelected = if (isHourMode) {
                val targetHour = if (index == 0) 12 else index
                value == targetHour
            } else {
                value == index * 5
            }

            Box(
                modifier = Modifier
                    .offset(x = xDp, y = yDp)
                    .size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = if (isMarkerSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp
                    ).tabular(),
                    color = if (isMarkerSelected) selectedTextColor else unselectedTextColor
                )
            }
        }
    }
}

/**
 * Compact native Material 3 Switch with primary brand blue checked track and zero border outline.
 */
@Composable
fun ShiftlyIosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()

    Switch(
        checked = checked,
        onCheckedChange = { next ->
            haptics.lightTick()
            onCheckedChange(next)
        },
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = PureWhite,
            checkedTrackColor = colors.azurePrimary,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = if (colors.isDark) PureWhite.copy(alpha = 0.88f) else PureWhite,
            uncheckedTrackColor = colors.switchOffTrack,
            uncheckedBorderColor = Color.Transparent,
            disabledCheckedThumbColor = PureWhite.copy(alpha = 0.7f),
            disabledCheckedTrackColor = colors.azurePrimary.copy(alpha = 0.45f),
            disabledCheckedBorderColor = Color.Transparent,
            disabledUncheckedThumbColor = PureWhite.copy(alpha = if (colors.isDark) 0.6f else 0.85f),
            disabledUncheckedTrackColor = colors.switchOffTrack.copy(alpha = 0.45f),
            disabledUncheckedBorderColor = Color.Transparent
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .scale(0.84f)
    )
}

/**
 * Uniform Material 3 Selection Box backed by a clean ModalBottomSheet option picker.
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
                    fontFamily = TikTokSansFontFamily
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
                        fontFamily = TikTokSansFontFamily,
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
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Choose option",
                    tint = colors.textSecondary,
                    animateOnMount = false,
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
@Composable
fun ShiftlyGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    showBorder: Boolean = true,
    containerColor: Color = ShiftlyColors.current.card,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .then(
                if (showBorder) {
                    Modifier.border(width = 1.dp, color = colors.hairlineRim, shape = shape)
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
 * Transparent iOS-style icon layout box holding an accent-tinted Material vector glyph.
 */
@Composable
fun ShiftlyIosIconTile(
    imageVector: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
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
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = iconTint,
            triggerKey = triggerKey,
            animateOnMount = animateOnMount,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Thin, fully rounded, dotless iOS-style progress bar (4–6dp height) with spring animation.
 */
@Composable
fun ShiftlyProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = ShiftlyColors.current.progressTrack,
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
 * VisualTransformation that displays live thousands commas (e.g. `1,388.89`) while keeping
 * raw numeric state untouched for parsing.
 */
object ShiftlyThousandsVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val result = ShiftlyFormatters.formatDecimalGroupingWithOffsets(text.text)
        val origMax = text.text.length
        val transMax = result.text.length
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, origMax)
                return result.originalToTransformed[safe].coerceIn(0, transMax)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, transMax)
                return result.transformedToOriginal[safe].coerceIn(0, origMax)
            }
        }
        return TransformedText(AnnotatedString(result.text), mapping)
    }
}

/**
 * Styles primary Hero currency balances with bold whole digits and slightly smaller, muted
 * decimal digits (e.g., bold `₱6,359` + smaller muted `.25`).
 */
fun buildHeroCurrencyAnnotatedString(
    formattedAmount: String,
    style: TextStyle,
    decimalColor: Color = DarkShiftlyColors.textMuted,
    decimalScale: Float = 0.68f
): AnnotatedString {
    val dotIndex = formattedAmount.lastIndexOf('.')
    if (dotIndex <= 0 || dotIndex >= formattedAmount.lastIndex) {
        return AnnotatedString(formattedAmount)
    }
    val wholePart = formattedAmount.substring(0, dotIndex)
    val decimalPart = formattedAmount.substring(dotIndex)
    val baseSize = style.fontSize
    return buildAnnotatedString {
        append(wholePart)
        withStyle(
            SpanStyle(
                fontSize = if (baseSize.isSp) baseSize * decimalScale else baseSize,
                fontWeight = FontWeight.SemiBold,
                color = decimalColor
            )
        ) {
            append(decimalPart)
        }
    }
}

/**
 * Tabular currency text with snappy rolling vertical numeric transitions.
 * Set [styleHeroDecimals] to true on primary Hero balances to render `.xx` smaller and muted.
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
    styleHeroDecimals: Boolean = false,
    decimalColor: Color = ShiftlyColors.current.textMuted,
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
        styleHeroDecimals = styleHeroDecimals,
        decimalColor = decimalColor,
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
    styleHeroDecimals: Boolean = false,
    decimalColor: Color = ShiftlyColors.current.textMuted,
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
        val tabularStyle = style.tabular()
        if (styleHeroDecimals && displayText.contains('.')) {
            Text(
                text = buildHeroCurrencyAnnotatedString(
                    formattedAmount = displayText,
                    style = tabularStyle,
                    decimalColor = decimalColor
                ),
                style = tabularStyle,
                color = color,
                maxLines = maxLines,
                softWrap = softWrap,
                overflow = overflow
            )
        } else {
            Text(
                text = displayText,
                style = tabularStyle,
                color = color,
                maxLines = maxLines,
                softWrap = softWrap,
                overflow = overflow
            )
        }
    }
}

/**
 * Full-width primary action button with tactile spring feedback.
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
    val haptics = rememberShiftlyHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Button(
        onClick = {
            haptics.confirm()
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = PrimaryButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.azurePrimary,
            contentColor = colors.onAzurePrimary,
            disabledContainerColor = colors.azurePrimary.copy(alpha = 0.35f),
            disabledContentColor = colors.onAzurePrimary.copy(alpha = 0.72f)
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
                fontFamily = TikTokSansFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = if (enabled) colors.onAzurePrimary else colors.onAzurePrimary.copy(alpha = 0.72f)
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
    val borderColor = if (enabled) colors.azureAccent.copy(alpha = 0.28f) else colors.border
    val containerColor = if (enabled) colors.azureAccent.copy(alpha = 0.08f) else Color.Transparent
    TextButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.textButtonColors(
            containerColor = containerColor,
            contentColor = if (enabled) colors.azureAccent else colors.disabledContent
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
            .shiftlyPressEffect(interactionSource = interactionSource, enabled = enabled)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = TikTokSansFontFamily,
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
    imageVector: ImageVector,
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
        border = BorderStroke(1.dp, colors.hairlineRim),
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
                    imageVector = imageVector,
                    contentDescription = null,
                    tint = iconBackgroundColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = TikTokSansFontFamily,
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
 * Unified pinned sticky top app bar for sub-screens with back navigation and optional trailing actions.
 */
@Composable
fun ShiftlySubScreenTopBar(
    title: String,
    onBack: () -> Unit,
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
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textPrimary,
                    triggerKey = backTapCount,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TikTokSansFontFamily,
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
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]

    var showMonthPicker by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }

    val hasTrailing = !trailingSelectorLabel.isNullOrBlank() && onTrailingSelectorClick != null
    val monthText = remember(selectedMonth, locale) {
        selectedMonth.month.getDisplayName(
            TimeTextStyle.SHORT,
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
                    onTrailingSelectorClick.invoke()
                },
                modifier = Modifier.weight(1.2f)
            )
        }
    }

    if (showMonthPicker) {
        ShiftlyMonthPickerSheet(
            selectedMonth = selectedMonth.monthValue,
            onSelectMonth = { onSelectMonth(it) },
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

/**
 * Compact 3x4 zero-scroll Month picker bottom sheet (Jan–Dec) with optional year switcher.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyMonthPickerSheet(
    selectedMonth: Int,
    onSelectMonth: (Int) -> Unit,
    onDismiss: () -> Unit,
    selectedYear: Int? = null,
    availableYears: List<Int> = emptyList(),
    onSelectYear: ((Int) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    val locale = LocalConfiguration.current.locales[0]
    val months = remember { (1..12).toList() }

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        text = if (selectedYear != null) "Select Month & Year" else "Month",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (selectedYear != null && availableYears.isNotEmpty() && onSelectYear != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableYears.distinct().sortedDescending().take(4).forEach { yr ->
                            val isSelectedYear = yr == selectedYear
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        color = if (isSelectedYear) colors.navActivePillFill else colors.cardElevated,
                                        shape = CircleShape
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelectedYear) colors.azureAccent.copy(alpha = 0.5f) else colors.border,
                                        shape = CircleShape
                                    )
                                    .shiftlyPressClickable(role = Role.RadioButton) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectYear(yr)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = yr.toString(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = if (isSelectedYear) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = if (isSelectedYear) colors.azureAccent else colors.textPrimary
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    months.chunked(3).forEach { rowMonths ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowMonths.forEach { monthNum ->
                                val isSelected = monthNum == selectedMonth
                                val label = remember(monthNum, locale) {
                                    Month.of(monthNum).getDisplayName(TimeTextStyle.SHORT, locale)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            color = if (isSelected) colors.navActivePillFill else colors.cardElevated,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) colors.azureAccent.copy(alpha = 0.55f) else colors.border,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .shiftlyPressClickable(role = Role.RadioButton) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectMonth(monthNum)
                                            onDismiss()
                                        }
                                        .semantics(mergeDescendants = true) {
                                            selected = isSelected
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = TikTokSansFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp
                                        ),
                                        color = if (isSelected) colors.azureAccent else colors.textPrimary,
                                        maxLines = 1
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
        border = BorderStroke(1.dp, colors.hairlineRim),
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
                    fontFamily = TikTokSansFontFamily,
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
 * Consistent section header with optional count badge or trailing label/action.
 */
@Composable
fun ShiftlySectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val titleColor = colors.textPrimary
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
                        fontFamily = TikTokSansFontFamily,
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
                            fontFamily = TikTokSansFontFamily,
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
 * Standardized confirmation & delete prompt dialog.
 */
@Composable
fun ShiftlyConfirmDialog(
    title: String,
    message: String,
    imageVector: ImageVector = Icons.Outlined.Delete,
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
                border = BorderStroke(1.dp, colors.hairlineRim),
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
                            fontFamily = TikTokSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ShiftlyIosIconTile(
                        imageVector = imageVector,
                        backgroundColor = iconBgColor,
                        size = 36.dp,
                        iconSize = 28.dp,
                        iconTint = iconTint
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TikTokSansFontFamily),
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
                                        fontFamily = TikTokSansFontFamily,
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
                                        fontFamily = TikTokSansFontFamily,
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
                color = colors.card,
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
                            fontFamily = TikTokSansFontFamily,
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
                            fontFamily = TikTokSansFontFamily,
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
                                        fontFamily = TikTokSansFontFamily,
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
                                        fontFamily = TikTokSansFontFamily,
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
                            fontFamily = TikTokSansFontFamily,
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
                            fontFamily = TikTokSansFontFamily,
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

/**
 * Modern Material 3 stacked filled input box with top label, optional leading prefix / trailing suffix.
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
    formatThousands: Boolean = (keyboardType == KeyboardType.Decimal && !leadingPrefix.isNullOrEmpty()),
    cursorColor: Color = ShiftlyColors.current.azureAccent,
    containerColor: Color = ShiftlyColors.current.inputSurface,
    focusRequester: FocusRequester? = null,
    showBorder: Boolean = true
) {
    val colors = ShiftlyColors.current
    val baseStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = TikTokSansFontFamily,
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
    val prefixSpacing = if (formatThousands) 0.dp else 4.dp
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
                fontFamily = TikTokSansFontFamily
            ),
            color = colors.textSecondary
        )
        Surface(
            shape = ControlBoxShape,
            color = containerColor,
            border = if (showBorder) BorderStroke(1.dp, colors.inputBorder) else null,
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingPrefix != null) {
                    Text(
                        text = leadingPrefix.trim(),
                        style = resolvedStyle.copy(
                            fontWeight = FontWeight.SemiBold,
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
                    Spacer(modifier = Modifier.width(6.dp))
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
 * Uniform Material 3 Selection Box with top label, selected value on the left, and trailing chevron.
 */
@Composable
fun ShiftlyFormSelectorField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelColor: Color = ShiftlyColors.current.textSecondary,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color = ShiftlyColors.current.azureInk,
    trailingIcon: ImageVector = Icons.Outlined.ChevronRight,
    trailingIconTint: Color = ShiftlyColors.current.textSecondary,
    showTrailingIcon: Boolean = true,
    isTabular: Boolean = false,
    containerColor: Color = ShiftlyColors.current.inputSurface,
    horizontalPadding: Dp = 16.dp,
    iconSpacing: Dp = 10.dp,
    valueFontSize: TextUnit = 16.sp,
    showBorder: Boolean = true
) {
    val colors = ShiftlyColors.current
    val valueStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = TikTokSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = valueFontSize,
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
                fontFamily = TikTokSansFontFamily
            ),
            color = labelColor
        )
        Surface(
            shape = ControlBoxShape,
            color = containerColor,
            border = if (showBorder) BorderStroke(1.dp, colors.inputBorder) else null,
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
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Clean Material 3 `ModalBottomSheet` option picker with >= 48.dp row height and active checkmark.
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
    optionIcon: ((T) -> ImageVector?)? = null,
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
                options.forEach { option ->
                    val isSelected = equalsPredicate(option, selectedOption)
                    val icon = optionIcon?.invoke(option)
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
                            if (icon != null) {
                                ShiftlyAnimatedIcon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) colors.azureAccent else colors.textPrimary,
                                    animateOnMount = false,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = optionLabel(option),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 15.sp
                                    ),
                                    color = if (isSelected) colors.azureAccent else colors.textPrimary
                                )
                                if (!subtitle.isNullOrBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = TikTokSansFontFamily,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                        if (isSelected) {
                            ShiftlyAnimatedIcon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Selected",
                                tint = colors.azureAccent,
                                animateOnMount = false,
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

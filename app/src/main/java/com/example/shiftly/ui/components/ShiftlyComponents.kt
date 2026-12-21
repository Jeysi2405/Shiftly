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

private val ControlBoxShape = ShiftlyShapes.Control
private val PrimaryButtonShape = ShiftlyShapes.Button
private val DialogCardShape = ShiftlyShapes.Dialog
private val SheetHorizontalPadding = ShiftlySpacing.SheetHorizontal
private val SheetTopPadding = ShiftlySpacing.SheetTop
private val SheetBottomPadding = ShiftlySpacing.SheetBottom
private val SheetFieldSpacing = ShiftlySpacing.FieldGap
private val SheetFieldLabelSpacing = ShiftlySpacing.LabelGap
private val SheetInputHeight = ShiftlySpacing.InputHeight
private val SheetButtonHeight = ShiftlySpacing.ButtonHeight

enum class ShiftlyOutlineVariant {
    CARD,
    INPUT,
    SHEET
}

/**
 * Ultra-subtle Apple/Linear-style hairline rim with a delicate top-edge light catch
 * and continuous soft border around all four edges (zero top wash or disappearing bottom edge).
 */
@Composable
fun Modifier.shiftlyCardDepthOutline(
    shape: Shape = ShiftlyShapes.Card,
    variant: ShiftlyOutlineVariant = ShiftlyOutlineVariant.CARD
): Modifier {
    val colors = ShiftlyColors.current
    val strokeWidth = when (variant) {
        ShiftlyOutlineVariant.CARD, ShiftlyOutlineVariant.SHEET -> 0.75.dp
        ShiftlyOutlineVariant.INPUT -> 0.6.dp
    }
    val borderBrush = if (colors.isDark) {
        when (variant) {
            ShiftlyOutlineVariant.CARD, ShiftlyOutlineVariant.SHEET -> Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = 0.14f),
                0.25f to Color.White.copy(alpha = 0.08f),
                1.0f to Color.White.copy(alpha = 0.06f)
            )
            ShiftlyOutlineVariant.INPUT -> Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = 0.10f),
                0.30f to Color.White.copy(alpha = 0.06f),
                1.0f to Color.White.copy(alpha = 0.045f)
            )
        }
    } else {
        when (variant) {
            ShiftlyOutlineVariant.CARD, ShiftlyOutlineVariant.SHEET -> Brush.verticalGradient(
                0.0f to Color(0xFF1A2233).copy(alpha = 0.07f),
                1.0f to Color(0xFF1A2233).copy(alpha = 0.13f)
            )
            ShiftlyOutlineVariant.INPUT -> Brush.verticalGradient(
                0.0f to Color(0xFF1A2233).copy(alpha = 0.06f),
                1.0f to Color(0xFF1A2233).copy(alpha = 0.10f)
            )
        }
    }
    return this.border(width = strokeWidth, brush = borderBrush, shape = shape)
}

/**
 * Canonical Shiftly card surface with top-lit 3D glass bevel depth outline and light-mode elevation.
 */
@Composable
fun Modifier.shiftlyCard(
    shape: Shape = ShiftlyShapes.Card,
    containerColor: Color = ShiftlyColors.current.card,
    lightElevation: Dp = 3.dp
): Modifier {
    return this
        .shiftlyLightCardElevation(shape = shape, elevation = lightElevation)
        .clip(shape)
        .background(containerColor, shape)
        .shiftlyCardDepthOutline(shape = shape)
}

/**
 * Canonical section heading label used above grouped cards and lists across all screens.
 */
@Composable
fun ShiftlySectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 17.sp,
    color: Color = ShiftlyColors.current.iconNeutral
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = GoogleSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            lineHeight = (fontSize.value + 5f).sp
        ),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .padding(horizontal = 4.dp)
            .semantics { heading() }
    )
}

/**
 * Canonical pinned top header for main bottom-nav tab screens (30sp bold title + smooth scroll fade).
 */
@Composable
fun ShiftlyTabScreenHeader(
    title: String,
    showTopFade: Boolean,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val topFadeAlpha by animateFloatAsState(
        targetValue = if (showTopFade) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "tabTopFadeAlpha"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background)
                .statusBarsPadding()
                .padding(horizontal = ShiftlySpacing.ScreenHorizontal, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    content = trailing
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .graphicsLayer { alpha = topFadeAlpha }
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            colors.background,
                            colors.background.copy(alpha = 0.7f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Canonical 48dp touch-target pill button for sub-screen top bar trailing actions (+ New, year picker, etc.).
 */
@Composable
fun ShiftlyTopBarActionPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    isAccent: Boolean = true
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val containerColor = if (isAccent) colors.navActivePillFill else colors.inputSurface
    val contentColor = if (isAccent) colors.azureAccent else colors.textPrimary
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .background(containerColor, CircleShape)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (leadingIcon != null) {
            ShiftlyAnimatedIcon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = colors.iconNeutral,
                animateOnMount = true,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ).tabular(),
            color = contentColor,
            maxLines = 1
        )
        if (trailingIcon != null) {
            ShiftlyAnimatedIcon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = colors.iconNeutral,
                animateOnMount = true,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Canonical Shiftly modal bottom sheet wrapper used across the entire app:
 * 24dp top corners, theme sheetSurface, centered 36x4dp drag pill, spring entrance,
 * uniform horizontal/top/bottom padding, and keyboard/navigation-bar insets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyModalBottomSheet(
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    scrollable: Boolean = true,
    horizontalPadding: Dp = ShiftlySpacing.SheetHorizontal,
    topPadding: Dp = ShiftlySpacing.SheetTop,
    bottomPadding: Dp = ShiftlySpacing.SheetBottom,
    verticalSpacing: Dp = ShiftlySpacing.FieldGap,
    showDragHandle: Boolean = true,
    dragHandleAlpha: Float = 1f,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = ShiftlyShapes.Sheet
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = ShiftlyShapes.Sheet)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(horizontal = horizontalPadding)
                    .padding(top = topPadding, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(verticalSpacing)
            ) {
                if (showDragHandle) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = dragHandleAlpha },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(colors.dragHandle)
                        )
                    }
                }
                content()
            }
        }
    }
}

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
 * Crisp spring entrance modifier for modal bottom sheet content, bypassed when Reduce Motion is enabled.
 */
@Composable
fun Modifier.shiftlySheetEntrance(): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val density = LocalDensity.current
    val initialOffsetPx = remember(density) { with(density) { 28.dp.toPx() } }
    val offsetY = remember { Animatable(if (reduceMotion) 0f else initialOffsetPx) }
    val scale = remember { Animatable(if (reduceMotion) 1f else ShiftlyMotion.SHEET_ENTER_SCALE) }
    val alpha = remember { Animatable(if (reduceMotion) 1f else 0.82f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            offsetY.snapTo(0f)
            scale.snapTo(1f)
            alpha.snapTo(1f)
        } else {
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 580f)
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 600f)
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
        scaleX = scale.value
        scaleY = scale.value
        this.alpha = alpha.value
    }
}

/**
 * Crisp spring pop-in modifier for dialogs, menus, and popups, bypassed when Reduce Motion is enabled.
 */
@Composable
fun Modifier.shiftlyDialogEntrance(): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val density = LocalDensity.current
    val initialOffsetPx = remember(density) { with(density) { 10.dp.toPx() } }
    val offsetY = remember { Animatable(if (reduceMotion) 0f else initialOffsetPx) }
    val scale = remember { Animatable(if (reduceMotion) 1f else ShiftlyMotion.DIALOG_ENTER_SCALE) }
    val alpha = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            offsetY.snapTo(0f)
            scale.snapTo(1f)
            alpha.snapTo(1f)
        } else {
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 620f)
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 620f)
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = ShiftlyMotion.DIALOG_ENTER_ALPHA_MS, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    return this.graphicsLayer {
        translationY = offsetY.value
        scaleX = scale.value
        scaleY = scale.value
        this.alpha = alpha.value
    }
}

/**
 * Subtle crisp entrance modifier for full-screen dialog routes (Legal, Changelog), bypassed when Reduce Motion is enabled.
 */
@Composable
fun Modifier.shiftlyScreenEntrance(): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val density = LocalDensity.current
    val initialOffsetPx = remember(density) { with(density) { 14.dp.toPx() } }
    val offsetY = remember { Animatable(if (reduceMotion) 0f else initialOffsetPx) }
    val scale = remember { Animatable(if (reduceMotion) 1f else ShiftlyMotion.SCREEN_ENTER_SCALE) }
    val alpha = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            offsetY.snapTo(0f)
            scale.snapTo(1f)
            alpha.snapTo(1f)
        } else {
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 560f)
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = ShiftlyMotion.SCREEN_ENTER_MS, easing = FastOutSlowInEasing)
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = ShiftlyMotion.SCREEN_ENTER_MS, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    return this.graphicsLayer {
        translationY = offsetY.value
        scaleX = scale.value
        scaleY = scale.value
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
                fontFamily = GoogleSansFontFamily,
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
    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        ShiftlySheetHeader(
            title = title,
            trailingContent = trailingContent
        )
        content()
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
                        fontFamily = GoogleSansFontFamily,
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
            color = if (actionEnabled) actionContainerColor else colors.inputSurface,
            shadowElevation = 0.dp,
            modifier = Modifier
                .weight(1f)
                .height(SheetButtonHeight)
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
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = if (actionEnabled) colors.onAccent else colors.disabledContent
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
    val haptics = rememberShiftlyHaptics()
    IconButton(
        onClick = {
            haptics.lightTick()
            onClick()
        },
        modifier = modifier.size(48.dp)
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
                    fontFamily = GoogleSansFontFamily,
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
                color = colors.sheetSurface,
                shadowElevation = if (colors.isDark) 0.dp else 8.dp,
                modifier = Modifier
                    .widthIn(max = maxWidth)
                    .fillMaxWidth()
                    .shiftlyDialogEntrance()
                    .clip(DialogCardShape)
                    .shiftlyCardDepthOutline(DialogCardShape, ShiftlyOutlineVariant.CARD)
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

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        // Title + optional extras + single subtle top-right 48.dp close button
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
                        imageVector = PhosphorIcons.Close,
                        contentDescription = "Close",
                        tint = colors.iconNeutral,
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
            shape = PrimaryButtonShape,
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
                .height(SheetButtonHeight)
        ) {
            Text(
                text = confirmLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
        }
    }
}

private enum class DatePickerViewMode {
    CALENDAR,
    YEAR,
    MONTH
}

private enum class MonthYearStep {
    YEAR,
    MONTH
}

/**
 * Unified OLED bottom-sheet date picker shared across all screens and sheets.
 * Displays the current month & year calendar; tapping the month/year header smoothly fades
 * through Year -> Month -> Calendar.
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
    val reduceMotion = rememberReduceMotionEnabled()
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { LocalDate.now() }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var displayedMonth by remember(initialDate) { mutableStateOf(YearMonth.from(initialDate)) }
    var pickerMode by remember { mutableStateOf(DatePickerViewMode.CALENDAR) }
    var pendingYear by remember(initialDate) { mutableIntStateOf(initialDate.year) }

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
    val months = remember { (1..12).toList() }

    ShiftlyPickerBottomSheetShell(
        title = title ?: "Select date",
        onDismiss = onDismiss,
        onConfirm = { onConfirm(selectedDate) }
    ) {
        // Month & year switcher + 48.dp arrows
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val headerText = when (pickerMode) {
                DatePickerViewMode.CALENDAR -> monthYearLabel
                DatePickerViewMode.YEAR -> "Select year"
                DatePickerViewMode.MONTH -> pendingYear.toString()
            }
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shiftlyPressClickable(role = Role.Button) {
                        haptics.lightTick()
                        pickerMode = when (pickerMode) {
                            DatePickerViewMode.CALENDAR -> {
                                pendingYear = displayedMonth.year
                                DatePickerViewMode.YEAR
                            }
                            DatePickerViewMode.YEAR -> DatePickerViewMode.CALENDAR
                            DatePickerViewMode.MONTH -> DatePickerViewMode.YEAR
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = headerText,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ).tabular(),
                    color = colors.textPrimary
                )
                Icon(
                    imageVector = PhosphorIcons.ArrowDown,
                    contentDescription = "Change year or month",
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (pickerMode == DatePickerViewMode.CALENDAR) {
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
                            imageVector = PhosphorIcons.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = colors.iconNeutral,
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
                            imageVector = PhosphorIcons.ChevronRight,
                            contentDescription = "Next month",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        AnimatedContent(
            targetState = pickerMode,
            transitionSpec = {
                val enterMs = if (reduceMotion) 0 else 150
                val exitMs = if (reduceMotion) 0 else 120
                fadeIn(animationSpec = tween(durationMillis = enterMs)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = exitMs))
            },
            label = "datePickerModeFade"
        ) { mode ->
            when (mode) {
                DatePickerViewMode.YEAR -> {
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
                                    val isSelectedYear = year == pendingYear
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(ControlBoxShape)
                                            .background(
                                                color = if (isSelectedYear) colors.azurePrimary else colors.inputSurface,
                                                shape = ControlBoxShape
                                            )
                                            .shiftlyPressClickable(role = Role.Button) {
                                                haptics.lightTick()
                                                pendingYear = year
                                                pickerMode = DatePickerViewMode.MONTH
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = year.toString(),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = GoogleSansFontFamily,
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
                }

                DatePickerViewMode.MONTH -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        months.chunked(3).forEach { rowMonths ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowMonths.forEach { monthNum ->
                                    val isSelectedMonth = pendingYear == displayedMonth.year && monthNum == displayedMonth.monthValue
                                    val label = remember(monthNum, locale) {
                                        Month.of(monthNum).getDisplayName(TimeTextStyle.SHORT, locale)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(ControlBoxShape)
                                            .background(
                                                color = if (isSelectedMonth) colors.azurePrimary else colors.inputSurface,
                                                shape = ControlBoxShape
                                            )
                                            .shiftlyPressClickable(role = Role.Button) {
                                                haptics.lightTick()
                                                displayedMonth = YearMonth.of(pendingYear, monthNum)
                                                pickerMode = DatePickerViewMode.CALENDAR
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelectedMonth) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = if (isSelectedMonth) colors.onAccent else colors.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                DatePickerViewMode.CALENDAR -> {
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
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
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
                                                    .clip(ControlBoxShape)
                                                    .background(
                                                        color = when {
                                                            isSelected -> colors.azurePrimary
                                                            isToday -> colors.azureAccent.copy(alpha = 0.14f)
                                                            else -> Color.Transparent
                                                        },
                                                        shape = ControlBoxShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = GoogleSansFontFamily,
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
                            fontFamily = GoogleSansFontFamily,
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
                    imageVector = if (useKeyboardInput) PhosphorIcons.Schedule else PhosphorIcons.Keyboard,
                    contentDescription = if (useKeyboardInput) "Switch to clock" else "Type time",
                    tint = colors.iconNeutral,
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
                    fontFamily = GoogleSansFontFamily,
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

            // Balanced AM / PM toggle matching shared corner radius
            Column(
                modifier = Modifier
                    .clip(ControlBoxShape)
                    .background(colors.inputSurface, ControlBoxShape)
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf("AM" to false, "PM" to true).forEach { (periodLabel, targetPm) ->
                    val selectedPeriod = isPm == targetPm
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                color = if (selectedPeriod) colors.azurePrimary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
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
                                fontFamily = GoogleSansFontFamily,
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
                    fontFamily = GoogleSansFontFamily,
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

/**
 * Two-step sliding manual time range picker:
 * Step 1 prompts Start time with a single "Next" button;
 * slides horizontally to Step 2 (End time) with a single "Done" button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyManualTimeRangeDialog(
    initialStartHour: Int,
    initialStartMinute: Int,
    initialEndHour: Int,
    initialEndMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()

    var isEndStep by remember { mutableStateOf(false) }
    var startHour by remember(initialStartHour) { mutableIntStateOf(initialStartHour.coerceIn(0, 23)) }
    var startMinute by remember(initialStartMinute) { mutableIntStateOf(initialStartMinute.coerceIn(0, 59)) }
    var endHour by remember(initialEndHour) { mutableIntStateOf(initialEndHour.coerceIn(0, 23)) }
    var endMinute by remember(initialEndMinute) { mutableIntStateOf(initialEndMinute.coerceIn(0, 59)) }
    var editingHour by remember(isEndStep) { mutableStateOf(true) }
    var useKeyboardInput by remember { mutableStateOf(false) }

    val activeHour24 = if (isEndStep) endHour else startHour
    val activeMinute = if (isEndStep) endMinute else startMinute
    val isPm = activeHour24 >= 12
    val activeHour12 = when {
        activeHour24 % 12 == 0 -> 12
        else -> activeHour24 % 12
    }

    var hourInputText by remember(isEndStep) { mutableStateOf(activeHour12.toString().padStart(2, '0')) }
    var minuteInputText by remember(isEndStep) { mutableStateOf(activeMinute.toString().padStart(2, '0')) }

    fun setActiveTime(newHour24: Int, newMinute: Int) {
        val clampedH = newHour24.coerceIn(0, 23)
        val clampedM = newMinute.coerceIn(0, 59)
        if (isEndStep) {
            endHour = clampedH
            endMinute = clampedM
        } else {
            startHour = clampedH
            startMinute = clampedM
        }
        val h12 = if (clampedH % 12 == 0) 12 else clampedH % 12
        hourInputText = h12.toString().padStart(2, '0')
        minuteInputText = clampedM.toString().padStart(2, '0')
    }

    fun toHour24(h12: Int, pm: Boolean): Int {
        val clamped = h12.coerceIn(1, 12)
        return when {
            pm && clamped == 12 -> 12
            pm -> clamped + 12
            !pm && clamped == 12 -> 0
            else -> clamped
        }
    }

    fun commitKeyboardIfNeeded() {
        if (useKeyboardInput) {
            val parsedH = hourInputText.toIntOrNull()?.coerceIn(1, 12) ?: activeHour12
            val parsedM = minuteInputText.toIntOrNull()?.coerceIn(0, 59) ?: activeMinute
            setActiveTime(toHour24(parsedH, isPm), parsedM)
        }
    }

    val hourFocusRequester = remember { FocusRequester() }
    LaunchedEffect(useKeyboardInput, isEndStep) {
        if (useKeyboardInput) {
            val h12 = if (activeHour24 % 12 == 0) 12 else activeHour24 % 12
            hourInputText = h12.toString().padStart(2, '0')
            minuteInputText = activeMinute.toString().padStart(2, '0')
            runCatching { hourFocusRequester.requestFocus() }
        }
    }

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        // Header with back arrow on End time + keyboard toggle + close
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (isEndStep) {
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            commitKeyboardIfNeeded()
                            isEndStep = false
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.ChevronLeft,
                            contentDescription = "Back to start time",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = if (isEndStep) "End time" else "Start time",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 26.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = {
                        haptics.lightTick()
                        useKeyboardInput = !useKeyboardInput
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (useKeyboardInput) PhosphorIcons.Schedule else PhosphorIcons.Keyboard,
                        contentDescription = if (useKeyboardInput) "Switch to clock" else "Type time",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(21.dp)
                    )
                }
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
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Slide horizontally between Start time and End time
        AnimatedContent(
            targetState = isEndStep,
            transitionSpec = {
                val dur = if (reduceMotion) 0 else 220
                if (targetState) {
                    (slideInHorizontally(animationSpec = tween(dur)) { it / 2 } + fadeIn(tween(dur)))
                        .togetherWith(slideOutHorizontally(animationSpec = tween(dur)) { -it / 2 } + fadeOut(tween(dur / 2)))
                } else {
                    (slideInHorizontally(animationSpec = tween(dur)) { -it / 2 } + fadeIn(tween(dur)))
                        .togetherWith(slideOutHorizontally(animationSpec = tween(dur)) { it / 2 } + fadeOut(tween(dur / 2)))
                }
            },
            label = "manualTimeRangeSlide"
        ) { endStep ->
            val stepH24 = if (endStep) endHour else startHour
            val stepMin = if (endStep) endMinute else startMinute
            val stepPm = stepH24 >= 12
            val stepH12 = if (stepH24 % 12 == 0) 12 else stepH24 % 12

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeValueBlock(
                        text = if (useKeyboardInput) hourInputText else stepH12.toString().padStart(2, '0'),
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
                                setActiveTime(toHour24(num, stepPm), stepMin)
                            }
                        }
                    )

                    Text(
                        text = ":",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        ).tabular(),
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    TimeValueBlock(
                        text = if (useKeyboardInput) minuteInputText else stepMin.toString().padStart(2, '0'),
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
                                setActiveTime(stepH24, num)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier
                            .clip(ControlBoxShape)
                            .background(colors.inputSurface, ControlBoxShape)
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf("AM" to false, "PM" to true).forEach { (periodLabel, targetPm) ->
                            val selectedPeriod = stepPm == targetPm
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        color = if (selectedPeriod) colors.azurePrimary else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .shiftlyPressClickable(role = Role.RadioButton) {
                                        if (targetPm != stepPm) {
                                            haptics.lightTick()
                                            val updatedH = if (targetPm) (stepH24 + 12).coerceAtMost(23) else (stepH24 - 12).coerceAtLeast(0)
                                            setActiveTime(updatedH, stepMin)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .semantics { selected = selectedPeriod },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = periodLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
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
                            fontFamily = GoogleSansFontFamily,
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
                            value = if (editingHour) stepH12 else stepMin,
                            isHourMode = editingHour,
                            onValueChange = { newVal ->
                                if (editingHour) {
                                    if (newVal != stepH12) {
                                        haptics.lightTick()
                                        setActiveTime(toHour24(newVal, stepPm), stepMin)
                                    }
                                } else {
                                    if (newVal != stepMin) {
                                        haptics.lightTick()
                                        setActiveTime(stepH24, newVal)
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

        // Single bottom button: "Next" on Start time, "Done" on End time
        Button(
            onClick = {
                haptics.lightTick()
                commitKeyboardIfNeeded()
                if (!isEndStep) {
                    isEndStep = true
                } else {
                    onConfirm(startHour, startMinute, endHour, endMinute)
                }
            },
            shape = PrimaryButtonShape,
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
                .height(SheetButtonHeight)
        ) {
            Text(
                text = if (isEndStep) "Done" else "Next",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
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
    val bgColor = if (isActive) colors.azurePrimary else colors.inputSurface
    val contentColor = if (isActive) colors.onAccent else colors.textPrimary

    Box(
        modifier = Modifier
            .size(width = 86.dp, height = 74.dp)
            .clip(ControlBoxShape)
            .background(bgColor, ControlBoxShape)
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
                    fontFamily = GoogleSansFontFamily,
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
                    fontFamily = GoogleSansFontFamily,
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
                        fontFamily = GoogleSansFontFamily,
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
 * Elevated OLED dark container with neutral graphite surface and subtle Light-mode elevation.
 */
@Composable
fun ShiftlyGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    showBorder: Boolean = false,
    containerColor: Color = ShiftlyColors.current.card,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shiftlyLightCardElevation(
                shape = shape,
                elevation = if (containerColor == colors.card) 2.dp else 0.dp
            )
            .clip(shape)
            .background(containerColor)
            .then(
                if (showBorder) {
                    Modifier.border(width = 1.dp, color = colors.hairlineRim, shape = shape)
                } else if (containerColor == colors.card) {
                    Modifier.shiftlyCardDepthOutline(shape = shape, variant = ShiftlyOutlineVariant.CARD)
                } else if (containerColor == colors.inputSurface) {
                    Modifier.shiftlyCardDepthOutline(shape = shape, variant = ShiftlyOutlineVariant.INPUT)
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
            tint = ShiftlyColors.current.iconNeutral,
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
    val containerColor = if (enabled) colors.azureAccent.copy(alpha = 0.14f) else colors.inputSurface
    TextButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        colors = ButtonDefaults.textButtonColors(
            containerColor = containerColor,
            contentColor = if (enabled) colors.azureAccent else colors.disabledContent
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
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
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = if (enabled) colors.azureAccent else colors.disabledContent
        )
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
                    imageVector = PhosphorIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.iconNeutral,
                    triggerKey = backTapCount,
                    animateOnMount = true,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold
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
            title = "Select year",
            options = yearOptions,
            selectedOption = selectedMonth.year,
            optionLabel = { it.toString() },
            onSelect = {
                onSelectYear(it)
                showYearPicker = false
            },
            onDismiss = { showYearPicker = false }
        )
    }
}

/**
 * Compact 3x4 zero-scroll Month picker bottom sheet (Jan–Dec) with optional year switcher.
 */
/**
 * Two-step Year -> Month picker sheet with mini fade-in/out transition.
 * Used by single calendar-icon month/year triggers on Expenses and Split Bill.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyMonthYearPickerSheet(
    selectedMonth: YearMonth,
    availableYears: List<Int>,
    onSelectMonthYear: (year: Int, monthValue: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val locale = LocalConfiguration.current.locales[0]
    val months = remember { (1..12).toList() }
    val yearOptions = remember(availableYears, selectedMonth) {
        val currentYear = LocalDate.now().year
        (availableYears + selectedMonth.year + (currentYear - 4..currentYear + 2)).distinct().sortedDescending()
    }

    var step by remember { mutableStateOf(MonthYearStep.YEAR) }
    var pickedYear by remember(selectedMonth) { mutableIntStateOf(selectedMonth.year) }

    ShiftlyModalBottomSheet(onDismiss = onDismiss) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (step == MonthYearStep.MONTH) {
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    step = MonthYearStep.YEAR
                                }
                                .padding(vertical = 4.dp)
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (step == MonthYearStep.MONTH) {
                    Icon(
                        imageVector = PhosphorIcons.ChevronLeft,
                        contentDescription = "Back to year",
                        tint = colors.iconNeutral,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = if (step == MonthYearStep.YEAR) "Select year" else "Select month · $pickedYear",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ).tabular(),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }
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
                    tint = colors.iconNeutral,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val enterMs = if (reduceMotion) 0 else 150
                val exitMs = if (reduceMotion) 0 else 120
                fadeIn(animationSpec = tween(durationMillis = enterMs)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = exitMs))
            },
            label = "monthYearStepFade"
        ) { activeStep ->
            when (activeStep) {
                MonthYearStep.YEAR -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 264.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        yearOptions.chunked(3).forEach { rowYears ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowYears.forEach { yr ->
                                    val isSelectedYear = yr == pickedYear
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(ControlBoxShape)
                                            .background(
                                                color = if (isSelectedYear) colors.azurePrimary else colors.inputSurface,
                                                shape = ControlBoxShape
                                            )
                                            .shiftlyPressClickable(role = Role.RadioButton) {
                                                haptics.lightTick()
                                                pickedYear = yr
                                                step = MonthYearStep.MONTH
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = yr.toString(),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelectedYear) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 14.sp
                                            ).tabular(),
                                            color = if (isSelectedYear) colors.onAccent else colors.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                                repeat(3 - rowYears.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                MonthYearStep.MONTH -> {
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
                                    val isSelected = pickedYear == selectedMonth.year && monthNum == selectedMonth.monthValue
                                    val label = remember(monthNum, locale) {
                                        Month.of(monthNum).getDisplayName(TimeTextStyle.SHORT, locale)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(ControlBoxShape)
                                            .background(
                                                color = if (isSelected) colors.azurePrimary else colors.inputSurface,
                                                shape = ControlBoxShape
                                            )
                                            .shiftlyPressClickable(role = Role.RadioButton) {
                                                haptics.lightTick()
                                                onSelectMonthYear(pickedYear, monthNum)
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
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = if (isSelected) colors.onAccent else colors.textPrimary,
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
}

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
                    .padding(horizontal = SheetHorizontalPadding)
                    .padding(top = SheetTopPadding, bottom = SheetBottomPadding),
                verticalArrangement = Arrangement.spacedBy(SheetFieldSpacing)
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
                        text = if (selectedYear != null) "Select month & year" else "Month",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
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
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        },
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
                                    .heightIn(min = 48.dp)
                                    .clip(ControlBoxShape)
                                    .background(
                                        color = if (isSelectedYear) colors.azurePrimary else colors.inputSurface,
                                        shape = ControlBoxShape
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
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = if (isSelectedYear) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = if (isSelectedYear) colors.onAccent else colors.textPrimary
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
                                            color = if (isSelected) colors.azurePrimary else colors.inputSurface,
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
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp
                                        ),
                                        color = if (isSelected) colors.onAccent else colors.textPrimary,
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
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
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
                    fontFamily = GoogleSansFontFamily,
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
                imageVector = PhosphorIcons.ArrowDown,
                contentDescription = null,
                tint = colors.iconNeutral,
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
    val titleColor = colors.iconNeutral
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
                        fontFamily = GoogleSansFontFamily,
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
                            fontFamily = GoogleSansFontFamily,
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
    imageVector: ImageVector = PhosphorIcons.Delete,
    iconBgColor: Color = ShiftlyColors.current.coralBright,
    iconTint: Color = iconBgColor,
    noLabel: String = "No",
    yesLabel: String = "Yes",
    isDestructive: Boolean = true,
    confirmButtonColor: Color = if (isDestructive) ShiftlyColors.current.coralBright else ShiftlyColors.current.azurePrimary,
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
                color = colors.sheetSurface,
                shadowElevation = if (colors.isDark) 0.dp else 8.dp,
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .shiftlyDialogEntrance()
                    .clip(DialogCardShape)
                    .shiftlyCardDepthOutline(DialogCardShape, ShiftlyOutlineVariant.CARD)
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
                        .padding(top = 20.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                    ShiftlyIosIconTile(
                        imageVector = imageVector,
                        backgroundColor = iconBgColor,
                        size = 36.dp,
                        iconSize = 28.dp,
                        iconTint = iconTint,
                        animateOnMount = true
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = GoogleSansFontFamily),
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    ShiftlySheetBottomButtons(
                        onCancel = onDismiss,
                        onAction = onConfirm,
                        cancelLabel = noLabel,
                        actionLabel = yesLabel,
                        actionContainerColor = confirmButtonColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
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
                color = colors.sheetSurface,
                shadowElevation = if (colors.isDark) 0.dp else 8.dp,
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .shiftlyDialogEntrance()
                    .clip(DialogCardShape)
                    .shiftlyCardDepthOutline(DialogCardShape, ShiftlyOutlineVariant.CARD)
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
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily
                        ),
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    ShiftlySheetBottomButtons(
                        onCancel = onDismiss,
                        onAction = onConfirm,
                        cancelLabel = "Cancel",
                        actionLabel = confirmLabel,
                        actionContainerColor = confirmButtonColor,
                        modifier = Modifier.padding(top = 6.dp)
                    )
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
    labelColor: Color = ShiftlyColors.current.textSecondary,
    labelFontSize: TextUnit = 13.sp,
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
    val prefixSpacing = if (formatThousands || leadingPrefix?.trim()?.length == 1) 0.dp else 4.dp
    val visualTransformation = if (formatThousands) {
        ShiftlyThousandsVisualTransformation
    } else {
        VisualTransformation.None
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SheetFieldLabelSpacing)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelFontSize,
                lineHeight = (labelFontSize.value + 5f).sp
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Surface(
            shape = ControlBoxShape,
            color = containerColor,
            border = if (showBorder) BorderStroke(1.dp, colors.inputBorder) else null,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SheetInputHeight)
                .clip(ControlBoxShape)
                .then(
                    if (!showBorder) {
                        Modifier.shiftlyCardDepthOutline(ControlBoxShape, ShiftlyOutlineVariant.INPUT)
                    } else {
                        Modifier
                    }
                )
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
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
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
    labelFontSize: TextUnit = 13.sp,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color = ShiftlyColors.current.iconNeutral,
    trailingIcon: ImageVector = PhosphorIcons.ChevronRight,
    trailingIconTint: Color = ShiftlyColors.current.iconNeutral,
    showTrailingIcon: Boolean = true,
    isTabular: Boolean = false,
    containerColor: Color = ShiftlyColors.current.inputSurface,
    horizontalPadding: Dp = 14.dp,
    iconSpacing: Dp = 8.dp,
    valueFontSize: TextUnit = 15.sp,
    showBorder: Boolean = false
) {
    val colors = ShiftlyColors.current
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
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelFontSize,
                lineHeight = (labelFontSize.value + 5f).sp
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Surface(
            shape = ControlBoxShape,
            color = containerColor,
            border = if (showBorder) BorderStroke(1.dp, colors.inputBorder) else null,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SheetInputHeight)
                .clip(ControlBoxShape)
                .then(
                    if (!showBorder) {
                        Modifier.shiftlyCardDepthOutline(ControlBoxShape, ShiftlyOutlineVariant.INPUT)
                    } else {
                        Modifier
                    }
                )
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
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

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
internal val ControlBoxShape = ShiftlyShapes.Control
internal val PrimaryButtonShape = ShiftlyShapes.Button
internal val DialogCardShape = ShiftlyShapes.Dialog
internal val SheetHorizontalPadding = ShiftlySpacing.SheetHorizontal
internal val SheetTopPadding = ShiftlySpacing.SheetTop
internal val SheetBottomPadding = ShiftlySpacing.SheetBottom
internal val SheetFieldSpacing = ShiftlySpacing.FieldGap
internal val SheetFieldLabelSpacing = ShiftlySpacing.LabelGap
internal val SheetInputHeight = ShiftlySpacing.InputHeight
internal val SheetButtonHeight = ShiftlySpacing.ButtonHeight

enum class ShiftlyOutlineVariant {
    CARD,
    INPUT,
    SHEET
}

/**
 * Clean thin outline applied consistently across cards, dialogs, and inputs.
 * In Light theme, cards use a delicate bottom-weighted gradient rim for subtle physical depth.
 */
@Composable
fun Modifier.shiftlyCardDepthOutline(
    shape: Shape = ShiftlyShapes.Card,
    variant: ShiftlyOutlineVariant = ShiftlyOutlineVariant.CARD
): Modifier {
    if (variant == ShiftlyOutlineVariant.SHEET) return this
    val colors = ShiftlyColors.current
    if (variant == ShiftlyOutlineVariant.CARD) {
        val rimBrush = remember(colors.isDark) {
            if (colors.isDark) {
                // Overhead specular highlight on top edge fading softly down the sides for dark-mode depth
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.09f),
                        Color.White.copy(alpha = 0.04f)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A2233).copy(alpha = 0.11f),
                        Color(0xFF1A2233).copy(alpha = 0.13f),
                        Color(0xFF1A2233).copy(alpha = 0.17f)
                    )
                )
            }
        }
        return this.border(width = 1.dp, brush = rimBrush, shape = shape)
    }
    if (colors.isDark && variant == ShiftlyOutlineVariant.INPUT) {
        val inputDepthBrush = remember {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.06f),
                    Color.White.copy(alpha = 0.11f)
                )
            )
        }
        return this.border(width = 1.dp, brush = inputDepthBrush, shape = shape)
    }
    return this.border(width = 1.dp, color = colors.inputOutline, shape = shape)
}

/**
 * Canonical Shiftly card surface with subtle elevation depth and bevel outline in both Light and Dark themes.
 */
@Composable
fun Modifier.shiftlyCard(
    shape: Shape = ShiftlyShapes.Card,
    containerColor: Color = ShiftlyColors.current.card,
    lightElevation: Dp = 7.dp
): Modifier {
    val colors = ShiftlyColors.current
    return this
        .shiftlyLightCardElevation(shape = shape, elevation = lightElevation)
        .clip(shape)
        .background(brush = colors.cardSurfaceBrush(containerColor), shape = shape)
        .shiftlyCardDepthOutline(shape = shape)
}

/**
 * Canonical section heading label used above grouped cards and lists across all screens.
 */
@Composable
fun ShiftlySectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 15.sp,
    color: Color = ShiftlyColors.current.textPrimary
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
 * Canonical pinned top header for main bottom-nav tab screens (24sp bold title + smooth scroll fade).
 */
@Composable
fun ShiftlyTabScreenHeader(
    title: String,
    showTopFade: Boolean,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val topFadeAlphaState = animateFloatAsState(
        targetValue = if (showTopFade) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = ShiftlyMotion.FluidEasing),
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
                style = MaterialTheme.typography.headlineMedium,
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
                .height(20.dp)
                .graphicsLayer { alpha = topFadeAlphaState.value }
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
    val containerColor = if (isAccent) colors.navActivePillFill else colors.card
    val contentColor = if (isAccent) colors.azureAccent else colors.textPrimary
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .background(containerColor, CircleShape)
            .then(
                if (isAccent) {
                    Modifier.border(
                        width = 1.dp,
                        color = colors.azureAccent.copy(alpha = if (colors.isDark) 0.28f else 0.20f),
                        shape = CircleShape
                    )
                } else {
                    Modifier.shiftlyCardDepthOutline(CircleShape, ShiftlyOutlineVariant.INPUT)
                }
            )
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
                tint = contentColor,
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
                tint = contentColor,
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
 * Zero-recomposition tactile spring press micro-interaction: deferred graphicsLayer state reads
 * with silky press-and-release physics, respecting system Reduce Motion settings.
 */
@Composable
fun Modifier.shiftlyPressEffect(
    interactionSource: InteractionSource,
    enabled: Boolean = true
): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (!reduceMotion && enabled && isPressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = ShiftlyMotion.tactilePressSpring(),
        label = "shiftlyPressScale"
    )
    val alphaState = animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.91f else 1f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else 130,
            easing = ShiftlyMotion.FluidEasing
        ),
        label = "shiftlyPressAlpha"
    )
    return this.graphicsLayer {
        val s = scaleState.value
        scaleX = s
        scaleY = s
        alpha = alphaState.value
    }
}

/**
 * Silky spring entrance modifier for modal bottom sheet content, bypassed when Reduce Motion is enabled.
 */
@Composable
fun Modifier.shiftlySheetEntrance(): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val density = LocalDensity.current
    val initialOffsetPx = remember(density) { with(density) { 14.dp.toPx() } }
    val offsetY = remember { Animatable(if (reduceMotion) 0f else initialOffsetPx) }
    val scale = remember { Animatable(if (reduceMotion) 1f else ShiftlyMotion.SHEET_ENTER_SCALE) }
    val alpha = remember { Animatable(if (reduceMotion) 1f else 0.90f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            offsetY.snapTo(0f)
            scale.snapTo(1f)
            alpha.snapTo(1f)
        } else {
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = ShiftlyMotion.silkySpatialSpring()
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = ShiftlyMotion.silkySpatialSpring()
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = ShiftlyMotion.SHEET_ENTER_ALPHA_MS,
                        easing = ShiftlyMotion.EmphasizedDecelerate
                    )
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
 * Silky spring pop-in modifier for dialogs, menus, and popups, bypassed when Reduce Motion is enabled.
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
                    animationSpec = ShiftlyMotion.silkySpatialSpring()
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = ShiftlyMotion.fluidSpring()
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = ShiftlyMotion.DIALOG_ENTER_ALPHA_MS,
                        easing = ShiftlyMotion.EmphasizedDecelerate
                    )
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
 * Silky entrance modifier for full-screen dialog routes (Legal, Changelog, Add Card), bypassed when Reduce Motion is enabled.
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
                    animationSpec = ShiftlyMotion.silkySpatialSpring()
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = ShiftlyMotion.silkySpatialSpring()
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = ShiftlyMotion.SCREEN_ENTER_MS,
                        easing = ShiftlyMotion.EmphasizedDecelerate
                    )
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
                shadowElevation = 0.dp,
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
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    showBorder: Boolean = false,
    containerColor: Color = ShiftlyColors.current.card,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val outlineVariant = if (containerColor == colors.inputSurface && colors.inputSurface != colors.card) {
        ShiftlyOutlineVariant.INPUT
    } else {
        ShiftlyOutlineVariant.CARD
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (outlineVariant == ShiftlyOutlineVariant.CARD) {
                    Modifier.shiftlyLightCardElevation(shape = shape)
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(brush = colors.cardSurfaceBrush(containerColor), shape = shape)
            .shiftlyCardDepthOutline(shape = shape, variant = outlineVariant)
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
    val colors = ShiftlyColors.current
    val clampedTarget = progress.coerceIn(0f, 1f)
    val reduceMotion = rememberReduceMotionEnabled()
    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = if (reduceMotion) {
            tween(0)
        } else {
            ShiftlyMotion.gentleFloatSpring()
        },
        label = "shiftlyProgress"
    )
    val useBrandGradient = color == colors.azureAccent || color == colors.azurePrimary
    if (useBrandGradient) {
        val barShape = RoundedCornerShape(50)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(barShape)
                .background(trackColor, barShape)
        ) {
            if (animatedProgress > 0.002f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(height)
                        .clip(barShape)
                        .background(brush = colors.accentHorizontalBrush(), shape = barShape)
                )
            }
        }
    } else {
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
                .clip(RoundedCornerShape(50))
        )
    }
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
                        .clip(RoundedCornerShape(16.dp))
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

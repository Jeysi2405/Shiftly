package com.example.shiftly.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlySpacing
import com.example.shiftly.ui.theme.rememberShiftlyHaptics

val ShiftlyFrostedSubTopBarHeight = 56.dp
val ShiftlyFrostedTabTopBarHeight = 60.dp
val ShiftlyFrostedFloatingBarBottomClearance = 124.dp
private val SUPPORTS_GPU_BLUR: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Stable
class ShiftlyFrostedBackdropState(
    val layer: GraphicsLayer
) {
    var originInWindow by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberShiftlyFrostedBackdropState(): ShiftlyFrostedBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { ShiftlyFrostedBackdropState(layer) }
}

/**
 * Records the wrapped scrollable screen content into [state] so frosted top/bottom bars
 * can sample and blur the exact pixels behind them in real time.
 */
fun Modifier.shiftlyFrostedBackdropSource(
    state: ShiftlyFrostedBackdropState,
    enabled: Boolean = true
): Modifier {
    if (!enabled || !SUPPORTS_GPU_BLUR) return this
    return this
        .onGloballyPositioned { coords ->
            val pos = coords.positionInWindow()
            val cur = state.originInWindow
            if (kotlin.math.abs(cur.x - pos.x) > 0.5f || kotlin.math.abs(cur.y - pos.y) > 0.5f) {
                state.originInWindow = pos
            }
        }
        .drawWithContent {
            state.layer.record {
                this@drawWithContent.drawContent()
            }
            drawLayer(state.layer)
        }
}

/**
 * Shared content-aware translucent glass container:
 * GPU backdrop blur (Android 12+) sampling exact live pixels behind the surface,
 * paired with a clean background-matched translucent tint (pure black in dark mode,
 * soft background tint in light mode) without milky white haze.
 */
@Composable
fun ShiftlyFrostedGlassSurface(
    backdropState: ShiftlyFrostedBackdropState?,
    modifier: Modifier = Modifier,
    frostProgress: Float = 1f,
    frostProgressProvider: (() -> Float)? = null,
    shape: Shape = RectangleShape,
    showTopHairline: Boolean = false,
    showBottomHairline: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    val isDark = colors.isDark
    val supportsBlur = SUPPORTS_GPU_BLUR
    val glassBase = colors.background
    var surfaceOrigin by remember { mutableStateOf(Offset.Zero) }
    val blurCache = remember { object { var lastQuantizedPx = -1; var effect: BlurEffect? = null } }
    val readFrost: () -> Float = frostProgressProvider ?: { frostProgress }

    Box(
        modifier = modifier
            .then(
                if (supportsBlur && backdropState != null) {
                    Modifier.onGloballyPositioned { coords ->
                        val pos = coords.positionInWindow()
                        if (kotlin.math.abs(surfaceOrigin.x - pos.x) > 0.5f || kotlin.math.abs(surfaceOrigin.y - pos.y) > 0.5f) {
                            surfaceOrigin = pos
                        }
                    }
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .clipToBounds()
    ) {
        if (supportsBlur && backdropState != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        val clamped = readFrost().coerceIn(0f, 1f)
                        val blurPx = (5.dp * clamped).toPx()
                        if (blurPx < 1f) {
                            renderEffect = null
                        } else {
                            val quantized = (blurPx * 2f).toInt()
                            val cached = if (blurCache.lastQuantizedPx == quantized && blurCache.effect != null) {
                                blurCache.effect
                            } else {
                                BlurEffect(blurPx, blurPx, TileMode.Clamp).also {
                                    blurCache.lastQuantizedPx = quantized
                                    blurCache.effect = it
                                }
                            }
                            renderEffect = cached
                        }
                    }
                    .drawWithContent {
                        val clamped = readFrost().coerceIn(0f, 1f)
                        if (clamped > 0.005f) {
                            val layerSize = backdropState.layer.size
                            if (layerSize.width > 0 && layerSize.height > 0) {
                                val dx = backdropState.originInWindow.x - surfaceOrigin.x
                                val dy = backdropState.originInWindow.y - surfaceOrigin.y
                                translate(left = dx, top = dy) {
                                    drawLayer(backdropState.layer)
                                }
                            }
                        }
                    }
            )
        }

        // Background-matched clear translucent tint (pure black over black, transparent when unscrolled)
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    val clamped = readFrost().coerceIn(0f, 1f)
                    if (clamped > 0.005f) {
                        val tintAlpha = if (supportsBlur) {
                            if (isDark) 0.24f * clamped else 0.28f * clamped
                        } else {
                            if (isDark) 0.78f * clamped else 0.80f * clamped
                        }
                        drawRect(color = glassBase.copy(alpha = tintAlpha))
                    }

                    if (showTopHairline || showBottomHairline) {
                        val hairlineHeight = 1.dp.toPx()
                        val hairlineAlpha = (if (isDark) 0.08f else 0.07f) * clamped
                        if (hairlineAlpha > 0.001f) {
                            val hairlineColor = if (isDark) PureWhite.copy(alpha = hairlineAlpha) else Color.Black.copy(alpha = hairlineAlpha)
                            if (showTopHairline) {
                                drawRect(
                                    color = hairlineColor,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, hairlineHeight)
                                )
                            }
                            if (showBottomHairline) {
                                drawRect(
                                    color = hairlineColor,
                                    topLeft = Offset(0f, (size.height - hairlineHeight).coerceAtLeast(0f)),
                                    size = Size(size.width, hairlineHeight)
                                )
                            }
                        }
                    }
                }
        )

        content()
    }
}

/**
 * Reusable frosted glass top bar for Tools sub-screens (matching the Work Shift frosted top bar).
 */
@Composable
fun ShiftlyFrostedSubScreenTopBar(
    title: String,
    backdropState: ShiftlyFrostedBackdropState,
    isScrolled: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val backInteraction = remember { MutableInteractionSource() }
    var backTapCount by remember { mutableIntStateOf(0) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val totalHeight = statusBarTop + ShiftlyFrostedSubTopBarHeight
    val frostProgressState = animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 140, easing = ShiftlyMotion.FluidEasing),
        label = "frostedSubTopBarProgress"
    )

    ShiftlyFrostedGlassSurface(
        backdropState = backdropState,
        frostProgressProvider = { frostProgressState.value },
        showBottomHairline = true,
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .height(ShiftlyFrostedSubTopBarHeight)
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    content = trailing
                )
            }
        }
    }
}

/**
 * Frosted glass pinned header for top-level tab screens (such as Tools).
 */
@Composable
fun ShiftlyFrostedTabScreenHeader(
    title: String,
    backdropState: ShiftlyFrostedBackdropState,
    isScrolled: Boolean,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val totalHeight = statusBarTop + ShiftlyFrostedTabTopBarHeight
    val frostProgressState = animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 140, easing = ShiftlyMotion.FluidEasing),
        label = "frostedTabTopBarProgress"
    )

    ShiftlyFrostedGlassSurface(
        backdropState = backdropState,
        frostProgressProvider = { frostProgressState.value },
        showBottomHairline = true,
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .height(ShiftlyFrostedTabTopBarHeight)
                .padding(horizontal = ShiftlySpacing.ScreenHorizontal),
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
    }
}

/**
 * Circular icon-only floating action button(s) for Tools screens.
 * Supports an optional secondary circular FAB stacked directly above the primary "+" FAB (e.g., Repeat on Work Shift).
 * Holding (long-pressing) either FAB displays a hover-style label pill beside it until released.
 */
@Composable
fun ShiftlyFrostedFloatingAddBar(
    label: String,
    onClick: () -> Unit,
    backdropState: ShiftlyFrostedBackdropState? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector = PhosphorIcons.Add,
    secondaryLabel: String? = null,
    secondaryIcon: ImageVector? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(end = 20.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (secondaryIcon != null && onSecondaryClick != null) {
            ShiftlyHoverLabelFab(
                icon = secondaryIcon,
                hoverLabel = secondaryLabel.orEmpty(),
                onClick = onSecondaryClick,
                size = 58.dp,
                iconSize = 24.dp,
                isPrimary = true,
                backdropState = backdropState
            )
        }

        ShiftlyHoverLabelFab(
            icon = icon,
            hoverLabel = label,
            onClick = onClick,
            size = 64.dp,
            iconSize = 28.dp,
            isPrimary = true,
            backdropState = backdropState
        )
    }
}

@Composable
private fun ShiftlyHoverLabelFab(
    icon: ImageVector,
    hoverLabel: String,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    isPrimary: Boolean,
    backdropState: ShiftlyFrostedBackdropState?
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    var showHoverLabel by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = ShiftlyMotion.tactilePressSpring(),
        label = "fabPressScale"
    )
    val shadowElevation = if (isPrimary) {
        if (colors.isDark) 10.dp else 14.dp
    } else {
        if (colors.isDark) 8.dp else 12.dp
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedVisibility(
            visible = showHoverLabel && hoverLabel.isNotBlank(),
            enter = fadeIn(tween(110)) + scaleIn(tween(120), initialScale = 0.92f),
            exit = fadeOut(tween(110)) + scaleOut(tween(100), targetScale = 0.94f)
        ) {
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = if (colors.isDark) 8.dp else 10.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.50f else 0.14f),
                        spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.60f else 0.22f)
                    )
                    .clip(CircleShape)
                    .background(if (colors.isDark) colors.cardElevated else PureWhite, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = hoverLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1
                )
            }
        }

        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    val s = scaleState.value
                    scaleX = s
                    scaleY = s
                }
                .shadow(
                    elevation = shadowElevation,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.35f else 0.14f),
                    spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.22f)
                )
                .clip(CircleShape)
                .then(
                    if (isPrimary) {
                        Modifier.background(brush = colors.accentBrush(), shape = CircleShape)
                    } else {
                        Modifier.background(
                            color = if (colors.isDark) colors.cardElevated else PureWhite,
                            shape = CircleShape
                        )
                    }
                )
                .pointerInput(onClick, hoverLabel) {
                    coroutineScope {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            isPressed = true
                            var longPressTriggered = false
                            val holdJob = launch {
                                delay(260L)
                                longPressTriggered = true
                                haptics.lightTick()
                                showHoverLabel = true
                            }
                            val up = waitForUpOrCancellation()
                            holdJob.cancel()
                            isPressed = false
                            if (longPressTriggered) {
                                showHoverLabel = false
                            } else if (up != null) {
                                tapCount++
                                haptics.lightTick()
                                onClick()
                            }
                        }
                    }
                }
                .semantics {
                    contentDescription = hoverLabel
                },
            contentAlignment = Alignment.Center
        ) {
            if (!isPrimary && backdropState != null) {
                ShiftlyFrostedGlassSurface(
                    backdropState = backdropState,
                    frostProgress = 1f,
                    shape = CircleShape,
                    showTopHairline = false,
                    showBottomHairline = false,
                    modifier = Modifier.matchParentSize()
                ) {}
            }
            ShiftlyAnimatedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isPrimary) PureWhite else colors.textPrimary,
                triggerKey = tapCount,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

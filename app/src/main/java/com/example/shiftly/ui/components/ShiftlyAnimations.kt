package com.example.shiftly.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics

/**
 * Calm monochrome segmented capsule switcher with a GPU-translated spring active pill.
 * Keeps primary brand accent reserved for primary actions and respects Reduce Motion.
 */
@Composable
fun <T> ShiftlySlidingSegmentedControl(
    options: List<T>,
    selectedOption: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    onSelectWithOrigin: ((T, Offset) -> Unit)? = null,
    iconProvider: ((T, Boolean) -> ImageVector?)? = null,
    height: Dp = 44.dp,
    containerColor: Color = ShiftlyColors.current.controlTrack,
    containerShape: Shape = CircleShape,
    thumbShape: Shape = CircleShape,
    withOutline: Boolean = false,
    fontSize: TextUnit = 13.sp
) {
    if (options.isEmpty()) return
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val density = LocalDensity.current
    val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)
    val thumbColor = if (colors.isDark) colors.cardElevated else com.example.shiftly.ui.theme.PureWhite

    BoxWithConstraints(
        modifier = modifier
            .height(height)
            .clip(containerShape)
            .background(containerColor, containerShape)
            .border(0.5.dp, colors.divider, containerShape)
            .padding(3.dp)
            .selectableGroup()
    ) {
        val slotWidth = maxWidth / options.size
        val targetOffsetPx = with(density) { (slotWidth * selectedIndex).toPx() }
        val thumbOffsetPxState = animateFloatAsState(
            targetValue = targetOffsetPx,
            animationSpec = if (reduceMotion) {
                tween(0)
            } else {
                ShiftlyMotion.snappyControlSpring()
            },
            label = "shiftlySegmentedThumbPx"
        )

        Box(
            modifier = Modifier
                .graphicsLayer { translationX = thumbOffsetPxState.value }
                .width(slotWidth)
                .fillMaxHeight()
                .then(
                    if (!colors.isDark) {
                        Modifier.shadow(
                            elevation = 2.dp,
                            shape = thumbShape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.08f),
                            spotColor = Color.Black.copy(alpha = 0.10f)
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(thumbShape)
                .background(thumbColor, thumbShape)
                .border(0.5.dp, colors.divider, thumbShape)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) colors.textPrimary else colors.textSecondary,
                    animationSpec = ShiftlyMotion.colorTween(reduceMotion),
                    label = "shiftlySegmentedTextColor"
                )
                val icon = iconProvider?.invoke(option, isSelected)
                var slotCenterInWindow by remember(option) { mutableStateOf(Offset.Zero) }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInWindow()
                            slotCenterInWindow = Offset(
                                x = pos.x + coords.size.width / 2f,
                                y = pos.y + coords.size.height / 2f
                            )
                        }
                        .clip(thumbShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.RadioButton
                        ) {
                            if (!isSelected) {
                                haptics.lightTick()
                                if (onSelectWithOrigin != null) {
                                    onSelectWithOrigin(option, slotCenterInWindow)
                                } else {
                                    onSelect(option)
                                }
                            }
                        }
                        .padding(horizontal = 6.dp)
                        .semantics(mergeDescendants = true) { selected = isSelected },
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = labelProvider(option),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = fontSize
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
 * Silky interruptible spring animation for hero monetary amounts when values or active periods change.
 */
@Composable
fun rememberAnimatedCurrencyAmount(
    targetAmount: Double,
    durationMs: Int = 360
): Double {
    val reduceMotion = rememberReduceMotionEnabled()
    val safeTarget = if (targetAmount.isFinite()) targetAmount else 0.0
    if (reduceMotion) return safeTarget
    val animated by animateFloatAsState(
        targetValue = safeTarget.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.90f,
            stiffness = if (durationMs <= 280) 560f else 460f
        ),
        label = "shiftlyAnimatedAmount"
    )
    return if (kotlin.math.abs(animated.toDouble() - safeTarget) < 0.005) {
        safeTarget
    } else {
        animated.toDouble()
    }
}

/**
 * Silky crossfade + subtle scale when toggling balance privacy (`××××`).
 */
@Composable
fun ShiftlyPrivacyContent(
    hidden: Boolean,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.CenterStart,
    content: @Composable (isHidden: Boolean) -> Unit
) {
    val reduceMotion = rememberReduceMotionEnabled()
    AnimatedContent(
        targetState = hidden,
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                fadeIn(tween(140, easing = ShiftlyMotion.FluidEasing)) togetherWith
                    fadeOut(tween(100, easing = ShiftlyMotion.EmphasizedAccelerate))
            }
        },
        contentAlignment = contentAlignment,
        modifier = modifier,
        label = "shiftlyPrivacyReveal"
    ) { isHidden ->
        content(isHidden)
    }
}

/**
 * Silky spring horizontal directional glide + fade for switching months/years.
 */
@Composable
fun <T : Comparable<T>> ShiftlyDirectionalSlideContent(
    targetState: T,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    val reduceMotion = rememberReduceMotionEnabled()
    AnimatedContent(
        targetState = targetState,
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                fadeIn(tween(145, easing = ShiftlyMotion.FluidEasing)) togetherWith
                    fadeOut(tween(100, easing = ShiftlyMotion.EmphasizedAccelerate))
            }
        },
        modifier = modifier,
        label = "shiftlyMonthSlide"
    ) { state ->
        content(state)
    }
}

/**
 * Unified collapsible section header for all history and transaction lists across the app.
 * Features outside top-left label, optional count subtitle, haptic tick, and GPU-rotated spring chevron.
 */
@Composable
fun ShiftlyCollapsibleSectionHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    countLabel: String? = null,
    countAtEnd: Boolean = false
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val chevronRotationState = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduceMotion) tween(0) else ShiftlyMotion.snappyControlSpring(),
        label = "collapsibleSectionChevron"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ShiftlyShapes.Control)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button
            ) {
                haptics.lightTick()
                onToggle()
            }
            .padding(horizontal = 4.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) {
                // Screen reader announces expanded/collapsed state via content description
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!countAtEnd && !countLabel.isNullOrBlank()) {
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted,
                    maxLines = 1
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (countAtEnd && !countLabel.isNullOrBlank()) {
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textMuted,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = com.example.shiftly.ui.components.icons.PhosphorIcons.ArrowDown,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = colors.iconNeutral,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = chevronRotationState.value }
            )
        }
    }
}

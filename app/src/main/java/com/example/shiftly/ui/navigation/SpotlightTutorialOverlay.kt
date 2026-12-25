package com.example.shiftly.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyDialogEntrance
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import kotlin.math.roundToInt
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private data class SpotlightStepItem(
    val title: String,
    val description: String,
    val isCircle: Boolean
)

private val SPOTLIGHT_STEPS = listOf(
    SpotlightStepItem(
        title = "Home",
        description = "Home shows your wallet cards and summary previews at a glance.",
        isCircle = false
    ),
    SpotlightStepItem(
        title = "Tools",
        description = "Tools opens Expenses, Split bill, IOUs, and Loans.",
        isCircle = false
    ),
    SpotlightStepItem(
        title = "Quick add (+)",
        description = "Tap + anytime to log expenses, shifts, and loans.",
        isCircle = true
    ),
    SpotlightStepItem(
        title = "Activity",
        description = "Activity shows your full timeline of shifts, expenses, and loan payments.",
        isCircle = false
    ),
    SpotlightStepItem(
        title = "Settings",
        description = "Settings manages backups, preferences, and app updates.",
        isCircle = false
    )
)

@Composable
internal fun BottomNavSpotlightTutorialOverlay(
    homeBounds: Rect,
    toolsBounds: Rect,
    activityBounds: Rect,
    settingsBounds: Rect,
    fabBounds: Rect,
    onFinish: () -> Unit
) {
    val colors = ShiftlyColors.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    var stepIndex by remember { mutableIntStateOf(0) }

    val currentStep = SPOTLIGHT_STEPS[stepIndex.coerceIn(0, SPOTLIGHT_STEPS.lastIndex)]
    val rawTargetBounds = when (stepIndex) {
        0 -> homeBounds
        1 -> toolsBounds
        2 -> fabBounds
        3 -> activityBounds
        else -> settingsBounds
    }

    val paddingPx = with(density) { 6.dp.toPx() }
    val targetRect = if (!rawTargetBounds.isEmpty) {
        Rect(
            left = rawTargetBounds.left - paddingPx,
            top = rawTargetBounds.top - paddingPx,
            right = rawTargetBounds.right + paddingPx,
            bottom = rawTargetBounds.bottom + paddingPx
        )
    } else {
        Rect.Zero
    }

    val animSpec = com.example.shiftly.ui.theme.ShiftlyMotion.silkySpatialSpring<Float>()
    val animLeft by animateFloatAsState(targetRect.left, animSpec, label = "spotLeft")
    val animTop by animateFloatAsState(targetRect.top, animSpec, label = "spotTop")
    val animRight by animateFloatAsState(targetRect.right, animSpec, label = "spotRight")
    val animBottom by animateFloatAsState(targetRect.bottom, animSpec, label = "spotBottom")

    val hasValidTarget = !rawTargetBounds.isEmpty && animRight > animLeft && animBottom > animTop

    fun advanceStep() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (stepIndex < SPOTLIGHT_STEPS.lastIndex) {
            stepIndex++
        } else {
            onFinish()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(stepIndex) {
                // Consume background taps while tutorial is active
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val horizontalMarginPx = with(density) { 16.dp.toPx() }

        // Dark scrim with spotlight cutout + crisp highlight ring
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = Color.Black.copy(alpha = if (colors.isDark) 0.78f else 0.56f))

            if (hasValidTarget) {
                val cutoutTopLeft = Offset(animLeft, animTop)
                val cutoutSize = Size(animRight - animLeft, animBottom - animTop)
                val cornerRadiusPx = if (currentStep.isCircle) {
                    cutoutSize.minDimension / 2f
                } else {
                    with(density) { 16.dp.toPx() }
                }

                // Punch out clear window over the highlighted nav item
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = cutoutTopLeft,
                    size = cutoutSize,
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    blendMode = BlendMode.Clear
                )

                // Soft outer blue glow ring
                drawRoundRect(
                    color = colors.azurePrimary.copy(alpha = 0.32f),
                    topLeft = Offset(animLeft - 3.dp.toPx(), animTop - 3.dp.toPx()),
                    size = Size(cutoutSize.width + 6.dp.toPx(), cutoutSize.height + 6.dp.toPx()),
                    cornerRadius = CornerRadius(cornerRadiusPx + 3.dp.toPx(), cornerRadiusPx + 3.dp.toPx()),
                    style = Stroke(width = 4.dp.toPx())
                )

                // Crisp highlight ring
                drawRoundRect(
                    color = colors.azureAccent,
                    topLeft = cutoutTopLeft,
                    size = cutoutSize,
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Interactive tap zone directly over the highlighted bottom-bar item to advance
        if (hasValidTarget) {
            val targetWidthDp = with(density) { (animRight - animLeft).toDp() }
            val targetHeightDp = with(density) { (animBottom - animTop).toDp() }
            Box(
                modifier = Modifier
                    .offset { IntOffset(animLeft.roundToInt(), animTop.roundToInt()) }
                    .size(width = targetWidthDp, height = targetHeightDp)
                    .clip(if (currentStep.isCircle) CircleShape else RoundedCornerShape(22.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        advanceStep()
                    }
            )
        }

        // Concise tooltip card anchored neatly above the bottom navigation bar
        val bottomGapPx = with(density) { 18.dp.toPx() }
        val cardBottomY = if (hasValidTarget) {
            (animTop - bottomGapPx).coerceAtMost(screenHeightPx - with(density) { 110.dp.toPx() })
        } else {
            screenHeightPx * 0.72f
        }
        val pointerCenterX = if (hasValidTarget) {
            ((animLeft + animRight) / 2f).coerceIn(
                horizontalMarginPx + with(density) { 28.dp.toPx() },
                screenWidthPx - horizontalMarginPx - with(density) { 28.dp.toPx() }
            )
        } else {
            screenWidthPx / 2f
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(
                    bottom = with(density) {
                        (screenHeightPx - cardBottomY).coerceAtLeast(108f).toDp()
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = com.example.shiftly.ui.theme.ShiftlyShapes.Card,
                color = colors.card,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .shiftlyDialogEntrance()
                    .shiftlyLightCardElevation(com.example.shiftly.ui.theme.ShiftlyShapes.Card)
                    .clip(com.example.shiftly.ui.theme.ShiftlyShapes.Card)
                    .shiftlyCardDepthOutline(com.example.shiftly.ui.theme.ShiftlyShapes.Card)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentStep.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${stepIndex + 1} of ${SPOTLIGHT_STEPS.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.azureAccent
                        )
                    }

                    Text(
                        text = currentStep.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            lineHeight = 20.sp
                        ),
                        color = colors.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onFinish()
                            },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = colors.textSecondary
                            )
                        }

                        val nextInteraction = remember { MutableInteractionSource() }
                        val isLast = stepIndex == SPOTLIGHT_STEPS.lastIndex
                        Button(
                            onClick = { advanceStep() },
                            interactionSource = nextInteraction,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.azurePrimary,
                                contentColor = PureWhite
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 96.dp, minHeight = 48.dp)
                                .height(48.dp)
                                .shiftlyPressEffect(nextInteraction)
                        ) {
                            Text(
                                text = if (isLast) "Done" else "Next",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }
                }
            }

            // Downward pointer caret aligned directly toward the spotlighted nav item
            if (hasValidTarget) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    val localX = (pointerCenterX - horizontalMarginPx).coerceIn(
                        24.dp.toPx(),
                        (size.width - 24.dp.toPx()).coerceAtLeast(24.dp.toPx())
                    )
                    val caretWidth = 16.dp.toPx()
                    val caretHeight = 9.dp.toPx()
                    val path = Path().apply {
                        moveTo(localX - caretWidth / 2f, 0f)
                        lineTo(localX + caretWidth / 2f, 0f)
                        lineTo(localX, caretHeight)
                        close()
                    }
                    drawPath(path = path, color = colors.card)
                }
            }
        }
    }
}

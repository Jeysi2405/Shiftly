package com.example.shiftly.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.screens.ElectricBlue
import com.example.shiftly.ui.screens.OledFlatSurface
import com.example.shiftly.ui.screens.OledHairlineBorder
import com.example.shiftly.ui.screens.OledPureWhite
import com.example.shiftly.ui.screens.OledSecondaryFlat
import com.example.shiftly.ui.screens.ShiftlySaveBlue
import com.example.shiftly.ui.screens.SoftBlue
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.UrbanistFontFamily
import kotlin.math.roundToInt

private data class SpotlightStepItem(
    val id: String,
    val title: String,
    val description: String,
    val isCircle: Boolean
)

private val SPOTLIGHT_STEPS = listOf(
    SpotlightStepItem(
        id = Screen.Home.route,
        title = "Home",
        description = "Home shows all your summary preview cards at a glance.",
        isCircle = false
    ),
    SpotlightStepItem(
        id = Screen.Tools.route,
        title = "Tools",
        description = "Tools opens Expenses, Split Bill, Utang, and Loans.",
        isCircle = false
    ),
    SpotlightStepItem(
        id = Screen.Profile.route,
        title = "Settings",
        description = "Settings manages backups, preferences, and app updates.",
        isCircle = false
    ),
    SpotlightStepItem(
        id = "fab",
        title = "Quick Add (+)",
        description = "Tap + anytime to log Expenses, Shifts, and Loans.",
        isCircle = true
    )
)

@Composable
internal fun BottomNavSpotlightTutorialOverlay(
    homeBounds: Rect,
    toolsBounds: Rect,
    settingsBounds: Rect,
    fabBounds: Rect,
    onFinish: () -> Unit
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    var stepIndex by remember { mutableIntStateOf(0) }

    val currentStep = SPOTLIGHT_STEPS[stepIndex.coerceIn(0, SPOTLIGHT_STEPS.lastIndex)]
    val rawTargetBounds = when (stepIndex) {
        0 -> homeBounds
        1 -> toolsBounds
        2 -> settingsBounds
        else -> fabBounds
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

    val animSpec = tween<Float>(durationMillis = 280, easing = FastOutSlowInEasing)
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
            drawRect(color = Color.Black.copy(alpha = 0.78f))

            if (hasValidTarget) {
                val cutoutTopLeft = Offset(animLeft, animTop)
                val cutoutSize = Size(animRight - animLeft, animBottom - animTop)
                val cornerRadiusPx = if (currentStep.isCircle) {
                    cutoutSize.minDimension / 2f
                } else {
                    cutoutSize.height / 2f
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
                    color = ElectricBlue.copy(alpha = 0.32f),
                    topLeft = Offset(animLeft - 3.dp.toPx(), animTop - 3.dp.toPx()),
                    size = Size(cutoutSize.width + 6.dp.toPx(), cutoutSize.height + 6.dp.toPx()),
                    cornerRadius = CornerRadius(cornerRadiusPx + 3.dp.toPx(), cornerRadiusPx + 3.dp.toPx()),
                    style = Stroke(width = 4.dp.toPx())
                )

                // Crisp highlight ring
                drawRoundRect(
                    color = SoftBlue,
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
                    .clip(CircleShape)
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
                shape = RoundedCornerShape(20.dp),
                color = OledFlatSurface,
                border = BorderStroke(1.dp, OledHairlineBorder),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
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
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = OledPureWhite
                        )
                        Text(
                            text = "${stepIndex + 1} of ${SPOTLIGHT_STEPS.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = SoftBlue
                        )
                    }

                    Text(
                        text = currentStep.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            lineHeight = 20.sp
                        ),
                        color = OledSecondaryFlat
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
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = OledSecondaryFlat
                            )
                        }

                        val nextInteraction = remember { MutableInteractionSource() }
                        val isLast = stepIndex == SPOTLIGHT_STEPS.lastIndex
                        Button(
                            onClick = { advanceStep() },
                            interactionSource = nextInteraction,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ShiftlySaveBlue,
                                contentColor = PureWhite
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 96.dp, minHeight = 42.dp)
                                .height(42.dp)
                                .shiftlyPressEffect(nextInteraction)
                        ) {
                            Text(
                                text = if (isLast) "Done" else "Next",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrbanistFontFamily,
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
                    drawPath(path = path, color = OledFlatSurface)
                    drawLine(
                        color = OledHairlineBorder,
                        start = Offset(localX - caretWidth / 2f, 0f),
                        end = Offset(localX, caretHeight),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = OledHairlineBorder,
                        start = Offset(localX + caretWidth / 2f, 0f),
                        end = Offset(localX, caretHeight),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
        }
    }
}

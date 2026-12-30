package com.example.shiftly.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
class ShiftlyThemeRevealController(
    private val onRequestThemeChange: (targetMode: AppThemeMode, originInWindow: Offset?) -> Unit
) {
    fun requestThemeChange(targetMode: AppThemeMode, originInWindow: Offset? = null) {
        onRequestThemeChange(targetMode, originInWindow)
    }
}

val LocalShiftlyThemeRevealController = staticCompositionLocalOf<ShiftlyThemeRevealController?> { null }

private val CircularRevealEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

private fun resolveEffectiveDark(mode: AppThemeMode, systemDark: Boolean): Boolean = when (mode) {
    AppThemeMode.DARK -> true
    AppThemeMode.LIGHT -> false
    AppThemeMode.SYSTEM -> systemDark
}

/**
 * Zero-overhead, GPU-accelerated circular reveal host for switching app themes.
 * Captures the live screen into a single hardware-backed [ImageBitmap] on demand,
 * applies the new theme underneath, and smoothly expands a circular mask outward
 * from the tapped control at full display refresh rate with zero recompositions.
 */
@Composable
fun ShiftlyThemeRevealHost(
    currentThemeMode: AppThemeMode,
    onCommitThemeMode: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val systemDark = isSystemInDarkTheme()
    val reduceMotion = rememberReduceMotionEnabled()
    val captureLayer = rememberGraphicsLayer()

    val latestCurrentMode by rememberUpdatedState(currentThemeMode)
    val latestSystemDark by rememberUpdatedState(systemDark)
    val latestReduceMotion by rememberUpdatedState(reduceMotion)
    val latestCommit by rememberUpdatedState(onCommitThemeMode)

    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    var isCapturing by remember { mutableStateOf(false) }
    var overlaySnapshot by remember { mutableStateOf<ImageBitmap?>(null) }
    var revealCenter by remember { mutableStateOf(Offset.Zero) }
    var revealToDark by remember { mutableStateOf(true) }
    val revealProgress = remember { Animatable(1f) }
    val reusableCirclePath = remember { Path() }
    var activeJob by remember { mutableStateOf<Job?>(null) }

    val controller = remember {
        ShiftlyThemeRevealController { targetMode, originInWindow ->
            if (targetMode == latestCurrentMode) return@ShiftlyThemeRevealController
            val currentDark = resolveEffectiveDark(latestCurrentMode, latestSystemDark)
            val targetDark = resolveEffectiveDark(targetMode, latestSystemDark)

            // Skip animation if reduced motion is on or visual dark/light state doesn't change
            if (latestReduceMotion || currentDark == targetDark || rootSize.width <= 0 || rootSize.height <= 0) {
                activeJob?.cancel()
                overlaySnapshot = null
                isCapturing = false
                latestCommit(targetMode)
                return@ShiftlyThemeRevealController
            }

            activeJob?.cancel()
            activeJob = scope.launch {
                val localCenter = if (originInWindow != null) {
                    Offset(
                        x = (originInWindow.x - rootOriginInWindow.x).coerceIn(0f, rootSize.width.toFloat()),
                        y = (originInWindow.y - rootOriginInWindow.y).coerceIn(0f, rootSize.height.toFloat())
                    )
                } else {
                    Offset(rootSize.width / 2f, rootSize.height / 2f)
                }

                // Capture the exact current screen into a GPU bitmap on demand (1 frame)
                overlaySnapshot = null
                isCapturing = true
                withFrameNanos {}
                val snapshot = runCatching { captureLayer.toImageBitmap() }.getOrNull()
                isCapturing = false

                if (snapshot == null) {
                    latestCommit(targetMode)
                    return@launch
                }

                revealCenter = localCenter
                revealToDark = targetDark
                revealProgress.snapTo(0f)
                overlaySnapshot = snapshot

                // Flip live theme cleanly underneath the frozen old-theme snapshot
                latestCommit(targetMode)
                // Allow 1 frame for the new theme to compose and draw underneath before expanding
                withFrameNanos {}

                try {
                    revealProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 560,
                            easing = CircularRevealEasing
                        )
                    )
                } finally {
                    overlaySnapshot = null
                }
            }
        }
    }

    CompositionLocalProvider(LocalShiftlyThemeRevealController provides controller) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    rootOriginInWindow = coords.positionInWindow()
                    if (rootSize != coords.size) {
                        rootSize = coords.size
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isCapturing) {
                            Modifier.drawWithContent {
                                captureLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(captureLayer)
                            }
                        } else {
                            Modifier
                        }
                    )
            ) {
                content()
            }

            val snapshot = overlaySnapshot
            if (snapshot != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val progress = revealProgress.value.coerceIn(0f, 1f)
                    val cx = revealCenter.x
                    val cy = revealCenter.y
                    val maxRadius = maxOf(
                        hypot(cx, cy),
                        hypot(size.width - cx, cy),
                        hypot(cx, size.height - cy),
                        hypot(size.width - cx, size.height - cy)
                    ) * 1.03f
                    val radius = (maxRadius * progress).coerceAtLeast(0.5f)

                    reusableCirclePath.rewind()
                    reusableCirclePath.addOval(Rect(center = revealCenter, radius = radius))

                    clipPath(path = reusableCirclePath, clipOp = ClipOp.Difference) {
                        drawImage(
                            image = snapshot,
                            dstSize = IntSize(
                                width = size.width.roundToInt().coerceAtLeast(1),
                                height = size.height.roundToInt().coerceAtLeast(1)
                            )
                        )
                    }

                    // Subtle neutral light/shadow edge ripple along the expanding wave
                    val edgeAlpha = (sin(progress * PI).toFloat() * 0.14f).coerceIn(0f, 0.14f)
                    if (edgeAlpha > 0.004f) {
                        val edgeColor = if (revealToDark) Color.White else Color.Black
                        drawCircle(
                            color = edgeColor.copy(alpha = edgeAlpha),
                            radius = radius,
                            center = revealCenter,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

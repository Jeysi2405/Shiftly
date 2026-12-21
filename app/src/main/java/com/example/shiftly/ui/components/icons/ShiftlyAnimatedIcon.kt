package com.example.shiftly.ui.components.icons

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import com.example.shiftly.ui.components.icons.PhosphorIcons

internal fun isSystemAnimationEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    ) > 0f
}.getOrDefault(true)

private enum class IconMicroMotion {
    POP,
    RING,
    SPIN,
    NUDGE
}

private fun microMotionFor(imageVector: ImageVector): IconMicroMotion = when (imageVector) {
    PhosphorIcons.Notifications,
    PhosphorIcons.NotificationsActive,
    PhosphorIcons.NotificationsNone -> IconMicroMotion.RING
    PhosphorIcons.Refresh,
    PhosphorIcons.Repeat,
    PhosphorIcons.SettingsActive,
    PhosphorIcons.SettingsInactive -> IconMicroMotion.SPIN
    PhosphorIcons.ArrowBack,
    PhosphorIcons.ChevronLeft,
    PhosphorIcons.ChevronRight -> IconMicroMotion.NUDGE
    else -> IconMicroMotion.POP
}

/**
 * Centralized Material Icon renderer with lightweight tactile micro-interactions.
 * Runs a subtle crisp spring micro-motion whenever [triggerKey] changes or [animateOnMount] is true.
 */
@Composable
fun ShiftlyAnimatedIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    triggerKey: Any? = null,
    animateOnMount: Boolean = false,
    onAnimationEnd: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val animationsEnabled = remember(context) { isSystemAnimationEnabled(context) }
    val motion = remember(imageVector) { microMotionFor(imageVector) }
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    val offsetX = remember { Animatable(0f) }
    var hasMounted by remember { mutableStateOf(false) }

    LaunchedEffect(triggerKey, imageVector) {
        val isInitialMount = !hasMounted
        hasMounted = true
        if (!animationsEnabled) return@LaunchedEffect
        if (isInitialMount && !animateOnMount) return@LaunchedEffect
        if (!isInitialMount && triggerKey == null) return@LaunchedEffect

        when (motion) {
            IconMicroMotion.RING -> {
                val scaleJob = launch {
                    scale.snapTo(0.88f)
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.72f,
                            stiffness = 620f
                        )
                    )
                }
                val rotJob = launch {
                    rotation.animateTo(13f, tween(65, easing = FastOutSlowInEasing))
                    rotation.animateTo(-10f, tween(70, easing = FastOutSlowInEasing))
                    rotation.animateTo(5f, tween(60, easing = FastOutSlowInEasing))
                    rotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.74f,
                            stiffness = 600f
                        )
                    )
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.SPIN -> {
                val scaleJob = launch {
                    scale.snapTo(0.88f)
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.74f,
                            stiffness = 620f
                        )
                    )
                }
                val rotJob = launch {
                    rotation.snapTo(-40f)
                    rotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.76f,
                            stiffness = 500f
                        )
                    )
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.NUDGE -> {
                val scaleJob = launch {
                    scale.snapTo(0.90f)
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.76f,
                            stiffness = 640f
                        )
                    )
                }
                val nudgeJob = launch {
                    val startOffset = if (imageVector == PhosphorIcons.ChevronRight) -6f else 6f
                    offsetX.snapTo(startOffset)
                    offsetX.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.76f,
                            stiffness = 640f
                        )
                    )
                }
                scaleJob.join()
                nudgeJob.join()
            }

            IconMicroMotion.POP -> {
                scale.snapTo(0.84f)
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 620f
                    )
                )
            }
        }
        onAnimationEnd?.invoke()
    }

    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            rotationZ = rotation.value
            translationX = offsetX.value
        }
    )
}

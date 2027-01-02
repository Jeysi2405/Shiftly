package com.example.shiftly.ui.components.icons

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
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
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled

/**
 * Ambient tap counter provided by clickable containers (rows, tiles, buttons, tabs)
 * so any [ShiftlyAnimatedIcon] inside automatically plays an optimistic tap animation.
 */
val LocalShiftlyIconTapTrigger = compositionLocalOf { 0 }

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
    NUDGE,
    WIGGLE,
    TILT_POP
}

private fun microMotionFor(imageVector: ImageVector): IconMicroMotion = when (imageVector) {
    PhosphorIcons.Notifications,
    PhosphorIcons.NotificationsActive,
    PhosphorIcons.NotificationsNone -> IconMicroMotion.RING
    PhosphorIcons.Refresh,
    PhosphorIcons.Repeat,
    PhosphorIcons.SwapHoriz,
    PhosphorIcons.SettingsActive,
    PhosphorIcons.SettingsInactive -> IconMicroMotion.SPIN
    PhosphorIcons.ArrowBack,
    PhosphorIcons.ChevronLeft,
    PhosphorIcons.ChevronRight,
    PhosphorIcons.ArrowDown -> IconMicroMotion.NUDGE
    PhosphorIcons.DeleteOutline -> IconMicroMotion.WIGGLE
    PhosphorIcons.Edit,
    PhosphorIcons.Copy,
    PhosphorIcons.AttachFile -> IconMicroMotion.TILT_POP
    else -> IconMicroMotion.POP
}

/**
 * Centralized Material Icon renderer with lightweight optimistic tap micro-interactions.
 * Runs a crisp GPU spring motion whenever [triggerKey] or [LocalShiftlyIconTapTrigger] changes,
 * or on first composition when [animateOnMount] is true.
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
    val animationsEnabled = !rememberReduceMotionEnabled()
    val motion = remember(imageVector) { microMotionFor(imageVector) }
    val ambientTrigger = LocalShiftlyIconTapTrigger.current
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    val offsetX = remember { Animatable(0f) }
    var hasMounted by remember { mutableStateOf(false) }

    val optimisticSpring = remember {
        spring<Float>(
            dampingRatio = 0.44f,
            stiffness = Spring.StiffnessMedium
        )
    }

    LaunchedEffect(triggerKey, ambientTrigger, imageVector) {
        val isInitialMount = !hasMounted
        hasMounted = true
        if (!animationsEnabled) return@LaunchedEffect
        if (isInitialMount && !animateOnMount) return@LaunchedEffect
        if (!isInitialMount && triggerKey == null && ambientTrigger == 0) return@LaunchedEffect

        when (motion) {
            IconMicroMotion.RING -> {
                val scaleJob = launch {
                    scale.snapTo(0.84f)
                    scale.animateTo(targetValue = 1f, animationSpec = optimisticSpring)
                }
                val rotJob = launch {
                    rotation.animateTo(15f, tween(55, easing = ShiftlyMotion.FluidEasing))
                    rotation.animateTo(-12f, tween(60, easing = ShiftlyMotion.FluidEasing))
                    rotation.animateTo(6f, tween(50, easing = ShiftlyMotion.FluidEasing))
                    rotation.animateTo(targetValue = 0f, animationSpec = ShiftlyMotion.fluidSpring())
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.SPIN -> {
                val scaleJob = launch {
                    scale.snapTo(0.86f)
                    scale.animateTo(targetValue = 1f, animationSpec = optimisticSpring)
                }
                val rotJob = launch {
                    val startAngle = if (imageVector == PhosphorIcons.SwapHoriz) -180f else -65f
                    rotation.snapTo(startAngle)
                    rotation.animateTo(targetValue = 0f, animationSpec = ShiftlyMotion.snappyControlSpring())
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.NUDGE -> {
                val scaleJob = launch {
                    scale.snapTo(0.86f)
                    scale.animateTo(targetValue = 1f, animationSpec = optimisticSpring)
                }
                val nudgeJob = launch {
                    val startOffset = if (imageVector == PhosphorIcons.ChevronRight) -6f else 6f
                    offsetX.snapTo(startOffset)
                    offsetX.animateTo(targetValue = 0f, animationSpec = optimisticSpring)
                }
                scaleJob.join()
                nudgeJob.join()
            }

            IconMicroMotion.WIGGLE -> {
                val scaleJob = launch {
                    scale.snapTo(0.84f)
                    scale.animateTo(targetValue = 1f, animationSpec = optimisticSpring)
                }
                val rotJob = launch {
                    rotation.animateTo(-11f, tween(45, easing = ShiftlyMotion.FluidEasing))
                    rotation.animateTo(10f, tween(50, easing = ShiftlyMotion.FluidEasing))
                    rotation.animateTo(-5f, tween(45, easing = ShiftlyMotion.FluidEasing))
                    rotation.animateTo(targetValue = 0f, animationSpec = ShiftlyMotion.fluidSpring())
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.TILT_POP -> {
                val scaleJob = launch {
                    scale.snapTo(0.80f)
                    scale.animateTo(targetValue = 1f, animationSpec = optimisticSpring)
                }
                val rotJob = launch {
                    rotation.snapTo(-14f)
                    rotation.animateTo(targetValue = 0f, animationSpec = optimisticSpring)
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.POP -> {
                scale.snapTo(0.78f)
                scale.animateTo(targetValue = 1f, animationSpec = optimisticSpring)
            }
        }
        onAnimationEnd?.invoke()
    }

    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.graphicsLayer {
            val s = scale.value
            scaleX = s
            scaleY = s
            rotationZ = rotation.value
            translationX = offsetX.value
        }
    )
}

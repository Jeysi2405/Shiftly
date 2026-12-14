package com.example.shiftly.ui.components.icons

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Settings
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
    SPIN
}

private fun microMotionFor(imageVector: ImageVector): IconMicroMotion = when (imageVector) {
    Icons.Outlined.Notifications -> IconMicroMotion.RING
    Icons.Outlined.Refresh,
    Icons.Outlined.Repeat,
    Icons.Outlined.Settings -> IconMicroMotion.SPIN
    else -> IconMicroMotion.POP
}

/**
 * Centralized Material Icon renderer with lightweight tactile micro-interactions.
 * Runs a subtle spring micro-motion whenever [triggerKey] changes or [animateOnMount] is true.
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
                    scale.snapTo(0.90f)
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                val rotJob = launch {
                    rotation.animateTo(14f, tween(70, easing = FastOutSlowInEasing))
                    rotation.animateTo(-12f, tween(80, easing = FastOutSlowInEasing))
                    rotation.animateTo(7f, tween(70, easing = FastOutSlowInEasing))
                    rotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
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
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                val rotJob = launch {
                    rotation.snapTo(-45f)
                    rotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.POP -> {
                scale.snapTo(0.84f)
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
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
        }
    )
}

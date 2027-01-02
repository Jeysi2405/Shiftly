package com.example.shiftly.ui.theme

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

object ShiftlyMotion {
    const val PRESS_SCALE = 0.968f
    const val TAB_SWITCH_DURATION_MS = 95
    const val TAB_EXIT_DURATION_MS = 65
    const val SCREEN_ENTER_MS = 130
    const val SCREEN_EXIT_MS = 90
    const val SCREEN_ENTER_SCALE = 0.985f
    const val SCREEN_EXIT_SCALE = 0.992f
    const val SHEET_ENTER_SCALE = 0.985f
    const val SHEET_ENTER_ALPHA_MS = 120
    const val DIALOG_ENTER_SCALE = 0.96f
    const val DIALOG_ENTER_ALPHA_MS = 110

    /** Snappy exponential ease-out: immediate impulse with a crisp, polished settle. */
    val FluidEasing = CubicBezierEasing(0.16f, 1.0f, 0.30f, 1.0f)

    /** Fast emphasized decelerate for decisive, polished screen and sheet entrances. */
    val EmphasizedDecelerate = CubicBezierEasing(0.08f, 0.82f, 0.17f, 1.0f)

    /** Crisp accelerate curve for clean, effortless exits. */
    val EmphasizedAccelerate = CubicBezierEasing(0.32f, 0.0f, 0.75f, 0.12f)

    /** Smooth symmetric standard curve for subtle cross-fades and scroll fades. */
    val StandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    fun <T> fluidSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.86f,
        stiffness = 620f,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> silkySpatialSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.88f,
        stiffness = 540f,
        visibilityThreshold = visibilityThreshold
    )

    fun tactilePressSpring(): SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 900f
    )

    fun <T> snappyControlSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.82f,
        stiffness = 750f,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> gentleFloatSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.90f,
        stiffness = 420f,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> colorTween(
        reduceMotion: Boolean = false,
        durationMs: Int = 140
    ): TweenSpec<T> = tween(
        durationMillis = if (reduceMotion) 0 else durationMs,
        easing = FluidEasing
    )

    fun sizeSpring(reduceMotion: Boolean = false): FiniteAnimationSpec<IntSize> =
        if (reduceMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = 0.88f,
                stiffness = 560f,
                visibilityThreshold = IntSize.VisibilityThreshold
            )
        }

    fun listPlacementSpec(reduceMotion: Boolean = false): FiniteAnimationSpec<IntOffset> =
        if (reduceMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = 0.86f,
                stiffness = 560f,
                visibilityThreshold = IntOffset.VisibilityThreshold
            )
        }

    fun listFadeInSpec(reduceMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reduceMotion) 0 else 160, easing = FluidEasing)

    fun listFadeOutSpec(reduceMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reduceMotion) 0 else 110, easing = EmphasizedAccelerate)

    fun expandEnter(reduceMotion: Boolean = false): EnterTransition =
        if (reduceMotion) {
            fadeIn(tween(0))
        } else {
            fadeIn(tween(150, easing = FluidEasing)) +
                expandVertically(
                    animationSpec = spring(
                        dampingRatio = 0.88f,
                        stiffness = 560f,
                        visibilityThreshold = IntSize.VisibilityThreshold
                    )
                )
        }

    fun shrinkExit(reduceMotion: Boolean = false): ExitTransition =
        if (reduceMotion) {
            fadeOut(tween(0))
        } else {
            fadeOut(tween(110, easing = EmphasizedAccelerate)) +
                shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = 0.92f,
                        stiffness = 680f,
                        visibilityThreshold = IntSize.VisibilityThreshold
                    )
                )
        }
}

private object MotionScaleCache {
    private const val TTL_MS = 15_000L
    @Volatile
    private var cachedScale: Float = 1f
    @Volatile
    private var lastReadElapsedMs: Long = 0L

    fun isReducedMotion(context: android.content.Context): Boolean {
        val now = android.os.SystemClock.elapsedRealtime()
        if (lastReadElapsedMs == 0L || (now - lastReadElapsedMs) > TTL_MS) {
            cachedScale = runCatching {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                )
            }.getOrDefault(1f)
            lastReadElapsedMs = now
        }
        return cachedScale == 0f
    }
}

/**
 * Returns true when the user has disabled system animations (Reduce Motion / Remove animations)
 * via Android's global `ANIMATOR_DURATION_SCALE == 0f` setting.
 * Cached in-memory with a short TTL to avoid repeated Main Thread Binder IPC during scrolling.
 */
@Composable
fun rememberReduceMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        MotionScaleCache.isReducedMotion(context)
    }
}

/**
 * System-respecting light haptic feedback wrapper backed by Android `View.performHapticFeedback`
 * (automatically honors system Touch/Haptic Feedback preferences without bypassing flags).
 */
@Immutable
class ShiftlyHaptics(private val view: View) {
    fun lightTick() {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun confirm() {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.KEYBOARD_TAP
        }
        view.performHapticFeedback(constant)
    }
}

@Composable
fun rememberShiftlyHaptics(): ShiftlyHaptics {
    val view = LocalView.current
    return remember(view) { ShiftlyHaptics(view) }
}

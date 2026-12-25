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
    const val PRESS_SCALE = 0.972f
    const val TAB_SWITCH_DURATION_MS = 240
    const val TAB_EXIT_DURATION_MS = 180
    const val SCREEN_ENTER_MS = 320
    const val SCREEN_EXIT_MS = 220
    const val SCREEN_ENTER_SCALE = 0.982f
    const val SCREEN_EXIT_SCALE = 0.99f
    const val SHEET_ENTER_SCALE = 0.986f
    const val SHEET_ENTER_ALPHA_MS = 240
    const val DIALOG_ENTER_SCALE = 0.955f
    const val DIALOG_ENTER_ALPHA_MS = 220

    /** Ultra-silky exponential ease-out: fast lift, long velvety landing with zero abrupt stop. */
    val FluidEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

    /** Material 3 Emphasized Decelerate for screens, sheets, dialogs, and content entrances. */
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

    /** Material 3 Emphasized Accelerate for crisp, effortless exits. */
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    /** Smooth symmetric standard curve for subtle cross-fades and scroll fades. */
    val StandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    fun <T> fluidSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.90f,
        stiffness = 360f,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> silkySpatialSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.92f,
        stiffness = 310f,
        visibilityThreshold = visibilityThreshold
    )

    fun tactilePressSpring(): SpringSpec<Float> = spring(
        dampingRatio = 0.84f,
        stiffness = 460f
    )

    fun <T> snappyControlSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.88f,
        stiffness = 410f,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> gentleFloatSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.96f,
        stiffness = 210f,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> colorTween(
        reduceMotion: Boolean = false,
        durationMs: Int = 220
    ): TweenSpec<T> = tween(
        durationMillis = if (reduceMotion) 0 else durationMs,
        easing = FluidEasing
    )

    fun sizeSpring(reduceMotion: Boolean = false): FiniteAnimationSpec<IntSize> =
        if (reduceMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = 0.92f,
                stiffness = 340f,
                visibilityThreshold = IntSize.VisibilityThreshold
            )
        }

    fun listPlacementSpec(reduceMotion: Boolean = false): FiniteAnimationSpec<IntOffset> =
        if (reduceMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = 0.90f,
                stiffness = 340f,
                visibilityThreshold = IntOffset.VisibilityThreshold
            )
        }

    fun listFadeInSpec(reduceMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reduceMotion) 0 else 240, easing = FluidEasing)

    fun listFadeOutSpec(reduceMotion: Boolean = false): FiniteAnimationSpec<Float> =
        tween(durationMillis = if (reduceMotion) 0 else 170, easing = EmphasizedAccelerate)

    fun expandEnter(reduceMotion: Boolean = false): EnterTransition =
        if (reduceMotion) {
            fadeIn(tween(0))
        } else {
            fadeIn(tween(220, easing = FluidEasing)) +
                expandVertically(
                    animationSpec = spring(
                        dampingRatio = 0.92f,
                        stiffness = 340f,
                        visibilityThreshold = IntSize.VisibilityThreshold
                    )
                )
        }

    fun shrinkExit(reduceMotion: Boolean = false): ExitTransition =
        if (reduceMotion) {
            fadeOut(tween(0))
        } else {
            fadeOut(tween(150, easing = EmphasizedAccelerate)) +
                shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = 0.94f,
                        stiffness = 420f,
                        visibilityThreshold = IntSize.VisibilityThreshold
                    )
                )
        }
}

/**
 * Returns true when the user has disabled system animations (Reduce Motion / Remove animations)
 * via Android's global `ANIMATOR_DURATION_SCALE == 0f` setting.
 */
@Composable
fun rememberReduceMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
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

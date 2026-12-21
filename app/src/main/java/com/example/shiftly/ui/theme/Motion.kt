package com.example.shiftly.ui.theme

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

object ShiftlyMotion {
    const val PRESS_SCALE = 0.97f
    const val TAB_SWITCH_DURATION_MS = 180
    const val TAB_EXIT_DURATION_MS = 140
    const val SCREEN_ENTER_MS = 230
    const val SCREEN_EXIT_MS = 170
    const val SCREEN_ENTER_SCALE = 0.975f
    const val SCREEN_EXIT_SCALE = 0.985f
    const val SHEET_ENTER_SCALE = 0.975f
    const val SHEET_ENTER_ALPHA_MS = 180
    const val DIALOG_ENTER_SCALE = 0.93f
    const val DIALOG_ENTER_ALPHA_MS = 160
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

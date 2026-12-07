package com.example.shiftly.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ShiftlyDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = AzureDarkContainer,
    onPrimaryContainer = SoftBlue,
    secondary = EmeraldSuccess,
    onSecondary = PureWhite,
    secondaryContainer = MintSoftContainer,
    onSecondaryContainer = EmeraldSuccess,
    tertiary = IosOrange,
    onTertiary = PureWhite,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = SlateSurface,
    surfaceContainerHighest = SlateSurfaceVariant,
    outline = GlassHairlineRim,
    outlineVariant = DarkSeparator,
    error = RoseAlert,
    onError = PureWhite,
    errorContainer = CoralSoftContainer,
    onErrorContainer = RoseAlert
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(
        LocalShiftlyColors provides DarkShiftlyColors,
        LocalRippleConfiguration provides null
    ) {
        MaterialTheme(
            colorScheme = ShiftlyDarkColorScheme,
            typography = ShiftlyTypography,
            content = content
        )
    }
}

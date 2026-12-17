package com.example.shiftly.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.shiftly.data.local.AppThemeMode

private val ShiftlyDarkColorScheme = darkColorScheme(
    primary = DarkPrimaryBlue,
    onPrimary = PureWhite,
    primaryContainer = DarkAzureContainer,
    onPrimaryContainer = DarkSoftBlue,
    secondary = DarkPositiveGreen,
    onSecondary = PureWhite,
    secondaryContainer = DarkMintContainer,
    onSecondaryContainer = DarkPositiveGreen,
    tertiary = DarkIosOrange,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkInputSurface,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkCardSurface,
    surfaceContainer = DarkCardSurface,
    surfaceContainerHigh = DarkCardElevated,
    surfaceContainerHighest = DarkInputSurface,
    outline = DarkGlassHairlineRim,
    outlineVariant = DarkHairlineBorder,
    error = DarkNegativeRed,
    onError = PureWhite,
    errorContainer = DarkCoralContainer,
    onErrorContainer = DarkNegativeRed
)

private val ShiftlyLightColorScheme = lightColorScheme(
    primary = LightPrimaryBlue,
    onPrimary = PureWhite,
    primaryContainer = LightAzureContainer,
    onPrimaryContainer = LightSoftBlue,
    secondary = LightPositiveGreen,
    onSecondary = PureWhite,
    secondaryContainer = LightMintContainer,
    onSecondaryContainer = LightPositiveGreen,
    tertiary = LightIosOrange,
    onTertiary = PureWhite,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCardSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightInputSurface,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightBackground,
    surfaceContainerLow = LightSheetSurface,
    surfaceContainer = LightCardSurface,
    surfaceContainerHigh = LightCardElevated,
    surfaceContainerHighest = LightInputSurface,
    outline = LightGlassHairlineRim,
    outlineVariant = LightHairlineBorder,
    error = LightNegativeRed,
    onError = PureWhite,
    errorContainer = LightCoralContainer,
    onErrorContainer = LightNegativeRed
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftlyTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    val shiftlyColors = if (isDark) DarkShiftlyColors else LightShiftlyColors
    val materialColorScheme = if (isDark) ShiftlyDarkColorScheme else ShiftlyLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window
            if (window != null) {
                window.decorView.setBackgroundColor(shiftlyColors.background.toArgb())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalShiftlyColors provides shiftlyColors,
        LocalRippleConfiguration provides null
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = ShiftlyTypography,
            content = content
        )
    }
}

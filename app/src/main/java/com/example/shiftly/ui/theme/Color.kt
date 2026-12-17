package com.example.shiftly.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Invariant white for text/icons placed directly on solid colored accents (buttons, FAB, badges)
val PureWhite = Color(0xFFFFFFFF)

// =============================================================================
// Dark Mode — Pitch-Black OLED Palette
// =============================================================================
internal val DarkBackground = Color(0xFF000000)
internal val DarkCardSurface = Color(0xFF0E0E11)
internal val DarkCardElevated = Color(0xFF151519)
internal val DarkSheetSurface = Color(0xFF0A0A0C)
internal val DarkInputSurface = Color(0xFF18181D)
internal val DarkHairlineBorder = Color(0xFF222229)
internal val DarkInputBorder = Color(0xFF2A2A33)
internal val DarkGlassHairlineRim = Color(0x14FFFFFF)
internal val DarkDisabledContent = Color(0xFF5A5D66)
internal val DarkSwitchOffTrack = Color(0xFF222229)
internal val DarkTextPrimary = Color(0xFFF3F4F6)
internal val DarkTextSecondary = Color(0xFF8A8A93)
internal val DarkTextSecondaryStrong = Color(0xFFA8ABB5)
internal val DarkPrimaryBlue = Color(0xFF1D4ED8)
internal val DarkPrimaryBlueBorder = Color(0xFF275CE0)
internal val DarkSoftBlue = Color(0xFF5A8DF0)
internal val DarkAzureContainer = Color(0xFF0F1B30)
internal val DarkPositiveGreen = Color(0xFF1F9D68)
internal val DarkMintContainer = Color(0xFF0C2119)
internal val DarkNightDiffPurple = Color(0xFF7C58C9)
internal val DarkNegativeRed = Color(0xFFC93B4B)
internal val DarkCoralContainer = Color(0xFF261116)
internal val DarkIosOrange = Color(0xFFC9821E)
internal val DarkIosOrangeContainer = Color(0xFF24190A)

// =============================================================================
// Light Mode — Eye-Comfort Alabaster & Soft Paper Palette
// Designed to prevent screen glare, pure-black halation, and washed-out pastels:
// - Soft mist canvas (#F3F4F6) instead of blinding #FFFFFF
// - Gentle warm-neutral paper cards (#FAFBFD) with subtle hairline borders (#DDE2EB)
// - Deep slate charcoal ink (#1A1F2B) instead of harsh #000000
// - WCAG AA/AAA tuned semantic accents for comfortable extended reading
// =============================================================================
internal val LightBackground = Color(0xFFF3F4F6)
internal val LightCardSurface = Color(0xFFFAFBFD)
internal val LightCardElevated = Color(0xFFEEF1F6)
internal val LightSheetSurface = Color(0xFFF8F9FB)
internal val LightInputSurface = Color(0xFFEAEEF4)
internal val LightHairlineBorder = Color(0xFFDDE2EB)
internal val LightInputBorder = Color(0xFFCDD4E0)
internal val LightGlassHairlineRim = Color(0x181A2233)
internal val LightDisabledContent = Color(0xFF98A1B2)
internal val LightSwitchOffTrack = Color(0xFFD0D6E2)
internal val LightTextPrimary = Color(0xFF1A1F2B)
internal val LightTextSecondary = Color(0xFF5A6374)
internal val LightTextSecondaryStrong = Color(0xFF424B5C)
internal val LightPrimaryBlue = Color(0xFF1E54D6)
internal val LightPrimaryBlueBorder = Color(0xFF1A49BF)
internal val LightSoftBlue = Color(0xFF1B52C6)
internal val LightAzureContainer = Color(0xFFE6EEFC)
internal val LightPositiveGreen = Color(0xFF137A50)
internal val LightMintContainer = Color(0xFFE4F5EC)
internal val LightNightDiffPurple = Color(0xFF643FB5)
internal val LightNegativeRed = Color(0xFFBE2E40)
internal val LightCoralContainer = Color(0xFFFCE9EC)
internal val LightIosOrange = Color(0xFFA86209)
internal val LightIosOrangeContainer = Color(0xFFFDF1DF)

// =============================================================================
// Shiftly Semantic Theme Palette
// =============================================================================
@Immutable
data class ShiftlyColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val sheetSurface: Color,
    val inputSurface: Color,
    val border: Color,
    val inputBorder: Color,
    val hairlineRim: Color,
    val disabledContent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textSecondaryStrong: Color,
    val textMuted: Color,
    val azurePrimary: Color,
    val azurePrimaryBorder: Color,
    val azureAccent: Color,
    val azureInk: Color,
    val azureContainer: Color,
    val navActivePillFill: Color,
    val mintBright: Color,
    val mintInk: Color,
    val mintTextOnSurface: Color,
    val mintContainer: Color,
    val nightDiffPurple: Color,
    val coralBright: Color,
    val coralInk: Color,
    val coralTextOnSurface: Color,
    val coralContainer: Color,
    val iosOrange: Color,
    val orangeContainer: Color,
    val switchOffTrack: Color,
    val iconNeutral: Color,
    val iconNeutralContainer: Color,
    val onAzurePrimary: Color = PureWhite,
    val onAccent: Color = PureWhite,
    val scrim: Color,
    val dragHandle: Color,
    val progressTrack: Color
) {
    companion object {
        val current: ShiftlyColors
            @Composable
            @ReadOnlyComposable
            get() = LocalShiftlyColors.current
    }
}

val DarkShiftlyColors = ShiftlyColors(
    isDark = true,
    background = DarkBackground,
    surface = DarkCardSurface,
    card = DarkCardSurface,
    cardElevated = DarkCardElevated,
    sheetSurface = DarkSheetSurface,
    inputSurface = DarkInputSurface,
    border = DarkHairlineBorder,
    inputBorder = DarkInputBorder,
    hairlineRim = DarkGlassHairlineRim,
    disabledContent = DarkDisabledContent,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textSecondaryStrong = DarkTextSecondaryStrong,
    textMuted = DarkTextSecondary,
    azurePrimary = DarkPrimaryBlue,
    azurePrimaryBorder = DarkPrimaryBlueBorder,
    azureAccent = DarkSoftBlue,
    azureInk = DarkSoftBlue,
    azureContainer = DarkAzureContainer,
    navActivePillFill = DarkSoftBlue.copy(alpha = 0.14f),
    mintBright = DarkPositiveGreen,
    mintInk = DarkPositiveGreen,
    mintTextOnSurface = DarkPositiveGreen,
    mintContainer = DarkMintContainer,
    nightDiffPurple = DarkNightDiffPurple,
    coralBright = DarkNegativeRed,
    coralInk = DarkNegativeRed,
    coralTextOnSurface = DarkNegativeRed,
    coralContainer = DarkCoralContainer,
    iosOrange = DarkIosOrange,
    orangeContainer = DarkIosOrangeContainer,
    switchOffTrack = DarkSwitchOffTrack,
    iconNeutral = DarkTextPrimary,
    iconNeutralContainer = DarkInputSurface,
    onAzurePrimary = PureWhite,
    onAccent = PureWhite,
    scrim = Color.Black.copy(alpha = 0.60f),
    dragHandle = Color.White.copy(alpha = 0.28f),
    progressTrack = Color.White.copy(alpha = 0.14f)
)

val LightShiftlyColors = ShiftlyColors(
    isDark = false,
    background = LightBackground,
    surface = LightCardSurface,
    card = LightCardSurface,
    cardElevated = LightCardElevated,
    sheetSurface = LightSheetSurface,
    inputSurface = LightInputSurface,
    border = LightHairlineBorder,
    inputBorder = LightInputBorder,
    hairlineRim = LightGlassHairlineRim,
    disabledContent = LightDisabledContent,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textSecondaryStrong = LightTextSecondaryStrong,
    textMuted = LightTextSecondary,
    azurePrimary = LightPrimaryBlue,
    azurePrimaryBorder = LightPrimaryBlueBorder,
    azureAccent = LightSoftBlue,
    azureInk = LightSoftBlue,
    azureContainer = LightAzureContainer,
    navActivePillFill = LightSoftBlue.copy(alpha = 0.12f),
    mintBright = LightPositiveGreen,
    mintInk = LightPositiveGreen,
    mintTextOnSurface = LightPositiveGreen,
    mintContainer = LightMintContainer,
    nightDiffPurple = LightNightDiffPurple,
    coralBright = LightNegativeRed,
    coralInk = LightNegativeRed,
    coralTextOnSurface = LightNegativeRed,
    coralContainer = LightCoralContainer,
    iosOrange = LightIosOrange,
    orangeContainer = LightIosOrangeContainer,
    switchOffTrack = LightSwitchOffTrack,
    iconNeutral = LightTextPrimary,
    iconNeutralContainer = LightInputSurface,
    onAzurePrimary = PureWhite,
    onAccent = PureWhite,
    scrim = Color(0xFF0F141F).copy(alpha = 0.36f),
    dragHandle = LightTextPrimary.copy(alpha = 0.18f),
    progressTrack = LightTextPrimary.copy(alpha = 0.10f)
)

val LocalShiftlyColors = staticCompositionLocalOf { DarkShiftlyColors }

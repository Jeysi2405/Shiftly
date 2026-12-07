package com.example.shiftly.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Pitch-Black OLED Dark Surfaces & Separators
val ObsidianBackground = Color(0xFF000000)   // Pure pitch-black OLED canvas
val DarkBackground = ObsidianBackground      // Primary app background
val DarkSurface = Color(0xFF15171C)          // Grouped cards, secondary surfaces, sheets
val DarkCard = Color(0xFF15171C)             // Top-level cards on #000000
val DarkCardElevated = Color(0xFF20232A)     // Nested / elevated elements & cards inside sheets
val DarkSeparator = Color(0xFF2B2E36)        // Subtle structural handle tint
val DarkDisabledContainer = Color(0xFF20232A)
val DarkDisabledContent = Color(0xFF7C818C)
val DarkNavBar = Color(0xFF0D0D0F)
val DarkCollapsedTopBar = Color(0xEB000000)
val DarkSwitchOffTrack = Color(0xFF313540)
val DarkSwitchOnTrack = Color(0xFF254D8F)

// Dark Mode Text Hierarchy
val TextLightPrimary = Color(0xFFF5F6F8)     // Primary text
val TextLightSecondary = Color(0xFF989CA6)   // Secondary text
val TextLightMuted = Color(0xFF7C818C)       // Captions & placeholders

// System Accents
val AzurePrimaryButton = Color(0xFF0A84FF)   // Interactive blue
val AzureAccent = Color(0xFF0A84FF)          // Interactive blue
val AzureDarkContainer = Color(0xFF14273D)   // Subtle tinted blue container
val CyanAccentDark = Color(0xFF64D2FF)

// Core Neutrals
val PureWhite = Color(0xFFFFFFFF)

// Green: Income, Positive, Safe Progress
val MintBright = Color(0xFF30D158)
val MintTextOnBlue = Color(0xFF30D158)
val MintInkOnWhite = Color(0xFF30D158)
val MintSoftContainer = Color(0xFF14301D)

// Purple: Night Differential Pay & Hours
val NightDiffPurple = Color(0xFFBF5AF2)
val NightDiffPurpleContainer = Color(0xFF2D1B3B)

// Red: Expenses, Overtime, Destructive
val CoralBright = Color(0xFFFF453A)
val CoralTextOnBlue = Color(0xFFFF453A)
val CoralInkOnWhite = Color(0xFFFF453A)
val CoralSoftContainer = Color(0xFF3A1816)

// Orange: Highlights, Warnings, Secondary Categories
val IosOrange = Color(0xFFFF9F0A)
val IosOrangeContainer = Color(0xFF38260B)

// Azure Accent for Neutral / Split Bill Chips
val AzureInkOnWhite = AzureAccent

// =============================================================================
// Shiftly Pitch-Black Dark Palette
// =============================================================================
@Immutable
data class ShiftlyColors(
    val isDark: Boolean = true,
    val background: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val border: Color,
    val separator: Color,
    val cardBorder: Color,
    val disabledContainer: Color,
    val disabledContent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val azurePrimary: Color,
    val azureAccent: Color,
    val azureInk: Color,
    val azureContainer: Color,
    val mintBright: Color,
    val mintInk: Color,
    val mintTextOnSurface: Color,
    val mintContainer: Color,
    val nightDiffPurple: Color,
    val nightDiffPurpleContainer: Color,
    val coralBright: Color,
    val coralInk: Color,
    val coralTextOnSurface: Color,
    val coralContainer: Color,
    val iosOrange: Color,
    val orangeContainer: Color,
    val navIndicator: Color,
    val navBarSurface: Color,
    val collapsedTopBar: Color,
    val switchOffTrack: Color,
    val switchOnTrack: Color,
    val cyanAccent: Color,
    val iconNeutral: Color,
    val iconNeutralContainer: Color,
    val onAzurePrimary: Color = PureWhite,
    val onAccentDark: Color = PureWhite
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
    surface = DarkSurface,
    card = DarkCard,
    cardElevated = DarkCardElevated,
    border = DarkSeparator,
    separator = DarkSeparator,
    cardBorder = Color.Transparent,
    disabledContainer = DarkDisabledContainer,
    disabledContent = DarkDisabledContent,
    textPrimary = TextLightPrimary,
    textSecondary = TextLightSecondary,
    textMuted = TextLightMuted,
    azurePrimary = AzurePrimaryButton,
    azureAccent = AzureAccent,
    azureInk = AzureInkOnWhite,
    azureContainer = AzureDarkContainer,
    mintBright = MintBright,
    mintInk = MintInkOnWhite,
    mintTextOnSurface = MintTextOnBlue,
    mintContainer = MintSoftContainer,
    nightDiffPurple = NightDiffPurple,
    nightDiffPurpleContainer = NightDiffPurpleContainer,
    coralBright = CoralBright,
    coralInk = CoralInkOnWhite,
    coralTextOnSurface = CoralTextOnBlue,
    coralContainer = CoralSoftContainer,
    iosOrange = IosOrange,
    orangeContainer = IosOrangeContainer,
    navIndicator = AzureAccent,
    navBarSurface = DarkNavBar,
    collapsedTopBar = DarkCollapsedTopBar,
    switchOffTrack = DarkSwitchOffTrack,
    switchOnTrack = DarkSwitchOnTrack,
    cyanAccent = CyanAccentDark,
    iconNeutral = TextLightPrimary,
    iconNeutralContainer = DarkCardElevated,
    onAzurePrimary = PureWhite,
    onAccentDark = PureWhite
)

val LocalShiftlyColors = staticCompositionLocalOf { DarkShiftlyColors }

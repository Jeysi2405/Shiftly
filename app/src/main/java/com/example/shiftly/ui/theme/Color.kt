package com.example.shiftly.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Pitch-Black OLED Dark Surfaces & Separators
val ObsidianBackground = Color(0xFF000000)      // Pure pitch-black OLED canvas
val SlateSurface = Color(0xFF111216)            // Neutral dark graphite-charcoal cards & sheets
val SlateSurfaceVariant = Color(0xFF191B22)     // Nested / elevated neutral charcoal elements
val GlassHairlineRim = Color(0x1AFFFFFF)        // Subtle 10% white hairline glass rim
val NavBarHairlineRim = Color(0x24FFFFFF)       // Crisp 14% white hairline rim for floating nav bar

val DarkBackground = ObsidianBackground         // Primary app background
val DarkSurface = SlateSurface                  // Grouped cards, secondary surfaces, sheets
val DarkCard = SlateSurface                     // Top-level cards on #000000
val DarkCardElevated = SlateSurfaceVariant      // Nested / elevated elements & cards inside sheets
val DarkSeparator = Color(0xFF262932)           // Subtle structural handle tint
val DarkDisabledContainer = SlateSurfaceVariant
val DarkDisabledContent = Color(0xFF6B7280)
val DarkNavBar = SlateSurface
val DarkCollapsedTopBar = Color(0xEB000000)
val DarkSwitchOffTrack = Color(0xFF2D303A)
val DarkSwitchOnTrack = Color(0xFF1E3A6E)

// Softened Eye-Friendly Dark Mode Text Hierarchy
val TextPrimary = Color(0xFFF3F4F6)             // Soft off-white preventing OLED text halation
val TextSecondary = Color(0xFF9CA3AF)           // Balanced neutral gray for readable labels
val TextLightPrimary = TextPrimary
val TextLightSecondary = TextSecondary
val TextLightMuted = Color(0xFF6B7280)          // Captions & placeholders

// System Accents
val ElectricBlue = Color(0xFF3B82F6)            // Calm, consistent primary interactive accent
val SoftBlue = Color(0xFF60A5FA)                // Soft blue highlight & indicator accent
val AzurePrimaryButton = ElectricBlue
val AzureAccent = ElectricBlue
val AzureDarkContainer = Color(0xFF142238)      // Subtle tinted blue container
val CyanAccentDark = SoftBlue

// Core Neutrals
val PureWhite = Color(0xFFFFFFFF)

// Green: Income, Positive, Safe Progress (soft sage-emerald)
val EmeraldSuccess = Color(0xFF34D399)
val MintBright = EmeraldSuccess
val MintTextOnBlue = EmeraldSuccess
val MintInkOnWhite = EmeraldSuccess
val MintSoftContainer = Color(0xFF102A22)

// Purple: Night Differential Pay & Hours
val NightDiffPurple = Color(0xFFA78BFA)
val NightDiffPurpleContainer = Color(0xFF231C35)

// Red: Expenses, Overtime, Destructive (soft coral-rose)
val RoseAlert = Color(0xFFFB7185)
val CoralBright = RoseAlert
val CoralTextOnBlue = RoseAlert
val CoralInkOnWhite = RoseAlert
val CoralSoftContainer = Color(0xFF33171E)

// Orange: Highlights, Warnings, Secondary Categories
val IosOrange = Color(0xFFF59E0B)
val IosOrangeContainer = Color(0xFF33240C)

// Azure Accent for Neutral / Split Bill Chips
val AzureInkOnWhite = SoftBlue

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
    background = ObsidianBackground,
    surface = SlateSurface,
    card = SlateSurface,
    cardElevated = SlateSurfaceVariant,
    border = GlassHairlineRim,
    separator = DarkSeparator,
    cardBorder = GlassHairlineRim,
    disabledContainer = DarkDisabledContainer,
    disabledContent = DarkDisabledContent,
    textPrimary = TextPrimary,
    textSecondary = TextSecondary,
    textMuted = TextLightMuted,
    azurePrimary = ElectricBlue,
    azureAccent = ElectricBlue,
    azureInk = SoftBlue,
    azureContainer = AzureDarkContainer,
    mintBright = EmeraldSuccess,
    mintInk = EmeraldSuccess,
    mintTextOnSurface = EmeraldSuccess,
    mintContainer = MintSoftContainer,
    nightDiffPurple = NightDiffPurple,
    nightDiffPurpleContainer = NightDiffPurpleContainer,
    coralBright = RoseAlert,
    coralInk = RoseAlert,
    coralTextOnSurface = RoseAlert,
    coralContainer = CoralSoftContainer,
    iosOrange = IosOrange,
    orangeContainer = IosOrangeContainer,
    navIndicator = ElectricBlue,
    navBarSurface = SlateSurface,
    collapsedTopBar = DarkCollapsedTopBar,
    switchOffTrack = DarkSwitchOffTrack,
    switchOnTrack = DarkSwitchOnTrack,
    cyanAccent = SoftBlue,
    iconNeutral = TextPrimary,
    iconNeutralContainer = SlateSurfaceVariant,
    onAzurePrimary = PureWhite,
    onAccentDark = PureWhite
)

val LocalShiftlyColors = staticCompositionLocalOf { DarkShiftlyColors }

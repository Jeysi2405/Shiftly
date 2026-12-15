package com.example.shiftly.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Centralized Dark-Mode & Pitch-Black OLED Tokens
val Background = Color(0xFF000000)      // Main screen canvas
val CardSurface = Color(0xFF0E0E11)     // Outer cards, floating nav bar
val InputSurface = Color(0xFF18181D)    // Text fields, Cancel, and Close buttons
val PrimaryBlue = Color(0xFF1D4ED8)     // + FAB, Save, Save Pautang, Pay Loan, Check, + New
val PrimaryBlueBorder = Color(0xFF275CE0)
val PositiveGreen = Color(0xFF1F9D68)   // Income, shift pay, and paid amounts
val NegativeRed = Color(0xFFC93B4B)     // Expenses, overdue warnings, and delete actions
val MutedText = Color(0xFF8A8A93)       // Field labels, dates, and secondary metadata

// Canonical OLED Surface, Border, Text & Action Tokens (shared across all screens)
val OledCanvasBlack = Color(0xFF000000)
val OledPureWhite = Color(0xFFFFFFFF)
val OledFlatSurface = CardSurface
val OledFlatSurfaceElevated = Color(0xFF151519)
val OledFlatSheetSurface = Color(0xFF0A0A0C)
val OledHairlineBorder = Color(0xFF222229)
val OledInputGray = InputSurface
val OledInputGrayBorder = Color(0xFF2A2A33)
val OledSecondaryFlat = MutedText
val OledSecondaryGlass = Color(0xFFA8ABB5)

val ShiftlySaveBlue = PrimaryBlue
val ShiftlyCloseRed = NegativeRed
val ShiftlyActionGreen = PositiveGreen

// Core Pitch-Black OLED Dark Surfaces & Separators
val ObsidianBackground = Background
val SlateSurface = CardSurface
val SlateSurfaceVariant = InputSurface
val GlassHairlineRim = Color(0x14FFFFFF)

val DarkSeparator = OledHairlineBorder
val DarkDisabledContent = Color(0xFF5A5D66)
val DarkSwitchOffTrack = Color(0xFF222229)

// Softened Eye-Friendly Dark Mode Text Hierarchy
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = MutedText

// System Accents
val ElectricBlue = PrimaryBlue
val SoftBlue = Color(0xFF5A8DF0)
val NavActivePillFill = SoftBlue.copy(alpha = 0.14f)
val AzureDarkContainer = Color(0xFF0F1B30)

// Core Neutrals
val PureWhite = Color(0xFFFFFFFF)

// Green: Income, Positive, Safe Progress
val EmeraldSuccess = PositiveGreen
val MintSoftContainer = Color(0xFF0C2119)

// Purple: Night Differential Pay & Hours
val NightDiffPurple = Color(0xFF7C58C9)

// Red: Expenses, Overtime, Destructive
val RoseAlert = NegativeRed
val CoralSoftContainer = Color(0xFF261116)

// Orange: Highlights, Warnings, Secondary Categories
val IosOrange = Color(0xFFC9821E)
val IosOrangeContainer = Color(0xFF24190A)

// =============================================================================
// Shiftly Pitch-Black Dark Palette
// =============================================================================
@Immutable
data class ShiftlyColors(
    val background: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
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
    val coralBright: Color,
    val coralInk: Color,
    val coralTextOnSurface: Color,
    val coralContainer: Color,
    val iosOrange: Color,
    val orangeContainer: Color,
    val switchOffTrack: Color,
    val iconNeutral: Color,
    val iconNeutralContainer: Color,
    val onAzurePrimary: Color = PureWhite
) {
    companion object {
        val current: ShiftlyColors
            @Composable
            @ReadOnlyComposable
            get() = LocalShiftlyColors.current
    }
}

val DarkShiftlyColors = ShiftlyColors(
    background = Background,
    surface = CardSurface,
    card = CardSurface,
    cardElevated = InputSurface,
    disabledContent = DarkDisabledContent,
    textPrimary = TextPrimary,
    textSecondary = MutedText,
    textMuted = MutedText,
    azurePrimary = PrimaryBlue,
    azureAccent = SoftBlue,
    azureInk = SoftBlue,
    azureContainer = AzureDarkContainer,
    mintBright = PositiveGreen,
    mintInk = PositiveGreen,
    mintTextOnSurface = PositiveGreen,
    mintContainer = MintSoftContainer,
    nightDiffPurple = NightDiffPurple,
    coralBright = NegativeRed,
    coralInk = NegativeRed,
    coralTextOnSurface = NegativeRed,
    coralContainer = CoralSoftContainer,
    iosOrange = IosOrange,
    orangeContainer = IosOrangeContainer,
    switchOffTrack = DarkSwitchOffTrack,
    iconNeutral = TextPrimary,
    iconNeutralContainer = InputSurface,
    onAzurePrimary = PureWhite
)

val LocalShiftlyColors = staticCompositionLocalOf { DarkShiftlyColors }

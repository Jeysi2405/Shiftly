package com.example.shiftly.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Centralized Dark-Mode & Pitch-Black OLED Tokens
val Background = Color(0xFF000000)      // Main screen canvas
val CardSurface = Color(0xFF141416)     // Outer cards, bottom sheets, floating nav bar
val InputSurface = Color(0xFF242428)    // Text fields, Cancel, and Close buttons
val PrimaryBlue = Color(0xFF2563EB)     // + FAB, Save, Save Pautang, Pay Loan, Check, + New
val PositiveGreen = Color(0xFF22C55E)   // Income, shift pay, and paid amounts
val NegativeRed = Color(0xFFEF4444)     // Expenses, overdue warnings, and delete actions
val MutedText = Color(0xFF8E8E93)       // Field labels, dates, and secondary metadata

// Canonical OLED Surface, Border, Text & Action Tokens (shared across all screens)
val OledCanvasBlack = Color(0xFF000000)
val OledPureWhite = Color(0xFFFFFFFF)
val OledFlatSurface = Color(0xFF111111)
val OledFlatSurfaceElevated = Color(0xFF1A1A1A)
val OledFlatSheetSurface = Color(0xFF0C0C0E)
val OledHairlineBorder = Color(0xFF2E2E2E)
val OledInputGray = Color(0xFF242428)
val OledInputGrayBorder = Color(0xFF3A3D47)
val OledSecondaryFlat = Color(0xFFA3A3A3)
val OledSecondaryGlass = Color(0xFFCBD5E1)

val ShiftlySaveBlue = Color(0xFF2563EB)
val ShiftlyCloseRed = Color(0xFFDC2626)
val ShiftlyActionGreen = Color(0xFF16A34A)

// Core Pitch-Black OLED Dark Surfaces & Separators
val ObsidianBackground = Background
val SlateSurface = CardSurface
val SlateSurfaceVariant = InputSurface
val GlassHairlineRim = Color(0x1AFFFFFF)

val DarkSeparator = Color(0xFF262932)
val DarkDisabledContent = Color(0xFF6B7280)
val DarkSwitchOffTrack = Color(0xFF2D303A)

// Softened Eye-Friendly Dark Mode Text Hierarchy
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = MutedText

// System Accents
val ElectricBlue = PrimaryBlue
val SoftBlue = Color(0xFF60A5FA)
val AzureDarkContainer = Color(0xFF142238)

// Core Neutrals
val PureWhite = Color(0xFFFFFFFF)

// Green: Income, Positive, Safe Progress
val EmeraldSuccess = PositiveGreen
val MintSoftContainer = Color(0xFF102A22)

// Purple: Night Differential Pay & Hours
val NightDiffPurple = Color(0xFFA78BFA)

// Red: Expenses, Overtime, Destructive
val RoseAlert = NegativeRed
val CoralSoftContainer = Color(0xFF33171E)

// Orange: Highlights, Warnings, Secondary Categories
val IosOrange = Color(0xFFF59E0B)
val IosOrangeContainer = Color(0xFF33240C)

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
    azureAccent = PrimaryBlue,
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

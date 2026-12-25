package com.example.shiftly.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Invariant white for text/icons placed directly on solid colored accents (buttons, FAB, badges)
val PureWhite = Color(0xFFFFFFFF)

// =============================================================================
// Brand Accent Palette — Sampled directly from the Shifty Azure Tiles App Logo
// Diagonal electric azure (#1767FE) -> royal cobalt (#0347CD) + frosted tile (#D2DEF8)
// =============================================================================
val LogoAzureBright = Color(0xFF1767FE)
val LogoAzureMid = Color(0xFF1461F5)
val LogoCobaltDeep = Color(0xFF0347CD)
val LogoFrostTile = Color(0xFFD2DEF8)

// =============================================================================
// Dark Mode — Dimensional OLED Obsidian Palette (layered surfaces from darkest -> lightest)
//   background (#050507) < sheet (#0E0E12) < card (#15151A top-lit) < input (#1C1C22) < controlTrack (#23232A)
// =============================================================================
internal val DarkBackground = Color(0xFF050507)
internal val DarkSheetSurface = Color(0xFF0E0E12)
internal val DarkCardSurface = Color(0xFF15151A)
internal val DarkCardTopFace = Color(0xFF1C1C23)
internal val DarkCardBottomFace = Color(0xFF121217)
internal val DarkInputSurface = Color(0xFF1C1C22)
internal val DarkCardElevated = Color(0xFF23232B)
internal val DarkControlTrack = Color(0xFF24242C)
internal val DarkDivider = Color.White.copy(alpha = 0.08f)
internal val DarkCardOutline = Color.White.copy(alpha = 0.11f)
internal val DarkInputOutline = Color.White.copy(alpha = 0.09f)
internal val DarkHairlineBorder = Color(0xFF2A2A30)
internal val DarkInputBorder = Color(0xFF313138)
internal val DarkGlassHairlineRim = Color(0x1EFFFFFF)
internal val DarkDisabledContent = Color(0xFF5A5D66)
internal val DarkSwitchOffTrack = Color(0xFF2E2E38)
internal val DarkTextPrimary = Color(0xFFF3F4F6)
internal val DarkTextSecondary = Color(0xFF8A8A93)
internal val DarkTextSecondaryStrong = Color(0xFFA8ABB5)
internal val DarkPrimaryBlue = LogoAzureMid
internal val DarkSoftBlue = Color(0xFF5B93FF)
internal val DarkAzureContainer = Color(0xFF0C1A36)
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
// - Soft off-white canvas (#F3F4F6) with crisp white cards & sheets (#FFFFFF)
// - Deep slate charcoal ink (#1A1F2B) instead of harsh #000000
// - WCAG AA/AAA tuned semantic accents for comfortable extended reading
// =============================================================================
internal val LightBackground = Color(0xFFF3F4F7)
internal val LightCardSurface = PureWhite
internal val LightCardElevated = Color(0xFFF6F7F9)
internal val LightSheetSurface = PureWhite
internal val LightInputSurface = Color(0xFFF0F2F5)
internal val LightControlTrack = Color(0xFFEAEDF2)
internal val LightDivider = Color(0xFF1A2233).copy(alpha = 0.09f)
internal val LightCardOutline = Color(0xFF1A2233).copy(alpha = 0.13f)
internal val LightInputOutline = Color(0xFF1A2233).copy(alpha = 0.09f)
internal val LightHairlineBorder = Color(0xFFDCDFE6)
internal val LightInputBorder = Color(0xFFD0D4DE)
internal val LightGlassHairlineRim = Color(0x1C1A2233)
internal val LightDisabledContent = Color(0xFF98A1B2)
internal val LightSwitchOffTrack = Color(0xFFC5CCD9)
internal val LightTextPrimary = Color(0xFF1A1F2B)
internal val LightTextSecondary = Color(0xFF5A6374)
internal val LightTextSecondaryStrong = Color(0xFF424B5C)
internal val LightPrimaryBlue = LogoAzureMid
internal val LightSoftBlue = Color(0xFF0E53DB)
internal val LightAzureContainer = Color(0xFFE3ECFD)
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
    val controlTrack: Color,
    val divider: Color,
    val cardOutline: Color,
    val inputOutline: Color,
    val border: Color,
    val inputBorder: Color,
    val hairlineRim: Color,
    val disabledContent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textSecondaryStrong: Color,
    val textMuted: Color,
    val azurePrimary: Color,
    val azureAccent: Color,
    val azureInk: Color,
    val azureContainer: Color,
    val accentGradientStart: Color,
    val accentGradientEnd: Color,
    val accentFrost: Color,
    val navActivePillFill: Color,
    val navBarActivePill: Color,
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
    val progressTrack: Color,
    val shadowAmbient: Color,
    val shadowSpot: Color
) {
    /** Signature diagonal Azure-to-Cobalt logo gradient (top-left #1767FE -> bottom-right #0347CD). */
    fun accentBrush(): Brush = Brush.linearGradient(
        colors = listOf(accentGradientStart, accentGradientEnd)
    )

    /** Horizontal logo gradient for linear bars and active fills. */
    fun accentHorizontalBrush(): Brush = Brush.horizontalGradient(
        colors = listOf(accentGradientEnd, accentGradientStart)
    )

    /** Subtle top-lit surface sheen in Dark mode for tactile card depth; solid crisp white in Light mode. */
    fun cardSurfaceBrush(containerColor: Color = card): Brush =
        if (isDark && containerColor == card) {
            Brush.verticalGradient(colors = listOf(DarkCardTopFace, DarkCardBottomFace))
        } else {
            androidx.compose.ui.graphics.SolidColor(containerColor)
        }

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
    controlTrack = DarkControlTrack,
    divider = DarkDivider,
    cardOutline = DarkCardOutline,
    inputOutline = DarkInputOutline,
    border = DarkHairlineBorder,
    inputBorder = DarkInputBorder,
    hairlineRim = DarkGlassHairlineRim,
    disabledContent = DarkDisabledContent,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textSecondaryStrong = DarkTextSecondaryStrong,
    textMuted = DarkTextSecondary,
    azurePrimary = DarkPrimaryBlue,
    azureAccent = DarkSoftBlue,
    azureInk = DarkSoftBlue,
    azureContainer = DarkAzureContainer,
    accentGradientStart = LogoAzureBright,
    accentGradientEnd = LogoCobaltDeep,
    accentFrost = Color(0xFF8AB4FF),
    navActivePillFill = LogoAzureBright.copy(alpha = 0.16f),
    navBarActivePill = Color(0xFF0E1D3B),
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
    iconNeutral = PureWhite,
    iconNeutralContainer = DarkInputSurface,
    onAzurePrimary = PureWhite,
    onAccent = PureWhite,
    scrim = Color.Black.copy(alpha = 0.60f),
    dragHandle = Color.White.copy(alpha = 0.28f),
    progressTrack = Color.White.copy(alpha = 0.14f),
    shadowAmbient = Color(0xCC000000),
    shadowSpot = Color(0xFF000000)
)

val LightShiftlyColors = ShiftlyColors(
    isDark = false,
    background = LightBackground,
    surface = LightCardSurface,
    card = LightCardSurface,
    cardElevated = LightCardElevated,
    sheetSurface = LightSheetSurface,
    inputSurface = LightInputSurface,
    controlTrack = LightControlTrack,
    divider = LightDivider,
    cardOutline = LightCardOutline,
    inputOutline = LightInputOutline,
    border = LightHairlineBorder,
    inputBorder = LightInputBorder,
    hairlineRim = LightGlassHairlineRim,
    disabledContent = LightDisabledContent,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textSecondaryStrong = LightTextSecondaryStrong,
    textMuted = LightTextSecondary,
    azurePrimary = LightPrimaryBlue,
    azureAccent = LightSoftBlue,
    azureInk = LightSoftBlue,
    azureContainer = LightAzureContainer,
    accentGradientStart = LogoAzureBright,
    accentGradientEnd = LogoCobaltDeep,
    accentFrost = LogoFrostTile,
    navActivePillFill = LogoFrostTile.copy(alpha = 0.65f),
    navBarActivePill = LogoFrostTile.copy(alpha = 0.55f),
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
    progressTrack = LightTextPrimary.copy(alpha = 0.10f),
    shadowAmbient = Color(0x731A2233),
    shadowSpot = Color(0xB31A2233)
)

val LocalShiftlyColors = staticCompositionLocalOf { DarkShiftlyColors }

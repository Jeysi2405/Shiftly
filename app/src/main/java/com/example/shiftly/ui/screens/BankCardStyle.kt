package com.example.shiftly.ui.screens

import androidx.core.graphics.toColorInt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import java.util.Locale
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyShapes

enum class CardStyleMode(val key: String, val label: String) {
    SOLID("SOLID", "Solid"),
    GRADIENT("GRADIENT", "Gradient");

    companion object {
        fun fromKey(key: String?): CardStyleMode =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: GRADIENT
    }
}

enum class CardGradientDirection(val key: String, val label: String) {
    DIAGONAL("DIAGONAL", "Diagonal"),
    HORIZONTAL("HORIZONTAL", "Horizontal"),
    VERTICAL("VERTICAL", "Vertical");

    companion object {
        fun fromKey(key: String?): CardGradientDirection =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: DIAGONAL
    }
}

enum class CardFinish(val key: String, val label: String) {
    MATTE("MATTE", "Matte"),
    GLASS("GLASS", "Soft glass"),
    MINIMAL("MINIMAL", "Minimal");

    companion object {
        fun fromKey(key: String?): CardFinish =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MATTE
    }
}

enum class CardTextColorMode(val key: String, val label: String) {
    AUTO("AUTO", "Auto"),
    LIGHT("LIGHT", "Light"),
    DARK("DARK", "Dark");

    companion object {
        fun fromKey(key: String?): CardTextColorMode =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: AUTO
    }
}

data class BankCardStyleSpec(
    val themeKey: String = BankCardTheme.NAVY.key,
    val styleMode: CardStyleMode = CardStyleMode.GRADIENT,
    val primaryColorHex: String = "",
    val secondaryColorHex: String = "",
    val gradientDirection: CardGradientDirection = CardGradientDirection.DIAGONAL,
    val cardFinish: CardFinish = CardFinish.MATTE,
    val textColorMode: CardTextColorMode = CardTextColorMode.AUTO
) {
    val presetTheme: BankCardTheme
        get() = BankCardTheme.fromKey(themeKey)

    val startColor: Color
        get() = parseHexColor(primaryColorHex) ?: presetTheme.start

    val endColor: Color
        get() = if (styleMode == CardStyleMode.SOLID) {
            startColor
        } else {
            parseHexColor(secondaryColorHex) ?: presetTheme.end
        }

    fun resolvedBrush(): Brush {
        val c1 = startColor
        val c2 = endColor
        return when {
            styleMode == CardStyleMode.SOLID -> SolidColor(c1)
            gradientDirection == CardGradientDirection.HORIZONTAL -> Brush.horizontalGradient(listOf(c1, c2))
            gradientDirection == CardGradientDirection.VERTICAL -> Brush.verticalGradient(listOf(c1, c2))
            else -> Brush.linearGradient(listOf(c1, c2))
        }
    }

    /** Returns true if dark text should be used on this card background for legibility. */
    fun useDarkText(): Boolean = when (textColorMode) {
        CardTextColorMode.DARK -> true
        CardTextColorMode.LIGHT -> false
        CardTextColorMode.AUTO -> {
            val avgLuminance = if (styleMode == CardStyleMode.SOLID) {
                startColor.luminance()
            } else {
                (startColor.luminance() + endColor.luminance()) * 0.5f
            }
            avgLuminance > 0.48f
        }
    }

    fun contentColor(): Color = if (useDarkText()) Color(0xFF0E1015) else Color.White

    fun secondaryContentColor(): Color =
        if (useDarkText()) Color(0xFF0E1015).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.78f)

    fun chipSurfaceColor(): Color =
        if (useDarkText()) Color(0xFF0E1015).copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.22f)

    fun pillSurfaceColor(): Color =
        if (useDarkText()) Color(0xFF0E1015).copy(alpha = 0.10f) else Color.White.copy(alpha = 0.14f)

    fun accentColor(): Color = if (parseHexColor(primaryColorHex) != null) {
        if (useDarkText()) Color(0xFF1D4ED8) else Color(0xFF93C5FD)
    } else {
        presetTheme.accent
    }

    companion object {
        fun fromCard(card: BankCardEntity): BankCardStyleSpec {
            val matchedBrand = BankBrandCatalog.match(card.bankName)
            if (matchedBrand != null && !matchedBrand.allowsColorCustomization) {
                return matchedBrand.defaultCardStyle()
            }
            if (matchedBrand != null && card.primaryColorHex.isBlank()) {
                return matchedBrand.defaultCardStyle()
            }
            return BankCardStyleSpec(
                themeKey = card.colorTheme,
                styleMode = CardStyleMode.fromKey(card.styleMode),
                primaryColorHex = card.primaryColorHex,
                secondaryColorHex = card.secondaryColorHex,
                gradientDirection = CardGradientDirection.fromKey(card.gradientDirection),
                cardFinish = CardFinish.fromKey(card.cardFinish),
                textColorMode = CardTextColorMode.fromKey(card.textColorMode)
            )
        }

        fun fromPreset(theme: BankCardTheme): BankCardStyleSpec = BankCardStyleSpec(
            themeKey = theme.key,
            styleMode = CardStyleMode.GRADIENT,
            primaryColorHex = "",
            secondaryColorHex = "",
            gradientDirection = CardGradientDirection.DIAGONAL,
            cardFinish = CardFinish.MATTE,
            textColorMode = CardTextColorMode.AUTO
        )
    }
}

internal fun Color.toHexString(): String {
    val rgb = toArgb() and 0xFFFFFF
    return String.format(Locale.US, "#%06X", rgb)
}

internal fun parseHexColor(raw: String?): Color? {
    if (raw.isNullOrBlank()) return null
    val cleaned = raw.trim().removePrefix("#").uppercase(Locale.US)
    if (cleaned.length != 6 || !cleaned.all { it in '0'..'9' || it in 'A'..'F' }) return null
    return runCatching {
        Color("#$cleaned".toColorInt())
    }.getOrNull()
}

@Composable
internal fun CardFinishOverlay(
    finish: CardFinish,
    useDarkText: Boolean,
    modifier: Modifier = Modifier
) {
    when (finish) {
        CardFinish.MATTE -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (useDarkText) 0.14f else 0.06f),
                            Color.Transparent,
                            Color.Black.copy(alpha = if (useDarkText) 0.06f else 0.18f)
                        )
                    )
                )
            }
        }
        CardFinish.GLASS -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (useDarkText) 0.34f else 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.08f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.08f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (useDarkText) 0.20f else 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.90f, size.height * 0.88f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.90f, size.height * 0.88f),
                    radius = size.width * 0.55f
                )
            }
        }
        CardFinish.MINIMAL -> {
            // Deliberately clean, flat color without overlays.
        }
    }
}

@Composable
internal fun BankCardPreviewFace(
    bankName: String,
    balanceDisplay: String,
    cardholderName: String,
    last4: String,
    style: BankCardStyleSpec,
    modifier: Modifier = Modifier
) {
    val contentColor = style.contentColor()
    val secondaryColor = style.secondaryContentColor()
    val displayBank = bankName.trim().ifBlank { "Bank or wallet" }
    val displayLast4 = last4.trim().takeLast(4).ifBlank { "××××" }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(ShiftlyShapes.Card)
            .background(style.resolvedBrush())
            .shiftlyCardDepthOutline(ShiftlyShapes.Card)
    ) {
        CardFinishOverlay(finish = style.cardFinish, useDarkText = style.useDarkText())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val matchedBrand = remember(bankName) { BankBrandCatalog.match(bankName) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (matchedBrand != null) {
                        BankBrandLogo(
                            bankName = bankName,
                            size = 26.dp,
                            cornerRadius = 7.dp,
                            borderColor = if (style.useDarkText()) {
                                Color(0xFF0E1015).copy(alpha = 0.16f)
                            } else {
                                Color.White.copy(alpha = 0.28f)
                            }
                        )
                    }
                    Text(
                        text = displayBank,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (cardholderName.isNotBlank()) {
                    Text(
                        text = cardholderName.trim(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = secondaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = balanceDisplay,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "×××× $displayLast4",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = secondaryColor
                )
            }
        }
    }
}

internal val STANDARD_CARD_COLORS = listOf(
    Color(0xFF0057E7), // Blue
    Color(0xFF000080), // Navy
    Color(0xFF0F766E), // Teal
    Color(0xFF16A34A), // Green
    Color(0xFF7C3AED), // Purple
    Color(0xFFDC2626), // Red
    Color(0xFFEA580C), // Orange
    Color(0xFF475569), // Slate
    Color(0xFF222222), // Dark Gray
    Color(0xFF000000)  // Black
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CardColorPickerSheet(
    initialStyle: BankCardStyleSpec,
    previewBankName: String,
    previewBalanceDisplay: String,
    previewCardholderName: String,
    previewLast4: String,
    onDismiss: () -> Unit,
    onApply: (BankCardStyleSpec) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val showTopFade by remember { derivedStateOf { scrollState.value > 4 } }

    val sheetBackground = colors.sheetSurface
    var primaryColor by remember { mutableStateOf(initialStyle.startColor) }

    val draftStyle = BankCardStyleSpec(
        themeKey = initialStyle.themeKey,
        styleMode = CardStyleMode.SOLID,
        primaryColorHex = primaryColor.toHexString(),
        secondaryColorHex = primaryColor.toHexString(),
        gradientDirection = CardGradientDirection.DIAGONAL,
        cardFinish = CardFinish.MINIMAL,
        textColorMode = CardTextColorMode.AUTO
    )

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        scrollable = false,
        horizontalPadding = 0.dp,
        topPadding = 12.dp,
        bottomPadding = 0.dp,
        verticalSpacing = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Sticky header with smooth fade
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Card color",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.textPrimary
                    )
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Close",
                            tint = colors.iconNeutral
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BankCardPreviewFace(
                        bankName = previewBankName,
                        balanceDisplay = previewBalanceDisplay,
                        cardholderName = previewCardholderName,
                        last4 = previewLast4,
                        style = draftStyle
                    )

                    // Standard solid colors grid (2 neat rows of 5)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        STANDARD_CARD_COLORS.chunked(5).forEach { rowColors ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowColors.forEach { swatch ->
                                    val isSelected = primaryColor.toHexString()
                                        .equals(swatch.toHexString(), ignoreCase = true)
                                    val ringColor = colors.textPrimary
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable(role = Role.RadioButton) {
                                                haptics.lightTick()
                                                primaryColor = swatch
                                            }
                                            .semantics {
                                                selected = isSelected
                                                contentDescription = swatch.toHexString()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(ringColor.copy(alpha = 0.25f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(swatch)
                                                )
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showTopFade) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(sheetBackground, Color.Transparent)
                                )
                            )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sheetBackground)
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 24.dp)
            ) {
                Button(
                    onClick = {
                        haptics.confirm()
                        onApply(draftStyle)
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.azurePrimary,
                        contentColor = colors.onAccent
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Apply color",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }
    }
}

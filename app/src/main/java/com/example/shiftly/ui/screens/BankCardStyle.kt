package com.example.shiftly.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.data.local.BankCardEntity
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import java.util.Locale
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.SpaceGroteskFontFamily
import com.example.shiftly.ui.theme.DmSansFontFamily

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

    val isCustom: Boolean
        get() = parseHexColor(primaryColorHex) != null ||
            (styleMode == CardStyleMode.GRADIENT && parseHexColor(secondaryColorHex) != null) ||
            styleMode == CardStyleMode.SOLID ||
            gradientDirection != CardGradientDirection.DIAGONAL ||
            cardFinish != CardFinish.MATTE ||
            textColorMode != CardTextColorMode.AUTO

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
        fun fromCard(card: BankCardEntity): BankCardStyleSpec = BankCardStyleSpec(
            themeKey = card.colorTheme,
            styleMode = CardStyleMode.fromKey(card.styleMode),
            primaryColorHex = card.primaryColorHex,
            secondaryColorHex = card.secondaryColorHex,
            gradientDirection = CardGradientDirection.fromKey(card.gradientDirection),
            cardFinish = CardFinish.fromKey(card.cardFinish),
            textColorMode = CardTextColorMode.fromKey(card.textColorMode)
        )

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
        Color(AndroidColor.parseColor("#$cleaned"))
    }.getOrNull()
}

internal fun colorToHsv(color: Color): FloatArray {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), hsv)
    return hsv
}

internal fun hsvToColor(hue: Float, saturation: Float, value: Float): Color {
    val argb = AndroidColor.HSVToColor(
        floatArrayOf(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
    )
    return Color(argb)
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
    val displayLast4 = last4.trim().takeLast(4).ifBlank { "••••" }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(style.resolvedBrush())
    ) {
        CardFinishOverlay(finish = style.cardFinish, useDarkText = style.useDarkText())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displayBank,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (cardholderName.isNotBlank()) {
                    Text(
                        text = cardholderName.trim(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = DmSansFontFamily,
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
                        fontFamily = SpaceGroteskFontFamily,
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
                    text = "•••• $displayLast4",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = DmSansFontFamily,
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

private val STANDARD_CARD_COLORS = listOf(
    Color(0xFF000080), // Navy
    Color(0xFF1E3A8A), // Royal Blue
    Color(0xFF1D4ED8), // Cobalt
    Color(0xFF2563EB), // Azure
    Color(0xFF0284C7), // Sky Blue
    Color(0xFF0F766E), // Teal
    Color(0xFF059669), // Emerald
    Color(0xFF16A34A), // Green
    Color(0xFF4F46E5), // Indigo
    Color(0xFF7C3AED), // Violet
    Color(0xFF9333EA), // Purple
    Color(0xFFBE185D), // Rose
    Color(0xFFDC2626), // Red
    Color(0xFFEA580C), // Orange
    Color(0xFFD97706), // Amber
    Color(0xFF475569), // Slate
    Color(0xFF333333), // Charcoal
    Color(0xFF111827), // Obsidian
    Color(0xFF000000), // Black
    Color(0xFFF3F4F6)  // Light Gray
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
    val flatFill = colors.inputSurface
    val flatFillActive = if (colors.isDark) colors.cardElevated else colors.card

    var cardFinish by remember { mutableStateOf(initialStyle.cardFinish) }
    var textColorMode by remember { mutableStateOf(initialStyle.textColorMode) }
    var primaryColor by remember { mutableStateOf(initialStyle.startColor) }

    val draftStyle = BankCardStyleSpec(
        themeKey = initialStyle.themeKey,
        styleMode = CardStyleMode.SOLID,
        primaryColorHex = primaryColor.toHexString(),
        secondaryColorHex = primaryColor.toHexString(),
        gradientDirection = CardGradientDirection.DIAGONAL,
        cardFinish = cardFinish,
        textColorMode = textColorMode
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBackground,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.dragHandle)
            )
        },
        shape = SmokedSheetTopShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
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
                            fontFamily = SpaceGroteskFontFamily,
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
                            tint = colors.textSecondary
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

                    // Standard solid colors grid
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Solid color",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )
                        STANDARD_CARD_COLORS.chunked(5).forEach { rowColors ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowColors.forEach { swatch ->
                                    val isSelected = primaryColor.toHexString()
                                        .equals(swatch.toHexString(), ignoreCase = true)
                                    val ringColor = if (swatch.luminance() > 0.7f) Color(0xFF1D4ED8) else colors.textPrimary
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

                    // Finish
                    FlatOptionStrip(
                        title = "Finish",
                        options = CardFinish.entries,
                        selected = cardFinish,
                        labelFor = { it.label },
                        flatFill = flatFill,
                        activeFill = flatFillActive,
                        onSelect = {
                            haptics.lightTick()
                            cardFinish = it
                        }
                    )

                    // Text contrast toggle
                    FlatOptionStrip(
                        title = "Text color",
                        options = CardTextColorMode.entries,
                        selected = textColorMode,
                        labelFor = { it.label },
                        flatFill = flatFill,
                        activeFill = flatFillActive,
                        onSelect = {
                            haptics.lightTick()
                            textColorMode = it
                        }
                    )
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
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = {
                        haptics.lightTick()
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
                        .height(50.dp)
                ) {
                    Text(
                        text = "Apply color",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> FlatOptionStrip(
    title: String,
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    flatFill: Color,
    activeFill: Color,
    onSelect: (T) -> Unit
) {
    val colors = ShiftlyColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = colors.textSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(flatFill)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) activeFill else Color.Transparent)
                        .clickable(role = Role.Tab) { onSelect(option) }
                        .semantics { this.selected = isSelected },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(option),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = if (isSelected) colors.textPrimary else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HueSaturationPad(
    hue: Float,
    saturation: Float,
    value: Float,
    onChange: (hue: Float, saturation: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val hueColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .semantics { contentDescription = "Hue and saturation picker" }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val h = (offset.x / size.width).coerceIn(0f, 1f) * 360f
                    val s = (1f - (offset.y / size.height)).coerceIn(0f, 1f)
                    onChange(h, s)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val h = (change.position.x / size.width).coerceIn(0f, 1f) * 360f
                    val s = (1f - (change.position.y / size.height)).coerceIn(0f, 1f)
                    onChange(h, s)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                brush = Brush.horizontalGradient(hueColors),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color.White)
                ),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
            )
            if (value < 1f) {
                drawRoundRect(
                    color = Color.Black.copy(alpha = (1f - value).coerceIn(0f, 0.92f)),
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                )
            }
            val thumbX = (hue / 360f).coerceIn(0f, 1f) * size.width
            val thumbY = (1f - saturation).coerceIn(0f, 1f) * size.height
            val center = Offset(thumbX, thumbY)
            val preview = hsvToColor(hue, saturation, value)
            drawCircle(
                color = preview,
                radius = 11.dp.toPx(),
                center = center
            )
            drawCircle(
                color = if (preview.luminance() > 0.55f) Color.Black else Color.White,
                radius = 11.dp.toPx(),
                center = center,
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}

@Composable
private fun BrightnessBar(
    hue: Float,
    saturation: Float,
    value: Float,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .semantics { contentDescription = "Brightness slider" }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onChange((offset.x / size.width).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onChange((change.position.x / size.width).coerceIn(0f, 1f))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fullColor = hsvToColor(hue, saturation, 1f)
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFF0A0A0D), fullColor)),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
            val thumbX = value.coerceIn(0f, 1f) * size.width
            val clampedX = thumbX.coerceIn(size.height / 2f, size.width - size.height / 2f)
            val center = Offset(clampedX, size.height / 2f)
            val current = hsvToColor(hue, saturation, value)
            drawCircle(
                color = current,
                radius = size.height / 2f - 2.dp.toPx(),
                center = center
            )
            drawCircle(
                color = if (current.luminance() > 0.55f) Color.Black else Color.White,
                radius = size.height / 2f - 2.dp.toPx(),
                center = center,
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}

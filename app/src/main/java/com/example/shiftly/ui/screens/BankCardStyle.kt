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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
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
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import java.util.Locale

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
                        fontFamily = TikTokSansFontFamily,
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
                            fontFamily = TikTokSansFontFamily,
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
                        fontFamily = TikTokSansFontFamily,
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
                        fontFamily = TikTokSansFontFamily,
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
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val showTopFade by remember { derivedStateOf { scrollState.value > 4 } }

    val sheetBackground = if (colors.isDark) Color(0xFF000000) else colors.sheetSurface
    val flatFill = if (colors.isDark) Color(0xFF16161A) else colors.inputSurface
    val flatFillActive = if (colors.isDark) Color(0xFF23252C) else colors.cardElevated

    var styleMode by remember { mutableStateOf(initialStyle.styleMode) }
    var gradientDirection by remember { mutableStateOf(initialStyle.gradientDirection) }
    var cardFinish by remember { mutableStateOf(initialStyle.cardFinish) }
    var textColorMode by remember { mutableStateOf(initialStyle.textColorMode) }

    var primaryColor by remember { mutableStateOf(initialStyle.startColor) }
    var secondaryColor by remember {
        mutableStateOf(
            parseHexColor(initialStyle.secondaryColorHex) ?: initialStyle.presetTheme.end
        )
    }
    var editingStop by remember { mutableStateOf(0) } // 0 = Start/Main, 1 = End

    val activeColor = if (styleMode == CardStyleMode.SOLID || editingStop == 0) primaryColor else secondaryColor
    var hue by remember { mutableFloatStateOf(colorToHsv(activeColor)[0]) }
    var saturation by remember { mutableFloatStateOf(colorToHsv(activeColor)[1]) }
    var value by remember { mutableFloatStateOf(colorToHsv(activeColor)[2]) }
    var hexText by remember { mutableStateOf(activeColor.toHexString()) }
    var hexError by remember { mutableStateOf(false) }

    val syncSlidersToColor: (Color) -> Unit = { c ->
        val hsv = colorToHsv(c)
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2]
        hexText = c.toHexString()
        hexError = false
    }

    val applyPickedColor: (Color) -> Unit = { c ->
        if (styleMode == CardStyleMode.SOLID || editingStop == 0) {
            primaryColor = c
        } else {
            secondaryColor = c
        }
        hexText = c.toHexString()
        hexError = false
    }

    val draftStyle = BankCardStyleSpec(
        themeKey = initialStyle.themeKey,
        styleMode = styleMode,
        primaryColorHex = primaryColor.toHexString(),
        secondaryColorHex = if (styleMode == CardStyleMode.SOLID) primaryColor.toHexString() else secondaryColor.toHexString(),
        gradientDirection = gradientDirection,
        cardFinish = cardFinish,
        textColorMode = textColorMode
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBackground,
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
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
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
                            fontFamily = TikTokSansFontFamily,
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
                            imageVector = Icons.Outlined.Close,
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

                    // Solid vs Gradient toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(flatFill)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CardStyleMode.entries.forEach { mode ->
                            val selected = styleMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) flatFillActive else Color.Transparent)
                                    .clickable(role = Role.Tab) {
                                        haptics.lightTick()
                                        styleMode = mode
                                        if (mode == CardStyleMode.SOLID) {
                                            editingStop = 0
                                            syncSlidersToColor(primaryColor)
                                        }
                                    }
                                    .semantics { this.selected = selected },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = TikTokSansFontFamily,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = if (selected) colors.textPrimary else colors.textSecondary
                                )
                            }
                        }
                    }

                    // Gradient stop selector (Start / End)
                    if (styleMode == CardStyleMode.GRADIENT) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(0 to "Start color", 1 to "End color").forEach { (idx, label) ->
                                val isSelected = editingStop == idx
                                val swatchColor = if (idx == 0) primaryColor else secondaryColor
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) flatFillActive else flatFill)
                                        .clickable(role = Role.Tab) {
                                            haptics.lightTick()
                                            editingStop = idx
                                            syncSlidersToColor(swatchColor)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                    )
                                    Column {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                fontSize = 11.sp
                                            ),
                                            color = colors.textSecondary
                                        )
                                        Text(
                                            text = swatchColor.toHexString(),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = TikTokSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Hue + Saturation 2D pad
                    HueSaturationPad(
                        hue = hue,
                        saturation = saturation,
                        value = value,
                        onChange = { newHue, newSat ->
                            hue = newHue
                            saturation = newSat
                            applyPickedColor(hsvToColor(newHue, newSat, value))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    )

                    // Brightness slider
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Brightness",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary
                        )
                        BrightnessBar(
                            hue = hue,
                            saturation = saturation,
                            value = value,
                            onChange = { newVal ->
                                value = newVal
                                applyPickedColor(hsvToColor(hue, saturation, newVal))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                        )
                    }

                    // Hex input with copy / paste
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Hex code",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TikTokSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = if (hexError) colors.coralBright else colors.textSecondary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(flatFill)
                                .padding(start = 14.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(activeColor)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            BasicTextField(
                                value = hexText,
                                onValueChange = { raw ->
                                    val filtered = raw.uppercase(Locale.US)
                                        .filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }
                                        .take(7)
                                    hexText = filtered
                                    val parsed = parseHexColor(filtered)
                                    if (parsed != null) {
                                        hexError = false
                                        val hsv = colorToHsv(parsed)
                                        hue = hsv[0]
                                        saturation = hsv[1]
                                        value = hsv[2]
                                        if (styleMode == CardStyleMode.SOLID || editingStop == 0) {
                                            primaryColor = parsed
                                        } else {
                                            secondaryColor = parsed
                                        }
                                    } else {
                                        hexError = filtered.removePrefix("#").length == 6
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    fontFeatureSettings = "tnum",
                                    color = colors.textPrimary
                                ),
                                cursorBrush = SolidColor(colors.azureAccent),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    haptics.lightTick()
                                    val hex = activeColor.toHexString()
                                    clipboard.setText(AnnotatedString(hex))
                                    onShowMessage("Copied $hex")
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy hex color",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    haptics.lightTick()
                                    val pasted = clipboard.getText()?.text.orEmpty()
                                    val parsed = parseHexColor(pasted)
                                    if (parsed != null) {
                                        if (styleMode == CardStyleMode.SOLID || editingStop == 0) {
                                            primaryColor = parsed
                                        } else {
                                            secondaryColor = parsed
                                        }
                                        syncSlidersToColor(parsed)
                                    } else {
                                        onShowMessage("No valid hex code copied")
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentPaste,
                                    contentDescription = "Paste hex color",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Direction (when gradient)
                    if (styleMode == CardStyleMode.GRADIENT) {
                        FlatOptionStrip(
                            title = "Direction",
                            options = CardGradientDirection.entries,
                            selected = gradientDirection,
                            labelFor = { it.label },
                            flatFill = flatFill,
                            activeFill = flatFillActive,
                            onSelect = {
                                haptics.lightTick()
                                gradientDirection = it
                            }
                        )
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
                    shape = RoundedCornerShape(16.dp),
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
                            fontFamily = TikTokSansFontFamily,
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
                fontFamily = TikTokSansFontFamily,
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
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) activeFill else Color.Transparent)
                        .clickable(role = Role.Tab) { onSelect(option) }
                        .semantics { this.selected = isSelected },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(option),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = TikTokSansFontFamily,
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

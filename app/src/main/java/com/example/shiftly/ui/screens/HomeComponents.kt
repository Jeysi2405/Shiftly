package com.example.shiftly.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.R
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.ui.components.ShiftlyAnimatedCurrencyText
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyRollingNumericText
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.expense.categoryIcon
import com.example.shiftly.ui.theme.GlassHairlineRim
import com.example.shiftly.ui.theme.ObsidianBackground
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.SlateSurface
import com.example.shiftly.ui.theme.SlateSurfaceVariant
import com.example.shiftly.ui.theme.TextPrimary
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.CutoffShiftSummary
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay

val ElectricBlue = com.example.shiftly.ui.theme.ElectricBlue
val SoftBlue = com.example.shiftly.ui.theme.SoftBlue
val EmeraldSuccess = com.example.shiftly.ui.theme.EmeraldSuccess
val RoseAlert = com.example.shiftly.ui.theme.RoseAlert

// Strict OLED Monochrome + Smoked Dark Glassmorphism Design Tokens
internal val OledCanvasBlack = Color(0xFF000000)
internal val OledPureWhite = Color(0xFFFFFFFF)
internal val OledFlatSurface = Color(0xFF111111)
internal val OledFlatSurfaceElevated = Color(0xFF1A1A1A)
internal val OledHairlineBorder = Color(0xFF2E2E2E)
internal val OledSecondaryFlat = Color(0xFFA3A3A3)
internal val OledSecondaryGlass = Color(0xFFCBD5E1)

internal val SmokedGlassTopBase = Color(0xFF181A20)
internal val SmokedGlassBottomBase = Color(0xFF0B0C0F)

// Flat OLED bottom sheet & gray input field tokens
internal val OledFlatSheetSurface = Color(0xFF0C0C0E)
internal val OledFlatSheetBorder = Color(0xFF26262B)
internal val OledInputGray = Color(0xFF23252C)
internal val OledInputGrayBorder = Color(0xFF3A3D47)

// Semi-transparent smoked inner boxes so card color shows cleanly through
private val OledCardInnerTransparent = Color.Black.copy(alpha = 0.28f)
private val OledCardInnerTransparentBorder = Color.White.copy(alpha = 0.16f)

// Trensit-inspired 3-layer tinted smoked glass palettes (Blue = Cash Flow, Green = Estimated Pay, Red = Loans)
private val BlueCardGlassTop = Color(0xFF102857).copy(alpha = 0.92f)
private val BlueCardGlassBottom = Color(0xFF071225).copy(alpha = 0.95f)
private val BlueCardSheen = Color(0xFF60A5FA).copy(alpha = 0.18f)
private val BlueCardBorderStart = Color(0xFF6FA3FF).copy(alpha = 0.56f)
private val BlueCardBorderEnd = Color(0xFF3B82F6).copy(alpha = 0.18f)

private val GreenCardGlassTop = Color(0xFF0B3A2B).copy(alpha = 0.92f)
private val GreenCardGlassBottom = Color(0xFF061912).copy(alpha = 0.95f)
private val GreenCardSheen = Color(0xFF34D399).copy(alpha = 0.18f)
private val GreenCardBorderStart = Color(0xFF6EE7B7).copy(alpha = 0.54f)
private val GreenCardBorderEnd = Color(0xFF10B981).copy(alpha = 0.18f)

private val RedCardGlassTop = Color(0xFF47121E).copy(alpha = 0.92f)
private val RedCardGlassBottom = Color(0xFF19070C).copy(alpha = 0.95f)
private val RedCardSheen = Color(0xFFFB7185).copy(alpha = 0.18f)
private val RedCardBorderStart = Color(0xFFFDA4AF).copy(alpha = 0.54f)
private val RedCardBorderEnd = Color(0xFFF43F5E).copy(alpha = 0.18f)

private val TrensitPitchBlack = OledCanvasBlack
private val TrensitCardSurface = OledFlatSurface
private val TrensitBadgeSurface = OledFlatSurfaceElevated
private val TrensitMutedGray = OledSecondaryFlat
private val TrensitPureWhite = OledPureWhite
private val LoanTrackDark = Color.White.copy(alpha = 0.14f)

val ShiftlySaveBlue = Color(0xFF2563EB)
val ShiftlyCloseRed = Color(0xFFDC2626)
val ShiftlyActionGreen = Color(0xFF16A34A)
val ShiftlyActionOrange = Color(0xFFEA580C)
val ShiftlyBoldOutlineGray = OledHairlineBorder

private val CashFlowHeroShape = RoundedCornerShape(24.dp)
private val GlassCardShape = RoundedCornerShape(24.dp)
private val CompactGlassCardShape = RoundedCornerShape(20.dp)
private val GlassSubMetricShape = RoundedCornerShape(16.dp)
private val RoundedPillButtonShape = CircleShape
private val HomeInputBoxShape = CircleShape
private val NotificationItemShape = RoundedCornerShape(16.dp)
private val HeadsUpBannerShape = RoundedCornerShape(20.dp)
internal val SmokedSheetTopShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
private const val HEADS_UP_AUTO_DISMISS_MS = 4_200L

/**
 * 3-layer smoked dark glass surface:
 * 1) Linear gradient fill (#181A20 at ~86% -> #0B0C0F at ~91%)
 * 2) Subtle top-left radial white sheen (#FFFFFF at 9% fading out)
 * 3) 1.25dp specular gradient border (#FFFFFF at 35% top-left -> 10% bottom-right)
 */
fun Modifier.smokedDarkGlass(
    shape: Shape,
    topColor: Color = SmokedGlassTopBase.copy(alpha = 0.86f),
    bottomColor: Color = SmokedGlassBottomBase.copy(alpha = 0.91f),
    sheenColor: Color = Color.White.copy(alpha = 0.09f),
    borderStartColor: Color = Color.White.copy(alpha = 0.35f),
    borderEndColor: Color = Color.White.copy(alpha = 0.10f),
    borderWidth: Dp = 1.25.dp
): Modifier = this
    .clip(shape)
    .drawBehind {
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        // Layer 1: Linear gradient smoked glass fill
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(topColor, bottomColor),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
        // Layer 2: Subtle top-left radial white sheen
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    sheenColor,
                    sheenColor.copy(alpha = sheenColor.alpha * 0.35f),
                    Color.Transparent
                ),
                center = Offset.Zero,
                radius = maxOf(w, h) * 0.85f
            )
        )
    }
    .drawWithContent {
        drawContent()
        // Layer 3: 1.25dp specular gradient border
        val strokePx = borderWidth.toPx()
        val inset = strokePx / 2f
        val outline = shape.createOutline(
            size = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
            ),
            layoutDirection = layoutDirection,
            density = this
        )
        val borderBrush = Brush.linearGradient(
            colors = listOf(
                borderStartColor,
                borderStartColor.copy(alpha = (borderStartColor.alpha + borderEndColor.alpha) * 0.45f),
                borderEndColor
            ),
            start = Offset.Zero,
            end = Offset(size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
        )
        translate(left = inset, top = inset) {
            drawOutline(
                outline = outline,
                brush = borderBrush,
                style = Stroke(width = strokePx)
            )
        }
    }

/**
 * Flat OLED modal bottom sheet surface (#0C0C0E) with 24dp top radii and zero outline.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.smokedGlassSheet(
    shape: Shape = SmokedSheetTopShape,
    topColor: Color = OledFlatSheetSurface,
    bottomColor: Color = OledFlatSheetSurface,
    sheenColor: Color = Color.Transparent,
    borderStartColor: Color = OledFlatSheetBorder,
    borderEndColor: Color = OledFlatSheetBorder
): Modifier = this
    .clip(shape)
    .background(OledFlatSheetSurface, shape)

/**
 * Flat dark OLED surface (#111111 or #1A1A1A) with a crisp 1dp #2E2E2E hairline border.
 */
fun Modifier.oledFlatSurface(
    shape: Shape = GlassSubMetricShape,
    backgroundColor: Color = OledFlatSurface,
    borderColor: Color = OledHairlineBorder
): Modifier = this
    .clip(shape)
    .background(backgroundColor, shape)
    .border(
        width = 1.dp,
        color = borderColor,
        shape = shape
    )

/**
 * Compatibility alias forwarding to the 3-layer smoked dark glass surface.
 */
fun Modifier.adaptiveDarkGlass(
    shape: Shape
): Modifier = smokedDarkGlass(shape = shape)

internal fun Modifier.adaptiveBlueGlass(
    shape: Shape
): Modifier = smokedDarkGlass(
    shape = shape,
    topColor = BlueCardGlassTop,
    bottomColor = BlueCardGlassBottom,
    sheenColor = BlueCardSheen,
    borderStartColor = BlueCardBorderStart,
    borderEndColor = BlueCardBorderEnd
)

private fun Modifier.smokedGreenGlass(
    shape: Shape
): Modifier = smokedDarkGlass(
    shape = shape,
    topColor = GreenCardGlassTop,
    bottomColor = GreenCardGlassBottom,
    sheenColor = GreenCardSheen,
    borderStartColor = GreenCardBorderStart,
    borderEndColor = GreenCardBorderEnd
)

private fun Modifier.smokedRedGlass(
    shape: Shape
): Modifier = smokedDarkGlass(
    shape = shape,
    topColor = RedCardGlassTop,
    bottomColor = RedCardGlassBottom,
    sheenColor = RedCardSheen,
    borderStartColor = RedCardBorderStart,
    borderEndColor = RedCardBorderEnd
)

/**
 * Flat dark elevated inner container for Home cards (no glass translucency).
 */
private fun Modifier.oledCardInnerBox(
    shape: Shape = GlassSubMetricShape
): Modifier = oledFlatSurface(
    shape = shape,
    backgroundColor = OledFlatSurfaceElevated,
    borderColor = OledHairlineBorder
)

private fun Modifier.trensitInnerContainer(
    shape: Shape = GlassSubMetricShape
): Modifier = oledFlatSurface(
    shape = shape,
    backgroundColor = OledFlatSurface,
    borderColor = OledHairlineBorder
)

@Composable
fun ShiftlyBlueSaveButton(
    text: String = "Save",
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interaction,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ShiftlySaveBlue,
            contentColor = OledPureWhite,
            disabledContainerColor = ShiftlySaveBlue.copy(alpha = 0.35f),
            disabledContentColor = OledPureWhite.copy(alpha = 0.65f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .height(50.dp)
            .shiftlyPressEffect(interaction, enabled = enabled)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 18.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
fun ShiftlyRedCloseButton(
    text: String = "Close",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interaction,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ShiftlyCloseRed,
            contentColor = OledPureWhite
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .height(50.dp)
            .shiftlyPressEffect(interaction)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 18.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
fun ShiftlyBoldSelectorField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIconRes: Int? = null,
    leadingIconVector: ImageVector? = null,
    leadingIconTint: Color = OledPureWhite,
    labelColor: Color = OledSecondaryGlass,
    valueColor: Color = OledPureWhite,
    isTabular: Boolean = false,
    showChevron: Boolean = true,
    centerContent: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label.uppercase(Locale.ENGLISH),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.5.sp
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                .heightIn(min = 52.dp)
                .oledFlatSurface(
                    shape = HomeInputBoxShape,
                    backgroundColor = OledInputGray,
                    borderColor = OledInputGrayBorder
                )
                .shiftlyPressClickable(role = Role.Button, onClick = onClick),
            contentAlignment = if (centerContent) Alignment.Center else Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = if (centerContent && !showChevron) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = if (centerContent && !showChevron) Modifier else Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, if (centerContent) Alignment.CenterHorizontally else Alignment.Start)
                ) {
                    if (leadingIconVector != null) {
                        Icon(
                            imageVector = leadingIconVector,
                            contentDescription = null,
                            tint = leadingIconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    } else if (leadingIconRes != null) {
                        ShiftlyAnimatedIcon(
                            iconRes = leadingIconRes,
                            contentDescription = null,
                            tint = leadingIconTint,
                            animateOnMount = false,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            textAlign = if (centerContent) TextAlign.Center else TextAlign.Start,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            fontFeatureSettings = if (isTabular) "tnum" else null
                        ),
                        color = valueColor,
                        textAlign = if (centerContent) TextAlign.Center else TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showChevron) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Select $label",
                        tint = OledSecondaryFlat,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ShiftlyBoldTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingPrefix: String? = null,
    prefixColor: Color = OledPureWhite,
    labelColor: Color = OledSecondaryGlass,
    valueColor: Color = OledPureWhite,
    keyboardType: KeyboardType = KeyboardType.Text,
    isTabular: Boolean = false
) {
    val inputTextStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = valueColor,
        textAlign = TextAlign.Start,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        fontFeatureSettings = if (isTabular) "tnum" else null
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label.uppercase(Locale.ENGLISH),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.5.sp
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .oledFlatSurface(
                    shape = HomeInputBoxShape,
                    backgroundColor = OledInputGray,
                    borderColor = OledInputGrayBorder
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!leadingPrefix.isNullOrEmpty()) {
                    Text(
                        text = leadingPrefix,
                        style = inputTextStyle.copy(
                            fontWeight = FontWeight.Bold,
                            color = prefixColor
                        )
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    cursorBrush = SolidColor(OledPureWhite),
                    textStyle = inputTextStyle,
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = inputTextStyle.copy(
                                        fontWeight = FontWeight.Normal,
                                        color = OledSecondaryFlat
                                    ),
                                    textAlign = TextAlign.Start,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ShiftlyBoldOptionPickerSheet(
    title: String,
    options: List<T>,
    selectedOption: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    optionSubtitle: ((T) -> String?)? = null,
    optionIconRes: ((T) -> Int)? = null,
    optionIconVector: ((T) -> ImageVector)? = null,
    equalsPredicate: (T, T) -> Boolean = { a, b -> a == b }
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.24f))
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 26.sp
                    ),
                    color = OledPureWhite,
                    modifier = Modifier.semantics { heading() }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    options.forEach { option ->
                        val isSelected = selectedOption != null && equalsPredicate(option, selectedOption)
                        val label = optionLabel(option)
                        val subtitle = optionSubtitle?.invoke(option)
                        val iconVector = optionIconVector?.invoke(option)
                        val iconRes = optionIconRes?.invoke(option)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                .heightIn(min = 52.dp)
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(option)
                                    onDismiss()
                                }
                                .padding(horizontal = 4.dp, vertical = 13.dp)
                                .semantics(mergeDescendants = true) {
                                    selected = isSelected
                                    contentDescription = label
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (iconVector != null) {
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = null,
                                        tint = if (isSelected) ShiftlySaveBlue else OledPureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else if (iconRes != null) {
                                    ShiftlyAnimatedIcon(
                                        iconRes = iconRes,
                                        contentDescription = null,
                                        tint = if (isSelected) ShiftlySaveBlue else OledPureWhite,
                                        animateOnMount = false,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 15.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (isSelected) ShiftlySaveBlue else OledPureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!subtitle.isNullOrBlank()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = UrbanistFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp,
                                                letterSpacing = 0.3.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = OledSecondaryFlat,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = ShiftlySaveBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                ShiftlyRedCloseButton(
                    text = "Close",
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
private fun Modifier.iconTapScale(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 550f
        ),
        label = "iconTapScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

internal fun formatNotificationTime(
    timestampMillis: Long,
    referenceTimeMillis: Long? = null,
    locale: Locale = Locale.ENGLISH,
    zoneId: ZoneId = ZoneId.systemDefault()
): String {
    if (timestampMillis <= 0L) return ""
    val nowMillis = referenceTimeMillis ?: System.currentTimeMillis()
    val diffMillis = (nowMillis - timestampMillis).coerceAtLeast(0L)
    if (diffMillis < 60_000L) return "Just now"
    val diffMins = diffMillis / 60_000L
    if (diffMins < 60L) return "${diffMins}m ago"

    val itemZoned = Instant.ofEpochMilli(timestampMillis).atZone(zoneId)
    val nowZoned = Instant.ofEpochMilli(nowMillis).atZone(zoneId)
    val itemDate = itemZoned.toLocalDate()
    val nowDate = nowZoned.toLocalDate()

    return when {
        itemDate == nowDate -> {
            val diffHours = diffMillis / 3_600_000L
            if (diffHours < 6L) "${diffHours}h ago"
            else itemZoned.format(DateTimeFormatter.ofPattern("h:mm a", locale))
        }
        itemDate == nowDate.minusDays(1) -> "Yesterday"
        else -> itemZoned.format(DateTimeFormatter.ofPattern("MMM d", locale))
    }
}

private data class NotificationVisualStyle(
    @DrawableRes val iconRes: Int,
    val tileColor: Color
)

@Composable
private fun notificationVisualStyle(type: InAppNotificationType): NotificationVisualStyle {
    return when (type) {
        InAppNotificationType.BILL_DUE -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_repeat,
            tileColor = OledPureWhite
        )
        InAppNotificationType.BILL_POSTED -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_receipt_text,
            tileColor = OledPureWhite
        )
        InAppNotificationType.SHIFT_REMINDER -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_clock,
            tileColor = OledPureWhite
        )
        InAppNotificationType.SAVINGS_REMINDER -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_piggy_bank,
            tileColor = OledPureWhite
        )
        InAppNotificationType.PAYDAY_CUTOFF -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_wallet,
            tileColor = OledPureWhite
        )
        InAppNotificationType.SPLIT_BILL -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_split,
            tileColor = OledPureWhite
        )
    }
}

/**
 * Top app bar featuring the crisp pure white Shiftly mark and 20sp bold title on the upper-left,
 * and two circular 48dp 3-layer smoked dark glass icon buttons (History and Notifications) on the upper-right.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeAppBarHeader(
    unreadCount: Int = 0,
    isHistoryOpen: Boolean = false,
    isInboxOpen: Boolean = false,
    onHistoryClick: () -> Unit = {},
    onNotificationClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current

    val notificationDescription = remember(unreadCount, isInboxOpen) {
        when {
            isInboxOpen -> "Close notifications"
            unreadCount > 0 -> "Notifications, $unreadCount unread"
            else -> "Notifications"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.semantics { heading() }
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_shiftly_logo_mark),
                contentDescription = null,
                colorFilter = ColorFilter.tint(OledPureWhite),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Shiftly",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp
                ),
                color = OledPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val bellInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(48.dp)
                .iconTapScale(bellInteraction)
                .clickable(
                    interactionSource = bellInteraction,
                    indication = null,
                    role = Role.Button
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNotificationClick()
                }
                .semantics { contentDescription = notificationDescription },
            contentAlignment = Alignment.Center
        ) {
            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_bell,
                contentDescription = null,
                tint = OledPureWhite,
                triggerKey = isInboxOpen,
                modifier = Modifier.size(22.dp)
            )
            if (unreadCount > 0 && !isInboxOpen) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 11.dp, end = 11.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(OledPureWhite)
                )
            }
        }
    }
}

@Composable
private fun HomeCardViewPill(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 28.dp)
            .shiftlyPressEffect(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.CenterEnd
    ) {
        Text(
            text = "View",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 0.3.sp
            ),
            color = OledPureWhite,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Neutral 3-layer Smoked Dark Glass Cash Flow hero card with Blue label, 36sp (-0.5sp tracking)
 * rolling balance, and transparent dark Gain (Green) and Loss (Red) inner boxes.
 */
@Composable
fun HomeCashFlowHeroCard(
    state: HomeUiState,
    modifier: Modifier = Modifier
) {
    val currency = state.currencySymbol

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .oledFlatSurface(
                shape = CashFlowHeroShape,
                backgroundColor = OledFlatSurface,
                borderColor = OledHairlineBorder
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "CASH FLOW",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.5.sp
                ),
                color = SoftBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )

            val (trendIcon, trendTint) = when {
                state.netCashFlow > 0.004 -> Icons.AutoMirrored.Rounded.TrendingUp to EmeraldSuccess
                state.netCashFlow < -0.004 -> Icons.AutoMirrored.Rounded.TrendingDown to RoseAlert
                else -> Icons.AutoMirrored.Rounded.TrendingFlat to OledSecondaryFlat
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShiftlyAnimatedCurrencyText(
                    currencySymbol = currency,
                    amount = state.netCashFlow,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        letterSpacing = (-0.5).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = OledPureWhite,
                    maxLines = 1,
                    softWrap = false
                )
                Icon(
                    imageVector = trendIcon,
                    contentDescription = null,
                    tint = trendTint,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .oledCardInnerBox(GlassSubMetricShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "GAIN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = EmeraldSuccess,
                        maxLines = 1
                    )
                    ShiftlyAnimatedCurrencyText(
                        currencySymbol = currency,
                        amount = state.totalGain.coerceAtLeast(0.0),
                        showPlus = true,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = EmeraldSuccess,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .oledCardInnerBox(GlassSubMetricShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "LOSS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = RoseAlert,
                        maxLines = 1
                    )
                    ShiftlyAnimatedCurrencyText(
                        currencySymbol = currency,
                        amount = state.totalLoss.coerceAtLeast(0.0),
                        showMinus = true,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = RoseAlert,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Neutral 3-layer Smoked Dark Glass Estimated Pay card with Green label, upper-right View pill
 * to open Duties, rolling cutoff earnings, and transparent dark inner boxes.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeShiftPayCard(
    cutoffSummary: CutoffShiftSummary,
    lockedHourlyRate: Double = 0.0,
    latestShiftSummary: HomeLatestShiftSummary? = null,
    currencySymbol: String,
    onViewClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]
    val hoursLabel = remember(cutoffSummary.totalHours) {
        ShiftlyFormatters.formatHours(cutoffSummary.totalHours, compact = true)
    }
    val cutoffRangeLabel = remember(cutoffSummary.window.startDate, locale) {
        val ref = cutoffSummary.window.startDate
        val monthName = ref.month.getDisplayName(TextStyle.FULL, locale)
        if (ref.dayOfMonth <= 15) {
            "$monthName 1 - 15"
        } else {
            "$monthName 16 - ${ref.lengthOfMonth()}"
        }
    }
    val daysCountLabel = if (cutoffSummary.shiftDaysCount == 1) {
        "1 day"
    } else {
        "${cutoffSummary.shiftDaysCount} days"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .oledFlatSurface(
                shape = GlassCardShape,
                backgroundColor = OledFlatSurface,
                borderColor = OledHairlineBorder
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = "ESTIMATED PAY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = EmeraldSuccess,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = cutoffRangeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = OledSecondaryFlat,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    HomeCardViewPill(
                        onClick = onViewClick,
                        contentDescription = "View Work Shift"
                    )
                }

                ShiftlyAnimatedCurrencyText(
                    currencySymbol = currencySymbol,
                    amount = cutoffSummary.totalEarnings,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        letterSpacing = (-0.4).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = OledPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .oledCardInnerBox(GlassSubMetricShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "WORK DAYS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = OledSecondaryFlat,
                        maxLines = 1
                    )
                    ShiftlyRollingNumericText(
                        text = daysCountLabel,
                        numericOrderKey = cutoffSummary.shiftDaysCount.toDouble(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = OledPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .oledCardInnerBox(GlassSubMetricShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "HOURS WORK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = OledSecondaryFlat,
                        maxLines = 1
                    )
                    ShiftlyRollingNumericText(
                        text = hoursLabel,
                        numericOrderKey = cutoffSummary.totalHours,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = OledPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Neutral 3-layer Smoked Dark Glass Active Loans card with Red label, upper-right View pill
 * to open Loans, transparent dark inner boxes, and spring-animated white progress bar.
 */
@Composable
fun HomeActiveLoansCard(
    activeLoans: List<HomeActiveLoanItem>,
    currencySymbol: String,
    onViewClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .oledFlatSurface(
                shape = GlassCardShape,
                backgroundColor = OledFlatSurface,
                borderColor = OledHairlineBorder
            )
    ) {
        if (activeLoans.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LOANS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = RoseAlert,
                        maxLines = 1,
                        modifier = Modifier.semantics { heading() }
                    )

                    HomeCardViewPill(
                        onClick = onViewClick,
                        contentDescription = "View Loans"
                    )
                }
                Text(
                    text = "No active loans",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = OledPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "LOANS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = RoseAlert,
                            maxLines = 1,
                            modifier = Modifier.semantics { heading() }
                        )
                        ShiftlyRollingNumericText(
                            text = "${activeLoans.size} ACTIVE",
                            numericOrderKey = activeLoans.size.toDouble(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                letterSpacing = 0.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = OledSecondaryFlat,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    HomeCardViewPill(
                        onClick = onViewClick,
                        contentDescription = "View Loans"
                    )
                }

                activeLoans.forEach { loan ->
                    HomeActiveLoanPreviewBlock(
                        loan = loan,
                        currencySymbol = currencySymbol
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeActiveLoanPreviewBlock(
    loan: HomeActiveLoanItem,
    currencySymbol: String
) {
    val monthlyAmount = if (loan.monthlyInstallment > 0.0) {
        loan.monthlyInstallment
    } else {
        loan.suggestedPayment
    }
    val monthlyLabel = "${ShiftlyFormatters.formatCurrency(currencySymbol, monthlyAmount)}/mo"
    val isOverdue = loan.dueStatus == LoanDueStatus.OVERDUE
    val clampedProgress = loan.progressFraction.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
        label = "homeLoanProgress"
    )
    val progressPercent = (clampedProgress * 100f).toInt().coerceIn(0, 100)
    val progressText = if (loan.totalMonths > 0) {
        "${loan.paidMonths} OF ${loan.totalMonths} MONTHS PAID"
    } else {
        "$progressPercent% PAID"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .oledCardInnerBox(GlassSubMetricShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = loan.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = OledPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (loan.nextDueDateLabel.isNotBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = loan.nextDueDateLabel.uppercase(Locale.ENGLISH),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        letterSpacing = 0.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isOverdue) RoseAlert else OledSecondaryGlass,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            ShiftlyAnimatedCurrencyText(
                currencySymbol = currencySymbol,
                amount = loan.remainingBalance,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    letterSpacing = (-0.3).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = OledPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = monthlyLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = OledSecondaryFlat,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(LoanTrackDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedProgress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(OledPureWhite)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = progressText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 0.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = OledSecondaryFlat,
                maxLines = 1
            )
            ShiftlyRollingNumericText(
                text = "$progressPercent%",
                numericOrderKey = progressPercent.toDouble(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 0.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = OledSecondaryFlat,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HomeRecentActivityCard(
    timelineItems: List<TimelineActivityItem>,
    currencySymbol: String,
    onViewClick: () -> Unit,
    onItemClick: (TimelineActivityItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]
    val zone = remember { ZoneId.systemDefault() }
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("h:mm a", locale) }
    val recentThree = remember(timelineItems) { timelineItems.take(3) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .oledFlatSurface(
                shape = GlassCardShape,
                backgroundColor = OledFlatSurface,
                borderColor = OledHairlineBorder
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT ACTIVITY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = SoftBlue,
                    maxLines = 1,
                    modifier = Modifier.semantics { heading() }
                )

                HomeCardViewPill(
                    onClick = onViewClick,
                    contentDescription = "View Expenses"
                )
            }

            if (recentThree.isEmpty()) {
                Text(
                    text = "No recent activity yet",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = OledSecondaryFlat,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentThree.forEach { item ->
                        val title = when (item) {
                            is TimelineActivityItem.ShiftActivity -> item.title
                            is TimelineActivityItem.ExpenseActivity -> item.title
                            is TimelineActivityItem.ExtraIncomeActivity -> item.title
                            is TimelineActivityItem.LoanPaymentActivity -> item.title
                        }
                        val isPositive = when (item) {
                            is TimelineActivityItem.ShiftActivity,
                            is TimelineActivityItem.ExtraIncomeActivity -> true
                            is TimelineActivityItem.ExpenseActivity,
                            is TimelineActivityItem.LoanPaymentActivity -> false
                        }
                        val amount = when (item) {
                            is TimelineActivityItem.ShiftActivity -> item.amount
                            is TimelineActivityItem.ExpenseActivity -> item.amount
                            is TimelineActivityItem.ExtraIncomeActivity -> item.amount
                            is TimelineActivityItem.LoanPaymentActivity -> item.amount
                        }
                        val formattedDate = LocalDate.ofEpochDay(item.sortEpochDay).format(dateFormatter)
                        val formattedTime = Instant.ofEpochMilli(item.sortTimestamp)
                            .atZone(zone)
                            .toLocalTime()
                            .format(timeFormatter)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .oledCardInnerBox(GlassSubMetricShape)
                                .shiftlyPressClickable(role = Role.Button) { onItemClick(item) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = OledPureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formattedDate,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontSize = 12.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = OledSecondaryFlat,
                                    maxLines = 1
                                )
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontSize = 11.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = OledSecondaryFlat,
                                    maxLines = 1
                                )
                            }

                            Text(
                                text = ShiftlyFormatters.formatCurrency(
                                    symbol = currencySymbol,
                                    amount = amount,
                                    showPlus = isPositive,
                                    showMinus = !isPositive
                                ),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (isPositive) EmeraldSuccess else RoseAlert,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Smoked dark glass ModalBottomSheet (24dp top radii, 94–96% frosted opacity) for Notifications.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationInboxBottomSheet(
    notifications: List<InAppNotificationItem>,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit,
    onItemClick: (InAppNotificationItem) -> Unit,
    referenceTimeMillis: Long? = null
) {
    val locale = LocalConfiguration.current.locales[0]
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = OledPureWhite,
                        modifier = Modifier.semantics { heading() }
                    )

                    val clearInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .oledFlatSurface(
                                shape = CircleShape,
                                backgroundColor = if (notifications.isNotEmpty()) OledFlatSurfaceElevated else OledFlatSurface,
                                borderColor = OledHairlineBorder
                            )
                            .shiftlyPressEffect(clearInteraction, enabled = notifications.isNotEmpty())
                            .clickable(
                                interactionSource = clearInteraction,
                                indication = null,
                                enabled = notifications.isNotEmpty(),
                                role = Role.Button
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onClearAll()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Clear All",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = if (notifications.isNotEmpty()) OledPureWhite else OledSecondaryFlat.copy(alpha = 0.5f)
                        )
                    }
                }

                if (notifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No notifications",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = OledSecondaryGlass,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = notifications,
                            key = { _, item -> item.id },
                            contentType = { _, _ -> "inbox_notification" }
                        ) { _, item ->
                            NotificationSheetItem(
                                item = item,
                                locale = locale,
                                referenceTimeMillis = referenceTimeMillis,
                                onClick = { onItemClick(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationSheetItem(
    item: InAppNotificationItem,
    locale: Locale,
    referenceTimeMillis: Long?,
    onClick: () -> Unit
) {
    val visual = notificationVisualStyle(item.type)
    val timeLabel = remember(item.timestampMillis, referenceTimeMillis, locale) {
        formatNotificationTime(
            timestampMillis = item.timestampMillis,
            referenceTimeMillis = referenceTimeMillis,
            locale = locale
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        ShiftlyAnimatedIcon(
            iconRes = visual.iconRes,
            contentDescription = null,
            tint = OledPureWhite,
            animateOnMount = false,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = OledPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (timeLabel.isNotEmpty() || !item.isRead) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (timeLabel.isNotEmpty()) {
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.4.sp
                                ).tabular(),
                                color = OledSecondaryFlat
                            )
                        }
                        if (!item.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ShiftlySaveBlue)
                            )
                        }
                    }
                }
            }
            Text(
                text = item.message,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontSize = 13.sp
                ),
                color = OledSecondaryFlat,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Smoked dark glass ModalBottomSheet (24dp top radii, 94–96% frosted opacity) for Recent Activity
 * with a full-pill search input and real-time filtering by name, date, or type.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRecentActivityBottomSheet(
    timelineItems: List<TimelineActivityItem>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onTimelineItemClick: (TimelineActivityItem) -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var searchQuery by remember { mutableStateOf("") }

    val filteredTimeline = remember(timelineItems, searchQuery, locale) {
        if (searchQuery.isBlank()) {
            timelineItems
        } else {
            timelineItems.filter { it.matchesSearchQuery(searchQuery, locale) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 26.sp
                            ),
                            color = OledPureWhite,
                            modifier = Modifier.semantics { heading() }
                        )
                        ShiftlyRollingNumericText(
                            text = filteredTimeline.size.toString(),
                            numericOrderKey = filteredTimeline.size.toDouble(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = OledSecondaryFlat
                        )
                    }
                }

                val searchTextStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = OledPureWhite,
                    textAlign = TextAlign.Start,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    fontFeatureSettings = "tnum"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .oledFlatSurface(
                            shape = CircleShape,
                            backgroundColor = OledInputGray,
                            borderColor = OledInputGrayBorder
                        )
                        .padding(start = 16.dp, end = if (searchQuery.isNotEmpty()) 4.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = OledSecondaryFlat,
                        modifier = Modifier.size(19.dp)
                    )
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        cursorBrush = SolidColor(OledPureWhite),
                        textStyle = searchTextStyle,
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search by name, date, or type",
                                        style = searchTextStyle.copy(
                                            fontWeight = FontWeight.Normal,
                                            color = OledSecondaryFlat
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                innerTextField()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = OledPureWhite,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                if (filteredTimeline.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "No matching activity"
                            } else {
                                "No activity yet"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = OledSecondaryGlass,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = filteredTimeline,
                            key = { _, item ->
                                when (item) {
                                    is TimelineActivityItem.ShiftActivity -> "shift_${item.id}"
                                    is TimelineActivityItem.ExpenseActivity -> "expense_${item.id}"
                                    is TimelineActivityItem.ExtraIncomeActivity ->
                                        "extra_${item.subtitleTag}_${item.id}_${item.sortTimestamp}"
                                    is TimelineActivityItem.LoanPaymentActivity ->
                                        "loan_payment_${item.loanId}_${item.id}"
                                }
                            },
                            contentType = { _, item ->
                                when (item) {
                                    is TimelineActivityItem.ShiftActivity -> "timeline_shift"
                                    is TimelineActivityItem.ExpenseActivity -> "timeline_expense"
                                    is TimelineActivityItem.ExtraIncomeActivity -> "timeline_extra"
                                    is TimelineActivityItem.LoanPaymentActivity -> "timeline_loan_payment"
                                }
                            }
                        ) { _, item ->
                            HomeTimelineRow(
                                item = item,
                                currencySymbol = currencySymbol,
                                onClick = { onTimelineItemClick(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Top heads-up toast-style notification card that auto-dismisses and supports swipe dismissal.
 */
@Composable
fun NotificationHeadsUpBanner(
    notification: InAppNotificationItem?,
    onTap: (InAppNotificationItem) -> Unit,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier,
    referenceTimeMillis: Long? = null
) {
    var displayedItem by remember { mutableStateOf(notification) }
    if (notification != null) {
        displayedItem = notification
    }

    LaunchedEffect(notification?.id) {
        val active = notification ?: return@LaunchedEffect
        delay(HEADS_UP_AUTO_DISMISS_MS)
        onDismiss(active.id)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        if (notification != null) {
            val item = displayedItem
            if (item != null) {
                key(item.id) {
                    NotificationHeadsUpCard(
                        item = item,
                        referenceTimeMillis = referenceTimeMillis,
                        onTap = { onTap(item) },
                        onDismiss = { onDismiss(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationHeadsUpCard(
    item: InAppNotificationItem,
    referenceTimeMillis: Long?,
    onTap: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val visual = notificationVisualStyle(item.type)
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var dismissedBySwipe by remember { mutableStateOf(false) }

    val timeLabel = remember(item.timestampMillis, referenceTimeMillis, locale) {
        formatNotificationTime(
            timestampMillis = item.timestampMillis,
            referenceTimeMillis = referenceTimeMillis,
            locale = locale
        )
    }

    Box(
        modifier = Modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .graphicsLayer {
                translationX = offsetX
                translationY = offsetY
                val dismissProgress = maxOf(
                    abs(offsetX) / 260f,
                    (-offsetY) / 140f
                ).coerceIn(0f, 1f)
                alpha = 1f - dismissProgress * 0.85f
            }
            .pointerInput(item.id) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY = (offsetY + dragAmount.y).coerceAtMost(16f)
                    },
                    onDragEnd = {
                        if (dismissedBySwipe) return@detectDragGestures
                        if (offsetY < -54f || abs(offsetX) > 130f) {
                            dismissedBySwipe = true
                            onDismiss()
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    },
                    onDragCancel = {
                        offsetX = 0f
                        offsetY = 0f
                    }
                )
            }
            .oledFlatSurface(
                shape = HeadsUpBannerShape,
                backgroundColor = OledFlatSurface,
                borderColor = OledHairlineBorder
            )
            .shiftlyPressClickable(onClick = onTap)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = visual.iconRes,
                    contentDescription = null,
                    tint = OledPureWhite,
                    animateOnMount = false,
                    modifier = Modifier.size(20.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = OledPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (timeLabel.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                ).tabular(),
                                color = OledSecondaryGlass
                            )
                        }
                    }
                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontSize = 13.sp
                        ),
                        color = OledSecondaryGlass,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 28.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                )
            }
        }
    }
}

private fun formatPaymentEditableAmount(value: Double): String {
    if (!value.isFinite() || value <= 0.0) return ""
    val rounded = value.toLong()
    return if (abs(value - rounded.toDouble()) < 0.005) {
        rounded.toString()
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}

private fun sanitizeDecimalAmountInput(raw: String): String {
    val cleaned = raw.replace(",", "").replace(" ", "").trim()
    val builder = StringBuilder()
    var seenDot = false
    var decimalDigits = 0
    for (ch in cleaned) {
        when {
            ch.isDigit() -> {
                if (seenDot) {
                    if (decimalDigits < 2) {
                        builder.append(ch)
                        decimalDigits++
                    }
                } else {
                    builder.append(ch)
                }
            }
            ch == '.' && !seenDot -> {
                seenDot = true
                builder.append('.')
            }
        }
    }
    return builder.toString()
}

private fun parseDecimalAmountInput(text: String): Double? {
    val trimmed = text.trim()
    if (trimmed.isEmpty() || trimmed == ".") return null
    val normalized = if (trimmed.startsWith(".")) "0$trimmed" else trimmed
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}

/**
 * Reusable loan payment form content with pitch-black bold-outline Amount box,
 * side-by-side Payment Date and Payment Time selectors, and a blue Save button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeLoanPaymentFormContent(
    loan: HomeActiveLoanItem?,
    currencySymbol: String,
    onSave: (amountPaid: Double, datePaidMillis: Long) -> Unit,
    showLoanHeader: Boolean = true,
    fieldContainerColor: Color = TrensitPitchBlack,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val zone = remember { ZoneId.systemDefault() }

    var amountText by remember(loan?.id) {
        mutableStateOf(
            loan?.let { formatPaymentEditableAmount(it.suggestedPayment) }.orEmpty()
        )
    }
    var selectedDate by remember(loan?.id) { mutableStateOf(LocalDate.now()) }
    var selectedTime by remember(loan?.id) { mutableStateOf(LocalTime.now()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) { parseDecimalAmountInput(amountText) }
    val isOverRemaining = loan != null && parsedAmount != null && parsedAmount > loan.remainingBalance + 0.009
    val isValid = loan != null && parsedAmount != null && parsedAmount > 0.0 && !isOverRemaining

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showLoanHeader && loan != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = loan.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TrensitPureWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "Remaining balance: ${ShiftlyFormatters.formatCurrency(currencySymbol, loan.remainingBalance)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = TrensitMutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        ShiftlyBoldTextField(
            label = "Amount",
            value = amountText,
            onValueChange = { input ->
                amountText = sanitizeDecimalAmountInput(input)
            },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            prefixColor = OledPureWhite,
            labelColor = if (isOverRemaining) OledPureWhite else OledSecondaryGlass,
            valueColor = if (isOverRemaining) OledSecondaryGlass else OledPureWhite,
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShiftlyBoldSelectorField(
                label = "Payment Date",
                value = selectedDate.format(dateFormatter),
                onClick = { showDatePicker = true },
                leadingIconVector = Icons.Rounded.CalendarToday,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
            ShiftlyBoldSelectorField(
                label = "Payment Time",
                value = selectedTime.format(timeFormatter),
                onClick = { showTimePicker = true },
                leadingIconVector = Icons.Rounded.AccessTime,
                leadingIconTint = OledPureWhite,
                isTabular = true,
                showChevron = false,
                centerContent = true,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        ShiftlyBlueSaveButton(
            text = "Save",
            enabled = isValid,
            onClick = {
                val amount = parsedAmount ?: return@ShiftlyBlueSaveButton
                if (loan == null) return@ShiftlyBlueSaveButton
                val paymentMillis = ZonedDateTime.of(selectedDate, selectedTime, zone)
                    .toInstant()
                    .toEpochMilli()
                onSave(amount, paymentMillis)
            }
        )
    }

    if (showDatePicker) {
        val initialMillis = remember(selectedDate) {
            selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = OledPureWhite
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = OledSecondaryFlat
                    )
                }
            },
            shape = CompactGlassCardShape,
            tonalElevation = 0.dp,
            colors = DatePickerDefaults.colors(
                containerColor = OledFlatSurface
            )
        ) {
            DatePicker(
                state = datePickerState,
                title = null,
                headline = null,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = OledFlatSurface,
                    titleContentColor = OledPureWhite,
                    headlineContentColor = OledPureWhite,
                    weekdayContentColor = OledSecondaryFlat,
                    subheadContentColor = OledSecondaryFlat,
                    yearContentColor = OledPureWhite,
                    currentYearContentColor = OledPureWhite,
                    selectedYearContentColor = OledCanvasBlack,
                    selectedYearContainerColor = OledPureWhite,
                    dayContentColor = OledPureWhite,
                    disabledDayContentColor = OledSecondaryFlat.copy(alpha = 0.45f),
                    selectedDayContentColor = OledCanvasBlack,
                    selectedDayContainerColor = OledPureWhite,
                    todayContentColor = OledPureWhite,
                    todayDateBorderColor = OledHairlineBorder
                )
            )
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            is24Hour = false
        )
        ShiftlyDialogShell(
            title = "Payment Time",
            onDismiss = { showTimePicker = false },
            actionLabel = "Done",
            onAction = {
                selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                showTimePicker = false
            }
        ) {
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = OledFlatSurfaceElevated,
                        clockDialSelectedContentColor = OledCanvasBlack,
                        clockDialUnselectedContentColor = OledSecondaryFlat,
                        selectorColor = OledPureWhite,
                        containerColor = OledFlatSurface,
                        periodSelectorBorderColor = OledHairlineBorder,
                        periodSelectorSelectedContainerColor = OledPureWhite,
                        periodSelectorUnselectedContainerColor = OledFlatSurfaceElevated,
                        periodSelectorSelectedContentColor = OledCanvasBlack,
                        periodSelectorUnselectedContentColor = OledPureWhite,
                        timeSelectorSelectedContainerColor = OledPureWhite,
                        timeSelectorUnselectedContainerColor = OledFlatSurfaceElevated,
                        timeSelectorSelectedContentColor = OledCanvasBlack,
                        timeSelectorUnselectedContentColor = OledPureWhite
                    )
                )
            }
        }
    }
}

/**
 * Smoked dark glass ModalBottomSheet (24dp top radii, 94–96% frosted opacity) for recording a loan payment.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeLoanPaymentBottomSheet(
    loan: HomeActiveLoanItem,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (amountPaid: Double, datePaidMillis: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = SmokedSheetTopShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }

                HomeLoanPaymentFormContent(
                    loan = loan,
                    currencySymbol = currencySymbol,
                    onSave = onSave,
                    showLoanHeader = true,
                    fieldContainerColor = OledFlatSurface
                )
            }
        }
    }
}

@Composable
private fun LoanPaymentSelectorBox(
    label: String,
    value: String,
    @DrawableRes leadingIconRes: Int,
    containerColor: Color = ShiftlyColors.current.cardElevated,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium
            ),
            color = colors.textSecondary
        )
        Surface(
            shape = HomeInputBoxShape,
            color = containerColor,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(HomeInputBoxShape)
                .shiftlyPressClickable(role = Role.Button, onClick = onClick)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = leadingIconRes,
                        contentDescription = null,
                        tint = ElectricBlue,
                        animateOnMount = false,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Start,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ).tabular(),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ShiftlyAnimatedIcon(
                    iconRes = R.drawable.ic_lucide_chevron_right,
                    contentDescription = "Select $label",
                    tint = colors.textSecondary,
                    animateOnMount = false,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

data class HomeAttentionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    val accentColor: Color,
    val onClick: () -> Unit
)

/**
 * 3-layer Smoked Dark Glass attention banner showing high-priority alerts in strict monochrome.
 */
@Composable
fun HomeAttentionStrip(
    items: List<HomeAttentionItem>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    var expanded by rememberSaveable { mutableStateOf(false) }
    val primary = items.first()
    val secondaryItems = remember(items) { items.drop(1) }
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .oledFlatSurface(
                shape = CompactGlassCardShape,
                backgroundColor = OledFlatSurface,
                borderColor = OledHairlineBorder
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .shiftlyPressClickable(onClick = primary.onClick)
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = primary.iconRes,
                    contentDescription = null,
                    tint = OledPureWhite,
                    modifier = Modifier.size(19.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = primary.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = OledPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = primary.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontSize = 12.sp
                        ).tabular(),
                        color = OledSecondaryGlass,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (secondaryItems.isNotEmpty()) {
                    val expandInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 32.dp)
                            .clip(CircleShape)
                            .background(OledPureWhite, CircleShape)
                            .shiftlyPressEffect(expandInteraction)
                            .clickable(
                                interactionSource = expandInteraction,
                                indication = null,
                                role = Role.Button
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                expanded = !expanded
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .semantics {
                                contentDescription = if (expanded) "Collapse alerts" else "Show ${secondaryItems.size} more alerts"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (expanded) "Hide" else "+${secondaryItems.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.4.sp
                            ).tabular(),
                            color = OledCanvasBlack
                        )
                    }
                }
            }

            if (expanded && secondaryItems.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    secondaryItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .shiftlyPressClickable(onClick = item.onClick)
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ShiftlyAnimatedIcon(
                                iconRes = item.iconRes,
                                contentDescription = null,
                                tint = OledPureWhite,
                                modifier = Modifier.size(19.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ).tabular(),
                                    color = OledPureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontSize = 12.sp
                                    ).tabular(),
                                    color = OledSecondaryGlass,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

enum class ActivityFilter(val label: String) {
    ALL("All"),
    SHIFTS("Shifts"),
    EXPENSES("Expenses")
}

@Composable
fun HomeTimelineRow(
    item: TimelineActivityItem,
    currencySymbol: String,
    onClick: () -> Unit = {}
) {
    val iconRes = when (item) {
        is TimelineActivityItem.ShiftActivity -> R.drawable.ic_lucide_clock
        is TimelineActivityItem.ExtraIncomeActivity -> R.drawable.ic_lucide_trending_up
        is TimelineActivityItem.ExpenseActivity -> categoryIcon(item.category)
        is TimelineActivityItem.LoanPaymentActivity -> R.drawable.ic_lucide_file_text
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShiftlyAnimatedIcon(
            iconRes = iconRes,
            contentDescription = null,
            tint = OledPureWhite,
            animateOnMount = false,
            modifier = Modifier.size(20.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            when (item) {
                is TimelineActivityItem.ShiftActivity -> {
                    val shiftMeta = if (item.dateLabel.isNotBlank()) {
                        "${item.timeRange} · ${item.dateLabel}"
                    } else {
                        "${item.timeRange} · ${item.durationLabel}"
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = OledPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = shiftMeta,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = OledSecondaryFlat,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is TimelineActivityItem.ExtraIncomeActivity -> {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = OledPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.subtitleTag} · ${item.timeLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = OledSecondaryFlat,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is TimelineActivityItem.ExpenseActivity -> {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = OledPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.category} · ${item.timeLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = OledSecondaryFlat,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is TimelineActivityItem.LoanPaymentActivity -> {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = OledPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Loan Payment · ${item.timeLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = OledSecondaryFlat,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        when (item) {
            is TimelineActivityItem.ShiftActivity -> {
                Text(
                    text = ShiftlyFormatters.formatCurrency(currencySymbol, item.amount, showPlus = true),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = EmeraldSuccess,
                    maxLines = 1,
                    softWrap = false
                )
            }

            is TimelineActivityItem.ExtraIncomeActivity -> {
                Text(
                    text = ShiftlyFormatters.formatCurrency(currencySymbol, item.amount, showPlus = true),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = EmeraldSuccess,
                    maxLines = 1,
                    softWrap = false
                )
            }

            is TimelineActivityItem.ExpenseActivity -> {
                Text(
                    text = ShiftlyFormatters.formatCurrency(
                        currencySymbol,
                        item.amount,
                        showMinus = true
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = RoseAlert,
                    maxLines = 1,
                    softWrap = false
                )
            }

            is TimelineActivityItem.LoanPaymentActivity -> {
                Text(
                    text = ShiftlyFormatters.formatCurrency(
                        currencySymbol,
                        item.amount,
                        showMinus = true
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ).tabular(),
                    color = RoseAlert,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

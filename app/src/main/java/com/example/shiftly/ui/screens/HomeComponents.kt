package com.example.shiftly.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.draw.drawWithContent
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.R
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.ui.components.ShiftlyAnimatedCurrencyText
import com.example.shiftly.ui.components.ShiftlyDialogShell
import com.example.shiftly.ui.components.ShiftlyIosIconTile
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
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay

val ElectricBlue = com.example.shiftly.ui.theme.ElectricBlue
val SoftBlue = com.example.shiftly.ui.theme.SoftBlue
val EmeraldSuccess = com.example.shiftly.ui.theme.EmeraldSuccess
val RoseAlert = com.example.shiftly.ui.theme.RoseAlert

private val TrensitPitchBlack = Color(0xFF000000)
private val TrensitCardSurface = Color(0xFF121215)
private val TrensitCardBorder = Color(0xFF2C2C30)
private val TrensitInnerBorder = Color(0xFF3A3A42)
private val TrensitBadgeSurface = Color(0xFF1C1C21)
private val TrensitMutedGray = Color(0xFF8E8E93)
private val TrensitPureWhite = Color(0xFFFFFFFF)
private val TrensitGainGreen = Color(0xFF34D399)
private val TrensitLossCoral = Color(0xFFFB7185)
private val LoanTrackDark = Color(0xFF222226)

val ShiftlySaveBlue = Color(0xFF2563EB)
val ShiftlyCloseRed = Color(0xFFDC2626)
val ShiftlyBoldOutlineGray = Color(0xFF3A3A42)

private val HomeBlueGlassTop = Color(0xFF102542).copy(alpha = 0.88f)
private val HomeBlueGlassBottom = Color(0xFF0A1424).copy(alpha = 0.92f)
private val HomeBlueGlassBorder = Color(0xFF3B82F6).copy(alpha = 0.55f)

private val HomeGreenGlassTop = Color(0xFF0D2B22).copy(alpha = 0.88f)
private val HomeGreenGlassBottom = Color(0xFF081713).copy(alpha = 0.92f)
private val HomeGreenGlassBorder = Color(0xFF10B981).copy(alpha = 0.55f)

private val HomeRedGlassTop = Color(0xFF2E1018).copy(alpha = 0.88f)
private val HomeRedGlassBottom = Color(0xFF19090D).copy(alpha = 0.92f)
private val HomeRedGlassBorder = Color(0xFFF43F5E).copy(alpha = 0.55f)

private val CashFlowHeroShape = RoundedCornerShape(24.dp)
private val GlassCardShape = RoundedCornerShape(24.dp)
private val GlassSubMetricShape = RoundedCornerShape(16.dp)
private val RoundedPillButtonShape = CircleShape
private val HomeInputBoxShape = RoundedCornerShape(16.dp)
private val NotificationItemShape = RoundedCornerShape(16.dp)
private val HeadsUpBannerShape = RoundedCornerShape(20.dp)
private const val HEADS_UP_AUTO_DISMISS_MS = 4_200L

/**
 * Monochrome dark charcoal OLED glass surface with a bold 1.5.dp light-gray border.
 */
fun Modifier.adaptiveDarkGlass(
    shape: Shape
): Modifier = this
    .clip(shape)
    .background(
        color = TrensitCardSurface,
        shape = shape
    )
    .drawWithContent {
        drawContent()
        val strokePx = 1.5.dp.toPx()
        val inset = strokePx / 2f
        val outline = shape.createOutline(
            size = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
            ),
            layoutDirection = layoutDirection,
            density = this
        )
        translate(left = inset, top = inset) {
            drawOutline(
                outline = outline,
                color = TrensitCardBorder,
                style = Stroke(width = strokePx)
            )
        }
    }

/**
 * Colored OLED glass surface with vertical gradient fill and bold 1.5.dp tinted border.
 */
private fun Modifier.coloredGlassCard(
    shape: Shape,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
        shape = shape
    )
    .border(
        width = 1.5.dp,
        color = borderColor,
        shape = shape
    )

/**
 * Blue Glass OLED card surface used by Cash Flow.
 */
internal fun Modifier.adaptiveBlueGlass(
    shape: Shape
): Modifier = coloredGlassCard(
    shape = shape,
    topColor = HomeBlueGlassTop,
    bottomColor = HomeBlueGlassBottom,
    borderColor = HomeBlueGlassBorder
)

private fun Modifier.homeGreenGlass(
    shape: Shape
): Modifier = coloredGlassCard(
    shape = shape,
    topColor = HomeGreenGlassTop,
    bottomColor = HomeGreenGlassBottom,
    borderColor = HomeGreenGlassBorder
)

private fun Modifier.homeRedGlass(
    shape: Shape
): Modifier = coloredGlassCard(
    shape = shape,
    topColor = HomeRedGlassTop,
    bottomColor = HomeRedGlassBottom,
    borderColor = HomeRedGlassBorder
)

private fun Modifier.trensitInnerContainer(
    shape: Shape = GlassSubMetricShape
): Modifier = this
    .clip(shape)
    .background(TrensitPitchBlack, shape)
    .border(
        width = 1.5.dp,
        color = TrensitInnerBorder,
        shape = shape
    )

@Composable
fun ShiftlyBlueSaveButton(
    text: String = "Save",
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ShiftlySaveBlue,
            contentColor = TrensitPureWhite,
            disabledContainerColor = ShiftlySaveBlue.copy(alpha = 0.35f),
            disabledContentColor = TrensitPureWhite.copy(alpha = 0.6f)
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
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold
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
    Button(
        onClick = onClick,
        interactionSource = interaction,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ShiftlyCloseRed,
            contentColor = TrensitPureWhite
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
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold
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
    leadingIconTint: Color = TrensitPureWhite,
    labelColor: Color = TrensitMutedGray,
    valueColor: Color = TrensitPureWhite,
    isTabular: Boolean = false,
    showChevron: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium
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
                .trensitInnerContainer(HomeInputBoxShape)
                .shiftlyPressClickable(role = Role.Button, onClick = onClick)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (leadingIconRes != null) {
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
                            fontFeatureSettings = if (isTabular) "tnum" else null
                        ),
                        color = valueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showChevron) {
                    Spacer(modifier = Modifier.width(4.dp))
                    ShiftlyAnimatedIcon(
                        iconRes = R.drawable.ic_lucide_chevron_right,
                        contentDescription = "Select $label",
                        tint = TrensitMutedGray,
                        animateOnMount = false,
                        modifier = Modifier.size(16.dp)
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
    prefixColor: Color = TrensitPureWhite,
    labelColor: Color = TrensitMutedGray,
    valueColor: Color = TrensitPureWhite,
    keyboardType: KeyboardType = KeyboardType.Text,
    isTabular: Boolean = false
) {
    val inputTextStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.SemiBold,
        color = valueColor,
        textAlign = TextAlign.Start,
        fontFeatureSettings = if (isTabular) "tnum" else null
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .trensitInnerContainer(HomeInputBoxShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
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
                    cursorBrush = SolidColor(TrensitPureWhite),
                    textStyle = inputTextStyle,
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = inputTextStyle.copy(color = TrensitMutedGray)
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
    equalsPredicate: (T, T) -> Boolean = { a, b -> a == b }
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TrensitCardSurface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = sheetShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(sheetShape)
                .background(TrensitCardSurface, sheetShape)
                .border(1.5.dp, ShiftlyBoldOutlineGray, sheetShape)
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

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TrensitPureWhite,
                    modifier = Modifier.semantics { heading() }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    options.forEach { option ->
                        val isSelected = selectedOption != null && equalsPredicate(option, selectedOption)
                        val label = optionLabel(option)
                        val subtitle = optionSubtitle?.invoke(option)
                        val iconRes = optionIconRes?.invoke(option)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                .heightIn(min = 52.dp)
                                .clip(HomeInputBoxShape)
                                .background(TrensitPitchBlack, HomeInputBoxShape)
                                .border(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = if (isSelected) TrensitPureWhite else ShiftlyBoldOutlineGray,
                                    shape = HomeInputBoxShape
                                )
                                .shiftlyPressClickable(role = Role.RadioButton) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(option)
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (iconRes != null) {
                                    ShiftlyAnimatedIcon(
                                        iconRes = iconRes,
                                        contentDescription = null,
                                        tint = TrensitPureWhite,
                                        animateOnMount = false,
                                        modifier = Modifier.size(18.dp)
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
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = TrensitPureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!subtitle.isNullOrBlank()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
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
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                ShiftlyAnimatedIcon(
                                    iconRes = R.drawable.ic_lucide_check,
                                    contentDescription = "Selected",
                                    tint = TrensitPureWhite,
                                    animateOnMount = false,
                                    modifier = Modifier.size(18.dp)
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
        targetValue = if (pressed) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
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
    val colors = ShiftlyColors.current
    return when (type) {
        InAppNotificationType.BILL_DUE -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_repeat,
            tileColor = colors.iosOrange
        )
        InAppNotificationType.BILL_POSTED -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_receipt_text,
            tileColor = colors.coralBright
        )
        InAppNotificationType.SHIFT_REMINDER -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_clock,
            tileColor = ElectricBlue
        )
        InAppNotificationType.SAVINGS_REMINDER -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_piggy_bank,
            tileColor = EmeraldSuccess
        )
        InAppNotificationType.PAYDAY_CUTOFF -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_wallet,
            tileColor = EmeraldSuccess
        )
        InAppNotificationType.SPLIT_BILL -> NotificationVisualStyle(
            iconRes = R.drawable.ic_lucide_split,
            tileColor = ElectricBlue
        )
    }
}

/**
 * Top app bar featuring the crisp pure white Shiftly mark and bold title on the upper-left,
 * and two circular 48.dp monochrome glass icon buttons (History and Notifications) on the upper-right.
 */
@Composable
fun HomeAppBarHeader(
    unreadCount: Int = 0,
    isHistoryOpen: Boolean = false,
    isInboxOpen: Boolean = false,
    onHistoryClick: () -> Unit,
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
                colorFilter = ColorFilter.tint(TrensitPureWhite),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Shiftly",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TrensitPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val historyInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .iconTapScale(historyInteraction)
                    .adaptiveDarkGlass(shape = CircleShape)
                    .clickable(
                        interactionSource = historyInteraction,
                        indication = null,
                        role = Role.Button
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onHistoryClick()
                    }
                    .semantics { contentDescription = "Recent activity history" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = TrensitPureWhite,
                    modifier = Modifier.size(22.dp)
                )
            }

            val bellInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .iconTapScale(bellInteraction)
                    .adaptiveDarkGlass(shape = CircleShape)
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
                    tint = TrensitPureWhite,
                    triggerKey = isInboxOpen,
                    modifier = Modifier.size(21.dp)
                )
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 11.dp, end = 11.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(TrensitLossCoral)
                    )
                }
            }
        }
    }
}

/**
 * Blue Glass Cash Flow card displaying the net cash flow and side-by-side pitch-black Gain and Loss containers.
 */
@Composable
fun HomeCashFlowHeroCard(
    state: HomeUiState,
    modifier: Modifier = Modifier
) {
    val currency = state.currencySymbol
    val gainText = "+${ShiftlyFormatters.formatCurrency(currency, state.totalGain.coerceAtLeast(0.0))}"
    val lossText = "-${ShiftlyFormatters.formatCurrency(currency, state.totalLoss.coerceAtLeast(0.0))}"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .adaptiveBlueGlass(shape = CashFlowHeroShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Cash Flow",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = TrensitPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )

            ShiftlyAnimatedCurrencyText(
                currencySymbol = currency,
                amount = state.netCashFlow,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = TrensitPureWhite,
                maxLines = 1,
                softWrap = false
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .trensitInnerContainer(GlassSubMetricShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Gain",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1
                    )
                    Text(
                        text = gainText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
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
                        .trensitInnerContainer(GlassSubMetricShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Loss",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1
                    )
                    Text(
                        text = lossText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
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
 * Green Glass Shift Pay card displaying cutoff earnings with side-by-side pitch-black
 * containers for Logged Shifts (days) and Hours Work.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeShiftPayCard(
    cutoffSummary: CutoffShiftSummary,
    lockedHourlyRate: Double = 0.0,
    latestShiftSummary: HomeLatestShiftSummary? = null,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val hoursLabel = remember(cutoffSummary.totalHours) {
        ShiftlyFormatters.formatHours(cutoffSummary.totalHours, compact = true)
    }
    val earningsText = ShiftlyFormatters.formatCurrency(currencySymbol, cutoffSummary.totalEarnings)
    val daysCountLabel = if (cutoffSummary.shiftDaysCount == 1) {
        "1 day"
    } else {
        "${cutoffSummary.shiftDaysCount} days"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .homeGreenGlass(shape = GlassCardShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Shift Pay",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TrensitPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )

                Text(
                    text = earningsText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = TrensitPureWhite,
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
                        .trensitInnerContainer(GlassSubMetricShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Logged Shifts",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = TrensitMutedGray,
                        maxLines = 1
                    )
                    Text(
                        text = daysCountLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .trensitInnerContainer(GlassSubMetricShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Hours Work",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = TrensitMutedGray,
                        maxLines = 1
                    )
                    Text(
                        text = hoursLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Red Glass Active Loans card showing remaining balance, recessed due date badge,
 * monthly installment, and white-on-dark progress bar directly on Home.
 */
@Composable
fun HomeActiveLoansCard(
    activeLoans: List<HomeActiveLoanItem>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .homeRedGlass(shape = GlassCardShape)
    ) {
        if (activeLoans.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Loans",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TrensitPureWhite,
                    maxLines = 1,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "No active loans",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TrensitPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Loans",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1,
                        modifier = Modifier.semantics { heading() }
                    )

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(TrensitBadgeSurface, CircleShape)
                            .border(
                                width = 1.5.dp,
                                color = ShiftlyBoldOutlineGray,
                                shape = CircleShape
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${activeLoans.size} active",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = TrensitPureWhite,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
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
    val remainingLabel = ShiftlyFormatters.formatCurrency(currencySymbol, loan.remainingBalance)
    val monthlyAmount = if (loan.monthlyInstallment > 0.0) {
        loan.monthlyInstallment
    } else {
        loan.suggestedPayment
    }
    val monthlyLabel = "${ShiftlyFormatters.formatCurrency(currencySymbol, monthlyAmount)}/mo"
    val dueTextColor = if (loan.dueStatus == LoanDueStatus.OVERDUE) TrensitLossCoral else TrensitPureWhite
    val clampedProgress = loan.progressFraction.coerceIn(0f, 1f)
    val progressPercent = (clampedProgress * 100f).toInt().coerceIn(0, 100)
    val progressText = if (loan.totalMonths > 0) {
        "${loan.paidMonths} of ${loan.totalMonths} months paid"
    } else {
        "$progressPercent% paid"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .trensitInnerContainer(GlassSubMetricShape)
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
                    fontWeight = FontWeight.Bold
                ),
                color = TrensitPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (loan.nextDueDateLabel.isNotBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TrensitBadgeSurface, CircleShape)
                        .border(
                            width = 1.5.dp,
                            color = ShiftlyBoldOutlineGray,
                            shape = CircleShape
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = loan.nextDueDateLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = dueTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = remainingLabel,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = TrensitPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = monthlyLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = TrensitMutedGray,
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
                    .fillMaxWidth(fraction = clampedProgress)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(TrensitPureWhite)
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
                    fontFeatureSettings = "tnum"
                ),
                color = TrensitMutedGray,
                maxLines = 1
            )
            Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = TrensitMutedGray,
                maxLines = 1
            )
        }
    }
}

/**
 * Standard Material 3 ModalBottomSheet for Notifications.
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
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = ShiftlyShapes.Sheet,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.separator)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )

                val clearInteraction = remember { MutableInteractionSource() }
                TextButton(
                    onClick = onClearAll,
                    enabled = notifications.isNotEmpty(),
                    interactionSource = clearInteraction,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .shiftlyPressEffect(clearInteraction, enabled = notifications.isNotEmpty())
                ) {
                    Text(
                        text = "Clear All",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (notifications.isNotEmpty()) ElectricBlue else colors.disabledContent
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                        color = colors.textSecondary,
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

@Composable
private fun NotificationSheetItem(
    item: InAppNotificationItem,
    locale: Locale,
    referenceTimeMillis: Long?,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val visual = notificationVisualStyle(item.type)
    val timeLabel = remember(item.timestampMillis, referenceTimeMillis, locale) {
        formatNotificationTime(
            timestampMillis = item.timestampMillis,
            referenceTimeMillis = referenceTimeMillis,
            locale = locale
        )
    }

    Surface(
        shape = NotificationItemShape,
        color = colors.cardElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(NotificationItemShape)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(visual.tileColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = visual.iconRes,
                    contentDescription = null,
                    tint = visual.tileColor,
                    animateOnMount = false,
                    modifier = Modifier.size(20.dp)
                )
            }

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
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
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
                                        fontWeight = FontWeight.Medium
                                    ).tabular(),
                                    color = colors.textSecondary
                                )
                            }
                            if (!item.isRead) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(ElectricBlue)
                                )
                            }
                        }
                    }
                }
                Text(
                    text = item.message,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = UrbanistFontFamily
                    ),
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Material 3 ModalBottomSheet for Recent Activity history with real-time search by name, date, or type.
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
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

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
        containerColor = TrensitCardSurface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = sheetShape,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(sheetShape)
                .background(TrensitCardSurface, sheetShape)
                .border(1.5.dp, ShiftlyBoldOutlineGray, sheetShape)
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TrensitPureWhite,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = filteredTimeline.size.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = TrensitMutedGray
                        )
                    }
                }

                val searchTextStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    color = TrensitPureWhite,
                    fontFeatureSettings = "tnum"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .trensitInnerContainer(HomeInputBoxShape)
                        .padding(start = 14.dp, end = if (searchQuery.isNotEmpty()) 2.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = TrensitMutedGray,
                        modifier = Modifier.size(20.dp)
                    )
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        cursorBrush = SolidColor(TrensitPureWhite),
                        textStyle = searchTextStyle,
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search by name, date, or type",
                                        style = searchTextStyle.copy(color = TrensitMutedGray),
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
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = TrensitPureWhite,
                                modifier = Modifier.size(18.dp)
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
                            color = TrensitMutedGray,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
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

    Surface(
        shape = HeadsUpBannerShape,
        color = colors.cardElevated,
        shadowElevation = 12.dp,
        tonalElevation = 0.dp,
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
            .clip(HeadsUpBannerShape)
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
                ShiftlyIosIconTile(
                    iconRes = visual.iconRes,
                    backgroundColor = visual.tileColor,
                    size = 28.dp,
                    cornerRadius = 9.dp,
                    iconSize = 22.dp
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
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.textPrimary,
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
                                    fontWeight = FontWeight.Medium
                                ).tabular(),
                                color = colors.textSecondary
                            )
                        }
                    }
                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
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
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.separator)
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
            prefixColor = TrensitPureWhite,
            labelColor = if (isOverRemaining) RoseAlert else TrensitMutedGray,
            valueColor = if (isOverRemaining) RoseAlert else TrensitPureWhite,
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
                leadingIconRes = R.drawable.ic_lucide_calendar,
                leadingIconTint = TrensitPureWhite,
                isTabular = true,
                showChevron = false,
                modifier = Modifier.weight(1f)
            )
            ShiftlyBoldSelectorField(
                label = "Payment Time",
                value = selectedTime.format(timeFormatter),
                onClick = { showTimePicker = true },
                leadingIconRes = R.drawable.ic_lucide_clock,
                leadingIconTint = TrensitPureWhite,
                isTabular = true,
                showChevron = false,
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
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = ShiftlySaveBlue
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
                            fontWeight = FontWeight.Medium
                        ),
                        color = TrensitMutedGray
                    )
                }
            },
            shape = ShiftlyShapes.Dialog,
            tonalElevation = 0.dp,
            colors = DatePickerDefaults.colors(
                containerColor = colors.surface
            )
        ) {
            DatePicker(
                state = datePickerState,
                title = null,
                headline = null,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = colors.surface,
                    titleContentColor = colors.textPrimary,
                    headlineContentColor = colors.textPrimary,
                    weekdayContentColor = colors.textSecondary,
                    subheadContentColor = colors.textSecondary,
                    yearContentColor = colors.textPrimary,
                    currentYearContentColor = ShiftlySaveBlue,
                    selectedYearContentColor = PureWhite,
                    selectedYearContainerColor = ShiftlySaveBlue,
                    dayContentColor = colors.textPrimary,
                    disabledDayContentColor = colors.textSecondary.copy(alpha = 0.45f),
                    selectedDayContentColor = PureWhite,
                    selectedDayContainerColor = ShiftlySaveBlue,
                    todayContentColor = ShiftlySaveBlue,
                    todayDateBorderColor = Color.Transparent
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
                        clockDialColor = colors.cardElevated,
                        clockDialSelectedContentColor = PureWhite,
                        clockDialUnselectedContentColor = colors.textSecondary,
                        selectorColor = ShiftlySaveBlue,
                        containerColor = colors.surface,
                        periodSelectorBorderColor = Color.Transparent,
                        periodSelectorSelectedContainerColor = ShiftlySaveBlue,
                        periodSelectorUnselectedContainerColor = colors.cardElevated,
                        periodSelectorSelectedContentColor = PureWhite,
                        periodSelectorUnselectedContentColor = colors.textPrimary,
                        timeSelectorSelectedContainerColor = ShiftlySaveBlue,
                        timeSelectorUnselectedContainerColor = colors.cardElevated,
                        timeSelectorSelectedContentColor = PureWhite,
                        timeSelectorUnselectedContentColor = colors.textPrimary
                    )
                )
            }
        }
    }
}

/**
 * Modal bottom sheet for recording a loan payment with dedicated full-width stacked input boxes
 * for Amount, Payment Date, and Payment Time.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeLoanPaymentBottomSheet(
    loan: HomeActiveLoanItem,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (amountPaid: Double, datePaidMillis: Long) -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        shape = ShiftlyShapes.Sheet,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.separator)
                )
            }
        }
    ) {
        HomeLoanPaymentFormContent(
            loan = loan,
            currencySymbol = currencySymbol,
            onSave = onSave,
            showLoanHeader = true,
            fieldContainerColor = colors.cardElevated,
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 24.dp)
        )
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
                    .padding(horizontal = 16.dp, vertical = 14.dp),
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
                            fontWeight = FontWeight.Medium
                        ).tabular(),
                        color = colors.textPrimary,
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
 * Adaptive Dark Frosted Glass attention banner showing high-priority alerts.
 */
@Composable
fun HomeAttentionStrip(
    items: List<HomeAttentionItem>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val colors = ShiftlyColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val primary = items.first()
    val secondaryItems = remember(items) { items.drop(1) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .adaptiveDarkGlass(shape = GlassCardShape)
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
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(primary.accentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = primary.iconRes,
                        contentDescription = null,
                        tint = primary.accentColor,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = primary.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = primary.subtitle,
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (secondaryItems.isNotEmpty()) {
                    val expandInteraction = remember { MutableInteractionSource() }
                    TextButton(
                        onClick = { expanded = !expanded },
                        interactionSource = expandInteraction,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .shiftlyPressEffect(expandInteraction)
                            .semantics {
                                contentDescription = if (expanded) "Collapse alerts" else "Show ${secondaryItems.size} more alerts"
                            }
                    ) {
                        Text(
                            text = if (expanded) "Hide" else "+${secondaryItems.size}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ).tabular(),
                            color = ElectricBlue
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
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(item.accentColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                ShiftlyAnimatedIcon(
                                    iconRes = item.iconRes,
                                    contentDescription = null,
                                    tint = item.accentColor,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ).tabular(),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = colors.textSecondary,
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
    val colors = ShiftlyColors.current
    val iconRes = when (item) {
        is TimelineActivityItem.ShiftActivity -> R.drawable.ic_lucide_clock
        is TimelineActivityItem.ExtraIncomeActivity -> R.drawable.ic_lucide_trending_up
        is TimelineActivityItem.ExpenseActivity -> categoryIcon(item.category)
        is TimelineActivityItem.LoanPaymentActivity -> R.drawable.ic_lucide_file_text
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(NotificationItemShape)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .trensitInnerContainer(RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            ShiftlyAnimatedIcon(
                iconRes = iconRes,
                contentDescription = null,
                tint = TrensitPureWhite,
                animateOnMount = false,
                modifier = Modifier.size(20.dp)
            )
        }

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
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = shiftMeta,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitMutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is TimelineActivityItem.ExtraIncomeActivity -> {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.subtitleTag} · ${item.timeLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitMutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is TimelineActivityItem.ExpenseActivity -> {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.category} · ${item.timeLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitMutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is TimelineActivityItem.LoanPaymentActivity -> {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TrensitPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Loan Payment · ${item.timeLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitMutedGray,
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
                        fontWeight = FontWeight.Bold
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
                        fontWeight = FontWeight.Bold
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
                        fontWeight = FontWeight.Bold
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
                        fontWeight = FontWeight.Bold
                    ).tabular(),
                    color = RoseAlert,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

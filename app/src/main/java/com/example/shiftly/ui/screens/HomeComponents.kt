package com.example.shiftly.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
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

internal val ObsidianBackground = Color(0xFF0B0F17)
internal val ElectricBlue = Color(0xFF3B82F6)
internal val SoftBlue = Color(0xFF93C5FD)
private val EmeraldSuccess = Color(0xFF10B981)
private val RoseAlert = Color(0xFFF43F5E)

private val CashFlowHeroShape = RoundedCornerShape(24.dp)
private val GlassCardShape = RoundedCornerShape(22.dp)
private val GlassSubMetricShape = RoundedCornerShape(14.dp)
private val LoanActionButtonShape = RoundedCornerShape(14.dp)
private val HomeActionButtonShape = RoundedCornerShape(12.dp)
private val HomeInputBoxShape = RoundedCornerShape(12.dp)
private val NotificationItemShape = RoundedCornerShape(14.dp)
private val HeadsUpBannerShape = RoundedCornerShape(16.dp)
private const val HEADS_UP_AUTO_DISMISS_MS = 4_200L

/**
 * Adaptive Dark Frosted Glass surface over ObsidianBackground with layered slate tint,
 * top-to-bottom luminance sheen, and 1.dp luminous top-lit glass rim.
 */
internal fun Modifier.adaptiveDarkGlass(
    shape: Shape,
    isDark: Boolean = true
): Modifier = this
    .clip(shape)
    .background(
        color = if (isDark) Color(0xFF151D2B).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.86f),
        shape = shape
    )
    .background(
        brush = if (isDark) {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.06f), Color.Transparent)
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.48f), Color(0xFFE2E8F0).copy(alpha = 0.16f))
            )
        },
        shape = shape
    )
    .drawWithContent {
        drawContent()
        val strokePx = 1.dp.toPx()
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
                brush = if (isDark) {
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.04f))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.90f), Color(0xFF94A3B8).copy(alpha = 0.24f))
                    )
                },
                style = Stroke(width = strokePx)
            )
        }
    }

/**
 * Adaptive Blue-Tinted Frosted Glass surface with deep navy-to-electric-blue gradient
 * and a 1.dp soft blue-white top-lit glass rim.
 */
internal fun Modifier.adaptiveBlueGlass(
    shape: Shape,
    isDark: Boolean = true
): Modifier = this
    .clip(shape)
    .background(
        brush = if (isDark) {
            Brush.verticalGradient(
                listOf(
                    Color(0xFF172B56).copy(alpha = 0.85f),
                    Color(0xFF0E1933).copy(alpha = 0.82f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xFF1D4ED8).copy(alpha = 0.92f),
                    Color(0xFF172554).copy(alpha = 0.90f)
                )
            )
        },
        shape = shape
    )
    .drawWithContent {
        drawContent()
        val strokePx = 1.dp.toPx()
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
                brush = Brush.verticalGradient(
                    listOf(
                        SoftBlue.copy(alpha = 0.35f),
                        ElectricBlue.copy(alpha = 0.10f)
                    )
                ),
                style = Stroke(width = strokePx)
            )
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
 * Top app bar featuring the Shiftly mark and bold title on the upper-left,
 * and two circular AdaptiveDarkGlass icon buttons (History and Notifications) on the upper-right.
 */
@Composable
fun HomeAppBarHeader(
    unreadCount: Int = 0,
    isHistoryOpen: Boolean = false,
    isInboxOpen: Boolean = false,
    onHistoryClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    val colors = ShiftlyColors.current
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
            .padding(horizontal = 20.dp),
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
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Shiftly",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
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
                    .adaptiveDarkGlass(shape = CircleShape, isDark = colors.isDark)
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
                    tint = if (isHistoryOpen) ElectricBlue else colors.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            val bellInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .iconTapScale(bellInteraction)
                    .adaptiveDarkGlass(shape = CircleShape, isDark = colors.isDark)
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
                    tint = if (isInboxOpen) ElectricBlue else colors.textPrimary,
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
                            .background(RoseAlert)
                    )
                }
            }
        }
    }
}

/**
 * Blue-Tinted Adaptive Glass Cash Flow Hero Card with paired Gain and Loss translucent glass
 * sub-containers and a 48.dp x 48.dp visibility toggle.
 */
@Composable
fun HomeCashFlowHeroCard(
    state: HomeUiState,
    onToggleBalancePrivacy: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val currency = state.currencySymbol

    val gainText = if (state.isBalanceHidden) {
        "+${currency}••••"
    } else {
        "+${ShiftlyFormatters.formatCurrency(currency, state.totalGain.coerceAtLeast(0.0))}"
    }
    val lossText = if (state.isBalanceHidden) {
        "-${currency}••••"
    } else {
        "-${ShiftlyFormatters.formatCurrency(currency, state.totalLoss.coerceAtLeast(0.0))}"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .adaptiveBlueGlass(shape = CashFlowHeroShape, isDark = colors.isDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cash Flow",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = SoftBlue,
                    maxLines = 1,
                    modifier = Modifier.semantics { heading() }
                )

                val eyeInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .iconTapScale(eyeInteraction)
                        .clickable(
                            interactionSource = eyeInteraction,
                            indication = null,
                            role = Role.Button
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleBalancePrivacy()
                        }
                        .semantics {
                            contentDescription = if (state.isBalanceHidden) "Show cash flow" else "Hide cash flow"
                        },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = if (state.isBalanceHidden) R.drawable.ic_lucide_eye_off else R.drawable.ic_lucide_eye,
                        contentDescription = null,
                        tint = SoftBlue,
                        triggerKey = state.isBalanceHidden,
                        animateOnMount = false,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            ShiftlyAnimatedCurrencyText(
                currencySymbol = currency,
                amount = state.netCashFlow,
                isHidden = state.isBalanceHidden,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 42.sp
                ).tabular(),
                color = PureWhite,
                maxLines = 1,
                softWrap = false
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(GlassSubMetricShape)
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Gain",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = SoftBlue.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                    Text(
                        text = gainText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold
                        ).tabular(),
                        color = EmeraldSuccess,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(GlassSubMetricShape)
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Loss",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = SoftBlue.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                    Text(
                        text = lossText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold
                        ).tabular(),
                        color = RoseAlert,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun formatCutoffRangeLabel(startDate: LocalDate, endDate: LocalDate): String {
    val monthFormatter = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)
    val startMonth = startDate.format(monthFormatter)
    val endMonth = endDate.format(monthFormatter)
    return if (startDate.month == endDate.month && startDate.year == endDate.year) {
        "$startMonth ${startDate.dayOfMonth} to ${endDate.dayOfMonth}"
    } else {
        "$startMonth ${startDate.dayOfMonth} to $endMonth ${endDate.dayOfMonth}"
    }
}

/**
 * Adaptive Dark Frosted Glass card for Shift Pay cutoff earnings.
 * Full-card tap navigates directly to Duties / Shifts.
 */
@Composable
fun HomeShiftPayCard(
    cutoffSummary: CutoffShiftSummary,
    currencySymbol: String,
    isBalanceHidden: Boolean,
    onNavigateToDuties: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val cutoffRangeLabel = remember(cutoffSummary.window.startDate, cutoffSummary.window.endDate) {
        formatCutoffRangeLabel(cutoffSummary.window.startDate, cutoffSummary.window.endDate)
    }
    val hoursLabel = remember(cutoffSummary.totalHours) {
        ShiftlyFormatters.formatHours(cutoffSummary.totalHours, compact = true)
    }
    val earningsText = if (isBalanceHidden) {
        "${currencySymbol}••••"
    } else {
        ShiftlyFormatters.formatCurrency(currencySymbol, cutoffSummary.totalEarnings)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .defaultMinSize(minHeight = 48.dp)
            .adaptiveDarkGlass(shape = GlassCardShape, isDark = colors.isDark)
            .shiftlyPressClickable(role = Role.Button, onClick = onNavigateToDuties)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "Shift Pay",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = earningsText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 28.sp
                ).tabular(),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$hoursLabel • $cutoffRangeLabel",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium
                ).tabular(),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Adaptive Dark Frosted Glass card for Active Loans with ElectricBlue Pay or Add Loan actions.
 */
@Composable
fun HomeActiveLoansCard(
    activeLoans: List<HomeActiveLoanItem>,
    currencySymbol: String,
    isBalanceHidden: Boolean,
    onPayLoan: (HomeActiveLoanItem) -> Unit,
    onAddLoan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .adaptiveDarkGlass(shape = GlassCardShape, isDark = colors.isDark)
    ) {
        if (activeLoans.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Loans",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "No active loans",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                val addLoanInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddLoan()
                    },
                    interactionSource = addLoanInteraction,
                    shape = LoanActionButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = PureWhite
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        focusedElevation = 0.dp,
                        hoveredElevation = 0.dp,
                        disabledElevation = 0.dp
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .shiftlyPressEffect(addLoanInteraction)
                ) {
                    Text(
                        text = "Add Loan",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Loans",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.semantics { heading() }
                )

                activeLoans.forEach { loan ->
                    HomeActiveLoanRow(
                        loan = loan,
                        currencySymbol = currencySymbol,
                        isBalanceHidden = isBalanceHidden,
                        onPayClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPayLoan(loan)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeActiveLoanRow(
    loan: HomeActiveLoanItem,
    currencySymbol: String,
    isBalanceHidden: Boolean,
    onPayClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val remainingLabel = if (isBalanceHidden) {
        "${currencySymbol}••••"
    } else {
        ShiftlyFormatters.formatCurrency(currencySymbol, loan.remainingBalance)
    }
    val metaLabel = if (loan.nextDueDateLabel.isNotBlank()) {
        "$remainingLabel • ${loan.nextDueDateLabel}"
    } else {
        remainingLabel
    }
    val metaColor = if (loan.dueStatus == LoanDueStatus.OVERDUE) {
        if (colors.isDark) RoseAlert else colors.coralInk
    } else {
        colors.textSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = loan.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = metaLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium
                ).tabular(),
                color = metaColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val payInteraction = remember { MutableInteractionSource() }
        Button(
            onClick = onPayClick,
            interactionSource = payInteraction,
            shape = LoanActionButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricBlue,
                contentColor = PureWhite
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
                disabledElevation = 0.dp
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            modifier = Modifier
                .defaultMinSize(minWidth = 72.dp, minHeight = 48.dp)
                .shiftlyPressEffect(payInteraction)
        ) {
            Text(
                text = "Pay",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Standard Material 3 ModalBottomSheet for Notifications (Jakob's Law & Fitts's Law).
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
                    .background(
                        visual.tileColor.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
                    ),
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
 * Material 3 ModalBottomSheet for Recent Activity history triggered by the top-right History button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRecentActivityBottomSheet(
    timelineItems: List<TimelineActivityItem>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onTimelineItemClick: (TimelineActivityItem) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFilter by remember { mutableStateOf(ActivityFilter.ALL) }
    var isExpanded by remember { mutableStateOf(false) }

    val filteredTimeline = remember(timelineItems, selectedFilter) {
        when (selectedFilter) {
            ActivityFilter.ALL -> timelineItems
            ActivityFilter.SHIFTS -> timelineItems.filterIsInstance<TimelineActivityItem.ShiftActivity>()
            ActivityFilter.EXPENSES -> timelineItems.filter {
                it is TimelineActivityItem.ExpenseActivity ||
                    it is TimelineActivityItem.LoanPaymentActivity
            }
        }
    }
    val displayedTimeline = remember(filteredTimeline, isExpanded) {
        if (isExpanded) filteredTimeline else filteredTimeline.take(6)
    }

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
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = filteredTimeline.size.toString(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ).tabular(),
                        color = colors.textSecondary
                    )
                }

                val viewAllInteraction = remember { MutableInteractionSource() }
                TextButton(
                    onClick = { isExpanded = !isExpanded },
                    enabled = filteredTimeline.size > 6,
                    interactionSource = viewAllInteraction,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .shiftlyPressEffect(viewAllInteraction, enabled = filteredTimeline.size > 6)
                ) {
                    Text(
                        text = if (isExpanded) "Show Less" else "View All",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (filteredTimeline.size > 6) ElectricBlue else colors.disabledContent
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActivityFilter.entries.forEach { filter ->
                    val isTabSelected = selectedFilter == filter
                    val tabTextColor = if (isTabSelected) ElectricBlue else colors.textSecondary
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab
                            ) {
                                if (!isTabSelected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                selectedFilter = filter
                            }
                            .semantics {
                                selected = isTabSelected
                                contentDescription = "${filter.label} filter"
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = if (isTabSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tabTextColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (displayedTimeline.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedFilter != ActivityFilter.ALL) {
                            "No ${selectedFilter.label.lowercase()} yet"
                        } else {
                            "No activity yet"
                        },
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        items = displayedTimeline,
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
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("hh:mm a", locale) }
    val zone = remember { ZoneId.systemDefault() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var amountText by remember(loan.id) {
        mutableStateOf(formatPaymentEditableAmount(loan.suggestedPayment))
    }
    var selectedDate by remember(loan.id) { mutableStateOf(LocalDate.now()) }
    var selectedTime by remember(loan.id) { mutableStateOf(LocalTime.now()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) { parseDecimalAmountInput(amountText) }
    val isOverRemaining = parsedAmount != null && parsedAmount > loan.remainingBalance + 0.009
    val isValid = parsedAmount != null && parsedAmount > 0.0 && !isOverRemaining

    val inputTextStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Medium,
        color = colors.textPrimary,
        textAlign = TextAlign.Start
    ).tabular()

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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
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
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "Remaining balance: ${ShiftlyFormatters.formatCurrency(currencySymbol, loan.remainingBalance)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium
                    ).tabular(),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Amount",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (isOverRemaining) RoseAlert else colors.textSecondary
                    )
                    Surface(
                        shape = HomeInputBoxShape,
                        color = colors.cardElevated,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currencySymbol,
                                style = inputTextStyle.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary
                                )
                            )
                            BasicTextField(
                                value = amountText,
                                onValueChange = { input ->
                                    amountText = sanitizeDecimalAmountInput(input)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                cursorBrush = SolidColor(ElectricBlue),
                                textStyle = inputTextStyle.copy(
                                    color = if (isOverRemaining) RoseAlert else colors.textPrimary
                                ),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (amountText.isEmpty()) {
                                            Text(
                                                text = "0.00",
                                                style = inputTextStyle.copy(color = colors.textMuted)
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

                LoanPaymentSelectorBox(
                    label = "Payment Date",
                    value = selectedDate.format(dateFormatter),
                    leadingIconRes = R.drawable.ic_lucide_calendar,
                    onClick = { showDatePicker = true }
                )

                LoanPaymentSelectorBox(
                    label = "Payment Time",
                    value = selectedTime.format(timeFormatter),
                    leadingIconRes = R.drawable.ic_lucide_clock,
                    onClick = { showTimePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            val saveInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    val amount = parsedAmount ?: return@Button
                    val paymentMillis = ZonedDateTime.of(selectedDate, selectedTime, zone)
                        .toInstant()
                        .toEpochMilli()
                    onSave(amount, paymentMillis)
                },
                enabled = isValid,
                interactionSource = saveInteraction,
                shape = HomeActionButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = PureWhite,
                    disabledContainerColor = ElectricBlue.copy(alpha = 0.4f),
                    disabledContentColor = PureWhite.copy(alpha = 0.7f)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp,
                    disabledElevation = 0.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .height(50.dp)
                    .shiftlyPressEffect(saveInteraction, enabled = isValid)
            ) {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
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
                        color = ElectricBlue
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
                        color = colors.textSecondary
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
                    currentYearContentColor = ElectricBlue,
                    selectedYearContentColor = PureWhite,
                    selectedYearContainerColor = ElectricBlue,
                    dayContentColor = colors.textPrimary,
                    disabledDayContentColor = colors.textSecondary.copy(alpha = 0.45f),
                    selectedDayContentColor = PureWhite,
                    selectedDayContainerColor = ElectricBlue,
                    todayContentColor = ElectricBlue,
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
                        selectorColor = ElectricBlue,
                        containerColor = colors.surface,
                        periodSelectorBorderColor = Color.Transparent,
                        periodSelectorSelectedContainerColor = ElectricBlue,
                        periodSelectorUnselectedContainerColor = colors.cardElevated,
                        periodSelectorSelectedContentColor = PureWhite,
                        periodSelectorUnselectedContentColor = colors.textPrimary,
                        timeSelectorSelectedContainerColor = ElectricBlue,
                        timeSelectorUnselectedContainerColor = colors.cardElevated,
                        timeSelectorSelectedContentColor = PureWhite,
                        timeSelectorUnselectedContentColor = colors.textPrimary
                    )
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
            color = colors.cardElevated,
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
            .adaptiveDarkGlass(shape = GlassCardShape, isDark = colors.isDark)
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
                        .background(
                            primary.accentColor.copy(alpha = if (colors.isDark) 0.18f else 0.12f)
                        ),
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
                                    .background(
                                        item.accentColor.copy(alpha = if (colors.isDark) 0.18f else 0.12f)
                                    ),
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
    val gainColor = if (colors.isDark) EmeraldSuccess else colors.mintInk
    val lossColor = if (colors.isDark) RoseAlert else colors.coralInk
    val iconRes = when (item) {
        is TimelineActivityItem.ShiftActivity -> R.drawable.ic_lucide_clock
        is TimelineActivityItem.ExtraIncomeActivity -> R.drawable.ic_lucide_trending_up
        is TimelineActivityItem.ExpenseActivity -> categoryIcon(item.category)
        is TimelineActivityItem.LoanPaymentActivity -> R.drawable.ic_lucide_file_text
    }

    Surface(
        shape = NotificationItemShape,
        color = colors.cardElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(NotificationItemShape)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {}
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(colors.surface),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    tint = colors.textPrimary,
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
                            "${item.timeRange} • ${item.dateLabel}"
                        } else {
                            "${item.timeRange} • ${item.durationLabel}"
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = shiftMeta,
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = colors.textSecondary,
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
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.subtitleTag} • ${item.timeLabel}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = colors.textSecondary,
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
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.category} • ${item.timeLabel}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = colors.textSecondary,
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
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Loan Payment • ${item.timeLabel}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = colors.textSecondary,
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
                        color = gainColor,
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
                        color = gainColor,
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
                        color = lossColor,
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
                        color = lossColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

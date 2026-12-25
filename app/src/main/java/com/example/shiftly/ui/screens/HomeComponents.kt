package com.example.shiftly.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.R
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.rememberAnimatedCurrencyAmount
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.screens.profile.UpdateState
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberReduceMotionEnabled
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.CutoffShiftSummary
import com.example.shiftly.utils.ShiftlyFormatters
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private val HomeFlatCardShape = ShiftlyShapes.Card
private val CashFlowHeroShape = HomeFlatCardShape
private val CompactGlassCardShape = HomeFlatCardShape
private val GlassSubMetricShape = ShiftlyShapes.Control
internal val HomeInputBoxShape = ShiftlyShapes.Control
internal val HeadsUpBannerShape = HomeFlatCardShape
internal val SmokedSheetTopShape = ShiftlyShapes.Sheet
internal const val HEADS_UP_AUTO_DISMISS_MS = 4_200L

/**
 * Clean, flat Home card surface with a uniform thin outline and zero drop shadow.
 */
@Composable
internal fun Modifier.homeFlatSurface(
    shape: Shape = HomeFlatCardShape,
    backgroundColor: Color = ShiftlyColors.current.card
): Modifier {
    return this
        .clip(shape)
        .background(backgroundColor, shape)
        .shiftlyCardDepthOutline(shape = shape, variant = ShiftlyOutlineVariant.CARD)
}

/**
 * Flat modal bottom sheet surface adapting to Dark/Light theme with rounded top radii and zero outline.
 */
@Composable
fun Modifier.smokedGlassSheet(
    shape: Shape = SmokedSheetTopShape
): Modifier = this
    .clip(shape)
    .background(ShiftlyColors.current.sheetSurface, shape)

/**
 * Kept as a flat no-op so all cards stay clean, flat, and shadowless in both Light and Dark themes.
 */
@Composable
fun Modifier.shiftlyLightCardElevation(
    shape: Shape = ShiftlyShapes.Card,
    elevation: Dp = 0.dp
): Modifier = this

/**
 * Flat themed surface card with a crisp uniform thin outline and zero drop shadow.
 */
@Composable
fun Modifier.oledFlatSurface(
    shape: Shape = GlassSubMetricShape,
    backgroundColor: Color = ShiftlyColors.current.card,
    borderColor: Color = Color.Transparent,
    shadowElevation: Dp = 0.dp,
    withDepthOutline: Boolean = (borderColor == Color.Transparent)
): Modifier {
    val colors = ShiftlyColors.current
    val outlineVariant = if (backgroundColor == colors.card) {
        ShiftlyOutlineVariant.CARD
    } else {
        ShiftlyOutlineVariant.INPUT
    }
    return this
        .clip(shape)
        .background(backgroundColor, shape)
        .then(
            if (borderColor != Color.Transparent) {
                Modifier.border(
                    width = 1.dp,
                    color = borderColor,
                    shape = shape
                )
            } else if (withDepthOutline) {
                Modifier.shiftlyCardDepthOutline(shape = shape, variant = outlineVariant)
            } else {
                Modifier
            }
        )
}

@Composable
internal fun Modifier.iconTapScale(interactionSource: MutableInteractionSource): Modifier {
    val reduceMotion = rememberReduceMotionEnabled()
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (!reduceMotion && pressed) ShiftlyMotion.PRESS_SCALE else 1f,
        animationSpec = ShiftlyMotion.tactilePressSpring(),
        label = "iconTapScale"
    )
    return this.graphicsLayer {
        val s = scaleState.value
        scaleX = s
        scaleY = s
    }
}

/**
 * Formats Home currency amounts without rounding up: truncates to at most 2 decimal places,
 * drops `.00` on whole numbers, and strips trailing zeros.
 */
fun formatHomeCurrency(
    symbol: String,
    amount: Double,
    showPlus: Boolean = false,
    showMinus: Boolean = false
): String {
    val cleanSymbol = symbol.trim()
    val safe = if (amount.isFinite()) amount else 0.0
    val truncated = BigDecimal.valueOf(safe).setScale(2, RoundingMode.DOWN)
    val absTruncated = truncated.abs()
    val prefix = when {
        truncated.compareTo(BigDecimal.ZERO) < 0 -> "-"
        showMinus && absTruncated.compareTo(BigDecimal.ZERO) > 0 -> "-"
        showPlus && absTruncated.compareTo(BigDecimal.ZERO) > 0 -> "+"
        else -> ""
    }
    val stripped = absTruncated.stripTrailingZeros()
    val pattern = when {
        stripped.scale() <= 0 -> "#,##0"
        stripped.scale() == 1 -> "#,##0.0"
        else -> "#,##0.00"
    }
    val formatted = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(stripped)
    return "$prefix$cleanSymbol$formatted"
}

@Composable
fun ShiftlyBrandMark(
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val cornerRadius = (size.value * 0.30f).dp
    val tileShape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (!colors.isDark) {
                    Modifier.shadow(
                        elevation = 4.dp,
                        shape = tileShape,
                        clip = false,
                        ambientColor = colors.accentGradientEnd.copy(alpha = 0.28f),
                        spotColor = colors.accentGradientStart.copy(alpha = 0.42f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(tileShape)
            .border(
                width = 1.dp,
                color = if (colors.isDark) Color.White.copy(alpha = 0.20f) else Color(0xFF1A2233).copy(alpha = 0.10f),
                shape = tileShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.shifty_app_logo),
            contentDescription = "Shifty",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size)
        )
    }
}

@Composable
fun HomeAppBarHeader(
    unreadCount: Int = 0,
    isInboxOpen: Boolean = false,
    balancesHidden: Boolean = false,
    onToggleBalancesHidden: (() -> Unit)? = null,
    onNotificationClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    updateState: UpdateState = UpdateState.Idle,
    installedVersion: String = "",
    onUpdateClick: (() -> Unit)? = null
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
            .padding(start = 16.dp, end = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            ShiftlyBrandMark(size = 30.dp)
            Text(
                text = "Shifty",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onUpdateClick != null) {
                val showUpdateBadge = updateState is UpdateState.Available ||
                    updateState is UpdateState.Downloading ||
                    updateState is UpdateState.ReadyToInstall
                val reduceMotionHeader = rememberReduceMotionEnabled()
                AnimatedVisibility(
                    visible = showUpdateBadge,
                    enter = if (reduceMotionHeader) {
                        fadeIn(tween(0))
                    } else {
                        fadeIn(tween(150, easing = ShiftlyMotion.FluidEasing)) +
                            scaleIn(
                                initialScale = 0.90f,
                                animationSpec = ShiftlyMotion.snappyControlSpring()
                            ) +
                            expandHorizontally(animationSpec = ShiftlyMotion.sizeSpring())
                    },
                    exit = if (reduceMotionHeader) {
                        fadeOut(tween(0))
                    } else {
                        fadeOut(tween(110, easing = ShiftlyMotion.EmphasizedAccelerate)) +
                            scaleOut(
                                targetScale = 0.90f,
                                animationSpec = tween(110, easing = ShiftlyMotion.EmphasizedAccelerate)
                            ) +
                            shrinkHorizontally(animationSpec = ShiftlyMotion.sizeSpring())
                    }
                ) {
                    HomeTopBarUpdatePill(
                        updateState = updateState,
                        onClick = onUpdateClick
                    )
                }
            }

            if (onToggleBalancesHidden != null) {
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
                            onToggleBalancesHidden()
                        }
                        .semantics {
                            contentDescription = if (balancesHidden) "Show balances" else "Hide balances"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = if (balancesHidden) PhosphorIcons.EyeOff else PhosphorIcons.Eye,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        triggerKey = balancesHidden,
                        animateOnMount = true,
                        modifier = Modifier.size(20.dp)
                    )
                }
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
                    imageVector = if (unreadCount > 0 && !isInboxOpen) PhosphorIcons.NotificationsActive else PhosphorIcons.Notifications,
                    contentDescription = null,
                    tint = if (unreadCount > 0 && !isInboxOpen) colors.azureAccent else colors.iconNeutral,
                    triggerKey = isInboxOpen,
                    animateOnMount = true,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeTopBarUpdatePill(
    updateState: UpdateState,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val badge = when (updateState) {
        is UpdateState.Downloading -> QuadUpdateBadge(
            label = "${updateState.percent}%",
            bg = colors.navActivePillFill,
            fg = colors.azureAccent,
            icon = PhosphorIcons.Download
        )
        is UpdateState.ReadyToInstall -> QuadUpdateBadge(
            label = "Install",
            bg = colors.mintContainer,
            fg = colors.mintTextOnSurface,
            icon = PhosphorIcons.CheckCircle
        )
        else -> QuadUpdateBadge(
            label = "New Update",
            bg = colors.navActivePillFill,
            fg = colors.azureAccent,
            icon = PhosphorIcons.Download
        )
    }
    Row(
        modifier = Modifier
            .padding(end = 2.dp)
            .clip(CircleShape)
            .background(badge.bg, CircleShape)
            .border(width = 1.dp, color = badge.fg.copy(alpha = 0.25f), shape = CircleShape)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (badge.icon != null) {
            Icon(
                imageVector = badge.icon,
                contentDescription = null,
                tint = badge.fg,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = badge.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            ).tabular(),
            color = badge.fg,
            maxLines = 1,
            softWrap = false
        )
    }
}

private data class QuadUpdateBadge(
    val label: String,
    val bg: Color,
    val fg: Color,
    val icon: ImageVector?
)

@Composable
private fun HomeCardViewPill(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .shiftlyPressEffect(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .semantics { this.contentDescription = contentDescription },
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "View",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.1.sp
            ),
            color = colors.textMuted,
            maxLines = 1,
            softWrap = false
        )
        ShiftlyAnimatedIcon(
            imageVector = PhosphorIcons.ChevronRight,
            contentDescription = null,
            tint = colors.iconNeutral,
            animateOnMount = true,
            modifier = Modifier.size(15.dp)
        )
    }
}

/**
 * Pure flat borderless Cash Flow hero card with crisp tabular totals and a clean
 * hairline divider separating Gain and Loss.
 */
@Composable
fun HomeCashFlowHeroCard(
    state: HomeUiState,
    modifier: Modifier = Modifier,
    onToggleBalancesHidden: (() -> Unit)? = null,
    onViewClick: (() -> Unit)? = null,
    onCardClickWithBounds: ((Rect) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val currency = state.currencySymbol
    val isHidden = state.balancesHidden
    val animatedNetCashFlow = rememberAnimatedCurrencyAmount(state.netCashFlow)
    val animatedGain = rememberAnimatedCurrencyAmount(state.totalGain.coerceAtLeast(0.0))
    val animatedLoss = rememberAnimatedCurrencyAmount(state.totalLoss.coerceAtLeast(0.0))
    val hasGain = state.totalGain > 0.004
    val hasLoss = state.totalLoss > 0.004
    val hasAnyMovement = hasGain || hasLoss
    val dividerColor = colors.divider

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cash flow",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
            if (onViewClick != null) {
                HomeCardViewPill(
                    onClick = onViewClick,
                    contentDescription = "View Cash Flow"
                )
            }
        }

        var cashFlowBounds by remember { mutableStateOf<Rect?>(null) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { cashFlowBounds = it.boundsInRoot() }
                .homeFlatSurface(
                    shape = CashFlowHeroShape,
                    backgroundColor = colors.card
                )
                .then(
                    if (onCardClickWithBounds != null) {
                        Modifier.shiftlyPressClickable(role = Role.Button) {
                            cashFlowBounds?.let(onCardClickWithBounds)
                        }
                    } else {
                        Modifier
                    }
                )
                .animateContentSize(ShiftlyMotion.sizeSpring(rememberReduceMotionEnabled()))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!hasAnyMovement) {
                    ShiftlyPrivacyContent(hidden = isHidden) { hidden ->
                        Text(
                            text = if (hidden) "$currency ×××××" else "${currency}0",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                lineHeight = 40.sp,
                                letterSpacing = (-0.6).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "No activity this month",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    ShiftlyPrivacyContent(hidden = isHidden) { hidden ->
                        Text(
                            text = if (hidden) "$currency ×××××" else formatHomeCurrency(currency, animatedNetCashFlow),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                lineHeight = 42.sp,
                                letterSpacing = (-0.8).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (hasAnyMovement) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(dividerColor)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Gain",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                        ShiftlyPrivacyContent(hidden = isHidden) { hidden ->
                            Text(
                                text = when {
                                    !hasGain -> "—"
                                    hidden -> "$currency ××××"
                                    else -> formatHomeCurrency(
                                        symbol = currency,
                                        amount = animatedGain,
                                        showPlus = true
                                    )
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    lineHeight = 20.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (hasGain) colors.mintTextOnSurface else colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Loss",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                        ShiftlyPrivacyContent(hidden = isHidden) { hidden ->
                            Text(
                                text = when {
                                    !hasLoss -> "—"
                                    hidden -> "$currency ××××"
                                    else -> formatHomeCurrency(
                                        symbol = currency,
                                        amount = animatedLoss,
                                        showMinus = true
                                    )
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    lineHeight = 20.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (hasLoss) colors.coralTextOnSurface else colors.textMuted,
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

/**
 * Clean 2-column Pay and Loans cards with outside top-left section labels and expand-zoom bounds capture.
 */
@Composable
fun HomePayAndLoansRow(
    cutoffSummary: CutoffShiftSummary,
    activeLoans: List<HomeActiveLoanItem>,
    currencySymbol: String,
    balancesHidden: Boolean,
    onPayClick: () -> Unit,
    onLoansClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPayClickWithBounds: ((Rect) -> Unit)? = null,
    onLoansClickWithBounds: ((Rect) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val hasCutoffShifts = cutoffSummary.shiftDaysCount > 0 || cutoffSummary.totalEarnings > 0.004
    val shortHours = remember(cutoffSummary.totalHours) {
        val h = cutoffSummary.totalHours
        if (h == h.toLong().toDouble()) "${h.toLong()}h" else String.format(Locale.US, "%.1fh", h)
    }
    val payMeta = if (hasCutoffShifts) "${cutoffSummary.shiftDaysCount}d × $shortHours" else "No shifts yet"
    val topLoan = activeLoans.firstOrNull()
    var payCardBounds by remember { mutableStateOf<Rect?>(null) }
    var loansCardBounds by remember { mutableStateOf<Rect?>(null) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pay card with outside top-left label
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pay",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.semantics { heading() }
                )
                Icon(
                    imageVector = PhosphorIcons.ChevronRight,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(14.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onGloballyPositioned { payCardBounds = it.boundsInRoot() }
                    .homeFlatSurface(
                        shape = HomeFlatCardShape,
                        backgroundColor = colors.card
                    )
                    .shiftlyPressClickable(role = Role.Button) {
                        val b = payCardBounds
                        if (b != null && onPayClickWithBounds != null) {
                            onPayClickWithBounds(b)
                        } else {
                            onPayClick()
                        }
                    }
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (balancesHidden) {
                            "$currencySymbol ××××"
                        } else {
                            formatHomeCurrency(currencySymbol, cutoffSummary.totalEarnings)
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            letterSpacing = (-0.3).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (hasCutoffShifts) colors.textPrimary else colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = payMeta,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Loans card with outside top-left label
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Loans",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.semantics { heading() }
                )
                Icon(
                    imageVector = PhosphorIcons.ChevronRight,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(14.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onGloballyPositioned { loansCardBounds = it.boundsInRoot() }
                    .homeFlatSurface(
                        shape = HomeFlatCardShape,
                        backgroundColor = colors.card
                    )
                    .shiftlyPressClickable(role = Role.Button) {
                        val b = loansCardBounds
                        if (b != null && onLoansClickWithBounds != null) {
                            onLoansClickWithBounds(b)
                        } else {
                            onLoansClick()
                        }
                    }
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                if (topLoan != null) {
                    val monthly = if (topLoan.monthlyInstallment > 0.0) {
                        topLoan.monthlyInstallment
                    } else {
                        topLoan.suggestedPayment
                    }
                    val isOverdue = topLoan.dueStatus == LoanDueStatus.OVERDUE
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = topLoan.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                lineHeight = 22.sp,
                                letterSpacing = (-0.2).sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (balancesHidden) {
                                "$currencySymbol ×××/mo"
                            } else {
                                "${formatHomeCurrency(currencySymbol, monthly)}/mo"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isOverdue) colors.coralTextOnSurface else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(colors.progressTrack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = topLoan.progressFraction.coerceIn(0f, 1f))
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(if (isOverdue) colors.coralBright else colors.azurePrimary)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "None",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 24.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = colors.textMuted,
                            maxLines = 1
                        )
                        Text(
                            text = "All clear",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Unified flat card grouping upcoming bills and pending split-bill reminders
 * with clean 1dp hairline dividers instead of separate floating banners.
 */
@Composable
fun HomeRemindersCard(
    dueSoonBill: HomeUpcomingBillItem?,
    attentionItems: List<HomeAttentionItem>,
    currencySymbol: String,
    balancesHidden: Boolean,
    onBillClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCardBoundsClick: ((Rect) -> Unit)? = null
) {
    if (dueSoonBill == null && attentionItems.isEmpty()) return
    val colors = ShiftlyColors.current
    val dividerColor = colors.divider
    var cardBounds by remember { mutableStateOf<Rect?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Reminders",
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = colors.textSecondary,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .semantics { heading() }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { cardBounds = it.boundsInRoot() }
                .homeFlatSurface(
                    shape = HomeFlatCardShape,
                    backgroundColor = colors.card
                )
        ) {
            if (dueSoonBill != null) {
                val amountColor = if (dueSoonBill.isOverdue) colors.coralTextOnSurface else colors.textPrimary
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .shiftlyPressClickable(role = Role.Button) {
                            cardBounds?.let { onCardBoundsClick?.invoke(it) }
                            onBillClick()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = dueSoonBill.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                lineHeight = 18.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = dueSoonBill.dueLabel,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = if (dueSoonBill.isOverdue) colors.coralTextOnSurface else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (balancesHidden) {
                                "$currencySymbol ×××"
                            } else {
                                formatHomeCurrency(currencySymbol, dueSoonBill.amount)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = amountColor,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = PhosphorIcons.ChevronRight,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            attentionItems.forEachIndexed { index, item ->
                if (dueSoonBill != null || index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(1.dp)
                            .background(dividerColor)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .shiftlyPressClickable(role = Role.Button) {
                            cardBounds?.let { onCardBoundsClick?.invoke(it) }
                            item.onClick()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                lineHeight = 18.sp
                            ).tabular(),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ).tabular(),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = PhosphorIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

/**
 * Slim borderless interactive strip for bills due soon.
 */
@Composable
fun HomeLiveActionStrip(
    dueSoonBill: HomeUpcomingBillItem?,
    currencySymbol: String,
    balancesHidden: Boolean,
    onBillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bill = dueSoonBill ?: return
    val colors = ShiftlyColors.current
    val textAccent = if (bill.isOverdue) colors.coralTextOnSurface else colors.azureAccent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .homeFlatSurface(
                shape = HomeFlatCardShape,
                backgroundColor = colors.card
            )
            .shiftlyPressClickable(role = Role.Button, onClick = onBillClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${bill.title} · ${bill.dueLabel}",
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        )
        Text(
            text = if (balancesHidden) {
                "$currencySymbol ××× · Pay"
            } else {
                "${formatHomeCurrency(currencySymbol, bill.amount)} · Pay"
            },
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum"
            ),
            color = textAccent,
            maxLines = 1
        )
    }
}


data class HomeAttentionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

/**
 * Attention banner showing high-priority alerts in strict monochrome.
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
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .homeFlatSurface(
                shape = CompactGlassCardShape,
                backgroundColor = colors.card
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(ShiftlyMotion.sizeSpring(rememberReduceMotionEnabled()))
        ) {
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
                    imageVector = primary.icon,
                    contentDescription = null,
                    tint = colors.iconNeutral,
                    animateOnMount = true,
                    modifier = Modifier.size(19.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = primary.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ).tabular(),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = primary.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ).tabular(),
                        color = colors.textSecondaryStrong,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (secondaryItems.isNotEmpty()) {
                    val expandInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(colors.navActivePillFill, CircleShape)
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
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.4.sp
                            ).tabular(),
                            color = colors.azureAccent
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
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = colors.iconNeutral,
                                animateOnMount = true,
                                modifier = Modifier.size(19.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ).tabular(),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontSize = 12.sp
                                    ).tabular(),
                                    color = colors.textSecondaryStrong,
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

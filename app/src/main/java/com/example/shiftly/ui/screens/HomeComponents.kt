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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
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
import com.example.shiftly.ui.components.ShiftlyFolderSectionCard
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.buildHeroCurrencyAnnotatedString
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
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private val HomeFlatCardShape = RoundedCornerShape(22.dp)
private val CashFlowHeroShape = HomeFlatCardShape
private val CompactGlassCardShape = HomeFlatCardShape
private val GlassSubMetricShape = ShiftlyShapes.Control
internal val HomeInputBoxShape = ShiftlyShapes.Control
internal val HeadsUpBannerShape = HomeFlatCardShape
internal val SmokedSheetTopShape = ShiftlyShapes.Sheet
internal const val HEADS_UP_AUTO_DISMISS_MS = 4_200L

@Composable
private fun HomeEditorialSectionHeader(
    title: String,
    trailingText: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.2.sp
            ),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ).tabular(),
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean, flat borderless Home card surface with light-mode drop shadow.
 */
@Composable
internal fun Modifier.homeFlatSurface(
    shape: Shape = HomeFlatCardShape,
    backgroundColor: Color = ShiftlyColors.current.card
): Modifier {
    return this
        .shiftlyLightCardElevation(shape = shape)
        .clip(shape)
        .background(backgroundColor, shape)
}

/**
 * Modern modal bottom sheet surface adapting to Dark/Light theme with rounded top radii
 * and a whisper-thin top specular rim fading gently down the edges.
 */
@Composable
fun Modifier.smokedGlassSheet(
    shape: Shape = SmokedSheetTopShape
): Modifier {
    val colors = ShiftlyColors.current
    val rimColor = if (colors.isDark) colors.hairlineRim else colors.divider
    val rimBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to rimColor,
            0.22f to rimColor.copy(alpha = rimColor.alpha * 0.35f),
            0.55f to Color.Transparent
        )
    )
    return this
        .clip(shape)
        .background(colors.sheetSurface, shape)
        .border(width = 0.75.dp, brush = rimBrush, shape = shape)
}

/**
 * Soft elevation shadow applied around cards and grouped sections across Light and Dark modes.
 */
@Composable
fun Modifier.shiftlyLightCardElevation(
    shape: Shape = ShiftlyShapes.Card,
    elevation: Dp = 4.dp
): Modifier {
    val colors = ShiftlyColors.current
    if (colors.isDark) return this
    val resolvedElevation = elevation.coerceIn(2.dp, 6.dp)
    return this.shadow(
        elevation = resolvedElevation,
        shape = shape,
        clip = false,
        ambientColor = Color.Black.copy(alpha = 0.08f),
        spotColor = Color.Black.copy(alpha = 0.14f)
    )
}

/**
 * Flat themed surface card with a crisp uniform thin outline and light-mode elevation shadow.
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
        .then(
            if (backgroundColor == colors.card) {
                Modifier.shiftlyLightCardElevation(shape = shape)
            } else {
                Modifier
            }
        )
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
 * Formats Home currency amounts without rounding up: truncates to at most 3 decimal places,
 * drops `.000` on whole numbers, and strips trailing zeros.
 */
fun formatHomeCurrency(
    symbol: String,
    amount: Double,
    showPlus: Boolean = false,
    showMinus: Boolean = false
): String = ShiftlyFormatters.formatCurrency(
    symbol = symbol,
    amount = amount,
    showPlus = showPlus,
    showMinus = showMinus
)

@Composable
fun ShiftlyBrandMark(
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    val cornerRadius = (size.value * 0.30f).dp
    val tileShape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(tileShape),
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
        Box(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .clip(ShiftlyShapes.Control)
                    .then(
                        if (onUpdateClick != null) {
                            Modifier.shiftlyPressClickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateClick()
                            }
                        } else {
                            Modifier
                        }
                    )
                    .padding(end = 8.dp, top = 4.dp, bottom = 4.dp)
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
                        fadeIn(tween(145, easing = ShiftlyMotion.FluidEasing)) +
                            expandHorizontally(animationSpec = ShiftlyMotion.sizeSpring())
                    },
                    exit = if (reduceMotionHeader) {
                        fadeOut(tween(0))
                    } else {
                        fadeOut(tween(105, easing = ShiftlyMotion.EmphasizedAccelerate)) +
                            shrinkHorizontally(animationSpec = ShiftlyMotion.sizeSpring())
                    }
                ) {
                    HomeTopBarUpdatePill(
                        updateState = updateState,
                        onClick = onUpdateClick
                    )
                }
            }

            val bellInteraction = remember { MutableInteractionSource() }
            val hasUnread = unreadCount > 0 && !isInboxOpen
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
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasUnread || isInboxOpen) {
                                colors.azureAccent.copy(alpha = 0.12f)
                            } else {
                                colors.card
                            },
                            CircleShape
                        )
                        .then(
                            if (hasUnread || isInboxOpen) {
                                Modifier.border(0.5.dp, colors.azureAccent.copy(alpha = 0.25f), CircleShape)
                            } else {
                                Modifier.border(0.5.dp, colors.divider, CircleShape)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = if (hasUnread) PhosphorIcons.NotificationsActive else PhosphorIcons.Notifications,
                        contentDescription = null,
                        tint = if (hasUnread || isInboxOpen) colors.azureAccent else colors.iconNeutral,
                        triggerKey = isInboxOpen,
                        animateOnMount = true,
                        modifier = Modifier.size(19.dp)
                    )
                    if (hasUnread) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(colors.azurePrimary, CircleShape)
                        )
                    }
                }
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
            .padding(end = 4.dp)
            .clip(CircleShape)
            .background(badge.bg, CircleShape)
            .border(0.5.dp, badge.fg.copy(alpha = 0.22f), CircleShape)
            .shiftlyPressClickable(role = Role.Button) {
                haptics.lightTick()
                onClick()
            }
            .padding(horizontal = 10.dp, vertical = 6.dp),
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
    val maskedAmount = "${currency.trim()} ••••"
    val isHidden = state.balancesHidden
    val animatedNetCashFlow = rememberAnimatedCurrencyAmount(state.netCashFlow)
    val animatedGain = rememberAnimatedCurrencyAmount(state.totalGain.coerceAtLeast(0.0))
    val animatedLoss = rememberAnimatedCurrencyAmount(state.totalLoss.coerceAtLeast(0.0))
    val hasGain = state.totalGain > 0.004
    val hasLoss = state.totalLoss > 0.004
    val hasAnyMovement = hasGain || hasLoss
    val totalFlow = (state.totalGain.coerceAtLeast(0.0) + state.totalLoss.coerceAtLeast(0.0))
    val gainRatio = if (totalFlow > 0.004) (state.totalGain.coerceAtLeast(0.0) / totalFlow).toFloat().coerceIn(0f, 1f) else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HomeEditorialSectionHeader(
            title = "Cash flow",
            trailingText = state.cashFlowMonthLabel
        )

        val cashFlowBoundsRef = remember { arrayOfNulls<Rect>(1) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { cashFlowBoundsRef[0] = it.boundsInRoot() }
                .shiftlyLightCardElevation(shape = CashFlowHeroShape)
                .clip(CashFlowHeroShape)
                .background(colors.card, CashFlowHeroShape)
                .border(0.5.dp, colors.divider, CashFlowHeroShape)
                .then(
                    if (onCardClickWithBounds != null) {
                        Modifier.shiftlyPressClickable(role = Role.Button) {
                            cashFlowBoundsRef[0]?.let(onCardClickWithBounds)
                        }
                    } else {
                        Modifier
                    }
                )
                .animateContentSize(ShiftlyMotion.sizeSpring(rememberReduceMotionEnabled()))
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Net balance",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp
                        ),
                        color = colors.textSecondary
                    )
                    Icon(
                        imageVector = PhosphorIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }

                val heroStyle = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-0.8).sp,
                    fontFeatureSettings = "tnum"
                )
                ShiftlyPrivacyContent(hidden = isHidden) { hidden ->
                    if (hidden) {
                        Text(
                            text = maskedAmount,
                            style = heroStyle,
                            color = if (hasAnyMovement) colors.textPrimary else colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (!hasAnyMovement) {
                        Text(
                            text = "${currency.trim()}0",
                            style = heroStyle,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        val formattedNet = formatHomeCurrency(currency, animatedNetCashFlow)
                        Text(
                            text = buildHeroCurrencyAnnotatedString(
                                formattedAmount = formattedNet,
                                style = heroStyle,
                                decimalColor = colors.textMuted
                            ),
                            style = heroStyle,
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!hasAnyMovement) {
                    Text(
                        text = "No activity logged this month",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp
                        ),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (hasAnyMovement) {
                // Slim Gain vs Loss ratio bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.progressTrack),
                    horizontalArrangement = Arrangement.spacedBy(if (hasGain && hasLoss) 3.dp else 0.dp)
                ) {
                    if (hasGain) {
                        Box(
                            modifier = Modifier
                                .weight(gainRatio.coerceAtLeast(0.05f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(colors.mintInk)
                        )
                    }
                    if (hasLoss) {
                        Box(
                            modifier = Modifier
                                .weight((1f - gainRatio).coerceAtLeast(0.05f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(colors.coralBright)
                        )
                    }
                }

                // Tonal Gain / Loss breakdown pill
                val breakdownShape = RoundedCornerShape(16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(breakdownShape)
                        .background(colors.inputSurface, breakdownShape)
                        .border(0.5.dp, colors.divider, breakdownShape)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(colors.mintInk, CircleShape)
                            )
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
                        }
                        ShiftlyPrivacyContent(hidden = isHidden) { hidden ->
                            Text(
                                text = when {
                                    !hasGain -> "—"
                                    hidden -> maskedAmount
                                    else -> formatHomeCurrency(
                                        symbol = currency,
                                        amount = animatedGain,
                                        showPlus = true
                                    )
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.5.sp,
                                    lineHeight = 20.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (hasGain) colors.mintTextOnSurface else colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .width(0.5.dp)
                            .fillMaxHeight()
                            .background(colors.divider)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(colors.coralBright, CircleShape)
                            )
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
                        }
                        ShiftlyPrivacyContent(hidden = isHidden) { hidden ->
                            Text(
                                text = when {
                                    !hasLoss -> "—"
                                    hidden -> maskedAmount
                                    else -> formatHomeCurrency(
                                        symbol = currency,
                                        amount = animatedLoss,
                                        showMinus = true
                                    )
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.5.sp,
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
 * Shift calendar card + two-column Active loans and IOU summary row.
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
    openIouCount: Int = 0,
    owedToMeTotal: Double = 0.0,
    iOweTotal: Double = 0.0,
    pendingSplitsOwed: Double = 0.0,
    onIouClick: () -> Unit = {},
    onPendingSplitsClick: () -> Unit = {},
    currentMonth: YearMonth = YearMonth.now(),
    currentMonthShiftDays: Set<Int> = emptySet(),
    loggedShiftEpochDays: Set<Long> = emptySet(),
    onPreviousMonth: (() -> Unit)? = null,
    onNextMonth: (() -> Unit)? = null,
    onPayClickWithBounds: ((Rect) -> Unit)? = null,
    onLoansClickWithBounds: ((Rect) -> Unit)? = null,
    onIouClickWithBounds: ((Rect) -> Unit)? = null,
    onPendingSplitsClickWithBounds: ((Rect) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val reduceMotion = rememberReduceMotionEnabled()
    val locale = LocalConfiguration.current.locales[0]
    val maskedAmount = "${currencySymbol.trim()} ••••"
    val monthYearLabel = remember(currentMonth, locale) {
        currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }
    val displayedMonthDaysCount = remember(currentMonth, loggedShiftEpochDays, currentMonthShiftDays) {
        if (loggedShiftEpochDays.isNotEmpty()) {
            val daysInMonth = currentMonth.lengthOfMonth()
            (1..daysInMonth).count { d -> currentMonth.atDay(d).toEpochDay() in loggedShiftEpochDays }
        } else {
            currentMonthShiftDays.size
        }
    }
    val topLoan = activeLoans.firstOrNull()
    val hasOpenIous = openIouCount > 0 || owedToMeTotal > 0.004 || iOweTotal > 0.004
    val usePendingSplitsInIouCard = !hasOpenIous && pendingSplitsOwed > 0.004
    val showIouCard = hasOpenIous || usePendingSplitsInIouCard
    val payCardBoundsRef = remember { arrayOfNulls<Rect>(1) }
    val loansCardBoundsRef = remember { arrayOfNulls<Rect>(1) }
    val iouCardBoundsRef = remember { arrayOfNulls<Rect>(1) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Shift calendar card with editorial header and cutoff summary footer
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeEditorialSectionHeader(
                title = "Work shifts",
                trailingText = if (displayedMonthDaysCount > 0) {
                    "$displayedMonthDaysCount ${if (displayedMonthDaysCount == 1) "shift" else "shifts"}"
                } else {
                    "Schedule"
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { payCardBoundsRef[0] = it.boundsInRoot() }
                    .shiftlyLightCardElevation(shape = HomeFlatCardShape)
                    .clip(HomeFlatCardShape)
                    .background(colors.card, HomeFlatCardShape)
                    .border(0.5.dp, colors.divider, HomeFlatCardShape)
                    .shiftlyPressClickable(role = Role.Button) {
                        val b = payCardBoundsRef[0]
                        if (b != null && onPayClickWithBounds != null) {
                            onPayClickWithBounds(b)
                        } else {
                            onPayClick()
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedContent(
                        targetState = monthYearLabel,
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                fadeIn(tween(180, easing = ShiftlyMotion.FluidEasing)) togetherWith
                                    fadeOut(tween(120, easing = ShiftlyMotion.EmphasizedAccelerate))
                            }
                        },
                        modifier = Modifier.weight(1f),
                        label = "homeMiniCalendarMonthLabelFade"
                    ) { labelText ->
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                lineHeight = 21.sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (onPreviousMonth != null && onNextMonth != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(colors.inputSurface, CircleShape)
                                    .border(0.5.dp, colors.divider, CircleShape)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        onPreviousMonth()
                                    }
                                    .semantics { contentDescription = "Previous month" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.ChevronLeft,
                                    contentDescription = null,
                                    tint = colors.iconNeutral,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(colors.inputSurface, CircleShape)
                                    .border(0.5.dp, colors.divider, CircleShape)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        onNextMonth()
                                    }
                                    .semantics { contentDescription = "Next month" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = PhosphorIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = colors.iconNeutral,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = currentMonth,
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            fadeIn(tween(180, easing = ShiftlyMotion.FluidEasing)) togetherWith
                                fadeOut(tween(120, easing = ShiftlyMotion.EmphasizedAccelerate))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(ShiftlyMotion.sizeSpring(reduceMotion)),
                    label = "homeMiniCalendarMonthGridFade"
                ) { month ->
                    val monthDays = remember(month, loggedShiftEpochDays, currentMonth, currentMonthShiftDays) {
                        if (loggedShiftEpochDays.isNotEmpty()) {
                            val daysInMonth = month.lengthOfMonth()
                            buildSet {
                                for (d in 1..daysInMonth) {
                                    if (month.atDay(d).toEpochDay() in loggedShiftEpochDays) add(d)
                                }
                            }
                        } else if (month == currentMonth) {
                            currentMonthShiftDays
                        } else {
                            emptySet()
                        }
                    }
                    HomeMiniShiftCalendar(
                        month = month,
                        loggedDays = monthDays
                    )
                }

                val hasCutoffActivity = cutoffSummary.shiftDaysCount > 0 || cutoffSummary.totalEarnings > 0.004
                val cleanCutoffLabel = remember(cutoffSummary.window.label) {
                    cutoffSummary.window.label.replace("×", "·").ifBlank { "Current cutoff" }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(colors.divider)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasCutoffActivity) colors.azurePrimary else colors.textMuted,
                                    CircleShape
                                )
                        )
                        Text(
                            text = cleanCutoffLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (hasCutoffActivity) {
                            ShiftlyPrivacyContent(hidden = balancesHidden) { hidden ->
                                Text(
                                    text = if (hidden) maskedAmount else formatHomeCurrency(currencySymbol, cutoffSummary.totalEarnings),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ).tabular(),
                                    color = colors.azureAccent,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Text(
                                text = "Log shift",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = colors.azureAccent,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = PhosphorIcons.ChevronRight,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Two-column Active loans + IOU / Splits hairline cards
        if (topLoan != null || showIouCard) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (topLoan != null) {
                    val monthly = if (topLoan.monthlyInstallment > 0.0) {
                        topLoan.monthlyInstallment
                    } else {
                        topLoan.suggestedPayment
                    }
                    val isOverdue = topLoan.dueStatus == LoanDueStatus.OVERDUE
                    val monthsLeftLabel = if (topLoan.monthsLeft == 1) {
                        "1 month left"
                    } else {
                        "${topLoan.monthsLeft} months left"
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onGloballyPositioned { loansCardBoundsRef[0] = it.boundsInRoot() }
                            .shiftlyLightCardElevation(shape = HomeFlatCardShape)
                            .clip(HomeFlatCardShape)
                            .background(colors.card, HomeFlatCardShape)
                            .border(0.5.dp, colors.divider, HomeFlatCardShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                val b = loansCardBoundsRef[0]
                                if (b != null && onLoansClickWithBounds != null) {
                                    onLoansClickWithBounds(b)
                                } else {
                                    onLoansClick()
                                }
                            }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isOverdue) colors.coralContainer else colors.nightDiffPurple.copy(alpha = 0.13f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.CreditCard,
                                            contentDescription = null,
                                            tint = if (isOverdue) colors.coralTextOnSurface else colors.nightDiffPurple,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = "Loans",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = colors.textSecondary,
                                        maxLines = 1
                                    )
                                }
                                Icon(
                                    imageVector = PhosphorIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = topLoan.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        lineHeight = 19.sp
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                ShiftlyPrivacyContent(hidden = balancesHidden) { hidden ->
                                    Text(
                                        text = if (hidden) {
                                            "${currencySymbol.trim()} •••/mo"
                                        } else {
                                            "${formatHomeCurrency(currencySymbol, monthly)}/mo"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            lineHeight = 18.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (isOverdue) colors.coralTextOnSurface else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (isOverdue) topLoan.nextDueDateLabel else monthsLeftLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (isOverdue) colors.coralTextOnSurface else colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(colors.progressTrack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = topLoan.progressFraction.coerceIn(0f, 1f))
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(if (isOverdue) colors.coralBright else colors.azurePrimary)
                            )
                        }
                    }
                }

                if (showIouCard) {
                    val displayedOwedToMe = if (usePendingSplitsInIouCard) pendingSplitsOwed else owedToMeTotal
                    val displayedIOwe = if (usePendingSplitsInIouCard) 0.0 else iOweTotal
                    val hasOwedToMe = displayedOwedToMe > 0.004
                    val hasIOwe = displayedIOwe > 0.004

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onGloballyPositioned { iouCardBoundsRef[0] = it.boundsInRoot() }
                            .shiftlyLightCardElevation(shape = HomeFlatCardShape)
                            .clip(HomeFlatCardShape)
                            .background(colors.card, HomeFlatCardShape)
                            .border(0.5.dp, colors.divider, HomeFlatCardShape)
                            .shiftlyPressClickable(role = Role.Button) {
                                val b = iouCardBoundsRef[0]
                                if (usePendingSplitsInIouCard) {
                                    if (b != null && onPendingSplitsClickWithBounds != null) {
                                        onPendingSplitsClickWithBounds(b)
                                    } else {
                                        onPendingSplitsClick()
                                    }
                                } else {
                                    if (b != null && onIouClickWithBounds != null) {
                                        onIouClickWithBounds(b)
                                    } else {
                                        onIouClick()
                                    }
                                }
                            }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (usePendingSplitsInIouCard) colors.mintContainer else colors.iosOrange.copy(alpha = 0.13f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (usePendingSplitsInIouCard) PhosphorIcons.CallSplit else PhosphorIcons.Payments,
                                        contentDescription = null,
                                        tint = if (usePendingSplitsInIouCard) colors.mintTextOnSurface else colors.iosOrange,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = if (usePendingSplitsInIouCard) "Splits" else "IOU",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colors.textSecondary,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = PhosphorIcons.ChevronRight,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (hasOwedToMe) {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "Owed to you",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 11.5.sp
                                        ),
                                        color = colors.textMuted,
                                        maxLines = 1
                                    )
                                    ShiftlyPrivacyContent(hidden = balancesHidden) { hidden ->
                                        Text(
                                            text = if (hidden) {
                                                "+$maskedAmount"
                                            } else {
                                                formatHomeCurrency(currencySymbol, displayedOwedToMe, showPlus = true)
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                lineHeight = 19.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colors.mintTextOnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (hasIOwe) {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "You owe",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 11.5.sp
                                        ),
                                        color = colors.textMuted,
                                        maxLines = 1
                                    )
                                    ShiftlyPrivacyContent(hidden = balancesHidden) { hidden ->
                                        Text(
                                            text = if (hidden) {
                                                "-$maskedAmount"
                                            } else {
                                                formatHomeCurrency(currencySymbol, displayedIOwe, showMinus = true)
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                lineHeight = 19.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colors.coralTextOnSurface,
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
    }
}

@Composable
private fun HomeMiniShiftCalendar(
    month: YearMonth,
    loggedDays: Set<Int>
) {
    val colors = ShiftlyColors.current
    val today = remember { LocalDate.now() }
    val daysInMonth = month.lengthOfMonth()
    // Monday = 0 ... Sunday = 6
    val startOffset = remember(month) {
        (month.atDay(1).dayOfWeek.value - 1).coerceIn(0, 6)
    }
    val totalCells = startOffset + daysInMonth
    val rowCount = (totalCells + 6) / 7
    val weekdayLabels = remember { listOf("M", "T", "W", "T", "F", "S", "S") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            weekdayLabels.forEach { dayHeader ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayHeader,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (row in 0 until rowCount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val dayNum = row * 7 + col - startOffset + 1
                        if (dayNum in 1..daysInMonth) {
                            val isLogged = dayNum in loggedDays
                            val isToday = YearMonth.from(today) == month && today.dayOfMonth == dayNum
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .then(
                                            when {
                                                isLogged -> Modifier.background(colors.azurePrimary, CircleShape)
                                                isToday -> Modifier
                                                    .background(colors.azureAccent.copy(alpha = 0.14f), CircleShape)
                                                    .border(0.75.dp, colors.azureAccent.copy(alpha = 0.35f), CircleShape)
                                                else -> Modifier
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = if (isLogged || isToday) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ).tabular(),
                                        color = when {
                                            isLogged -> colors.onAccent
                                            isToday -> colors.azureAccent
                                            else -> colors.textSecondary
                                        },
                                        maxLines = 1
                                    )
                                    if (isToday && isLogged) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 3.dp)
                                                .size(3.dp)
                                                .clip(CircleShape)
                                                .background(colors.onAccent, CircleShape)
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                            )
                        }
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
    val maskedAmount = "${currencySymbol.trim()} ••••"
    val cardBoundsRef = remember { arrayOfNulls<Rect>(1) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HomeEditorialSectionHeader(title = "Reminders")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { cardBoundsRef[0] = it.boundsInRoot() }
                .shiftlyLightCardElevation(shape = HomeFlatCardShape)
                .clip(HomeFlatCardShape)
                .background(colors.card, HomeFlatCardShape)
                .border(0.5.dp, colors.divider, HomeFlatCardShape)
        ) {
            if (dueSoonBill != null) {
                val amountColor = if (dueSoonBill.isOverdue) colors.coralTextOnSurface else colors.textPrimary
                val badgeFill = if (dueSoonBill.isOverdue) colors.coralContainer else colors.iosOrange.copy(alpha = 0.13f)
                val badgeTint = if (dueSoonBill.isOverdue) colors.coralTextOnSurface else colors.iosOrange
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .shiftlyPressClickable(role = Role.Button) {
                            cardBoundsRef[0]?.let { onCardBoundsClick?.invoke(it) }
                            onBillClick()
                        }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(badgeFill, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.EventRepeat,
                                contentDescription = null,
                                tint = badgeTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = dueSoonBill.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    lineHeight = 19.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dueSoonBill.dueLabel,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = if (dueSoonBill.isOverdue) FontWeight.Medium else FontWeight.Normal,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                ),
                                color = if (dueSoonBill.isOverdue) colors.coralTextOnSurface else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShiftlyPrivacyContent(hidden = balancesHidden) { hidden ->
                            Text(
                                text = if (hidden) {
                                    maskedAmount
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

            attentionItems.forEachIndexed { index, item ->
                if (dueSoonBill != null || index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 66.dp, end = 16.dp)
                            .height(0.5.dp)
                            .background(dividerColor)
                    )
                }
                val isSplitItem = item.id == "pending_splits"
                val badgeFill = if (isSplitItem) colors.mintContainer else colors.azureAccent.copy(alpha = 0.12f)
                val badgeTint = if (isSplitItem) colors.mintTextOnSurface else colors.azureAccent
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .shiftlyPressClickable(role = Role.Button) {
                            cardBoundsRef[0]?.let { onCardBoundsClick?.invoke(it) }
                            item.onClick()
                        }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(badgeFill, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = badgeTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    lineHeight = 19.sp
                                ).tabular(),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.subtitle.isNotBlank()) {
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
                        }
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

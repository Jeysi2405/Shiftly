package com.example.shiftly.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.shiftly.data.local.InAppNotificationItem
import com.example.shiftly.data.local.InAppNotificationType
import com.example.shiftly.data.local.LoanDueStatus
import com.example.shiftly.ui.components.ShiftlyDatePickerDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlySwipeAction
import com.example.shiftly.ui.components.ShiftlySwipeActionRow
import com.example.shiftly.ui.components.ShiftlyThousandsVisualTransformation
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.theme.ShiftlyColors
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

private fun notificationIconFor(type: InAppNotificationType): ImageVector = when (type) {
    InAppNotificationType.SHIFT_REMINDER -> PhosphorIcons.Schedule
    InAppNotificationType.SPLIT_BILL -> PhosphorIcons.CallSplit
    InAppNotificationType.BILL_DUE -> PhosphorIcons.EventRepeat
    InAppNotificationType.LOAN_DUE -> PhosphorIcons.CreditCard
    InAppNotificationType.IOU_DUE -> PhosphorIcons.Payments
}

/**
 * Clean, flat bottom sheet for in-app notifications with a unified thin-outlined list,
 * unboxed icons, tap-to-open navigation, and swipe-to-dismiss.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationInboxBottomSheet(
    notifications: List<InAppNotificationItem>,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit,
    onItemClick: (InAppNotificationItem) -> Unit,
    onDismissItem: (InAppNotificationItem) -> Unit = {},
    referenceTimeMillis: Long? = null
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = rememberShiftlyHaptics()
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val dividerColor = colors.divider
    val listCardShape = RoundedCornerShape(18.dp)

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
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            // Clean header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (unreadCount > 0) {
                        Text(
                            text = if (unreadCount == 1) "1 unread" else "$unreadCount unread",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ).tabular(),
                            color = colors.azureAccent
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (notifications.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .shiftlyPressClickable(role = Role.Button) {
                                    haptics.lightTick()
                                    onClearAll()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Clear all",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Close",
                            tint = colors.iconNeutral,
                            animateOnMount = true,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 38.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShiftlyAnimatedIcon(
                        imageVector = PhosphorIcons.NotificationsNone,
                        contentDescription = null,
                        tint = colors.textMuted,
                        animateOnMount = true,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "All caught up",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Shift, bill, loan, and IOU reminders will appear here.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        ),
                        color = colors.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(listCardShape)
                        .background(colors.inputSurface, listCardShape)
                        .shiftlyCardDepthOutline(listCardShape, ShiftlyOutlineVariant.CARD)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                    ) {
                        itemsIndexed(
                            items = notifications,
                            key = { _, item -> item.id },
                            contentType = { _, _ -> "inbox_notification" }
                        ) { index, item ->
                            Column(
                                modifier = Modifier
                                    .animateItem(
                                fadeInSpec = ShiftlyMotion.listFadeInSpec(),
                                placementSpec = ShiftlyMotion.listPlacementSpec(),
                                fadeOutSpec = ShiftlyMotion.listFadeOutSpec()
                            )
                                    .fillMaxWidth()
                            ) {
                                ShiftlySwipeActionRow(
                                    shape = RectangleShape,
                                    endToStartAction = ShiftlySwipeAction(
                                        imageVector = PhosphorIcons.Close,
                                        label = "Dismiss",
                                        backgroundColor = colors.coralBright,
                                        onTrigger = {
                                            haptics.lightTick()
                                            onDismissItem(item)
                                        }
                                    )
                                ) {
                                    NotificationSheetItem(
                                        item = item,
                                        locale = locale,
                                        referenceTimeMillis = referenceTimeMillis,
                                        onClick = {
                                            haptics.lightTick()
                                            onItemClick(item)
                                        }
                                    )
                                }
                                if (index < notifications.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 48.dp, end = 16.dp)
                                            .height(1.dp)
                                            .background(dividerColor)
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Tap to open · Swipe left to dismiss",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp
                    ),
                    color = colors.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, start = 20.dp, end = 20.dp)
                )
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
    val iconVector = notificationIconFor(item.type)
    val isUnread = !item.isRead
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
            .background(colors.inputSurface)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        ShiftlyAnimatedIcon(
            imageVector = iconVector,
            contentDescription = null,
            tint = if (isUnread) colors.azureAccent else colors.iconNeutral,
            animateOnMount = true,
            modifier = Modifier
                .padding(top = 1.dp)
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
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 19.sp
                    ),
                    color = if (isUnread) colors.textPrimary else colors.textSecondaryStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (timeLabel.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 12.sp
                        ).tabular(),
                        color = if (isUnread) colors.azureAccent else colors.textMuted
                    )
                }
            }
            Text(
                text = item.message,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = if (isUnread) colors.textSecondary else colors.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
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

    val reduceMotion = rememberReduceMotionEnabled()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = notification != null,
            enter = if (reduceMotion) {
                fadeIn(tween(0))
            } else {
                slideInVertically(
                    animationSpec = ShiftlyMotion.silkySpatialSpring(),
                    initialOffsetY = { -it }
                ) + fadeIn(tween(240, easing = ShiftlyMotion.EmphasizedDecelerate))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(0))
            } else {
                slideOutVertically(
                    animationSpec = tween(200, easing = ShiftlyMotion.EmphasizedAccelerate),
                    targetOffsetY = { -it }
                ) + fadeOut(tween(160, easing = ShiftlyMotion.EmphasizedAccelerate))
            }
        ) {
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
    val iconVector = notificationIconFor(item.type)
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
            .homeFlatSurface(
                shape = HeadsUpBannerShape,
                backgroundColor = colors.card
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
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = colors.azureAccent,
                    animateOnMount = true,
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
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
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
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.textMuted
                            )
                        }
                    }
                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 13.sp
                        ),
                        color = colors.textSecondaryStrong,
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
                        .background(colors.dragHandle)
                )
            }
        }
    }
}

private fun parseDecimalAmountInput(text: String): Double? {
    val trimmed = text.trim()
    if (trimmed.isEmpty() || trimmed == ".") return null
    val normalized = if (trimmed.startsWith(".")) "0$trimmed" else trimmed
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}

/**
 * Reusable loan payment form content with prominent full-width Amount input,
 * full-width Payment Date selector, and a clear Log Payment CTA.
 */
@Composable
fun HomeLoanPaymentFormContent(
    loan: HomeActiveLoanItem?,
    currencySymbol: String,
    onSave: (amountPaid: Double, datePaidMillis: Long) -> Unit,
    showLoanHeader: Boolean = true,
    submitLabel: String = "Log payment",
    minHeight: Dp = 0.dp,
    labelFontSize: TextUnit = 13.sp,
    iconTint: Color = ShiftlyColors.current.iconNeutral,
    onAmountChange: (Double) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d, yyyy", locale) }
    val zone = remember { ZoneId.systemDefault() }

    var amountText by remember(loan?.id) {
        mutableStateOf(
            loan?.let { ShiftlyFormatters.formatEditableDecimal(it.suggestedPayment) }.orEmpty()
        )
    }
    var selectedDate by remember(loan?.id) { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) { parseDecimalAmountInput(amountText) }
    androidx.compose.runtime.LaunchedEffect(parsedAmount) {
        onAmountChange(parsedAmount ?: 0.0)
    }
    val isOverRemaining = loan != null && parsedAmount != null && parsedAmount > loan.remainingBalance + 0.009
    val isValid = loan != null && parsedAmount != null && parsedAmount > 0.0 && !isOverRemaining

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (minHeight > 0.dp) Modifier.heightIn(min = minHeight) else Modifier),
        verticalArrangement = if (minHeight > 0.dp) Arrangement.SpaceBetween else Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        if (showLoanHeader && loan != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HomeInputBoxShape)
                    .background(colors.inputSurface, HomeInputBoxShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = loan.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Remaining balance: ${formatHomeCurrency(currencySymbol, loan.remainingBalance)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        ShiftlyHeroAmountField(
            label = "Payment amount",
            value = amountText,
            onValueChange = { input ->
                amountText = ShiftlyFormatters.filterDecimalInput(input, maxDecimalPlaces = 2)
            },
            currencySymbol = currencySymbol,
            placeholder = "0",
            labelColor = if (isOverRemaining) colors.coralTextOnSurface else colors.textSecondaryStrong,
            labelFontSize = labelFontSize,
            valueColor = if (isOverRemaining) colors.coralTextOnSurface else colors.textPrimary
        )

        ShiftlyBoldSelectorField(
            label = "Payment date",
            value = selectedDate.format(dateFormatter),
            onClick = { showDatePicker = true },
            leadingIconVector = PhosphorIcons.CalendarToday,
            leadingIconTint = iconTint,
            labelFontSize = labelFontSize,
            isTabular = true,
            showChevron = true,
            trailingIconTint = iconTint,
            centerContent = false,
            modifier = Modifier.fillMaxWidth()
        )

        if (!isValid) {
            val clue = when {
                loan == null -> "Select a loan first"
                isOverRemaining -> "Amount exceeds remaining balance"
                else -> "Enter a payment amount above ${currencySymbol}0"
            }
            Text(
                text = clue,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 12.sp
                ),
                color = if (isOverRemaining) colors.coralTextOnSurface else colors.textMuted,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (minHeight > 0.dp) 12.dp else 4.dp)
        ) {
        ShiftlyBlueSaveButton(
            text = submitLabel,
            enabled = isValid,
            onClick = {
                val amount = parsedAmount ?: return@ShiftlyBlueSaveButton
                if (loan == null) return@ShiftlyBlueSaveButton
                val paymentMillis = ZonedDateTime.of(selectedDate, LocalTime.now(), zone)
                    .toInstant()
                    .toEpochMilli()
                onSave(amount, paymentMillis)
            }
        )
        }
    }

    if (showDatePicker) {
        ShiftlyDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                selectedDate = picked
                showDatePicker = false
            }
        )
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
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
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
                .shiftlySheetEntrance()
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
                            .background(colors.dragHandle)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Log payment",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Close",
                            tint = colors.iconNeutral,
                            animateOnMount = true,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HomeLoanPaymentFormContent(
                    loan = loan,
                    currencySymbol = currencySymbol,
                    onSave = onSave,
                    showLoanHeader = true
                )
            }
        }
    }
}

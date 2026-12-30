package com.example.shiftly.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import java.util.Locale

val ShiftlyFolderTabHeight: Dp = 24.dp

/**
 * Unified folder silhouette: a compact top-left tab with rounded top corners
 * blending smoothly via a concave inner fillet into the main rounded card body.
 */
class ShiftlyFolderTabShape(
    private val tabWidthPx: Float,
    private val tabHeightPx: Float,
    private val bodyCornerRadiusPx: Float,
    private val tabTopRadiusPx: Float,
    private val joinRadiusPx: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            return Outline.Generic(Path())
        }

        val th = tabHeightPx.coerceIn(0f, h * 0.42f)
        val bodyH = (h - th).coerceAtLeast(1f)
        val rBody = bodyCornerRadiusPx.coerceAtMost(bodyH / 2f).coerceAtMost(w / 2f)
        val rTab = tabTopRadiusPx.coerceAtMost(th * 0.52f).coerceAtMost(w * 0.25f)
        val rJoin = joinRadiusPx.coerceAtMost((th - rTab).coerceAtLeast(0f).coerceAtLeast(th * 0.42f))
        val minTw = (rTab * 2f + 8f).coerceAtMost(w)
        val maxTw = (w - rBody - rJoin).coerceAtLeast(minTw)
        val tw = tabWidthPx.coerceIn(minTw, maxTw)
        val effectiveJoin = rJoin.coerceAtMost((w - rBody - tw).coerceAtLeast(0f))
        val verticalJoinTop = (th - effectiveJoin).coerceAtLeast(rTab)
        val actualJoinR = (th - verticalJoinTop).coerceAtMost(effectiveJoin)

        val path = Path().apply {
            // Start below top-left corner of the tab
            moveTo(0f, rTab)

            // Tab top-left convex arc
            arcTo(
                rect = Rect(0f, 0f, rTab * 2f, rTab * 2f),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            // Tab top flat edge
            lineTo(tw - rTab, 0f)

            // Tab top-right convex arc
            arcTo(
                rect = Rect(tw - rTab * 2f, 0f, tw, rTab * 2f),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            // Vertical descent into concave join fillet
            if (verticalJoinTop > rTab + 0.5f) {
                lineTo(tw, verticalJoinTop)
            }

            // Smooth concave inner scoop connecting tab into card top edge
            if (actualJoinR > 0.5f) {
                arcTo(
                    rect = Rect(
                        left = tw,
                        top = th - actualJoinR * 2f,
                        right = tw + actualJoinR * 2f,
                        bottom = th
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = -90f,
                    forceMoveTo = false
                )
            } else {
                lineTo(tw, th)
            }

            // Card top edge to top-right corner
            lineTo(w - rBody, th)

            // Card top-right convex arc
            arcTo(
                rect = Rect(w - rBody * 2f, th, w, th + rBody * 2f),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            // Card right edge
            lineTo(w, h - rBody)

            // Card bottom-right convex arc
            arcTo(
                rect = Rect(w - rBody * 2f, h - rBody * 2f, w, h),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            // Card bottom edge
            lineTo(rBody, h)

            // Card bottom-left convex arc
            arcTo(
                rect = Rect(0f, h - rBody * 2f, rBody * 2f, h),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            // Card left edge back up to tab top-left
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Unified card with a compact top-left folder-tab section label.
 * Renders soft elevation behind the convex card body while painting the tab,
 * smooth concave join, and body as a single seamless surface.
 */
@Composable
fun ShiftlyFolderSectionCard(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = ShiftlyColors.current.card,
    tabHeight: Dp = ShiftlyFolderTabHeight,
    bodyCornerRadius: Dp = 20.dp,
    tabTopRadius: Dp = 11.dp,
    joinRadius: Dp = 11.dp,
    fillHeight: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val displayLabel = remember(label) { label.uppercase(Locale.getDefault()) }
    val tabLabelStyle = MaterialTheme.typography.labelSmall.copy(
        fontFamily = GoogleSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.65.sp
    )
    val measuredTextWidthPx = remember(displayLabel, tabLabelStyle, density) {
        textMeasurer.measure(
            text = displayLabel,
            style = tabLabelStyle,
            maxLines = 1
        ).size.width.toFloat()
    }
    val tabHorizontalStart = 14.dp
    val tabHorizontalEnd = 12.dp
    val minTabWidth = 58.dp
    val tabWidthPx = with(density) {
        (measuredTextWidthPx + (tabHorizontalStart + tabHorizontalEnd).toPx())
            .coerceAtLeast(minTabWidth.toPx())
    }
    val folderShape = remember(tabWidthPx, tabHeight, bodyCornerRadius, tabTopRadius, joinRadius, density) {
        with(density) {
            ShiftlyFolderTabShape(
                tabWidthPx = tabWidthPx,
                tabHeightPx = tabHeight.toPx(),
                bodyCornerRadiusPx = bodyCornerRadius.toPx(),
                tabTopRadiusPx = tabTopRadius.toPx(),
                joinRadiusPx = joinRadius.toPx()
            )
        }
    }
    val bodyShadowShape = remember(bodyCornerRadius) {
        RoundedCornerShape(
            topStart = 0.dp,
            topEnd = bodyCornerRadius,
            bottomEnd = bodyCornerRadius,
            bottomStart = bodyCornerRadius
        )
    }
    val tabColor = if (colors.isDark) Color(0xFF282828) else PureWhite
    val bodyColor = if (colors.isDark) {
        containerColor
    } else if (containerColor == colors.card) {
        Color(0xFFF7F7F7)
    } else {
        containerColor
    }
    val tabTextColor = if (colors.isDark) colors.textSecondaryStrong else colors.textSecondary

    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier.shiftlyPressClickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        // Light-mode only convex shadow under card body (no dark-mode ghost shadows on OLED)
        if (!colors.isDark) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = tabHeight)
                    .shiftlyLightCardElevation(shape = bodyShadowShape)
            )
        }

        // Clipped folder silhouette with a lighter separated top-left tab above the card body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
                .clip(folderShape)
                .background(tabColor, folderShape)
        ) {
            Box(
                modifier = Modifier
                    .height(tabHeight)
                    .padding(start = tabHorizontalStart, end = tabHorizontalEnd, top = 2.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = displayLabel,
                    style = tabLabelStyle,
                    color = tabTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }

            if (!colors.isDark) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.Black.copy(alpha = 0.05f))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fillHeight) Modifier.weight(1f) else Modifier)
                    .background(bodyColor)
                    .padding(contentPadding),
                verticalArrangement = verticalArrangement,
                content = content
            )
        }
    }
}

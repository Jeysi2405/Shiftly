package com.example.shiftly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.ui.components.ShiftlyPrivacyContent
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.tabular

private val ToolsCardShape = RoundedCornerShape(22.dp)

@Composable
internal fun ToolGroupCard(
    label: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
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
                modifier = Modifier
                    .padding(start = 6.dp, bottom = 1.dp)
                    .semantics { heading() }
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlyLightCardElevation(shape = ToolsCardShape)
                .clip(ToolsCardShape)
                .background(colors.card, ToolsCardShape)
                .border(0.5.dp, colors.divider, ToolsCardShape),
            content = content
        )
    }
}

@Composable
internal fun ToolGroupDivider() {
    val colors = ShiftlyColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 68.dp, end = 16.dp)
            .height(0.5.dp)
            .background(colors.divider)
    )
}

@Composable
internal fun ToolGroupRow(
    title: String,
    icon: ImageVector,
    isActive: Boolean,
    primaryText: String,
    secondaryText: String,
    emptyHint: String,
    primaryColor: Color,
    secondaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
    iconContainerColor: Color? = null,
    isHidden: Boolean = false,
    maskedPrimaryText: String = primaryText,
    maskedSecondaryText: String = secondaryText,
    needsAttention: Boolean = false,
    onClickWithBounds: ((Rect) -> Unit)? = null
) {
    val colors = ShiftlyColors.current
    val rowBoundsRef = remember { arrayOfNulls<Rect>(1) }
    var iconTapCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val resolvedIconFill = colors.inputSurface
    val resolvedIconTint = colors.iconNeutral
    val subtitleText = if (isActive) secondaryText else ""
    val maskedSubtitle = if (isActive) maskedSecondaryText else ""
    val subtitleColor = secondaryColor

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 66.dp)
            .onGloballyPositioned { rowBoundsRef[0] = it.boundsInRoot() }
            .shiftlyPressClickable(role = Role.Button) {
                iconTapCount++
                val b = rowBoundsRef[0]
                if (b != null && onClickWithBounds != null) {
                    onClickWithBounds(b)
                } else {
                    onClick()
                }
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
                    .size(40.dp)
                    .clip(ShiftlyShapes.IconBadge)
                    .background(resolvedIconFill, ShiftlyShapes.IconBadge)
                    .border(0.5.dp, colors.divider, ShiftlyShapes.IconBadge),
                contentAlignment = Alignment.Center
            ) {
                com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = resolvedIconTint,
                    triggerKey = iconTapCount,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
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
                    if (needsAttention) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(colors.coralBright, CircleShape)
                        )
                    }
                }
                if (subtitleText.isNotBlank()) {
                    ShiftlyPrivacyContent(hidden = isHidden && maskedSubtitle != subtitleText) { hidden ->
                        Text(
                            text = if (hidden) maskedSubtitle else subtitleText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = if (needsAttention) FontWeight.Medium else FontWeight.Normal,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp
                            ).tabular(),
                            color = subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isActive && primaryText.isNotBlank()) {
                ShiftlyPrivacyContent(hidden = isHidden && maskedPrimaryText != primaryText) { hidden ->
                    Text(
                        text = if (hidden) maskedPrimaryText else primaryText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            lineHeight = 18.sp
                        ).tabular(),
                        color = primaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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

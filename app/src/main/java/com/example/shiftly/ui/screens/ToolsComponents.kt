package com.example.shiftly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyCard
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.tabular

@Composable
internal fun ToolGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shiftlyCard(shape = ShiftlyShapes.Card),
        content = content
    )
}

@Composable
internal fun ToolGroupDivider() {
    val colors = ShiftlyColors.current
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A2233).copy(alpha = 0.09f)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(dividerColor)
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
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val subtitle = if (isActive) secondaryText else emptyHint
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 62.dp)
            .shiftlyPressClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    .size(36.dp)
                    .clip(ShiftlyShapes.Chip)
                    .background(colors.inputSurface, ShiftlyShapes.Chip)
                    .shiftlyCardDepthOutline(ShiftlyShapes.Chip, ShiftlyOutlineVariant.INPUT),
                contentAlignment = Alignment.Center
            ) {
                ShiftlyAnimatedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.iconNeutral,
                    animateOnMount = true,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ).tabular(),
                        color = if (isActive && secondaryColor != colors.textSecondaryStrong) secondaryColor else colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isActive) {
                Text(
                    text = primaryText,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    ).tabular(),
                    color = primaryColor,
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

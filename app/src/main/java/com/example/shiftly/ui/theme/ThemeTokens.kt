package com.example.shiftly.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object ShiftlyShapes {
    val Chip = CircleShape
    val Control = RoundedCornerShape(18.dp)
    val Card = RoundedCornerShape(24.dp)
    val HeroCard = RoundedCornerShape(24.dp)
    val Dialog = RoundedCornerShape(28.dp)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val Button = CircleShape
    val IconBadgeSmall = RoundedCornerShape(8.dp)
    val IconBadgeCompact = RoundedCornerShape(10.dp)
    val IconBadge = RoundedCornerShape(12.dp)
    val IconBadgeLarge = RoundedCornerShape(14.dp)
}

object ShiftlySpacing {
    val ScreenHorizontal = 16.dp
    val SectionGap = 14.dp
    val CardPadding = 16.dp
    val SheetHorizontal = 20.dp
    val SheetTop = 12.dp
    val SheetBottom = 24.dp
    val FieldGap = 12.dp
    val LabelGap = 6.dp
    val InputHeight = 52.dp
    val ButtonHeight = 52.dp
}

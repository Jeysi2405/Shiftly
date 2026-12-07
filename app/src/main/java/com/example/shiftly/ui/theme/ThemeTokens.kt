package com.example.shiftly.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object ShiftlySpacing {
    val ScreenHorizontal = 16.dp
    val SectionGap = 14.dp
    val ItemGap = 10.dp
    val CompactGap = 8.dp
    val CardPadding = 12.dp
    val HeroCardPadding = 16.dp
    val BottomNavClearance = 124.dp
}

object ShiftlyShapes {
    val Control = RoundedCornerShape(14.dp)
    val Tile = RoundedCornerShape(14.dp)
    val Card = RoundedCornerShape(20.dp)
    val Dialog = RoundedCornerShape(20.dp)
    val Sheet = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val Pill = CircleShape
    val Button = CircleShape
}

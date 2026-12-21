package com.example.shiftly.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object ShiftlyShapes {
    val Chip = RoundedCornerShape(10.dp)
    val Control = RoundedCornerShape(14.dp)
    val Card = RoundedCornerShape(20.dp)
    val HeroCard = RoundedCornerShape(24.dp)
    val Dialog = RoundedCornerShape(20.dp)
    val Sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val Button = CircleShape
}

object ShiftlySpacing {
    val ScreenHorizontal = 16.dp
    val SectionGap = 16.dp
    val CardPadding = 16.dp
    val SheetHorizontal = 20.dp
    val SheetTop = 12.dp
    val SheetBottom = 24.dp
    val FieldGap = 12.dp
    val LabelGap = 6.dp
    val InputHeight = 52.dp
    val ButtonHeight = 52.dp
}

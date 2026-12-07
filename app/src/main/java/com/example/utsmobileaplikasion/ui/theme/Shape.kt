package com.example.utsmobileaplikasion.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val FinShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

object FinShapeTokens {
    val smallTile = RoundedCornerShape(16.dp)
    val card = RoundedCornerShape(24.dp)
    val largeCard = RoundedCornerShape(30.dp)
    val quickMenuTile = RoundedCornerShape(22.dp)
    val input = RoundedCornerShape(18.dp)
    val largeButton = RoundedCornerShape(20.dp)
    val smallButton = RoundedCornerShape(16.dp)
    val navPill = RoundedCornerShape(26.dp)
    val fab = RoundedCornerShape(26.dp)
    val loginBottomSheet = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
    val fullPill = RoundedCornerShape(50)
}

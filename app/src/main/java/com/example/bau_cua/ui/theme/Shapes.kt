package com.example.bau_cua.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

// === Shape Tokens ===
val ShapeXSmall  = RoundedCornerShape(6.dp)
val ShapeSmall   = RoundedCornerShape(10.dp)
val ShapeMedium  = RoundedCornerShape(16.dp)
val ShapeLarge   = RoundedCornerShape(20.dp)
val ShapeXLarge  = RoundedCornerShape(24.dp)
val ShapeXXLarge = RoundedCornerShape(32.dp)
val ShapeCircle  = CircleShape

// === Spacing Tokens ===
object Spacing {
    val xs   = 4.dp
    val sm   = 8.dp
    val md   = 16.dp
    val lg   = 24.dp
    val xl   = 32.dp
    val xxl  = 48.dp
    val xxxl = 64.dp
}

// === Elevation Tokens ===
object Elevation {
    val none   = 0.dp
    val low    = 2.dp
    val medium = 6.dp
    val high   = 12.dp
    val modal  = 24.dp
}

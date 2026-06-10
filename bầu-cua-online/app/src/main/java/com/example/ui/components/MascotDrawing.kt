package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun MascotDrawing(index: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color(0xFF222012), shape = CircleShape)
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2
            val cy = h / 2

            when (index) {
                0 -> { // Gourd (Bầu) - Orange bottom, green vines
                    // Bottom body
                    drawCircle(
                        color = Color(0xFFE65100),
                        radius = cx * 0.55f,
                        center = Offset(cx, cy + h * 0.12f)
                    )
                    // Top neck
                    drawCircle(
                        color = Color(0xFFFFB74D),
                        radius = cx * 0.38f,
                        center = Offset(cx, cy - h * 0.18f)
                    )
                    // Tie band (gold ribbon)
                    drawRoundRect(
                        color = Color(0xFFFFD54F),
                        topLeft = Offset(cx - cx * 0.2f, cy - h * 0.05f),
                        size = Size(cx * 0.4f, h * 0.08f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Green leaf on top
                    val path = Path().apply {
                        moveTo(cx, cy - h * 0.35f)
                        quadraticTo(cx - cx * 0.25f, cy - h * 0.48f, cx, cy - h * 0.5f)
                        quadraticTo(cx + cx * 0.25f, cy - h * 0.48f, cx, cy - h * 0.35f)
                    }
                    drawPath(path, color = Color(0xFF4CAF50))
                }
                1 -> { // Crab (Cua) - Round red shell, pincers, legs
                    val red = Color(0xFFD32F2F)
                    // Legs
                    drawLine(red, Offset(cx - cx * 0.6f, cy - h * 0.1f), Offset(cx - cx * 0.8f, cy - h * 0.2f), strokeWidth = 8f)
                    drawLine(red, Offset(cx - cx * 0.6f, cy + h * 0.1f), Offset(cx - cx * 0.8f, cy + h * 0.2f), strokeWidth = 8f)
                    drawLine(red, Offset(cx + cx * 0.6f, cy - h * 0.1f), Offset(cx + cx * 0.8f, cy - h * 0.2f), strokeWidth = 8f)
                    drawLine(red, Offset(cx + cx * 0.6f, cy + h * 0.1f), Offset(cx + cx * 0.8f, cy + h * 0.2f), strokeWidth = 8f)

                    // Main central shell
                    drawOval(
                        color = red,
                        topLeft = Offset(cx - cx * 0.6f, cy - h * 0.38f),
                        size = Size(cx * 1.2f, h * 0.76f)
                    )
                    // Big eyes
                    drawCircle(Color.White, radius = cx * 0.12f, center = Offset(cx - cx * 0.18f, cy - h * 0.35f))
                    drawCircle(Color.Black, radius = cx * 0.06f, center = Offset(cx - cx * 0.18f, cy - h * 0.35f))
                    drawCircle(Color.White, radius = cx * 0.12f, center = Offset(cx + cx * 0.18f, cy - h * 0.35f))
                    drawCircle(Color.Black, radius = cx * 0.06f, center = Offset(cx + cx * 0.18f, cy - h * 0.35f))

                    // Left Pincer
                    val leftPincer = Path().apply {
                        moveTo(cx - cx * 0.4f, cy - h * 0.25f)
                        cubicTo(cx - cx * 0.8f, cy - h * 0.5f, cx - cx * 0.5f, cy - h * 0.7f, cx - cx * 0.3f, cy - h * 0.45f)
                    }
                    drawPath(leftPincer, color = Color(0xFFFF5252))

                    // Right Pincer
                    val rightPincer = Path().apply {
                        moveTo(cx + cx * 0.4f, cy - h * 0.25f)
                        cubicTo(cx + cx * 0.8f, cy - h * 0.5f, cx + cx * 0.5f, cy - h * 0.7f, cx + cx * 0.3f, cy - h * 0.45f)
                    }
                    drawPath(rightPincer, color = Color(0xFFFF5252))

                    // Happy Smile
                    val smile = Path().apply {
                        moveTo(cx - cx * 0.2f, cy + h * 0.1f)
                        quadraticTo(cx, cy + h * 0.25f, cx + cx * 0.2f, cy + h * 0.1f)
                    }
                    drawPath(smile, color = Color.White, style = Stroke(width = 6f))
                }
                2 -> { // Shrimp (Tôm) - Curved pink segments and antennas
                    val pink = Color(0xFFEC407A)
                    // Antennas
                    drawLine(pink, Offset(cx, cy - h * 0.15f), Offset(cx - cx * 0.6f, cy - h * 0.6f), strokeWidth = 5f)
                    drawLine(pink, Offset(cx, cy - h * 0.15f), Offset(cx + cx * 0.6f, cy - h * 0.6f), strokeWidth = 5f)

                    // Curve segments
                    drawCircle(pink, radius = cx * 0.32f, center = Offset(cx, cy - h * 0.15f))
                    drawCircle(Color(0xFFF48FB1), radius = cx * 0.28f, center = Offset(cx - cx * 0.1f, cy))
                    drawCircle(pink, radius = cx * 0.24f, center = Offset(cx - cx * 0.18f, cy + h * 0.15f))
                    drawCircle(pink, radius = cx * 0.18f, center = Offset(cx - cx * 0.22f, cy + h * 0.32f))

                    // Tail fin
                    val tail = Path().apply {
                        moveTo(cx - cx * 0.22f, cy + h * 0.32f)
                        lineTo(cx - cx * 0.45f, cy + h * 0.55f)
                        lineTo(cx - cx * 0.1f, cy + h * 0.48f)
                        lineTo(cx, cy + h * 0.58f)
                        close()
                    }
                    drawPath(tail, color = Color(0xFFC2185B))

                    // Eye
                    drawCircle(Color.Black, radius = cx * 0.04f, center = Offset(cx + cx * 0.1f, cy - h * 0.18f))
                }
                3 -> { // Fish (Cá) - Blue fish shell and scales
                    val blue = Color(0xFF0288D1)
                    val lightBlue = Color(0xFF29B6F6)

                    // Tail fin
                    val tail = Path().apply {
                        moveTo(cx + cx * 0.3f, cy)
                        lineTo(cx + cx * 0.75f, cy - h * 0.35f)
                        lineTo(cx + cx * 0.6f, cy)
                        lineTo(cx + cx * 0.75f, cy + h * 0.35f)
                        close()
                    }
                    drawPath(tail, color = Color(0xFF01579B))

                    // Body oval
                    drawOval(
                        color = blue,
                        topLeft = Offset(cx - cx * 0.7f, cy - h * 0.33f),
                        size = Size(cx * 1.15f, h * 0.66f)
                    )

                    // Underbelly fin
                    val fin = Path().apply {
                        moveTo(cx - cx * 0.1f, cy + h * 0.25f)
                        lineTo(cx - cx * 0.3f, cy + h * 0.48f)
                        lineTo(cx + cx * 0.1f, cy + h * 0.25f)
                    }
                    drawPath(fin, color = lightBlue)

                    // Eyes
                    drawCircle(Color.White, radius = cx * 0.12f, center = Offset(cx - cx * 0.35f, cy - h * 0.08f))
                    drawCircle(Color.Black, radius = cx * 0.06f, center = Offset(cx - cx * 0.35f, cy - h * 0.08f))

                    // Smile
                    val mount = Path().apply {
                        moveTo(cx - cx * 0.52f, cy + h * 0.12f)
                        quadraticTo(cx - cx * 0.4f, cy + h * 0.18f, cx - cx * 0.32f, cy + h * 0.1f)
                    }
                    drawPath(mount, color = Color.White, style = Stroke(width = 5f))
                }
                4 -> { // Rooster (Gà) - Golden orange with red comb
                    val gold = Color(0xFFFFB300)
                    val red = Color(0xFFD32F2F)

                    // Tail feathers
                    val tailFeather = Path().apply {
                        moveTo(cx - cx * 0.2f, cy)
                        quadraticTo(cx - cx * 0.7f, cy - h * 0.35f, cx - cx * 0.65f, cy - h * 0.1f)
                        quadraticTo(cx - cx * 0.75f, cy + h * 0.15f, cx - cx * 0.2f, cy + h * 0.15f)
                    }
                    drawPath(tailFeather, color = Color(0xFFF57C00))

                    // Custom round body
                    drawCircle(gold, radius = cx * 0.42f, center = Offset(cx, cy + h * 0.15f))

                    // Rooster head/neck
                    drawOval(
                        color = gold,
                        topLeft = Offset(cx + cx * 0.02f, cy - h * 0.32f),
                        size = Size(cx * 0.42f, h * 0.55f)
                    )

                    // Red Comb on head
                    val comb = Path().apply {
                        moveTo(cx + cx * 0.12f, cy - h * 0.3f)
                        quadraticTo(cx + cx * 0.15f, cy - h * 0.55f, cx + cx * 0.25f, cy - h * 0.32f)
                        quadraticTo(cx + cx * 0.35f, cy - h * 0.52f, cx + cx * 0.4f, cy - h * 0.28f)
                    }
                    drawPath(comb, color = red)

                    // Yellow beak
                    val beak = Path().apply {
                        moveTo(cx + cx * 0.42f, cy - h * 0.15f)
                        lineTo(cx + cx * 0.62f, cy - h * 0.1f)
                        lineTo(cx + cx * 0.42f, cy)
                    }
                    drawPath(beak, color = Color(0xFFFFEB3B))

                    // Little eye
                    drawCircle(Color.Black, radius = cx * 0.04f, center = Offset(cx + cx * 0.28f, cy - h * 0.18f))
                }
                5 -> { // Deer (Nai) - Cute brown deer with deer antler horns
                    val deerBrown = Color(0xFF8D6E63)
                    val darkBrown = Color(0xFF4E342E)

                    // Left & Right Horn spots
                    val leftHorn = Path().apply {
                        moveTo(cx - cx * 0.15f, cy - h * 0.15f)
                        lineTo(cx - cx * 0.35f, cy - h * 0.55f)
                        lineTo(cx - cx * 0.2f, cy - h * 0.45f)
                        lineTo(cx - cx * 0.1f, cy - h * 0.58f)
                        lineTo(cx - cx * 0.05f, cy - h * 0.15f)
                    }
                    drawPath(leftHorn, color = darkBrown)

                    val rightHorn = Path().apply {
                        moveTo(cx + cx * 0.15f, cy - h * 0.15f)
                        lineTo(cx + cx * 0.35f, cy - h * 0.55f)
                        lineTo(cx + cx * 0.2f, cy - h * 0.45f)
                        lineTo(cx + cx * 0.1f, cy - h * 0.58f)
                        lineTo(cx + cx * 0.05f, cy - h * 0.15f)
                    }
                    drawPath(rightHorn, color = darkBrown)

                    // Head circle
                    drawCircle(deerBrown, radius = cx * 0.35f, center = Offset(cx, cy))

                    // Muzzle (under snout)
                    drawCircle(Color(0xFFFFECB3), radius = cx * 0.15f, center = Offset(cx, cy + h * 0.15f))

                    //snout nose
                    drawCircle(Color.Black, radius = cx * 0.05f, center = Offset(cx, cy + h * 0.08f))

                    // Eyes
                    drawCircle(Color.Black, radius = cx * 0.05f, center = Offset(cx - cx * 0.15f, cy - h * 0.08f))
                    drawCircle(Color.Black, radius = cx * 0.05f, center = Offset(cx + cx * 0.15f, cy - h * 0.08f))

                    // Spots on head
                    drawCircle(Color.White, radius = cx * 0.03f, center = Offset(cx - cx * 0.18f, cy + h * 0.12f))
                    drawCircle(Color.White, radius = cx * 0.03f, center = Offset(cx + cx * 0.18f, cy + h * 0.12f))
                }
            }
        }
    }
}

// Simple helper color to avoid syntax mismatch
private fun pingColor(defaultColor: Color): Color = defaultColor

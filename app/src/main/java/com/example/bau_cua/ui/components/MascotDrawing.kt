package com.example.bau_cua.ui.components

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

// Thứ tự index: 0=Bầu, 1=Cua, 2=Tôm, 3=Cá, 4=Gà, 5=Nai
val mascotNames = listOf("BAU", "CUA", "TOM", "CA", "GA", "NAI")

/**
 * Vẽ linh vật Bầu Cua bằng Canvas thuần Kotlin.
 * Dùng [index] từ 0..5 để chọn con thú.
 */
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
                0 -> { // Bầu (Gourd) - cam dưới, lá xanh trên
                    // Thân dưới
                    drawCircle(
                        color = Color(0xFFE65100),
                        radius = cx * 0.55f,
                        center = Offset(cx, cy + h * 0.12f)
                    )
                    // Cổ trên
                    drawCircle(
                        color = Color(0xFFFFB74D),
                        radius = cx * 0.38f,
                        center = Offset(cx, cy - h * 0.18f)
                    )
                    // Dây vàng giữa
                    drawRoundRect(
                        color = Color(0xFFFFD54F),
                        topLeft = Offset(cx - cx * 0.2f, cy - h * 0.05f),
                        size = Size(cx * 0.4f, h * 0.08f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Lá xanh trên đỉnh
                    val path = Path().apply {
                        moveTo(cx, cy - h * 0.35f)
                        quadraticTo(cx - cx * 0.25f, cy - h * 0.48f, cx, cy - h * 0.5f)
                        quadraticTo(cx + cx * 0.25f, cy - h * 0.48f, cx, cy - h * 0.35f)
                    }
                    drawPath(path, color = Color(0xFF4CAF50))
                }

                1 -> { // Cua (Crab) - mai đỏ tròn, càng và chân
                    val red = Color(0xFFD32F2F)
                    // Chân
                    drawLine(red, Offset(cx - cx * 0.6f, cy - h * 0.1f), Offset(cx - cx * 0.8f, cy - h * 0.2f), strokeWidth = 8f)
                    drawLine(red, Offset(cx - cx * 0.6f, cy + h * 0.1f), Offset(cx - cx * 0.8f, cy + h * 0.2f), strokeWidth = 8f)
                    drawLine(red, Offset(cx + cx * 0.6f, cy - h * 0.1f), Offset(cx + cx * 0.8f, cy - h * 0.2f), strokeWidth = 8f)
                    drawLine(red, Offset(cx + cx * 0.6f, cy + h * 0.1f), Offset(cx + cx * 0.8f, cy + h * 0.2f), strokeWidth = 8f)

                    // Mai chính
                    drawOval(
                        color = red,
                        topLeft = Offset(cx - cx * 0.6f, cy - h * 0.38f),
                        size = Size(cx * 1.2f, h * 0.76f)
                    )
                    // Mắt
                    drawCircle(Color.White, radius = cx * 0.12f, center = Offset(cx - cx * 0.18f, cy - h * 0.35f))
                    drawCircle(Color.Black, radius = cx * 0.06f, center = Offset(cx - cx * 0.18f, cy - h * 0.35f))
                    drawCircle(Color.White, radius = cx * 0.12f, center = Offset(cx + cx * 0.18f, cy - h * 0.35f))
                    drawCircle(Color.Black, radius = cx * 0.06f, center = Offset(cx + cx * 0.18f, cy - h * 0.35f))

                    // Càng trái
                    val leftPincer = Path().apply {
                        moveTo(cx - cx * 0.4f, cy - h * 0.25f)
                        cubicTo(cx - cx * 0.8f, cy - h * 0.5f, cx - cx * 0.5f, cy - h * 0.7f, cx - cx * 0.3f, cy - h * 0.45f)
                    }
                    drawPath(leftPincer, color = Color(0xFFFF5252))

                    // Càng phải
                    val rightPincer = Path().apply {
                        moveTo(cx + cx * 0.4f, cy - h * 0.25f)
                        cubicTo(cx + cx * 0.8f, cy - h * 0.5f, cx + cx * 0.5f, cy - h * 0.7f, cx + cx * 0.3f, cy - h * 0.45f)
                    }
                    drawPath(rightPincer, color = Color(0xFFFF5252))

                    // Miệng cười
                    val smile = Path().apply {
                        moveTo(cx - cx * 0.2f, cy + h * 0.1f)
                        quadraticTo(cx, cy + h * 0.25f, cx + cx * 0.2f, cy + h * 0.1f)
                    }
                    drawPath(smile, color = Color.White, style = Stroke(width = 6f))
                }

                2 -> { // Tôm (Shrimp) - phân đoạn hồng cong và râu
                    val pink = Color(0xFFEC407A)
                    // Râu
                    drawLine(pink, Offset(cx, cy - h * 0.15f), Offset(cx - cx * 0.6f, cy - h * 0.6f), strokeWidth = 5f)
                    drawLine(pink, Offset(cx, cy - h * 0.15f), Offset(cx + cx * 0.6f, cy - h * 0.6f), strokeWidth = 5f)

                    // Các đoạn thân
                    drawCircle(pink, radius = cx * 0.32f, center = Offset(cx, cy - h * 0.15f))
                    drawCircle(Color(0xFFF48FB1), radius = cx * 0.28f, center = Offset(cx - cx * 0.1f, cy))
                    drawCircle(pink, radius = cx * 0.24f, center = Offset(cx - cx * 0.18f, cy + h * 0.15f))
                    drawCircle(pink, radius = cx * 0.18f, center = Offset(cx - cx * 0.22f, cy + h * 0.32f))

                    // Đuôi
                    val tail = Path().apply {
                        moveTo(cx - cx * 0.22f, cy + h * 0.32f)
                        lineTo(cx - cx * 0.45f, cy + h * 0.55f)
                        lineTo(cx - cx * 0.1f, cy + h * 0.48f)
                        lineTo(cx, cy + h * 0.58f)
                        close()
                    }
                    drawPath(tail, color = Color(0xFFC2185B))

                    // Mắt
                    drawCircle(Color.Black, radius = cx * 0.04f, center = Offset(cx + cx * 0.1f, cy - h * 0.18f))
                }

                3 -> { // Cá (Fish) - xanh dương
                    val blue = Color(0xFF0288D1)
                    val lightBlue = Color(0xFF29B6F6)

                    // Đuôi cá
                    val tail = Path().apply {
                        moveTo(cx + cx * 0.3f, cy)
                        lineTo(cx + cx * 0.75f, cy - h * 0.35f)
                        lineTo(cx + cx * 0.6f, cy)
                        lineTo(cx + cx * 0.75f, cy + h * 0.35f)
                        close()
                    }
                    drawPath(tail, color = Color(0xFF01579B))

                    // Thân oval
                    drawOval(
                        color = blue,
                        topLeft = Offset(cx - cx * 0.7f, cy - h * 0.33f),
                        size = Size(cx * 1.15f, h * 0.66f)
                    )

                    // Vây bụng
                    val fin = Path().apply {
                        moveTo(cx - cx * 0.1f, cy + h * 0.25f)
                        lineTo(cx - cx * 0.3f, cy + h * 0.48f)
                        lineTo(cx + cx * 0.1f, cy + h * 0.25f)
                    }
                    drawPath(fin, color = lightBlue)

                    // Mắt
                    drawCircle(Color.White, radius = cx * 0.12f, center = Offset(cx - cx * 0.35f, cy - h * 0.08f))
                    drawCircle(Color.Black, radius = cx * 0.06f, center = Offset(cx - cx * 0.35f, cy - h * 0.08f))

                    // Miệng
                    val mount = Path().apply {
                        moveTo(cx - cx * 0.52f, cy + h * 0.12f)
                        quadraticTo(cx - cx * 0.4f, cy + h * 0.18f, cx - cx * 0.32f, cy + h * 0.1f)
                    }
                    drawPath(mount, color = Color.White, style = Stroke(width = 5f))
                }

                4 -> { // Gà (Rooster) - vàng cam, mào đỏ
                    val gold = Color(0xFFFFB300)
                    val red = Color(0xFFD32F2F)

                    // Đuôi lông
                    val tailFeather = Path().apply {
                        moveTo(cx - cx * 0.2f, cy)
                        quadraticTo(cx - cx * 0.7f, cy - h * 0.35f, cx - cx * 0.65f, cy - h * 0.1f)
                        quadraticTo(cx - cx * 0.75f, cy + h * 0.15f, cx - cx * 0.2f, cy + h * 0.15f)
                    }
                    drawPath(tailFeather, color = Color(0xFFF57C00))

                    // Thân tròn
                    drawCircle(gold, radius = cx * 0.42f, center = Offset(cx, cy + h * 0.15f))

                    // Đầu/cổ
                    drawOval(
                        color = gold,
                        topLeft = Offset(cx + cx * 0.02f, cy - h * 0.32f),
                        size = Size(cx * 0.42f, h * 0.55f)
                    )

                    // Mào đỏ
                    val comb = Path().apply {
                        moveTo(cx + cx * 0.12f, cy - h * 0.3f)
                        quadraticTo(cx + cx * 0.15f, cy - h * 0.55f, cx + cx * 0.25f, cy - h * 0.32f)
                        quadraticTo(cx + cx * 0.35f, cy - h * 0.52f, cx + cx * 0.4f, cy - h * 0.28f)
                    }
                    drawPath(comb, color = red)

                    // Mỏ vàng
                    val beak = Path().apply {
                        moveTo(cx + cx * 0.42f, cy - h * 0.15f)
                        lineTo(cx + cx * 0.62f, cy - h * 0.1f)
                        lineTo(cx + cx * 0.42f, cy)
                    }
                    drawPath(beak, color = Color(0xFFFFEB3B))

                    // Mắt
                    drawCircle(Color.Black, radius = cx * 0.04f, center = Offset(cx + cx * 0.28f, cy - h * 0.18f))
                }

                5 -> { // Nai (Deer) - nâu hiền, gạc sừng
                    val deerBrown = Color(0xFF8D6E63)
                    val darkBrown = Color(0xFF4E342E)

                    // Sừng trái
                    val leftHorn = Path().apply {
                        moveTo(cx - cx * 0.15f, cy - h * 0.15f)
                        lineTo(cx - cx * 0.35f, cy - h * 0.55f)
                        lineTo(cx - cx * 0.2f, cy - h * 0.45f)
                        lineTo(cx - cx * 0.1f, cy - h * 0.58f)
                        lineTo(cx - cx * 0.05f, cy - h * 0.15f)
                    }
                    drawPath(leftHorn, color = darkBrown)

                    // Sừng phải
                    val rightHorn = Path().apply {
                        moveTo(cx + cx * 0.15f, cy - h * 0.15f)
                        lineTo(cx + cx * 0.35f, cy - h * 0.55f)
                        lineTo(cx + cx * 0.2f, cy - h * 0.45f)
                        lineTo(cx + cx * 0.1f, cy - h * 0.58f)
                        lineTo(cx + cx * 0.05f, cy - h * 0.15f)
                    }
                    drawPath(rightHorn, color = darkBrown)

                    // Đầu tròn
                    drawCircle(deerBrown, radius = cx * 0.35f, center = Offset(cx, cy))

                    // Mõm
                    drawCircle(Color(0xFFFFECB3), radius = cx * 0.15f, center = Offset(cx, cy + h * 0.15f))

                    // Mũi
                    drawCircle(Color.Black, radius = cx * 0.05f, center = Offset(cx, cy + h * 0.08f))

                    // Mắt
                    drawCircle(Color.Black, radius = cx * 0.05f, center = Offset(cx - cx * 0.15f, cy - h * 0.08f))
                    drawCircle(Color.Black, radius = cx * 0.05f, center = Offset(cx + cx * 0.15f, cy - h * 0.08f))

                    // Đốm trắng trên mặt
                    drawCircle(Color.White, radius = cx * 0.03f, center = Offset(cx - cx * 0.18f, cy + h * 0.12f))
                    drawCircle(Color.White, radius = cx * 0.03f, center = Offset(cx + cx * 0.18f, cy + h * 0.12f))
                }
            }
        }
    }
}

/**
 * Mapping từ tên chuỗi (viết hoa) sang index mascot.
 * Dùng để convert từ server data (NAI, BAU, GA...) sang index vẽ.
 */
fun mascotIndexFromName(name: String): Int = when (name.uppercase()) {
    "BAU"  -> 0
    "CUA"  -> 1
    "TOM"  -> 2
    "CA"   -> 3
    "GA"   -> 4
    "NAI"  -> 5
    else   -> 0
}

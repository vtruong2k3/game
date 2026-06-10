package com.example.bau_cua.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bau_cua.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// DATA MAPS
// ═══════════════════════════════════════════════════════════════

val diceEmojiMap = mapOf(
    "BAU" to "🎃",
    "CUA" to "🦀",
    "TOM" to "🦐",
    "CA"  to "🐟",
    "GA"  to "🐓",
    "NAI" to "🦌"
)

/** Mapping tên chuỗi -> index MascotDrawing (0=Bầu,1=Cua,2=Tôm,3=Cá,4=Gà,5=Nai) */
val diceIndexMap = mapOf(
    "BAU" to 0,
    "CUA" to 1,
    "TOM" to 2,
    "CA"  to 3,
    "GA"  to 4,
    "NAI" to 5
)

val diceNameMap = mapOf(
    "BAU" to "Bầu",
    "CUA" to "Cua",
    "TOM" to "Tôm",
    "CA"  to "Cá",
    "GA"  to "Gà",
    "NAI" to "Nai"
)

// ═══════════════════════════════════════════════════════════════
// DICE ITEM — with spin animation
// ═══════════════════════════════════════════════════════════════

@Composable
fun DiceItem(
    type: String,
    modifier: Modifier = Modifier,
    spinning: Boolean = false,
    isWinner: Boolean = false
) {
    // Spin animation when resolving
    val rotation by animateFloatAsState(
        targetValue = if (spinning) 720f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "diceRotation"
    )

    // Winner glow pulse
    val winnerScale by rememberInfiniteTransition(label = "winnerPulse")
        .animateFloat(
            initialValue = 1f,
            targetValue = if (isWinner) 1.08f else 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "winnerScale"
        )

    Box(
        modifier = modifier
            .size(72.dp)
            .scale(if (isWinner) winnerScale else 1f)
            .rotate(rotation)
            .clip(ShapeMedium)
            .background(
                if (isWinner)
                    Brush.linearGradient(listOf(GoldenAccent.copy(alpha = 0.25f), WoodDark))
                else
                    Brush.linearGradient(listOf(WoodDark, WoodDarkDeep))
            )
            .border(
                width = if (isWinner) 2.dp else 1.5.dp,
                brush = if (isWinner) neonGoldGradient
                else Brush.linearGradient(listOf(GoldenAccent.copy(alpha = 0.5f), WoodBorder)),
                shape = ShapeMedium
            )
            .shadow(if (isWinner) 8.dp else 0.dp, ShapeMedium),
        contentAlignment = Alignment.Center
    ) {
        val idx = diceIndexMap[type.uppercase()] ?: 0
        MascotDrawing(index = idx, modifier = Modifier.fillMaxSize().padding(4.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// COIN CHIP
// ═══════════════════════════════════════════════════════════════

@Composable
fun CoinChip(amount: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(goldGradient)
            .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .shadow(6.dp, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (amount >= 1000) "${amount / 1000}k" else amount.toString(),
            color = CasinoDeepNavy,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// BAU CUA CELL — premium betting cell
// ═══════════════════════════════════════════════════════════════

@Composable
fun BauCuaCell(
    type: String,
    totalBet: Int,
    myBet: Int,
    onClick: () -> Unit,
    isWinResult: Boolean = false,
    isBettingOpen: Boolean = true,
    modifier: Modifier = Modifier
) {
    val hasMyBet = myBet > 0

    // Press animation
    var isPressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cellPress",
        finishedListener = { isPressed = false }
    )

    // Win glow pulse
    val infiniteTransition = rememberInfiniteTransition(label = "winGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = if (isWinResult) 1f else 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(pressScale)
            .clip(ShapeLarge)
            .background(
                when {
                    isWinResult -> Brush.linearGradient(
                        listOf(GoldenAccent.copy(alpha = 0.3f), WoodDark)
                    )
                    hasMyBet -> BetSlotActiveGradient
                    else -> HeritageDarkCardGradient
                }
            )
            .border(
                width = when {
                    isWinResult -> 2.5.dp
                    hasMyBet -> 2.dp
                    else -> 1.dp
                },
                brush = when {
                    isWinResult -> Brush.linearGradient(
                        listOf(
                            GoldenAccent.copy(alpha = glowAlpha),
                            LightYellow.copy(alpha = glowAlpha)
                        )
                    )
                    hasMyBet -> Brush.linearGradient(listOf(GoldenAccent, GoldenDim))
                    else -> Brush.linearGradient(
                        listOf(WoodBorder, WoodBorder)
                    )
                },
                shape = ShapeLarge
            )
            .clickable(enabled = isBettingOpen) {
                isPressed = true
                onClick()
            }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // MascotDrawing + name
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            val idx = diceIndexMap[type.uppercase()] ?: 0
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                MascotDrawing(index = idx, modifier = Modifier.fillMaxSize())
            }
            Text(
                text = diceNameMap[type.uppercase()] ?: type,
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    isWinResult -> GoldenAccent
                    hasMyBet -> LightYellow
                    else -> HeritageCream
                },
                fontWeight = if (hasMyBet || isWinResult) FontWeight.Bold else FontWeight.Normal
            )
        }

        // Total bet badge — top right
        if (totalBet > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (totalBet >= 1000) "${totalBet / 1000}k" else totalBet.toString(),
                    color = GoldLight,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // My bet chip — bottom left
        if (hasMyBet) {
            CoinChip(
                amount = myBet,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }

        // WIN label — center overlay
        if (isWinResult) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(6.dp))
                    .background(NeonGold.copy(alpha = 0.9f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "WIN",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CasinoDeepNavy
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// BET CHIP — amount selector
// ═══════════════════════════════════════════════════════════════

@Composable
fun BetChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "chipScale",
        finishedListener = { pressed = false }
    )

    Box(
        modifier = Modifier
            .height(38.dp)
            .scale(scale)
            .clip(RoundedCornerShape(50))
            .background(
                if (isSelected) goldGradient
                else Brush.linearGradient(listOf(Surface3, Surface3))
            )
            .border(
                width = if (isSelected) 0.dp else 1.dp,
                color = if (isSelected) Color.Transparent else CasinoCardBorder,
                shape = RoundedCornerShape(50)
            )
            .shadow(if (isSelected) 6.dp else 0.dp, RoundedCornerShape(50))
            .clickable {
                pressed = true
                onClick()
            }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
            ),
            color = if (isSelected) CasinoDeepNavy else TextSecondary
        )
    }
}

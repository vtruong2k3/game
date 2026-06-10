package com.example.bau_cua.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bau_cua.ui.components.MascotDrawing
import com.example.bau_cua.ui.home.formatNumber
import kotlinx.coroutines.delay
import kotlin.random.Random

// Màu Heritage Casino
private val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B1814), Color(0xFF161407))
)
private val CardRedGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFB71C1C), Color(0xFF7F0000))
)
private val GoldenAccent = Color(0xFFEBC23E)

// Mapping tên con vật → index mascot
private val DICE_NAMES = listOf("bầu", "cua", "tôm", "cá", "gà", "nai")
private val DICE_LABELS = listOf("Bầu", "Cua", "Tôm", "Cá", "Gà", "Nai")

// String result → index
private fun diceNameToIndex(name: String): Int {
    return when (name.lowercase().trim()) {
        "bau", "bầu", "gourd"   -> 0
        "cua", "crab"           -> 1
        "tom", "tôm", "shrimp"  -> 2
        "ca",  "cá",  "fish"    -> 3
        "ga",  "gà",  "rooster" -> 4
        "nai", "deer"           -> 5
        else -> try { name.toInt() } catch (_: Exception) { 0 }
    }
}

// ─── GAME SCREEN — copy từ bầu-cua-online/GameScreens.kt (dòng 1090-1519) ───
@Composable
fun GameScreen(
    viewModel: GameViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    // Local UI state (chip selection + pending bets)
    var selectedChip  by remember { mutableStateOf(100L) }
    val pendingBets   = remember { mutableStateMapOf<Int, Long>() }

    val isShaking = state.status == "RESOLVING" || state.status == "BETTING" && state.countdown <= 3
    val isBetting = state.status == "BETTING"

    // Shake wobble
    var shakeOffset by remember { mutableStateOf(0.dp) }
    LaunchedEffect(isShaking) {
        if (isShaking) {
            while (true) {
                shakeOffset = Random.nextInt(-10, 10).dp
                delay(30)
            }
        } else {
            shakeOffset = 0.dp
        }
    }

    // Map result dice strings to indices
    val rolledIndices = state.resultDice.map { diceNameToIndex(it) }

    Scaffold(
        topBar = {
            Surface(
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, Color(0xFF5B403D)),
                color = Color(0xFF161407),
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = GoldenAccent)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.roomId.ifEmpty { "Phòng" }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .background(Color(0xFF100E04), RoundedCornerShape(50))
                                .border(1.dp, GoldenAccent.copy(alpha = 0.3f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.HourglassEmpty, contentDescription = "", tint = GoldenAccent, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${state.countdown}s",
                                color = if (state.countdown <= 5) Color.Red else GoldenAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .background(Color(0xFF100E04), RoundedCornerShape(8.dp))
                            .border(1.dp, GoldenAccent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = "", tint = GoldenAccent, modifier = Modifier.size(16.dp))
                        Text(
                            text = formatNumber(state.myBalance.toLong()),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color(0xFF1E1C0E),
                border = BorderStroke(1.dp, Color(0xFF5B403D)),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Chip Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val chipValues = listOf(100L, 500L, 1000L, 5000L, 10000L, 50000L)
                        val chipLabels = listOf("100", "500", "1K", "5K", "10K", "50K")
                        val chipColors = listOf(
                            Color(0xFF616161), Color(0xFF2E7D32), Color(0xFFC62828),
                            Color(0xFF6A1B9A), Color(0xFFEF6C00), Color(0xFF1565C0)
                        )
                        chipValues.forEachIndexed { idx, amount ->
                            val isSelected = selectedChip == amount
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 52.dp else 44.dp)
                                    .clip(CircleShape)
                                    .background(chipColors[idx])
                                    .border(2.dp, GoldenAccent, CircleShape)
                                    .clickable { selectedChip = amount },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isSelected) 42.dp else 36.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chipLabels[idx],
                                        color = Color.White,
                                        fontSize = if (isSelected) 14.sp else 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { pendingBets.clear() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222012)),
                            border = BorderStroke(1.dp, Color(0xFFffb4ab)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "", tint = Color(0xFFffb4ab), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("XÓA CƯỢC", color = Color(0xFFffb4ab), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                pendingBets.forEach { (slotIdx, amount) ->
                                    viewModel.placeBet(DICE_NAMES[slotIdx], amount.toInt())
                                }
                                pendingBets.clear()
                            },
                            enabled = isBetting,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(2f).height(50.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(if (isBetting) CardRedGradient else Brush.verticalGradient(listOf(Color.Gray, Color.DarkGray)))
                                    .border(1.dp, GoldenAccent, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Casino, contentDescription = "", tint = Color.White)
                                    Text(
                                        text = if (isBetting) "ĐẶT CƯỢC" else "ĐANG CHỜ...",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WoodBackgroundGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status Badge
                val statusText = when (state.status) {
                    "BETTING"   -> "ĐANG NHẬN CƯỢC"
                    "RESOLVING" -> "ĐANG LẮC BÁT ĐĨA..."
                    else        -> "ĐANG CHỜ PHÒNG..."
                }
                val badgeColor = when (state.status) {
                    "RESOLVING" -> Color(0xFFB71C1C)
                    "BETTING"   -> Color(0xFFB69200)
                    else        -> Color(0xFF383526)
                }
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GoldenAccent),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                    )
                }

                // Bowl with 3 dice results
                Surface(
                    color = Color(0xFF383526),
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(4.dp, Color(0xFF2B1814)),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(130.dp)
                        .absoluteOffset(y = shakeOffset),
                    tonalElevation = 10.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFF4A2E2A), Color(0xFF1A100E))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until 3) {
                                val idx = rolledIndices.getOrNull(i)
                                Surface(
                                    color = Color(0xFF100E04),
                                    border = BorderStroke(1.dp, GoldenAccent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    if (idx != null) {
                                        MascotDrawing(idx, modifier = Modifier.fillMaxSize())
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("?", color = GoldenAccent, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bet Table header
                Text("BẢNG CƯỢC", color = GoldenAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                // 6 slot grid (2 rows x 3 cols)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (idx in 0..2) {
                                BetSlotItem(
                                    symbolIndex = idx,
                                    label = DICE_LABELS[idx],
                                    betAmount = (pendingBets[idx] ?: 0L) + (state.myBets[DICE_NAMES[idx]]?.toLong() ?: 0L),
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (isBetting) {
                                            pendingBets[idx] = (pendingBets[idx] ?: 0L) + selectedChip
                                        }
                                    }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (idx in 3..5) {
                                BetSlotItem(
                                    symbolIndex = idx,
                                    label = DICE_LABELS[idx],
                                    betAmount = (pendingBets[idx] ?: 0L) + (state.myBets[DICE_NAMES[idx]]?.toLong() ?: 0L),
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (isBetting) {
                                            pendingBets[idx] = (pendingBets[idx] ?: 0L) + selectedChip
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── BET SLOT ITEM — copy từ bầu-cua-online/GameScreens.kt (dòng 1442-1519) ───
@Composable
fun BetSlotItem(
    symbolIndex: Int,
    label: String,
    betAmount: Long,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val highlightBorder = if (betAmount > 0) BorderStroke(2.dp, GoldenAccent) else BorderStroke(1.dp, Color(0xFF5B403D))
    val backgroundBrush = if (betAmount > 0) {
        Brush.radialGradient(colors = listOf(Color(0xFF3A1D1A), Color(0xFF2B1814)))
    } else {
        Brush.verticalGradient(colors = listOf(Color(0xFF2B1814), Color(0xFF1D100E)))
    }

    Surface(
        modifier = modifier
            .aspectRatio(0.9f)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        border = highlightBorder,
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(6.dp)
        ) {
            Text(
                text = label,
                color = if (betAmount > 0) GoldenAccent else Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(Color(0xFF161407).copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .align(Alignment.TopStart)
            )
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .align(Alignment.Center)
            ) {
                MascotDrawing(symbolIndex, modifier = Modifier.fillMaxSize())
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
            ) {
                if (betAmount > 0) {
                    Text(
                        text = formatNumber(betAmount),
                        color = Color(0xFF3C2F00),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .background(GoldenAccent, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                } else {
                    Text(
                        text = "0",
                        color = Color(0xFFAB8985),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

package com.example.bau_cua.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bau_cua.ui.components.MainMenuBottomBar
import com.example.bau_cua.ui.components.TopBarHeader

// Màu Heritage Casino
private val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B1814), Color(0xFF161407))
)
private val CardRedGradient = Brush.linearGradient(
    listOf(Color(0xFFB71C1C), Color(0xFF7F0000), Color(0xFF100E04))
)
private val GoldenAccent = Color(0xFFEBC23E)
private val LightYellow  = Color(0xFFFFE087)
private val OnGold       = Color(0xFF3C2F00)

fun formatNumber(n: Long): String = "%,d".format(n).replace(',', '.')

// ─── HOME SCREEN (LOBBY) — copy từ bầu-cua-online/GameScreens.kt (dòng 620-897) ───
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToRoomList: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMissions: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopBarHeader(
                username = state.username,
                title = "Sảnh Game",
                onSettingsClick = onNavigateToProfile
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "lobby",
                onTabSelected = { tab ->
                    when (tab) {
                        "history"  -> onNavigateToHistory()
                        "missions" -> onNavigateToMissions()
                        "shop"     -> onNavigateToShop()
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Player overview stats card
                Surface(
                    color = Color(0xFF2D2A1B),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF5B403D))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("NGƯỜI CHƠI", color = Color(0xFFE4BEB9), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(state.username.ifEmpty { "Player" }, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .background(Color(0xFF100E04), RoundedCornerShape(8.dp))
                                .border(1.dp, GoldenAccent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = "", tint = GoldenAccent)
                            Text(
                                text = "${formatNumber(state.balance.toLong())} Xu",
                                color = GoldenAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Hero Banner: Chơi Ngay
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clickable { onNavigateToRoomList() },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, GoldenAccent)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(CardRedGradient)
                        )
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .offset(x = 240.dp, y = (-20).dp)
                                .background(GoldenAccent.copy(alpha = 0.15f), CircleShape)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "SẴN SÀNG",
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = GoldenAccent,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(2.dp, Color.White),
                                shadowElevation = 8.dp
                            ) {
                                Text(
                                    text = "CHƠI NGAY",
                                    color = OnGold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Bento Grid actions
                Text("CÁC CHỨC NĂNG CHÍNH", color = LightYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoCard(
                            title = "Chọn Phòng",
                            subtitle = "Thường/Cao thủ",
                            icon = Icons.Default.Casino,
                            iconColor = OnGold,
                            bgIconCircle = GoldenAccent,
                            onClick = onNavigateToRoomList
                        )
                        BentoCard(
                            title = "Xếp Hạng",
                            subtitle = "Tranh tài cao thấp",
                            icon = Icons.Default.EmojiEvents,
                            iconColor = GoldenAccent,
                            bgIconCircle = Color(0xFF383526),
                            onClick = { /* TODO */ }
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoCard(
                            title = "Lịch sử",
                            subtitle = "Thống kê cược",
                            icon = Icons.Default.History,
                            iconColor = Color.White,
                            bgIconCircle = Color(0xFF383526),
                            onClick = onNavigateToHistory
                        )
                        BentoCard(
                            title = "Nhiệm vụ",
                            subtitle = "Nhận xu hàng ngày",
                            icon = Icons.Default.Assignment,
                            iconColor = Color.White,
                            bgIconCircle = Color(0xFF383526),
                            onClick = onNavigateToMissions
                        )
                    }
                }

                // Daily Reward Banner
                val scope = rememberCoroutineScope()
                Surface(
                    color = Color(0xFF1E1C0E),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldenAccent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(GoldenAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Redeem, contentDescription = "", tint = OnGold)
                            }
                            Column {
                                Text("Quà Hàng Ngày", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("Nhận 1000 Xu miễn phí", color = GoldenAccent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Button(
                            onClick = {
                                kotlinx.coroutines.GlobalScope.let {
                                    // Snackbar feedback
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF383526)),
                            border = BorderStroke(1.dp, GoldenAccent),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Nhận", color = GoldenAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ─── BENTO CARD COMPONENT ───
@Composable
fun BentoCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    bgIconCircle: Color,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xFF222012),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF5B403D)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(bgIconCircle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFFE4BEB9), fontSize = 10.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

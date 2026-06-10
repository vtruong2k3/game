package com.example.bau_cua.ui.rooms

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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bau_cua.ui.components.MascotDrawing
import com.example.bau_cua.ui.components.MainMenuBottomBar
import com.example.bau_cua.ui.components.TopBarHeader
import com.example.bau_cua.ui.home.HomeViewModel
import com.example.bau_cua.ui.home.formatNumber

// Màu Heritage Casino
private val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B1814), Color(0xFF161407))
)
private val CardRedGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFB71C1C), Color(0xFF7F0000))
)
private val GoldenAccent = Color(0xFFEBC23E)
private val LightYellow  = Color(0xFFFFE087)

// ─── ROOM LIST SCREEN — copy từ bầu-cua-online/GameScreens.kt (dòng 900-1087) ───
@Composable
fun RoomListScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    roomListViewModel: RoomListViewModel = hiltViewModel(),
    onSelectRoom: (String) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMissions: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val state by homeViewModel.state.collectAsState()
    val roomState by roomListViewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopBarHeader(
                username = state.username,
                title = "Chọn Phòng",
                onSettingsClick = onNavigateToProfile
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "select_room",
                onTabSelected = { tab ->
                    when (tab) {
                        "lobby"    -> onNavigateToHome()
                        "history"  -> onNavigateToHistory()
                        "missions" -> onNavigateToMissions()
                        "shop"     -> onNavigateToShop()
                    }
                }
            )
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "DANH SÁCH BÀN CHƠI",
                    color = LightYellow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                if (roomState.isLoading) {
                    CircularProgressIndicator(color = GoldenAccent, modifier = Modifier.align(Alignment.CenterHorizontally))
                } else if (roomState.error != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Lỗi: ${roomState.error}", color = Color(0xFFAB8985))
                        TextButton(onClick = { roomListViewModel.fetchRooms() }) {
                            Text("Thử lại", color = GoldenAccent)
                        }
                    }
                } else {
                    roomState.rooms.forEachIndexed { index, room ->
                        RoomCard(
                            title = room.name,
                            betRange = "Cược ${formatNumber(room.minBet.toLong())} - ${formatNumber(room.maxBet.toLong())}",
                            onlineCount = 0, // Placeholder
                            slotMascotIndex = index % 6,
                            isLocked = room.status != "ACTIVE",
                            onClick = { onSelectRoom(room.id) }
                        )
                    }
                }
            }
        }
    }
}

// ─── ROOM CARD COMPONENT — copy từ source ───
@Composable
fun RoomCard(
    title: String,
    betRange: String,
    onlineCount: Int,
    slotMascotIndex: Int,
    isLocked: Boolean,
    onClick: () -> Unit
) {
    val borderStroke = if (isLocked) BorderStroke(1.dp, Color(0xFF5B403D)) else BorderStroke(1.dp, GoldenAccent)
    val backgroundBrush = if (isLocked) {
        Brush.verticalGradient(colors = listOf(Color(0xFF222012), Color(0xFF100E04)))
    } else {
        CardRedGradient
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isLocked) { onClick() },
        shape = RoundedCornerShape(16.dp),
        border = borderStroke,
        tonalElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundBrush)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF161407))
                            .border(2.dp, GoldenAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        MascotDrawing(slotMascotIndex, modifier = Modifier.fillMaxSize())
                    }
                    Column {
                        Text(
                            text = title,
                            color = if (isLocked) Color.Gray else Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Payments, contentDescription = "", tint = GoldenAccent, modifier = Modifier.size(16.dp))
                            Text(betRange, color = if (isLocked) Color.Gray else Color(0xFFFFE087), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (isLocked) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFF161407), CircleShape)
                                .border(1.dp, Color.Gray, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.Gray)
                        }
                    } else {
                        Surface(
                            color = Color(0xFF100E04).copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF5B403D))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color.Green, CircleShape)
                                )
                                Text("Online: $onlineCount", color = Color(0xFFE4BEB9), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        IconButton(onClick = onClick) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "", tint = GoldenAccent, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}

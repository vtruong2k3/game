package com.example.bau_cua.ui.missions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bau_cua.ui.components.MainMenuBottomBar
import com.example.bau_cua.ui.components.TopBarHeader
import com.example.bau_cua.ui.home.HomeViewModel
import androidx.hilt.navigation.compose.hiltViewModel

// Màu Heritage Casino
private val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B1814), Color(0xFF161407))
)
private val GoldenAccent = Color(0xFFEBC23E)
private val OnGold       = Color(0xFF3C2F00)

// Mock data model (chưa có API missions)
data class MissionItem(
    val id: String,
    val title: String,
    val rewardCoins: Long,
    val progress: Int,
    val target: Int,
    val isWeekly: Boolean,
    val isClaimed: Boolean
)

private val MOCK_MISSIONS = listOf(
    MissionItem("d1", "Chơi 5 ván trong ngày", 500,  3,  5,  false, false),
    MissionItem("d2", "Đặt cược tổng 10,000 xu", 1000, 7500, 10000, false, false),
    MissionItem("d3", "Thắng 3 ván liên tiếp", 2000, 3, 3, false, false),
    MissionItem("d4", "Đăng nhập hàng ngày", 200, 1, 1, false, true),
    MissionItem("w1", "Chơi 50 ván trong tuần", 5000, 23, 50, true, false),
    MissionItem("w2", "Nạp xu lần đầu trong tuần", 10000, 0, 1, true, false),
    MissionItem("w3", "Thắng 20 ván trong tuần", 8000, 12, 20, true, false)
)

// ─── MISSIONS SCREEN — copy từ bầu-cua-online/GameScreens.kt (dòng 1733-1957) ───
@Composable
fun MissionsScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val homeState by homeViewModel.state.collectAsState()
    var activeTab by remember { mutableStateOf("Daily") }
    val claimedIds = remember { mutableStateSetOf<String>() }

    Scaffold(
        topBar = {
            TopBarHeader(
                username = homeState.username,
                title = "Nhiệm Vụ",
                onSettingsClick = onNavigateToProfile
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "missions",
                onTabSelected = { tab ->
                    when (tab) {
                        "lobby"   -> onNavigateToHome()
                        "history" -> onNavigateToHistory()
                        "shop"    -> onNavigateToShop()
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tab selector: Daily / Weekly
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("Daily", "Weekly").forEach { tab ->
                        val isActive = activeTab == tab
                        val bg     = if (isActive) Color(0xFF222012) else Color.Transparent
                        val border = if (isActive) BorderStroke(1.dp, GoldenAccent) else BorderStroke(1.dp, Color.Transparent)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(border, RoundedCornerShape(8.dp))
                                .clickable { activeTab = tab }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (tab == "Daily") "Hàng Ngày" else "Hàng Tuần",
                                color = if (isActive) GoldenAccent else Color(0xFFE4BEB9),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Mission list
                val filtered = MOCK_MISSIONS.filter {
                    if (activeTab == "Daily") !it.isWeekly else it.isWeekly
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Không có nhiệm vụ nào.", color = Color(0xFFAB8985))
                            }
                        }
                    } else {
                        items(filtered) { mission ->
                            val isClaimed = mission.isClaimed || claimedIds.contains(mission.id)
                            MissionItemCard(
                                mission = mission.copy(isClaimed = isClaimed),
                                onClaimReward = { claimedIds.add(mission.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── MISSION ITEM CARD — copy từ source ───
@Composable
fun MissionItemCard(
    mission: MissionItem,
    onClaimReward: () -> Unit
) {
    val progressPercent = (mission.progress.toFloat() / mission.target.toFloat()).coerceIn(0f, 1f)
    val isCompleted     = mission.progress >= mission.target

    Surface(
        color = Color(0xFF2B1814).copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (isCompleted && !mission.isClaimed) GoldenAccent else Color(0xFF5B403D)
        ),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF1E1C0E), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = "",
                            tint = Color(0xFFB71C1C),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column {
                        Text(
                            text = mission.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = "", tint = GoldenAccent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+${mission.rewardCoins} Xu", color = GoldenAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Progress bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tiến độ", color = Color(0xFFE4BEB9), fontSize = 11.sp)
                    val progressText = if (mission.target >= 1000) {
                        "${mission.progress / 1000}k/${mission.target / 1000}k"
                    } else {
                        "${mission.progress}/${mission.target}"
                    }
                    Text(text = progressText, color = GoldenAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF383526))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressPercent)
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFB69200), GoldenAccent))
                            )
                    )
                }
            }

            // Claim button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                when {
                    mission.isClaimed -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFF161407))
                        ) { Text("Đã nhận", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                    isCompleted -> {
                        Button(
                            onClick = onClaimReward,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenAccent)
                        ) { Text("Nhận", color = OnGold, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                    else -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFF1E1C0E))
                        ) { Text("Chưa hoàn thành", color = Color(0xFFAB8985), fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

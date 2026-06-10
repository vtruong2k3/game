package com.example.bau_cua.ui.profile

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bau_cua.ui.components.MainMenuBottomBar
import com.example.bau_cua.ui.components.TopBarHeader
import com.example.bau_cua.ui.home.HomeViewModel
import com.example.bau_cua.ui.home.formatNumber

// Màu Heritage Casino
private val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B1814), Color(0xFF161407))
)
private val GoldenAccent = Color(0xFFEBC23E)

// ─── PROFILE / SETTINGS SCREEN — copy từ bầu-cua-online/GameScreens.kt (dòng 1960-2201) ───
@Composable
fun ProfileScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMissions: () -> Unit,
    onNavigateToShop: () -> Unit,
    onLogout: () -> Unit
) {
    val state by homeViewModel.state.collectAsState()

    // Local preference toggles (no API yet)
    var soundEnabled    by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(true) }
    var notifyEnabled   by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopBarHeader(
                username = state.username,
                title = "Hồ Sơ",
                onSettingsClick = { /* already here */ }
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "settings",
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
                // Profile header card
                Surface(
                    color = Color(0xFF2B1814).copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GoldenAccent),
                    tonalElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Avatar chữ cái đầu
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(listOf(Color(0xFFFFE087), GoldenAccent))
                                )
                                .border(2.dp, GoldenAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.username.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                color = Color(0xFF3C2F00),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Column {
                            Text(state.username.ifEmpty { "Player" }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = "", tint = GoldenAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${formatNumber(state.balance.toLong())} Xu",
                                    color = GoldenAccent,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Preferences settings card
                Surface(
                    color = Color(0xFF2B1814).copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldenAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "TÙY CHỈNH TRẢI NGHIỆM",
                            color = GoldenAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Sound
                        PrefToggleRow(
                            icon = Icons.Default.VolumeUp,
                            label = "Âm thanh",
                            checked = soundEnabled,
                            onToggle = { soundEnabled = it }
                        )
                        // Vibration
                        PrefToggleRow(
                            icon = Icons.Default.Vibration,
                            label = "Rung",
                            checked = vibrationEnabled,
                            onToggle = { vibrationEnabled = it }
                        )
                        // Notification
                        PrefToggleRow(
                            icon = Icons.Default.Notifications,
                            label = "Thông báo",
                            checked = notifyEnabled,
                            onToggle = { notifyEnabled = it }
                        )
                    }
                }

                // Info card
                Surface(
                    color = Color(0xFF2B1814).copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldenAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("THÔNG TIN", color = GoldenAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                        InfoRowItem(title = "Điều khoản & Chính sách", icon = Icons.Default.Policy)
                        InfoRowItem(title = "Liên hệ hỗ trợ", icon = Icons.Default.SupportAgent)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = "", tint = Color(0xFFAB8985))
                                Text("Phiên bản", color = Color.White, fontSize = 14.sp)
                            }
                            Text("v2.4.1", color = Color(0xFFAB8985), fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Logout button
                Button(
                    onClick = {
                        homeViewModel.logout()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, Color(0xFFB71C1C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "", tint = Color(0xFFB71C1C))
                        Text("Đăng xuất", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ─── PREF TOGGLE ROW ───
@Composable
private fun PrefToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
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
            Icon(icon, contentDescription = "", tint = Color.White)
            Text(label, color = Color.White, fontSize = 16.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GoldenAccent,
                checkedTrackColor = Color(0xFFB71C1C)
            )
        )
    }
}

// ─── INFO ROW ITEM — copy từ source ───
@Composable
fun InfoRowItem(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = "", tint = Color(0xFFAB8985))
            Text(title, color = Color.White, fontSize = 14.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = "", tint = Color(0xFFAB8985))
    }
}

package com.example.bau_cua.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bau_cua.core.network.model.TransactionDto
import com.example.bau_cua.ui.components.MainMenuBottomBar
import com.example.bau_cua.ui.components.TopBarHeader
import com.example.bau_cua.ui.home.HomeViewModel
import com.example.bau_cua.ui.home.formatNumber

// Màu Heritage Casino
private val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B1814), Color(0xFF161407))
)
private val GoldenAccent = Color(0xFFEBC23E)

// ─── HISTORY SCREEN — copy từ bầu-cua-online/GameScreens.kt (dòng 1522-1730) ───
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit,
    onNavigateToMissions: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val state     by viewModel.state.collectAsState()
    val homeState by homeViewModel.state.collectAsState()

    var selectedFilter by remember { mutableStateOf("Tất cả") }

    val filteredList = remember(state.transactions, selectedFilter) {
        when (selectedFilter) {
            "Thắng" -> state.transactions.filter { it.amount > 0 }
            "Thua"  -> state.transactions.filter { it.amount < 0 }
            else    -> state.transactions
        }
    }

    val totalProfit = remember(state.transactions) {
        state.transactions.sumOf { it.amount.toLong() }
    }

    Scaffold(
        topBar = {
            TopBarHeader(
                username = homeState.username,
                title = "Lịch Sử",
                onSettingsClick = onNavigateToProfile
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "history",
                onTabSelected = { tab ->
                    when (tab) {
                        "lobby"    -> onNavigateToHome()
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Summary profit banner
                Surface(
                    color = Color(0xFF222012),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, GoldenAccent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TỔNG THẮNG/THUA CHUNG CUỘC",
                            color = Color(0xFFE4BEB9),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val sign  = if (totalProfit >= 0) "+" else ""
                        val color = if (totalProfit >= 0) GoldenAccent else Color(0xFFffb4ab)
                        Text(
                            text = "$sign${formatNumber(totalProfit)} Xu",
                            color = color,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Filter tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Tất cả", "Thắng", "Thua").forEach { filter ->
                        val isActive      = selectedFilter == filter
                        val containerBg   = if (isActive) Color(0xFFB71C1C) else Color(0xFF222012)
                        val borderStroke  = if (isActive) BorderStroke(1.dp, GoldenAccent) else BorderStroke(1.dp, Color(0xFF5B403D))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(containerBg)
                                .border(borderStroke, RoundedCornerShape(20.dp))
                                .clickable { selectedFilter = filter }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter,
                                color = if (isActive) Color.White else Color(0xFFE4BEB9),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Content
                when {
                    state.isLoading -> {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GoldenAccent)
                        }
                    }
                    state.error != null -> {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Không thể tải lịch sử", color = Color(0xFFAB8985))
                                TextButton(onClick = { viewModel.loadHistory() }) {
                                    Text("Thử lại", color = GoldenAccent)
                                }
                            }
                        }
                    }
                    filteredList.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Không có lịch sử cược nào phù hợp.",
                                color = Color(0xFFAB8985),
                                fontSize = 14.sp
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredList) { tx ->
                                HistoryItemRow(tx)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── HISTORY ITEM ROW — copy từ source, thay BetHistoryEntity → TransactionDto ───
@Composable
fun HistoryItemRow(tx: TransactionDto) {
    val isWin       = tx.amount > 0
    val sign        = if (isWin) "+" else ""
    val rewardColor = if (isWin) GoldenAccent else Color(0xFFFFB4AB)

    Surface(
        color = Color(0xFF2D2A1B),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF5B403D))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = tx.description ?: tx.type,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tx.createdAt.take(10),
                    color = Color(0xFFE4BEB9),
                    fontSize = 11.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$sign${formatNumber(tx.amount.toLong())}",
                    color = rewardColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "xu",
                    color = Color(0xFFAB8985),
                    fontSize = 10.sp
                )
            }
        }
    }
}

package com.example.bau_cua.ui.shop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bau_cua.ui.components.MainMenuBottomBar
import com.example.bau_cua.ui.components.TopBarHeader
import com.example.bau_cua.ui.home.HomeViewModel
import com.example.bau_cua.ui.home.formatNumber
import kotlinx.coroutines.launch

// Màu Heritage Casino
private val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B1814), Color(0xFF161407))
)
private val CardRedGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFB71C1C), Color(0xFF7F0000))
)
private val GoldenAccent = Color(0xFFEBC23E)
private val LightYellow  = Color(0xFFFFE087)

// ─── SHOP SCREEN — copy từ bầu-cua-online/GameScreens.kt (dòng 2204-2459) ───
@Composable
fun ShopScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMissions: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val state             by homeViewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope             = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopBarHeader(
                username = state.username,
                title = "Cửa Hàng",
                onSettingsClick = onNavigateToProfile
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "shop",
                onTabSelected = { tab ->
                    when (tab) {
                        "lobby"    -> onNavigateToHome()
                        "history"  -> onNavigateToHistory()
                        "missions" -> onNavigateToMissions()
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
                // Balance summary card
                Surface(
                    color = Color(0xFF2B1814).copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GoldenAccent),
                    tonalElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("SỐ DƯ HIỆN TẠI", color = Color(0xFFE4BEB9), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = "", tint = GoldenAccent, modifier = Modifier.size(36.dp))
                            Text(
                                text = formatNumber(state.balance.toLong()),
                                color = GoldenAccent,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Payment methods
                Text("PHƯƠNG THỨC THANH TOÁN", color = LightYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val methods      = listOf("Momo", "ZaloPay", "Banking", "Thẻ Cào")
                    val leadingChars = listOf("M", "Z", "B", "T")
                    val bgs          = listOf(Color(0xFFE91E63), Color(0xFF2196F3), Color(0xFF383526), Color(0xFF383526))

                    methods.forEachIndexed { index, method ->
                        val isActive = index == 0
                        val border   = if (isActive) BorderStroke(1.dp, GoldenAccent) else BorderStroke(1.dp, Color(0xFF5B403D))
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { },
                            shape = RoundedCornerShape(12.dp),
                            border = border,
                            color = Color(0xFF222012)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(bgs[index], CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(leadingChars[index], color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Text(method, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Coin packages
                Text("GÓI XU NẠP GIẢ LẬP", color = LightYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShopPackageCard(
                        title = "50K",
                        coinsValue = "50,000 Xu",
                        bonusText = "Bonus +10%",
                        priceText = "Nạp 50.000đ",
                        icon = Icons.Default.Paid,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("🎉 Tính năng đang phát triển!")
                            }
                        }
                    )
                    ShopPackageCard(
                        title = "100K",
                        coinsValue = "100,000 Xu",
                        bonusText = "",
                        priceText = "Nạp 100.000đ",
                        icon = Icons.Default.Savings,
                        modifier = Modifier.weight(1f),
                        onClick = { }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShopPackageCard(
                        title = "500K",
                        coinsValue = "500,000 Xu",
                        bonusText = "+20% HOT",
                        priceText = "Nạp 500.000đ",
                        icon = Icons.Default.Toll,
                        modifier = Modifier.weight(1f),
                        onClick = { }
                    )
                    ShopPackageCard(
                        title = "1M",
                        coinsValue = "1,000,000 Xu",
                        bonusText = "SIÊU CẤP",
                        priceText = "Nạp 1.000.000đ",
                        icon = Icons.Default.Diamond,
                        modifier = Modifier.weight(1f),
                        onClick = { }
                    )
                }

                // Disclaimer note
                Surface(
                    color = Color(0xFF1E1C0E),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF5B403D)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "", tint = Color(0xFFB71C1C))
                        Column {
                            Text("Lưu ý:", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Đây là cổng nạp giả lập để người chơi nâng số dư để tận hưởng ván cược Bầu Cua Online. Tiền đặt cược và nạp hoàn toàn là giả lập dạng ảo, không thể quy đổi sang tiền mặt thật dưới mọi hình thức.",
                                color = Color(0xFFE4BEB9),
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── SHOP PACKAGE CARD — copy từ source ───
@Composable
fun ShopPackageCard(
    title: String,
    coinsValue: String,
    bonusText: String,
    priceText: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GoldenAccent),
        color = Color(0xFF2B1814)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bonusText.isNotEmpty()) {
                Text(
                    text = bonusText,
                    color = Color(0xFF3C2F00),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(GoldenAccent, RoundedCornerShape(bottomStart = 8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .align(Alignment.TopEnd)
                )
            }
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "",
                    tint = GoldenAccent,
                    modifier = Modifier.size(40.dp)
                )
                Text(title, color = GoldenAccent, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text(coinsValue, color = Color(0xFFE4BEB9), fontSize = 11.sp)
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(CardRedGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(priceText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

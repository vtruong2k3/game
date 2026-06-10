package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.BetHistoryEntity
import com.example.data.MissionEntity
import com.example.data.UserEntity
import com.example.ui.components.*
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlin.random.Random

// --- 1. SPLASH SCREEN ---
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        // Smoothly load from 0% to 100% in 3 seconds
        val steps = 100
        for (i in 0..steps) {
            progress = i / 100f
            delay(25)
        }
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WoodBackgroundGradient)
    ) {
        // Decorative abstract sun rays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFB71C1C).copy(alpha = 0.2f), Color.Transparent),
                        radius = 800f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Logo Title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "BẦU CUA",
                    color = GoldenAccent,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                )
                Text(
                    text = "ONLINE",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 8.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, GoldenAccent, Color.Transparent)
                            )
                        )
                )
            }

            // Big 3D Shaking bowl drawing placeholder
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .border(4.dp, GoldenAccent.copy(alpha = 0.6f), CircleShape)
                    .background(Color(0xFF2B1814))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Overlapping dice representations
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MascotDrawing(index = 0, modifier = Modifier.size(52.dp))
                        MascotDrawing(index = 1, modifier = Modifier.size(52.dp))
                        MascotDrawing(index = 3, modifier = Modifier.size(52.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Giải Trí Dân Gian",
                        color = LightYellow,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Loading state and Progress bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = GoldenAccent
                    )
                    Text(
                        text = "ĐANG TẢI DỮ LIỆU... ${(progress * 100).toInt()}%",
                        color = GoldenAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF383526))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFB69200), GoldenAccent)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Disclaimer terms
                Surface(
                    color = Color(0xFF100E04).copy(alpha = 0.8f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF5B403D).copy(alpha = 0.4f)),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "info",
                            tint = Color(0xFFB71C1C),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Chỉ sử dụng xu ảo - Giải trí dân gian",
                            color = Color(0xFFE4BEB9),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}


// --- 2. LOGIN SCREEN ---
@Composable
fun LoginScreen(viewModel: GameViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WoodBackgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dice Circle Logo top
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(2.dp, GoldenAccent, CircleShape)
                    .background(Color(0xFF2D2A1B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Casino,
                    contentDescription = "Casino logo",
                    tint = Color(0xFFB71C1C),
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "BẦU CUA",
                color = GoldenAccent,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
            )
            Text(
                text = "ONLINE",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Login glassmorphic card panel
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GoldenAccent),
                color = Color(0xFF2B1814).copy(alpha = 0.95f),
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Đăng Nhập",
                        color = GoldenAccent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    // Username Input
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = { Text("Tên đăng nhập / Email", color = Color(0xFFAB8985)) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF5B403D)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldenAccent,
                            unfocusedBorderColor = Color(0xFF5B403D),
                            focusedContainerColor = Color(0xFF161407),
                            unfocusedContainerColor = Color(0xFF161407)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Password Input
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("Mật khẩu", color = Color(0xFFAB8985)) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF5B403D)) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldenAccent,
                            unfocusedBorderColor = Color(0xFF5B403D),
                            focusedContainerColor = Color(0xFF161407),
                            unfocusedContainerColor = Color(0xFF161407)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Login Action Button, red gradient 3D
                    Button(
                        onClick = {
                            // Automatically setup default credentials for high end UX
                            viewModel.setScreen("lobby")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(CardRedGradient)
                                .border(1.dp, GoldenAccent, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Đăng Nhập",
                                color = Color(0xFFFFF8E1),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Bottom helper links
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tạo tài khoản",
                            color = Color(0xFFE4BEB9),
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { viewModel.setScreen("register") }
                        )
                        Text(
                            text = "Quên mật khẩu?",
                            color = Color(0xFFE4BEB9),
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { /* noop */ }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "ỨNG DỤNG GIẢI TRÍ VỚI XU ẢO",
                color = Color(0xFF5B403D),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }
    }
}


// --- 3. REGISTER SCREEN ---
@Composable
fun RegisterScreen(viewModel: GameViewModel) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WoodBackgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Register glassmorphic card panel
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GoldenAccent),
                color = Color(0xFF2B1814).copy(alpha = 0.95f),
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Tạo Tài Khoản",
                        color = GoldenAccent,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tham gia Bầu Cua Online ngay",
                        color = Color(0xFFE4BEB9),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Username
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("TÊN ĐĂNG NHẬP", color = Color(0xFFAB8985), fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF5B403D)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldenAccent,
                            unfocusedBorderColor = Color(0xFF5B403D),
                            focusedContainerColor = Color(0xFF161407),
                            unfocusedContainerColor = Color(0xFF161407)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("EMAIL", color = Color(0xFFAB8985), fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF5B403D)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldenAccent,
                            unfocusedBorderColor = Color(0xFF5B403D),
                            focusedContainerColor = Color(0xFF161407),
                            unfocusedContainerColor = Color(0xFF161407)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("MẬT KHẨU", color = Color(0xFFAB8985), fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF5B403D)) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldenAccent,
                            unfocusedBorderColor = Color(0xFF5B403D),
                            focusedContainerColor = Color(0xFF161407),
                            unfocusedContainerColor = Color(0xFF161407)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Confirm Password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("XÁC NHẬN MẬT KHẨU", color = Color(0xFFAB8985), fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.LockClock, contentDescription = null, tint = Color(0xFF5B403D)) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldenAccent,
                            unfocusedBorderColor = Color(0xFF5B403D),
                            focusedContainerColor = Color(0xFF161407),
                            unfocusedContainerColor = Color(0xFF161407)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Register Action Button, red gradient 3D
                    Button(
                        onClick = { viewModel.setScreen("lobby") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(CardRedGradient)
                                .border(1.dp, GoldenAccent, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Đăng Ký",
                                color = Color(0xFFFFF8E1),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Switch back to Login
                    Text(
                        text = "Đã có tài khoản? Đăng Nhập",
                        color = Color(0xFFE4BEB9),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.setScreen("login") }
                            .padding(top = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Notice block
            Surface(
                color = Color(0xFF222012),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF5B403D).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 2.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFB71C1C), modifier = Modifier.size(16.dp))
                        Text("LƯU Ý", color = Color(0xFFFFB4AB), fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                    Text(
                        "App chỉ sử dụng xu ảo, không đổi thưởng.",
                        color = Color(0xFFE4BEB9),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}


// --- 4. LOBBY (SẢNH) SCREEN ---
@Composable
fun LobbyScreen(viewModel: GameViewModel, user: UserEntity?) {
    Scaffold(
        topBar = {
            TopBarHeader(
                user = user,
                title = "Sảnh Game",
                onSettingsClick = { viewModel.setScreen("settings") }
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "lobby",
                onTabSelected = { viewModel.setScreen(it) }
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
                // Player overview stats card bar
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
                            Text(user?.username ?: "Quốc Bảo", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }

                        // Gold coins balance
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
                                text = "${GameViewModel.formatNumber(user?.coins ?: 1250500L)} Xu",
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
                        .clickable { viewModel.setScreen("select_room") },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, GoldenAccent)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Crimson red luxury gradient
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFB71C1C), Color(0xFF7F0000), Color(0xFF100E04))
                                    )
                                )
                        )

                        // Ambient graphic circles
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
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Golden Play button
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

                // Bento Grid actions: Select Room, History, Leaderboard, Missions
                Text("CÁC CHỨC NĂNG CHÍNH", color = LightYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Column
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
                            onClick = { viewModel.setScreen("select_room") }
                        )

                        BentoCard(
                            title = "Xếp Hạng",
                            subtitle = "Tranh tài cao thấp",
                            icon = Icons.Default.EmojiEvents,
                            iconColor = GoldenAccent,
                            bgIconCircle = Color(0xFF383526),
                            onClick = { /* noop */ }
                        )
                    }

                    // Right Column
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
                            onClick = { viewModel.setScreen("history") }
                        )

                        BentoCard(
                            title = "Nhiệm vụ",
                            subtitle = "Nhận xu hàng ngày",
                            icon = Icons.Default.Assignment,
                            iconColor = Color.White,
                            bgIconCircle = Color(0xFF383526),
                            onClick = { viewModel.setScreen("missions") }
                        )
                    }
                }

                // Daily Reward Banner (Quà hàng ngày)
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
                            onClick = { viewModel.claimDailyReward() },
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


// --- 5. SELECT ROOM (CHỌN PHÒNG) SCREEN ---
@Composable
fun SelectRoomScreen(viewModel: GameViewModel, user: UserEntity?) {
    Scaffold(
        topBar = {
            TopBarHeader(
                user = user,
                title = "Chọn Phòng",
                onSettingsClick = { viewModel.setScreen("settings") }
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "lobby",
                onTabSelected = { viewModel.setScreen(it) }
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

                // Room 1: Phòng Thường
                RoomCard(
                    title = "Phòng Thường",
                    betRange = "Cược 100 - 5K",
                    onlineCount = 152,
                    slotMascotIndex = 0, // Gourd placeholder icon
                    isLocked = false,
                    onClick = {
                        viewModel.selectRoom("Phòng Thường")
                        viewModel.setScreen("gameroom")
                    }
                )

                // Room 2: Phòng Cao Thủ
                RoomCard(
                    title = "Phòng Cao Thủ",
                    betRange = "Cược 1K - 50K",
                    onlineCount = 45,
                    slotMascotIndex = 5, // Deer placeholder icon
                    isLocked = false,
                    onClick = {
                        viewModel.selectRoom("Phòng Cao Thủ")
                        viewModel.setScreen("gameroom")
                    }
                )

                // Room 3: Phòng VIP (Locked)
                RoomCard(
                    title = "Phòng VIP",
                    betRange = "Cược 10K - 1M",
                    onlineCount = 0,
                    slotMascotIndex = 1,
                    isLocked = true,
                    onClick = { /* locked */ }
                )
            }
        }
    }
}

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
                // Left mascot visual & Room titles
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
                            Text(betRange, color = if (isLocked) Color.Gray else LightYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Right lock / online stats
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


// --- 6. GAME ROOM (MAIN CASINO GAME TABLE) SCREEN ---
@Composable
fun GameRoomScreen(viewModel: GameViewModel, user: UserEntity?) {
    val activeRoom by viewModel.activeRoom.collectAsState()
    val timerSecs by viewModel.timerSecs.collectAsState()
    val isShaking by viewModel.isShaking.collectAsState()
    val rolledDice by viewModel.rolledDice.collectAsState()
    val currentBets by viewModel.currentBets.collectAsState()
    val selectedChip by viewModel.selectedChip.collectAsState()

    // Shake wiggling modifier for deep tactile experience
    var shakeWobbleOffset by remember { mutableStateOf(0.dp) }
    LaunchedEffect(isShaking) {
        if (isShaking) {
            while (true) {
                shakeWobbleOffset = Random.nextInt(-10, 10).dp
                delay(30)
            }
        } else {
            shakeWobbleOffset = 0.dp
        }
    }

    Scaffold(
        topBar = {
            Surface(
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, Color(0xFF5B403D)),
                color = Color(0xFF161407),
                modifier = Modifier.fillMaxWidth().statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Back button
                    IconButton(onClick = { viewModel.setScreen("lobby") }) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Quay lại Sảnh", tint = GoldenAccent)
                    }

                    // Room & Timer info
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(activeRoom, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
                                text = "${timerSecs}s",
                                color = if (timerSecs <= 5) Color.Red else GoldenAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Wallet indicator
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
                            text = GameViewModel.formatNumber(user?.coins ?: 1250500L),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        bottomBar = {
            // High fidelity gold/metallic control action board holds chips and buttons
            Surface(
                color = Color(0xFF1E1C0E),
                border = BorderStroke(1.dp, Color(0xFF5B403D)),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth().navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Chip Selector Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val chipValues = listOf(100L, 500L, 1000L, 5000L, 10000L, 50000L)
                        val chipLabels = listOf("100", "500", "1K", "5K", "10K", "50K")
                        val chipColors = listOf(
                            Color(0xFF616161), // Grey
                            Color(0xFF2E7D32), // Green
                            Color(0xFFC62828), // Red
                            Color(0xFF6A1B9A), // Purple
                            Color(0xFFEF6C00), // Orange
                            Color(0xFF1565C0)  // Blue
                        )

                        chipValues.forEachIndexed { idx, valAmount ->
                            val isSelected = selectedChip == valAmount
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 52.dp else 44.dp)
                                    .clip(CircleShape)
                                    .background(chipColors[idx])
                                    .border(2.dp, GoldenAccent, CircleShape)
                                    .clickable { viewModel.selectChip(valAmount) },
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

                    // Action buttons "XÓA CƯỢC" and "ĐẶT CƯỢC"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Clear bets button
                        Button(
                            onClick = { viewModel.clearBets() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222012)),
                            border = BorderStroke(1.dp, Color(0xFFffb4ab)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "", tint = Color(0xFFffb4ab), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("XÓA CƯỢC", color = Color(0xFFffb4ab), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        // Shake roll and place bet button
                        Button(
                            onClick = { viewModel.shakeAndPlaceBet() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(2f)
                                .height(50.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CardRedGradient)
                                    .border(1.dp, GoldenAccent, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Casino, contentDescription = "", tint = Color.White)
                                    Text(
                                        text = "ĐẶT CƯỢC",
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
                // Status Badge "ĐANG NHẬN CƯỢC" or "ĐANG LẮC..."
                val statusText = if (isShaking) "ĐANG LẮC BÁT ĐĨA..." else "ĐANG NHẬN CƯỢC"
                val containerColor = if (isShaking) Color(0xFFB71C1C) else Color(0xFFB69200)
                Surface(
                    color = containerColor,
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

                // Shaked plate bowl container containing 3 output cells
                Surface(
                    color = Color(0xFF383526),
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(4.dp, Color(0xFF2B1814)),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(130.dp)
                        .offset(y = shakeWobbleOffset), // tactile wiggling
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
                            // Render 3 dice outputs
                            for (i in 0 until 3) {
                                val rolledIndex = rolledDice?.getOrNull(i)
                                Surface(
                                    color = Color(0xFF100E04),
                                    border = BorderStroke(1.dp, GoldenAccent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    if (rolledIndex != null) {
                                        MascotDrawing(rolledIndex, modifier = Modifier.fillMaxSize())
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

                // High fidelity Bau Cua Bet Slot Table (6 cards grid layout!)
                Text("BẢNG CƯỢC", color = GoldenAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Row 1: Gourd (0), Crab (1), Shrimp (2)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BetSlotItem(
                                symbolIndex = 0,
                                label = "Bầu",
                                betAmount = currentBets[0] ?: 0L,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.placeBetOnSlot(0) }
                            )
                            BetSlotItem(
                                symbolIndex = 1,
                                label = "Cua",
                                betAmount = currentBets[1] ?: 0L,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.placeBetOnSlot(1) }
                            )
                            BetSlotItem(
                                symbolIndex = 2,
                                label = "Tôm",
                                betAmount = currentBets[2] ?: 0L,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.placeBetOnSlot(2) }
                            )
                        }

                        // Row 2: Fish (3), Rooster (4), Deer (5)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BetSlotItem(
                                symbolIndex = 3,
                                label = "Cá",
                                betAmount = currentBets[3] ?: 0L,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.placeBetOnSlot(3) }
                            )
                            BetSlotItem(
                                symbolIndex = 4,
                                label = "Gà",
                                betAmount = currentBets[4] ?: 0L,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.placeBetOnSlot(4) }
                            )
                            BetSlotItem(
                                symbolIndex = 5,
                                label = "Nai",
                                betAmount = currentBets[5] ?: 0L,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.placeBetOnSlot(5) }
                            )
                        }
                    }
                }
            }
        }
    }
}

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
            // Label tag top left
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

            // Mascot emblem inside
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .align(Alignment.Center)
            ) {
                MascotDrawing(symbolIndex, modifier = Modifier.fillMaxSize())
            }

            // Bottom user details placed bets
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
            ) {
                if (betAmount > 0) {
                    Text(
                        text = GameViewModel.formatNumber(betAmount),
                        color = OnGold,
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


// --- 7. LỊCH SỬ CƯỢC SCREEN ---
@Composable
fun HistoryScreen(viewModel: GameViewModel, user: UserEntity?, historyList: List<BetHistoryEntity>) {
    var selectedFilter by remember { mutableStateOf("Tất cả") } // "Tất cả", "Thắng", "Thua"

    val filteredList = remember(historyList, selectedFilter) {
        when (selectedFilter) {
            "Thắng" -> historyList.filter { it.rewardAmount > 0 }
            "Thua" -> historyList.filter { it.rewardAmount < 0 }
            else -> historyList
        }
    }

    val totalProfitToday = remember(historyList) {
        historyList.sumOf { it.rewardAmount }
    }

    Scaffold(
        topBar = {
            TopBarHeader(
                user = user,
                title = "Lịch Sử",
                onSettingsClick = { viewModel.setScreen("settings") }
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "history",
                onTabSelected = { viewModel.setScreen(it) }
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
                // Summary profit table banner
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

                        val sign = if (totalProfitToday >= 0) "+" else ""
                        val color = if (totalProfitToday >= 0) GoldenAccent else Color(0xFFffb4ab)
                        Text(
                            text = "$sign${GameViewModel.formatNumber(totalProfitToday)} Xu",
                            color = color,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Filter tabs: Tất cả, Thắng, Thua
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Tất cả", "Thắng", "Thua").forEach { filter ->
                        val isActive = selectedFilter == filter
                        val containerBg = if (isActive) Color(0xFFB71C1C) else Color(0xFF222012)
                        val borderStroke = if (isActive) BorderStroke(1.dp, GoldenAccent) else BorderStroke(1.dp, Color(0xFF5B403D))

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

                // List of logs
                if (filteredList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Không có lịch sử cược nào phù hợp.",
                            color = Color(0xFFAB8985),
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredList) { log ->
                            HistoryItemRow(log)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryItemRow(log: BetHistoryEntity) {
    // Determine output mascot indices from comma-separated string
    val diceIndices = remember(log.rolledDice) {
        log.rolledDice.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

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
            // Left Room status / ID details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = log.bettedOn,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Phòng: ${log.roomName}",
                        color = Color(0xFFE4BEB9),
                        fontSize = 11.sp
                    )
                }
            }

            // Center: Rolled dices representations
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                diceIndices.forEach { d ->
                    Box(modifier = Modifier.size(24.dp)) {
                        MascotDrawing(d, modifier = Modifier.fillMaxSize())
                    }
                }
            }

            // Right amount profit/lost text
            Column(horizontalAlignment = Alignment.End) {
                val isWin = log.rewardAmount > 0
                val sign = if (isWin) "+" else ""
                val rewardColor = if (isWin) GoldenAccent else Color(0xFFFFB4AB)
                Text(
                    text = "$sign${GameViewModel.formatNumber(log.rewardAmount)}",
                    color = rewardColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Cược: ${GameViewModel.formatNumber(log.betAmount)}",
                    color = Color(0xFFAB8985),
                    fontSize = 10.sp
                )
            }
        }
    }
}


// --- 8. DAILY & WEEKLY MISSIONS SCREEN ---
@Composable
fun MissionsScreen(viewModel: GameViewModel, user: UserEntity?, missions: List<MissionEntity>) {
    var activeTab by remember { mutableStateOf("Daily") } // "Daily" or "Weekly"

    Scaffold(
        topBar = {
            TopBarHeader(
                user = user,
                title = "Nhiệm Vụ",
                onSettingsClick = { viewModel.setScreen("settings") }
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "missions",
                onTabSelected = { viewModel.setScreen(it) }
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
                // Tab select header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("Daily", "Weekly").forEach { tab ->
                        val isActive = activeTab == tab
                        val bg = if (isActive) Color(0xFF222012) else Color.Transparent
                        val textAndBorder = if (isActive) GoldenAccent else Color(0xFFE4BEB9)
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
                                color = textAndBorder,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Scrollable items
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val filteredMissions = missions.filter {
                        if (activeTab == "Daily") !it.isWeekly else it.isWeekly
                    }

                    if (filteredMissions.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(top = 100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Không có nhiệm vụ nào.", color = Color(0xFFAB8985))
                            }
                        }
                    } else {
                        items(filteredMissions) { mission ->
                            MissionItemCard(mission, onClaimReward = { viewModel.claimMissionReward(mission.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MissionItemCard(mission: MissionEntity, onClaimReward: () -> Unit) {
    val progressPercent = (mission.progress.toFloat() / mission.target.toFloat()).coerceIn(0f, 1f)
    val isCompleted = mission.progress >= mission.target

    Surface(
        color = Color(0xFF2B1814).copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isCompleted && !mission.isClaimed) GoldenAccent else Color(0xFF5B403D)),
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
                    // Military Tech cup emblem visual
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

            // Progress bar and info row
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
                    Text(
                        text = progressText,
                        color = GoldenAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Progress Bar lines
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
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFB69200), GoldenAccent)
                                )
                            )
                    )
                }
            }

            // Claim Reward Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (mission.isClaimed) {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFF161407))
                    ) {
                        Text("Đã nhận", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (isCompleted) {
                    Button(
                        onClick = onClaimReward,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenAccent)
                    ) {
                        Text("Nhận", color = OnGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFF1E1C0E))
                    ) {
                        Text("Chưa hoàn thành", color = Color(0xFFAB8985), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}


// --- 9. CONFIG SETTINGS (CÀI ĐẶT) SCREEN ---
@Composable
fun SettingsScreen(viewModel: GameViewModel, user: UserEntity?) {
    Scaffold(
        topBar = {
            TopBarHeader(
                user = user,
                title = "Cài Đặt",
                onSettingsClick = { /* already here */ }
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "settings",
                onTabSelected = { viewModel.setScreen(it) }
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
                // Profile header banner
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
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, GoldenAccent, CircleShape)
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(
                                    model = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?q=80&w=200"
                                ),
                                contentDescription = "",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column {
                            Text(user?.username ?: "Nguyễn Văn A", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = "", tint = GoldenAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${GameViewModel.formatNumber(user?.coins ?: 1250000L)} VND",
                                    color = GoldenAccent,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Preferences settings checklist card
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

                        // Sound Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "", tint = Color.White)
                                Text("Âm thanh", color = Color.White, fontSize = 16.sp)
                            }
                            Switch(
                                checked = user?.soundEnabled ?: true,
                                onCheckedChange = { viewModel.togglePreference("sound") },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = GoldenAccent,
                                    checkedTrackColor = Color(0xFFB71C1C)
                                )
                            )
                        }

                        // Vibration Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Vibration, contentDescription = "", tint = Color.White)
                                Text("Rung", color = Color.White, fontSize = 16.sp)
                            }
                            Switch(
                                checked = user?.vibrationEnabled ?: true,
                                onCheckedChange = { viewModel.togglePreference("vibration") },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = GoldenAccent,
                                    checkedTrackColor = Color(0xFFB71C1C)
                                )
                            )
                        }

                        // Notification Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "", tint = Color.White)
                                Text("Thông báo", color = Color.White, fontSize = 16.sp)
                            }
                            Switch(
                                checked = user?.notificationsEnabled ?: false,
                                onCheckedChange = { viewModel.togglePreference("notifications") },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = GoldenAccent,
                                    checkedTrackColor = Color(0xFFB71C1C)
                                )
                            )
                        }
                    }
                }

                // Info card lists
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

                // Logout Button
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.setScreen("login") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, Color(0xFFB71C1C)),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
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

@Composable
fun InfoRowItem(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* noop */ }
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


// --- 10. SHOP (NẠP XU) SCREEN ---
@Composable
fun ShopScreen(viewModel: GameViewModel, user: UserEntity?) {
    Scaffold(
        topBar = {
            TopBarHeader(
                user = user,
                title = "Cửa Hàng",
                onSettingsClick = { viewModel.setScreen("settings") }
            )
        },
        bottomBar = {
            MainMenuBottomBar(
                activeTab = "shop",
                onTabSelected = { viewModel.setScreen(it) }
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
                                text = "${GameViewModel.formatNumber(user?.coins ?: 1250000L)}",
                                color = GoldenAccent,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Payment selector methods
                Text("PHƯƠNG THỨC THANH TOÁN", color = LightYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val methods = listOf("Momo", "ZaloPay", "Banking", "Thẻ Cào")
                    val leadingChars = listOf("M", "Z", "B", "T")
                    val bgs = listOf(Color(0xFFE91E63), Color(0xFF2196F3), Color(0xFF383526), Color(0xFF383526))

                    methods.forEachIndexed { index, method ->
                        val isActive = index == 0 // highlight Momo by default
                        val border = if (isActive) BorderStroke(1.dp, GoldenAccent) else BorderStroke(1.dp, Color(0xFF5B403D))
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

                // Packages grid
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
                        onClick = { viewModel.buyCoinPackage(50000, "50.000đ") }
                    )

                    ShopPackageCard(
                        title = "100K",
                        coinsValue = "100,000 Xu",
                        bonusText = "",
                        priceText = "Nạp 100.000đ",
                        icon = Icons.Default.Savings,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.buyCoinPackage(100000, "100.000đ") }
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
                        onClick = { viewModel.buyCoinPackage(500000, "500.000đ") }
                    )

                    ShopPackageCard(
                        title = "1M",
                        coinsValue = "1,000,000 Xu",
                        bonusText = "SIÊU CẤP",
                        priceText = "Nạp 1.000.000đ",
                        icon = Icons.Default.Diamond,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.buyCoinPackage(1000000, "1.000.000đ") }
                    )
                }

                // Shop disclaimer note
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
                    color = OnGold,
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

                // 3D design red gradient action play price tag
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

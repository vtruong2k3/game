package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.UserEntity
import com.example.viewmodel.GameViewModel

// Colors following the Heritage Casino theme
val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B1814), Color(0xFF161407))
)

val CardRedGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFB71C1C), Color(0xFF7F0000))
)

val GoldenAccent = Color(0xFFEBC23E)
val LightYellow = Color(0xFFFFE087)
val OnGold = Color(0xFF3C2F00)

@Composable
fun TopBarHeader(
    user: UserEntity?,
    title: String,
    onSettingsClick: () -> Unit,
    onLogoClick: () -> Unit = {}
) {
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
            // Profile Avatar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clickable { onLogoClick() }
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2E2A1B))
                        .background(Brush.radialGradient(listOf(Color(0xFFFFE087), Color(0xFFEBC23E))))
                        .padding(2.dp)
                        .clip(CircleShape)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(
                            model = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?q=80&w=200"
                        ),
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Title "BẦU CUA ONLINE"
            Text(
                text = title.uppercase(),
                color = GoldenAccent,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge
            )

            // Settings Button
            IconButton(
                onClick = onSettingsClick,
                colors = IconButtonDefaults.iconButtonColors(contentColor = GoldenAccent)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Cài đặt",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
fun MainMenuBottomBar(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF1E1C0E),
        tonalElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        border = BorderStroke(1.dp, Color(0xFF5B403D)),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTabItem(
                label = "Sảnh",
                icon = Icons.Default.Home,
                isActive = activeTab == "lobby" || activeTab == "select_room",
                onClick = { onTabSelected("lobby") }
            )
            BottomTabItem(
                label = "Lịch Sử",
                icon = Icons.Default.History,
                isActive = activeTab == "history",
                onClick = { onTabSelected("history") }
            )
            BottomTabItem(
                label = "Nhiệm Vụ",
                icon = Icons.Default.Assignment,
                isActive = activeTab == "missions",
                onClick = { onTabSelected("missions") }
            )
            BottomTabItem(
                label = "Nạp Tiền",
                icon = Icons.Default.AddCircle,
                isActive = activeTab == "shop",
                onClick = { onTabSelected("shop") }
            )
        }
    }
}

@Composable
private fun RowScope.BottomTabItem(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val contentColor = if (isActive) OnGold else Color(0xFFE4BEB9)
    val containerBg = if (isActive) GoldenAccent else Color.Transparent

    Box(
        modifier = Modifier
            .weight(1f)
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerBg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = contentColor,
                fontSize = 11.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

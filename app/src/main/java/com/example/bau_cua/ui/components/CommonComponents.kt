package com.example.bau_cua.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bau_cua.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// TOP BAR
// ═══════════════════════════════════════════════════════════════

/**
 * Premium casino-style top app bar with optional back button, title, and trailing content.
 */
@Composable
fun CasinoTopBar(
    title: String,
    subtitle: String? = null,
    showBack: Boolean = false,
    onBackClick: () -> Unit = {},
    trailingContent: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(premiumHeaderGradient)
            .padding(top = 50.dp, bottom = 14.dp, start = 4.dp, end = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (showBack) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = GoldPrimary
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            trailingContent?.invoke()
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// BALANCE CHIP
// ═══════════════════════════════════════════════════════════════

/** Animated gold balance chip — scale-pops when value changes */
@Composable
fun BalanceChip(
    balance: Long,
    modifier: Modifier = Modifier
) {
    var prevBalance by remember { mutableLongStateOf(balance) }
    var pop by remember { mutableStateOf(false) }

    LaunchedEffect(balance) {
        if (balance != prevBalance) {
            pop = true
            prevBalance = balance
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (pop) 1.15f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "balancePop",
        finishedListener = { pop = false }
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(50))
            .background(GoldPrimary.copy(alpha = 0.12f))
            .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = "🪙 %,d".format(balance),
            style = MaterialTheme.typography.labelLarge,
            color = GoldPrimary
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// GOLD PRIMARY BUTTON
// ═══════════════════════════════════════════════════════════════

/**
 * Reusable primary CTA button with gold gradient, shadow glow and loading state.
 */
@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 56.dp
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "btnScale",
        finishedListener = { pressed = false }
    )

    Box(
        modifier = modifier
            .height(height)
            .scale(scale)
            .clip(ShapeXLarge)
            .background(
                if (enabled && !isLoading) goldGradient
                else Brush.linearGradient(listOf(GoldMuted, GoldDark))
            )
            .clickable(enabled = enabled && !isLoading) {
                pressed = true
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = CasinoDeepNavy,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                ),
                color = CasinoDeepNavy
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// GLASS CARD
// ═══════════════════════════════════════════════════════════════

/** Glassmorphism card with consistent border and padding */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = ShapeXLarge,
    borderColor: Color = CasinoCardBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(shape)
            .background(glassCardGradient)
            .background(Surface3.copy(alpha = 0.7f))
            .border(1.dp, borderColor, shape)
            .padding(24.dp),
        content = content
    )
}

// ═══════════════════════════════════════════════════════════════
// SHIMMER EFFECT
// ═══════════════════════════════════════════════════════════════

/** Skeleton/shimmer placeholder for loading states */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = ShapeMedium
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shimmerX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Surface2,
                        Surface4,
                        Surface2
                    ),
                    start = Offset(shimmerX, 0f),
                    end = Offset(shimmerX + 600f, 0f)
                )
            )
    )
}

// ═══════════════════════════════════════════════════════════════
// PULSING ONLINE DOT
// ═══════════════════════════════════════════════════════════════

@Composable
fun PulsingDot(
    color: Color = EmeraldGreen,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

// ═══════════════════════════════════════════════════════════════
// STATUS BADGE
// ═══════════════════════════════════════════════════════════════

enum class StatusType { ONLINE, PLAYING, OFFLINE }

@Composable
fun StatusBadge(status: StatusType, modifier: Modifier = Modifier) {
    val (label, color) = when (status) {
        StatusType.ONLINE  -> "● Trực tuyến" to EmeraldGreen
        StatusType.PLAYING -> "▶ Đang chơi"  to GoldPrimary
        StatusType.OFFLINE -> "○ Ngoại tuyến" to TextDim
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// EMPTY STATE
// ═══════════════════════════════════════════════════════════════

@Composable
fun EmptyStateView(
    emoji: String = "😕",
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = emoji, fontSize = 56.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(24.dp))
            GoldButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier.width(160.dp),
                height = 44.dp
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// SECTION HEADER
// ═══════════════════════════════════════════════════════════════

@Composable
fun SectionHeader(
    title: String,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(goldGradient)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
        }
        if (trailingText != null) {
            TextButton(onClick = { onTrailingClick?.invoke() }) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldPrimary
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// TOP BAR HEADER — copy từ source bầu-cua-online/CommonUI.kt
// ═══════════════════════════════════════════════════════════════
@Composable
fun TopBarHeader(
    username: String,
    title: String,
    onSettingsClick: () -> Unit,
    onLogoClick: () -> Unit = {}
) {
    Surface(
        tonalElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF5B403D)),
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
            // Avatar chữ cái đầu (thay ảnh Coil)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clickable { onLogoClick() }
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFFFFE087), Color(0xFFEBC23E)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = username.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        color = Color(0xFF3C2F00),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Tiêu đề
            Text(
                text = title.uppercase(),
                color = Color(0xFFEBC23E),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )

            // Settings button
            IconButton(
                onClick = onSettingsClick,
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFFEBC23E))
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

// ═══════════════════════════════════════════════════════════════
// MAIN MENU BOTTOM BAR — copy từ source bầu-cua-online/CommonUI.kt
// ═══════════════════════════════════════════════════════════════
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
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF5B403D)),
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
    val contentColor = if (isActive) Color(0xFF3C2F00) else Color(0xFFE4BEB9)
    val containerBg  = if (isActive) Color(0xFFEBC23E) else Color.Transparent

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

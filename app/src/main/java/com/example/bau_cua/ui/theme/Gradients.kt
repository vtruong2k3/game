package com.example.bau_cua.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════════
// BACKGROUND GRADIENTS
// ═══════════════════════════════════════════════

/** Main app background — deep OLED black to dark navy */
val casinoBackgroundGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF080C14),
        Color(0xFF0D1117),
        Color(0xFF161B2E)
    )
)

/** Radial glow for auth screens (Login/Register/Splash) */
val casinoRadialGradient = Brush.radialGradient(
    colors = listOf(
        Color(0xFF1A2040),
        Color(0xFF080C14)
    ),
    radius = 1400f
)

/** Premium diagonal background for header sections */
val premiumHeaderGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF1A2040),
        Color(0xFF0D1117)
    ),
    start = Offset(0f, 0f),
    end = Offset(400f, 200f)
)

/** Game table green-to-dark for betting board area */
val tableGreenGradient = Brush.radialGradient(
    colors = listOf(
        Color(0xFF0D2818),
        Color(0xFF071510)
    ),
    radius = 900f
)

// ═══════════════════════════════════════════════
// GOLD / ACCENT GRADIENTS
// ═══════════════════════════════════════════════

/** Shiny gold gradient for primary buttons & CTAs */
val goldGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFED47),
        Color(0xFFFFD700),
        Color(0xFFC8960A)
    )
)

/** Horizontal gold shimmer (for text, borders, animated sweep) */
val goldShimmerGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF8B6914),
        Color(0xFFFFD700),
        Color(0xFFFFED47),
        Color(0xFFFFD700),
        Color(0xFF8B6914)
    )
)

/** Softer gold for secondary actions */
val goldSoftGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFD700).copy(alpha = 0.85f),
        Color(0xFFB8860B).copy(alpha = 0.85f)
    )
)

/** Neon gold glow (for win highlight borders) */
val neonGoldGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFE066),
        Color(0xFFFFD700),
        Color(0xFFFFE066)
    )
)

// ═══════════════════════════════════════════════
// CARD / SURFACE GRADIENTS
// ═══════════════════════════════════════════════

/** Glassmorphism card — translucent surface */
val glassCardGradient = Brush.linearGradient(
    colors = listOf(
        Color(0x35FFFFFF),
        Color(0x08FFFFFF)
    ),
    start = Offset(0f, 0f),
    end = Offset(400f, 400f)
)

/** Premium wallet/profile card */
val walletCardGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF1A2040),
        Color(0xFF0D1117)
    ),
    start = Offset(0f, 0f),
    end = Offset(600f, 300f)
)

/** Bet cell selected — gold tinted surface */
val betCellSelectedGradient = Brush.linearGradient(
    colors = listOf(
        Color(0x2AFFD700),
        Color(0x10FFD700)
    )
)

/** Room card elevated surface */
val roomCardGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF1E2438),
        Color(0xFF161B2E)
    )
)

// ═══════════════════════════════════════════════
// STATUS GRADIENTS
// ═══════════════════════════════════════════════

/** Green gradient for success / win state */
val successGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF00C853),
        Color(0xFF00953E)
    )
)

/** Neon green (electric win glow) */
val winnerGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF00FF88),
        Color(0xFF00C853),
        Color(0xFF00FF88)
    )
)

/** Red gradient for danger / loss state */
val dangerGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFD50000),
        Color(0xFF9B0000)
    )
)

/** Orange/amber for warning state (timer running low) */
val warningGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFF6D00),
        Color(0xFFE65100)
    )
)

// ═══════════════════════════════════════════════
// TIER BADGE GRADIENTS
// ═══════════════════════════════════════════════

val bronzeGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFCD7F32), Color(0xFF8B5A1A))
)
val silverGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFE8E8E8), Color(0xFFA0A0A0))
)
val platinumGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF00E5FF), Color(0xFF0091EA))
)

// ═══════════════════════════════════════════════
// HERITAGE CASINO GRADIENTS (từ bầu-cua-online)
// ═══════════════════════════════════════════════

/** Nền gỗ nâu đỏ đặc trưng Heritage Casino */
val WoodBackgroundGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF2D0F0A),
        Color(0xFF1A0A07),
        Color(0xFF120C03)
    )
)

/** Gradient đỏ đậm dùng cho card phòng / nút chơi */
val CardRedGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFB71C1C),
        Color(0xFF7F0000),
        Color(0xFF100E04)
    )
)

/** Card nền tối Heritage - dùng cho chip/slot cược */
val HeritageDarkCardGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF222012), Color(0xFF100E04))
)

/** Bet slot active (có đặt cược) */
val BetSlotActiveGradient = Brush.radialGradient(
    colors = listOf(Color(0xFF3A1D1A), Color(0xFF2B1814))
)


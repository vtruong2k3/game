package com.example.bau_cua.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CasinoColorScheme = darkColorScheme(
    primary          = GoldPrimary,
    onPrimary        = CasinoDeepNavy,
    primaryContainer = GoldDark,
    onPrimaryContainer = TextPrimary,
    secondary        = EmeraldGreen,
    onSecondary      = CasinoDeepNavy,
    secondaryContainer = EmeraldDark.copy(alpha = 0.3f),
    onSecondaryContainer = EmeraldLight,
    tertiary         = CrimsonRed,
    onTertiary       = TextPrimary,
    tertiaryContainer = CrimsonDark.copy(alpha = 0.3f),
    onTertiaryContainer = CrimsonLight,
    background       = CasinoDeepNavy,
    onBackground     = TextPrimary,
    surface          = Surface3,
    onSurface        = TextPrimary,
    surfaceVariant   = Surface2,
    onSurfaceVariant = TextSecondary,
    outline          = CasinoCardBorder,
    outlineVariant   = CasinoCardBorder.copy(alpha = 0.5f),
    error            = CrimsonRed,
    onError          = TextPrimary,
    errorContainer   = CrimsonDark.copy(alpha = 0.2f),
    onErrorContainer = CrimsonLight,
    scrim            = Color.Black.copy(alpha = 0.6f)
)

private val CasinoShapes = Shapes(
    extraSmall = ShapeXSmall,
    small      = ShapeSmall,
    medium     = ShapeMedium,
    large      = ShapeLarge,
    extraLarge = ShapeXLarge
)

@Composable
fun BauCuaTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Full edge-to-edge: draw behind status bar & navigation bar
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = CasinoColorScheme,
        typography  = Typography,
        shapes      = CasinoShapes,
        content     = content
    )
}
package com.example.bau_cua.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.example.bau_cua.ui.auth.*
import com.example.bau_cua.ui.game.GameScreen
import com.example.bau_cua.ui.history.HistoryScreen
import com.example.bau_cua.ui.home.*
import com.example.bau_cua.ui.missions.MissionsScreen
import com.example.bau_cua.ui.profile.ProfileScreen
import com.example.bau_cua.ui.rooms.RoomListScreen
import com.example.bau_cua.ui.shop.ShopScreen
import com.example.bau_cua.ui.splash.SplashScreen
import com.example.bau_cua.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// ROUTES
// ═══════════════════════════════════════════════════════════════

sealed class Screen(val route: String) {
    object Splash   : Screen("splash")
    object Login    : Screen("login")
    object Register : Screen("register")
    object Home     : Screen("home")
    object History  : Screen("history")
    object Profile  : Screen("profile")
    object Missions : Screen("missions")
    object Shop     : Screen("shop")
    object RoomList : Screen("rooms")
    object Game     : Screen("game/{roomId}") {
        fun createRoute(roomId: String) = "game/$roomId"
    }
}

// ═══════════════════════════════════════════════════════════════
// ROOT NAV GRAPH
// ═══════════════════════════════════════════════════════════════

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition  = { fadeIn(tween(280)) + slideInHorizontally(tween(280)) { it / 8 } },
        exitTransition   = { fadeOut(tween(200)) },
        popEnterTransition  = { fadeIn(tween(280)) + slideInHorizontally(tween(280)) { -it / 8 } },
        popExitTransition   = { fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 8 } }
    ) {
        // ─── Splash ───
        composable(Screen.Splash.route) {
            SplashScreen(
                onFinished = {
                    // Sẽ kiểm tra session → Home hay Login qua AuthViewModel ở đây
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // ─── Login ───
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // ─── Register ───
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // ─── Home ───
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToRoomList = { navController.navigate(Screen.RoomList.route) },
                onNavigateToHistory  = {
                    navController.navigate(Screen.History.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToMissions = {
                    navController.navigate(Screen.Missions.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToShop    = {
                    navController.navigate(Screen.Shop.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                }
            )
        }

        // ─── History ───
        composable(Screen.History.route) {
            HistoryScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToMissions = {
                    navController.navigate(Screen.Missions.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToShop    = {
                    navController.navigate(Screen.Shop.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                }
            )
        }

        // ─── Missions ───
        composable(Screen.Missions.route) {
            MissionsScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToShop = {
                    navController.navigate(Screen.Shop.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                }
            )
        }

        // ─── Shop ───
        composable(Screen.Shop.route) {
            ShopScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToMissions = {
                    navController.navigate(Screen.Missions.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                }
            )
        }

        // ─── Profile ───
        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToMissions = {
                    navController.navigate(Screen.Missions.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToShop = {
                    navController.navigate(Screen.Shop.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ─── Room List ───
        composable(Screen.RoomList.route) {
            RoomListScreen(
                onSelectRoom = { roomId ->
                    navController.navigate(Screen.Game.createRoute(roomId))
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route); launchSingleTop = true
                    }
                },
                onNavigateToHistory  = { navController.navigate(Screen.History.route)  },
                onNavigateToMissions = { navController.navigate(Screen.Missions.route) },
                onNavigateToShop     = { navController.navigate(Screen.Shop.route)     },
                onNavigateToProfile  = { navController.navigate(Screen.Profile.route)  }
            )
        }

        // ─── Game ───
        composable(
            route = Screen.Game.route,
            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
        ) {
            GameScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}

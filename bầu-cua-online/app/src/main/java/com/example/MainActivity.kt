package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                val gameViewModel: GameViewModel = viewModel()
                val currentScreen by gameViewModel.currentScreen.collectAsState()
                val userState by gameViewModel.userState.collectAsState()
                val historyList by gameViewModel.historyState.collectAsState()
                val missionsList by gameViewModel.missionsState.collectAsState()
                val gameMessage by gameViewModel.gameMessage.collectAsState()

                val context = LocalContext.current
                val snackbarHostState = remember { SnackbarHostState() }

                // Collect and show screen-resolution Toast alerts/messages smoothly
                LaunchedEffect(gameMessage) {
                    gameMessage?.let { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        snackbarHostState.showSnackbar(msg)
                        gameViewModel.clearGameMessage()
                    }
                }

                // Handle system back navigation ergonomics
                BackHandler(enabled = currentScreen != "lobby" && currentScreen != "login" && currentScreen != "splash") {
                    when (currentScreen) {
                        "register" -> gameViewModel.setScreen("login")
                        "select_room" -> gameViewModel.setScreen("lobby")
                        "gameroom" -> gameViewModel.setScreen("select_room")
                        "history", "missions", "settings", "shop" -> gameViewModel.setScreen("lobby")
                    }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (currentScreen) {
                            "splash" -> SplashScreen(onFinished = { gameViewModel.setScreen("lobby") })
                            "login" -> LoginScreen(viewModel = gameViewModel)
                            "register" -> RegisterScreen(viewModel = gameViewModel)
                            "lobby" -> LobbyScreen(viewModel = gameViewModel, user = userState)
                            "select_room" -> SelectRoomScreen(viewModel = gameViewModel, user = userState)
                            "gameroom" -> GameRoomScreen(viewModel = gameViewModel, user = userState)
                            "history" -> HistoryScreen(viewModel = gameViewModel, user = userState, historyList = historyList)
                            "missions" -> MissionsScreen(viewModel = gameViewModel, user = userState, missions = missionsList)
                            "settings" -> SettingsScreen(viewModel = gameViewModel, user = userState)
                            "shop" -> ShopScreen(viewModel = gameViewModel, user = userState)
                        }
                    }
                }
            }
        }
    }
}

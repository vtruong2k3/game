package com.example.bau_cua.ui.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bau_cua.core.data.GameRepository
import com.example.bau_cua.core.data.WalletRepository
import com.example.bau_cua.core.network.socket.SocketManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

data class GameState(
    val roomId: String = "",
    val status: String = "WAITING", // WAITING, BETTING, LOCKED, ROLLING, RESULT
    val countdown: Int = 0,
    val totalBets: Map<String, Int> = emptyMap(),
    val myBets: Map<String, Int> = emptyMap(),
    val myBalance: Int = 0,
    val resultDice: List<String> = emptyList(),
    val winnings: Int = 0,
    val showResult: Boolean = false
)

@HiltViewModel
class GameViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val gameRepository: GameRepository,
    private val walletRepository: WalletRepository,
    private val socketManager: SocketManager
) : ViewModel() {

    private val roomId: String = savedStateHandle.get<String>("roomId") ?: ""

    private val _state = MutableStateFlow(GameState(roomId = roomId))
    val state: StateFlow<GameState> = _state.asStateFlow()

    init {
        gameRepository.joinRoom(roomId)
        fetchBalance()
        setupSocketListeners()
    }

    private fun fetchBalance() {
        viewModelScope.launch {
            try {
                val res = walletRepository.getBalance()
                _state.value = _state.value.copy(myBalance = res.balance)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun setupSocketListeners() {
        socketManager.onRoomJoined { data ->
            val currentRound = data.optJSONObject("currentRound")
            val state = currentRound?.optString("state", "WAITING") ?: "WAITING"
            val countdown = data.optInt("countdown", 0) / 1000
            _state.value = _state.value.copy(status = state, countdown = countdown)
        }

        socketManager.onRoundState { data ->
            val state = data.optString("state", "WAITING")
            val countdown = data.optInt("countdown", 0) / 1000
            
            _state.value = _state.value.copy(
                status = state,
                countdown = countdown
            )
            
            if (state == "BETTING") {
                _state.value = _state.value.copy(
                    myBets = emptyMap(),
                    totalBets = emptyMap(),
                    showResult = false,
                    resultDice = emptyList()
                )
            }
        }

        socketManager.onRoundCountdown { data ->
            val remainingMs = data.optInt("remainingMs", 0)
            _state.value = _state.value.copy(countdown = remainingMs / 1000)
        }

        socketManager.onWalletUpdated { data ->
            val balance = data.optInt("balance", _state.value.myBalance)
            _state.value = _state.value.copy(myBalance = balance)
        }

        socketManager.onRoundResult { data ->
            val diceArr = data.optJSONArray("dice")
            val diceList = mutableListOf<String>()
            if (diceArr != null) {
                for (i in 0 until diceArr.length()) {
                    diceList.add(diceArr.getString(i))
                }
            }

            _state.value = _state.value.copy(
                status = "RESULT",
                resultDice = diceList,
                showResult = true
            )
        }
    }

    fun placeBet(betType: String, amount: Int) {
        if (_state.value.status != "BETTING") return
        if (_state.value.myBalance < amount) return

        gameRepository.placeBet(roomId, betType, amount)
        
        // Optimistically update myBets
        val currentBet = _state.value.myBets[betType] ?: 0
        val newMyBets = _state.value.myBets.toMutableMap()
        newMyBets[betType] = currentBet + amount
        
        _state.value = _state.value.copy(
            myBets = newMyBets,
            myBalance = _state.value.myBalance - amount
        )
    }

    fun dismissResult() {
        _state.value = _state.value.copy(showResult = false)
    }

    override fun onCleared() {
        super.onCleared()
        gameRepository.leaveRoom(roomId)
        socketManager.offAllGameEvents()
    }
}

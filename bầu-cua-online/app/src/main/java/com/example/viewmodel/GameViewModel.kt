package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val repository = GameRepository(database)

    // Expose flows from database
    val userState: StateFlow<UserEntity?> = repository.userFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val historyState: StateFlow<List<BetHistoryEntity>> = repository.historyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val missionsState: StateFlow<List<MissionEntity>> = repository.missionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // UI state
    private val _selectedChip = MutableStateFlow(50000L) // Chips: 100, 500, 1000, 5000, 10000, 50000
    val selectedChip: StateFlow<Long> = _selectedChip.asStateFlow()

    // Bets placed on each mascot index (0=Bầu, 1=Cua, 2=Tôm, 3=Cá, 4=Gà, 5=Nai)
    private val _currentBets = MutableStateFlow(mapOf<Int, Long>())
    val currentBets: StateFlow<Map<Int, Long>> = _currentBets.asStateFlow()

    // Dice result indicators: currently 3 elements of index 0..5 (Bầu, Cua, Tôm, Cá, Gà, Nai)
    // If not shaked or game starting, holds null or [0, 1, 0] etc
    private val _rolledDice = MutableStateFlow<List<Int>?>(null)
    val rolledDice: StateFlow<List<Int>?> = _rolledDice.asStateFlow()

    private val _isShaking = MutableStateFlow(false)
    val isShaking: StateFlow<Boolean> = _isShaking.asStateFlow()

    // Game room configuration (e.g. standard limits)
    private val _activeRoom = MutableStateFlow("Phòng Thường")
    val activeRoom: StateFlow<String> = _activeRoom.asStateFlow()

    // Countdown timer state
    private val _timerSecs = MutableStateFlow(15)
    val timerSecs: StateFlow<Int> = _timerSecs.asStateFlow()

    // Feedback notifications
    private val _gameMessage = MutableStateFlow<String?>(null)
    val gameMessage: StateFlow<String?> = _gameMessage.asStateFlow()

    // Active screen navigation
    // Using simple currentScreen state to support multi-layered transitions easily
    private val _currentScreen = MutableStateFlow("splash")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            // Get or create default user in database & prep missions
            repository.getOrCreateUser()
            repository.populateDefaultMissions()
            startTimerLoop()
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                if (!_isShaking.value) {
                    val curr = _timerSecs.value
                    if (curr > 1) {
                        _timerSecs.value = curr - 1
                    } else {
                        // Reached 0 (Auto resolve roll if bets placed)
                        _timerSecs.value = 15
                        if (_currentBets.value.values.sum() > 0) {
                            shakeAndPlaceBet()
                        }
                    }
                }
            }
        }
    }

    fun setScreen(screenName: String) {
        _currentScreen.value = screenName
    }

    fun selectChip(amount: Long) {
        _selectedChip.value = amount
    }

    fun selectRoom(roomName: String) {
        _activeRoom.value = roomName
    }

    fun togglePreference(type: String) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            when (type) {
                "sound" -> repository.saveUser(user.copy(soundEnabled = !user.soundEnabled))
                "vibration" -> repository.saveUser(user.copy(vibrationEnabled = !user.vibrationEnabled))
                "notifications" -> repository.saveUser(user.copy(notificationsEnabled = !user.notificationsEnabled))
            }
        }
    }

    fun placeBetOnSlot(slotIndex: Int) {
        if (_isShaking.value) return // cannot bet during resolution

        val user = userState.value ?: return
        val currentTotalBet = _currentBets.value.values.sum()
        val betAmount = _selectedChip.value

        // Check if the user has enough coins
        if (user.coins < currentTotalBet + betAmount) {
            _gameMessage.value = "Không đủ số dư để đặt cược!"
            return
        }

        val updatedBets = _currentBets.value.toMutableMap()
        val existingSlotBet = updatedBets[slotIndex] ?: 0L
        updatedBets[slotIndex] = existingSlotBet + betAmount
        _currentBets.value = updatedBets

        _gameMessage.value = "Đã đặt thêm +${formatNumber(betAmount)} vào ${getMascotName(slotIndex)}"
    }

    fun clearBets() {
        if (_isShaking.value) return
        _currentBets.value = emptyMap()
        _gameMessage.value = "Đã xóa toàn bộ tiền đặt cược!"
    }

    fun shakeAndPlaceBet() {
        val totalBetAmount = _currentBets.value.values.sum()
        if (totalBetAmount == 0L) {
            _gameMessage.value = "Vui lòng đặt cược trước!"
            return
        }

        val user = userState.value ?: return
        if (user.coins < totalBetAmount) {
            _gameMessage.value = "Không đủ số dư để đặt cược!"
            return
        }

        if (_isShaking.value) return

        viewModelScope.launch {
            _isShaking.value = true
            _gameMessage.value = "Đang lắc bát đĩa..."

            // Simulate rolling/shaking animation delay
            val shakeSubsteps = 15
            for (i in 0 until shakeSubsteps) {
                _rolledDice.value = listOf(Random.nextInt(6), Random.nextInt(6), Random.nextInt(6))
                delay(120)
            }

            // Final outputs
            val d1 = Random.nextInt(6)
            val d2 = Random.nextInt(6)
            val d3 = Random.nextInt(6)
            val finalRoll = listOf(d1, d2, d3)
            _rolledDice.value = finalRoll

            // Compute winnings
            var totalWinnings = 0L
            var totalLost = 0L

            val finalCounts = mapOf(
                0 to finalRoll.count { it == 0 },
                1 to finalRoll.count { it == 1 },
                2 to finalRoll.count { it == 2 },
                3 to finalRoll.count { it == 3 },
                4 to finalRoll.count { it == 4 },
                5 to finalRoll.count { it == 5 }
            )

            // Calculate profit
            // For each bet slot, if slot index was rolled, player gets back bet + count * bet. Net gain is count * bet.
            // If slot index was not rolled, player lost their bet on that slot. Net loss is -bet.
            val roomName = _activeRoom.value
            _currentBets.value.forEach { (slotIndex, bettedAmount) ->
                val rollCount = finalCounts[slotIndex] ?: 0
                if (rollCount > 0) {
                    val prize = rollCount * bettedAmount
                    totalWinnings += prize
                    // Save history details
                    repository.addHistory(
                        roomName = roomName,
                        rolledDice = finalRoll.joinToString(","),
                        betAmount = bettedAmount,
                        rewardAmount = prize,
                        bettedOn = getMascotName(slotIndex)
                    )
                } else {
                    totalLost += bettedAmount
                    repository.addHistory(
                        roomName = roomName,
                        rolledDice = finalRoll.joinToString(","),
                        betAmount = bettedAmount,
                        rewardAmount = -bettedAmount,
                        bettedOn = getMascotName(slotIndex)
                    )
                }
            }

            val netProfitLoss = totalWinnings - totalLost
            val newCoinsBalance = (user.coins + netProfitLoss).coerceAtLeast(0L)

            // Submit values to local room database
            repository.updateUserCoins(newCoinsBalance)

            _isShaking.value = false
            _timerSecs.value = 15 // Reset room timer

            if (netProfitLoss > 0) {
                _gameMessage.value = "CHÚC MỪNG! Bạn đã thắng +${formatNumber(netProfitLoss)} Xu!"
            } else if (netProfitLoss < 0) {
                _gameMessage.value = "Thất bại! Thua -${formatNumber(-netProfitLoss)} Xu."
            } else {
                _gameMessage.value = "Hòa vốn!"
            }

            // Keep bet values so they can re-bet easily, or clear?
            // Usually, standard casino games clear bet table on next round. Let's clear so users can choose.
            // Or let's clear after 3 seconds so they see results, then we clear
            delay(3500)
            _currentBets.value = emptyMap()
            _rolledDice.value = null
        }
    }

    // Direct shop packages function
    fun buyCoinPackage(amountValue: Long, priceText: String) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            // Simulating real purchase integration securely
            val bonus = when (amountValue) {
                50000L -> 5000L // 10%
                500000L -> 100000L // 20%
                1000000L -> 200000L // VIP premium
                else -> 0L
            }
            val incomingCoins = amountValue + bonus
            repository.updateUserCoins(user.coins + incomingCoins)
            _gameMessage.value = "Nạp thành công $priceText! Nhận +${formatNumber(incomingCoins)} Xu ảo."
        }
    }

    fun claimMissionReward(missionId: Int) {
        viewModelScope.launch {
            val coinsEarned = repository.claimMissionReward(missionId)
            if (coinsEarned != null) {
                _gameMessage.value = "Đã nhận thưởng +$coinsEarned Xu thành công!"
            }
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val success = repository.claimDailyReward()
            if (success) {
                _gameMessage.value = "Đã nhận 1000 Xu quà hàng ngày thành công!"
            } else {
                _gameMessage.value = "Bạn đã nhận quà hàng ngày hôm nay rồi. Hãy quay lại vào ngày mai!"
            }
        }
    }

    fun clearGameMessage() {
        _gameMessage.value = null
    }

    companion object {
        fun getMascotName(index: Int): String {
            return when (index) {
                0 -> "Bầu"
                1 -> "Cua"
                2 -> "Tôm"
                3 -> "Cá"
                4 -> "Gà"
                5 -> "Nai"
                else -> "Không rõ"
            }
        }

        fun formatNumber(num: Long): String {
            return java.text.NumberFormat.getIntegerInstance().format(num)
        }
    }
}

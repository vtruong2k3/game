package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(private val database: AppDatabase) {
    private val userDao = database.userDao()
    private val betHistoryDao = database.betHistoryDao()
    private val missionDao = database.missionDao()

    val userFlow: Flow<UserEntity?> = userDao.getUserFlow(1)
    val historyFlow: Flow<List<BetHistoryEntity>> = betHistoryDao.getHistoryFlow()
    val missionsFlow: Flow<List<MissionEntity>> = missionDao.getMissionsFlow()

    suspend fun getOrCreateUser(): UserEntity {
        val existing = userDao.getUserSync(1)
        if (existing != null) return existing
        val newUser = UserEntity()
        userDao.insertUser(newUser)
        return newUser
    }

    suspend fun saveUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun updateUserCoins(coins: Long) {
        val user = getOrCreateUser()
        userDao.updateUser(user.copy(coins = coins))
    }

    suspend fun updateSettings(sound: Boolean, vibration: Boolean, notifications: Boolean) {
        val user = getOrCreateUser()
        userDao.updateUser(user.copy(
            soundEnabled = sound,
            vibrationEnabled = vibration,
            notificationsEnabled = notifications
        ))
    }

    suspend fun claimDailyReward(): Boolean {
        val user = getOrCreateUser()
        val now = System.currentTimeMillis()
        // Check if claimed today (roughly within last 24 hours or calendar day, let's say 24h as simplicity)
        if (now - user.dailyRewardClaimedAt < 24 * 60 * 60 * 1000) {
            return false // Already claimed
        }
        userDao.updateUser(user.copy(
            coins = user.coins + 1000L,
            dailyRewardClaimedAt = now
        ))
        incrementMissionProgress(2, 1000) // maybe count as some general stats, or trigger some trigger.
        return true
    }

    suspend fun addHistory(roomName: String, rolledDice: String, betAmount: Long, rewardAmount: Long, bettedOn: String) {
        // Record log to history
        val historyItem = BetHistoryEntity(
            roomName = roomName,
            rolledDice = rolledDice,
            betAmount = betAmount,
            rewardAmount = rewardAmount,
            bettedOn = bettedOn
        )
        betHistoryDao.insertHistory(historyItem)

        // Count for stats
        if (rewardAmount > 0) {
            // increment win count
            incrementMissionProgress(1, 1)
        }
        incrementMissionProgress(2, betAmount)
    }

    suspend fun clearHistory() {
        betHistoryDao.clearHistory()
    }

    suspend fun populateDefaultMissions() {
        val current = missionsFlow.firstOrNull() ?: emptyList()
        if (current.isEmpty()) {
            val defaults = listOf(
                MissionEntity(id = 1, title = "Thắng 5 ván", rewardCoins = 500, progress = 0, target = 5),
                MissionEntity(id = 2, title = "Đặt cược 100k xu", rewardCoins = 1000, progress = 45000, target = 100000),
                MissionEntity(id = 3, title = "Chơi cùng bạn bè", rewardCoins = 200, progress = 0, target = 1)
            )
            missionDao.insertMissions(defaults)
        }
    }

    private suspend fun incrementMissionProgress(missionId: Int, amount: Long) {
        val currentMissions = missionsFlow.firstOrNull() ?: emptyList()
        val targetMission = currentMissions.find { it.id == missionId } ?: return
        if (targetMission.isClaimed) return

        val newProgress = (targetMission.progress + amount).coerceAtMost(targetMission.target)
        missionDao.updateMission(targetMission.copy(progress = newProgress))
    }

    suspend fun claimMissionReward(missionId: Int): Long? {
        val currentMissions = missionsFlow.firstOrNull() ?: emptyList()
        val targetMission = currentMissions.find { it.id == missionId } ?: return null
        if (targetMission.progress >= targetMission.target && !targetMission.isClaimed) {
            missionDao.updateMission(targetMission.copy(isClaimed = true))
            val user = getOrCreateUser()
            val newCoins = user.coins + targetMission.rewardCoins
            userDao.updateUser(user.copy(coins = newCoins))
            return targetMission.rewardCoins
        }
        return null
    }

    suspend fun insertMissions(missions: List<MissionEntity>) {
        missionDao.insertMissions(missions)
    }
}

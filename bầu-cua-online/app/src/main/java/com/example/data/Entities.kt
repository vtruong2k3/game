package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "Quốc Bảo",
    val email: String = "quocbao@example.com",
    val coins: Long = 1250500L,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val dailyRewardClaimedAt: Long = 0L
)

@Entity(tableName = "bet_history")
data class BetHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val roomName: String = "Phòng Thường",
    val rolledDice: String = "0,1,0", // indices of the 3 output mascots
    val betAmount: Long = 0L,
    val rewardAmount: Long = 0L, // +150000 or -50000 etc.
    val bettedOn: String = "Bầu"
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val rewardCoins: Long,
    val progress: Long,
    val target: Long,
    val isWeekly: Boolean = false,
    val isClaimed: Boolean = false
)

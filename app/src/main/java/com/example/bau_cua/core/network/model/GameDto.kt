package com.example.bau_cua.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class RoomDto(
    val id: String,
    val name: String,
    val type: String,
    val minBet: Int,
    val maxBet: Int,
    val status: String
)

@Serializable
data class LeaderboardEntryDto(
    val rank: Int,
    val userId: String,
    val username: String,
    val avatarUrl: String? = null,
    val netResult: Int? = null,
    val totalBet: Int? = null,
    val balance: Int? = null
)

@Serializable
data class BetRequest(
    val gate: String, 
    val amount: Int
)

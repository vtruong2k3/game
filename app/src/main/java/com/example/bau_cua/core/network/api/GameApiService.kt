package com.example.bau_cua.core.network.api

import com.example.bau_cua.core.network.model.RoomDto
import com.example.bau_cua.core.network.model.LeaderboardEntryDto
import retrofit2.http.GET

interface GameApiService {
    @GET("rooms")
    suspend fun getRooms(): List<RoomDto>

    @GET("leaderboard/daily")
    suspend fun getDailyLeaderboard(): List<LeaderboardEntryDto>

    @GET("leaderboard/alltime")
    suspend fun getAllTimeLeaderboard(): List<LeaderboardEntryDto>
}

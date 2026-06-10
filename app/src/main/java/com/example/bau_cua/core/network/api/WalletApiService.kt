package com.example.bau_cua.core.network.api

import com.example.bau_cua.core.network.model.BalanceResponse
import com.example.bau_cua.core.network.model.DailyRewardStatusDto
import com.example.bau_cua.core.network.model.TransactionHistoryResponse
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface WalletApiService {
    @GET("wallet/me")
    suspend fun getBalance(): BalanceResponse

    @GET("wallet/transactions")
    suspend fun getHistory(
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): TransactionHistoryResponse

    @POST("daily-reward/claim")
    suspend fun claimDailyReward(): BalanceResponse

    @GET("daily-reward/status")
    suspend fun getDailyRewardStatus(): DailyRewardStatusDto
}

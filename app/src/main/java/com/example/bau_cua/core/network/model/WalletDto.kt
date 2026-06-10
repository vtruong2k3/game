package com.example.bau_cua.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class BalanceResponse(
    val balance: Int
)

@Serializable
data class TransactionDto(
    val id: String,
    val userId: String,
    val amount: Int,
    val balanceBefore: Int,
    val balanceAfter: Int,
    val type: String,
    val referenceType: String,
    val referenceId: String?,
    val description: String?,
    val createdAt: String
)

@Serializable
data class TransactionHistoryResponse(
    val items: List<TransactionDto>,
    val total: Int,
    val page: Int,
    val pageSize: Int
)

@Serializable
data class DailyRewardStatusDto(
    val claimed: Boolean
)

package com.example.bau_cua.core.data

import com.example.bau_cua.core.datastore.PreferencesStore
import com.example.bau_cua.core.network.api.AuthApiService
import com.example.bau_cua.core.network.api.GameApiService
import com.example.bau_cua.core.network.api.WalletApiService
import com.example.bau_cua.core.network.socket.SocketManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApiService: AuthApiService,
    private val preferencesStore: PreferencesStore,
    private val socketManager: SocketManager
) {
    suspend fun login(email: String, password: String) {
        val response = authApiService.login(mapOf(
            "email" to email,
            "password" to password
        ))
        preferencesStore.saveTokens(response.accessToken, response.refreshToken)
        preferencesStore.saveUserInfo(response.user.id, response.user.username)
        // Connect socket immediately after login
        socketManager.connect()
    }

    suspend fun register(username: String, email: String, password: String) {
        val response = authApiService.register(mapOf(
            "username" to username,
            "email" to email,
            "password" to password
        ))
        // Register doesn't return tokens, so login automatically after register
        login(email, password)
    }

    suspend fun logout() {
        preferencesStore.clearAll()
        socketManager.disconnect()
    }
}

@Singleton
class WalletRepository @Inject constructor(
    private val walletApiService: WalletApiService
) {
    suspend fun getBalance() = walletApiService.getBalance()
    
    suspend fun getHistory(page: Int = 1, limit: Int = 20) = walletApiService.getHistory(page, limit)
    
    suspend fun claimDailyReward() = walletApiService.claimDailyReward()
}

@Singleton
class GameRepository @Inject constructor(
    private val gameApiService: GameApiService,
    private val socketManager: SocketManager
) {
    suspend fun getRooms() = gameApiService.getRooms()

    fun joinRoom(roomId: String) {
        socketManager.emitJoinRoom(roomId)
    }

    fun leaveRoom(roomId: String) {
        socketManager.emitLeaveRoom(roomId)
    }

    fun placeBet(roomId: String, gate: String, amount: Int) {
        socketManager.emitPlaceBet(roomId, gate, amount)
    }
}

package com.example.bau_cua.core.network.socket

import android.util.Log
import com.example.bau_cua.core.datastore.PreferencesStore
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketManager @Inject constructor(
    private val preferencesStore: PreferencesStore
) {
    private var socket: Socket? = null
    
    // Replace with your actual backend websocket URL (same as BASE_URL without http, or with http)
    private val SOCKET_URL = "http://192.168.1.207:8000/"

    fun connect() {
        if (socket?.connected() == true) return

        try {
            val token = runBlocking { preferencesStore.accessToken.first() }
            
            val options = IO.Options.builder()
                .setAuth(mapOf("token" to token))
                .build()

            socket = IO.socket(SOCKET_URL, options)

            socket?.on(Socket.EVENT_CONNECT) {
                Log.d("SocketManager", "Connected to realtime server")
            }

            socket?.on(Socket.EVENT_DISCONNECT) {
                Log.d("SocketManager", "Disconnected from realtime server")
            }

            socket?.on(Socket.EVENT_CONNECT_ERROR) { args ->
                Log.e("SocketManager", "Connection error: ${args.contentToString()}")
            }

            socket?.connect()
        } catch (e: Exception) {
            Log.e("SocketManager", "Failed to connect socket", e)
        }
    }

    fun disconnect() {
        socket?.disconnect()
        socket = null
    }

    fun getSocket(): Socket? = socket

    // --- Listeners ---
    fun onRoomJoined(action: (JSONObject) -> Unit) {
        socket?.on("room:joined") { args -> if (args.isNotEmpty()) action(args[0] as JSONObject) }
    }

    fun onRoundState(action: (JSONObject) -> Unit) {
        socket?.on("round:state") { args -> if (args.isNotEmpty()) action(args[0] as JSONObject) }
    }

    fun onRoundCountdown(action: (JSONObject) -> Unit) {
        socket?.on("round:countdown") { args -> if (args.isNotEmpty()) action(args[0] as JSONObject) }
    }

    fun onRoundResult(action: (JSONObject) -> Unit) {
        socket?.on("round:result") { args -> if (args.isNotEmpty()) action(args[0] as JSONObject) }
    }

    fun onBetPlaced(action: (JSONObject) -> Unit) {
        socket?.on("bet:placed") { args -> if (args.isNotEmpty()) action(args[0] as JSONObject) }
    }

    fun onWalletUpdated(action: (JSONObject) -> Unit) {
        socket?.on("wallet:updated") { args -> if (args.isNotEmpty()) action(args[0] as JSONObject) }
    }

    fun onRoundCancelled(action: (JSONObject) -> Unit) {
        socket?.on("round:cancelled") { args -> if (args.isNotEmpty()) action(args[0] as JSONObject) }
    }

    fun offAllGameEvents() {
        socket?.off("room:joined")
        socket?.off("round:state")
        socket?.off("round:countdown")
        socket?.off("round:result")
        socket?.off("round:cancelled")
        socket?.off("bet:placed")
        socket?.off("wallet:updated")
    }

    // --- Emitters ---

    fun emitJoinRoom(roomId: String) {
        socket?.emit("room:join", JSONObject().apply {
            put("roomId", roomId)
        })
    }

    fun emitLeaveRoom(roomId: String) {
        socket?.emit("room:leave", JSONObject().apply {
            put("roomId", roomId)
        })
    }

    fun emitPlaceBet(roomId: String, gate: String, amount: Int) {
        socket?.emit("bet:place", JSONObject().apply {
            put("roomId", roomId)
            put("gate", gate)
            put("amount", amount)
        })
    }
}

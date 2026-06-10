package com.example.bau_cua.core.network.api

import com.example.bau_cua.core.network.model.LoginResponse
import com.example.bau_cua.core.network.model.RegisterResponse
import com.example.bau_cua.core.network.model.UserDto
import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body request: Map<String, String>): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body request: Map<String, String>): RegisterResponse

    @POST("auth/refresh")
    fun refreshTokenSync(@retrofit2.http.Header("Authorization") refreshToken: String): retrofit2.Call<LoginResponse>

    @GET("auth/me")
    suspend fun getMe(): UserDto

    @POST("auth/logout")
    suspend fun logout()
}

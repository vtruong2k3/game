package com.example.bau_cua.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

@Serializable
data class RegisterResponse(
    val id: String,
    val email: String,
    val username: String,
    val role: String
)

@Serializable
data class UserDto(
    val id: String,
    val username: String,
    val role: String,
    val avatarUrl: String? = null
)

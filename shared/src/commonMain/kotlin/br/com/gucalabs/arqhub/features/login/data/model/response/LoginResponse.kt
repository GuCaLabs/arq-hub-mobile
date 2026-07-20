package br.com.gucalabs.arqhub.features.login.data.model.response

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val user: UserResponse
)

@Serializable
data class UserResponse(
    val id: String,
    val email: String,
    val name: String? = null,
    val avatarUrl: String? = null,
    val status: String,
    val emailVerified: Boolean
)

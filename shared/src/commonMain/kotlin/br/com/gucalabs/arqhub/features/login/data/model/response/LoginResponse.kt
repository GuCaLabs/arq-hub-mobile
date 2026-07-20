package br.com.gucalabs.arqhub.features.login.data.model.response

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val token: String,
    val expiration: String,
    val refreshToken: String,
    val refreshTokenExpiration: String,
    val mustChangePassword: Boolean,
)

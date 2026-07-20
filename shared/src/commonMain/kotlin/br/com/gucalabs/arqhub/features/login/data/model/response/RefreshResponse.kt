package br.com.gucalabs.arqhub.features.login.data.model.response

import kotlinx.serialization.Serializable

@Serializable
data class RefreshResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int
)

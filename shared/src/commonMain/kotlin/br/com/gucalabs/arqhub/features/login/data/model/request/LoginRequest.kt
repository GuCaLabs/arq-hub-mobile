package br.com.gucalabs.arqhub.features.login.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val provider: String,
    val idToken: String,
)

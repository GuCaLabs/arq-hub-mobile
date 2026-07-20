package br.com.gucalabs.arqhub.core.data.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JwtPayload(
    @SerialName("sub") val subject: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("jti") val jti: String? = null,
    @SerialName("exp") val expiration: Long? = null,
    @SerialName("role") val role: String? = null,
)

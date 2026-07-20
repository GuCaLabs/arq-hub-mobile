package br.com.gucalabs.arqhub.core.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorResponse(
    val message: String? = null,
    val details: String? = null
)

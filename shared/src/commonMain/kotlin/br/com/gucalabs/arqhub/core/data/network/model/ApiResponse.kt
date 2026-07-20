package br.com.gucalabs.arqhub.core.data.network.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val code: String? = null,
    val message: String? = null,
    val details: JsonElement? = null
)

package br.com.gucalabs.arqhub.features.home.data.model.response

import kotlinx.serialization.Serializable

@Serializable
data class FarmResponse(
    val id: String,
    val name: String,
    val latitude: Double?,
    val longitude: Double?
)

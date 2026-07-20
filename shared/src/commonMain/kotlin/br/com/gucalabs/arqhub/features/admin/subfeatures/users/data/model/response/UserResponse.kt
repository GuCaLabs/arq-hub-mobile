package br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.model.response

import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
    val id: String,
    val name: String,
    val email: String,
    val role: String
)

package br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val passwordConfirmation: String,
    val role: String,
    val farmIds: List<String>
)

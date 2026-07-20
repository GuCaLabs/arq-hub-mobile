package br.com.gucalabs.arqhub.features.account_selection.data.model.response

import kotlinx.serialization.Serializable

@Serializable
data class AccountResponse(
    val id: String,
    val name: String,
    val email: String,
    val createdAt: String,
    val updatedAt: String
)

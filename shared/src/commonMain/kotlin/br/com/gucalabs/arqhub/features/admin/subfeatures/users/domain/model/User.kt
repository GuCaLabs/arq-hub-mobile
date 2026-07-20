package br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model

import br.com.gucalabs.arqhub.core.domain.model.UserRole

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val isActive: Boolean = true // Mocked status as per UI
)

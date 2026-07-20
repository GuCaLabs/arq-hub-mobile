package br.com.gucalabs.arqhub.core.domain.model

enum class UserRole(val value: String, val displayName: String) {
    SUPER_ADMIN("superadmin", "Admin"),
    ADMIN("admin", "Gestor"),
    USER("user", "Operador");

    companion object {
        fun fromValue(value: String?): UserRole = entries.find { it.value == value } ?: USER
    }
}

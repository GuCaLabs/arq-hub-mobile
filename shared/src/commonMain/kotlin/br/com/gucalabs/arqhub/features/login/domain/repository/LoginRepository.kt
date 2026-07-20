package br.com.gucalabs.arqhub.features.login.domain.repository

import br.com.gucalabs.arqhub.features.login.data.model.response.LoginResponse

interface LoginRepository {
    suspend fun login(
        email: String,
        password: String,
    ): Result<LoginResponse>

    suspend fun loginWithGoogle(
        idToken: String,
        accessToken: String?,
    ): Result<LoginResponse>
}

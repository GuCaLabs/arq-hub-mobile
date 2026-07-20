package br.com.gucalabs.arqhub.features.login.data.repository

import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.data.network.util.toAppFailure
import br.com.gucalabs.arqhub.features.login.data.model.request.LoginRequest
import br.com.gucalabs.arqhub.features.login.data.model.response.LoginResponse
import br.com.gucalabs.arqhub.features.login.data.service.LoginService
import br.com.gucalabs.arqhub.features.login.domain.repository.LoginRepository

class LoginRepositoryImpl(
    private val loginService: LoginService,
    private val sessionManager: SessionManager,
) : LoginRepository {
    override suspend fun login(
        email: String,
        password: String,
    ): Result<LoginResponse> =
        try {
            val response = loginService.login(LoginRequest(email, password))
            sessionManager.saveTokens(response.token, response.refreshToken)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }
}

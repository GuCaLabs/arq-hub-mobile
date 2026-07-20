package br.com.gucalabs.arqhub.features.login.data.repository

import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.data.network.util.toAppFailure
import br.com.gucalabs.arqhub.features.login.data.model.request.LoginRequest
import br.com.gucalabs.arqhub.features.login.data.model.response.LoginResponse
import br.com.gucalabs.arqhub.features.login.data.service.FirebaseAuthService
import br.com.gucalabs.arqhub.features.login.data.service.LoginService
import br.com.gucalabs.arqhub.features.login.domain.repository.LoginRepository

class LoginRepositoryImpl(
    private val loginService: LoginService,
    private val firebaseAuthService: FirebaseAuthService,
    private val sessionManager: SessionManager,
) : LoginRepository {
    override suspend fun login(
        email: String,
        password: String,
    ): Result<LoginResponse> =
        try {
            // 1. Autentica no Firebase para obter o ID Token
            val idToken = firebaseAuthService.signInWithEmailAndPassword(email, password)
                ?: throw Exception("Falha na autenticação com Firebase")

            // 2. Troca o ID Token do Firebase pelos tokens do nosso Backend (BFF)
            val loginData = loginService.login(LoginRequest(idToken = idToken, provider = "firebase"))
            
            // 3. Salva os tokens na sessão
            sessionManager.saveTokens(loginData.accessToken, loginData.refreshToken)

            Result.success(loginData)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }

    override suspend fun loginWithGoogle(
        idToken: String,
        accessToken: String?
    ): Result<LoginResponse> =
        try {
            // 1. Autentica no Firebase com as credenciais do Google
            val firebaseIdToken = firebaseAuthService.signInWithGoogle(idToken, accessToken)
                ?: throw Exception("Falha na autenticação com Firebase via Google")

            // 2. Troca o ID Token do Firebase pelos tokens do nosso Backend (BFF)
            val loginData = loginService.login(LoginRequest(idToken = firebaseIdToken, provider = "google"))

            // 3. Salva os tokens na sessão
            sessionManager.saveTokens(loginData.accessToken, loginData.refreshToken)

            Result.success(loginData)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }
}

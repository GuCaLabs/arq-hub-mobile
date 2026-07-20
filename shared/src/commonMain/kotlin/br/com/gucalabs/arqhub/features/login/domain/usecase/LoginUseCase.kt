package br.com.gucalabs.arqhub.features.login.domain.usecase

import br.com.gucalabs.arqhub.features.login.data.model.response.LoginResponse
import br.com.gucalabs.arqhub.features.login.domain.repository.LoginRepository

class LoginUseCase(
    private val loginRepository: LoginRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
    ): Result<LoginResponse> = loginRepository.login(email, password)

    suspend fun googleLogin(
        idToken: String,
        accessToken: String?
    ): Result<LoginResponse> = loginRepository.loginWithGoogle(idToken, accessToken)
}

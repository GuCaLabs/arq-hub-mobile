package br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase

import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.repository.UserRepository

class LogoutUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(refreshToken: String): Result<Unit> = repository.logout(refreshToken)
}

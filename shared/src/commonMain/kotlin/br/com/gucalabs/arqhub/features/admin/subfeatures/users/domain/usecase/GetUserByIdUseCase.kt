package br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase

import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.repository.UserRepository

class GetUserByIdUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(userId: String) = repository.getUserById(userId)
}

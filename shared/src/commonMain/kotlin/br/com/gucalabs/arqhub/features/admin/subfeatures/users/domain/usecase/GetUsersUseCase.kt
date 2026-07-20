package br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase

import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.repository.UserRepository

class GetUsersUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke() = repository.getUsers()
}

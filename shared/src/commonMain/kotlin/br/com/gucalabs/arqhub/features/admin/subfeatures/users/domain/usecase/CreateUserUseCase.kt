package br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase

import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.model.request.CreateUserRequest
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.repository.UserRepository

class CreateUserUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(request: CreateUserRequest) = repository.createUser(request)
}

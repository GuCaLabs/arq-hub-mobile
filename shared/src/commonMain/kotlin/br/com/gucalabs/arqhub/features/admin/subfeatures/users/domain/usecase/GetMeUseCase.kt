package br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase

import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.repository.UserRepository

class GetMeUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(): Result<User> = repository.getMe()
}

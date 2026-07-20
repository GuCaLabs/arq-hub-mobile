package br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.repository

import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.model.request.CreateUserRequest
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User

interface UserRepository {
    suspend fun getUsers(): Result<List<User>>
    suspend fun getUserById(userId: String): Result<User>
    suspend fun getMe(): Result<User>
    suspend fun logout(refreshToken: String): Result<Unit>
    suspend fun createUser(request: CreateUserRequest): Result<Unit>
}

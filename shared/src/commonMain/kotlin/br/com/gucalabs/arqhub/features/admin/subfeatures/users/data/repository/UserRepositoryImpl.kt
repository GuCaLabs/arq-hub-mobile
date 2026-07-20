package br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.repository

import br.com.gucalabs.arqhub.core.data.network.util.toAppFailure
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.model.request.CreateUserRequest
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.service.UserService
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.repository.UserRepository

class UserRepositoryImpl(
    private val userService: UserService
) : UserRepository {
    override suspend fun getUsers(): Result<List<User>> =
        try {
            val response = userService.getUsers()
            val users = response.map {
                User(
                    id = it.id,
                    name = it.name,
                    email = it.email,
                    role = UserRole.fromValue(it.role),
                    isActive = true // Mocked
                )
            }
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }

    override suspend fun getUserById(userId: String): Result<User> =
        try {
            val response = userService.getUserById(userId)
            val user = User(
                id = response.id,
                name = response.name,
                email = response.email,
                role = UserRole.fromValue(response.role),
                isActive = true // Mocked
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }

    override suspend fun getMe(): Result<User> =
        try {
            val response = userService.getMe()
            val user = User(
                id = response.id,
                name = response.name,
                email = response.email,
                role = UserRole.fromValue(response.role),
                isActive = true
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }

    override suspend fun logout(refreshToken: String): Result<Unit> =
        try {
            userService.logout(refreshToken)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }

    override suspend fun createUser(request: CreateUserRequest): Result<Unit> =
        try {
            userService.createUser(request)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }
}

package br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.service

import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.model.request.CreateUserRequest
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.model.response.UserResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess

class UserService(
    private val httpClient: HttpClient
) {
    suspend fun getUsers(): List<UserResponse> {
        val response = httpClient.get("/api/users")

        if (response.status.isSuccess()) {
            return response.body()
        } else {
            throw ResponseException(response, "Failed to fetch users")
        }
    }

    suspend fun getUserById(userId: String): UserResponse {
        val response = httpClient.get("/api/users/$userId")

        if (response.status.isSuccess()) {
            return response.body()
        } else {
            throw ResponseException(response, "Failed to fetch user details")
        }
    }

    suspend fun getMe(): UserResponse {
        val response = httpClient.get("/api/users/me")

        if (response.status.isSuccess()) {
            return response.body()
        } else {
            throw ResponseException(response, "Failed to fetch profile")
        }
    }

    suspend fun createUser(request: CreateUserRequest) {
        val response = httpClient.post("/api/users/create") {
            setBody(request)
        }

        if (!response.status.isSuccess()) {
            throw ResponseException(response, "Failed to create user")
        }
    }

    suspend fun logout(refreshToken: String) {
        val response = httpClient.post("/api/users/logout") {
            setBody(mapOf("refreshToken" to refreshToken))
        }

        if (!response.status.isSuccess()) {
            throw ResponseException(response, "Failed to logout")
        }
    }
}

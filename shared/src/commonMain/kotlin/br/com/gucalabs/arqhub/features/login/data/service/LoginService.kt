package br.com.gucalabs.arqhub.features.login.data.service

import br.com.gucalabs.arqhub.features.login.data.model.request.LoginRequest
import br.com.gucalabs.arqhub.features.login.data.model.response.LoginResponse
import br.com.gucalabs.arqhub.core.presentation.constants.ServiceRoutes
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess

class LoginService(
    private val httpClient: HttpClient,
) {
    suspend fun login(request: LoginRequest): LoginResponse {
        val response = httpClient.post(ServiceRoutes.USERS_LOGIN) {
            setBody(request)
        }

        if (response.status.isSuccess()) {
            return response.body()
        } else {
            throw ResponseException(response, "Login failed")
        }
    }
}

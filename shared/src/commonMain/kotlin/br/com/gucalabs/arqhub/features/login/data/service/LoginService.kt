package br.com.gucalabs.arqhub.features.login.data.service

import br.com.gucalabs.arqhub.core.data.network.util.apiPost
import br.com.gucalabs.arqhub.features.login.data.model.request.LoginRequest
import br.com.gucalabs.arqhub.features.login.data.model.response.LoginResponse
import br.com.gucalabs.arqhub.core.presentation.constants.ServiceRoutes
import io.ktor.client.HttpClient
import io.ktor.client.request.setBody

class LoginService(
    private val httpClient: HttpClient,
) {
    suspend fun login(request: LoginRequest): LoginResponse {
        return httpClient.apiPost(ServiceRoutes.AUTH_LOGIN) {
            setBody(request)
        }
    }
}

package br.com.gucalabs.arqhub.features.home.data.service

import br.com.gucalabs.arqhub.core.presentation.constants.ServiceRoutes
import br.com.gucalabs.arqhub.features.home.data.model.response.FarmResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.http.isSuccess

class FarmService(
    private val httpClient: HttpClient
) {
    suspend fun getFarms(): List<FarmResponse> {
        val response = httpClient.get(ServiceRoutes.FARMS_ME)

        if (response.status.isSuccess()) {
            return response.body()
        } else {
            throw ResponseException(response, "Failed to fetch farms")
        }
    }
}

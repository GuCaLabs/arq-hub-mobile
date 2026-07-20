package br.com.gucalabs.arqhub.features.account_selection.data.service

import br.com.gucalabs.arqhub.core.presentation.constants.ServiceRoutes
import br.com.gucalabs.arqhub.features.account_selection.data.model.response.AccountResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.http.isSuccess

class AccountSelectionService(
    private val httpClient: HttpClient,
) {
//    suspend fun getAccounts(): List<AccountResponse> {
//        val response = httpClient.get(ServiceRoutes.ACCOUNTS)

//        if (response.status.isSuccess()) {
//            return response.body()
//        } else {
//            throw ResponseException(response, "Failed to fetch accounts")
//        }
    }
//}

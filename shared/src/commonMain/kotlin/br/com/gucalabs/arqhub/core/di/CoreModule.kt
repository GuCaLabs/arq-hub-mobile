package br.com.gucalabs.arqhub.core.di

import br.com.gucalabs.arqhub.core.data.network.model.ApiResponse
import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.presentation.constants.ServiceRoutes
import br.com.gucalabs.arqhub.core.presentation.manager.SnackBarManager
import br.com.gucalabs.arqhub.core.presentation.state.TopBarStateManager
import br.com.gucalabs.arqhub.features.login.data.model.response.RefreshResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestPipeline
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import pro.cashkeeper.inspektor.Inspektor

val coreModule = module {
    single { SessionManager(get()) }
    single { SnackBarManager() }
    single { TopBarStateManager() }
    single {
        val sessionManager = get<SessionManager>()
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }
            install(Logging) {
                level = LogLevel.ALL
            }
            install(Auth) {
                bearer {
                    loadTokens {
                        val token = sessionManager.token.firstOrNull()
                        val refreshToken = sessionManager.refreshToken.firstOrNull()
                        if (token != null && refreshToken != null) {
                            BearerTokens(token, refreshToken)
                        } else null
                    }
                    refreshTokens {
                        val refreshToken = sessionManager.refreshToken.firstOrNull() ?: return@refreshTokens null
                        try {
                            val response = client.post(ServiceRoutes.AUTH_REFRESH) {
                                setBody(mapOf("refreshToken" to refreshToken))
                                markAsRefreshTokenRequest()
                            }.body<ApiResponse<RefreshResponse>>()

                            response.data?.let {
                                sessionManager.saveTokens(it.accessToken, it.refreshToken)
                                BearerTokens(it.accessToken, it.refreshToken)
                            }
                        } catch (e: Exception) {
                            null
                        }
                    }
                }
            }
            install(Inspektor)
            defaultRequest {
                url(ServiceRoutes.BASE_URL)
                contentType(ContentType.Application.Json)
            }
        }.apply {
            requestPipeline.intercept(HttpRequestPipeline.State) {
                if (!context.headers.contains("X-Account-Id")) {
                    val selected = sessionManager.selectedAccountId.firstOrNull()
                    val primary = sessionManager.primaryAccountId.firstOrNull()
                    val accountId = selected ?: primary

                    if (accountId != null) {
                        context.header("X-Account-Id", accountId)
                    }
                }

                if (!context.headers.contains("X-Farm-id")) {
                    val farmId = sessionManager.selectedFarmId.firstOrNull()
                    if (farmId != null) {
                        context.header("X-Farm-id", farmId)
                    }
                }
            }
        }
    }
}

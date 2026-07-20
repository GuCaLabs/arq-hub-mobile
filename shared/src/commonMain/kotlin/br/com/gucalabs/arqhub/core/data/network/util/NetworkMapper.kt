package br.com.gucalabs.arqhub.core.data.network.util

import br.com.gucalabs.arqhub.core.data.network.model.ApiErrorResponse
import br.com.gucalabs.arqhub.core.domain.model.AppError
import br.com.gucalabs.arqhub.core.domain.model.AppFailure
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

suspend fun Throwable.toAppFailure(): AppFailure {
    return when (this) {
        is IOException -> AppFailure(AppError.Network.NO_INTERNET, message = "Sem conexão com a internet")
        is SerializationException -> AppFailure(AppError.Network.SERIALIZATION, message = "Erro ao processar dados do servidor")
        is ResponseException -> {
            val errorResponse = try {
                response.body<ApiErrorResponse>()
            } catch (e: Exception) {
                null
            }
            val networkError = when (response.status.value) {
                400 -> AppError.Network.UNKNOWN
                401 -> AppError.Network.UNAUTHORIZED
                409 -> AppError.Network.CONFLICT
                429 -> AppError.Network.TOO_MANY_REQUESTS
                else -> AppError.Network.UNKNOWN
            }
            AppFailure(
                error = networkError,
                code = response.status.value,
                message = errorResponse?.message ?: "Erro na requisição",
                details = errorResponse?.details
            )
        }
        is ConnectTimeoutException -> AppFailure(
            error = AppError.Network.REQUEST_TIMEOUT,
            code = null,
            message = "A requisição atingiu o tempo limite, tente novamente mais tarde."
        )
        is ServerResponseException -> AppFailure(
            AppError.Network.SERVER_ERROR,
            code = response.status.value,
            message = "Erro interno no servidor"
        )
        else -> AppFailure(AppError.Network.UNKNOWN, message = "Erro desconhecido")
    }
}

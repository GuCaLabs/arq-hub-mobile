package br.com.gucalabs.arqhub.core.data.network.util

import br.com.gucalabs.arqhub.core.data.network.model.ApiResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse

suspend inline fun <reified T> HttpResponse.toData(): T {
    val response = this.body<ApiResponse<T>>()
    if (response.success && response.data != null) {
        return response.data
    } else {
        throw Exception(response.message ?: "Erro desconhecido na API")
    }
}

suspend inline fun <reified T> HttpClient.apiGet(
    urlString: String,
    block: HttpRequestBuilder.() -> Unit = {}
): T = get(urlString, block).toData()

suspend inline fun <reified T> HttpClient.apiPost(
    urlString: String,
    block: HttpRequestBuilder.() -> Unit = {}
): T = post(urlString, block).toData()

suspend inline fun <reified T> HttpClient.apiPut(
    urlString: String,
    block: HttpRequestBuilder.() -> Unit = {}
): T = put(urlString, block).toData()

suspend inline fun <reified T> HttpClient.apiPatch(
    urlString: String,
    block: HttpRequestBuilder.() -> Unit = {}
): T = patch(urlString, block).toData()

suspend inline fun <reified T> HttpClient.apiDelete(
    urlString: String,
    block: HttpRequestBuilder.() -> Unit = {}
): T = delete(urlString, block).toData()

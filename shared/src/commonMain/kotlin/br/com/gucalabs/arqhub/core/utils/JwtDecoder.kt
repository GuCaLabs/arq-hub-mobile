package br.com.gucalabs.arqhub.core.utils

import br.com.gucalabs.arqhub.core.data.network.model.JwtPayload
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

object JwtDecoder {
    private val json = Json { ignoreUnknownKeys = true }

    @OptIn(ExperimentalEncodingApi::class)
    fun decode(token: String): JwtPayload? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null

            val payload = parts[1]
            
            val decodedBytes = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL).decode(payload)
            val decodedJson = decodedBytes.decodeToString()
            
            json.decodeFromString<JwtPayload>(decodedJson)
        } catch (e: Exception) {
            null
        }
    }
}

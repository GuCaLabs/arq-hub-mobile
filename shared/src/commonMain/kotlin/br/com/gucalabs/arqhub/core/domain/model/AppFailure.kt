package br.com.gucalabs.arqhub.core.domain.model

data class AppFailure(
    val error: AppError.Network,
    val code: Int? = null,
    override val message: String? = null,
    val details: String? = null
) : Throwable(message)

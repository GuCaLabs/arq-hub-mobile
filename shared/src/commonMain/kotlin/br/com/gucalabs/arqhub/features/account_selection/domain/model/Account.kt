package br.com.gucalabs.arqhub.features.account_selection.domain.model

data class Account(
    val id: String,
    val name: String,
    val email: String,
    val status: String = "Ativo" // Default for now as per UI todo caioba voltar nisso depois
)

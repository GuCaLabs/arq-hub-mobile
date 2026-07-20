package br.com.gucalabs.arqhub.features.account_selection.data.repository

import br.com.gucalabs.arqhub.core.data.network.util.toAppFailure
import br.com.gucalabs.arqhub.features.account_selection.data.service.AccountSelectionService
import br.com.gucalabs.arqhub.features.account_selection.domain.model.Account
import br.com.gucalabs.arqhub.features.account_selection.domain.repository.AccountSelectionRepository

class AccountSelectionRepositoryImpl(
    private val accountSelectionService: AccountSelectionService,
) : AccountSelectionRepository {
    override suspend fun getAccounts(): Result<List<Account>> =
        try {
//            val response = accountSelectionService.getAccounts()
//            val accounts = response.map {
//                Account(
//                    id = it.id,
//                    name = it.name,
//                    email = it.email,
//                    status = "Ativo" // Default as per UI // todo caioba voltar nisso depois
//                )
//            }
            Result.success(listOf())
        } catch (e: Exception) {
            Result.failure(e.toAppFailure())
        }
}

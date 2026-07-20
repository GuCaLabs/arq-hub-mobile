package br.com.gucalabs.arqhub.features.account_selection.domain.usecase

import br.com.gucalabs.arqhub.features.account_selection.domain.repository.AccountSelectionRepository

class GetAccountsUseCase(
    private val repository: AccountSelectionRepository
) {
    suspend operator fun invoke() = repository.getAccounts()
}

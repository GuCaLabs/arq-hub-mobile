package br.com.gucalabs.arqhub.features.account_selection.domain.repository

import br.com.gucalabs.arqhub.features.account_selection.domain.model.Account

interface AccountSelectionRepository {
    suspend fun getAccounts(): Result<List<Account>>
}

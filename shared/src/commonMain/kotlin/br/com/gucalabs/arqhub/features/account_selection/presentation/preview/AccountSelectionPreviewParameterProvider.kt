package br.com.gucalabs.arqhub.features.account_selection.presentation.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.account_selection.domain.model.Account
import br.com.gucalabs.arqhub.features.account_selection.presentation.viewmodel.AccountSelectionState

class AccountSelectionPreviewParameterProvider : PreviewParameterProvider<AccountSelectionState> {
    private val accounts = listOf(
        Account(id = "1", name = "Fazenda Primavera", email = "contato@primavera.com"),
        Account(id = "2", name = "Grupo Agrícola Sol", email = "gestao@gruposol.com"),
        Account(id = "3", name = "Estância Bela Vista", email = "estancia@bv.com")
    )

    override val values = sequenceOf(
        AccountSelectionState(
            status = RequestStatus.SUCCESS,
            accounts = accounts,
            filteredAccounts = accounts
        ),
        AccountSelectionState(status = RequestStatus.LOADING),
        AccountSelectionState(status = RequestStatus.ERROR, error = "Erro ao carregar contas"),
        AccountSelectionState(
            status = RequestStatus.SUCCESS,
            accounts = accounts,
            filteredAccounts = emptyList(),
            searchQuery = "Grupo Inexistente"
        )
    )
}

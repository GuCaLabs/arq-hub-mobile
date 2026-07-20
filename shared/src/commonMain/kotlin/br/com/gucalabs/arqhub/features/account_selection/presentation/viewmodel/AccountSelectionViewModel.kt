package br.com.gucalabs.arqhub.features.account_selection.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.domain.model.AppFailure
import br.com.gucalabs.arqhub.core.presentation.manager.SnackBarManager
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.account_selection.domain.model.Account
import br.com.gucalabs.arqhub.features.account_selection.domain.usecase.GetAccountsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountSelectionState(
    val accounts: List<Account> = emptyList(),
    val filteredAccounts: List<Account> = emptyList(),
    val status: RequestStatus = RequestStatus.IDLE,
    val searchQuery: String = "",
    val error: String? = null,
)

sealed interface AccountSelectionIntent {
    data class OnSearchQueryChanged(val query: String) : AccountSelectionIntent
    data class OnAccountSelected(val account: Account) : AccountSelectionIntent
    data object LoadAccounts : AccountSelectionIntent
    data object OnLogoutClicked : AccountSelectionIntent
}

sealed interface AccountSelectionEffect {
    data object NavigateToHome : AccountSelectionEffect
    data object NavigateToLogin : AccountSelectionEffect
}

class AccountSelectionViewModel(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val sessionManager: SessionManager,
    private val snackBarManager: SnackBarManager
) : ViewModel() {
    private val _state = MutableStateFlow(AccountSelectionState())
    val state: StateFlow<AccountSelectionState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<AccountSelectionEffect>()
    val effects: SharedFlow<AccountSelectionEffect> = _effects.asSharedFlow()

    init {
        onIntent(AccountSelectionIntent.LoadAccounts)
    }

    fun onIntent(intent: AccountSelectionIntent) {
        when (intent) {
            is AccountSelectionIntent.OnSearchQueryChanged -> {
                _state.update { 
                    val filtered = if (intent.query.isBlank()) {
                        it.accounts
                    } else {
                        it.accounts.filter { account ->
                            account.name.contains(intent.query, ignoreCase = true) ||
                                    account.email.contains(intent.query, ignoreCase = true)
                        }
                    }
                    it.copy(searchQuery = intent.query, filteredAccounts = filtered) 
                }
            }
            is AccountSelectionIntent.OnAccountSelected -> {
                viewModelScope.launch {
                    sessionManager.saveSelectedAccountId(intent.account.id)
                    _effects.emit(AccountSelectionEffect.NavigateToHome)
                }
            }
            AccountSelectionIntent.LoadAccounts -> {
                loadAccounts()
            }
            AccountSelectionIntent.OnLogoutClicked -> {
                logout()
            }
        }
    }

    private fun loadAccounts() {
        viewModelScope.launch {
            _state.update { it.copy(status = RequestStatus.LOADING, error = null) }
            getAccountsUseCase()
                .onSuccess { accounts ->
                    _state.update { 
                        it.copy(
                            status = RequestStatus.SUCCESS, 
                            accounts = accounts, 
                            filteredAccounts = accounts 
                        ) 
                    }
                }
                .onFailure { error ->
                    val errorMessage = if (error is AppFailure) {
                        error.message ?: "Erro ao carregar contas"
                    } else {
                        error.message ?: "Erro desconhecido"
                    }
                    _state.update { it.copy(status = RequestStatus.ERROR, error = errorMessage) }
                }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _effects.emit(AccountSelectionEffect.NavigateToLogin)
        }
    }
}

package br.com.gucalabs.arqhub.features.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.GetMeUseCase
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val user: User? = null,
    val status: RequestStatus = RequestStatus.IDLE,
    val error: String? = null
)

sealed interface ProfileIntent {
    data object LoadProfile : ProfileIntent
    data object OnLogoutClicked : ProfileIntent
    data object OnDeleteAccountClicked : ProfileIntent
}

sealed interface ProfileEffect {
    data object NavigateToLogin : ProfileEffect
    data object NavigateBack : ProfileEffect
}

class ProfileViewModel(
    private val getMeUseCase: GetMeUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<ProfileEffect>()
    val effects: SharedFlow<ProfileEffect> = _effects.asSharedFlow()

    init {
        loadProfile()
    }

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.LoadProfile -> loadProfile()
            ProfileIntent.OnLogoutClicked -> logout()
            ProfileIntent.OnDeleteAccountClicked -> {
                // Not implemented in request, but visible in UI
            }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(status = RequestStatus.LOADING, error = null) }
            getMeUseCase()
                .onSuccess { user ->
                    _state.update { it.copy(status = RequestStatus.SUCCESS, user = user) }
                }
                .onFailure { error ->
                    _state.update { 
                        it.copy(
                            status = RequestStatus.ERROR, 
                            error = error.message ?: "Erro ao carregar perfil"
                        ) 
                    }
                }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            val refreshToken = sessionManager.refreshToken.firstOrNull()
            if (refreshToken != null) {
                logoutUseCase(refreshToken)
            }
            sessionManager.clearSession()
            _effects.emit(ProfileEffect.NavigateToLogin)
        }
    }
}

package br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.domain.model.AppFailure
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.GetUserByIdUseCase
import br.com.gucalabs.arqhub.features.home.domain.model.Farm
import br.com.gucalabs.arqhub.features.home.domain.usecase.GetFarmsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserDetailState(
    val user: User? = null,
    val userStatus: RequestStatus = RequestStatus.IDLE,
    val userError: String? = null,
    
    val userFarms: List<Farm> = emptyList(),
    val farmsStatus: RequestStatus = RequestStatus.IDLE
)

sealed interface UserDetailIntent {
    data class LoadUser(val userId: String) : UserDetailIntent
    data object OnEditClicked : UserDetailIntent
    data object OnDeleteClicked : UserDetailIntent
}

class UserDetailViewModel(
    private val getUserByIdUseCase: GetUserByIdUseCase,
    private val getFarmsUseCase: GetFarmsUseCase // Assuming we show farms user has access to
) : ViewModel() {
    private val _state = MutableStateFlow(UserDetailState())
    val state: StateFlow<UserDetailState> = _state.asStateFlow()

    fun onIntent(intent: UserDetailIntent) {
        when (intent) {
            is UserDetailIntent.LoadUser -> loadUser(intent.userId)
            UserDetailIntent.OnEditClicked -> {}
            UserDetailIntent.OnDeleteClicked -> {}
        }
    }

    private fun loadUser(userId: String) {
        viewModelScope.launch {
            _state.update { it.copy(userStatus = RequestStatus.LOADING, userError = null) }
            getUserByIdUseCase(userId)
                .onSuccess { user ->
                    _state.update { it.copy(userStatus = RequestStatus.SUCCESS, user = user) }
                    loadUserFarms()
                }
                .onFailure { error ->
                    val errorMessage = if (error is AppFailure) {
                        error.message ?: "Erro ao carregar detalhes"
                    } else {
                        error.message ?: "Erro desconhecido"
                    }
                    _state.update { it.copy(userStatus = RequestStatus.ERROR, userError = errorMessage) }
                }
        }
    }

    private fun loadUserFarms() {
        // Logic to load specific farms for this user
        // For now using the mock behavior of Review screen
        viewModelScope.launch {
            _state.update { it.copy(farmsStatus = RequestStatus.LOADING) }
            getFarmsUseCase()
                .onSuccess { farms ->
                    _state.update { it.copy(farmsStatus = RequestStatus.SUCCESS, userFarms = farms) }
                }
        }
    }
}

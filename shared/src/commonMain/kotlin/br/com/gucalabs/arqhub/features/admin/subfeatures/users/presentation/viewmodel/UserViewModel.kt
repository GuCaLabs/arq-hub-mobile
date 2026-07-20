package br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.domain.model.AppFailure
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.model.User
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.GetUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class UserFilter {
    ALL, NORMAL, ADMIN, NO_AREA, INACTIVE
}

data class UserState(
    val users: List<User> = emptyList(),
    val filteredUsers: List<User> = emptyList(),
    val status: RequestStatus = RequestStatus.IDLE,
    val searchQuery: String = "",
    val selectedFilter: UserFilter = UserFilter.ALL,
    val error: String? = null
)

sealed interface UserIntent {
    data object LoadUsers : UserIntent
    data class OnSearchQueryChanged(val query: String) : UserIntent
    data class OnFilterSelected(val filter: UserFilter) : UserIntent
    data class OnUserClicked(val user: User) : UserIntent
    data object OnAddUserClicked : UserIntent
}

class UserViewModel(
    private val getUsersUseCase: GetUsersUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(UserState())
    val state: StateFlow<UserState> = _state.asStateFlow()

    init {
        onIntent(UserIntent.LoadUsers)
    }

    fun onIntent(intent: UserIntent) {
        when (intent) {
            UserIntent.LoadUsers -> loadUsers()
            is UserIntent.OnSearchQueryChanged -> {
                _state.update { it.copy(searchQuery = intent.query) }
                applyFilters()
            }
            is UserIntent.OnFilterSelected -> {
                _state.update { it.copy(selectedFilter = intent.filter) }
                applyFilters()
            }
            is UserIntent.OnUserClicked -> {}
            UserIntent.OnAddUserClicked -> {}
        }
    }

    private fun loadUsers() {
        viewModelScope.launch {
            _state.update { it.copy(status = RequestStatus.LOADING, error = null) }
            getUsersUseCase()
                .onSuccess { users ->
                    _state.update { 
                        it.copy(
                            status = RequestStatus.SUCCESS, 
                            users = users
                        ) 
                    }
                    applyFilters()
                }
                .onFailure { error ->
                    val errorMessage = if (error is AppFailure) {
                        error.message ?: "Erro ao carregar usuários"
                    } else {
                        error.message ?: "Erro desconhecido"
                    }
                    _state.update { it.copy(status = RequestStatus.ERROR, error = errorMessage) }
                }
        }
    }

    private fun applyFilters() {
        val current = _state.value
        val filtered = current.users.filter { user ->
            val matchesSearch = user.name.contains(current.searchQuery, ignoreCase = true) ||
                    user.email.contains(current.searchQuery, ignoreCase = true)
            
            val matchesFilter = when (current.selectedFilter) {
                UserFilter.ALL -> true
                UserFilter.NORMAL -> user.role == UserRole.USER
                UserFilter.ADMIN -> user.role == UserRole.SUPER_ADMIN || user.role == UserRole.ADMIN
                UserFilter.NO_AREA -> true // Implementation pending
                UserFilter.INACTIVE -> !user.isActive
            }
            
            matchesSearch && matchesFilter
        }
        _state.update { it.copy(filteredUsers = filtered) }
    }
}

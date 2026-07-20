package br.com.gucalabs.arqhub.features.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.domain.model.AppFailure
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.home.domain.model.Farm
import br.com.gucalabs.arqhub.features.home.domain.usecase.GetFarmsUseCase
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val farms: List<Farm> = emptyList(),
    val status: RequestStatus = RequestStatus.IDLE,
    val error: String? = null,
    val selectedFarm: Farm? = null
)

sealed interface HomeIntent {
    data object LoadFarms : HomeIntent
    data class OnFarmSelected(val farm: Farm) : HomeIntent
    data object OnFarmSelectorClicked : HomeIntent
    data object OnAdminClicked : HomeIntent
    data object OnProfileClicked : HomeIntent
    data object OnLogoutClicked : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToLogin : HomeEffect
    data object NavigateToAdmin : HomeEffect
    data object NavigateToFarmSelection : HomeEffect
    data object NavigateToProfile : HomeEffect
}

class HomeViewModel(
    private val getFarmsUseCase: GetFarmsUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<HomeEffect>()
    val effects: SharedFlow<HomeEffect> = _effects.asSharedFlow()

    val userName = sessionManager.userName
    val userEmail = sessionManager.userEmail

    init {
        onIntent(HomeIntent.LoadFarms)
        observeSelectedFarm()
    }

    private fun observeSelectedFarm() {
        sessionManager.selectedFarmId
            .distinctUntilChanged()
            .onEach { id ->
                val farm = _state.value.farms.find { it.id == id }
                if (farm != null) {
                    _state.update { it.copy(selectedFarm = farm) }
                }
                // When farm changes, we might want to reload other home data
                // For now, let's just log or trigger a reload if needed
                // reloadHomeData() 
            }
            .launchIn(viewModelScope)
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.LoadFarms -> loadFarms()
            is HomeIntent.OnFarmSelected -> {
                viewModelScope.launch {
                    sessionManager.saveSelectedFarmId(intent.farm.id)
                    _state.update { it.copy(selectedFarm = intent.farm) }
                }
            }
            HomeIntent.OnFarmSelectorClicked -> {
                viewModelScope.launch {
                    if ((_state.value.farms.size) > 1) {
                        _effects.emit(HomeEffect.NavigateToFarmSelection)
                    }
                }
            }
            HomeIntent.OnAdminClicked -> {
                viewModelScope.launch {
                    _effects.emit(HomeEffect.NavigateToAdmin)
                }
            }
            HomeIntent.OnProfileClicked -> {
                viewModelScope.launch {
                    _effects.emit(HomeEffect.NavigateToProfile)
                }
            }
            HomeIntent.OnLogoutClicked -> logout()
        }
    }

    private fun loadFarms() {
        viewModelScope.launch {
            _state.update { it.copy(status = RequestStatus.LOADING, error = null) }
            val savedFarmId = sessionManager.selectedFarmId.firstOrNull()
            
            getFarmsUseCase()
                .onSuccess { farms ->
                    val selectedFarm = farms.find { it.id == savedFarmId } ?: farms.firstOrNull()
                    
                    _state.update {
                        it.copy(
                            status = RequestStatus.SUCCESS,
                            farms = farms,
                            selectedFarm = selectedFarm
                        )
                    }
                    
                    if (savedFarmId == null && selectedFarm != null) {
                        sessionManager.saveSelectedFarmId(selectedFarm.id)
                    }
                }
                .onFailure { error ->
                    val errorMessage = if (error is AppFailure) {
                        error.message ?: "Erro ao carregar fazendas"
                    } else {
                        error.message ?: "Erro desconhecido"
                    }
                    _state.update { it.copy(status = RequestStatus.ERROR, error = errorMessage) }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            val refreshToken = sessionManager.refreshToken.firstOrNull()
            if (refreshToken != null) {
                logoutUseCase(refreshToken)
            }
            sessionManager.clearSession()
            _effects.emit(HomeEffect.NavigateToLogin)
        }
    }
}

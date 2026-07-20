package br.com.gucalabs.arqhub.features.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.domain.model.AppFailure
import br.com.gucalabs.arqhub.core.presentation.manager.SnackBarManager
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.home.domain.model.Farm
import br.com.gucalabs.arqhub.features.home.domain.usecase.GetFarmsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FarmSelectionState(
    val farms: List<Farm> = emptyList(),
    val filteredFarms: List<Farm> = emptyList(),
    val status: RequestStatus = RequestStatus.IDLE,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedFarm: Farm? = null
)

sealed interface FarmSelectionIntent {
    data object LoadFarms : FarmSelectionIntent
    data class OnSearchQueryChanged(val query: String) : FarmSelectionIntent
    data class OnFarmSelected(val farm: Farm) : FarmSelectionIntent
}

sealed interface FarmSelectionEffect {
    data object NavigateBack : FarmSelectionEffect
}

class FarmSelectionViewModel(
    private val getFarmsUseCase: GetFarmsUseCase,
    private val sessionManager: SessionManager,
    private val snackBarManager: SnackBarManager
) : ViewModel() {

    private val _state = MutableStateFlow(FarmSelectionState())
    val state: StateFlow<FarmSelectionState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<FarmSelectionEffect>()
    val effects: SharedFlow<FarmSelectionEffect> = _effects.asSharedFlow()

    init {
        loadFarms()
    }

    fun onIntent(intent: FarmSelectionIntent) {
        when (intent) {
            FarmSelectionIntent.LoadFarms -> loadFarms()
            is FarmSelectionIntent.OnSearchQueryChanged -> {
                _state.update { 
                    val filtered = if (intent.query.isBlank()) {
                        it.farms
                    } else {
                        it.farms.filter { farm -> 
                            farm.name.contains(intent.query, ignoreCase = true)
                        }
                    }
                    it.copy(searchQuery = intent.query, filteredFarms = filtered)
                }
            }
            is FarmSelectionIntent.OnFarmSelected -> {
                viewModelScope.launch {
                    sessionManager.saveSelectedFarmId(intent.farm.id)
                    snackBarManager.showSuccess("Área alterada para ${intent.farm.name}")
                    _effects.emit(FarmSelectionEffect.NavigateBack)
                }
            }
        }
    }

    private fun loadFarms() {
        viewModelScope.launch {
            _state.update { it.copy(status = RequestStatus.LOADING, error = null) }
            val selectedFarmId = sessionManager.selectedFarmId.firstOrNull()
            getFarmsUseCase()
                .onSuccess { farms ->
                    _state.update {
                        it.copy(
                            status = RequestStatus.SUCCESS,
                            farms = farms,
                            filteredFarms = farms,
                            selectedFarm = farms.find { farm -> farm.id == selectedFarmId }
                        )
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
}

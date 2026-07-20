package br.com.gucalabs.arqhub.features.admin.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdminState(
    val areasCount: Int = 16,
    val usersCount: Int = 32,
    val stationsCount: Int = 10,
)

sealed interface AdminIntent {
    data object OnBackClicked : AdminIntent
    data object OnCreateUserClicked : AdminIntent
    data object OnCreateTariffClicked : AdminIntent
    data object OnUsersManagementClicked : AdminIntent
    data object OnTariffsManagementClicked : AdminIntent
    data object OnStationsManagementClicked : AdminIntent
    data object OnControllersManagementClicked : AdminIntent
}

class AdminViewModel : ViewModel() {
    private val _state = MutableStateFlow(AdminState())
    val state: StateFlow<AdminState> = _state.asStateFlow()

    fun onIntent(intent: AdminIntent) {
        when (intent) {
            AdminIntent.OnBackClicked -> {}
            AdminIntent.OnCreateUserClicked -> {}
            AdminIntent.OnCreateTariffClicked -> {}
            AdminIntent.OnUsersManagementClicked -> {}
            AdminIntent.OnTariffsManagementClicked -> {}
            AdminIntent.OnStationsManagementClicked -> {}
            AdminIntent.OnControllersManagementClicked -> {}
        }
    }
}

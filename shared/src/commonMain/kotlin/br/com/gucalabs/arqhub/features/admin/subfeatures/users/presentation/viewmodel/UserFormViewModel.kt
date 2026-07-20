package br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.domain.model.AppFailure
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.presentation.manager.SnackBarManager
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.model.request.CreateUserRequest
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.CreateUserUseCase
import br.com.gucalabs.arqhub.features.home.domain.model.Farm
import br.com.gucalabs.arqhub.features.home.domain.usecase.GetFarmsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class UserFormStep(val stepNumber: Int) {
    BASIC_INFO(1),
    ACCESS_PROFILE(2),
    AREAS(3),
    REVIEW(4)
}

data class UserFormState(
    val currentStep: UserFormStep = UserFormStep.BASIC_INFO,
    // Basic Info
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",

    // Access Profile
    val selectedRole: UserRole? = null,

    // Areas
    val availableFarms: List<Farm> = emptyList(),
    val selectedFarmsIds: Set<String> = emptySet(),
    val farmsSearchQuery: String = "",
    val farmsStatus: RequestStatus = RequestStatus.IDLE,
    val farmsError: String? = null,

    // Validation
    val isBasicInfoValid: Boolean = false,
    val isAccessProfileValid: Boolean = false,
    val isAreasValid: Boolean = true,

    // Submission Status
    val submissionStatus: RequestStatus = RequestStatus.IDLE,
    val submissionError: String? = null
) {
    val filteredFarms: List<Farm>
        get() = availableFarms.filter { it.name.contains(farmsSearchQuery, ignoreCase = true) }

    val selectedFarms: List<Farm>
        get() = availableFarms.filter { selectedFarmsIds.contains(it.id) }
}

sealed interface UserFormIntent {
    data class OnNameChanged(val name: String) : UserFormIntent
    data class OnEmailChanged(val email: String) : UserFormIntent
    data class OnPhoneChanged(val phone: String) : UserFormIntent
    data class OnPasswordChanged(val password: String) : UserFormIntent
    data class OnPasswordConfirmationChanged(val confirmation: String) : UserFormIntent
    data class OnRoleSelected(val role: UserRole) : UserFormIntent

    // Areas
    data class OnFarmSearchQueryChanged(val query: String) : UserFormIntent
    data class OnFarmToggle(val farmId: String) : UserFormIntent
    data object LoadFarms : UserFormIntent

    data object OnNextClicked : UserFormIntent
    data object OnBackClicked : UserFormIntent
    data object OnSubmitClicked : UserFormIntent
}

sealed interface UserFormEffect {
    data object NavigateBack : UserFormEffect
}

class UserFormViewModel(
    private val getFarmsUseCase: GetFarmsUseCase,
    private val createUserUseCase: CreateUserUseCase,
    private val snackBarManager: SnackBarManager
) : ViewModel() {
    private val _state = MutableStateFlow(UserFormState())
    val state: StateFlow<UserFormState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<UserFormEffect>()
    val effects: SharedFlow<UserFormEffect> = _effects.asSharedFlow()

    fun onIntent(intent: UserFormIntent) {
        when (intent) {
            is UserFormIntent.OnNameChanged -> {
                _state.update { it.copy(name = intent.name) }
                validateBasicInfo()
            }

            is UserFormIntent.OnEmailChanged -> {
                _state.update { it.copy(email = intent.email) }
                validateBasicInfo()
            }

            is UserFormIntent.OnPhoneChanged -> {
                _state.update { it.copy(phone = intent.phone) }
                validateBasicInfo()
            }

            is UserFormIntent.OnPasswordChanged -> {
                _state.update { it.copy(password = intent.password) }
                validateBasicInfo()
            }

            is UserFormIntent.OnPasswordConfirmationChanged -> {
                _state.update { it.copy(passwordConfirmation = intent.confirmation) }
                validateBasicInfo()
            }

            is UserFormIntent.OnRoleSelected -> {
                _state.update { it.copy(selectedRole = intent.role, isAccessProfileValid = true) }
            }

            is UserFormIntent.OnFarmSearchQueryChanged -> {
                _state.update { it.copy(farmsSearchQuery = intent.query) }
            }

            is UserFormIntent.OnFarmToggle -> {
                _state.update {
                    val currentSelected = it.selectedFarmsIds
                    val newSelected = if (currentSelected.contains(intent.farmId)) {
                        currentSelected - intent.farmId
                    } else {
                        currentSelected + intent.farmId
                    }
                    it.copy(selectedFarmsIds = newSelected)
                }
            }

            UserFormIntent.LoadFarms -> loadFarms()
            UserFormIntent.OnNextClicked -> moveToNextStep()
            UserFormIntent.OnBackClicked -> moveToPreviousStep()
            UserFormIntent.OnSubmitClicked -> submitForm()
        }
    }

    private fun loadFarms() {
        viewModelScope.launch {
            _state.update { it.copy(farmsStatus = RequestStatus.LOADING, farmsError = null) }
            getFarmsUseCase()
                .onSuccess { farms ->
                    _state.update {
                        it.copy(
                            farmsStatus = RequestStatus.SUCCESS,
                            availableFarms = farms
                        )
                    }
                }
                .onFailure { error ->
                    val errorMessage = if (error is AppFailure) {
                        error.message ?: "Erro ao carregar áreas"
                    } else {
                        error.message ?: "Erro desconhecido"
                    }
                    _state.update {
                        it.copy(
                            farmsStatus = RequestStatus.ERROR,
                            farmsError = errorMessage
                        )
                    }
                }
        }
    }

    private fun validateBasicInfo() {
        val current = _state.value
        val isValid = current.name.isNotBlank() &&
                current.email.contains("@") &&
                current.phone.length >= 10 &&
                current.password.isNotBlank() &&
                current.password == current.passwordConfirmation
        _state.update { it.copy(isBasicInfoValid = isValid) }
    }

    private fun moveToNextStep() {
        val currentStep = _state.value.currentStep
        val nextStep = when (currentStep) {
            UserFormStep.BASIC_INFO -> UserFormStep.ACCESS_PROFILE
            UserFormStep.ACCESS_PROFILE -> {
                onIntent(UserFormIntent.LoadFarms)
                UserFormStep.AREAS
            }

            UserFormStep.AREAS -> UserFormStep.REVIEW
            UserFormStep.REVIEW -> UserFormStep.REVIEW
        }
        _state.update { it.copy(currentStep = nextStep) }
    }

    private fun moveToPreviousStep() {
        val prevStep = when (_state.value.currentStep) {
            UserFormStep.BASIC_INFO -> UserFormStep.BASIC_INFO
            UserFormStep.ACCESS_PROFILE -> UserFormStep.BASIC_INFO
            UserFormStep.AREAS -> UserFormStep.ACCESS_PROFILE
            UserFormStep.REVIEW -> UserFormStep.AREAS
        }
        _state.update { it.copy(currentStep = prevStep) }
    }

    private fun submitForm() {
        val current = _state.value
        viewModelScope.launch {
            _state.update {
                it.copy(
                    submissionStatus = RequestStatus.LOADING,
                    submissionError = null
                )
            }

            val request = CreateUserRequest(
                name = current.name,
                email = current.email,
                phone = current.phone,
                password = current.password,
                passwordConfirmation = current.passwordConfirmation,
                role = current.selectedRole?.value ?: UserRole.USER.value,
                farmIds = current.selectedFarmsIds.toList()
            )

            createUserUseCase(request)
                .onSuccess {
                    _state.update { it.copy(submissionStatus = RequestStatus.SUCCESS) }
                    _effects.emit(UserFormEffect.NavigateBack)
                    snackBarManager.showSuccess(
                        title = "Usuário criado",
                        message = "O usuário foi criado com sucesso."
                    )
                }
                .onFailure { error ->
                    val errorMessage = if (error is AppFailure) {
                        error.message ?: "Erro ao criar usuário"
                    } else {
                        error.message ?: "Erro desconhecido"
                    }
                    _state.update {
                        it.copy(
                            submissionStatus = RequestStatus.ERROR,
                            submissionError = errorMessage
                        )
                    }
                    snackBarManager.showError(errorMessage)
                }
        }
    }
}

package br.com.gucalabs.arqhub.features.login.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.domain.auth.GoogleAuthManager
import br.com.gucalabs.arqhub.core.domain.model.AppFailure
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.presentation.manager.SnackBarManager
import br.com.gucalabs.arqhub.core.presentation.state.RequestStatus
import br.com.gucalabs.arqhub.core.utils.JwtDecoder
import br.com.gucalabs.arqhub.core.utils.validation.Validator
import br.com.gucalabs.arqhub.features.login.data.model.response.LoginResponse
import br.com.gucalabs.arqhub.features.login.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginState(
    val email: String = "",
    val password: String = "",
    val status: RequestStatus = RequestStatus.IDLE,
    val error: String? = null,
    val loginResponse: LoginResponse? = null,
) {
    val isFormValid: Boolean
        get() = Validator.isValidEmail(email) && Validator.isValidPassword(password)
}

sealed interface LoginIntent {
    data class OnEmailChanged(val email: String) : LoginIntent
    data class OnPasswordChanged(val password: String) : LoginIntent
    data object OnLoginClicked : LoginIntent
    data object OnGoogleLoginClicked : LoginIntent
}

sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data object NavigateToAccountSelection : LoginEffect
    data object NavigateToOnboarding : LoginEffect
}

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val snackBarManager: SnackBarManager,
    private val sessionManager: SessionManager,
    private val googleAuthManager: GoogleAuthManager
) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()
    private val _effects = MutableSharedFlow<LoginEffect>()
    val effects: SharedFlow<LoginEffect> = _effects.asSharedFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.OnEmailChanged -> {
                _state.update { it.copy(email = intent.email, status = RequestStatus.IDLE, error = null) }
            }

            is LoginIntent.OnPasswordChanged -> {
                _state.update { it.copy(password = intent.password, status = RequestStatus.IDLE, error = null) }
            }

            LoginIntent.OnLoginClicked -> {
                login()
            }

            LoginIntent.OnGoogleLoginClicked -> {
                startGoogleLogin()
            }
        }
    }

    private fun startGoogleLogin() {
        viewModelScope.launch {
            _state.update { it.copy(status = RequestStatus.LOADING, error = null) }
            googleAuthManager.signIn()
                .onSuccess { result ->
                    if (result.idToken != null) {
                        loginWithGoogle(result.idToken, result.accessToken)
                    } else {
                        handleLoginFailure(Exception("Falha ao obter ID Token do Google"))
                    }
                }
                .onFailure { error ->
                    handleLoginFailure(error)
                }
        }
    }

    private fun loginWithGoogle(idToken: String, accessToken: String?) {
        viewModelScope.launch {
            loginUseCase.googleLogin(idToken, accessToken)
                .onSuccess { response ->
                    handleLoginSuccess(response)
                }.onFailure { error ->
                    handleLoginFailure(error)
                }
        }
    }

    private fun login() {
        val currentState = _state.value
        if (!currentState.isFormValid) return

        viewModelScope.launch {
            _state.update { it.copy(status = RequestStatus.LOADING, error = null) }

            loginUseCase(currentState.email, currentState.password)
                .onSuccess { response ->
                    handleLoginSuccess(response)
                }.onFailure { error ->
                    handleLoginFailure(error)
                }
        }
    }

    private suspend fun handleLoginSuccess(response: LoginResponse) {
        _state.update { it.copy(status = RequestStatus.SUCCESS, loginResponse = response) }

        val onboardingCompleted = sessionManager.onboardingCompleted.firstOrNull() ?: false
        if (!onboardingCompleted) {
            _effects.emit(LoginEffect.NavigateToOnboarding)
            return
        }

        val role = UserRole.fromValue(JwtDecoder.decode(response.accessToken)?.role)
        if (role == UserRole.SUPER_ADMIN) {
            _effects.emit(LoginEffect.NavigateToAccountSelection)
        } else {
            _effects.emit(LoginEffect.NavigateToHome)
        }
    }

    private fun handleLoginFailure(error: Throwable) {
        val errorMessage = if (error is AppFailure) {
            error.message ?: "Erro ao realizar login"
        } else {
            error.message ?: "Erro desconhecido"
        }
        _state.update { it.copy(status = RequestStatus.ERROR, error = errorMessage) }
        viewModelScope.launch {
            snackBarManager.showError(errorMessage)
        }
    }
}

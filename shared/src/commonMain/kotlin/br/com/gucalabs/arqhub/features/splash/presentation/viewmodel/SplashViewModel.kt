package br.com.gucalabs.arqhub.features.splash.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.utils.JwtDecoder
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

sealed interface SplashEffect {
    data object NavigateToLogin : SplashEffect
    data object NavigateToHome : SplashEffect
    data object NavigateToAccountSelection : SplashEffect
    data object NavigateToOnboarding : SplashEffect
}

class SplashViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _effects = MutableSharedFlow<SplashEffect>()
    val effects: SharedFlow<SplashEffect> = _effects.asSharedFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            delay(duration = 1500.milliseconds)
            
            val token = sessionManager.token.firstOrNull()
            if (token != null) {
                val onboardingCompleted = sessionManager.onboardingCompleted.firstOrNull() ?: false
                if (!onboardingCompleted) {
                    _effects.emit(SplashEffect.NavigateToOnboarding)
                    return@launch
                }

                val role = UserRole.fromValue(JwtDecoder.decode(token)?.role)
                if (role == UserRole.SUPER_ADMIN) {
                    _effects.emit(SplashEffect.NavigateToAccountSelection)
                } else {
                    _effects.emit(SplashEffect.NavigateToHome)
                }
            } else {
                _effects.emit(SplashEffect.NavigateToLogin)
            }
        }
    }
}

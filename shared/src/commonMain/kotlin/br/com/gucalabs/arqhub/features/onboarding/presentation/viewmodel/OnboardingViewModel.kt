package br.com.gucalabs.arqhub.features.onboarding.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.gucalabs.arqhub.core.data.storage.SessionManager
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.utils.JwtDecoder
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

sealed interface OnboardingEffect {
    data object NavigateToHome : OnboardingEffect
    data object NavigateToAccountSelection : OnboardingEffect
}

class OnboardingViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _effects = MutableSharedFlow<OnboardingEffect>()
    val effects: SharedFlow<OnboardingEffect> = _effects.asSharedFlow()

    fun completeOnboarding() {
        viewModelScope.launch {
            sessionManager.completeOnboarding()
            
            val token = sessionManager.token.firstOrNull()
            val role = token?.let { UserRole.fromValue(JwtDecoder.decode(it)?.role) }
            
            if (role == UserRole.SUPER_ADMIN) {
                _effects.emit(OnboardingEffect.NavigateToAccountSelection)
            } else {
                _effects.emit(OnboardingEffect.NavigateToHome)
            }
        }
    }
}

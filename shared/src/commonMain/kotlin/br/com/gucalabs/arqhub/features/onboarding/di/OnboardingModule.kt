package br.com.gucalabs.arqhub.features.onboarding.di

import br.com.gucalabs.arqhub.features.onboarding.presentation.viewmodel.OnboardingViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val onboardingModule = module {
    viewModelOf(::OnboardingViewModel)
}

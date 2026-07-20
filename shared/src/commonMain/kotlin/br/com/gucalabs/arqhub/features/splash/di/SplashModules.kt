package br.com.gucalabs.arqhub.features.splash.di

import br.com.gucalabs.arqhub.features.splash.presentation.viewmodel.SplashViewModel
import org.koin.dsl.module

val splashModule =
    module {
        factory { SplashViewModel(get()) }
    }

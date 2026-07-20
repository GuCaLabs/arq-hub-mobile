package br.com.gucalabs.arqhub.features.profile.di

import br.com.gucalabs.arqhub.features.profile.presentation.viewmodel.ProfileViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val profileModule = module {
    viewModelOf(::ProfileViewModel)
}

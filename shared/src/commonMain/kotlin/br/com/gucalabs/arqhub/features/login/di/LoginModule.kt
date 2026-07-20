package br.com.gucalabs.arqhub.features.login.di

import br.com.gucalabs.arqhub.features.login.data.repository.LoginRepositoryImpl
import br.com.gucalabs.arqhub.features.login.data.service.LoginService
import br.com.gucalabs.arqhub.features.login.domain.repository.LoginRepository
import br.com.gucalabs.arqhub.features.login.domain.usecase.LoginUseCase
import br.com.gucalabs.arqhub.features.login.presentation.viewmodel.LoginViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val loginModule =
    module {
        single { LoginService(get()) }
        single<LoginRepository> { LoginRepositoryImpl(get(), get()) }
        factory { LoginUseCase(get()) }
        viewModelOf(::LoginViewModel)
    }

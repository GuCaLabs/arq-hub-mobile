package br.com.gucalabs.arqhub.features.admin.subfeatures.users.di

import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.repository.UserRepositoryImpl
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.data.service.UserService
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.repository.UserRepository
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.CreateUserUseCase
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.GetMeUseCase
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.LogoutUseCase
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.GetUserByIdUseCase
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.domain.usecase.GetUsersUseCase
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserDetailViewModel
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserFormViewModel
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.viewmodel.UserViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val userModule = module {
    single { UserService(get()) }
    factoryOf(::UserRepositoryImpl) bind UserRepository::class
    factoryOf(::GetUsersUseCase)
    factoryOf(::GetUserByIdUseCase)
    factoryOf(::GetMeUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::CreateUserUseCase)
    viewModelOf(::UserViewModel)
    viewModelOf(::UserFormViewModel)
    viewModelOf(::UserDetailViewModel)
}

package br.com.gucalabs.arqhub.features.home.di

import br.com.gucalabs.arqhub.features.home.data.repository.FarmRepositoryImpl
import br.com.gucalabs.arqhub.features.home.data.service.FarmService
import br.com.gucalabs.arqhub.features.home.domain.repository.FarmRepository
import br.com.gucalabs.arqhub.features.home.domain.usecase.GetFarmsUseCase
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.FarmSelectionViewModel
import br.com.gucalabs.arqhub.features.home.presentation.viewmodel.HomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule = module {
    single { FarmService(get()) }
    factoryOf(::FarmRepositoryImpl) bind FarmRepository::class
    factoryOf(::GetFarmsUseCase)
    viewModelOf(::HomeViewModel)
    viewModelOf(::FarmSelectionViewModel)
}

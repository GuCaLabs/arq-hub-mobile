package br.com.gucalabs.arqhub.features.account_selection.di

import br.com.gucalabs.arqhub.features.account_selection.data.repository.AccountSelectionRepositoryImpl
import br.com.gucalabs.arqhub.features.account_selection.data.service.AccountSelectionService
import br.com.gucalabs.arqhub.features.account_selection.domain.repository.AccountSelectionRepository
import br.com.gucalabs.arqhub.features.account_selection.domain.usecase.GetAccountsUseCase
import br.com.gucalabs.arqhub.features.account_selection.presentation.viewmodel.AccountSelectionViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val accountSelectionModule = module {
    factoryOf(::AccountSelectionService)
    factoryOf(::AccountSelectionRepositoryImpl) bind AccountSelectionRepository::class
    factoryOf(::GetAccountsUseCase)
    viewModelOf(::AccountSelectionViewModel)
}

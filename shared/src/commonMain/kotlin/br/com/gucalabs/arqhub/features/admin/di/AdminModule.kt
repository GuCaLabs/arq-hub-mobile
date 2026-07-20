package br.com.gucalabs.arqhub.features.admin.di

import br.com.gucalabs.arqhub.features.admin.presentation.viewmodel.AdminViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val adminModule = module {
    viewModelOf(::AdminViewModel)
}

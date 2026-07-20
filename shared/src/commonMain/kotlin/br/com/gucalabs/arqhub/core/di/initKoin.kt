package br.com.gucalabs.arqhub.core.di

import br.com.gucalabs.arqhub.features.account_selection.di.accountSelectionModule
import br.com.gucalabs.arqhub.features.admin.di.adminModule
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.di.userModule
import br.com.gucalabs.arqhub.features.home.di.homeModule
import br.com.gucalabs.arqhub.features.login.di.loginModule
import br.com.gucalabs.arqhub.features.onboarding.di.onboardingModule
import br.com.gucalabs.arqhub.features.profile.di.profileModule
import br.com.gucalabs.arqhub.features.splash.di.splashModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            platformModule(),
            coreModule,
            splashModule,
            loginModule,
            homeModule,
            profileModule,
            onboardingModule,
            accountSelectionModule,
            adminModule,
            userModule
        )
    }
}

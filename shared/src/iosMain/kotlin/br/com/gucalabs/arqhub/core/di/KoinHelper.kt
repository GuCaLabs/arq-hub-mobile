package br.com.gucalabs.arqhub.core.di

import br.com.gucalabs.arqhub.core.domain.auth.IOSGoogleAuthManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

object KoinHelper : KoinComponent {
    fun getGoogleAuthManager(): IOSGoogleAuthManager = get()
}

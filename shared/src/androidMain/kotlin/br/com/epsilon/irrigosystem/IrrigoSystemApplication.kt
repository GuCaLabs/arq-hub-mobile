package br.com.gucalabs.arqhub

import android.app.Application
import br.com.gucalabs.arqhub.core.di.initKoin
import org.koin.android.ext.koin.androidContext

class ArqHubApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidContext(this@ArqHubApplication)
        }
    }
}
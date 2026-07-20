package br.com.gucalabs.arqhub.core.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import br.com.gucalabs.arqhub.core.utils.AndroidAppInfo
import br.com.gucalabs.arqhub.core.utils.AppInfo
import br.com.gucalabs.arqhub.core.domain.auth.AndroidGoogleAuthManager
import br.com.gucalabs.arqhub.core.domain.auth.GoogleAuthManager
import okio.Path.Companion.toPath
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual fun platformModule() = module {
    single<AppInfo> { AndroidAppInfo(androidContext()) }
    single<GoogleAuthManager> { AndroidGoogleAuthManager(androidContext()) }
    single {
        PreferenceDataStoreFactory.createWithPath(
            produceFile = {
                androidContext().filesDir.resolve("arq_hub.preferences_pb").absolutePath.toPath()
            }
        )
    }
}

package br.com.gucalabs.arqhub.core.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import br.com.gucalabs.arqhub.core.domain.auth.GoogleAuthManager
import br.com.gucalabs.arqhub.core.domain.auth.IOSGoogleAuthManager
import br.com.gucalabs.arqhub.core.utils.AppInfo
import br.com.gucalabs.arqhub.core.utils.IOSAppInfo
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual fun platformModule() = module {
    single<AppInfo> { IOSAppInfo() }
    single<IOSGoogleAuthManager> { IOSGoogleAuthManager() }
    single<GoogleAuthManager> { get<IOSGoogleAuthManager>() }
    single {
        PreferenceDataStoreFactory.createWithPath(
            produceFile = {
                val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
                    directory = NSDocumentDirectory,
                    inDomain = NSUserDomainMask,
                    appropriateForURL = null,
                    create = false,
                    error = null
                )
                (documentDirectory?.path + "/arq_hub.preferences_pb").toPath()
            }
        )
    }
}

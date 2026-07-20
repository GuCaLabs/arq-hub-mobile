package br.com.gucalabs.arqhub.core.utils

import platform.Foundation.NSBundle

class IOSAppInfo : AppInfo {
    override val version: String
        get() = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "1.0.0"
}

package br.com.gucalabs.arqhub.core.utils

import android.content.Context
import android.content.pm.PackageManager

class AndroidAppInfo(private val context: Context) : AppInfo {
    override val version: String
        get() = try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "-.-.-"
        } catch (e: PackageManager.NameNotFoundException) {
            "-.-.-"
        }
}

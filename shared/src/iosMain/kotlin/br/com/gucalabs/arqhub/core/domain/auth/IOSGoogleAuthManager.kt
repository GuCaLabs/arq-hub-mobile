package br.com.gucalabs.arqhub.core.domain.auth

import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

// Interface simples que o Swift consegue implementar ou usar
interface GoogleSignInCallback {
    fun onSuccess(result: GoogleSignInResult)
    fun onError(message: String)
}

class IOSGoogleAuthManager : GoogleAuthManager {
    private var handler: ((GoogleSignInCallback) -> Unit)? = null

    fun registerHandler(handler: (GoogleSignInCallback) -> Unit) {
        this.handler = handler
    }

    override suspend fun signIn(): Result<GoogleSignInResult> = suspendCoroutine { continuation ->
        val callback = object : GoogleSignInCallback {
            override fun onSuccess(result: GoogleSignInResult) {
                continuation.resume(Result.success(result))
            }

            override fun onError(message: String) {
                continuation.resume(Result.failure(Exception(message)))
            }
        }

        val currentHandler = handler
        if (currentHandler != null) {
            currentHandler(callback)
        } else {
            continuation.resume(Result.failure(Exception("Google Sign-In handler not registered")))
        }
    }

    override suspend fun signOut() {
        // Implementar se necessário
    }
}

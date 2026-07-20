package br.com.gucalabs.arqhub.core.domain.auth

data class GoogleSignInResult(
    val idToken: String?,
    val accessToken: String?,
    val displayName: String?,
    val email: String?
)

interface GoogleAuthManager {
    suspend fun signIn(): Result<GoogleSignInResult>
    suspend fun signOut()
}

package br.com.gucalabs.arqhub.core.domain.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidGoogleAuthManager(
    private val context: Context
) : GoogleAuthManager {

    private val credentialManager = CredentialManager.create(context)

    override suspend fun signIn(): Result<GoogleSignInResult> = withContext(Dispatchers.IO) {
        try {
            val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId("612339511399-ftp742p8qrp8em2hmah0u61861lk428r.apps.googleusercontent.com")
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential
            
            val googleIdTokenCredential = try {
                GoogleIdTokenCredential.createFrom(credential.data)
            } catch (e: Exception) {
                null
            }

            if (googleIdTokenCredential != null) {
                Result.success(
                    GoogleSignInResult(
                        idToken = googleIdTokenCredential.idToken,
                        accessToken = null,
                        displayName = googleIdTokenCredential.displayName,
                        email = googleIdTokenCredential.id
                    )
                )
            } else {
                Result.failure(Exception("Tipo de credencial inválida: ${credential.type}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }
}

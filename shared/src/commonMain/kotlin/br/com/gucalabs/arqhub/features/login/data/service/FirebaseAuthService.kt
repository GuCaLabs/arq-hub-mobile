package br.com.gucalabs.arqhub.features.login.data.service

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.GoogleAuthProvider
import dev.gitlive.firebase.auth.auth

class FirebaseAuthService {
    private val auth = Firebase.auth

    suspend fun signInWithEmailAndPassword(email: String, password: String): String? {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password)
            result.user?.getIdToken(forceRefresh = false)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun signInWithGoogle(idToken: String, accessToken: String?): String? {
        return try {
            val credential = GoogleAuthProvider.credential(idToken, accessToken)
            val result = auth.signInWithCredential(credential)
            result.user?.getIdToken(forceRefresh = false)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun signOut() {
        auth.signOut()
    }
    
    suspend fun getCurrentUserIdToken(): String? {
        return auth.currentUser?.getIdToken(forceRefresh = false)
    }
}

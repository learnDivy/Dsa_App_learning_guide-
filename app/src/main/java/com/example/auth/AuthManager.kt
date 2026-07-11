package com.example.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.CustomCredential
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

data class AuthState(
    val user: FirebaseUser? = null,
    val isLocalSimulation: Boolean = false,
    val localUsername: String = "Stellar Cadet",
    val error: String? = null,
    val isLoading: Boolean = false
)

object AuthManager {
    private const val TAG = "AuthManager"
    
    private val _authState = MutableStateFlow(AuthState(isLocalSimulation = true))
    val authState: StateFlow<AuthState> = _authState

    private var firebaseAuth: FirebaseAuth? = null

    init {
        try {
            // Attempt to initialize Firebase Auth safely
            firebaseAuth = FirebaseAuth.getInstance()
            val currentUser = firebaseAuth?.currentUser
            _authState.value = AuthState(
                user = currentUser,
                isLocalSimulation = firebaseAuth == null,
                localUsername = currentUser?.displayName ?: "Stellar Cadet"
            )
        } catch (e: Exception) {
            Log.w(TAG, "Firebase not fully configured. Running in Local Simulation Mode.", e)
            _authState.value = AuthState(isLocalSimulation = true, localUsername = "Cosmic CSE Cadet")
        }
    }

    // Modern Google Sign-In using Credential Manager API
    suspend fun signInWithGoogle(context: Context) {
        _authState.value = _authState.value.copy(isLoading = true, error = null)
        
        // If Firebase is not configured, we simulate a successful login in Local Simulation Mode!
        val auth = firebaseAuth
        if (auth == null) {
            _authState.value = AuthState(
                user = null,
                isLocalSimulation = true,
                localUsername = "Cosmic Grandmaster",
                isLoading = false
            )
            return
        }

        try {
            val credentialManager = CredentialManager.create(context)
            
            // Build Google ID Option (webClientId would normally go here)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId("YOUR_GOOGLE_WEB_CLIENT_ID_PLACEHOLDER")
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context, request)
            handleSignInResult(result, auth)
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            
            // Fallback: Enable Offline Simulation mode if credentials fail due to configuration
            _authState.value = _authState.value.copy(
                isLoading = false,
                isLocalSimulation = true,
                localUsername = "Offline Grandmaster",
                error = "Google Sign-In requires your Web Client ID to be configured. Entered Local Simulator Mode."
            )
        }
    }

    private suspend fun handleSignInResult(result: GetCredentialResponse, auth: FirebaseAuth) {
        val credential = result.credential
        
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                
                // Sign in with Firebase
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = auth.signInWithCredential(firebaseCredential).await()
                
                _authState.value = AuthState(
                    user = authResult.user,
                    isLocalSimulation = false,
                    localUsername = authResult.user?.displayName ?: "Stellar Cadet"
                )
            } catch (e: Exception) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = "Firebase link failed: ${e.localizedMessage}"
                )
            }
        } else {
            _authState.value = _authState.value.copy(
                isLoading = false,
                error = "Unsupported credential returned from system."
            )
        }
    }

    fun signOut() {
        try {
            firebaseAuth?.signOut()
        } catch (e: Exception) {
            Log.e(TAG, "Sign out error", e)
        }
        _authState.value = AuthState(isLocalSimulation = true, localUsername = "Cosmic CSE Cadet")
    }

    fun toggleOfflineMode() {
        val current = _authState.value
        if (current.isLocalSimulation) {
            _authState.value = current.copy(isLocalSimulation = false, localUsername = current.user?.displayName ?: "Guest Gamer")
        } else {
            _authState.value = current.copy(isLocalSimulation = true, localUsername = "Cosmic CSE Cadet")
        }
    }
}

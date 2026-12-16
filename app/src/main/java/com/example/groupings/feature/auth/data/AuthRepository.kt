package com.example.groupings.feature.auth.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.example.groupings.feature.auth.domain.AuthUser
import com.example.groupings.feature.auth.domain.LogoutCleanupHook
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val cleanupHook: LogoutCleanupHook
) {
    val currentUserFlow: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toAuthUser())
        }
        trySend(firebaseAuth.currentUser?.toAuthUser())
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    fun getCurrentUser(): AuthUser? = firebaseAuth.currentUser?.toAuthUser()

    suspend fun getFreshIdToken(forceRefresh: Boolean = false): Result<String> = runCatching {
        val user = firebaseAuth.currentUser ?: error("No signed-in user")
        val tokenResult = user.getIdToken(forceRefresh).await()
        tokenResult.token ?: error("Failed to retrieve auth token")
    }

    suspend fun registerWithEmail(email: String, password: String, displayName: String): Result<AuthUser> =
        runCatching {
            val result = firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Registration failed")
            if (displayName.isNotBlank()) {
                user.updateProfile(
                    userProfileChangeRequest { this.displayName = displayName.trim() }
                ).await()
            }
            user.toAuthUser()
        }

    suspend fun loginWithEmail(email: String, password: String): Result<AuthUser> = runCatching {
        val result = firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
        result.user?.toAuthUser() ?: error("Login failed")
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<AuthUser> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        result.user?.toAuthUser() ?: error("Google sign-in failed")
    }

    suspend fun updateDisplayName(newName: String): Result<AuthUser> = runCatching {
        val user = firebaseAuth.currentUser ?: error("Not signed in")
        user.updateProfile(
            userProfileChangeRequest { this.displayName = newName.trim() }
        ).await()
        user.reload().await()
        (firebaseAuth.currentUser ?: user).toAuthUser()
    }

    suspend fun logout(): Result<Unit> = runCatching {
        cleanupHook.clearLocalCache()
        cleanupHook.cancelBackgroundWork()
        cleanupHook.deletePushToken()
        firebaseAuth.signOut()
    }

    private fun FirebaseUser.toAuthUser() = AuthUser(
        uid = uid,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl?.toString()
    )
}


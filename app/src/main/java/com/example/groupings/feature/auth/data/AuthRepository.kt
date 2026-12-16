package com.example.groupings.feature.auth.data

import com.example.groupings.feature.auth.domain.AuthUser
import com.example.groupings.feature.auth.domain.LogoutCleanupHook
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth?,
    private val logoutCleanupHook: LogoutCleanupHook
) {
    val currentUserFlow: Flow<AuthUser?> = run {
        val auth = firebaseAuth ?: return@run flowOf(null)
        callbackFlow {
            val listener = FirebaseAuth.AuthStateListener { instance ->
                trySend(instance.currentUser?.toAuthUser())
            }
            trySend(auth.currentUser?.toAuthUser())
            auth.addAuthStateListener(listener)
            awaitClose {
                auth.removeAuthStateListener(listener)
            }
        }.distinctUntilChanged()
    }

    fun currentUser(): AuthUser? = firebaseAuth?.currentUser?.toAuthUser()

    suspend fun signInWithEmail(email: String, password: String): Result<AuthUser> = runCatching {
        val auth = requireNotNull(firebaseAuth) { "Firebase Authentication is not configured yet." }
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        requireNotNull(result.user?.toAuthUser()) { "Signed-in user profile was null." }
    }

    suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String? = null
    ): Result<AuthUser> = runCatching {
        val auth = requireNotNull(firebaseAuth) { "Firebase Authentication is not configured yet." }
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = requireNotNull(result.user) { "Created user profile was null." }
        val cleanName = displayName?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanName != null) {
            user.updateProfile(
                UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanName)
                    .build()
            ).await()
            user.reload().await()
        }
        (auth.currentUser ?: user).toAuthUser()
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<AuthUser> = runCatching {
        val auth = requireNotNull(firebaseAuth) { "Firebase Authentication is not configured yet." }
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        requireNotNull(result.user?.toAuthUser()) { "Google sign-in user profile was null." }
    }

    suspend fun updateDisplayName(displayName: String): Result<AuthUser> = runCatching {
        val auth = requireNotNull(firebaseAuth) { "Firebase Authentication is not configured yet." }
        val user = requireNotNull(auth.currentUser) { "No signed-in user found." }
        user.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName(displayName.trim())
                .build()
        ).await()
        user.reload().await()
        requireNotNull((auth.currentUser ?: user).toAuthUser())
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        val auth = requireNotNull(firebaseAuth) { "Firebase Authentication is not configured yet." }
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        logoutCleanupHook.cancelBackgroundWork()
        logoutCleanupHook.deletePushToken()
        logoutCleanupHook.clearLocalCache()
        firebaseAuth?.signOut()
    }

    private fun FirebaseUser.toAuthUser(): AuthUser = AuthUser(
        uid = uid,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl?.toString()
    )
}

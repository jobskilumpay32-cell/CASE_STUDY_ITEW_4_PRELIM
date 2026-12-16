package com.example.groupings.feature.auth.di

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.groupings.feature.auth.domain.LogoutCleanupHook
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.tasks.await
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    private const val TAG = "AuthModule"

    private fun ensureFirebaseApp(context: Context): FirebaseApp? {
        return try {
            FirebaseApp.getInstance() ?: FirebaseApp.initializeApp(context)
        } catch (_: IllegalStateException) {
            try {
                FirebaseApp.initializeApp(context)
            } catch (e: Exception) {
                Log.w(TAG, "FirebaseApp unavailable: ${e.message}")
                null
            }
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(
        @ApplicationContext context: Context
    ): FirebaseAuth? {
        return try {
            ensureFirebaseApp(context)?.let { FirebaseAuth.getInstance(it) }
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseAuth unavailable: ${e.message}")
            null
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseMessaging(
        @ApplicationContext context: Context
    ): FirebaseMessaging? {
        return try {
            ensureFirebaseApp(context)?.let { FirebaseMessaging.getInstance() }
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseMessaging unavailable: ${e.message}")
            null
        }
    }

    @Provides
    @Singleton
    fun provideWorkManager(
        @ApplicationContext context: Context
    ): WorkManager = WorkManager.getInstance(context)

    @Provides
    @Singleton
    fun provideLogoutCleanupHook(
        workManager: WorkManager,
        firebaseMessaging: FirebaseMessaging?
    ): LogoutCleanupHook = object : LogoutCleanupHook {

        override suspend fun clearLocalCache() {
            // TODO: Wire Lagata's Room database clearAllTables() once ready
        }

        override fun cancelBackgroundWork() {
            workManager.cancelUniqueWork("presyogas_price_sync")
            workManager.cancelAllWorkByTag("presyogas_upload_queue")
        }

        override suspend fun deletePushToken() {
            try {
                firebaseMessaging?.deleteToken()?.await()
            } catch (e: Exception) {
                Log.w(TAG, "Skipping push token delete: ${e.message}")
            }
        }
    }
}

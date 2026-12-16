package com.example.groupings.feature.auth.di

import android.content.Context
import androidx.work.WorkManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import com.example.groupings.feature.auth.domain.LogoutCleanupHook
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

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseMessaging(): FirebaseMessaging = FirebaseMessaging.getInstance()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)

    @Provides
    @Singleton
    fun provideLogoutCleanupHook(
        workManager: WorkManager,
        firebaseMessaging: FirebaseMessaging
    ): LogoutCleanupHook = object : LogoutCleanupHook {

        override suspend fun clearLocalCache() {
            // TODO: Wire Lagata's Room database clearAllTables() once ready
        }

        override fun cancelBackgroundWork() {
            workManager.cancelUniqueWork("presyogas_price_sync")
            workManager.cancelAllWorkByTag("presyogas_upload_queue")
        }

        override suspend fun deletePushToken() {
            firebaseMessaging.deleteToken().await()
        }
    }
}


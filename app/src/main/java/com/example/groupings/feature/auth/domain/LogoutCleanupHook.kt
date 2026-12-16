package com.example.groupings.feature.auth.domain

interface LogoutCleanupHook {
    suspend fun clearLocalCache()
    fun cancelBackgroundWork()
    suspend fun deletePushToken()
}


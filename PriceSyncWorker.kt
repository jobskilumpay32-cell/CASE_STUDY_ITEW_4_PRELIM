package com.presyogas.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.presyogas.data.local.dao.PriceReportDao
import com.presyogas.data.local.dao.StationDao
import com.presyogas.data.remote.ApiService
import com.presyogas.data.remote.dto.PriceReportDto
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@HiltWorker
class PriceSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val apiService: ApiService,
    private val stationDao: StationDao,
    private val priceReportDao: PriceReportDao
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // 1. Upload all pending offline reports first
            uploadPendingReports()

            // 2. Download latest prices from server
            syncLatestPrices()

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    private suspend fun uploadPendingReports() {
        val pendingReports = priceReportDao.getPendingReports()

        pendingReports.forEach { report ->
            try {
                val dto = PriceReportDto(
                    stationId = report.stationId,
                    fuelType = report.fuelType,
                    price = report.price,
                    reportedAt = report.reportedAt,
                    userId = report.userId
                )

                val response = apiService.submitPriceReport(dto)

                if (response.isSuccessful) {
                    priceReportDao.markAsSynced(report.id)
                }
            } catch (e: Exception) {
                // Keep as pending, will retry next time
            }
        }
    }

    private suspend fun syncLatestPrices() {
        val response = apiService.getLatestPrices()

        if (response.isSuccessful) {
            response.body()?.let { stations ->
                // Last-Write-Wins: only update if server data is newer
                stations.forEach { remoteStation ->
                    val local = stationDao.getStationById(remoteStation.id)
                    if (local == null || remoteStation.updatedAt > local.updatedAt) {
                        stationDao.insertOrUpdate(remoteStation.toEntity())
                    }
                }
            }
        }
    }

    companion object {
        const val WORK_NAME = "price_sync_worker"

        fun enqueuePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<PriceSyncWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    10, TimeUnit.SECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun enqueueOneTime(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<PriceSyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueue(request)
        }
    }
}

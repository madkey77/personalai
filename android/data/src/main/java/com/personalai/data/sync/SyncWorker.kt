package com.personalai.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

/**
 * WorkManager worker for background data synchronization.
 * Uses Hilt for dependency injection.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val syncEngine: SyncEngine
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Timber.d("SyncWorker started")

        return try {
            syncEngine.updateSyncStatus(SyncStatus.Syncing)

            // Sync different data types
            val sessionResult = syncEngine.syncSessions()
            val transcriptionResult = syncEngine.syncTranscriptions()
            val highlightResult = syncEngine.syncHighlights()
            val actionResult = syncEngine.syncActions()

            // Check if all syncs were successful
            val allResults = listOf(sessionResult, transcriptionResult, highlightResult, actionResult)
            val failures = allResults.filterIsInstance<SyncResult.Error>()

            if (failures.isEmpty()) {
                syncEngine.updateSyncStatus(SyncStatus.Success("All data synced successfully"))
                Timber.i("SyncWorker completed successfully")
                Result.success()
            } else {
                val errorMessage = failures.joinToString("; ") { it.error }
                syncEngine.updateSyncStatus(SyncStatus.Error(errorMessage))
                Timber.w("SyncWorker completed with errors: $errorMessage")
                Result.retry()
            }
        } catch (e: Exception) {
            Timber.e(e, "SyncWorker failed")
            syncEngine.updateSyncStatus(SyncStatus.Error("Sync failed: ${e.message}"))
            Result.retry()
        }
    }
}
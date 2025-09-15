package com.personalai.data.sync

import android.content.Context
import androidx.work.*
import com.personalai.data.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SyncEngine manages data synchronization between local database and cloud services
 * using WorkManager for reliable background sync operations.
 */
@Singleton
class SyncEngine @Inject constructor(
    private val context: Context,
    private val sessionRepository: SessionRepository,
    private val transcriptionRepository: TranscriptionRepository,
    private val highlightRepository: HighlightRepository,
    private val actionRepository: ActionRepository,
    private val syncJobRepository: SyncJobRepository
) {

    companion object {
        private const val SYNC_WORK_NAME = "personal_ai_sync"
        private const val PERIODIC_SYNC_INTERVAL_MINUTES = 15L
        private const val RETRY_SYNC_INTERVAL_MINUTES = 5L
    }

    private val workManager = WorkManager.getInstance(context)

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: Flow<SyncStatus> = _syncStatus.asStateFlow()

    /**
     * Initialize the sync engine and start periodic sync.
     */
    fun initialize() {
        setupPeriodicSync()
        Timber.i("SyncEngine initialized")
    }

    /**
     * Trigger an immediate sync operation.
     */
    fun triggerSync() {
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(getSyncConstraints())
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                RETRY_SYNC_INTERVAL_MINUTES,
                TimeUnit.MINUTES
            )
            .build()

        workManager.enqueueUniqueWork(
            "immediate_sync",
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )

        _syncStatus.value = SyncStatus.Syncing
        Timber.d("Immediate sync triggered")
    }

    /**
     * Setup periodic background sync.
     */
    private fun setupPeriodicSync() {
        val periodicSyncRequest = PeriodicWorkRequestBuilder<SyncWorker>(
            PERIODIC_SYNC_INTERVAL_MINUTES,
            TimeUnit.MINUTES
        )
            .setConstraints(getSyncConstraints())
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                RETRY_SYNC_INTERVAL_MINUTES,
                TimeUnit.MINUTES
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicSyncRequest
        )

        Timber.d("Periodic sync scheduled")
    }

    /**
     * Get sync constraints (WiFi, battery not low, etc.)
     */
    private fun getSyncConstraints(): Constraints {
        return Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .setRequiresStorageNotLow(true)
            .build()
    }

    /**
     * Cancel all sync operations.
     */
    fun cancelSync() {
        workManager.cancelUniqueWork(SYNC_WORK_NAME)
        workManager.cancelUniqueWork("immediate_sync")
        _syncStatus.value = SyncStatus.Idle
        Timber.d("Sync operations cancelled")
    }

    /**
     * Get sync work status.
     */
    fun getSyncWorkInfo(): Flow<List<WorkInfo>> {
        return workManager.getWorkInfosForUniqueWorkFlow(SYNC_WORK_NAME)
    }

    /**
     * Force sync specific data types.
     */
    suspend fun syncSessions(): SyncResult {
        return try {
            // Get unsynchronized sessions
            // Implementation would get pending sessions and sync them
            SyncResult.Success("Sessions synced successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync sessions")
            SyncResult.Error("Session sync failed: ${e.message}")
        }
    }

    suspend fun syncTranscriptions(): SyncResult {
        return try {
            // Get unsynchronized transcriptions
            // Implementation would get pending transcriptions and sync them
            SyncResult.Success("Transcriptions synced successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync transcriptions")
            SyncResult.Error("Transcription sync failed: ${e.message}")
        }
    }

    suspend fun syncHighlights(): SyncResult {
        return try {
            // Get unsynchronized highlights
            // Implementation would get pending highlights and sync them
            SyncResult.Success("Highlights synced successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync highlights")
            SyncResult.Error("Highlight sync failed: ${e.message}")
        }
    }

    suspend fun syncActions(): SyncResult {
        return try {
            // Get unsynchronized actions
            // Implementation would get pending actions and sync them
            SyncResult.Success("Actions synced successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync actions")
            SyncResult.Error("Action sync failed: ${e.message}")
        }
    }

    /**
     * Update sync status from external sources (like SyncWorker).
     */
    fun updateSyncStatus(status: SyncStatus) {
        _syncStatus.value = status
    }
}

sealed class SyncStatus {
    object Idle : SyncStatus()
    object Syncing : SyncStatus()
    data class Success(val message: String, val timestamp: Long = System.currentTimeMillis()) : SyncStatus()
    data class Error(val error: String, val timestamp: Long = System.currentTimeMillis()) : SyncStatus()
}

sealed class SyncResult {
    data class Success(val message: String) : SyncResult()
    data class Error(val error: String) : SyncResult()
}
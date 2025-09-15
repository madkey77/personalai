package com.personalai.data.repository

import com.personalai.data.local.dao.SyncJobDao
import com.personalai.data.local.model.SyncJobEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncJobRepository @Inject constructor(
    private val syncJobDao: SyncJobDao
) {
    suspend fun getSyncJobById(id: String): SyncJobEntity? {
        return syncJobDao.getSyncJobById(id)
    }

    fun getSyncJobsByStatus(status: String): Flow<List<SyncJobEntity>> {
        return syncJobDao.getSyncJobsByStatus(status)
    }

    fun getPendingSyncJobs(): Flow<List<SyncJobEntity>> {
        return syncJobDao.getSyncJobsByStatus("pending")
    }

    fun getFailedSyncJobs(): Flow<List<SyncJobEntity>> {
        return syncJobDao.getSyncJobsByStatus("failed")
    }

    fun getAllSyncJobs(): Flow<List<SyncJobEntity>> {
        return syncJobDao.getAllSyncJobs()
    }

    suspend fun insertSyncJob(syncJob: SyncJobEntity) {
        syncJobDao.insertSyncJob(syncJob)
    }

    suspend fun updateSyncJob(syncJob: SyncJobEntity) {
        syncJobDao.updateSyncJob(syncJob)
    }

    suspend fun deleteSyncJob(syncJob: SyncJobEntity) {
        syncJobDao.deleteSyncJob(syncJob)
    }

    suspend fun deleteSyncJobById(id: String) {
        syncJobDao.deleteSyncJobById(id)
    }

    suspend fun markSyncJobAsCompleted(id: String, completedAt: Long) {
        syncJobDao.markSyncJobAsCompleted(id, completedAt)
    }

    suspend fun markSyncJobAsFailed(id: String, failedAt: Long, errorMessage: String) {
        syncJobDao.markSyncJobAsFailed(id, failedAt, errorMessage)
    }
}
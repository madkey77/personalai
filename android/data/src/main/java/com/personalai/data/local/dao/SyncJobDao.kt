package com.personalai.data.local.dao

import androidx.room.*
import com.personalai.data.local.model.SyncJobEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncJobDao {

    @Query("SELECT * FROM sync_jobs WHERE id = :id")
    suspend fun getSyncJobById(id: String): SyncJobEntity?

    @Query("SELECT * FROM sync_jobs WHERE status = :status ORDER BY createdAt ASC")
    fun getSyncJobsByStatus(status: String): Flow<List<SyncJobEntity>>

    @Query("SELECT * FROM sync_jobs WHERE entity = :entity AND entityId = :entityId")
    suspend fun getSyncJobByEntityAndId(entity: String, entityId: String): SyncJobEntity?

    @Query("SELECT * FROM sync_jobs")
    fun getAllSyncJobs(): Flow<List<SyncJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncJob(syncJob: SyncJobEntity)

    @Update
    suspend fun updateSyncJob(syncJob: SyncJobEntity)

    @Delete
    suspend fun deleteSyncJob(syncJob: SyncJobEntity)

    @Query("DELETE FROM sync_jobs WHERE id = :id")
    suspend fun deleteSyncJobById(id: String)

    @Query("DELETE FROM sync_jobs WHERE status = 'success' AND createdAt < :cutoffTime")
    suspend fun deleteCompletedSyncJobsOlderThan(cutoffTime: Long)
}
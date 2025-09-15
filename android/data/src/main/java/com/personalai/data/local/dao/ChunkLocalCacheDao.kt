package com.personalai.data.local.dao

import androidx.room.*
import com.personalai.data.local.model.ChunkLocalCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChunkLocalCacheDao {

    @Query("SELECT * FROM chunk_local_cache WHERE id = :id")
    suspend fun getChunkById(id: String): ChunkLocalCacheEntity?

    @Query("SELECT * FROM chunk_local_cache ORDER BY startTime ASC")
    fun getAllChunks(): Flow<List<ChunkLocalCacheEntity>>

    @Query("SELECT * FROM chunk_local_cache WHERE startTime >= :startTime AND endTime <= :endTime ORDER BY startTime ASC")
    fun getChunksInTimeRange(startTime: Int, endTime: Int): Flow<List<ChunkLocalCacheEntity>>

    @Query("SELECT * FROM chunk_local_cache WHERE createdAt < :cutoffTime")
    suspend fun getChunksOlderThan(cutoffTime: Long): List<ChunkLocalCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChunk(chunk: ChunkLocalCacheEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChunks(chunks: List<ChunkLocalCacheEntity>)

    @Update
    suspend fun updateChunk(chunk: ChunkLocalCacheEntity)

    @Delete
    suspend fun deleteChunk(chunk: ChunkLocalCacheEntity)

    @Query("DELETE FROM chunk_local_cache WHERE id = :id")
    suspend fun deleteChunkById(id: String)

    @Query("DELETE FROM chunk_local_cache WHERE createdAt < :cutoffTime")
    suspend fun deleteChunksOlderThan(cutoffTime: Long)

    @Query("DELETE FROM chunk_local_cache")
    suspend fun deleteAllChunks()

    @Query("SELECT * FROM chunk_local_cache WHERE sessionId = :sessionId ORDER BY startTime ASC")
    fun getChunksBySessionId(sessionId: String): Flow<List<ChunkLocalCacheEntity>>

    @Query("DELETE FROM chunk_local_cache WHERE sessionId = :sessionId")
    suspend fun deleteChunksBySessionId(sessionId: String)
}
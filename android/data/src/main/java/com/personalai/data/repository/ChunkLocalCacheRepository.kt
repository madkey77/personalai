package com.personalai.data.repository

import com.personalai.data.local.dao.ChunkLocalCacheDao
import com.personalai.data.local.model.ChunkLocalCacheEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChunkLocalCacheRepository @Inject constructor(
    private val chunkLocalCacheDao: ChunkLocalCacheDao
) {
    suspend fun getChunkById(id: String): ChunkLocalCacheEntity? {
        return chunkLocalCacheDao.getChunkById(id)
    }

    fun getChunksBySessionId(sessionId: String): Flow<List<ChunkLocalCacheEntity>> {
        return chunkLocalCacheDao.getChunksBySessionId(sessionId)
    }

    fun getAllChunks(): Flow<List<ChunkLocalCacheEntity>> {
        return chunkLocalCacheDao.getAllChunks()
    }

    suspend fun insertChunk(chunk: ChunkLocalCacheEntity) {
        chunkLocalCacheDao.insertChunk(chunk)
    }

    suspend fun updateChunk(chunk: ChunkLocalCacheEntity) {
        chunkLocalCacheDao.updateChunk(chunk)
    }

    suspend fun deleteChunk(chunk: ChunkLocalCacheEntity) {
        chunkLocalCacheDao.deleteChunk(chunk)
    }

    suspend fun deleteChunkById(id: String) {
        chunkLocalCacheDao.deleteChunkById(id)
    }

    suspend fun deleteChunksBySessionId(sessionId: String) {
        chunkLocalCacheDao.deleteChunksBySessionId(sessionId)
    }

    suspend fun getChunksInTimeRange(sessionId: String, startTime: Long, endTime: Long): List<ChunkLocalCacheEntity> {
        return chunkLocalCacheDao.getChunksInTimeRange(sessionId, startTime, endTime)
    }
}
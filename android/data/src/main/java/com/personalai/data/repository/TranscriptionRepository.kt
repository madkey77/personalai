package com.personalai.data.repository

import com.personalai.data.local.dao.TranscriptionDao
import com.personalai.data.local.model.TranscriptionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranscriptionRepository @Inject constructor(
    private val transcriptionDao: TranscriptionDao
) {
    suspend fun getTranscriptionById(id: String): TranscriptionEntity? {
        return transcriptionDao.getTranscriptionById(id)
    }

    fun getTranscriptionsBySessionId(sessionId: String): Flow<List<TranscriptionEntity>> {
        return transcriptionDao.getTranscriptionsBySessionId(sessionId)
    }

    fun getAllTranscriptions(): Flow<List<TranscriptionEntity>> {
        return transcriptionDao.getAllTranscriptions()
    }

    suspend fun insertTranscription(transcription: TranscriptionEntity) {
        transcriptionDao.insertTranscription(transcription)
    }

    suspend fun updateTranscription(transcription: TranscriptionEntity) {
        transcriptionDao.updateTranscription(transcription)
    }

    suspend fun deleteTranscription(transcription: TranscriptionEntity) {
        transcriptionDao.deleteTranscription(transcription)
    }

    suspend fun deleteTranscriptionById(id: String) {
        transcriptionDao.deleteTranscriptionById(id)
    }

    suspend fun deleteTranscriptionsBySessionId(sessionId: String) {
        transcriptionDao.deleteTranscriptionsBySessionId(sessionId)
    }

    suspend fun searchTranscriptions(query: String): List<TranscriptionEntity> {
        return transcriptionDao.searchTranscriptions(query).first()
    }
}
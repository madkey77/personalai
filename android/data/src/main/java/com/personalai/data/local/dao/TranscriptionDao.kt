package com.personalai.data.local.dao

import androidx.room.*
import com.personalai.data.local.model.TranscriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TranscriptionDao {

    @Query("SELECT * FROM transcriptions WHERE id = :id")
    suspend fun getTranscriptionById(id: String): TranscriptionEntity?

    @Query("SELECT * FROM transcriptions WHERE sessionId = :sessionId")
    fun getTranscriptionsBySessionId(sessionId: String): Flow<List<TranscriptionEntity>>

    @Query("SELECT * FROM transcriptions")
    fun getAllTranscriptions(): Flow<List<TranscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranscription(transcription: TranscriptionEntity)

    @Update
    suspend fun updateTranscription(transcription: TranscriptionEntity)

    @Delete
    suspend fun deleteTranscription(transcription: TranscriptionEntity)

    @Query("DELETE FROM transcriptions WHERE id = :id")
    suspend fun deleteTranscriptionById(id: String)

    @Query("DELETE FROM transcriptions WHERE sessionId = :sessionId")
    suspend fun deleteTranscriptionsBySessionId(sessionId: String)

    @Query("SELECT * FROM transcriptions WHERE text LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchTranscriptions(query: String): Flow<List<TranscriptionEntity>>
}
package com.personalai.data.local.dao

import androidx.room.*
import com.personalai.data.local.model.HighlightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HighlightDao {

    @Query("SELECT * FROM highlights WHERE id = :id")
    suspend fun getHighlightById(id: String): HighlightEntity?

    @Query("SELECT * FROM highlights WHERE sessionId = :sessionId ORDER BY startTime ASC")
    fun getHighlightsBySessionId(sessionId: String): Flow<List<HighlightEntity>>

    @Query("SELECT * FROM highlights")
    fun getAllHighlights(): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity)

    @Update
    suspend fun updateHighlight(highlight: HighlightEntity)

    @Delete
    suspend fun deleteHighlight(highlight: HighlightEntity)

    @Query("DELETE FROM highlights WHERE id = :id")
    suspend fun deleteHighlightById(id: String)

    @Query("DELETE FROM highlights WHERE sessionId = :sessionId")
    suspend fun deleteHighlightsBySessionId(sessionId: String)

    @Query("SELECT * FROM highlights WHERE category = :category ORDER BY createdAt DESC")
    fun getHighlightsByCategory(category: String): Flow<List<HighlightEntity>>

    @Query("SELECT * FROM highlights WHERE text LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchHighlights(query: String): Flow<List<HighlightEntity>>
}
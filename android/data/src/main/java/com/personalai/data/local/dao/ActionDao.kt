package com.personalai.data.local.dao

import androidx.room.*
import com.personalai.data.local.model.ActionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionDao {

    @Query("SELECT * FROM actions WHERE id = :id")
    suspend fun getActionById(id: String): ActionEntity?

    @Query("SELECT * FROM actions WHERE sessionId = :sessionId ORDER BY createdAt DESC")
    fun getActionsBySessionId(sessionId: String): Flow<List<ActionEntity>>

    @Query("SELECT * FROM actions WHERE status = :status")
    fun getActionsByStatus(status: String): Flow<List<ActionEntity>>

    @Query("SELECT * FROM actions")
    fun getAllActions(): Flow<List<ActionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAction(action: ActionEntity)

    @Update
    suspend fun updateAction(action: ActionEntity)

    @Delete
    suspend fun deleteAction(action: ActionEntity)

    @Query("DELETE FROM actions WHERE id = :id")
    suspend fun deleteActionById(id: String)

    @Query("DELETE FROM actions WHERE sessionId = :sessionId")
    suspend fun deleteActionsBySessionId(sessionId: String)
}
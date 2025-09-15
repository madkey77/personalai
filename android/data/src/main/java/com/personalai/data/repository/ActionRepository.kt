package com.personalai.data.repository

import com.personalai.data.local.dao.ActionDao
import com.personalai.data.local.model.ActionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActionRepository @Inject constructor(
    private val actionDao: ActionDao
) {
    suspend fun getActionById(id: String): ActionEntity? {
        return actionDao.getActionById(id)
    }

    fun getActionsBySessionId(sessionId: String): Flow<List<ActionEntity>> {
        return actionDao.getActionsBySessionId(sessionId)
    }

    fun getActionsByStatus(status: String): Flow<List<ActionEntity>> {
        return actionDao.getActionsByStatus(status)
    }

    fun getActionsByPriority(priority: String): Flow<List<ActionEntity>> {
        return actionDao.getActionsByPriority(priority)
    }

    fun getPendingActions(): Flow<List<ActionEntity>> {
        return actionDao.getActionsByStatus("pending")
    }

    fun getDueActions(currentTime: Long): Flow<List<ActionEntity>> {
        return actionDao.getDueActions(currentTime)
    }

    fun getAllActions(): Flow<List<ActionEntity>> {
        return actionDao.getAllActions()
    }

    suspend fun insertAction(action: ActionEntity) {
        actionDao.insertAction(action)
    }

    suspend fun updateAction(action: ActionEntity) {
        actionDao.updateAction(action)
    }

    suspend fun deleteAction(action: ActionEntity) {
        actionDao.deleteAction(action)
    }

    suspend fun deleteActionById(id: String) {
        actionDao.deleteActionById(id)
    }

    suspend fun markActionAsTriggered(id: String, triggeredAt: Long) {
        actionDao.markActionAsTriggered(id, triggeredAt)
    }

    suspend fun markActionAsCompleted(id: String, completedAt: Long) {
        actionDao.markActionAsCompleted(id, completedAt)
    }
}
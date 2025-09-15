package com.personalai.data.repository

import com.personalai.data.local.dao.SessionDao
import com.personalai.data.local.model.SessionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(
    private val sessionDao: SessionDao
) {

    fun getAllSessions(): Flow<List<SessionEntity>> = sessionDao.getAllSessions()

    fun getSessionsByUserId(userId: String): Flow<List<SessionEntity>> =
        sessionDao.getSessionsByUserId(userId)

    suspend fun getSessionById(id: String): SessionEntity? = sessionDao.getSessionById(id)

    suspend fun insertSession(session: SessionEntity) = sessionDao.insertSession(session)

    suspend fun updateSession(session: SessionEntity) = sessionDao.updateSession(session)

    suspend fun deleteSession(session: SessionEntity) = sessionDao.deleteSession(session)

    suspend fun deleteSessionById(id: String) = sessionDao.deleteSessionById(id)
}
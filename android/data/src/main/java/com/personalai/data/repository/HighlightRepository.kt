package com.personalai.data.repository

import com.personalai.data.local.dao.HighlightDao
import com.personalai.data.local.model.HighlightEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HighlightRepository @Inject constructor(
    private val highlightDao: HighlightDao
) {
    suspend fun getHighlightById(id: String): HighlightEntity? {
        return highlightDao.getHighlightById(id)
    }

    fun getHighlightsBySessionId(sessionId: String): Flow<List<HighlightEntity>> {
        return highlightDao.getHighlightsBySessionId(sessionId)
    }

    fun getHighlightsByCategory(category: String): Flow<List<HighlightEntity>> {
        return highlightDao.getHighlightsByCategory(category)
    }

    fun getAllHighlights(): Flow<List<HighlightEntity>> {
        return highlightDao.getAllHighlights()
    }

    suspend fun insertHighlight(highlight: HighlightEntity) {
        highlightDao.insertHighlight(highlight)
    }

    suspend fun updateHighlight(highlight: HighlightEntity) {
        highlightDao.updateHighlight(highlight)
    }

    suspend fun deleteHighlight(highlight: HighlightEntity) {
        highlightDao.deleteHighlight(highlight)
    }

    suspend fun deleteHighlightById(id: String) {
        highlightDao.deleteHighlightById(id)
    }

    suspend fun deleteHighlightsBySessionId(sessionId: String) {
        highlightDao.deleteHighlightsBySessionId(sessionId)
    }

    suspend fun searchHighlights(query: String): List<HighlightEntity> {
        return highlightDao.searchHighlights(query).first()
    }
}
package com.personalai.core.usecase

import com.personalai.data.local.model.SessionEntity
import com.personalai.data.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSessionsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(userId: String): Flow<List<SessionEntity>> {
        return sessionRepository.getSessionsByUserId(userId)
    }

    suspend fun getSessionById(sessionId: String): SessionEntity? {
        return sessionRepository.getSessionById(sessionId)
    }
}
package com.personalai.core.usecase

import com.personalai.data.local.model.SessionEntity
import com.personalai.data.repository.SessionRepository
import java.util.UUID
import javax.inject.Inject

class CreateSessionUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(
        userId: String,
        name: String = "Recording Session",
        audioPath: String = ""
    ): Result<String> {
        return try {
            val sessionId = UUID.randomUUID().toString()
            val currentTime = System.currentTimeMillis()

            val session = SessionEntity(
                id = sessionId,
                userId = userId,
                name = name,
                audioPath = audioPath,
                createdAt = currentTime,
                updatedAt = currentTime
            )

            sessionRepository.insertSession(session)
            Result.success(sessionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
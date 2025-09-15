package com.personalai.core.usecase

import com.personalai.data.local.model.HighlightEntity
import com.personalai.data.repository.HighlightRepository
import java.util.UUID
import javax.inject.Inject

class CreateHighlightUseCase @Inject constructor(
    private val highlightRepository: HighlightRepository
) {
    suspend operator fun invoke(
        sessionId: String,
        text: String,
        startTime: Long,
        endTime: Long,
        category: String = "important",
        userMarked: Boolean = true
    ): Result<String> {
        return try {
            val highlightId = UUID.randomUUID().toString()
            val currentTime = System.currentTimeMillis()

            val highlight = HighlightEntity(
                id = highlightId,
                sessionId = sessionId,
                startTime = startTime.toInt(),
                endTime = endTime.toInt(),
                note = "",
                category = category,
                text = text,
                createdAt = currentTime,
                updatedAt = currentTime
            )

            highlightRepository.insertHighlight(highlight)
            Result.success(highlightId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
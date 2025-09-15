package com.personalai.core.usecase

import com.personalai.data.local.model.TranscriptionEntity
import com.personalai.data.repository.TranscriptionRepository
import java.util.UUID
import javax.inject.Inject

class SaveTranscriptionUseCase @Inject constructor(
    private val transcriptionRepository: TranscriptionRepository
) {
    suspend operator fun invoke(
        sessionId: String,
        text: String,
        startTime: Long,
        endTime: Long,
        confidence: Float = 0.0f,
        language: String = "en"
    ): Result<String> {
        return try {
            val transcriptionId = UUID.randomUUID().toString()
            val currentTime = System.currentTimeMillis()

            val transcription = TranscriptionEntity(
                id = transcriptionId,
                sessionId = sessionId,
                text = text,
                startTime = startTime,
                endTime = endTime,
                confidence = confidence,
                language = language,
                createdAt = currentTime,
                updatedAt = currentTime
            )

            transcriptionRepository.insertTranscription(transcription)
            Result.success(transcriptionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
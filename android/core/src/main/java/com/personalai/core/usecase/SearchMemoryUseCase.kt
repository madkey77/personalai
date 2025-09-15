package com.personalai.core.usecase

import com.personalai.data.local.model.TranscriptionEntity
import com.personalai.data.local.model.HighlightEntity
import com.personalai.data.repository.TranscriptionRepository
import com.personalai.data.repository.HighlightRepository
import javax.inject.Inject

data class SearchResult(
    val transcriptions: List<TranscriptionEntity>,
    val highlights: List<HighlightEntity>,
    val query: String
)

class SearchMemoryUseCase @Inject constructor(
    private val transcriptionRepository: TranscriptionRepository,
    private val highlightRepository: HighlightRepository
) {
    suspend operator fun invoke(query: String): Result<SearchResult> {
        return try {
            val transcriptions = transcriptionRepository.searchTranscriptions(query)
            val highlights = highlightRepository.searchHighlights(query)

            val result = SearchResult(
                transcriptions = transcriptions,
                highlights = highlights,
                query = query
            )

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
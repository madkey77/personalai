package com.personalai.usecase

import com.personalai.core.usecase.SearchMemoryUseCase
import com.personalai.core.usecase.SearchResult
import com.personalai.data.local.model.TranscriptionEntity
import com.personalai.data.local.model.HighlightEntity
import com.personalai.data.repository.TranscriptionRepository
import com.personalai.data.repository.HighlightRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchMemoryUseCaseTest {

    private lateinit var transcriptionRepository: TranscriptionRepository
    private lateinit var highlightRepository: HighlightRepository
    private lateinit var searchMemoryUseCase: SearchMemoryUseCase

    @Before
    fun setUp() {
        transcriptionRepository = mockk()
        highlightRepository = mockk()
        searchMemoryUseCase = SearchMemoryUseCase(transcriptionRepository, highlightRepository)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `invoke returns search results successfully`() = runTest {
        // Given
        val query = "meeting notes"
        val transcriptions = listOf(
            createMockTranscription("1", "Meeting notes from today"),
            createMockTranscription("2", "Another meeting discussion")
        )
        val highlights = listOf(
            createMockHighlight("1", "Important meeting decision")
        )

        coEvery { transcriptionRepository.searchTranscriptions(query) } returns transcriptions
        coEvery { highlightRepository.searchHighlights(query) } returns highlights

        // When
        val result = searchMemoryUseCase(query)

        // Then
        assertTrue(result.isSuccess)
        val searchResult = result.getOrNull()
        assertEquals(query, searchResult?.query)
        assertEquals(2, searchResult?.transcriptions?.size)
        assertEquals(1, searchResult?.highlights?.size)
    }

    @Test
    fun `invoke handles repository failure`() = runTest {
        // Given
        val query = "test query"
        val exception = RuntimeException("Search failed")
        coEvery { transcriptionRepository.searchTranscriptions(query) } throws exception
        coEvery { highlightRepository.searchHighlights(query) } returns emptyList()

        // When
        val result = searchMemoryUseCase(query)

        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }

    @Test
    fun `invoke returns empty results when no matches found`() = runTest {
        // Given
        val query = "nonexistent"
        coEvery { transcriptionRepository.searchTranscriptions(query) } returns emptyList()
        coEvery { highlightRepository.searchHighlights(query) } returns emptyList()

        // When
        val result = searchMemoryUseCase(query)

        // Then
        assertTrue(result.isSuccess)
        val searchResult = result.getOrNull()
        assertEquals(query, searchResult?.query)
        assertTrue(searchResult?.transcriptions?.isEmpty() == true)
        assertTrue(searchResult?.highlights?.isEmpty() == true)
    }

    @Test
    fun `invoke calls both repositories with correct query`() = runTest {
        // Given
        val query = "specific search term"
        coEvery { transcriptionRepository.searchTranscriptions(query) } returns emptyList()
        coEvery { highlightRepository.searchHighlights(query) } returns emptyList()

        // When
        searchMemoryUseCase(query)

        // Then
        coVerify { transcriptionRepository.searchTranscriptions(query) }
        coVerify { highlightRepository.searchHighlights(query) }
    }

    private fun createMockTranscription(id: String, text: String): TranscriptionEntity {
        return TranscriptionEntity(
            id = id,
            sessionId = "session-$id",
            text = text,
            startTime = System.currentTimeMillis(),
            endTime = System.currentTimeMillis() + 5000,
            confidence = 0.85f,
            language = "en",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun createMockHighlight(id: String, text: String): HighlightEntity {
        return HighlightEntity(
            id = id,
            sessionId = "session-$id",
            text = text,
            startTime = System.currentTimeMillis(),
            endTime = System.currentTimeMillis() + 3000,
            category = "important",
            userMarked = true,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }
}
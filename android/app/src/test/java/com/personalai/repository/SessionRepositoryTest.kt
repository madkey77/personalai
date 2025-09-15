package com.personalai.repository

import com.personalai.data.local.dao.SessionDao
import com.personalai.data.local.model.SessionEntity
import com.personalai.data.repository.SessionRepository
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionRepositoryTest {

    private lateinit var sessionDao: SessionDao
    private lateinit var sessionRepository: SessionRepository

    @Before
    fun setUp() {
        sessionDao = mockk()
        sessionRepository = SessionRepository(sessionDao)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `getSessionById returns session when found`() = runTest {
        // Given
        val sessionId = "test-session-123"
        val expectedSession = createMockSession(sessionId, "test-user")
        coEvery { sessionDao.getSessionById(sessionId) } returns expectedSession

        // When
        val result = sessionRepository.getSessionById(sessionId)

        // Then
        assertEquals(expectedSession, result)
        coVerify { sessionDao.getSessionById(sessionId) }
    }

    @Test
    fun `getSessionById returns null when not found`() = runTest {
        // Given
        val sessionId = "nonexistent-session"
        coEvery { sessionDao.getSessionById(sessionId) } returns null

        // When
        val result = sessionRepository.getSessionById(sessionId)

        // Then
        assertNull(result)
    }

    @Test
    fun `getSessionsByUserId returns flow of sessions`() = runTest {
        // Given
        val userId = "test-user-123"
        val sessions = listOf(
            createMockSession("session1", userId),
            createMockSession("session2", userId)
        )
        every { sessionDao.getSessionsByUserId(userId) } returns flowOf(sessions)

        // When
        val resultFlow = sessionRepository.getSessionsByUserId(userId)

        // Then
        resultFlow.collect { result ->
            assertEquals(sessions, result)
        }
        verify { sessionDao.getSessionsByUserId(userId) }
    }

    @Test
    fun `insertSession calls dao insert`() = runTest {
        // Given
        val session = createMockSession("session-123", "user-456")
        coEvery { sessionDao.insertSession(session) } just Runs

        // When
        sessionRepository.insertSession(session)

        // Then
        coVerify { sessionDao.insertSession(session) }
    }

    @Test
    fun `updateSession calls dao update`() = runTest {
        // Given
        val session = createMockSession("session-123", "user-456")
        coEvery { sessionDao.updateSession(session) } just Runs

        // When
        sessionRepository.updateSession(session)

        // Then
        coVerify { sessionDao.updateSession(session) }
    }

    @Test
    fun `deleteSession calls dao delete`() = runTest {
        // Given
        val session = createMockSession("session-123", "user-456")
        coEvery { sessionDao.deleteSession(session) } just Runs

        // When
        sessionRepository.deleteSession(session)

        // Then
        coVerify { sessionDao.deleteSession(session) }
    }

    @Test
    fun `deleteSessionById calls dao deleteById`() = runTest {
        // Given
        val sessionId = "session-123"
        coEvery { sessionDao.deleteSessionById(sessionId) } just Runs

        // When
        sessionRepository.deleteSessionById(sessionId)

        // Then
        coVerify { sessionDao.deleteSessionById(sessionId) }
    }

    private fun createMockSession(id: String, userId: String): SessionEntity {
        return SessionEntity(
            id = id,
            userId = userId,
            name = "Test Session",
            audioPath = "/path/to/audio.wav",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }
}
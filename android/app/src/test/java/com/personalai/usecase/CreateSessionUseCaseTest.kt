package com.personalai.usecase

import com.personalai.core.usecase.CreateSessionUseCase
import com.personalai.data.local.model.SessionEntity
import com.personalai.data.repository.SessionRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CreateSessionUseCaseTest {

    private lateinit var sessionRepository: SessionRepository
    private lateinit var createSessionUseCase: CreateSessionUseCase

    @Before
    fun setUp() {
        sessionRepository = mockk()
        createSessionUseCase = CreateSessionUseCase(sessionRepository)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `invoke creates session successfully`() = runTest {
        // Given
        val userId = "test-user-123"
        val sessionName = "Test Session"
        coEvery { sessionRepository.insertSession(any()) } just Runs

        // When
        val result = createSessionUseCase(userId, sessionName)

        // Then
        assertTrue(result.isSuccess)
        val sessionId = result.getOrNull()
        assertTrue(sessionId?.isNotEmpty() == true)

        coVerify {
            sessionRepository.insertSession(
                match<SessionEntity> { session ->
                    session.userId == userId &&
                    session.name == sessionName &&
                    session.id == sessionId
                }
            )
        }
    }

    @Test
    fun `invoke handles repository failure`() = runTest {
        // Given
        val userId = "test-user-123"
        val exception = RuntimeException("Database error")
        coEvery { sessionRepository.insertSession(any()) } throws exception

        // When
        val result = createSessionUseCase(userId)

        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }

    @Test
    fun `invoke uses default session name when not provided`() = runTest {
        // Given
        val userId = "test-user-123"
        coEvery { sessionRepository.insertSession(any()) } just Runs

        // When
        val result = createSessionUseCase(userId)

        // Then
        assertTrue(result.isSuccess)

        coVerify {
            sessionRepository.insertSession(
                match<SessionEntity> { session ->
                    session.userId == userId &&
                    session.name == "Recording Session"
                }
            )
        }
    }

    @Test
    fun `invoke sets timestamps correctly`() = runTest {
        // Given
        val userId = "test-user-123"
        val startTime = System.currentTimeMillis()
        coEvery { sessionRepository.insertSession(any()) } just Runs

        // When
        createSessionUseCase(userId)

        // Then
        coVerify {
            sessionRepository.insertSession(
                match<SessionEntity> { session ->
                    session.createdAt >= startTime &&
                    session.updatedAt >= startTime &&
                    session.createdAt == session.updatedAt
                }
            )
        }
    }
}
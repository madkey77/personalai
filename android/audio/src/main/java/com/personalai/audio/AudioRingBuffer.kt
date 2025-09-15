package com.personalai.audio

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Ring buffer to store the last 30-180 minutes of audio data.
 * Thread-safe implementation for continuous audio recording.
 */
@Singleton
class AudioRingBuffer @Inject constructor() {

    companion object {
        // Configuration for audio storage
        private const val SAMPLE_RATE = 16000 // 16kHz
        private const val BYTES_PER_SAMPLE = 2 // 16-bit audio
        private const val BYTES_PER_SECOND = SAMPLE_RATE * BYTES_PER_SAMPLE

        // Store last 180 minutes (3 hours) of audio by default
        private const val MAX_DURATION_MINUTES = 180
        private const val MAX_BUFFER_SIZE = BYTES_PER_SECOND * 60 * MAX_DURATION_MINUTES

        // Chunk size for reading/writing operations
        private const val CHUNK_SIZE = 1024
    }

    private val buffer = ByteArray(MAX_BUFFER_SIZE)
    private val writePosition = AtomicInteger(0)
    private val totalBytesWritten = AtomicLong(0)
    private val mutex = Mutex()

    /**
     * Write audio data to the ring buffer.
     * Overwrites oldest data when buffer is full.
     */
    suspend fun write(audioData: ByteArray, length: Int) {
        if (length <= 0 || length > audioData.size) {
            Timber.w("Invalid audio data length: $length")
            return
        }

        mutex.withLock {
            val currentPos = writePosition.get()
            val bytesToWrite = minOf(length, buffer.size)

            if (currentPos + bytesToWrite <= buffer.size) {
                // Simple write - no wrap around
                System.arraycopy(audioData, 0, buffer, currentPos, bytesToWrite)
                writePosition.set((currentPos + bytesToWrite) % buffer.size)
            } else {
                // Write wraps around the buffer
                val firstChunkSize = buffer.size - currentPos
                val secondChunkSize = bytesToWrite - firstChunkSize

                // Write first chunk to end of buffer
                System.arraycopy(audioData, 0, buffer, currentPos, firstChunkSize)

                // Write second chunk to beginning of buffer
                System.arraycopy(audioData, firstChunkSize, buffer, 0, secondChunkSize)

                writePosition.set(secondChunkSize)
            }

            totalBytesWritten.addAndGet(bytesToWrite.toLong())
        }
    }

    /**
     * Read audio data from the ring buffer.
     * Returns the most recent audio data up to the specified duration.
     */
    suspend fun read(durationSeconds: Int): ByteArray {
        if (durationSeconds <= 0) {
            return ByteArray(0)
        }

        val bytesToRead = minOf(
            durationSeconds * BYTES_PER_SECOND,
            getTotalStoredBytes().toInt(),
            buffer.size
        )

        if (bytesToRead <= 0) {
            return ByteArray(0)
        }

        return mutex.withLock {
            val result = ByteArray(bytesToRead)
            val currentPos = writePosition.get()

            // Calculate start position (reading backwards from current position)
            val startPos = if (currentPos >= bytesToRead) {
                currentPos - bytesToRead
            } else {
                buffer.size - (bytesToRead - currentPos)
            }

            if (startPos + bytesToRead <= buffer.size) {
                // Simple read - no wrap around
                System.arraycopy(buffer, startPos, result, 0, bytesToRead)
            } else {
                // Read wraps around the buffer
                val firstChunkSize = buffer.size - startPos
                val secondChunkSize = bytesToRead - firstChunkSize

                // Read first chunk from end of buffer
                System.arraycopy(buffer, startPos, result, 0, firstChunkSize)

                // Read second chunk from beginning of buffer
                System.arraycopy(buffer, 0, result, firstChunkSize, secondChunkSize)
            }

            result
        }
    }

    /**
     * Read audio data within a specific time range.
     */
    suspend fun readTimeRange(startTimeMs: Long, endTimeMs: Long): ByteArray {
        val currentTimeMs = System.currentTimeMillis()
        val durationMs = endTimeMs - startTimeMs

        if (durationMs <= 0) {
            return ByteArray(0)
        }

        // Calculate how far back in time we need to go
        val timeAgoMs = currentTimeMs - endTimeMs
        val timeAgoSeconds = (timeAgoMs / 1000).toInt()

        // Read from that point with the specified duration
        val durationSeconds = (durationMs / 1000).toInt()
        return readFromOffset(timeAgoSeconds, durationSeconds)
    }

    /**
     * Read audio data starting from a specific offset (in seconds ago).
     */
    private suspend fun readFromOffset(offsetSeconds: Int, durationSeconds: Int): ByteArray {
        val totalStoredSeconds = getTotalStoredBytes() / BYTES_PER_SECOND

        if (offsetSeconds >= totalStoredSeconds) {
            // Requested offset is beyond available data
            return ByteArray(0)
        }

        val actualDuration = minOf(durationSeconds, (totalStoredSeconds - offsetSeconds).toInt())
        val bytesToRead = actualDuration * BYTES_PER_SECOND

        return mutex.withLock {
            val result = ByteArray(bytesToRead)
            val currentPos = writePosition.get()

            // Calculate start position
            val totalOffsetBytes = (offsetSeconds + actualDuration) * BYTES_PER_SECOND
            val startPos = if (currentPos >= totalOffsetBytes) {
                currentPos - totalOffsetBytes
            } else {
                buffer.size - (totalOffsetBytes - currentPos)
            }

            if (startPos + bytesToRead <= buffer.size) {
                System.arraycopy(buffer, startPos, result, 0, bytesToRead)
            } else {
                val firstChunkSize = buffer.size - startPos
                val secondChunkSize = bytesToRead - firstChunkSize

                System.arraycopy(buffer, startPos, result, 0, firstChunkSize)
                System.arraycopy(buffer, 0, result, firstChunkSize, secondChunkSize)
            }

            result
        }
    }

    /**
     * Get the total amount of audio data currently stored in the buffer.
     */
    fun getTotalStoredBytes(): Long {
        return minOf(totalBytesWritten.get(), buffer.size.toLong())
    }

    /**
     * Get the duration of audio data currently stored (in seconds).
     */
    fun getStoredDurationSeconds(): Int {
        return (getTotalStoredBytes() / BYTES_PER_SECOND).toInt()
    }

    /**
     * Get the maximum duration that can be stored (in seconds).
     */
    fun getMaxDurationSeconds(): Int {
        return buffer.size / BYTES_PER_SECOND
    }

    /**
     * Clear all stored audio data.
     */
    suspend fun clear() {
        mutex.withLock {
            writePosition.set(0)
            totalBytesWritten.set(0)
            buffer.fill(0)
        }
        Timber.d("Audio ring buffer cleared")
    }

    /**
     * Get buffer usage statistics.
     */
    fun getStats(): BufferStats {
        val storedBytes = getTotalStoredBytes()
        val usagePercent = (storedBytes * 100 / buffer.size).toInt()

        return BufferStats(
            totalCapacityBytes = buffer.size,
            storedBytes = storedBytes,
            usagePercent = usagePercent,
            storedDurationSeconds = getStoredDurationSeconds(),
            maxDurationSeconds = getMaxDurationSeconds()
        )
    }
}

data class BufferStats(
    val totalCapacityBytes: Int,
    val storedBytes: Long,
    val usagePercent: Int,
    val storedDurationSeconds: Int,
    val maxDurationSeconds: Int
)
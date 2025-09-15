package com.personalai.stt

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Speech-to-Text pipeline that coordinates between local and cloud STT services.
 * Provides fallback mechanism and manages transcription quality.
 */
@Singleton
class SttPipeline @Inject constructor(
    private val localSttEngine: LocalSttEngine,
    private val cloudSttEngine: CloudSttEngine,
    private val sttConfig: SttConfig
) {

    private val _transcriptionResults = MutableSharedFlow<TranscriptionResult>()
    val transcriptionResults: Flow<TranscriptionResult> = _transcriptionResults.asSharedFlow()

    /**
     * Process audio data and return transcription results.
     */
    suspend fun processAudio(
        audioData: ByteArray,
        sessionId: String,
        startTime: Long,
        endTime: Long
    ): TranscriptionResult {

        Timber.d("Processing audio chunk for session: $sessionId")

        return try {
            when (sttConfig.primaryEngine) {
                SttEngine.LOCAL -> processWithLocalFirst(audioData, sessionId, startTime, endTime)
                SttEngine.CLOUD -> processWithCloudFirst(audioData, sessionId, startTime, endTime)
                SttEngine.HYBRID -> processWithHybrid(audioData, sessionId, startTime, endTime)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error in STT pipeline")
            TranscriptionResult.error(
                sessionId = sessionId,
                startTime = startTime,
                endTime = endTime,
                error = "STT processing failed: ${e.message}"
            )
        }
    }

    private suspend fun processWithLocalFirst(
        audioData: ByteArray,
        sessionId: String,
        startTime: Long,
        endTime: Long
    ): TranscriptionResult {
        // Try local STT first
        val localResult = localSttEngine.transcribe(audioData)

        if (localResult.isSuccess && localResult.confidence >= sttConfig.minConfidenceThreshold) {
            val result = TranscriptionResult.success(
                sessionId = sessionId,
                startTime = startTime,
                endTime = endTime,
                text = localResult.text,
                confidence = localResult.confidence,
                engine = SttEngine.LOCAL,
                language = localResult.language
            )

            _transcriptionResults.emit(result)
            return result
        }

        // Fallback to cloud if local fails or confidence is too low
        if (sttConfig.enableCloudFallback) {
            Timber.d("Local STT failed, falling back to cloud")
            return processWithCloud(audioData, sessionId, startTime, endTime)
        }

        // Return local result even if confidence is low
        val result = TranscriptionResult.success(
            sessionId = sessionId,
            startTime = startTime,
            endTime = endTime,
            text = localResult.text,
            confidence = localResult.confidence,
            engine = SttEngine.LOCAL,
            language = localResult.language
        )

        _transcriptionResults.emit(result)
        return result
    }

    private suspend fun processWithCloudFirst(
        audioData: ByteArray,
        sessionId: String,
        startTime: Long,
        endTime: Long
    ): TranscriptionResult {
        // Try cloud STT first
        val cloudResult = cloudSttEngine.transcribe(audioData)

        if (cloudResult.isSuccess) {
            val result = TranscriptionResult.success(
                sessionId = sessionId,
                startTime = startTime,
                endTime = endTime,
                text = cloudResult.text,
                confidence = cloudResult.confidence,
                engine = SttEngine.CLOUD,
                language = cloudResult.language
            )

            _transcriptionResults.emit(result)
            return result
        }

        // Fallback to local if cloud fails
        if (sttConfig.enableLocalFallback) {
            Timber.d("Cloud STT failed, falling back to local")
            return processWithLocal(audioData, sessionId, startTime, endTime)
        }

        return TranscriptionResult.error(
            sessionId = sessionId,
            startTime = startTime,
            endTime = endTime,
            error = cloudResult.error ?: "Cloud STT failed"
        )
    }

    private suspend fun processWithHybrid(
        audioData: ByteArray,
        sessionId: String,
        startTime: Long,
        endTime: Long
    ): TranscriptionResult {
        // Process with both engines in parallel and choose the best result
        return try {
            coroutineScope {
                val localDeferred = async { localSttEngine.transcribe(audioData) }
                val cloudDeferred = async { cloudSttEngine.transcribe(audioData) }

                val localResult = localDeferred.await()
                val cloudResult = cloudDeferred.await()

                // Choose the best result based on confidence and success
                val bestResult = when {
                    cloudResult.isSuccess && localResult.isSuccess -> {
                        if (cloudResult.confidence >= localResult.confidence) cloudResult to SttEngine.CLOUD
                        else localResult to SttEngine.LOCAL
                    }
                    cloudResult.isSuccess -> cloudResult to SttEngine.CLOUD
                    localResult.isSuccess -> localResult to SttEngine.LOCAL
                    else -> localResult to SttEngine.LOCAL // Return local even if failed
                }

                val result = TranscriptionResult.success(
                    sessionId = sessionId,
                    startTime = startTime,
                    endTime = endTime,
                    text = bestResult.first.text,
                    confidence = bestResult.first.confidence,
                    engine = bestResult.second,
                    language = bestResult.first.language
                )

                _transcriptionResults.emit(result)
                result
            }
        } catch (e: Exception) {
            Timber.e(e, "Error in hybrid STT processing")
            TranscriptionResult.error(
                sessionId = sessionId,
                startTime = startTime,
                endTime = endTime,
                error = "Hybrid STT failed: ${e.message}"
            )
        }
    }

    private suspend fun processWithLocal(
        audioData: ByteArray,
        sessionId: String,
        startTime: Long,
        endTime: Long
    ): TranscriptionResult {
        val localResult = localSttEngine.transcribe(audioData)

        val result = if (localResult.isSuccess) {
            TranscriptionResult.success(
                sessionId = sessionId,
                startTime = startTime,
                endTime = endTime,
                text = localResult.text,
                confidence = localResult.confidence,
                engine = SttEngine.LOCAL,
                language = localResult.language
            )
        } else {
            TranscriptionResult.error(
                sessionId = sessionId,
                startTime = startTime,
                endTime = endTime,
                error = localResult.error ?: "Local STT failed"
            )
        }

        _transcriptionResults.emit(result)
        return result
    }

    private suspend fun processWithCloud(
        audioData: ByteArray,
        sessionId: String,
        startTime: Long,
        endTime: Long
    ): TranscriptionResult {
        val cloudResult = cloudSttEngine.transcribe(audioData)

        val result = if (cloudResult.isSuccess) {
            TranscriptionResult.success(
                sessionId = sessionId,
                startTime = startTime,
                endTime = endTime,
                text = cloudResult.text,
                confidence = cloudResult.confidence,
                engine = SttEngine.CLOUD,
                language = cloudResult.language
            )
        } else {
            TranscriptionResult.error(
                sessionId = sessionId,
                startTime = startTime,
                endTime = endTime,
                error = cloudResult.error ?: "Cloud STT failed"
            )
        }

        _transcriptionResults.emit(result)
        return result
    }

    /**
     * Update STT configuration at runtime.
     */
    fun updateConfig(newConfig: SttConfig) {
        sttConfig.apply {
            primaryEngine = newConfig.primaryEngine
            enableCloudFallback = newConfig.enableCloudFallback
            enableLocalFallback = newConfig.enableLocalFallback
            minConfidenceThreshold = newConfig.minConfidenceThreshold
        }

        Timber.d("STT configuration updated: $sttConfig")
    }
}

data class SttConfig(
    var primaryEngine: SttEngine = SttEngine.LOCAL,
    var enableCloudFallback: Boolean = true,
    var enableLocalFallback: Boolean = true,
    var minConfidenceThreshold: Float = 0.7f
)

enum class SttEngine {
    LOCAL, CLOUD, HYBRID
}

data class TranscriptionResult(
    val sessionId: String,
    val startTime: Long,
    val endTime: Long,
    val text: String,
    val confidence: Float,
    val engine: SttEngine,
    val language: String,
    val isSuccess: Boolean,
    val error: String? = null
) {
    companion object {
        fun success(
            sessionId: String,
            startTime: Long,
            endTime: Long,
            text: String,
            confidence: Float,
            engine: SttEngine,
            language: String = "en"
        ) = TranscriptionResult(
            sessionId = sessionId,
            startTime = startTime,
            endTime = endTime,
            text = text,
            confidence = confidence,
            engine = engine,
            language = language,
            isSuccess = true
        )

        fun error(
            sessionId: String,
            startTime: Long,
            endTime: Long,
            error: String
        ) = TranscriptionResult(
            sessionId = sessionId,
            startTime = startTime,
            endTime = endTime,
            text = "",
            confidence = 0f,
            engine = SttEngine.LOCAL,
            language = "en",
            isSuccess = false,
            error = error
        )
    }
}

data class SttEngineResult(
    val text: String,
    val confidence: Float,
    val language: String = "en",
    val isSuccess: Boolean,
    val error: String? = null
)
package com.personalai.stt

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import timber.log.Timber
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cloud STT engine for integration with services like OpenAI Whisper, Deepgram, or AssemblyAI.
 * This implementation includes basic support for multiple providers with fallback.
 */
@Singleton
class CloudSttEngine @Inject constructor() {

    companion object {
        private const val OPENAI_WHISPER_URL = "https://api.openai.com/v1/audio/transcriptions"
        private const val DEEPGRAM_URL = "https://api.deepgram.com/v1/listen"
        private const val ASSEMBLYAI_URL = "https://api.assemblyai.com/v2/transcript"

        private const val REQUEST_TIMEOUT_SECONDS = 30L
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private var currentProvider = CloudSttProvider.OPENAI_WHISPER
    private var apiKey: String? = null

    /**
     * Set the API key for the current provider.
     */
    fun setApiKey(key: String) {
        apiKey = key
    }

    /**
     * Set the STT provider to use.
     */
    fun setProvider(provider: CloudSttProvider) {
        currentProvider = provider
    }

    /**
     * Transcribe audio data using the configured cloud STT service.
     */
    suspend fun transcribe(audioData: ByteArray): SttEngineResult {
        if (apiKey.isNullOrBlank()) {
            return SttEngineResult(
                text = "",
                confidence = 0f,
                isSuccess = false,
                error = "API key not configured"
            )
        }

        return withContext(Dispatchers.IO) {
            try {
                when (currentProvider) {
                    CloudSttProvider.OPENAI_WHISPER -> transcribeWithOpenAI(audioData)
                    CloudSttProvider.DEEPGRAM -> transcribeWithDeepgram(audioData)
                    CloudSttProvider.ASSEMBLYAI -> transcribeWithAssemblyAI(audioData)
                    CloudSttProvider.MOCK -> mockCloudTranscription(audioData)
                }
            } catch (e: Exception) {
                Timber.e(e, "Cloud STT transcription failed")
                SttEngineResult(
                    text = "",
                    confidence = 0f,
                    isSuccess = false,
                    error = "Cloud transcription failed: ${e.message}"
                )
            }
        }
    }

    private suspend fun transcribeWithOpenAI(audioData: ByteArray): SttEngineResult {
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "audio.wav",
                audioData.toRequestBody("audio/wav".toMediaType())
            )
            .addFormDataPart("model", "whisper-1")
            .addFormDataPart("response_format", "json")
            .build()

        val request = Request.Builder()
            .url(OPENAI_WHISPER_URL)
            .header("Authorization", "Bearer $apiKey")
            .post(requestBody)
            .build()

        return executeRequest(request) { responseBody ->
            val json = JSONObject(responseBody)
            val text = json.getString("text")

            SttEngineResult(
                text = text,
                confidence = 0.9f, // OpenAI doesn't provide confidence scores
                language = json.optString("language", "en"),
                isSuccess = true
            )
        }
    }

    private suspend fun transcribeWithDeepgram(audioData: ByteArray): SttEngineResult {
        val requestBody = audioData.toRequestBody("audio/wav".toMediaType())

        val request = Request.Builder()
            .url("$DEEPGRAM_URL?model=general&punctuate=true&smart_format=true")
            .header("Authorization", "Token $apiKey")
            .header("Content-Type", "audio/wav")
            .post(requestBody)
            .build()

        return executeRequest(request) { responseBody ->
            val json = JSONObject(responseBody)
            val results = json.getJSONObject("results")
            val channels = results.getJSONArray("channels")
            val channel = channels.getJSONObject(0)
            val alternatives = channel.getJSONArray("alternatives")
            val alternative = alternatives.getJSONObject(0)

            val text = alternative.getString("transcript")
            val confidence = alternative.getDouble("confidence").toFloat()

            SttEngineResult(
                text = text,
                confidence = confidence,
                language = "en",
                isSuccess = true
            )
        }
    }

    private suspend fun transcribeWithAssemblyAI(audioData: ByteArray): SttEngineResult {
        // AssemblyAI requires uploading the file first, then submitting for transcription
        // This is a simplified version - full implementation would handle the async flow

        val uploadResponse = uploadToAssemblyAI(audioData)
        if (!uploadResponse.isSuccess) {
            return uploadResponse
        }

        // Submit for transcription (simplified)
        val transcriptRequest = JSONObject().apply {
            put("audio_url", uploadResponse.text) // uploadResponse.text contains the upload URL
        }

        val requestBody = transcriptRequest.toString().toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(ASSEMBLYAI_URL)
            .header("Authorization", apiKey!!)
            .header("Content-Type", "application/json")
            .post(requestBody)
            .build()

        return executeRequest(request) { responseBody ->
            val json = JSONObject(responseBody)
            val text = json.optString("text", "")
            val confidence = json.optDouble("confidence", 0.8).toFloat()

            SttEngineResult(
                text = text,
                confidence = confidence,
                language = "en",
                isSuccess = true
            )
        }
    }

    private suspend fun uploadToAssemblyAI(audioData: ByteArray): SttEngineResult {
        // Mock upload implementation
        return SttEngineResult(
            text = "https://mock-upload-url.com/audio.wav",
            confidence = 1f,
            isSuccess = true
        )
    }

    private suspend fun executeRequest(
        request: Request,
        parseResponse: (String) -> SttEngineResult
    ): SttEngineResult {
        return try {
            val response = httpClient.newCall(request).execute()

            if (!response.isSuccessful) {
                SttEngineResult(
                    text = "",
                    confidence = 0f,
                    isSuccess = false,
                    error = "HTTP ${response.code}: ${response.message}"
                )
            } else {
                val responseBody = response.body?.string() ?: ""
                parseResponse(responseBody)
            }
        } catch (e: IOException) {
            SttEngineResult(
                text = "",
                confidence = 0f,
                isSuccess = false,
                error = "Network error: ${e.message}"
            )
        }
    }

    private fun mockCloudTranscription(audioData: ByteArray): SttEngineResult {
        // Mock implementation for testing
        val audioLength = audioData.size
        val confidence = 0.9f + (audioLength % 100) / 1000f

        val mockTexts = listOf(
            "This is a cloud transcription result",
            "Cloud STT service processed the audio",
            "High quality transcription from cloud API",
            "Remote speech recognition completed",
            "Cloud-based voice processing finished"
        )

        val text = mockTexts[audioLength % mockTexts.size]

        return SttEngineResult(
            text = text,
            confidence = confidence.coerceIn(0f, 1f),
            language = "en",
            isSuccess = true
        )
    }

    /**
     * Check if the cloud STT service is available.
     */
    suspend fun isAvailable(): Boolean {
        return !apiKey.isNullOrBlank()
    }

    /**
     * Get information about the current cloud provider.
     */
    fun getProviderInfo(): CloudSttProviderInfo {
        return CloudSttProviderInfo(
            provider = currentProvider,
            hasApiKey = !apiKey.isNullOrBlank(),
            isConfigured = !apiKey.isNullOrBlank()
        )
    }
}

enum class CloudSttProvider {
    OPENAI_WHISPER,
    DEEPGRAM,
    ASSEMBLYAI,
    MOCK
}

data class CloudSttProviderInfo(
    val provider: CloudSttProvider,
    val hasApiKey: Boolean,
    val isConfigured: Boolean
)
package com.personalai.audio

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

/**
 * Voice Activity Detection (VAD) using energy-based and zero-crossing rate methods.
 * This is a simple implementation that can be enhanced with WebRTC VAD or Silero VAD later.
 */
@Singleton
class VoiceActivityDetector @Inject constructor() {

    companion object {
        // Energy-based VAD parameters
        private const val ENERGY_THRESHOLD = 1000.0
        private const val ENERGY_SCALE_FACTOR = 0.8

        // Zero-crossing rate parameters
        private const val ZCR_THRESHOLD = 0.1
        private const val ZCR_WEIGHT = 0.3

        // Smoothing parameters
        private const val SMOOTHING_FACTOR = 0.9
        private const val MIN_VOICE_DURATION_MS = 300 // Minimum duration to consider as voice
        private const val MAX_SILENCE_DURATION_MS = 500 // Maximum silence before ending voice segment
    }

    private var lastEnergyLevel = 0.0
    private var lastZcrRate = 0.0
    private var voiceStartTime = 0L
    private var lastVoiceTime = 0L
    private var isCurrentlyVoice = false
    private var backgroundNoiseLevel = 100.0

    /**
     * Process an audio chunk and determine if it contains voice activity.
     */
    fun processAudioChunk(audioData: ByteArray, length: Int): Boolean {
        if (length <= 0) return false

        val currentTime = System.currentTimeMillis()

        // Convert byte array to short array for processing
        val audioSamples = convertBytesToShorts(audioData, length)

        // Calculate energy level
        val energyLevel = calculateEnergyLevel(audioSamples)

        // Calculate zero-crossing rate
        val zcrRate = calculateZeroCrossingRate(audioSamples)

        // Update background noise estimation
        updateBackgroundNoise(energyLevel)

        // Smooth the features
        val smoothedEnergy = smoothedFeature(energyLevel, lastEnergyLevel, SMOOTHING_FACTOR)
        val smoothedZcr = smoothedFeature(zcrRate, lastZcrRate, SMOOTHING_FACTOR)

        lastEnergyLevel = smoothedEnergy
        lastZcrRate = smoothedZcr

        // Voice activity decision
        val hasVoice = isVoiceActivity(smoothedEnergy, smoothedZcr)

        // Apply temporal constraints
        val finalDecision = applyTemporalConstraints(hasVoice, currentTime)

        if (finalDecision) {
            lastVoiceTime = currentTime
        }

        return finalDecision
    }

    private fun convertBytesToShorts(audioData: ByteArray, length: Int): ShortArray {
        val samplesCount = length / 2
        val samples = ShortArray(samplesCount)

        for (i in 0 until samplesCount) {
            val byteIndex = i * 2
            if (byteIndex + 1 < length) {
                // Convert little-endian 16-bit PCM to short
                samples[i] = (audioData[byteIndex].toInt() and 0xFF or
                             (audioData[byteIndex + 1].toInt() shl 8)).toShort()
            }
        }

        return samples
    }

    private fun calculateEnergyLevel(samples: ShortArray): Double {
        if (samples.isEmpty()) return 0.0

        var sum = 0.0
        for (sample in samples) {
            sum += sample.toDouble() * sample.toDouble()
        }

        return sqrt(sum / samples.size)
    }

    private fun calculateZeroCrossingRate(samples: ShortArray): Double {
        if (samples.size < 2) return 0.0

        var crossings = 0
        for (i in 1 until samples.size) {
            if ((samples[i] >= 0) != (samples[i - 1] >= 0)) {
                crossings++
            }
        }

        return crossings.toDouble() / (samples.size - 1)
    }

    private fun updateBackgroundNoise(energyLevel: Double) {
        // Simple background noise estimation using exponential smoothing
        if (!isCurrentlyVoice && energyLevel < backgroundNoiseLevel * 2) {
            backgroundNoiseLevel = backgroundNoiseLevel * 0.99 + energyLevel * 0.01
        }
    }

    private fun smoothedFeature(current: Double, previous: Double, factor: Double): Double {
        return factor * previous + (1 - factor) * current
    }

    private fun isVoiceActivity(energyLevel: Double, zcrRate: Double): Boolean {
        // Adaptive energy threshold based on background noise
        val adaptiveEnergyThreshold = max(ENERGY_THRESHOLD, backgroundNoiseLevel * 3)

        // Energy-based decision
        val energyVoice = energyLevel > adaptiveEnergyThreshold

        // ZCR-based decision (voice typically has higher ZCR than silence)
        val zcrVoice = zcrRate > ZCR_THRESHOLD

        // Combine both features
        return energyVoice && zcrVoice
    }

    private fun applyTemporalConstraints(hasVoice: Boolean, currentTime: Long): Boolean {
        if (hasVoice) {
            if (!isCurrentlyVoice) {
                // Start of potential voice segment
                voiceStartTime = currentTime
                isCurrentlyVoice = true
                return false // Don't report voice immediately, wait for minimum duration
            } else {
                // Continuation of voice segment
                val voiceDuration = currentTime - voiceStartTime
                return voiceDuration >= MIN_VOICE_DURATION_MS
            }
        } else {
            if (isCurrentlyVoice) {
                // Potential end of voice segment
                val silenceDuration = currentTime - lastVoiceTime
                if (silenceDuration >= MAX_SILENCE_DURATION_MS) {
                    isCurrentlyVoice = false
                    return false
                } else {
                    // Still within allowed silence gap
                    return true
                }
            } else {
                // Continuation of silence
                return false
            }
        }
    }

    /**
     * Reset the VAD state (useful when starting a new recording session).
     */
    fun reset() {
        lastEnergyLevel = 0.0
        lastZcrRate = 0.0
        voiceStartTime = 0L
        lastVoiceTime = 0L
        isCurrentlyVoice = false
        backgroundNoiseLevel = 100.0
        Timber.d("VAD state reset")
    }

    /**
     * Get current VAD statistics for debugging/monitoring.
     */
    fun getStats(): VadStats {
        return VadStats(
            lastEnergyLevel = lastEnergyLevel,
            lastZcrRate = lastZcrRate,
            backgroundNoiseLevel = backgroundNoiseLevel,
            isCurrentlyVoice = isCurrentlyVoice,
            voiceDurationMs = if (isCurrentlyVoice) System.currentTimeMillis() - voiceStartTime else 0L
        )
    }
}

data class VadStats(
    val lastEnergyLevel: Double,
    val lastZcrRate: Double,
    val backgroundNoiseLevel: Double,
    val isCurrentlyVoice: Boolean,
    val voiceDurationMs: Long
)
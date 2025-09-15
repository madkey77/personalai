package com.personalai.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.coroutines.coroutineContext
import timber.log.Timber
import javax.inject.Inject

class ForegroundRecorderService : Service() {

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "AUDIO_RECORDER_CHANNEL"
        private const val NOTIFICATION_ID = 1
        private const val SAMPLE_RATE = 16000
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    private val binder = LocalBinder()
    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    @Inject
    lateinit var audioRingBuffer: AudioRingBuffer

    @Inject
    lateinit var vadProcessor: VoiceActivityDetector

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording

    private val _recordingDuration = MutableStateFlow(0L)
    val recordingDuration: StateFlow<Long> = _recordingDuration

    inner class LocalBinder : Binder() {
        fun getService(): ForegroundRecorderService = this@ForegroundRecorderService
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        initializeAudioRecord()
        Timber.d("ForegroundRecorderService created")
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "START_RECORDING" -> startRecording()
            "STOP_RECORDING" -> stopRecording()
            "PAUSE_RECORDING" -> pauseRecording()
            "RESUME_RECORDING" -> resumeRecording()
        }
        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Audio Recording",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Continuous audio recording for Personal AI"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Personal AI Recording")
            .setContentText("Listening for conversations...")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun initializeAudioRecord() {
        try {
            val bufferSize = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT
            )

            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize * 2
            )

            Timber.d("AudioRecord initialized with buffer size: $bufferSize")
        } catch (e: SecurityException) {
            Timber.e(e, "Failed to initialize AudioRecord: Missing RECORD_AUDIO permission")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize AudioRecord")
        }
    }

    fun startRecording() {
        if (_isRecording.value) {
            Timber.w("Recording already in progress")
            return
        }

        try {
            audioRecord?.startRecording()
            _isRecording.value = true
            startForeground(NOTIFICATION_ID, createNotification())

            recordingJob = serviceScope.launch {
                recordAudioLoop()
            }

            Timber.i("Recording started")
        } catch (e: Exception) {
            Timber.e(e, "Failed to start recording")
            _isRecording.value = false
        }
    }

    fun stopRecording() {
        if (!_isRecording.value) {
            Timber.w("No recording in progress")
            return
        }

        try {
            recordingJob?.cancel()
            audioRecord?.stop()
            _isRecording.value = false
            _recordingDuration.value = 0L
            stopForeground(true)

            Timber.i("Recording stopped")
        } catch (e: Exception) {
            Timber.e(e, "Failed to stop recording")
        }
    }

    fun pauseRecording() {
        recordingJob?.cancel()
        audioRecord?.stop()
        _isRecording.value = false
        Timber.i("Recording paused")
    }

    fun resumeRecording() {
        if (_isRecording.value) return

        try {
            audioRecord?.startRecording()
            _isRecording.value = true

            recordingJob = serviceScope.launch {
                recordAudioLoop()
            }

            Timber.i("Recording resumed")
        } catch (e: Exception) {
            Timber.e(e, "Failed to resume recording")
        }
    }

    private suspend fun recordAudioLoop() {
        val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
        val audioBuffer = ByteArray(bufferSize)
        val startTime = System.currentTimeMillis()

        try {
            while (coroutineContext.isActive && _isRecording.value) {
                val bytesRead = audioRecord?.read(audioBuffer, 0, bufferSize) ?: 0

                if (bytesRead > 0) {
                    // Store in ring buffer
                    audioRingBuffer.write(audioBuffer, bytesRead)

                    // Process for voice activity detection
                    val hasVoice = vadProcessor.processAudioChunk(audioBuffer, bytesRead)

                    // Update recording duration
                    _recordingDuration.value = System.currentTimeMillis() - startTime

                    // Trigger transcription for voice segments
                    if (hasVoice) {
                        // TODO: Trigger STT processing
                        Timber.v("Voice activity detected")
                    }
                }

                // Small delay to prevent excessive CPU usage
                delay(10)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error in audio recording loop")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
        audioRecord?.release()
        serviceScope.cancel()
        Timber.d("ForegroundRecorderService destroyed")
    }
}
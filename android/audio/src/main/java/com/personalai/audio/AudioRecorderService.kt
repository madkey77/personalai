package com.personalai.audio

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean

class AudioRecorderService : Service() {

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "AudioRecorderChannel"
        private const val SAMPLE_RATE = 44100
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val BUFFER_DURATION_MINUTES = 30
    }

    private var audioRecord: AudioRecord? = null
    private val isRecording = AtomicBoolean(false)
    private var recordingJob: Job? = null
    private val ringBuffer = RingBuffer(BUFFER_DURATION_MINUTES * 60 * SAMPLE_RATE * 2) // 30 minutes in bytes

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Timber.d("AudioRecorderService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "START_RECORDING" -> startRecording()
            "STOP_RECORDING" -> stopRecording()
            "SAVE_SESSION" -> {
                val durationMinutes = intent.getIntExtra("duration", 30)
                saveSession(durationMinutes)
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Audio Recording",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Continuous audio recording for Personal AI"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Personal AI Recording")
            .setContentText("Continuously recording audio...")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build()
    }

    private fun startRecording() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Timber.e("Audio recording permission not granted")
            stopSelf()
            return
        }

        try {
            val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                Timber.e("AudioRecord not initialized properly")
                return
            }

            startForeground(NOTIFICATION_ID, createNotification())

            audioRecord?.startRecording()
            isRecording.set(true)

            recordingJob = CoroutineScope(Dispatchers.IO).launch {
                val buffer = ByteArray(bufferSize)

                while (isRecording.get()) {
                    val bytesRead = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (bytesRead > 0) {
                        ringBuffer.write(buffer, bytesRead)
                    }
                }
            }

            Timber.d("Audio recording started")
        } catch (e: Exception) {
            Timber.e(e, "Failed to start recording")
            stopRecording()
        }
    }

    private fun stopRecording() {
        isRecording.set(false)
        recordingJob?.cancel()

        audioRecord?.apply {
            if (state == AudioRecord.STATE_INITIALIZED) {
                stop()
            }
            release()
        }
        audioRecord = null

        stopForeground(true)
        Timber.d("Audio recording stopped")
    }

    private fun saveSession(durationMinutes: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val bytesToSave = durationMinutes * 60 * SAMPLE_RATE * 2 // 2 bytes per sample
                val audioData = ringBuffer.readLast(bytesToSave)

                if (audioData.isNotEmpty()) {
                    val filename = "session_${System.currentTimeMillis()}.pcm"
                    val file = File(filesDir, filename)

                    FileOutputStream(file).use { fos ->
                        fos.write(audioData)
                    }

                    Timber.d("Session saved: ${file.absolutePath}")

                    // Here you would typically:
                    // 1. Convert PCM to WAV/MP3
                    // 2. Save to database
                    // 3. Trigger transcription
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to save session")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
        Timber.d("AudioRecorderService destroyed")
    }
}

class RingBuffer(private val capacity: Int) {
    private val buffer = ByteArray(capacity)
    private var writePosition = 0
    private var size = 0

    @Synchronized
    fun write(data: ByteArray, length: Int) {
        for (i in 0 until length) {
            buffer[writePosition] = data[i]
            writePosition = (writePosition + 1) % capacity
            if (size < capacity) size++
        }
    }

    @Synchronized
    fun readLast(bytes: Int): ByteArray {
        val bytesToRead = minOf(bytes, size)
        val result = ByteArray(bytesToRead)

        var readPosition = (writePosition - bytesToRead + capacity) % capacity

        for (i in 0 until bytesToRead) {
            result[i] = buffer[readPosition]
            readPosition = (readPosition + 1) % capacity
        }

        return result
    }
}
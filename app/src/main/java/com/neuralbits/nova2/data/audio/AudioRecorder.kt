package com.neuralbits.nova2.data.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlin.coroutines.coroutineContext

class AudioRecorder(
    private val context: Context
) {
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    companion object {
        private const val TAG = "AudioRecorder"
        private const val SAMPLE_RATE = 16000
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val BUFFER_SIZE_FACTOR = 4
        private const val READ_CHUNK_SIZE = 1024
    }

    private val minBufferSize = AudioRecord.getMinBufferSize(
        SAMPLE_RATE,
        CHANNEL_CONFIG,
        AUDIO_FORMAT
    )

    private val bufferSize = if (minBufferSize != AudioRecord.ERROR_BAD_VALUE) {
        maxOf(minBufferSize * BUFFER_SIZE_FACTOR, READ_CHUNK_SIZE * 2)
    } else {
        8192
    }

    fun startRecording(): Flow<ByteArray> = flow {
        try {
            // Check for microphone permission
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                throw AudioRecordingException("Microphone permission not granted")
            }

            Log.d(TAG, "Starting audio recording with buffer size: $bufferSize")

            if (minBufferSize == AudioRecord.ERROR_BAD_VALUE || minBufferSize == AudioRecord.ERROR) {
                throw AudioRecordingException("Invalid audio configuration")
            }

            try {
                audioRecord = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    SAMPLE_RATE,
                    CHANNEL_CONFIG,
                    AUDIO_FORMAT,
                    bufferSize
                )
            } catch (e: SecurityException) {
                throw AudioRecordingException("Microphone permission denied", e)
            } catch (e: IllegalArgumentException) {
                throw AudioRecordingException("Invalid audio parameters", e)
            }

            val audioRecord = this@AudioRecorder.audioRecord
            if (audioRecord == null || audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                throw AudioRecordingException("Failed to initialize AudioRecord. State: ${audioRecord?.state}")
            }

            try {
                audioRecord.startRecording()
                isRecording = true
                Log.d(TAG, "AudioRecord started successfully")
            } catch (e: IllegalStateException) {
                throw AudioRecordingException("Failed to start recording", e)
            }

            val readBuffer = ByteArray(READ_CHUNK_SIZE)

            while (coroutineContext.isActive && isRecording) {
                try {
                    val bytesRead = audioRecord.read(readBuffer, 0, readBuffer.size)

                    when {
                        bytesRead > 0 -> {
                            val audioData = readBuffer.copyOf(bytesRead)
                            emit(audioData)
                        }

                        bytesRead == AudioRecord.ERROR_INVALID_OPERATION -> {
                            Log.e(TAG, "AudioRecord read error: Invalid operation")
                            break
                        }

                        bytesRead == AudioRecord.ERROR_BAD_VALUE -> {
                            Log.e(TAG, "AudioRecord read error: Bad value")
                            break
                        }

                        bytesRead == 0 -> {
                            delay(10)
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error reading audio data", e)
                    break
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start recording", e)
            // Ensure cleanup even if initialization fails
            stopRecording()
            throw AudioRecordingException("Failed to record audio: ${e.message}", e)
        } finally {
            // Only call stopRecording here if we're no longer actively recording
            if (!isRecording) {
                stopRecording()
            }
        }
    }

    fun stopRecording() {
        Log.d(TAG, "Stopping audio recording")
        isRecording = false

        audioRecord?.apply {
            try {
                if (recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    stop()
                    Log.d(TAG, "AudioRecord stopped")
                }
                if (state == AudioRecord.STATE_INITIALIZED) {
                    release()
                    Log.d(TAG, "AudioRecord released")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error stopping AudioRecord", e)
            }
        }
        audioRecord = null
    }

    fun isRecording(): Boolean =
        isRecording && audioRecord?.recordingState == AudioRecord.RECORDSTATE_RECORDING
}

class AudioRecordingException(message: String, cause: Throwable? = null) : Exception(message, cause)
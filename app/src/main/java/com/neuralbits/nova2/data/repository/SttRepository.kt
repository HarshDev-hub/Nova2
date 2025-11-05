package com.neuralbits.nova2.data.repository

import com.neuralbits.nova2.data.audio.AudioRecorder
import com.neuralbits.nova2.data.model.DeepgramConfig
import com.neuralbits.nova2.data.model.DiarizedTranscription
import com.neuralbits.nova2.data.model.SttState
import com.neuralbits.nova2.data.model.TranscriptionResult
import com.neuralbits.nova2.data.model.WordInfo
import com.neuralbits.nova2.data.network.DeepgramWebSocketClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SttRepository @Inject constructor(
    private val audioRecorder: AudioRecorder,
    private val deepgramClient: DeepgramWebSocketClient
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // State flows
    private val _sttState = MutableStateFlow<SttState>(SttState.Idle)
    val sttState: StateFlow<SttState> = _sttState.asStateFlow()

    private val _transcriptionResults = MutableStateFlow<List<TranscriptionResult>>(emptyList())
    val transcriptionResults: StateFlow<List<TranscriptionResult>> =
        _transcriptionResults.asStateFlow()

    private val _diarizedTranscriptions = MutableStateFlow<List<DiarizedTranscription>>(emptyList())
    val diarizedTranscriptions: StateFlow<List<DiarizedTranscription>> =
        _diarizedTranscriptions.asStateFlow()

    private val _currentTranscription = MutableStateFlow("")
    val currentTranscription: StateFlow<String> = _currentTranscription.asStateFlow()

    // Simplified configuration to avoid 400 errors
    private val deepgramConfig = DeepgramConfig(
        model = "nova-2",
        language = "hi", // Start with English, add Hindi later once working
        diarize = true,
        punctuate = true,
        smartFormat = true,
        interimResults = true
    )

    fun startTranscription(apiKey: String) {
        if (_sttState.value != SttState.Idle) {
            return // Already running
        }

        _sttState.value = SttState.Listening

        try {
            // Start Deepgram connection
            val transcriptionFlow = deepgramClient.connect(apiKey, deepgramConfig)

            // Start audio recording
            val audioFlow = audioRecorder.startRecording()

            // Handle audio flow for sending to Deepgram
            audioFlow
                .catch { throwable ->
                    _sttState.value = SttState.Error(throwable.message ?: "Audio recording error")
                }
                .onEach { audioData ->
                    deepgramClient.sendAudioData(audioData)
                }
                .launchIn(repositoryScope)

            // Handle transcription results with better live updates
            transcriptionFlow
                .catch { throwable ->
                    _sttState.value = SttState.Error(throwable.message ?: "Transcription error")
                }
                .onEach { result ->
                    handleTranscriptionResult(result)
                }
                .launchIn(repositoryScope)

        } catch (e: Exception) {
            _sttState.value = SttState.Error(e.message ?: "Failed to start transcription")
        }
    }

    fun stopTranscription() {
        _sttState.value = SttState.Processing

        audioRecorder.stopRecording()
        deepgramClient.disconnect()

        _sttState.value = SttState.Idle
    }

    fun clearTranscriptions() {
        _transcriptionResults.value = emptyList()
        _diarizedTranscriptions.value = emptyList()
        _currentTranscription.value = ""
    }

    private fun handleTranscriptionResult(result: TranscriptionResult) {
        // Update current transcription for interim results with better live display
        if (!result.isFinal) {
            // Show live interim results - this gives real-time feedback
            _currentTranscription.value = result.transcript
        } else {
            // Add to final results when transcription is complete
            val currentResults = _transcriptionResults.value.toMutableList()
            currentResults.add(result)
            _transcriptionResults.value = currentResults

            // Create diarized transcription if speaker info is available
            if (result.speaker != null && result.startTime != null && result.endTime != null) {
                val diarizedTranscription = DiarizedTranscription(
                    id = UUID.randomUUID().toString(),
                    transcript = result.transcript,
                    confidence = result.confidence,
                    speaker = result.speaker,
                    startTime = result.startTime,
                    endTime = result.endTime,
                    language = result.language,
                    words = emptyList() // Would be populated with word-level data if available
                )

                val currentDiarized = _diarizedTranscriptions.value.toMutableList()
                currentDiarized.add(diarizedTranscription)
                _diarizedTranscriptions.value = currentDiarized
            }

            // Clear current transcription after final result is processed
            _currentTranscription.value = ""
        }
    }

    fun getTranscriptionsByLanguage(language: String): Flow<List<TranscriptionResult>> {
        return transcriptionResults.map { transcriptions ->
            transcriptions.filter { it.language == language }
        }
    }

    fun getTranscriptionsBySpeaker(speaker: Int): Flow<List<DiarizedTranscription>> {
        return diarizedTranscriptions.map { diarized ->
            diarized.filter { it.speaker == speaker }
        }
    }

    fun getSpeakerCount(): Int {
        return _diarizedTranscriptions.value.distinctBy { it.speaker }.size
    }

    fun getLanguageBreakdown(): Map<String, Int> {
        return _transcriptionResults.value
            .groupingBy { it.language ?: "unknown" }
            .eachCount()
    }

    fun dispose() {
        repositoryScope.cancel()
        audioRecorder.stopRecording()
        deepgramClient.disconnect()
    }
}
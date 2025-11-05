package com.neuralbits.nova2.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuralbits.nova2.data.model.ApiConfig
import com.neuralbits.nova2.data.model.DiarizedTranscription
import com.neuralbits.nova2.data.model.SttState
import com.neuralbits.nova2.data.model.TranscriptionResult
import com.neuralbits.nova2.data.repository.SttRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SttViewModel @Inject constructor(
    private val sttRepository: SttRepository
) : ViewModel() {

    companion object {
        private const val TAG = "SttViewModel"
    }

    // UI State
    data class UiState(
        val sttState: SttState = SttState.Idle,
        val currentTranscription: String = "",
        val transcriptionResults: List<TranscriptionResult> = emptyList(),
        val diarizedTranscriptions: List<DiarizedTranscription> = emptyList(),
        val speakerCount: Int = 0,
        val languageBreakdown: Map<String, Int> = emptyMap(),
        val isPermissionGranted: Boolean = false,
        val errorMessage: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // Deepgram API key - automatically loaded from ApiConfig
    private val _apiKey = MutableStateFlow(ApiConfig.getSecureApiKey())
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    init {
        observeRepositoryState()

        // Log the API key status for debugging
        val currentApiKey = _apiKey.value
        Log.d(TAG, "ViewModel initialized with API key length: ${currentApiKey.length}")
        Log.d(TAG, "API key validation: ${ApiConfig.isValidApiKey(currentApiKey)}")
    }

    private fun observeRepositoryState() {
        // Combine all repository flows to create UI state
        combine(
            sttRepository.sttState,
            sttRepository.currentTranscription,
            sttRepository.transcriptionResults,
            sttRepository.diarizedTranscriptions
        ) { sttState, currentTranscription, transcriptionResults, diarizedTranscriptions ->
            Log.d(
                TAG,
                "UI State update - Current: '$currentTranscription', Final results: ${transcriptionResults.size}"
            )
            _uiState.value = _uiState.value.copy(
                sttState = sttState,
                currentTranscription = currentTranscription,
                transcriptionResults = transcriptionResults,
                diarizedTranscriptions = diarizedTranscriptions,
                speakerCount = sttRepository.getSpeakerCount(),
                languageBreakdown = sttRepository.getLanguageBreakdown(),
                errorMessage = if (sttState is SttState.Error) sttState.message else null
            )
        }.launchIn(viewModelScope)
    }

    fun setApiKey(apiKey: String) {
        _apiKey.value = apiKey
    }

    fun startTranscription() {
        val currentApiKey = _apiKey.value

        Log.d(TAG, "startTranscription called")
        Log.d(
            TAG,
            "Current API key: ${currentApiKey.take(10)}... (length: ${currentApiKey.length})"
        )
        Log.d(TAG, "API key validation result: ${ApiConfig.isValidApiKey(currentApiKey)}")

        if (!ApiConfig.isValidApiKey(currentApiKey)) {
            Log.e(TAG, "API key validation failed")
            _uiState.value = _uiState.value.copy(
                errorMessage = "Invalid Deepgram API key. Please check your configuration."
            )
            return
        }

        Log.d(TAG, "Permission granted: ${_uiState.value.isPermissionGranted}")
        if (!_uiState.value.isPermissionGranted) {
            Log.e(TAG, "Microphone permission not granted")
            _uiState.value = _uiState.value.copy(
                errorMessage = "Microphone permission is required"
            )
            return
        }

        Log.d(TAG, "Starting transcription with valid API key and permissions")
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting transcription with API key validation")
                sttRepository.startTranscription(currentApiKey)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start transcription", e)
                val errorMessage = when {
                    e.message?.contains("400", ignoreCase = true) == true ||
                            e.message?.contains("Bad Request", ignoreCase = true) == true ->
                        "Invalid API configuration. Please check your Deepgram API key and settings."

                    e.message?.contains("401", ignoreCase = true) == true ||
                            e.message?.contains("Unauthorized", ignoreCase = true) == true ->
                        "Invalid API key. Please check your Deepgram API key."

                    e.message?.contains("403", ignoreCase = true) == true ||
                            e.message?.contains("Forbidden", ignoreCase = true) == true ->
                        "API key doesn't have required permissions for speech recognition."

                    e.message?.contains("permission", ignoreCase = true) == true ->
                        "Microphone permission is required for speech recognition"
                    e.message?.contains("audio", ignoreCase = true) == true ->
                        "Audio recording failed. Please check your microphone settings"
                    e.message?.contains("network", ignoreCase = true) == true ->
                        "Network connection failed. Please check your internet connection"
                    else -> e.message ?: "Failed to start transcription"
                }
                _uiState.value = _uiState.value.copy(
                    errorMessage = errorMessage
                )
            }
        }
    }

    fun stopTranscription() {
        viewModelScope.launch {
            sttRepository.stopTranscription()
        }
    }

    fun clearTranscriptions() {
        viewModelScope.launch {
            sttRepository.clearTranscriptions()
        }
    }

    fun onPermissionGranted() {
        _uiState.value = _uiState.value.copy(
            isPermissionGranted = true,
            errorMessage = null
        )
    }

    fun onPermissionDenied() {
        _uiState.value = _uiState.value.copy(
            isPermissionGranted = false,
            errorMessage = "Microphone permission is required for speech recognition"
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun getTranscriptionsByLanguage(language: String): List<TranscriptionResult> {
        return _uiState.value.transcriptionResults.filter { it.language == language }
    }

    fun getTranscriptionsBySpeaker(speaker: Int): List<DiarizedTranscription> {
        return _uiState.value.diarizedTranscriptions.filter { it.speaker == speaker }
    }

    fun getHindiTranscriptions(): List<TranscriptionResult> {
        return getTranscriptionsByLanguage("hindi")
    }

    fun getEnglishTranscriptions(): List<TranscriptionResult> {
        return getTranscriptionsByLanguage("english")
    }

    fun getMixedLanguageTranscriptions(): List<TranscriptionResult> {
        return getTranscriptionsByLanguage("mixed")
    }

    override fun onCleared() {
        super.onCleared()
        sttRepository.dispose()
    }
}
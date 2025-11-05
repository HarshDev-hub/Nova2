package com.neuralbits.nova2.data.model

import com.google.gson.annotations.SerializedName

// Deepgram WebSocket Configuration
data class DeepgramConfig(
    @SerializedName("model") val model: String = "nova-2",
    @SerializedName("language") val language: String = "en", // Start with English only for debugging
    @SerializedName("punctuate") val punctuate: Boolean = true,
    @SerializedName("diarize") val diarize: Boolean = true,
    @SerializedName("smart_format") val smartFormat: Boolean = true,
    @SerializedName("encoding") val encoding: String = "linear16",
    @SerializedName("sample_rate") val sampleRate: Int = 16000,
    @SerializedName("channels") val channels: Int = 1,
    @SerializedName("interim_results") val interimResults: Boolean = true
    // Removed potentially problematic parameters
)

// STT State
sealed class SttState {
    object Idle : SttState()
    object Listening : SttState()
    object Processing : SttState()
    data class Error(val message: String) : SttState()
}

// Transcription Result
data class TranscriptionResult(
    val transcript: String,
    val confidence: Float,
    val isFinal: Boolean = false,
    val speaker: Int? = null, // Speaker ID from diarization
    val startTime: Double? = null,
    val endTime: Double? = null,
    val language: String? = null // Detected language (hindi/english)
)

// Word-level information with speaker and timing
data class WordInfo(
    val word: String,
    val confidence: Float,
    val start: Double,
    val end: Double,
    val speaker: Int? = null
)

// Complete transcription with diarization
data class DiarizedTranscription(
    val id: String,
    val transcript: String,
    val confidence: Float,
    val speaker: Int,
    val startTime: Double,
    val endTime: Double,
    val language: String?,
    val words: List<WordInfo> = emptyList()
)

// Deepgram Response Models
data class DeepgramResponse(
    @SerializedName("type") val type: String,
    @SerializedName("channel_index") val channelIndex: List<Int>? = null,
    @SerializedName("duration") val duration: Double? = null,
    @SerializedName("start") val start: Double? = null,
    @SerializedName("is_final") val isFinal: Boolean? = null,
    @SerializedName("channel") val channel: Channel? = null
)

data class Channel(
    @SerializedName("alternatives") val alternatives: List<Alternative>
)

data class Alternative(
    @SerializedName("transcript") val transcript: String,
    @SerializedName("confidence") val confidence: Double,
    @SerializedName("words") val words: List<Word>? = null
)

data class Word(
    @SerializedName("word") val word: String,
    @SerializedName("start") val start: Double,
    @SerializedName("end") val end: Double,
    @SerializedName("confidence") val confidence: Double,
    @SerializedName("speaker") val speaker: Int? = null
)

// Audio configuration
data class AudioConfig(
    val sampleRate: Int = 16000,
    val channels: Int = 1,
    val encoding: String = "LINEAR16",
    val bitDepth: Int = 16
)
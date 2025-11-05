package com.neuralbits.nova2.data.network

import android.util.Log
import com.google.gson.Gson
import com.neuralbits.nova2.data.model.DeepgramConfig
import com.neuralbits.nova2.data.model.DeepgramResponse
import com.neuralbits.nova2.data.model.TranscriptionResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepgramWebSocketClient @Inject constructor(
    private val gson: Gson
) {
    private var webSocket: WebSocket? = null
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS) // No timeout for continuous streaming
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val TAG = "DeepgramWebSocket"
        private const val DEEPGRAM_WSS_URL = "wss://api.deepgram.com/v1/listen"
        private const val KEEP_ALIVE_INTERVAL = 5000L // 5 seconds
    }

    fun connect(
        apiKey: String,
        config: DeepgramConfig = DeepgramConfig()
    ): Flow<TranscriptionResult> = callbackFlow {
        val queryParams = buildQueryParams(config)
        val url = "$DEEPGRAM_WSS_URL?$queryParams"

        Log.d(TAG, "Connecting to Deepgram with URL: $url")

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Token $apiKey")
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected successfully - Response code: ${response.code}")
                startKeepAlive(webSocket)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    Log.d(TAG, "Received message: $text")
                    val response = gson.fromJson(text, DeepgramResponse::class.java)
                    val transcriptionResult = parseDeepgramResponse(response)
                    transcriptionResult?.let { result ->
                        Log.d(TAG, "Parsed result: ${result.transcript} (${result.language})")
                        trySend(result)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing message", e)
                    // Handle parsing errors
                    trySend(
                        TranscriptionResult(
                            transcript = "",
                            confidence = 0f,
                            isFinal = false
                        )
                    )
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                val errorMsg = when {
                    response?.code == 400 -> "Bad Request - Check API key and parameters. Response: ${response.body?.string()}"
                    response?.code == 401 -> "Unauthorized - Invalid API key"
                    response?.code == 403 -> "Forbidden - API key doesn't have required permissions"
                    response != null -> "HTTP Error ${response.code}: ${response.message}"
                    else -> "Connection failed: ${t.message}"
                }
                Log.e(TAG, "WebSocket failure: $errorMsg", t)
                close(RuntimeException(errorMsg))
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $code - $reason")
                close()
            }
        })

        awaitClose {
            disconnect()
        }
    }

    fun sendAudioData(audioData: ByteArray) {
        webSocket?.send(ByteString.of(*audioData))
    }

    fun disconnect() {
        Log.d(TAG, "Disconnecting WebSocket")
        webSocket?.close(1000, "Closing connection")
        webSocket = null
    }

    private fun buildQueryParams(config: DeepgramConfig): String {
        return with(config) {
            listOf(
                "model=$model",
                "language=$language",
                "punctuate=$punctuate",
                "diarize=$diarize",
                "smart_format=$smartFormat",
                "encoding=$encoding",
                "sample_rate=$sampleRate",
                "channels=$channels",
                "interim_results=$interimResults"
            ).joinToString("&")
        }
    }

    private fun parseDeepgramResponse(response: DeepgramResponse): TranscriptionResult? {
        return when (response.type) {
            "Results" -> {
                val channel = response.channel
                val alternative = channel?.alternatives?.firstOrNull()

                if (alternative != null && alternative.transcript.isNotBlank()) {
                    val words = alternative.words
                    val speaker = words?.firstOrNull()?.speaker
                    val startTime = words?.minOfOrNull { it.start }
                    val endTime = words?.maxOfOrNull { it.end }

                    // Enhanced language detection and text processing
                    val (processedText, detectedLanguage) = processTranscriptForLanguage(alternative.transcript)

                    TranscriptionResult(
                        transcript = processedText,
                        confidence = alternative.confidence.toFloat(),
                        isFinal = response.isFinal ?: false,
                        speaker = speaker,
                        startTime = startTime,
                        endTime = endTime,
                        language = detectedLanguage
                    )
                } else null
            }

            "Metadata" -> null // Ignore metadata for now
            "SpeechStarted" -> null
            "UtteranceEnd" -> null
            else -> null
        }
    }

    private fun processTranscriptForLanguage(text: String): Pair<String, String> {
        val detectedLanguage = detectLanguage(text)

        return when (detectedLanguage) {
            "hindi" -> {
                // Try to transliterate Roman Hindi to Devanagari
                val hindiText = transliterateToHindi(text)
                Pair(hindiText, "hindi")
            }

            "mixed" -> {
                // Process mixed content - keep English as is, convert Hindi parts
                val processedText = processMixedContent(text)
                Pair(processedText, "mixed")
            }

            else -> Pair(text, detectedLanguage) // Keep English and unknown as is
        }
    }

    private fun detectLanguage(text: String): String {
        // Enhanced language detection for Hindi-English mixed content
        val hindiPattern = Regex("[\\u0900-\\u097F]+") // Devanagari script
        val englishPattern = Regex("[a-zA-Z]+") // Latin script

        val hindiMatches = hindiPattern.findAll(text).toList()
        val englishMatches = englishPattern.findAll(text).toList()

        val hindiCharCount = hindiMatches.sumOf { it.value.length }
        val englishCharCount = englishMatches.sumOf { it.value.length }

        // Check for common Hindi words in Roman script with better detection
        val romanHindiWords = listOf(
            "main", "mein", "mai", "hoon", "hun", "hai", "hain", "kya", "aur", "se", "ko",
            "ka", "ki", "ke", "nahin", "nahi", "kuch", "koi", "yeh", "ye", "woh", "wo",
            "jo", "jab", "kab", "kahan", "kaise", "kyun", "kyunki", "lekin", "par",
            "acha", "accha", "theek", "thik", "apna", "apne", "mere", "mera", "tera",
            "uska", "humara", "tumhara", "kaise", "kaisa", "kaisi", "karna", "karte",
            "karta", "karti", "bolna", "bolta", "bolte", "sunna", "sunta", "sunte",
            "dekho", "dekha", "dekhte", "samaj", "samjha", "samjho", "paani", "pani",
            "ghar", "ganga", "bharat", "hindustan", "desh", "shahar", "gaon"
        )

        val textLower = text.lowercase()
        val romanHindiCount = romanHindiWords.count { word ->
            textLower.contains("\\b$word\\b".toRegex())
        }

        Log.d(
            TAG,
            "Language detection - Hindi chars: $hindiCharCount, English chars: $englishCharCount, Roman Hindi words: $romanHindiCount"
        )

        return when {
            hindiCharCount > 0 && englishCharCount > 0 -> "mixed"
            hindiCharCount > 0 -> "hindi"
            romanHindiCount >= 2 -> "hindi" // If 2+ Hindi words found in Roman
            englishCharCount > hindiCharCount && romanHindiCount == 0 -> "english"
            romanHindiCount > 0 -> "mixed" // Some Hindi words with English
            else -> "english" // Default to English
        }
    }

    private fun transliterateToHindi(text: String): String {
        // Basic Roman to Devanagari transliteration for common words
        val transliterationMap = mapOf(
            // Pronouns
            "main" to "मैं", "mein" to "में", "mai" to "मैं",
            "hum" to "हम", "tum" to "तुम", "aap" to "आप",
            "yeh" to "यह", "ye" to "यह", "woh" to "वह", "wo" to "वह",

            // Verbs
            "hoon" to "हूं", "hun" to "हूं", "hai" to "है", "hain" to "हैं",
            "tha" to "था", "thi" to "थी", "the" to "थे", "thi" to "थीं",
            "karna" to "करना", "karta" to "करता", "karti" to "करती", "karte" to "करते",
            "bolna" to "बोलना", "bolta" to "बोलता", "bolti" to "बोलती", "bolte" to "बोलते",
            "dekho" to "देखो", "dekha" to "देखा", "dekhte" to "देखते", "dekhti" to "देखती",
            "sunna" to "सुनना", "sunta" to "सुनता", "sunti" to "सुनती", "sunte" to "सुनते",

            // Common words
            "kya" to "क्या", "aur" to "और", "se" to "से", "ko" to "को",
            "ka" to "का", "ki" to "की", "ke" to "के",
            "nahin" to "नहीं", "nahi" to "नहीं", "kuch" to "कुछ", "koi" to "कोई",
            "jab" to "जब", "kab" to "कब", "kahan" to "कहां", "kaise" to "कैसे",
            "kyun" to "क्यों", "kyunki" to "क्योंकि", "lekin" to "लेकिन", "par" to "पर",
            "acha" to "अच्छा", "accha" to "अच्छा", "theek" to "ठीक", "thik" to "ठीक",

            // Possessives
            "apna" to "अपना", "apne" to "अपने", "apni" to "अपनी",
            "mere" to "मेरे", "mera" to "मेरा", "meri" to "मेरी",
            "tere" to "तेरे", "tera" to "तेरा", "teri" to "तेरी",
            "uska" to "उसका", "uske" to "उसके", "uski" to "उसकी",
            "humara" to "हमारा", "humare" to "हमारे", "hamari" to "हमारी",
            "tumhara" to "तुम्हारा", "tumhare" to "तुम्हारे", "tumhari" to "तुम्हारी",

            // Places and things
            "ghar" to "घर", "paani" to "पानी", "pani" to "पानी",
            "desh" to "देश", "bharat" to "भारत", "hindustan" to "हिंदुस्तान",
            "shahar" to "शहर", "gaon" to "गांव",

            // Time
            "din" to "दिन", "raat" to "रात", "subah" to "सुबह", "sham" to "शाम",

            // Numbers (common ones)
            "ek" to "एक", "do" to "दो", "teen" to "तीन", "char" to "चार", "paanch" to "पांच"
        )

        var result = text

        // Replace whole words only (using word boundaries)
        transliterationMap.forEach { (roman, devanagari) ->
            result =
                result.replaceFirst("\\b$roman\\b".toRegex(RegexOption.IGNORE_CASE), devanagari)
        }

        Log.d(TAG, "Transliteration - Original: '$text' -> Result: '$result'")
        return result
    }

    private fun processMixedContent(text: String): String {
        // Split text into words and process each
        val words = text.split("\\s+".toRegex())
        val processedWords = words.map { word ->
            val cleanWord = word.lowercase().replace(Regex("[^a-zA-Z]"), "")

            // Check if it's a Hindi word that should be transliterated
            val transliteratedWord = transliterateToHindi(cleanWord)

            if (transliteratedWord != cleanWord) {
                // Word was transliterated, preserve original punctuation
                word.replace(cleanWord, transliteratedWord, ignoreCase = true)
            } else {
                word // Keep original (English or unknown)
            }
        }

        return processedWords.joinToString(" ")
    }

    private fun startKeepAlive(webSocket: WebSocket) {
        // Send keep-alive message periodically
        Thread {
            while (this.webSocket == webSocket) {
                try {
                    Thread.sleep(KEEP_ALIVE_INTERVAL)
                    webSocket.send("{\"type\": \"KeepAlive\"}")
                } catch (e: InterruptedException) {
                    break
                }
            }
        }.start()
    }
}
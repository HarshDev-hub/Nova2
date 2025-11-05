package com.neuralbits.nova2.data.model

import android.util.Log


object ApiConfig {

    // Development/Testing - Replace with your actual API key
    const val DEEPGRAM_API_KEY = "your_Deepgram_API_key_here"

    // Production approach - retrieve from secure storage
    fun getSecureApiKey(): String {
        // TODO: Implement secure key retrieval
        // Example implementations:
        // 1. Android Keystore
        // 2. Encrypted SharedPreferences  
        // 3. Server-side authentication
        Log.d(
            "ApiConfig",
            "Loading API key: ${DEEPGRAM_API_KEY.take(10)}... (length: ${DEEPGRAM_API_KEY.length})"
        )

        // Additional validation
        if (DEEPGRAM_API_KEY.contains("YOUR_DEEPGRAM_API_KEY_HERE")) {
            Log.e("ApiConfig", "API key not configured properly!")
        }

        return DEEPGRAM_API_KEY
    }

    // Validate API key format - Deepgram keys are typically long hexadecimal strings
    fun isValidApiKey(apiKey: String): Boolean {
        val isValid = apiKey.isNotBlank() &&
                apiKey.length >= 32 && // Deepgram keys are typically longer than 32 characters
                apiKey.all { it.isLetterOrDigit() } && // Only alphanumeric characters
                !apiKey.contains("YOUR_DEEPGRAM_API_KEY_HERE") &&
                !apiKey.contains("REPLACE_WITH") &&
                !apiKey.contains("API_KEY_HERE")

        Log.d("ApiConfig", "API key validation: $isValid (length: ${apiKey.length})")
        Log.d("ApiConfig", "API key format check - First 10 chars: ${apiKey.take(10)}")

        return isValid
    }
}
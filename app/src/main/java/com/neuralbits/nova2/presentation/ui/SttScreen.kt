//package com.neuralbits.nova2.presentation.ui
//
//import android.Manifest
//import androidx.compose.animation.AnimatedVisibility
//import androidx.compose.animation.core.animateFloatAsState
//import androidx.compose.animation.core.tween
//import androidx.compose.animation.fadeIn
//import androidx.compose.animation.fadeOut
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Clear
//import androidx.compose.material.icons.filled.Close
//import androidx.compose.material.icons.filled.Key
//import androidx.compose.material.icons.filled.Mic
//import androidx.compose.material.icons.filled.Settings
//import androidx.compose.material.icons.filled.Stop
//import androidx.compose.material.icons.filled.Warning
//import androidx.compose.material.icons.filled.HourglassEmpty
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.draw.scale
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import com.google.accompanist.permissions.ExperimentalPermissionsApi
//import com.google.accompanist.permissions.isGranted
//import com.google.accompanist.permissions.rememberPermissionState
//import com.neuralbits.nova2.data.model.DiarizedTranscription
//import com.neuralbits.nova2.data.model.SttState
//import com.neuralbits.nova2.data.model.TranscriptionResult
//import com.neuralbits.nova2.presentation.viewmodel.SttViewModel
//
//@OptIn(ExperimentalPermissionsApi::class)
//@Composable
//fun SttScreen(
//    modifier: Modifier = Modifier,
//    viewModel: SttViewModel = hiltViewModel()
//) {
//    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
//    val apiKey by viewModel.apiKey.collectAsStateWithLifecycle()
//
//    // Permission handling
//    val microphonePermissionState = rememberPermissionState(
//        Manifest.permission.RECORD_AUDIO
//    ) { isGranted ->
//        if (isGranted) {
//            viewModel.onPermissionGranted()
//        } else {
//            viewModel.onPermissionDenied()
//        }
//    }
//
//    // Check permission status on composition
//    LaunchedEffect(microphonePermissionState.status.isGranted) {
//        if (microphonePermissionState.status.isGranted) {
//            viewModel.onPermissionGranted()
//        }
//    }
//
//    var showApiKeyDialog by remember { mutableStateOf(false) }
//    var apiKeyInput by remember { mutableStateOf("") }
//
//    Column(
//        modifier = modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        // Header
//        Text(
//            text = "Nova 2 Speech Recognition",
//            style = MaterialTheme.typography.headlineMedium,
//            fontWeight = FontWeight.Bold,
//            textAlign = TextAlign.Center
//        )
//
//        Text(
//            text = "Hindi + English with Speaker Diarization",
//            style = MaterialTheme.typography.bodyMedium,
//            color = MaterialTheme.colorScheme.onSurfaceVariant,
//            textAlign = TextAlign.Center,
//            modifier = Modifier.padding(vertical = 8.dp)
//        )
//
//        Spacer(modifier = Modifier.height(32.dp))
//
//        // API Key Setup
////        if (apiKey.isEmpty()) {
////            ApiKeySetupCard(
////                onSetApiKey = { showApiKeyDialog = true }
////            )
////        } else {
////            // Main STT Interface
////            SttInterface(
////                uiState = uiState,
////                onStartTranscription = {
////                    if (microphonePermissionState.status.isGranted) {
////                        viewModel.startTranscription()
////                    } else {
////                        microphonePermissionState.launchPermissionRequest()
////                    }
////                },
////                onStopTranscription = viewModel::stopTranscription,
////                onClearTranscriptions = viewModel::clearTranscriptions
////            )
////        }
//
//        // Error handling
//        uiState.errorMessage?.let { error ->
//            Card(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(vertical = 16.dp),
//                colors = CardDefaults.cardColors(
//                    containerColor = MaterialTheme.colorScheme.errorContainer
//                )
//            ) {
//                Row(
//                    modifier = Modifier.padding(16.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        Icons.Default.Warning,
//                        contentDescription = null,
//                        tint = MaterialTheme.colorScheme.onErrorContainer
//                    )
//                    Spacer(modifier = Modifier.width(8.dp))
//                    Text(
//                        text = error,
//                        color = MaterialTheme.colorScheme.onErrorContainer,
//                        modifier = Modifier.weight(1f)
//                    )
//                    IconButton(onClick = viewModel::clearError) {
//                        Icon(
//                            Icons.Default.Close,
//                            contentDescription = "Dismiss",
//                            tint = MaterialTheme.colorScheme.onErrorContainer
//                        )
//                    }
//                }
//            }
//        }
//    }
//
//    // API Key Dialog
//    if (showApiKeyDialog) {
//        ApiKeyDialog(
//            apiKey = apiKeyInput,
//            onApiKeyChange = { apiKeyInput = it },
//            onConfirm = {
//                viewModel.setApiKey(apiKeyInput)
//                showApiKeyDialog = false
//            },
//            onDismiss = { showApiKeyDialog = false }
//        )
//    }
//}
//
////@Composable
////private fun ApiKeySetupCard(
////    onSetApiKey: () -> Unit
////) {
////    Card(
////        modifier = Modifier.fillMaxWidth(),
////        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
////    ) {
////        Column(
////            modifier = Modifier.padding(24.dp),
////            horizontalAlignment = Alignment.CenterHorizontally
////        ) {
////            Icon(
////                Icons.Default.Key,
////                contentDescription = null,
////                modifier = Modifier.size(48.dp),
////                tint = MaterialTheme.colorScheme.primary
////            )
////
////            Spacer(modifier = Modifier.height(16.dp))
////
////            Text(
////                text = "Setup Required",
////                style = MaterialTheme.typography.headlineSmall,
////                fontWeight = FontWeight.Bold
////            )
////
////            Text(
////                text = "Enter your Deepgram API key to start using speech recognition",
////                style = MaterialTheme.typography.bodyMedium,
////                textAlign = TextAlign.Center,
////                modifier = Modifier.padding(vertical = 8.dp)
////            )
////
////            Spacer(modifier = Modifier.height(16.dp))
////
////            Button(
////                onClick = onSetApiKey,
////                modifier = Modifier.fillMaxWidth()
////            ) {
////                Icon(Icons.Default.Settings, contentDescription = null)
////                Spacer(modifier = Modifier.width(8.dp))
////                Text("Set API Key")
////            }
////        }
////    }
////}
//
//@Composable
//private fun SttInterface(
//    uiState: SttViewModel.UiState,
//    onStartTranscription: () -> Unit,
//    onStopTranscription: () -> Unit,
//    onClearTranscriptions: () -> Unit
//) {
//    // Recording button with animation
//    val scale by animateFloatAsState(
//        targetValue = if (uiState.sttState == SttState.Listening) 1.2f else 1f,
//        animationSpec = tween(300)
//    )
//
//    Column(
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        // Recording Button
//        FloatingActionButton(
//            onClick = {
//                when (uiState.sttState) {
//                    is SttState.Idle -> onStartTranscription()
//                    is SttState.Listening -> onStopTranscription()
//                    else -> { /* Do nothing during processing */
//                    }
//                }
//            },
//            modifier = Modifier
//                .size(80.dp)
//                .scale(scale),
//            containerColor = when (uiState.sttState) {
//                is SttState.Listening -> MaterialTheme.colorScheme.error
//                is SttState.Processing -> MaterialTheme.colorScheme.secondary
//                else -> MaterialTheme.colorScheme.primary
//            }
//        ) {
//            Icon(
//                imageVector = when (uiState.sttState) {
//                    is SttState.Listening -> Icons.Default.Stop
//                    is SttState.Processing -> Icons.Default.HourglassEmpty
//                    else -> Icons.Default.Mic
//                },
//                contentDescription = "Record",
//                modifier = Modifier.size(32.dp)
//            )
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        // Status Text
//        Text(
//            text = when (uiState.sttState) {
//                is SttState.Idle -> "Tap to start recording"
//                is SttState.Listening -> "Listening... Tap to stop"
//                is SttState.Processing -> "Processing..."
//                is SttState.Error -> "Error occurred"
//            },
//            style = MaterialTheme.typography.bodyLarge,
//            textAlign = TextAlign.Center
//        )
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        // Current transcription (interim results)
//        AnimatedVisibility(
//            visible = uiState.currentTranscription.isNotBlank(),
//            enter = fadeIn(),
//            exit = fadeOut()
//        ) {
//            Card(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(vertical = 8.dp),
//                colors = CardDefaults.cardColors(
//                    containerColor = MaterialTheme.colorScheme.secondaryContainer
//                ),
//                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//            ) {
//                Column(modifier = Modifier.padding(16.dp)) {
//                    // Header for interim result
//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Row(
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            Text(
//                                text = "🎙️",
//                                style = MaterialTheme.typography.bodyMedium
//                            )
//                            Spacer(modifier = Modifier.width(8.dp))
//                            Text(
//                                text = "Live Transcription",
//                                style = MaterialTheme.typography.labelMedium,
//                                fontWeight = FontWeight.SemiBold,
//                                color = MaterialTheme.colorScheme.primary
//                            )
//                        }
//                        
//                        // Animated recording indicator
//                        Surface(
//                            shape = CircleShape,
//                            color = Color(0xFFFF5722),
//                            modifier = Modifier.size(8.dp)
//                        ) {}
//                    }
//                    
//                    Spacer(modifier = Modifier.height(12.dp))
//                    
//                    Text(
//                        text = uiState.currentTranscription,
//                        style = MaterialTheme.typography.bodyLarge,
//                        fontWeight = FontWeight.Medium,
//                        lineHeight = 24.sp,
//                        color = MaterialTheme.colorScheme.onSecondaryContainer
//                    )
//                }
//            }
//        }
//
//        // Statistics
//        if (uiState.transcriptionResults.isNotEmpty()) {
//            StatisticsCard(uiState = uiState)
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Clear button
//            OutlinedButton(
//                onClick = onClearTranscriptions,
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Icon(Icons.Default.Clear, contentDescription = null)
//                Spacer(modifier = Modifier.width(8.dp))
//                Text("Clear All")
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//        }
//
//        // Transcription Results
//        TranscriptionList(
//            transcriptions = uiState.transcriptionResults,
//            diarizedTranscriptions = uiState.diarizedTranscriptions
//        )
//    }
//}
//
//@Composable
//private fun StatisticsCard(
//    uiState: SttViewModel.UiState
//) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
//        )
//    ) {
//        Column(modifier = Modifier.padding(20.dp)) {
//            Text(
//                text = "📊 Live Statistics",
//                style = MaterialTheme.typography.titleLarge,
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.primary
//            )
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Main stats row
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceEvenly
//            ) {
//                EnhancedStatItem(
//                    label = "Speakers Detected",
//                    value = uiState.speakerCount.toString(),
//                    icon = "👥",
//                    color = Color(0xFF2196F3)
//                )
//                
//                EnhancedStatItem(
//                    label = "Total Segments",
//                    value = uiState.transcriptionResults.size.toString(),
//                    icon = "💬",
//                    color = Color(0xFF4CAF50)
//                )
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Language breakdown section
//            if (uiState.languageBreakdown.isNotEmpty()) {
//                Text(
//                    text = "🌐 Language Distribution",
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.SemiBold,
//                    color = MaterialTheme.colorScheme.onSurface
//                )
//
//                Spacer(modifier = Modifier.height(12.dp))
//
//                uiState.languageBreakdown.forEach { (language, count) ->
//                    LanguageStatRow(language, count, uiState.transcriptionResults.size)
//                }
//            }
//
//            // Speaker breakdown if available
//            if (uiState.speakerCount > 0) {
//                Spacer(modifier = Modifier.height(16.dp))
//                
//                Text(
//                    text = "🎤 Speaker Activity",
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.SemiBold,
//                    color = MaterialTheme.colorScheme.onSurface
//                )
//
//                Spacer(modifier = Modifier.height(12.dp))
//
//                // Show speaker distribution
//                val speakerDistribution = uiState.diarizedTranscriptions
//                    .groupingBy { it.speaker }
//                    .eachCount()
//                    .toSortedMap()
//
//                speakerDistribution.forEach { (speaker, count) ->
//                    SpeakerStatRow(speaker, count, getSpeakerColor(speaker))
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun EnhancedStatItem(
//    label: String,
//    value: String,
//    icon: String,
//    color: Color
//) {
//    Column(
//        horizontalAlignment = Alignment.CenterHorizontally,
//        modifier = Modifier.padding(8.dp)
//    ) {
//        Row(
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                text = icon,
//                style = MaterialTheme.typography.headlineSmall
//            )
//            Spacer(modifier = Modifier.width(8.dp))
//            Text(
//                text = value,
//                style = MaterialTheme.typography.headlineMedium,
//                fontWeight = FontWeight.Bold,
//                color = color
//            )
//        }
//        Spacer(modifier = Modifier.height(4.dp))
//        Text(
//            text = label,
//            style = MaterialTheme.typography.bodySmall,
//            color = MaterialTheme.colorScheme.onSurfaceVariant,
//            textAlign = TextAlign.Center
//        )
//    }
//}
//
//@Composable
//private fun LanguageStatRow(language: String, count: Int, total: Int) {
//    val percentage = if (total > 0) (count * 100 / total) else 0
//    
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = 4.dp),
//        horizontalArrangement = Arrangement.SpaceBetween,
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        Row(
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            val (displayName, emoji, chipColor) = when (language.lowercase()) {
//                "hindi" -> Triple("हिंदी (Hindi)", "🇮🇳", Color(0xFFFF9800))
//                "english" -> Triple("English", "🇺🇸", Color(0xFF2196F3))
//                "mixed" -> Triple("Mixed (हिं/EN)", "🌐", Color(0xFF9C27B0))
//                else -> Triple(language.replaceFirstChar { it.uppercase() }, "❓", MaterialTheme.colorScheme.outline)
//            }
//            
//            Text(text = emoji, style = MaterialTheme.typography.bodyMedium)
//            Spacer(modifier = Modifier.width(8.dp))
//            Text(
//                text = displayName,
//                style = MaterialTheme.typography.bodyMedium,
//                fontWeight = FontWeight.Medium
//            )
//        }
//        
//        Row(
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                text = "$count ($percentage%)",
//                style = MaterialTheme.typography.bodySmall,
//                fontWeight = FontWeight.SemiBold,
//                color = MaterialTheme.colorScheme.primary
//            )
//        }
//    }
//}
//
//@Composable
//private fun SpeakerStatRow(speaker: Int, count: Int, color: Color) {
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = 4.dp),
//        horizontalArrangement = Arrangement.SpaceBetween,
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        Row(
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Surface(
//                shape = CircleShape,
//                color = color,
//                modifier = Modifier.size(16.dp)
//            ) {}
//            
//            Spacer(modifier = Modifier.width(12.dp))
//            
//            Text(
//                text = "Speaker $speaker",
//                style = MaterialTheme.typography.bodyMedium,
//                fontWeight = FontWeight.Medium
//            )
//        }
//        
//        Card(
//            colors = CardDefaults.cardColors(
//                containerColor = color.copy(alpha = 0.2f)
//            )
//        ) {
//            Text(
//                text = "$count segments",
//                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
//                style = MaterialTheme.typography.bodySmall,
//                fontWeight = FontWeight.SemiBold,
//                color = color
//            )
//        }
//    }
//}
//
//@Composable
//private fun TranscriptionList(
//    transcriptions: List<TranscriptionResult>,
//    diarizedTranscriptions: List<DiarizedTranscription>
//) {
//    if (transcriptions.isNotEmpty()) {
//        LazyColumn(
//            modifier = Modifier.fillMaxSize(),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            items(transcriptions) { transcription ->
//                TranscriptionItem(transcription = transcription)
//            }
//        }
//    }
//}
//
//@Composable
//private fun TranscriptionItem(transcription: TranscriptionResult) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
//    ) {
//        Column(modifier = Modifier.padding(12.dp)) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                // Language indicator
//                transcription.language?.let { language ->
//                    Surface(
//                        shape = RoundedCornerShape(12.dp),
//                        color = when (language) {
//                            "hindi" -> Color(0xFFFF9800)
//                            "english" -> Color(0xFF2196F3)
//                            "mixed" -> Color(0xFF9C27B0)
//                            else -> MaterialTheme.colorScheme.outline
//                        }
//                    ) {
//                        Text(
//                            text = language.uppercase(),
//                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
//                            style = MaterialTheme.typography.labelSmall,
//                            color = Color.White,
//                            fontSize = 10.sp
//                        )
//                    }
//                }
//
//                // Speaker indicator
//                transcription.speaker?.let { speaker ->
//                    Surface(
//                        shape = CircleShape,
//                        color = MaterialTheme.colorScheme.primaryContainer
//                    ) {
//                        Text(
//                            text = "S$speaker",
//                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
//                            style = MaterialTheme.typography.labelSmall,
//                            color = MaterialTheme.colorScheme.onPrimaryContainer
//                        )
//                    }
//                }
//            }
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            Text(
//                text = transcription.transcript,
//                style = MaterialTheme.typography.bodyMedium
//            )
//
//            Spacer(modifier = Modifier.height(4.dp))
//
//            Text(
//                text = "Confidence: ${(transcription.confidence * 100).toInt()}%",
//                style = MaterialTheme.typography.bodySmall,
//                color = MaterialTheme.colorScheme.onSurfaceVariant
//            )
//        }
//    }
//}
//
//@Composable
//private fun ApiKeyDialog(
//    apiKey: String,
//    onApiKeyChange: (String) -> Unit,
//    onConfirm: () -> Unit,
//    onDismiss: () -> Unit
//) {
//    AlertDialog(
//        onDismissRequest = onDismiss,
//        text = {
//            Column {
//                Spacer(modifier = Modifier.height(16.dp))
//                OutlinedTextField(
//                    value = apiKey,
//                    onValueChange = onApiKeyChange,
//                    label = { Text("API Key") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true
//                )
//            }
//        },
//        confirmButton = {
//            TextButton(
//                onClick = onConfirm,
//                enabled = apiKey.isNotBlank()
//            ) {
//                Text("Confirm")
//            }
//        },
//        dismissButton = {
//            TextButton(onClick = onDismiss) {
//                Text("Cancel")
//            }
//        }
//    )
//}
package com.neuralbits.nova2.presentation.ui

import android.Manifest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.neuralbits.nova2.data.model.DiarizedTranscription
import com.neuralbits.nova2.data.model.SttState
import com.neuralbits.nova2.data.model.TranscriptionResult
import com.neuralbits.nova2.presentation.viewmodel.SttViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SttScreen(
    modifier: Modifier = Modifier,
    viewModel: SttViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Permission handling
    val microphonePermissionState = rememberPermissionState(
        Manifest.permission.RECORD_AUDIO
    ) { isGranted ->
        if (isGranted) viewModel.onPermissionGranted()
        else viewModel.onPermissionDenied()
    }

    // Check permission status on composition
    LaunchedEffect(microphonePermissionState.status.isGranted) {
        if (microphonePermissionState.status.isGranted) {
            viewModel.onPermissionGranted()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            text = "Nova 2 Speech Recognition",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Hindi + English with Speaker Diarization",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Main STT Interface (directly visible)
        SttInterface(
            uiState = uiState,
            onStartTranscription = {
                if (microphonePermissionState.status.isGranted) {
                    viewModel.startTranscription()
                } else {
                    microphonePermissionState.launchPermissionRequest()
                }
            },
            onStopTranscription = viewModel::stopTranscription,
            onClearTranscriptions = viewModel::clearTranscriptions
        )

        // Error handling
        uiState.errorMessage?.let { error ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = viewModel::clearError) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SttInterface(
    uiState: SttViewModel.UiState,
    onStartTranscription: () -> Unit,
    onStopTranscription: () -> Unit,
    onClearTranscriptions: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (uiState.sttState == SttState.Listening) 1.2f else 1f,
        animationSpec = tween(300)
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FloatingActionButton(
            onClick = {
                when (uiState.sttState) {
                    is SttState.Idle -> onStartTranscription()
                    is SttState.Listening -> onStopTranscription()
                    else -> {}
                }
            },
            modifier = Modifier
                .size(80.dp)
                .scale(scale),
            containerColor = when (uiState.sttState) {
                is SttState.Listening -> MaterialTheme.colorScheme.error
                is SttState.Processing -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.primary
            }
        ) {
            Icon(
                imageVector = when (uiState.sttState) {
                    is SttState.Listening -> Icons.Default.Stop
                    is SttState.Processing -> Icons.Default.HourglassEmpty
                    else -> Icons.Default.Mic
                },
                contentDescription = "Record",
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = when (uiState.sttState) {
                is SttState.Idle -> "Tap to start recording"
                is SttState.Listening -> "Listening... Tap to stop"
                is SttState.Processing -> "Processing..."
                is SttState.Error -> "Error occurred"
            },
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        AnimatedVisibility(
            visible = uiState.currentTranscription.isNotBlank(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header for interim result
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎙️",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Live Transcription",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Animated recording indicator
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFF5722),
                            modifier = Modifier.size(8.dp)
                        ) {}
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = uiState.currentTranscription,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        if (uiState.transcriptionResults.isNotEmpty()) {
            StatisticsCard(uiState)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onClearTranscriptions,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Clear, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear All")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        TranscriptionList(
            transcriptions = uiState.transcriptionResults,
            diarizedTranscriptions = uiState.diarizedTranscriptions
        )
    }
}

@Composable
private fun StatisticsCard(
    uiState: SttViewModel.UiState
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "📊 Live Statistics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Main stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EnhancedStatItem(
                    label = "Speakers Detected",
                    value = uiState.speakerCount.toString(),
                    icon = "👥",
                    color = Color(0xFF2196F3)
                )

                EnhancedStatItem(
                    label = "Total Segments",
                    value = uiState.transcriptionResults.size.toString(),
                    icon = "💬",
                    color = Color(0xFF4CAF50)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Language breakdown section
            if (uiState.languageBreakdown.isNotEmpty()) {
                Text(
                    text = "🌐 Language Distribution",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                uiState.languageBreakdown.forEach { (language, count) ->
                    LanguageStatRow(language, count, uiState.transcriptionResults.size)
                }
            }

            // Speaker breakdown if available
            if (uiState.speakerCount > 0) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "🎤 Speaker Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Show speaker distribution
                val speakerDistribution = uiState.diarizedTranscriptions
                    .groupingBy { it.speaker }
                    .eachCount()
                    .toSortedMap()

                speakerDistribution.forEach { (speaker, count) ->
                    SpeakerStatRow(speaker, count, getSpeakerColor(speaker))
                }
            }
        }
    }
}

@Composable
private fun EnhancedStatItem(
    label: String,
    value: String,
    icon: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LanguageStatRow(language: String, count: Int, total: Int) {
    val percentage = if (total > 0) (count * 100 / total) else 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (displayName, emoji, chipColor) = when (language.lowercase()) {
                "hindi" -> Triple("हिंदी (Hindi)", "🇮🇳", Color(0xFFFF9800))
                "english" -> Triple("English", "🇺🇸", Color(0xFF2196F3))
                "mixed" -> Triple("Mixed (हिं/EN)", "🌐", Color(0xFF9C27B0))
                else -> Triple(
                    language.replaceFirstChar { it.uppercase() },
                    "❓",
                    MaterialTheme.colorScheme.outline
                )
            }

            Text(text = emoji, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = displayName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$count ($percentage%)",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SpeakerStatRow(speaker: Int, count: Int, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = color,
                modifier = Modifier.size(16.dp)
            ) {}

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Speaker $speaker",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = color.copy(alpha = 0.2f)
            )
        ) {
            Text(
                text = "$count segments",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}

@Composable
private fun TranscriptionList(
    transcriptions: List<TranscriptionResult>,
    diarizedTranscriptions: List<DiarizedTranscription>
) {
    // Combine and sort both transcription types by timestamp
    val allTranscriptions = buildList {
        // Add regular transcriptions
        transcriptions.forEach { transcription ->
            add(
                DisplayTranscription(
                    transcript = transcription.transcript,
                    confidence = transcription.confidence,
                    speaker = transcription.speaker,
                    language = transcription.language,
                    startTime = transcription.startTime,
                    endTime = transcription.endTime,
                    isDiarized = false
                )
            )
        }

        // Add diarized transcriptions
        diarizedTranscriptions.forEach { diarized ->
            add(
                DisplayTranscription(
                    transcript = diarized.transcript,
                    confidence = diarized.confidence,
                    speaker = diarized.speaker,
                    language = diarized.language,
                    startTime = diarized.startTime,
                    endTime = diarized.endTime,
                    isDiarized = true
                )
            )
        }
    }.sortedBy { it.startTime ?: 0.0 }

    if (allTranscriptions.isNotEmpty()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(allTranscriptions) { transcription ->
                EnhancedTranscriptionItem(transcription)
            }
        }
    }
}

data class DisplayTranscription(
    val transcript: String,
    val confidence: Float,
    val speaker: Int?,
    val language: String?,
    val startTime: Double?,
    val endTime: Double?,
    val isDiarized: Boolean
)

@Composable
private fun EnhancedTranscriptionItem(transcription: DisplayTranscription) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (transcription.isDiarized) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header with speaker and language info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speaker indicator with enhanced design
                transcription.speaker?.let { speaker ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = getSpeakerColor(speaker)
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = "Speaker $speaker",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Language indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    transcription.language?.let { language ->
                        when (language) {
                            "mixed" -> {
                                // Show both Hindi and English indicators for mixed
                                LanguageChip("हिं", Color(0xFFFF9800))
                                LanguageChip("EN", Color(0xFF2196F3))
                            }

                            "hindi" -> LanguageChip("हिंदी", Color(0xFFFF9800))
                            "english" -> LanguageChip("ENG", Color(0xFF2196F3))
                            else -> LanguageChip(
                                language.uppercase(),
                                MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Enhanced transcript display with language-specific styling
            Text(
                text = transcription.transcript,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom info row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Confidence indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val confidenceColor = when {
                        transcription.confidence >= 0.8f -> Color(0xFF4CAF50)
                        transcription.confidence >= 0.6f -> Color(0xFFFF9800)
                        else -> Color(0xFFF44336)
                    }

                    Surface(
                        shape = CircleShape,
                        color = confidenceColor.copy(alpha = 0.2f),
                        modifier = Modifier.size(8.dp)
                    ) {}

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "${(transcription.confidence * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = confidenceColor,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Timestamp
                transcription.startTime?.let { startTime ->
                    Text(
                        text = formatTimestamp(startTime),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageChip(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun getSpeakerColor(speaker: Int): Color {
    return when (speaker % 6) {
        0 -> Color(0xFF2196F3) // Blue
        1 -> Color(0xFF4CAF50) // Green
        2 -> Color(0xFFFF9800) // Orange
        3 -> Color(0xFF9C27B0) // Purple
        4 -> Color(0xFFF44336) // Red
        5 -> Color(0xFF00BCD4) // Cyan
        else -> Color(0xFF607D8B) // Blue Grey
    }
}

private fun formatTimestamp(seconds: Double): String {
    val minutes = (seconds / 60).toInt()
    val remainingSeconds = (seconds % 60).toInt()
    return String.format("%02d:%02d", minutes, remainingSeconds)
}


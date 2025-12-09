package com.dailyreminderpro.presentation.components

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.util.*

/**
 * Voice input button using SpeechRecognizer API.
 * Shows animated microphone icon while listening.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun VoiceInputButton(
    onResult: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    
    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    
    // Animation for listening state
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    val buttonColor by animateColorAsState(
        targetValue = if (isListening) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "button_color"
    )
    
    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    
    DisposableEffect(Unit) {
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }
            
            override fun onBeginningOfSpeech() {}
            
            override fun onRmsChanged(rmsdB: Float) {}
            
            override fun onBufferReceived(buffer: ByteArray?) {}
            
            override fun onEndOfSpeech() {
                isListening = false
            }
            
            override fun onError(error: Int) {
                isListening = false
                val errorMessage = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_CLIENT -> "Client error"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permission denied"
                    SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                    SpeechRecognizer.ERROR_SERVER -> "Server error"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                    else -> "Unknown error"
                }
                onError(errorMessage)
            }
            
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    onResult(matches[0])
                }
            }
            
            override fun onPartialResults(partialResults: Bundle?) {}
            
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
        
        speechRecognizer.setRecognitionListener(listener)
        
        onDispose {
            speechRecognizer.destroy()
        }
    }
    
    FloatingActionButton(
        onClick = {
            if (!micPermission.status.isGranted) {
                micPermission.launchPermissionRequest()
                return@FloatingActionButton
            }
            
            if (isListening) {
                speechRecognizer.stopListening()
                isListening = false
            } else {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    putExtra(
                        RecognizerIntent.EXTRA_PROMPT,
                        "Speak your reminder..."
                    )
                }
                speechRecognizer.startListening(intent)
            }
        },
        modifier = modifier
            .size(56.dp)
            .then(if (isListening) Modifier.scale(scale) else Modifier),
        containerColor = buttonColor
    ) {
        Icon(
            imageVector = if (isListening) Icons.Default.Mic else Icons.Default.Mic,
            contentDescription = if (isListening) "Stop listening" else "Start voice input",
            tint = MaterialTheme.colorScheme.onPrimary
        )
    }
}

/**
 * Parse voice input to extract reminder details.
 * Example: "Gym at 5pm" -> title="Gym", time=17:00
 */
fun parseVoiceInput(input: String): VoiceInputResult {
    val timePatterns = listOf(
        Regex("""(\d{1,2})\s*(am|pm)""", RegexOption.IGNORE_CASE),
        Regex("""(\d{1,2}):(\d{2})\s*(am|pm)?""", RegexOption.IGNORE_CASE),
        Regex("""at\s+(\d{1,2})""", RegexOption.IGNORE_CASE)
    )
    
    var hour: Int? = null
    var minute: Int = 0
    var remainingText = input
    
    for (pattern in timePatterns) {
        val match = pattern.find(input)
        if (match != null) {
            val groups = match.groupValues
            when {
                groups.size >= 3 && groups[2].isNotEmpty() -> {
                    // Format: "5pm" or "5 pm"
                    hour = groups[1].toIntOrNull()
                    val isPm = groups[2].lowercase() == "pm"
                    if (hour != null) {
                        if (isPm && hour < 12) hour += 12
                        if (!isPm && hour == 12) hour = 0
                    }
                }
                groups.size >= 4 && groups[3].isNotEmpty() -> {
                    // Format: "5:30pm"
                    hour = groups[1].toIntOrNull()
                    minute = groups[2].toIntOrNull() ?: 0
                    val isPm = groups[3].lowercase() == "pm"
                    if (hour != null) {
                        if (isPm && hour < 12) hour += 12
                        if (!isPm && hour == 12) hour = 0
                    }
                }
                else -> {
                    // Format: "at 5"
                    hour = groups[1].toIntOrNull()
                }
            }
            remainingText = input.replace(match.value, "").trim()
            break
        }
    }
    
    // Clean up remaining text
    remainingText = remainingText
        .replace(Regex("""^(remind me to|remind me about|set reminder for|at)\s*""", RegexOption.IGNORE_CASE), "")
        .trim()
        .replaceFirstChar { it.uppercase() }
    
    return VoiceInputResult(
        title = remainingText.ifEmpty { input },
        hour = hour,
        minute = minute
    )
}

data class VoiceInputResult(
    val title: String,
    val hour: Int?,
    val minute: Int
)


package com.ryle.eloqua.ui.screens.speech

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ryle.eloqua.ui.theme.ELOQUATheme

@Composable
fun VoiceTextScreen(
    speechManager: TextToSpeechManager,
    isTtsReady: Boolean,
    speechRate: Float,
    selectedLanguage: String,
    onSpeechRateChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current

    var typedText by remember { mutableStateOf("") }
    var transcribedText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val recognitionManager = remember(context, isInspection) {
        if (isInspection) {
            null
        } else {
            SpeechToTextManager(
                context = context,
                onResult = { result ->
                    transcribedText = result
                },
                onPartialResult = { partial ->
                    transcribedText = partial
                },
                onError = { error ->
                    errorMessage = error
                },
                onListeningChanged = { listening ->
                    isListening = listening
                }
            )
        }
    }

    LaunchedEffect(recognitionManager, selectedLanguage) {
        recognitionManager?.setLanguage(selectedLanguage)
        errorMessage = ""
    }

    val microphonePermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                errorMessage = ""
                recognitionManager?.startListening()
            } else {
                errorMessage =
                    "Microphone permission is required to use speech recognition."
            }
        }

    DisposableEffect(recognitionManager) {
        onDispose {
            recognitionManager?.destroy()
        }
    }

    VoiceTextContent(
        modifier = modifier,
        typedText = typedText,
        onTypedTextChange = { typedText = it },
        transcribedText = transcribedText,
        onTranscribedTextChange = { transcribedText = it },
        isListening = isListening,
        isTtsReady = isTtsReady,
        speechRate = speechRate,
        selectedLanguage = selectedLanguage,
        errorMessage = errorMessage,
        onSpeakTypedText = {
            errorMessage = ""
            speechManager.speak(typedText)
        },
        onSpeakTranscribedText = {
            errorMessage = ""
            speechManager.speak(transcribedText)
        },
        onStopSpeech = {
            speechManager.stop()
        },
        onSpeechRateChange = onSpeechRateChange,
        onStartListening = {
            val hasPermission =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                errorMessage = ""
                recognitionManager?.startListening()
            } else {
                microphonePermissionLauncher.launch(
                    Manifest.permission.RECORD_AUDIO
                )
            }
        },
        onStopListening = {
            recognitionManager?.stopListening()
        }
    )
}

@Composable
private fun VoiceTextContent(
    modifier: Modifier = Modifier,
    typedText: String,
    onTypedTextChange: (String) -> Unit,
    transcribedText: String,
    onTranscribedTextChange: (String) -> Unit,
    isListening: Boolean,
    isTtsReady: Boolean,
    speechRate: Float,
    selectedLanguage: String,
    errorMessage: String,
    onSpeakTypedText: () -> Unit,
    onSpeakTranscribedText: () -> Unit,
    onStopSpeech: () -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit
) {
    val isSwahili = selectedLanguage == "sw"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // SCREEN HEADER

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Voice & Text",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Your words, your voice, your way.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = if (isSwahili) {
                    "Unaweza kuandika au kutumia sauti yako kuwasiliana."
                } else {
                    "Write a message or use your voice to communicate."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // TEXT TO SPEECH

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Text to Speech",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Type a message and let ELOQUA speak for you.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = typedText,
                    onValueChange = onTypedTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Type your message here...")
                    },
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { onTypedTextChange("") },
                        enabled = typedText.isNotBlank()
                    ) {
                        Text("Clear message")
                    }
                }

                Button(
                    onClick = onSpeakTypedText,
                    enabled = typedText.isNotBlank() && isTtsReady,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = null
                    )
                    Text(
                        text = "  Speak message",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onStopSpeech,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = null
                    )
                    Text("  Stop speaking")
                }

                Text(
                    text = if (isTtsReady) {
                        "Speech engine ready"
                    } else {
                        "Preparing speech engine..."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // SPEECH TO TEXT

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Speech to Text",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Speak into your microphone and see your words appear.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onStartListening,
                    enabled = !isListening,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null
                    )
                    Text("  Start listening")
                }

                if (isListening) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isSwahili) {
                                    "Inasikiliza... Ongea wazi kwa Kiswahili."
                                } else {
                                    "Listening... Speak clearly in English."
                                },
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedButton(
                                onClick = onStopListening,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = null
                                )
                                Text("  Stop listening")
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = transcribedText,
                    onValueChange = onTranscribedTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Your recognized words will appear here...")
                    },
                    minLines = 4,
                    maxLines = 7,
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSpeakTranscribedText,
                        enabled = transcribedText.isNotBlank() && isTtsReady,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null
                        )
                        Text("  Speak")
                    }

                    OutlinedButton(
                        onClick = {
                            onTranscribedTextChange("")
                        },
                        enabled = transcribedText.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text("Clear")
                    }
                }

                Text(
                    text = if (isSwahili) {
                        "Lugha ya utambuzi: Kiswahili cha Kenya (sw-KE)"
                    } else {
                        "Recognition language: English"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // SPEECH SPEED

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Speech speed",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Adjust how quickly ELOQUA speaks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Speaking rate",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "${"%.1f".format(speechRate)}x",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Slider(
                    value = speechRate.coerceIn(0.5f, 2f),
                    onValueChange = onSpeechRateChange,
                    valueRange = 0.5f..2f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Slower",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Faster",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Changes here also update your speech speed in Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ERROR MESSAGE

        if (errorMessage.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Preview(
    name = "ELOQUA Voice and Text",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun VoiceTextScreenPreview() {
    ELOQUATheme {
        VoiceTextContent(
            typedText = "",
            onTypedTextChange = {},
            transcribedText = "",
            onTranscribedTextChange = {},
            isListening = false,
            isTtsReady = true,
            speechRate = 1.0f,
            selectedLanguage = "en",
            errorMessage = "",
            onSpeakTypedText = {},
            onSpeakTranscribedText = {},
            onStopSpeech = {},
            onSpeechRateChange = {},
            onStartListening = {},
            onStopListening = {}
        )
    }
}

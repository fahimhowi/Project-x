package com.example.ui.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AiChatMessage
import com.example.model.AiUiState
import com.example.ui.components.NovaOrbCanvas
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaIndigo
import com.example.ui.theme.NovaMagenta
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaSapphire

@Composable
fun NovaAssistantOverlay(
    visible: Boolean,
    aiState: AiUiState,
    messages: List<AiChatMessage>,
    onDismiss: () -> Unit,
    onSubmitQuery: (String) -> Unit,
    onSetListening: (Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onClearHistory: () -> Unit
) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var micError by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    LaunchedEffect(messages.size, aiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun startVoiceCapture() {
        if (recognizer == null) {
            micError = "Voice recognition unavailable on this device. Type your command below."
            return
        }
        micError = null
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { onSetListening(true) }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { onSetListening(false) }
            override fun onError(error: Int) {
                onSetListening(false)
                micError = "Didn't catch that. Tap mic again or type below."
            }
            override fun onResults(results: Bundle?) {
                onSetListening(false)
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    onSubmitQuery(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val part = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!part.isNullOrBlank()) input = part
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        runCatching { recognizer.startListening(intent) }.onFailure {
            micError = "Could not start microphone."
            onSetListening(false)
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceCapture()
        else micError = "Microphone permission denied. You can still type commands to Nova AI."
    }

    val isActive = aiState is AiUiState.Listening || aiState is AiUiState.Thinking ||
        aiState is AiUiState.Streaming || aiState is AiUiState.Speaking

    val edgeAnim = rememberInfiniteTransition(label = "edge_glow")
    val glowAlpha by edgeAnim.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_alpha"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB804060C))
                .border(
                    width = if (isActive) 3.5.dp else 2.dp,
                    brush = Brush.sweepGradient(
                        listOf(
                            NovaSapphire.copy(alpha = glowAlpha),
                            NovaIndigo.copy(alpha = glowAlpha),
                            NovaMagenta.copy(alpha = glowAlpha),
                            NovaRose.copy(alpha = glowAlpha),
                            NovaSapphire.copy(alpha = glowAlpha)
                        )
                    ),
                    shape = RoundedCornerShape(0.dp)
                )
                .clickable { onDismiss() }
        ) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(12.dp)
                    .clickable(enabled = false) {}
                    .testTag("nova_assistant_sheet"),
                shape = RoundedCornerShape(30.dp),
                color = Color(0xF20B101D),
                shadowElevation = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(NovaSapphire.copy(alpha = 0.55f), NovaMagenta.copy(alpha = 0.45f))),
                            RoundedCornerShape(30.dp)
                        )
                        .padding(16.dp)
                ) {
                    // Header with Siri-style glowing orb
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NovaOrbCanvas(
                            modifier = Modifier.size(46.dp),
                            intensity = if (isActive) 1.3f else 1f,
                            isActive = isActive
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Nova AI",
                                style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = when (aiState) {
                                    AiUiState.Listening -> "Listening…"
                                    AiUiState.Thinking -> "Thinking…"
                                    is AiUiState.Streaming -> "Responding…"
                                    is AiUiState.Speaking -> "Speaking aloud…"
                                    is AiUiState.Error -> "Connection issue"
                                    AiUiState.Idle -> "Personal Voice Assistant • Gemini"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = when (aiState) {
                                        AiUiState.Listening -> NovaEmerald
                                        is AiUiState.Error -> NovaRose
                                        else -> NovaSapphire
                                    }
                                )
                            )
                        }
                        if (aiState is AiUiState.Speaking) {
                            IconButton(onClick = onStopSpeaking) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Stop speaking", tint = NovaRose)
                            }
                        }
                        if (messages.isNotEmpty()) {
                            IconButton(onClick = onClearHistory) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear chat", tint = Color.White.copy(alpha = 0.65f))
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("assistant_close_btn")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Nova AI", tint = Color.White)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Conversation Stream
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (messages.isEmpty() && aiState is AiUiState.Idle) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "How can I help you?",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Try: \"Open Developer Options\", \"Install Spotify\", or ask in বাংলা / English",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.65f))
                                    )
                                }
                            }
                        }

                        items(messages, key = { it.id }) { m ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (m.isUser) Alignment.End else Alignment.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (m.isUser) NovaSapphire else Color(0xFF172033)
                                ) {
                                    Text(
                                        m.text,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (m.isUser) Color(0xFF05101C) else Color.White
                                        )
                                    )
                                }
                                if (m.executedAction != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(NovaEmerald.copy(alpha = 0.16f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NovaEmerald, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(m.executedAction, style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald))
                                    }
                                }
                            }
                        }

                        if (aiState is AiUiState.Streaming) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xFF172033)
                                ) {
                                    Text(
                                        aiState.partialText,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                                    )
                                }
                            }
                        }

                        if (aiState is AiUiState.Error) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = NovaRose.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = NovaRose, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(aiState.message, style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFFECDD3)))
                                    }
                                }
                            }
                        }
                    }

                    micError?.let { msg ->
                        Spacer(Modifier.height(6.dp))
                        Text(msg, style = MaterialTheme.typography.labelSmall.copy(color = NovaRose))
                    }

                    Spacer(Modifier.height(10.dp))

                    // Quick Action Suggestions
                    val chips = listOf(
                        "Open Developer Options",
                        "Boost 12GB RAM",
                        "Install Spotify",
                        "Turn on FPS HUD",
                        "Switch to Light Mode"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(chips) { label ->
                            SuggestionChip(
                                onClick = { onSubmitQuery(label) },
                                label = { Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium) },
                                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NovaSapphire, modifier = Modifier.size(14.dp)) },
                                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFF192236)),
                                border = null
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Input Bar + Mic Orb Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            placeholder = { Text("Ask Nova AI anything…", color = Color.White.copy(alpha = 0.55f)) },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NovaSapphire,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("assistant_text_input")
                        )
                        Spacer(Modifier.width(8.dp))
                        if (input.isNotBlank()) {
                            Surface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val q = input
                                        input = ""
                                        onSubmitQuery(q)
                                    }
                                    .testTag("assistant_send_btn"),
                                shape = CircleShape,
                                color = NovaSapphire
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color(0xFF06080E))
                                }
                            }
                        } else {
                            Surface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (aiState is AiUiState.Listening) {
                                            runCatching { recognizer?.stopListening() }
                                            onSetListening(false)
                                        } else {
                                            val hasPerm = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasPerm) startVoiceCapture()
                                            else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                    .testTag("assistant_mic_btn"),
                                shape = CircleShape,
                                color = if (aiState is AiUiState.Listening) NovaRose else NovaIndigo
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (aiState is AiUiState.Listening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                        contentDescription = "Speak to Nova AI",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

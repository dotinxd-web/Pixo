package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.audio.MusicState
import com.example.data.local.ChatMessageEntity
import com.example.data.local.HtmlGameEntity
import com.example.data.wiki.WikiSyncState
import com.example.engine.GameTheme
import com.example.ui.theme.NeonMint
import com.example.voice.VoiceUiState

@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    gamesById: Map<Long, HtmlGameEntity>,
    wikiSyncState: WikiSyncState,
    voiceState: VoiceUiState,
    musicState: MusicState,
    autoSpeak: Boolean,
    isThinking: Boolean,
    onSend: (String) -> Unit,
    onMicClick: () -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onToggleMusic: () -> Unit,
    onOpenMusicSheet: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onClearChat: () -> Unit,
    onPauseWiki: () -> Unit,
    onResumeWiki: () -> Unit,
    onOpenTeach: (String) -> Unit,
    onOpenGameDesigner: () -> Unit,
    onPlayGame: (HtmlGameEntity) -> Unit,
    onCustomizeGame: (HtmlGameEntity) -> Unit,
    onViewGameCode: (HtmlGameEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickPrompts = listOf(
        "🎮 Hazme un mini Zelda con espada",
        "🍕 ¿Te gusta la pizza?",
        "🧱 Crea un Tetris neón",
        "😂 Cuéntame un chiste",
        "🚀 Hazme un shooter con jefe final",
        "🔥 Qué es aura",
        "📖 Qué es un agujero negro"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixoAvatar(size = 42.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pixo",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (voiceState.isListening) MaterialTheme.colorScheme.error
                                        else if (wikiSyncState.isOffline) MaterialTheme.colorScheme.tertiary
                                        else NeonMint
                                    )
                            )
                            Text(
                                text = when {
                                    voiceState.isListening -> "Escuchando..."
                                    voiceState.isSpeaking -> "Hablando..."
                                    wikiSyncState.isOffline -> "Offline · Modo local"
                                    else -> "Pixo IA en línea · Gratis"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Music toggle + settings sheet
                    IconButton(
                        onClick = onOpenMusicSheet,
                        modifier = Modifier.testTag("music_sheet_button")
                    ) {
                        Icon(
                            imageVector = if (musicState.isEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = "Ajustes de música lo-fi",
                            tint = if (musicState.isEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Auto voice toggle
                    IconButton(
                        onClick = onToggleAutoSpeak,
                        modifier = Modifier.testTag("auto_voice_toggle")
                    ) {
                        Icon(
                            imageVector = if (autoSpeak) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = if (autoSpeak) "Silenciar voz automática" else "Activar voz automática",
                            tint = if (autoSpeak) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Limpiar chat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Compact Wiki Sync Banner + Quick Music Off pill
                WikiSyncBanner(
                    state = wikiSyncState,
                    onPause = onPauseWiki,
                    onResume = onResumeWiki
                )

                // Subtle quick music strip when active so user can turn it off in 1 tap
                if (musicState.isEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                            .clickable { onOpenMusicSheet() }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🎶 ${musicState.currentTrack.title} · Lo-fi suave",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onToggleMusic,
                            modifier = Modifier.testTag("music_quick_off_button")
                        ) {
                            Text("Apagar", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val attachedGame = msg.gameId?.let { gamesById[it] }
                ChatBubble(
                    message = msg,
                    attachedGame = attachedGame,
                    isSpeaking = voiceState.isSpeaking,
                    onSpeak = { onSpeakMessage(msg.text) },
                    onStopSpeak = onStopSpeaking,
                    onTeachFromReply = { onOpenTeach("") },
                    onPlayGame = { attachedGame?.let(onPlayGame) },
                    onCustomizeGame = { attachedGame?.let(onCustomizeGame) },
                    onViewCode = { attachedGame?.let(onViewGameCode) }
                )
            }

            if (isThinking) {
                item(key = "thinking") {
                    Text(
                        text = "Pixo está pensando…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 52.dp, top = 4.dp)
                    )
                }
            }
        }

        // Live speech recognition feedback bar
        AnimatedVisibility(visible = voiceState.isListening || voiceState.partialText.isNotBlank() || voiceState.errorMessage != null) {
            Surface(
                color = if (voiceState.errorMessage != null) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = voiceState.errorMessage
                        ?: voiceState.partialText.ifBlank { "🎙️ Escuchando tu voz en español..." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (voiceState.errorMessage != null) MaterialTheme.colorScheme.onErrorContainer
                    else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Quick action chips + Teach / Game buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { onOpenTeach(inputText) },
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                    .testTag("chat_teach_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Enseñar",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Surface(
                onClick = onOpenGameDesigner,
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                    .testTag("chat_create_game_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Crear juego",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            quickPrompts.forEach { prompt ->
                Surface(
                    onClick = {
                        val clean = prompt.substringAfter(" ").trim()
                        onSend(clean)
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                    )
                }
            }
        }

        // Bottom Input Bar + Big Microphone Button
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            "Escríbele o pide un minijuego...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank()) {
                                onSend(inputText)
                                inputText = ""
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                // Send button (shown prominently when typing)
                if (inputText.isNotBlank()) {
                    Surface(
                        onClick = {
                            onSend(inputText)
                            inputText = ""
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("chat_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Enviar mensaje",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                } else {
                    // Big pulsing Microphone button!
                    val pulse = rememberInfiniteTransition(label = "mic_pulse")
                    val scale by pulse.animateFloat(
                        initialValue = 1f,
                        targetValue = if (voiceState.isListening) 1.12f else 1f,
                        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
                        label = "mic_scale"
                    )
                    Surface(
                        onClick = onMicClick,
                        shape = CircleShape,
                        color = if (voiceState.isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(56.dp)
                            .scale(scale)
                            .testTag("chat_mic_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (voiceState.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (voiceState.isListening) "Detener micrófono" else "Hablar con Pixo",
                                tint = if (voiceState.isListening) Color.White else MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessageEntity,
    attachedGame: HtmlGameEntity?,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onStopSpeak: () -> Unit,
    onTeachFromReply: () -> Unit,
    onPlayGame: () -> Unit,
    onCustomizeGame: () -> Unit,
    onViewCode: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!message.isUser) {
            PixoAvatar(size = 34.dp, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 310.dp),
            horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = if (message.isUser) 20.dp else 6.dp,
                    topEnd = if (message.isUser) 6.dp else 20.dp,
                    bottomStart = 20.dp,
                    bottomEnd = 20.dp
                ),
                color = if (message.isUser) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = if (message.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(
                        topStart = if (message.isUser) 20.dp else 6.dp,
                        topEnd = if (message.isUser) 6.dp else 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    if (!message.isUser) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IntentChip(label = message.intentLabel, intentId = message.intentId)
                            IconButton(
                                onClick = if (isSpeaking) onStopSpeak else onSpeak
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = "Escuchar respuesta",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    FormattedChatText(
                        text = message.text,
                        color = if (message.isUser) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface
                    )

                    if (attachedGame != null) {
                        Spacer(Modifier.height(10.dp))
                        ChatEmbeddedGameCard(
                            game = attachedGame,
                            onPlay = onPlayGame,
                            onCustomize = onCustomizeGame,
                            onViewCode = onViewCode
                        )
                    }

                    if (!message.isUser && message.intentId == "CONVERSACION") {
                        Spacer(Modifier.height(4.dp))
                        TextButton(onClick = onTeachFromReply) {
                            Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Enseñarme esta respuesta")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatEmbeddedGameCard(
    game: HtmlGameEntity,
    onPlay: () -> Unit,
    onCustomize: () -> Unit,
    onViewCode: () -> Unit
) {
    val theme = GameTheme.fromId(game.themeId)
    val accent = Color(theme.primaryHex.toColorInt())
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(theme.bgHex.toColorInt()),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${game.playerEmoji}${game.targetEmoji}", fontSize = 24.sp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = game.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0B0E17)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("embedded_play_game_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Jugar", fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onCustomize) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Personalizar", tint = accent)
                }
                IconButton(onClick = onViewCode) {
                    Icon(Icons.Rounded.Code, contentDescription = "Ver código HTML5", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

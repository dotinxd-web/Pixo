package com.example.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.wiki.WikiSyncState
import com.example.ui.theme.BadgeCommon
import com.example.ui.theme.BadgeGame
import com.example.ui.theme.BadgeGrammar
import com.example.ui.theme.BadgeGreeting
import com.example.ui.theme.BadgeHumor
import com.example.ui.theme.BadgeLearned
import com.example.ui.theme.BadgeLife
import com.example.ui.theme.BadgeSlang
import com.example.ui.theme.BadgeWiki
import com.example.ui.theme.NeonMint

@Composable
fun PixoAvatar(
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_pixo_avatar)
    } else null

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, NeonMint.copy(alpha = 0.7f), CircleShape)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        AsyncImage(
            model = R.drawable.img_pixo_avatar,
            contentDescription = "Avatar de Pixo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
    }
}

fun intentBadgeColor(intentId: String): Color = when (intentId.uppercase()) {
    "SALUDO" -> BadgeGreeting
    "HUMOR" -> BadgeHumor
    "JERGA" -> BadgeSlang
    "VIDA_DIARIA" -> BadgeLife
    "SENTIDO_COMUN" -> BadgeCommon
    "GRAMATICA" -> BadgeGrammar
    "JUEGO_HTML", "JUEGOS_HTML" -> BadgeGame
    "WIKI_OFFLINE", "WIKI_ONLINE" -> BadgeWiki
    "APRENDIDO", "PERSONALIZADO" -> BadgeLearned
    "MUSICA" -> BadgeGame
    "GEMINI_IA" -> NeonMint
    "ERROR" -> Color(0xFFFF6B6B)
    else -> NeonMint
}

@Composable
fun IntentChip(
    label: String,
    intentId: String,
    modifier: Modifier = Modifier
) {
    val tint = intentBadgeColor(intentId)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(tint.copy(alpha = 0.16f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FormattedChatText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val annotated = buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end > i + 2) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(text.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append(text[i])
                        i++
                    }
                }
                text[i] == '*' && i + 1 < text.length && text[i + 1] != ' ' -> {
                    val end = text.indexOf('*', i + 1)
                    if (end > i + 1) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(text.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }
                text[i] == '`' -> {
                    val end = text.indexOf('`', i + 1)
                    if (end > i + 1) {
                        withStyle(
                            SpanStyle(
                                color = NeonMint,
                                fontWeight = FontWeight.SemiBold,
                                background = Color(0x3300E5B0)
                            )
                        ) {
                            append(" ${text.substring(i + 1, end)} ")
                        }
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }
                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge,
        color = color,
        modifier = modifier
    )
}

@Composable
fun WikiSyncBanner(
    state: WikiSyncState,
    onPause: () -> Unit,
    onResume: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusText = when {
        state.isCompleted -> "Wikipedia offline lista (${state.completedCount}/${state.totalCount})"
        state.isPaused -> "Descarga en pausa (${state.completedCount}/${state.totalCount})"
        state.isOffline -> "Sin internet · Local (${state.completedCount}/${state.totalCount})"
        state.isDownloading && state.currentTopic != null ->
            "Descargando ${state.completedCount}/${state.totalCount} · ${state.currentTopic}"
        state.lastError != null -> "Modo local · ${state.completedCount}/${state.totalCount} guardados"
        else -> "Memoria Wiki: ${state.completedCount}/${state.totalCount}"
    }

    val icon = when {
        state.isCompleted -> Icons.Rounded.CloudDone
        state.isOffline -> Icons.Rounded.CloudOff
        else -> Icons.Rounded.Downloading
    }

    val accent = when {
        state.isCompleted -> MaterialTheme.colorScheme.primary
        state.isOffline -> MaterialTheme.colorScheme.tertiary
        state.isPaused -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.secondary
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!state.isCompleted) {
                    TextButton(
                        onClick = if (state.isDownloading) onPause else onResume,
                        modifier = Modifier.testTag(
                            if (state.isDownloading) "wiki_pause_button" else "wiki_resume_button"
                        )
                    ) {
                        Icon(
                            imageVector = if (state.isDownloading) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (state.isDownloading) "Pausar" else "Reanudar",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        }
    }
}

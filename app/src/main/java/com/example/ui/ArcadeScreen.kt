package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.HtmlGameEntity
import com.example.engine.GameDifficulty
import com.example.engine.GameGenre
import com.example.engine.GameTheme
import com.example.engine.HtmlGameSpec

@Composable
fun ArcadeScreen(
    savedGames: List<HtmlGameEntity>,
    isGeneratingAiGame: Boolean,
    aiGameStatus: String?,
    onGenerateAiGame: (String) -> Unit,
    onOpenDesigner: () -> Unit,
    onQuickCreate: (HtmlGameSpec) -> Unit,
    onPlayGame: (HtmlGameEntity) -> Unit,
    onImproveGame: (HtmlGameEntity) -> Unit,
    onCustomizeGame: (HtmlGameEntity) -> Unit,
    onViewCode: (HtmlGameEntity) -> Unit,
    onDeleteGame: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var aiPrompt by remember { mutableStateOf("") }
    val aiIdeas = listOf(
        "Mini aventura tipo Zelda con espada, corazones y cofres",
        "Tetris neón con combos y próxima pieza",
        "Defensa de torres simple contra oleadas",
        "Carreras retro con turbo y obstáculos"
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_arcade_banner)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Arcade Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_arcade_banner,
                    contentDescription = "Banner de Arcade HTML5 de Pixo",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x660B0E17),
                                    Color(0xDD0B0E17)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IntentChip(label = "Pixo IA + Offline", intentId = "GEMINI_IA")
                    Text(
                        text = "Estudio Arcade HTML5",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Describe cualquier juego para que Pixo IA lo programe desde cero en HTML5.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // AI Custom Game Creator Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.5.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                "Crear juego complejo con IA",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Gratis y sin clave · Programado en vivo desde cero",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = aiPrompt,
                        onValueChange = { aiPrompt = it },
                        placeholder = {
                            Text("Ej. un juego tipo Zelda mini con espada, corazones, enemigos y un jefe...")
                        },
                        minLines = 2,
                        maxLines = 4,
                        enabled = !isGeneratingAiGame,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("arcade_ai_prompt_input")
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        aiIdeas.forEach { idea ->
                            Surface(
                                onClick = { if (!isGeneratingAiGame) aiPrompt = idea },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = idea,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val clean = aiPrompt.trim()
                            if (clean.isNotEmpty()) {
                                onGenerateAiGame(clean)
                                aiPrompt = ""
                            }
                        },
                        enabled = aiPrompt.isNotBlank() && !isGeneratingAiGame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("arcade_ai_generate_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (isGeneratingAiGame) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = aiGameStatus ?: "Programando tu juego…",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Programar juego con Pixo IA", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenDesigner,
                        enabled = !isGeneratingAiGame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("arcade_create_custom_game")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("O usar diseñador modular offline", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Quick Template Gallery (2 columns)
        item {
            Text("Plantillas instantáneas", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            val chunked = GameGenre.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                chunked.forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEachIndexed { idx, genre ->
                            val theme = GameTheme.entries[(GameGenre.entries.indexOf(genre)) % GameTheme.entries.size]
                            val accent = Color(theme.primaryHex.toColorInt())
                            Surface(
                                onClick = {
                                    onQuickCreate(
                                        HtmlGameSpec(
                                            title = genre.label,
                                            genre = genre,
                                            theme = theme,
                                            difficulty = GameDifficulty.NORMAL,
                                            playerEmoji = genre.defaultPlayer,
                                            targetEmoji = genre.defaultTarget
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("${genre.defaultPlayer} ${genre.defaultTarget}", fontSize = 24.sp)
                                    Text(
                                        genre.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        genre.shortDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Saved Games List
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tus juegos guardados (${savedGames.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (savedGames.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🕹️", fontSize = 36.sp)
                        Text("Todavía no creas ninguno", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Toca una plantilla arriba o dile a Pixo en el chat «hazme un juego de naves».",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(savedGames, key = { it.id }) { game ->
                val theme = GameTheme.fromId(game.themeId)
                val accent = Color(theme.primaryHex.toColorInt())
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(theme.bgHex.toColorInt()))
                                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(game.playerEmoji, fontSize = 24.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    game.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    game.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteGame(game.id) }) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Eliminar minijuego",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { onPlayGame(game) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = Color(0xFF0B0E17)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Jugar ahora", fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { onImproveGame(game) }) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = "Mejorar con IA",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (game.genre != "ai_custom") {
                                IconButton(onClick = { onCustomizeGame(game) }) {
                                    Icon(Icons.Rounded.Tune, contentDescription = "Personalizar", tint = accent)
                                }
                            }
                            IconButton(onClick = { onViewCode(game) }) {
                                Icon(Icons.Rounded.Code, contentDescription = "Ver código HTML5")
                            }
                        }
                    }
                }
            }
        }
    }
}

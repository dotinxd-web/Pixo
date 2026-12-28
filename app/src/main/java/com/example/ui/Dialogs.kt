package com.example.ui

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.toColorInt
import com.example.audio.LofiTrack
import com.example.audio.MusicState
import com.example.data.local.HtmlGameEntity
import com.example.data.local.LearnedPhraseEntity
import com.example.data.local.WikiArticleEntity
import com.example.engine.BackdropStyle
import com.example.engine.GameDifficulty
import com.example.engine.GameGenre
import com.example.engine.GameMechanics
import com.example.engine.GameTheme
import com.example.engine.GoalRule
import com.example.engine.GravityMode
import com.example.engine.HtmlGameSpec
import com.example.engine.TeachCategory
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeachPhraseSheet(
    editing: LearnedPhraseEntity?,
    prefillTrigger: String,
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, TeachCategory) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var trigger by remember(editing, prefillTrigger) {
        mutableStateOf(editing?.triggerText ?: prefillTrigger)
    }
    var keywords by remember(editing) {
        mutableStateOf(editing?.keywordsCsv ?: "")
    }
    var response by remember(editing) {
        mutableStateOf(editing?.responseText ?: "")
    }
    var category by remember(editing) {
        mutableStateOf(editing?.let { TeachCategory.fromId(it.category) } ?: TeachCategory.PERSONALIZADO)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text(
                        text = if (editing != null) "Editar frase aprendida" else "Enseñarle algo a Pixo",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Se guarda en tu memoria local 100% offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text("Categoría", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeachCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text("${cat.emoji} ${cat.label}") },
                        modifier = Modifier.testTag("teach_cat_${cat.id.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = trigger,
                onValueChange = { trigger = it },
                label = { Text("Cuando yo te diga...") },
                placeholder = { Text("Ej. qué onda bro, cuéntame un chiste") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teach_trigger_input"),
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = keywords,
                onValueChange = { keywords = it },
                label = { Text("Palabras clave opcionales (separadas por coma)") },
                placeholder = { Text("Ej. bro, saludo, pana") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teach_keywords_input"),
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = response,
                onValueChange = { response = it },
                label = { Text("Pixo responderá...") },
                placeholder = { Text("Escribe la respuesta, chiste o jerga que quieres guardar") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teach_response_input"),
                shape = RoundedCornerShape(16.dp)
            )

            if (trigger.isNotBlank() && response.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Vista previa · ${category.emoji} ${category.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tú: $trigger",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Pixo: $response",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        onSave(editing?.id ?: 0L, trigger, keywords, response, category)
                    },
                    enabled = trigger.isNotBlank() && response.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("teach_save_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Guardar")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDesignerSheet(
    editing: HtmlGameEntity?,
    isGeneratingAiGame: Boolean,
    aiGameStatus: String?,
    onDismiss: () -> Unit,
    onGenerateAi: (String) -> Unit,
    onGenerate: (HtmlGameSpec, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var aiPrompt by remember { mutableStateOf("") }
    var genre by remember(editing) {
        mutableStateOf(editing?.let { GameGenre.fromId(it.genre) } ?: GameGenre.CATCHER)
    }
    var title by remember(editing) {
        mutableStateOf(editing?.title ?: genre.label)
    }
    var theme by remember(editing) {
        mutableStateOf(editing?.let { GameTheme.fromId(it.themeId) } ?: GameTheme.NEON_MINT)
    }
    var difficulty by remember(editing) {
        mutableStateOf(editing?.let { GameDifficulty.fromId(it.difficulty) } ?: GameDifficulty.NORMAL)
    }
    var playerEmoji by remember(editing) {
        mutableStateOf(editing?.playerEmoji ?: genre.defaultPlayer)
    }
    var targetEmoji by remember(editing) {
        mutableStateOf(editing?.targetEmoji ?: genre.defaultTarget)
    }
    var powerUps by remember { mutableStateOf(true) }
    var doubleJump by remember { mutableStateOf(true) }
    var magnet by remember { mutableStateOf(false) }
    var bossWave by remember { mutableStateOf(true) }
    var screenShake by remember { mutableStateOf(true) }
    var particles by remember { mutableStateOf(true) }
    var gravity by remember { mutableStateOf(GravityMode.NORMAL) }
    var backdrop by remember { mutableStateOf(BackdropStyle.STARS) }
    var goalRule by remember { mutableStateOf(GoalRule.ENDLESS) }

    val playerOptions = listOf("🛸", "🚀", "🤖", "🧙", "🐱", "👾", "🦖", "⚡")
    val targetOptions = listOf("⭐", "💎", "🪙", "🔑", "🍕", "🔥", "👾", "🎮")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                }
                Column {
                    Text(
                        text = if (editing != null) "Personalizar minijuego" else "Estudio HTML5 de Pixo",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Usa IA para juegos complejos o el diseñador modular offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick AI prompt inside Designer Sheet
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (editing != null) "✨ Mejorar este juego con Pixo IA" else "✨ Crear desde cero con Pixo IA",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = aiPrompt,
                        onValueChange = { aiPrompt = it },
                        placeholder = {
                            Text(
                                if (editing != null) "Ej. agrégale doble salto, jefe final y sonido 8-bit"
                                else "Ej. un mini RPG de mazmorra con espada y tesoros"
                            )
                        },
                        minLines = 2,
                        maxLines = 3,
                        enabled = !isGeneratingAiGame,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onGenerateAi(aiPrompt.trim()) },
                        enabled = aiPrompt.isNotBlank() && !isGeneratingAiGame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sheet_ai_generate_button")
                    ) {
                        if (isGeneratingAiGame) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(aiGameStatus ?: "Programando…", maxLines = 1)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (editing != null) "Mejorar con IA" else "Generar con Pixo IA")
                        }
                    }
                }
            }

            Text("O ajusta la versión modular offline:", style = MaterialTheme.typography.labelLarge)

            // Live mini preview of the designed game
            val previewAccent = Color(theme.primaryHex.toColorInt())
            val previewBg = Color(theme.bgHex.toColorInt())
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = previewBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, previewAccent.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text("$playerEmoji $targetEmoji", fontSize = 28.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title.ifBlank { genre.label },
                            style = MaterialTheme.typography.titleMedium,
                            color = previewAccent,
                            maxLines = 1
                        )
                        Text(
                            text = "${genre.label} · ${theme.label} · ${difficulty.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC2CCE0),
                            maxLines = 1
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título del minijuego") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("game_title_input")
            )

            Text("Tipo de juego", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameGenre.entries.forEach { g ->
                    FilterChip(
                        selected = genre == g,
                        onClick = {
                            genre = g
                            if (editing == null) {
                                title = g.label
                                playerEmoji = g.defaultPlayer
                                targetEmoji = g.defaultTarget
                            }
                        },
                        label = { Text("${g.defaultPlayer} ${g.label}") }
                    )
                }
            }

            Text("Dificultad", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameDifficulty.entries.forEach { d ->
                    FilterChip(
                        selected = difficulty == d,
                        onClick = { difficulty = d },
                        label = { Text(d.label) }
                    )
                }
            }

            Text("Paleta de neón", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameTheme.entries.forEach { th ->
                    val swatchColor = Color(th.primaryHex.toColorInt())
                    val isSelected = theme == th
                    Surface(
                        onClick = { theme = th },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) swatchColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) swatchColor else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(14.dp)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(th.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Text("Tu personaje", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                playerOptions.forEach { em ->
                    Surface(
                        onClick = { playerEmoji = em },
                        shape = CircleShape,
                        color = if (playerEmoji == em) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(48.dp)
                            .border(
                                width = if (playerEmoji == em) 2.dp else 0.dp,
                                color = if (playerEmoji == em) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = CircleShape
                            )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(em, fontSize = 22.sp)
                        }
                    }
                }
            }

            Text("Premio / Objetivo", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                targetOptions.forEach { em ->
                    Surface(
                        onClick = { targetEmoji = em },
                        shape = CircleShape,
                        color = if (targetEmoji == em) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(48.dp)
                            .border(
                                width = if (targetEmoji == em) 2.dp else 0.dp,
                                color = if (targetEmoji == em) MaterialTheme.colorScheme.tertiary else Color.Transparent,
                                shape = CircleShape
                            )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(em, fontSize = 22.sp)
                        }
                    }
                }
            }

            Text("Mecánicas modulares (compiladas en JS)", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = powerUps, onClick = { powerUps = !powerUps }, label = { Text("⚡ Power-ups") })
                FilterChip(selected = bossWave, onClick = { bossWave = !bossWave }, label = { Text("👹 Jefe") })
                FilterChip(selected = magnet, onClick = { magnet = !magnet }, label = { Text("🧲 Imán") })
                FilterChip(selected = doubleJump, onClick = { doubleJump = !doubleJump }, label = { Text("🦘 Doble salto") })
                FilterChip(selected = particles, onClick = { particles = !particles }, label = { Text("✨ Partículas") })
                FilterChip(selected = screenShake, onClick = { screenShake = !screenShake }, label = { Text("💥 Temblor") })
            }

            Text("Gravedad y fondo", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GravityMode.entries.forEach { g ->
                    FilterChip(selected = gravity == g, onClick = { gravity = g }, label = { Text("G: ${g.label}") })
                }
                BackdropStyle.entries.forEach { b ->
                    FilterChip(selected = backdrop == b, onClick = { backdrop = b }, label = { Text(b.label) })
                }
                GoalRule.entries.forEach { gr ->
                    FilterChip(selected = goalRule == gr, onClick = { goalRule = gr }, label = { Text(gr.label) })
                }
            }

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    onGenerate(
                        HtmlGameSpec(
                            title = title.ifBlank { genre.label },
                            genre = genre,
                            theme = theme,
                            difficulty = difficulty,
                            playerEmoji = playerEmoji,
                            targetEmoji = targetEmoji,
                            mechanics = GameMechanics(
                                powerUps = powerUps,
                                doubleJump = doubleJump,
                                magnet = magnet,
                                bossWave = bossWave,
                                particles = particles,
                                screenShake = screenShake,
                                gravity = gravity,
                                backdrop = backdrop,
                                goalRule = goalRule
                            )
                        ),
                        editing?.id ?: 0L
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("game_generate_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (editing != null) "Recompilar y jugar" else "Compilar y jugar ahora")
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GamePlayerDialog(
    game: HtmlGameEntity,
    onDismiss: () -> Unit,
    onImproveWithAi: () -> Unit,
    onCustomize: () -> Unit,
    onViewCode: () -> Unit
) {
    val bgInt = remember(game.themeId) {
        Color(GameTheme.fromId(game.themeId).bgHex.toColorInt()).toArgb()
    }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var webViewInstanceKey by remember { mutableStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar juego")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${game.playerEmoji} ${game.title}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )
                    Text(
                        text = game.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = {
                        webViewRef?.loadDataWithBaseURL(
                            "https://pixo.local/",
                            game.htmlCode,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reiniciar juego")
                }
                IconButton(onClick = onImproveWithAi) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = "Mejorar con IA",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                if (game.genre != "ai_custom") {
                    IconButton(onClick = onCustomize) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Personalizar juego")
                    }
                }
                IconButton(onClick = onViewCode) {
                    Icon(Icons.Rounded.Code, contentDescription = "Ver código HTML5")
                }
            }

            androidx.compose.runtime.key(webViewInstanceKey) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setBackgroundColor(bgInt)
                            isVerticalScrollBarEnabled = false
                            isHorizontalScrollBarEnabled = false
                            overScrollMode = View.OVER_SCROLL_NEVER
                            settings.javaScriptEnabled = true
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.domStorageEnabled = false
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.cacheMode = WebSettings.LOAD_NO_CACHE
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean = true

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    // Recover gracefully instead of crashing host app on emulator/low-RAM renderer termination
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        webViewRef = null
                                        webViewInstanceKey++
                                    }
                                    return true
                                }
                            }
                            val codeHash = game.htmlCode.hashCode()
                            tag = codeHash
                            loadDataWithBaseURL("https://pixo.local/", game.htmlCode, "text/html", "UTF-8", null)
                            webViewRef = this
                        }
                    },
                    update = { webView ->
                        webView.setBackgroundColor(bgInt)
                        val codeHash = game.htmlCode.hashCode()
                        if (webView.tag != codeHash) {
                            webView.tag = codeHash
                            webView.loadDataWithBaseURL("https://pixo.local/", game.htmlCode, "text/html", "UTF-8", null)
                        }
                    },
                    onRelease = { webView ->
                        webViewRef = null
                        webView.stopLoading()
                        webView.clearHistory()
                        (webView.parent as? ViewGroup)?.removeView(webView)
                        webView.removeAllViews()
                        webView.destroy()
                    }
                )
            }
        }
    }
}

@Composable
fun ImproveGameDialog(
    game: HtmlGameEntity,
    isGenerating: Boolean,
    statusText: String?,
    onDismiss: () -> Unit,
    onSubmitImprovement: (String) -> Unit
) {
    var prompt by remember(game.id) { mutableStateOf("") }
    val suggestions = listOf(
        "Agrega un jefe final épico",
        "Añade efectos de sonido 8-bit",
        "Hazlo más rápido y con combos",
        "Agrega power-ups de escudo y turbo"
    )
    Dialog(onDismissRequest = { if (!isGenerating) onDismiss() }) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("Mejorar con Pixo IA", style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onDismiss, enabled = !isGenerating) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }
                Text(
                    text = "Modificando «${game.title}»",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("¿Qué quieres agregar o cambiar en el juego?") },
                    minLines = 3,
                    maxLines = 5,
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("improve_game_prompt_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { tip ->
                        Surface(
                            onClick = { if (!isGenerating) prompt = tip },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Button(
                    onClick = { onSubmitImprovement(prompt.trim()) },
                    enabled = prompt.isNotBlank() && !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("improve_game_submit_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(statusText ?: "Reprogramando…", maxLines = 1)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Aplicar mejora con IA")
                    }
                }
            }
        }
    }
}

@Composable
fun GameCodeDialog(
    game: HtmlGameEntity,
    onDismiss: () -> Unit,
    onCopied: () -> Unit,
    onRunEditedCode: (String) -> Unit
) {
    val context = LocalContext.current
    var editableCode by remember(game.id, game.htmlCode) { mutableStateOf(game.htmlCode) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Editor HTML5 en vivo · ${game.title}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Edita el código y pruébalo al instante offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = editableCode,
                    onValueChange = { editableCode = it },
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText(game.title, editableCode))
                            onCopied()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("copy_html_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copiar")
                    }
                    Button(
                        onClick = { onRunEditedCode(editableCode) },
                        enabled = editableCode.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("run_edited_html_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ejecutar")
                    }
                }
            }
        }
    }
}

@Composable
fun WikiDetailDialog(
    article: WikiArticleEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IntentChip(label = article.category, intentId = "WIKI_OFFLINE")
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = article.extract,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                    Button(onClick = onDismiss) {
                        Text("Listo")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicSettingsSheet(
    state: MusicState,
    onDismiss: () -> Unit,
    onToggle: () -> Unit,
    onSelectTrack: (LofiTrack) -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.isEnabled) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = null,
                            tint = if (state.isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column {
                        Text("Música Lo-Fi & Hada", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Sintetizada localmente · 100% gratis y offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = state.isEnabled,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.testTag("music_enable_switch")
                )
            }

            Column {
                Text(
                    text = "Volumen suave (${(state.volume * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = state.volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0.08f..1.0f,
                    enabled = state.isEnabled
                )
            }

            Text("Elige una atmósfera", style = MaterialTheme.typography.labelLarge)
            LofiTrack.entries.forEach { track ->
                val selected = state.currentTrack == track
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (selected) 1.5.dp else 0.dp,
                            color = if (selected) MaterialTheme.colorScheme.secondary else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectTrack(track) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = when (track) {
                                LofiTrack.FAIRY_FOUNTAIN -> "🧚"
                                LofiTrack.PIXEL_RAIN -> "🌧️"
                                LofiTrack.NOCTURNE_GLADE -> "🌙"
                            },
                            fontSize = 24.sp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                track.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected && state.isEnabled) {
                            IntentChip(label = "Sonando", intentId = "MUSICA")
                        }
                    }
                }
            }
        }
    }
}

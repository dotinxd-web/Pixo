package com.example.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LearnedPhraseEntity
import com.example.data.local.WikiArticleEntity
import com.example.data.wiki.WikiSyncState
import com.example.engine.TeachCategory
import com.example.engine.TextUtils

@Composable
fun MemoryScreen(
    learnedPhrases: List<LearnedPhraseEntity>,
    wikiArticles: List<WikiArticleEntity>,
    wikiSyncState: WikiSyncState,
    onAddPhrase: () -> Unit,
    onEditPhrase: (LearnedPhraseEntity) -> Unit,
    onDeletePhrase: (Long) -> Unit,
    onPauseWiki: () -> Unit,
    onResumeWiki: () -> Unit,
    onOpenWiki: (WikiArticleEntity) -> Unit,
    onDownloadCustomWiki: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Frases aprendidas, 1 = Wikipedia offline
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<TeachCategory?>(null) }

    val filteredPhrases = remember(learnedPhrases, search, selectedCategory) {
        val normSearch = TextUtils.normalize(search)
        learnedPhrases.filter { item ->
            val catOk = selectedCategory == null || item.category == selectedCategory?.id
            val textOk = normSearch.isBlank() ||
                item.normalizedTrigger.contains(normSearch) ||
                TextUtils.normalize(item.responseText).contains(normSearch) ||
                TextUtils.normalize(item.keywordsCsv).contains(normSearch)
            catOk && textOk
        }
    }

    val filteredWiki = remember(wikiArticles, search) {
        val normSearch = TextUtils.normalize(search)
        wikiArticles.filter { art ->
            normSearch.isBlank() ||
                art.normalizedTitle.contains(normSearch) ||
                TextUtils.normalize(art.category).contains(normSearch)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Memoria Local", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Todo se guarda en tu dispositivo para funcionar 100% sin internet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = {
                    Text(if (subTab == 0) "Buscar frases, chistes o jergas..." else "Buscar o descargar tema Wiki...")
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        TabRow(
            selectedTabIndex = subTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                text = { Text("Aprendido (${learnedPhrases.size})") }
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text("Wiki offline (${wikiArticles.size})") }
            )
        }

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Button(
                        onClick = onAddPhrase,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("memory_add_phrase_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Enseñar frase, chiste o jerga")
                    }
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Todo") }
                        )
                        TeachCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = if (selectedCategory == cat) null else cat
                                },
                                label = { Text("${cat.emoji} ${cat.label}") }
                            )
                        }
                    }
                }

                if (filteredPhrases.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("🧠", fontSize = 34.sp)
                                Text("Sin coincidencias todavía", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Toca «Enseñar frase, chiste o jerga» para personalizar a Pixo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredPhrases, key = { it.id }) { phrase ->
                        val cat = TeachCategory.fromId(phrase.category)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IntentChip(label = "${cat.emoji} ${cat.label}", intentId = cat.id)
                                    Row {
                                        IconButton(onClick = { onEditPhrase(phrase) }) {
                                            Icon(
                                                Icons.Rounded.Edit,
                                                contentDescription = "Editar frase",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { onDeletePhrase(phrase.id) }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Eliminar frase",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "«${phrase.triggerText}»",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = phrase.responseText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (phrase.keywordsCsv.isNotBlank()) {
                                    Text(
                                        text = "Claves: ${phrase.keywordsCsv}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    WikiSyncBanner(
                        state = wikiSyncState,
                        onPause = onPauseWiki,
                        onResume = onResumeWiki
                    )
                }

                if (search.trim().length >= 2) {
                    item {
                        Button(
                            onClick = { onDownloadCustomWiki(search.trim()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Descargar «${search.trim()}» desde Wikipedia")
                        }
                    }
                }

                if (filteredWiki.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("📚", fontSize = 34.sp)
                                Text("Aún no hay resúmenes aquí", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Conéctate a internet para descargar los 48 temas esenciales poco a poco, uno por uno.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredWiki, key = { it.title }) { art ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                .clickable { onOpenWiki(art) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = art.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    IntentChip(label = art.category, intentId = "WIKI_OFFLINE")
                                }
                                Text(
                                    text = art.extract,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

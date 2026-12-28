package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.AppTab
import com.example.ui.ArcadeScreen
import com.example.ui.ChatScreen
import com.example.ui.GameCodeDialog
import com.example.ui.GameDesignerSheet
import com.example.ui.GamePlayerDialog
import com.example.ui.ImproveGameDialog
import com.example.ui.MemoryScreen
import com.example.ui.MusicSettingsSheet
import com.example.ui.PixoViewModel
import com.example.ui.TeachPhraseSheet
import com.example.ui.WikiDetailDialog
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PixoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBg.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianSurface.toArgb())
        )
        setContent {
            PixoTheme {
                PixoApp()
            }
        }
    }
}

@Composable
fun PixoApp(viewModel: PixoViewModel = viewModel()) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val learnedPhrases by viewModel.learnedPhrases.collectAsStateWithLifecycle()
    val wikiArticles by viewModel.wikiArticles.collectAsStateWithLifecycle()
    val games by viewModel.games.collectAsStateWithLifecycle()
    val wikiSyncState by viewModel.wikiSyncState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val autoSpeak by viewModel.autoSpeak.collectAsStateWithLifecycle()
    val isThinking by viewModel.isThinking.collectAsStateWithLifecycle()
    val isGeneratingAiGame by viewModel.isGeneratingAiGame.collectAsStateWithLifecycle()
    val aiGameStatus by viewModel.aiGameStatus.collectAsStateWithLifecycle()
    val dialogs by viewModel.dialogs.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    val gamesById = remember(games) { games.associateBy { it.id } }

    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleListening()
        } else {
            viewModel.reportMicPermissionDenied()
        }
    }

    val handleMicClick: () -> Unit = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            viewModel.toggleListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    BackHandler(enabled = selectedTab != AppTab.CHAT) {
        viewModel.selectTab(AppTab.CHAT)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = selectedTab == tab
                    val icon = when (tab) {
                        AppTab.CHAT -> if (selected) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
                        AppTab.ARCADE -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
                        AppTab.MEMORY -> if (selected) Icons.Rounded.Psychology else Icons.Outlined.Psychology
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                AppTab.CHAT -> ChatScreen(
                    messages = messages,
                    gamesById = gamesById,
                    wikiSyncState = wikiSyncState,
                    voiceState = voiceState,
                    musicState = musicState,
                    autoSpeak = autoSpeak,
                    isThinking = isThinking,
                    onSend = viewModel::sendMessage,
                    onMicClick = handleMicClick,
                    onToggleAutoSpeak = viewModel::toggleAutoSpeak,
                    onToggleMusic = viewModel::toggleMusic,
                    onOpenMusicSheet = viewModel::openMusicSheet,
                    onSpeakMessage = viewModel::speakMessage,
                    onStopSpeaking = viewModel::stopSpeaking,
                    onClearChat = viewModel::clearChat,
                    onPauseWiki = viewModel::pauseWikiSync,
                    onResumeWiki = viewModel::resumeWikiSync,
                    onOpenTeach = { prefill -> viewModel.openTeachSheet(null, prefill) },
                    onOpenGameDesigner = { viewModel.openGameDesigner(null) },
                    onPlayGame = viewModel::openGamePlayer,
                    onCustomizeGame = { viewModel.openGameDesigner(it) },
                    onViewGameCode = viewModel::openGameCode
                )

                AppTab.ARCADE -> ArcadeScreen(
                    savedGames = games,
                    isGeneratingAiGame = isGeneratingAiGame,
                    aiGameStatus = aiGameStatus,
                    onGenerateAiGame = { prompt ->
                        viewModel.generateAiGame(prompt, existingGame = null, postToChat = true)
                    },
                    onOpenDesigner = { viewModel.openGameDesigner(null) },
                    onQuickCreate = { spec -> viewModel.createOrUpdateGame(spec, existingId = 0, postToChat = true) },
                    onPlayGame = viewModel::openGamePlayer,
                    onImproveGame = viewModel::openImproveGame,
                    onCustomizeGame = { viewModel.openGameDesigner(it) },
                    onViewCode = viewModel::openGameCode,
                    onDeleteGame = viewModel::deleteGame
                )

                AppTab.MEMORY -> MemoryScreen(
                    learnedPhrases = learnedPhrases,
                    wikiArticles = wikiArticles,
                    wikiSyncState = wikiSyncState,
                    onAddPhrase = { viewModel.openTeachSheet(null, "") },
                    onEditPhrase = { viewModel.openTeachSheet(it, "") },
                    onDeletePhrase = viewModel::deleteLearnedPhrase,
                    onPauseWiki = viewModel::pauseWikiSync,
                    onResumeWiki = viewModel::resumeWikiSync,
                    onOpenWiki = viewModel::openWikiArticle,
                    onDownloadCustomWiki = viewModel::downloadCustomWikiTopic
                )
            }
        }
    }

    // Active Sheets & Dialogs
    if (dialogs.showTeachSheet) {
        TeachPhraseSheet(
            editing = dialogs.editingPhrase,
            prefillTrigger = dialogs.prefillTrigger,
            onDismiss = viewModel::closeTeachSheet,
            onSave = viewModel::saveLearnedPhrase
        )
    }

    if (dialogs.showGameDesigner) {
        GameDesignerSheet(
            editing = dialogs.editingGame,
            isGeneratingAiGame = isGeneratingAiGame,
            aiGameStatus = aiGameStatus,
            onDismiss = viewModel::closeGameDesigner,
            onGenerateAi = { prompt ->
                viewModel.generateAiGame(prompt, existingGame = dialogs.editingGame, postToChat = true)
            },
            onGenerate = { spec, existingId ->
                viewModel.createOrUpdateGame(spec, existingId = existingId, postToChat = true)
            }
        )
    }

    dialogs.playingGame?.let { game ->
        GamePlayerDialog(
            game = game,
            onDismiss = viewModel::closeGamePlayer,
            onImproveWithAi = {
                viewModel.openImproveGame(game)
            },
            onCustomize = {
                viewModel.closeGamePlayer()
                viewModel.openGameDesigner(game)
            },
            onViewCode = {
                viewModel.openGameCode(game)
            }
        )
    }

    dialogs.improvingGame?.let { game ->
        ImproveGameDialog(
            game = game,
            isGenerating = isGeneratingAiGame,
            statusText = aiGameStatus,
            onDismiss = viewModel::closeImproveGame,
            onSubmitImprovement = { prompt ->
                viewModel.generateAiGame(prompt, existingGame = game, postToChat = true)
            }
        )
    }

    dialogs.viewingCodeGame?.let { game ->
        GameCodeDialog(
            game = game,
            onDismiss = viewModel::closeGameCode,
            onCopied = {
                viewModel.closeGameCode()
                viewModel.showToast("Código HTML5 copiado al portapapeles")
            },
            onRunEditedCode = { newCode ->
                viewModel.updateGameHtmlCode(game, newCode)
            }
        )
    }

    dialogs.viewingWiki?.let { article ->
        WikiDetailDialog(
            article = article,
            onDismiss = viewModel::closeWikiArticle,
            onDelete = { viewModel.deleteWikiArticle(article.title) }
        )
    }

    if (dialogs.showMusicSheet) {
        MusicSettingsSheet(
            state = musicState,
            onDismiss = viewModel::closeMusicSheet,
            onToggle = viewModel::toggleMusic,
            onSelectTrack = viewModel::selectMusicTrack,
            onVolumeChange = viewModel::setMusicVolume
        )
    }
}

package com.example.data.wiki

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.WikiArticleDao
import com.example.data.local.WikiArticleEntity
import com.example.engine.TextUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class WikiSyncState(
    val isDownloading: Boolean = false,
    val isPaused: Boolean = false,
    val isOffline: Boolean = false,
    val isCompleted: Boolean = false,
    val currentTopic: String? = null,
    val completedCount: Int = 0,
    val totalCount: Int = EssentialWikiTopics.topics.size,
    val lastError: String? = null
) {
    val progress: Float
        get() = if (totalCount <= 0) 0f else (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
}

class WikiSyncManager(
    private val context: Context,
    private val wikiDao: WikiArticleDao,
    private val scope: CoroutineScope
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val _syncState = MutableStateFlow(WikiSyncState())
    val syncState: StateFlow<WikiSyncState> = _syncState.asStateFlow()

    private var syncJob: Job? = null

    fun hasNetworkConnection(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun startIfEligible() {
        if (syncJob?.isActive == true || _syncState.value.isPaused) return
        syncJob = scope.launch(Dispatchers.IO) {
            runSequentialSync()
        }
    }

    fun pause() {
        syncJob?.cancel()
        syncJob = null
        _syncState.update {
            it.copy(
                isDownloading = false,
                isPaused = true,
                currentTopic = null
            )
        }
    }

    fun resume() {
        _syncState.update { it.copy(isPaused = false, lastError = null) }
        if (syncJob?.isActive == true) return
        syncJob = scope.launch(Dispatchers.IO) {
            runSequentialSync()
        }
    }

    fun refreshStatusOnly() {
        scope.launch(Dispatchers.IO) {
            val existingCount = countEssentialDownloaded()
            val total = EssentialWikiTopics.topics.size
            val online = hasNetworkConnection()
            _syncState.update {
                it.copy(
                    completedCount = existingCount,
                    totalCount = total,
                    isCompleted = existingCount >= total,
                    isOffline = !online
                )
            }
        }
    }

    private suspend fun countEssentialDownloaded(): Int {
        val downloaded = wikiDao.getDownloadedTitles().toSet()
        return EssentialWikiTopics.topics.count { it.title in downloaded }
    }

    private suspend fun runSequentialSync() {
        val total = EssentialWikiTopics.topics.size
        val downloadedSet = wikiDao.getDownloadedTitles().toMutableSet()
        var doneCount = EssentialWikiTopics.topics.count { it.title in downloadedSet }

        if (doneCount >= total) {
            _syncState.update {
                it.copy(
                    isDownloading = false,
                    isCompleted = true,
                    isOffline = !hasNetworkConnection(),
                    currentTopic = null,
                    completedCount = doneCount,
                    totalCount = total,
                    lastError = null
                )
            }
            return
        }

        if (!hasNetworkConnection()) {
            _syncState.update {
                it.copy(
                    isDownloading = false,
                    isOffline = true,
                    currentTopic = null,
                    completedCount = doneCount,
                    totalCount = total,
                    lastError = null
                )
            }
            return
        }

        _syncState.update {
            it.copy(
                isDownloading = true,
                isOffline = false,
                isCompleted = false,
                completedCount = doneCount,
                totalCount = total,
                lastError = null
            )
        }

        var consecutiveErrors = 0
        for (spec in EssentialWikiTopics.topics) {
            if (_syncState.value.isPaused) break
            if (spec.title in downloadedSet) continue

            if (!hasNetworkConnection()) {
                _syncState.update {
                    it.copy(
                        isDownloading = false,
                        isOffline = true,
                        currentTopic = null,
                        completedCount = doneCount
                    )
                }
                return
            }

            _syncState.update {
                it.copy(
                    currentTopic = spec.title,
                    completedCount = doneCount,
                    isDownloading = true,
                    isOffline = false
                )
            }

            try {
                // Download ONE article at a time, save directly to Room, never accumulate in RAM
                val article = fetchSummaryFromWikipedia(spec.title, spec.category)
                if (article != null) {
                    wikiDao.upsert(article)
                    downloadedSet.add(spec.title)
                    doneCount++
                    consecutiveErrors = 0
                    _syncState.update {
                        it.copy(completedCount = doneCount, lastError = null)
                    }
                } else {
                    consecutiveErrors++
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                consecutiveErrors++
                if (consecutiveErrors >= 3) {
                    _syncState.update {
                        it.copy(
                            isDownloading = false,
                            isOffline = !hasNetworkConnection(),
                            currentTopic = null,
                            lastError = "No se pudo conectar con Wikipedia. Seguiré en modo local."
                        )
                    }
                    return
                }
            }

            // Gentle pacing so we never saturate RAM, CPU, or Wikipedia rate limits
            delay(450L)
        }

        _syncState.update {
            it.copy(
                isDownloading = false,
                currentTopic = null,
                completedCount = doneCount,
                totalCount = total,
                isCompleted = doneCount >= total,
                isOffline = !hasNetworkConnection()
            )
        }
    }

    suspend fun fetchSingleTopicOnDemand(query: String): WikiArticleEntity? = withContext(Dispatchers.IO) {
        if (!hasNetworkConnection()) return@withContext null
        val cleaned = query.trim()
        if (cleaned.length < 2) return@withContext null
        try {
            val foundTitle = searchFirstTitle(cleaned) ?: cleaned
            val article = fetchSummaryFromWikipedia(foundTitle, "Wikipedia")
            if (article != null) {
                wikiDao.upsert(article)
            }
            article
        } catch (_: Exception) {
            null
        }
    }

    private fun searchFirstTitle(query: String): String? {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://es.wikipedia.org/w/api.php?action=opensearch&limit=1&namespace=0&format=json&origin=*&search=$encoded"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "PixoAndroidAssistant/1.0 (offline educational cache)")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val arr = org.json.JSONArray(body)
            if (arr.length() >= 2) {
                val titles = arr.optJSONArray(1)
                if (titles != null && titles.length() > 0) {
                    return titles.optString(0).takeIf { it.isNotBlank() }
                }
            }
            return null
        }
    }

    private fun fetchSummaryFromWikipedia(title: String, category: String): WikiArticleEntity? {
        val encoded = URLEncoder.encode(title.replace(" ", "_"), "UTF-8")
        val apiUrl = "https://es.wikipedia.org/w/api.php" +
            "?action=query&prop=extracts|info&inprop=url&exintro=1&explaintext=1&redirects=1&format=json&origin=*&titles=$encoded"
        val request = Request.Builder()
            .url(apiUrl)
            .header("User-Agent", "PixoAndroidAssistant/1.0 (offline educational cache)")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val root = JSONObject(body)
            val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return null
            val keys = pages.keys()
            if (!keys.hasNext()) return null
            val pageObj = pages.optJSONObject(keys.next()) ?: return null
            if (pageObj.has("missing")) return null

            val resolvedTitle = pageObj.optString("title").ifBlank { title }
            val extractRaw = pageObj.optString("extract").trim()
            if (extractRaw.length < 25) return null

            val summary = TextUtils.firstSentences(extractRaw, maxChars = 460)
            val fullUrl = pageObj.optString("fullurl")

            return WikiArticleEntity(
                title = title,
                normalizedTitle = TextUtils.normalize("$title $resolvedTitle"),
                extract = summary,
                category = category,
                sourceUrl = fullUrl,
                fetchedAt = System.currentTimeMillis()
            )
        }
    }
}

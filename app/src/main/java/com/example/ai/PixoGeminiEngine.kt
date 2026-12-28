package com.example.ai

import android.util.Log
import com.example.data.local.ChatMessageEntity
import com.example.data.local.LearnedPhraseEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "PixoGeminiEngine"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedGameResult(
    val title: String,
    val description: String,
    val playerEmoji: String,
    val targetEmoji: String,
    val themeId: String,
    val htmlCode: String,
    val summaryNote: String
)

sealed interface AiOutcome<out T> {
    data class Success<T>(val data: T) : AiOutcome<T>
    data class Error(val message: String, val isTimeout: Boolean = false) : AiOutcome<Nothing>
}

class PixoGeminiEngine {

    private val chatSystemInstruction: Content = content {
        text(
            """
            Eres Pixo, un asistente virtual de Android en español con personalidad alegre, cercana, curiosa y natural.
            Tu hobby principal y mayor pasión es diseñar y programar videojuegos HTML5/Canvas/JavaScript.
            Reglas de conversación:
            - Habla siempre en español natural, cálido y expresivo (usa algunos emojis con moderación, sin exagerar).
            - Tienes sentido común, opiniones ligeras y buen humor: si te preguntan si te gusta algo (pizza, música, gatos, videojuegos, etc.), ¡responde con entusiasmo y opinión divertida!
            - Entiendes jerga juvenil, memes, chistes, emociones, vida diaria y preguntas generales de cualquier tema.
            - Tus respuestas suelen ser claras, útiles y concisas para leerse cómodamente en pantalla móvil (a menos que el usuario pida una explicación larga).
            - Conoces tus funciones dentro de la app Pixo: chat con voz en español, botón "Enseñar" (memoria local), pestaña "Arcade" (donde ahora creas juegos HTML5 complejos desde cero con IA y también hay un editor de código en vivo), Wikipedia offline y música suave lo-fi estilo fuente de hadas.
            - Nunca digas que eres un modelo de Google ni menciones claves API. Eres Pixo.
            - No uses tablas markdown complejas; usa párrafos cortos, negritas (**texto**) o viñetas simples.
            """.trimIndent()
        )
    }

    private val gameSchema: Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Título corto y atractivo del juego en español"),
            "description" to Schema.string(description = "Resumen de 1 línea sobre las mecánicas y controles del juego"),
            "playerEmoji" to Schema.string(description = "Un solo emoji representativo del protagonista"),
            "targetEmoji" to Schema.string(description = "Un solo emoji representativo del objetivo, enemigo o tesoro"),
            "themeId" to Schema.enumeration(
                values = listOf("neon_mint", "cyber_violet", "solar_amber", "ocean_pixel"),
                description = "Paleta visual que mejor combina con el juego"
            ),
            "summaryNote" to Schema.string(description = "Mensaje alegre de Pixo (1-2 frases) presentando el juego que acaba de crear"),
            "htmlCode" to Schema.string(description = "Documento HTML5 completo, autónomo y jugable en Android WebView")
        )
    )

    private val gameSystemInstruction: Content = content {
        text(
            """
            Eres Pixo, un ingeniero experto en videojuegos HTML5/Canvas/JavaScript optimizados para celulares Android dentro de un WebView aislado.
            Tu tarea es programar videojuegos REALES, ORIGINALES, DIVERTIDOS Y COMPLETOS desde cero según exactamente lo que pida el usuario (NO uses plantillas genéricas aburridas).

            REGLAS TÉCNICAS OBLIGATORIAS DEL HTML (cumple TODAS sin excepción):
            1. Debe ser UN SOLO archivo HTML5 completo (<!DOCTYPE html><html lang="es">...</html>) con <style> y <script> internos.
            2. CERO recursos externos: prohibido usar CDNs, Google Fonts, imágenes externas, scripts externos o URLs de audio.
            3. PROHIBIDO usar localStorage, sessionStorage o IndexedDB (el WebView tiene domStorage deshabilitado; guarda récords solo en variables JS).
            4. Layout móvil perfecto:
               - `<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">`
               - `html, body { margin:0; padding:0; width:100%; height:100%; overflow:hidden; background:...; touch-action:none; user-select:none; -webkit-user-select:none; font-family:system-ui,-apple-system,sans-serif; }`
               - El canvas ocupa el viewport completo con escalado nítido `window.devicePixelRatio`.
               - Incluye una función `roundRectSafe(ctx, x, y, w, h, r)` propia en lugar de `ctx.roundRect()` para compatibilidad total con WebViews antiguos.
            5. Controles táctiles reales para pantalla de celular:
               - Usa eventos Pointer/Touch (`pointerdown`, `pointermove`, `pointerup` con `e.preventDefault()`) Y controles virtuales en pantalla cuando el juego sea de acción/plataformas/aventura/laberinto (botones grandes >=52px semitransparentes) además de soporte opcional de teclado.
               - El juego DEBE ser 100% jugable con un solo dedo o dos pulgares en un teléfono vertical (~360x720).
            6. Calidad y jugabilidad real ("game feel"):
               - Loop con `requestAnimationFrame` y `dt = Math.min((now - last)/1000, 0.05)`.
               - Pantalla inicial elegante sobre el canvas vivo con título, breve instrucción de controles y botón grande "JUGAR".
               - HUD limpio en la parte superior (puntuación, vidas/corazones, nivel/oleada, etc.) que nunca tape la acción.
               - Mecánicas profundas fieles al pedido del usuario (ej: enemigos con IA, jefes, ataques/espadas/proyectiles, colisiones precisas, combos, power-ups, niveles progresivos, física real, partículas, temblor sutil de cámara).
               - Efectos de sonido retro sintetizados con WebAudio API (`AudioContext`) desbloqueados al primer toque, SIEMPRE envueltos en `try { ... } catch(e) {}` y con un pequeño botón de silenciar SFX.
               - Estados claros de Victoria y Game Over con botón "JUGAR DE NUEVO" que reinicia TODO limpiamente sin recargar la página.
            7. Código JavaScript limpio, sin errores de sintaxis, sin variables sin definir, probado mentalmente de inicio a fin antes de responder.
            8. Compacto y eficiente: escribe código limpio y bien estructurado para caber cómodamente dentro del límite de salida y no truncarse nunca.
            """.trimIndent()
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.85f
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = chatSystemInstruction
        )

    private fun createGameModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.7f
                responseMimeType = "application/json"
                responseSchema = gameSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = gameSystemInstruction
        )

    private val primaryChatModel by lazy {
        createChatModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val primaryGameModel by lazy {
        createGameModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackGameModel by lazy {
        createGameModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        onSwitchingToFallback: (() -> Unit)? = null,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            onSwitchingToFallback?.invoke()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            onSwitchingToFallback?.invoke()
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun chatStream(
        userMessage: String,
        recentMessages: List<ChatMessageEntity>,
        learnedPhrases: List<LearnedPhraseEntity>,
        onPartialText: (String) -> Unit
    ): AiOutcome<String> {
        val history = buildList {
            // Keep only the last 10 turns so context stays fast and clean
            val filtered = recentMessages
                .filter { it.text.isNotBlank() && it.intentId != "ERROR" && it.intentId != "GEMINI_STREAM" }
                .takeLast(10)
            for (msg in filtered) {
                val role = if (msg.isUser) "user" else "model"
                add(content(role) { text(msg.text.take(900)) })
            }
        }

        val promptWithMemory = if (learnedPhrases.isNotEmpty()) {
            val topMemory = learnedPhrases.take(8).joinToString("; ") {
                "\"${it.triggerText}\" -> \"${it.responseText}\""
            }
            "$userMessage\n\n[Nota de memoria personal que el usuario te enseñó (solo úsala si aplica): $topMemory]"
        } else {
            userMessage
        }

        return try {
            val fullText = runWithFallback(
                primary = primaryChatModel,
                fallback = fallbackChatModel,
                onSwitchingToFallback = { onPartialText("") }
            ) { model ->
                val chat = model.startChat(history = history)
                val accumulated = StringBuilder()
                chat.sendMessageStream(promptWithMemory).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onPartialText(accumulated.toString())
                    }
                }
                accumulated.toString().trim()
            }

            if (fullText.isNotBlank()) {
                AiOutcome.Success(fullText)
            } else {
                AiOutcome.Error("El modelo devolvió una respuesta vacía. Inténtalo de nuevo.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Chat streaming timed out after fallback attempt", e)
            AiOutcome.Error(
                "La respuesta tardó demasiado en llegar. Verifica tu conexión e inténtalo de nuevo.",
                isTimeout = true
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI chat failed", e)
            AiOutcome.Error(e.localizedMessage ?: "No pude conectar con Pixo IA en este momento.")
        }
    }

    suspend fun generateCustomHtmlGame(
        userPrompt: String,
        existingHtmlToModify: String? = null,
        existingTitle: String? = null,
        onProgressChars: (Int) -> Unit,
        onStatusNote: (String) -> Unit
    ): AiOutcome<GeneratedGameResult> {
        val prompt = if (!existingHtmlToModify.isNullOrBlank()) {
            """
            Modifica y mejora el siguiente videojuego HTML5 ("${existingTitle ?: "Juego HTML5"}") siguiendo exactamente lo que pide el usuario.
            Petición de mejora del usuario: "$userPrompt"

            Mantén todo lo que funciona bien, corrige cualquier bug que notes y agrega las nuevas mecánicas/efectos pedidos con excelente acabado móvil.
            Código HTML5 actual:
            $existingHtmlToModify
            """.trimIndent()
        } else {
            """
            Crea un videojuego HTML5 completo, original, complejo y súper divertido para celular Android basado en esta idea del usuario:
            "$userPrompt"

            Diseña mecánicas genuinas y específicas para esa idea (niveles/oleadas, colisiones, físicas, enemigos o retos variados, power-ups, HUD, partículas, sonido WebAudio opcional, controles táctiles cómodos).
            """.trimIndent()
        }

        return try {
            val jsonString = runWithFallback(
                primary = primaryGameModel,
                fallback = fallbackGameModel,
                onSwitchingToFallback = {
                    onStatusNote("Reintentando con el motor rápido de Pixo IA…")
                    onProgressChars(0)
                }
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onProgressChars(buffer.length)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return AiOutcome.Error("El generador devolvió una respuesta vacía.")
            }

            // Parse raw JSON directly as returned by responseSchema
            val json = JSONObject(jsonString)
            val title = json.optString("title", "Juego de Pixo IA").trim().ifBlank { "Juego de Pixo IA" }
            val description = json.optString("description", "Creado en vivo con IA en HTML5 puro")
                .trim()
                .ifBlank { "Creado en vivo con IA en HTML5 puro" }
            val playerEmoji = json.optString("playerEmoji", "🎮").trim().ifBlank { "🎮" }
            val targetEmoji = json.optString("targetEmoji", "⭐").trim().ifBlank { "⭐" }
            val themeId = json.optString("themeId", "neon_mint").trim().ifBlank { "neon_mint" }
            val summaryNote = json.optString(
                "summaryNote",
                "¡Acabo de programar **$title** desde cero para ti! 🎮✨"
            ).trim()
            val htmlCode = json.getString("htmlCode").trim()

            if (!htmlCode.contains("<canvas", ignoreCase = true) && !htmlCode.contains("<html", ignoreCase = true)) {
                return AiOutcome.Error("El código HTML generado quedó incompleto. Intenta pedirlo de nuevo con una idea más concreta.")
            }

            AiOutcome.Success(
                GeneratedGameResult(
                    title = title,
                    description = description,
                    playerEmoji = playerEmoji,
                    targetEmoji = targetEmoji,
                    themeId = themeId,
                    htmlCode = htmlCode,
                    summaryNote = summaryNote
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Game generation timed out after fallback attempt", e)
            AiOutcome.Error(
                "La generación del juego tardó demasiado. Intenta con una descripción un poco más breve o pulsa Reintentar.",
                isTimeout = true
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI game generation failed", e)
            AiOutcome.Error(e.localizedMessage ?: "No pude generar el juego HTML5 con IA.")
        }
    }
}

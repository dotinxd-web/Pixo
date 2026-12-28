package com.example.engine

enum class PixoIntent(val id: String, val label: String) {
    GREETING("SALUDO", "Saludo"),
    LEARNED("APRENDIDO", "Aprendido"),
    HTML_GAME("JUEGO_HTML", "Juego HTML5"),
    HUMOR("HUMOR", "Humor"),
    TREND_SLANG("JERGA", "Jerga"),
    DAILY_LIFE("VIDA_DIARIA", "Vida diaria"),
    COMMON_SENSE("SENTIDO_COMUN", "Sentido común"),
    GRAMMAR("GRAMATICA", "Gramática"),
    MUSIC("MUSICA", "Música Lo-Fi"),
    WIKI_OFFLINE("WIKI_OFFLINE", "Wiki offline"),
    WIKI_LIVE("WIKI_ONLINE", "Wikipedia"),
    GEMINI_AI("GEMINI_IA", "Pixo IA"),
    ERROR("ERROR", "Error"),
    FALLBACK("CONVERSACION", "Charla")
}

enum class TeachCategory(val id: String, val label: String, val emoji: String) {
    SALUDO("SALUDO", "Saludo", "👋"),
    HUMOR("HUMOR", "Humor", "😂"),
    JERGA("JERGA", "Jerga", "🔥"),
    VIDA_DIARIA("VIDA_DIARIA", "Vida diaria", "💬"),
    SENTIDO_COMUN("SENTIDO_COMUN", "Sentido común", "🧠"),
    GRAMATICA("GRAMATICA", "Gramática", "✍️"),
    JUEGOS_HTML("JUEGOS_HTML", "Juegos HTML", "🎮"),
    PERSONALIZADO("PERSONALIZADO", "Personalizado", "✨");

    companion object {
        fun fromId(id: String): TeachCategory =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PERSONALIZADO
    }
}

enum class GameGenre(val id: String, val label: String, val shortDesc: String, val defaultPlayer: String, val defaultTarget: String) {
    SHOOTER("shooter", "Shooter Galáctico", "Dispara láseres, destruye oleadas y derrota jefes.", "🚀", "👾"),
    PLATFORMER("platformer", "Plataformas Neo", "Salta plataformas, esquiva pinchos y junta monedas.", "🤖", "🪙"),
    BREAKOUT("breakout", "Rompebloques", "Destruye bloques de neón con rebote físico.", "⚡", "💎"),
    MAZE("maze", "Laberinto Pro", "Laberinto aleatorio con llaves y enemigos patrulla.", "🧙", "🔑"),
    CATCHER("catcher", "Atrapa-Estrellas", "Desliza para atrapar premios y esquivar bombas.", "🛸", "⭐"),
    SNAKE("snake", "Snake Neo", "La clásica serpiente retro con D-pad táctil y swipe.", "🐍", "🍎"),
    FLAPPY("flappy", "Salto Cohete", "Un toque para volar entre portales de neón.", "🚀", "💎"),
    DODGER("dodger", "Esquiva Meteoros", "Pilotea tu nave y esquiva asteroides sin parar.", "🚀", "⚡"),
    CLICKER("clicker", "Clicker Turbo", "Toca rápido, activa el modo fiebre y rompe récords.", "👾", "🔥"),
    MEMORY("memory", "Memoria Pro", "Encuentra todas las parejas en el menor tiempo.", "🧠", "✨"),
    PONG("pong", "Pong Neón", "Desliza tu paleta y vence a la IA en duelos retro.", "🏓", "⚡");

    companion object {
        fun fromId(id: String): GameGenre =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SHOOTER
    }
}

enum class GameTheme(
    val id: String,
    val label: String,
    val bgHex: String,
    val surfaceHex: String,
    val primaryHex: String,
    val secondaryHex: String,
    val accentHex: String
) {
    NEON_MINT("neon_mint", "Menta Neón", "#0B0E17", "#141926", "#00E5B0", "#8B6BFF", "#FFBD4A"),
    CYBER_VIOLET("cyber_violet", "Violeta Cyber", "#0D091A", "#191130", "#A78BFA", "#F472B6", "#38BDF8"),
    SOLAR_AMBER("solar_amber", "Atardecer Solar", "#140D0A", "#221611", "#FFBD4A", "#FB7185", "#00E5B0"),
    OCEAN_PIXEL("ocean_pixel", "Océano Pixel", "#06111A", "#0D2030", "#38BDF8", "#34D399", "#FBBF24");

    companion object {
        fun fromId(id: String): GameTheme =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NEON_MINT
    }
}

enum class GameDifficulty(val id: String, val label: String, val speedMultiplier: Float) {
    FACIL("facil", "Fácil", 0.78f),
    NORMAL("normal", "Normal", 1.0f),
    DIFICIL("dificil", "Difícil", 1.32f);

    companion object {
        fun fromId(id: String): GameDifficulty =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NORMAL
    }
}

enum class GravityMode(val id: String, val label: String, val value: Int) {
    NORMAL("normal", "Normal", 980),
    LUNAR("lunar", "Lunar", 520),
    HEAVY("heavy", "Pesada", 1380)
}

enum class BackdropStyle(val id: String, val label: String) {
    STARS("stars", "Estrellas"),
    GRID("grid", "Rejilla Retro"),
    BUBBLES("bubbles", "Burbujas"),
    CLEAN("clean", "Limpio")
}

enum class GoalRule(val id: String, val label: String, val targetValue: Int) {
    ENDLESS("endless", "Infinito", 0),
    SCORE_25("score_25", "Meta 25 pts", 25),
    TIMER_45("timer_45", "Reto 45s", 45)
}

data class GameMechanics(
    val powerUps: Boolean = true,
    val doubleJump: Boolean = true,
    val magnet: Boolean = false,
    val bossWave: Boolean = false,
    val particles: Boolean = true,
    val screenShake: Boolean = true,
    val gravity: GravityMode = GravityMode.NORMAL,
    val backdrop: BackdropStyle = BackdropStyle.STARS,
    val goalRule: GoalRule = GoalRule.ENDLESS
) {
    fun summaryTags(): List<String> {
        val list = mutableListOf<String>()
        if (powerUps) list.add("Power-ups")
        if (doubleJump) list.add("Doble salto")
        if (magnet) list.add("Imán")
        if (bossWave) list.add("Jefe")
        if (particles) list.add("Partículas")
        if (screenShake) list.add("Temblor")
        if (gravity != GravityMode.NORMAL) list.add("Gravedad ${gravity.label}")
        if (goalRule != GoalRule.ENDLESS) list.add(goalRule.label)
        list.add(backdrop.label)
        return list
    }
}

data class HtmlGameSpec(
    val title: String,
    val genre: GameGenre,
    val theme: GameTheme,
    val difficulty: GameDifficulty,
    val playerEmoji: String = genre.defaultPlayer,
    val targetEmoji: String = genre.defaultTarget,
    val mechanics: GameMechanics = GameMechanics()
)

data class BrainResponse(
    val text: String,
    val intent: PixoIntent,
    val gameSpec: HtmlGameSpec? = null,
    val toggleMusicAction: String? = null // "ON", "OFF", "NEXT", or null
)

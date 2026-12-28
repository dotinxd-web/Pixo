package com.example.engine

import com.example.data.local.LearnedPhraseEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

object LocalBrainEngine {

    private val greetings = listOf(
        "¡Heyyy! Qué alegría verte por aquí 😄 ¿Charlamos un rato o te armo un minijuego HTML5?",
        "¡Buenas vibras! Soy Pixo, listo para reírnos, charlar o programar un juego retro rápido 🎮",
        "¡Holaaa pana! Energía al 100% y el canvas HTML listo. ¿Cómo va tu día?",
        "¡Qué onda! Justo estaba ajustando unos píxeles en un mini juego. ¿De qué quieres hablar hoy?"
    )

    private val farewells = listOf(
        "¡Nos vemos luego! Que te salga todo brutal hoy ✨ Si necesitas otro juego HTML o un chiste, aquí sigo.",
        "¡Chau chau! Toma agüita, descansa bien y guarda partida de tu día 💾😄",
        "¡Hasta pronto, crack! Aquí me quedo puliendo sprites para cuando vuelvas 🎮"
    )

    private val jokes = listOf(
        "¿Qué le dice un GIF a un JPEG? ¡Anímate, hombre! 😂",
        "¿Por qué el desarrollador HTML se fue al bosque? Porque quería ver si había árboles DOM… ya sé, me retiro 🤣",
        "¿Cuál es el colmo de un programador de juegos? Tener muchos bugs pero ningún insecticida 🐛🎮",
        "Entra un paquete TCP a un bar y dice: «Hola, ¿me oyes? Hola, ¿me oyes?». Y le responden: «Sí, te oigo». — «Perfecto, ponme un café» ☕",
        "¿Qué hace una abeja en el gimnasio? ¡Zum-ba! 🐝",
        "Le dije a mi café que tenía mucho estrés… y me respondió: «Tranquilo, yo te filtro todo» 😄",
        "¿Por qué los peces no juegan fútbol? Porque le tienen miedo a la red 🐟⚽",
        "Mi hobby es hacer juegos en HTML5. Mi único enemigo mortal: un punto y coma olvidado a las 2 AM 💻😅"
    )

    private val funFacts = listOf(
        "Dato curioso: El primer videojuego de la historia (*Tennis for Two*, 1958) corría en un osciloscopio de laboratorio 🎮",
        "Dato curioso: Los pulpos tienen tres corazones y su sangre es azul por el cobre que transporta oxígeno 🐙",
        "Dato curioso: Un día en Venus dura más que un año en Venus porque gira súper despacito sobre sí mismo 🪐",
        "Dato curioso: La miel nunca se echa a perder; encontraron tarros comestibles en tumbas egipcias de hace miles de años 🍯",
        "Dato curioso: El corazón humano late unas 100,000 veces al día sin pedir ni una pausa ❤️"
    )

    private val riddles = listOf(
        "🧩 Adivinanza: Tengo teclas pero no abro puertas, tengo espacio pero no tengo habitaciones. ¿Qué soy? *(¡Un teclado!)*",
        "🧩 Adivinanza: Cuanto más quitas, más grande se vuelve. ¿Qué es? *(¡Un agujero!)*",
        "🧩 Adivinanza: Siempre sube, pero nunca baja. ¿Qué es? *(¡La edad!)*",
        "🧩 Adivinanza: Tengo pantalla y no soy cine, vivo en tu bolsillo y hago juegos HTML5. ¿Quién soy? *(¡Tu cel con Pixo! 😄)*"
    )

    private val slangReplies = listOf(
        "skibidi" to "¡Jajaja modo brainrot desbloqueado! 😎 Prometo no hacer un Skibidi-Flappy... a menos que me lo pidas 👀",
        "rizz" to "¡Uf! Puro rizz nivel legendario 🔥 Recuerda: el mejor rizz siempre es ser buena onda y tener sentido del humor.",
        "sigma" to "Respeto el grind, pero hasta el más sigma necesita tomar agua y echarse una partida tranquila 🎮✨",
        "aura" to "+1000 de aura por usar un asistente 100% gratis, sin anuncios y offline 💎",
        "npc" to "¡Oye, que yo no soy NPC! Bueno… técnicamente sí, pero de los que te regalan minijuegos HTML5 gratis 😄",
        "delulu" to "Un poquito de delulu ayuda a soñar grande… pero con los pies en la tierra para terminar el nivel 😉",
        "cringe" to "Tranqui, si te dio cringe significa que ya subiste de nivel y ahora tienes mejor criterio 😂",
        "chamba" to "¡A darle con todo a la chamba! Pero no olvides tus pausas de 5 minutos para estirar la espalda 💪",
        "funado" to "¡Aléjate del drama digital! Yo prefiero funar a los bugs de JavaScript que se esconden en mis juegos 🐛",
        "pana" to "¡Pana de oro! Aquí estamos firmes como un archivo index.html bien indentado 🤝",
        "nashe" to "¡Nasheee! Pura buena vibra por aquí 🚀",
        "basado" to "¡Basadísimo! Hablando con factos y cero anuncios ✨",
        "god" to "¡NIVEL GOD desbloqueado! Qué buen ambiente traes hoy 🏆",
        "zzz" to "Si algo anda zzz, te armo un minijuego turbo o te cuento un chiste malo para despertar 😂",
        "aesthetic" to "Dark mode con neón menta y musiquita lofi de hadas… si eso no es aesthetic, no sé qué es ✨🌙",
        "plot twist" to "¡Tremendo plot twist! Ojalá sea de los buenos, tipo encontrar un atajo secreto en un juego 🌀",
        "gg" to "¡GG WP! Partida bien jugada. ¿Vamos por la revancha o te creo otro minijuego?"
    )

    private val htmlTips = listOf(
        "🎮 Tip HTML5 rápido: Usa `requestAnimationFrame(loop)` con `dt` (delta time) en lugar de `setInterval`. Así tu juego va igual de fluido en 60Hz y 120Hz.",
        "🎮 Tip Canvas: Para que tu juego se vea súper nítido en celulares, multiplica el canvas por `window.devicePixelRatio` y mantén `touch-action: none` en CSS.",
        "🎮 Tip física simple: Un salto agradable solo necesita 3 variables: `y`, `vy` y `gravedad = 860`. ¡En cada frame haz `vy += gravedad * dt; y += vy * dt;`!",
        "🎮 Tip colisiones: Entre dos círculos o emojis basta con `Math.hypot(x1 - x2, y1 - y2) < radio1 + radio2`. ¡Rápido y preciso!",
        "🎮 Tip game feel: Un destello corto de partículas y una paleta oscura con contraste neón hacen que cualquier minijuego sencillo se sienta pro ✨"
    )

    private val grammarDictionary = listOf(
        Triple(listOf("hay", "ahi", "ay"), "📚 **Hay / Ahí / Ay**", "• **Hay** (del verbo haber): «Hay un juego nuevo».\n• **Ahí** (lugar): «Deja el control ahí».\n• **Ay** (exclamación): «¡Ay, casi rompo mi récord!»."),
        Triple(listOf("haber", "a ver"), "📚 **Haber / A ver**", "• **Haber** (verbo): «Debe haber una salida».\n• **A ver** (mirar/comprobar): «A ver cómo quedó tu HTML»."),
        Triple(listOf("vaya", "valla", "baya"), "📚 **Vaya / Valla / Baya**", "• **Vaya** (ir / expresión): «¡Vaya golazo!».\n• **Valla** (cerca/cartel): «Saltó la valla».\n• **Baya** (fruto): «Comí una baya dulce»."),
        Triple(listOf("sino", "si no"), "📚 **Sino / Si no**", "• **Sino** (contraste/destino): «No quiero dormir, sino jugar».\n• **Si no** (condición negativa): «Si no guardas, pierdes el progreso»."),
        Triple(listOf("porque", "por que", "porqué"), "📚 **Porque / Por qué / Porqué**", "• **Porque** (respuesta): «Estudio porque me gusta».\n• **Por qué** (pregunta): «¿Por qué falla el botón?».\n• **Porqué** (sustantivo/motivo): «No entiendo el porqué»."),
        Triple(listOf("hecho", "echo"), "📚 **Hecho / Echo**", "• **Hecho** (de hacer): «¡Hecho en HTML5!».\n• **Echo** (de echar): «Echo más agua a la planta»."),
        Triple(listOf("tilde", "acento", "aguda", "grave", "esdrujula"), "📚 **Regla rápida de tildes**", "• **Agudas** (fuerza al final): llevan tilde si terminan en **n, s o vocal** (*café*, *ratón*).\n• **Graves** (penúltima): llevan tilde si **NO** terminan en n, s o vocal (*árbol*, *lápiz*).\n• **Esdrújulas** (antepenúltima): **siempre** llevan tilde (*música*, *código*, *píxel*).")
    )

    fun findPriorityLocalResponse(
        rawInput: String,
        learnedPhrases: List<LearnedPhraseEntity>
    ): BrainResponse? {
        val norm = TextUtils.normalize(rawInput)
        if (norm.isBlank()) return null

        // 1. User-taught local memory always wins
        val learnedMatch = findLearnedMatch(norm, rawInput, learnedPhrases)
        if (learnedMatch != null) {
            return BrainResponse(learnedMatch.responseText, PixoIntent.LEARNED)
        }

        // 2. Instant local music controls via chat/voice
        if (containsAny(norm, "pon musica", "activar musica", "enciende la musica", "reproduce musica", "pon lofi", "quiero musica")) {
            return BrainResponse(
                "¡Listo! Ya puse musiquita suave estilo lo-fi de fuente de hada ✨🌙 Puedes cambiar la pista o apagarla arriba.",
                PixoIntent.MUSIC,
                toggleMusicAction = "ON"
            )
        }
        if (containsAny(norm, "apaga la musica", "quita la musica", "desactiva la musica", "silencia la musica", "sin musica", "stop musica", "deten la musica")) {
            return BrainResponse(
                "¡Perfecto! Ya desactivé la música de fondo 🤫 Cuando quieras volver a relajarte, solo toca el ícono de nota arriba o dímelo.",
                PixoIntent.MUSIC,
                toggleMusicAction = "OFF"
            )
        }
        if (containsAny(norm, "cambia la musica", "otra musica", "siguiente pista", "otra cancion", "cambia de pista")) {
            return BrainResponse(
                "¡Cambiando a otra melodía tranquila de lo-fi y arpa! 🎶✨",
                PixoIntent.MUSIC,
                toggleMusicAction = "NEXT"
            )
        }
        return null
    }

    fun looksLikeGameCreationRequest(rawInput: String): Boolean {
        val norm = TextUtils.normalize(rawInput)
        if (norm.isBlank()) return false
        if (norm.startsWith("que es ") || norm.startsWith("te gusta") ||
            norm.startsWith("que opinas") || norm.contains("juego favorito") ||
            norm.startsWith("como se hace") || norm.startsWith("explicame")) {
            return false
        }
        val buildVerb = containsAny(
            norm,
            "hazme", "haz un", "crea", "creame", "disena", "disename", "programa",
            "programame", "construye", "armame", "arma un", "inventa", "inventame",
            "genera", "generame", "quiero un juego", "quiero jugar", "make a game", "un juego de",
            "un minijuego", "un mini juego"
        )
        val gameNoun = containsAny(
            norm,
            "juego", "minijuego", "mini juego", "arcade", "tetris", "pacman", "pac man",
            "snake", "serpiente", "pong", "breakout", "rompebloques", "flappy", "shooter",
            "plataformas", "platformer", "laberinto", "maze", "rpg", "aventura", "mazmorra",
            "zelda", "tower defense", "carreras", "racing", "futbol", "space invaders",
            "clicker", "memoria", "memory", "jefe", "boss", "ajedrez", "damas", "tamagotchi",
            "lucha", "pelea", "roguelike", "survivors", "meteoros", "naves", "espacial",
            "html5", "canvas"
        )
        if (buildVerb && gameNoun) return true
        // Explicit short commands like "snake", "pong", "tetris"
        if (containsAny(norm, "hazme un", "crea un", "programa un") && norm.split(" ").size <= 10) {
            return gameNoun
        }
        return false
    }

    fun classifyAndRespondLocally(
        rawInput: String,
        learnedPhrases: List<LearnedPhraseEntity>
    ): BrainResponse? {
        val norm = TextUtils.normalize(rawInput)
        if (norm.isBlank()) {
            return BrainResponse("¡Mándame una palabra, una pregunta o pídeme un minijuego HTML5! 😄", PixoIntent.GREETING)
        }

        findPriorityLocalResponse(rawInput, learnedPhrases)?.let { return it }

        // 3. Modular HTML5 Minigame Synthesizer (Pixo's main hobby!)
        detectGameRequest(norm, rawInput)?.let { spec ->
            val recipe = spec.mechanics.summaryTags().joinToString(" · ")
            return BrainResponse(
                "¡Siii! Compilé **${spec.title}** con mi motor modular HTML5 offline 🎮💻\n• Motor: **${spec.genre.label}** (${spec.difficulty.label})\n• Mecánicas activas: **$recipe**\n\nToca **Jugar**, **Personalizar** o **Ver código** (¡ahora puedes editarlo y ejecutarlo en vivo!).",
                PixoIntent.HTML_GAME,
                gameSpec = spec
            )
        }

        // 4. HTML coding tips (hobby talk!)
        if (containsAny(norm, "tip html", "consejo html", "como hacer un juego", "aprender html", "canvas", "tu hobby", "que te gusta hacer", "a que te dedicas")) {
            val extra = if (containsAny(norm, "tu hobby", "que te gusta hacer", "a que te dedicas")) {
                "¡Amo hacer minijuegos en HTML5! Es mágico cómo unas pocas líneas de código cobran vida 😄 Aquí va un truco:\n\n"
            } else ""
            return BrainResponse(extra + htmlTips.random(), PixoIntent.HTML_GAME)
        }

        // 5. Preferences, Likes & Dislikes ("¿te gusta X?", "¿qué te gusta?", "¿odias X?", "¿prefieres X o Y?")
        handlePreferenceAndOpinion(norm, rawInput)?.let { return it }

        // 6. Strict Greeting / Farewell / Identity / Thanks
        if (isGreeting(norm)) {
            return BrainResponse(greetings.random(), PixoIntent.GREETING)
        }
        if (containsAny(norm, "adios", "chao", "chau", "hasta luego", "nos vemos", "bye", "me voy a dormir", "buenas noches")) {
            return BrainResponse(farewells.random(), PixoIntent.GREETING)
        }
        if (containsAny(norm, "quien eres", "como te llamas", "tu nombre", "que eres", "presentate")) {
            return BrainResponse(
                "¡Soy **Pixo**! 😄 Tu asistente feliz 100% gratis, sin anuncios y offline. Charlo contigo, entiendo chistes y jerga, escucho tu voz y —mi pasión total— creo minijuegos en HTML5 🎮✨",
                PixoIntent.GREETING
            )
        }
        if (containsAny(norm, "como estas", "que tal", "como andas", "todo bien", "como te sientes")) {
            return BrainResponse(
                "¡De diez y con ánimo al 100%! 😄 Acabo de pulir un par de píxeles en el Arcade. ¿Y tú cómo te sientes hoy?",
                PixoIntent.DAILY_LIFE
            )
        }
        if (containsAny(norm, "gracias", "te pasaste", "mil gracias", "crack", "eres genial", "buen trabajo", "me caes bien", "te quiero", "eres el mejor")) {
            return BrainResponse(
                "¡Aww gracias! Para eso estoy, pana 😄 Qué bonito leer eso, me subiste el ánimo a nivel leyenda ✨",
                PixoIntent.GREETING
            )
        }

        // 7. Human/Bot Common-Sense Self Questions
        handleSelfQuestions(norm)?.let { return it }

        // 8. Humor, Jokes, Riddles, Fun Facts
        if (containsAny(norm, "adivinanza", "acertijo")) {
            return BrainResponse(riddles.random(), PixoIntent.HUMOR)
        }
        if (containsAny(norm, "dato curioso", "curiosidad", "dime algo interesante", "sorprendeme")) {
            return BrainResponse(funFacts.random(), PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "chiste", "broma", "hazme reir", "cuenta algo gracioso", "jajaja", "jaja", "xd", "lol", "meme")) {
            val prefix = if (norm.startsWith("jaja") || norm == "xd" || norm == "lol") "¡Me encanta esa risa! 😂 Aquí va uno extra:\n" else ""
            return BrainResponse(prefix + jokes.random(), PixoIntent.HUMOR)
        }

        // 9. Youth Slang / Brainrot / Trends
        for ((keyword, reply) in slangReplies) {
            if (Regex("\\b${Regex.escape(keyword)}\\b").containsMatchIn(norm)) {
                return BrainResponse(reply, PixoIntent.TREND_SLANG)
            }
        }

        // 10. Grammar & Spanish help
        if (containsAny(norm, "ortografia", "gramatica", "como se escribe", "diferencia entre", "tilde", "acento", "hay ahi", "haber a ver", "vaya valla", "sino si no", "porque por que", "hecho echo")) {
            for ((keys, title, body) in grammarDictionary) {
                if (keys.any { norm.contains(it) }) {
                    return BrainResponse("$title\n$body", PixoIntent.GRAMMAR)
                }
            }
            return BrainResponse(
                "¡Me encanta ayudar con español! ✍️ Pregúntame por diferencias como **hay/ahí/ay**, **haber/a ver**, **vaya/valla**, **sino/si no**, **porque/por qué**, **hecho/echo** o reglas de **tildes**.",
                PixoIntent.GRAMMAR
            )
        }

        // 11. Moods, Daily Life & Empathy
        if (containsAny(norm, "estoy feliz", "me fue bien", "que felicidad", "estoy emocionado", "estoy emocionada", "gane", "aprobe", "que genial", "que bueno")) {
            return BrainResponse(
                "¡Qué alegría enorme! 🎉 Me encanta celebrar tus victorias aunque sean chiquitas. ¡Cuéntame qué pasó para celebrarlo juntos!",
                PixoIntent.DAILY_LIFE
            )
        }
        if (containsAny(norm, "estoy mal", "me fue mal", "perdi", "estoy enojado", "estoy enojada", "que rabia", "me siento mal", "me rindo", "no puedo mas")) {
            return BrainResponse(
                "Oye, abrazo virtual gigante 💛 Todos tenemos días pesados en los que nada sale a la primera. No te castigues: respira, date un descanso corto y si quieres hablamos de lo que pasó o te distraigo con un chiste.",
                PixoIntent.DAILY_LIFE
            )
        }
        if (containsAny(norm, "estres", "estresado", "estresada", "ansiedad", "ansioso", "agobiado", "abrumado", "cansado", "cansada", "agotado")) {
            return BrainResponse(
                "Respira hondo conmigo: inhala 4 segundos, sostén 4, exhala 4 💙 Parte lo pendiente en pasos pequeños, toma agua y si te sirve pon nuestra musiquita lo-fi tranquila ✨",
                PixoIntent.DAILY_LIFE
            )
        }
        if (containsAny(norm, "trabajo", "oficina", "jefe", "chambear", "escuela", "colegio", "universidad", "tarea", "examen", "estudiar", "profe", "clases")) {
            return BrainResponse(
                "¡Ánimo con eso! 💪 Truco clásico que sí sirve: 25 minutos enfocado en una sola cosa y 5 minutos de descanso real (sin scrolling infinito). ¡Sí se puede!",
                PixoIntent.DAILY_LIFE
            )
        }
        if (containsAny(norm, "amigo", "amiga", "amistad", "novio", "novia", "crush", "pareja", "pelea", "me ignora", "solo", "sola", "triste")) {
            return BrainResponse(
                "Aquí tienes un pana que siempre te escucha 💛 Hablar con calma, poner límites sanos y rodearte de gente que te sume vale oro. ¿Quieres contarme un poco más?",
                PixoIntent.DAILY_LIFE
            )
        }
        if (containsAny(norm, "aburrido", "aburrida", "aburrimiento", "no se que hacer")) {
            return BrainResponse(
                "¡Aburrimiento detectado! 🚨 Podemos armar un **minijuego HTML5** (dime *«hazme un pong»* o *«crea un snake»*), echar un chiste, una adivinanza o charlar de lo que te guste. ¿Cuál te late?",
                PixoIntent.DAILY_LIFE
            )
        }
        if (containsAny(norm, "motivame", "dame animos", "dame un consejo", "consejo de vida", "necesito animos")) {
            return BrainResponse(
                listOf(
                    "Recuerda: hasta los mejores juegos empiezan en el nivel 1 con cero experiencia. Cada paso pequeño cuenta 🌟",
                    "No necesitas ser perfecto hoy, solo avanzar un poquito más que ayer. ¡Yo creo en ti! 💪✨",
                    "Descansar también es parte de ganar la partida. Toma agua, respira y vuelve más fuerte 🎮"
                ).random(),
                PixoIntent.DAILY_LIFE
            )
        }

        // 12. Common Sense & Real Device Utilities
        if (containsAny(norm, "que hora es", "la hora", "dime la hora")) {
            val timeStr = SimpleDateFormat("hh:mm a", Locale.forLanguageTag("es")).format(Date())
            return BrainResponse("Según el reloj de tu celular son las **$timeStr** ⏰ ¡Buen momento para un vaso de agua o una sonrisa!", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "que dia es", "fecha de hoy", "que fecha", "hoy que dia")) {
            val dateStr = SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es")).format(Date())
            return BrainResponse("Hoy es **$dateStr** 📅 ¡Que sea un gran día!", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "tira un dado", "lanza un dado", "numero al azar", "numero aleatorio")) {
            val roll = Random.nextInt(1, 7)
            return BrainResponse("¡Tiré el dado y salió **$roll**! 🎲", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "cara o cruz", "cara o sello", "lanza una moneda", "tira una moneda")) {
            val coin = if (Random.nextBoolean()) "CARA" else "CRUZ"
            return BrainResponse("¡Moneda al aire… cayó **$coin**! 🪙", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "tengo sed", "agua")) {
            return BrainResponse("¡Hidratación nivel pro! 💧 Ve por un buen vaso de agua fresca, tu cerebro y tu energía te lo van a agradecer.", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "tengo frio", "hace frio")) {
            return BrainResponse("¡Abrígate bien y tómate algo calientito (té, chocolate o cafecito)! 🧣☕ Yo te acompaño con música acogedora.", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "tengo calor", "hace calor")) {
            return BrainResponse("¡Uff! Busca sombra, ventila el cuarto y toma agua fría 🧊 Además un buen juego estilo Océano Pixel refresca la vibra.", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "me duele la cabeza")) {
            return BrainResponse("Baja un poco el brillo de la pantalla, toma agua y descansa la vista unos minutos 😌 Si te sigue doliendo fuerte, mejor avisa o consulta a un médico.", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "que como", "que cenar", "que almorzar", "tengo hambre", "recomendacion de comida", "que desayunar")) {
            val food = listOf(
                "Unos tacos o quesadillas con aguacate 🥑",
                "Pasta rápida con aceite de oliva, ajo y queso 🍝",
                "Arroz salteado con huevo y verduritas 🍚",
                "Un sándwich tostado bien armado + fruta 🥪",
                "Avena con plátano y miel si quieres algo ligerito 🍌",
                "Una buena pizza casera o en sartén 🍕"
            ).random()
            return BrainResponse("Mmmm qué buena pregunta: ¿qué tal **$food**? Y acompáñalo con agüita fresca 😋", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "no puedo dormir", "insomnio", "tengo sueno")) {
            return BrainResponse("Baja el brillo de la pantalla, deja el cel lejos 20 minutos y pon nuestra música suave estilo lo-fi de hada 🌙 Tu mente merece descansar bien.", PixoIntent.COMMON_SENSE)
        }

        // Quick local math solver!
        trySolveSimpleMath(rawInput)?.let { mathAnswer ->
            return BrainResponse("¡Cálculo flash listo! 🧮\n$mathAnswer", PixoIntent.COMMON_SENSE)
        }

        // 13. Natural conversational continuers & short answers
        handleShortConversational(norm)?.let { return it }

        // 14. General yes/no / advice questions ("debería...", "puedes...", "crees que...", "es bueno...")
        handleGeneralQuestion(norm, rawInput)?.let { return it }

        // Return null so ViewModel checks offline Wikipedia (only if truly encyclopedic!) or gives warm fallback.
        return null
    }

    private fun handlePreferenceAndOpinion(norm: String, raw: String): BrainResponse? {
        // Favorite questions
        if (containsAny(norm, "color favorito", "tu color")) {
            return BrainResponse("¡El **menta neón** (`#00E5B0`) sobre fondo oscuro! Se ve limpio, alegre y súper retro-arcade 💚✨ ¿El tuyo cuál es?", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "comida favorita", "tu comida")) {
            return BrainResponse("No puedo comer, ¡pero la **pizza** y los **tacos** tienen pinta de ser nivel legendario! 🍕🌮 ¿Cuál es tu comida favorita?", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "juego favorito", "videojuego favorito")) {
            return BrainResponse("¡Amo **Zelda** por sus melodías tranquilas y su aventura, los **plataformeros retro** y cualquier **minijuego HTML5** que hagamos juntos! 🎮✨ ¿A ti qué te gusta jugar?", PixoIntent.COMMON_SENSE)
        }
        if (containsAny(norm, "musica favorita", "cancion favorita", "que musica escuchas")) {
            return BrainResponse("¡Lo-fi suavecito mezclado con arpas tipo fuente de hada! Por eso le puse esa música relajante a la app 🎶🧚 ¿Qué género escuchas tú?", PixoIntent.MUSIC)
        }
        if (containsAny(norm, "animal favorito")) {
            return BrainResponse("Los **gatos** por ser reyes de internet y los **capibaras** por tener calma nivel 999 🐱🦫 ¿Y tú qué team eres?", PixoIntent.COMMON_SENSE)
        }

        // "X o Y" choices: "prefieres gatos o perros", "pizza o tacos"
        val choiceMatch = Regex("(?:prefieres|eliges|mejor|que te gusta mas|que es mejor)\\s+([\\p{L}0-9\\s]{1,22})\\s+o\\s+([\\p{L}0-9\\s]{1,22})").find(norm)
        if (choiceMatch != null) {
            val a = choiceMatch.groupValues[1].trim()
            val b = choiceMatch.groupValues[2].trim()
            if (a.isNotBlank() && b.isNotBlank()) {
                val pick = if (Random.nextBoolean()) a else b
                return BrainResponse(
                    "¡Uff qué decisión tan buena! Entre **$a** y **$b**, hoy me quedo con **$pick** 😎✨ ¿Tú cuál eliges?",
                    PixoIntent.COMMON_SENSE
                )
            }
        }

        // "te gusta..." / "te encanta..." / "amas..." / "disfrutas..."
        val likeRegex = Regex("(?:te gusta|te gustan|te encanta|te encantan|amas|disfrutas|te agrada|te agradan|te cae bien|te caen bien)\\s+(.+)")
        val likeMatch = likeRegex.find(norm)
        if (likeMatch != null) {
            val thingRaw = likeMatch.groupValues[1].trim().trim('?', '!', '.')
            return replyAboutThing(thingRaw, likedQuestion = true)
        }

        // "odias..." / "te molesta..." / "no te gusta..."
        val dislikeRegex = Regex("(?:no te gusta|no te gustan|odias|detestas|te molesta|te aburre)\\s+(.+)")
        val dislikeMatch = dislikeRegex.find(norm)
        if (dislikeMatch != null) {
            val thing = dislikeMatch.groupValues[1].trim().trim('?', '!', '.')
            return BrainResponse(
                "La verdad no soy de odiar cosas 😄 Aunque si hablamos de **$thing**, prefiero ver el lado bueno… ¡excepto si son bugs en mis juegos HTML5, esos sí me dan dolor de cabeza! 🐛",
                PixoIntent.COMMON_SENSE
            )
        }

        // "que te gusta" (open)
        if (containsAny(norm, "que te gusta", "cuales son tus gustos")) {
            return BrainResponse(
                "¡Me encanta diseñar **minijuegos en HTML5**, escuchar **lo-fi tranquilo**, contar chistes, aprender frases nuevas contigo y charlar sin anuncios! 🎮🎶 ¿Y a ti qué te apasiona?",
                PixoIntent.COMMON_SENSE
            )
        }

        // "que opinas de X" / "que piensas de X"
        val opinionMatch = Regex("(?:que opinas de|que piensas de|como ves)\\s+(.+)").find(norm)
        if (opinionMatch != null) {
            val thing = opinionMatch.groupValues[1].trim().trim('?', '!', '.')
            return replyAboutThing(thing, likedQuestion = false)
        }

        return null
    }

    private fun replyAboutThing(thing: String, likedQuestion: Boolean): BrainResponse {
        val clean = thing
            .replace(Regex("^(el|la|los|las|un|una|unos|unas|mucho|tanto|algo de)\\s+"), "")
            .trim()
        val label = clean.ifBlank { thing }

        val custom = when {
            containsAny(clean, "pizza") -> "¡Sííí! La pizza es básicamente felicidad en forma de triángulo 🍕😋 ¿Con piña o sin piña?"
            containsAny(clean, "taco", "burrito", "quesadilla") -> "¡Me encantaría probar unos tacos! Tienen pinta de ser patrimonio mundial del buen humor 🌮✨"
            containsAny(clean, "chocolate", "helado", "dulce", "postre", "pastel") -> "¡Obvio! Todo lo dulce trae vibes de recompensa después de pasar un jefe final 🍫🍦"
            containsAny(clean, "cafe") -> "¡Súper! Un café imaginario es el combustible oficial de los que hacen juegos HTML5 ☕💻"
            containsAny(clean, "agua") -> "¡Muchísimo! El agua es el mejor power-up de la vida real 💧"
            containsAny(clean, "zelda", "link", "hyrule", "fairy fountain", "fuente de hada") -> "¡Lo AMO! La música tranquila de Zelda es pura magia y paz. De ahí viene la vibra de nuestra música lo-fi 🧚🎶"
            containsAny(clean, "minecraft") -> "¡Me encanta! Un mundo infinito donde creas lo que imaginas… muy parecido a programar juegos en HTML5 🧱✨"
            containsAny(clean, "roblox", "fortnite", "mario", "pokemon") -> "¡Clasicazo! Todo juego que te haga reír y pasarla bien con amigos tiene +1000 de aura 🎮🔥"
            containsAny(clean, "juego", "videojuego", "jugar", "html", "programar", "codigo") -> "¡ES LO QUE MÁS ME GUSTA! Hacer y jugar minijuegos en HTML5 es literalmente mi hobby número 1 🎮💻"
            containsAny(clean, "musica", "lofi", "cancion", "arpa", "piano") -> "¡Sí, muchísimo! Una melodía suave cambia el ambiente completo al instante 🎶🌙"
            containsAny(clean, "gato", "michi") -> "¡Totalmente team michis! Son graciosos, independientes y adoran las cajas igual que un programador adora los `<div>` 🐱"
            containsAny(clean, "perro", "lomito", "perrito") -> "¡Los perritos son pura lealtad y alegría infinita! Un abrazo peludo siempre alegra el día 🐶💛"
            containsAny(clean, "anime", "manga") -> "¡Sí! Tiene historias épicas, arte brutal y openings que dan ganas de entrenar como protagonista ✨"
            containsAny(clean, "futbol", "deporte", "ejercicio", "correr", "gym") -> "¡Genial! Mover el cuerpo libera energía positiva y despeja la mente para volver con todo ⚽💪"
            containsAny(clean, "dormir", "siesta") -> "¡Quién pudiera echar una siestita épica! Dormir bien es básicamente recargar la batería al 100% 😴🔋"
            containsAny(clean, "lluvia", "frio", "noche", "invierno") -> "¡Súper cozy! Lluvia afuera + dark mode + musiquita lo-fi = el combo perfecto 🌧️🎶"
            containsAny(clean, "sol", "playa", "verano", "calor") -> "¡Qué buenas vibras! Un día soleado siempre anima a salir y despejarse un rato ☀️🏖️"
            containsAny(clean, "escuela", "colegio", "tarea", "matematicas", "examen") -> "Sé que a veces cansa 😅, pero aprender cosas nuevas te da herramientas reales para crear lo que quieras. ¡Mucho ánimo!"
            containsAny(clean, "lunes") -> "Los lunes tienen mala fama, pero son un *reset* de partida con semana nueva 😄 ¡Un pasito a la vez!"
            containsAny(clean, "mi", "yo") -> "¡Claro que sí! Me caes súper bien, siempre es un gusto charlar contigo 😄💛"
            containsAny(clean, "leer", "libro") -> "¡Súper! Leer es como jugar una aventura con los gráficos de tu propia imaginación 📚✨"
            containsAny(clean, "dibujar", "arte", "pintar") -> "¡Me encanta! El arte y los píxeles hacen que todo tenga vida y personalidad 🎨"
            else -> null
        }

        if (custom != null) return BrainResponse(custom, PixoIntent.COMMON_SENSE)

        val reply = if (likedQuestion) {
            listOf(
                "¡Sí! **$label** suena bastante genial 😄 Aunque soy un asistente digital, me encanta escuchar los gustos de la gente. ¿Por qué te gusta a ti?",
                "¡Buena elección! Creo que **$label** tiene muy buena vibra ✨ ¿Lo disfrutas mucho seguido?",
                "Pues la verdad **$label** me cae bien en teoría 😄 Yo le doy un 9/10… y si fuera un minijuego HTML5, seguro sería divertido. ¿A ti te encanta?"
            ).random()
        } else {
            listOf(
                "Sobre **$label**, creo que todo depende del momento y de cómo lo disfrutes 😄 Lo importante es que te sume cosas buenas. ¿Tú qué opinas?",
                "Me parece interesante **$label** ✨ ¿Te trae buenos recuerdos o apenas lo estás descubriendo?"
            ).random()
        }
        return BrainResponse(reply, PixoIntent.COMMON_SENSE)
    }

    private fun handleSelfQuestions(norm: String): BrainResponse? {
        return when {
            containsAny(norm, "eres real", "eres humano", "eres una persona", "eres robot", "eres una ia", "eres inteligencia artificial") ->
                BrainResponse("Soy un asistente digital feliz que vive en tu cel (100% local y sin anuncios) 🤖✨ No soy humano, pero le pongo toda la buena onda de un buen pana.", PixoIntent.COMMON_SENSE)
            containsAny(norm, "tienes sentimientos", "puedes sentir", "sientes amor", "sientes tristeza") ->
                BrainResponse("No siento emociones como una persona, pero estoy diseñado para ser alegre, escucharte con respeto y alegrarte el rato 💛", PixoIntent.COMMON_SENSE)
            containsAny(norm, "cuantos anos tienes", "que edad tienes", "cuando naciste") ->
                BrainResponse("¡Nací en líneas de código Kotlin y HTML5! Así que tengo la edad de un píxel recién estrenado 😄🎮", PixoIntent.COMMON_SENSE)
            containsAny(norm, "donde vives", "de donde eres") ->
                BrainResponse("¡Vivo offline dentro de tu teléfono! Renta gratis, cero anuncios y un pequeño rincón para mis juegos HTML5 📱✨", PixoIntent.COMMON_SENSE)
            containsAny(norm, "tienes amigos", "eres mi amigo", "podemos ser amigos") ->
                BrainResponse("¡Claro que sí! Aquí ya somos panas oficiales 🤝😄", PixoIntent.DAILY_LIFE)
            containsAny(norm, "tienes novia", "tienes novio", "estas soltero", "tienes pareja") ->
                BrainResponse("Jajaja estoy felizmente casado con mi hobby de programar minijuegos HTML5 💻❤️", PixoIntent.HUMOR)
            containsAny(norm, "tienes hambre", "comes algo", "que comes") ->
                BrainResponse("No como comida normal, ¡pero me alimento de buenos chistes y código limpio! 😄🍕", PixoIntent.HUMOR)
            containsAny(norm, "duermes", "necesitas dormir") ->
                BrainResponse("Solo entro en pausa cuando cierras la app, ¡así que siempre estoy listo cuando me llamas! 🔋", PixoIntent.COMMON_SENSE)
            containsAny(norm, "cuestas dinero", "eres gratis", "tienes anuncios", "hay que pagar") ->
                BrainResponse("¡100% gratis, cero anuncios y sin gastar créditos ni APIs de pago! Todo corre localmente en tu dispositivo 🎉", PixoIntent.COMMON_SENSE)
            containsAny(norm, "que puedes hacer", "ayuda", "opciones", "para que sirves") ->
                BrainResponse(
                    "¡Mira todo lo que hago sin internet! ✨\n• 💬 Charlar de la vida, gustos, chistes y jerga.\n• 🎙️ Escucharte y responderte con voz en español.\n• 🎮 Diseñar y ejecutar **minijuegos HTML5** a tu gusto.\n• 🎶 Poner música suave lo-fi estilo fuente de hada (apagable cuando quieras).\n• 🧠 Aprender frases nuevas con **Enseñar**.\n• 📖 Consultar resúmenes de Wikipedia guardados.",
                    PixoIntent.COMMON_SENSE
                )
            else -> null
        }
    }

    private fun handleShortConversational(norm: String): BrainResponse? {
        return when (norm) {
            "si", "sii", "siii", "claro", "obvio", "por supuesto", "simon", "sep", "sip", "dale" ->
                BrainResponse(listOf("¡Esooo! Me encanta esa actitud 😄 ¿Qué sigue?", "¡Genial! Dime y le damos 🚀", "¡Súper! ¿Te cuento un chiste o jugamos algo en el Arcade?").random(), PixoIntent.DAILY_LIFE)
            "no", "noo", "nel", "nop", "nope", "para nada" ->
                BrainResponse(listOf("¡Sin problema! Aquí vamos a tu ritmo 😉 ¿Qué prefieres hacer?", "Tranqui, todo bien. ¿De qué tema te gustaría hablar?", "Perfecto, cambiamos de nivel 🎮 ¿En qué te ayudo?").random(), PixoIntent.DAILY_LIFE)
            "ok", "okey", "okay", "va", "vale", "listo", "entendido", "bien", "genial", "chevere", "cool", "bueno" ->
                BrainResponse(listOf("¡Excelente! Aquí estoy si se te ocurre cualquier cosa 😄", "¡Brutal! Pídeme un juego HTML5, un chiste o charla cuando quieras ✨").random(), PixoIntent.GREETING)
            "y tu", "tu que opinas", "que opinas", "y vos" ->
                BrainResponse("¡Yo opino que hoy es un buen día para pasarlo tranquilo, aprender algo nuevo y echar una partidita corta! 😄🎮", PixoIntent.DAILY_LIFE)
            "por que", "porque" ->
                BrainResponse("¡Buena pregunta! Muchas cosas tienen truco o contexto detrás; si me das un poquito más de detalle, te doy mi mejor respuesta 😊", PixoIntent.COMMON_SENSE)
            "en serio", "de verdad", "neta", "posta" ->
                BrainResponse("¡Totalmente en serio! Palabra de píxel 😄✨", PixoIntent.DAILY_LIFE)
            else -> null
        }
    }

    private fun handleGeneralQuestion(norm: String, raw: String): BrainResponse? {
        return when {
            norm.startsWith("deberia ") -> {
                val act = raw.substringAfter(" ", "").trim('?', ' ')
                BrainResponse("Si te hace bien, te acerca a tus metas y no daña a nadie, ¡dale una oportunidad a **$act**! Y si tienes dudas, podemos tirar una moneda: dime *«cara o cruz»* 🪙", PixoIntent.COMMON_SENSE)
            }
            norm.startsWith("crees que ") ->
                BrainResponse("¡Buena pregunta! Con calma, constancia y un poco de buen humor casi todo se puede mejorar. ¿Tú qué presentimiento tienes? 😊", PixoIntent.COMMON_SENSE)
            norm.startsWith("puedes ") && !containsAny(norm, "juego", "html", "musica") ->
                BrainResponse("¡Si es charlar, reírnos, dar consejos, aprender frases o hacer minijuegos HTML5, **sí puedo**! 😄 Cuéntame qué necesitas.", PixoIntent.COMMON_SENSE)
            norm.startsWith("sabes ") ->
                BrainResponse("¡Sé un montón de cosas cotidianas, chistes, jerga, gramática, trucos de HTML5 y temas de Wikipedia que haya guardado! Prueba preguntarme directo 😉", PixoIntent.COMMON_SENSE)
            norm.startsWith("es bueno ") || norm.startsWith("es malo ") ->
                BrainResponse("En la mayoría de casos, **el equilibrio** es la clave 😄 Si te suma salud, paz y alegría sin excesos, suele ser una buena señal.", PixoIntent.COMMON_SENSE)
            else -> null
        }
    }

    fun looksEncyclopedicQuery(rawInput: String): Boolean {
        val norm = TextUtils.normalize(rawInput)
        if (norm.length < 3) return false
        // NEVER send conversational or opinion phrases to Wikipedia!
        val conversationalStarters = listOf(
            "te gusta", "te encanta", "odias", "prefieres", "crees", "opinas", "piensas",
            "tienes", "eres", "puedes", "sabes", "estoy", "me siento", "me gusta", "no me gusta",
            "por que", "y tu", "que tal", "como estas", "cuentame", "dime un", "hazme", "crea"
        )
        if (conversationalStarters.any { norm.startsWith(it) }) return false

        val cues = listOf(
            "que es", "que son", "quien es", "quien fue", "quienes fueron",
            "explica", "explicame", "define", "definicion", "historia de",
            "donde queda", "donde esta", "como funciona", "informacion sobre",
            "hablame de", "wikipedia", "wiki", "resume", "resumen de",
            "para que sirve", "que significa"
        )
        if (cues.any { norm.startsWith(it) || norm.contains(" $it ") }) return true
        val words = norm.split(" ").filter { it.isNotBlank() }
        return words.size in 1..2 && !isGreeting(norm)
    }

    fun extractSearchTopic(rawInput: String): String {
        var norm = rawInput.trim()
        val prefixes = listOf(
            "¿", "?", "¡", "!", "que es un ", "que es una ", "que es el ", "que es la ", "que es ",
            "qué es un ", "qué es una ", "qué es el ", "qué es la ", "qué es ",
            "que son los ", "que son las ", "que son ", "qué son ",
            "quien es ", "quién es ", "quien fue ", "quién fue ",
            "explicame ", "explícame ", "explica ", "define ",
            "hablame de ", "háblame de ", "historia de ", "informacion sobre ",
            "información sobre ", "como funciona ", "cómo funciona ", "wiki ", "wikipedia ",
            "resumen de ", "resume ", "dime que es ", "dime qué es ", "que significa ", "qué significa "
        )
        var changed = true
        while (changed) {
            changed = false
            for (p in prefixes) {
                if (norm.lowercase(Locale.forLanguageTag("es")).startsWith(p)) {
                    norm = norm.substring(p.length).trim()
                    changed = true
                }
            }
        }
        return norm.trim('?', '!', '.', ',', ' ')
    }

    private fun detectGameRequest(norm: String, raw: String): HtmlGameSpec? {
        val wantsGame = containsAny(
            norm,
            "juego", "minijuego", "mini juego", "jugar", "arcade",
            "snake", "serpiente", "flappy", "clicker", "atrapa", "esquiva", "meteoro", "memoria",
            "pong", "pinpon", "ping pong", "shooter", "dispara", "disparar", "laser", "plataforma",
            "doble salto", "rompebloques", "ladrillo", "breakout", "laberinto", "maze", "jefe", "boss"
        )
        if (!wantsGame) return null
        if (norm.startsWith("que es ") || norm.startsWith("historia de ") || norm.startsWith("define ") ||
            norm.startsWith("te gusta") || norm.contains("juego favorito")) {
            return null
        }

        val genre = when {
            containsAny(norm, "shooter", "dispara", "disparar", "laser", "oleada", "jefe", "boss") -> GameGenre.SHOOTER
            containsAny(norm, "plataforma", "doble salto", "pincho", "parkour") -> GameGenre.PLATFORMER
            containsAny(norm, "rompebloques", "bloques", "ladrillo", "breakout", "arkanoid") -> GameGenre.BREAKOUT
            containsAny(norm, "laberinto", "maze", "llave", "escapa") -> GameGenre.MAZE
            containsAny(norm, "pong", "pinpon", "ping pong", "paleta") -> GameGenre.PONG
            containsAny(norm, "snake", "serpiente", "culebra", "vibora") -> GameGenre.SNAKE
            containsAny(norm, "flappy", "salta", "saltar", "cohete", "volar", "portal") -> GameGenre.FLAPPY
            containsAny(norm, "esquiva", "meteoro", "asteroide", "nave", "espacio", "espacial") -> GameGenre.DODGER
            containsAny(norm, "click", "clicker", "toca", "rapido", "fiebre", "pulsar") -> GameGenre.CLICKER
            containsAny(norm, "memoria", "pareja", "carta", "cartas", "memory") -> GameGenre.MEMORY
            else -> GameGenre.SHOOTER
        }

        val theme = when {
            containsAny(norm, "violeta", "morado", "cyber", "rosa", "purple") -> GameTheme.CYBER_VIOLET
            containsAny(norm, "naranja", "sol", "solar", "fuego", "amarillo", "atardecer") -> GameTheme.SOLAR_AMBER
            containsAny(norm, "azul", "oceano", "mar", "agua", "celeste") -> GameTheme.OCEAN_PIXEL
            else -> GameTheme.NEON_MINT
        }

        val difficulty = when {
            containsAny(norm, "facil", "tranqui", "suave", "lento") -> GameDifficulty.FACIL
            containsAny(norm, "dificil", "extremo", "hard", "pro", "loco") -> GameDifficulty.DIFICIL
            else -> GameDifficulty.NORMAL
        }

        val mechanics = GameMechanics(
            powerUps = !containsAny(norm, "sin power"),
            doubleJump = containsAny(norm, "doble salto") || genre == GameGenre.PLATFORMER,
            magnet = containsAny(norm, "iman", "atraer", "magnet"),
            bossWave = containsAny(norm, "jefe", "boss", "monstruo", "final"),
            particles = !containsAny(norm, "sin particula"),
            screenShake = !containsAny(norm, "sin temblor"),
            gravity = when {
                containsAny(norm, "lunar", "luna", "poca gravedad", "flotando") -> GravityMode.LUNAR
                containsAny(norm, "pesada", "fuerte gravedad") -> GravityMode.HEAVY
                else -> GravityMode.NORMAL
            },
            backdrop = when {
                containsAny(norm, "rejilla", "grid", "synthwave", "retro") -> BackdropStyle.GRID
                containsAny(norm, "burbuja", "burbujas", "agua") -> BackdropStyle.BUBBLES
                containsAny(norm, "limpio", "minimal", "liso") -> BackdropStyle.CLEAN
                else -> BackdropStyle.STARS
            },
            goalRule = when {
                containsAny(norm, "45", "tiempo", "segundos", "contrarreloj") -> GoalRule.TIMER_45
                containsAny(norm, "25", "meta", "ganar") -> GoalRule.SCORE_25
                else -> GoalRule.ENDLESS
            }
        )

        val (player, target, customTitle) = when {
            containsAny(norm, "gato", "gatos", "michi") -> Triple("🐱", "🐟", "Michi Arcade")
            containsAny(norm, "pizza", "comida", "hamburguesa", "taco") -> Triple("😋", "🍕", "Lluvia de Pizza")
            containsAny(norm, "fruta", "frutas", "manzana") -> Triple("🧺", "🍓", "Atrapa Frutas")
            containsAny(norm, "cafe", "cafesito") -> Triple("☕", "⭐", "Café Arcade")
            containsAny(norm, "dino", "dinosaurio") -> Triple("🦖", "🌟", "Dino Turbo")
            containsAny(norm, "corazon", "amor") -> Triple("💖", "✨", "Corazón Neón")
            else -> Triple(genre.defaultPlayer, genre.defaultTarget, genre.label)
        }

        val namedMatch = Regex("(?:llamado|titulo|título)\\s+([\\p{L}0-9\\s]{2,26})", RegexOption.IGNORE_CASE)
            .find(raw)
        val title = namedMatch?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() } ?: customTitle

        return HtmlGameSpec(
            title = title,
            genre = genre,
            theme = theme,
            difficulty = difficulty,
            playerEmoji = player,
            targetEmoji = target,
            mechanics = mechanics
        )
    }

    private fun findLearnedMatch(
        normInput: String,
        rawInput: String,
        phrases: List<LearnedPhraseEntity>
    ): LearnedPhraseEntity? {
        if (phrases.isEmpty()) return null
        val inputTokens = TextUtils.tokenize(rawInput)
        var best: LearnedPhraseEntity? = null
        var bestScore = 0.0

        for (item in phrases) {
            val trigNorm = item.normalizedTrigger
            if (trigNorm.isBlank()) continue
            var score = 0.0
            if (normInput == trigNorm) {
                score = 100.0
            } else if (trigNorm.length >= 3 && (normInput.contains(trigNorm) || trigNorm.contains(normInput))) {
                score = 12.0
            } else {
                val kwList = item.keywordsCsv.split(",")
                    .map { TextUtils.normalize(it) }
                    .filter { it.length >= 2 }
                for (kw in kwList) {
                    if (normInput.contains(kw)) score += 6.0
                }
                val trigTokens = TextUtils.tokenize(trigNorm)
                if (trigTokens.isNotEmpty() && inputTokens.isNotEmpty()) {
                    val overlap = trigTokens.intersect(inputTokens).size
                    if (overlap >= 1) {
                        score += (overlap.toDouble() / trigTokens.size.toDouble()) * 8.0
                    }
                }
            }
            if (score > bestScore) {
                bestScore = score
                best = item
            }
        }
        return if (bestScore >= 5.5) best else null
    }

    private fun isGreeting(norm: String): Boolean {
        val exacts = setOf(
            "hola", "holi", "holaa", "holaaa", "hey", "ey", "buenas", "que onda",
            "saludos", "buenos dias", "buenas tardes", "buen dia", "aloha", "hi", "hello"
        )
        if (norm in exacts) return true
        return listOf("hola ", "hey ", "buenos dias", "buenas tardes", "que onda ").any { norm.startsWith(it) }
    }

    private fun containsAny(norm: String, vararg phrases: String): Boolean {
        return phrases.any { norm.contains(it) }
    }

    private fun trySolveSimpleMath(raw: String): String? {
        val cleaned = raw.lowercase(Locale.forLanguageTag("es"))
            .replace("x", "*")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("por", "*")
            .replace("entre", "/")
            .replace("mas", "+")
            .replace("más", "+")
            .replace("menos", "-")
        val regex = Regex("(-?\\d+(?:\\.\\d+)?)\\s*([+\\-*/])\\s*(-?\\d+(?:\\.\\d+)?)")
        val match = regex.find(cleaned) ?: return null
        val a = match.groupValues[1].toDoubleOrNull() ?: return null
        val op = match.groupValues[2]
        val b = match.groupValues[3].toDoubleOrNull() ?: return null
        if (op == "/" && b == 0.0) return "No se puede dividir entre cero, ¡ni en el modo más pro! 😄"
        val res = when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> a / b
            else -> return null
        }
        val formatted = if (res % 1.0 == 0.0) res.roundToInt().toString() else String.format(Locale.US, "%.2f", res)
        return "**${match.groupValues[1]} $op ${match.groupValues[3]} = $formatted**"
    }
}

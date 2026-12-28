package com.example.data.wiki

data class WikiTopicSpec(
    val title: String,
    val category: String
)

object EssentialWikiTopics {
    val topics: List<WikiTopicSpec> = listOf(
        // Tecnología & Juegos HTML
        WikiTopicSpec("HTML5", "Tecnología"),
        WikiTopicSpec("JavaScript", "Tecnología"),
        WikiTopicSpec("Videojuego", "Tecnología"),
        WikiTopicSpec("Programación", "Tecnología"),
        WikiTopicSpec("Internet", "Tecnología"),
        WikiTopicSpec("Algoritmo", "Tecnología"),
        WikiTopicSpec("Inteligencia artificial", "Tecnología"),
        WikiTopicSpec("Pixel", "Tecnología"),
        WikiTopicSpec("CSS", "Tecnología"),
        WikiTopicSpec("Android", "Tecnología"),

        // Ciencia & Espacio
        WikiTopicSpec("Sistema solar", "Ciencia"),
        WikiTopicSpec("Agujero negro", "Ciencia"),
        WikiTopicSpec("Gravedad", "Ciencia"),
        WikiTopicSpec("Fotosíntesis", "Ciencia"),
        WikiTopicSpec("ADN", "Ciencia"),
        WikiTopicSpec("Electricidad", "Ciencia"),
        WikiTopicSpec("Energía renovable", "Ciencia"),
        WikiTopicSpec("Agua", "Ciencia"),
        WikiTopicSpec("Átomo", "Ciencia"),
        WikiTopicSpec("Evolución biológica", "Ciencia"),
        WikiTopicSpec("Luna", "Ciencia"),
        WikiTopicSpec("Sol", "Ciencia"),
        WikiTopicSpec("Planeta Tierra", "Ciencia"),
        WikiTopicSpec("Marte (planeta)", "Ciencia"),

        // Cuerpo humano & Bienestar
        WikiTopicSpec("Cerebro humano", "Salud"),
        WikiTopicSpec("Sueño", "Salud"),
        WikiTopicSpec("Estrés", "Salud"),
        WikiTopicSpec("Respiración", "Salud"),
        WikiTopicSpec("Vitamina", "Salud"),
        WikiTopicSpec("Sistema inmunológico", "Salud"),

        // Historia & Cultura
        WikiTopicSpec("Antiguo Egipto", "Historia"),
        WikiTopicSpec("Imperio romano", "Historia"),
        WikiTopicSpec("Civilización maya", "Historia"),
        WikiTopicSpec("Imperio incaico", "Historia"),
        WikiTopicSpec("Renacimiento", "Historia"),
        WikiTopicSpec("Imprenta", "Historia"),
        WikiTopicSpec("Música", "Cultura"),
        WikiTopicSpec("Ajedrez", "Cultura"),
        WikiTopicSpec("Anime", "Cultura"),
        WikiTopicSpec("Literatura", "Cultura"),

        // Geografía & Naturaleza
        WikiTopicSpec("Océano", "Geografía"),
        WikiTopicSpec("Selva amazónica", "Geografía"),
        WikiTopicSpec("Volcán", "Geografía"),
        WikiTopicSpec("Arcoíris", "Geografía"),
        WikiTopicSpec("Dinosaurio", "Naturaleza"),
        WikiTopicSpec("Gato", "Naturaleza"),
        WikiTopicSpec("Perro", "Naturaleza"),
        WikiTopicSpec("Café", "Cotidiano")
    )
}

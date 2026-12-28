package com.example.engine

import java.text.Normalizer
import java.util.Locale

object TextUtils {
    private val combiningMarks = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val nonWord = Regex("[^a-z0-9\\sñ]")
    private val multiSpace = Regex("\\s+")

    fun normalize(input: String): String {
        val lower = input.trim().lowercase(Locale.forLanguageTag("es"))
        // Preserve ñ while removing accents on vowels
        val placeholder = lower.replace("ñ", "\u0001")
        val decomposed = Normalizer.normalize(placeholder, Normalizer.Form.NFD)
        val noAccents = combiningMarks.replace(decomposed, "")
        val restored = noAccents.replace("\u0001", "ñ")
        return restored
            .replace(nonWord, " ")
            .replace(multiSpace, " ")
            .trim()
    }

    fun tokenize(input: String): Set<String> {
        val stopWords = setOf(
            "el", "la", "los", "las", "un", "una", "unos", "unas", "de", "del",
            "al", "en", "y", "o", "que", "es", "son", "fue", "era", "por", "para",
            "con", "sin", "sobre", "me", "te", "se", "lo", "le", "mi", "tu", "su",
            "como", "mas", "pero", "si", "no", "ya", "muy", "este", "esta", "estos"
        )
        return normalize(input)
            .split(" ")
            .filter { it.length >= 2 && it !in stopWords }
            .toSet()
    }

    fun firstSentences(text: String, maxChars: Int = 340): String {
        val clean = text.trim().replace(Regex("\\s+"), " ")
        if (clean.length <= maxChars) return clean
        val sliced = clean.substring(0, maxChars)
        val lastDot = maxOf(sliced.lastIndexOf(". "), sliced.lastIndexOf("! "), sliced.lastIndexOf("? "))
        return if (lastDot > maxChars / 2) {
            sliced.substring(0, lastDot + 1)
        } else {
            val lastSpace = sliced.lastIndexOf(' ')
            if (lastSpace > 0) sliced.substring(0, lastSpace) + "…" else "$sliced…"
        }
    }
}

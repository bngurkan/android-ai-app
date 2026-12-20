package com.example.data.local

import java.util.Locale

object TurkishTextMatcher {
    private val TURKISH_LOCALE = Locale("tr", "TR")

    private val GENERIC_QUESTION_WORDS = setOf(
        "nedir", "nelerdir", "nasil", "neden", "nicin", "icin", "hangi", "kim", "kime",
        "kimlere", "kimin", "ne", "mi", "mu", "midir", "mudur", "mıdır", "müdür",
        "gibi", "olarak", "dinde", "dini", "din", "islam", "islamda", "islami",
        "kuran", "kuranda", "kurani", "kerim", "ayet", "ayette", "sure", "suresi",
        "hadis", "hadiste", "hadislerde", "peygamber", "allah", "rab", "hakkinda",
        "ilgili", "var", "yok", "bir", "bu", "su", "ile", "veya", "ama", "fakat",
        "cok", "daha", "en", "hem", "ise", "göre", "gore", "sonra", "once", "kadar",
        "gunah", "sevap", "haram", "helal", "caiz", "mekruh", "farz", "vacip", "sunnet",
        "hukum", "hukmu", "hukumleri", "temel", "sart", "sartlari", "olur", "olmaz",
        "bozar", "bozulur", "yapmak", "yaptirmak", "etmek", "olmak", "soylemek",
        "demek", "aciklaniyor", "anlatiliyor", "anlami", "nedemektir", "biliyormusunuz",
        "lutfen", "soru", "cevap", "konu", "konusu", "bana", "bize", "size", "insan",
        "kisi", "musluman", "mumin", "gecer", "varmi", "yokmu"
    )

    fun normalize(text: String): String {
        if (text.isEmpty()) return ""
        return text
            .replace('İ', 'i')
            .replace('I', 'i')
            .lowercase(TURKISH_LOCALE)
            .replace('ı', 'i')
            .replace('ğ', 'g')
            .replace('ü', 'u')
            .replace('ş', 's')
            .replace('ö', 'o')
            .replace('ç', 'c')
            .replace('â', 'a')
            .replace('î', 'i')
            .replace('û', 'u')
            .replace('ê', 'e')
            .replace('ô', 'o')
            .replace("'", "")
            .replace("’", "")
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun extractSearchTokens(rawQuery: String): List<String> {
        val norm = normalize(rawQuery)
        if (norm.isEmpty()) return emptyList()
        return norm.split(" ")
            .filter { it.length >= 2 }
            .distinct()
    }

    /**
     * Extracts meaningful religious topic keywords for RAG grounding,
     * stripping generic question verbs and rulings words (e.g. "gunah", "caiz", "bozar")
     * so unrelated records never pollute the AI prompt.
     */
    fun extractTopicKeywords(question: String): List<String> {
        val norm = normalize(question)
        if (norm.isEmpty()) return emptyList()
        return norm.split(" ")
            .filter { it.length >= 3 && it !in GENERIC_QUESTION_WORDS }
            .distinct()
    }

    /**
     * Strict topic relevance score for AI grounding.
     * Matches whole normalized words (high weight) or clear prefix stems (>= 4 chars) at word boundaries.
     */
    fun scoreForGrounding(keywords: List<String>, titleText: String, bodyText: String): Int {
        if (keywords.isEmpty()) return 0
        val titleWords = normalize(titleText).split(" ").filter { it.isNotBlank() }
        val bodyWords = normalize(bodyText).split(" ").filter { it.isNotBlank() }
        val titleSet = titleWords.toSet()
        val bodySet = bodyWords.toSet()
        var score = 0

        for (kw in keywords) {
            val stem = if (kw.length >= 6) kw.take(5) else kw
            when {
                kw in titleSet -> score += 8
                stem.length >= 4 && titleWords.any { it.startsWith(stem) } -> score += 5
                kw in bodySet -> score += 4
                stem.length >= 4 && bodyWords.any { it.startsWith(stem) } -> score += 2
            }
        }
        return score
    }

    /**
     * Turkish-insensitive substring + token scoring for Search screen.
     */
    fun scoreForSearch(rawQuery: String, vararg fields: String): Int {
        val normQuery = normalize(rawQuery)
        if (normQuery.isEmpty()) return 0
        val joined = normalize(fields.joinToString(" "))
        if (joined.isEmpty()) return 0

        var score = 0
        if (joined.contains(normQuery)) {
            score += 12
        }
        val tokens = extractSearchTokens(rawQuery)
        var matchedTokens = 0
        for (token in tokens) {
            val stem = if (token.length >= 5) token.take(4) else token
            when {
                joined.contains(" $token ") || joined.startsWith("$token ") || joined.endsWith(" $token") || joined == token -> {
                    score += 6
                    matchedTokens++
                }
                joined.contains(token) -> {
                    score += 4
                    matchedTokens++
                }
                stem.length >= 4 && joined.contains(stem) -> {
                    score += 2
                    matchedTokens++
                }
            }
        }
        // Require at least half the tokens to match for multi-word queries
        if (tokens.size >= 2 && matchedTokens == 0) return 0
        if (tokens.size >= 3 && matchedTokens * 2 < tokens.size) return 0
        return score
    }
}

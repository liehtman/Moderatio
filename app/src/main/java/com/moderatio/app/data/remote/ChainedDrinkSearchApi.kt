package com.moderatio.app.data.remote

import android.util.Log

private const val TAG = "ChainedDrinkSearch"

/**
 * Queries multiple [DrinkSearchApi] sources and merges/deduplicates results.
 * All sources are queried (not short-circuited) to maximize coverage.
 * Automatically transliterates Cyrillic queries to Latin for better international coverage.
 */
class ChainedDrinkSearchApi(
    private val sources: List<DrinkSearchApi>,
) : DrinkSearchApi {

    override suspend fun search(query: String): List<WebDrinkResult> {
        val allResults = mutableListOf<WebDrinkResult>()

        // Build list of queries to try: original + transliterated variants if Cyrillic
        val queries = buildList {
            add(query)
            val variants = transliterateVariants(query)
            for (v in variants) {
                if (v != query) add(v)
            }
        }

        for (source in sources) {
            for (q in queries) {
                try {
                    val results = source.search(q)
                    Log.d(TAG, "${source::class.simpleName} '$q' returned ${results.size} results")
                    allResults += results
                    if (results.isNotEmpty()) break // don't try transliteration if original worked
                } catch (e: Exception) {
                    Log.w(TAG, "${source::class.simpleName} failed for '$q': ${e.message}")
                }
            }
        }

        return allResults
            .distinctBy { it.name.lowercase() }
            .take(15)
    }

    companion object {
        // Russian transliteration (и→i)
        private val RUSSIAN_MAP = mapOf(
            'А' to "A", 'Б' to "B", 'В' to "V", 'Г' to "G", 'Д' to "D",
            'Е' to "E", 'Ё' to "Yo", 'Ж' to "Zh", 'З' to "Z", 'И' to "I",
            'Й' to "Y", 'К' to "K", 'Л' to "L", 'М' to "M", 'Н' to "N",
            'О' to "O", 'П' to "P", 'Р' to "R", 'С' to "S", 'Т' to "T",
            'У' to "U", 'Ф' to "F", 'Х' to "Kh", 'Ц' to "Ts", 'Ч' to "Ch",
            'Ш' to "Sh", 'Щ' to "Shch", 'Ъ' to "", 'Ы' to "Y", 'Ь' to "",
            'Э' to "E", 'Ю' to "Yu", 'Я' to "Ya",
            'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d",
            'е' to "e", 'ё' to "yo", 'ж' to "zh", 'з' to "z", 'и' to "i",
            'й' to "y", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n",
            'о' to "o", 'п' to "p", 'р' to "r", 'с' to "s", 'т' to "t",
            'у' to "u", 'ф' to "f", 'х' to "kh", 'ц' to "ts", 'ч' to "ch",
            'ш' to "sh", 'щ' to "shch", 'ъ' to "", 'ы' to "y", 'ь' to "",
            'э' to "e", 'ю' to "yu", 'я' to "ya",
        )

        // Ukrainian differences: и→y, і→i, ї→yi, є→ye, ґ→g
        private val UKRAINIAN_MAP = RUSSIAN_MAP + mapOf(
            'И' to "Y", 'и' to "y",
            'І' to "I", 'і' to "i",
            'Ї' to "Yi", 'ї' to "yi",
            'Є' to "Ye", 'є' to "ye",
            'Ґ' to "G", 'ґ' to "g",
        )

        /**
         * Returns transliteration variants for Cyrillic text.
         * Generates both Russian (и→i) and Ukrainian (и→y) variants
         * since brand names may be stored with either convention.
         */
        fun transliterateVariants(text: String): List<String> {
            if (text.none { it in RUSSIAN_MAP }) return emptyList()
            val russian = transliterateWith(text, RUSSIAN_MAP)
            val ukrainian = transliterateWith(text, UKRAINIAN_MAP)
            return if (russian == ukrainian) listOf(russian) else listOf(ukrainian, russian)
        }

        private fun transliterateWith(text: String, map: Map<Char, String>): String {
            return buildString {
                for (c in text) {
                    append(map[c] ?: c)
                }
            }
        }
    }
}

package com.moderatio.app.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val TAG = "OpenFoodFactsApi"

class OpenFoodFactsApi : DrinkSearchApi {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override suspend fun search(query: String): List<WebDrinkResult> = withContext(Dispatchers.IO) {
        try {
            // Try full query first
            var results = fetchSearch(query)
            if (results.isNotEmpty()) return@withContext results

            // Fallback: try individual words (longest first)
            val words = query.trim().split("\\s+".toRegex()).filter { it.length >= 3 }
            val sortedWords = words.sortedByDescending { it.length }
            for (word in sortedWords) {
                results = fetchSearch(word)
                if (results.isNotEmpty()) {
                    Log.d(TAG, "Fallback '$word' found ${results.size} results")
                    return@withContext results
                }
            }
            emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Search failed", e)
            emptyList()
        }
    }

    private fun fetchSearch(query: String): List<WebDrinkResult> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val urlStr =
            "https://world.openfoodfacts.net/cgi/search.pl" +
                "?search_terms=$encoded" +
                "&search_simple=1&action=process&json=1" +
                "&fields=product_name,nutriments" +
                "&page_size=20"
        Log.d(TAG, "Fetching: $urlStr")
        val url = URL(urlStr)
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "User-Agent",
                "Moderatio/1.0 (Android; contact@moderatio.app)",
            )
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000

            val code = connection.responseCode
            Log.d(TAG, "Response code: $code")
            if (code != 200) return emptyList()

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            Log.d(TAG, "Response length: ${body.length}")
            return parseResponseManual(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseResponseManual(body: String): List<WebDrinkResult> {
        val root = json.parseToJsonElement(body).jsonObject
        val products = root["products"]?.jsonArray ?: return emptyList()
        Log.d(TAG, "Products in response: ${products.size}")

        val results = mutableListOf<WebDrinkResult>()
        for (product in products) {
            try {
                val obj = product.jsonObject
                val name = obj["product_name"]?.jsonPrimitive?.content?.trim()
                if (name.isNullOrBlank()) continue

                val nutriments = obj["nutriments"]?.jsonObject ?: continue
                val abv = nutriments.getDouble("alcohol_100g") ?: continue
                if (abv <= 0.0) continue

                val cal = nutriments.getDouble("energy-kcal_100g") ?: estimateCalories(abv)
                results.add(WebDrinkResult(name = name, abvPercent = abv, caloriesPer100ml = cal))
            } catch (e: Exception) {
                Log.w(TAG, "Skipping product: ${e.message}")
            }
        }

        Log.d(TAG, "Parsed ${results.size} drinks with ABV")
        return results
            .distinctBy { it.name.lowercase() }
            .take(10)
    }

    private fun JsonObject.getDouble(key: String): Double? {
        val element: JsonElement = this[key] ?: return null
        if (element is JsonPrimitive) {
            return element.content.toDoubleOrNull()
        }
        return null
    }

    companion object {
        fun estimateCalories(abv: Double): Double {
            return abv / 100.0 * 0.789 * 7.0 * 100.0
        }
    }
}

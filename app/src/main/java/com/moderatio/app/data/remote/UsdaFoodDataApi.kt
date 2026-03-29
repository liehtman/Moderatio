package com.moderatio.app.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val TAG = "UsdaFoodDataApi"

/**
 * Searches the USDA FoodData Central database for alcoholic beverages.
 * Free API with 1000 req/hr limit. Sign up at https://api.data.gov for a key.
 *
 * Strategy: first search the Survey (FNDDS) dataset which has clean beverage
 * entries ("Vodka", "Whiskey", "Beer, light"). If that yields no results,
 * fall back to the full database (includes branded products).
 */
class UsdaFoodDataApi(private val apiKey: String) : DrinkSearchApi {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    override suspend fun search(query: String): List<WebDrinkResult> = withContext(Dispatchers.IO) {
        try {
            // Try Survey (FNDDS) first — cleaner beverage-focused results
            var results = fetchSearch(query, dataType = "Survey (FNDDS)")
            if (results.isNotEmpty()) return@withContext results

            // Fall back to full database (branded + legacy)
            results = fetchSearch(query, dataType = null)
            results
        } catch (e: Exception) {
            Log.e(TAG, "Search failed", e)
            emptyList()
        }
    }

    private fun fetchSearch(query: String, dataType: String?): List<WebDrinkResult> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val dataTypeParam = dataType?.let {
            "&dataType=${URLEncoder.encode(it, "UTF-8")}"
        } ?: ""
        val urlStr =
            "https://api.nal.usda.gov/fdc/v1/foods/search" +
                "?api_key=$apiKey" +
                "&query=$encoded" +
                "&pageSize=50" +
                dataTypeParam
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
            if (code != 200) {
                Log.w(TAG, "Non-200 response: $code")
                return emptyList()
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            Log.d(TAG, "Response length: ${body.length}")
            return parseResponse(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseResponse(body: String): List<WebDrinkResult> {
        val root = json.parseToJsonElement(body).jsonObject
        val foods = root["foods"]?.jsonArray ?: return emptyList()
        Log.d(TAG, "Foods in response: ${foods.size}")

        val results = mutableListOf<WebDrinkResult>()
        for (food in foods) {
            try {
                val obj = food.jsonObject
                val rawName = obj["description"]?.jsonPrimitive?.content?.trim()
                if (rawName.isNullOrBlank()) continue

                val nutrients = obj["foodNutrients"]?.jsonArray ?: continue

                var alcoholGramsPer100g: Double? = null
                var energyKcalPer100g: Double? = null

                for (nutrient in nutrients) {
                    val nObj = nutrient.jsonObject
                    val number = nObj["nutrientNumber"]?.jsonPrimitive?.content
                        ?: nObj["nutrientId"]?.let { getDoubleFromElement(it)?.toInt()?.toString() }
                        ?: continue
                    val value = nObj["value"]?.let { getDoubleFromElement(it) }
                        ?: nObj["amount"]?.let { getDoubleFromElement(it) }
                        ?: continue

                    when (number) {
                        "1018", "221" -> alcoholGramsPer100g = value
                        "1008", "208" -> energyKcalPer100g = value
                    }
                }

                val alcoholG = alcoholGramsPer100g ?: continue
                if (alcoholG <= 0.0) continue

                // Convert grams of ethanol per 100ml to ABV%
                // ethanol density = 0.789 g/ml, so ABV = grams / 0.789
                val abvPercent = alcoholG / 0.789

                val cal = energyKcalPer100g ?: OpenFoodFactsApi.estimateCalories(abvPercent)
                val cleanName = cleanUpName(rawName)

                results.add(
                    WebDrinkResult(
                        name = cleanName,
                        abvPercent = Math.round(abvPercent * 10.0) / 10.0,
                        caloriesPer100ml = cal,
                    ),
                )
            } catch (e: Exception) {
                Log.w(TAG, "Skipping food: ${e.message}")
            }
        }

        Log.d(TAG, "Parsed ${results.size} alcoholic items")
        return results
            .distinctBy { it.name.lowercase() }
            .take(10)
    }

    private fun getDoubleFromElement(element: JsonElement): Double? {
        if (element is JsonPrimitive) {
            return element.content.toDoubleOrNull()
        }
        return null
    }

    /**
     * Clean up verbose USDA names like "Alcoholic beverage, distilled, vodka, 80 proof"
     * into shorter, more readable names.
     */
    private fun cleanUpName(raw: String): String {
        var name = raw

        // Remove common USDA prefixes
        val prefixes = listOf(
            "Alcoholic beverage, ",
            "Alcoholic beverages, ",
            "alcoholic beverage, ",
        )
        for (prefix in prefixes) {
            if (name.startsWith(prefix, ignoreCase = true)) {
                name = name.removeRange(0, prefix.length)
                break
            }
        }

        // Capitalize first letter
        return name.replaceFirstChar { it.uppercase() }
    }
}

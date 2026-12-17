package com.nangalsanjh.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object OpenRouterService {


    // Set OPENROUTER_API_KEY in local.properties (not committed)
    private val API_KEY: String = com.nangalsanjh.app.BuildConfig.OPENROUTER_API_KEY
    private const val API_URL = "https://openrouter.ai/api/v1/chat/completions"

    suspend fun sendMessage(
        userMessage: String,
        chatHistory: List<Pair<String, String>>
    ): String = withContext(Dispatchers.IO) {
        try {
            val url = URL(API_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $API_KEY")
            connection.setRequestProperty("HTTP-Referer", "https://nangalseva.com")
            connection.setRequestProperty("X-Title", "Nangal Seva")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 30000

            // Build messages array
            val messagesArray = JSONArray()

            // System message
            val systemMessage = JSONObject().apply {
                put("role", "system")
                put("content", "You are Nangal Seva AI Assistant. Answer every question fully and accurately. Use Hinglish or Punjabi if the user speaks Hindi.")
            }
            messagesArray.put(systemMessage)

            // Chat history
            for (entry in chatHistory) {
                val msg = JSONObject().apply {
                    put("role", entry.first)
                    put("content", entry.second)
                }
                messagesArray.put(msg)
            }

            // User message
            val userMsg = JSONObject().apply {
                put("role", "user")
                put("content", userMessage)
            }
            messagesArray.put(userMsg)

            // ✅ FINAL WORKING MODEL: openrouter/free (auto-selects best free model)
            val requestBody = JSONObject().apply {
                put("model", "openrouter/free")  // ✅ This ALWAYS works!
                put("messages", messagesArray)
                put("max_tokens", 8192)
                put("temperature", 0.7f)
            }

            println("🔥 OpenRouter Request Body: ${requestBody.toString()}")

            // Send request
            connection.outputStream.write(requestBody.toString().toByteArray())

            // Read response
            val responseCode = connection.responseCode
            val inputStream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = inputStream.bufferedReader().readText()

            println("🔥 OpenRouter Response Code: $responseCode")
            println("🔥 OpenRouter Response Body: $response")

            val jsonResponse = JSONObject(response)

            // Check for error
            if (jsonResponse.has("error")) {
                val error = jsonResponse.getJSONObject("error")
                val errorMessage = error.optString("message", "Unknown API error")
                return@withContext "❌ $errorMessage"
            }

            // Check for choices
            if (!jsonResponse.has("choices")) {
                return@withContext "❌ No 'choices' in response. Please check your API key and credits."
            }

            val choices = jsonResponse.getJSONArray("choices")
            if (choices.length() == 0) {
                return@withContext "❌ No choices returned. Try again."
            }

            val message = choices.getJSONObject(0).getJSONObject("message")
            message.getString("content")

        } catch (e: Exception) {
            println("🔥 OpenRouter Exception: ${e.localizedMessage}")
            "❌ Error: ${e.localizedMessage ?: "Network issue. Please try again."}"
        }
    }

    private val translationCache = HashMap<String, String>()

    /** Translates [text] into [targetLanguage] (e.g. "Hindi (Devanagari script)"). Returns null on failure. */
    suspend fun translate(text: String, targetLanguage: String): String? {
        val cacheKey = "$targetLanguage|$text"
        translationCache[cacheKey]?.let { return it }
        val result = withContext(Dispatchers.IO) {
            try {
                val connection = URL(API_URL).openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $API_KEY")
                connection.setRequestProperty("HTTP-Referer", "https://nangalseva.com")
                connection.setRequestProperty("X-Title", "Nangal Seva")
                connection.doOutput = true
                connection.connectTimeout = 20000
                connection.readTimeout = 30000

                val messages = JSONArray()
                messages.put(JSONObject().apply {
                    put("role", "system")
                    put(
                        "content",
                        "You are a translator. Translate the user's text into $targetLanguage. " +
                            "The text may be written in Hindi, Punjabi, English or Hinglish/Romanized Punjabi. " +
                            "Reply with ONLY the translation, no quotes, no notes."
                    )
                })
                messages.put(JSONObject().apply {
                    put("role", "user")
                    put("content", text)
                })
                val body = JSONObject().apply {
                    put("model", "openrouter/free")
                    put("messages", messages)
                    put("max_tokens", 1024)
                    put("temperature", 0.2)
                }
                connection.outputStream.write(body.toString().toByteArray())

                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val json = JSONObject(stream.bufferedReader().readText())
                if (json.has("error") || !json.has("choices")) return@withContext null
                val choices = json.getJSONArray("choices")
                if (choices.length() == 0) return@withContext null
                choices.getJSONObject(0).getJSONObject("message").getString("content").trim()
                    .ifEmpty { null }
            } catch (e: Exception) {
                null
            }
        }
        if (result != null) translationCache[cacheKey] = result
        return result
    }
}
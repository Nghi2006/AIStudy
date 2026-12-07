package com.aistudy.aistudy.ask

import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

object GeminiClient {

    private const val TAG = "GeminiClient"
    private const val MODEL = "gemini-3.5-flash-lite"

    fun ask(apiKey: String, prompt: String): String {
        return ask(apiKey, prompt, null, null)
    }

    fun ask(
        apiKey: String,
        prompt: String,
        imageBase64: String?,
        mimeType: String?
    ): String {
        if (apiKey.isEmpty() || apiKey == "YOUR_KEY_HERE") {
            Log.w(TAG, "apiKey is missing or placeholder")
            throw IllegalStateException("Gemini API key is not configured in local.properties")
        }

        val hasImage = !imageBase64.isNullOrEmpty()
        Log.d(TAG, "request start model=$MODEL promptLength=${prompt.length} hasImage=$hasImage")

        val urlString =
            "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$apiKey"

        val conn: HttpURLConnection
        try {
            conn = URL(urlString).openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 45000
        } catch (e: Exception) {
            Log.e(TAG, "Network connection error", e)
            throw java.io.IOException("No internet connection or server unreachable.", e)
        }

        try {
            val parts = JSONArray()
            val textPart = JSONObject()
            textPart.put("text", prompt)
            parts.put(textPart)

            if (hasImage) {
                val imageData = JSONObject()
                imageData.put("mime_type", mimeType ?: "image/jpeg")
                imageData.put("data", imageBase64)

                val imagePart = JSONObject()
                imagePart.put("inline_data", imageData)
                parts.put(imagePart)
            }

            val content = JSONObject()
            content.put("parts", parts)

            val body = JSONObject()
            body.put("contents", JSONArray().put(content))

            val bytes = body.toString().toByteArray(StandardCharsets.UTF_8)
            Log.d(TAG, "request body bytes=${bytes.size}")

            conn.outputStream.use { os ->
                os.write(bytes)
            }

            val code = conn.responseCode
            Log.d(TAG, "response httpCode=$code")

            val reader = if (code in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8))
            } else {
                BufferedReader(InputStreamReader(conn.errorStream ?: conn.inputStream, StandardCharsets.UTF_8))
            }

            val responseBody = reader.use { it.readText() }
            conn.disconnect()

            if (code !in 200..299) {
                Log.e(TAG, "request failed httpCode=$code body=${truncate(responseBody, 500)}")
                val errorMsg = parseErrorMessage(responseBody, code)
                throw Exception(errorMsg)
            }

            val json = JSONObject(responseBody)
            val candidates = json.optJSONArray("candidates")
            if (candidates == null || candidates.length() == 0) {
                throw Exception("No response generated from Gemini API.")
            }

            val text = candidates
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            Log.d(TAG, "parsed text length=${text.length} preview=${truncate(text, 200)}")
            return text
        } catch (e: java.io.IOException) {
            Log.e(TAG, "Network I/O Exception", e)
            throw java.io.IOException("No internet connection or server unreachable.", e)
        } catch (e: Exception) {
            if (e is IllegalStateException) {
                throw e
            }
            Log.e(TAG, "Gemini request failed", e)
            throw e
        }
    }

    private fun parseErrorMessage(responseBody: String, code: Int): String {
        Log.e(TAG, "API Error Detail: httpCode=$code body=$responseBody")
        return when (code) {
            402, 429 -> "API usage limit reached or quota depleted."
            400, 401, 403 -> "Invalid Gemini API key or access denied."
            in 500..599 -> "Gemini service is temporarily unavailable. Try again later."
            else -> "Gemini API error (HTTP $code)"
        }
    }

    private fun truncate(s: String?, max: Int): String {
        if (s == null) return "null"
        if (s.length <= max) return s
        return s.substring(0, max) + "..."
    }
}

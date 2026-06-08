package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ModerationResult(
    val approved: Boolean,
    val reason: String
)

object GeminiModerator {
    private const val TAG = "GeminiModerator"
    
    // Default model according to guidelines for Basic Text tasks
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun moderateText(input: String): ModerationResult = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        // Return local mock moderation check if key is empty or placeholder
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.d(TAG, "Using offline mock moderation (API key is not initialized)")
            return@withContext performLocalFilter(input)
        }

        try {
            // Formulate prompt instructing JSON output
            val systemInstruction = "You are an AI content moderator for an Islamic social app Islamigram. " +
                    "Evaluate if the user's content is halal and appropriate. " +
                    "Haram content includes: nudity, suggestive/sexual jokes, disrespectful jokes about prophets/religious icons, dating promotion, music-dance trends, or gambling. " +
                    "Always approve positive Islamic content like quotes, duayen, lessons, and fun/clean jokes (e.g. waking up for Fajr). " +
                    "You must output a strictly valid JSON containing: " +
                    "{\"approved\": true/false, \"reason\": \"Explanation\"}"

            val requestJson = JSONObject().apply {
                val contentsArray = org.json.JSONArray().apply {
                    val contentObj = org.json.JSONObject().apply {
                        val partsArray = org.json.JSONArray().apply {
                            val partObj = org.json.JSONObject().apply {
                                put("text", "Moderate this content: \"$input\"")
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                val generationConfig = org.json.JSONObject().apply {
                    put("temperature", 0.1)
                    val responseFormat = org.json.JSONObject().apply {
                        put("type", "OBJECT")
                        val responseFormatText = org.json.JSONObject().apply {
                            put("mimeType", "application/json")
                        }
                        put("text", responseFormatText)
                    }
                    // Since standard response format might vary across endpoints, we can also instruct the model directly.
                    // To stay fully compatible across API versions, we pass a generation instruction.
                }
                put("generationConfig", generationConfig)

                val systemContent = org.json.JSONObject().apply {
                    val partsArray = org.json.JSONArray().apply {
                        val partObj = org.json.JSONObject().apply {
                            put("text", systemInstruction)
                        }
                        put(partObj)
                    }
                    put("parts", partsArray)
                }
                put("systemInstruction", systemContent)
            }

            val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$ENDPOINT?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "API failed with code: ${response.code}")
                return@withContext performLocalFilter(input)
            }

            val responseBodyString = response.body?.string() ?: ""
            Log.d(TAG, "Raw Response: $responseBodyString")

            val responseJson = JSONObject(responseBodyString)
            val candidates = responseJson.optJSONArray("candidates")
            val contentObj = candidates?.optJSONObject(0)?.optJSONObject("content")
            val parts = contentObj?.optJSONArray("parts")
            val outputText = parts?.optJSONObject(0)?.optString("text")?.trim() ?: ""

            // Extract values from Gemini's JSON output
            val moderationJson = JSONObject(outputText)
            val approved = moderationJson.optBoolean("approved", true)
            val reason = moderationJson.optString("reason", "Approved by AI content verification shield.")
            
            ModerationResult(approved, reason)
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini Moderation API: ${e.message}", e)
            performLocalFilter(input)
        }
    }

    private fun performLocalFilter(input: String): ModerationResult {
        val lowercaseInput = input.lowercase()
        
        // Define clean local heuristics
        val haramKeywords = listOf(
            "casino", "gamble", "betting", "dating", "tinder", "sex", "erotic", "nudity", "nude",
            "porn", "dance crew", "music dance", "haram meme", "insult islam", "mock quran",
            "wine club", "alcohol party"
        )

        for (word in haramKeywords) {
            if (lowercaseInput.contains(word)) {
                return ModerationResult(
                    approved = false,
                    reason = "AI content moderation flagged keyword: '$word'. Unfitting for Islamigram."
                )
            }
        }
        
        return ModerationResult(
            approved = true,
            reason = "Local AI-Heuristics Content Filter: Approved (Halal friendly)."
        )
    }
}

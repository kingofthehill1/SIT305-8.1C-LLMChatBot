package com.tph.llmchatbot.repository

import com.tph.llmchatbot.BuildConfig
import com.tph.llmchatbot.api.GeminiContent
import com.tph.llmchatbot.api.GeminiPart
import com.tph.llmchatbot.api.GeminiRequest
import com.tph.llmchatbot.api.RetrofitClient

class GeminiRepository {

    private val api = RetrofitClient.geminiApi

    suspend fun sendMessage(userMessage: String): Result<String> {
        return try {
            if (BuildConfig.GEMINI_API_KEY.isBlank()) {
                return Result.failure(Exception("Gemini API key is missing. Check local.properties."))
            }

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(
                                text = userMessage
                            )
                        )
                    )
                )
            )

            val response = api.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = request
            )

            val reply = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?.trim()

            if (reply.isNullOrEmpty()) {
                Result.success("Sorry, I could not generate a response.")
            } else {
                Result.success(reply)
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
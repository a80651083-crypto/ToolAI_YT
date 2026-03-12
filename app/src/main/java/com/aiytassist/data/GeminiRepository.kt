package com.aiytassist.data

import com.aiytassist.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repository that communicates with Google's Gemini API.
 * Injects YouTube context into the system prompt automatically.
 */
object GeminiRepository {

    private const val MODEL_NAME = "gemini-2.0-flash"

    private val model by lazy {
        GenerativeModel(
            modelName = MODEL_NAME,
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                temperature = 0.7f
                topK = 40
                topP = 0.95f
                maxOutputTokens = 2048
            }
        )
    }

    /**
     * Sends a user query along with the current YouTube context to Gemini.
     * Returns a Flow that emits the full accumulated response as it streams.
     */
    fun query(userMessage: String, youtubeContext: YouTubeContext): Flow<String> = flow {
        val systemPrompt = buildString {
            appendLine("You are a helpful AI assistant that specializes in YouTube videos.")
            appendLine("When the user asks about a video, use the context provided below to give informed answers.")
            appendLine("If asked to summarize, explain, or discuss the video, use your knowledge of the topic combined with the video metadata.")
            appendLine("Be concise but thorough. Use markdown formatting for readability.")
            appendLine()
            if (youtubeContext.isAvailable) {
                append(youtubeContext.toPromptString())
            } else {
                appendLine("No YouTube video context is currently available. The user may not be watching a video right now.")
            }
        }

        val chat = model.startChat(
            history = listOf(
                content(role = "user") { text("System instructions: $systemPrompt") },
                content(role = "model") { text("Understood. I'm ready to help with YouTube video questions. I'll use any video context provided to give relevant answers.") }
            )
        )

        var accumulated = ""
        chat.sendMessageStream(userMessage).collect { chunk ->
            chunk.text?.let { text ->
                accumulated += text
                emit(accumulated)
            }
        }
    }
}

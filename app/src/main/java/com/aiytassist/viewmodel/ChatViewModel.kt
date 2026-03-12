package com.aiytassist.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiytassist.data.ChatMessage
import com.aiytassist.data.GeminiRepository
import com.aiytassist.data.YouTubeContextHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel managing the chat state for the floating widget.
 */
class ChatViewModel : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()

    private var currentJob: Job? = null

    /**
     * Send a user message and get a streamed AI response.
     */
    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // Cancel any ongoing streaming
        currentJob?.cancel()

        // Add user message
        val userMsg = ChatMessage(content = text, isUser = true)
        messages.add(userMsg)

        // Add placeholder for AI response
        val loadingMsg = ChatMessage(
            content = "Thinking...",
            isUser = false,
            isLoading = true
        )
        messages.add(loadingMsg)
        val loadingIndex = messages.lastIndex

        val context = YouTubeContextHolder.context.value

        currentJob = viewModelScope.launch {
            GeminiRepository.query(text, context)
                .catch { e ->
                    messages[loadingIndex] = loadingMsg.copy(
                        content = "Error: ${e.localizedMessage ?: "Something went wrong"}",
                        isLoading = false,
                        isError = true
                    )
                }
                .collect { accumulated ->
                    messages[loadingIndex] = loadingMsg.copy(
                        content = accumulated,
                        isLoading = false
                    )
                }
        }
    }

    fun clearChat() {
        currentJob?.cancel()
        messages.clear()
    }
}

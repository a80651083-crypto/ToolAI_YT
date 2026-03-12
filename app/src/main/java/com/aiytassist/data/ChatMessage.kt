package com.aiytassist.data

/**
 * Represents a single message in the chat.
 */
data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val content: String,
    val isUser: Boolean,
    val isLoading: Boolean = false,
    val isError: Boolean = false
)

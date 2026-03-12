package com.aiytassist.data

/**
 * Holds the context scraped from the YouTube app.
 */
data class YouTubeContext(
    val videoTitle: String = "",
    val channelName: String = "",
    val playbackTimestamp: String = "",
    val lastUpdatedMs: Long = 0L
) {
    val isAvailable: Boolean
        get() = videoTitle.isNotBlank()

    fun toPromptString(): String {
        if (!isAvailable) return ""
        return buildString {
            appendLine("--- CURRENT YOUTUBE VIDEO CONTEXT ---")
            appendLine("Video Title: $videoTitle")
            if (channelName.isNotBlank()) appendLine("Channel: $channelName")
            if (playbackTimestamp.isNotBlank()) appendLine("Current Timestamp: $playbackTimestamp")
            appendLine("--- END CONTEXT ---")
        }
    }
}

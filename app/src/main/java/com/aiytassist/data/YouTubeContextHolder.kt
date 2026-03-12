package com.aiytassist.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Thread-safe singleton that stores the latest YouTube context.
 * Updated by the AccessibilityService, read by the ChatViewModel.
 */
object YouTubeContextHolder {

    private val _context = MutableStateFlow(YouTubeContext())
    val context: StateFlow<YouTubeContext> = _context.asStateFlow()

    fun update(title: String, channel: String, timestamp: String) {
        _context.value = YouTubeContext(
            videoTitle = title.trim(),
            channelName = channel.trim(),
            playbackTimestamp = timestamp.trim(),
            lastUpdatedMs = System.currentTimeMillis()
        )
    }

    fun clear() {
        _context.value = YouTubeContext()
    }
}

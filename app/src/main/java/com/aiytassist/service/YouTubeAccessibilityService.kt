package com.aiytassist.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.aiytassist.data.YouTubeContextHolder

/**
 * AccessibilityService that monitors YouTube's UI to extract
 * video title, channel name, and playback timestamp.
 */
class YouTubeAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "YTAccessibility"
        private const val YOUTUBE_PACKAGE = "com.google.android.youtube"

        var isRunning = false
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning = true
        Log.d(TAG, "Accessibility service connected")

        serviceInfo = serviceInfo.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            notificationTimeout = 300
            packageNames = arrayOf(YOUTUBE_PACKAGE)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName?.toString() != YOUTUBE_PACKAGE) return

        val rootNode = rootInActiveWindow ?: return

        try {
            var title = ""
            var channel = ""
            var timestamp = ""

            // Strategy 1: Search by known YouTube resource IDs
            title = findTextByViewId(rootNode, "$YOUTUBE_PACKAGE:id/watch_title_text")
                .ifBlank { findTextByViewId(rootNode, "$YOUTUBE_PACKAGE:id/title") }

            channel = findTextByViewId(rootNode, "$YOUTUBE_PACKAGE:id/channel_name")
                .ifBlank { findTextByViewId(rootNode, "$YOUTUBE_PACKAGE:id/owner_text") }

            timestamp = findTextByViewId(rootNode, "$YOUTUBE_PACKAGE:id/time_bar_current_time")
                .ifBlank { findTextByViewId(rootNode, "$YOUTUBE_PACKAGE:id/player_elapsed_time") }

            // Strategy 2: Deep tree walk if IDs didn't match (YouTube updates IDs sometimes)
            if (title.isBlank() || channel.isBlank()) {
                val extracted = walkTreeForMetadata(rootNode)
                if (title.isBlank()) title = extracted.first
                if (channel.isBlank()) channel = extracted.second
                if (timestamp.isBlank()) timestamp = extracted.third
            }

            if (title.isNotBlank()) {
                YouTubeContextHolder.update(title, channel, timestamp)
                Log.d(TAG, "Context updated — Title: $title | Channel: $channel | Time: $timestamp")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error extracting YouTube context", e)
        } finally {
            rootNode.recycle()
        }
    }

    /**
     * Find text content of a node by its view resource ID.
     */
    private fun findTextByViewId(root: AccessibilityNodeInfo, viewId: String): String {
        val nodes = root.findAccessibilityNodeInfosByViewId(viewId)
        if (nodes.isNullOrEmpty()) return ""
        val text = nodes[0].text?.toString().orEmpty()
        nodes.forEach { it.recycle() }
        return text
    }

    /**
     * Deep tree walk to extract metadata heuristically.
     * Looks for patterns:
     * - Large text near the top → likely a video title
     * - Shorter text below → likely a channel name
     * - Time pattern (M:SS or H:MM:SS) → playback timestamp
     */
    private fun walkTreeForMetadata(
        node: AccessibilityNodeInfo,
        depth: Int = 0
    ): Triple<String, String, String> {
        var title = ""
        var channel = ""
        var timestamp = ""

        val text = node.text?.toString().orEmpty()
        val desc = node.contentDescription?.toString().orEmpty()
        val className = node.className?.toString().orEmpty()

        // Heuristic: video titles tend to be longer text in TextView nodes
        if (className.contains("TextView") && text.length > 20 && title.isBlank()) {
            title = text
        }

        // Heuristic: timestamp pattern like "1:23" or "1:23:45"
        val timePattern = Regex("^\\d{1,2}:\\d{2}(:\\d{2})?$")
        if (text.matches(timePattern) && timestamp.isBlank()) {
            timestamp = text
        } else if (desc.matches(timePattern) && timestamp.isBlank()) {
            timestamp = desc
        }

        // Recurse into children
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val childResult = walkTreeForMetadata(child, depth + 1)
            if (title.isBlank()) title = childResult.first
            if (channel.isBlank()) channel = childResult.second
            if (timestamp.isBlank()) timestamp = childResult.third
            child.recycle()
        }

        return Triple(title, channel, timestamp)
    }

    override fun onInterrupt() {
        Log.d(TAG, "Accessibility service interrupted")
    }

    override fun onDestroy() {
        isRunning = false
        YouTubeContextHolder.clear()
        super.onDestroy()
    }
}

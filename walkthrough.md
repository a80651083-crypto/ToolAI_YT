# YouTube AI Assistant — Walkthrough

## What Was Built

A native Android app (Kotlin + Jetpack Compose) providing a **floating AI chat widget** that overlays YouTube. It automatically scrapes the current video's title, channel, and playback timestamp via an AccessibilityService and sends that context to Google's Gemini API alongside user queries.

## Architecture

```mermaid
graph TD
    A["MainActivity"] -->|Start/Stop| B["FloatingWidgetService"]
    B -->|WindowManager overlay| C["FAB ↔ ChatPanel"]
    C -->|User query| D["ChatViewModel"]
    D -->|Reads context| E["YouTubeContextHolder"]
    D -->|query + context| F["GeminiRepository"]
    F -->|Streaming| G["Gemini API"]
    H["YouTubeAccessibilityService"] -->|Scrapes metadata| E
    H -->|Monitors| I["YouTube App"]
```

## Files Created (19 source files)

| Layer | File | Purpose |
|-------|------|---------|
| **Build** | [build.gradle.kts](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/build.gradle.kts) | Root Gradle config |
| | [settings.gradle.kts](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/settings.gradle.kts) | Module settings |
| | [app/build.gradle.kts](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/build.gradle.kts) | App deps (Compose, Gemini SDK) |
| **Manifest** | [AndroidManifest.xml](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/AndroidManifest.xml) | Permissions + service declarations |
| | [accessibility_config.xml](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/res/xml/accessibility_config.xml) | Scoped to YouTube only |
| **Data** | [YouTubeContext.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/data/YouTubeContext.kt) | Data class with prompt formatter |
| | [YouTubeContextHolder.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/data/YouTubeContextHolder.kt) | StateFlow singleton bridge |
| | [GeminiRepository.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/data/GeminiRepository.kt) | Gemini API streaming integration |
| | [ChatMessage.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/data/ChatMessage.kt) | Chat message model |
| **Service** | [YouTubeAccessibilityService.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/service/YouTubeAccessibilityService.kt) | Scrapes title/channel/timestamp |
| | [FloatingWidgetService.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/service/FloatingWidgetService.kt) | Foreground service with overlay |
| **UI** | [ChatPanel.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/ui/ChatPanel.kt) | Chat interface composable |
| | [FloatingButton.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/ui/FloatingButton.kt) | Animated pulsing FAB |
| | [Theme.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/ui/theme/Theme.kt) | M3 dark color scheme |
| **ViewModel** | [ChatViewModel.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/viewmodel/ChatViewModel.kt) | Chat state + streaming |
| **Activity** | [MainActivity.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/MainActivity.kt) | Permission flow + controls |

---

## How to Build

### Prerequisites
- Java 17+ JDK installed
- Android SDK (API 35) — typically via Android Studio
- A Gemini API key from [aistudio.google.com/apikey](https://aistudio.google.com/apikey)

### Steps

1. **Set your API key** in [local.properties](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/local.properties):
   ```properties
   sdk.dir=C:\\Users\\ASUS\\AppData\\Local\\Android\\Sdk
   GEMINI_API_KEY=your_actual_key_here
   ```

2. **Open in Android Studio** — File → Open → select the `AI_YouTube` folder. Android Studio will sync Gradle automatically.

3. **Build APK** — from the terminal or Android Studio:
   ```bash
   # From the project root:
   ./gradlew assembleDebug
   # APK output: app/build/outputs/apk/debug/app-debug.apk
   ```

4. **Install on device**:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

---

## Device Setup (After Install)

### 1. Grant "Display Over Other Apps"
> Settings → Apps → YouTube AI Assistant → Display over other apps → **Allow**

The app will also prompt you to grant this when launched.

### 2. Enable Accessibility Service
> Settings → Accessibility → **YouTube AI Assistant** → **Enable**

> [!CAUTION]
> Android shows a scary warning about accessibility permissions. This service is scoped **only** to the YouTube package and reads only video metadata nodes.

### 3. Start the Assistant
Open the app → tap **"Start Assistant"** → the floating ✨ button appears.

### 4. Use It
- Open YouTube and play any video
- Tap the floating button → chat panel opens
- The header shows the detected video title and timestamp
- Ask: *"Summarize this video"*, *"Explain the concept discussed"*, etc.
- The AI response streams in real-time

---

## Key Design Decisions

- **Dual-strategy node extraction**: The AccessibilityService first checks known YouTube resource IDs, then falls back to heuristic tree walking. This makes it resilient to YouTube app updates.
- **Foreground service**: Required for Android O+ to keep overlays alive. Uses a low-priority silent notification.
- **StateFlow bridge**: Decouples the accessibility service from the UI via `YouTubeContextHolder`, keeping the architecture clean and thread-safe.
- **Streaming responses**: Gemini responses stream token-by-token for a responsive feel.

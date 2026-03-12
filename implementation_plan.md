# YouTube AI Assistant — Floating Widget App

A native Android app (Kotlin + Jetpack Compose) that overlays a draggable floating chat widget on top of YouTube. When the user asks a question, the app automatically scrapes the current video title & channel via an `AccessibilityService` and sends the context + query to Google's Gemini API for a grounded answer.

---

## User Review Required

> [!IMPORTANT]
> **Gemini API Key** — You must supply your own API key. The app reads it from `local.properties` (`GEMINI_API_KEY=<key>`). A free key can be obtained at [https://aistudio.google.com/apikey](https://aistudio.google.com/apikey).

> [!WARNING]
> **Accessibility Service** — Android treats this as a sensitive permission. The user must manually enable it in **Settings → Accessibility → YouTube AI Assistant**. Google Play may require a privacy policy if you distribute the app.

> [!IMPORTANT]
> **Draw Over Other Apps** — The user must manually grant this permission in **Settings → Apps → YouTube AI Assistant → Display over other apps**.

---

## Proposed Changes

### Project Scaffold

We will create a standard Android Gradle project inside the workspace directory (`c:\Users\ASUS\OneDrive\Desktop\AI_YouTube`).

#### [NEW] [build.gradle.kts](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/build.gradle.kts) (root)
Root Gradle build file with AGP + Kotlin plugin declarations.

#### [NEW] [settings.gradle.kts](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/settings.gradle.kts)
Project name and module include.

#### [NEW] [gradle.properties](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/gradle.properties)
AndroidX + Jetpack Compose flags.

#### [NEW] [local.properties](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/local.properties)
Placeholder for `sdk.dir` and `GEMINI_API_KEY`.

#### [NEW] [gradle/wrapper/gradle-wrapper.properties](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/gradle/wrapper/gradle-wrapper.properties)
Gradle 8.x wrapper config.

---

### App Module — Build & Manifest

#### [NEW] [app/build.gradle.kts](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/build.gradle.kts)
- `compileSdk 35`, `minSdk 26`, `targetSdk 35`
- Dependencies: Compose BOM, Material 3, Lifecycle, Coroutines, OkHttp, Kotlin Serialization, Generative AI SDK (`com.google.ai.client.generativeai`)
- `BuildConfig` field reading `GEMINI_API_KEY` from `local.properties`

#### [NEW] [app/src/main/AndroidManifest.xml](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/AndroidManifest.xml)
- Permissions: `SYSTEM_ALERT_WINDOW`, `INTERNET`, `FOREGROUND_SERVICE`
- `<service>` declaration for `FloatingWidgetService` (foreground service)
- `<service>` declaration for `YouTubeAccessibilityService` with `BIND_ACCESSIBILITY_SERVICE` + intent filter + `meta-data` pointing to accessibility config XML
- `<activity>` declaration for `MainActivity`

#### [NEW] [app/src/main/res/xml/accessibility_config.xml](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/res/xml/accessibility_config.xml)
Filter events to `com.google.android.youtube` package only, `typeWindowContentChanged | typeWindowStateChanged`.

---

### Accessibility Service

#### [NEW] [YouTubeAccessibilityService.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/service/YouTubeAccessibilityService.kt)
- Extends `AccessibilityService`
- On relevant events, walks the accessibility node tree to find nodes matching YouTube's view hierarchy for **video title** and **channel name**
- Stores extracted metadata in a singleton `YouTubeContextHolder` (thread-safe via `StateFlow`)
- Filters only for `com.google.android.youtube` package events

---

### Floating Widget UI

#### [NEW] [FloatingWidgetService.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/service/FloatingWidgetService.kt)
- Foreground `Service` that creates a `WindowManager` overlay
- Hosts a Compose view via `ComposeView` + `ViewTreeLifecycleOwner`
- FAB state: collapsed (small icon) ↔ expanded (chat panel)
- Draggable via touch listener on the collapsed FAB
- Creates a foreground notification channel for Android O+

#### [NEW] [ChatPanel.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/ui/ChatPanel.kt)
- Compose UI: message list + text input + send button
- Material 3 dark theme with translucent glassmorphism background
- Auto-scrolls to latest message

#### [NEW] [FloatingButton.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/ui/FloatingButton.kt)
- Compose UI for the collapsed FAB — animated gradient border, pulse effect

---

### AI / Gemini Integration

#### [NEW] [GeminiRepository.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/data/GeminiRepository.kt)
- Uses Google's Generative AI Android SDK (`GenerativeModel`)
- Constructs a system prompt injecting scraped YouTube context (title + channel)
- Sends user message, streams response tokens back via `Flow<String>`

#### [NEW] [YouTubeContextHolder.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/data/YouTubeContextHolder.kt)
- Singleton object holding `StateFlow<YouTubeContext>` (title, channel, timestamp)
- Thread-safe updates from `AccessibilityService`

#### [NEW] [ChatViewModel.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/viewmodel/ChatViewModel.kt)
- Manages chat message list state
- Calls `GeminiRepository`, handles loading / error states
- Reads context from `YouTubeContextHolder`

---

### Main Activity

#### [NEW] [MainActivity.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/MainActivity.kt)
- Permission request flow: checks & requests `SYSTEM_ALERT_WINDOW` and guides user to enable Accessibility
- Start/Stop toggle for `FloatingWidgetService`
- Compose UI with status cards and instructions

#### [NEW] [ui/theme/Theme.kt](file:///c:/Users/ASUS/OneDrive/Desktop/AI_YouTube/app/src/main/java/com/aiytassist/ui/theme/Theme.kt)
Material 3 dark color scheme, typography.

---

### Resources

#### [NEW] Various `res/` files
- `res/values/strings.xml`, `res/values/colors.xml`, `res/drawable/` icons
- `res/mipmap-*/` launcher icons (simple vector-based)

---

## Architecture Diagram

```mermaid
graph TD
    A["MainActivity"] -->|"Start Service"| B["FloatingWidgetService"]
    B -->|"WindowManager overlay"| C["FAB / ChatPanel (Compose)"]
    C -->|"User query"| D["ChatViewModel"]
    D -->|"Reads context"| E["YouTubeContextHolder"]
    D -->|"Sends query + context"| F["GeminiRepository"]
    F -->|"Gemini API"| G["Google AI"]
    H["YouTubeAccessibilityService"] -->|"Scrapes title/channel"| E
    H -->|"Monitors"| I["YouTube App"]
```

---

## Verification Plan

### Automated Build
1. Run `.\gradlew assembleDebug` from the project root to verify the project compiles without errors.
2. Verify the APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

### Manual Verification (on Android device or emulator, API 26+)
1. Install the APK: `adb install app/build/outputs/apk/debug/app-debug.apk`
2. Open the app → grant "Draw over other apps" permission when prompted
3. Navigate to **Settings → Accessibility → YouTube AI Assistant** and enable it
4. Tap "Start Assistant" in the app — verify the floating FAB appears
5. Open YouTube, play any video
6. Tap the floating FAB → verify it expands to the chat panel
7. Verify the chat panel header shows the detected video title & channel
8. Type a query like "Summarize this video" and send — verify a Gemini response streams back
9. Drag the FAB around the screen — verify smooth dragging
10. Collapse the chat, switch apps — verify the FAB persists

> [!NOTE]
> Full automated UI tests (Espresso/UI Automator) are impractical for overlay + accessibility service testing. Manual device testing is the standard approach for this class of app.

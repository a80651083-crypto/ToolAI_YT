# ✨ YouTube AI Assistant

A native Android app (Kotlin + Jetpack Compose) that overlays a **floating AI chat widget** on top of YouTube. It automatically detects the current video's title, channel, and playback timestamp via an AccessibilityService, then sends that context alongside your questions to Google's **Gemini API** for intelligent, context-aware answers.

---

## 🎯 Features

- **Floating Chat Widget** — Always-on-top draggable FAB that expands into a full chat panel
- **YouTube Context Awareness** — Automatically scrapes video title, channel name, and timestamp
- **Gemini AI Integration** — Streams responses in real-time using Google's Generative AI SDK
- **Material 3 Dark Theme** — Sleek glassmorphism UI with smooth animations
- **Minimal Footprint** — Scoped AccessibilityService that only monitors YouTube

## 🏗️ Architecture

```
┌─────────────┐     ┌────────────────────┐     ┌──────────────┐
│ MainActivity │────▶│ FloatingWidgetService│────▶│ FAB / Chat   │
└─────────────┘     └────────────────────┘     │   Panel (UI) │
                                                └──────┬───────┘
                                                       │
                                              ┌────────▼────────┐
                                              │  ChatViewModel   │
                                              └───┬─────────┬───┘
                                                  │         │
                                    ┌─────────────▼─┐   ┌───▼──────────────┐
                                    │ YouTubeContext │   │ GeminiRepository │
                                    │    Holder      │   │  (Streaming AI)  │
                                    └───────▲───────┘   └──────────────────┘
                                            │
                                 ┌──────────┴───────────┐
                                 │ YouTubeAccessibility  │
                                 │      Service          │
                                 └───────────────────────┘
```

## 📋 Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK 17+**
- **Android SDK** with API Level 35
- **Android device or emulator** running API 26+ (Android 8.0 Oreo)
- **Gemini API Key** — get one free at [aistudio.google.com/apikey](https://aistudio.google.com/apikey)

## 🚀 Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/AI_YouTube.git
cd AI_YouTube
```

### 2. Configure your API key

Add your Gemini API key to `local.properties` (this file is git-ignored):

```properties
sdk.dir=C:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk
GEMINI_API_KEY=your_gemini_api_key_here
```

### 3. Build

```bash
# Using Gradle wrapper
./gradlew assembleDebug

# APK output location:
# app/build/outputs/apk/debug/app-debug.apk
```

Or open the project in **Android Studio** and click ▶️ Run.

### 4. Install

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 📱 Device Setup

After installing, three permissions must be granted:

| # | Permission | How to Enable |
|---|-----------|---------------|
| 1 | **Display Over Other Apps** | Settings → Apps → YouTube AI Assistant → Display over other apps → Allow |
| 2 | **Accessibility Service** | Settings → Accessibility → YouTube AI Assistant → Enable |
| 3 | **Start the Assistant** | Open app → tap "Start Assistant" |

> ⚠️ **Note:** Android shows a security warning for accessibility permissions. This service is scoped **only** to the YouTube package and reads only video metadata.

## 🎮 Usage

1. Open the app and tap **"Start Assistant"** — a floating ✨ button appears
2. Switch to **YouTube** and play any video
3. Tap the floating button to expand the chat panel
4. The header displays the detected video title and timestamp
5. Ask anything — *"Summarize this video"*, *"Explain the concept discussed"*, etc.
6. Watch the AI response stream in real-time

## 🗂️ Project Structure

```
AI_YouTube/
├── app/
│   ├── build.gradle.kts          # App dependencies & config
│   ├── proguard-rules.pro        # ProGuard rules
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── res/
│       │   └── xml/accessibility_config.xml
│       └── java/com/aiytassist/
│           ├── MainActivity.kt
│           ├── data/
│           │   ├── ChatMessage.kt
│           │   ├── GeminiRepository.kt
│           │   ├── YouTubeContext.kt
│           │   └── YouTubeContextHolder.kt
│           ├── service/
│           │   ├── FloatingWidgetService.kt
│           │   └── YouTubeAccessibilityService.kt
│           ├── ui/
│           │   ├── ChatPanel.kt
│           │   ├── FloatingButton.kt
│           │   └── theme/Theme.kt
│           └── viewmodel/
│               └── ChatViewModel.kt
├── build.gradle.kts              # Root Gradle config
├── settings.gradle.kts           # Module settings
├── gradle.properties             # Build flags
└── local.properties              # API key (git-ignored)
```

## 🛠️ Tech Stack

| Category | Technology |
|----------|-----------|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| AI | Google Gemini (Generative AI SDK 0.9.0) |
| Concurrency | Kotlin Coroutines + StateFlow |
| Min SDK | API 26 (Android 8.0 Oreo) |
| Target SDK | API 35 |

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [Google Gemini API](https://ai.google.dev/) for the generative AI capabilities
- [Jetpack Compose](https://developer.android.com/jetpack/compose) for modern Android UI
- [Material Design 3](https://m3.material.io/) for the design system

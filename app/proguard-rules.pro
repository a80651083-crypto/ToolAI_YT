# Add project specific ProGuard rules here.
-keep class com.aiytassist.** { *; }
-keepclassmembers class * extends android.accessibilityservice.AccessibilityService { *; }

# Kotlin serialization
-keepattributes *Annotation*
-keepclassmembers class kotlinx.serialization.json.** { *; }

# Google Generative AI
-keep class com.google.ai.client.generativeai.** { *; }
-dontwarn com.google.ai.client.generativeai.**

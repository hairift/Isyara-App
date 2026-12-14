# Aturan ProGuard/R8 untuk ISYARA
-keepattributes *Annotation*
-keep class id.isyara.app.domain.model.** { *; }
-keep class id.isyara.app.data.lokal.entitas.** { *; }
-keep class com.google.mediapipe.** { *; }
-keep class com.google.ai.edge.litert.** { *; }
-keep class org.tensorflow.lite.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}

# Referensi opsional di dalam MediaPipe Tasks Vision yang tidak dipakai pada jalur Hand/Holistic
-dontwarn com.google.ai.edge.litertlm.**
-dontwarn com.google.mediapipe.proto.**
-dontwarn org.tensorflow.lite.**

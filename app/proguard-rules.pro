# Aturan ProGuard/R8 untuk ISYARA
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Model domain, entitas Room, & serialisasi JSON
-keep class id.isyara.app.domain.model.** { *; }
-keep class id.isyara.app.data.lokal.entitas.** { *; }
-keep class id.isyara.app.inti.visi.AnimasiIsyaratDto { *; }
-keep class id.isyara.app.inti.visi.FrameAnimasiDto { *; }
-keep class id.isyara.app.inti.ai.MetadataModelAi { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}

# MediaPipe Tasks Vision 1.3.0 & JNI native callbacks
-keep class com.google.mediapipe.** { *; }
-keepclassmembers class com.google.mediapipe.** { *; }

# Google Protobuf Lite (dibutuhkan MediaPipe GraphOptions & ResultProto saat R8 aktif)
-keep class com.google.protobuf.** { *; }
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite { *; }

# Google Flogger & ServiceLoader backend (dipanggil FluentLogger via refleksi di MediaPipe)
-keep class com.google.common.flogger.** { *; }
-keepnames class com.google.common.flogger.** { *; }
-keep class com.google.auto.value.** { *; }
-keep class com.google.android.datatransport.** { *; }

# LiteRT / TensorFlow Lite JNI
-keep class com.google.ai.edge.litert.** { *; }
-keep class org.tensorflow.lite.** { *; }

# Referensi opsional di dalam MediaPipe Tasks Vision yang tidak dipakai pada jalur Hand/Holistic
-dontwarn com.google.ai.edge.litertlm.**
-dontwarn com.google.mediapipe.proto.**
-dontwarn org.tensorflow.lite.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**

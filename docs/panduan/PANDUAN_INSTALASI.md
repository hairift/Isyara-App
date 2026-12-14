# Panduan Instalasi dan Pembangunan (PANDUAN_INSTALASI)

## 1. Prasyarat Lingkungan

- **JDK:** Java 17 atau Java 21 (Gradle `compileOptions` menargetkan JVM 17).
- **Android SDK:** Compile SDK 36, Target SDK 35, Min SDK 28 (Android 9.0 Pie ke atas, sesuai syarat MediaPipe Tasks Vision 1.3.0).
- **Python (opsional jika ingin melatih ulang model):** Python 3.11+ dengan `torch`, `tensorflow`, `mediapipe`, `scikit-learn`, `numpy`, `opencv-python`.

## 2. Menjalankan Build Aplikasi Android

```bash
git clone https://github.com/hairift/Isyara-App.git
cd Isyara-App

# Jalankan unit test lokal JVM
./gradlew testDebugUnitTest

# Bangun APK Debug
./gradlew assembleDebug

# Bangun APK Release
./gradlew assembleRelease
```

Berkas APK hasil kompilasi berada di `app/build/outputs/apk/debug/app-debug.apk` atau `app/build/outputs/apk/release/app-release.apk`.

## 3. Penandatanganan Rilis Play Store (Signing Configuration)

Repositori ini sengaja tidak menyimpan berkas `.jks` atau sandi keystore demi keamanan kredensial. Untuk menandatangani APK/AAB produksi pribadi:
1. Buat keystore menggunakan `keytool -genkey -v -keystore isyara-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias isyara`.
2. Simpan `isyara-release.jks` dan `keystore.properties` di luar repositori atau di folder yang diabaikan `.gitignore`.
3. Hubungkan konfigurasi `signingConfigs.create("release")` di `app/build.gradle.kts` dengan membaca variabel lingkungan atau `keystore.properties` sebelum menjalankan `./gradlew bundleRelease`.

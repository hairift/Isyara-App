# Deployment Model Offline di Android (`MODEL_DEPLOYMENT`)

## 1. Penempatan Aset Tanpa Kompresi

Dalam `app/build.gradle.kts`, opsi `noCompress += listOf("tflite", "task", "bin")` memastikan berkas biner model dapat dipetakan langsung ke memori (`MappedByteBuffer`) oleh Android `AssetFileDescriptor` tanpa dekompresi saat runtime:

- `app/src/main/assets/models/hand_landmarker.task`
- `app/src/main/assets/models/holistic_landmarker.task`
- `app/src/main/assets/models/bisindo_alfabet_statis.tflite`
- `app/src/main/assets/models/bisindo_alfabet_statis_meta.json`
- `app/src/main/assets/models/bisindo_kata_dinamis.tflite`
- `app/src/main/assets/models/bisindo_kata_dinamis_meta.json`

## 2. Runtime LiteRT

`MesinInferensiLiteRt.kt` memuat model menggunakan `com.google.ai.edge.litert:litert:1.4.2` (`InterpreterApi.create(buffer, options)`) dengan akselerasi `XNNPACK` dan `numThreads = 2`. Apabila pengguna berada dalam mode pesawat tanpa koneksi internet sama sekali, seluruh alur inferensi dan pembelajaran tetap berjalan normal.

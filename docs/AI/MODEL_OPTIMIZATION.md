# Optimasi Model dan Konversi LiteRT (`MODEL_OPTIMIZATION`)

Dokumen ini mencatat perbandingan ukuran model, akurasi, paritas keluaran terhadap Keras asal, dan latensi CPU untuk seluruh varian kuantisasi LiteRT.

## 1. Perbandingan Kuantisasi Model Statis Alfabet A-Z (`136 -> 26`)

| Varian | Ukuran Berkas | Akurasi Uji | Macro F1 | Latensi Rata-rata (CPU 2-thread) | Selisih Probabilitas Maks vs Keras | Paritas Kelas | Status di APK |
|---|---|---|---|---|---|---|---|
| **Float32** | `281.07 KB` | `0.9808` | `0.9786` | `0.043 ms` | `0.000001` | `100%` | Arsip `ml/models/` |
| **Float16** | `142.89 KB` | `0.9808` | `0.9786` | `0.032 ms` | `0.000449` | `100%` | Arsip `ml/models/` |
| **Dynamic INT8** | **`78.24 KB`** | `0.9808` | `0.9786` | **`0.032 ms`** | `0.061443` | **`100%`** | **Dipilih (`assets/models/bisindo_alfabet_statis.tflite`)** |

## 2. Perbandingan Kuantisasi Model Dinamis Kata (`[1, 60, 244] -> 10`)

| Varian | Ukuran Berkas | Akurasi Unseen | Macro F1 Unseen | Latensi Rata-rata (CPU 2-thread) | Selisih Probabilitas Maks vs Keras | Paritas Kelas | Status di APK |
|---|---|---|---|---|---|---|---|
| **Float32** | `940.46 KB` | `0.8667` | `0.8606` | `0.595 ms` | `0.000001` | `100%` | Arsip `ml/models/` |
| **Float16** | **`480.73 KB`** | `0.8667` | `0.8606` | `0.606 ms` | **`0.000911`** | **`100%`** | **Dipilih (`assets/models/bisindo_kata_dinamis.tflite`)** |
| **Dynamic INT8** | `257.38 KB` | `0.8667` | `0.8606` | `0.585 ms` | `0.046432` | `100%` | Arsip `ml/models/` |

## 3. Strategi Efisiensi Runtime di Android

1. **Resolusi Kamera & Frame Skipping:** CameraX memakai `640x480` dengan `STRATEGY_KEEP_ONLY_LATEST`, dan inferensi temporal dijalankan setiap 3 frame setelah penyangga 60 frame terisi minimal 18 frame agar suhu dan baterai gawai terjaga.
2. **Akselerasi XNNPACK:** `MesinInferensiLiteRt` mengaktifkan `setUseXNNPACK(true)` dan membatasi `numThreads = 2`.
3. **Total Jejak Aset Model Luring:**
   - `hand_landmarker.task`: `7,82 MB`
   - `holistic_landmarker.task`: `13,68 MB`
   - `bisindo_alfabet_statis.tflite`: `78,24 KB`
   - `bisindo_kata_dinamis.tflite`: `480,73 KB`
   - Total bundel AI luring sekitar `22 MB`, sangat ringan untuk penyimpanan ponsel Android modern.

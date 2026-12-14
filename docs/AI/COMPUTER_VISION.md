# Pipeline Computer Vision di ISYARA

## 1. Akuisisi Frame Real-Time dengan CameraX

CameraX dikonfigurasi pada `PengelolaKamera.kt` menggunakan resolusi analisis target `640x480` berformat `RGBA_8888` dan kebijakan `STRATEGY_KEEP_ONLY_LATEST`. Kebijakan ini memastikan jika prosesor sedang sibuk memproses frame sebelumnya, frame usang langsung dibuang sehingga antrean memori tidak menimbulkan lag kumulatif (*latency drift*).

## 2. Ekstraksi Landmark MediaPipe Tasks Vision (`1.3.0`)

ISYARA menggunakan dua bundel resmi MediaPipe yang dibundel luring di `app/src/main/assets/models/`:
1. `hand_landmarker.task` (mode statis alfabet): mendeteksi hingga 2 tangan (21 titik sendi per tangan) beserta label sisi (*Left/Right*).
2. `holistic_landmarker.task` (mode dinamis kata & kalimat): mendeteksi secara serentak:
   - **Pose tubuh bagian atas (12 titik):** bahu kiri/kanan (`11, 12`), siku (`13, 14`), pergelangan (`15, 16`), serta titik pangkal jari pose (`17..22`).
   - **Tangan kiri (21 titik)** dan **Tangan kanan (21 titik)**.
   - **Wajah (68 titik pilihan):** dipetakan dari indeks FaceMesh MediaPipe (garis rahang, alis, jembatan hidung, mata, dan bibir) untuk menangkap penanda non-manual.

## 3. Evaluasi Kondisi Lingkungan Kamera (Camera Accessibility)

Setiap frame diperiksa kualitasnya sebelum inferensi:
- **Luminansi:** Sampling piksel RGB untuk mendeteksi pencahayaan di bawah ambang `48/255`.
- **Keterdeteksian:** Memastikan minimal satu tangan terdeteksi valid.
- **Batas Bingkai:** Memeriksa apakah koordinat jari berada di dalam margin aman `[0.03 .. 0.97]` agar jari tidak terpotong di tepi layar.

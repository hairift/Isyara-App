# Arsitektur Sistem ISYARA

## 1. Gambaran Umum

ISYARA menerapkan **Clean Architecture + MVVM** dengan prinsip **Offline-First**. Seluruh logika pembelajaran, kamus, pelacakan kamera MediaPipe, inferensi LiteRT, dan ekspor MP4 Video Studio berjalan secara lokal di gawai Android tanpa ketergantungan pada API cloud.

```mermaid
flowchart TD
    UI["Lapisan Presentasi (Jetpack Compose + Material 3 Aksesibel)"] --> VM["ViewModel (StateFlow & Coroutines)"]
    VM --> UC["Domain Use Cases (Kotlin Murni)"]
    UC --> REPO["Kontrak Repositori (Interface)"]
    REPO --> DATA["Data Layer (Room SQLite + DataStore Preferences)"]
    VM --> CAM["CameraX (Preview + ImageAnalysis + VideoCapture)"]
    CAM --> MP["MediaPipe Tasks Vision (Hand & Holistic Landmarker)"]
    MP --> NORM["NormalisatorLandmark + PenyanggaSekuensTemporal"]
    NORM --> LITERT["MesinInferensiLiteRt (.tflite Luring)"]
    LITERT --> SMOOTH["PenghalusPrediksi + DekoderKalimatBisindo"]
    SMOOTH --> UI
    VM --> MEDIA["PengolahVideoStudio (Media3 Transformer + SRT + FileProvider)"]
```

## 2. Aliran Data Real-Time (`ISYARA LIVE`)

1. `CameraX ImageAnalysis` mengambil frame `RGBA_8888` beresolusi target `640x480` dengan strategi `STRATEGY_KEEP_ONLY_LATEST` agar antrean memori tidak menumpuk.
2. Luminansi rata-rata dihitung secara cepat (sampling tiap 64 piksel) untuk memberi peringatan pencahayaan gelap kepada pengguna.
3. Frame diputar sesuai orientasi sensor dan dicerminkan bila memakai kamera depan, lalu dikirim ke `EkstraktorLandmarkMediaPipe`.
4. `NormalisatorLandmark` mengubah titik koordinat mentah menjadi vektor fitur ternormalisasi (`136` fitur statis dua tangan atau `244` fitur holistik per frame ke dalam buffer 60 frame).
5. `MesinInferensiLiteRt` menjalankan berkas `.tflite` melalui XNNPACK di CPU lokal.
6. `PenghalusPrediksi` menerapkan *Exponential Moving Average* (EMA), konsistensi mayoritas jendela suara, ambang keyakinan, serta jeda duplikasi sebelum `DekoderKalimatBisindo` merangkai kalimat sementara di layar.

# Struktur Proyek ISYARA

```text
Isyara-App/
├── app/
│   ├── schemas/                          # Skema migrasi Room Database (JSON)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/
│       │   │   ├── data/                 # Aset koordinat animasi gerakan BISINDO (animasi_isyarat_bisindo.json)
│       │   │   └── models/               # Bundel MediaPipe .task, LiteRT .tflite, & metadata JSON
│       │   ├── java/id/isyara/app/
│       │   │   ├── IsyaraAplikasi.kt     # Application class Hilt & WorkManager
│       │   │   ├── AktivitasUtama.kt     # NavHost Compose & tema aksesibel dinamis
│       │   │   ├── inti/
│       │   │   │   ├── ai/               # MesinInferensiLiteRt, PenghalusPrediksi, DekoderKalimatBisindo
│       │   │   │   ├── desain/           # TemaIsyara, KomponenDasar, KomponenAnimasiIsyarat
│       │   │   │   ├── di/               # Modul Hilt (BasisData, Repositori)
│       │   │   │   ├── kamera/           # PengelolaKamera (CameraX)
│       │   │   │   ├── media/            # PengolahVideoStudio (Media3 Transformer & .srt)
│       │   │   │   ├── pekerja/          # Worker WorkManager verifikasi paket luring
│       │   │   │   └── visi/             # EkstraktorLandmarkMediaPipe, NormalisatorLandmark, RepositoriAnimasiIsyarat
│       │   │   ├── domain/
│       │   │   │   ├── model/            # Entitas domain murni (Materi, Kamus, Prediksi, Preferensi)
│       │   │   │   ├── repositori/       # Antarmuka kontrak repositori
│       │   │   │   └── usecase/          # Logika bisnis (Rekomendasi, Evaluasi Latihan, Kuis, Reset)
│       │   │   ├── data/
│       │   │   │   ├── lokal/            # IsyaraBasisData, Entitas Room, DAO, PengisiDataAwal, DataStore
│       │   │   │   └── repositori/       # Implementasi konkret repositori Room
│       │   │   └── fitur/
│       │   │       ├── onboarding/       # LayarSplash & LayarOnboarding
│       │   │       ├── beranda/          # LayarBeranda
│       │   │       ├── akademi/          # (lihat pembelajaran/)
│       │   │       ├── pembelajaran/     # LayarAkademi, LayarDetailMateri, LayarKuis, ViewModelPembelajaran
│       │   │       ├── kamus/            # LayarKamus luring
│       │   │       ├── kamera/           # LayarIsyaraLive, LayarLatihanAi, LayarVideoStudio, ViewModelKameraAi
│       │   │       ├── progres/          # LayarProgres & LayarRiwayat
│       │   │       ├── pengaturan/       # LayarAksesibilitas, LayarPengelolaLuring, LayarPengaturan
│       │   │       └── navigasi/         # RuteNavigasi & ViewModelUtama
│       │   └── res/                      # Ikon mipmap, drawable logo, strings, themes, XML FileProvider
│       ├── test/                         # Pengujian unit JVM (JUnit 4)
│       └── androidTest/                  # Pengujian UI Jetpack Compose
├── ml/
│   ├── datasets/                         # Skrip pengunduhan terverifikasi & alat koleksi data consent
│   ├── preprocessing/                    # Ekstraksi MediaPipe, normalisasi identik Kotlin, & ekspor animasi
│   ├── training/                         # Skrip eksperimen statis, dinamis, CTC+Beam Search, ekspor TFLite
│   ├── evaluation/                       # Laporan JSON metrik eksperimen & unit test Python
│   └── models/                           # Artefak .tflite FP32, FP16, dan INT8 hasil eksperimen
├── scripts/                              # Utilitas audit kontras WCAG 2.x & checksum rilis
└── docs/                                 # Dokumentasi lengkap Bahasa Indonesia (AI, Arsitektur, Panduan, Gambar)
```

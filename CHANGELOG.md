# Catatan Perubahan (CHANGELOG.md)

## [1.0.0] - 2026-12-14

### Fitur Utama
- Implementasi aplikasi Android Native Kotlin + Jetpack Compose dengan arsitektur Clean MVVM Offline-First (`Room`, `DataStore`, `Hilt`, `WorkManager`).
- Sistem desain aksesibel (`Deep Navy` dan `Royal Blue`) dengan mode Terang, Gelap, Kontras Tinggi, 3 mode buta warna (`Protanopia`, `Deuteranopia`, `Tritanopia`), skala teks dinamis, pengurangan animasi, serta umpan balik haptik non-audio.
- Modul **Akademi** lengkap mencakup tingkat Pemula, Menengah, dan Lanjut untuk BISINDO (serta pratinjau kurikulum SIBI terpisah), **Kamus Luring** dengan pencarian/favorit/riwayat, **Kuis Interaktif**, **Progres & Pencapaian**, serta **Pengelola Paket Luring**.
- Integrasi **CameraX + MediaPipe Tasks Vision (`1.3.0`) + LiteRT (`1.4.2`)** sepenuhnya offline untuk **AI Practice** dan **ISYARA LIVE** pada 26 huruf alfabet BISINDO A-Z serta 10 kata dinamis BISINDO.
- Modul **Video Studio** untuk merekam video bahasa isyarat dengan overlay subtitle langsung, suntingan subtitle, pengaturan posisi/ukuran/warna, ekspor MP4 lokal via **Media3 Transformer**, pembuatan berkas `.srt`, serta fitur berbagi.
- Pipeline penelitian Python ML di `ml/` mencakup perbandingan Random Forest, SVM, PyTorch MLP/LSTM/BiLSTM/GRU/Transformer Encoder, eksperimen CTC + Prefix Beam Search, serta konversi dan perbandingan kuantisasi LiteRT (Float32, Float16, Dynamic INT8).

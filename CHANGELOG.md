# Catatan Perubahan (CHANGELOG.md)

## [1.0.1] - 2026-12-14

### Perbaikan Kritis AI & MediaPipe
- Memperbaiki kegagalan inisialisasi `HandLandmarker` dan `HolisticLandmarker` (`"model pelacak tangan belum siap di perangkat"`) pada APK Release akibat stripping kelas refleksi R8 (`com.google.common.flogger.**`, `com.google.protobuf.**`, `GeneratedMessageLite`, `AutoValue`, `DataTransport`) di [app/proguard-rules.pro](app/proguard-rules.pro).
- Memperbarui [EkstraktorLandmarkMediaPipe.kt](app/src/main/java/id/isyara/app/inti/visi/EkstraktorLandmarkMediaPipe.kt) agar melakukan *pre-warm* pelacak tangan lebih awal, menurunkan ambang kepercayaan deteksi ke `0.35f`, menyediakan diagnostik galat logcat (`IsyaraMediaPipe`) secara jujur, menjaga lateralitas tangan kiri/kanan tidak terbalik saat inferensi, serta jatuh aman ke `HandLandmarker` bila `HolisticLandmarker` gagal di perangkat memori terbatas.
- Menyelaraskan proyeksi overlay titik sendi MediaPipe dengan skala `PreviewView.ScaleType.FILL_CENTER` di [LayarKameraDanLive.kt](app/src/main/java/id/isyara/app/fitur/kamera/LayarKameraDanLive.kt) dan memperbaiki pembacaan format piksel `ARGB_8888`/YUV di [PengelolaKamera.kt](app/src/main/java/id/isyara/app/inti/kamera/PengelolaKamera.kt).

### Peningkatan Visual Contoh & Animasi Gerakan BISINDO
- Mengekstrak koordinat pose nyata untuk **26 huruf alfabet A-Z** (MIT) dan **10 kata dinamis BISINDO** (16 keyframe per kata, CC BY-NC 4.0) ke [app/src/main/assets/data/animasi_isyarat_bisindo.json](app/src/main/assets/data/animasi_isyarat_bisindo.json) melalui [ekspor_animasi_isyarat.py](ml/preprocessing/ekspor_animasi_isyarat.py).
- Menambahkan komponen pemutar animasi interaktif [KomponenAnimasiIsyarat.kt](app/src/main/java/id/isyara/app/inti/desain/KomponenAnimasiIsyarat.kt) (poligon telapak + tulang jari anatomis, tubuh/kepala acuan, jejak gerakan, tombol putar/jeda, dan penggeser frame manual) di Detail Materi, Kamus Luring, Kuis Praktik Kamera, **AI Practice**, dan **ISYARA LIVE**.
- Merapikan pemenggalan teks tombol `Aksesibilitas` dan `Menengah` pada Beranda dan Akademi.

## [1.0.0] - 2026-12-14

### Fitur Utama
- Implementasi aplikasi Android Native Kotlin + Jetpack Compose dengan arsitektur Clean MVVM Offline-First (`Room`, `DataStore`, `Hilt`, `WorkManager`).
- Sistem desain aksesibel (`Deep Navy` dan `Royal Blue`) dengan mode Terang, Gelap, Kontras Tinggi, 3 mode buta warna (`Protanopia`, `Deuteranopia`, `Tritanopia`), skala teks dinamis, pengurangan animasi, serta umpan balik haptik non-audio.
- Modul **Akademi** lengkap mencakup tingkat Pemula, Menengah, dan Lanjut untuk BISINDO (serta pratinjau kurikulum SIBI terpisah), **Kamus Luring** dengan pencarian/favorit/riwayat, **Kuis Interaktif**, **Progres & Pencapaian**, serta **Pengelola Paket Luring**.
- Integrasi **CameraX + MediaPipe Tasks Vision (`1.3.0`) + LiteRT (`1.4.2`)** sepenuhnya offline untuk **AI Practice** dan **ISYARA LIVE** pada 26 huruf alfabet BISINDO A-Z serta 10 kata dinamis BISINDO.
- Modul **Video Studio** untuk merekam video bahasa isyarat dengan overlay subtitle langsung, suntingan subtitle, pengaturan posisi/ukuran/warna, ekspor MP4 lokal via **Media3 Transformer**, pembuatan berkas `.srt`, serta fitur berbagi.
- Pipeline penelitian Python ML di `ml/` mencakup perbandingan Random Forest, SVM, PyTorch MLP/LSTM/BiLSTM/GRU/Transformer Encoder, eksperimen CTC + Prefix Beam Search, serta konversi dan perbandingan kuantisasi LiteRT (Float32, Float16, Dynamic INT8).

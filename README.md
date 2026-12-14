<p align="center">
  <img src="docs/gambar/logo/logo_utama.png" width="144" alt="Logo Resmi ISYARA" />
</p>

<h1 align="center">ISYARA</h1>
<p align="center"><strong>Learn Sign. Connect Everyone.</strong></p>
<p align="center">Aplikasi Android Native Pembelajaran &amp; Penerjemah Bahasa Isyarat Berbasis AI, Computer Vision, dan Deep Learning yang <strong>100% Offline-First</strong> &amp; <strong>Accessibility-First</strong>.</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%209.0%2B%20(API%2028%2B)-1D4ED8?style=flat-square&logo=android&logoColor=white" alt="Android 9.0+" />
  <img src="https://img.shields.io/badge/Kotlin-2.2.20-0B1F3A?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.2.20" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-1D4ED8?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Vision-MediaPipe%20Tasks%201.3.0-0284C7?style=flat-square" alt="MediaPipe Tasks Vision 1.3.0" />
  <img src="https://img.shields.io/badge/Inference-LiteRT%201.4.2%20Offline-0F172A?style=flat-square" alt="LiteRT 1.4.2" />
  <img src="https://img.shields.io/badge/Training-Python%20%2B%20PyTorch-1E40AF?style=flat-square&logo=pytorch&logoColor=white" alt="Python PyTorch" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT%20(Code)%20%7C%20CC%20BY--NC%204.0%20(Weights)-0B1F3A?style=flat-square" alt="License" /></a>
  <a href="https://github.com/hairift/Isyara-App/releases"><img src="https://img.shields.io/badge/Release-v1.0.1-1D4ED8?style=flat-square" alt="Release v1.0.1" /></a>
</p>

---

## Ringkasan Proyek

**ISYARA** dibangun oleh **Muhammad Arif Triyana** sebagai produk aplikasi Android native untuk membantu pembelajaran bahasa isyarat sekaligus menjembatani komunikasi pengguna Tuli dengan keluarga, pendidik, dan masyarakat umum secara inklusif.

Berbeda dari sekadar aplikasi pendeteksi gambar alfabet tunggal, ISYARA memisahkan tata kelola AI secara bertahap dan jujur:
1. **Persepsi Visual Luring:** Ekstraksi titik koordinat tangan kiri, tangan kanan, pose tubuh bagian atas, dan wajah langsung di perangkat via CameraX dan MediaPipe Tasks Vision (`hand_landmarker.task` dan `holistic_landmarker.task`).
2. **Pengenalan Gestur Statis & Gerakan Dinamis Nyata:** Model LiteRT `.tflite` yang dibundel di perangkat dilatih langsung dari dataset BISINDO berlisensi jelas (`26` huruf alfabet statis `A-Z` serta `10` kata dinamis inti BISINDO).
3. **Pemrosesan Sekuens & Dekoding Transparan:** Dilengkapi *temporal sequence buffer* 60 frame, *prediction smoothing* anti-kedip, penanganan ketidakpastian berbasis ambang keyakinan (*confidence threshold*), dan dekoder kalimat. Model tidak pernah mengarang kata di luar kelas terlatih.
4. **Pemisahan Tegas BISINDO dan SIBI:** Versi 1 memfokuskan pelatihan model AI pada **BISINDO**, sedangkan **SIBI** disediakan sebagai pratinjau kurikulum konseptual terpisah dan **tidak pernah dicampur** dengan dataset BISINDO.

---

## Tangkapan Layar Aktual Aplikasi

Seluruh tangkapan layar berikut berasal langsung dari aplikasi **ISYARA** yang berjalan luring tanpa bergantung pada peladen cloud (layar `AI Practice`, `ISYARA LIVE`, dan `Video Studio` diambil langsung dari **perangkat Android fisik** kontributor dengan `v1.0.1` menunjukkan deteksi sendi tangan MediaPipe dan inferensi LiteRT `1 ms`, sedangkan layar modul lainnya diambil pada emulator Android API 36 mode pesawat).

| Splash Screen | Onboarding (3 Langkah) | Beranda Dashboard | Akademi BISINDO |
| :---: | :---: | :---: | :---: |
| <img src="docs/gambar/screenshot/01_splash.png" width="190" alt="Splash Screen ISYARA" /> | <img src="docs/gambar/screenshot/02_onboarding.png" width="190" alt="Onboarding Langkah 1" /> | <img src="docs/gambar/screenshot/03_beranda.png" width="190" alt="Beranda Dashboard" /> | <img src="docs/gambar/screenshot/04_akademi.png" width="190" alt="Akademi BISINDO" /> |

| Detail Materi | Kamus Luring (39 Entri) | AI Practice Kamera | ISYARA LIVE |
| :---: | :---: | :---: | :---: |
| <img src="docs/gambar/screenshot/05_materi_detail.png" width="190" alt="Detail Materi Pembelajaran" /> | <img src="docs/gambar/screenshot/06_kamus.png" width="190" alt="Kamus Luring" /> | <img src="docs/gambar/screenshot/07_ai_practice.png" width="190" alt="AI Practice" /> | <img src="docs/gambar/screenshot/08_isyara_live.png" width="190" alt="ISYARA LIVE" /> |

| Video Studio (Sign to Video) | Pengaturan Aksesibilitas | Progres, Level & XP | Pengaturan & Privasi |
| :---: | :---: | :---: | :---: |
| <img src="docs/gambar/screenshot/09_video_studio.png" width="190" alt="Video Studio Luring" /> | <img src="docs/gambar/screenshot/10_aksesibilitas.png" width="190" alt="Pengaturan Aksesibilitas" /> | <img src="docs/gambar/screenshot/11_progres.png" width="190" alt="Progres dan Pencapaian" /> | <img src="docs/gambar/screenshot/12_pengaturan.png" width="190" alt="Pengaturan dan Privasi" /> |

---

## Fitur Utama

- **Onboarding Inklusif:** Pilihan bahasa isyarat (BISINDO atau pratinjau SIBI), nama panggilan lokal, tema kontras, skala teks, mode buta warna, dan preferensi umpan balik haptik.
- **Beranda & Rekomendasi Belajar:** Ringkasan level XP, streak harian, kelanjutan materi terakhir, pintasan kamera AI, dan riwayat terjemahan terbaru.
- **Akademi & Detail Materi:** `13` modul kurikulum BISINDO (Pemula, Menengah, Lanjut) plus `1` modul pratinjau SIBI, dilengkapi **pemutar animasi sendi tangan & tubuh BISINDO nyata berbasis data** (`26` huruf A-Z dan `10` kata dinamis dengan kontrol putar/jeda & penggeser frame), tujuan pembelajaran, gerakan langkah demi langkah, dan catatan ekspresi non-manual.
- **Kamus Isyarat Luring (`39` Entri):** Pencarian kata lokal secara instan, filter kategori, pratinjau animasi gerakan di dialog detail, lencana dukungan AI kamera, penanda favorit, dan riwayat pencarian SQLite.
- **Kuis Evaluasi & Gamifikasi:** Kuis pilihan ganda berdasar tingkatan materi (disertai pratinjau animasi target pada soal praktik kamera), penghitungan XP, level, serta pembukaan lencana pencapaian.
- **AI Practice:** Latihan memperagakan 26 huruf alfabet BISINDO A-Z maupun 10 kata dinamis di depan kamera dilengkapi **panel Contoh Gerakan Target animasi** tepat di layar latihan, evaluasi tingkat keyakinan model, serta getar haptik saat target tercapai.
- **ISYARA LIVE (Real-Time Translation):** Penerjemahan langsung luring untuk 26 huruf A-Z dan 10 kata inti BISINDO dengan overlay titik sendi MediaPipe selaras rasio layar, indikator pelacakan kamera, penyangga sekuens temporal, penghalus prediksi (*smoothing*), penanda kata tidak pasti, tombol jeda/ulang/hapus/salin/simpan, dan panel bantu contoh gerakan.
- **Video Studio (Sign to Video):** Perekaman kamera depan/belakang dengan hitung mundur 3 detik, jeda/lanjut rekaman, resolusi HD 720p / Full HD 1080p, overlay subtitle langsung, suntingan manual teks & gaya/posisi subtitle, ekspor MP4 luring via **Media3 Transformer**, ekspor berkas `.srt`, serta tombol bagikan ke aplikasi lain.
- **Accessibility First:** Mode Terang, Gelap, Kontras Tinggi, 3 palet ramah buta warna (`Protanopia`, `Deuteranopia`, `Tritanopia`), skala huruf dinamis (`90%` sampai `150%`), opsi kurangi animasi, panduan posisi tangan/pencahayaan kamera, serta dukungan `TalkBack` dan label status berbasis ikon + teks + warna.
- **Privasi & Offline-First 100%:** Tidak ada akun wajib, tidak ada peladen cloud wajib, frame kamera diproses hanya di RAM lalu segera dibuang, dan tombol hapus seluruh data lokal tersedia di Pengaturan.

---

## Tumpukan Teknologi

| Lapisan | Teknologi |
|---|---|
| Bahasa & UI Android | Kotlin `2.2.20`, Jetpack Compose (Material 3, Navigation Compose) |
| Arsitektur & DI | Clean Architecture + MVVM, Coroutines, Flow, Hilt `2.57.2` |
| Penyimpanan Luring | Room + SQLite (`isyara_luring.db`), Preferences DataStore, WorkManager |
| Kamera & Pemrosesan Video | CameraX `1.6.2` (Preview, ImageAnalysis, VideoCapture), Media3 Transformer `1.11.1` |
| Persepsi Visual | MediaPipe Tasks Vision `1.3.0` (`HandLandmarker` & `HolisticLandmarker`) |
| Inferensi AI On-Device | LiteRT `1.4.2` (`InterpreterApi` + XNNPACK delegate) |
| Pelatihan & Riset ML | Python 3.11, PyTorch, TensorFlow/Keras (ekspor TFLite), Scikit-Learn, NumPy, Pandas |
| Pengujian | JUnit 4, AndroidX Compose UI Test, `unittest` Python, Skrip Audit Kontras WCAG 2.1 |

---

## Arsitektur Sistem & Pipeline AI

ISYARA memisahkan modul menjadi lapisan **Domain** (murni Kotlin), **Data** (Room & DataStore), **Inti** (Desain, CameraX, MediaPipe, Normalisator, LiteRT, Media3, DI), dan **Fitur** (Jetpack Compose screens & ViewModels).

```mermaid
flowchart LR
    CAM["CameraX ImageAnalysis"] --> MP["MediaPipe Tasks Vision (Hand/Holistic Landmarker)"]
    MP --> NORM["NormalisatorLandmark (136 Statis / 244 per Frame)"]
    NORM --> BUF["PenyanggaSekuensTemporal (60 Frame)"]
    BUF --> LITERT["MesinInferensiLiteRt (.tflite Luring via XNNPACK)"]
    LITERT --> SMOOTH["PenghalusPrediksi + Ambang Keyakinan"]
    SMOOTH --> DEC["DekoderKalimatBisindo (Glos -> Teks)"]
    DEC --> UI["ISYARA LIVE / AI Practice / Video Studio Subtitle"]
```

### Penjelasan Ringkas Peran Algoritma AI di ISYARA
- **Artificial Intelligence (AI), Machine Learning (ML), Deep Learning (DL), & Computer Vision (CV):** Computer Vision melalui MediaPipe mendeteksi titik koordinat sendi tangan, pose bahu/siku, dan wajah (`landmarker`). Titik koordinat ini bukan terjemahan; fitur koordinat yang dinormalisasi terhadap posisi kamera dan jarak bahu kemudian diklasifikasikan oleh algoritma Machine Learning dan Deep Learning. Detail edukatif lengkap tersedia di [`docs/AI/OVERVIEW_AI.md`](docs/AI/OVERVIEW_AI.md).
- **Klasifikasi Gestur Statis (`26` Alfabet BISINDO A-Z):** Menggunakan representasi vektor `136` dimensi invarian translasi/skala. Diuji pada Stratified 5-Fold CV memakai **Random Forest** (`0.9621`), **RBF SVM** (`0.9620`), **Keras MLP** (`0.9565`), dan **PyTorch MLP** (`0.9461`), lalu diekspor via Keras MLP dengan akurasi hold-out `98.08%`.
- **Klasifikasi Gerakan Dinamis (`10` Kata BISINDO):** Menggunakan urutan `60` frame berdimensi `244` (`pose + tangan kiri + tangan kanan + pose kecepatan`) dan diuji dengan pemisahan ketat berbasis penutur (**Signer-Independent Split**: latih `signer0..3`, validasi `signer4`, uji penutur baru `signer5..7`) pada **LSTM**, **BiLSTM**, **GRU**, dan **Transformer Encoder**. Arsitektur **Temporal Conv1D + Multi-Head Attention** beroperator murni `TFLITE_BUILTINS` diekspor menjadi model Float16 offline (`480.73 KB`).
- **Continuous Sign Recognition (CTC + Beam Search):** Eksperimen **BiLSTM-CTC** pada aliran gabungan kata membuktikan **Prefix Beam Search (`beam = 5`)** memangkas *Word Error Rate* menjadi `47.71%` dibanding `67.97%` pada *Greedy Decoding*, sekaligus membuktikan bahwa penerjemahan kalimat kontinu dunia nyata membutuhkan korpus kalimat kontinu asli.

---

## Ringkasan Dataset, Evaluasi Model, & Keterbatasan

| Tugas Model | Dataset & Lisensi Asal | Pemisahan Evaluasi | Metrik Terukur (Nyata) | Artefak Android `.tflite` |
|---|---|---|---|---|
| **Statis Alfabet BISINDO (26 Kelas)** | *BISINDO Hand Sign Detection Dataset* (`rhiosutoyo`, **MIT License**, `517/520` foto terdeteksi MediaPipe) | Stratified 5-Fold CV & Hold-out 20% (`n=104`) | Hold-out Acc `98.08%`, Macro F1 `0.9786` (Kelas M & N: `0.8889`, 24 huruf lain `1.00`) | `bisindo_alfabet_statis.tflite` (Dynamic INT8, `78.24 KB`, latensi CPU Python `0.032 ms`) |
| **Dinamis Kata BISINDO (10 Kelas)** | *WL-BISINDO 10-Class Keypoints* (`sigawari/wl-bisindo-10class`, **CC BY-NC 4.0**, 660 sekuens dari `signer0..7`) | **Signer-Independent:** Train `signer0..3` (`400`), Val `signer4` (`100`), Test `signer5..7` (`60`) | PyTorch GRU Unseen Acc `96.67%` (F1 `0.9666`); Transformer Unseen Acc `93.33%`; Model Ekspor Conv1D+MHA Android Unseen Acc `86.67%` (F1 `0.8606`) | `bisindo_kata_dinamis.tflite` (Float16, `480.73 KB`, latensi CPU Python `0.606 ms`) |

> **Batasan Jujur Sistem:** Model v1 baru mendukung **26 huruf alfabet BISINDO** dan **10 kata dinamis BISINDO** (`apa`, `belajar`, `hari`, `maaf`, `makan`, `saya`, `siapa`, `teman`, `terima_kasih`, `tuli`). Performa di atas diukur pada dataset sumber; akurasi kamera langsung di perangkat Android nyata lintas kondisi pencahayaan, latar belakang, dan penutur Tuli baru **belum tervalidasi di uji lapangan fisik skala luas**.

---

## Instalasi, Build Android, & Reproduksi Pelatihan Model

### A. Menjalankan atau Membuild Aplikasi Android
1. Pastikan **Android Studio / JDK 17** dan **Android SDK (`compileSdk 36`, `minSdk 28`)** terpasang.
2. Klon repositori ini:
   ```bash
   git clone https://github.com/hairift/Isyara-App.git
   cd Isyara-App
   ```
3. Jalankan unit test dan build APK:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug assembleRelease
   ```
   > **Catatan Konfigurasi:** Berkas [`app/build.gradle.kts`](app/build.gradle.kts) saat ini menggunakan `signingConfigs.getByName("debug")` untuk build pengujian lokal dan `lint { checkReleaseBuilds = false }`. Sebelum distribusi ke Play Store, siapkan keystore rilis terpisah di luar repositori sesuai [`SECURITY.md`](SECURITY.md).

### B. Mereproduksi Pipeline Data & Pelatihan AI (Python)
1. Pasang dependensi Python (`torch`, `tensorflow`, `mediapipe`, `scikit-learn`, `numpy`, `pandas`, `Pillow`).
2. Unduh dataset terverifikasi ke `ml/datasets/data_mentah/` (di-gitignore agar berkas mentah besar tidak masuk Git):
   ```bash
   python ml/datasets/unduh_dataset.py
   ```
3. Normalisasi fitur, ekspor animasi koordinat BISINDO, dan jalankan eksperimen:
   ```bash
   python ml/preprocessing/normalisasi_isyara.py
   python ml/preprocessing/ekspor_animasi_isyarat.py
   python ml/training/latih_statis_alfabet.py
   python ml/training/eksperimen_pytorch_dinamis.py
   python ml/training/ekspor_keras_dinamis.py
   ```
4. Verifikasi pengujian unit Python dan audit kontras UI:
   ```bash
   python -u ml/evaluation/uji_pipeline_ml.py
   python scripts/verifikasi_kontras.py
   ```

---

## Struktur Proyek & Peta Dokumentasi

Lihat bagan lengkap repositori pada [`docs/STRUKTUR_PROYEK.md`](docs/STRUKTUR_PROYEK.md). Seluruh dokumentasi tersedia lengkap dalam Bahasa Indonesia:

- **Perencanaan & Arsitektur:** [`docs/PERENCANAAN_PROYEK.md`](docs/PERENCANAAN_PROYEK.md) | [`docs/arsitektur/ARSITEKTUR_SISTEM.md`](docs/arsitektur/ARSITEKTUR_SISTEM.md) | [`docs/DATABASE.md`](docs/DATABASE.md) | [`docs/ROADMAP.md`](docs/ROADMAP.md)
- **Dokumentasi AI & ML:** [`docs/AI/OVERVIEW_AI.md`](docs/AI/OVERVIEW_AI.md) | [`docs/AI/COMPUTER_VISION.md`](docs/AI/COMPUTER_VISION.md) | [`docs/AI/MACHINE_LEARNING.md`](docs/AI/MACHINE_LEARNING.md) | [`docs/AI/DEEP_LEARNING.md`](docs/AI/DEEP_LEARNING.md) | [`docs/AI/DATASET_RESEARCH.md`](docs/AI/DATASET_RESEARCH.md) | [`docs/AI/ALGORITMA_MODEL.md`](docs/AI/ALGORITMA_MODEL.md) | [`docs/AI/TRAINING_PIPELINE.md`](docs/AI/TRAINING_PIPELINE.md) | [`docs/AI/MODEL_EVALUATION.md`](docs/AI/MODEL_EVALUATION.md) | [`docs/AI/MODEL_OPTIMIZATION.md`](docs/AI/MODEL_OPTIMIZATION.md) | [`docs/AI/MODEL_DEPLOYMENT.md`](docs/AI/MODEL_DEPLOYMENT.md) | [`docs/AI/KETERBATASAN_AI.md`](docs/AI/KETERBATASAN_AI.md)
- **Panduan & QA:** [`docs/panduan/PANDUAN_INSTALASI.md`](docs/panduan/PANDUAN_INSTALASI.md) | [`docs/panduan/PANDUAN_PENGGUNA.md`](docs/panduan/PANDUAN_PENGGUNA.md) | [`docs/panduan/PANDUAN_KOLEKSI_DATA.md`](docs/panduan/PANDUAN_KOLEKSI_DATA.md) | [`docs/aksesibilitas/PANDUAN_AKSESIBILITAS.md`](docs/aksesibilitas/PANDUAN_AKSESIBILITAS.md) | [`docs/PENGUJIAN.md`](docs/PENGUJIAN.md)
- **Tata Kelola:** [`CHANGELOG.md`](CHANGELOG.md) | [`CONTRIBUTING.md`](CONTRIBUTING.md) | [`SECURITY.md`](SECURITY.md) | [`PRIVACY.md`](PRIVACY.md) | [`NOTICE.md`](NOTICE.md) | [`LICENSE`](LICENSE)

---

## Roadmap Berikutnya

Detail lengkap tersedia di [`docs/ROADMAP.md`](docs/ROADMAP.md). Prioritas utama pengembangan pasca-`v1.0.1`:
1. Koleksi dataset kalimat BISINDO kontinu bersama komunitas penutur Tuli menggunakan skrip persetujuan partisipan [`ml/datasets/alat_koleksi_data.py`](ml/datasets/alat_koleksi_data.py).
2. Evaluasi FPS, suhu, konsumsi memori, dan akurasi kamera langsung di perangkat Android fisik beragam spesifikasi.
3. Ekspansi model LiteRT ke 50+ frasa harian serta pengayaan video demonstrasi per kata di kamus luring.

---

## Lisensi, Kontributor, & Kredit Dataset

- **Pemilik & Kontributor Tunggal:** **Muhammad Arif Triyana** (`hairift@gmail.com`)
- **Lisensi Kode Sumber:** [MIT License](LICENSE) berlaku untuk kode sumber Android, skrip pelatihan Python, desain antarmuka, dan dokumentasi ISYARA.
- **Pemisahan Lisensi Aset Pihak Ketiga (lihat [`NOTICE.md`](NOTICE.md)):**
  - *BISINDO Hand Sign Detection Dataset* oleh Rhio Sutoyo: **MIT License**.
  - *WL-BISINDO 10-Class Keypoints* (`sigawari/wl-bisindo-10class`, turunan korpus WL-BISINDO BINUS University): **CC BY-NC 4.0** (bobot model dinamis bawaan hanya untuk penggunaan edukasi dan non-komersial kecuali dilatih ulang pada korpus berlisensi komersial).
  - *MediaPipe Tasks Vision & Asset Bundles* oleh Google LLC: **Apache License 2.0**.
  - *Ikon UI:* Google Material Symbols / Icons (**Apache License 2.0**).

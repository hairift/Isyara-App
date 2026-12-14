# Perencanaan Proyek ISYARA

**Aplikasi Pembelajaran dan Penerjemah Bahasa Isyarat Berbasis AI, Computer Vision, dan Deep Learning (Offline-First)**

- **Nama Aplikasi:** ISYARA
- **Tagline:** Learn Sign. Connect Everyone.
- **Pemilik Proyek & Kontributor:** Muhammad Arif Triyana (`hairift@gmail.com`)
- **Repositori:** `https://github.com/hairift/Isyara-App`
- **Platform Target:** Android Native (Min SDK 28 / Android 9.0, Target SDK 35 / Android 15)
- **Bahasa Isyarat Utama (v1):** BISINDO (Bahasa Isyarat Indonesia), dengan arsitektur siap ekspansi untuk SIBI dan bahasa isyarat lainnya.

---

## 1. Analisis Kebutuhan

Komunikasi antara komunitas Tuli dan masyarakat dengar di Indonesia masih sering terkendala oleh minimnya penguasaan bahasa isyarat di ruang publik, sekolah, layanan kesehatan, maupun lingkungan kerja. Sebagian besar aplikasi di pasaran memiliki salah satu dari tiga keterbatasan berikut:
1. Hanya berfokus pada pengenalan alfabet statis (A-Z) dari foto tunggal, sehingga tidak membantu komunikasi percakapan nyata.
2. Bergantung penuh pada API cloud untuk inferensi video, sehingga gagal bekerja di area tanpa koneksi internet dan berisiko terhadap privasi video pengguna.
3. Mengasumsikan sudut pandang pengguna dengar saja tanpa aksesibilitas visual, navigasi ramah TalkBack, maupun fitur perekaman video komunikasi bagi pengguna Tuli.

ISYARA dibangun untuk menjawab kebutuhan ganda tersebut:
- **Kebutuhan Edukasi:** Menyediakan jalur belajar terstruktur (Pemula, Menengah, Lanjut), kamus luring yang kaya informasi variasi isyarat, latihan berbasis kamera dengan umpan balik terukur, serta kuis dan pelacakan progres.
- **Kebutuhan Komunikasi Inklusif:** Menyediakan penerjemah isyarat real-time (`ISYARA LIVE`) yang sepenuhnya berjalan lokal (offline), serta `Video Studio` untuk merekam pesan bahasa isyarat lengkap dengan subtitle yang dapat disunting dan diekspor ke MP4 agar mudah dibagikan kepada keluarga atau masyarakat luas.

---

## 2. Analisis Target Pengguna

| Segmen Pengguna | Kebutuhan Utama | Konteks Penggunaan |
|---|---|---|
| **Pengguna Tuli dan Penutur BISINDO** | Alat bantu komunikasi cepat dengan lawan bicara dengar, perekaman pesan video bersubtitle (`Video Studio`), antarmuka visual yang bebas ketergantungan audio. | Transaksi harian, komunikasi keluarga, diskusi kerja atau kelas, pembuatan konten edukatif. |
| **Pemelajar Pemula (Dengar)** | Pembelajaran bertahap dari alfabet, angka, salam, hingga kosakata dasar, kamus pencarian cepat, dan latihan kamera yang memberi koreksi posisi tangan. | Belajar mandiri di rumah atau di perjalanan tanpa internet. |
| **Keluarga dengan Anggota Tuli** | Materi komunikasi sehari-hari (keluarga, waktu, aktivitas harian), latihan rutin harian, serta alat bantu komunikasi dua arah. | Komunikasi rutin di rumah dan kegiatan keluarga. |
| **Guru, Pendidik, dan SLB** | Kurikulum terstruktur (Pemula-Lanjut), pemahaman perbedaan BISINDO dan SIBI, alat demonstrasi visual di kelas, dan evaluasi kuis. | Ruang kelas inklusif dan pelatihan guru. |
| **Masyarakat Umum dan Layanan Publik** | Kamus cepat kata dasar (terima kasih, maaf, apa, siapa, di mana) dan mode terjemahan instan di gawai tanpa kuota data. | Rumah sakit, loket pelayanan publik, transportasi. |

---

## 3. User Persona

### Persona 1: Raka (24 tahun, Pengguna Tuli, Desainer Grafis di Bandung)
- **Latar Belakang:** Menggunakan BISINDO sejak remaja sebagai bahasa utama. Sering kesulitan berkomunikasi cepat dengan klien atau petugas layanan publik yang tidak memahami isyarat.
- **Frustrasi:** Aplikasi terjemahan daring lambat saat sinyal buruk dan memaksa mengunggah video wajah ke server pihak ketiga.
- **Tujuan di ISYARA:** Menggunakan `ISYARA LIVE` saat bertemu orang baru untuk kosakata dasar yang didukung, serta menggunakan `Video Studio` untuk merekam pesan berdurasi 10-30 detik dengan subtitle yang rapi dan kontras tinggi untuk dikirim ke grup keluarga atau rekan kerja.

### Persona 2: Dinda (20 tahun, Mahasiswi Pendidikan Khusus)
- **Latar Belakang:** Sedang mempelajari dasar-dasar BISINDO untuk program pengabdian masyarakat bersama komunitas Tuli lokal.
- **Frustrasi:** Materi tersebar di media sosial tanpa struktur, sulit mencari arti kata secara cepat saat offline, dan tidak tahu apakah posisi jarinya saat berlatih sudah benar.
- **Tujuan di ISYARA:** Mengikuti Learning Path dari Tingkat Pemula, mengecek kamus saat praktik lapangan, dan berlatih alfabet A-Z serta kosakata inti menggunakan `AI Practice`.

### Persona 3: Ibu Sari (46 tahun, Orang Tua Anak Tuli, Penjual Kue)
- **Latar Belakang:** Memiliki keterbatasan penglihatan ringan (membutuhkan teks berukuran besar dan kontras tinggi) dan ingin lancar berkomunikasi dengan putrinya menggunakan kosakata rumah tangga sehari-hari.
- **Frustrasi:** Tombol aplikasi terlalu kecil, banyak istilah teknis bahasa Inggris, dan animasi yang membingungkan.
- **Tujuan di ISYARA:** Mengaktifkan mode teks besar dan kontras tinggi di pengaturan aksesibilitas, lalu belajar kategori Salam dan Keluarga setiap pagi selama 10 menit.

---

## 4. User Journey

### Alur A: Pengenalan & Aksesibilitas Awal (Onboarding)
1. Pengguna membuka aplikasi (`SplashScreen`).
2. Pengguna masuk ke `Onboarding` untuk memilih preferensi bahasa isyarat aktif (`BISINDO` sebagai bahasa utama v1; informasi perbedaan `SIBI` ditampilkan transparan), menyesuaikan ukuran teks, tema (Terang/Gelap/Kontras Tinggi), serta mode buta warna sejak langkah pertama.
3. Preferensi disimpan lokal ke `DataStore`, lalu pengguna diarahkan ke `Beranda` (Dashboard) tanpa wajib login atau koneksi internet.

### Alur B: Belajar dan Berlatih Kamera (Learning -> Practice -> Quiz)
1. Dari `Beranda` atau `Akademi`, pengguna memilih modul (misalnya: *Alfabet BISINDO* atau *Kosakata Inti Harian*).
2. Pada layar `Detail Materi`, pengguna membaca tujuan pembelajaran, langkah gerakan tangan, catatan ekspresi non-manual, variasi regional, dan ilustrasi vektor posisi tangan.
3. Pengguna menekan **Latihan Kamera**, membuka `AI Practice`, melihat panduan jarak dan pencahayaan serta overlay kerangka tangan MediaPipe secara real-time, lalu melakukan gestur hingga skor keyakinan melewati ambang batas terkalibrasi.
4. Setelah menguasai beberapa materi, pengguna mengikuti `Kuis` (pilihan ganda visual, tebak gestur, dan praktik kamera) yang mencatat XP, streak, dan pencapaian ke database `Room`.

### Alur C: Penerjemahan Real-Time (`ISYARA LIVE`) dan `Video Studio`
1. Pengguna membuka tab `ISYARA LIVE`, kamera aktif menampilkan preview beserta status deteksi tangan/pose dan metrik keyakinan model.
2. Pengguna memperagakan alfabet atau urutan kata BISINDO yang didukung oleh model luring.
3. `TemporalWindowBuffer` mengumpulkan urutan landmark 60 frame, menjalankan model `LiteRT`, menstabilkan prediksi melalui `PredictionSmoother` dan deduplikasi, lalu merangkai token kata menjadi draf kalimat di area subtitle bawah. Prediksi dengan keyakinan rendah ditandai jelas sebagai *belum pasti*.
4. Jika pengguna ingin membuat video pesan, pengguna membuka `Video Studio`, merekam video dengan subtitle langsung di layar, menyunting teks subtitle setelah rekaman berhenti, mengatur posisi/ukuran/warna/latar subtitle, lalu mengekspor video MP4 dengan subtitle tertanam (burn-in overlay via `Media3 Transformer` atau `MediaCodec` lokal) ke penyimpanan perangkat atau membagikannya.

---

## 5. Daftar Fitur dan Prioritas

| Prioritas | Modul | Fitur Utama | Status Target v1 |
|---|---|---|---|
| **P0 (Inti)** | Fondasi & Offline | Arsitektur Clean MVVM, Room DB, DataStore, Navigation Compose, tanpa ketergantungan API eksternal | Penuh & teruji |
| **P0 (Inti)** | Design & Aksesibilitas | Palet Deep Navy/Royal Blue, Light/Dark, High Contrast, Mode Buta Warna (Protanopia/Deuteranopia/Tritanopia), skala teks dinamis, TalkBack semantics, feedback visual dan haptik | Penuh & teruji |
| **P0 (Inti)** | Computer Vision & AI Offline | CameraX + MediaPipe Holistic (`hand_landmarker` + `holistic_landmarker`), ekstraksi & normalisasi landmark konsisten, model LiteRT Statis (26 huruf BISINDO A-Z) & Dinamis (10 kata BISINDO WL-BISINDO), decoding temporal + smoothing | Penuh & teruji pada kelas terdukung |
| **P0 (Inti)** | ISYARA LIVE | Preview kamera, overlay landmark, kontrol Jeda/Ulang/Hapus/Salin/Rekam/Simpan, indikator confidence dan status belum pasti, subtitle langsung di bagian bawah | Penuh |
| **P0 (Inti)** | Pembelajaran & Kamus | Dashboard, Learning Path (Pemula, Menengah, Lanjut), detail materi dengan panduan langkah gerakan, Kamus dengan pencarian, kategori, favorit, riwayat pencarian, AI Practice, Kuis | Penuh & teruji |
| **P1 (Komunikasi)** | Video Studio | Rekam kamera depan/belakang, flip, flash, hitung mundur, pause/resume, resolusi, kustomisasi subtitle (posisi, warna, ukuran, latar), sunting subtitle, preview & ekspor MP4 lokal bersubtitle, share sheet | Penuh (offline via Media3 Transformer) |
| **P1 (Retensi)** | Progress & Gamifikasi | XP, Level, Daily Challenge, Learning Streak, Pencapaian (Achievement), statistik latihan | Penuh |
| **P1 (Pengelolaan)** | Offline Manager & Settings | Status ukuran paket model & materi lokal, manajemen cache/penghapusan riwayat & data pengguna, kebijakan privasi lokal, mekanisme opsional pengecekan pembaruan model | Penuh |
| **P2 (Ekspansi)** | Backend Opsional & SIBI | Spesifikasi skema backend FastAPI + PostgreSQL opsional untuk sinkronisasi/pembaruan katalog model di masa depan, serta modul ekstensi SIBI yang terpisah | Terdokumentasi & siap integrasi (tidak memblokir offline) |

---

## 6. Analisis Sistem Bahasa Isyarat: BISINDO vs SIBI

ISYARA memisahkan **BISINDO** dan **SIBI** secara ketat pada tingkat data, kurikulum, dan arsitektur model agar tidak terjadi pencampuran label maupun tata bahasa.

| Aspek | BISINDO (Bahasa Isyarat Indonesia) | SIBI (Sistem Isyarat Bahasa Indonesia) |
|---|---|---|
| **Sifat Linguistik** | Bahasa alami komunitas Tuli Indonesia dengan struktur tata bahasa visual tersendiri (topik-komentar, penanda non-manual). | Sistem isyarat buatan yang mengkodekan tata bahasa baku Bahasa Indonesia lisan secara kata-per-kata beserta imbuhan (awalan/akhiran). |
| **Penggunaan Tangan** | Banyak isyarat alfabet dan kosakata menggunakan dua tangan secara simetris maupun asimetris (contoh huruf A, B, D, G, K, M, N, R, S, T, W, Y). | Umumnya alfabet jari menggunakan satu tangan (mirip ASL fingerspelling) dan menggunakan imbuhan manual seperti *me-*, *ber-*, *-kan*, *-an*. |
| **Peran Ekspresi Non-Manual** | Sangat krusial untuk kalimat tanya, negasi, intensitas, dan emosi (gerakan alis, kepala, mulut). | Relatif lebih terikat pada urutan kata Bahasa Indonesia baku. |
| **Variasi Regional** | Memiliki variasi dialek antardaerah (misalnya Jakarta, Yogyakarta, Banten, Makassar, Medan). | Lebih seragam di lingkungan Sekolah Luar Biasa (SLB) formal. |
| **Konsekuensi Teknis di ISYARA** | Model wajib mendukung **dua tangan + pose tubuh atas + landmark wajah** (bukan satu tangan saja). Decoder kalimat tidak boleh memaksakan tata bahasa imbuhan Bahasa Indonesia secara paksa dari urutan glos mentah. | Membutuhkan kamus glos dan kelas imbuhan terpisah (`me-`, `-kan`, `-an`). |

**Keputusan v1:** BISINDO ditetapkan sebagai bahasa isyarat utama pada ISYARA v1. Arsitektur domain menggunakan entitas `BahasaIsyaratId` (`BISINDO`, dan cadangan `SIBI` untuk fase lanjutan) sehingga aset, kamus, materi, dan model AI selalu terikat secara eksplisit pada bahasa isyarat asalnya. Tidak ada klaim dukungan penuh seluruh dialek BISINDO di v1; setiap layar dan dokumentasi menyebutkan secara jujur cakupan kelas terlatih serta varian regional datasetnya.

---

## 7. Arsitektur Sistem

Aplikasi mengadopsi **Clean Architecture + MVVM** dengan pemisahan lapisan yang jelas antara UI, Domain, Data, Vision/AI, dan Media:

```
+-------------------------------------------------------------------+
|                        PRESENTATION (UI)                          |
|  Jetpack Compose (Material 3 Kustom) + Navigation Compose + A11y  |
|  fitur: onboarding, beranda, akademi, kamus, latihan_ai,          |
|         isyara_live, video_studio, progres, aksesibilitas,        |
|         pengaturan, pengelola_luring                            |
+---------------------------------+---------------------------------+
                                  | Immutable UiState & Flow
+---------------------------------v---------------------------------+
|                          DOMAIN LAYER                             |
|  Entitas & Model Domain (Materi, Kosakata, Prediksi, Progres)     |
|  Use Case (KelolaProgres, TerjemahkanUrutan, EvaluasiLatihan)     |
|  Kontrak Repository (Interface murni Kotlin)                      |
+---------------------------------+---------------------------------+
                                  |
+---------------------------------v---------------------------------+
|                           DATA LAYER                              |
|  Room Database + SQLite (Materi, Kosakata, Favorit, Riwayat, XP)  |
|  DataStore Preferences (Aksesibilitas, Tema, Bahasa, Privasi)     |
|  Pre-populated Offline Seed Assets + WorkManager Opsional         |
+---------------------------------+---------------------------------+
                                  |
+---------------------------------v---------------------------------+
|                    CORE: CAMERA, VISION, AI & MEDIA               |
|  CameraX (Preview + ImageAnalysis + VideoCapture)                 |
|  MediaPipe HolisticLandmarker / HandLandmarker (Offline .task)    |
|  LandmarkNormalizer (identik bit-per-bit dengan pipeline Python)  |
|  TemporalWindowBuffer (60 frame) -> LiteRT Interpreter/Compiled   |
|  PredictionSmoother + ConfidenceGate + DecoderKalimatBisindo      |
|  Media3 Transformer + SubtitleOverlayRenderer (MP4 Offline)       |
+-------------------------------------------------------------------+
```

### Struktur Modul & Paket

Struktur folder repositori mengikuti tata letak yang terorganisir:
- `app/` : Aplikasi Android utama, konfigurasi Gradle Kotlin DSL, Hilt Application, `NavHost`, tema & desain sistem, fitur UI (`fitur/*`), lapisan domain (`domain/*`), lapisan data (`data/*`), inti (`inti/*`: kamera, visi, ai, aksesibilitas, media, basisdata, desain).
  *Catatan arsitektural:* Untuk menjaga efisiensi kompilasi pada mesin berkapasitas CPU terbatas serta kelancaran build tanpa overhead sinkronisasi belasan subproyek Gradle secara paralel, pemisahan paket Clean Architecture (`inti.*`, `domain.*`, `data.*`, `fitur.*`) diterapkan secara disiplin dengan kontrak dependensi satu arah pada satu modul `:app` (atau pemisahan paket berlapis yang terverifikasi oleh unit test arsitektur), sementara modul Python ML terisolasi di `ml/`.
- `ml/` : Pipeline penelitian & pelatihan Python (`datasets/`, `preprocessing/`, `training/`, `evaluation/`, `export/`, `models/`).
- `docs/` : Dokumentasi lengkap berbahasa Indonesia (`AI/`, `arsitektur/`, `aksesibilitas/`, `panduan/`, `gambar/logo/`, `gambar/screenshot/`).
- `scripts/` : Utilitas verifikasi aksesibilitas kontras, pengumpulan dataset persetujuan partisipan, dan pembuatan checksum rilis.

---

## 8. Arsitektur AI dan Pemilihan Algoritma

Setiap pilihan teknologi pada lapisan AI didasarkan pada alasan teknis yang terukur:

| Tahap Pipeline | Teknologi / Algoritma Terpilih | Alasan Teknis Pemilihan |
|---|---|---|
| **Visual Perception** | MediaPipe `HolisticLandmarker` (`holistic_landmarker.task`) & `HandLandmarker` (`hand_landmarker.task`) | Ekstraksi gabungan 21 titik tangan kiri, 21 titik tangan kanan, 12 titik pose tubuh bagian atas (bahu, siku, pergelangan, ujung jari), dan 68 titik wajah relevan dalam satu pass lokal, sehingga menangkap tangan dan penanda non-manual sekaligus tanpa mengirim piksel ke server. |
| **Normalisasi Fitur** | Pusat titik tengah bahu & penskalaan jarak antarbahu (untuk urutan holistik) serta relatif pergelangan & skala panjang telapak (untuk alfabet tangan) | Menghilangkan ketergantungan posisi kamera, jarak pengguna terhadap lensa, serta proporsi tubuh pengguna yang berbeda-beda. |
| **Static Gesture Recognition (A-Z)** | Perbandingan terukur antara **Random Forest**, **Linear/RBF SVM**, **MLP Landmark**, dan **1D/Spatial CNN Landmark** pada fitur MediaPipe 2-tangan (126D) + jarak antarujung jari | Untuk input koordinat terstruktur berdimensi rendah (126 fitur), MLP / SVM / 1D-CNN jauh lebih ringan (< 200 KB) dan lebih tahan terhadap perubahan latar belakang dibanding CNN citra RGB penuh (MobileNet/EfficientNet). Model terbaik berdasarkan F1-score dan latensi diekspor ke `.tflite` untuk LiteRT. |
| **Dynamic Gesture Recognition (10 Kata BISINDO)** | Perbandingan terukur antara **LSTM**, **BiLSTM**, **GRU**, dan **Transformer Encoder** (masing-masing dilatih dari awal pada urutan 60 frame landmark terinterpolasi + fitur kecepatan temporal `dx, dy`) | Membandingkan mekanisme rekurensi searah (`LSTM`, `GRU`), dua arah (`BiLSTM`), dan atensi diri (`Transformer Encoder`) secara adil pada split **Signer-Independent** (uji pada `signer5..signer7` yang belum pernah dilihat saat training). |
| **Continuous Sign Recognition (CSR)** | **BiLSTM / Temporal Conv + CTC Loss + Prefix Beam Search Decoder** | Melatih pengenalan urutan kontinu tanpa batas pemotongan kata manual antarframe. Karena belum tersedianya korpus kalimat kontinu BISINDO publik beranotasi frame-by-frame, eksperimen CTC dievaluasi secara jujur pada rangkaian urutan gabungan *sign-stream* dari sampel uji yang tidak tumpang tindih serta didokumentasikan keterbatasannya. |
| **Sentence Translation & Post-Decoding** | `PredictionSmoother` (EMA + jendela suara mayoritas), ambang keyakinan terkalibrasi, penekan duplikasi (`Cooldown`), dan `DecoderKalimatBisindo` berbasis glos + penanda ketidakpastian | Mencegah kedipan teks tiap frame, menjaga agar aplikasi tidak mengarang kata yang tidak diperagakan, serta menandai prediksi dengan keyakinan rendah secara transparan. |
| **Inference Runtime Offline** | **LiteRT** (`com.google.ai.edge.litert:litert:1.4.2`) | Format `.tflite` berjejak memori kecil, mendukung eksekusi native ARM64/x86_64 tanpa koneksi internet dan dapat membandingkan varian Float32, Float16, maupun kuantisasi dinamis INT8. |

---

## 9. Perencanaan Database Lokal (Room + DataStore)

### Room Database (`IsyaraBasisData`)
1. **`entitas_materi`** (`id`, `judul`, `kategori`, `tingkat`, `bahasa_isyarat`, `deskripsi`, `tujuan_pembelajaran`, `langkah_gerakan_json`, `catatan_non_manual`, `contoh_penggunaan`, `target_gestur_kode`, `urutan`, `durasi_menit`, `selesai`).
2. **`entitas_kamus`** (`id`, `kata`, `kategori`, `bahasa_isyarat`, `arti`, `variasi_regional`, `contoh_kalimat`, `panduan_visual`, `kode_model_didukung`, `favorit`, `terakhir_dilihat`).
3. **`entitas_riwayat_pencarian`** (`id`, `kueri`, `waktu_epoch`).
4. **`entitas_progres_kuis`** (`id`, `judul_kuis`, `tingkat`, `skor_persen`, `jumlah_benar`, `jumlah_soal`, `waktu_epoch`).
5. **`entitas_pencapaian`** (`id`, `judul`, `deskripsi`, `target_nilai`, `nilai_saat_ini`, `terbuka`, `waktu_terbuka`).
6. **`entitas_riwayat_terjemahan`** (`id`, `teks_glos`, `teks_kalimat`, `rata_confidence`, `sumber_layar`, `waktu_epoch`).
7. **`entitas_video_rekaman`** (`id`, `judul`, `jalur_berkas_mp4`, `jalur_subtitle_srt`, `durasi_ms`, `lebar`, `tinggi`, `waktu_epoch`).
8. **`entitas_paket_luring`** (`id`, `nama_paket`, `jenis`, `versi`, `ukuran_byte`, `jalur_aset`, `terpasang`, `terakhir_diperbarui`).

### DataStore (`PreferensiPengguna`)
- Status selesai onboarding (`sudah_onboarding`).
- Bahasa isyarat aktif (`BISINDO` default, `SIBI` ditandai sebagai pratinjau kurikulum).
- Tema visual (`SISTEM`, `TERANG`, `GELAP`, `KONTRAS_TINGGI`).
- Mode buta warna (`NORMAL`, `PROTANOPIA`, `DEUTERANOPIA`, `TRITANOPIA`).
- Skala ukuran font (`1.0f` hingga `1.6f`).
- Preferensi haptik sebagai pengganti feedback suara (`getar_umpan_balik`).
- Pengaturan privasi (`simpan_riwayat_otomatis`, `tampilkan_overlay_landmark`, `gunakan_akselerasi_perangkat`).
- Streak harian & XP (`total_xp`, `streak_hari`, `tanggal_latihan_terakhir`, `target_harian_menit`).

---

## 10. Perencanaan UI/UX & Arah Desain (Design Read)

Mengacu pada prinsip desain sistem aplikasi edukasi yang bersih, Apple-inspired dalam kejelasan hierarki spasial tanpa meniru produk lain secara mentah, serta sesuai standar `antislop`:

> **Design Read:** Reading this as: aplikasi edukasi & alat komunikasi inklusif berbahasa Indonesia untuk pengguna Tuli dan pemelajar BISINDO, in a calm utilitarian-humanist blue visual language, dial `ENERGY 1 / RHYTHM 2 / MOTION 1`.

- **Palet Warna Terkendali (R-29):**
  - Core 1: **Deep Navy** (`#0B1F3A` pada terang / `#071324` permukaan gelap utama) - otoritas keterbacaan teks utama dan header kamera.
  - Core 2: **Royal Blue** (`#1D4ED8` terang / `#60A5FA` gelap) - aksi primer (tombol utama, indikator aktif).
  - Core 3: **Soft Blue / Sky Tint** (`#DBEAFE` terang / `#162B4D` gelap) - permukaan fokus dan pengelompokan halus.
  - Aksen Terukur: **Cerulean Sky** (`#0284C7`) - satu aksen terukur untuk titik status aktif dan sorotan kemajuan belajar.
  - Netral Dingin: **Cool Neutral Slate** (`#F8FAFC`, `#F1F5F9`, `#E2E8F0`, `#475569`, `#0F172A`) dan **White** (`#FFFFFF`).
- **Alasan Setiap Pilihan Visual (R-31):**
  - *Mengapa palet biru sejuk dengan latar putih bersih?* Memberikan kontras tinggi (`>= 4.5:1`) dan ketenangan visual bagi pengguna yang berinteraksi lama dengan teks, instruksi gerakan tangan, dan umpan kamera langsung, tanpa gradien pelangi atau efek neon.
  - *Mengapa RHYTHM 2?* Beranda menonjolkan satu titik fokus utama (kartu lanjut belajar atau akses cepat ke ISYARA LIVE), kamus memakai daftar pencarian cepat yang padat informasi, sedangkan kamera LIVE dan Video Studio menggunakan tata letak layar penuh dengan panel kendali bawah berlatar gelap solid agar subtitle selalu terbaca.
  - *Mengapa MOTION 1?* Transisi fokus hanya pada umpan balik status yang fungsional (pergantian kata terdeteksi, kemajuan bar latihan, dan perubahan status tab) dengan tetap menghormati pengaturan reduksi gerak dan tidak memakai animasi dekoratif berlebihan.
  - *Mengapa tanpa emoji sebagai ikon?* Seluruh ikon menggunakan vektor Material Symbols Rounded yang dipadukan dengan label teks eksplisit agar tidak membingungkan pembaca layar (`TalkBack`) dan menghindari kesan generik.

---

## 11. Perencanaan Aksesibilitas (Accessibility First)

1. **Aksesibilitas Visual:**
   - Seluruh pasangan warna terverifikasi memenuhi rasio kontras WCAG AA (`>= 4.5:1` teks normal, `>= 3.0:1` teks besar dan batas komponen).
   - Tersedia 4 skema warna aksesibel: Normal, High Contrast (hitam/putih/biru tegas dengan border `2.dp`), serta palet aman buta warna (Protanopia, Deuteranopia, Tritanopia) yang **tidak pernah mengandalkan warna saja** untuk membedakan status (selalu didampingi ikon + label teks seperti *Yakin*, *Perlu Ulang*, *Tidak Terdeteksi*).
   - Pengaturan skala teks dinamis dan dukungan pembesaran font sistem tanpa pemotongan teks (`maxLines` fleksibel dan kontainer gulir).
2. **Dukungan Pembaca Layar (`TalkBack`) & Navigasi:**
   - `Modifier.semantics` lengkap (`contentDescription`, `stateDescription`, `heading()`, `liveRegion = LiveRegionMode.Polite` untuk hasil prediksi subtitle baru).
   - Ukuran target sentuh minimal `48.dp x 48.dp` untuk semua tombol interaktif.
   - Navigasi satu tingkat yang jelas tanpa ketergantungan gesture rumit (cubit/gesek tersembunyi).
3. **Aksesibilitas Tuli (Deaf-Centered):**
   - Seluruh umpan balik aplikasi 100% visual dan haptik opsional (`HapticFeedback`), tidak pernah bergantung pada bunyi notifikasi.
   - Pada mode kamera (`AI Practice`, `ISYARA LIVE`, `Video Studio`), sistem menampilkan panduan posisi tangan dalam bingkai, peringatan pencahayaan rendah berbasis luminansi frame nyata, serta status terdeteksi/hilangnya landmark tangan dan wajah secara langsung.

---

## 12. Strategi Offline-First dan Privasi

- **100% Lokal Secara Bawaan:** Database kurikulum, kamus, model MediaPipe `.task`, dan model klasifikasi `.tflite` dibundel di APK (`app/src/main/assets/`). Semua fitur (baca materi, kamus, latihan AI, kuis, `ISYARA LIVE`, `Video Studio`, progres) berjalan tanpa internet dan teruji dalam mode pesawat.
- **Privasi Kamera:** Frame kamera diproses di memori RAM (`ImageProxy` ditutup langsung setelah ekstraksi landmark) dan tidak pernah disimpan atau dikirim ke jaringan. Video hanya direkam dan disimpan secara lokal ketika pengguna menekan tombol rekam di `Video Studio`.
- **Kontrol Data Pengguna:** Halaman Pengaturan menyediakan tombol penghapusan riwayat pencarian, riwayat terjemahan, maupun reset penuh data lokal dalam satu ketukan yang terkonfirmasi.

---

## 13. Evaluasi Lisensi dan Hak Kekayaan Intelektual (Bagian 23)

Pemilik proyek ini adalah **Muhammad Arif Triyana**. Sesuai prinsip integritas lisensi, proyek memisahkan lisensi **kode sumber** dari lisensi **dataset/model pihak ketiga**:

1. **Lisensi Dependensi Utama (Android & Python):**
   - Jetpack Compose, AndroidX, CameraX, Room, Media3: **Apache License 2.0**.
   - MediaPipe Tasks Vision & Model `.task` resmi Google: **Apache License 2.0**.
   - LiteRT & TensorFlow: **Apache License 2.0**.
   - Hilt: **Apache License 2.0**.
   - PyTorch, Scikit-learn, NumPy, Pandas: **BSD-3-Clause**.
   - Konsekuensi: Seluruh dependensi mengizinkan distribusi open-source maupun komersial selama pemberitahuan hak cipta dan teks lisensi dipertahankan.
2. **Lisensi Dataset yang Digunakan:**
   - *Indonesian Sign Language (BISINDO) Hand Sign Detection Dataset* (`rhiosutoyo`, 520 foto A-Z): **MIT License** (mengizinkan penggunaan bebas, modifikasi, dan komersial dengan atribusi).
   - *WL-BISINDO 10-Class Preprocessed Keypoints* (`sigawari/wl-bisindo-10class`, turunan `AceKinnn/WL-BISINDO`): **CC BY-NC 4.0** (mewajibkan atribusi dan **membatasi penggunaan hanya untuk non-komersial**, termasuk bobot model yang dilatih darinya).
   - *Mendeley BISINDO Non-Manual Markers* (`10.17632/yzhzkzbnmw.3`): **CC BY 4.0** (mendukung komersial dengan atribusi; dicatat sebagai referensi dataset penelitian).
3. **Rekomendasi & Keputusan Lisensi Proyek:**
   - **Kode Sumber ISYARA** (seluruh file Kotlin, Python training scripts, desain antarmuka, dan dokumentasi oleh Muhammad Arif Triyana): Direkomendasikan menggunakan **MIT License** (atau Apache-2.0) untuk membuka kolaborasi riset & portofolio, sementara **berkas bobot model `.tflite` yang dilatih dari `sigawari/wl-bisindo-10class`** disertai file `NOTICE.md` dan atribusi eksplisit **CC BY-NC 4.0 (Non-Komersial)**!
   - *Catatan bagi Pemilik (Muhammad Arif Triyana):* Apabila suatu saat aplikasi akan dikomersialkan secara penuh (misalnya di Play Store berbayar atau layanan komersial), model dinamis 10-kata perlu dilatih ulang menggunakan korpus berlisensi **CC BY 4.0 / MIT / rekaman mandiri** (seperti `yzhzkzbnmw.3` atau dataset rekaman mandiri menggunakan skrip koleksi ISYARA) agar bebas dari batasan `NC` (Non-Commercial). Keputusan akhir kepemilikan tetap berada di tangan pemilik proyek.

---

## 14. Risiko Teknis dan Mitigasi

| Risiko | Dampak | Mitigasi Nyata |
|---|---|---|
| Ketidakcocokan normalisasi fitur antara Python dan Android | Prediksi model di APK kacau meski akurasi validasi di Python tinggi | Ekstrak & normalisasi seluruh fitur langsung dari koordinat mentah MediaPipe menggunakan spesifikasi matematis tunggal yang identik dan diuji parity-nya di Python maupun Kotlin unit test. |
| Terbatasnya jumlah signer & kelas dataset BISINDO publik | Model tidak mengenali kata di luar kosakata terlatih atau turun akurasinya pada signer baru | Gunakan split ketat berbasis signer (`Signer-Independent`), tampilkan batasan kelas yang didukung secara jujur di UI, gunakan threshold keyakinan + smoothing, serta sediakan skrip koleksi data resmi. |
| Latensi inferensi tinggi pada gawai kelas menengah | Preview kamera patah-patah saat menjalankan MediaPipe + LiteRT | Jalankan `ImageAnalysis` dengan `STRATEGY_KEEP_ONLY_LATEST`, resolusi analisis terukur (640x480), inferensi model landmark 1D ringan di dispatcher latar belakang, dan ukur latensi model kuantisasi vs Float32. |
| Render subtitle MP4 di `Video Studio` gagal pada beberapa codec | Ekspor video macet atau subtitle tidak muncul | Gunakan `androidx.media3:media3-transformer` dengan `OverlayEffect` (`TextOverlay` terkalibrasi) beserta fallback penyimpanan video mentah + file `.srt` lokal agar pengguna tidak pernah kehilangan rekaman. |

---

## 15. Timeline Pengembangan Bertahap

1. **Tahap 1 (Audit & Perencanaan):** Audit repo, riset BISINDO/SIBI, audit dataset & lisensi, penyusunan `PERENCANAAN_PROYEK.md` & `DATASET_RESEARCH.md`.
2. **Tahap 2 (Fondasi & Desain):** Konfigurasi Gradle Kotlin DSL, Clean Architecture, Hilt, Room, DataStore, Branding Logo (Nano Banana), Design System & Tema Aksesibel.
3. **Tahap 3 (Layar & Pembelajaran Offline):** Splash, Onboarding, Beranda, Learning Path, Detail Materi, Kamus, Kuis, Progres, Pengaturan Aksesibilitas & Offline Manager.
4. **Tahap 4 (Computer Vision & AI Pipeline):** Pengunduhan dataset terverifikasi, ekstraksi landmark MediaPipe, eksperimen perbandingan model Statis & Dinamis + CTC/Beam Search, evaluasi metrik (F1, Confusion Matrix, WER/SER, Latensi, Ukuran), ekspor `.tflite` ke `assets/`.
5. **Tahap 5 (Integrasi Kamera, ISYARA LIVE & Video Studio):** CameraX + MediaPipe Holistic + LiteRT engine luring, smoothing & decoding kalimat, serta Video Studio + ekspor MP4 bersubtitle.
6. **Tahap 6 (QA, Dokumentasi & Rilis GitHub):** Unit test Kotlin + Python, Build APK Debug/Release, uji emulator & pengambilan screenshot nyata, penulisan seluruh dokumentasi Bahasa Indonesia, README, GitHub About & Release.

---

## 16. Definition of Done

Proyek dinyatakan selesai apabila seluruh kriteria berikut terpenuhi berdasarkan hasil eksekusi nyata (bukan asumsi):
- Repositori diaudit dan direncanakan secara terdokumentasi (`PERENCANAAN_PROYEK.md`, `DATASET_RESEARCH.md`).
- Seluruh layar utama dan alur pengguna berfungsi tanpa tombol mati dan memiliki state Loading, Kosong, serta Error.
- Database Room dan DataStore menyimpan data serta preferensi aksesibilitas sepenuhnya offline.
- Model AI statis (26 huruf BISINDO) dan dinamis (10 kata BISINDO) dilatih dari dataset nyata berlisensi jelas dengan pemisahan berbasis signer, dievaluasi secara kuantitatif, dan dikonversi ke LiteRT `.tflite`.
- Pipeline CameraX + MediaPipe + LiteRT terkompilasi dan terintegrasi pada layar `AI Practice`, `ISYARA LIVE`, dan `Video Studio`.
- Pengujian unit (Kotlin & Python), analisis lint/kompilasi, serta pembangunan APK (`assembleDebug` / `assembleRelease`) berhasil diverifikasi.
- Seluruh dokumentasi Bahasa Indonesia, aset logo, tangkapan layar aplikasi nyata (jika emulator berhasil dijalankan) atau catatan jujur keterbatasan perangkat, serta publikasi ke `hairift/Isyara-App` terverifikasi.

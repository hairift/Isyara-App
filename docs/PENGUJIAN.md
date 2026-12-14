# Dokumentasi Pengujian & Quality Assurance (`PENGUJIAN`)

Dokumen ini merangkum seluruh strategi, cakupan skenario, serta hasil pengujian aktual yang telah dijalankan pada repositori **ISYARA** per pembaruan `v1.0.1`. Seluruh hasil yang tercantum di bawah ini bersumber langsung dari eksekusi aktual di lingkungan pengembangan dan emulator Android (`QuranKu_AVD`, Android 16 / API 36, `x86_64`) tanpa angka fiktif.

---

## 1. Ringkasan Eksekusi Pengujian Terbaru

| Kategori Uji | Perintah Eksekusi | Cakupan | Status Aktual |
|---|---|---|---|
| **Unit Test Android (JVM)** | `.\gradlew.bat testDebugUnitTest --offline` | 8 pengujian inti Kotlin (`UjiUnitIsyara`) | **8/8 Lolos** (`0 gagal`, `0 dilewati`, durasi `1.083 d`) |
| **Unit Test Pipeline ML (Python)** | `python -u ml/evaluation/uji_pipeline_ml.py` | 4 pengujian normalisasi, TFLite inference, CTC Beam Search | **4/4 Lolos** (`0 gagal`, durasi `0.997 d`) |
| **Audit Kontras Aksesibilitas** | `python scripts/verifikasi_kontras.py` | 15 pasangan warna WCAG 2.x (Terang, Gelap, Kontras Tinggi, Buta Warna) | **15/15 PASS** (teks min `6.70:1`, batas UI `4.76:1`) |
| **Uji Runtime MediaPipe & LiteRT (`androidTest`)** | `am instrument -w -e class ...#ujiInisialisasiMediaPipeDanLiteRtSertaAnimasiLuring` | Verifikasi aset 36 animasi BISINDO, 2 model `.tflite`, dan inisialisasi+deteksi `HandLandmarker` di Android | **1/1 Lolos** (`OK (1 test)`, durasi `14.547 d`) |
| **UI Test Compose (`v1.0.0` Batch + Terisolasi)** | `am instrument -w -e class id.isyara.app.UjiAntarmukaIsyara` | 4 skenario Compose UI (`UjiAntarmukaIsyara`) | **3/4 Lolos** batch (1 timeout teardown CPU), **1/1 Lolos** rerun terisolasi (`40.213 d`) |
| **Verifikasi MediaPipe pada APK Release (R8)** | Instalasi `app-release.apk` (`v1.0.1`) + `adb logcat -d -s IsyaraMediaPipe AndroidRuntime:E` | Memastikan aturan R8 tidak menghapus kelas refleksi Flogger/Protobuf MediaPipe | **Lolos:** `IsyaraMediaPipe: HandLandmarker berhasil dimuat secara luring.`, `0 crash` |

---

## 2. Pengujian Unit Android (`UjiUnitIsyara.kt`)

Berkas uji: [`app/src/test/java/id/isyara/app/UjiUnitIsyara.kt`](file:///d:/Project-Kuliah/Isyara-App/app/src/test/java/id/isyara/app/UjiUnitIsyara.kt).

| Nama Uji | Fungsionalitas yang Diverifikasi | Status |
|---|---|---|
| `ujiNormalisasiStatisInvarianTranslasiDanSkala` | Menjamin normalisasi 136 fitur tangan statis identik terhadap pergeseran posisi kamera dan penskalaan jarak tangan (`tol = 1e-3f`). | Lolos |
| `ujiNormalisasiHolistikMempertahankanTanganKosongSebagaiNol` | Memvalidasi normalisasi bahu-sentris `244` dimensi per frame serta mempertahankan slot tangan yang tidak terdeteksi tetap bernilai `0f` tanpa menghasilkan angka liar. | Lolos |
| `ujiPenyanggaSekuensTemporalResamplingDanKapasitas` | Menguji kapasitas buffer 60 frame (`PenyanggaSekuensTemporal`) beserta resampling linier agar sekuens `>= 18` frame dapat diolah konsisten menjadi tensor `[60 * 244]`. | Lolos |
| `ujiPenghalusPrediksiMencegahJitterDanDuplikasi` | Memastikan prediksi ragu diabaikan, token hanya terfinalisasi setelah stabil pada jendela suara mayoritas, dan cooldown mencegah pengulangan ganda dalam masa jeda. | Lolos |
| `ujiDekoderKalimatDanCtcBeamSearch` | Memvalidasi penyusunan kalimat dari glos (`Saya belajar`, `Siapa teman?`) serta dekoding CTC Prefix Beam Search (`[A, blank, A, B] -> ["A", "A", "B"]`). | Lolos |
| `ujiUseCaseRekomendasiDanEvaluasiLatihan` | Menguji pemisahan bahasa BISINDO vs SIBI pada rekomendasi belajar, evaluasi target AI Practice (`skorPersen = 84`), dan kalkulasi level XP. | Lolos |
| `ujiBangunSoalKuisDanSkor` | Memverifikasi pembangkitan soal kuis luring dari kamus lokal beserta validitas 4 opsi dan indeks kunci jawaban. | Lolos |
| `ujiAsetAnimasiBisindoLengkapDanValid` | Memastikan `assets/data/animasi_isyarat_bisindo.json` lengkap memuat 36 kelas (`26` huruf A-Z dan `10` kata dinamis minimal 12 keyframe). | Lolos |

---

## 3. Pengujian Pipeline AI & TFLite Python (`uji_pipeline_ml.py`)

Berkas uji: [`ml/evaluation/uji_pipeline_ml.py`](file:///d:/Project-Kuliah/Isyara-App/ml/evaluation/uji_pipeline_ml.py).

| Nama Uji | Verifikasi | Status |
|---|---|---|
| `test_invariansi_normalisasi_statis` | Memastikan implementasi normalisasi Python (`normalisasi_isyara.py`) identik invarian translasi/skala dan menghasilkan vektor `(136,)`. | Lolos |
| `test_normalisasi_holistik_tangan_kosong_nol` | Memastikan keluaran vektor `(244,)` dan indeks tangan kiri kosong (`[24:66]`) tetap `0.0` (paritas logika dengan Kotlin). | Lolos |
| `test_ctc_beam_search_dan_wer` | Memverifikasi `decode_ctc_beam_search` dan fungsi jarak Levenshtein `jarak_edit` bekerja presisi. | Lolos |
| `test_berkas_tflite_android_siap_inferensi` | Memuat langsung aset produksi `app/src/main/assets/models/bisindo_alfabet_statis.tflite` (`26` output softmax) dan `bisindo_kata_dinamis.tflite` (`10` output softmax) via `tf.lite.Interpreter` + XNNPACK dan memverifikasi probabilitas berjumlah `~1.0`. | Lolos |

---

## 4. Pengujian Antarmuka Jetpack Compose (`UjiAntarmukaIsyara.kt`)

Berkas uji: [`app/src/androidTest/java/id/isyara/app/UjiAntarmukaIsyara.kt`](file:///d:/Project-Kuliah/Isyara-App/app/src/androidTest/java/id/isyara/app/UjiAntarmukaIsyara.kt).

| Nama Uji | Skenario | Catatan Hasil |
|---|---|---|
| `ujiLayarAksesibilitasMenampilkanModeButaWarna` | Merender `LayarAksesibilitas` dan memastikan pratinjau indikator ramah buta warna serta opsi `Kontras Tinggi` tampil. | **Lolos** (eksekusi batch) |
| `ujiBerandaMenampilkanFokusDanAksi` | Merender `LayarBeranda` (`Arif`, `50 XP`), memverifikasi kartu materi rekomendasi, dan mengklik kartu `ISYARA LIVE`. | Pada eksekusi batch 4 uji, asersi lolos namun timeout saat teardown `ActivityScenario.close()` (`PAUSED -> DESTROYED`) akibat beban CPU emulator (`swiftshader_indirect`). Pada eksekusi ulang terisolasi, lolos penuh (`OK (1 test)`, `40.213 d`). |
| `ujiKamusDanAksesibilitasMenampilkanKonten` | Merender `LayarKamus` offline dan memastikan label `BELAJAR` serta lencana dukungan AI kamera tampil. | **Lolos** (eksekusi batch) |
| `ujiAlurOnboardingTigaLangkah` | Menjalankan alur 3 langkah Onboarding (`Lanjutkan` x2 -> `Masuk ke ISYARA`) sampai callback selesai terpanggil. | **Lolos** (eksekusi batch) |

---

## 5. Audit Aksesibilitas Kontras Warna (`verifikasi_kontras.py`)

Audit otomatis dengan rumus luminansi relatif WCAG 2.1 pada skrip [`scripts/verifikasi_kontras.py`](file:///d:/Project-Kuliah/Isyara-App/scripts/verifikasi_kontras.py) menghasilkan status **PASS untuk seluruh 15 kombinasi utama**:
- **Mode Terang:** Teks utama di atas permukaan `#0B1F3A` pada `#FFFFFF` (`16.52:1`), tombol Royal Blue (`#FFFFFF` pada `#1D4ED8`, `6.70:1`), lencana status Sukses (`8.30:1`), Peringatan (`8.15:1`), Galat (`8.20:1`), dan batas komponen (`4.76:1`, min `3.0:1`).
- **Mode Gelap:** Teks utama `#F8FAFC` pada Deep Navy `#071324` (`17.80:1`) dan tombol primer (`7.32:1`).
- **Mode Kontras Tinggi:** Putih murni `#FFFFFF` pada Hitam `#000000` (`21.00:1`).
- **Mode Buta Warna:** Protanopia/Deuteranopia (biru `#1E3A8A` pada `#DBEAFE`, `8.49:1`) dan Tritanopia (teal `#115E59` pada `#CCFBF1`, `6.73:1`).

---

## 6. Pengujian APK Release & Mode Pesawat pada Emulator

- **Target Uji (`v1.0.1`):** `app/build/outputs/apk/release/app-release.apk` (`R8 minification & resource shrinking` aktif, `lint.checkReleaseBuilds=false` pada konfigurasi build luring).
- **Ukuran & Checksum (`v1.0.1`):** `124.432.966` byte | SHA-256: `07D326F9D84F93B0C6DDFF23C57A20E807824FE14620F288239EDCE6CE2B5490`.
- **Verifikasi R8 & MediaPipe (`v1.0.1`):** Pada peluncuran `app-release.apk` di emulator API 36, `logcat` mengonfirmasi `IsyaraMediaPipe: HandLandmarker berhasil dimuat secara luring.` tanpa `NoClassDefFoundError` atau crash.
- **Verifikasi Perangkat Android Fisik (`v1.0.1`):** Uji langsung oleh kontributor pada ponsel Android nyata membuktikan pelacakan 21 titik sendi tangan MediaPipe tergambar tepat di atas jari pengguna serta inferensi LiteRT berjalan dengan latensi terukur **`1 ms`** (mendeteksi gestur huruf `A` dengan keyakinan `100%` pada `AI Practice` dan `ISYARA LIVE`, serta huruf `C` pada `Video Studio Luring`). Bukti tangkapan layar aktual perangkat fisik disimpan di [`07_ai_practice.png`](file:///d:/Project-Kuliah/Isyara-App/docs/gambar/screenshot/07_ai_practice.png), [`08_isyara_live.png`](file:///d:/Project-Kuliah/Isyara-App/docs/gambar/screenshot/08_isyara_live.png), dan [`09_video_studio.png`](file:///d:/Project-Kuliah/Isyara-App/docs/gambar/screenshot/09_video_studio.png).
- **Verifikasi Tangkapan Layar Emulator (`v1.0.0` Mode Pesawat):** Layar non-kamera lainnya dirender dalam mode pesawat ke [`docs/gambar/screenshot/`](file:///d:/Project-Kuliah/Isyara-App/docs/gambar/screenshot) tanpa galat `AndroidRuntime:E`.

### Keterbatasan yang Ditemukan Saat Pengujian
1. **Perangkat Keras Kamera Emulator (`QuranKu_AVD`):** AVD hanya menyediakan kamera belakang emulasi (`hw.camera.front = none`), sehingga `PengelolaKamera.kt` otomatis melakukan *fallback* ke lensa belakang pada emulator. Pada perangkat Android fisik nyata, kamera depan, overlay MediaPipe, dan inferensi `1 ms` sudah terbukti berfungsi.
2. **Saturasi `media.swcodec` Saat Perpindahan Cepat Layar Kamera di Emulator CPU:** Perpindahan beruntun antara Video Studio -> Beranda -> ISYARA LIVE dalam selang beberapa detik di emulator render software menyebabkan `media.swcodec` menyentuh beban CPU tinggi sementara (`ANR` pada sistem emulator saat pengujian stres berurutan); peluncuran langsung `ISYARA LIVE` berjalan normal tanpa crash Java.
3. **Evaluasi AI Lanjutan:** Seluruh metrik akurasi menyeluruh (`98.08%` statis & `86.67%` LiteRT / `96.67%` GRU dinamis *unseen-signer*) terukur pada dataset riset publik (`rhiosutoyo` MIT & `sigawari/wl-bisindo-10class` CC BY-NC 4.0). Uji perangkat fisik sejauh ini memverifikasi berfungsinya pelacakan MediaPipe serta pengenalan huruf `A` dan `C`; evaluasi lintas 26 huruf, 10 kata dinamis, variasi pencahayaan, dan penutur Tuli secara massal tetap menjadi agenda fase validasi lapangan lanjutan.

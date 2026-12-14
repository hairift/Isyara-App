# Evaluasi Model AI ISYARA (`MODEL_EVALUATION`)

Seluruh angka di dokumen ini berasal langsung dari eksekusi skrip evaluasi pada repositori (`ml/training/latih_statis_alfabet.py`, `ml/training/eksperimen_pytorch_dinamis.py`, dan `ml/training/ekspor_keras_dinamis.py`) tanpa angka fiktif maupun manipulasi split.

---

## 1. Evaluasi Model Gestur Statis: Alfabet BISINDO A-Z (MIT)

- **Dataset:** *BISINDO Hand Sign Detection Dataset* (`rhiosutoyo`, Lisensi MIT).
- **Cakupan Deteksi MediaPipe HandLandmarker:** `517` dari `520` foto berhasil terdeteksi tangannya (`99,4%`), masing-masing diekstrak menjadi `136` fitur ternormalisasi dua tangan.

### A. Perbandingan 4 Algoritma pada Stratified 5-Fold Cross-Validation

| Algoritma | Macro F1-Score Rata-rata | Standar Deviasi | Catatan |
|---|---|---|---|
| **Random Forest** (200 trees) | `0.9621` | `0.0277` | Baseline klasikal berbasis fitur |
| **RBF SVM** (`C=10`) | `0.9620` | `0.0262` | Pemisahan non-linier batas margin |
| **Keras MLP** (136-256-128-26 + Rescaling) | `0.9565` | `0.0154` | Paling stabil variansnya, siap konversi LiteRT |
| **PyTorch MLP** (136-256-128-26 + BatchNorm) | `0.9461` | `0.0160` | Konsisten dengan augmentasi derau koordinat |

### B. Evaluasi Hold-Out 20% (`n = 104` sampel uji) pada Model Terpilih (`Keras MLP -> LiteRT`)

- **Accuracy:** `98.08%` (`0.9808`)
- **Macro Precision:** `98.46%` (`0.9846`)
- **Macro Recall:** `98.08%` (`0.9808`)
- **Macro F1-Score:** `97.86%` (`0.9786`)
- **Kelas dengan kesalahan tersisa:** Huruf `M` dan `N` masing-masing meraih Precision `0.80`, Recall `1.00`, dan F1-Score `0.8889` karena kemiripan bentuk posisi jari yang menumpuk pada tangan kiri. Seluruh 24 huruf lainnya mencapai F1-Score `1.00` pada set uji hold-out ini.
- **Catatan Kejujuran:** Dataset foto awal diambil dengan kamera, pencahayaan, dan penutur yang seragam. Angka di atas mencerminkan performa pada korpus tersebut dan **belum tervalidasi di berbagai perangkat nyata atau pengguna baru secara massal**.

---

## 2. Evaluasi Model Gerakan Dinamis: 10 Kata BISINDO (Signer-Independent)

- **Dataset:** *WL-BISINDO 10-Class Keypoints* (`sigawari/wl-bisindo-10class`, Lisensi CC BY-NC 4.0).
- **Pembagian Ketat Berbasis Penutur (Anti-Data-Leakage):**
  - **Train:** `signer0, signer1, signer2, signer3` (`400` sampel asli + augmentasi 2x pada train saja).
  - **Validation (Seleksi Checkpoint):** `signer4` (`100` sampel).
  - **Test Akhir (Unseen Signers):** `signer5, signer6, signer7` (`60` sampel penutur yang belum pernah dilihat saat training).

### A. Perbandingan 4 Arsitektur Sekuens PyTorch (`Unseen Signers`)

| Arsitektur | Val `signer4` F1 | Test `signer5..7` Akurasi | Test `signer5..7` Precision | Test `signer5..7` Recall | Test `signer5..7` Macro F1 | Waktu Latih CPU |
|---|---|---|---|---|---|---|
| **LSTM** (2 lapis) | `0.9799` | `0.7667` | `0.8314` | `0.7667` | `0.7729` | `53.86 d` |
| **BiLSTM** (2 lapis) | `0.9900` | `0.8333` | `0.8464` | `0.8333` | `0.8247` | `69.91 d` |
| **GRU** (2 lapis) | `0.9804` | **`0.9667`** | **`0.9690`** | **`0.9667`** | **`0.9666`** | `88.69 d` |
| **Transformer Encoder** | `1.0000` | `0.9333` | `0.9464` | `0.9333` | `0.9279` | `96.85 d` |

### B. Evaluasi Model Ekspor Android (`Temporal Conv1D + Multi-Head Self-Attention`, `TFLITE_BUILTINS`)

Model ini dipilih untuk ekspor LiteRT Android karena sepenuhnya menggunakan operator standar `TFLITE_BUILTINS` tanpa *Flex delegate*:
- **Val `signer4` Macro F1:** `0.9498`
- **Akurasi Unseen Signers (`signer5..7`, n=60):** `86.67%` (`0.8667`)
- **Precision / Recall / Macro F1 (`Unseen`):** `0.8845` / `0.8667` / `0.8606`
- **Perbandingan dengan `data_test` Seen Signers (`signer0..4`):** `72.00%` (menunjukkan sensitivitas variasi rekaman antar-sesi yang perlu diperkaya melalui koleksi data lanjutan).

**Metrik Per Kelas (`Unseen Signers`, support = 6 per kelas):**

| Kelas BISINDO | Precision | Recall | F1-Score |
|---|---|---|---|
| `apa` | `1.000` | `1.000` | `1.000` |
| `belajar` | `0.857` | `1.000` | `0.923` |
| `hari` | `1.000` | `0.500` | `0.667` |
| `maaf` | `1.000` | `1.000` | `1.000` |
| `makan` | `0.714` | `0.833` | `0.769` |
| `saya` | `1.000` | `0.667` | `0.800` |
| `siapa` | `0.667` | `0.667` | `0.667` |
| `teman` | `1.000` | `1.000` | `1.000` |
| `terima_kasih` | `0.750` | `1.000` | `0.857` |
| `tuli` | `0.857` | `1.000` | `0.923` |

---

## 3. Eksperimen Continuous Sign Recognition: BiLSTM-CTC vs Beam Search

Diujikan pada `60` aliran gabungan 2-3 kata dengan frame transisi antar-glos dari penutur uji tak terlihat (`signer5..7`):

| Metode Dekoding | Word Error Rate (WER) | Sequence Error Rate (SER) |
|---|---|---|
| **CTC Greedy Decoding** | `0.6797` (`67.97%`) | `0.9333` |
| **CTC Prefix Beam Search (`beam = 5`)** | **`0.4771` (`47.71%`)** | **`0.8167`** |

**Kesimpulan Riset:** Beam Search menurunkan *Word Error Rate* sebesar **20,26 poin persentase** dibanding decoding greedy. Namun tingginya WER pada aliran gabungan membuktikan bahwa penerjemahan kalimat kontinu yang andal tidak dapat dipaksakan hanya dari penggabungan kata terisolasi, melainkan memerlukan korpus video kalimat kontinu asli beserta validasi penutur Tuli.

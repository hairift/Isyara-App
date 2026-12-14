# Gambaran Umum AI pada ISYARA (OVERVIEW_AI)

Dokumen ini menjelaskan fondasi konseptual kecerdasan buatan yang diterapkan pada ISYARA serta alasan mengapa setiap komponen diperlukan.

## 1. Empat Pilar Teknologi dan Hubungannya di ISYARA

- **Artificial Intelligence (AI):** Payung besar sistem yang memungkinkan perangkat lunak memahami konteks komunikasi visual bahasa isyarat dan membantu menjembatani komunikasi Tuli-Dengar.
- **Computer Vision (CV):** Mengubah sinyal piksel mentah dari kamera Android menjadi informasi geometris terstruktur, meliputi pelacakan tangan, pose lengan/bahu, kontur wajah, serta analisis tingkat pencahayaan bingkai.
- **Machine Learning (ML):** Melatih algoritma statistik dan berbasis fitur (seperti Random Forest, RBF SVM, dan ekstraksi fitur geometris) untuk mengklasifikasikan pola koordinat tangan statis tanpa aturan *if-else* buatan tangan.
- **Deep Learning (DL):** Menggunakan jaringan saraf berlapis (MLP, 1D-CNN, LSTM, BiLSTM, GRU, dan Transformer Encoder) untuk mempelajari representasi spasial dan dinamika urutan gerakan bahasa isyarat sepanjang waktu secara otomatis dari data.

## 2. Perbedaan Training dan Inference

| Tahap | Lingkungan Eksekusi | Tujuan | Artefak |
|---|---|---|---|
| **Training (Pelatihan)** | Python (`PyTorch`, `Scikit-learn`, `TensorFlow`) di komputer pengembang | Mengoptimalkan jutaan bobot parameter dari dataset BISINDO berlabel agar mampu membedakan kelas isyarat pada penutur baru (*Signer-Independent*). | Laporan metrik eksperimen dan berkas terkonversi `.tflite`. |
| **Inference (Inferensi)** | Perangkat Android pengguna (`MediaPipe Tasks Vision` + `LiteRT`) | Menjalankan model terlatih secara *read-only* pada koordinat kamera langsung dengan latensi milidetik tanpa koneksi internet maupun pelatihan ulang. | Prediksi kata/huruf, tingkat keyakinan, dan rangkaian subtitle. |

## 3. Mengapa Deteksi Landmark Bukan Penerjemahan Bahasa Isyarat

MediaPipe *Hand Landmarker* dan *Holistic Landmarker* hanya berfungsi sebagai **mata geometris** (menghasilkan koordinat X, Y, Z titik sendi jari, bahu, siku, dan wajah). MediaPipe **tidak mengetahui** arti huruf atau kata BISINDO. Makna bahasa isyarat dipelajari oleh lapisan **klasifikasi statis**, **pemodelan sekuens temporal**, **penghalusan prediksi (smoothing)**, serta **dekoder glos** yang dibangun di atas koordinat ternormalisasi tersebut.

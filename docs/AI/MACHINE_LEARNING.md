# Machine Learning, Deep Learning, dan Pra-pemrosesan Fitur

## 1. Normalisasi Fitur (`DATA_PREPROCESSING`)

Agar model tidak terpengaruh posisi pengguna di kiri/kanan layar maupun jarak pengguna ke kamera, ISYARA menerapkan dua skema normalisasi yang **identik bit-per-bit** di Python (`normalisasi_isyara.py`) dan Kotlin (`NormalisatorLandmark.kt`):

### A. Vektor Gestur Statis Alfabet (136 Dimensi)
- **Slot Tangan Kiri (63 fitur)** dan **Slot Tangan Kanan (63 fitur):** Setiap titik `i` digeser relatif terhadap pergelangan tangan `p[0]` lalu dibagi panjang telapak tangan `||p[9] - p[0]||`. Bila hanya satu tangan yang dipakai, slot tangan lainnya tetap bernilai `0.0`.
- **Fitur Relasi Geometris (10 fitur):** Jarak antarpergelangan `(dx, dy, dist)` bila dua tangan terdeteksi, jarak 5 ujung jari terhadap pergelangan tangan dominan, serta jarak ujung jari telunjuk dan ibu jari antartangan.

### B. Sekuens Dinamis Holistik (`60 Frame x 244 Dimensi`)
- Setiap frame memuat `122` titik `(x, y)` = `244` nilai (`12 pose + 21 tangan kiri + 21 tangan kanan + 68 wajah`).
- Titik acuan pusat adalah titik tengah antara bahu kiri (`pose[0]`) dan bahu kanan (`pose[1]`), sedangkan skala pembagi adalah jarak antarbahu (minimal `0.05` untuk mencegah pembagian nol).
- Tangan yang tidak terdeteksi dipertahankan bernilai `0.0` (bukan digeser ke pusat negatif) sehingga model mengenali ketidakhadiran tangan secara akurat.
- Pada model temporal, selisih kecepatan antarframe (`x[t] - x[t-1]`) dihitung langsung di lapisan awal jaringan saraf sehingga antarmuka input Android tetap ringkas `[1, 60, 244]`.

## 2. Peran Machine Learning Klasik vs Deep Learning

- **Random Forest & RBF SVM (Machine Learning):** Berfungsi sebagai pembanding baseline yang cepat pada data vektor 136D statis.
- **MLP & 1D-CNN + Multi-Head Attention (Deep Learning):** Mempelajari kombinasi non-linier antarposisi sendi sekaligus dinamika pergerakan lintasan tangan dan ekspresi wajah dari waktu ke waktu pada sekuens 60 frame.
- **LSTM / BiLSTM / GRU / Transformer Encoder:** Dievaluasi pada skenario *Signer-Independent* (penutur uji sama sekali tidak pernah muncul saat pelatihan) untuk menguji daya generalisasi lintas-pengguna.

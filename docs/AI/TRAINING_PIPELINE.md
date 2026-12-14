# Pipeline Pelatihan Model (`TRAINING_PIPELINE`)

Seluruh eksperimen pelatihan dapat direproduksi penuh melalui skrip di folder `ml/`:

1. **Pengunduhan Dataset Terverifikasi:**
   ```bash
   python ml/datasets/unduh_dataset.py
   ```
   Mengunduh citra alfabet BISINDO (`MIT`, 520 foto) dan keypoint MediaPipe Holistic `WL-BISINDO` (`CC BY-NC 4.0`, 660 JSON).

2. **Ekstraksi & Normalisasi Landmark Deterministik:**
   ```bash
   python ml/preprocessing/normalisasi_isyara.py
   ```
   Menghasilkan `alfabet_bisindo_136d.npz` (`517 x 136`) dan `dinamis_bisindo_10kelas.npz` (`660 x 60 x 244`).

3. **Pelatihan Model Statis & Pembandingan Baseline:**
   ```bash
   python ml/training/latih_statis_alfabet.py
   ```
   Menjalankan 5-Fold Stratified CV pada Random Forest, RBF SVM, PyTorch MLP, dan Keras MLP, lalu mengekspor `.tflite` ke `app/src/main/assets/models/`.

4. **Pelatihan Model Dinamis Signer-Independent & CTC:**
   ```bash
   python ml/training/latih_dinamis_kata.py
   ```
   Memisahkan signer latih (`0..3`), validasi (`4`), dan uji tak terlihat (`5..7`) untuk mencegah *data leakage*, membandingkan LSTM, BiLSTM, GRU, Transformer Encoder, CTC+Beam Search, serta mengekspor model temporal `.tflite`.

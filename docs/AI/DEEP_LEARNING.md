# Deep Learning di ISYARA

Dokumen ini melengkapi penjelasan teknis jaringan saraf tiruan yang digunakan pada modul pelatihan Python (`ml/training/`) serta bagaimana arsitektur tersebut diringkas untuk eksekusi cepat di perangkat seluler.

## 1. Jaringan Saraf untuk Gestur Statis (`MlpAlfabetPyTorch` & `Keras_MLP`)

- Masukan: vektor koordinat tangan ternormalisasi berdimensi `136`.
- Lapisan tersembunyi: `Dense(256, ReLU) -> Dropout(0.25) -> Dense(128, ReLU) -> Dropout(0.20) -> Softmax(26)`.
- Lapisan normalisasi `Rescaling` tertanam langsung di dalam graf Keras sebelum lapisan `Dense` pertama agar statistik rata-rata dan standar deviasi himpunan latih terbawa ke berkas `.tflite` secara otomatis.

## 2. Pemodelan Sekuens Temporal (`LSTM`, `BiLSTM`, `GRU`, `Transformer`, `Conv1D + Attention`)

Untuk membedakan gerakan seperti `BELAJAR` vs `TERIMA_KASIH` atau `MAAF` vs `SAYA`, model menerima tensor urutan `[1, 60, 244]` dan menghitung perubahan posisi antarmomen (`delta_x, delta_y`) sehingga total fitur temporal mencapai `488` per frame.

- **LSTM & GRU:** Mengalirkan informasi dari frame 0 sampai 59.
- **BiLSTM:** Menangkap pola gerak dua arah untuk kata terisolasi maupun lapisan akustik-gestur **BiLSTM-CTC**.
- **Transformer Encoder & Conv1D + MultiHeadAttention:** Menggunakan konvolusi temporal lokal (kernel `3` dan `5`) ditambah atensi diri 4 kepala untuk mengekstrak korelasi antartangan, bahu, dan wajah di sepanjang jendela waktu sambil tetap 100% kompatibel dengan operator standar `TFLITE_BUILTINS`.

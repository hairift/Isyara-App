# Algoritma Model, Continuous Sign Recognition, dan Decoding Kalimat

## 1. Perbandingan Arsitektur Sekuens

- **LSTM & GRU:** Memproses urutan frame secara bertahap dengan gerbang memori (*forget/update gate*), cocok untuk pola gerak berurutan.
- **BiLSTM:** Memproses sekuens maju dan mundur sehingga konteks awal dan akhir gerakan isyarat sama-sama dipertimbangkan dalam klasifikasi satu kata utuh.
- **Transformer Encoder & Conv1D + Multi-Head Self-Attention:** Menggunakan mekanisme atensi diri untuk membandingkan antarframe secara paralel sekaligus menghasilkan graf komputasi yang kompatibel penuh dengan operator standar `TFLITE_BUILTINS` pada Android LiteRT tanpa *Flex delegate* tambahan.

## 2. Continuous Sign Recognition: CTC Loss dan Beam Search

Untuk mengenali rangkaian beberapa kata tanpa pemotongan manual per kata, ISYARA mengimplementasikan:
1. **Connectionist Temporal Classification (CTC):** Menambahkan kelas `blank (0)` sehingga jaringan saraf dapat memprediksi satu kata di beberapa frame berurutan lalu menggabungkannya dengan aturan *collapse* (`A A blank A -> A, A`).
2. **Prefix Beam Search Decoder:** Diimplementasikan baik di Python (`latih_dinamis_kata.py`) maupun di Kotlin (`DekoderKalimatBisindo.decodeCtcBeamSearch`) untuk melacak probabilitas gabungan jalur ber-blank (`pb`) dan non-blank (`pnb`) dengan lebar beam terkonfigurasi.

## 3. Penstabil Prediksi Real-Time dan Dekoder Kalimat

Pada layar `ISYARA LIVE`, model dijalankan menggunakan *sliding window* 60 frame. Agar subtitle tidak berkedip-kedip (*jitter*), `PenghalusPrediksi` menerapkan empat lapis penjaga:
1. **EMA Smoothing (`alpha = 0.45`):** Meredam lonjakan skor sesaat.
2. **Konsistensi Jendela Suara:** Minimal 3 dari 5 prediksi terakhir harus menyepakati kelas yang sama.
3. **Ambang Keyakinan (Confidence Gate):** Prediksi di bawah ambang tidak dimasukkan ke kalimat dan ditandai *"Prediksi belum pasti"*.
4. **Cooldown Duplikasi (`1600 ms`):** Mencegah satu kata yang ditahan pengguna tercetak berulang kali dalam kalimat.

Lapisan `DekoderKalimatBisindo` kemudian menyusun token glos menjadi bacaan yang mempertahankan maksud penutur tanpa menyisipkan kata fiktif yang tidak pernah diisyaratkan.

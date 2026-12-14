# Panduan Pengumpulan Dataset & Validasi Komunitas

Untuk memperluas kosakata dan membangun korpus kalimat kontinu BISINDO di masa depan secara etis, ISYARA menyediakan skrip `ml/datasets/alat_koleksi_data.py`.

## Langkah Perekaman Mandiri

1. Pastikan kamera laptop/PC tersedia dan jalankan:
   ```bash
   python ml/datasets/alat_koleksi_data.py --signer signer_jkt_01 --wilayah "DKI Jakarta" --lisensi "CC BY 4.0" --glos "SAYA BELAJAR" --terjemahan "Saya sedang belajar BISINDO" --durasi 3.5
   ```
2. Skrip otomatis mencatat formulir persetujuan partisipan (`persetujuan_<signer>.json`) dan **hanya menyimpan koordinat landmark anonim** (pose atas, kedua tangan, dan titik wajah), bukan berkas video mentah wajah partisipan.
3. Setelah rekaman terkumpul, mintalah minimal dua penutur Tuli/ahli BISINDO untuk memverifikasi akurasi glos dan terjemahan sebelum menggabungkan data ke folder pelatihan.
4. Saat membagi data untuk pelatihan baru, selalu kelompokkan berdasarkan `id_signer` agar penutur di himpunan uji tidak pernah bocor ke himpunan latih.

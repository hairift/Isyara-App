# Kebijakan Privasi ISYARA (PRIVACY.md)

**Terakhir diperbarui:** Desember 2026  
**Pengelola:** Muhammad Arif Triyana (`hairift@gmail.com`)

ISYARA dirancang dengan prinsip **Privacy First** dan **Offline First** untuk melindungi martabat serta keamanan data pengguna Tuli maupun pemelajar bahasa isyarat.

## 1. Data yang Diproses di Perangkat

1. **Umpan Kamera Langsung (`AI Practice`, `ISYARA LIVE`, `Video Studio`):**
   - Pada `AI Practice` dan `ISYARA LIVE`, setiap frame gambar dari kamera langsung diproses di RAM oleh MediaPipe dan LiteRT untuk membaca koordinat titik sendi (landmark), lalu segera dibuang setelah frame selesai diproses. Aplikasi **tidak merekam atau menyimpan video secara diam-diam**.
   - Pada `Video Studio`, perekaman video `.mp4` hanya berlangsung saat pengguna menekan tombol **Mulai Rekam** dan disimpan murni di direktori internal aplikasi (`filesDir/studio_video/`).
2. **Data Pembelajaran & Preferensi:**
   - Materi selesai, entri kamus favorit, riwayat pencarian kata, skor kuis, pencapaian, serta hasil terjemahan yang dipilih untuk disimpan dicatat di SQLite lokal (`Room`).
   - Pengaturan aksesibilitas (tema kontras tinggi, mode buta warna, skala teks, getar haptik) serta XP disimpan di `DataStore` lokal.
3. **Mikrofon (Opsional di Video Studio):**
   - Izin `RECORD_AUDIO` hanya diminta apabila pengguna secara aktif mengaktifkan saklar audio di `Video Studio`. Mode bawaan atau bisu tetap berfungsi penuh tanpa izin mikrofon.

## 2. Pengiriman Data ke Pihak Ketiga

- **Nol Pelacakan & Nol Analitik Cloud:** ISYARA tidak menyertakan SDK iklan, pelacak perilaku pihak ketiga, maupun pengunggah video otomatis ke server.
- **Kemandirian Luring:** Seluruh fitur belajar, kamus, latihan AI, terjemahan langsung, dan ekspor MP4 berfungsi tanpa akses internet (termasuk saat mode pesawat aktif).

## 3. Hak Kendali Pengguna

Pengguna memiliki kendali penuh untuk menghapus riwayat pencarian, riwayat terjemahan, berkas video rekaman satu per satu, atau mereset seluruh data lokal melalui **Setelan -> Hapus Semua Data & Progres Lokal**.

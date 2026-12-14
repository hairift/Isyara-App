# Kebijakan Keamanan (SECURITY.md)

## Prinsip Keamanan ISYARA

1. **Pemrosesan Kamera Lokal:** Seluruh ekstraksi landmark MediaPipe dan inferensi LiteRT dijalankan di memori lokal gawai pengguna. Frame kamera tidak disimpan otomatis dan tidak dikirim ke peladen eksternal.
2. **Tidak Ada Kredensial Tertanam:** Repositori ini tidak menyimpan kunci penandatanganan rilis (`.jks`, `.keystore`), token API, maupun sandi basis data.
3. **Konfigurasi Cadangan Aman:** `android:allowBackup="false"` dan `aturan_ekstraksi_data.xml` mencegah pencadangan otomatis rekaman video komunikasi maupun basis data SQLite ke cloud pihak ketiga tanpa persetujuan pengguna.
4. **Berbagi Berkas Terkontrol:** Berkas MP4 hasil `Video Studio` dibagikan hanya atas aksi eksplisit pengguna melalui `FileProvider` berizin baca sementara (`FLAG_GRANT_READ_URI_PERMISSION`).
5. **Kendali Penghapusan Data:** Pengguna dapat menghapus riwayat pencarian, riwayat terjemahan, berkas video rekaman, maupun seluruh data progres lokal dari menu **Pengaturan**.

## Pelaporan Kerentanan

Apabila Anda menemukan celah keamanan pada aplikasi Android maupun skrip pelatihan Python, laporkan secara bertanggung jawab kepada pemilik proyek:
- **Muhammad Arif Triyana** (`hairift@gmail.com`)
- Sertakan langkah reproduksi, versi aplikasi, dan dampak yang teramati.

# Peta Jalan Pengembangan ISYARA (ROADMAP)

## Fase 1 (v1.0 - Selesai pada Rilis Ini)
- Fondasi Android Native Offline-First (Kotlin, Jetpack Compose, Clean Architecture, Room, DataStore, Hilt, WorkManager).
- Kurikulum lengkap BISINDO (Pemula-Lanjut) + Kamus Luring + Kuis + Progres & Pencapaian.
- Pipeline CameraX + MediaPipe (`hand_landmarker`, `holistic_landmarker`) + LiteRT offline untuk 26 huruf BISINDO A-Z dan 10 kata BISINDO teruji *Signer-Independent*.
- `ISYARA LIVE` dengan smoothing temporal, indikator ketidakpastian, dan `Video Studio` ekspor MP4 bersubtitle luring.
- Aksesibilitas lengkap (Kontras Tinggi, 3 Mode Buta Warna, Skala Teks, TalkBack, Umpan Balik Getar).

## Fase 2 (v1.1 - Validasi Lapangan & Perluasan Dataset BISINDO)
- Pengumpulan dan kurasi dataset bersama komunitas Tuli lintas daerah (Jawa Barat, DKI Jakarta, Yogyakarta, Sumatera, Sulawesi) menggunakan alat pengumpul dataset berpersetujuan ISYARA.
- Pelatihan ulang model dinamis menjadi 40 hingga 100+ kosakata menggunakan korpus berlisensi terbuka (`CC BY 4.0` / rekaman mandiri) untuk menghilangkan batasan non-komersial.
- Pengujian performa end-to-end pada berbagai perangkat Android fisik kelas bawah hingga menengah.

## Fase 3 (v2.0 - Continuous Sentence Recognition & Modul SIBI)
- Pelatihan model **BiLSTM / Conformer + CTC** pada korpus video kalimat kontinu BISINDO beranotasi glos dan ekspresi non-manual nyata.
- Penambahan modul model AI terpisah untuk **SIBI** beserta imbuhan awalan dan akhiran.
- Layanan sinkronisasi opsional berbasis **FastAPI + PostgreSQL** bagi pengguna yang ingin mengunduh pembaruan paket kosakata daerah ketika terhubung ke internet.

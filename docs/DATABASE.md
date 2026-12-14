# Dokumentasi Basis Data Lokal (Room & DataStore)

ISYARA menggunakan kombinasi **Room (SQLite)** untuk data terstruktur dan **Jetpack DataStore (Preferences)** untuk pengaturan pengguna berlatensi rendah.

## 1. Skema Tabel Room (`isyara_luring.db`)

| Nama Tabel | Kunci Utama | Kolom Utama | Fungsi |
|---|---|---|---|
| `entitas_materi` | `id` (String) | `judul`, `kategori`, `tingkat`, `bahasa_isyarat`, `langkah_gerakan_json`, `catatan_non_manual`, `target_gestur_kode`, `selesai` | Menyimpan kurikulum Pemula, Menengah, Lanjut BISINDO serta pratinjau SIBI secara luring. |
| `entitas_kamus` | `id` (String) | `kata`, `kategori`, `bahasa_isyarat`, `arti`, `variasi_regional`, `panduan_visual_json`, `kode_model_didukung`, `favorit` | Menyimpan entri kamus luring, status dukungan kamera AI, dan penanda favorit. |
| `entitas_riwayat_pencarian` | `id` (Long auto) | `kueri`, `waktu_epoch` | Menyimpan kata kunci pencarian terakhir di kamus. |
| `entitas_progres_kuis` | `id` (Long auto) | `judul_kuis`, `tingkat`, `skor_persen`, `jumlah_benar`, `jumlah_soal`, `waktu_epoch` | Mencatat riwayat hasil evaluasi kuis pengguna. |
| `entitas_pencapaian` | `id` (String) | `judul`, `deskripsi`, `target_nilai`, `nilai_saat_ini`, `terbuka`, `waktu_terbuka` | Melacak target pencapaian pembelajaran. |
| `entitas_riwayat_terjemahan` | `id` (Long auto) | `teks_glos`, `teks_kalimat`, `rata_confidence`, `sumber_layar`, `waktu_epoch` | Menyimpan riwayat teks hasil terjemahan atas permintaan pengguna. |
| `entitas_video_rekaman` | `id` (Long auto) | `judul`, `jalur_berkas_mp4`, `jalur_subtitle_srt`, `durasi_ms`, `lebar`, `tinggi`, `waktu_epoch` | Mencatat metadata rekaman MP4 dan subtitle `.srt` lokal di Video Studio. |
| `entitas_paket_luring` | `id` (String) | `nama_paket`, `jenis`, `versi`, `ukuran_byte`, `jalur_aset`, `terpasang`, `status_lisensi` | Memantau ketersediaan aset MediaPipe, model LiteRT, dan basis data lokal. |

## 2. Kunci DataStore (`preferensi_isyara`)

- `sudah_onboarding` (Boolean): Menentukan layar awal setelah Splash Screen.
- `bahasa_aktif` (String): `BISINDO` atau `SIBI`.
- `mode_tema` (String): `SISTEM`, `TERANG`, `GELAP`, atau `KONTRAS_TINGGI`.
- `mode_buta_warna` (String): `NORMAL`, `PROTANOPIA`, `DEUTERANOPIA`, atau `TRITANOPIA`.
- `skala_teks` (Float): Pengali skala tipografi dari `0.9f` sampai `1.5f`.
- `kurangi_animasi`, `umpan_balik_getar`, `simpan_riwayat_otomatis`, `tampilkan_overlay_landmark` (Boolean).
- `total_xp`, `streak_hari`, `tanggal_latihan_terakhir`, `nama_pengguna`.

## 3. Penghapusan Data & Privasi

Seluruh tabel aktivitas pengguna (`riwayat_terjemahan`, `riwayat_pencarian`, `progres_kuis`, `video_rekaman`) serta progres materi/favorit dapat dihapus bersih melalui `HapusSemuaDataPenggunaUseCase` dari layar Pengaturan.

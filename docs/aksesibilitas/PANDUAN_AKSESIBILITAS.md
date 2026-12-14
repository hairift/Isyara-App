# Panduan Aksesibilitas ISYARA

ISYARA dibangun dengan prinsip **Accessibility First** dan **Deaf-Centered Design**.

## 1. Aksesibilitas Visual

- **Verifikasi Kontras WCAG AA:** Seluruh pasangan warna teks normal memenuhi rasio minimal `4,5:1`, sementara elemen interaktif dan batas komponen memenuhi `>= 3,0:1` (diverifikasi otomatis oleh `scripts/verifikasi_kontras.py`).
- **Empat Mode Tampilan:** Pengguna dapat memilih `Ikuti Sistem`, `Mode Terang`, `Mode Gelap`, atau `Kontras Tinggi` (latar hitam murni `#000000`, teks putih `#FFFFFF`, dan bingkai pembatas `2.dp` pada kartu dan tombol).
- **Mode Buta Warna:** Menyediakan skema warna aman untuk **Protanopia**, **Deuteranopia**, dan **Tritanopia**. Aplikasi **tidak pernah menggunakan warna sebagai satu-satunya pembeda status**: setiap lencana status selalu menampilkan ikon (`CheckCircle`, `WarningAmber`, `ErrorOutline`, `Info`) beserta label teks deskriptif.
- **Skala Teks Dinamis:** Slider ukuran teks `90%` hingga `150%` mengubah skala seluruh hierarki tipografi Compose secara merata.

## 2. Aksesibilitas Pembaca Layar & Motorik

- **TalkBack & Semantik Compose:** Seluruh judul bagian ditandai dengan `Modifier.semantics { heading() }`, area subtitle langsung pada `ISYARA LIVE` menggunakan `LiveRegionMode.Polite`, dan setiap tombol ikon memiliki `contentDescription` berbahasa Indonesia.
- **Target Sentuh Nyaman:** Tombol primer dan sekunder memiliki tinggi minimum `48.dp` hingga `50.dp`.
- **Navigasi Langsung:** Seluruh alur utama dapat dijangkau lewat ketukan standar dan tombol navigasi bawah tanpa ketergantungan pada gestur tersembunyi.

## 3. Aksesibilitas Pengguna Tuli & Kamera

- **Bebas Ketergantungan Audio:** Seluruh umpan balik berhasil/peringatan ditampilkan secara visual dan dapat dipadukan dengan getar haptik (`HapticFeedback`).
- **Panduan Posisi Kamera Real-Time:** `AI Practice`, `ISYARA LIVE`, dan `Video Studio` memantau tingkat pencahayaan frame (rata-rata luminansi), keterdeteksian tangan dan pose atas, serta batas jarak bingkai untuk memberi pesan koreksi instan di layar.

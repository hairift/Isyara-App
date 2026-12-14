# Panduan Kontribusi (CONTRIBUTING.md)

Terima kasih atas minat Anda membantu pengembangan **ISYARA** sebagai aplikasi pembelajaran dan komunikasi bahasa isyarat yang inklusif.

**Pemilik & Pemelihara Utama:** Muhammad Arif Triyana (`hairift@gmail.com`)  
**Repositori:** `https://github.com/hairift/Isyara-App`

## Prinsip Kontribusi

1. **Utamakan Komunitas Tuli (Deaf-Centered):** Setiap penambahan kosakata, variasi dialek BISINDO, atau penyesuaian UX harus menghormati tata bahasa visual serta masukan penutur Tuli.
2. **Pisahkan Bahasa Isyarat dengan Tegas:** Jangan pernah mencampurkan sampel, label, maupun aturan tata bahasa BISINDO, SIBI, atau ASL ke dalam satu himpunan data pelatihan.
3. **Standar Bahasa Kode & Dokumentasi:** Penamaan variabel, fungsi, parameter, kelas kustom, komentar kode, dan dokumentasi menggunakan Bahasa Indonesia yang jelas dan konsisten (tanpa menerjemahkan simbol API bawaan framework).
4. **Anti-Leakage pada Dataset ML:** Setiap pemisahan dataset pelatihan, validasi, dan pengujian harus memisahkan ID penutur (`signer_id`) secara ketat, bukan mengacak frame dari rekaman yang sama.
5. **Kejujuran Metrik & Lisensi:** Cantumkan sumber asli, URL, dan lisensi setiap dataset atau aset. Jangan menyertakan metrik evaluasi yang tidak terukur dari eksekusi nyata.

## Alur Kontribusi

1. Buat *fork* atau *branch* baru dari `main` (`feat/nama-fitur` atau `fix/nama-perbaikan`).
2. Pastikan pengujian unit Kotlin (`./gradlew testDebugUnitTest`), analisis Python ML (`python -m unittest`), dan pengecekan kontras (`python scripts/verifikasi_kontras.py`) lulus sebelum mengajukan Pull Request.
3. Gunakan format commit konvensional berbahasa Indonesia, misalnya:
   - `feat: menambahkan modul latihan kalimat`
   - `fix: memperbaiki normalisasi landmark tangan kiri`
   - `docs: memperbarui laporan evaluasi model`

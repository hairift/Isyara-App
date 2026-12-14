# Keterbatasan AI dan Transparansi Model (KETERBATASAN_AI)

ISYARA berpegang teguh pada prinsip **Evidence-Based AI**. Pengguna, pendidik, maupun pengembang harus mengetahui batasan nyata dari sistem versi 1.0:

1. **Cakupan Kosakata Terbatas pada Kelas Terlatih:**
   - Model statis hanya mengenali **26 huruf alfabet BISINDO (A-Z)**.
   - Model dinamis hanya mengenali **10 kata BISINDO (`apa`, `belajar`, `hari`, `maaf`, `makan`, `saya`, `siapa`, `teman`, `terima_kasih`, `tuli`)**.
   - Kata di luar daftar tersebut belum dapat diterjemahkan oleh model luring v1 dan tidak akan dikarang oleh aplikasi.
2. **Variasi Dialek BISINDO Regional:**
   - Dataset kata dinamis berasal dari korpus *WL-BISINDO* varian wilayah Banten. Penutur BISINDO dari daerah lain di Indonesia yang menggunakan variasi gerak berbeda dapat mengalami penurunan akurasi pengenalan.
3. **Keterbatasan Dataset Alfabet Statis:**
   - Dataset alfabet MIT berisi 520 citra dengan kondisi pencahayaan dan penutur yang homogen. Meskipun augmentasi koordinat diterapkan saat pelatihan, performa di gawai nyata pada latar belakang ramai dan sudut miring tetap perlu validasi lapangan tambahan.
4. **Keterbatasan Penerjemahan Kalimat Kontinu Alami:**
   - Karena belum tersedia korpus kalimat kontinu BISINDO publik beranotasi *frame-by-frame* yang terbuka, pengenalan kalimat di `ISYARA LIVE` v1 bekerja berbasis jendela geser kata demi kata dengan penanda jeda dan ketidakpastian, bukan terjemahan tata bahasa BISINDO penuh yang mencakup seluruh ko-artikulasi dan penanda non-manual kompleks.
5. **Belum Teruji pada Beragam Perangkat Fisik:**
   - Pengukuran performa dan metrik di dokumen evaluasi dijalankan di lingkungan pelatihan Python dan emulator/unit test yang tersedia; angka akurasi di lapangan nyata bergantung pada kualitas kamera, pencahayaan, dan keterlibatan penutur Tuli saat pengujian langsung.

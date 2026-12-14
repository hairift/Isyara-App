# Riset Dataset Bahasa Isyarat Indonesia (BISINDO & SIBI)

Dokumen ini mencatat hasil penelusuran, verifikasi teknis, dan audit lisensi dataset bahasa isyarat yang benar-benar tersedia untuk pengembangan **ISYARA**. Seluruh tautan, jumlah kelas, jumlah sampel, format berkas, dan ketentuan lisensi diperiksa langsung dari repositori sumber asli tanpa fabrikasi data.

---

## 1. Perbandingan Dataset Terverifikasi

| Nama Dataset | Sumber & URL Asli | Bahasa | Kelas | Sampel | Format & Landmark | Kondisi Pengambilan & Variasi Signer | Lisensi | Kualitas Anotasi & Keterbatasan |
|---|---|---|---|---|---|---|---|---|
| **BISINDO Hand Sign Detection Dataset** | GitHub: `https://github.com/rhiosutoyo/Indonesian-Sign-Language-BISINDO-Hand-Sign-Detection-Dataset` (Paper IEEE: `10.1109/ICRAIE59459.2023.10468194`) | BISINDO (Alfabet A-Z) | 26 huruf (A-Z) | 520 foto (20 foto per huruf) | Gambar RGB `.jpg` (640x480) + anotasi bounding box Pascal VOC `.xml`. Landmark MediaPipe belum tersedia (diekstrak langsung oleh pipeline ISYARA). | Kamera smartphone Redmi Note 10 Pro; pencahayaan dan jarak seragam/terkendali. | **MIT License** (Copyright 2024 Rhio Sutoyo) | Bounding box berlabel rapi per huruf. Keterbatasan: jumlah sampel kecil (20/kelas) dan variasi latar belakang/signer sangat homogen sehingga model berisiko overfit tanpa augmentasi koordinat dan validasi tambahan. |
| **WL-BISINDO 10-Class Keypoints** (turunan terproses dari WL-BISINDO) | Hugging Face: `https://huggingface.co/datasets/sigawari/wl-bisindo-10class` | BISINDO (Varian Banten, Word-Level) | 10 kata (`apa`, `belajar`, `hari`, `maaf`, `makan`, `saya`, `siapa`, `teman`, `terima_kasih`, `tuli`) | 660 urutan (500 di `preprocess/` + 160 di `data_test/`) | JSON per sampel berisi 60 frame terinterpolasi dari **MediaPipe Holistic**: 12 titik pose atas (`11..22`), 21 tangan kiri, 21 tangan kanan, 68 titik wajah (`122` titik x `(x,y)`), serta `.npy` beserta `signer_ids`. | Video multirekaman dari **8 signer** (`signer0..signer7`), FPS ~30 fps, durasi ~2 detik/sampel. `data_test` mencakup `signer5`, `signer6`, dan `signer7` yang tidak ada di himpunan latih. | **CC BY-NC 4.0** (Non-Komersial dengan atribusi) | Anotasi sangat baik untuk eksperimen **Signer-Independent** (mencegah kebocoran data/data leakage). Keterbatasan: hanya 10 kelas kata terisolasi (bukan kalimat kontinu), dialek Banten, dan berlisensi Non-Komersial. |
| **WL-BISINDO Full Video Corpus** | GitHub: `https://github.com/AceKinnn/WL-BISINDO` / Kaggle: `https://www.kaggle.com/datasets/glennleonali/wl-bisindo` (Paper Elsevier: `10.1016/j.procs.2025.08.277`) | BISINDO (Varian Banten, Word-Level) | 32 kata dasar | 1.600 video RGB (~2,16 GB; 32 x 10 x 5 signer) | Video `.mp4` mentah tanpa landmark bawaan (kode baseline SPOTER/Siformer/MViTv2 tersedia). | 5 signer dari wilayah Banten, 10 repetisi per kata per signer. | **CC BY-NC 4.0** (Dataset); **Apache 2.0 / MIT** (Kode baseline) | Mendefinisikan protokol evaluasi resmi Signer-Dependent dan Signer-Independent. Keterbatasan: ukuran 2,16 GB di Kaggle memerlukan akun Kaggle untuk unduhan penuh dan terbatas pada kata terisolasi. |
| **BISINDO Dataset: Landmark Extraction for Non-Manual Markers** | Mendeley Data: `https://data.mendeley.com/datasets/yzhzkzbnmw` (DOI: `10.17632/yzhzkzbnmw.3`) | BISINDO (Kosakata + Penanda Non-Manual) | 40 kelas kata & frasa (Salam, Kata Ganti, Tanya, Kerja, Emosi) | 2.400 berkas `.npy` (60 sampel per kelas) | Array NumPy `.npy` berdimensi `(30, 447)` float64 (30 frame x 149 landmark 3D MediaPipe ternormalisasi). | Kamera konsumen 30 FPS dengan pencahayaan tidak terstandar dan latar acak sehari-hari. | **CC BY 4.0** (Komersial & non-komersial dengan atribusi) | Menekankan penanda non-manual (ekspresi mulut/kepala). Keterbatasan: metadata nama file (`Kelas_001.npy`) tidak mencantumkan ID signer secara eksplisit sehingga split Signer-Independent tidak terjamin otomatis, dan unduhan API massal dibatasi proteksi server. |
| **Indonesian Sign Language (SIBI) 20 Classes Keypoints** | Hugging Face: `https://huggingface.co/datasets/zwischensternen/indonesian-sign-language-sibi-20-classes-keypoints` | **SIBI** (Bukan BISINDO) | 20 kelas kata & imbuhan (`Agar`, `An`, `Kan`, `Makan`, `Saya`, `Untuk`, dll.) | 6.000 urutan (300 per kelas) | Arsip `.zip` berisi sekuens koordinat keypoint (tangan, pose atas, wajah). | Direkam mandiri oleh pembuat dataset (single collector/signer dominan) dengan dokumentasi video YouTube. | **CC BY-NC 4.0** | Hanya untuk **SIBI**; dicatat sebagai referensi perbandingan dan cadangan ekspansi SIBI di masa depan. Dilarang dicampurkan ke dataset pelatihan BISINDO. |

---

## 2. Analisis Kesenjangan (Gap Analysis) Continuous Sign Language

Hasil penelusuran terhadap Kaggle, Hugging Face, GitHub, dan Mendeley Data menunjukkan fakta teknis yang penting dan harus disampaikan secara jujur:
1. **Belum tersedia korpus publik berskala besar untuk Kalimat Kontinu BISINDO (Continuous Sign Language Recognition / CSLR)** yang memiliki:
   - rekaman multi-signer dengan jumlah penutur Tuli yang beragam,
   - anotasi batas waktu glos (*frame-level gloss alignment*) dalam kalimat utuh,
   - ekspresi non-manual beranotasi linguistik, dan
   - lisensi terbuka yang jelas.
2. **Dampak Teknis pada ISYARA v1:**
   - **Model Statis (A-Z):** Dilatih dan dievaluasi nyata pada 520 citra BISINDO (`rhiosutoyo`, MIT) dengan ekstraksi landmark MediaPipe dua tangan.
   - **Model Dinamis (10 Kata BISINDO):** Dilatih dan dievaluasi nyata pada 660 sekuens MediaPipe Holistic (`sigawari/wl-bisindo-10class`, CC BY-NC 4.0) dengan pemisahan ketat berbasis signer (`Signer-Independent`).
   - **Penerjemah Kalimat Kontinu (`ISYARA LIVE`):** Diimplementasikan dengan pipeline nyata (*sliding-window sequence buffer* + inferensi *LiteRT* + *Prediction Smoother* + *CTC Prefix Beam Search / Gloss-to-Indonesian Post-Decoder*), tetapi cakupan pengenalan offline v1 **secara jujur dibatasi pada 26 huruf BISINDO dan 10 kata inti BISINDO** yang memiliki bukti model terlatih. Aplikasi menandai prediksi berkeyakinan rendah sebagai *tidak pasti* dan tidak mengarang terjemahan kalimat di luar kelas terlatih.

---

## 3. Strategi Pembagian Data Anti-Leakage (Signer-Independent)

Untuk mencegah *data leakage* (model menghafal postur tubuh atau latar belakang signer tertentu alih-alih mengenali gerakan isyarat):
- Pada **WL-BISINDO 10-Class (`sigawari/wl-bisindo-10class`)**:
  - **Train:** `signer0`, `signer1`, `signer2`, `signer3` (385 sampel).
  - **Validation (Seleksi Hyperparameter & Early Stopping):** `signer4` (115 sampel, termasuk sampel di `preprocess/` dan `data_test/` dipisahkan ketat agar tidak ada signer yang melintasi split!). *Catatan: `data_test` juga berisi beberapa sampel `signer0..4`; oleh karena itu skrip preprocessing kami menyaring berdasarkan `signer_id` yang sesungguhnya, bukan sekadar nama folder!*
  - **Test Akhir (Unseen Signers):** `signer5`, `signer6`, `signer7` (60 sampel yang belum pernah dilihat saat pelatihan dan validasi).
  - Selain itu, kami juga melaporkan **Evaluasi Resmi `data_test` (160 sampel `signer0..signer7`)** sebagai perbandingan transparan agar terlihat selisih performa *Signer-Dependent* vs *Signer-Independent*.

---

## 4. Pipeline Pengumpulan Dataset Mandiri (Community-Driven)

Karena keterbatasan korpus kalimat kontinu BISINDO publik, ISYARA menyertakan alat bantu pengumpulan data resmi (`ml/datasets/collection_tool.py`) dan standar panduan di `docs/panduan/PANDUAN_KOLEKSI_DATA.md`:

### Format Anotasi Standar (`isyara_dataset_v1.json`)
```json
{
  "dataset_version": "1.0",
  "sign_language": "BISINDO",
  "region_dialect": "Jawa Barat / Nasional",
  "signer_id": "signer_anon_001",
  "consent_signed": true,
  "gloss_sequence": ["SAYA", "BELAJAR", "BISINDO"],
  "indonesian_translation": "Saya belajar BISINDO",
  "non_manual_markers": ["head_nod_end"],
  "fps": 30,
  "frames": [
    {
      "frame_index": 0,
      "timestamp_ms": 0,
      "pose_12": [[x, y], "..."],
      "left_hand_21": [[x, y], "..."],
      "right_hand_21": [[x, y], "..."],
      "face_68": [[x, y], "..."]
    }
  ]
}
```

### Prosedur Persetujuan Partisipan & Validasi Komunitas Tuli
1. **Informed Consent Tertulis:** Setiap kontributor (utamakan penutur asli Tuli) menyetujui tujuan riset, lisensi distribusi (CC BY 4.0 atau CC BY-NC 4.0), serta opsi pengiriman *hanya koordinat landmark anonim* tanpa menyimpan wajah/video mentah.
2. **Panduan Perekaman:** Jarak 1 hingga 1,5 meter, seluruh torso atas dari pinggang hingga kepala plus ruang ayun tangan kanan-kiri masuk penuh ke bingkai, latar tidak terlalu ramai, dan pencahayaan depan merata.
3. **Validasi Ahli:** Label glos dan terjemahan Bahasa Indonesia diperiksa ulang oleh minimal dua penutur BISINDO kompeten sebelum masuk ke himpunan latih.

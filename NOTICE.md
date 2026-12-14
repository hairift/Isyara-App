# Pemberitahuan Atribusi dan Lisensi Pihak Ketiga (NOTICE)

Proyek **ISYARA** dimiliki dan dikelola oleh **Muhammad Arif Triyana** (`hairift@gmail.com`).
Kode sumber aplikasi Android dan skrip penelitian ML didistribusikan di bawah lisensi MIT,
sedangkan dataset, model pendeteksi landmark, dan pustaka pihak ketiga mempertahankan
lisensinya masing-masing berikut ini:

## 1. Dataset Penelitian dan Pelatihan

1. **Indonesian Sign Language (BISINDO) Hand Sign Detection Dataset**
   - Pembuat: Rhio Sutoyo et al. (BINUS University)
   - URL: https://github.com/rhiosutoyo/Indonesian-Sign-Language-BISINDO-Hand-Sign-Detection-Dataset
   - Publikasi: IEEE ICRAIE 2023 (DOI: `10.1109/ICRAIE59459.2023.10468194`)
   - Lisensi: **MIT License**
   - Peran di ISYARA: Ekstraksi landmark MediaPipe untuk pelatihan model klasifikasi alfabet BISINDO A-Z.

2. **WL-BISINDO 10-Class Keypoints & WL-BISINDO Video Corpus**
   - Pembuat Korpus Asli: Grace Oktaviani Kindy, Glenn Leonali, Henry Lucky (BINUS University)
   - Publikasi: Procedia Computer Science 2025 (DOI: `10.1016/j.procs.2025.08.277`)
   - URL Keypoints: https://huggingface.co/datasets/sigawari/wl-bisindo-10class
   - URL Repositori Asli: https://github.com/AceKinnn/WL-BISINDO
   - Lisensi: **Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)**
   - Peran di ISYARA: Pelatihan dan evaluasi *Signer-Independent* untuk model sekuens 10 kata BISINDO (`apa`, `belajar`, `hari`, `maaf`, `makan`, `saya`, `siapa`, `teman`, `terima_kasih`, `tuli`).

3. **Indonesian Sign Language (BISINDO) Dataset: Landmark Extraction for capturing Non-Manual Markers (Referensi Riset)**
   - Pembuat: Muhammad Anang Ayman Ramadhana, Nicholas Ho, Jason Luman, Rhio Sutoyo (BINUS University)
   - URL: https://data.mendeley.com/datasets/yzhzkzbnmw (DOI: `10.17632/yzhzkzbnmw.3`)
   - Lisensi: **CC BY 4.0**

4. **Indonesian Sign Language (SIBI) 20 Classes Keypoints (Referensi SIBI Terpisah)**
   - URL: https://huggingface.co/datasets/zwischensternen/indonesian-sign-language-sibi-20-classes-keypoints
   - Lisensi: **CC BY-NC 4.0**
   - Catatan: Tidak dicampurkan ke dalam pelatihan model BISINDO v1.

## 2. Pustaka dan Aset AI Open-Source

- **MediaPipe Tasks Vision (`hand_landmarker.task`, `holistic_landmarker.task`)**: Google LLC, **Apache License 2.0**.
- **LiteRT (AI Edge)**: Google LLC, **Apache License 2.0**.
- **Android Jetpack (Compose, CameraX, Room, DataStore, WorkManager, Media3 Transformer)**: Google LLC, **Apache License 2.0**.
- **Dagger Hilt**: Google LLC, **Apache License 2.0**.
- **PyTorch**: Meta / Linux Foundation, **BSD-3-Clause License**.
- **Scikit-learn, NumPy, Pandas**: **BSD-3-Clause License**.

"""Ekstraksi landmark MediaPipe dan normalisasi deterministik identik dengan kode Android Kotlin."""

import json
import math
from pathlib import Path

import cv2
import mediapipe as mp
import numpy as np
from mediapipe.tasks import python as mp_python
from mediapipe.tasks.python import vision as mp_vision

AKAR_PROYEK = Path(__file__).resolve().parents[2]
DIREKTORI_MENTAH = AKAR_PROYEK / "ml" / "datasets" / "data_mentah"
DIREKTORI_TERPROSES = AKAR_PROYEK / "ml" / "datasets" / "data_terproses"
MODEL_TANGAN = AKAR_PROYEK / "app" / "src" / "main" / "assets" / "models" / "hand_landmarker.task"

JUMLAH_FITUR_STATIS = 136
PANJANG_JENDELA_TEMPORAL = 60
JUMLAH_FITUR_HOLISTIK = 244

URUTAN_POSE_12 = [
    "left_shoulder", "right_shoulder",
    "left_elbow", "right_elbow",
    "left_wrist", "right_wrist",
    "left_pinky", "right_pinky",
    "left_index", "right_index",
    "left_thumb", "right_thumb",
]


def normalisasi_statis_dua_tangan(tangan_kiri: list, tangan_kanan: list) -> np.ndarray:
    """Menghasilkan vektor 136 fitur identik dengan NormalisatorLandmark.normalisasiStatisDuaTangan."""
    keluaran = np.zeros(JUMLAH_FITUR_STATIS, dtype=np.float32)
    kiri_valid = len(tangan_kiri) >= 21
    kanan_valid = len(tangan_kanan) >= 21
    if not kiri_valid and not kanan_valid:
        return keluaran

    def isi_slot(titik: list, offset: int) -> float:
        if len(titik) < 21:
            return 0.0
        p0 = titik[0]
        p9 = titik[9]
        panjang_telapak = max(
            math.sqrt((p9[0] - p0[0]) ** 2 + (p9[1] - p0[1]) ** 2 + (p9[2] - p0[2]) ** 2),
            1e-4,
        )
        for i in range(21):
            t = titik[i]
            basis = offset + i * 3
            keluaran[basis] = (t[0] - p0[0]) / panjang_telapak
            keluaran[basis + 1] = (t[1] - p0[1]) / panjang_telapak
            keluaran[basis + 2] = (t[2] - p0[2]) / panjang_telapak
        return panjang_telapak

    skala_kiri = isi_slot(tangan_kiri, 0)
    skala_kanan = isi_slot(tangan_kanan, 63)

    offset_relasi = 126
    if skala_kiri > 0.0 and skala_kanan > 0.0:
        skala_rata = (skala_kiri + skala_kanan) * 0.5
    elif skala_kiri > 0.0:
        skala_rata = skala_kiri
    else:
        skala_rata = max(skala_kanan, 1e-4)

    if kiri_valid and kanan_valid:
        dx = (tangan_kanan[0][0] - tangan_kiri[0][0]) / skala_rata
        dy = (tangan_kanan[0][1] - tangan_kiri[0][1]) / skala_rata
        keluaran[offset_relasi] = dx
        keluaran[offset_relasi + 1] = dy
        keluaran[offset_relasi + 2] = math.hypot(dx, dy)
        keluaran[offset_relasi + 8] = math.hypot(tangan_kiri[8][0] - tangan_kanan[8][0], tangan_kiri[8][1] - tangan_kanan[8][1]) / skala_rata
        keluaran[offset_relasi + 9] = math.hypot(tangan_kiri[4][0] - tangan_kanan[4][0], tangan_kiri[4][1] - tangan_kanan[4][1]) / skala_rata

    tangan_utama = tangan_kanan if kanan_valid else tangan_kiri
    skala_utama = skala_kanan if kanan_valid else skala_kiri
    if len(tangan_utama) >= 21 and skala_utama > 0.0:
        for k, idx_ujung in enumerate([4, 8, 12, 16, 20]):
            jarak = math.hypot(tangan_utama[0][0] - tangan_utama[idx_ujung][0], tangan_utama[0][1] - tangan_utama[idx_ujung][1])
            keluaran[offset_relasi + 3 + k] = jarak / skala_utama

    return keluaran


def normalisasi_frame_holistik(pose12: list, kiri21: list, kanan21: list, wajah68: list) -> np.ndarray:
    """Menghasilkan vektor 244 fitur identik dengan NormalisatorLandmark.normalisasiFrameHolistik."""
    keluaran = np.zeros(JUMLAH_FITUR_HOLISTIK, dtype=np.float32)
    pose_valid = len(pose12) >= 2
    bahu_kiri = pose12[0] if pose_valid else (0.55, 0.5)
    bahu_kanan = pose12[1] if pose_valid else (0.45, 0.5)

    pusat_x = (bahu_kiri[0] + bahu_kanan[0]) * 0.5
    pusat_y = (bahu_kiri[1] + bahu_kanan[1]) * 0.5
    skala_bahu = max(math.hypot(bahu_kiri[0] - bahu_kanan[0], bahu_kiri[1] - bahu_kanan[1]), 0.05)

    kursor = 0
    for daftar, jumlah_target in [(pose12, 12), (kiri21, 21), (kanan21, 21), (wajah68, 68)]:
        tersedia = len(daftar) >= jumlah_target
        for i in range(jumlah_target):
            if tersedia:
                x, y = daftar[i]
                if not (x == 0.0 and y == 0.0):
                    keluaran[kursor] = max(-5.0, min(5.0, (x - pusat_x) / skala_bahu))
                    keluaran[kursor + 1] = max(-5.0, min(5.0, (y - pusat_y) / skala_bahu))
            kursor += 2
    return keluaran


def proses_dataset_alfabet_mit() -> Path:
    """Mengekstrak fitur 136D dari 520 foto alfabet BISINDO A-Z menggunakan MediaPipe HandLandmarker."""
    DIREKTORI_TERPROSES.mkdir(parents=True, exist_ok=True)
    jalur_keluaran = DIREKTORI_TERPROSES / "alfabet_bisindo_136d.npz"
    folder_gambar = DIREKTORI_MENTAH / "bisindo_alfabet_mit" / "collectedimages"
    if not folder_gambar.exists():
        raise FileNotFoundError(f"Folder gambar tidak ditemukan: {folder_gambar}")

    opsi = mp_vision.HandLandmarkerOptions(
        base_options=mp_python.BaseOptions(model_asset_path=str(MODEL_TANGAN)),
        running_mode=mp_vision.RunningMode.IMAGE,
        num_hands=2,
        min_hand_detection_confidence=0.35,
        min_hand_presence_confidence=0.35,
    )

    daftar_kelas = sorted([d.name for d in folder_gambar.iterdir() if d.is_dir()])
    peta_label = {nama: idx for idx, nama in enumerate(daftar_kelas)}

    fitur_list = []
    label_list = []
    total_foto = 0
    terdeteksi = 0

    with mp_vision.HandLandmarker.create_from_options(opsi) as detektor:
        for nama_kelas in daftar_kelas:
            folder_kelas = folder_gambar / nama_kelas
            for jalur_foto in sorted(folder_kelas.glob("*.jpg")):
                total_foto += 1
                img_bgr = cv2.imread(str(jalur_foto))
                if img_bgr is None:
                    continue
                img_rgb = cv2.cvtColor(img_bgr, cv2.COLOR_BGR2RGB)
                mp_img = mp.Image(image_format=mp.ImageFormat.SRGB, data=img_rgb)
                hasil = detektor.detect(mp_img)

                if not hasil.hand_landmarks:
                    # Coba rotasi atau kontras ringan bila deteksi awal meleset pada foto gelap.
                    img_terang = cv2.convertScaleAbs(img_rgb, alpha=1.2, beta=15)
                    hasil = detektor.detect(mp.Image(image_format=mp.ImageFormat.SRGB, data=img_terang))

                if not hasil.hand_landmarks:
                    continue

                terdeteksi += 1
                kiri, kanan = [], []
                for idx, lm_tangan in enumerate(hasil.hand_landmarks):
                    daftar_titik = [(lm.x, lm.y, lm.z) for lm in lm_tangan]
                    sisi = ""
                    if hasil.handedness and idx < len(hasil.handedness) and hasil.handedness[idx]:
                        sisi = hasil.handedness[idx][0].category_name.lower()
                    if "left" in sisi and not kiri:
                        kiri = daftar_titik
                    elif "right" in sisi and not kanan:
                        kanan = daftar_titik
                    elif not kanan:
                        kanan = daftar_titik
                    else:
                        kiri = daftar_titik

                vektor = normalisasi_statis_dua_tangan(kiri, kanan)
                fitur_list.append(vektor)
                label_list.append(peta_label[nama_kelas])

    X = np.array(fitur_list, dtype=np.float32)
    y = np.array(label_list, dtype=np.int64)
    np.savez_compressed(
        jalur_keluaran,
        X=X,
        y=y,
        daftar_kelas=np.array(daftar_kelas),
        total_foto=np.array([total_foto]),
        terdeteksi=np.array([terdeteksi]),
    )
    print(f"Ekstraksi alfabet selesai: {terdeteksi}/{total_foto} foto terdeteksi -> shape {X.shape}")
    return jalur_keluaran


def proses_dataset_dinamis_wl_bisindo() -> Path:
    """Memproses 660 JSON WL-BISINDO menjadi tensor 60x244 beserta id_signer untuk split anti-leakage."""
    DIREKTORI_TERPROSES.mkdir(parents=True, exist_ok=True)
    jalur_keluaran = DIREKTORI_TERPROSES / "dinamis_bisindo_10kelas.npz"
    akar_wl = DIREKTORI_MENTAH / "wl_bisindo_10kelas"

    daftar_json = sorted(
        list((akar_wl / "preprocess" / "landmarks_interpolated").rglob("*.json"))
        + list((akar_wl / "data_test" / "preprocess" / "landmarks_interpolated").rglob("*.json"))
    )
    if not daftar_json:
        raise FileNotFoundError("Berkas JSON WL-BISINDO tidak ditemukan.")

    kelas_unik = sorted(list({p.parent.name for p in daftar_json}))
    peta_label = {nama: idx for idx, nama in enumerate(kelas_unik)}

    daftar_X, daftar_y, daftar_signer, daftar_asal = [], [], [], []
    for jalur in daftar_json:
        isi = json.loads(jalur.read_text(encoding="utf-8"))
        asal = "data_test" if "data_test" in jalur.parts else "preprocess"
        id_signer = jalur.stem.split("_")[0]
        frames = isi.get("frames", [])
        matriks = np.zeros((PANJANG_JENDELA_TEMPORAL, JUMLAH_FITUR_HOLISTIK), dtype=np.float32)

        n = len(frames)
        if n > 0:
            for t in range(PANJANG_JENDELA_TEMPORAL):
                idx_sumber = min(n - 1, int(round((t / max(PANJANG_JENDELA_TEMPORAL - 1, 1)) * (n - 1))))
                lm = frames[idx_sumber].get("landmarks", {})
                pose_dict = lm.get("pose", {})
                pose12 = [(pose_dict[k]["x"], pose_dict[k]["y"]) for k in URUTAN_POSE_12 if k in pose_dict]
                lh_dict = lm.get("left_hand", {})
                kiri21 = [(lh_dict[str(i)]["x"], lh_dict[str(i)]["y"]) for i in range(21) if str(i) in lh_dict]
                rh_dict = lm.get("right_hand", {})
                kanan21 = [(rh_dict[str(i)]["x"], rh_dict[str(i)]["y"]) for i in range(21) if str(i) in rh_dict]
                face_dict = lm.get("face", {})
                wajah68 = [(face_dict[str(i)]["x"], face_dict[str(i)]["y"]) for i in range(68) if str(i) in face_dict]
                matriks[t] = normalisasi_frame_holistik(pose12, kiri21, kanan21, wajah68)

        daftar_X.append(matriks)
        daftar_y.append(peta_label[jalur.parent.name])
        daftar_signer.append(id_signer)
        daftar_asal.append(asal)

    X = np.array(daftar_X, dtype=np.float32)
    y = np.array(daftar_y, dtype=np.int64)
    np.savez_compressed(
        jalur_keluaran,
        X=X,
        y=y,
        daftar_kelas=np.array(kelas_unik),
        signer_ids=np.array(daftar_signer),
        asal_split=np.array(daftar_asal),
    )
    print(f"Ekstraksi dinamis WL-BISINDO selesai: {X.shape}, signer unik={sorted(set(daftar_signer))}")
    return jalur_keluaran


if __name__ == "__main__":
    proses_dataset_alfabet_mit()
    proses_dataset_dinamis_wl_bisindo()

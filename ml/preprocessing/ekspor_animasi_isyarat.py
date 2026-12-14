"""Ekspor koordinat representatif nyata untuk panduan visual & animasi 26 alfabet dan 10 kata BISINDO."""

import json
from pathlib import Path

import cv2
import mediapipe as mp
from mediapipe.tasks import python as mp_python
from mediapipe.tasks.python import vision as mp_vision

AKAR = Path(__file__).resolve().parents[2]
DIREKTORI_MENTAH = AKAR / "ml" / "datasets" / "data_mentah"
MODEL_TANGAN = AKAR / "app" / "src" / "main" / "assets" / "models" / "hand_landmarker.task"
KELUARAN = AKAR / "app" / "src" / "main" / "assets" / "data" / "animasi_isyarat_bisindo.json"

URUTAN_POSE_ATAS = [
    "left_shoulder", "right_shoulder",
    "left_elbow", "right_elbow",
    "left_wrist", "right_wrist",
]


def bulatkan_titik(titik_xy: list[tuple[float, float]]) -> list[list[float]]:
    return [[round(float(x), 3), round(float(y), 3)] for x, y in titik_xy]


def pilih_sampel_alfabet(detektor: mp_vision.HandLandmarker) -> dict[str, dict]:
    """Mengambil 1 pose tangan terbaik per huruf A-Z langsung dari dataset BISINDO MIT."""
    folder_gambar = DIREKTORI_MENTAH / "bisindo_alfabet_mit" / "collectedimages"
    hasil_alfabet: dict[str, dict] = {}

    for folder_kelas in sorted([d for d in folder_gambar.iterdir() if d.is_dir()]):
        kode = folder_kelas.name.upper()
        terbaik = None
        skor_terbaik = -1.0

        for jalur_foto in sorted(folder_kelas.glob("*.jpg")):
            img_bgr = cv2.imread(str(jalur_foto))
            if img_bgr is None:
                continue
            img_rgb = cv2.cvtColor(img_bgr, cv2.COLOR_BGR2RGB)
            mp_img = mp.Image(image_format=mp.ImageFormat.SRGB, data=img_rgb)
            det = detektor.detect(mp_img)
            if not det.hand_landmarks:
                continue

            # Prioritaskan deteksi dengan rata-rata skor kepercayaan tertinggi & batas frame wajar.
            skor_tangan = [det.handedness[i][0].score for i in range(len(det.handedness)) if det.handedness[i]]
            skor = (sum(skor_tangan) / max(len(skor_tangan), 1)) + (0.25 if len(det.hand_landmarks) == 2 else 0.0)
            semua_xy = [(lm.x, lm.y) for tangan in det.hand_landmarks for lm in tangan]
            min_x, max_x = min(p[0] for p in semua_xy), max(p[0] for p in semua_xy)
            min_y, max_y = min(p[1] for p in semua_xy), max(p[1] for p in semua_xy)
            if min_x < 0.02 or max_x > 0.98 or min_y < 0.02 or max_y > 0.98:
                skor -= 0.4

            if skor > skor_terbaik:
                skor_terbaik = skor
                kiri, kanan = [], []
                for idx, lm_tangan in enumerate(det.hand_landmarks):
                    pts = [(lm.x, lm.y) for lm in lm_tangan]
                    sisi = det.handedness[idx][0].category_name.lower() if idx < len(det.handedness) and det.handedness[idx] else ""
                    if "left" in sisi and not kiri:
                        kiri = pts
                    elif "right" in sisi and not kanan:
                        kanan = pts
                    elif not kanan:
                        kanan = pts
                    else:
                        kiri = pts
                terbaik = (kiri, kanan, min_x, max_x, min_y, max_y)

        if terbaik is None:
            continue

        kiri, kanan, min_x, max_x, min_y, max_y = terbaik
        rentang = max(max_x - min_x, max_y - min_y, 0.15)
        pusat_x = (min_x + max_x) * 0.5
        pusat_y = (min_y + max_y) * 0.5

        def norm_kotak(pts: list[tuple[float, float]]) -> list[list[float]]:
            if not pts:
                return []
            hasil = []
            for x, y in pts:
                nx = 0.5 + ((x - pusat_x) / rentang) * 0.68
                ny = 0.5 + ((y - pusat_y) / rentang) * 0.68
                hasil.append([round(min(0.95, max(0.05, nx)), 3), round(min(0.95, max(0.05, ny)), 3)])
            return hasil

        # Buat 2 frame halus (napas/penegasan sudut jari mikro) atau statis tunggal yang jernih.
        kiri_norm = norm_kotak(kiri)
        kanan_norm = norm_kotak(kanan)
        hasil_alfabet[kode] = {
            "kode": kode,
            "judul": f"Huruf BISINDO {kode}",
            "dinamis": False,
            "sumber": "BISINDO Hand Sign Detection Dataset (MIT)",
            "jumlahTangan": (1 if kiri_norm else 0) + (1 if kanan_norm else 0),
            "frames": [
                {
                    "pose": [],
                    "kepala": [],
                    "kiri": kiri_norm,
                    "kanan": kanan_norm,
                }
            ],
        }
    return hasil_alfabet


def pilih_sampel_dinamis() -> dict[str, dict]:
    """Mengambil 16 keyframe nyata per kata BISINDO dari WL-BISINDO 10-Class Keypoints (CC BY-NC 4.0)."""
    akar_wl = DIREKTORI_MENTAH / "wl_bisindo_10kelas" / "preprocess" / "landmarks_interpolated"
    hasil_kata: dict[str, dict] = {}

    for folder_kelas in sorted([d for d in akar_wl.iterdir() if d.is_dir()]):
        kode = folder_kelas.name.upper()
        kandidat = sorted(folder_kelas.glob("*.json"))
        terbaik = None
        skor_terbaik = -1

        for jalur in kandidat:
            isi = json.loads(jalur.read_text(encoding="utf-8"))
            frames = isi.get("frames", [])
            if len(frames) < 12:
                continue
            valid_tangan = sum(
                1
                for f in frames
                if len(f.get("landmarks", {}).get("right_hand", {})) >= 21
                or len(f.get("landmarks", {}).get("left_hand", {})) >= 21
            )
            if valid_tangan > skor_terbaik:
                skor_terbaik = valid_tangan
                terbaik = frames

        if not terbaik:
            continue

        total = len(terbaik)
        jumlah_kf = 16
        kf_raw = []
        semua_x, semua_y = [], []

        for k in range(jumlah_kf):
            idx = min(total - 1, int(round((k / (jumlah_kf - 1)) * (total - 1))))
            lm = terbaik[idx].get("landmarks", {})
            pose_dict = lm.get("pose", {})
            pose = [(pose_dict[nm]["x"], pose_dict[nm]["y"]) for nm in URUTAN_POSE_ATAS if nm in pose_dict]
            lh_dict = lm.get("left_hand", {})
            kiri = [(lh_dict[str(i)]["x"], lh_dict[str(i)]["y"]) for i in range(21) if str(i) in lh_dict]
            rh_dict = lm.get("right_hand", {})
            kanan = [(rh_dict[str(i)]["x"], rh_dict[str(i)]["y"]) for i in range(21) if str(i) in rh_dict]
            face_dict = lm.get("face", {})
            # Pusat kepala dari hidung/dahi agar orientasi tinggi tangan terhadap wajah jelas.
            if "4" in face_dict and "152" in face_dict:
                hx = face_dict["4"]["x"]
                hy = (face_dict["4"]["y"] + face_dict["10"]["y"]) * 0.5 if "10" in face_dict else face_dict["4"]["y"]
                rad = abs(face_dict["152"]["y"] - hy) * 0.9
                kepala = [(hx, hy), (hx, hy + rad)]
            elif "4" in face_dict:
                kepala = [(face_dict["4"]["x"], face_dict["4"]["y"])]
            else:
                kepala = []

            for px, py in pose + kiri + kanan + kepala:
                if px > 0.0 and py > 0.0:
                    semua_x.append(px)
                    semua_y.append(py)
            kf_raw.append((pose, kepala, kiri, kanan))

        if not semua_x:
            continue

        min_x, max_x = min(semua_x), max(semua_x)
        min_y, max_y = min(semua_y), max(semua_y)
        rentang = max(max_x - min_x, max_y - min_y, 0.25)
        pusat_x = (min_x + max_x) * 0.5
        pusat_y = (min_y + max_y) * 0.5

        def norm_list(pts: list[tuple[float, float]]) -> list[list[float]]:
            out = []
            for x, y in pts:
                if x == 0.0 and y == 0.0:
                    out.append([0.0, 0.0])
                else:
                    nx = 0.5 + ((x - pusat_x) / rentang) * 0.76
                    ny = 0.5 + ((y - pusat_y) / rentang) * 0.76
                    out.append([round(min(0.96, max(0.04, nx)), 3), round(min(0.96, max(0.04, ny)), 3)])
            return out

        frames_keluar = []
        for pose, kepala, kiri, kanan in kf_raw:
            frames_keluar.append(
                {
                    "pose": norm_list(pose),
                    "kepala": norm_list(kepala),
                    "kiri": norm_list(kiri),
                    "kanan": norm_list(kanan),
                }
            )

        hasil_kata[kode] = {
            "kode": kode,
            "judul": f"Isyarat BISINDO '{kode.replace('_', ' ')}'",
            "dinamis": True,
            "sumber": "WL-BISINDO 10-Class Keypoints (CC BY-NC 4.0)",
            "jumlahTangan": 2,
            "frames": frames_keluar,
        }
    return hasil_kata


def main() -> None:
    opsi = mp_vision.HandLandmarkerOptions(
        base_options=mp_python.BaseOptions(model_asset_path=str(MODEL_TANGAN)),
        running_mode=mp_vision.RunningMode.IMAGE,
        num_hands=2,
        min_hand_detection_confidence=0.35,
        min_hand_presence_confidence=0.35,
    )
    with mp_vision.HandLandmarker.create_from_options(opsi) as detektor:
        alfabet = pilih_sampel_alfabet(detektor)
    kata = pilih_sampel_dinamis()

    gabungan = {**alfabet, **kata}
    KELUARAN.parent.mkdir(parents=True, exist_ok=True)
    KELUARAN.write_text(json.dumps(gabungan, separators=(",", ":")), encoding="utf-8")
    print(f"Berhasil ekspor {len(alfabet)} huruf alfabet + {len(kata)} kata dinamis -> {KELUARAN} ({KELUARAN.stat().st_size} byte)")


if __name__ == "__main__":
    main()

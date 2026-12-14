"""Alat pengumpulan dataset BISINDO mandiri berbasis MediaPipe Holistic Task dan persetujuan partisipan."""

import argparse
import json
import time
from pathlib import Path

import cv2
import mediapipe as mp
from mediapipe.tasks import python as mp_python
from mediapipe.tasks.python import vision as mp_vision

JALUR_MODEL_HOLISTIK = Path(__file__).resolve().parents[2] / "app" / "src" / "main" / "assets" / "models" / "holistic_landmarker.task"
INDEKS_POSE_ATAS_12 = [11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22]


def buat_formulir_persetujuan(
    id_signer: str,
    wilayah_dialek: str,
    lisensi_pilihan: str,
    direktori_keluaran: Path,
) -> Path:
    """Membuat berkas catatan persetujuan partisipan sebelum perekaman dimulai."""
    formulir = {
        "versi_skema": "1.0",
        "id_signer": id_signer,
        "bahasa_isyarat": "BISINDO",
        "wilayah_dialek": wilayah_dialek,
        "lisensi_kontribusi": lisensi_pilihan,
        "hanya_simpan_landmark_anonim": True,
        "persetujuan_tertulis": True,
        "waktu_rekam_utc": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
        "catatan_validasi": "Belum divalidasi oleh penutur ahli komunitas Tuli",
    }
    direktori_keluaran.mkdir(parents=True, exist_ok=True)
    jalur_persetujuan = direktori_keluaran / f"persetujuan_{id_signer}.json"
    jalur_persetujuan.write_text(json.dumps(formulir, indent=2), encoding="utf-8")
    return jalur_persetujuan


def ekstrak_frame_holistik(hasil_holistik) -> dict:
    """Mengambil koordinat 2D terstruktur dari HolisticLandmarkerResult."""
    def konversi(daftar):
        if not daftar:
            return []
        return [[round(float(t.x), 6), round(float(t.y), 6)] for t in daftar]

    pose_penuh = konversi(hasil_holistik.pose_landmarks)
    pose_12 = [pose_penuh[i] for i in INDEKS_POSE_ATAS_12] if len(pose_penuh) > 22 else []
    return {
        "pose_12": pose_12,
        "left_hand_21": konversi(hasil_holistik.left_hand_landmarks),
        "right_hand_21": konversi(hasil_holistik.right_hand_landmarks),
    }


def rekam_sampel_webcam(
    id_signer: str,
    glos_kata: str,
    terjemahan_indonesia: str,
    durasi_detik: float,
    direktori_keluaran: Path,
) -> Path:
    """Merekam sekuens landmark dari kamera lokal tanpa menyimpan video wajah mentah."""
    if not JALUR_MODEL_HOLISTIK.exists():
        raise FileNotFoundError(f"Berkas model MediaPipe tidak ditemukan di {JALUR_MODEL_HOLISTIK}")

    kamera = cv2.VideoCapture(0)
    if not kamera.isOpened():
        raise RuntimeError("Kamera lokal tidak dapat dibuka untuk perekaman dataset.")

    opsi = mp_vision.HolisticLandmarkerOptions(
        base_options=mp_python.BaseOptions(model_asset_path=str(JALUR_MODEL_HOLISTIK)),
        running_mode=mp_vision.RunningMode.IMAGE,
    )

    daftar_frame = []
    mulai = time.time()
    with mp_vision.HolisticLandmarker.create_from_options(opsi) as detektor:
        indeks = 0
        while time.time() - mulai < durasi_detik:
            berhasil, frame_bgr = kamera.read()
            if not berhasil:
                continue
            frame_rgb = cv2.cvtColor(frame_bgr, cv2.COLOR_BGR2RGB)
            mp_gambar = mp.Image(image_format=mp.ImageFormat.SRGB, data=frame_rgb)
            hasil = detektor.detect(mp_gambar)
            daftar_frame.append(
                {
                    "frame_index": indeks,
                    "timestamp_ms": int((time.time() - mulai) * 1000),
                    "landmarks": ekstrak_frame_holistik(hasil),
                }
            )
            indeks += 1
            cv2.imshow("ISYARA Pengumpul Data Landmark (Tekan Q untuk batal)", frame_bgr)
            if cv2.waitKey(1) & 0xFF == ord("q"):
                break

    kamera.release()
    cv2.destroyAllWindows()

    rekaman = {
        "versi_skema": "1.0",
        "bahasa_isyarat": "BISINDO",
        "id_signer": id_signer,
        "glos_urutan": glos_kata.upper().split(),
        "terjemahan_indonesia": terjemahan_indonesia,
        "jumlah_frame": len(daftar_frame),
        "frames": daftar_frame,
    }
    jalur_berkas = direktori_keluaran / glos_kata.lower().replace(" ", "_") / f"{id_signer}_{int(time.time())}.json"
    jalur_berkas.parent.mkdir(parents=True, exist_ok=True)
    jalur_berkas.write_text(json.dumps(rekaman, indent=2), encoding="utf-8")
    return jalur_berkas


def utama() -> None:
    """Menjalankan CLI pengumpulan data landmark BISINDO berpersetujuan."""
    pengurai = argparse.ArgumentParser(description="Alat pengumpulan dataset landmark BISINDO untuk ISYARA")
    pengurai.add_argument("--signer", required=True, help="ID unik anonim partisipan")
    pengurai.add_argument("--wilayah", default="Indonesia", help="Varian dialek daerah BISINDO")
    pengurai.add_argument("--lisensi", default="CC BY 4.0", help="Lisensi kontribusi partisipan")
    pengurai.add_argument("--glos", required=True, help="Daftar glos dipisahkan spasi")
    pengurai.add_argument("--terjemahan", required=True, help="Terjemahan Bahasa Indonesia alami")
    pengurai.add_argument("--durasi", type=float, default=3.0, help="Durasi perekaman dalam detik")
    pengurai.add_argument("--keluaran", default="ml/datasets/rekaman_mandiri", help="Direktori penyimpanan")
    argumen = pengurai.parse_args()

    folder = Path(argumen.keluaran)
    jalur_izin = buat_formulir_persetujuan(argumen.signer, argumen.wilayah, argumen.lisensi, folder)
    print(f"Formulir persetujuan tercatat di: {jalur_izin}")
    jalur_hasil = rekam_sampel_webcam(
        id_signer=argumen.signer,
        glos_kata=argumen.glos,
        terjemahan_indonesia=argumen.terjemahan,
        durasi_detik=argumen.durasi,
        direktori_keluaran=folder,
    )
    print(f"Sampel landmark anonim berhasil disimpan: {jalur_hasil}")


if __name__ == "__main__":
    utama()

"""Skrip pengunduhan dataset BISINDO terverifikasi untuk pelatihan model ISYARA."""

import io
import json
import os
import urllib.request
import zipfile
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

DIREKTORI_DATA = Path(__file__).resolve().parent / "data_mentah"
URL_ZIP_ALFABET = (
    "https://github.com/rhiosutoyo/"
    "Indonesian-Sign-Language-BISINDO-Hand-Sign-Detection-Dataset/"
    "archive/refs/heads/master.zip"
)
URL_API_WL_BISINDO = "https://huggingface.co/api/datasets/sigawari/wl-bisindo-10class"
URL_DASAR_HF = "https://huggingface.co/datasets/sigawari/wl-bisindo-10class/resolve/main"


def unduh_bita(url_tujuan: str) -> bytes:
    """Mengunduh data biner dari URL sumber dengan header standar."""
    permintaan = urllib.request.Request(
        url_tujuan,
        headers={"User-Agent": "Isyara-Dataset-Fetcher/1.0"},
    )
    with urllib.request.urlopen(permintaan, timeout=30) as respons:
        return respons.read()


def unduh_dataset_alfabet_bisindo(direktori_tujuan: Path) -> Path:
    """Mengunduh dataset foto alfabet BISINDO A-Z berlisensi MIT."""
    folder_alfabet = direktori_tujuan / "bisindo_alfabet_mit"
    if (folder_alfabet / "collectedimages").exists():
        print(f"[Lewati] Dataset alfabet sudah tersedia di {folder_alfabet}")
        return folder_alfabet

    print("Mengunduh arsip dataset alfabet BISINDO (MIT)...")
    data_zip = unduh_bita(URL_ZIP_ALFABET)
    folder_alfabet.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(io.BytesIO(data_zip)) as arsip:
        for anggota in arsip.infolist():
            bagian_jalur = Path(anggota.filename).parts
            if len(bagian_jalur) <= 1:
                continue
            jalur_relatif = Path(*bagian_jalur[1:])
            target = folder_alfabet / jalur_relatif
            if anggota.is_dir():
                target.mkdir(parents=True, exist_ok=True)
            else:
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(arsip.read(anggota.filename))
    print(f"[Selesai] Dataset alfabet tersimpan di {folder_alfabet}")
    return folder_alfabet


def unduh_satu_berkas_hf(berkas_relatif: str, folder_tujuan: Path) -> str:
    """Mengunduh satu berkas JSON landmark dari Hugging Face bila belum ada."""
    target = folder_tujuan / berkas_relatif
    if target.exists() and target.stat().st_size > 100:
        return berkas_relatif
    target.parent.mkdir(parents=True, exist_ok=True)
    isi = unduh_bita(f"{URL_DASAR_HF}/{berkas_relatif}")
    target.write_bytes(isi)
    return berkas_relatif


def unduh_dataset_dinamis_wl_bisindo(direktori_tujuan: Path) -> Path:
    """Mengunduh 660 berkas JSON landmark MediaPipe Holistic WL-BISINDO 10 kelas."""
    folder_dinamis = direktori_tujuan / "wl_bisindo_10kelas"
    folder_dinamis.mkdir(parents=True, exist_ok=True)

    info_repo = json.loads(unduh_bita(URL_API_WL_BISINDO).decode("utf-8"))
    daftar_berkas = [
        entri["rfilename"]
        for entri in info_repo.get("siblings", [])
        if entri.get("rfilename", "").endswith(".json")
        and (
            entri["rfilename"].startswith("preprocess/landmarks_interpolated/")
            or entri["rfilename"].startswith("data_test/preprocess/landmarks_interpolated/")
        )
    ]
    daftar_berkas.extend(["README.md", "npy/labels.npy", "data_test/npy/labels.npy"])

    berkas_tersisa = [
        b
        for b in daftar_berkas
        if not (folder_dinamis / b).exists() or (folder_dinamis / b).stat().st_size <= 50
    ]
    print(f"Total berkas WL-BISINDO: {len(daftar_berkas)} | Perlu diunduh: {len(berkas_tersisa)}")

    if berkas_tersisa:
        # Batasi worker menjadi 4 agar pemakaian CPU dan jaringan tetap ringan.
        with ThreadPoolExecutor(max_workers=4) as pengelola:
            tugas = [
                pengelola.submit(unduh_satu_berkas_hf, b, folder_dinamis)
                for b in berkas_tersisa
            ]
            selesai = 0
            for hasil in as_completed(tugas):
                hasil.result()
                selesai += 1
                if selesai % 100 == 0 or selesai == len(berkas_tersisa):
                    print(f"Progres unduhan WL-BISINDO: {selesai}/{len(berkas_tersisa)}")

    print(f"[Selesai] Dataset dinamis BISINDO tersimpan di {folder_dinamis}")
    return folder_dinamis


def jalankan() -> None:
    """Titik masuk pengunduhan seluruh dataset pelatihan ISYARA."""
    DIREKTORI_DATA.mkdir(parents=True, exist_ok=True)
    unduh_dataset_alfabet_bisindo(DIREKTORI_DATA)
    unduh_dataset_dinamis_wl_bisindo(DIREKTORI_DATA)


if __name__ == "__main__":
    jalankan()

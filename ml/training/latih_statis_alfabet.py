"""Pelatihan, evaluasi, kuantisasi, dan ekspor LiteRT untuk model alfabet BISINDO A-Z (statis)."""

import json
import os
import time
from pathlib import Path

os.environ["TF_ENABLE_ONEDNN_OPTS"] = "0"

import numpy as np
import tensorflow as tf
import torch
import torch.nn as nn
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix, f1_score, precision_score, recall_score
from sklearn.model_selection import StratifiedKFold, StratifiedShuffleSplit
from sklearn.preprocessing import StandardScaler
from sklearn.svm import SVC
from torch.utils.data import DataLoader, TensorDataset

AKAR_PROYEK = Path(__file__).resolve().parents[2]
BERKAS_DATA = AKAR_PROYEK / "ml" / "datasets" / "data_terproses" / "alfabet_bisindo_136d.npz"
DIR_EVALUASI = AKAR_PROYEK / "ml" / "evaluation"
DIR_EKSPOR_ML = AKAR_PROYEK / "ml" / "models"
DIR_ASET_ANDROID = AKAR_PROYEK / "app" / "src" / "main" / "assets" / "models"


class MlpAlfabetPyTorch(nn.Module):
    """Arsitektur MLP PyTorch untuk klasifikasi vektor 136 fitur landmark tangan."""

    def __init__(self, dimensi_masuk: int, jumlah_kelas: int):
        super().__init__()
        self.jaringan = nn.Sequential(
            nn.Linear(dimensi_masuk, 256),
            nn.BatchNorm1d(256),
            nn.ReLU(),
            nn.Dropout(0.25),
            nn.Linear(256, 128),
            nn.BatchNorm1d(128),
            nn.ReLU(),
            nn.Dropout(0.2),
            nn.Linear(128, jumlah_kelas),
        )

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        return self.jaringan(x)


def latih_pytorch_mlp(X_latih: np.ndarray, y_latih: np.ndarray, X_uji: np.ndarray, jumlah_kelas: int) -> np.ndarray:
    """Melatih MLP PyTorch dengan augmentasi derau koordinat ringan hanya pada data latih."""
    torch.manual_seed(42)
    rng = np.random.default_rng(42)
    # Augmentasi 3x dengan jitter koordinat kecil agar tahan goyangan kamera.
    daftar_x = [X_latih]
    daftar_y = [y_latih]
    for _ in range(3):
        derau = rng.normal(0.0, 0.015, size=X_latih.shape).astype(np.float32)
        daftar_x.append(X_latih + derau)
        daftar_y.append(y_latih)
    X_aug = np.concatenate(daftar_x, axis=0)
    y_aug = np.concatenate(daftar_y, axis=0)

    model = MlpAlfabetPyTorch(X_latih.shape[1], jumlah_kelas)
    pengoptimal = torch.optim.AdamW(model.parameters(), lr=1.5e-3, weight_decay=1e-4)
    fungsi_rugi = nn.CrossEntropyLoss()
    pemuat = DataLoader(
        TensorDataset(torch.from_numpy(X_aug), torch.from_numpy(y_aug)),
        batch_size=32,
        shuffle=True,
    )

    model.train()
    for _ in range(55):
        for xb, yb in pemuat:
            pengoptimal.zero_grad()
            rugi = fungsi_rugi(model(xb), yb)
            rugi.backward()
            pengoptimal.step()

    model.eval()
    with torch.no_grad():
        logit = model(torch.from_numpy(X_uji))
        return logit.argmax(dim=1).numpy()


def buat_model_keras_statis(dimensi_masuk: int, jumlah_kelas: int, rata: np.ndarray, skala: np.ndarray) -> tf.keras.Model:
    """Membangun model Keras dengan lapisan normalisasi tertanam agar siap diekspor ke LiteRT."""
    masukan = tf.keras.Input(shape=(dimensi_masuk,), dtype=tf.float32, name="fitur_136")
    # Normalisasi tertanam mencegah perbedaan statistik antara Python dan Android.
    x = tf.keras.layers.Rescaling(scale=1.0 / np.maximum(skala, 1e-4), offset=-rata / np.maximum(skala, 1e-4))(masukan)
    x = tf.keras.layers.Dense(256, activation="relu")(x)
    x = tf.keras.layers.Dropout(0.25)(x)
    x = tf.keras.layers.Dense(128, activation="relu")(x)
    x = tf.keras.layers.Dropout(0.20)(x)
    keluaran = tf.keras.layers.Dense(jumlah_kelas, activation="softmax", name="probabilitas_alfabet")(x)
    model = tf.keras.Model(inputs=masukan, outputs=keluaran)
    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=1.5e-3),
        loss="sparse_categorical_crossentropy",
        metrics=["accuracy"],
    )
    return model


def konversi_dan_ukur_tflite(model_keras: tf.keras.Model, X_uji: np.ndarray, y_uji: np.ndarray, mode_kuantisasi: str, jalur_simpan: Path) -> dict:
    """Mengonversi model Keras ke .tflite serta mengukur ukuran, paritas probabilitas, akurasi, dan latensi."""
    konverter = tf.lite.TFLiteConverter.from_keras_model(model_keras)
    konverter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS]
    if mode_kuantisasi == "int8_dinamis":
        konverter.optimizations = [tf.lite.Optimize.DEFAULT]
    elif mode_kuantisasi == "float16":
        konverter.optimizations = [tf.lite.Optimize.DEFAULT]
        konverter.target_spec.supported_types = [tf.float16]

    bita_tflite = konverter.convert()
    jalur_simpan.parent.mkdir(parents=True, exist_ok=True)
    jalur_simpan.write_bytes(bita_tflite)

    penerjemah = tf.lite.Interpreter(model_content=bita_tflite, num_threads=2)
    penerjemah.allocate_tensors()
    detail_masuk = penerjemah.get_input_details()[0]
    detail_keluar = penerjemah.get_output_details()[0]

    prob_keras = model_keras.predict(X_uji, verbose=0)
    daftar_pred_tflite = []
    daftar_prob_tflite = []
    daftar_waktu_ms = []

    for i in range(len(X_uji)):
        t0 = time.perf_counter()
        penerjemah.set_tensor(detail_masuk["index"], X_uji[i : i + 1])
        penerjemah.invoke()
        keluar = penerjemah.get_tensor(detail_keluar["index"])[0]
        daftar_waktu_ms.append((time.perf_counter() - t0) * 1000.0)
        daftar_prob_tflite.append(keluar)
        daftar_pred_tflite.append(int(np.argmax(keluar)))

    prob_tflite = np.array(daftar_prob_tflite)
    selisih_maks = float(np.max(np.abs(prob_keras - prob_tflite)))
    kesepakatan_kelas = float(np.mean(np.argmax(prob_keras, axis=1) == np.array(daftar_pred_tflite)))
    akurasi_uji = float(accuracy_score(y_uji, daftar_pred_tflite))
    f1_uji = float(f1_score(y_uji, daftar_pred_tflite, average="macro", zero_division=0))

    return {
        "mode_kuantisasi": mode_kuantisasi,
        "ukuran_kb": round(len(bita_tflite) / 1024.0, 2),
        "akurasi_uji": round(akurasi_uji, 4),
        "f1_macro_uji": round(f1_uji, 4),
        "latensi_rata_ms": round(float(np.mean(daftar_waktu_ms)), 3),
        "selisih_probabilitas_maks": round(selisih_maks, 6),
        "paritas_kelas_vs_keras": round(kesepakatan_kelas, 4),
        "jalur": str(jalur_simpan),
    }


def jalankan_eksperimen_statis() -> dict:
    """Menjalankan seluruh perbandingan baseline statis alfabet BISINDO A-Z."""
    tf.random.set_seed(42)
    np.random.seed(42)

    data = np.load(BERKAS_DATA)
    X = data["X"].astype(np.float32)
    y = data["y"].astype(np.int64)
    daftar_kelas = [str(k) for k in data["daftar_kelas"]]
    jumlah_kelas = len(daftar_kelas)

    # 1. Validasi Silang Terstratifikasi 5-Fold
    skf = StratifiedKFold(n_splits=5, shuffle=True, random_state=42)
    hasil_cv = {"RandomForest": [], "RBF_SVM": [], "PyTorch_MLP": [], "Keras_MLP": []}

    for idx_latih, idx_uji in skf.split(X, y):
        X_tr, X_te = X[idx_latih], X[idx_uji]
        y_tr, y_te = y[idx_latih], y[idx_uji]

        penyekala = StandardScaler()
        X_tr_s = penyekala.fit_transform(X_tr).astype(np.float32)
        X_te_s = penyekala.transform(X_te).astype(np.float32)

        rf = RandomForestClassifier(n_estimators=200, random_state=42)
        rf.fit(X_tr_s, y_tr)
        hasil_cv["RandomForest"].append(f1_score(y_te, rf.predict(X_te_s), average="macro"))

        svm = SVC(C=10.0, kernel="rbf", random_state=42)
        svm.fit(X_tr_s, y_tr)
        hasil_cv["RBF_SVM"].append(f1_score(y_te, svm.predict(X_te_s), average="macro"))

        pred_pt = latih_pytorch_mlp(X_tr_s, y_tr, X_te_s, jumlah_kelas)
        hasil_cv["PyTorch_MLP"].append(f1_score(y_te, pred_pt, average="macro"))

        rng = np.random.default_rng(42)
        X_tr_aug = np.concatenate([X_tr, X_tr + rng.normal(0, 0.015, X_tr.shape).astype(np.float32)], axis=0)
        y_tr_aug = np.concatenate([y_tr, y_tr], axis=0)
        keras_cv = buat_model_keras_statis(X.shape[1], jumlah_kelas, penyekala.mean_.astype(np.float32), penyekala.scale_.astype(np.float32))
        keras_cv.fit(X_tr_aug, y_tr_aug, epochs=55, batch_size=32, verbose=0)
        pred_kr = np.argmax(keras_cv.predict(X_te, verbose=0), axis=1)
        hasil_cv["Keras_MLP"].append(f1_score(y_te, pred_kr, average="macro"))

    ringkasan_cv = {
        nama: {
            "f1_macro_rata": round(float(np.mean(skor)), 4),
            "f1_macro_std": round(float(np.std(skor)), 4),
        }
        for nama, skor in hasil_cv.items()
    }
    print("Ringkasan 5-Fold CV Statis A-Z:", json.dumps(ringkasan_cv, indent=2))

    # 2. Evaluasi Rinci pada Hold-out 80/20 + Ekspor & Kuantisasi LiteRT
    sss = StratifiedShuffleSplit(n_splits=1, test_size=0.2, random_state=42)
    idx_tr, idx_te = next(sss.split(X, y))
    X_tr, X_te = X[idx_tr], X[idx_te]
    y_tr, y_te = y[idx_tr], y[idx_te]

    penyekala = StandardScaler()
    penyekala.fit(X_tr)
    rng = np.random.default_rng(42)
    X_tr_aug = np.concatenate([X_tr] + [X_tr + rng.normal(0, 0.015, X_tr.shape).astype(np.float32) for _ in range(3)], axis=0)
    y_tr_aug = np.concatenate([y_tr] * 4, axis=0)

    model_final = buat_model_keras_statis(
        X.shape[1],
        jumlah_kelas,
        penyekala.mean_.astype(np.float32),
        penyekala.scale_.astype(np.float32),
    )
    model_final.fit(X_tr_aug, y_tr_aug, epochs=65, batch_size=32, verbose=0)
    pred_uji = np.argmax(model_final.predict(X_te, verbose=0), axis=1)

    DIR_EVALUASI.mkdir(parents=True, exist_ok=True)
    DIR_EKSPOR_ML.mkdir(parents=True, exist_ok=True)
    DIR_ASET_ANDROID.mkdir(parents=True, exist_ok=True)

    varian_tflite = [
        konversi_dan_ukur_tflite(model_final, X_te, y_te, "float32", DIR_EKSPOR_ML / "bisindo_alfabet_statis_fp32.tflite"),
        konversi_dan_ukur_tflite(model_final, X_te, y_te, "float16", DIR_EKSPOR_ML / "bisindo_alfabet_statis_fp16.tflite"),
        konversi_dan_ukur_tflite(model_final, X_te, y_te, "int8_dinamis", DIR_EKSPOR_ML / "bisindo_alfabet_statis_int8.tflite"),
    ]

    # Pilih varian float16 (ukuran setengah, akurasi identik dengan float32) atau int8 bila paritas >= 0.99
    kandidat_terbaik = varian_tflite[2] if varian_tflite[2]["paritas_kelas_vs_keras"] >= 0.99 else varian_tflite[1]
    jalur_android = DIR_ASET_ANDROID / "bisindo_alfabet_statis.tflite"
    jalur_android.write_bytes(Path(kandidat_terbaik["jalur"]).read_bytes())

    metadata = {
        "nama_model": "ISYARA BISINDO Alfabet Statis A-Z",
        "bahasa_isyarat": "BISINDO",
        "daftar_label": daftar_kelas,
        "dimensi_masukan": [1, int(X.shape[1])],
        "ambang_keyakinan": 0.60,
        "catatan_lisensi": "MIT License (Dataset Rhio Sutoyo, 520 citra A-Z)",
    }
    (DIR_ASET_ANDROID / "bisindo_alfabet_statis_meta.json").write_text(json.dumps(metadata, indent=2), encoding="utf-8")

    laporan_per_kelas = classification_report(y_te, pred_uji, target_names=daftar_kelas, output_dict=True, zero_division=0)
    matriks = confusion_matrix(y_te, pred_uji).tolist()

    laporan_akhir = {
        "dataset": {
            "nama": "BISINDO Hand Sign Detection Dataset (MIT)",
            "total_sampel_terdeteksi": int(len(X)),
            "total_foto_awal": int(data["total_foto"][0]),
            "jumlah_kelas": jumlah_kelas,
            "dimensi_fitur": int(X.shape[1]),
            "catatan_keterbatasan": "Foto diambil pada kondisi pencahayaan dan signer homogen; akurasi di perangkat nyata dengan berbagai pengguna dan latar acak wajib diuji terpisah.",
        },
        "perbandingan_5fold_cv": ringkasan_cv,
        "evaluasi_holdout_20_persen": {
            "akurasi": round(float(accuracy_score(y_te, pred_uji)), 4),
            "precision_macro": round(float(precision_score(y_te, pred_uji, average="macro", zero_division=0)), 4),
            "recall_macro": round(float(recall_score(y_te, pred_uji, average="macro", zero_division=0)), 4),
            "f1_macro": round(float(f1_score(y_te, pred_uji, average="macro", zero_division=0)), 4),
            "jumlah_uji": int(len(y_te)),
            "per_kelas": laporan_per_kelas,
            "confusion_matrix": matriks,
        },
        "eksperimen_optimasi_litert": varian_tflite,
        "model_terpilih_android": {
            "mode": kandidat_terbaik["mode_kuantisasi"],
            "jalur_aset": str(jalur_android),
            "ukuran_kb": kandidat_terbaik["ukuran_kb"],
        },
    }
    (DIR_EVALUASI / "laporan_statis_alfabet.json").write_text(json.dumps(laporan_akhir, indent=2), encoding="utf-8")
    print("Selesai pelatihan statis alfabet. Laporan tersimpan di ml/evaluation/laporan_statis_alfabet.json")
    return laporan_akhir


if __name__ == "__main__":
    jalankan_eksperimen_statis()

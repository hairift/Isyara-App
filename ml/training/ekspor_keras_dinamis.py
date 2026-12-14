"""Pelatihan model Keras Temporal murni TFLITE_BUILTINS dan ekspor kuantisasi LiteRT untuk Android."""

import json
import os
import time
from pathlib import Path

os.environ["TF_ENABLE_ONEDNN_OPTS"] = "0"

import numpy as np
import tensorflow as tf
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix, f1_score, precision_score, recall_score

tf.config.threading.set_intra_op_parallelism_threads(2)
tf.config.threading.set_inter_op_parallelism_threads(2)

AKAR_PROYEK = Path(__file__).resolve().parents[2]
BERKAS_DATA = AKAR_PROYEK / "ml" / "datasets" / "data_terproses" / "dinamis_bisindo_10kelas.npz"
DIR_EVALUASI = AKAR_PROYEK / "ml" / "evaluation"
DIR_EKSPOR_ML = AKAR_PROYEK / "ml" / "models"
DIR_ASET_ANDROID = AKAR_PROYEK / "app" / "src" / "main" / "assets" / "models"


def buat_model_keras_dinamis(jumlah_kelas: int, batch_tetap: int | None) -> tf.keras.Model:
    """Arsitektur temporal Conv1D + Multi-Head Attention 100% kompatibel TFLITE_BUILTINS."""
    masukan = tf.keras.Input(shape=(60, 244), batch_size=batch_tetap, dtype=tf.float32, name="sekuens_60x244")
    geser = tf.keras.layers.ZeroPadding1D(padding=(1, 0))(masukan)[:, :60, :]
    kecepatan = tf.keras.layers.Subtract()([masukan, geser])
    gabung = tf.keras.layers.Concatenate(axis=-1)([masukan, kecepatan])

    x = tf.keras.layers.Conv1D(96, kernel_size=3, padding="same", activation="relu")(gabung)
    x = tf.keras.layers.Dropout(0.20)(x)
    x = tf.keras.layers.Conv1D(96, kernel_size=5, padding="same", activation="relu")(x)
    x = tf.keras.layers.Dropout(0.20)(x)
    atensi = tf.keras.layers.MultiHeadAttention(num_heads=4, key_dim=24, dropout=0.15)(x, x)
    x = tf.keras.layers.Add()([x, atensi])
    x = tf.keras.layers.LayerNormalization()(x)

    fitur = tf.keras.layers.Concatenate()([
        tf.keras.layers.GlobalAveragePooling1D()(x),
        tf.keras.layers.GlobalMaxPooling1D()(x),
    ])
    fitur = tf.keras.layers.Dropout(0.30)(fitur)
    fitur = tf.keras.layers.Dense(64, activation="relu")(fitur)
    keluaran = tf.keras.layers.Dense(jumlah_kelas, activation="softmax", name="probabilitas_kata")(fitur)

    model = tf.keras.Model(inputs=masukan, outputs=keluaran)
    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=1.2e-3),
        loss="sparse_categorical_crossentropy",
        metrics=["accuracy"],
    )
    return model


def ekspor_dan_ukur(model_ekspor: tf.keras.Model, X_te: np.ndarray, y_te: np.ndarray, mode: str, jalur: Path) -> dict:
    """Mengonversi ke .tflite dan mengukur ukuran, akurasi, latensi, serta paritas keluaran."""
    konverter = tf.lite.TFLiteConverter.from_keras_model(model_ekspor)
    konverter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS]
    if mode == "int8_dinamis":
        konverter.optimizations = [tf.lite.Optimize.DEFAULT]
    elif mode == "float16":
        konverter.optimizations = [tf.lite.Optimize.DEFAULT]
        konverter.target_spec.supported_types = [tf.float16]

    bita = konverter.convert()
    jalur.parent.mkdir(parents=True, exist_ok=True)
    jalur.write_bytes(bita)

    interp = tf.lite.Interpreter(model_content=bita, num_threads=2)
    interp.allocate_tensors()
    in_det = interp.get_input_details()[0]
    out_det = interp.get_output_details()[0]

    prob_keras = model_ekspor.predict(X_te, batch_size=1, verbose=0)
    pred_tfl, prob_tfl, waktu_ms = [], [], []
    for i in range(len(X_te)):
        t0 = time.perf_counter()
        interp.set_tensor(in_det["index"], X_te[i : i + 1])
        interp.invoke()
        keluar = interp.get_tensor(out_det["index"])[0]
        waktu_ms.append((time.perf_counter() - t0) * 1000.0)
        prob_tfl.append(keluar)
        pred_tfl.append(int(np.argmax(keluar)))

    prob_tfl = np.array(prob_tfl)
    return {
        "mode_kuantisasi": mode,
        "ukuran_kb": round(len(bita) / 1024.0, 2),
        "test_unseen_akurasi": round(float(accuracy_score(y_te, pred_tfl)), 4),
        "test_unseen_f1": round(float(f1_score(y_te, pred_tfl, average="macro", zero_division=0)), 4),
        "latensi_rata_ms": round(float(np.mean(waktu_ms)), 3),
        "selisih_probabilitas_maks": round(float(np.max(np.abs(prob_keras - prob_tfl))), 6),
        "paritas_kelas_vs_keras": round(float(np.mean(np.argmax(prob_keras, axis=1) == np.array(pred_tfl))), 4),
        "jalur": str(jalur),
    }


def utama() -> None:
    tf.random.set_seed(42)
    np.random.seed(42)

    data = np.load(BERKAS_DATA)
    X_mentah = data["X"].astype(np.float32)
    y = data["y"].astype(np.int64)
    daftar_kelas = [str(k) for k in data["daftar_kelas"]]
    signer_ids = data["signer_ids"]
    asal_split = data["asal_split"]
    jumlah_kelas = len(daftar_kelas)

    mask_latih = np.isin(signer_ids, ["signer0", "signer1", "signer2", "signer3"]) & (asal_split == "preprocess")
    mask_val = (signer_ids == "signer4") & (asal_split == "preprocess")
    mask_uji = np.isin(signer_ids, ["signer5", "signer6", "signer7"])
    mask_uji_sd = (asal_split == "data_test") & np.isin(signer_ids, ["signer0", "signer1", "signer2", "signer3", "signer4"])

    X_tr, y_tr = X_mentah[mask_latih], y[mask_latih]
    X_val, y_val = X_mentah[mask_val], y[mask_val]
    X_te, y_te = X_mentah[mask_uji], y[mask_uji]

    rng = np.random.default_rng(42)
    X_tr_aug = np.concatenate([
        X_tr,
        X_tr * rng.uniform(0.92, 1.08, (len(X_tr), 1, 1)).astype(np.float32) + rng.normal(0, 0.012, X_tr.shape).astype(np.float32),
        np.roll(X_tr, 2, axis=1) + rng.normal(0, 0.01, X_tr.shape).astype(np.float32),
    ], axis=0)
    y_tr_aug = np.concatenate([y_tr, y_tr, y_tr], axis=0)

    model_latih = buat_model_keras_dinamis(jumlah_kelas, batch_tetap=None)
    terbaik_val = -1.0
    terbaik_bobot = None
    for _ in range(32):
        model_latih.fit(X_tr_aug, y_tr_aug, epochs=1, batch_size=32, verbose=0)
        p_val = np.argmax(model_latih(X_val, training=False).numpy(), axis=1)
        f1_v = f1_score(y_val, p_val, average="macro", zero_division=0)
        if f1_v >= terbaik_val:
            terbaik_val = f1_v
            terbaik_bobot = model_latih.get_weights()

    if terbaik_bobot is not None:
        model_latih.set_weights(terbaik_bobot)

    model_ekspor = buat_model_keras_dinamis(jumlah_kelas, batch_tetap=1)
    model_ekspor.set_weights(model_latih.get_weights())

    varian = [
        ekspor_dan_ukur(model_ekspor, X_te, y_te, "float32", DIR_EKSPOR_ML / "bisindo_kata_dinamis_fp32.tflite"),
        ekspor_dan_ukur(model_ekspor, X_te, y_te, "float16", DIR_EKSPOR_ML / "bisindo_kata_dinamis_fp16.tflite"),
        ekspor_dan_ukur(model_ekspor, X_te, y_te, "int8_dinamis", DIR_EKSPOR_ML / "bisindo_kata_dinamis_int8.tflite"),
    ]
    print("[Keras LiteRT Varian]", json.dumps(varian, indent=2), flush=True)

    terpilih = varian[1] if varian[1]["paritas_kelas_vs_keras"] >= 0.98 else varian[0]
    jalur_android = DIR_ASET_ANDROID / "bisindo_kata_dinamis.tflite"
    jalur_android.parent.mkdir(parents=True, exist_ok=True)
    jalur_android.write_bytes(Path(terpilih["jalur"]).read_bytes())

    metadata = {
        "nama_model": "ISYARA BISINDO Kata Dinamis (10 Kelas)",
        "bahasa_isyarat": "BISINDO",
        "daftar_label": daftar_kelas,
        "dimensi_masukan": [1, 60, 244],
        "ambang_keyakinan": 0.58,
        "catatan_lisensi": "CC BY-NC 4.0 (Dataset WL-BISINDO 10-Class Keypoints)",
    }
    (DIR_ASET_ANDROID / "bisindo_kata_dinamis_meta.json").write_text(json.dumps(metadata, indent=2), encoding="utf-8")

    pred_unseen = np.argmax(model_ekspor.predict(X_te, batch_size=1, verbose=0), axis=1)
    pred_sd = np.argmax(model_ekspor.predict(X_mentah[mask_uji_sd], batch_size=1, verbose=0), axis=1)

    hasil_pt = {}
    jalur_pt = DIR_EVALUASI / "hasil_pytorch_dinamis.json"
    if jalur_pt.exists():
        hasil_pt = json.loads(jalur_pt.read_text(encoding="utf-8"))

    laporan = {
        "dataset": {
            "nama": "WL-BISINDO 10-Class Keypoints (CC BY-NC 4.0)",
            "jumlah_kelas": jumlah_kelas,
            "daftar_kelas": daftar_kelas,
            "split_signer_independent": {
                "train_signers": ["signer0", "signer1", "signer2", "signer3"],
                "jumlah_train": int(len(X_tr)),
                "val_signer": ["signer4"],
                "jumlah_val": int(len(X_val)),
                "test_unseen_signers": ["signer5", "signer6", "signer7"],
                "jumlah_test_unseen": int(len(X_te)),
            },
        },
        "perbandingan_arsitektur_pytorch": hasil_pt.get("perbandingan_arsitektur_pytorch", []),
        "evaluasi_model_ekspor_android": {
            "arsitektur": "Temporal Conv1D + Multi-Head Self-Attention (TFLITE_BUILTINS)",
            "val_signer4_f1": round(float(terbaik_val), 4),
            "akurasi_seen_signers_data_test": round(float(accuracy_score(y[mask_uji_sd], pred_sd)), 4),
            "akurasi_unseen_signers": round(float(accuracy_score(y_te, pred_unseen)), 4),
            "precision_macro_unseen": round(float(precision_score(y_te, pred_unseen, average="macro", zero_division=0)), 4),
            "recall_macro_unseen": round(float(recall_score(y_te, pred_unseen, average="macro", zero_division=0)), 4),
            "f1_macro_unseen": round(float(f1_score(y_te, pred_unseen, average="macro", zero_division=0)), 4),
            "per_kelas_unseen": classification_report(y_te, pred_unseen, target_names=daftar_kelas, output_dict=True, zero_division=0),
            "confusion_matrix_unseen": confusion_matrix(y_te, pred_unseen).tolist(),
        },
        "eksperimen_ctc_beam_search": hasil_pt.get("eksperimen_ctc_beam_search", {}),
        "eksperimen_optimasi_litert": varian,
        "model_terpilih_android": {
            "mode": terpilih["mode_kuantisasi"],
            "jalur_aset": str(jalur_android),
            "ukuran_kb": terpilih["ukuran_kb"],
        },
    }
    (DIR_EVALUASI / "laporan_dinamis_kata.json").write_text(json.dumps(laporan, indent=2), encoding="utf-8")
    print("Selesai ekspor dinamis LiteRT. Laporan tersimpan di ml/evaluation/laporan_dinamis_kata.json", flush=True)


if __name__ == "__main__":
    utama()

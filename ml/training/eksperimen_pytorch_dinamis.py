"""Eksperimen perbandingan PyTorch (LSTM, BiLSTM, GRU, Transformer Encoder, dan BiLSTM-CTC + Beam Search)."""

import json
import math
import time
from pathlib import Path

import numpy as np
import torch
import torch.nn as nn
from sklearn.metrics import accuracy_score, f1_score, precision_score, recall_score
from torch.utils.data import DataLoader, TensorDataset

torch.set_num_threads(2)

AKAR_PROYEK = Path(__file__).resolve().parents[2]
BERKAS_DATA = AKAR_PROYEK / "ml" / "datasets" / "data_terproses" / "dinamis_bisindo_10kelas.npz"
DIR_EVALUASI = AKAR_PROYEK / "ml" / "evaluation"


def hitung_kecepatan_dan_gabung(X: np.ndarray) -> np.ndarray:
    """Menggabungkan koordinat ternormalisasi (244) dengan kecepatan delta antarframe (244)."""
    delta = np.zeros_like(X)
    delta[:, 1:, :] = X[:, 1:, :] - X[:, :-1, :]
    return np.concatenate([X, delta], axis=-1)


def augmentasi_sekuens_latih(X: np.ndarray, y: np.ndarray, faktor: int = 2) -> tuple[np.ndarray, np.ndarray]:
    """Augmentasi koordinat spasial dan pergeseran waktu ringan khusus himpunan latih."""
    rng = np.random.default_rng(42)
    daftar_x, daftar_y = [X], [y]
    for _ in range(faktor):
        skala = rng.uniform(0.92, 1.08, size=(len(X), 1, 1)).astype(np.float32)
        derau = rng.normal(0.0, 0.012, size=X.shape).astype(np.float32)
        x_baru = X * skala + derau
        geser = int(rng.integers(-2, 3))
        if geser != 0:
            x_baru = np.roll(x_baru, shift=geser, axis=1)
        daftar_x.append(x_baru)
        daftar_y.append(y)
    return np.concatenate(daftar_x, axis=0), np.concatenate(daftar_y, axis=0)


class ModelRekurenPyTorch(nn.Module):
    """Mendukung eksperimen LSTM, BiLSTM, dan GRU pada sekuens landmark."""

    def __init__(self, jenis: str, dim_masuk: int, dim_tersembunyi: int, jumlah_kelas: int):
        super().__init__()
        self.proyeksi = nn.Sequential(
            nn.Linear(dim_masuk, 96),
            nn.LayerNorm(96),
            nn.ReLU(),
            nn.Dropout(0.25),
        )
        bidir = jenis == "BiLSTM"
        if jenis in ("LSTM", "BiLSTM"):
            self.rekuren = nn.LSTM(
                96, dim_tersembunyi, num_layers=2, batch_first=True, dropout=0.25, bidirectional=bidir
            )
        else:
            self.rekuren = nn.GRU(
                96, dim_tersembunyi, num_layers=2, batch_first=True, dropout=0.25, bidirectional=False
            )
        dim_keluar = dim_tersembunyi * (2 if bidir else 1)
        self.kepala = nn.Sequential(
            nn.LayerNorm(dim_keluar * 2),
            nn.Dropout(0.30),
            nn.Linear(dim_keluar * 2, jumlah_kelas),
        )

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        h = self.proyeksi(x)
        keluaran, _ = self.rekuren(h)
        return self.kepala(torch.cat([keluaran.mean(dim=1), keluaran.max(dim=1).values], dim=-1))


class PengodePosisi(nn.Module):
    """Pengodean posisi sinusoidal untuk arsitektur Transformer Encoder."""

    def __init__(self, d_model: int, panjang_maks: int = 120):
        super().__init__()
        pe = torch.zeros(panjang_maks, d_model)
        posisi = torch.arange(0, panjang_maks, dtype=torch.float).unsqueeze(1)
        pembagi = torch.exp(torch.arange(0, d_model, 2).float() * (-math.log(10000.0) / d_model))
        pe[:, 0::2] = torch.sin(posisi * pembagi)
        pe[:, 1::2] = torch.cos(posisi * pembagi)
        self.register_buffer("pe", pe.unsqueeze(0))

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        return x + self.pe[:, : x.size(1), :]


class ModelTransformerPyTorch(nn.Module):
    """Transformer Encoder untuk menangkap hubungan gerak antarframe."""

    def __init__(self, dim_masuk: int, d_model: int, jumlah_kelas: int):
        super().__init__()
        self.proyeksi = nn.Sequential(
            nn.Linear(dim_masuk, d_model),
            nn.LayerNorm(d_model),
            nn.GELU(),
            nn.Dropout(0.20),
        )
        self.posisi = PengodePosisi(d_model)
        lapisan = nn.TransformerEncoderLayer(
            d_model=d_model, nhead=4, dim_feedforward=d_model * 2, dropout=0.25, batch_first=True
        )
        self.encoder = nn.TransformerEncoder(lapisan, num_layers=2)
        self.kepala = nn.Sequential(
            nn.LayerNorm(d_model * 2),
            nn.Dropout(0.30),
            nn.Linear(d_model * 2, jumlah_kelas),
        )

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        h = self.posisi(self.proyeksi(x))
        h = self.encoder(h)
        return self.kepala(torch.cat([h.mean(dim=1), h.max(dim=1).values], dim=-1))


def latih_dan_uji(
    nama: str,
    model: nn.Module,
    X_tr: np.ndarray,
    y_tr: np.ndarray,
    X_val: np.ndarray,
    y_val: np.ndarray,
    X_te: np.ndarray,
    y_te: np.ndarray,
    epochs: int = 26,
) -> dict:
    """Melatih satu arsitektur PyTorch dengan validasi ketat pada signer4."""
    t_mulai = time.perf_counter()
    torch.manual_seed(42)
    pengoptimal = torch.optim.AdamW(model.parameters(), lr=1.2e-3, weight_decay=5e-4)
    penjadwal = torch.optim.lr_scheduler.CosineAnnealingLR(pengoptimal, T_max=epochs)
    rugi_fn = nn.CrossEntropyLoss(label_smoothing=0.05)

    pemuat = DataLoader(TensorDataset(torch.from_numpy(X_tr), torch.from_numpy(y_tr)), batch_size=32, shuffle=True)
    terbaik_val_f1 = -1.0
    state_terbaik = None

    for _ in range(epochs):
        model.train()
        for xb, yb in pemuat:
            pengoptimal.zero_grad()
            rugi = rugi_fn(model(xb), yb)
            rugi.backward()
            torch.nn.utils.clip_grad_norm_(model.parameters(), 1.0)
            pengoptimal.step()
        penjadwal.step()

        model.eval()
        with torch.no_grad():
            pred_val = model(torch.from_numpy(X_val)).argmax(dim=1).numpy()
            val_f1 = f1_score(y_val, pred_val, average="macro", zero_division=0)
            if val_f1 >= terbaik_val_f1:
                terbaik_val_f1 = val_f1
                state_terbaik = {k: v.cpu().clone() for k, v in model.state_dict().items()}

    if state_terbaik is not None:
        model.load_state_dict(state_terbaik)
    model.eval()
    with torch.no_grad():
        pred_val = model(torch.from_numpy(X_val)).argmax(dim=1).numpy()
        pred_te = model(torch.from_numpy(X_te)).argmax(dim=1).numpy()

    durasi = round(time.perf_counter() - t_mulai, 2)
    hasil = {
        "arsitektur": nama,
        "durasi_latih_detik": durasi,
        "val_signer4_akurasi": round(float(accuracy_score(y_val, pred_val)), 4),
        "val_signer4_f1": round(float(f1_score(y_val, pred_val, average="macro", zero_division=0)), 4),
        "test_unseen_akurasi": round(float(accuracy_score(y_te, pred_te)), 4),
        "test_unseen_precision": round(float(precision_score(y_te, pred_te, average="macro", zero_division=0)), 4),
        "test_unseen_recall": round(float(recall_score(y_te, pred_te, average="macro", zero_division=0)), 4),
        "test_unseen_f1": round(float(f1_score(y_te, pred_te, average="macro", zero_division=0)), 4),
    }
    print(f"[PyTorch {nama}] ({durasi}s) Val(signer4) F1={hasil['val_signer4_f1']} | UnseenTest(signer5..7) Akurasi={hasil['test_unseen_akurasi']} F1={hasil['test_unseen_f1']}", flush=True)
    return hasil


class ModelBiLstmCtc(nn.Module):
    """BiLSTM-CTC untuk Continuous Sign Recognition."""

    def __init__(self, dim_masuk: int, jumlah_kelas_plus_blank: int):
        super().__init__()
        self.proyeksi = nn.Sequential(nn.Linear(dim_masuk, 96), nn.LayerNorm(96), nn.ReLU(), nn.Dropout(0.2))
        self.bilstm = nn.LSTM(96, 64, num_layers=2, batch_first=True, bidirectional=True, dropout=0.2)
        self.kepala = nn.Linear(128, jumlah_kelas_plus_blank)

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        h, _ = self.bilstm(self.proyeksi(x))
        return torch.log_softmax(self.kepala(h), dim=-1)


def buat_aliran_kontinu(X: np.ndarray, y: np.ndarray, jumlah_aliran: int, seed: int) -> tuple[list[np.ndarray], list[list[int]]]:
    """Merangkai 2 hingga 3 kata menjadi aliran video kontinu dengan 4 frame transisi."""
    rng = np.random.default_rng(seed)
    aliran_x, aliran_y = [], []
    for _ in range(jumlah_aliran):
        k = int(rng.integers(2, 4))
        indeks = rng.choice(len(X), size=k, replace=False)
        bagian, target = [], []
        for idx_urut, idx in enumerate(indeks):
            segmen = X[idx][::2]
            if idx_urut > 0:
                awal_lalu = bagian[-1][-1:]
                awal_baru = segmen[:1]
                alpha = np.linspace(0.2, 0.8, 4, dtype=np.float32)[:, None]
                transisi = (1.0 - alpha) * awal_lalu + alpha * awal_baru
                bagian.append(transisi)
            bagian.append(segmen)
            target.append(int(y[idx]) + 1)
        aliran_x.append(np.concatenate(bagian, axis=0).astype(np.float32))
        aliran_y.append(target)
    return aliran_x, aliran_y


def jarak_edit(ref: list[int], hip: list[int]) -> int:
    dp = [[0] * (len(hip) + 1) for _ in range(len(ref) + 1)]
    for i in range(len(ref) + 1):
        dp[i][0] = i
    for j in range(len(hip) + 1):
        dp[0][j] = j
    for i in range(1, len(ref) + 1):
        for j in range(1, len(hip) + 1):
            biaya = 0 if ref[i - 1] == hip[j - 1] else 1
            dp[i][j] = min(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + biaya)
    return dp[-1][-1]


def decode_ctc_greedy(log_prob: np.ndarray, blank: int = 0) -> list[int]:
    urutan = np.argmax(log_prob, axis=-1)
    hasil, lalu = [], blank
    for token in urutan:
        if token != blank and token != lalu:
            hasil.append(int(token))
        lalu = int(token)
    return hasil


def decode_ctc_beam_search(log_prob: np.ndarray, blank: int = 0, lebar_beam: int = 5) -> list[int]:
    def lse(a: float, b: float) -> float:
        if a == -float("inf"):
            return b
        if b == -float("inf"):
            return a
        m = max(a, b)
        return m + math.log(math.exp(a - m) + math.exp(b - m))

    beam = {(): (0.0, -float("inf"))}
    for frame in log_prob:
        baru = {}
        def ambil(pref):
            return baru.setdefault(pref, [-float("inf"), -float("inf")])
        for pref, (pb, pnb) in beam.items():
            ptot = lse(pb, pnb)
            b_slot = ambil(pref)
            b_slot[0] = lse(b_slot[0], ptot + float(frame[blank]))
            for k in range(len(frame)):
                if k == blank:
                    continue
                pk = float(frame[k])
                if pref and pref[-1] == k:
                    s_slot = ambil(pref)
                    s_slot[1] = lse(s_slot[1], pnb + pk)
                    n_slot = ambil(pref + (k,))
                    n_slot[1] = lse(n_slot[1], pb + pk)
                else:
                    n_slot = ambil(pref + (k,))
                    n_slot[1] = lse(n_slot[1], ptot + pk)
        terurut = sorted(baru.items(), key=lambda kv: lse(kv[1][0], kv[1][1]), reverse=True)[:lebar_beam]
        beam = {k: (v[0], v[1]) for k, v in terurut}
    return list(max(beam.items(), key=lambda kv: lse(kv[1][0], kv[1][1]))[0])


def jalankan_ctc(X_tr: np.ndarray, y_tr: np.ndarray, X_te: np.ndarray, y_te: np.ndarray) -> dict:
    """Melatih BiLSTM-CTC secara mini-batch dan mengevaluasi WER/SER."""
    t_mulai = time.perf_counter()
    torch.manual_seed(42)
    tr_x, tr_y = buat_aliran_kontinu(X_tr, y_tr, jumlah_aliran=220, seed=42)
    te_x, te_y = buat_aliran_kontinu(X_te, y_te, jumlah_aliran=60, seed=99)

    model = ModelBiLstmCtc(X_tr.shape[-1], jumlah_kelas_plus_blank=11)
    opt = torch.optim.AdamW(model.parameters(), lr=2e-3)
    ctc_loss = nn.CTCLoss(blank=0, zero_infinity=True)

    model.train()
    for _ in range(25):
        for start in range(0, len(tr_x), 16):
            px = tr_x[start : start + 16]
            py = tr_y[start : start + 16]
            panjang_in = [len(s) for s in px]
            maks_t = max(panjang_in)
            batch_x = torch.zeros((len(px), maks_t, px[0].shape[1]), dtype=torch.float32)
            for b, s in enumerate(px):
                batch_x[b, : len(s)] = torch.from_numpy(s)
            opt.zero_grad()
            lp = model(batch_x).transpose(0, 1)
            target_datar = torch.tensor([tok for tgt in py for tok in tgt], dtype=torch.long)
            loss = ctc_loss(lp, target_datar, torch.tensor(panjang_in), torch.tensor([len(t) for t in py]))
            loss.backward()
            torch.nn.utils.clip_grad_norm_(model.parameters(), 1.0)
            opt.step()

    model.eval()
    edit_g, edit_b, ser_g, ser_b, total_kata = 0, 0, 0, 0, 0
    with torch.no_grad():
        for seq, ref in zip(te_x, te_y):
            lp = model(torch.from_numpy(seq).unsqueeze(0)).squeeze(0).numpy()
            hg = decode_ctc_greedy(lp)
            hb = decode_ctc_beam_search(lp, lebar_beam=5)
            edit_g += jarak_edit(ref, hg)
            edit_b += jarak_edit(ref, hb)
            if hg != ref:
                ser_g += 1
            if hb != ref:
                ser_b += 1
            total_kata += len(ref)

    hasil = {
        "catatan_jujur": "Evaluasi dilakukan pada rangkaian gabungan antar-glos dari signer uji tak terlihat (signer5..7) untuk memvalidasi algoritma CTC & Beam Search karena belum ada korpus kalimat kontinu BISINDO publik beranotasi frame.",
        "durasi_latih_detik": round(time.perf_counter() - t_mulai, 2),
        "jumlah_aliran_uji": len(te_x),
        "wer_greedy": round(edit_g / max(total_kata, 1), 4),
        "ser_greedy": round(ser_g / max(len(te_x), 1), 4),
        "wer_beam_search_5": round(edit_b / max(total_kata, 1), 4),
        "ser_beam_search_5": round(ser_b / max(len(te_x), 1), 4),
    }
    print("[CTC Continuous]", json.dumps(hasil, indent=2), flush=True)
    return hasil


def utama() -> None:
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

    X_tr_raw, y_tr_raw = X_mentah[mask_latih], y[mask_latih]
    X_val_raw, y_val = X_mentah[mask_val], y[mask_val]
    X_te_raw, y_te = X_mentah[mask_uji], y[mask_uji]

    X_tr_aug, y_tr_aug = augmentasi_sekuens_latih(X_tr_raw, y_tr_raw, faktor=2)
    X_tr_pt = hitung_kecepatan_dan_gabung(X_tr_aug)
    X_val_pt = hitung_kecepatan_dan_gabung(X_val_raw)
    X_te_pt = hitung_kecepatan_dan_gabung(X_te_raw)
    dim_pt = X_tr_pt.shape[-1]

    hasil_pt = [
        latih_dan_uji("LSTM", ModelRekurenPyTorch("LSTM", dim_pt, 64, jumlah_kelas), X_tr_pt, y_tr_aug, X_val_pt, y_val, X_te_pt, y_te),
        latih_dan_uji("BiLSTM", ModelRekurenPyTorch("BiLSTM", dim_pt, 48, jumlah_kelas), X_tr_pt, y_tr_aug, X_val_pt, y_val, X_te_pt, y_te),
        latih_dan_uji("GRU", ModelRekurenPyTorch("GRU", dim_pt, 64, jumlah_kelas), X_tr_pt, y_tr_aug, X_val_pt, y_val, X_te_pt, y_te),
        latih_dan_uji("Transformer_Encoder", ModelTransformerPyTorch(dim_pt, 64, jumlah_kelas), X_tr_pt, y_tr_aug, X_val_pt, y_val, X_te_pt, y_te),
    ]
    hasil_ctc = jalankan_ctc(X_tr_raw, y_tr_raw, X_te_raw, y_te)

    DIR_EVALUASI.mkdir(parents=True, exist_ok=True)
    keluaran = {
        "perbandingan_arsitektur_pytorch": hasil_pt,
        "eksperimen_ctc_beam_search": hasil_ctc,
    }
    (DIR_EVALUASI / "hasil_pytorch_dinamis.json").write_text(json.dumps(keluaran, indent=2), encoding="utf-8")


if __name__ == "__main__":
    utama()

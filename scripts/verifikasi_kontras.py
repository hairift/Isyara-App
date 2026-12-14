"""Skrip audit kontras warna WCAG 2.x untuk seluruh pasangan tema ISYARA."""

import math
import sys


def luminansi_relatif(heks: str) -> float:
    heks = heks.lstrip("#")
    kanal = [int(heks[i : i + 2], 16) / 255.0 for i in (0, 2, 4)]
    lin = [c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4 for c in kanal]
    return 0.2126 * lin[0] + 0.7152 * lin[1] + 0.0722 * lin[2]


def rasio_kontras(warna1: str, warna2: str) -> float:
    l1 = luminansi_relatif(warna1)
    l2 = luminansi_relatif(warna2)
    terang, gelap = max(l1, l2), min(l1, l2)
    return (terang + 0.05) / (gelap + 0.05)


PASANGAN_TEMA = [
    ("Terang: Teks utama di atas permukaan", "#0B1F3A", "#FFFFFF", 4.5),
    ("Terang: Teks utama di atas latar", "#0B1F3A", "#F8FAFC", 4.5),
    ("Terang: Teks sekunder di atas permukaan", "#334155", "#FFFFFF", 4.5),
    ("Terang: Tombol primer putih di atas Royal Blue", "#FFFFFF", "#1D4ED8", 4.5),
    ("Terang: Lencana primaryContainer", "#0B1F3A", "#DBEAFE", 4.5),
    ("Terang: Lencana Sukses", "#14532D", "#DCFCE7", 4.5),
    ("Terang: Lencana Peringatan", "#78350F", "#FEF3C7", 4.5),
    ("Terang: Lencana Galat", "#7F1D1D", "#FEE2E2", 4.5),
    ("Gelap: Teks utama di atas Deep Navy", "#F8FAFC", "#071324", 4.5),
    ("Gelap: Teks sekunder di atas permukaan gelap", "#CBD5E1", "#0E2038", 4.5),
    ("Gelap: Tombol primer di atas Sky Royal", "#071324", "#60A5FA", 4.5),
    ("Kontras Tinggi: Teks di atas Hitam", "#FFFFFF", "#000000", 4.5),
    ("Buta Warna Protanopia/Deuteranopia: Sukses", "#1E3A8A", "#DBEAFE", 4.5),
    ("Buta Warna Tritanopia: Sukses", "#115E59", "#CCFBF1", 4.5),
    ("Non-teks batas komponen terang", "#64748B", "#FFFFFF", 3.0),
]


def utama() -> int:
    gagal = 0
    for nama, fg, bg, ambang in PASANGAN_TEMA:
        rasio = rasio_kontras(fg, bg)
        lulus = rasio >= ambang
        status = "PASS" if lulus else "FAIL"
        if not lulus:
            gagal += 1
        print(f"[{status}] {nama}: {fg} on {bg} -> {rasio:.2f}:1 (min {ambang}:1)")
    return 1 if gagal > 0 else 0


if __name__ == "__main__":
    sys.exit(utama())

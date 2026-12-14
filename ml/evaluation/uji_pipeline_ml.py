"""Pengujian unit pipeline ML Python: normalisasi, paritas Kotlin-Python, model TFLite, dan CTC Beam Search."""

import json
import sys
import unittest
from pathlib import Path

import numpy as np
import tensorflow as tf

AKAR = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(AKAR / "ml" / "preprocessing"))
sys.path.insert(0, str(AKAR / "ml" / "training"))

from normalisasi_isyara import normalisasi_frame_holistik, normalisasi_statis_dua_tangan  # noqa: E402
from eksperimen_pytorch_dinamis import decode_ctc_beam_search, jarak_edit  # noqa: E402


class UjiPipelineMlIsyara(unittest.TestCase):
    def test_invariansi_normalisasi_statis(self):
        tangan = [(0.3 + (i % 5) * 0.03, 0.5 - (i // 5) * 0.04, -0.02) for i in range(21)]
        tangan_geser = [(x * 1.5 + 0.2, y * 1.5 - 0.1, z * 1.5) for x, y, z in tangan]
        v1 = normalisasi_statis_dua_tangan([], tangan)
        v2 = normalisasi_statis_dua_tangan([], tangan_geser)
        self.assertEqual(v1.shape, (136,))
        np.testing.assert_allclose(v1, v2, atol=1e-4)

    def test_normalisasi_holistik_tangan_kosong_nol(self):
        pose = [(0.6, 0.4), (0.4, 0.4)] + [(0.5, 0.6)] * 10
        wajah = [(0.5, 0.25)] * 68
        kanan = [(0.35, 0.6)] * 21
        hasil = normalisasi_frame_holistik(pose, [], kanan, wajah)
        self.assertEqual(hasil.shape, (244,))
        self.assertAlmostEqual(float(hasil[0]), 0.5, places=4)
        self.assertTrue(np.all(hasil[24:66] == 0.0))

    def test_ctc_beam_search_dan_wer(self):
        log_prob = np.log(
            np.array(
                [
                    [0.05, 0.90, 0.05],
                    [0.90, 0.05, 0.05],
                    [0.05, 0.90, 0.05],
                    [0.05, 0.05, 0.90],
                ],
                dtype=np.float32,
            )
        )
        hasil = decode_ctc_beam_search(log_prob, blank=0, lebar_beam=3)
        self.assertEqual(hasil, [1, 1, 2])
        self.assertEqual(jarak_edit([1, 2, 3], [1, 3]), 1)

    def test_berkas_tflite_android_siap_inferensi(self):
        aset = AKAR / "app" / "src" / "main" / "assets" / "models"
        statis_path = aset / "bisindo_alfabet_statis.tflite"
        dinamis_path = aset / "bisindo_kata_dinamis.tflite"
        self.assertTrue(statis_path.exists(), "Model statis TFLite belum tersedia")
        self.assertTrue(dinamis_path.exists(), "Model dinamis TFLite belum tersedia")

        interp_s = tf.lite.Interpreter(model_path=str(statis_path))
        interp_s.allocate_tensors()
        in_s = interp_s.get_input_details()[0]
        out_s = interp_s.get_output_details()[0]
        interp_s.set_tensor(in_s["index"], np.zeros((1, 136), dtype=np.float32))
        interp_s.invoke()
        prob_s = interp_s.get_tensor(out_s["index"])[0]
        self.assertEqual(prob_s.shape, (26,))
        self.assertAlmostEqual(float(prob_s.sum()), 1.0, places=2)

        interp_d = tf.lite.Interpreter(model_path=str(dinamis_path))
        interp_d.allocate_tensors()
        in_d = interp_d.get_input_details()[0]
        out_d = interp_d.get_output_details()[0]
        interp_d.set_tensor(in_d["index"], np.zeros((1, 60, 244), dtype=np.float32))
        interp_d.invoke()
        prob_d = interp_d.get_tensor(out_d["index"])[0]
        self.assertEqual(prob_d.shape, (10,))
        self.assertAlmostEqual(float(prob_d.sum()), 1.0, places=2)


if __name__ == "__main__":
    unittest.main()

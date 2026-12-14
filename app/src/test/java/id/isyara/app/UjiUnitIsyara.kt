package id.isyara.app

import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.EntriKamus
import id.isyara.app.domain.model.HasilPrediksiAi
import id.isyara.app.domain.model.KategoriIsyarat
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.model.TingkatBelajar
import id.isyara.app.domain.model.TipeModelAi
import id.isyara.app.domain.usecase.BangunSoalKuisUseCase
import id.isyara.app.domain.usecase.EvaluasiLatihanKameraUseCase
import id.isyara.app.domain.usecase.HitungRekomendasiBelajarUseCase
import id.isyara.app.inti.ai.DekoderKalimatBisindo
import id.isyara.app.inti.ai.PenghalusPrediksi
import id.isyara.app.inti.visi.AnimasiIsyaratDto
import id.isyara.app.inti.visi.FrameHolistikMentah
import id.isyara.app.inti.visi.NormalisatorLandmark
import id.isyara.app.inti.visi.PenyanggaSekuensTemporal
import id.isyara.app.inti.visi.TitikLandmark
import kotlinx.serialization.json.Json
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit inti ISYARA: normalisasi landmark, decoding temporal, smoothing, CTC Beam Search,
 * serta use case kurikulum dan evaluasi latihan.
 */
class UjiUnitIsyara {

    private fun buatTanganContoh(geserX: Float = 0f, geserY: Float = 0f, skala: Float = 1f): List<TitikLandmark> {
        return List(21) { i ->
            val x = (0.3f + (i % 5) * 0.03f) * skala + geserX
            val y = (0.5f - (i / 5) * 0.04f) * skala + geserY
            TitikLandmark(x = x, y = y, z = -0.02f * skala)
        }
    }

    @Test
    fun ujiNormalisasiStatisInvarianTranslasiDanSkala() {
        val tangan1 = buatTanganContoh(geserX = 0f, geserY = 0f, skala = 1f)
        val tangan2 = buatTanganContoh(geserX = 0.25f, geserY = -0.15f, skala = 1.6f)

        val fitur1 = NormalisatorLandmark.normalisasiStatisDuaTangan(emptyList(), tangan1)
        val fitur2 = NormalisatorLandmark.normalisasiStatisDuaTangan(emptyList(), tangan2)

        assertEquals(NormalisatorLandmark.JUMLAH_FITUR_STATIS, fitur1.size)
        for (i in fitur1.indices) {
            assertEquals("Fitur ke-$i harus invarian terhadap posisi dan jarak kamera", fitur1[i], fitur2[i], 1e-3f)
        }
    }

    @Test
    fun ujiNormalisasiHolistikMempertahankanTanganKosongSebagaiNol() {
        val pose = List(12) { idx ->
            when (idx) {
                0 -> TitikLandmark(0.6f, 0.4f) // bahu kiri
                1 -> TitikLandmark(0.4f, 0.4f) // bahu kanan -> pusat (0.5, 0.4), skala 0.2
                else -> TitikLandmark(0.5f, 0.6f)
            }
        }
        val frame = FrameHolistikMentah(
            poseAtas12 = pose,
            tanganKiri21 = emptyList(),
            tanganKanan21 = buatTanganContoh(),
            wajah68 = List(68) { TitikLandmark(0.5f, 0.25f) }
        )
        val vektor = NormalisatorLandmark.normalisasiFrameHolistik(frame)
        assertEquals(NormalisatorLandmark.JUMLAH_FITUR_HOLISTIK_PER_FRAME, vektor.size)
        // Bahu kiri harus ternormalisasi ke (+0.5, 0.0)
        assertEquals(0.5f, vektor[0], 1e-4f)
        assertEquals(0.0f, vektor[1], 1e-4f)
        // Slot tangan kiri (indeks 24..65) wajib tetap 0f saat tidak terdeteksi
        for (i in 24 until 66) {
            assertEquals(0f, vektor[i], 1e-6f)
        }
    }

    @Test
    fun ujiPenyanggaSekuensTemporalResamplingDanKapasitas() {
        val penyangga = PenyanggaSekuensTemporal(kapasitasFrame = 60, dimensiFitur = 244)
        assertFalse(penyangga.siapInferensi())

        repeat(20) { langkah ->
            val fitur = FloatArray(244) { langkah.toFloat() }
            penyangga.tambahFrame(fitur)
        }
        assertTrue(penyangga.siapInferensi())
        val tensor = penyangga.ambilTensorBerurutan()
        assertEquals(60 * 244, tensor.size)
        assertEquals(0f, tensor[0], 1e-5f)
        assertEquals(19f, tensor[59 * 244], 1e-5f)
    }

    @Test
    fun ujiPenghalusPrediksiMencegahJitterDanDuplikasi() {
        val penghalus = PenghalusPrediksi(
            ukuranJendelaSuara = 4,
            minimalKecocokan = 3,
            ambangYakin = 0.60f,
            jedaDuplikasiMs = 1500L
        )
        val prediksiRagu = HasilPrediksiAi("saya", "SAYA", 0.35f, false, TipeModelAi.DINAMIS_KATA, 10, 60)
        val h0 = penghalus.proses(prediksiRagu, 1000L)
        assertNull(h0.tokenBaruTerfinalisasi)

        val prediksiYakin = HasilPrediksiAi("saya", "SAYA", 0.88f, true, TipeModelAi.DINAMIS_KATA, 12, 60)
        penghalus.proses(prediksiYakin, 1100L)
        penghalus.proses(prediksiYakin, 1200L)
        val h3 = penghalus.proses(prediksiYakin, 1300L)
        assertEquals("SAYA", h3.tokenBaruTerfinalisasi)

        // Frame berikutnya dalam masa jeda duplikasi tidak boleh mengirim token kembar
        val h4 = penghalus.proses(prediksiYakin, 1500L)
        assertNull(h4.tokenBaruTerfinalisasi)

        // Setelah melewati cooldown, kata yang sama boleh dikirim lagi
        val h5 = penghalus.proses(prediksiYakin, 3200L)
        assertEquals("SAYA", h5.tokenBaruTerfinalisasi)
    }

    @Test
    fun ujiDekoderKalimatDanCtcBeamSearch() {
        assertEquals("Saya belajar", DekoderKalimatBisindo.susunKalimatDariGlos(listOf("saya", "belajar")))
        assertEquals("Siapa teman?", DekoderKalimatBisindo.susunKalimatDariGlos(listOf("siapa", "teman")))

        // Matriks 4 frame: [A, blank, A, B] -> harus menghasilkan ["A", "A", "B"]
        val matriks = arrayOf(
            floatArrayOf(0.05f, 0.90f, 0.05f),
            floatArrayOf(0.90f, 0.05f, 0.05f),
            floatArrayOf(0.05f, 0.90f, 0.05f),
            floatArrayOf(0.05f, 0.05f, 0.90f)
        )
        val hasil = DekoderKalimatBisindo.decodeCtcBeamSearch(matriks, listOf("A", "B"), indeksBlank = 0, lebarBeam = 3)
        assertEquals(listOf("A", "A", "B"), hasil)
    }

    @Test
    fun ujiUseCaseRekomendasiDanEvaluasiLatihan() {
        val materiBisindo = MateriBelajar(
            id = "m1", judul = "Dasar", kategori = KategoriIsyarat.PENGENALAN,
            tingkat = TingkatBelajar.PEMULA, bahasaIsyarat = BahasaIsyarat.BISINDO,
            deskripsi = "d", tujuanPembelajaran = "t", langkahGerakan = listOf("l"),
            catatanNonManual = "c", contohPenggunaan = "ex", kodeGesturTarget = "SAYA",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA, urutan = 1, durasiMenit = 5, sudahSelesai = false
        )
        val materiSibi = materiBisindo.copy(id = "m_sibi", bahasaIsyarat = BahasaIsyarat.SIBI)

        val rekomendasi = HitungRekomendasiBelajarUseCase().invoke(listOf(materiSibi, materiBisindo), BahasaIsyarat.BISINDO)
        assertEquals("m1", rekomendasi?.id)

        val eval = EvaluasiLatihanKameraUseCase().invoke(
            targetKode = "SAYA",
            prediksi = HasilPrediksiAi("saya", "SAYA", 0.84f, true, TipeModelAi.DINAMIS_KATA, 9, 60)
        )
        assertTrue(eval.cocok)
        assertEquals(84, eval.skorPersen)

        val pref = PreferensiPengguna(totalXp = 250)
        assertEquals(3, pref.levelSaatIni)
        assertEquals(10, pref.xpDalamLevel)
    }

    @Test
    fun ujiBangunSoalKuisDanSkor() {
        val kamus = ('A'..'F').map { huruf ->
            EntriKamus(
                id = "k_$huruf",
                kata = huruf.toString(),
                kategori = KategoriIsyarat.ALFABET,
                bahasaIsyarat = BahasaIsyarat.BISINDO,
                arti = "Huruf $huruf",
                variasiRegional = "Umum",
                contohKalimat = "Contoh $huruf",
                panduanVisual = listOf("Langkah $huruf"),
                kodeModelDidukung = huruf.toString(),
                tipeModelDidukung = TipeModelAi.STATIS_ALFABET,
                favorit = false,
                terakhirDilihat = 0L
            )
        }
        val soal = BangunSoalKuisUseCase().invoke(TingkatBelajar.PEMULA, kamus)
        assertTrue(soal.isNotEmpty())
        soal.forEach { s ->
            assertEquals(4, s.pilihanJawaban.size)
            assertNotNull(s.pilihanJawaban.getOrNull(s.indeksJawabanBenar))
        }
    }

    @Test
    fun ujiAsetAnimasiBisindoLengkapDanValid() {
        val kandidat = listOf(
            File("src/main/assets/data/animasi_isyarat_bisindo.json"),
            File("app/src/main/assets/data/animasi_isyarat_bisindo.json")
        ).firstOrNull { it.exists() }
        assertNotNull("Berkas animasi_isyarat_bisindo.json harus tersedia di assets", kandidat)
        val peta = Json { ignoreUnknownKeys = true }
            .decodeFromString<Map<String, AnimasiIsyaratDto>>(kandidat!!.readText())

        assertEquals(36, peta.size)
        ('A'..'Z').forEach { huruf ->
            val dto = peta[huruf.toString()]
            assertNotNull("Animasi huruf $huruf harus ada", dto)
            assertTrue(dto!!.frames.isNotEmpty())
        }
        listOf("APA", "BELAJAR", "HARI", "MAAF", "MAKAN", "SAYA", "SIAPA", "TEMAN", "TERIMA_KASIH", "TULI").forEach { kata ->
            val dto = peta[kata]
            assertNotNull("Animasi kata $kata harus ada", dto)
            assertTrue(dto!!.dinamis)
            assertTrue("Animasi kata $kata minimal 12 keyframe", dto.frames.size >= 12)
        }
    }
}

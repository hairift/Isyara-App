package id.isyara.app.domain.usecase

import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.EntriKamus
import id.isyara.app.domain.model.HasilKuis
import id.isyara.app.domain.model.HasilPrediksiAi
import id.isyara.app.domain.model.JenisSoalKuis
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.SoalKuis
import id.isyara.app.domain.model.TingkatBelajar
import id.isyara.app.domain.repositori.RepositoriMediaDanTerjemahan
import id.isyara.app.domain.repositori.RepositoriPembelajaran
import id.isyara.app.domain.repositori.RepositoriPreferensi
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Menentukan materi prioritas berikutnya berdasarkan progres pembelajaran pengguna.
 */
class HitungRekomendasiBelajarUseCase @Inject constructor() {
    operator fun invoke(
        daftarMateri: List<MateriBelajar>,
        bahasaAktif: BahasaIsyarat
    ): MateriBelajar? {
        val sesuaiBahasa = daftarMateri
            .filter { it.bahasaIsyarat == bahasaAktif }
            .sortedWith(compareBy<MateriBelajar> { it.tingkat.urutan }.thenBy { it.urutan })
        return sesuaiBahasa.firstOrNull { !it.sudahSelesai } ?: sesuaiBahasa.firstOrNull()
    }
}

/**
 * Menyimpan penyelesaian materi sekaligus memperbarui XP, streak, dan pencapaian.
 */
class SelesaikanMateriUseCase @Inject constructor(
    private val repositoriPembelajaran: RepositoriPembelajaran,
    private val repositoriPreferensi: RepositoriPreferensi
) {
    suspend operator fun invoke(idMateri: String, semuaMateri: List<MateriBelajar>) {
        val target = semuaMateri.firstOrNull { it.id == idMateri } ?: return
        if (!target.sudahSelesai) {
            repositoriPembelajaran.tandaiMateriSelesai(idMateri, true)
            repositoriPreferensi.tambahXpDanStreak(25)
            val totalSelesai = semuaMateri.count { it.sudahSelesai } + 1
            repositoriPembelajaran.perbaruiProgresPencapaian("capai_materi_1", totalSelesai)
            repositoriPembelajaran.perbaruiProgresPencapaian("capai_materi_5", totalSelesai)
        }
    }
}

/**
 * Mengevaluasi kecocokan prediksi AI terhadap target latihan berdasarkan metrik terukur.
 */
class EvaluasiLatihanKameraUseCase @Inject constructor() {
    data class HasilEvaluasiLatihan(
        val cocok: Boolean,
        val skorPersen: Int,
        val umpanBalik: String
    )

    operator fun invoke(
        targetKode: String,
        prediksi: HasilPrediksiAi
    ): HasilEvaluasiLatihan {
        val targetBersih = targetKode.trim().uppercase()
        val labelBersih = prediksi.labelMentah.trim().uppercase()
        val kandidatTarget = prediksi.kandidatAlternatif
            .firstOrNull { it.first.trim().uppercase() == targetBersih }
            ?.second ?: 0f

        return when {
            labelBersih == targetBersih && prediksi.yakin -> {
                val skor = (prediksi.confidence * 100f).roundToInt().coerceIn(60, 100)
                HasilEvaluasiLatihan(
                    cocok = true,
                    skorPersen = skor,
                    umpanBalik = "Gerakan terdeteksi sebagai '$targetKode' (${skor}% keyakinan, latensi ${prediksi.latensiMs} ms)."
                )
            }
            labelBersih == targetBersih || kandidatTarget >= 0.25f -> {
                val skorTerukur = (maxOf(prediksi.confidence, kandidatTarget) * 100f).roundToInt()
                HasilEvaluasiLatihan(
                    cocok = false,
                    skorPersen = skorTerukur,
                    umpanBalik = "Mendekati target '$targetKode' ($skorTerukur%), tetapi keyakinan belum stabil. Tahan posisi tangan lebih jelas di tengah bingkai."
                )
            }
            else -> {
                val skorTerukur = (kandidatTarget * 100f).roundToInt()
                HasilEvaluasiLatihan(
                    cocok = false,
                    skorPersen = skorTerukur,
                    umpanBalik = "Model saat ini membaca '${prediksi.labelTampil}' (${(prediksi.confidence * 100f).roundToInt()}%), bukan '$targetKode'. Periksa langkah gerakan di panduan."
                )
            }
        }
    }
}

/**
 * Menyusun soal kuis luring dari materi dan kamus nyata tanpa data fiktif.
 */
class BangunSoalKuisUseCase @Inject constructor() {
    operator fun invoke(
        tingkat: TingkatBelajar,
        entriKamus: List<EntriKamus>
    ): List<SoalKuis> {
        val basisBisindo = entriKamus.filter { it.bahasaIsyarat == BahasaIsyarat.BISINDO }
        val poolAlfabet = basisBisindo.filter { it.kata.length == 1 }
        val poolKata = basisBisindo.filter { it.kata.length > 1 }
        val sumber = when (tingkat) {
            TingkatBelajar.PEMULA -> poolAlfabet.ifEmpty { basisBisindo }
            TingkatBelajar.MENENGAH -> poolKata.ifEmpty { basisBisindo }
            TingkatBelajar.LANJUT -> basisBisindo
        }
        if (sumber.size < 4) return emptyList()

        return sumber.take(6).mapIndexed { indeks, target ->
            val pengecoh = sumber
                .filter { it.id != target.id }
                .take(3)
                .map { it.kata }
            val semuaOpsi = (pengecoh + target.kata).shuffled()
            val indeksBenar = semuaOpsi.indexOf(target.kata)
            val jenis = when (indeks % 4) {
                0 -> JenisSoalKuis.PILIHAN_GANDA
                1 -> JenisSoalKuis.TEBAK_GAMBAR
                2 -> JenisSoalKuis.TEBAK_GERAKAN
                else -> if (target.kodeModelDidukung != null) JenisSoalKuis.PRAKTIK_KAMERA else JenisSoalKuis.PILIHAN_GANDA
            }
            val langkahUtama = target.panduanVisual.firstOrNull() ?: target.arti
            SoalKuis(
                id = "kuis_${tingkat.name.lowercase()}_$indeks",
                jenis = jenis,
                tingkat = tingkat,
                pertanyaan = when (jenis) {
                    JenisSoalKuis.PILIHAN_GANDA -> "Isyarat BISINDO manakah yang memiliki arti: \"${target.arti}\"?"
                    JenisSoalKuis.TEBAK_GAMBAR -> "Berdasarkan petunjuk bentuk tangan ini: \"$langkahUtama\", isyarat apakah yang dimaksud?"
                    JenisSoalKuis.TEBAK_GERAKAN -> "Gerakan berikut dipakai pada konteks: \"${target.contohKalimat}\". Manakah glos yang tepat?"
                    JenisSoalKuis.PRAKTIK_KAMERA -> "Peragakan isyarat '${target.kata}' di depan kamera hingga terdeteksi model AI."
                },
                petunjukVisual = target.panduanVisual.joinToString(" | "),
                kodeGesturTarget = target.kodeModelDidukung ?: target.kata,
                pilihanJawaban = semuaOpsi,
                indeksJawabanBenar = indeksBenar,
                penjelasan = "${target.kata}: ${target.arti}. ${target.variasiRegional}"
            )
        }
    }
}

/**
 * Menyimpan hasil kuis dan memberikan XP berdasarkan jumlah jawaban benar.
 */
class SimpanHasilKuisUseCase @Inject constructor(
    private val repositoriPembelajaran: RepositoriPembelajaran,
    private val repositoriPreferensi: RepositoriPreferensi
) {
    suspend operator fun invoke(hasil: HasilKuis) {
        repositoriPembelajaran.simpanHasilKuis(hasil)
        val bonusXp = (hasil.jumlahBenar * 10).coerceAtLeast(10)
        repositoriPreferensi.tambahXpDanStreak(bonusXp)
        if (hasil.skorPersen >= 75) {
            repositoriPembelajaran.perbaruiProgresPencapaian("capai_kuis_1", 1)
        }
    }
}

/**
 * Menghapus seluruh data aktivitas pengguna di database lokal maupun DataStore.
 */
class HapusSemuaDataPenggunaUseCase @Inject constructor(
    private val repositoriMedia: RepositoriMediaDanTerjemahan,
    private val repositoriPreferensi: RepositoriPreferensi
) {
    suspend operator fun invoke() {
        repositoriMedia.hapusSemuaDataPengguna()
        repositoriPreferensi.resetSemuaPreferensi()
    }
}

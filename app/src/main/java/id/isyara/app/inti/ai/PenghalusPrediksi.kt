package id.isyara.app.inti.ai

import id.isyara.app.domain.model.HasilPrediksiAi
import kotlin.math.ln
import kotlin.math.max

/**
 * Mengubah kode glos model mentah menjadi teks tampil yang konsisten serta merangkai kalimat sementara.
 */
object DekoderKalimatBisindo {

    private val petaLabelTampil = mapOf(
        "apa" to "APA",
        "belajar" to "BELAJAR",
        "hari" to "HARI",
        "maaf" to "MAAF",
        "makan" to "MAKAN",
        "saya" to "SAYA",
        "siapa" to "SIAPA",
        "teman" to "TEMAN",
        "terima_kasih" to "TERIMA KASIH",
        "tuli" to "TULI"
    )

    fun ubahKeLabelTampil(labelMentah: String): String {
        val kunci = labelMentah.trim().lowercase()
        return petaLabelTampil[kunci] ?: labelMentah.trim().uppercase()
    }

    /**
     * Merangkai daftar token glos BISINDO menjadi kalimat bacaan yang tetap jujur menjaga maksud pengguna
     * tanpa menambahkan kata yang tidak pernah diisyaratkan.
     */
    fun susunKalimatDariGlos(daftarGlos: List<String>): String {
        if (daftarGlos.isEmpty()) return ""
        val bersih = daftarGlos.map { ubahKeLabelTampil(it) }.filter { it.isNotBlank() }
        if (bersih.isEmpty()) return ""
        val kalimatDasar = bersih.joinToString(" ")
        val punyaTanya = bersih.any { it == "APA" || it == "SIAPA" }
        val terformat = kalimatDasar.lowercase().replaceFirstChar { it.uppercase() }
        return if (punyaTanya) "$terformat?" else terformat
    }

    /**
     * Implementasi CTC Greedy dan Prefix Beam Search untuk pengodean sekuens kontinu
     * dari matriks log-probabilitas [T x C] dengan indeks 0 sebagai token kosong (blank).
     */
    fun decodeCtcBeamSearch(
        matriksProbabilitas: Array<FloatArray>,
        daftarLabel: List<String>,
        indeksBlank: Int = 0,
        lebarBeam: Int = 5
    ): List<String> {
        if (matriksProbabilitas.isEmpty() || daftarLabel.isEmpty()) return emptyList()

        data class SkorPrefix(var pb: Double = Double.NEGATIVE_INFINITY, var pnb: Double = Double.NEGATIVE_INFINITY) {
            fun total(): Double = logSumExp(pb, pnb)
        }

        var beam = LinkedHashMap<List<Int>, SkorPrefix>()
        beam[emptyList()] = SkorPrefix(pb = 0.0, pnb = Double.NEGATIVE_INFINITY)

        for (frameProb in matriksProbabilitas) {
            val beamBerikut = LinkedHashMap<List<Int>, SkorPrefix>()
            fun ambilSkor(prefix: List<Int>): SkorPrefix = beamBerikut.getOrPut(prefix) { SkorPrefix() }

            for ((prefix, skor) in beam) {
                val pBlank = ln(max(frameProb[indeksBlank].toDouble(), 1e-12))
                val targetBlank = ambilSkor(prefix)
                targetBlank.pb = logSumExp(targetBlank.pb, skor.total() + pBlank)

                for (kelas in frameProb.indices) {
                    if (kelas == indeksBlank) continue
                    val pKelas = ln(max(frameProb[kelas].toDouble(), 1e-12))
                    val ujungSama = prefix.isNotEmpty() && prefix.last() == kelas
                    if (ujungSama) {
                        // Pengulangan token sama tanpa blank hanya memperpanjang token sebelumnya.
                        val tSama = ambilSkor(prefix)
                        tSama.pnb = logSumExp(tSama.pnb, skor.pnb + pKelas)
                        // Setelah melewati blank, token yang sama boleh muncul sebagai token baru.
                        val baru = prefix + kelas
                        val tBaru = ambilSkor(baru)
                        tBaru.pnb = logSumExp(tBaru.pnb, skor.pb + pKelas)
                    } else {
                        val baru = prefix + kelas
                        val tBaru = ambilSkor(baru)
                        tBaru.pnb = logSumExp(tBaru.pnb, skor.total() + pKelas)
                    }
                }
            }

            beam = LinkedHashMap(
                beamBerikut.entries
                    .sortedByDescending { it.value.total() }
                    .take(lebarBeam)
                    .associate { it.key to it.value }
            )
        }

        val terbaik = beam.entries.maxByOrNull { it.value.total() }?.key ?: return emptyList()
        return terbaik.mapNotNull { idx -> daftarLabel.getOrNull(idx - 1) }
    }

    private fun logSumExp(a: Double, b: Double): Double {
        if (a == Double.NEGATIVE_INFINITY) return b
        if (b == Double.NEGATIVE_INFINITY) return a
        val m = max(a, b)
        return m + kotlin.math.ln(kotlin.math.exp(a - m) + kotlin.math.exp(b - m))
    }
}

/**
 * Menstabilkan keluaran prediksi per frame untuk mencegah kedipan teks (jitter)
 * melalui smoothing probabilitas, ambang keyakinan, konsistensi jendela suara, dan jeda duplikasi.
 */
class PenghalusPrediksi(
    private val ukuranJendelaSuara: Int = 5,
    private val minimalKecocokan: Int = 3,
    private val ambangYakin: Float = 0.62f,
    private val jedaDuplikasiMs: Long = 1600L
) {
    private val riwayatLabel = ArrayDeque<String>(ukuranJendelaSuara)
    private var labelEma: Map<String, Float> = emptyMap()
    private var labelTerakhirDikirim: String? = null
    private var waktuTerakhirDikirimMs: Long = 0L

    data class HasilStabilitas(
        val prediksiStabil: HasilPrediksiAi,
        val tokenBaruTerfinalisasi: String?
    )

    @Synchronized
    fun proses(prediksi: HasilPrediksiAi, waktuSekarangMs: Long = System.currentTimeMillis()): HasilStabilitas {
        val alpha = 0.45f
        val label = prediksi.labelMentah
        val skorSebelumnya = labelEma[label] ?: prediksi.confidence
        val skorHalus = alpha * prediksi.confidence + (1f - alpha) * skorSebelumnya
        labelEma = labelEma.mapValues { it.value * (1f - alpha) } + (label to skorHalus)

        if (riwayatLabel.size >= ukuranJendelaSuara) {
            riwayatLabel.removeFirst()
        }
        val labelKandidat = if (prediksi.confidence >= ambangYakin * 0.65f) label else "_RAGU_"
        riwayatLabel.addLast(labelKandidat)

        val frekuensiTerbanyak = riwayatLabel.groupingBy { it }.eachCount().maxByOrNull { it.value }
        val cukupKonsisten = (frekuensiTerbanyak?.value ?: 0) >= minimalKecocokan && frekuensiTerbanyak?.key == label
        val yakin = skorHalus >= ambangYakin && cukupKonsisten

        val tokenBaru = if (yakin) {
            val bolehKirimUlang = label != labelTerakhirDikirim || (waktuSekarangMs - waktuTerakhirDikirimMs) >= jedaDuplikasiMs
            if (bolehKirimUlang) {
                labelTerakhirDikirim = label
                waktuTerakhirDikirimMs = waktuSekarangMs
                DekoderKalimatBisindo.ubahKeLabelTampil(label)
            } else {
                null
            }
        } else {
            null
        }

        val hasilStabil = prediksi.copy(
            labelTampil = DekoderKalimatBisindo.ubahKeLabelTampil(label),
            confidence = skorHalus.coerceIn(0f, 1f),
            yakin = yakin
        )
        return HasilStabilitas(hasilStabil, tokenBaru)
    }

    @Synchronized
    fun reset() {
        riwayatLabel.clear()
        labelEma = emptyMap()
        labelTerakhirDikirim = null
        waktuTerakhirDikirimMs = 0L
    }
}

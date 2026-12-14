package id.isyara.app.inti.visi

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Titik koordinat 3 dimensi hasil pelacakan MediaPipe.
 */
data class TitikLandmark(
    val x: Float,
    val y: Float,
    val z: Float = 0f
)

/**
 * Kumpulan landmark holistik satu frame sebelum normalisasi.
 */
data class FrameHolistikMentah(
    val poseAtas12: List<TitikLandmark>,
    val tanganKiri21: List<TitikLandmark>,
    val tanganKanan21: List<TitikLandmark>,
    val wajah68: List<TitikLandmark>
)

/**
 * Fungsi normalisasi landmark deterministik yang identik bit-per-bit dengan pipeline Python.
 */
object NormalisatorLandmark {

    const val JUMLAH_FITUR_STATIS = 136
    const val JUMLAH_LANDMARK_HOLISTIK = 122
    const val JUMLAH_FITUR_HOLISTIK_PER_FRAME = 244
    const val PANJANG_JENDELA_TEMPORAL = 60

    /**
     * Pasangan indeks MediaPipe FaceMesh (468/478 titik) ke pemetaan 68 titik standar wajah.
     */
    val PASANGAN_INDEKS_WAJAH_68: List<Pair<Int, Int>> = listOf(
        127 to 127, 234 to 234, 93 to 93, 132 to 58, 58 to 172, 136 to 136, 150 to 150, 176 to 176,
        152 to 152, 400 to 400, 379 to 379, 365 to 365, 397 to 288, 361 to 361, 323 to 323, 454 to 454,
        356 to 356, 70 to 70, 63 to 63, 105 to 105, 66 to 66, 107 to 107, 336 to 336, 296 to 296,
        334 to 334, 293 to 293, 300 to 300, 168 to 6, 197 to 195, 5 to 5, 4 to 4, 75 to 75,
        97 to 97, 2 to 2, 326 to 326, 305 to 305, 33 to 33, 160 to 160, 158 to 158, 133 to 133,
        153 to 153, 144 to 144, 362 to 362, 385 to 385, 387 to 387, 263 to 263, 373 to 373, 380 to 380,
        61 to 61, 39 to 39, 37 to 37, 0 to 0, 267 to 267, 269 to 269, 291 to 291, 321 to 321,
        314 to 314, 17 to 17, 84 to 84, 91 to 91, 78 to 78, 82 to 82, 13 to 13, 312 to 312,
        308 to 308, 317 to 317, 14 to 14, 87 to 87
    )

    val INDEKS_POSE_ATAS_12 = intArrayOf(11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22)

    /**
     * Menghasilkan vektor 136 fitur untuk klasifikasi gestur statis 1 atau 2 tangan (A-Z).
     */
    fun normalisasiStatisDuaTangan(
        tanganKiri: List<TitikLandmark>,
        tanganKanan: List<TitikLandmark>
    ): FloatArray {
        val keluaran = FloatArray(JUMLAH_FITUR_STATIS)
        val kiriValid = tanganKiri.size >= 21
        val kananValid = tanganKanan.size >= 21
        if (!kiriValid && !kananValid) return keluaran

        fun isiSlotTangan(titik: List<TitikLandmark>, offset: Int): Float {
            if (titik.size < 21) return 0f
            val p0 = titik[0]
            val p9 = titik[9]
            val panjangTelapak = max(
                sqrt((p9.x - p0.x) * (p9.x - p0.x) + (p9.y - p0.y) * (p9.y - p0.y) + (p9.z - p0.z) * (p9.z - p0.z)),
                1e-4f
            )
            for (i in 0 until 21) {
                val t = titik[i]
                val basis = offset + i * 3
                keluaran[basis] = (t.x - p0.x) / panjangTelapak
                keluaran[basis + 1] = (t.y - p0.y) / panjangTelapak
                keluaran[basis + 2] = (t.z - p0.z) / panjangTelapak
            }
            return panjangTelapak
        }

        val skalaKiri = isiSlotTangan(tanganKiri, 0)
        val skalaKanan = isiSlotTangan(tanganKanan, 63)

        // 10 fitur relasi geometris (jarak antarpergelangan, 5 ujung jari tangan dominan, dan ujung telunjuk/ibu jari).
        val offsetRelasi = 126
        val skalaRata = when {
            skalaKiri > 0f && skalaKanan > 0f -> (skalaKiri + skalaKanan) * 0.5f
            skalaKiri > 0f -> skalaKiri
            else -> max(skalaKanan, 1e-4f)
        }

        if (kiriValid && kananValid) {
            val dx = (tanganKanan[0].x - tanganKiri[0].x) / skalaRata
            val dy = (tanganKanan[0].y - tanganKiri[0].y) / skalaRata
            keluaran[offsetRelasi] = dx
            keluaran[offsetRelasi + 1] = dy
            keluaran[offsetRelasi + 2] = hypot(dx, dy)
            keluaran[offsetRelasi + 8] = jarak2D(tanganKiri[8], tanganKanan[8]) / skalaRata
            keluaran[offsetRelasi + 9] = jarak2D(tanganKiri[4], tanganKanan[4]) / skalaRata
        }

        val tanganUtama = if (kananValid) tanganKanan else tanganKiri
        val skalaUtama = if (kananValid) skalaKanan else skalaKiri
        val indeksUjung = intArrayOf(4, 8, 12, 16, 20)
        if (tanganUtama.size >= 21 && skalaUtama > 0f) {
            for (k in indeksUjung.indices) {
                keluaran[offsetRelasi + 3 + k] = jarak2D(tanganUtama[0], tanganUtama[indeksUjung[k]]) / skalaUtama
            }
        }
        return keluaran
    }

    /**
     * Menormalisasi satu frame holistik (12 pose + 21 kiri + 21 kanan + 68 wajah) menjadi 244 nilai float.
     */
    fun normalisasiFrameHolistik(frame: FrameHolistikMentah): FloatArray {
        val keluaran = FloatArray(JUMLAH_FITUR_HOLISTIK_PER_FRAME)
        val poseValid = frame.poseAtas12.size >= 2
        val bahuKiri = if (poseValid) frame.poseAtas12[0] else TitikLandmark(0.55f, 0.5f)
        val bahuKanan = if (poseValid) frame.poseAtas12[1] else TitikLandmark(0.45f, 0.5f)

        val pusatX = (bahuKiri.x + bahuKanan.x) * 0.5f
        val pusatY = (bahuKiri.y + bahuKanan.y) * 0.5f
        val skalaBahu = max(hypot(bahuKiri.x - bahuKanan.x, bahuKiri.y - bahuKanan.y), 0.05f)

        var kursor = 0
        fun tulisTitik(daftar: List<TitikLandmark>, jumlahTarget: Int) {
            val tersedia = daftar.size >= jumlahTarget
            for (i in 0 until jumlahTarget) {
                if (tersedia) {
                    val t = daftar[i]
                    val nol = t.x == 0f && t.y == 0f
                    keluaran[kursor] = if (nol) 0f else ((t.x - pusatX) / skalaBahu).coerceIn(-5f, 5f)
                    keluaran[kursor + 1] = if (nol) 0f else ((t.y - pusatY) / skalaBahu).coerceIn(-5f, 5f)
                }
                kursor += 2
            }
        }

        tulisTitik(frame.poseAtas12, 12)
        tulisTitik(frame.tanganKiri21, 21)
        tulisTitik(frame.tanganKanan21, 21)
        tulisTitik(frame.wajah68, 68)
        return keluaran
    }

    private fun jarak2D(a: TitikLandmark, b: TitikLandmark): Float =
        hypot(a.x - b.x, a.y - b.y)
}

/**
 * Penyangga berurutan berkapasitas 60 frame dengan interpolasi linier ringan untuk frame kosong.
 */
class PenyanggaSekuensTemporal(
    private val kapasitasFrame: Int = NormalisatorLandmark.PANJANG_JENDELA_TEMPORAL,
    private val dimensiFitur: Int = NormalisatorLandmark.JUMLAH_FITUR_HOLISTIK_PER_FRAME
) {
    private val antrean = ArrayDeque<FloatArray>(kapasitasFrame)

    @Synchronized
    fun tambahFrame(fiturFrame: FloatArray) {
        if (fiturFrame.size != dimensiFitur) return
        if (antrean.size >= kapasitasFrame) {
            antrean.removeFirst()
        }
        antrean.addLast(fiturFrame.copyOf())
    }

    @Synchronized
    fun bersihkan() {
        antrean.clear()
    }

    @Synchronized
    fun jumlahFrameSaatIni(): Int = antrean.size

    @Synchronized
    fun siapInferensi(minimalFrame: Int = 18): Boolean = antrean.size >= minimalFrame

    /**
     * Menghasilkan larik datar [kapasitasFrame * dimensiFitur] dengan resampel seragam jika belum penuh.
     */
    @Synchronized
    fun ambilTensorBerurutan(): FloatArray {
        val hasil = FloatArray(kapasitasFrame * dimensiFitur)
        if (antrean.isEmpty()) return hasil
        val daftar = antrean.toList()
        val n = daftar.size
        if (n == kapasitasFrame) {
            for (t in 0 until kapasitasFrame) {
                daftar[t].copyInto(hasil, destinationOffset = t * dimensiFitur)
            }
            return hasil
        }
        for (t in 0 until kapasitasFrame) {
            val indeksSumber = ((t.toFloat() / max(kapasitasFrame - 1, 1)) * (n - 1)).toInt()
                .coerceIn(0, n - 1)
            daftar[indeksSumber].copyInto(hasil, destinationOffset = t * dimensiFitur)
        }
        return hasil
    }
}

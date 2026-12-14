package id.isyara.app.inti.visi

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.holisticlandmarker.HolisticLandmarker
import dagger.hilt.android.qualifiers.ApplicationContext
import id.isyara.app.domain.model.StatusPelacakanKamera
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pembungkus resmi MediaPipe Tasks Vision (HandLandmarker & HolisticLandmarker) dalam mode luring penuh.
 */
@Singleton
class EkstraktorLandmarkMediaPipe @Inject constructor(
    @ApplicationContext private val konteks: Context
) {
    private var pelacakTangan: HandLandmarker? = null
    private var pelacakHolistik: HolisticLandmarker? = null

    data class HasilEkstraksiFrame(
        val frameMentah: FrameHolistikMentah,
        val statusPelacakan: StatusPelacakanKamera
    )

    companion object {
        val KONEKSI_TANGAN_21: List<Pair<Int, Int>> = listOf(
            0 to 1, 1 to 2, 2 to 3, 3 to 4,
            0 to 5, 5 to 6, 6 to 7, 7 to 8,
            5 to 9, 9 to 10, 10 to 11, 11 to 12,
            9 to 13, 13 to 14, 14 to 15, 15 to 16,
            13 to 17, 0 to 17, 17 to 18, 18 to 19, 19 to 20
        )
    }

    @Synchronized
    fun inisialisasiPelacakTangan(): Boolean {
        if (pelacakTangan != null) return true
        return runCatching {
            val opsi = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath("models/hand_landmarker.task").build())
                .setRunningMode(RunningMode.IMAGE)
                .setNumHands(2)
                .setMinHandDetectionConfidence(0.45f)
                .setMinHandPresenceConfidence(0.45f)
                .setMinTrackingConfidence(0.45f)
                .build()
            pelacakTangan = HandLandmarker.createFromOptions(konteks, opsi)
            true
        }.getOrDefault(false)
    }

    @Synchronized
    fun inisialisasiPelacakHolistik(): Boolean {
        if (pelacakHolistik != null) return true
        return runCatching {
            val opsi = HolisticLandmarker.HolisticLandmarkerOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath("models/holistic_landmarker.task").build())
                .setRunningMode(RunningMode.IMAGE)
                .setMinFaceDetectionConfidence(0.45f)
                .setMinPoseDetectionConfidence(0.45f)
                .setMinHandLandmarksConfidence(0.45f)
                .build()
            pelacakHolistik = HolisticLandmarker.createFromOptions(konteks, opsi)
            true
        }.getOrDefault(false)
    }

    /**
     * Mengekstrak landmark tangan untuk mode statis alfabet (atau jatuh ke pelacak tangan bila holistik belum siap).
     */
    fun ekstrakTanganDariBitmap(bitmap: Bitmap, rataLuminansi: Float): HasilEkstraksiFrame {
        val siap = inisialisasiPelacakTangan()
        if (!siap || pelacakTangan == null) {
            return hasilKosong(rataLuminansi, "Model pelacak tangan belum siap di perangkat.")
        }

        val gambarMp = BitmapImageBuilder(bitmap).build()
        val hasil = pelacakTangan?.detect(gambarMp)
        val daftarTangan = hasil?.landmarks().orEmpty()
        val labelTangan = hasil?.handedness().orEmpty()

        var kiri: List<TitikLandmark> = emptyList()
        var kanan: List<TitikLandmark> = emptyList()

        for (i in daftarTangan.indices) {
            val titik = daftarTangan[i].map { TitikLandmark(it.x(), it.y(), it.z()) }
            val namaSisi = labelTangan.getOrNull(i)?.firstOrNull()?.categoryName().orEmpty().lowercase()
            when {
                namaSisi.contains("left") && kiri.isEmpty() -> kiri = titik
                namaSisi.contains("right") && kanan.isEmpty() -> kanan = titik
                kanan.isEmpty() -> kanan = titik
                else -> kiri = titik
            }
        }

        return susunHasil(
            pose = emptyList(),
            kiri = kiri,
            kanan = kanan,
            wajah = emptyList(),
            rataLuminansi = rataLuminansi
        )
    }

    /**
     * Mengekstrak landmark gabungan tubuh atas, kedua tangan, dan 68 titik wajah dari HolisticLandmarker.
     */
    fun ekstrakHolistikDariBitmap(bitmap: Bitmap, rataLuminansi: Float): HasilEkstraksiFrame {
        if (!inisialisasiPelacakHolistik() || pelacakHolistik == null) {
            return ekstrakTanganDariBitmap(bitmap, rataLuminansi)
        }
        val gambarMp = BitmapImageBuilder(bitmap).build()
        val hasil = pelacakHolistik?.detect(gambarMp)
            ?: return hasilKosong(rataLuminansi, "Frame belum menghasilkan deteksi holistik.")

        val posePenuh = hasil.poseLandmarks()
        val poseAtas12 = if (posePenuh.size > 22) {
            NormalisatorLandmark.INDEKS_POSE_ATAS_12.map { idx ->
                val p = posePenuh[idx]
                TitikLandmark(p.x(), p.y(), p.z())
            }
        } else {
            emptyList()
        }

        val kiri = hasil.leftHandLandmarks().map { TitikLandmark(it.x(), it.y(), it.z()) }
        val kanan = hasil.rightHandLandmarks().map { TitikLandmark(it.x(), it.y(), it.z()) }

        val wajahPenuh = hasil.faceLandmarks()
        val wajah68 = if (wajahPenuh.size >= 468) {
            NormalisatorLandmark.PASANGAN_INDEKS_WAJAH_68.map { (a, b) ->
                val pa = wajahPenuh[a]
                val pb = wajahPenuh[b]
                TitikLandmark(
                    x = (pa.x() + pb.x()) * 0.5f,
                    y = (pa.y() + pb.y()) * 0.5f,
                    z = (pa.z() + pb.z()) * 0.5f
                )
            }
        } else {
            emptyList()
        }

        return susunHasil(poseAtas12, kiri, kanan, wajah68, rataLuminansi)
    }

    private fun susunHasil(
        pose: List<TitikLandmark>,
        kiri: List<TitikLandmark>,
        kanan: List<TitikLandmark>,
        wajah: List<TitikLandmark>,
        rataLuminansi: Float
    ): HasilEkstraksiFrame {
        val kiriAda = kiri.size >= 21
        val kananAda = kanan.size >= 21
        val cahayaCukup = rataLuminansi >= 48f

        val semuaTitikTangan = kiri + kanan
        val diDalamBingkai = semuaTitikTangan.isEmpty() || semuaTitikTangan.all {
            it.x in 0.03f..0.97f && it.y in 0.03f..0.97f
        }

        val pesan = when {
            !cahayaCukup -> "Pencahayaan terlalu gelap. Hadapkan wajah dan tangan ke sumber cahaya."
            !kiriAda && !kananAda -> "Tangan belum terdeteksi. Angkat tangan di depan dada agar masuk bingkai."
            !diDalamBingkai -> "Sebagian jari terlalu dekat tepi layar. Mundur sedikit untuk jarak ideal."
            else -> "Landmark terdeteksi stabil. Siap memproses bahasa isyarat."
        }

        return HasilEkstraksiFrame(
            frameMentah = FrameHolistikMentah(pose, kiri, kanan, wajah),
            statusPelacakan = StatusPelacakanKamera(
                tanganKiriTerdeteksi = kiriAda,
                tanganKananTerdeteksi = kananAda,
                poseTubuhTerdeteksi = pose.size >= 12,
                wajahTerdeteksi = wajah.size >= 68,
                cahayaCukup = cahayaCukup,
                tanganDiDalamBingkai = diDalamBingkai,
                rataLuminansi = rataLuminansi,
                pesanPanduan = pesan,
                titikTanganKiri = kiri.map { it.x to it.y },
                titikTanganKanan = kanan.map { it.x to it.y },
                titikPoseAtas = pose.map { it.x to it.y },
                daftarKoneksiTangan = KONEKSI_TANGAN_21
            )
        )
    }

    private fun hasilKosong(luminansi: Float, pesan: String) = HasilEkstraksiFrame(
        frameMentah = FrameHolistikMentah(emptyList(), emptyList(), emptyList(), emptyList()),
        statusPelacakan = StatusPelacakanKamera(
            cahayaCukup = luminansi >= 48f,
            rataLuminansi = luminansi,
            pesanPanduan = pesan
        )
    )

    fun putarDanCerminkanBitmap(sumber: Bitmap, rotasiDerajat: Int, cerminHorizontal: Boolean): Bitmap {
        if (rotasiDerajat == 0 && !cerminHorizontal) return sumber
        val matriks = Matrix().apply {
            if (rotasiDerajat != 0) postRotate(rotasiDerajat.toFloat())
            if (cerminHorizontal) postScale(-1f, 1f, sumber.width / 2f, sumber.height / 2f)
        }
        return Bitmap.createBitmap(sumber, 0, 0, sumber.width, sumber.height, matriks, true)
    }

    @Synchronized
    fun tutup() {
        pelacakTangan?.close()
        pelacakTangan = null
        pelacakHolistik?.close()
        pelacakHolistik = null
    }
}

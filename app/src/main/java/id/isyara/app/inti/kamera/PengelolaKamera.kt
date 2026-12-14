package id.isyara.app.inti.kamera

import android.content.Context
import android.graphics.Bitmap
import android.util.Size
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Pengelola CameraX untuk menyambungkan Preview, ImageAnalysis (MediaPipe), dan VideoCapture luring.
 */
class PengelolaKamera(
    private val konteks: Context
) {
    private val eksekutorAnalisis: ExecutorService = Executors.newSingleThreadExecutor()
    private var kameraAktif: Camera? = null
    private var penyediaKamera: ProcessCameraProvider? = null
    var videoCapture: VideoCapture<Recorder>? = null
        private set

    fun ikatKamera(
        pemilikSiklus: LifecycleOwner,
        tampilanPreview: PreviewView,
        kameraDepan: Boolean,
        aktifkanRekamanVideo: Boolean,
        kualitasVideo: Quality = Quality.HD,
        analisisFrame: (Bitmap, Int, Boolean, Float) -> Unit
    ) {
        val futurePenyedia = ProcessCameraProvider.getInstance(konteks)
        futurePenyedia.addListener({
            val penyedia = runCatching { futurePenyedia.get() }.getOrNull() ?: return@addListener
            penyediaKamera = penyedia
            val pemilihUtama = if (kameraDepan) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            val pemilihCadangan = if (kameraDepan) {
                CameraSelector.DEFAULT_BACK_CAMERA
            } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
            }
            val pemilih = when {
                runCatching { penyedia.hasCamera(pemilihUtama) }.getOrDefault(false) -> pemilihUtama
                runCatching { penyedia.hasCamera(pemilihCadangan) }.getOrDefault(false) -> pemilihCadangan
                else -> return@addListener
            }
            val kameraDepanAktual = pemilih == CameraSelector.DEFAULT_FRONT_CAMERA

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = tampilanPreview.surfaceProvider
            }

            val pemilihResolusi = ResolutionSelector.Builder()
                .setResolutionStrategy(
                    ResolutionStrategy(
                        Size(640, 480),
                        ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                    )
                )
                .build()

            val analisis = ImageAnalysis.Builder()
                .setResolutionSelector(pemilihResolusi)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()

            analisis.setAnalyzer(eksekutorAnalisis) { proxy ->
                try {
                    val bitmapMentah = proxy.toBitmap()
                    val bitmapSiap = if (bitmapMentah.config != Bitmap.Config.ARGB_8888) {
                        bitmapMentah.copy(Bitmap.Config.ARGB_8888, false).also { bitmapMentah.recycle() }
                    } else {
                        bitmapMentah
                    }
                    val rataLuminansi = hitungRataLuminansi(proxy)
                    val rotasi = proxy.imageInfo.rotationDegrees
                    analisisFrame(bitmapSiap, rotasi, kameraDepanAktual, rataLuminansi)
                } finally {
                    proxy.close()
                }
            }

            runCatching {
                penyedia.unbindAll()
                kameraAktif = if (aktifkanRekamanVideo) {
                    val perekam = Recorder.Builder()
                        .setQualitySelector(QualitySelector.from(kualitasVideo))
                        .build()
                    val capture = VideoCapture.withOutput(perekam)
                    videoCapture = capture
                    penyedia.bindToLifecycle(pemilikSiklus, pemilih, preview, analisis, capture)
                } else {
                    videoCapture = null
                    penyedia.bindToLifecycle(pemilikSiklus, pemilih, preview, analisis)
                }
            }
        }, ContextCompat.getMainExecutor(konteks))
    }

    fun aturFlash(nyala: Boolean): Boolean {
        val kontrol = kameraAktif?.cameraControl ?: return false
        val punyaFlash = kameraAktif?.cameraInfo?.hasFlashUnit() == true
        if (!punyaFlash) return false
        kontrol.enableTorch(nyala)
        return true
    }

    fun dukungFlash(): Boolean = kameraAktif?.cameraInfo?.hasFlashUnit() == true

    private fun hitungRataLuminansi(proxy: ImageProxy): Float {
        val bidang = proxy.planes
        val buffer = bidang.firstOrNull()?.buffer ?: return 128f
        val duplikat = buffer.duplicate()
        duplikat.rewind()
        val totalByte = duplikat.remaining()
        if (totalByte < 4) return 128f
        val modeYuv = bidang.size >= 3
        val langkah = if (modeYuv) 64 else 64 * 4
        var jumlah = 0f
        var cacah = 0
        var idx = 0
        while (idx + (if (modeYuv) 0 else 2) < totalByte) {
            val luma = if (modeYuv) {
                (duplikat.get(idx).toInt() and 0xFF).toFloat()
            } else {
                val r = duplikat.get(idx).toInt() and 0xFF
                val g = duplikat.get(idx + 1).toInt() and 0xFF
                val b = duplikat.get(idx + 2).toInt() and 0xFF
                0.299f * r + 0.587f * g + 0.114f * b
            }
            jumlah += luma
            cacah++
            idx += langkah
        }
        return if (cacah > 0) jumlah / cacah else 128f
    }

    fun lepaskan() {
        penyediaKamera?.unbindAll()
        eksekutorAnalisis.shutdown()
    }
}

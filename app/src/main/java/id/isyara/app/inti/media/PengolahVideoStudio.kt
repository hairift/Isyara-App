package id.isyara.app.inti.media

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.text.Spannable
import android.text.SpannableString
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import androidx.annotation.OptIn
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.effect.TextOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Konfigurasi tampilan subtitle pada ekspor video di Video Studio.
 */
data class GayaSubtitleVideo(
    val posisiBawah: Boolean = true,
    val ukuranTeksSp: Float = 20f,
    val warnaTeksArgb: Int = Color.WHITE,
    val warnaLatarArgb: Int = Color.argb(200, 11, 31, 58)
)

data class SegmenSubtitle(
    val mulaiMs: Long,
    val selesaiMs: Long,
    val teks: String
)

/**
 * Pengolah ekspor video MP4 luring beserta pembakaran overlay subtitle lokal menggunakan Media3 Transformer.
 */
@Singleton
class PengolahVideoStudio @Inject constructor(
    @ApplicationContext private val konteks: Context
) {
    fun direktoriStudio(): File {
        val dir = File(konteks.filesDir, "studio_video")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /**
     * Menghasilkan berkas subtitle standar .srt lokal sebagai pendamping video MP4.
     */
    fun simpanBerkasSrt(namaDasar: String, segmen: List<SegmenSubtitle>): File {
        val berkasSrt = File(direktoriStudio(), "$namaDasar.srt")
        val sb = StringBuilder()
        segmen.forEachIndexed { indeks, s ->
            sb.append(indeks + 1).append('\n')
            sb.append(formatWaktuSrt(s.mulaiMs)).append(" --> ").append(formatWaktuSrt(s.selesaiMs)).append('\n')
            sb.append(s.teks.trim()).append("\n\n")
        }
        berkasSrt.writeText(sb.toString(), Charsets.UTF_8)
        return berkasSrt
    }

    /**
     * Merender subtitle langsung ke dalam video MP4 secara luring tanpa koneksi internet.
     */
    @OptIn(UnstableApi::class)
    suspend fun eksporVideoDenganSubtitle(
        berkasSumber: File,
        berkasTujuan: File,
        teksSubtitleGabungan: String,
        gaya: GayaSubtitleVideo
    ): Result<File> = suspendCancellableCoroutine { kont ->
        if (!berkasSumber.exists()) {
            kont.resume(Result.failure(IllegalArgumentException("Berkas video sumber tidak ditemukan.")))
            return@suspendCancellableCoroutine
        }

        val teksBersih = teksSubtitleGabungan.trim().ifEmpty { "Rekaman Komunikasi ISYARA" }
        val spannable = SpannableString("  $teksBersih  ").apply {
            setSpan(ForegroundColorSpan(gaya.warnaTeksArgb), 0, length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            setSpan(BackgroundColorSpan(gaya.warnaLatarArgb), 0, length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val posisiY = if (gaya.posisiBawah) -0.78f else 0.78f
        val pengaturanOverlay = StaticOverlaySettings.Builder()
            .setOverlayFrameAnchor(0f, 0f)
            .setBackgroundFrameAnchor(0f, posisiY)
            .setScale(1f, 1f)
            .build()

        val overlayTeks = TextOverlay.createStaticTextOverlay(spannable, pengaturanOverlay)
        val efekOverlay = OverlayEffect(listOf(overlayTeks))

        val itemMedia = EditedMediaItem.Builder(MediaItem.fromUri(Uri.fromFile(berkasSumber)))
            .setEffects(Effects(emptyList(), listOf(efekOverlay)))
            .build()

        if (berkasTujuan.exists()) berkasTujuan.delete()

        val transformer = Transformer.Builder(konteks)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    if (kont.isActive) kont.resume(Result.success(berkasTujuan))
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    if (kont.isActive) kont.resume(Result.failure(exportException))
                }
            })
            .build()

        transformer.start(itemMedia, berkasTujuan.absolutePath)
        kont.invokeOnCancellation {
            runCatching { transformer.cancel() }
        }
    }

    fun buatIntentBagikanVideo(berkasMp4: File): Intent {
        val uri = FileProvider.getUriForFile(
            konteks,
            "${konteks.packageName}.penyedia_berkas",
            berkasMp4
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun formatWaktuSrt(ms: Long): String {
        val totalDetik = ms / 1000
        val jam = totalDetik / 3600
        val menit = (totalDetik % 3600) / 60
        val detik = totalDetik % 60
        val sisaMs = ms % 1000
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", jam, menit, detik, sisaMs)
    }
}

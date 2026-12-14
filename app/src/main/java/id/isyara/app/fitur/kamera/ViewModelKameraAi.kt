package id.isyara.app.fitur.kamera

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Recording
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.isyara.app.domain.model.HasilPrediksiAi
import id.isyara.app.domain.model.RekamanVideoStudio
import id.isyara.app.domain.model.RiwayatTerjemahan
import id.isyara.app.domain.model.StatusPelacakanKamera
import id.isyara.app.domain.model.TipeModelAi
import id.isyara.app.domain.repositori.RepositoriMediaDanTerjemahan
import id.isyara.app.domain.repositori.RepositoriPembelajaran
import id.isyara.app.domain.repositori.RepositoriPreferensi
import id.isyara.app.domain.usecase.EvaluasiLatihanKameraUseCase
import id.isyara.app.inti.ai.DekoderKalimatBisindo
import id.isyara.app.inti.ai.MesinInferensiLiteRt
import id.isyara.app.inti.ai.PenghalusPrediksi
import id.isyara.app.inti.media.GayaSubtitleVideo
import id.isyara.app.inti.media.PengolahVideoStudio
import id.isyara.app.inti.media.SegmenSubtitle
import id.isyara.app.inti.visi.EkstraktorLandmarkMediaPipe
import id.isyara.app.inti.visi.NormalisatorLandmark
import id.isyara.app.inti.visi.PenyanggaSekuensTemporal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class StatusUiKameraAi(
    val modeModel: TipeModelAi = TipeModelAi.DINAMIS_KATA,
    val sedangDijeda: Boolean = false,
    val kameraDepan: Boolean = true,
    val flashAktif: Boolean = false,
    val dukungFlash: Boolean = false,
    val statusPelacakan: StatusPelacakanKamera = StatusPelacakanKamera(),
    val prediksiTerakhir: HasilPrediksiAi? = null,
    val daftarToken: List<String> = emptyList(),
    val kalimatTerangkai: String = "",
    val modelStatisSiap: Boolean = false,
    val modelDinamisSiap: Boolean = false,
    val pelacakTanganSiap: Boolean = false,
    val pesanGalatMediaPipe: String? = null,
    val targetLatihan: String = "SAYA",
    val hasilEvaluasiLatihan: EvaluasiLatihanKameraUseCase.HasilEvaluasiLatihan? = null,
    val targetLatihanTercapai: Boolean = false,
    // Bagian Video Studio
    val hitungMundurDetik: Int = 0,
    val sedangMerekam: Boolean = false,
    val rekamanDijeda: Boolean = false,
    val durasiRekamMs: Long = 0L,
    val kualitasFullHd: Boolean = false,
    val teksSubtitleStudio: String = "",
    val gayaSubtitle: GayaSubtitleVideo = GayaSubtitleVideo(),
    val berkasMentahTerakhir: File? = null,
    val berkasEksporTerakhir: File? = null,
    val sedangMengekspor: Boolean = false,
    val pesanStatusStudio: String? = null
)

/**
 * ViewModel terpadu untuk pemrosesan CameraX -> MediaPipe -> LiteRT pada layar
 * AI Practice, ISYARA LIVE, dan Video Studio secara luring penuh.
 */
@HiltViewModel
class ViewModelKameraAi @Inject constructor(
    @ApplicationContext private val konteks: Context,
    private val ekstraktorLandmark: EkstraktorLandmarkMediaPipe,
    private val mesinInferensi: MesinInferensiLiteRt,
    private val evaluasiLatihanUseCase: EvaluasiLatihanKameraUseCase,
    private val pengolahVideoStudio: PengolahVideoStudio,
    private val repositoriMedia: RepositoriMediaDanTerjemahan,
    private val repositoriPreferensi: RepositoriPreferensi,
    private val repositoriPembelajaran: RepositoriPembelajaran
) : ViewModel() {

    private val _statusUi = MutableStateFlow(StatusUiKameraAi())
    val statusUi: StateFlow<StatusUiKameraAi> = _statusUi.asStateFlow()

    private val penyanggaTemporal = PenyanggaSekuensTemporal()
    private val penghalus = PenghalusPrediksi()
    private val segmenSubtitleStudio = mutableListOf<SegmenSubtitle>()
    private var rekamanAktif: Recording? = null
    private var waktuMulaiRekamMs: Long = 0L
    private var frameCounter: Int = 0
    private var totalSimpanTerjemahan: Int = 0

    init {
        viewModelScope.launch(Dispatchers.IO) {
            // Tunda sesaat agar render awal Splash dan Onboarding tetap responsif di perangkat rendah.
            delay(1_800L)
            mesinInferensi.pastikanSiap()
            val tanganOk = ekstraktorLandmark.siapkanPelacakAwal()
            _statusUi.update {
                it.copy(
                    modelStatisSiap = mesinInferensi.modelStatisTersedia(),
                    modelDinamisSiap = mesinInferensi.modelDinamisTersedia(),
                    pelacakTanganSiap = tanganOk,
                    pesanGalatMediaPipe = ekstraktorLandmark.pesanGalatTangan
                )
            }
        }
    }

    fun aturModeModel(mode: TipeModelAi) {
        penyanggaTemporal.bersihkan()
        penghalus.reset()
        _statusUi.update { it.copy(modeModel = mode, prediksiTerakhir = null) }
    }

    fun aturTargetLatihan(target: String, tipe: TipeModelAi) {
        penyanggaTemporal.bersihkan()
        penghalus.reset()
        _statusUi.update {
            it.copy(
                targetLatihan = target,
                modeModel = tipe,
                hasilEvaluasiLatihan = null,
                targetLatihanTercapai = false
            )
        }
    }

    fun alihJeda() {
        _statusUi.update { it.copy(sedangDijeda = !it.sedangDijeda) }
    }

    fun balikKamera() {
        _statusUi.update { it.copy(kameraDepan = !it.kameraDepan, flashAktif = false) }
    }

    fun perbaruiStatusFlash(aktif: Boolean, didukung: Boolean) {
        _statusUi.update { it.copy(flashAktif = aktif, dukungFlash = didukung) }
    }

    fun mulaiUlangTerjemahan() {
        penyanggaTemporal.bersihkan()
        penghalus.reset()
        _statusUi.update {
            it.copy(daftarToken = emptyList(), kalimatTerangkai = "", prediksiTerakhir = null)
        }
    }

    fun hapusTokenTerakhir() {
        _statusUi.update { saatIni ->
            val baru = if (saatIni.daftarToken.isNotEmpty()) saatIni.daftarToken.dropLast(1) else emptyList()
            saatIni.copy(
                daftarToken = baru,
                kalimatTerangkai = DekoderKalimatBisindo.susunKalimatDariGlos(baru)
            )
        }
    }

    fun simpanTerjemahanSaatIni(sumberLayar: String, simpanOtomatis: Boolean) {
        val status = _statusUi.value
        if (status.kalimatTerangkai.isBlank() || !simpanOtomatis) return
        viewModelScope.launch {
            repositoriMedia.simpanRiwayatTerjemahan(
                RiwayatTerjemahan(
                    teksGlos = status.daftarToken.joinToString(" + "),
                    teksKalimat = status.kalimatTerangkai,
                    rataConfidence = status.prediksiTerakhir?.confidence ?: 0f,
                    sumberLayar = sumberLayar,
                    waktuEpoch = System.currentTimeMillis()
                )
            )
            totalSimpanTerjemahan += 1
            repositoriPembelajaran.perbaruiProgresPencapaian("capai_terjemah_10", totalSimpanTerjemahan)
        }
    }

    /**
     * Memproses satu frame kamera secara sinkron pada thread latar belakang CameraX.
     */
    fun prosesFrameKamera(
        bitmap: Bitmap,
        rotasiDerajat: Int,
        cerminHorizontal: Boolean,
        rataLuminansi: Float,
        sedangModeLatihan: Boolean
    ) {
        val kondisi = _statusUi.value
        if (kondisi.sedangDijeda) return

        val bitmapTerarah = ekstraktorLandmark.putarBitmapUntukAnalisis(bitmap, rotasiDerajat)
        val hasilEkstraksi = try {
            if (kondisi.modeModel == TipeModelAi.DINAMIS_KATA) {
                ekstraktorLandmark.ekstrakHolistikDariBitmap(bitmapTerarah, rataLuminansi)
            } else {
                ekstraktorLandmark.ekstrakTanganDariBitmap(bitmapTerarah, rataLuminansi)
            }
        } finally {
            if (bitmapTerarah !== bitmap && !bitmapTerarah.isRecycled) {
                bitmapTerarah.recycle()
            }
        }

        val pelacakan = hasilEkstraksi.statusPelacakan
        _statusUi.update {
            it.copy(
                statusPelacakan = pelacakan,
                pelacakTanganSiap = pelacakan.galatPelacak == null && pelacakan.pelacakAktif != "Gagal",
                pesanGalatMediaPipe = pelacakan.galatPelacak
            )
        }

        val adaTangan = pelacakan.tanganKiriTerdeteksi || pelacakan.tanganKananTerdeteksi
        if (!adaTangan) return

        val prediksiMentah: HasilPrediksiAi? = when (kondisi.modeModel) {
            TipeModelAi.STATIS_ALFABET -> {
                val vektor136 = NormalisatorLandmark.normalisasiStatisDuaTangan(
                    tanganKiri = hasilEkstraksi.frameMentah.tanganKiri21,
                    tanganKanan = hasilEkstraksi.frameMentah.tanganKanan21
                )
                mesinInferensi.prediksiStatis(vektor136)
            }
            TipeModelAi.DINAMIS_KATA -> {
                val fitur244 = NormalisatorLandmark.normalisasiFrameHolistik(hasilEkstraksi.frameMentah)
                penyanggaTemporal.tambahFrame(fitur244)
                frameCounter++
                // Inferensi dijalankan setiap 3 frame setelah penyangga minimal terisi agar hemat CPU & baterai.
                if (penyanggaTemporal.siapInferensi() && frameCounter % 3 == 0) {
                    val tensor = penyanggaTemporal.ambilTensorBerurutan()
                    mesinInferensi.prediksiDinamis(tensor, penyanggaTemporal.jumlahFrameSaatIni())
                } else {
                    null
                }
            }
        }

        if (prediksiMentah != null) {
            val hasilStabil = penghalus.proses(prediksiMentah)
            _statusUi.update { saatIni ->
                val tokenBaru = hasilStabil.tokenBaruTerfinalisasi
                val daftarBaru = if (tokenBaru != null) saatIni.daftarToken + tokenBaru else saatIni.daftarToken
                val kalimatBaru = DekoderKalimatBisindo.susunKalimatDariGlos(daftarBaru)

                if (tokenBaru != null && saatIni.sedangMerekam) {
                    val posisiSekarang = (System.currentTimeMillis() - waktuMulaiRekamMs).coerceAtLeast(0L)
                    segmenSubtitleStudio.add(
                        SegmenSubtitle(
                            mulaiMs = posisiSekarang,
                            selesaiMs = posisiSekarang + 1800L,
                            teks = tokenBaru
                        )
                    )
                }

                val evaluasi = if (sedangModeLatihan) {
                    evaluasiLatihanUseCase(saatIni.targetLatihan, hasilStabil.prediksiStabil)
                } else {
                    saatIni.hasilEvaluasiLatihan
                }
                val tercapaiBaru = saatIni.targetLatihanTercapai || (evaluasi?.cocok == true)
                if (!saatIni.targetLatihanTercapai && tercapaiBaru) {
                    viewModelScope.launch { repositoriPreferensi.tambahXpDanStreak(15) }
                }

                saatIni.copy(
                    prediksiTerakhir = hasilStabil.prediksiStabil,
                    daftarToken = daftarBaru,
                    kalimatTerangkai = kalimatBaru,
                    teksSubtitleStudio = if (saatIni.sedangMerekam) kalimatBaru else saatIni.teksSubtitleStudio,
                    hasilEvaluasiLatihan = evaluasi,
                    targetLatihanTercapai = tercapaiBaru
                )
            }
        }
    }

    // --- KENDALI VIDEO STUDIO ---

    fun aturKualitasFullHd(fullHd: Boolean) {
        _statusUi.update { it.copy(kualitasFullHd = fullHd) }
    }

    fun perbaruiTeksSubtitleStudio(teksBaru: String) {
        _statusUi.update { it.copy(teksSubtitleStudio = teksBaru) }
    }

    fun perbaruiGayaSubtitle(gayaBaru: GayaSubtitleVideo) {
        _statusUi.update { it.copy(gayaSubtitle = gayaBaru) }
    }

    fun mulaiRekamanDenganHitungMundur(
        aktifkanHitungMundur: Boolean,
        mulaiRekamCameraX: (File) -> Unit
    ) {
        if (_statusUi.value.sedangMerekam) return
        viewModelScope.launch {
            if (aktifkanHitungMundur) {
                for (detik in 3 downTo 1) {
                    _statusUi.update { it.copy(hitungMundurDetik = detik) }
                    delay(1000L)
                }
            }
            _statusUi.update {
                it.copy(
                    hitungMundurDetik = 0,
                    berkasEksporTerakhir = null,
                    pesanStatusStudio = null
                )
            }
            val berkasMentah = File(
                pengolahVideoStudio.direktoriStudio(),
                "mentah_${System.currentTimeMillis()}.mp4"
            )
            segmenSubtitleStudio.clear()
            waktuMulaiRekamMs = System.currentTimeMillis()
            mulaiRekamCameraX(berkasMentah)
        }
    }

    fun mulaiPerekamanCameraX(
        videoCapture: androidx.camera.video.VideoCapture<androidx.camera.video.Recorder>,
        berkasTujuan: File,
        rekamAudio: Boolean
    ) {
        val opsiBerkas = FileOutputOptions.Builder(berkasTujuan).build()
        val persiapan = videoCapture.output.prepareRecording(konteks, opsiBerkas).apply {
            if (rekamAudio) {
                runCatching { withAudioEnabled() }
            }
        }
        rekamanAktif = persiapan.start(ContextCompat.getMainExecutor(konteks)) { acara ->
            when (acara) {
                is VideoRecordEvent.Start -> {
                    _statusUi.update {
                        it.copy(
                            sedangMerekam = true,
                            rekamanDijeda = false,
                            berkasMentahTerakhir = berkasTujuan,
                            pesanStatusStudio = "Merekam komunikasi isyarat secara luring..."
                        )
                    }
                }
                is VideoRecordEvent.Status -> {
                    _statusUi.update {
                        it.copy(durasiRekamMs = acara.recordingStats.recordedDurationNanos / 1_000_000L)
                    }
                }
                is VideoRecordEvent.Pause -> _statusUi.update { it.copy(rekamanDijeda = true) }
                is VideoRecordEvent.Resume -> _statusUi.update { it.copy(rekamanDijeda = false) }
                is VideoRecordEvent.Finalize -> {
                    _statusUi.update {
                        it.copy(
                            sedangMerekam = false,
                            rekamanDijeda = false,
                            pesanStatusStudio = if (acara.hasError()) {
                                "Rekaman berhenti dengan kode galat ${acara.error}."
                            } else {
                                "Rekaman selesai. Sunting subtitle di bawah sebelum mengekspor MP4."
                            }
                        )
                    }
                }
            }
        }
    }

    fun jedaAtauLanjutRekaman() {
        val rekaman = rekamanAktif ?: return
        if (_statusUi.value.rekamanDijeda) rekaman.resume() else rekaman.pause()
    }

    fun hentikanRekaman() {
        rekamanAktif?.stop()
        rekamanAktif = null
    }

    fun eksporVideoStudioFinal() {
        val kondisi = _statusUi.value
        val sumber = kondisi.berkasMentahTerakhir ?: return
        if (!sumber.exists()) {
            _statusUi.update { it.copy(pesanStatusStudio = "Berkas rekaman belum tersedia.") }
            return
        }

        viewModelScope.launch {
            _statusUi.update { it.copy(sedangMengekspor = true, pesanStatusStudio = "Menyematkan subtitle ke video MP4 luring...") }
            val namaDasar = "isyara_komunikasi_${System.currentTimeMillis()}"
            val berkasTujuan = File(pengolahVideoStudio.direktoriStudio(), "$namaDasar.mp4")

            val daftarSegmen = if (segmenSubtitleStudio.isNotEmpty()) {
                segmenSubtitleStudio.toList()
            } else {
                listOf(
                    SegmenSubtitle(
                        mulaiMs = 0L,
                        selesaiMs = kondisi.durasiRekamMs.coerceAtLeast(2000L),
                        teks = kondisi.teksSubtitleStudio.ifBlank { "Komunikasi BISINDO ISYARA" }
                    )
                )
            }
            val berkasSrt = pengolahVideoStudio.simpanBerkasSrt(namaDasar, daftarSegmen)
            val hasilEkspor = pengolahVideoStudio.eksporVideoDenganSubtitle(
                berkasSumber = sumber,
                berkasTujuan = berkasTujuan,
                teksSubtitleGabungan = kondisi.teksSubtitleStudio,
                gaya = kondisi.gayaSubtitle
            )

            hasilEkspor.onSuccess { mp4Final ->
                repositoriMedia.simpanVideoRekaman(
                    RekamanVideoStudio(
                        judul = kondisi.teksSubtitleStudio.take(40).ifBlank { "Video Komunikasi ISYARA" },
                        jalurBerkasMp4 = mp4Final.absolutePath,
                        jalurSubtitleSrt = berkasSrt.absolutePath,
                        durasiMs = kondisi.durasiRekamMs,
                        lebar = if (kondisi.kualitasFullHd) 1920 else 1280,
                        tinggi = if (kondisi.kualitasFullHd) 1080 else 720,
                        waktuEpoch = System.currentTimeMillis()
                    )
                )
                _statusUi.update {
                    it.copy(
                        sedangMengekspor = false,
                        berkasEksporTerakhir = mp4Final,
                        pesanStatusStudio = "Video MP4 bersubtitle tersimpan lokal di ${mp4Final.name}."
                    )
                }
            }.onFailure { galat ->
                // Tetap simpan rekaman asli + berkas SRT jika perangkat tidak mendukung codec overlay tertentu.
                repositoriMedia.simpanVideoRekaman(
                    RekamanVideoStudio(
                        judul = kondisi.teksSubtitleStudio.take(40).ifBlank { "Video ISYARA (Subtitle SRT)" },
                        jalurBerkasMp4 = sumber.absolutePath,
                        jalurSubtitleSrt = berkasSrt.absolutePath,
                        durasiMs = kondisi.durasiRekamMs,
                        lebar = if (kondisi.kualitasFullHd) 1920 else 1280,
                        tinggi = if (kondisi.kualitasFullHd) 1080 else 720,
                        waktuEpoch = System.currentTimeMillis()
                    )
                )
                _statusUi.update {
                    it.copy(
                        sedangMengekspor = false,
                        berkasEksporTerakhir = sumber,
                        pesanStatusStudio = "Video & berkas .srt tersimpan (${galat.localizedMessage ?: "fallback lokal"})."
                    )
                }
            }
        }
    }

    fun buatIntentBagikanTerakhir() = _statusUi.value.berkasEksporTerakhir?.let {
        pengolahVideoStudio.buatIntentBagikanVideo(it)
    }

    override fun onCleared() {
        super.onCleared()
        rekamanAktif?.stop()
    }
}

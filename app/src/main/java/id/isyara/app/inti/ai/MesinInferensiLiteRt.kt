package id.isyara.app.inti.ai

import android.content.Context
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import id.isyara.app.domain.model.HasilPrediksiAi
import id.isyara.app.domain.model.TipeModelAi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.tensorflow.lite.InterpreterApi
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp

@Serializable
data class MetadataModelAi(
    val nama_model: String = "",
    val bahasa_isyarat: String = "BISINDO",
    val daftar_label: List<String> = emptyList(),
    val dimensi_masukan: List<Int> = emptyList(),
    val ambang_keyakinan: Float = 0.60f,
    val catatan_lisensi: String = ""
)

/**
 * Mesin inferensi AI sepenuhnya luring menggunakan LiteRT (InterpreterApi) pada berkas .tflite di assets.
 */
@Singleton
class MesinInferensiLiteRt @Inject constructor(
    @ApplicationContext private val konteks: Context
) {
    private val json = Json { ignoreUnknownKeys = true }

    private var penerjemahStatis: InterpreterApi? = null
    private var labelStatis: List<String> = ('A'..'Z').map { it.toString() }
    private var ambangStatis: Float = 0.60f

    private var penerjemahDinamis: InterpreterApi? = null
    private var labelDinamis: List<String> = listOf(
        "apa", "belajar", "hari", "maaf", "makan", "saya", "siapa", "teman", "terima_kasih", "tuli"
    )
    private var ambangDinamis: Float = 0.58f

    @Synchronized
    fun pastikanSiap(jumlahThread: Int = 2) {
        if (penerjemahStatis == null) {
            muatMetadata("models/bisindo_alfabet_statis_meta.json")?.let {
                if (it.daftar_label.isNotEmpty()) labelStatis = it.daftar_label
                ambangStatis = it.ambang_keyakinan
            }
            penerjemahStatis = buatInterpreter("models/bisindo_alfabet_statis.tflite", jumlahThread)
        }
        if (penerjemahDinamis == null) {
            muatMetadata("models/bisindo_kata_dinamis_meta.json")?.let {
                if (it.daftar_label.isNotEmpty()) labelDinamis = it.daftar_label
                ambangDinamis = it.ambang_keyakinan
            }
            penerjemahDinamis = buatInterpreter("models/bisindo_kata_dinamis.tflite", jumlahThread)
        }
    }

    fun modelStatisTersedia(): Boolean {
        pastikanSiap()
        return penerjemahStatis != null
    }

    fun modelDinamisTersedia(): Boolean {
        pastikanSiap()
        return penerjemahDinamis != null
    }

    /**
     * Mengklasifikasikan vektor fitur tangan statis [136] ke dalam 26 kelas alfabet BISINDO A-Z.
     */
    fun prediksiStatis(fitur136: FloatArray): HasilPrediksiAi? {
        pastikanSiap()
        val interpreter = penerjemahStatis ?: return null
        val awal = SystemClock.elapsedRealtime()
        val masukan = arrayOf(fitur136)
        val keluaran = Array(1) { FloatArray(labelStatis.size) }
        interpreter.run(masukan, keluaran)
        val durasi = (SystemClock.elapsedRealtime() - awal).coerceAtLeast(1L)
        return susunHasil(
            probabilitasAtauLogit = keluaran[0],
            daftarLabel = labelStatis,
            ambang = ambangStatis,
            tipe = TipeModelAi.STATIS_ALFABET,
            latensiMs = durasi,
            jumlahFrame = 1
        )
    }

    /**
     * Mengklasifikasikan urutan 60 frame landmark holistik [60 * 244] ke dalam 10 kata BISINDO.
     */
    fun prediksiDinamis(tensorUrutan: FloatArray, jumlahFrameNyata: Int): HasilPrediksiAi? {
        pastikanSiap()
        val interpreter = penerjemahDinamis ?: return null
        val awal = SystemClock.elapsedRealtime()
        // Susun tensor berbentuk [1, 60, 244]
        val masukan3D = Array(1) {
            Array(60) { t ->
                val mulai = t * 244
                FloatArray(244) { f -> tensorUrutan.getOrElse(mulai + f) { 0f } }
            }
        }
        val keluaran = Array(1) { FloatArray(labelDinamis.size) }
        interpreter.run(masukan3D, keluaran)
        val durasi = (SystemClock.elapsedRealtime() - awal).coerceAtLeast(1L)
        return susunHasil(
            probabilitasAtauLogit = keluaran[0],
            daftarLabel = labelDinamis,
            ambang = ambangDinamis,
            tipe = TipeModelAi.DINAMIS_KATA,
            latensiMs = durasi,
            jumlahFrame = jumlahFrameNyata
        )
    }

    private fun susunHasil(
        probabilitasAtauLogit: FloatArray,
        daftarLabel: List<String>,
        ambang: Float,
        tipe: TipeModelAi,
        latensiMs: Long,
        jumlahFrame: Int
    ): HasilPrediksiAi {
        val probabilitas = normalisasiSoftmaxJikaPerlu(probabilitasAtauLogit)
        val pasanganTerurut = probabilitas.indices
            .map { idx -> daftarLabel[idx] to probabilitas[idx] }
            .sortedByDescending { it.second }
        val terbaik = pasanganTerurut.firstOrNull() ?: ("TIDAK_DIKETAHUI" to 0f)
        return HasilPrediksiAi(
            labelMentah = terbaik.first,
            labelTampil = DekoderKalimatBisindo.ubahKeLabelTampil(terbaik.first),
            confidence = terbaik.second,
            yakin = terbaik.second >= ambang,
            tipeModel = tipe,
            latensiMs = latensiMs,
            jumlahFrameBuffer = jumlahFrame,
            kandidatAlternatif = pasanganTerurut.take(3)
        )
    }

    private fun normalisasiSoftmaxJikaPerlu(nilai: FloatArray): FloatArray {
        val jumlah = nilai.sum()
        val sudahProbabilitas = nilai.all { it in 0f..1f } && kotlin.math.abs(jumlah - 1f) < 0.05f
        if (sudahProbabilitas) return nilai
        val maks = nilai.maxOrNull() ?: 0f
        val eks = FloatArray(nilai.size) { exp((nilai[it] - maks).toDouble()).toFloat() }
        val total = eks.sum().coerceAtLeast(1e-6f)
        return FloatArray(nilai.size) { eks[it] / total }
    }

    private fun buatInterpreter(jalurAset: String, jumlahThread: Int): InterpreterApi? {
        return runCatching {
            val buffer = petakanBerkasAset(jalurAset)
            val opsi = InterpreterApi.Options()
                .setNumThreads(jumlahThread)
                .setUseXNNPACK(true)
            InterpreterApi.create(buffer, opsi)
        }.getOrNull()
    }

    private fun muatMetadata(jalurAset: String): MetadataModelAi? {
        return runCatching {
            val teks = konteks.assets.open(jalurAset).bufferedReader().use { it.readText() }
            json.decodeFromString<MetadataModelAi>(teks)
        }.getOrNull()
    }

    private fun petakanBerkasAset(jalurAset: String): MappedByteBuffer {
        konteks.assets.openFd(jalurAset).use { deskriptor ->
            FileInputStream(deskriptor.fileDescriptor).use { aliran ->
                return aliran.channel.map(
                    FileChannel.MapMode.READ_ONLY,
                    deskriptor.startOffset,
                    deskriptor.declaredLength
                )
            }
        }
    }

    @Synchronized
    fun tutup() {
        penerjemahStatis?.close()
        penerjemahStatis = null
        penerjemahDinamis?.close()
        penerjemahDinamis = null
    }
}

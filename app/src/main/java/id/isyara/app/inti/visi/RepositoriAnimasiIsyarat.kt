package id.isyara.app.inti.visi

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Representasi satu keyframe koordinat ternormalisasi [0..1] untuk demonstrasi gerakan.
 */
@Serializable
data class FrameAnimasiDto(
    val pose: List<List<Float>> = emptyList(),
    val kepala: List<List<Float>> = emptyList(),
    val kiri: List<List<Float>> = emptyList(),
    val kanan: List<List<Float>> = emptyList()
)

/**
 * Data demonstrasi gerakan bahasa isyarat BISINDO nyata yang diekstrak dari korpus terverifikasi.
 */
@Serializable
data class AnimasiIsyaratDto(
    val kode: String = "",
    val judul: String = "",
    val dinamis: Boolean = false,
    val sumber: String = "",
    val jumlahTangan: Int = 1,
    val frames: List<FrameAnimasiDto> = emptyList()
)

/**
 * Pembaca luring aset koordinat gerakan BISINDO (26 alfabet A-Z dan 10 kata dinamis) dari assets.
 */
object RepositoriAnimasiIsyarat {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cachePeta: Map<String, AnimasiIsyaratDto>? = null

    fun muatSemua(konteks: Context): Map<String, AnimasiIsyaratDto> {
        cachePeta?.let { return it }
        synchronized(this) {
            cachePeta?.let { return it }
            val hasil = runCatching {
                val teks = konteks.assets.open("data/animasi_isyarat_bisindo.json")
                    .bufferedReader()
                    .use { it.readText() }
                json.decodeFromString<Map<String, AnimasiIsyaratDto>>(teks)
            }.getOrDefault(emptyMap())
            cachePeta = hasil
            return hasil
        }
    }

    fun ambilByKode(konteks: Context, kodeMentah: String): AnimasiIsyaratDto? {
        val kunci = kodeMentah.trim().uppercase().replace(' ', '_')
        return muatSemua(konteks)[kunci]
    }
}

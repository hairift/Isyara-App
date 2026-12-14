package id.isyara.app.domain.model

/**
 * Representasi materi pembelajaran terstruktur beserta panduan praktik.
 */
data class MateriBelajar(
    val id: String,
    val judul: String,
    val kategori: KategoriIsyarat,
    val tingkat: TingkatBelajar,
    val bahasaIsyarat: BahasaIsyarat,
    val deskripsi: String,
    val tujuanPembelajaran: String,
    val langkahGerakan: List<String>,
    val catatanNonManual: String,
    val contohPenggunaan: String,
    val kodeGesturTarget: String?,
    val tipeTargetAi: TipeModelAi?,
    val urutan: Int,
    val durasiMenit: Int,
    val sudahSelesai: Boolean
)

/**
 * Representasi entri kamus bahasa isyarat yang tersedia luring.
 */
data class EntriKamus(
    val id: String,
    val kata: String,
    val kategori: KategoriIsyarat,
    val bahasaIsyarat: BahasaIsyarat,
    val arti: String,
    val variasiRegional: String,
    val contohKalimat: String,
    val panduanVisual: List<String>,
    val kodeModelDidukung: String?,
    val tipeModelDidukung: TipeModelAi?,
    val favorit: Boolean,
    val terakhirDilihat: Long
)

/**
 * Riwayat hasil kuis evaluasi materi.
 */
data class HasilKuis(
    val id: Long = 0,
    val judulKuis: String,
    val tingkat: TingkatBelajar,
    val skorPersen: Int,
    val jumlahBenar: Int,
    val jumlahSoal: Int,
    val waktuEpoch: Long
)

/**
 * Model pencapaian dan tantangan pengguna dalam belajar.
 */
data class PencapaianBelajar(
    val id: String,
    val judul: String,
    val deskripsi: String,
    val targetNilai: Int,
    val nilaiSaatIni: Int,
    val terbuka: Boolean,
    val waktuTerbuka: Long?
)

/**
 * Catatan riwayat terjemahan atau latihan kamera yang disimpan pengguna.
 */
data class RiwayatTerjemahan(
    val id: Long = 0,
    val teksGlos: String,
    val teksKalimat: String,
    val rataConfidence: Float,
    val sumberLayar: String,
    val waktuEpoch: Long
)

/**
 * Metadata berkas video komunikasi yang direkam melalui Video Studio.
 */
data class RekamanVideoStudio(
    val id: Long = 0,
    val judul: String,
    val jalurBerkasMp4: String,
    val jalurSubtitleSrt: String?,
    val durasiMs: Long,
    val lebar: Int,
    val tinggi: Int,
    val waktuEpoch: Long
)

/**
 * Paket model AI dan konten pembelajaran yang terpasang lokal di perangkat.
 */
data class PaketLuring(
    val id: String,
    val namaPaket: String,
    val jenis: String,
    val versi: String,
    val ukuranByte: Long,
    val jalurAset: String,
    val terpasang: Boolean,
    val statusLisensi: String,
    val terakhirDiperbarui: Long
)

/**
 * Pengaturan preferensi, aksesibilitas, dan progres pengguna dari DataStore.
 */
data class PreferensiPengguna(
    val sudahOnboarding: Boolean = false,
    val bahasaAktif: BahasaIsyarat = BahasaIsyarat.BISINDO,
    val modeTema: ModeTema = ModeTema.SISTEM,
    val modeButaWarna: ModeButaWarna = ModeButaWarna.NORMAL,
    val skalaTeks: Float = 1.0f,
    val kurangiAnimasi: Boolean = false,
    val umpanBalikGetar: Boolean = true,
    val simpanRiwayatOtomatis: Boolean = true,
    val tampilkanOverlayLandmark: Boolean = true,
    val gunakanAkselerasiNpuGpu: Boolean = false,
    val totalXp: Int = 0,
    val streakHari: Int = 0,
    val targetHarianMenit: Int = 15,
    val namaPengguna: String = "Pembelajar ISYARA"
) {
    val levelSaatIni: Int get() = (totalXp / 120) + 1
    val xpDalamLevel: Int get() = totalXp % 120
}

/**
 * Jenis model AI luring yang digunakan untuk inferensi.
 */
enum class TipeModelAi {
    STATIS_ALFABET,
    DINAMIS_KATA
}

/**
 * Hasil prediksi dari pipeline Computer Vision dan LiteRT.
 */
data class HasilPrediksiAi(
    val labelMentah: String,
    val labelTampil: String,
    val confidence: Float,
    val yakin: Boolean,
    val tipeModel: TipeModelAi,
    val latensiMs: Long,
    val jumlahFrameBuffer: Int,
    val kandidatAlternatif: List<Pair<String, Float>> = emptyList()
)

/**
 * Status pelacakan kamera dan panduan aksesibilitas posisi tangan secara langsung.
 */
data class StatusPelacakanKamera(
    val tanganKiriTerdeteksi: Boolean = false,
    val tanganKananTerdeteksi: Boolean = false,
    val poseTubuhTerdeteksi: Boolean = false,
    val wajahTerdeteksi: Boolean = false,
    val cahayaCukup: Boolean = true,
    val tanganDiDalamBingkai: Boolean = true,
    val rataLuminansi: Float = 128f,
    val pesanPanduan: String = "Posisikan kedua tangan dan tubuh bagian atas di tengah bingkai.",
    val titikTanganKiri: List<Pair<Float, Float>> = emptyList(),
    val titikTanganKanan: List<Pair<Float, Float>> = emptyList(),
    val titikPoseAtas: List<Pair<Float, Float>> = emptyList(),
    val daftarKoneksiTangan: List<Pair<Int, Int>> = emptyList(),
    val lebarFrame: Int = 480,
    val tinggiFrame: Int = 640,
    val pelacakAktif: String = "Menyiapkan",
    val galatPelacak: String? = null
)

/**
 * Satu soal pada kuis pembelajaran bahasa isyarat.
 */
data class SoalKuis(
    val id: String,
    val jenis: JenisSoalKuis,
    val tingkat: TingkatBelajar,
    val pertanyaan: String,
    val petunjukVisual: String,
    val kodeGesturTarget: String,
    val pilihanJawaban: List<String>,
    val indeksJawabanBenar: Int,
    val penjelasan: String
)

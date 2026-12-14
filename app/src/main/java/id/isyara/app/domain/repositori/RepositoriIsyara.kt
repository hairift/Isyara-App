package id.isyara.app.domain.repositori

import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.EntriKamus
import id.isyara.app.domain.model.HasilKuis
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.ModeButaWarna
import id.isyara.app.domain.model.ModeTema
import id.isyara.app.domain.model.PaketLuring
import id.isyara.app.domain.model.PencapaianBelajar
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.model.RekamanVideoStudio
import id.isyara.app.domain.model.RiwayatTerjemahan
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak repositori kurikulum pembelajaran, kuis, dan pencapaian pengguna.
 */
interface RepositoriPembelajaran {
    fun amatiSemuaMateri(): Flow<List<MateriBelajar>>
    fun amatiMateriById(idMateri: String): Flow<MateriBelajar?>
    suspend fun tandaiMateriSelesai(idMateri: String, selesai: Boolean)
    fun amatiRiwayatKuis(): Flow<List<HasilKuis>>
    suspend fun simpanHasilKuis(hasil: HasilKuis)
    fun amatiSemuaPencapaian(): Flow<List<PencapaianBelajar>>
    suspend fun perbaruiProgresPencapaian(idPencapaian: String, nilaiBaru: Int)
}

/**
 * Kontrak repositori kamus luring dan riwayat pencarian kata.
 */
interface RepositoriKamus {
    fun amatiEntriKamus(kueri: String): Flow<List<EntriKamus>>
    fun amatiFavorit(): Flow<List<EntriKamus>>
    fun amatiRiwayatPencarian(): Flow<List<String>>
    suspend fun ubahStatusFavorit(idEntri: String, favorit: Boolean)
    suspend fun catatPencarian(kueri: String)
    suspend fun bersihkanRiwayatPencarian()
}

/**
 * Kontrak repositori preferensi pengguna, aksesibilitas, dan XP di DataStore.
 */
interface RepositoriPreferensi {
    fun amatiPreferensi(): Flow<PreferensiPengguna>
    suspend fun simpanOnboardingSelesai(bahasa: BahasaIsyarat, nama: String)
    suspend fun aturModeTema(mode: ModeTema)
    suspend fun aturModeButaWarna(mode: ModeButaWarna)
    suspend fun aturSkalaTeks(skala: Float)
    suspend fun aturKurangiAnimasi(aktif: Boolean)
    suspend fun aturUmpanBalikGetar(aktif: Boolean)
    suspend fun aturSimpanRiwayatOtomatis(aktif: Boolean)
    suspend fun aturOverlayLandmark(tampil: Boolean)
    suspend fun aturBahasaAktif(bahasa: BahasaIsyarat)
    suspend fun tambahXpDanStreak(tambahanXp: Int)
    suspend fun resetSemuaPreferensi()
}

/**
 * Kontrak repositori riwayat terjemahan, berkas Video Studio, dan paket luring.
 */
interface RepositoriMediaDanTerjemahan {
    fun amatiRiwayatTerjemahan(): Flow<List<RiwayatTerjemahan>>
    suspend fun simpanRiwayatTerjemahan(riwayat: RiwayatTerjemahan)
    suspend fun hapusSemuaRiwayatTerjemahan()

    fun amatiDaftarVideo(): Flow<List<RekamanVideoStudio>>
    suspend fun simpanVideoRekaman(rekaman: RekamanVideoStudio): Long
    suspend fun hapusVideoRekaman(idVideo: Long)

    fun amatiPaketLuring(): Flow<List<PaketLuring>>
    suspend fun perbaruiStatusPaket(idPaket: String, terpasang: Boolean)
    suspend fun hapusSemuaDataPengguna()
}

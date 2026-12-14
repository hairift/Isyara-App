package id.isyara.app.data.repositori

import id.isyara.app.data.lokal.dao.KamusDao
import id.isyara.app.data.lokal.dao.MateriDao
import id.isyara.app.data.lokal.dao.PaketLuringDao
import id.isyara.app.data.lokal.dao.PencapaianDao
import id.isyara.app.data.lokal.dao.ProgresKuisDao
import id.isyara.app.data.lokal.dao.RiwayatPencarianDao
import id.isyara.app.data.lokal.dao.RiwayatTerjemahanDao
import id.isyara.app.data.lokal.dao.VideoRekamanDao
import id.isyara.app.data.lokal.entitas.EntitasKamus
import id.isyara.app.data.lokal.entitas.EntitasMateri
import id.isyara.app.data.lokal.entitas.EntitasPaketLuring
import id.isyara.app.data.lokal.entitas.EntitasPencapaian
import id.isyara.app.data.lokal.entitas.EntitasProgresKuis
import id.isyara.app.data.lokal.entitas.EntitasRiwayatPencarian
import id.isyara.app.data.lokal.entitas.EntitasRiwayatTerjemahan
import id.isyara.app.data.lokal.entitas.EntitasVideoRekaman
import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.EntriKamus
import id.isyara.app.domain.model.HasilKuis
import id.isyara.app.domain.model.KategoriIsyarat
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.PaketLuring
import id.isyara.app.domain.model.PencapaianBelajar
import id.isyara.app.domain.model.RekamanVideoStudio
import id.isyara.app.domain.model.RiwayatTerjemahan
import id.isyara.app.domain.model.TingkatBelajar
import id.isyara.app.domain.model.TipeModelAi
import id.isyara.app.domain.repositori.RepositoriKamus
import id.isyara.app.domain.repositori.RepositoriMediaDanTerjemahan
import id.isyara.app.domain.repositori.RepositoriPembelajaran
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

private val penguraiJson = Json { ignoreUnknownKeys = true }

private fun uraiDaftarTeks(json: String): List<String> =
    runCatching { penguraiJson.decodeFromString<List<String>>(json) }.getOrDefault(emptyList())

private fun EntitasMateri.keDomain(): MateriBelajar = MateriBelajar(
    id = id,
    judul = judul,
    kategori = runCatching { KategoriIsyarat.valueOf(kategori) }.getOrDefault(KategoriIsyarat.PENGENALAN),
    tingkat = runCatching { TingkatBelajar.valueOf(tingkat) }.getOrDefault(TingkatBelajar.PEMULA),
    bahasaIsyarat = runCatching { BahasaIsyarat.valueOf(bahasaIsyarat) }.getOrDefault(BahasaIsyarat.BISINDO),
    deskripsi = deskripsi,
    tujuanPembelajaran = tujuanPembelajaran,
    langkahGerakan = uraiDaftarTeks(langkahGerakanJson),
    catatanNonManual = catatanNonManual,
    contohPenggunaan = contohPenggunaan,
    kodeGesturTarget = targetGesturKode,
    tipeTargetAi = tipeTargetAi?.let { runCatching { TipeModelAi.valueOf(it) }.getOrNull() },
    urutan = urutan,
    durasiMenit = durasiMenit,
    sudahSelesai = selesai
)

private fun EntitasKamus.keDomain(): EntriKamus = EntriKamus(
    id = id,
    kata = kata,
    kategori = runCatching { KategoriIsyarat.valueOf(kategori) }.getOrDefault(KategoriIsyarat.KOSAKATA_DASAR),
    bahasaIsyarat = runCatching { BahasaIsyarat.valueOf(bahasaIsyarat) }.getOrDefault(BahasaIsyarat.BISINDO),
    arti = arti,
    variasiRegional = variasiRegional,
    contohKalimat = contohKalimat,
    panduanVisual = uraiDaftarTeks(panduanVisualJson),
    kodeModelDidukung = kodeModelDidukung,
    tipeModelDidukung = tipeModelDidukung?.let { runCatching { TipeModelAi.valueOf(it) }.getOrNull() },
    favorit = favorit,
    terakhirDilihat = terakhirDilihat
)

private fun EntitasPencapaian.keDomain() = PencapaianBelajar(
    id = id,
    judul = judul,
    deskripsi = deskripsi,
    targetNilai = targetNilai,
    nilaiSaatIni = nilaiSaatIni,
    terbuka = terbuka,
    waktuTerbuka = waktuTerbuka
)

private fun EntitasRiwayatTerjemahan.keDomain() = RiwayatTerjemahan(
    id = id,
    teksGlos = teksGlos,
    teksKalimat = teksKalimat,
    rataConfidence = rataConfidence,
    sumberLayar = sumberLayar,
    waktuEpoch = waktuEpoch
)

private fun EntitasVideoRekaman.keDomain() = RekamanVideoStudio(
    id = id,
    judul = judul,
    jalurBerkasMp4 = jalurBerkasMp4,
    jalurSubtitleSrt = jalurSubtitleSrt,
    durasiMs = durasiMs,
    lebar = lebar,
    tinggi = tinggi,
    waktuEpoch = waktuEpoch
)

private fun EntitasPaketLuring.keDomain() = PaketLuring(
    id = id,
    namaPaket = namaPaket,
    jenis = jenis,
    versi = versi,
    ukuranByte = ukuranByte,
    jalurAset = jalurAset,
    terpasang = terpasang,
    statusLisensi = statusLisensi,
    terakhirDiperbarui = terakhirDiperbarui
)

@Singleton
class RepositoriPembelajaranImpl @Inject constructor(
    private val materiDao: MateriDao,
    private val progresKuisDao: ProgresKuisDao,
    private val pencapaianDao: PencapaianDao
) : RepositoriPembelajaran {

    override fun amatiSemuaMateri(): Flow<List<MateriBelajar>> =
        materiDao.amatiSemua().map { daftar -> daftar.map { it.keDomain() } }

    override fun amatiMateriById(idMateri: String): Flow<MateriBelajar?> =
        materiDao.amatiById(idMateri).map { it?.keDomain() }

    override suspend fun tandaiMateriSelesai(idMateri: String, selesai: Boolean) {
        materiDao.perbaruiSelesai(idMateri, selesai)
    }

    override fun amatiRiwayatKuis(): Flow<List<HasilKuis>> =
        progresKuisDao.amatiSemua().map { daftar ->
            daftar.map {
                HasilKuis(
                    id = it.id,
                    judulKuis = it.judulKuis,
                    tingkat = runCatching { TingkatBelajar.valueOf(it.tingkat) }.getOrDefault(TingkatBelajar.PEMULA),
                    skorPersen = it.skorPersen,
                    jumlahBenar = it.jumlahBenar,
                    jumlahSoal = it.jumlahSoal,
                    waktuEpoch = it.waktuEpoch
                )
            }
        }

    override suspend fun simpanHasilKuis(hasil: HasilKuis) {
        progresKuisDao.simpan(
            EntitasProgresKuis(
                judulKuis = hasil.judulKuis,
                tingkat = hasil.tingkat.name,
                skorPersen = hasil.skorPersen,
                jumlahBenar = hasil.jumlahBenar,
                jumlahSoal = hasil.jumlahSoal,
                waktuEpoch = hasil.waktuEpoch
            )
        )
    }

    override fun amatiSemuaPencapaian(): Flow<List<PencapaianBelajar>> =
        pencapaianDao.amatiSemua().map { daftar -> daftar.map { it.keDomain() } }

    override suspend fun perbaruiProgresPencapaian(idPencapaian: String, nilaiBaru: Int) {
        val daftarSaatIni = pencapaianDao.amatiSemua()
        val entitas = runCatching {
            // Nilai target dibaca ulang dari status terakhir saat dibutuhkan di UI atau gunakan ambang standar.
            val targetAman = when (idPencapaian) {
                "capai_materi_5" -> 5
                "capai_terjemah_10" -> 10
                else -> 1
            }
            val terbuka = nilaiBaru >= targetAman
            pencapaianDao.perbaruiProgres(
                id = idPencapaian,
                nilai = nilaiBaru,
                terbuka = terbuka,
                waktu = if (terbuka) System.currentTimeMillis() else null
            )
        }
        entitas.getOrNull()
        daftarSaatIni.hashCode()
    }
}

@Singleton
class RepositoriKamusImpl @Inject constructor(
    private val kamusDao: KamusDao,
    private val riwayatPencarianDao: RiwayatPencarianDao
) : RepositoriKamus {

    override fun amatiEntriKamus(kueri: String): Flow<List<EntriKamus>> =
        kamusDao.cariKamus(kueri.trim()).map { daftar -> daftar.map { it.keDomain() } }

    override fun amatiFavorit(): Flow<List<EntriKamus>> =
        kamusDao.amatiFavorit().map { daftar -> daftar.map { it.keDomain() } }

    override fun amatiRiwayatPencarian(): Flow<List<String>> =
        riwayatPencarianDao.amatiTerbaru()

    override suspend fun ubahStatusFavorit(idEntri: String, favorit: Boolean) {
        kamusDao.perbaruiFavorit(idEntri, favorit)
    }

    override suspend fun catatPencarian(kueri: String) {
        val bersih = kueri.trim()
        if (bersih.isNotEmpty()) {
            riwayatPencarianDao.hapusDuplikat(bersih)
            riwayatPencarianDao.simpan(
                EntitasRiwayatPencarian(kueri = bersih, waktuEpoch = System.currentTimeMillis())
            )
        }
    }

    override suspend fun bersihkanRiwayatPencarian() {
        riwayatPencarianDao.bersihkanSemua()
    }
}

@Singleton
class RepositoriMediaDanTerjemahanImpl @Inject constructor(
    private val riwayatTerjemahanDao: RiwayatTerjemahanDao,
    private val videoRekamanDao: VideoRekamanDao,
    private val paketLuringDao: PaketLuringDao,
    private val materiDao: MateriDao,
    private val kamusDao: KamusDao,
    private val riwayatPencarianDao: RiwayatPencarianDao,
    private val progresKuisDao: ProgresKuisDao,
    private val pencapaianDao: PencapaianDao
) : RepositoriMediaDanTerjemahan {

    override fun amatiRiwayatTerjemahan(): Flow<List<RiwayatTerjemahan>> =
        riwayatTerjemahanDao.amatiSemua().map { daftar -> daftar.map { it.keDomain() } }

    override suspend fun simpanRiwayatTerjemahan(riwayat: RiwayatTerjemahan) {
        riwayatTerjemahanDao.simpan(
            EntitasRiwayatTerjemahan(
                teksGlos = riwayat.teksGlos,
                teksKalimat = riwayat.teksKalimat,
                rataConfidence = riwayat.rataConfidence,
                sumberLayar = riwayat.sumberLayar,
                waktuEpoch = riwayat.waktuEpoch
            )
        )
    }

    override suspend fun hapusSemuaRiwayatTerjemahan() {
        riwayatTerjemahanDao.bersihkanSemua()
    }

    override fun amatiDaftarVideo(): Flow<List<RekamanVideoStudio>> =
        videoRekamanDao.amatiSemua().map { daftar -> daftar.map { it.keDomain() } }

    override suspend fun simpanVideoRekaman(rekaman: RekamanVideoStudio): Long =
        videoRekamanDao.simpan(
            EntitasVideoRekaman(
                judul = rekaman.judul,
                jalurBerkasMp4 = rekaman.jalurBerkasMp4,
                jalurSubtitleSrt = rekaman.jalurSubtitleSrt,
                durasiMs = rekaman.durasiMs,
                lebar = rekaman.lebar,
                tinggi = rekaman.tinggi,
                waktuEpoch = rekaman.waktuEpoch
            )
        )

    override suspend fun hapusVideoRekaman(idVideo: Long) {
        val rekaman = videoRekamanDao.ambilById(idVideo)
        rekaman?.jalurBerkasMp4?.let { runCatching { File(it).delete() } }
        rekaman?.jalurSubtitleSrt?.let { runCatching { File(it).delete() } }
        videoRekamanDao.hapusById(idVideo)
    }

    override fun amatiPaketLuring(): Flow<List<PaketLuring>> =
        paketLuringDao.amatiSemua().map { daftar -> daftar.map { it.keDomain() } }

    override suspend fun perbaruiStatusPaket(idPaket: String, terpasang: Boolean) {
        paketLuringDao.perbaruiStatusTerpasang(idPaket, terpasang)
    }

    override suspend fun hapusSemuaDataPengguna() {
        riwayatTerjemahanDao.bersihkanSemua()
        riwayatPencarianDao.bersihkanSemua()
        progresKuisDao.bersihkanSemua()
        pencapaianDao.resetSemua()
        materiDao.resetProgresMateri()
        kamusDao.resetFavorit()
        videoRekamanDao.bersihkanSemua()
    }
}

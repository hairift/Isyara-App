package id.isyara.app.data.lokal.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import id.isyara.app.data.lokal.entitas.EntitasKamus
import id.isyara.app.data.lokal.entitas.EntitasMateri
import id.isyara.app.data.lokal.entitas.EntitasPaketLuring
import id.isyara.app.data.lokal.entitas.EntitasPencapaian
import id.isyara.app.data.lokal.entitas.EntitasProgresKuis
import id.isyara.app.data.lokal.entitas.EntitasRiwayatPencarian
import id.isyara.app.data.lokal.entitas.EntitasRiwayatTerjemahan
import id.isyara.app.data.lokal.entitas.EntitasVideoRekaman
import kotlinx.coroutines.flow.Flow

@Dao
interface MateriDao {
    @Query("SELECT * FROM entitas_materi ORDER BY urutan ASC")
    fun amatiSemua(): Flow<List<EntitasMateri>>

    @Query("SELECT * FROM entitas_materi WHERE id = :idMateri")
    fun amatiById(idMateri: String): Flow<EntitasMateri?>

    @Query("SELECT COUNT(*) FROM entitas_materi")
    suspend fun hitungTotal(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun simpanSemua(daftar: List<EntitasMateri>)

    @Query("UPDATE entitas_materi SET selesai = :selesai WHERE id = :idMateri")
    suspend fun perbaruiSelesai(idMateri: String, selesai: Boolean)

    @Query("UPDATE entitas_materi SET selesai = 0")
    suspend fun resetProgresMateri()
}

@Dao
interface KamusDao {
    @Query(
        "SELECT * FROM entitas_kamus WHERE (:kueri = '' OR kata LIKE '%' || :kueri || '%' OR arti LIKE '%' || :kueri || '%' OR kategori LIKE '%' || :kueri || '%') ORDER BY favorit DESC, kata ASC"
    )
    fun cariKamus(kueri: String): Flow<List<EntitasKamus>>

    @Query("SELECT * FROM entitas_kamus WHERE favorit = 1 ORDER BY kata ASC")
    fun amatiFavorit(): Flow<List<EntitasKamus>>

    @Query("SELECT COUNT(*) FROM entitas_kamus")
    suspend fun hitungTotal(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun simpanSemua(daftar: List<EntitasKamus>)

    @Query("UPDATE entitas_kamus SET favorit = :favorit WHERE id = :idEntri")
    suspend fun perbaruiFavorit(idEntri: String, favorit: Boolean)

    @Query("UPDATE entitas_kamus SET favorit = 0")
    suspend fun resetFavorit()
}

@Dao
interface RiwayatPencarianDao {
    @Query("SELECT kueri FROM entitas_riwayat_pencarian ORDER BY waktu_epoch DESC LIMIT 12")
    fun amatiTerbaru(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpan(entri: EntitasRiwayatPencarian)

    @Query("DELETE FROM entitas_riwayat_pencarian WHERE kueri = :kueri")
    suspend fun hapusDuplikat(kueri: String)

    @Query("DELETE FROM entitas_riwayat_pencarian")
    suspend fun bersihkanSemua()
}

@Dao
interface ProgresKuisDao {
    @Query("SELECT * FROM entitas_progres_kuis ORDER BY waktu_epoch DESC")
    fun amatiSemua(): Flow<List<EntitasProgresKuis>>

    @Insert
    suspend fun simpan(hasil: EntitasProgresKuis)

    @Query("DELETE FROM entitas_progres_kuis")
    suspend fun bersihkanSemua()
}

@Dao
interface PencapaianDao {
    @Query("SELECT * FROM entitas_pencapaian")
    fun amatiSemua(): Flow<List<EntitasPencapaian>>

    @Query("SELECT COUNT(*) FROM entitas_pencapaian")
    suspend fun hitungTotal(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun simpanSemua(daftar: List<EntitasPencapaian>)

    @Query("UPDATE entitas_pencapaian SET nilai_saat_ini = :nilai, terbuka = :terbuka, waktu_terbuka = :waktu WHERE id = :id")
    suspend fun perbaruiProgres(id: String, nilai: Int, terbuka: Boolean, waktu: Long?)

    @Query("UPDATE entitas_pencapaian SET nilai_saat_ini = 0, terbuka = 0, waktu_terbuka = NULL")
    suspend fun resetSemua()
}

@Dao
interface RiwayatTerjemahanDao {
    @Query("SELECT * FROM entitas_riwayat_terjemahan ORDER BY waktu_epoch DESC LIMIT 100")
    fun amatiSemua(): Flow<List<EntitasRiwayatTerjemahan>>

    @Insert
    suspend fun simpan(riwayat: EntitasRiwayatTerjemahan)

    @Query("DELETE FROM entitas_riwayat_terjemahan")
    suspend fun bersihkanSemua()
}

@Dao
interface VideoRekamanDao {
    @Query("SELECT * FROM entitas_video_rekaman ORDER BY waktu_epoch DESC")
    fun amatiSemua(): Flow<List<EntitasVideoRekaman>>

    @Insert
    suspend fun simpan(rekaman: EntitasVideoRekaman): Long

    @Query("SELECT * FROM entitas_video_rekaman WHERE id = :idVideo")
    suspend fun ambilById(idVideo: Long): EntitasVideoRekaman?

    @Query("DELETE FROM entitas_video_rekaman WHERE id = :idVideo")
    suspend fun hapusById(idVideo: Long)

    @Query("DELETE FROM entitas_video_rekaman")
    suspend fun bersihkanSemua()
}

@Dao
interface PaketLuringDao {
    @Query("SELECT * FROM entitas_paket_luring")
    fun amatiSemua(): Flow<List<EntitasPaketLuring>>

    @Query("SELECT COUNT(*) FROM entitas_paket_luring")
    suspend fun hitungTotal(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun simpanSemua(daftar: List<EntitasPaketLuring>)

    @Query("UPDATE entitas_paket_luring SET terpasang = :terpasang WHERE id = :idPaket")
    suspend fun perbaruiStatusTerpasang(idPaket: String, terpasang: Boolean)
}

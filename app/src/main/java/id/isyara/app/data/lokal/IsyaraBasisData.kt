package id.isyara.app.data.lokal

import androidx.room.Database
import androidx.room.RoomDatabase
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

/**
 * Basis data SQLite luring utama ISYARA menggunakan Room.
 */
@Database(
    entities = [
        EntitasMateri::class,
        EntitasKamus::class,
        EntitasRiwayatPencarian::class,
        EntitasProgresKuis::class,
        EntitasPencapaian::class,
        EntitasRiwayatTerjemahan::class,
        EntitasVideoRekaman::class,
        EntitasPaketLuring::class
    ],
    version = 1,
    exportSchema = true
)
abstract class IsyaraBasisData : RoomDatabase() {
    abstract fun materiDao(): MateriDao
    abstract fun kamusDao(): KamusDao
    abstract fun riwayatPencarianDao(): RiwayatPencarianDao
    abstract fun progresKuisDao(): ProgresKuisDao
    abstract fun pencapaianDao(): PencapaianDao
    abstract fun riwayatTerjemahanDao(): RiwayatTerjemahanDao
    abstract fun videoRekamanDao(): VideoRekamanDao
    abstract fun paketLuringDao(): PaketLuringDao
}

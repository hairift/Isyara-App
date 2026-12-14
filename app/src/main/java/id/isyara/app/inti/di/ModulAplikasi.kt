package id.isyara.app.inti.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import id.isyara.app.data.lokal.IsyaraBasisData
import id.isyara.app.data.lokal.PengisiDataAwal
import id.isyara.app.data.lokal.PenyimpanPreferensi
import id.isyara.app.data.lokal.dao.KamusDao
import id.isyara.app.data.lokal.dao.MateriDao
import id.isyara.app.data.lokal.dao.PaketLuringDao
import id.isyara.app.data.lokal.dao.PencapaianDao
import id.isyara.app.data.lokal.dao.ProgresKuisDao
import id.isyara.app.data.lokal.dao.RiwayatPencarianDao
import id.isyara.app.data.lokal.dao.RiwayatTerjemahanDao
import id.isyara.app.data.lokal.dao.VideoRekamanDao
import id.isyara.app.data.repositori.RepositoriKamusImpl
import id.isyara.app.data.repositori.RepositoriMediaDanTerjemahanImpl
import id.isyara.app.data.repositori.RepositoriPembelajaranImpl
import id.isyara.app.domain.repositori.RepositoriKamus
import id.isyara.app.domain.repositori.RepositoriMediaDanTerjemahan
import id.isyara.app.domain.repositori.RepositoriPembelajaran
import id.isyara.app.domain.repositori.RepositoriPreferensi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ModulBasisData {

    @Provides
    @Singleton
    fun sediakanBasisData(
        @ApplicationContext konteks: Context,
        penyediaDb: Provider<IsyaraBasisData>
    ): IsyaraBasisData {
        val sudahDiisiSesiIni = AtomicBoolean(false)
        return Room.databaseBuilder(
            konteks,
            IsyaraBasisData::class.java,
            "isyara_luring.db"
        ).addCallback(object : RoomDatabase.Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                if (sudahDiisiSesiIni.compareAndSet(false, true)) {
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        PengisiDataAwal.isiJikaKosong(penyediaDb.get())
                    }
                }
            }
        }).build()
    }

    @Provides fun sediakanMateriDao(db: IsyaraBasisData): MateriDao = db.materiDao()
    @Provides fun sediakanKamusDao(db: IsyaraBasisData): KamusDao = db.kamusDao()
    @Provides fun sediakanRiwayatPencarianDao(db: IsyaraBasisData): RiwayatPencarianDao = db.riwayatPencarianDao()
    @Provides fun sediakanProgresKuisDao(db: IsyaraBasisData): ProgresKuisDao = db.progresKuisDao()
    @Provides fun sediakanPencapaianDao(db: IsyaraBasisData): PencapaianDao = db.pencapaianDao()
    @Provides fun sediakanRiwayatTerjemahanDao(db: IsyaraBasisData): RiwayatTerjemahanDao = db.riwayatTerjemahanDao()
    @Provides fun sediakanVideoRekamanDao(db: IsyaraBasisData): VideoRekamanDao = db.videoRekamanDao()
    @Provides fun sediakanPaketLuringDao(db: IsyaraBasisData): PaketLuringDao = db.paketLuringDao()

    @Provides
    @Singleton
    fun sediakanKonteksAplikasi(@ApplicationContext konteks: Context): Context = konteks
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ModulRepositori {

    @Binds
    @Singleton
    abstract fun ikatRepositoriPembelajaran(impl: RepositoriPembelajaranImpl): RepositoriPembelajaran

    @Binds
    @Singleton
    abstract fun ikatRepositoriKamus(impl: RepositoriKamusImpl): RepositoriKamus

    @Binds
    @Singleton
    abstract fun ikatRepositoriPreferensi(impl: PenyimpanPreferensi): RepositoriPreferensi

    @Binds
    @Singleton
    abstract fun ikatRepositoriMedia(impl: RepositoriMediaDanTerjemahanImpl): RepositoriMediaDanTerjemahan
}

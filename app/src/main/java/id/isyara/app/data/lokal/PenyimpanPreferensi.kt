package id.isyara.app.data.lokal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.ModeButaWarna
import id.isyara.app.domain.model.ModeTema
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.repositori.RepositoriPreferensi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStoreIsyara: DataStore<Preferences> by preferencesDataStore(name = "preferensi_isyara")

/**
 * Implementasi DataStore lokal untuk pengaturan aksesibilitas, bahasa, privasi, dan progres pengguna.
 */
@Singleton
class PenyimpanPreferensi @Inject constructor(
    private val konteks: Context
) : RepositoriPreferensi {

    private object Kunci {
        val SUDAH_ONBOARDING = booleanPreferencesKey("sudah_onboarding")
        val BAHASA_AKTIF = stringPreferencesKey("bahasa_aktif")
        val MODE_TEMA = stringPreferencesKey("mode_tema")
        val MODE_BUTA_WARNA = stringPreferencesKey("mode_buta_warna")
        val SKALA_TEKS = floatPreferencesKey("skala_teks")
        val KURANGI_ANIMASI = booleanPreferencesKey("kurangi_animasi")
        val UMPAN_BALIK_GETAR = booleanPreferencesKey("umpan_balik_getar")
        val SIMPAN_RIWAYAT_OTOMATIS = booleanPreferencesKey("simpan_riwayat_otomatis")
        val TAMPILKAN_OVERLAY = booleanPreferencesKey("tampilkan_overlay_landmark")
        val GUNAKAN_AKSELERASI = booleanPreferencesKey("gunakan_akselerasi")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val STREAK_HARI = intPreferencesKey("streak_hari")
        val TANGGAL_TERAKHIR = stringPreferencesKey("tanggal_latihan_terakhir")
        val TARGET_HARIAN = intPreferencesKey("target_harian_menit")
        val NAMA_PENGGUNA = stringPreferencesKey("nama_pengguna")
    }

    override fun amatiPreferensi(): Flow<PreferensiPengguna> = konteks.dataStoreIsyara.data.map { pref ->
        PreferensiPengguna(
            sudahOnboarding = pref[Kunci.SUDAH_ONBOARDING] ?: false,
            bahasaAktif = pref[Kunci.BAHASA_AKTIF]?.let { runCatching { BahasaIsyarat.valueOf(it) }.getOrNull() }
                ?: BahasaIsyarat.BISINDO,
            modeTema = pref[Kunci.MODE_TEMA]?.let { runCatching { ModeTema.valueOf(it) }.getOrNull() }
                ?: ModeTema.SISTEM,
            modeButaWarna = pref[Kunci.MODE_BUTA_WARNA]?.let { runCatching { ModeButaWarna.valueOf(it) }.getOrNull() }
                ?: ModeButaWarna.NORMAL,
            skalaTeks = (pref[Kunci.SKALA_TEKS] ?: 1.0f).coerceIn(0.9f, 1.5f),
            kurangiAnimasi = pref[Kunci.KURANGI_ANIMASI] ?: false,
            umpanBalikGetar = pref[Kunci.UMPAN_BALIK_GETAR] ?: true,
            simpanRiwayatOtomatis = pref[Kunci.SIMPAN_RIWAYAT_OTOMATIS] ?: true,
            tampilkanOverlayLandmark = pref[Kunci.TAMPILKAN_OVERLAY] ?: true,
            gunakanAkselerasiNpuGpu = pref[Kunci.GUNAKAN_AKSELERASI] ?: false,
            totalXp = pref[Kunci.TOTAL_XP] ?: 0,
            streakHari = pref[Kunci.STREAK_HARI] ?: 0,
            targetHarianMenit = pref[Kunci.TARGET_HARIAN] ?: 15,
            namaPengguna = pref[Kunci.NAMA_PENGGUNA] ?: "Pembelajar ISYARA"
        )
    }

    override suspend fun simpanOnboardingSelesai(bahasa: BahasaIsyarat, nama: String) {
        konteks.dataStoreIsyara.edit { pref ->
            pref[Kunci.SUDAH_ONBOARDING] = true
            pref[Kunci.BAHASA_AKTIF] = bahasa.name
            if (nama.isNotBlank()) {
                pref[Kunci.NAMA_PENGGUNA] = nama.trim()
            }
        }
    }

    override suspend fun aturModeTema(mode: ModeTema) {
        konteks.dataStoreIsyara.edit { it[Kunci.MODE_TEMA] = mode.name }
    }

    override suspend fun aturModeButaWarna(mode: ModeButaWarna) {
        konteks.dataStoreIsyara.edit { it[Kunci.MODE_BUTA_WARNA] = mode.name }
    }

    override suspend fun aturSkalaTeks(skala: Float) {
        konteks.dataStoreIsyara.edit { it[Kunci.SKALA_TEKS] = skala.coerceIn(0.9f, 1.5f) }
    }

    override suspend fun aturKurangiAnimasi(aktif: Boolean) {
        konteks.dataStoreIsyara.edit { it[Kunci.KURANGI_ANIMASI] = aktif }
    }

    override suspend fun aturUmpanBalikGetar(aktif: Boolean) {
        konteks.dataStoreIsyara.edit { it[Kunci.UMPAN_BALIK_GETAR] = aktif }
    }

    override suspend fun aturSimpanRiwayatOtomatis(aktif: Boolean) {
        konteks.dataStoreIsyara.edit { it[Kunci.SIMPAN_RIWAYAT_OTOMATIS] = aktif }
    }

    override suspend fun aturOverlayLandmark(tampil: Boolean) {
        konteks.dataStoreIsyara.edit { it[Kunci.TAMPILKAN_OVERLAY] = tampil }
    }

    override suspend fun aturBahasaAktif(bahasa: BahasaIsyarat) {
        konteks.dataStoreIsyara.edit { it[Kunci.BAHASA_AKTIF] = bahasa.name }
    }

    override suspend fun tambahXpDanStreak(tambahanXp: Int) {
        konteks.dataStoreIsyara.edit { pref ->
            val xpBaru = (pref[Kunci.TOTAL_XP] ?: 0) + tambahanXp.coerceAtLeast(0)
            pref[Kunci.TOTAL_XP] = xpBaru

            val hariIni = LocalDate.now().toString()
            val tanggalLalu = pref[Kunci.TANGGAL_TERAKHIR]
            val streakSekarang = pref[Kunci.STREAK_HARI] ?: 0
            if (tanggalLalu == null) {
                pref[Kunci.STREAK_HARI] = 1
            } else if (tanggalLalu != hariIni) {
                val kemaren = LocalDate.now().minusDays(1).toString()
                pref[Kunci.STREAK_HARI] = if (tanggalLalu == kemaren) streakSekarang + 1 else 1
            }
            pref[Kunci.TANGGAL_TERAKHIR] = hariIni
        }
    }

    override suspend fun resetSemuaPreferensi() {
        konteks.dataStoreIsyara.edit { pref ->
            val sudahOnboarding = pref[Kunci.SUDAH_ONBOARDING] ?: true
            pref.clear()
            pref[Kunci.SUDAH_ONBOARDING] = sudahOnboarding
        }
    }
}

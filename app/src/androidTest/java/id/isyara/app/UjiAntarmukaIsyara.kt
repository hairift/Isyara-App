package id.isyara.app

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.EntriKamus
import id.isyara.app.domain.model.KategoriIsyarat
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.model.TingkatBelajar
import id.isyara.app.domain.model.TipeModelAi
import id.isyara.app.fitur.beranda.LayarBeranda
import id.isyara.app.fitur.kamus.LayarKamus
import id.isyara.app.fitur.onboarding.LayarOnboarding
import id.isyara.app.fitur.pengaturan.LayarAksesibilitas
import id.isyara.app.inti.ai.MesinInferensiLiteRt
import id.isyara.app.inti.desain.TemaIsyara
import id.isyara.app.inti.visi.EkstraktorLandmarkMediaPipe
import id.isyara.app.inti.visi.RepositoriAnimasiIsyarat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Pengujian UI Jetpack Compose untuk memastikan seluruh komponen utama, navigasi klik, dan aksesibilitas tampil baik.
 */
class UjiAntarmukaIsyara {

    @get:Rule
    val aturanCompose = createComposeRule()

    @Test
    fun ujiAlurOnboardingTigaLangkah() {
        var selesai = false
        aturanCompose.setContent {
            TemaIsyara {
                LayarOnboarding(
                    preferensiSaatIni = PreferensiPengguna(),
                    onUbahModeTema = {},
                    onUbahModeButaWarna = {},
                    onUbahSkalaTeks = {},
                    onUbahGetar = {},
                    onSelesaiOnboarding = { _, _ -> selesai = true }
                )
            }
        }
        aturanCompose.onNodeWithText("Langkah 1 dari 3").assertIsDisplayed()
        aturanCompose.onNodeWithText("Lanjutkan").performClick()
        aturanCompose.onNodeWithText("Langkah 2 dari 3").assertIsDisplayed()
        aturanCompose.onNodeWithText("Lanjutkan").performClick()
        aturanCompose.onNodeWithText("Langkah 3 dari 3").assertIsDisplayed()
        aturanCompose.onNodeWithText("Masuk ke ISYARA").performClick()
        assertTrue(selesai)
    }

    @Test
    fun ujiBerandaMenampilkanFokusDanAksi() {
        var bukaLive = false
        val materiContoh = MateriBelajar(
            id = "m1", judul = "Salam Dasar", kategori = KategoriIsyarat.SALAM,
            tingkat = TingkatBelajar.PEMULA, bahasaIsyarat = BahasaIsyarat.BISINDO,
            deskripsi = "Belajar salam", tujuanPembelajaran = "Memahami salam",
            langkahGerakan = listOf("Langkah 1"), catatanNonManual = "Senyum",
            contohPenggunaan = "Terima kasih", kodeGesturTarget = "TERIMA_KASIH",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA, urutan = 1, durasiMenit = 5, sudahSelesai = false
        )
        aturanCompose.setContent {
            TemaIsyara {
                LayarBeranda(
                    preferensi = PreferensiPengguna(namaPengguna = "Arif", totalXp = 50),
                    daftarMateri = listOf(materiContoh),
                    riwayatTerjemahan = emptyList(),
                    onBukaDetailMateri = {},
                    onBukaIsyaraLive = { bukaLive = true },
                    onBukaVideoStudio = {},
                    onBukaLatihanAi = {},
                    onBukaKuisPemula = {},
                    onBukaAksesibilitas = {},
                    onBukaRiwayat = {},
                    onBukaPengelolaLuring = {},
                    onBukaProgres = {}
                )
            }
        }
        aturanCompose.onNodeWithText("Halo, Arif").assertIsDisplayed()
        aturanCompose.onNodeWithText("Salam Dasar").assertIsDisplayed()
        aturanCompose.onNodeWithText("ISYARA LIVE").performClick()
        assertTrue(bukaLive)
    }

    @Test
    fun ujiKamusDanAksesibilitasMenampilkanKonten() {
        val entri = EntriKamus(
            id = "k1", kata = "BELAJAR", kategori = KategoriIsyarat.PENDIDIKAN,
            bahasaIsyarat = BahasaIsyarat.BISINDO, arti = "Menimba ilmu",
            variasiRegional = "Umum", contohKalimat = "SAYA + BELAJAR",
            panduanVisual = listOf("Angkat tangan"), kodeModelDidukung = "belajar",
            tipeModelDidukung = TipeModelAi.DINAMIS_KATA, favorit = false, terakhirDilihat = 0L
        )
        aturanCompose.setContent {
            TemaIsyara {
                LayarKamus(
                    kueri = "",
                    daftarEntri = listOf(entri),
                    riwayatPencarian = emptyList(),
                    onUbahKueri = {},
                    onSimpanPencarian = {},
                    onBersihkanRiwayat = {},
                    onUbahFavorit = { _, _ -> },
                    onLatihDiKamera = { _, _ -> }
                )
            }
        }
        aturanCompose.onNodeWithText("BELAJAR").assertIsDisplayed()
        aturanCompose.onNodeWithText("Tersedia Latihan AI Kamera").assertIsDisplayed()
    }

    @Test
    fun ujiLayarAksesibilitasMenampilkanModeButaWarna() {
        aturanCompose.setContent {
            TemaIsyara {
                LayarAksesibilitas(
                    preferensi = PreferensiPengguna(),
                    onKembali = {},
                    onUbahTema = {},
                    onUbahButaWarna = {},
                    onUbahSkalaTeks = {},
                    onUbahKurangiAnimasi = {},
                    onUbahGetar = {},
                    onUbahOverlayLandmark = {}
                )
            }
        }
        aturanCompose.onNodeWithText("Pratinjau Indikator Ramah Buta Warna").assertIsDisplayed()
        aturanCompose.onNodeWithText("Kontras Tinggi").assertIsDisplayed()
    }

    @Test
    fun ujiInisialisasiMediaPipeDanLiteRtSertaAnimasiLuring() {
        val konteks = ApplicationProvider.getApplicationContext<Context>()
        val animasi = RepositoriAnimasiIsyarat.muatSemua(konteks)
        assertEquals(36, animasi.size)

        val mesin = MesinInferensiLiteRt(konteks)
        mesin.pastikanSiap()
        assertTrue("Model statis LiteRT harus terload", mesin.modelStatisTersedia())
        assertTrue("Model dinamis LiteRT harus terload", mesin.modelDinamisTersedia())

        val ekstraktor = EkstraktorLandmarkMediaPipe(konteks)
        val tanganSiap = ekstraktor.inisialisasiPelacakTangan()
        assertTrue("MediaPipe HandLandmarker gagal: ${ekstraktor.pesanGalatTangan}", tanganSiap)

        val bitmapUji = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
        val hasilTangan = ekstraktor.ekstrakTanganDariBitmap(bitmapUji, 128f)
        assertEquals(null, hasilTangan.statusPelacakan.galatPelacak)

        ekstraktor.tutup()
        mesin.tutup()
    }
}

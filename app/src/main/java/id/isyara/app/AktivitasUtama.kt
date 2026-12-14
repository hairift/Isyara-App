package id.isyara.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import id.isyara.app.domain.model.TingkatBelajar
import id.isyara.app.domain.model.TipeModelAi
import id.isyara.app.fitur.beranda.LayarBeranda
import id.isyara.app.fitur.kamera.LayarIsyaraLive
import id.isyara.app.fitur.kamera.LayarLatihanAi
import id.isyara.app.fitur.kamera.LayarVideoStudio
import id.isyara.app.fitur.kamera.ViewModelKameraAi
import id.isyara.app.fitur.kamus.LayarKamus
import id.isyara.app.fitur.navigasi.RuteNavigasi
import id.isyara.app.fitur.navigasi.ViewModelUtama
import id.isyara.app.fitur.onboarding.LayarOnboarding
import id.isyara.app.fitur.onboarding.LayarSplash
import id.isyara.app.fitur.pembelajaran.LayarAkademi
import id.isyara.app.fitur.pembelajaran.LayarDetailMateri
import id.isyara.app.fitur.pembelajaran.LayarKuis
import id.isyara.app.fitur.pembelajaran.ViewModelPembelajaran
import id.isyara.app.fitur.pengaturan.LayarAksesibilitas
import id.isyara.app.fitur.pengaturan.LayarPengaturan
import id.isyara.app.fitur.pengaturan.LayarPengelolaLuring
import id.isyara.app.fitur.progres.LayarProgres
import id.isyara.app.fitur.progres.LayarRiwayat
import id.isyara.app.inti.desain.TemaIsyara

private data class ItemNavigasiBawah(
    val rute: String,
    val label: String,
    val ikon: ImageVector
)

@AndroidEntryPoint
class AktivitasUtama : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModelUtama: ViewModelUtama = hiltViewModel()
            val preferensi by viewModelUtama.preferensi.collectAsStateWithLifecycle()

            TemaIsyara(
                modeTema = preferensi.modeTema,
                modeButaWarna = preferensi.modeButaWarna,
                skalaTeks = preferensi.skalaTeks
            ) {
                AplikasiNavigasiIsyara(viewModelUtama)
            }
        }
    }
}

@Composable
private fun AplikasiNavigasiIsyara(viewModelUtama: ViewModelUtama) {
    val navController = rememberNavController()
    val viewModelPembelajaran: ViewModelPembelajaran = hiltViewModel()
    val viewModelKameraAi: ViewModelKameraAi = hiltViewModel()

    val preferensi by viewModelUtama.preferensi.collectAsStateWithLifecycle()
    val semuaMateri by viewModelPembelajaran.semuaMateri.collectAsStateWithLifecycle()
    val kueriKamus by viewModelPembelajaran.kueriPencarianKamus.collectAsStateWithLifecycle()
    val daftarKamus by viewModelPembelajaran.daftarKamus.collectAsStateWithLifecycle()
    val riwayatPencarian by viewModelPembelajaran.riwayatPencarian.collectAsStateWithLifecycle()
    val riwayatKuis by viewModelPembelajaran.riwayatKuis.collectAsStateWithLifecycle()
    val pencapaian by viewModelPembelajaran.pencapaian.collectAsStateWithLifecycle()
    val riwayatTerjemahan by viewModelPembelajaran.riwayatTerjemahan.collectAsStateWithLifecycle()
    val daftarVideoStudio by viewModelPembelajaran.daftarVideoStudio.collectAsStateWithLifecycle()
    val paketLuring by viewModelPembelajaran.paketLuring.collectAsStateWithLifecycle()
    val statusKamera by viewModelKameraAi.statusUi.collectAsStateWithLifecycle()

    val tabUtama = listOf(
        ItemNavigasiBawah(RuteNavigasi.BERANDA, "Beranda", Icons.Rounded.Home),
        ItemNavigasiBawah(RuteNavigasi.AKADEMI, "Akademi", Icons.AutoMirrored.Rounded.MenuBook),
        ItemNavigasiBawah(RuteNavigasi.ISYARA_LIVE, "LIVE", Icons.Rounded.CameraAlt),
        ItemNavigasiBawah(RuteNavigasi.KAMUS, "Kamus", Icons.Rounded.Book),
        ItemNavigasiBawah(RuteNavigasi.PENGATURAN, "Setelan", Icons.Rounded.Settings)
    )

    val entriSaatIni by navController.currentBackStackEntryAsState()
    val ruteAktif = entriSaatIni?.destination?.route
    val tampilkanBarBawah = ruteAktif in tabUtama.map { it.rute }

    Scaffold(
        bottomBar = {
            if (tampilkanBarBawah) {
                NavigationBar {
                    tabUtama.forEach { tab ->
                        val terpilih = ruteAktif == tab.rute
                        NavigationBarItem(
                            selected = terpilih,
                            onClick = {
                                navController.navigate(tab.rute) {
                                    popUpTo(RuteNavigasi.BERANDA) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.ikon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = RuteNavigasi.SPLASH,
            modifier = Modifier.padding(padding)
        ) {
            composable(RuteNavigasi.SPLASH) {
                LayarSplash(
                    sudahOnboarding = preferensi.sudahOnboarding,
                    onLanjutKeOnboarding = {
                        navController.navigate(RuteNavigasi.ONBOARDING) {
                            popUpTo(RuteNavigasi.SPLASH) { inclusive = true }
                        }
                    },
                    onLanjutKeBeranda = {
                        navController.navigate(RuteNavigasi.BERANDA) {
                            popUpTo(RuteNavigasi.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(RuteNavigasi.ONBOARDING) {
                LayarOnboarding(
                    preferensiSaatIni = preferensi,
                    onUbahModeTema = viewModelUtama::ubahModeTema,
                    onUbahModeButaWarna = viewModelUtama::ubahModeButaWarna,
                    onUbahSkalaTeks = viewModelUtama::ubahSkalaTeks,
                    onUbahGetar = viewModelUtama::ubahUmpanBalikGetar,
                    onSelesaiOnboarding = { bahasa, nama ->
                        viewModelUtama.selesaikanOnboarding(bahasa, nama)
                        navController.navigate(RuteNavigasi.BERANDA) {
                            popUpTo(RuteNavigasi.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(RuteNavigasi.BERANDA) {
                LayarBeranda(
                    preferensi = preferensi,
                    daftarMateri = semuaMateri,
                    riwayatTerjemahan = riwayatTerjemahan,
                    onBukaDetailMateri = { id -> navController.navigate(RuteNavigasi.keDetailMateri(id)) },
                    onBukaIsyaraLive = { navController.navigate(RuteNavigasi.ISYARA_LIVE) },
                    onBukaVideoStudio = { navController.navigate(RuteNavigasi.VIDEO_STUDIO) },
                    onBukaLatihanAi = { navController.navigate(RuteNavigasi.keLatihanAi("SAYA", TipeModelAi.DINAMIS_KATA.name)) },
                    onBukaKuisPemula = { navController.navigate(RuteNavigasi.keKuis(TingkatBelajar.PEMULA.name)) },
                    onBukaAksesibilitas = { navController.navigate(RuteNavigasi.AKSESIBILITAS) },
                    onBukaRiwayat = { navController.navigate(RuteNavigasi.RIWAYAT) },
                    onBukaPengelolaLuring = { navController.navigate(RuteNavigasi.PENGELOLA_LURING) },
                    onBukaProgres = { navController.navigate(RuteNavigasi.PROGRES) }
                )
            }

            composable(RuteNavigasi.AKADEMI) {
                LayarAkademi(
                    daftarMateri = semuaMateri,
                    bahasaAktif = preferensi.bahasaAktif,
                    onBukaMateri = { id -> navController.navigate(RuteNavigasi.keDetailMateri(id)) },
                    onMulaiKuis = { tingkat -> navController.navigate(RuteNavigasi.keKuis(tingkat.name)) }
                )
            }

            composable(
                route = RuteNavigasi.DETAIL_MATERI,
                arguments = listOf(navArgument("idMateri") { type = NavType.StringType })
            ) { entri ->
                val idMateri = entri.arguments?.getString("idMateri") ?: ""
                val materi = semuaMateri.firstOrNull { it.id == idMateri }
                LayarDetailMateri(
                    materi = materi,
                    onKembali = { navController.popBackStack() },
                    onLatihanKamera = { target, tipe ->
                        navController.navigate(RuteNavigasi.keLatihanAi(target, tipe))
                    },
                    onTandaiSelesai = viewModelPembelajaran::tandaiMateriSelesai,
                    kurangiAnimasi = preferensi.kurangiAnimasi
                )
            }

            composable(RuteNavigasi.KAMUS) {
                LayarKamus(
                    kueri = kueriKamus,
                    daftarEntri = daftarKamus,
                    riwayatPencarian = riwayatPencarian,
                    onUbahKueri = viewModelPembelajaran::aturKueriKamus,
                    onSimpanPencarian = viewModelPembelajaran::catatPencarianKamus,
                    onBersihkanRiwayat = viewModelPembelajaran::bersihkanRiwayatPencarian,
                    onUbahFavorit = viewModelPembelajaran::ubahFavoritKamus,
                    onLatihDiKamera = { target, tipe ->
                        navController.navigate(RuteNavigasi.keLatihanAi(target, tipe))
                    },
                    kurangiAnimasi = preferensi.kurangiAnimasi
                )
            }

            composable(
                route = RuteNavigasi.LATIHAN_AI,
                arguments = listOf(
                    navArgument("target") { defaultValue = "SAYA" },
                    navArgument("tipe") { defaultValue = TipeModelAi.DINAMIS_KATA.name }
                )
            ) { entri ->
                val target = entri.arguments?.getString("target").orEmpty().ifBlank { "SAYA" }
                val tipeStr = entri.arguments?.getString("tipe").orEmpty()
                val tipe = runCatching { TipeModelAi.valueOf(tipeStr) }.getOrDefault(TipeModelAi.DINAMIS_KATA)
                androidx.compose.runtime.LaunchedEffect(target, tipe) {
                    viewModelKameraAi.aturTargetLatihan(target, tipe)
                }
                LayarLatihanAi(
                    statusUi = statusKamera,
                    preferensi = preferensi,
                    onKembali = { navController.popBackStack() },
                    onPilihTarget = viewModelKameraAi::aturTargetLatihan,
                    onBalikKamera = viewModelKameraAi::balikKamera,
                    analisisFrame = { bmp, rot, cermin, lum ->
                        viewModelKameraAi.prosesFrameKamera(bmp, rot, cermin, lum, sedangModeLatihan = true)
                    }
                )
            }

            composable(RuteNavigasi.ISYARA_LIVE) {
                LayarIsyaraLive(
                    statusUi = statusKamera,
                    preferensi = preferensi,
                    onUbahMode = viewModelKameraAi::aturModeModel,
                    onAlihJeda = viewModelKameraAi::alihJeda,
                    onBalikKamera = viewModelKameraAi::balikKamera,
                    onMulaiUlang = viewModelKameraAi::mulaiUlangTerjemahan,
                    onHapusTerakhir = viewModelKameraAi::hapusTokenTerakhir,
                    onSimpanRiwayat = {
                        viewModelKameraAi.simpanTerjemahanSaatIni("ISYARA LIVE", preferensi.simpanRiwayatOtomatis)
                    },
                    onBukaVideoStudio = { navController.navigate(RuteNavigasi.VIDEO_STUDIO) },
                    analisisFrame = { bmp, rot, cermin, lum ->
                        viewModelKameraAi.prosesFrameKamera(bmp, rot, cermin, lum, sedangModeLatihan = false)
                    }
                )
            }

            composable(RuteNavigasi.VIDEO_STUDIO) {
                LayarVideoStudio(
                    statusUi = statusKamera,
                    preferensi = preferensi,
                    daftarRekaman = daftarVideoStudio,
                    onKembali = { navController.popBackStack() },
                    onBalikKamera = viewModelKameraAi::balikKamera,
                    onAturKualitasFullHd = viewModelKameraAi::aturKualitasFullHd,
                    onUbahTeksSubtitle = viewModelKameraAi::perbaruiTeksSubtitleStudio,
                    onUbahGayaSubtitle = viewModelKameraAi::perbaruiGayaSubtitle,
                    onMulaiRekam = { kamera, hitungMundur, audio ->
                        viewModelKameraAi.mulaiRekamanDenganHitungMundur(hitungMundur) { berkasTujuan ->
                            kamera.videoCapture?.let { capture ->
                                viewModelKameraAi.mulaiPerekamanCameraX(capture, berkasTujuan, audio)
                            }
                        }
                    },
                    onJedaAtauLanjutRekam = viewModelKameraAi::jedaAtauLanjutRekaman,
                    onHentikanRekam = viewModelKameraAi::hentikanRekaman,
                    onEksporMp4 = viewModelKameraAi::eksporVideoStudioFinal,
                    onBuatIntentBagikan = viewModelKameraAi::buatIntentBagikanTerakhir,
                    onPerbaruiFlash = viewModelKameraAi::perbaruiStatusFlash,
                    analisisFrame = { bmp, rot, cermin, lum ->
                        viewModelKameraAi.prosesFrameKamera(bmp, rot, cermin, lum, sedangModeLatihan = false)
                    }
                )
            }

            composable(
                route = RuteNavigasi.KUIS,
                arguments = listOf(navArgument("tingkat") { type = NavType.StringType })
            ) { entri ->
                val tingkatStr = entri.arguments?.getString("tingkat").orEmpty()
                val tingkat = runCatching { TingkatBelajar.valueOf(tingkatStr) }.getOrDefault(TingkatBelajar.PEMULA)
                val soal = androidx.compose.runtime.remember(tingkat, daftarKamus) {
                    viewModelPembelajaran.susunSoalKuis(tingkat)
                }
                LayarKuis(
                    tingkat = tingkat,
                    daftarSoal = soal,
                    onKembali = { navController.popBackStack() },
                    onBukaLatihanKamera = { target ->
                        val tipe = if (target.length == 1) TipeModelAi.STATIS_ALFABET.name else TipeModelAi.DINAMIS_KATA.name
                        navController.navigate(RuteNavigasi.keLatihanAi(target, tipe))
                    },
                    onSimpanHasil = { benar, total ->
                        viewModelPembelajaran.simpanSkorKuis(tingkat, benar, total)
                    }
                )
            }

            composable(RuteNavigasi.PROGRES) {
                LayarProgres(
                    preferensi = preferensi,
                    daftarMateri = semuaMateri,
                    pencapaian = pencapaian,
                    riwayatKuis = riwayatKuis,
                    onKembali = { navController.popBackStack() }
                )
            }

            composable(RuteNavigasi.RIWAYAT) {
                LayarRiwayat(
                    riwayatTerjemahan = riwayatTerjemahan,
                    daftarVideo = daftarVideoStudio,
                    onKembali = { navController.popBackStack() },
                    onHapusSemuaTerjemahan = viewModelPembelajaran::hapusRiwayatTerjemahan,
                    onHapusVideo = viewModelPembelajaran::hapusVideoRekaman
                )
            }

            composable(RuteNavigasi.AKSESIBILITAS) {
                LayarAksesibilitas(
                    preferensi = preferensi,
                    onKembali = { navController.popBackStack() },
                    onUbahTema = viewModelUtama::ubahModeTema,
                    onUbahButaWarna = viewModelUtama::ubahModeButaWarna,
                    onUbahSkalaTeks = viewModelUtama::ubahSkalaTeks,
                    onUbahKurangiAnimasi = viewModelUtama::ubahKurangiAnimasi,
                    onUbahGetar = viewModelUtama::ubahUmpanBalikGetar,
                    onUbahOverlayLandmark = viewModelUtama::ubahOverlayLandmark
                )
            }

            composable(RuteNavigasi.PENGELOLA_LURING) {
                LayarPengelolaLuring(
                    daftarPaket = paketLuring,
                    onKembali = { navController.popBackStack() },
                    onVerifikasiPaket = viewModelPembelajaran::verifikasiPaketLuringSekarang
                )
            }

            composable(RuteNavigasi.PENGATURAN) {
                LayarPengaturan(
                    preferensi = preferensi,
                    onUbahBahasa = viewModelUtama::ubahBahasaAktif,
                    onUbahSimpanRiwayat = viewModelUtama::ubahSimpanRiwayatOtomatis,
                    onBukaAksesibilitas = { navController.navigate(RuteNavigasi.AKSESIBILITAS) },
                    onBukaPengelolaLuring = { navController.navigate(RuteNavigasi.PENGELOLA_LURING) },
                    onBukaRiwayat = { navController.navigate(RuteNavigasi.RIWAYAT) },
                    onBukaProgres = { navController.navigate(RuteNavigasi.PROGRES) },
                    onHapusSemuaData = { viewModelUtama.hapusSemuaDataPengguna() }
                )
            }
        }
    }
}

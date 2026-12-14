package id.isyara.app.fitur.pembelajaran

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.isyara.app.domain.model.EntriKamus
import id.isyara.app.domain.model.HasilKuis
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.PaketLuring
import id.isyara.app.domain.model.PencapaianBelajar
import id.isyara.app.domain.model.RekamanVideoStudio
import id.isyara.app.domain.model.RiwayatTerjemahan
import id.isyara.app.domain.model.SoalKuis
import id.isyara.app.domain.model.TingkatBelajar
import id.isyara.app.domain.repositori.RepositoriKamus
import id.isyara.app.domain.repositori.RepositoriMediaDanTerjemahan
import id.isyara.app.domain.repositori.RepositoriPembelajaran
import id.isyara.app.domain.usecase.BangunSoalKuisUseCase
import id.isyara.app.domain.usecase.SelesaikanMateriUseCase
import id.isyara.app.domain.usecase.SimpanHasilKuisUseCase
import id.isyara.app.inti.pekerja.PekerjaVerifikasiPaketLuring
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel bersama untuk modul Akademi, Kamus, Kuis, Progres, Riwayat, dan Pengelola Luring.
 */
@HiltViewModel
class ViewModelPembelajaran @Inject constructor(
    @ApplicationContext private val konteks: Context,
    private val repositoriPembelajaran: RepositoriPembelajaran,
    private val repositoriKamus: RepositoriKamus,
    private val repositoriMedia: RepositoriMediaDanTerjemahan,
    private val selesaikanMateriUseCase: SelesaikanMateriUseCase,
    private val bangunSoalKuisUseCase: BangunSoalKuisUseCase,
    private val simpanHasilKuisUseCase: SimpanHasilKuisUseCase
) : ViewModel() {

    val kueriPencarianKamus = MutableStateFlow("")

    val semuaMateri: StateFlow<List<MateriBelajar>> = repositoriPembelajaran.amatiSemuaMateri()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val daftarKamus: StateFlow<List<EntriKamus>> = kueriPencarianKamus
        .flatMapLatest { kueri -> repositoriKamus.amatiEntriKamus(kueri) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val kamusFavorit: StateFlow<List<EntriKamus>> = repositoriKamus.amatiFavorit()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val riwayatPencarian: StateFlow<List<String>> = repositoriKamus.amatiRiwayatPencarian()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val riwayatKuis: StateFlow<List<HasilKuis>> = repositoriPembelajaran.amatiRiwayatKuis()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val pencapaian: StateFlow<List<PencapaianBelajar>> = repositoriPembelajaran.amatiSemuaPencapaian()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val riwayatTerjemahan: StateFlow<List<RiwayatTerjemahan>> = repositoriMedia.amatiRiwayatTerjemahan()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val daftarVideoStudio: StateFlow<List<RekamanVideoStudio>> = repositoriMedia.amatiDaftarVideo()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val paketLuring: StateFlow<List<PaketLuring>> = repositoriMedia.amatiPaketLuring()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun aturKueriKamus(kueri: String) {
        kueriPencarianKamus.value = kueri
    }

    fun catatPencarianKamus(kueri: String) {
        viewModelScope.launch { repositoriKamus.catatPencarian(kueri) }
    }

    fun bersihkanRiwayatPencarian() {
        viewModelScope.launch { repositoriKamus.bersihkanRiwayatPencarian() }
    }

    fun ubahFavoritKamus(idEntri: String, favoritSaatIni: Boolean) {
        viewModelScope.launch { repositoriKamus.ubahStatusFavorit(idEntri, !favoritSaatIni) }
    }

    fun tandaiMateriSelesai(idMateri: String) {
        viewModelScope.launch {
            selesaikanMateriUseCase(idMateri, semuaMateri.value)
        }
    }

    fun susunSoalKuis(tingkat: TingkatBelajar): List<SoalKuis> =
        bangunSoalKuisUseCase(tingkat, daftarKamus.value)

    fun simpanSkorKuis(tingkat: TingkatBelajar, jumlahBenar: Int, jumlahSoal: Int) {
        if (jumlahSoal <= 0) return
        val skor = (jumlahBenar * 100) / jumlahSoal
        viewModelScope.launch {
            simpanHasilKuisUseCase(
                HasilKuis(
                    judulKuis = "Evaluasi ${tingkat.judul} BISINDO",
                    tingkat = tingkat,
                    skorPersen = skor,
                    jumlahBenar = jumlahBenar,
                    jumlahSoal = jumlahSoal,
                    waktuEpoch = System.currentTimeMillis()
                )
            )
        }
    }

    fun hapusRiwayatTerjemahan() {
        viewModelScope.launch { repositoriMedia.hapusSemuaRiwayatTerjemahan() }
    }

    fun hapusVideoRekaman(idVideo: Long) {
        viewModelScope.launch { repositoriMedia.hapusVideoRekaman(idVideo) }
    }

    fun verifikasiPaketLuringSekarang() {
        val permintaan = OneTimeWorkRequestBuilder<PekerjaVerifikasiPaketLuring>().build()
        WorkManager.getInstance(konteks).enqueueUniqueWork(
            "verifikasi_paket_luring_isyara",
            ExistingWorkPolicy.REPLACE,
            permintaan
        )
    }
}

package id.isyara.app.fitur.navigasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.ModeButaWarna
import id.isyara.app.domain.model.ModeTema
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.repositori.RepositoriPreferensi
import id.isyara.app.domain.usecase.HapusSemuaDataPenggunaUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel tingkat aplikasi untuk preferensi aksesibilitas, tema, bahasa isyarat, dan privasi.
 */
@HiltViewModel
class ViewModelUtama @Inject constructor(
    private val repositoriPreferensi: RepositoriPreferensi,
    private val hapusSemuaDataUseCase: HapusSemuaDataPenggunaUseCase
) : ViewModel() {

    val preferensi: StateFlow<PreferensiPengguna> = repositoriPreferensi.amatiPreferensi()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PreferensiPengguna()
        )

    fun selesaikanOnboarding(bahasa: BahasaIsyarat, namaPengguna: String) {
        viewModelScope.launch {
            repositoriPreferensi.simpanOnboardingSelesai(bahasa, namaPengguna)
        }
    }

    fun ubahModeTema(mode: ModeTema) {
        viewModelScope.launch { repositoriPreferensi.aturModeTema(mode) }
    }

    fun ubahModeButaWarna(mode: ModeButaWarna) {
        viewModelScope.launch { repositoriPreferensi.aturModeButaWarna(mode) }
    }

    fun ubahSkalaTeks(skala: Float) {
        viewModelScope.launch { repositoriPreferensi.aturSkalaTeks(skala) }
    }

    fun ubahKurangiAnimasi(aktif: Boolean) {
        viewModelScope.launch { repositoriPreferensi.aturKurangiAnimasi(aktif) }
    }

    fun ubahUmpanBalikGetar(aktif: Boolean) {
        viewModelScope.launch { repositoriPreferensi.aturUmpanBalikGetar(aktif) }
    }

    fun ubahSimpanRiwayatOtomatis(aktif: Boolean) {
        viewModelScope.launch { repositoriPreferensi.aturSimpanRiwayatOtomatis(aktif) }
    }

    fun ubahOverlayLandmark(tampil: Boolean) {
        viewModelScope.launch { repositoriPreferensi.aturOverlayLandmark(tampil) }
    }

    fun ubahBahasaAktif(bahasa: BahasaIsyarat) {
        viewModelScope.launch { repositoriPreferensi.aturBahasaAktif(bahasa) }
    }

    fun hapusSemuaDataPengguna(selesai: () -> Unit = {}) {
        viewModelScope.launch {
            hapusSemuaDataUseCase()
            selesai()
        }
    }
}

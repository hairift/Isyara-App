package id.isyara.app.inti.pekerja

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import id.isyara.app.domain.repositori.RepositoriMediaDanTerjemahan
import kotlinx.coroutines.flow.first

/**
 * Worker WorkManager opsional untuk memverifikasi integritas aset lokal dan pembaruan katalog ketika perangkat online.
 * Tidak pernah berjalan wajib agar aplikasi 100% dapat dipakai luring.
 */
@HiltWorker
class PekerjaVerifikasiPaketLuring @AssistedInject constructor(
    @Assisted private val konteks: Context,
    @Assisted params: WorkerParameters,
    private val repositoriMedia: RepositoriMediaDanTerjemahan
) : CoroutineWorker(konteks, params) {

    override suspend fun doWork(): Result {
        val daftarPaket = repositoriMedia.amatiPaketLuring().first()
        val daftarAsetModels = runCatching { konteks.assets.list("models")?.toSet().orEmpty() }
            .getOrDefault(emptySet())

        daftarPaket.forEach { paket ->
            if (paket.jalurAset.startsWith("assets/models/")) {
                val namaBerkas = paket.jalurAset.removePrefix("assets/models/")
                val tersedia = daftarAsetModels.contains(namaBerkas)
                repositoriMedia.perbaruiStatusPaket(paket.id, tersedia)
            }
        }
        return Result.success()
    }
}

package id.isyara.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Kelas Application utama ISYARA yang menginisialisasi Hilt DI dan WorkManager luring.
 */
@HiltAndroidApp
class IsyaraAplikasi : Application(), Configuration.Provider {

    @Inject
    lateinit var pabrikWorker: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(pabrikWorker)
            .build()
}

package id.isyara.app.fitur.navigasi

/**
 * Daftar rute navigasi layar utama dan layar detail di ISYARA.
 */
object RuteNavigasi {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val BERANDA = "beranda"
    const val AKADEMI = "akademi"
    const val DETAIL_MATERI = "detail_materi/{idMateri}"
    const val KAMUS = "kamus"
    const val LATIHAN_AI = "latihan_ai?target={target}&tipe={tipe}"
    const val ISYARA_LIVE = "isyara_live"
    const val VIDEO_STUDIO = "video_studio"
    const val KUIS = "kuis/{tingkat}"
    const val PROGRES = "progres"
    const val RIWAYAT = "riwayat"
    const val AKSESIBILITAS = "aksesibilitas"
    const val PENGELOLA_LURING = "pengelola_luring"
    const val PENGATURAN = "pengaturan"

    fun keDetailMateri(idMateri: String): String = "detail_materi/$idMateri"

    fun keLatihanAi(target: String? = null, tipe: String? = null): String {
        val paramTarget = target ?: ""
        val paramTipe = tipe ?: ""
        return "latihan_ai?target=$paramTarget&tipe=$paramTipe"
    }

    fun keKuis(tingkat: String): String = "kuis/$tingkat"
}

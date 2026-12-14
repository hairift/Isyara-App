package id.isyara.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Bahasa isyarat yang didukung atau dipersiapkan oleh arsitektur ISYARA.
 */
@Serializable
enum class BahasaIsyarat(val namaTampil: String, val deskripsiSingkat: String) {
    BISINDO(
        namaTampil = "BISINDO",
        deskripsiSingkat = "Bahasa Isyarat Indonesia alami yang digunakan komunitas Tuli di Indonesia."
    ),
    SIBI(
        namaTampil = "SIBI",
        deskripsiSingkat = "Sistem Isyarat Bahasa Indonesia formal berstruktur tata bahasa Indonesia (pratinjau kurikulum)."
    )
}

/**
 * Tingkatan kurikulum pada jalur pembelajaran bahasa isyarat.
 */
@Serializable
enum class TingkatBelajar(val judul: String, val urutan: Int) {
    PEMULA("Pemula", 1),
    MENENGAH("Menengah", 2),
    LANJUT("Lanjut", 3)
}

/**
 * Kategori utama kosakata dan materi bahasa isyarat.
 */
@Serializable
enum class KategoriIsyarat(val label: String) {
    PENGENALAN("Pengenalan"),
    ALFABET("Alfabet"),
    ANGKA("Angka"),
    SALAM("Salam & Perkenalan"),
    KOSAKATA_DASAR("Kosakata Dasar"),
    KELUARGA("Keluarga"),
    PENDIDIKAN("Pendidikan & Kerja"),
    KESEHATAN("Kesehatan"),
    AKTIVITAS("Aktivitas Harian"),
    TEMPAT_WAKTU("Tempat & Waktu"),
    PERCAKAPAN("Percakapan & Ekspresi")
}

/**
 * Pilihan mode tampilan visual aplikasi.
 */
enum class ModeTema(val label: String) {
    SISTEM("Ikuti Sistem"),
    TERANG("Mode Terang"),
    GELAP("Mode Gelap"),
    KONTRAS_TINGGI("Kontras Tinggi")
}

/**
 * Mode penyesuaian warna ramah buta warna agar status tetap mudah dibedakan.
 */
enum class ModeButaWarna(val label: String) {
    NORMAL("Standar"),
    PROTANOPIA("Ramah Protanopia (Merah-Hijau)"),
    DEUTERANOPIA("Ramah Deuteranopia (Hijau-Merah)"),
    TRITANOPIA("Ramah Tritanopia (Biru-Kuning)")
}

/**
 * Jenis soal kuis interaktif pada modul pembelajaran.
 */
enum class JenisSoalKuis {
    PILIHAN_GANDA,
    TEBAK_GAMBAR,
    TEBAK_GERAKAN,
    PRAKTIK_KAMERA
}

package id.isyara.app.data.lokal.entitas

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "entitas_materi")
data class EntitasMateri(
    @PrimaryKey val id: String,
    val judul: String,
    val kategori: String,
    val tingkat: String,
    @ColumnInfo(name = "bahasa_isyarat") val bahasaIsyarat: String,
    val deskripsi: String,
    @ColumnInfo(name = "tujuan_pembelajaran") val tujuanPembelajaran: String,
    @ColumnInfo(name = "langkah_gerakan_json") val langkahGerakanJson: String,
    @ColumnInfo(name = "catatan_non_manual") val catatanNonManual: String,
    @ColumnInfo(name = "contoh_penggunaan") val contohPenggunaan: String,
    @ColumnInfo(name = "target_gestur_kode") val targetGesturKode: String?,
    @ColumnInfo(name = "tipe_target_ai") val tipeTargetAi: String?,
    val urutan: Int,
    @ColumnInfo(name = "durasi_menit") val durasiMenit: Int,
    val selesai: Boolean
)

@Entity(tableName = "entitas_kamus")
data class EntitasKamus(
    @PrimaryKey val id: String,
    val kata: String,
    val kategori: String,
    @ColumnInfo(name = "bahasa_isyarat") val bahasaIsyarat: String,
    val arti: String,
    @ColumnInfo(name = "variasi_regional") val variasiRegional: String,
    @ColumnInfo(name = "contoh_kalimat") val contohKalimat: String,
    @ColumnInfo(name = "panduan_visual_json") val panduanVisualJson: String,
    @ColumnInfo(name = "kode_model_didukung") val kodeModelDidukung: String?,
    @ColumnInfo(name = "tipe_model_didukung") val tipeModelDidukung: String?,
    val favorit: Boolean,
    @ColumnInfo(name = "terakhir_dilihat") val terakhirDilihat: Long
)

@Entity(tableName = "entitas_riwayat_pencarian")
data class EntitasRiwayatPencarian(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kueri: String,
    @ColumnInfo(name = "waktu_epoch") val waktuEpoch: Long
)

@Entity(tableName = "entitas_progres_kuis")
data class EntitasProgresKuis(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "judul_kuis") val judulKuis: String,
    val tingkat: String,
    @ColumnInfo(name = "skor_persen") val skorPersen: Int,
    @ColumnInfo(name = "jumlah_benar") val jumlahBenar: Int,
    @ColumnInfo(name = "jumlah_soal") val jumlahSoal: Int,
    @ColumnInfo(name = "waktu_epoch") val waktuEpoch: Long
)

@Entity(tableName = "entitas_pencapaian")
data class EntitasPencapaian(
    @PrimaryKey val id: String,
    val judul: String,
    val deskripsi: String,
    @ColumnInfo(name = "target_nilai") val targetNilai: Int,
    @ColumnInfo(name = "nilai_saat_ini") val nilaiSaatIni: Int,
    val terbuka: Boolean,
    @ColumnInfo(name = "waktu_terbuka") val waktuTerbuka: Long?
)

@Entity(tableName = "entitas_riwayat_terjemahan")
data class EntitasRiwayatTerjemahan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "teks_glos") val teksGlos: String,
    @ColumnInfo(name = "teks_kalimat") val teksKalimat: String,
    @ColumnInfo(name = "rata_confidence") val rataConfidence: Float,
    @ColumnInfo(name = "sumber_layar") val sumberLayar: String,
    @ColumnInfo(name = "waktu_epoch") val waktuEpoch: Long
)

@Entity(tableName = "entitas_video_rekaman")
data class EntitasVideoRekaman(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val judul: String,
    @ColumnInfo(name = "jalur_berkas_mp4") val jalurBerkasMp4: String,
    @ColumnInfo(name = "jalur_subtitle_srt") val jalurSubtitleSrt: String?,
    @ColumnInfo(name = "durasi_ms") val durasiMs: Long,
    val lebar: Int,
    val tinggi: Int,
    @ColumnInfo(name = "waktu_epoch") val waktuEpoch: Long
)

@Entity(tableName = "entitas_paket_luring")
data class EntitasPaketLuring(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "nama_paket") val namaPaket: String,
    val jenis: String,
    val versi: String,
    @ColumnInfo(name = "ukuran_byte") val ukuranByte: Long,
    @ColumnInfo(name = "jalur_aset") val jalurAset: String,
    val terpasang: Boolean,
    @ColumnInfo(name = "status_lisensi") val statusLisensi: String,
    @ColumnInfo(name = "terakhir_diperbarui") val terakhirDiperbarui: Long
)

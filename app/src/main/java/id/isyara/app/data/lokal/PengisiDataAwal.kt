package id.isyara.app.data.lokal

import androidx.room.withTransaction
import id.isyara.app.data.lokal.entitas.EntitasKamus
import id.isyara.app.data.lokal.entitas.EntitasMateri
import id.isyara.app.data.lokal.entitas.EntitasPaketLuring
import id.isyara.app.data.lokal.entitas.EntitasPencapaian
import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.KategoriIsyarat
import id.isyara.app.domain.model.TingkatBelajar
import id.isyara.app.domain.model.TipeModelAi
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Pengisi data awal basis data lokal agar seluruh kurikulum, kamus, dan katalog paket siap pakai secara luring.
 */
object PengisiDataAwal {

    private val kunciInisialisasi = Mutex()
    private val json = Json

    private fun keJson(daftar: List<String>): String = json.encodeToString(daftar)

    suspend fun isiJikaKosong(db: IsyaraBasisData) = kunciInisialisasi.withLock {
        db.withTransaction {
            if (db.materiDao().hitungTotal() == 0) {
                db.materiDao().simpanSemua(buatDaftarMateri())
            }
            if (db.kamusDao().hitungTotal() == 0) {
                db.kamusDao().simpanSemua(buatDaftarKamus())
            }
            if (db.paketLuringDao().hitungTotal() == 0) {
                db.paketLuringDao().simpanSemua(buatPaketLuringAwal())
            }
            if (db.pencapaianDao().hitungTotal() == 0) {
                db.pencapaianDao().simpanSemua(buatPencapaianAwal())
            }
        }
    }

    private fun buatDaftarMateri(): List<EntitasMateri> = listOf(
        // TINGKAT PEMULA
        EntitasMateri(
            id = "mat_01_pengenalan",
            judul = "Pengenalan BISINDO dan Budaya Tuli",
            kategori = KategoriIsyarat.PENGENALAN.name,
            tingkat = TingkatBelajar.PEMULA.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Memahami perbedaan mendasar antara BISINDO sebagai bahasa alami komunitas Tuli dan SIBI sebagai sistem isyarat formal, serta etika berkomunikasi yang inklusif.",
            tujuanPembelajaran = "Membedakan BISINDO dan SIBI serta memahami peran kontak mata dan ekspresi wajah.",
            langkahGerakanJson = keJson(
                listOf(
                    "Jaga kontak mata secara alami saat berkomunikasi dengan penutur Tuli.",
                    "Pastikan kedua tangan dan ekspresi wajah terlihat jelas tanpa terhalang benda.",
                    "Posisikan kamera setinggi dada hingga kepala pada jarak sekitar 1 lengan."
                )
            ),
            catatanNonManual = "Ekspresi wajah, anggukan kepala, dan arah tatapan mata merupakan bagian tata bahasa BISINDO.",
            contohPenggunaan = "Gunakan sapaan visual seperti lambaian tangan lembut sebelum memulai percakapan.",
            targetGesturKode = "TULI",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 1,
            durasiMenit = 5,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_02_alfabet_a_i",
            judul = "Alfabet BISINDO Bagian 1 (A - I)",
            kategori = KategoriIsyarat.ALFABET.name,
            tingkat = TingkatBelajar.PEMULA.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Mengenal bentuk huruf jari BISINDO A sampai I. Berbeda dengan ASL/SIBI satu tangan, banyak huruf BISINDO memadukan kedua tangan secara simetris maupun silang.",
            tujuanPembelajaran = "Memperagakan huruf A hingga I dan memvalidasinya melalui deteksi kamera.",
            langkahGerakanJson = keJson(
                listOf(
                    "Huruf A: Pertemukan ujung jari telunjuk kanan dan kiri membentuk puncak segitiga seperti huruf A.",
                    "Huruf B: Gabungkan kedua jari tangan membentuk lengkungan ganda menyerupai huruf B.",
                    "Huruf C: Bentuk lengkungan setengah lingkaran menggunakan jari telunjuk dan ibu jari.",
                    "Latih pergantian bentuk tangan satu dan dua tangan secara tenang di depan dada."
                )
            ),
            catatanNonManual = "Tahan gestur statis 1 hingga 1,5 detik agar pelacakan landmark tangan stabil.",
            contohPenggunaan = "Ejaan nama diri atau istilah yang belum memiliki glos baku.",
            targetGesturKode = "A",
            tipeTargetAi = TipeModelAi.STATIS_ALFABET.name,
            urutan = 2,
            durasiMenit = 8,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_03_alfabet_j_r",
            judul = "Alfabet BISINDO Bagian 2 (J - R)",
            kategori = KategoriIsyarat.ALFABET.name,
            tingkat = TingkatBelajar.PEMULA.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Melanjutkan penguasaan ejaan jari BISINDO dari huruf J sampai R dengan fokus pada posisi jari dan orientasi telapak tangan.",
            tujuanPembelajaran = "Membedakan gestur huruf J hingga R secara konsisten.",
            langkahGerakanJson = keJson(
                listOf(
                    "Arahkan telapak tangan menghadap ke depan atau ke sisi yang sesuai bentuk huruf.",
                    "Huruf M dan N: Gunakan tiga jari (M) atau dua jari (N) bertumpu pada telapak tangan lain.",
                    "Huruf O: Pertemukan ujung ibu jari dan jari lainnya membentuk lingkaran penuh."
                )
            ),
            catatanNonManual = "Jaga jarak jari tetap jelas agar kamera dapat membaca setiap sendi jari.",
            contohPenggunaan = "Mengeja kata 'MAAF' atau 'HARI' huruf demi huruf saat latihan pemula.",
            targetGesturKode = "M",
            tipeTargetAi = TipeModelAi.STATIS_ALFABET.name,
            urutan = 3,
            durasiMenit = 8,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_04_alfabet_s_z",
            judul = "Alfabet BISINDO Bagian 3 (S - Z)",
            kategori = KategoriIsyarat.ALFABET.name,
            tingkat = TingkatBelajar.PEMULA.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Menuntaskan seluruh alfabet A-Z BISINDO termasuk huruf S sampai Z serta cara memadukan ejaan jari dengan kata umum.",
            tujuanPembelajaran = "Menguasai huruf S sampai Z dan menguji ketepatan ejaan pada kamera.",
            langkahGerakanJson = keJson(
                listOf(
                    "Huruf S: Kaitkan kedua jari telunjuk membentuk lengkungan huruf S.",
                    "Huruf T: Letakkan jari telunjuk tegak dengan telunjuk lain melintang di atasnya.",
                    "Huruf V dan W: Angkat dua atau tiga jari membentuk sudut tajam menghadap kamera."
                )
            ),
            catatanNonManual = "Gerakan huruf J dan Z memerlukan sedikit tarikan lintasan agar lebih alami.",
            contohPenggunaan = "Menutup latihan ejaan nama lengkap menggunakan alfabet BISINDO.",
            targetGesturKode = "S",
            tipeTargetAi = TipeModelAi.STATIS_ALFABET.name,
            urutan = 4,
            durasiMenit = 8,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_05_angka",
            judul = "Angka Dasar (1 - 10)",
            kategori = KategoriIsyarat.ANGKA.name,
            tingkat = TingkatBelajar.PEMULA.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Mengenali bentuk isyarat angka 1 sampai 10 yang digunakan saat menyebutkan jumlah, usia, waktu, maupun transaksi sederhana.",
            tujuanPembelajaran = "Menunjukkan bilangan 1 hingga 10 secara runtut dan jelas.",
            langkahGerakanJson = keJson(
                listOf(
                    "Angka 1 sampai 5 dihitung dengan mengangkat jari secara berurutan.",
                    "Angka 6 sampai 9 memadukan kombinasi jari terbuka dan menekuk atau menggunakan dua tangan sesuai kebiasaan lokal.",
                    "Angka 10 dapat diperagakan dengan dua telapak terbuka atau goyangan ibu jari."
                )
            ),
            catatanNonManual = "Perhatikan variasi angka 6-9 antarwilayah di Indonesia.",
            contohPenggunaan = "Menyebutkan jam pertemuan atau jumlah barang.",
            targetGesturKode = null,
            tipeTargetAi = null,
            urutan = 5,
            durasiMenit = 6,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_06_salam",
            judul = "Salam dan Sapaan Sopan",
            kategori = KategoriIsyarat.SALAM.name,
            tingkat = TingkatBelajar.PEMULA.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Mempelajari kosakata salam dan sopan santun paling penting dalam komunikasi sehari-hari: Terima Kasih dan Maaf.",
            tujuanPembelajaran = "Memperagakan isyarat dinamis 'TERIMA KASIH' dan 'MAAF' secara alami.",
            langkahGerakanJson = keJson(
                listOf(
                    "TERIMA KASIH: Sentuhkan ujung jari dekat dagu lalu gerakkan telapak terbuka ke arah depan lawan bicara.",
                    "MAAF: Kepalkan atau rapatkan tangan di depan dada/dagu lalu gerakkan sedikit memutar dengan ekspresi tulus.",
                    "Jaga bahu tetap relaks agar pose tubuh atas terdeteksi stabil oleh MediaPipe."
                )
            ),
            catatanNonManual = "Anggukan ringan dan senyum hangat memperkuat makna 'terima kasih'; ekspresi menyesal memperkuat 'maaf'.",
            contohPenggunaan = "TERIMA KASIH + TEMAN atau MAAF + SAYA.",
            targetGesturKode = "TERIMA_KASIH",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 6,
            durasiMenit = 7,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_07_perkenalan",
            judul = "Perkenalan Diri dan Kata Ganti",
            kategori = KategoriIsyarat.SALAM.name,
            tingkat = TingkatBelajar.PEMULA.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Mengenal kata ganti dan sapaan identitas untuk memperkenalkan diri serta menanyakan lawan bicara.",
            tujuanPembelajaran = "Menggunakan isyarat 'SAYA', 'TEMAN', dan 'SIAPA' pada latihan kamera.",
            langkahGerakanJson = keJson(
                listOf(
                    "SAYA: Arahkan telapak atau jari telunjuk ke tengah dada sendiri.",
                    "TEMAN: Kaitkan kedua jari telunjuk saling bertautan atau rapatkan kedua tangan bersahabat.",
                    "SIAPA: Gerakkan jari telunjuk dekat pipi/dagu sambil menaikkan alis tanda bertanya."
                )
            ),
            catatanNonManual = "Pada kata tanya 'SIAPA' atau 'APA', alis sedikit terangkat atau berkerut sebagai penanda kalimat tanya.",
            contohPenggunaan = "SAYA + BELAJAR (Saya sedang belajar), SIAPA + TEMAN (Siapa temanmu?).",
            targetGesturKode = "SAYA",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 7,
            durasiMenit = 7,
            selesai = false
        ),

        // TINGKAT MENENGAH
        EntitasMateri(
            id = "mat_08_keluarga",
            judul = "Keluarga dan Lingkungan Rumah",
            kategori = KategoriIsyarat.KELUARGA.name,
            tingkat = TingkatBelajar.MENENGAH.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Mempelajari kosakata yang sering digunakan anggota keluarga untuk berkomunikasi di rumah.",
            tujuanPembelajaran = "Mengenal isyarat anggota keluarga inti dan kata hubungan sosial.",
            langkahGerakanJson = keJson(
                listOf(
                    "Amati perbedaan posisi sentuh tangan di sekitar wajah untuk membedakan relasi keluarga.",
                    "Gunakan gerakan TEMAN dan SAYA sebagai pengantar percakapan keluarga.",
                    "Rangkai 2 kata berurutan dengan jeda 0,5 detik antarisyarat."
                )
            ),
            catatanNonManual = "Tatapan mata membantu menunjukkan siapa subjek yang sedang dibicarakan.",
            contohPenggunaan = "SAYA + TEMAN + MAKAN (Saya dan teman makan bersama).",
            targetGesturKode = "TEMAN",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 8,
            durasiMenit = 8,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_09_pendidikan",
            judul = "Pendidikan dan Aktivitas Belajar",
            kategori = KategoriIsyarat.PENDIDIKAN.name,
            tingkat = TingkatBelajar.MENENGAH.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Kosakata penting di ruang kelas, kampus, maupun komunitas belajar BISINDO.",
            tujuanPembelajaran = "Memperagakan isyarat dinamis 'BELAJAR' dan kata tanya 'APA'.",
            langkahGerakanJson = keJson(
                listOf(
                    "BELAJAR: Buka telapak kiri sebagai buku lalu gerakkan jari tangan kanan seakan menyerap ke arah dahi.",
                    "APA: Buka telapak tangan dan goyangkan ringan dari pergelangan dengan ekspresi bertanya.",
                    "Latih transisi dari 'SAYA' langsung ke 'BELAJAR'."
                )
            ),
            catatanNonManual = "Kerutan ringan di dahi pada kata 'APA' menandakan kalimat pertanyaan terbuka.",
            contohPenggunaan = "BELAJAR + APA + HARI (Belajar apa hari ini?).",
            targetGesturKode = "BELAJAR",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 9,
            durasiMenit = 8,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_10_aktivitas_kesehatan",
            judul = "Aktivitas Harian dan Kebutuhan Pokok",
            kategori = KategoriIsyarat.AKTIVITAS.name,
            tingkat = TingkatBelajar.MENENGAH.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Kosakata aktivitas sehari-hari seperti makan, minum, beristirahat, serta kata penting seputar kondisi kesehatan.",
            tujuanPembelajaran = "Memperagakan gerakan dinamis 'MAKAN' dan memahami struktur kalimat aktivitas sederhana.",
            langkahGerakanJson = keJson(
                listOf(
                    "MAKAN: Rapatkan ujung-ujung jari tangan kanan dan arahkan berulang ke depan mulut.",
                    "Jaga posisi mulut tetap terlihat oleh kamera karena gerakan menuju area wajah.",
                    "Hindari gerakan terlalu cepat agar 60 frame buffer dapat menangkap pola gerakan utuh."
                )
            ),
            catatanNonManual = "Gerakan tangan tidak boleh menutupi seluruh wajah terlalu lama agar landmark wajah tetap terdeteksi.",
            contohPenggunaan = "SAYA + MAKAN (Saya makan), TEMAN + MAKAN (Teman makan).",
            targetGesturKode = "MAKAN",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 10,
            durasiMenit = 8,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_11_tempat_waktu",
            judul = "Tempat, Waktu, dan Kalimat Sederhana",
            kategori = KategoriIsyarat.TEMPAT_WAKTU.name,
            tingkat = TingkatBelajar.MENENGAH.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Menyusun keterangan waktu seperti kata 'HARI' dan menggabungkannya dalam urutan kalimat pendek BISINDO.",
            tujuanPembelajaran = "Memperagakan 'HARI' dan merangkai kalimat dua hingga tiga glos di ISYARA LIVE.",
            langkahGerakanJson = keJson(
                listOf(
                    "HARI: Peragakan gerakan waktu dasar dengan lintasan tangan yang jelas dari atas ke samping.",
                    "Beri jeda netral sejenak sebelum berpindah ke glos berikutnya.",
                    "Evaluasi hasil susunan glos di layar ISYARA LIVE."
                )
            ),
            catatanNonManual = "Dalam BISINDO, penanda waktu sering diletakkan di awal kalimat sebelum subjek atau kata kerja.",
            contohPenggunaan = "HARI + SAYA + BELAJAR (Hari ini saya belajar).",
            targetGesturKode = "HARI",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 11,
            durasiMenit = 9,
            selesai = false
        ),

        // TINGKAT LANJUT
        EntitasMateri(
            id = "mat_12_non_manual",
            judul = "Ekspresi Non-Manual dalam Percakapan",
            kategori = KategoriIsyarat.PERCAKAPAN.name,
            tingkat = TingkatBelajar.LANJUT.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Mendalami peran ekspresi alis, gerakan kepala, kemiringan bahu, dan bentuk mulut sebagai penentu makna kalimat tanya, penegasan, dan emosi.",
            tujuanPembelajaran = "Memahami alasan ekspresi wajah tidak dapat dipisahkan dari pengenalan bahasa isyarat.",
            langkahGerakanJson = keJson(
                listOf(
                    "Bandingkan peragaan kata 'APA' dengan ekspresi datar vs alis berkerut.",
                    "Perhatikan posisi kepala yang sedikit condong ke depan saat mengajukan pertanyaan 'SIAPA'.",
                    "Pastikan pencahayaan wajah merata sehingga landmark wajah dan pose atas terdeteksi konsisten."
                )
            ),
            catatanNonManual = "Model holistik ISYARA mengekstrak 68 titik wajah dan 12 titik pose tubuh bagian atas selain kedua tangan.",
            contohPenggunaan = "SIAPA + TEMAN + BELAJAR (Siapa teman belajar?).",
            targetGesturKode = "APA",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 12,
            durasiMenit = 10,
            selesai = false
        ),
        EntitasMateri(
            id = "mat_13_variasi_regional",
            judul = "Variasi Regional BISINDO & Praktik Komunikasi",
            kategori = KategoriIsyarat.PERCAKAPAN.name,
            tingkat = TingkatBelajar.LANJUT.name,
            bahasaIsyarat = BahasaIsyarat.BISINDO.name,
            deskripsi = "Mengenali keragaman dialek BISINDO di berbagai daerah di Indonesia (Banten, Jakarta, Yogyakarta, dan lainnya) serta cara menjaga komunikasi yang menghormati penutur lokal.",
            tujuanPembelajaran = "Memahami keterbatasan cakupan dialek model v1 dan melakukan latihan komunikasi menyeluruh.",
            langkahGerakanJson = keJson(
                listOf(
                    "Pahami bahwa model kata dinamis ISYARA v1 dilatih dari korpus WL-BISINDO varian Banten (10 kata inti).",
                    "Jika berbicara dengan penutur daerah lain, konfirmasikan variasi kosakata setempat melalui kamus atau Video Studio.",
                    "Latih rangkaian ucapan terima kasih dan perkenalan menggunakan ISYARA LIVE atau Video Studio."
                )
            ),
            catatanNonManual = "Kejujuran atas dialek membantu menghindari kesalahpahaman antarkomunitas daerah.",
            contohPenggunaan = "MAAF + SAYA + BELAJAR (Maaf, saya masih belajar).",
            targetGesturKode = "MAAF",
            tipeTargetAi = TipeModelAi.DINAMIS_KATA.name,
            urutan = 13,
            durasiMenit = 10,
            selesai = false
        ),

        // PRATINJAU SIBI TERPISAH
        EntitasMateri(
            id = "mat_sibi_01_pengantar",
            judul = "Pratinjau SIBI: Struktur Kata dan Imbuhan",
            kategori = KategoriIsyarat.PENGENALAN.name,
            tingkat = TingkatBelajar.PEMULA.name,
            bahasaIsyarat = BahasaIsyarat.SIBI.name,
            deskripsi = "Penjelasan konseptual mengenai SIBI (Sistem Isyarat Bahasa Indonesia) yang mengikuti struktur tata bahasa Indonesia baku dan digunakan pada pendidikan formal SLB.",
            tujuanPembelajaran = "Memahami struktur awalan/akhiran SIBI serta keterpisahan kurikulumnya dari BISINDO.",
            langkahGerakanJson = keJson(
                listOf(
                    "SIBI menggunakan isyarat satu tangan untuk abjad jari dan imbuhan seperti me-, ber-, -kan, -an.",
                    "Kurikulum SIBI pada ISYARA v1 bersifat bacaan konseptual terpisah agar tidak mencampurkan model BISINDO.",
                    "Dukungan model AI khusus SIBI dijadwalkan pada rilis pengembangan berikutnya."
                )
            ),
            catatanNonManual = "Jangan mencampurkan ejaan abjad SIBI satu tangan saat berlatih model kamera BISINDO.",
            contohPenggunaan = "Kalimat formal baku: 'Ibu harus makan sayur'.",
            targetGesturKode = null,
            tipeTargetAi = null,
            urutan = 100,
            durasiMenit = 5,
            selesai = false
        )
    )

    private fun buatDaftarKamus(): List<EntitasKamus> {
        val sekarang = System.currentTimeMillis()
        val entriDinamis = listOf(
            EntitasKamus(
                id = "kamus_kata_apa",
                kata = "APA",
                kategori = KategoriIsyarat.PERCAKAPAN.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Kata tanya untuk menanyakan benda, hal, atau maksud.",
                variasiRegional = "Umum di Indonesia; data pelatihan model berasal dari korpus WL-BISINDO varian Banten.",
                contohKalimat = "APA + MAKAN (Makan apa?)",
                panduanVisualJson = keJson(
                    listOf(
                        "Buka telapak tangan menghadap ke atas atau depan.",
                        "Ayunkan pergelangan tangan ringan ke kanan-kiri.",
                        "Naikkan atau kerutkan alis sebagai penanda pertanyaan."
                    )
                ),
                kodeModelDidukung = "apa",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = false,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_belajar",
                kata = "BELAJAR",
                kategori = KategoriIsyarat.PENDIDIKAN.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Melakukan kegiatan menimba ilmu atau berlatih keterampilan.",
                variasiRegional = "Terdapat variasi satu tangan dan dua tangan antarwilayah; varian dua tangan umum dipakai di Jawa.",
                contohKalimat = "SAYA + BELAJAR (Saya sedang belajar)",
                panduanVisualJson = keJson(
                    listOf(
                        "Tahan telapak tangan non-dominan terbuka sebagai alas/buku.",
                        "Kuncupkan jari tangan dominan dari arah telapak lalu buka menuju dahi.",
                        "Pertahankan posisi bahu menghadap kamera."
                    )
                ),
                kodeModelDidukung = "belajar",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = true,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_hari",
                kata = "HARI",
                kategori = KategoriIsyarat.TEMPAT_WAKTU.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Penanda waktu siang-malam atau satuan hari dalam kalender.",
                variasiRegional = "Bentuk gerakan dapat bervariasi antara Jakarta, Banten, dan Jawa Tengah.",
                contohKalimat = "HARI + SAYA + BELAJAR",
                panduanVisualJson = keJson(
                    listOf(
                        "Angkat lengan membentuk lengkungan lintasan matahari di depan bahu.",
                        "Gerakkan tangan perlahan menyamping dari sisi satu ke sisi lain."
                    )
                ),
                kodeModelDidukung = "hari",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = false,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_maaf",
                kata = "MAAF",
                kategori = KategoriIsyarat.SALAM.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Ungkapan permohonan maaf atau penyesalan secara sopan.",
                variasiRegional = "Umum dipahami lintas daerah; ekspresi wajah sangat menentukan ketulusan makna.",
                contohKalimat = "MAAF + TEMAN (Maaf ya teman)",
                panduanVisualJson = keJson(
                    listOf(
                        "Tempatkan tangan di dekat dada atau bawah dagu.",
                        "Lakukan gerakan melingkar lembut satu atau dua kali.",
                        "Sertai anggukan ringan dan ekspresi wajah tenang."
                    )
                ),
                kodeModelDidukung = "maaf",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = true,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_makan",
                kata = "MAKAN",
                kategori = KategoriIsyarat.AKTIVITAS.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Aktivitas mengonsumsi makanan.",
                variasiRegional = "Bentuk paling ikonik dan konsisten di hampir seluruh dialek BISINDO.",
                contohKalimat = "TEMAN + MAKAN (Teman makan)",
                panduanVisualJson = keJson(
                    listOf(
                        "Kuncupkan kelima ujung jari tangan dominan.",
                        "Arahkan ujung jari ke depan mulut sebanyak dua gerakan pendek."
                    )
                ),
                kodeModelDidukung = "makan",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = false,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_saya",
                kata = "SAYA",
                kategori = KategoriIsyarat.SALAM.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Kata ganti orang pertama tunggal (aku/saya).",
                variasiRegional = "Konsisten di seluruh wilayah Indonesia dengan telunjuk atau telapak menyentuh dada.",
                contohKalimat = "SAYA + BELAJAR (Saya belajar)",
                panduanVisualJson = keJson(
                    listOf(
                        "Arahkan jari telunjuk atau telapak tangan ke bagian tengah dada.",
                        "Tahan sejenak agar tidak tertukar dengan kata lain."
                    )
                ),
                kodeModelDidukung = "saya",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = true,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_siapa",
                kata = "SIAPA",
                kategori = KategoriIsyarat.PERCAKAPAN.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Kata tanya untuk menanyakan identitas seseorang.",
                variasiRegional = "Bentuk gerakan pipi/dagu bervariasi ringan di beberapa daerah Jawa Barat & Banten.",
                contohKalimat = "SIAPA + TEMAN (Siapa temanmu?)",
                panduanVisualJson = keJson(
                    listOf(
                        "Posisikan jari telunjuk di sekitar pipi atau sudut bibir.",
                        "Gerakkan ringan sambil menampilkan mimik bertanya pada alis."
                    )
                ),
                kodeModelDidukung = "siapa",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = false,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_teman",
                kata = "TEMAN",
                kategori = KategoriIsyarat.KELUARGA.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Rekan, kawan, atau sahabat.",
                variasiRegional = "Umum menggunakan kaitan dua jari telunjuk atau dua tangan bertemu.",
                contohKalimat = "SAYA + TEMAN + TULI",
                panduanVisualJson = keJson(
                    listOf(
                        "Angkat kedua tangan di depan dada.",
                        "Kaitkan jari telunjuk kanan dan kiri secara bergantian."
                    )
                ),
                kodeModelDidukung = "teman",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = false,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_terima_kasih",
                kata = "TERIMA KASIH",
                kategori = KategoriIsyarat.SALAM.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Ungkapan rasa syukur atau apresiasi kepada seseorang.",
                variasiRegional = "Sangat umum di seluruh Indonesia dengan gerakan dagu mengarah ke depan.",
                contohKalimat = "TERIMA KASIH + TEMAN",
                panduanVisualJson = keJson(
                    listOf(
                        "Sentuhkan punggung atau ujung jari tangan dominan ke bawah dagu.",
                        "Ayunkan tangan ke arah depan dengan telapak terbuka."
                    )
                ),
                kodeModelDidukung = "terima_kasih",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = true,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_kata_tuli",
                kata = "TULI",
                kategori = KategoriIsyarat.PENGENALAN.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Identitas budaya dan linguistik individu Tuli pengguna bahasa isyarat.",
                variasiRegional = "Diakui komunitas Tuli Indonesia (GERKATIN) dengan titik sentuh telinga menuju mulut/dagu.",
                contohKalimat = "SAYA + TEMAN + TULI",
                panduanVisualJson = keJson(
                    listOf(
                        "Sentuhkan ujung jari telunjuk di dekat telinga.",
                        "Pindahkan sentuhan perlahan ke sudut mulut atau dagu."
                    )
                ),
                kodeModelDidukung = "tuli",
                tipeModelDidukung = TipeModelAi.DINAMIS_KATA.name,
                favorit = false,
                terakhirDilihat = sekarang
            )
        )

        val deskripsiAlfabet = mapOf(
            "A" to "Pertemukan kedua jari telunjuk miring membentuk huruf A dengan ibu jari menyambung di tengah.",
            "B" to "Bentuk lekuk ganda menyerupai huruf B dengan memadukan jari tangan kiri dan kanan.",
            "C" to "Lengkungkan ibu jari dan jari lainnya menyerupai bentuk huruf C.",
            "D" to "Tegakkan jari telunjuk kiri lalu lengkungkan jari tangan kanan menempel membentuk huruf D.",
            "E" to "Bentuk tiga garis datar menggunakan jari tangan kanan menyentuh jari tegak tangan kiri.",
            "F" to "Tegakkan jari telunjuk kiri lalu letakkan dua jari mendatar dari tangan kanan membentuk F.",
            "G" to "Kepalkan tangan membentuk lengkungan G atau kaitkan kedua jari membentuk lekuk G.",
            "H" to "Tegakkan dua jari dari kedua tangan lalu hubungkan di bagian tengah membentuk huruf H.",
            "I" to "Tegakkan satu jari telunjuk atau jari kelingking tegak lurus menghadap kamera.",
            "J" to "Tarik jari membentuk kait melengkung ke bawah seperti huruf J.",
            "K" to "Tegakkan telunjuk kiri dan tempelkan dua jari miring dari tangan kanan membentuk huruf K.",
            "L" to "Bentuk sudut siku-siku 90 derajat dengan telunjuk tegak dan ibu jari mendatar.",
            "M" to "Letakkan tiga jari tangan kanan di atas telapak atau punggung tangan kiri.",
            "N" to "Letakkan dua jari tangan kanan di atas telapak tangan kiri.",
            "O" to "Pertemukan ujung ibu jari dan jari lainnya membentuk lingkaran huruf O.",
            "P" to "Tegakkan telunjuk kiri dan lengkungkan ibu jari serta telunjuk kanan di bagian atas membentuk P.",
            "Q" to "Bentuk lingkaran huruf O dengan satu jari kelingking atau telunjuk menyilang di bawahnya.",
            "R" to "Tegakkan telunjuk kiri lalu bentuk lengkungan dan kaki miring dengan jari kanan.",
            "S" to "Kaitkan kedua jari melengkung membentuk lekuk huruf S.",
            "T" to "Tegakkan telunjuk tangan kiri dan letakkan telunjuk kanan melintang di bagian atas.",
            "U" to "Tegakkan jari telunjuk dan kelingking atau bentuk lengkungan terbuka ke atas.",
            "V" to "Buka jari telunjuk dan jari tengah membentuk sudut huruf V.",
            "W" to "Buka tiga jari (atau padukan dua tangan) membentuk tiga puncak huruf W.",
            "X" to "Silangkan kedua jari telunjuk membentuk tanda silang huruf X.",
            "Y" to "Buka ibu jari dan telunjuk kiri lalu pertemukan garis tegak membentuk cabang Y.",
            "Z" to "Tampilkan gerak menyiku huruf Z dengan jari telunjuk di depan dada."
        )

        val entriAlfabet = ('A'..'Z').map { huruf ->
            val h = huruf.toString()
            EntitasKamus(
                id = "kamus_huruf_$h",
                kata = h,
                kategori = KategoriIsyarat.ALFABET.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Huruf '$h' dalam ejaan jari BISINDO.",
                variasiRegional = "Mengacu pada dataset BISINDO Hand Sign Detection (Rhio Sutoyo, MIT).",
                contohKalimat = "Digunakan untuk mengeja kata yang mengandung huruf '$h'.",
                panduanVisualJson = keJson(
                    listOf(
                        deskripsiAlfabet[h] ?: "Bentuk huruf $h menghadap kamera.",
                        "Pastikan seluruh jari dan telapak tangan terlihat jelas tanpa terpotong."
                    )
                ),
                kodeModelDidukung = h,
                tipeModelDidukung = TipeModelAi.STATIS_ALFABET.name,
                favorit = false,
                terakhirDilihat = sekarang
            )
        }

        val entriTambahan = listOf(
            EntitasKamus(
                id = "kamus_ref_keluarga",
                kata = "KELUARGA",
                kategori = KategoriIsyarat.KELUARGA.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Orang tua, saudara, dan kerabat dekat serumah (entri referensi kamus).",
                variasiRegional = "Umum dilakukan dengan lingkaran kedua tangan di depan dada.",
                contohKalimat = "KELUARGA + SAYA + RUMAH",
                panduanVisualJson = keJson(
                    listOf(
                        "Entri referensi pembelajaran; belum termasuk 10 kelas model dinamis terlatih v1.",
                        "Putar kedua tangan membentuk lingkaran ke depan lalu pertemukan di sisi tubuh."
                    )
                ),
                kodeModelDidukung = null,
                tipeModelDidukung = null,
                favorit = false,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_ref_tolong",
                kata = "TOLONG",
                kategori = KategoriIsyarat.KESEHATAN.name,
                bahasaIsyarat = BahasaIsyarat.BISINDO.name,
                arti = "Meminta bantuan atau pertolongan darurat maupun sehari-hari (entri referensi kamus).",
                variasiRegional = "Tangan mengepal diletakkan di atas telapak tangan lainnya lalu diangkat bersama.",
                contohKalimat = "MAAF + TOLONG + SAYA",
                panduanVisualJson = keJson(
                    listOf(
                        "Entri referensi pembelajaran; latih dengan komunikasi langsung atau Video Studio.",
                        "Letakkan kepalan tangan dengan ibu jari ke atas di atas telapak terbuka, lalu angkat ringan."
                    )
                ),
                kodeModelDidukung = null,
                tipeModelDidukung = null,
                favorit = false,
                terakhirDilihat = sekarang
            ),
            EntitasKamus(
                id = "kamus_sibi_untuk",
                kata = "UNTUK (SIBI)",
                kategori = KategoriIsyarat.PENDIDIKAN.name,
                bahasaIsyarat = BahasaIsyarat.SIBI.name,
                arti = "Kata depan tujuan dalam sistem formal SIBI (pratinjau kurikulum, tidak dicampur dengan BISINDO).",
                variasiRegional = "Standar kamus SIBI Kementerian Pendidikan Indonesia.",
                contohKalimat = "Obat ini untuk ibu.",
                panduanVisualJson = keJson(
                    listOf(
                        "Tempelkan jari telunjuk di pelipis lalu arahkan ke depan membentuk gerakan melengkung.",
                        "Khusus referensi SIBI; model pengenalan otomatis v1 difokuskan ke BISINDO."
                    )
                ),
                kodeModelDidukung = null,
                tipeModelDidukung = null,
                favorit = false,
                terakhirDilihat = sekarang
            )
        )

        return entriDinamis + entriAlfabet + entriTambahan
    }

    private fun buatPencapaianAwal(): List<EntitasPencapaian> = listOf(
        EntitasPencapaian(
            id = "capai_materi_1",
            judul = "Langkah Pertama Inklusif",
            deskripsi = "Selesaikan 1 materi pembelajaran BISINDO.",
            targetNilai = 1,
            nilaiSaatIni = 0,
            terbuka = false,
            waktuTerbuka = null
        ),
        EntitasPencapaian(
            id = "capai_materi_5",
            judul = "Pembelajar Konsisten",
            deskripsi = "Selesaikan 5 materi pembelajaran BISINDO.",
            targetNilai = 5,
            nilaiSaatIni = 0,
            terbuka = false,
            waktuTerbuka = null
        ),
        EntitasPencapaian(
            id = "capai_kuis_1",
            judul = "Teruji Luring",
            deskripsi = "Raih skor minimal 75% pada kuis evaluasi.",
            targetNilai = 1,
            nilaiSaatIni = 0,
            terbuka = false,
            waktuTerbuka = null
        ),
        EntitasPencapaian(
            id = "capai_terjemah_10",
            judul = "Komunikator Aktif",
            deskripsi = "Simpan 10 sesi terjemahan atau video komunikasi.",
            targetNilai = 10,
            nilaiSaatIni = 0,
            terbuka = false,
            waktuTerbuka = null
        )
    )

    private fun buatPaketLuringAwal(): List<EntitasPaketLuring> {
        val sekarang = System.currentTimeMillis()
        return listOf(
            EntitasPaketLuring(
                id = "pkt_mediapipe_holistic",
                namaPaket = "MediaPipe Holistic & Hand Landmarker",
                jenis = "Ekstraktor Landmark CV",
                versi = "1.3.0",
                ukuranByte = 21_502_714L,
                jalurAset = "assets/models/",
                terpasang = true,
                statusLisensi = "Apache License 2.0 (Google LLC)",
                terakhirDiperbarui = sekarang
            ),
            EntitasPaketLuring(
                id = "pkt_model_statis_az",
                namaPaket = "Model LiteRT Alfabet BISINDO (A-Z)",
                jenis = "Klasifikasi Gestur Statis",
                versi = "1.0.0",
                ukuranByte = 80_120L,
                jalurAset = "assets/models/bisindo_alfabet_statis.tflite",
                terpasang = true,
                statusLisensi = "MIT License (Dataset Rhio Sutoyo)",
                terakhirDiperbarui = sekarang
            ),
            EntitasPaketLuring(
                id = "pkt_model_dinamis_10kata",
                namaPaket = "Model LiteRT Kata Dinamis BISINDO (10 Kelas)",
                jenis = "Pengenalan Sekuens Temporal",
                versi = "1.0.0",
                ukuranByte = 492_268L,
                jalurAset = "assets/models/bisindo_kata_dinamis.tflite",
                terpasang = true,
                statusLisensi = "CC BY-NC 4.0 (Dataset WL-BISINDO 10-Class)",
                terakhirDiperbarui = sekarang
            ),
            EntitasPaketLuring(
                id = "pkt_kurikulum_kamus",
                namaPaket = "Kurikulum & Kamus Luring BISINDO",
                jenis = "Basis Data SQLite Lokal",
                versi = "1.0.0",
                ukuranByte = 512_000L,
                jalurAset = "database/isyara_luring.db",
                terpasang = true,
                statusLisensi = "MIT License (ISYARA)",
                terakhirDiperbarui = sekarang
            )
        )
    }
}

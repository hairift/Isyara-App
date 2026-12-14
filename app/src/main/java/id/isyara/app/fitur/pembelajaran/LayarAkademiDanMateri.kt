package id.isyara.app.fitur.pembelajaran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.JenisSoalKuis
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.SoalKuis
import id.isyara.app.domain.model.TingkatBelajar
import id.isyara.app.domain.model.TipeModelAi
import id.isyara.app.inti.desain.JenisStatusLabel
import id.isyara.app.inti.desain.JudulBagianIsyara
import id.isyara.app.inti.desain.KartuAnimasiGerakanIsyarat
import id.isyara.app.inti.desain.KartuIsyara
import id.isyara.app.inti.desain.LencanaStatusIsyara
import id.isyara.app.inti.desain.TampilanStatusData
import id.isyara.app.inti.desain.TombolSekunderIsyara
import id.isyara.app.inti.desain.TombolUtamaIsyara

/**
 * Layar jalur belajar terstruktur (Pemula, Menengah, Lanjut) beserta tombol kuis per tingkat.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayarAkademi(
    daftarMateri: List<MateriBelajar>,
    bahasaAktif: BahasaIsyarat,
    onBukaMateri: (String) -> Unit,
    onMulaiKuis: (TingkatBelajar) -> Unit
) {
    var filterTingkat by remember { mutableStateOf<TingkatBelajar?>(null) }
    val materiBahasa = daftarMateri.filter { it.bahasaIsyarat == bahasaAktif }
    val daftarTampil = materiBahasa.filter { filterTingkat == null || it.tingkat == filterTingkat }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            JudulBagianIsyara(
                judul = "Akademi ${bahasaAktif.namaTampil}",
                subjudul = if (bahasaAktif == BahasaIsyarat.BISINDO) {
                    "Kurikulum terstruktur dari pengenalan, alfabet, kosakata harian, hingga ekspresi non-manual."
                } else {
                    "Pratinjau kurikulum konseptual SIBI terpisah dari BISINDO."
                }
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterTingkat == null,
                    onClick = { filterTingkat = null },
                    label = { Text("Semua (${materiBahasa.size})") }
                )
                TingkatBelajar.entries.forEach { tingkat ->
                    FilterChip(
                        selected = filterTingkat == tingkat,
                        onClick = { filterTingkat = tingkat },
                        label = { Text(tingkat.judul) }
                    )
                }
            }
        }

        if (bahasaAktif == BahasaIsyarat.BISINDO) {
            item {
                KartuIsyara(warnaLatar = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        "Ujian Kuis Evaluasi",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Uji penguasaan materi alfabet, kosakata, dan praktik langsung dengan kamera.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TingkatBelajar.entries.forEach { tingkat ->
                            TombolSekunderIsyara(
                                teks = tingkat.judul,
                                ikon = Icons.Rounded.Quiz,
                                onClick = { onMulaiKuis(tingkat) }
                            )
                        }
                    }
                }
            }
        }

        if (daftarTampil.isEmpty()) {
            item {
                TampilanStatusData(
                    sedangMemuat = false,
                    pesanGalat = null,
                    kosong = true,
                    judulKosong = "Belum ada materi pada tingkat ini",
                    deskripsiKosong = "Pilih filter tingkat lain atau ubah bahasa isyarat di Pengaturan."
                ) {}
            }
        } else {
            items(daftarTampil, key = { it.id }) { materi ->
                KartuIsyara(onClick = { onBukaMateri(materi.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LencanaStatusIsyara(
                            teks = "${materi.tingkat.judul} | ${materi.kategori.label}",
                            jenis = JenisStatusLabel.INFO
                        )
                        if (materi.sudahSelesai) {
                            LencanaStatusIsyara(teks = "Selesai", jenis = JenisStatusLabel.SUKSES)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = materi.judul,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = materi.deskripsi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${materi.durasiMenit} menit" + if (materi.kodeGesturTarget != null) " | Tersedia Latihan Kamera AI" else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Layar detail materi lengkap dengan tujuan, ilustrasi vektor posisi sendi tangan, langkah gerakan,
 * catatan non-manual, dan tombol latihan kamera atau penyelesaian.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LayarDetailMateri(
    materi: MateriBelajar?,
    onKembali: () -> Unit,
    onLatihanKamera: (String, String) -> Unit,
    onTandaiSelesai: (String) -> Unit,
    kurangiAnimasi: Boolean = false
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(materi?.kategori?.label ?: "Detail Materi") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali ke Akademi")
                    }
                }
            )
        }
    ) { padding ->
        if (materi == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                TampilanStatusData(
                    sedangMemuat = false,
                    pesanGalat = null,
                    kosong = true,
                    judulKosong = "Materi tidak ditemukan",
                    deskripsiKosong = "Kembali ke daftar Akademi untuk memilih materi yang tersedia."
                ) {}
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LencanaStatusIsyara(teks = materi.tingkat.judul, jenis = JenisStatusLabel.INFO)
                if (materi.sudahSelesai) {
                    LencanaStatusIsyara(teks = "Sudah Selesai", jenis = JenisStatusLabel.SUKSES)
                }
            }

            Text(
                text = materi.judul,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = materi.deskripsi,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val daftarContohTersedia = remember(materi.id) {
                when {
                    materi.judul.contains("A - I") -> ('A'..'I').map { it.toString() }
                    materi.judul.contains("J - R") -> ('J'..'R').map { it.toString() }
                    materi.judul.contains("S - Z") -> ('S'..'Z').map { it.toString() }
                    materi.judul.contains("Salam", ignoreCase = true) -> listOf("TERIMA_KASIH", "MAAF", "HARI")
                    materi.judul.contains("Perkenalan", ignoreCase = true) -> listOf("SAYA", "SIAPA", "TEMAN")
                    materi.judul.contains("Pendidikan", ignoreCase = true) -> listOf("BELAJAR", "APA")
                    materi.judul.contains("Aktivitas", ignoreCase = true) -> listOf("MAKAN", "HARI")
                    materi.kodeGesturTarget != null -> listOf(materi.kodeGesturTarget)
                    else -> emptyList()
                }
            }
            var kodePratinjauAktif by remember(materi.id) {
                mutableStateOf(
                    materi.kodeGesturTarget
                        ?: daftarContohTersedia.firstOrNull()
                        ?: materi.kategori.label
                )
            }

            if (daftarContohTersedia.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pilih Huruf/Kata untuk Melihat Contoh Gerakan:", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        daftarContohTersedia.forEach { kode ->
                            FilterChip(
                                selected = kodePratinjauAktif.equals(kode, ignoreCase = true),
                                onClick = { kodePratinjauAktif = kode },
                                label = { Text(kode.replace('_', ' ')) }
                            )
                        }
                    }
                }
            }

            // Ilustrasi animasi gerakan & titik sendi BISINDO berbasis data nyata
            KartuAnimasiGerakanIsyarat(
                kodeIsyarat = kodePratinjauAktif,
                kurangiAnimasi = kurangiAnimasi,
                tinggiKanvas = 215.dp
            )

            KartuIsyara(warnaLatar = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    "Tujuan Pembelajaran",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    materi.tujuanPembelajaran,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            KartuIsyara {
                Text("Gerakan Langkah demi Langkah", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                materi.langkahGerakan.forEachIndexed { indeks, langkah ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "${indeks + 1}",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(text = langkah, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            KartuIsyara {
                Text("Catatan Non-Manual & Contoh Penggunaan", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Ekspresi Non-Manual: ${materi.catatanNonManual}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Contoh Konteks: ${materi.contohPenggunaan}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            val targetLatihAktif = if (daftarContohTersedia.contains(kodePratinjauAktif)) {
                kodePratinjauAktif
            } else {
                materi.kodeGesturTarget
            }
            if (targetLatihAktif != null && (materi.tipeTargetAi != null || daftarContohTersedia.isNotEmpty())) {
                val tipeAktif = if (targetLatihAktif.length == 1) {
                    TipeModelAi.STATIS_ALFABET.name
                } else {
                    (materi.tipeTargetAi ?: TipeModelAi.DINAMIS_KATA).name
                }
                TombolUtamaIsyara(
                    teks = "Latih '${targetLatihAktif.replace('_', ' ')}' di Kamera AI",
                    ikon = Icons.Rounded.CameraAlt,
                    onClick = { onLatihanKamera(targetLatihAktif, tipeAktif) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            TombolSekunderIsyara(
                teks = if (materi.sudahSelesai) "Materi Sudah Diselesaikan (+25 XP)" else "Tandai Materi Selesai (+25 XP)",
                ikon = Icons.Rounded.CheckCircle,
                aktif = !materi.sudahSelesai,
                onClick = { onTandaiSelesai(materi.id) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Layar Kuis interaktif mencakup pilihan ganda, tebak gambar/petunjuk, tebak gerakan, dan tautan praktik kamera.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarKuis(
    tingkat: TingkatBelajar,
    daftarSoal: List<SoalKuis>,
    onKembali: () -> Unit,
    onBukaLatihanKamera: (String) -> Unit,
    onSimpanHasil: (Int, Int) -> Unit
) {
    var indeksSoal by remember { mutableStateOf(0) }
    var opsiDipilih by remember { mutableStateOf<Int?>(null) }
    var jumlahBenar by remember { mutableStateOf(0) }
    var kuisSelesai by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kuis ${tingkat.judul}") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (daftarSoal.isEmpty()) {
                TampilanStatusData(
                    sedangMemuat = false,
                    pesanGalat = null,
                    kosong = true,
                    judulKosong = "Soal kuis belum tersedia",
                    deskripsiKosong = "Buka kamus luring terlebih dahulu atau perbarui materi."
                ) {}
                return@Column
            }

            if (kuisSelesai) {
                val skor = (jumlahBenar * 100) / daftarSoal.size
                KartuIsyara(warnaLatar = MaterialTheme.colorScheme.primaryContainer) {
                    LencanaStatusIsyara(
                        teks = if (skor >= 75) "Lulus Evaluasi" else "Perlu Latihan Lagi",
                        jenis = if (skor >= 75) JenisStatusLabel.SUKSES else JenisStatusLabel.PERINGATAN
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Skor Akhir: $skor%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Anda menjawab benar $jumlahBenar dari ${daftarSoal.size} soal.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                TombolUtamaIsyara(
                    teks = "Kembali ke Akademi",
                    onClick = onKembali,
                    modifier = Modifier.fillMaxWidth()
                )
                return@Column
            }

            val soal = daftarSoal[indeksSoal]
            LencanaStatusIsyara(
                teks = "Soal ${indeksSoal + 1} dari ${daftarSoal.size} | ${soal.jenis.name.replace('_', ' ')}",
                jenis = JenisStatusLabel.INFO
            )
            Text(text = soal.pertanyaan, style = MaterialTheme.typography.titleLarge)

            if (soal.jenis == JenisSoalKuis.PRAKTIK_KAMERA) {
                KartuAnimasiGerakanIsyarat(
                    kodeIsyarat = soal.kodeGesturTarget,
                    tinggiKanvas = 175.dp,
                    tampilkanSumber = false
                )
                KartuIsyara {
                    Text("Petunjuk Gerakan:", style = MaterialTheme.typography.titleMedium)
                    Text(soal.petunjukVisual, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    TombolSekunderIsyara(
                        teks = "Uji di Kamera AI (${soal.kodeGesturTarget})",
                        ikon = Icons.Rounded.CameraAlt,
                        onClick = { onBukaLatihanKamera(soal.kodeGesturTarget) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            soal.pilihanJawaban.forEachIndexed { idx, opsi ->
                val sudahDijawab = opsiDipilih != null
                val terpilih = opsiDipilih == idx
                val benar = idx == soal.indeksJawabanBenar
                val latar = when {
                    !sudahDijawab -> MaterialTheme.colorScheme.surface
                    benar -> MaterialTheme.colorScheme.primaryContainer
                    terpilih -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                KartuIsyara(
                    warnaLatar = latar,
                    onClick = if (!sudahDijawab) {
                        {
                            opsiDipilih = idx
                            if (idx == soal.indeksJawabanBenar) jumlahBenar++
                        }
                    } else null
                ) {
                    Text(text = opsi, style = MaterialTheme.typography.titleMedium)
                }
            }

            if (opsiDipilih != null) {
                val jawabanBenar = opsiDipilih == soal.indeksJawabanBenar
                KartuIsyara {
                    LencanaStatusIsyara(
                        teks = if (jawabanBenar) "Jawaban Tepat" else "Kurang Tepat",
                        jenis = if (jawabanBenar) JenisStatusLabel.SUKSES else JenisStatusLabel.GALAT
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(soal.penjelasan, style = MaterialTheme.typography.bodyMedium)
                }

                TombolUtamaIsyara(
                    teks = if (indeksSoal + 1 < daftarSoal.size) "Soal Berikutnya" else "Selesaikan Kuis",
                    onClick = {
                        if (indeksSoal + 1 < daftarSoal.size) {
                            indeksSoal++
                            opsiDipilih = null
                        } else {
                            onSimpanHasil(jumlahBenar, daftarSoal.size)
                            kuisSelesai = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

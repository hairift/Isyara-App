package id.isyara.app.fitur.progres

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import id.isyara.app.domain.model.HasilKuis
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.PencapaianBelajar
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.model.RekamanVideoStudio
import id.isyara.app.domain.model.RiwayatTerjemahan
import id.isyara.app.inti.desain.JenisStatusLabel
import id.isyara.app.inti.desain.JudulBagianIsyara
import id.isyara.app.inti.desain.KartuIsyara
import id.isyara.app.inti.desain.LencanaStatusIsyara
import id.isyara.app.inti.desain.TampilanStatusData
import id.isyara.app.inti.desain.TombolSekunderIsyara

/**
 * Layar Progres Belajar menampilkan level, XP, streak, pencapaian nyata, dan riwayat skor kuis.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarProgres(
    preferensi: PreferensiPengguna,
    daftarMateri: List<MateriBelajar>,
    pencapaian: List<PencapaianBelajar>,
    riwayatKuis: List<HasilKuis>,
    onKembali: () -> Unit
) {
    val selesai = daftarMateri.count { it.sudahSelesai }
    val total = daftarMateri.size.coerceAtLeast(1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Progres & Pencapaian") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        item {
            JudulBagianIsyara(
                judul = "Progres & Pencapaian",
                subjudul = "Statistik pembelajaran yang tercatat langsung di penyimpanan lokal."
            )
        }

        item {
            KartuIsyara(warnaLatar = MaterialTheme.colorScheme.primaryContainer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Level ${preferensi.levelSaatIni}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "Total ${preferensi.totalXp} XP | Streak ${preferensi.streakHari} hari",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { preferensi.xpDalamLevel / 120f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "${preferensi.xpDalamLevel}/120 XP menuju Level ${preferensi.levelSaatIni + 1} | $selesai dari $total materi selesai",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        item {
            JudulBagianIsyara(judul = "Daftar Pencapaian")
        }

        items(pencapaian, key = { it.id }) { capai ->
            KartuIsyara {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(capai.judul, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    LencanaStatusIsyara(
                        teks = if (capai.terbuka) "Tercapai" else "${capai.nilaiSaatIni}/${capai.targetNilai}",
                        jenis = if (capai.terbuka) JenisStatusLabel.SUKSES else JenisStatusLabel.INFO
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    capai.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            JudulBagianIsyara(judul = "Riwayat Kuis Evaluasi")
        }

        if (riwayatKuis.isEmpty()) {
            item {
                TampilanStatusData(
                    sedangMemuat = false,
                    pesanGalat = null,
                    kosong = true,
                    judulKosong = "Belum ada riwayat kuis",
                    deskripsiKosong = "Ikuti kuis melalui tab Akademi untuk mengukur pemahaman materi."
                ) {}
            }
        } else {
            items(riwayatKuis, key = { it.id }) { kuis ->
                KartuIsyara {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(kuis.judulKuis, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Benar ${kuis.jumlahBenar} dari ${kuis.jumlahSoal} soal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LencanaStatusIsyara(
                            teks = "${kuis.skorPersen}%",
                            jenis = if (kuis.skorPersen >= 75) JenisStatusLabel.SUKSES else JenisStatusLabel.PERINGATAN
                        )
                    }
                }
            }
        }
    }
    }
}

/**
 * Layar riwayat terjemahan ISYARA LIVE dan rekaman Video Studio lokal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarRiwayat(
    riwayatTerjemahan: List<RiwayatTerjemahan>,
    daftarVideo: List<RekamanVideoStudio>,
    onKembali: () -> Unit,
    onHapusSemuaTerjemahan: () -> Unit,
    onHapusVideo: (Long) -> Unit
) {
    var tabAktif by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Komunikasi") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tabAktif == 0,
                        onClick = { tabAktif = 0 },
                        label = { Text("Teks Terjemahan (${riwayatTerjemahan.size})") }
                    )
                    FilterChip(
                        selected = tabAktif == 1,
                        onClick = { tabAktif = 1 },
                        label = { Text("Video Studio (${daftarVideo.size})") }
                    )
                }
            }

            if (tabAktif == 0) {
                if (riwayatTerjemahan.isNotEmpty()) {
                    item {
                        TombolSekunderIsyara(
                            teks = "Hapus Semua Riwayat Teks",
                            ikon = Icons.Rounded.DeleteOutline,
                            onClick = onHapusSemuaTerjemahan,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (riwayatTerjemahan.isEmpty()) {
                    item {
                        TampilanStatusData(
                            sedangMemuat = false,
                            pesanGalat = null,
                            kosong = true,
                            judulKosong = "Riwayat terjemahan kosong",
                            deskripsiKosong = "Hasil terjemahan yang Anda simpan dari ISYARA LIVE akan muncul di sini."
                        ) {}
                    }
                } else {
                    items(riwayatTerjemahan, key = { it.id }) { r ->
                        KartuIsyara {
                            Text(r.teksKalimat, style = MaterialTheme.typography.titleMedium)
                            Text("Glos: ${r.teksGlos}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Keyakinan ${(r.rataConfidence * 100).toInt()}% | ${r.sumberLayar}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                if (daftarVideo.isEmpty()) {
                    item {
                        TampilanStatusData(
                            sedangMemuat = false,
                            pesanGalat = null,
                            kosong = true,
                            judulKosong = "Belum ada video tersimpan",
                            deskripsiKosong = "Gunakan Video Studio untuk merekam pesan bahasa isyarat bersubtitle."
                        ) {}
                    }
                } else {
                    items(daftarVideo, key = { it.id }) { v ->
                        KartuIsyara {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(v.judul, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${v.lebar}x${v.tinggi} | ${v.durasiMs / 1000} detik",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onHapusVideo(v.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus video ${v.judul}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

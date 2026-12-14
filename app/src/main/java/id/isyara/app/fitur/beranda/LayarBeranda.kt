package id.isyara.app.fitur.beranda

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.isyara.app.domain.model.MateriBelajar
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.model.RiwayatTerjemahan
import id.isyara.app.domain.usecase.HitungRekomendasiBelajarUseCase
import id.isyara.app.inti.desain.JenisStatusLabel
import id.isyara.app.inti.desain.JudulBagianIsyara
import id.isyara.app.inti.desain.KartuIsyara
import id.isyara.app.inti.desain.LencanaStatusIsyara
import id.isyara.app.inti.desain.TombolSekunderIsyara
import id.isyara.app.inti.desain.TombolUtamaIsyara

/**
 * Halaman beranda dengan satu titik fokus rekomendasi belajar, akses cepat kamera komunikasi,
 * dan ringkasan progres nyata dari penyimpanan luring.
 */
@Composable
fun LayarBeranda(
    preferensi: PreferensiPengguna,
    daftarMateri: List<MateriBelajar>,
    riwayatTerjemahan: List<RiwayatTerjemahan>,
    onBukaDetailMateri: (String) -> Unit,
    onBukaIsyaraLive: () -> Unit,
    onBukaVideoStudio: () -> Unit,
    onBukaLatihanAi: () -> Unit,
    onBukaKuisPemula: () -> Unit,
    onBukaAksesibilitas: () -> Unit,
    onBukaRiwayat: () -> Unit,
    onBukaPengelolaLuring: () -> Unit,
    onBukaProgres: () -> Unit
) {
    val materiSesuaiBahasa = daftarMateri.filter { it.bahasaIsyarat == preferensi.bahasaAktif }
    val jumlahSelesai = materiSesuaiBahasa.count { it.sudahSelesai }
    val totalMateri = materiSesuaiBahasa.size.coerceAtLeast(1)
    val materiRekomendasi = HitungRekomendasiBelajarUseCase().invoke(daftarMateri, preferensi.bahasaAktif)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${preferensi.namaPengguna}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Mode aktif: ${preferensi.bahasaAktif.namaTampil} (Luring)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LencanaStatusIsyara(
                    teks = "Lv.${preferensi.levelSaatIni} | ${preferensi.totalXp} XP",
                    jenis = JenisStatusLabel.INFO
                )
            }
        }

        // Titik Fokus Utama: Kartu Rekomendasi Pembelajaran Berikutnya
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LencanaStatusIsyara(
                        teks = if (materiRekomendasi?.sudahSelesai == true) "Ulasan Materi" else "Lanjutkan Materi",
                        jenis = JenisStatusLabel.SUKSES
                    )
                    Text(
                        text = materiRekomendasi?.judul ?: "Menyiapkan kurikulum BISINDO...",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = materiRekomendasi?.tujuanPembelajaran
                            ?: "Semua materi dan kamus berjalan langsung tanpa internet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { jumlahSelesai.toFloat() / totalMateri.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$jumlahSelesai dari $totalMateri materi selesai | Streak ${preferensi.streakHari} hari",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (materiRekomendasi != null) {
                        TombolUtamaIsyara(
                            teks = "Pelajari Sekarang",
                            ikon = Icons.Rounded.PlayArrow,
                            onClick = { onBukaDetailMateri(materiRekomendasi.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Akses Cepat Komunikasi Tuli (ISYARA LIVE & Video Studio)
        item {
            JudulBagianIsyara(
                judul = "Alat Komunikasi Kamera",
                subjudul = "Terjemahan lokal real-time dan rekaman video bersubtitle."
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KartuIsyara(
                    onClick = onBukaIsyaraLive,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ISYARA LIVE", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Terjemahkan alfabet A-Z & 10 kata inti BISINDO secara luring.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                KartuIsyara(
                    onClick = onBukaVideoStudio,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Video Studio", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Rekam video isyarat dengan subtitle suntingan & ekspor MP4.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Jalur Pintas Latihan & Aksesibilitas
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TombolSekunderIsyara(
                    teks = "Latihan AI",
                    ikon = Icons.Rounded.CameraAlt,
                    onClick = onBukaLatihanAi,
                    modifier = Modifier.weight(1f)
                )
                TombolSekunderIsyara(
                    teks = "Progres & XP",
                    ikon = Icons.Rounded.Quiz,
                    onClick = onBukaProgres,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TombolSekunderIsyara(
                    teks = "Kuis Cepat",
                    ikon = Icons.Rounded.Quiz,
                    onClick = onBukaKuisPemula,
                    modifier = Modifier.weight(1f)
                )
                TombolSekunderIsyara(
                    teks = "Aksesibilitas",
                    ikon = Icons.Rounded.AccessibilityNew,
                    onClick = onBukaAksesibilitas,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            TombolSekunderIsyara(
                teks = "Pengelola Paket & Model Luring",
                ikon = Icons.Rounded.Storage,
                onClick = onBukaPengelolaLuring,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Aktivitas Terbaru Terjemahan
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                JudulBagianIsyara(
                    judul = "Aktivitas Komunikasi Terakhir",
                    modifier = Modifier.weight(1f)
                )
                TombolSekunderIsyara(
                    teks = "Semua",
                    ikon = Icons.Rounded.History,
                    onClick = onBukaRiwayat
                )
            }
        }

        if (riwayatTerjemahan.isEmpty()) {
            item {
                KartuIsyara {
                    Text("Belum ada sesi terjemahan tersimpan.", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Buka ISYARA LIVE atau Video Studio dan tekan Simpan untuk mencatat hasil terjemahan lokal Anda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(riwayatTerjemahan.take(3)) { itemRiwayat ->
                KartuIsyara {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(itemRiwayat.teksKalimat, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${(itemRiwayat.rataConfidence * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        "Glos: ${itemRiwayat.teksGlos} (${itemRiwayat.sumberLayar})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

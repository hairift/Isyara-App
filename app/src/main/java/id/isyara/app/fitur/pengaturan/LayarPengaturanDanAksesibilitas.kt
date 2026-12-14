package id.isyara.app.fitur.pengaturan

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.ModeButaWarna
import id.isyara.app.domain.model.ModeTema
import id.isyara.app.domain.model.PaketLuring
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.inti.desain.JenisStatusLabel
import id.isyara.app.inti.desain.JudulBagianIsyara
import id.isyara.app.inti.desain.KartuIsyara
import id.isyara.app.inti.desain.LencanaStatusIsyara
import id.isyara.app.inti.desain.TombolSekunderIsyara
import id.isyara.app.inti.desain.TombolUtamaIsyara

/**
 * Halaman pengaturan aksesibilitas lengkap: tema kontras tinggi, mode buta warna, skala teks dinamis,
 * pengurangan animasi, getar haptik non-audio, dan overlay landmark kamera.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarAksesibilitas(
    preferensi: PreferensiPengguna,
    onKembali: () -> Unit,
    onUbahTema: (ModeTema) -> Unit,
    onUbahButaWarna: (ModeButaWarna) -> Unit,
    onUbahSkalaTeks: (Float) -> Unit,
    onUbahKurangiAnimasi: (Boolean) -> Unit,
    onUbahGetar: (Boolean) -> Unit,
    onUbahOverlayLandmark: (Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Aksesibilitas") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                KartuIsyara {
                    Text("Pratinjau Indikator Ramah Buta Warna", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LencanaStatusIsyara("Berhasil", JenisStatusLabel.SUKSES)
                        LencanaStatusIsyara("Perlu Cek", JenisStatusLabel.PERINGATAN)
                        LencanaStatusIsyara("Gagal", JenisStatusLabel.GALAT)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Setiap status memadukan ikon, teks, dan warna sehingga tidak pernah bergantung pada warna saja.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                KartuIsyara {
                    Text("Tema dan Kontras Tampilan", style = MaterialTheme.typography.titleMedium)
                    ModeTema.entries.forEach { mode ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.bodyLarge)
                            RadioButton(
                                selected = preferensi.modeTema == mode,
                                onClick = { onUbahTema(mode) }
                            )
                        }
                    }
                }
            }

            item {
                KartuIsyara {
                    Text("Mode Buta Warna", style = MaterialTheme.typography.titleMedium)
                    ModeButaWarna.entries.forEach { mode ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.bodyMedium)
                            RadioButton(
                                selected = preferensi.modeButaWarna == mode,
                                onClick = { onUbahButaWarna(mode) }
                            )
                        }
                    }
                }
            }

            item {
                KartuIsyara {
                    Text("Skala Ukuran Teks: ${(preferensi.skalaTeks * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = preferensi.skalaTeks,
                        onValueChange = onUbahSkalaTeks,
                        valueRange = 0.9f..1.5f,
                        steps = 5
                    )
                    BarisSaklar(
                        judul = "Kurangi Animasi Gerakan",
                        deskripsi = "Membatasi efek gerak antarmuka demi kenyamanan visual.",
                        aktif = preferensi.kurangiAnimasi,
                        onUbah = onUbahKurangiAnimasi
                    )
                    BarisSaklar(
                        judul = "Umpan Balik Haptik (Getar)",
                        deskripsi = "Memberi getaran singkat saat latihan gestur berhasil tanpa memerlukan suara.",
                        aktif = preferensi.umpanBalikGetar,
                        onUbah = onUbahGetar
                    )
                    BarisSaklar(
                        judul = "Tampilkan Kerangka Landmark Kamera",
                        deskripsi = "Menampilkan titik sendi jari dan panduan bingkai di layar kamera.",
                        aktif = preferensi.tampilkanOverlayLandmark,
                        onUbah = onUbahOverlayLandmark
                    )
                }
            }
        }
    }
}

/**
 * Halaman pengelolaan model AI, basis data lokal, serta verifikasi integritas paket luring.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarPengelolaLuring(
    daftarPaket: List<PaketLuring>,
    onKembali: () -> Unit,
    onVerifikasiPaket: () -> Unit
) {
    var statusPesan by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengelola Paket Luring") },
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
                TombolUtamaIsyara(
                    teks = "Verifikasi Integritas Model Lokal",
                    ikon = Icons.Rounded.Refresh,
                    onClick = {
                        onVerifikasiPaket()
                        statusPesan = "Pemeriksaan aset model luring dijadwalkan di perangkat."
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            statusPesan?.let { pesan ->
                item { LencanaStatusIsyara(teks = pesan, jenis = JenisStatusLabel.INFO) }
            }
            items(daftarPaket, key = { it.id }) { paket ->
                KartuIsyara {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(paket.namaPaket, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        LencanaStatusIsyara(
                            teks = if (paket.terpasang) "Terpasang" else "Belum Ada",
                            jenis = if (paket.terpasang) JenisStatusLabel.SUKSES else JenisStatusLabel.GALAT
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${paket.jenis} | Versi ${paket.versi}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Lisensi: ${paket.statusLisensi}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Halaman pengaturan umum, pilihan bahasa isyarat, privasi kamera, dan penghapusan data pengguna.
 */
@Composable
fun LayarPengaturan(
    preferensi: PreferensiPengguna,
    onUbahBahasa: (BahasaIsyarat) -> Unit,
    onUbahSimpanRiwayat: (Boolean) -> Unit,
    onBukaAksesibilitas: () -> Unit,
    onBukaPengelolaLuring: () -> Unit,
    onBukaRiwayat: () -> Unit,
    onBukaProgres: () -> Unit,
    onHapusSemuaData: () -> Unit
) {
    var tampilDialogHapus by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            JudulBagianIsyara(
                judul = "Pengaturan & Privasi",
                subjudul = "Kendali penuh atas aksesibilitas, bahasa isyarat, dan data lokal Anda."
            )
        }

        item {
            KartuIsyara {
                Text("Bahasa Isyarat Aktif", style = MaterialTheme.typography.titleMedium)
                BahasaIsyarat.entries.forEach { b ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.namaTampil, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                b.deskripsiSingkat,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RadioButton(
                            selected = preferensi.bahasaAktif == b,
                            onClick = { onUbahBahasa(b) }
                        )
                    }
                }
            }
        }

        item {
            KartuIsyara {
                Text("Privasi dan Penyimpanan Lokal", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                BarisSaklar(
                    judul = "Simpan Riwayat Terjemahan Secara Manual",
                    deskripsi = "Frame kamera tidak pernah direkam atau dikirim keluar perangkat. Hanya teks yang Anda simpan yang dicatat di SQLite.",
                    aktif = preferensi.simpanRiwayatOtomatis,
                    onUbah = onUbahSimpanRiwayat
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolSekunderIsyara(
                    teks = "Pengaturan Aksesibilitas Lengkap",
                    ikon = Icons.Rounded.AccessibilityNew,
                    onClick = onBukaAksesibilitas,
                    modifier = Modifier.fillMaxWidth()
                )
                TombolSekunderIsyara(
                    teks = "Pengelola Paket & Model Luring",
                    ikon = Icons.Rounded.Storage,
                    onClick = onBukaPengelolaLuring,
                    modifier = Modifier.fillMaxWidth()
                )
                TombolSekunderIsyara(
                    teks = "Progres, Level & Pencapaian",
                    ikon = Icons.Rounded.History,
                    onClick = onBukaProgres,
                    modifier = Modifier.fillMaxWidth()
                )
                TombolSekunderIsyara(
                    teks = "Riwayat Terjemahan & Video Studio",
                    ikon = Icons.Rounded.History,
                    onClick = onBukaRiwayat,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            KartuIsyara {
                Text("Tentang & Kepemilikan Proyek", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "ISYARA dikembangkan oleh Muhammad Arif Triyana (hairift@gmail.com). Kode aplikasi berlisensi MIT, sedangkan bobot model kata dinamis mengikuti lisensi dataset asal CC BY-NC 4.0.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                TombolSekunderIsyara(
                    teks = "Hapus Semua Data & Progres Lokal",
                    ikon = Icons.Rounded.DeleteForever,
                    onClick = { tampilDialogHapus = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (tampilDialogHapus) {
        AlertDialog(
            onDismissRequest = { tampilDialogHapus = false },
            title = { Text("Hapus Seluruh Data Lokal?") },
            text = {
                Text("Tindakan ini akan menghapus riwayat pencarian, riwayat terjemahan, nilai kuis, pencapaian, serta progres materi Anda secara permanen dari perangkat.")
            },
            confirmButton = {
                TombolUtamaIsyara(
                    teks = "Ya, Hapus Semua",
                    onClick = {
                        tampilDialogHapus = false
                        onHapusSemuaData()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogHapus = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun BarisSaklar(
    judul: String,
    deskripsi: String,
    aktif: Boolean,
    onUbah: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(judul, style = MaterialTheme.typography.bodyLarge)
            Text(deskripsi, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = aktif, onCheckedChange = onUbah)
    }
}

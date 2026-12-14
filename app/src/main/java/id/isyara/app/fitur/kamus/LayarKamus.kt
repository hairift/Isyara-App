package id.isyara.app.fitur.kamus

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.isyara.app.domain.model.EntriKamus
import id.isyara.app.domain.model.KategoriIsyarat
import id.isyara.app.inti.desain.JenisStatusLabel
import id.isyara.app.inti.desain.JudulBagianIsyara
import id.isyara.app.inti.desain.KartuAnimasiGerakanIsyarat
import id.isyara.app.inti.desain.KartuIsyara
import id.isyara.app.inti.desain.LencanaStatusIsyara
import id.isyara.app.inti.desain.TampilanStatusData
import id.isyara.app.inti.desain.TombolUtamaIsyara

/**
 * Kamus bahasa isyarat luring lengkap dengan pencarian, filter kategori, favorit,
 * riwayat pencarian, serta detail variasi isyarat dan latihan kamera.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayarKamus(
    kueri: String,
    daftarEntri: List<EntriKamus>,
    riwayatPencarian: List<String>,
    onUbahKueri: (String) -> Unit,
    onSimpanPencarian: (String) -> Unit,
    onBersihkanRiwayat: () -> Unit,
    onUbahFavorit: (String, Boolean) -> Unit,
    onLatihDiKamera: (String, String) -> Unit,
    kurangiAnimasi: Boolean = false
) {
    var kategoriPilihan by remember { mutableStateOf<String>("SEMUA") }
    var entriDipilih by remember { mutableStateOf<EntriKamus?>(null) }

    val daftarTersaring = daftarEntri.filter { entri ->
        when (kategoriPilihan) {
            "SEMUA" -> true
            "FAVORIT" -> entri.favorit
            "MODEL_AI" -> entri.kodeModelDidukung != null
            else -> entri.kategori.name == kategoriPilihan
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            JudulBagianIsyara(
                judul = "Kamus Isyarat Luring",
                subjudul = "${daftarEntri.size} entri tersedia lokal tanpa internet."
            )
        }

        item {
            OutlinedTextField(
                value = kueri,
                onValueChange = onUbahKueri,
                label = { Text("Cari kata, huruf, atau arti") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (kueri.isNotEmpty()) {
                        IconButton(onClick = { onUbahKueri("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Hapus kata pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (riwayatPencarian.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Riwayat Pencarian", style = MaterialTheme.typography.labelLarge)
                    IconButton(onClick = onBersihkanRiwayat) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Bersihkan riwayat pencarian")
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    riwayatPencarian.take(6).forEach { kataLalu ->
                        FilterChip(
                            selected = kueri == kataLalu,
                            onClick = { onUbahKueri(kataLalu) },
                            label = { Text(kataLalu) }
                        )
                    }
                }
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = kategoriPilihan == "SEMUA",
                    onClick = { kategoriPilihan = "SEMUA" },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = kategoriPilihan == "FAVORIT",
                    onClick = { kategoriPilihan = "FAVORIT" },
                    label = { Text("Favorit") }
                )
                FilterChip(
                    selected = kategoriPilihan == "MODEL_AI",
                    onClick = { kategoriPilihan = "MODEL_AI" },
                    label = { Text("Didukung Kamera AI") }
                )
                listOf(
                    KategoriIsyarat.ALFABET,
                    KategoriIsyarat.SALAM,
                    KategoriIsyarat.PENDIDIKAN,
                    KategoriIsyarat.PERCAKAPAN
                ).forEach { kat ->
                    FilterChip(
                        selected = kategoriPilihan == kat.name,
                        onClick = { kategoriPilihan = kat.name },
                        label = { Text(kat.label) }
                    )
                }
            }
        }

        if (daftarTersaring.isEmpty()) {
            item {
                TampilanStatusData(
                    sedangMemuat = false,
                    pesanGalat = null,
                    kosong = true,
                    judulKosong = "Kata tidak ditemukan di kamus",
                    deskripsiKosong = "Coba kata kunci lain seperti 'BELAJAR', 'MAAF', atau huruf 'A'."
                ) {}
            }
        } else {
            items(daftarTersaring, key = { it.id }) { entri ->
                KartuIsyara(
                    onClick = {
                        if (kueri.isNotBlank()) onSimpanPencarian(kueri)
                        entriDipilih = entri
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(entri.kata, style = MaterialTheme.typography.titleLarge)
                                LencanaStatusIsyara(
                                    teks = entri.bahasaIsyarat.namaTampil,
                                    jenis = JenisStatusLabel.INFO
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                entri.arti,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onUbahFavorit(entri.id, entri.favorit) }) {
                            Icon(
                                imageVector = if (entri.favorit) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (entri.favorit) "Hapus dari favorit" else "Simpan ke favorit",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LencanaStatusIsyara(
                        teks = if (entri.kodeModelDidukung != null) "Tersedia Latihan AI Kamera" else "Referensi Kamus Visual",
                        jenis = if (entri.kodeModelDidukung != null) JenisStatusLabel.SUKSES else JenisStatusLabel.PERINGATAN
                    )
                }
            }
        }
    }

    val aktif = entriDipilih
    if (aktif != null) {
        AlertDialog(
            onDismissRequest = { entriDipilih = null },
            title = { Text("${aktif.kata} (${aktif.bahasaIsyarat.namaTampil})") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(aktif.arti, style = MaterialTheme.typography.bodyLarge)
                    KartuAnimasiGerakanIsyarat(
                        kodeIsyarat = aktif.kodeModelDidukung ?: aktif.kata,
                        kurangiAnimasi = kurangiAnimasi,
                        tinggiKanvas = 175.dp,
                        tampilkanSumber = false
                    )
                    Text("Panduan Gerakan:", style = MaterialTheme.typography.titleMedium)
                    aktif.panduanVisual.forEachIndexed { idx, p ->
                        Text("${idx + 1}. $p", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Variasi & Catatan: ${aktif.variasiRegional}", style = MaterialTheme.typography.bodyMedium)
                    Text("Contoh: ${aktif.contohKalimat}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = {
                if (aktif.kodeModelDidukung != null && aktif.tipeModelDidukung != null) {
                    TombolUtamaIsyara(
                        teks = "Latih di Kamera",
                        ikon = Icons.Rounded.CameraAlt,
                        onClick = {
                            val target = aktif.kodeModelDidukung
                            val tipe = aktif.tipeModelDidukung.name
                            entriDipilih = null
                            onLatihDiKamera(target, tipe)
                        }
                    )
                } else {
                    TextButton(onClick = { entriDipilih = null }) {
                        Text("Tutup")
                    }
                }
            },
            dismissButton = {
                if (aktif.kodeModelDidukung != null) {
                    TextButton(onClick = { entriDipilih = null }) {
                        Text("Tutup")
                    }
                }
            }
        )
    }
}

package id.isyara.app.fitur.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.isyara.app.R
import id.isyara.app.domain.model.BahasaIsyarat
import id.isyara.app.domain.model.ModeButaWarna
import id.isyara.app.domain.model.ModeTema
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.inti.desain.JenisStatusLabel
import id.isyara.app.inti.desain.JudulBagianIsyara
import id.isyara.app.inti.desain.KartuIsyara
import id.isyara.app.inti.desain.LencanaStatusIsyara
import id.isyara.app.inti.desain.TombolSekunderIsyara
import id.isyara.app.inti.desain.TombolUtamaIsyara
import kotlinx.coroutines.delay

/**
 * Layar pembuka yang menampilkan logo resmi ISYARA dan memvalidasi status onboarding luring.
 */
@Composable
fun LayarSplash(
    sudahOnboarding: Boolean,
    onLanjutKeOnboarding: () -> Unit,
    onLanjutKeBeranda: () -> Unit
) {
    LaunchedEffect(sudahOnboarding) {
        delay(900L)
        if (sudahOnboarding) onLanjutKeBeranda() else onLanjutKeOnboarding()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_isyara_logo),
                contentDescription = "Logo ISYARA dua tangan terhubung gelombang komunikasi",
                modifier = Modifier.size(116.dp)
            )
            Text(
                text = "ISYARA",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Learn Sign. Connect Everyone.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            LencanaStatusIsyara(
                teks = "100% Luring & Privasi Lokal",
                jenis = JenisStatusLabel.INFO
            )
        }
    }
}

/**
 * Alur pengenalan awal aplikasi beserta pilihan bahasa isyarat dan penyesuaian aksesibilitas.
 */
@Composable
fun LayarOnboarding(
    preferensiSaatIni: PreferensiPengguna,
    onUbahModeTema: (ModeTema) -> Unit,
    onUbahModeButaWarna: (ModeButaWarna) -> Unit,
    onUbahSkalaTeks: (Float) -> Unit,
    onUbahGetar: (Boolean) -> Unit,
    onSelesaiOnboarding: (BahasaIsyarat, String) -> Unit
) {
    var langkah by remember { mutableStateOf(1) }
    var bahasaPilihan by remember { mutableStateOf(preferensiSaatIni.bahasaAktif) }
    var namaPanggilan by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_isyara_logo),
                contentDescription = "Logo ISYARA",
                modifier = Modifier.size(44.dp)
            )
            LencanaStatusIsyara(
                teks = "Langkah $langkah dari 3",
                jenis = JenisStatusLabel.INFO
            )
        }

        when (langkah) {
            1 -> {
                Text(
                    text = "Komunikasi Inklusif dan Pembelajaran Bahasa Isyarat",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "ISYARA dirancang untuk pengguna Tuli, keluarga, pendidik, dan masyarakat umum agar belajar serta berkomunikasi langsung di perangkat tanpa koneksi internet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                KartuIsyara {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Pemrosesan Kamera Lokal", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "MediaPipe dan LiteRT berjalan di gawai Anda. Tidak ada video kamera yang dikirim ke server.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                KartuIsyara {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Transparan atas Kemampuan AI", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "ISYARA v1 mendukung 26 huruf alfabet BISINDO dan 10 kata dinamis teruji. Prediksi ragu akan ditandai secara jujur.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            2 -> {
                JudulBagianIsyara(
                    judul = "Pilih Bahasa Isyarat dan Nama Panggilan",
                    subjudul = "BISINDO dan SIBI dipisahkan secara tegas pada kurikulum serta model AI."
                )

                BahasaIsyarat.entries.forEach { bahasa ->
                    val dipilih = bahasaPilihan == bahasa
                    KartuIsyara(
                        warnaLatar = if (dipilih) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        onClick = { bahasaPilihan = bahasa }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(bahasa.namaTampil, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        bahasa.deskripsiSingkat,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            RadioButton(selected = dipilih, onClick = { bahasaPilihan = bahasa })
                        }
                    }
                }

                OutlinedTextField(
                    value = namaPanggilan,
                    onValueChange = { namaPanggilan = it },
                    label = { Text("Nama Panggilan (Opsional, disimpan lokal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {
                JudulBagianIsyara(
                    judul = "Sesuaikan Kenyamanan Visual Anda",
                    subjudul = "Pengaturan aksesibilitas ini dapat diubah kapan saja melalui tab Pengaturan."
                )

                KartuIsyara {
                    Text("Mode Tampilan & Kontras", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    ModeTema.entries.forEach { mode ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.bodyLarge)
                            RadioButton(
                                selected = preferensiSaatIni.modeTema == mode,
                                onClick = { onUbahModeTema(mode) }
                            )
                        }
                    }
                }

                KartuIsyara {
                    Text("Skala Ukuran Teks: ${(preferensiSaatIni.skalaTeks * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = preferensiSaatIni.skalaTeks,
                        onValueChange = onUbahSkalaTeks,
                        valueRange = 0.9f..1.5f,
                        steps = 5
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Umpan Balik Getar (Haptik)", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Pengganti notifikasi suara saat target gerakan tercapai.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = preferensiSaatIni.umpanBalikGetar,
                            onCheckedChange = onUbahGetar
                        )
                    }
                }

                KartuIsyara {
                    Text("Mode Ramah Buta Warna", style = MaterialTheme.typography.titleMedium)
                    ModeButaWarna.entries.forEach { mode ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.bodyMedium)
                            RadioButton(
                                selected = preferensiSaatIni.modeButaWarna == mode,
                                onClick = { onUbahModeButaWarna(mode) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (langkah > 1) {
                TombolSekunderIsyara(
                    teks = "Kembali",
                    onClick = { langkah-- },
                    modifier = Modifier.weight(1f)
                )
            }
            TombolUtamaIsyara(
                teks = if (langkah < 3) "Lanjutkan" else "Masuk ke ISYARA",
                ikon = if (langkah == 3) Icons.Rounded.CheckCircle else null,
                onClick = {
                    if (langkah < 3) langkah++ else onSelesaiOnboarding(bahasaPilihan, namaPanggilan)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

package id.isyara.app.fitur.kamera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.model.RekamanVideoStudio
import id.isyara.app.inti.desain.JenisStatusLabel
import id.isyara.app.inti.desain.KartuIsyara
import id.isyara.app.inti.desain.LencanaStatusIsyara
import id.isyara.app.inti.desain.TombolSekunderIsyara
import id.isyara.app.inti.desain.TombolUtamaIsyara
import id.isyara.app.inti.kamera.PengelolaKamera
import id.isyara.app.inti.media.GayaSubtitleVideo
import java.io.File
import java.util.Locale

/**
 * Video Studio (Sign to Video): merekam video komunikasi bahasa isyarat dengan subtitle langsung,
 * penyuntingan teks & gaya subtitle, pratinjau pemutaran, ekspor MP4 lokal, serta berbagi ke aplikasi lain.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LayarVideoStudio(
    statusUi: StatusUiKameraAi,
    preferensi: PreferensiPengguna,
    daftarRekaman: List<RekamanVideoStudio>,
    onKembali: () -> Unit,
    onBalikKamera: () -> Unit,
    onAturKualitasFullHd: (Boolean) -> Unit,
    onUbahTeksSubtitle: (String) -> Unit,
    onUbahGayaSubtitle: (GayaSubtitleVideo) -> Unit,
    onMulaiRekam: (PengelolaKamera, Boolean, Boolean) -> Unit,
    onJedaAtauLanjutRekam: () -> Unit,
    onHentikanRekam: () -> Unit,
    onEksporMp4: () -> Unit,
    onBuatIntentBagikan: () -> android.content.Intent?,
    onPerbaruiFlash: (Boolean, Boolean) -> Unit,
    analisisFrame: (android.graphics.Bitmap, Int, Boolean, Float) -> Unit
) {
    val konteks = LocalContext.current
    var pengelolaKameraAktif by remember { mutableStateOf<PengelolaKamera?>(null) }
    var aktifkanHitungMundur by remember { mutableStateOf(true) }
    var rekamDenganAudio by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(konteks, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var berkasPratinjau by remember { mutableStateOf<File?>(null) }

    val izinAudioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan -> rekamDenganAudio = diizinkan }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Video Studio Luring") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val kamera = pengelolaKameraAktif ?: return@IconButton
                        val targetNyala = !statusUi.flashAktif
                        val berhasil = kamera.aturFlash(targetNyala)
                        onPerbaruiFlash(if (berhasil) targetNyala else false, kamera.dukungFlash())
                    }) {
                        Icon(
                            imageVector = if (statusUi.flashAktif) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                            contentDescription = "Lampu kilat kamera"
                        )
                    }
                    IconButton(onClick = onBalikKamera) {
                        Icon(Icons.Rounded.Cameraswitch, contentDescription = "Putar kamera")
                    }
                }
            )
        }
    ) { padding ->
        GerbangIzinKamera(
            judulAlasan = "Video Studio memerlukan izin kamera untuk merekam video bahasa isyarat dan menghasilkan subtitle."
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) {
                    PratinjauKameraDenganOverlay(
                        kameraDepan = statusUi.kameraDepan,
                        tampilkanOverlay = preferensi.tampilkanOverlayLandmark,
                        statusPelacakan = statusUi.statusPelacakan,
                        aktifkanRekamVideo = true,
                        kualitasFullHd = statusUi.kualitasFullHd,
                        onPengelolaSiap = {
                            pengelolaKameraAktif = it
                            onPerbaruiFlash(statusUi.flashAktif, it.dukungFlash())
                        },
                        analisisFrame = analisisFrame,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (statusUi.hitungMundurDetik > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x88000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${statusUi.hitungMundurDetik}",
                                color = Color.White,
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (statusUi.sedangMerekam) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFB91C1C),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            val detik = statusUi.durasiRekamMs / 1000
                            val format = String.format(Locale.US, "%02d:%02d", detik / 60, detik % 60)
                            Text(
                                text = if (statusUi.rekamanDijeda) "JEDA $format" else "REKAM $format",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Pratinjau subtitle langsung sesuai posisi, warna, dan ukuran pilihan pengguna
                    val teksOverlay = statusUi.teksSubtitleStudio.ifBlank {
                        statusUi.prediksiTerakhir?.labelTampil ?: "Subtitle langsung muncul di sini"
                    }
                    Surface(
                        color = Color(statusUi.gayaSubtitle.warnaLatarArgb),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(if (statusUi.gayaSubtitle.posisiBawah) Alignment.BottomCenter else Alignment.TopCenter)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = teksOverlay,
                            color = Color(statusUi.gayaSubtitle.warnaTeksArgb),
                            fontSize = statusUi.gayaSubtitle.ukuranTeksSp.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Pengaturan Pra-Rekam
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !statusUi.kualitasFullHd,
                        onClick = { onAturKualitasFullHd(false) },
                        label = { Text("HD 720p") },
                        enabled = !statusUi.sedangMerekam
                    )
                    FilterChip(
                        selected = statusUi.kualitasFullHd,
                        onClick = { onAturKualitasFullHd(true) },
                        label = { Text("Full HD 1080p") },
                        enabled = !statusUi.sedangMerekam
                    )
                    FilterChip(
                        selected = aktifkanHitungMundur,
                        onClick = { aktifkanHitungMundur = !aktifkanHitungMundur },
                        label = { Text("Hitung Mundur 3d") },
                        enabled = !statusUi.sedangMerekam
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sertakan Audio Mikrofon (Opsional)", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = rekamDenganAudio,
                        enabled = !statusUi.sedangMerekam,
                        onCheckedChange = { aktif ->
                            if (aktif && ContextCompat.checkSelfPermission(konteks, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                                izinAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                rekamDenganAudio = aktif
                            }
                        }
                    )
                }

                // Tombol Kontrol Perekaman
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!statusUi.sedangMerekam) {
                        TombolUtamaIsyara(
                            teks = "Mulai Rekam",
                            ikon = Icons.Rounded.FiberManualRecord,
                            aktif = pengelolaKameraAktif != null && statusUi.hitungMundurDetik == 0,
                            onClick = {
                                pengelolaKameraAktif?.let {
                                    onMulaiRekam(it, aktifkanHitungMundur, rekamDenganAudio)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        TombolSekunderIsyara(
                            teks = if (statusUi.rekamanDijeda) "Lanjut" else "Jeda",
                            ikon = if (statusUi.rekamanDijeda) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            onClick = onJedaAtauLanjutRekam,
                            modifier = Modifier.weight(1f)
                        )
                        TombolUtamaIsyara(
                            teks = "Selesai Rekam",
                            ikon = Icons.Rounded.Stop,
                            onClick = onHentikanRekam,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                statusUi.pesanStatusStudio?.let { pesan ->
                    LencanaStatusIsyara(teks = pesan, jenis = JenisStatusLabel.INFO)
                }

                // Sunting & Kustomisasi Subtitle Sebelum Ekspor
                KartuIsyara {
                    Text("Sunting Subtitle dan Tampilan", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = statusUi.teksSubtitleStudio,
                        onValueChange = onUbahTeksSubtitle,
                        label = { Text("Teks Subtitle Video (bisa disunting manual)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = statusUi.gayaSubtitle.posisiBawah,
                            onClick = { onUbahGayaSubtitle(statusUi.gayaSubtitle.copy(posisiBawah = true)) },
                            label = { Text("Posisi Bawah") }
                        )
                        FilterChip(
                            selected = !statusUi.gayaSubtitle.posisiBawah,
                            onClick = { onUbahGayaSubtitle(statusUi.gayaSubtitle.copy(posisiBawah = false)) },
                            label = { Text("Posisi Atas") }
                        )
                        FilterChip(
                            selected = statusUi.gayaSubtitle.warnaLatarArgb == AndroidColor.argb(200, 11, 31, 58),
                            onClick = {
                                onUbahGayaSubtitle(
                                    statusUi.gayaSubtitle.copy(
                                        warnaTeksArgb = AndroidColor.WHITE,
                                        warnaLatarArgb = AndroidColor.argb(200, 11, 31, 58)
                                    )
                                )
                            },
                            label = { Text("Latar Navy") }
                        )
                        FilterChip(
                            selected = statusUi.gayaSubtitle.warnaLatarArgb == AndroidColor.argb(220, 0, 0, 0),
                            onClick = {
                                onUbahGayaSubtitle(
                                    statusUi.gayaSubtitle.copy(
                                        warnaTeksArgb = AndroidColor.YELLOW,
                                        warnaLatarArgb = AndroidColor.argb(220, 0, 0, 0)
                                    )
                                )
                            },
                            label = { Text("Kuning Kontras") }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Ukuran Subtitle: ${statusUi.gayaSubtitle.ukuranTeksSp.toInt()} sp", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = statusUi.gayaSubtitle.ukuranTeksSp,
                        onValueChange = { onUbahGayaSubtitle(statusUi.gayaSubtitle.copy(ukuranTeksSp = it)) },
                        valueRange = 14f..30f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TombolUtamaIsyara(
                            teks = if (statusUi.sedangMengekspor) "Memproses MP4..." else "Ekspor MP4",
                            ikon = Icons.Rounded.MovieCreation,
                            aktif = statusUi.berkasMentahTerakhir != null && !statusUi.sedangMengekspor && !statusUi.sedangMerekam,
                            onClick = onEksporMp4,
                            modifier = Modifier.weight(1f)
                        )
                        TombolSekunderIsyara(
                            teks = "Putar Hasil",
                            ikon = Icons.Rounded.PlayArrow,
                            aktif = statusUi.berkasEksporTerakhir != null || statusUi.berkasMentahTerakhir != null,
                            onClick = {
                                berkasPratinjau = statusUi.berkasEksporTerakhir ?: statusUi.berkasMentahTerakhir
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (statusUi.sedangMengekspor) {
                        Spacer(modifier = Modifier.height(8.dp))
                        CircularProgressIndicator()
                    }
                    if (statusUi.berkasEksporTerakhir != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TombolSekunderIsyara(
                            teks = "Bagikan Video MP4",
                            ikon = Icons.Rounded.Share,
                            onClick = {
                                onBuatIntentBagikan()?.let { intent ->
                                    konteks.startActivity(android.content.Intent.createChooser(intent, "Bagikan Video Komunikasi ISYARA"))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Pratinjau Video MP4 dengan ExoPlayer lokal
                val videoAktif = berkasPratinjau
                if (videoAktif != null && videoAktif.exists()) {
                    PemutarVideoLokal(berkasMp4 = videoAktif)
                }

                if (daftarRekaman.isNotEmpty()) {
                    Text("Rekaman Tersimpan (${daftarRekaman.size})", style = MaterialTheme.typography.titleMedium)
                    daftarRekaman.take(5).forEach { item ->
                        KartuIsyara(onClick = { berkasPratinjau = File(item.jalurBerkasMp4) }) {
                            Text(item.judul, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Resolusi ${item.lebar}x${item.tinggi} | Durasi ${item.durasiMs / 1000}d",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PemutarVideoLokal(berkasMp4: File) {
    val konteks = LocalContext.current
    val pemutar = remember(berkasMp4.absolutePath) {
        ExoPlayer.Builder(konteks).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(berkasMp4)))
            prepare()
        }
    }

    DisposableEffect(pemutar) {
        onDispose { pemutar.release() }
    }

    KartuIsyara {
        Text("Pratinjau Hasil Video", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply { player = pemutar }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )
    }
}

package id.isyara.app.fitur.kamera

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Videocam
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.isyara.app.domain.model.PreferensiPengguna
import id.isyara.app.domain.model.StatusPelacakanKamera
import id.isyara.app.domain.model.TipeModelAi
import id.isyara.app.inti.desain.IndikatorKeyakinanAi
import id.isyara.app.inti.desain.JenisStatusLabel
import id.isyara.app.inti.desain.KartuAnimasiGerakanIsyarat
import id.isyara.app.inti.desain.KartuIsyara
import id.isyara.app.inti.desain.LencanaStatusIsyara
import id.isyara.app.inti.desain.TombolSekunderIsyara
import id.isyara.app.inti.desain.TombolUtamaIsyara
import id.isyara.app.inti.kamera.PengelolaKamera

/**
 * Pembungkus izin kamera lokal beserta pratinjau CameraX dan overlay kerangka landmark MediaPipe.
 */
@Composable
fun GerbangIzinKamera(
    judulAlasan: String,
    kontenKamera: @Composable () -> Unit
) {
    val konteks = LocalContext.current
    var izinDiberikan by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(konteks, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val peluncurIzin = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { disetujui ->
        izinDiberikan = disetujui
    }

    LaunchedEffect(Unit) {
        if (!izinDiberikan) {
            peluncurIzin.launch(Manifest.permission.CAMERA)
        }
    }

    if (izinDiberikan) {
        kontenKamera()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KartuIsyara {
                LencanaStatusIsyara(teks = "Izin Kamera Diperlukan", jenis = JenisStatusLabel.PERINGATAN)
                Spacer(modifier = Modifier.height(10.dp))
                Text(judulAlasan, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Pemrosesan landmark berjalan sepenuhnya di perangkat Anda dan tidak pernah mengirimkan gambar ke jaringan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                TombolUtamaIsyara(
                    teks = "Izinkan Akses Kamera",
                    ikon = Icons.Rounded.CameraAlt,
                    onClick = { peluncurIzin.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Komponen pratinjau kamera CameraX disertai overlay kerangka landmark dan panduan aksesibilitas kamera.
 */
@Composable
fun PratinjauKameraDenganOverlay(
    kameraDepan: Boolean,
    tampilkanOverlay: Boolean,
    statusPelacakan: StatusPelacakanKamera,
    aktifkanRekamVideo: Boolean = false,
    kualitasFullHd: Boolean = false,
    onPengelolaSiap: (PengelolaKamera) -> Unit = {},
    analisisFrame: (android.graphics.Bitmap, Int, Boolean, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val konteks = LocalContext.current
    val pemilikSiklus = LocalLifecycleOwner.current
    val pengelolaKamera = remember { PengelolaKamera(konteks) }
    val previewView = remember {
        PreviewView(konteks).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(kameraDepan, aktifkanRekamVideo, kualitasFullHd) {
        val kualitas = if (kualitasFullHd) androidx.camera.video.Quality.FHD else androidx.camera.video.Quality.HD
        pengelolaKamera.ikatKamera(
            pemilikSiklus = pemilikSiklus,
            tampilanPreview = previewView,
            kameraDepan = kameraDepan,
            aktifkanRekamanVideo = aktifkanRekamVideo,
            kualitasVideo = kualitas,
            analisisFrame = analisisFrame
        )
        onPengelolaSiap(pengelolaKamera)
    }

    DisposableEffect(Unit) {
        onDispose {
            pengelolaKamera.lepaskan()
        }
    }

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .background(Color(0xFF071324))
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        if (tampilkanOverlay) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val imgW = statusPelacakan.lebarFrame.coerceAtLeast(1).toFloat()
                val imgH = statusPelacakan.tinggiFrame.coerceAtLeast(1).toFloat()
                val skala = maxOf(w / imgW, h / imgH)
                val offsetX = (w - imgW * skala) * 0.5f
                val offsetY = (h - imgH * skala) * 0.5f

                fun keOffset(x: Float, y: Float): Offset {
                    val xVisual = if (kameraDepan) 1f - x else x
                    return Offset(offsetX + xVisual * imgW * skala, offsetY + y * imgH * skala)
                }

                // Panduan area tengah bingkai agar posisi tangan tetap ideal.
                drawRect(
                    color = if (statusPelacakan.tanganDiDalamBingkai) Color(0x5538BDF8) else Color(0x99F59E0B),
                    topLeft = Offset(w * 0.08f, h * 0.12f),
                    size = androidx.compose.ui.geometry.Size(w * 0.84f, h * 0.76f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )

                fun gambarTangan(titik: List<Pair<Float, Float>>, warnaTitik: Color) {
                    if (titik.size < 21) return
                    val poinLayar = titik.map { keOffset(it.first, it.second) }
                    statusPelacakan.daftarKoneksiTangan.forEach { (a, b) ->
                        drawLine(
                            color = warnaTitik.copy(alpha = 0.9f),
                            start = poinLayar[a],
                            end = poinLayar[b],
                            strokeWidth = 5f
                        )
                    }
                    poinLayar.forEachIndexed { idx, offset ->
                        drawCircle(
                            color = Color.White,
                            radius = if (idx in setOf(0, 4, 8, 12, 16, 20)) 7.5f else 5.5f,
                            center = offset
                        )
                        drawCircle(
                            color = warnaTitik,
                            radius = if (idx in setOf(0, 4, 8, 12, 16, 20)) 5.5f else 4f,
                            center = offset
                        )
                    }
                }

                gambarTangan(statusPelacakan.titikTanganKiri, Color(0xFF38BDF8))
                gambarTangan(statusPelacakan.titikTanganKanan, Color(0xFF60A5FA))
                statusPelacakan.titikPoseAtas.forEach { (x, y) ->
                    drawCircle(color = Color(0xFFE2E8F0), radius = 6f, center = keOffset(x, y))
                }
            }
        }
    }
}

/**
 * Layar utama penerjemahan real-time ISYARA LIVE.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayarIsyaraLive(
    statusUi: StatusUiKameraAi,
    preferensi: PreferensiPengguna,
    onUbahMode: (TipeModelAi) -> Unit,
    onAlihJeda: () -> Unit,
    onBalikKamera: () -> Unit,
    onMulaiUlang: () -> Unit,
    onHapusTerakhir: () -> Unit,
    onSimpanRiwayat: () -> Unit,
    onBukaVideoStudio: () -> Unit,
    analisisFrame: (android.graphics.Bitmap, Int, Boolean, Float) -> Unit
) {
    val konteks = LocalContext.current
    var pesanSalin by remember { mutableStateOf<String?>(null) }
    var tampilPanduanGerak by remember { mutableStateOf(false) }
    var kodeContohDipilih by remember { mutableStateOf("SAYA") }

    GerbangIzinKamera(
        judulAlasan = "ISYARA LIVE membutuhkan akses kamera untuk membaca gestur bahasa isyarat secara langsung."
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pemilih mode AI & Status Pemrosesan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = statusUi.modeModel == TipeModelAi.DINAMIS_KATA,
                        onClick = { onUbahMode(TipeModelAi.DINAMIS_KATA) },
                        label = { Text("10 Kata BISINDO") }
                    )
                    FilterChip(
                        selected = statusUi.modeModel == TipeModelAi.STATIS_ALFABET,
                        onClick = { onUbahMode(TipeModelAi.STATIS_ALFABET) },
                        label = { Text("Alfabet A-Z") }
                    )
                }
                IconButton(onClick = onBalikKamera) {
                    Icon(Icons.Rounded.Cameraswitch, contentDescription = "Balik kamera depan atau belakang")
                }
            }

            // Preview Kamera + Indikator Status Pelacakan
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
            ) {
                PratinjauKameraDenganOverlay(
                    kameraDepan = statusUi.kameraDepan,
                    tampilkanOverlay = preferensi.tampilkanOverlayLandmark,
                    statusPelacakan = statusUi.statusPelacakan,
                    analisisFrame = analisisFrame,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xD9071324),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    val statusPelacak = statusUi.statusPelacakan.pelacakAktif
                    Text(
                        text = if (statusUi.sedangDijeda) "Dijeda" else "AI Luring | MediaPipe: $statusPelacak",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                // Subtitle sementara di bagian bawah preview kamera
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xE60B1F3A),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(10.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        val teksTampil = statusUi.kalimatTerangkai.ifBlank {
                            statusUi.prediksiTerakhir?.labelTampil
                                ?: "Menunggu deteksi gerakan tangan..."
                        }
                        Text(
                            text = teksTampil,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        statusUi.prediksiTerakhir?.let { p ->
                            Text(
                                text = if (p.yakin) {
                                    "Kata saat ini: ${p.labelTampil} (${(p.confidence * 100).toInt()}%)"
                                } else {
                                    "Prediksi belum pasti: ${p.labelTampil} (${(p.confidence * 100).toInt()}%)"
                                },
                                color = Color(0xFF93C5FD),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            // Panduan Aksesibilitas Kamera (Pencahayaan, Jarak, Tangan Terdeteksi)
            val jenisPanduan = when {
                statusUi.statusPelacakan.galatPelacak != null -> JenisStatusLabel.GALAT
                !statusUi.statusPelacakan.cahayaCukup -> JenisStatusLabel.GALAT
                !statusUi.statusPelacakan.tanganKiriTerdeteksi && !statusUi.statusPelacakan.tanganKananTerdeteksi -> JenisStatusLabel.PERINGATAN
                else -> JenisStatusLabel.SUKSES
            }
            LencanaStatusIsyara(
                teks = statusUi.statusPelacakan.pesanPanduan,
                jenis = jenisPanduan,
                modifier = Modifier.fillMaxWidth()
            )

            // Metrik Keyakinan & Kalimat Tersusun
            KartuIsyara {
                val p = statusUi.prediksiTerakhir
                if (p != null) {
                    IndikatorKeyakinanAi(confidence = p.confidence, yakin = p.yakin, latensiMs = p.latensiMs)
                } else {
                    Text(
                        text = "Belum ada inferensi model. Peragakan gerakan secara jelas di bingkai.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Susunan Kalimat Sementara", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = statusUi.kalimatTerangkai.ifBlank { "(Belum ada kata terfinalisasi)" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cakupan model v1: ${
                        if (statusUi.modeModel == TipeModelAi.DINAMIS_KATA) {
                            "APA, BELAJAR, HARI, MAAF, MAKAN, SAYA, SIAPA, TEMAN, TERIMA KASIH, TULI"
                        } else {
                            "Huruf BISINDO A sampai Z"
                        }
                    }",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Tombol Kontrol Lengkap (Tidak Ada Tombol Mati)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TombolUtamaIsyara(
                    teks = if (statusUi.sedangDijeda) "Lanjut" else "Jeda",
                    ikon = if (statusUi.sedangDijeda) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    onClick = onAlihJeda,
                    modifier = Modifier.weight(1f)
                )
                TombolSekunderIsyara(
                    teks = "Ulang",
                    ikon = Icons.Rounded.Refresh,
                    onClick = onMulaiUlang,
                    modifier = Modifier.weight(1f)
                )
                TombolSekunderIsyara(
                    teks = "Hapus",
                    ikon = Icons.AutoMirrored.Rounded.Backspace,
                    onClick = onHapusTerakhir,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TombolSekunderIsyara(
                    teks = "Salin Teks",
                    ikon = Icons.Rounded.ContentCopy,
                    aktif = statusUi.kalimatTerangkai.isNotBlank(),
                    onClick = {
                        val cb = konteks.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("ISYARA", statusUi.kalimatTerangkai))
                        pesanSalin = "Teks disalin ke papan klip."
                    },
                    modifier = Modifier.weight(1f)
                )
                TombolSekunderIsyara(
                    teks = "Simpan",
                    ikon = Icons.Rounded.BookmarkAdd,
                    aktif = statusUi.kalimatTerangkai.isNotBlank(),
                    onClick = {
                        onSimpanRiwayat()
                        pesanSalin = "Riwayat terjemahan disimpan lokal."
                    },
                    modifier = Modifier.weight(1f)
                )
                TombolSekunderIsyara(
                    teks = "Rekam",
                    ikon = Icons.Rounded.Videocam,
                    onClick = onBukaVideoStudio,
                    modifier = Modifier.weight(1f)
                )
            }

            pesanSalin?.let {
                LencanaStatusIsyara(teks = it, jenis = JenisStatusLabel.INFO)
            }

            TombolSekunderIsyara(
                teks = if (tampilPanduanGerak) "Sembunyikan Contoh Gerakan" else "Lihat Contoh Gerakan AI (A-Z / 10 Kata)",
                ikon = if (tampilPanduanGerak) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                onClick = { tampilPanduanGerak = !tampilPanduanGerak },
                modifier = Modifier.fillMaxWidth()
            )

            if (tampilPanduanGerak) {
                val daftarContoh = if (statusUi.modeModel == TipeModelAi.DINAMIS_KATA) {
                    listOf("SAYA", "BELAJAR", "TERIMA_KASIH", "MAAF", "MAKAN", "TEMAN", "APA", "SIAPA", "HARI", "TULI")
                } else {
                    ('A'..'Z').map { it.toString() }
                }
                if (kodeContohDipilih !in daftarContoh) {
                    kodeContohDipilih = daftarContoh.first()
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    daftarContoh.forEach { kode ->
                        FilterChip(
                            selected = kodeContohDipilih == kode,
                            onClick = { kodeContohDipilih = kode },
                            label = { Text(kode.replace('_', ' ')) }
                        )
                    }
                }
                KartuAnimasiGerakanIsyarat(
                    kodeIsyarat = kodeContohDipilih,
                    kurangiAnimasi = preferensi.kurangiAnimasi,
                    tinggiKanvas = 185.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Layar AI Practice untuk berlatih huruf/kata target di depan kamera dengan skor dan petunjuk koreksi.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LayarLatihanAi(
    statusUi: StatusUiKameraAi,
    preferensi: PreferensiPengguna,
    onKembali: () -> Unit,
    onPilihTarget: (String, TipeModelAi) -> Unit,
    onBalikKamera: () -> Unit,
    analisisFrame: (android.graphics.Bitmap, Int, Boolean, Float) -> Unit
) {
    val haptik = LocalHapticFeedback.current
    var tampilContohGerakan by remember { mutableStateOf(true) }
    LaunchedEffect(statusUi.targetLatihanTercapai) {
        if (statusUi.targetLatihanTercapai && preferensi.umpanBalikGetar) {
            haptik.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val daftarKata = listOf("SAYA", "BELAJAR", "TERIMA_KASIH", "MAAF", "MAKAN", "TEMAN", "APA", "SIAPA", "HARI", "TULI")
    val daftarHuruf = ('A'..'Z').map { it.toString() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Latihan Kamera AI: ${statusUi.targetLatihan.replace('_', ' ')}") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { tampilContohGerakan = !tampilContohGerakan }) {
                        Icon(
                            imageVector = if (tampilContohGerakan) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (tampilContohGerakan) "Sembunyikan contoh gerakan" else "Tampilkan contoh gerakan"
                        )
                    }
                    IconButton(onClick = onBalikKamera) {
                        Icon(Icons.Rounded.Cameraswitch, contentDescription = "Ganti kamera")
                    }
                }
            )
        }
    ) { padding ->
        GerbangIzinKamera(
            judulAlasan = "AI Practice memerlukan kamera untuk mengevaluasi posisi tangan dan gerakan Anda."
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
                        .height(290.dp)
                ) {
                    PratinjauKameraDenganOverlay(
                        kameraDepan = statusUi.kameraDepan,
                        tampilkanOverlay = preferensi.tampilkanOverlayLandmark,
                        statusPelacakan = statusUi.statusPelacakan,
                        analisisFrame = analisisFrame,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xD9071324),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "MediaPipe: ${statusUi.statusPelacakan.pelacakAktif} | LiteRT: ${if (statusUi.modelStatisSiap || statusUi.modelDinamisSiap) "Siap" else "Menyiapkan"}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                KartuIsyara(
                    warnaLatar = if (statusUi.targetLatihanTercapai) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ) {
                    val eval = statusUi.hasilEvaluasiLatihan
                    LencanaStatusIsyara(
                        teks = when {
                            statusUi.targetLatihanTercapai -> "Target '${statusUi.targetLatihan.replace('_', ' ')}' Berhasil (+15 XP)"
                            statusUi.statusPelacakan.galatPelacak != null -> "Pelacak Kamera Bermasalah"
                            eval != null -> "Skor Pengukuran: ${eval.skorPersen}%"
                            else -> "Siap Menilai Target '${statusUi.targetLatihan.replace('_', ' ')}'"
                        },
                        jenis = when {
                            statusUi.targetLatihanTercapai -> JenisStatusLabel.SUKSES
                            statusUi.statusPelacakan.galatPelacak != null -> JenisStatusLabel.GALAT
                            else -> JenisStatusLabel.INFO
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = eval?.umpanBalik ?: statusUi.statusPelacakan.pesanPanduan,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (tampilContohGerakan) {
                    KartuAnimasiGerakanIsyarat(
                        kodeIsyarat = statusUi.targetLatihan,
                        kurangiAnimasi = preferensi.kurangiAnimasi,
                        tinggiKanvas = 185.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("Pilih Target Kata Dinamis (10 Kelas)", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    daftarKata.forEach { kata ->
                        FilterChip(
                            selected = statusUi.targetLatihan.equals(kata, ignoreCase = true),
                            onClick = { onPilihTarget(kata, TipeModelAi.DINAMIS_KATA) },
                            label = { Text(kata.replace('_', ' ')) }
                        )
                    }
                }

                Text("Pilih Target Alfabet BISINDO (A-Z)", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    daftarHuruf.forEach { h ->
                        FilterChip(
                            selected = statusUi.targetLatihan.equals(h, ignoreCase = true) &&
                                statusUi.modeModel == TipeModelAi.STATIS_ALFABET,
                            onClick = { onPilihTarget(h, TipeModelAi.STATIS_ALFABET) },
                            label = { Text(h) }
                        )
                    }
                }
            }
        }
    }
}

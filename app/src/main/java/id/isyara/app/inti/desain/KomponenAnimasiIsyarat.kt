package id.isyara.app.inti.desain

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.isyara.app.inti.visi.EkstraktorLandmarkMediaPipe
import id.isyara.app.inti.visi.FrameAnimasiDto
import id.isyara.app.inti.visi.RepositoriAnimasiIsyarat
import kotlinx.coroutines.delay

/**
 * Pemutar visual anatomi tangan & tubuh BISINDO berbasis koordinat nyata dari dataset terverifikasi.
 * Mendukung animasi halus untuk 10 kata dinamis, pratinjau pose 21 sendi untuk 26 alfabet A-Z,
 * kontrol putar/jeda, penggeser frame manual, serta kepatuhan pada opsi kurangiAnimasi.
 */
@Composable
fun KartuAnimasiGerakanIsyarat(
    kodeIsyarat: String,
    kurangiAnimasi: Boolean = false,
    tinggiKanvas: Dp = 210.dp,
    tampilkanSumber: Boolean = true,
    modifier: Modifier = Modifier
) {
    val konteks = LocalContext.current
    val animasi = remember(kodeIsyarat) {
        RepositoriAnimasiIsyarat.ambilByKode(konteks, kodeIsyarat)
    }

    if (animasi == null || animasi.frames.isEmpty()) {
        KartuIsyara(
            warnaLatar = MaterialTheme.colorScheme.surfaceVariant,
            modifier = modifier
        ) {
            LencanaStatusIsyara(teks = "Panduan Gerakan Teks", jenis = JenisStatusLabel.INFO)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Contoh animasi 21 titik sendi otomatis saat ini tersedia untuk 26 huruf BISINDO (A-Z) dan 10 kata inti BISINDO (APA, BELAJAR, HARI, MAAF, MAKAN, SAYA, SIAPA, TEMAN, TERIMA KASIH, TULI).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val daftarFrame = animasi.frames
    val totalFrame = daftarFrame.size
    val bisaAnimasi = animasi.dinamis && totalFrame > 1

    var sedangPutar by remember(kodeIsyarat, kurangiAnimasi) {
        mutableStateOf(bisaAnimasi && !kurangiAnimasi)
    }
    var posisiFrame by remember(kodeIsyarat) { mutableFloatStateOf(0f) }

    LaunchedEffect(kodeIsyarat, sedangPutar, totalFrame) {
        if (!bisaAnimasi || !sedangPutar) return@LaunchedEffect
        val langkahDetik = 0.033f
        val kecepatanFramePerDetik = 7.5f
        while (true) {
            delay(33L)
            val berikutnya = posisiFrame + langkahDetik * kecepatanFramePerDetik
            if (berikutnya >= (totalFrame - 1).toFloat()) {
                posisiFrame = (totalFrame - 1).toFloat()
                delay(450L)
                posisiFrame = 0f
                delay(220L)
            } else {
                posisiFrame = berikutnya
            }
        }
    }

    val idxA = posisiFrame.toInt().coerceIn(0, totalFrame - 1)
    val idxB = (idxA + 1).coerceIn(0, totalFrame - 1)
    val fraksi = (posisiFrame - idxA).coerceIn(0f, 1f)
    val frameInterpolasi = remember(animasi, idxA, idxB, fraksi) {
        interpolasiFrame(daftarFrame[idxA], daftarFrame[idxB], fraksi)
    }

    val warnaTanganKanan = MaterialTheme.colorScheme.primary
    val warnaTanganKiri = Color(0xFF0284C7)
    val warnaTubuh = MaterialTheme.colorScheme.onSurfaceVariant
    val warnaLatarKanvas = MaterialTheme.colorScheme.surfaceVariant
    val warnaOutline = MaterialTheme.colorScheme.outline

    KartuIsyara(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = animasi.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (bisaAnimasi) {
                        "Urutan gerakan dinamis ($totalFrame keyframe)"
                    } else {
                        "Pose jari statis (${animasi.jumlahTangan} tangan)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LencanaStatusIsyara(
                teks = if (bisaAnimasi) "Animasi" else "Pose A-Z",
                jenis = JenisStatusLabel.INFO
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(tinggiKanvas)
                .clip(RoundedCornerShape(14.dp))
                .background(warnaLatarKanvas)
                .border(1.dp, warnaOutline.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .semantics {
                    contentDescription = "Ilustrasi animasi gerakan ${animasi.judul}"
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                val w = size.width
                val h = size.height

                // Garis bantu pusat ruang isyarat halus
                drawLine(
                    color = warnaOutline.copy(alpha = 0.22f),
                    start = Offset(w * 0.5f, 0f),
                    end = Offset(w * 0.5f, h),
                    strokeWidth = 2f
                )

                // Gambar jejak lintasan ujung telunjuk/pergelangan untuk isyarat dinamis
                if (bisaAnimasi) {
                    gambarJejakGerakan(daftarFrame, idxA, w, h, warnaTanganKanan, kanan = true)
                    gambarJejakGerakan(daftarFrame, idxA, w, h, warnaTanganKiri, kanan = false)
                }

                // Gambar kepala dan bahu/lengan bila frame holistik tersedia
                if (frameInterpolasi.kepala.isNotEmpty() || frameInterpolasi.pose.isNotEmpty()) {
                    gambarTubuhDanKepala(frameInterpolasi, w, h, warnaTubuh)
                }

                // Gambar kedua tangan dengan poligon telapak + tulang jari anatomis
                gambarTanganAnatomis(
                    titik = frameInterpolasi.kiri,
                    w = w,
                    h = h,
                    warna = warnaTanganKiri
                )
                gambarTanganAnatomis(
                    titik = frameInterpolasi.kanan,
                    w = w,
                    h = h,
                    warna = warnaTanganKanan
                )
            }

            // Label posisi bingkai saat animasi dinamis aktif
            if (bisaAnimasi) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Frame ${idxA + 1}/$totalFrame",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (bisaAnimasi) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { sedangPutar = !sedangPutar }) {
                    Icon(
                        imageVector = if (sedangPutar) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (sedangPutar) "Jeda animasi" else "Putar animasi",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = posisiFrame,
                    onValueChange = { nilai ->
                        sedangPutar = false
                        posisiFrame = nilai
                    },
                    valueRange = 0f..(totalFrame - 1).toFloat(),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    posisiFrame = 0f
                    sedangPutar = true
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = "Ulang animasi gerakan",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (frameInterpolasi.kanan.size >= 21 || daftarFrame.any { it.kanan.size >= 21 }) {
                ItemLegendaTangan(warna = warnaTanganKanan, label = "Tangan Kanan")
            }
            if (frameInterpolasi.kiri.size >= 21 || daftarFrame.any { it.kiri.size >= 21 }) {
                ItemLegendaTangan(warna = warnaTanganKiri, label = "Tangan Kiri")
            }
        }

        if (tampilkanSumber && animasi.sumber.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Acuan dataset: ${animasi.sumber}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ItemLegendaTangan(warna: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(warna)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun interpolasiFrame(a: FrameAnimasiDto, b: FrameAnimasiDto, t: Float): FrameAnimasiDto {
    fun interpDaftar(la: List<List<Float>>, lb: List<List<Float>>): List<List<Float>> {
        if (la.isEmpty()) return lb
        if (lb.isEmpty() || la.size != lb.size) return la
        return la.indices.map { i ->
            val pa = la[i]
            val pb = lb[i]
            if (pa.size < 2 || pb.size < 2 || (pa[0] == 0f && pa[1] == 0f) || (pb[0] == 0f && pb[1] == 0f)) {
                if (t < 0.5f) pa else pb
            } else {
                listOf(
                    pa[0] + (pb[0] - pa[0]) * t,
                    pa[1] + (pb[1] - pa[1]) * t
                )
            }
        }
    }
    return FrameAnimasiDto(
        pose = interpDaftar(a.pose, b.pose),
        kepala = interpDaftar(a.kepala, b.kepala),
        kiri = interpDaftar(a.kiri, b.kiri),
        kanan = interpDaftar(a.kanan, b.kanan)
    )
}

private fun DrawScope.gambarTubuhDanKepala(
    frame: FrameAnimasiDto,
    w: Float,
    h: Float,
    warnaTubuh: Color
) {
    val kepala = frame.kepala
    if (kepala.isNotEmpty() && kepala[0].size >= 2) {
        val cx = kepala[0][0] * w
        val cy = kepala[0][1] * h
        val radius = if (kepala.size >= 2 && kepala[1].size >= 2) {
            kotlin.math.abs(kepala[1][1] * h - cy).coerceIn(w * 0.06f, w * 0.14f)
        } else {
            w * 0.09f
        }
        drawCircle(
            color = warnaTubuh.copy(alpha = 0.15f),
            radius = radius,
            center = Offset(cx, cy),
            style = Fill
        )
        drawCircle(
            color = warnaTubuh.copy(alpha = 0.55f),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 3.5f)
        )
    }

    // Urutan pose: 0=left_shoulder, 1=right_shoulder, 2=left_elbow, 3=right_elbow, 4=left_wrist, 5=right_wrist
    val p = frame.pose
    if (p.size >= 6 && p.all { it.size >= 2 && (it[0] > 0f || it[1] > 0f) }) {
        val warnaLengan = warnaTubuh.copy(alpha = 0.45f)
        drawLine(warnaLengan, Offset(p[0][0] * w, p[0][1] * h), Offset(p[1][0] * w, p[1][1] * h), strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(warnaLengan, Offset(p[0][0] * w, p[0][1] * h), Offset(p[2][0] * w, p[2][1] * h), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(warnaLengan, Offset(p[2][0] * w, p[2][1] * h), Offset(p[4][0] * w, p[4][1] * h), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(warnaLengan, Offset(p[1][0] * w, p[1][1] * h), Offset(p[3][0] * w, p[3][1] * h), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(warnaLengan, Offset(p[3][0] * w, p[3][1] * h), Offset(p[5][0] * w, p[5][1] * h), strokeWidth = 6f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.gambarJejakGerakan(
    frames: List<FrameAnimasiDto>,
    idxAkhir: Int,
    w: Float,
    h: Float,
    warna: Color,
    kanan: Boolean
) {
    if (idxAkhir < 1) return
    val path = Path()
    var sudahMulai = false
    for (i in 0..idxAkhir) {
        val tangan = if (kanan) frames[i].kanan else frames[i].kiri
        if (tangan.size > 8 && (tangan[8][0] > 0f || tangan[8][1] > 0f)) {
            val pt = Offset(tangan[8][0] * w, tangan[8][1] * h)
            if (!sudahMulai) {
                path.moveTo(pt.x, pt.y)
                sudahMulai = true
            } else {
                path.lineTo(pt.x, pt.y)
            }
        }
    }
    if (sudahMulai) {
        drawPath(
            path = path,
            color = warna.copy(alpha = 0.30f),
            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.gambarTanganAnatomis(
    titik: List<List<Float>>,
    w: Float,
    h: Float,
    warna: Color
) {
    if (titik.size < 21) return
    val poin = titik.map { Offset(it[0] * w, it[1] * h) }
    if (poin.all { it.x == 0f && it.y == 0f }) return

    // Poligon telapak tangan (0 -> 1 -> 5 -> 9 -> 13 -> 17 -> 0) agar bentuk telapak jelas
    val telapak = Path().apply {
        val idxTelapak = intArrayOf(0, 1, 5, 9, 13, 17)
        moveTo(poin[idxTelapak[0]].x, poin[idxTelapak[0]].y)
        for (k in 1 until idxTelapak.size) {
            lineTo(poin[idxTelapak[k]].x, poin[idxTelapak[k]].y)
        }
        close()
    }
    drawPath(telapak, color = warna.copy(alpha = 0.24f), style = Fill)

    // Tulang jari & sambungan
    EkstraktorLandmarkMediaPipe.KONEKSI_TANGAN_21.forEach { (a, b) ->
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = poin[a],
            end = poin[b],
            strokeWidth = 9.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = warna,
            start = poin[a],
            end = poin[b],
            strokeWidth = 5.5f,
            cap = StrokeCap.Round
        )
    }

    val ujungJari = setOf(4, 8, 12, 16, 20)
    poin.forEachIndexed { idx, offset ->
        val radius = when (idx) {
            0 -> 7f
            in ujungJari -> 6.5f
            else -> 4.5f
        }
        drawCircle(color = Color.White, radius = radius + 1.5f, center = offset)
        drawCircle(color = warna, radius = radius, center = offset)
    }
}

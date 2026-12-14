package id.isyara.app.inti.desain

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Penampung permukaan utama yang mematuhi aturan kontras tinggi dan radius terstandar.
 */
@Composable
fun KartuIsyara(
    modifier: Modifier = Modifier,
    warnaLatar: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
    konten: @Composable ColumnScope.() -> Unit
) {
    val statusAksesibel = LocalStatusAksesibel.current
    val bingkai = if (statusAksesibel.kontrasTinggiAktif) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = warnaLatar,
            border = bingkai
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                content = konten
            )
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = warnaLatar,
            border = bingkai
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                content = konten
            )
        }
    }
}

/**
 * Tombol primer dengan target sentuh minimal 48dp untuk aksesibilitas motorik.
 */
@Composable
fun TombolUtamaIsyara(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
    aktif: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier.heightIn(min = 50.dp),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (ikon != null) {
            Icon(imageVector = ikon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = teks, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Tombol sekunder bergaris tepi jelas dengan target sentuh minimal 48dp.
 */
@Composable
fun TombolSekunderIsyara(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
    aktif: Boolean = true
) {
    val status = LocalStatusAksesibel.current
    OutlinedButton(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (status.kontrasTinggiAktif) 2.dp else 1.2.dp,
            color = MaterialTheme.colorScheme.primary
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (ikon != null) {
            Icon(imageVector = ikon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = teks, style = MaterialTheme.typography.labelLarge)
    }
}

enum class JenisStatusLabel {
    SUKSES,
    PERINGATAN,
    GALAT,
    INFO
}

/**
 * Lencana status yang memadukan ikon, teks, dan warna ramah buta warna.
 */
@Composable
fun LencanaStatusIsyara(
    teks: String,
    jenis: JenisStatusLabel,
    modifier: Modifier = Modifier
) {
    val warnaStatus = LocalStatusAksesibel.current
    val (latar, isi, ikon) = when (jenis) {
        JenisStatusLabel.SUKSES -> Triple(warnaStatus.suksesLatar, warnaStatus.suksesIsi, Icons.Rounded.CheckCircle)
        JenisStatusLabel.PERINGATAN -> Triple(warnaStatus.peringatanLatar, warnaStatus.peringatanIsi, Icons.Rounded.WarningAmber)
        JenisStatusLabel.GALAT -> Triple(warnaStatus.galatLatar, warnaStatus.galatIsi, Icons.Rounded.ErrorOutline)
        JenisStatusLabel.INFO -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Rounded.Info
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(latar)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(imageVector = ikon, contentDescription = null, tint = isi, modifier = Modifier.size(16.dp))
        Text(text = teks, color = isi, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Judul bagian layar dengan semantik heading untuk pembaca layar TalkBack.
 */
@Composable
fun JudulBagianIsyara(
    judul: String,
    subjudul: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = judul,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        if (!subjudul.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subjudul,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Tampilan konsisten untuk status memuat data, data kosong, atau kesalahan (R-27).
 */
@Composable
fun TampilanStatusData(
    sedangMemuat: Boolean,
    pesanGalat: String?,
    kosong: Boolean,
    judulKosong: String,
    deskripsiKosong: String,
    onMuatUlang: (() -> Unit)? = null,
    kontenNormal: @Composable () -> Unit
) {
    when {
        sedangMemuat -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Memuat data lokal...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        pesanGalat != null -> {
            KartuIsyara(warnaLatar = LocalStatusAksesibel.current.galatLatar) {
                LencanaStatusIsyara(teks = "Terjadi Kendala", jenis = JenisStatusLabel.GALAT)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = pesanGalat,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalStatusAksesibel.current.galatIsi
                )
                if (onMuatUlang != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TombolSekunderIsyara(teks = "Coba Lagi", onClick = onMuatUlang)
                }
            }
        }
        kosong -> {
            KartuIsyara {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.HourglassEmpty,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = judulKosong,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = deskripsiKosong,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        else -> kontenNormal()
    }
}

/**
 * Indikator tingkat keyakinan model AI yang memadukan bilah kemajuan, persentase, dan status teks.
 */
@Composable
fun IndikatorKeyakinanAi(
    confidence: Float,
    yakin: Boolean,
    latensiMs: Long,
    modifier: Modifier = Modifier
) {
    val persen = (confidence.coerceIn(0f, 1f) * 100).toInt()
    val status = if (yakin) JenisStatusLabel.SUKSES else JenisStatusLabel.PERINGATAN
    val labelStatus = if (yakin) "Yakin ($persen%)" else "Belum Pasti ($persen%)"

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LencanaStatusIsyara(teks = labelStatus, jenis = status)
            Text(
                text = "Latensi: ${latensiMs} ms",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { confidence.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (yakin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

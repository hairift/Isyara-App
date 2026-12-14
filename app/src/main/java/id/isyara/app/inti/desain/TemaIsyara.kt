package id.isyara.app.inti.desain

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.isyara.app.domain.model.ModeButaWarna
import id.isyara.app.domain.model.ModeTema

/**
 * Warna status semantik yang selalu didampingi ikon dan label teks agar ramah buta warna.
 */
data class WarnaStatusAksesibel(
    val suksesLatar: Color,
    val suksesIsi: Color,
    val peringatanLatar: Color,
    val peringatanIsi: Color,
    val galatLatar: Color,
    val galatIsi: Color,
    val kontrasTinggiAktif: Boolean
)

val LocalStatusAksesibel = staticCompositionLocalOf {
    WarnaStatusAksesibel(
        suksesLatar = Color(0xFFDCFCE7),
        suksesIsi = Color(0xFF14532D),
        peringatanLatar = Color(0xFFFEF3C7),
        peringatanIsi = Color(0xFF78350F),
        galatLatar = Color(0xFFFEE2E2),
        galatIsi = Color(0xFF7F1D1D),
        kontrasTinggiAktif = false
    )
}

private val SkemaTerang = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF0B1F3A),
    secondary = Color(0xFF0369A1),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF082F49),
    tertiary = Color(0xFF0F172A),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0B1F3A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B1F3A),
    surfaceVariant = Color(0xFFEEF2F7),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFB91C1C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val SkemaGelap = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF071324),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFEFF6FF),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF071324),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFF93C5FD),
    onTertiary = Color(0xFF071324),
    background = Color(0xFF071324),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0E2038),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF162B4D),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFF28436B),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val SkemaKontrasTinggi = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF002B75),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF7DD3FC),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF003B5C),
    onSecondaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF090D16),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF141B29),
    onSurfaceVariant = Color(0xFFF1F5F9),
    outline = Color(0xFFFFFFFF),
    outlineVariant = Color(0xFF94A3B8),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF000000),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFFFFFF)
)

private val BentukIsyara = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private fun buatTipografiTerskala(skala: Float): Typography {
    val faktor = skala.coerceIn(0.9f, 1.5f)
    return Typography(
        displaySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (30f * faktor).sp,
            lineHeight = (38f * faktor).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * faktor).sp,
            lineHeight = (31f * faktor).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20f * faktor).sp,
            lineHeight = (27f * faktor).sp
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18f * faktor).sp,
            lineHeight = (25f * faktor).sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * faktor).sp,
            lineHeight = (22f * faktor).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * faktor).sp,
            lineHeight = (24f * faktor).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * faktor).sp,
            lineHeight = (20f * faktor).sp
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * faktor).sp,
            lineHeight = (20f * faktor).sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * faktor).sp,
            lineHeight = (16f * faktor).sp
        )
    )
}

private fun tentukanStatusAksesibel(
    modeButaWarna: ModeButaWarna,
    gelapAtauKontras: Boolean,
    kontrasTinggi: Boolean
): WarnaStatusAksesibel {
    return when (modeButaWarna) {
        ModeButaWarna.PROTANOPIA, ModeButaWarna.DEUTERANOPIA -> {
            // Hindari pasangan merah-hijau; gunakan biru vs oranye-kuning gelap dengan kontras tinggi.
            if (gelapAtauKontras) {
                WarnaStatusAksesibel(
                    suksesLatar = Color(0xFF1E3A8A),
                    suksesIsi = Color(0xFFDBEAFE),
                    peringatanLatar = Color(0xFF78350F),
                    peringatanIsi = Color(0xFFFEF3C7),
                    galatLatar = Color(0xFF334155),
                    galatIsi = Color(0xFFF8FAFC),
                    kontrasTinggiAktif = kontrasTinggi
                )
            } else {
                WarnaStatusAksesibel(
                    suksesLatar = Color(0xFFDBEAFE),
                    suksesIsi = Color(0xFF1E3A8A),
                    peringatanLatar = Color(0xFFFEF3C7),
                    peringatanIsi = Color(0xFF78350F),
                    galatLatar = Color(0xFFE2E8F0),
                    galatIsi = Color(0xFF0F172A),
                    kontrasTinggiAktif = kontrasTinggi
                )
            }
        }
        ModeButaWarna.TRITANOPIA -> {
            // Hindari pasangan biru-kuning; gunakan toska gelap vs merah marun.
            if (gelapAtauKontras) {
                WarnaStatusAksesibel(
                    suksesLatar = Color(0xFF115E59),
                    suksesIsi = Color(0xFFCCFBF1),
                    peringatanLatar = Color(0xFF475569),
                    peringatanIsi = Color(0xFFF8FAFC),
                    galatLatar = Color(0xFF881337),
                    galatIsi = Color(0xFFFFE4E6),
                    kontrasTinggiAktif = kontrasTinggi
                )
            } else {
                WarnaStatusAksesibel(
                    suksesLatar = Color(0xFFCCFBF1),
                    suksesIsi = Color(0xFF115E59),
                    peringatanLatar = Color(0xFFE2E8F0),
                    peringatanIsi = Color(0xFF0F172A),
                    galatLatar = Color(0xFFFFE4E6),
                    galatIsi = Color(0xFF881337),
                    kontrasTinggiAktif = kontrasTinggi
                )
            }
        }
        ModeButaWarna.NORMAL -> {
            if (gelapAtauKontras) {
                WarnaStatusAksesibel(
                    suksesLatar = Color(0xFF14532D),
                    suksesIsi = Color(0xFFDCFCE7),
                    peringatanLatar = Color(0xFF78350F),
                    peringatanIsi = Color(0xFFFEF3C7),
                    galatLatar = Color(0xFF7F1D1D),
                    galatIsi = Color(0xFFFEE2E2),
                    kontrasTinggiAktif = kontrasTinggi
                )
            } else {
                WarnaStatusAksesibel(
                    suksesLatar = Color(0xFFDCFCE7),
                    suksesIsi = Color(0xFF14532D),
                    peringatanLatar = Color(0xFFFEF3C7),
                    peringatanIsi = Color(0xFF78350F),
                    galatLatar = Color(0xFFFEE2E2),
                    galatIsi = Color(0xFF7F1D1D),
                    kontrasTinggiAktif = kontrasTinggi
                )
            }
        }
    }
}

/**
 * Tema Material 3 kustom ISYARA dengan dukungan tema terang, gelap, kontras tinggi,
 * mode buta warna, serta skala teks dinamis.
 */
@Composable
fun TemaIsyara(
    modeTema: ModeTema = ModeTema.SISTEM,
    modeButaWarna: ModeButaWarna = ModeButaWarna.NORMAL,
    skalaTeks: Float = 1.0f,
    konten: @Composable () -> Unit
) {
    val sistemGelap = isSystemInDarkTheme()
    val kontrasTinggi = modeTema == ModeTema.KONTRAS_TINGGI
    val pakaiGelap = when (modeTema) {
        ModeTema.TERANG -> false
        ModeTema.GELAP, ModeTema.KONTRAS_TINGGI -> true
        ModeTema.SISTEM -> sistemGelap
    }

    val skemaWarna: ColorScheme = when {
        kontrasTinggi -> SkemaKontrasTinggi
        pakaiGelap -> SkemaGelap
        else -> SkemaTerang
    }

    val statusAksesibel = tentukanStatusAksesibel(
        modeButaWarna = modeButaWarna,
        gelapAtauKontras = pakaiGelap,
        kontrasTinggi = kontrasTinggi
    )

    CompositionLocalProvider(LocalStatusAksesibel provides statusAksesibel) {
        MaterialTheme(
            colorScheme = skemaWarna,
            typography = buatTipografiTerskala(skalaTeks),
            shapes = BentukIsyara,
            content = konten
        )
    }
}

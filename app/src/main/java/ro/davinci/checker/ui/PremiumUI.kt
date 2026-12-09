package ro.davinci.checker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/**
 * Elemente vizuale Clay Pop (direcția J din `plans/preview-ui-v5.html`):
 * fundal lila cu glow-uri pastelate, carduri albe rotunjite cu umbră moale
 * și bordură lila, text cu gradient piersică → roz → lila. Ținute aici ca
 * să nu îngroașe CheckerScreen.kt.
 */
/** Paleta activă (fundal + accent), derivată în CheckerTheme din ClayThemePrefs. */
data class PremiumPalette(
    val surfaceBrush: Brush,
    val border: Color,
    val muted: Color,
    val gradient: List<Color>,
    val green: Color,
    val blue: Color,
    val violet: Color,
    val amber: Color,
    val red: Color,
)

object Premium {
    /**
     * Stare Compose: getterii de mai jos citesc această paletă, iar
     * CheckerTheme o înlocuiește când se schimbă accentul/fundalul din
     * panoul lateral — toată interfața se redesenează fără restart
     * (același model ca snapshot-state din antigem).
     */
    var palette by mutableStateOf(
        PremiumPalette(
            surfaceBrush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF1EBFF))),
            border = Color(0xFFD9D2F2),
            muted = Color(0xFF6A5F86),
            gradient = listOf(Color(0xFFCD4D7D), Color(0xFFF2789F), Color(0xFF7A5FBF)),
            green = Color(0xFF1E7A46),
            blue = Color(0xFF2F5FD0),
            violet = Color(0xFF6D4AC8),
            amber = Color(0xFFB97A00),
            red = Color(0xFFD92D20),
        )
    )

    val Green: Color get() = palette.green
    val Blue: Color get() = palette.blue
    val Violet: Color get() = palette.violet
    val Amber: Color get() = palette.amber
    val Muted: Color get() = palette.muted

    /** Bordură fină a cardurilor, din paleta activă. */
    val Border: Color get() = palette.border

    /** Colțuri rotunde generoase — senzația de plastilină, nu de listă înghesuită. */
    val Shape = RoundedCornerShape(24.dp)

    /** Suprafața cardului din paleta activă. */
    val Surface: Brush get() = palette.surfaceBrush

    /** Gradientul pentru cifrele mari, din accentul ales. */
    val Gradient: List<Color> get() = palette.gradient
}

/**
 * Fundalul cu glow-uri din gradientul paletei active (accent → a doua culoare),
 * adaptat la dimensiunea ecranului. Înainte erau hexuri pastelate fixe, care
 * rămâneau vizibile și pe temele întunecate chiar dacă utilizatorul alesese
 * altă culoare — acum urmează presetul/reglajul fin ca restul UI-ului.
 */
fun Modifier.premiumGlow(): Modifier = drawBehind {
    val glow = Premium.Gradient
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(glow[0].copy(alpha = 0.35f), glow[0].copy(alpha = 0f)),
            center = Offset(0f, 0f),
            radius = size.width * 0.95f,
        ),
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(glow[1].copy(alpha = 0.30f), glow[1].copy(alpha = 0f)),
            center = Offset(size.width, 0f),
            radius = size.width * 0.9f,
        ),
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(glow[2].copy(alpha = 0.25f), glow[2].copy(alpha = 0f)),
            center = Offset(size.width * 0.5f, size.height),
            radius = size.width * 0.95f,
        ),
    )
}

/** Card clay: umbră moale + suprafață albă/lila + bordură lila fină; culoarea transparentă se pune pe Card. */
fun Modifier.premiumCard(): Modifier = this
    .shadow(12.dp, Premium.Shape)
    .background(Premium.Surface, Premium.Shape)
    .border(1.dp, Premium.Border, Premium.Shape)

/** Text cu gradient, folosit pentru cifrele mari (CPU, baterie, antet). */
@Composable
fun GradientText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    colors: List<Color> = Premium.Gradient,
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(brush = Brush.horizontalGradient(colors)),
    )
}

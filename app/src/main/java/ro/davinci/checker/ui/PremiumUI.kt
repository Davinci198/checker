package ro.davinci.checker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
object Premium {
    val Green = Color(0xFF2E9E62)
    val Blue = Color(0xFF4A5FC1)
    val Violet = Color(0xFF7A5FBF)
    val Amber = Color(0xFFB97A00)
    val Muted = Color(0xFF6A5F86)

    /** Bordură lila fină, vizibilă pe cardurile albe. */
    val Border = Color(0xFFD9D2F2)

    /** Colțuri rotunde generoase — senzația de plastilină, nu de listă înghesuită. */
    val Shape = RoundedCornerShape(24.dp)

    /** Suprafața cardului: alb sus → lila foarte deschis jos. */
    val Surface = Brush.verticalGradient(
        listOf(Color(0xFFFFFFFF), Color(0xFFF1EBFF)),
    )

    /** Gradientul pentru cifrele mari: piersică → roz → lila (clay). */
    val Gradient = listOf(Color(0xFFCD4D7D), Color(0xFFF2789F), Color(0xFF7A5FBF))
}

/** Fundalul cu glow-uri pastelate (piersică sus-stânga, lila sus-dreapta, mentă jos), adaptat la dimensiunea ecranului. */
fun Modifier.premiumGlow(): Modifier = drawBehind {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x59FDBCB4), Color(0x00FDBCB4)),
            center = Offset(0f, 0f),
            radius = size.width * 0.95f,
        ),
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x4DACB8F5), Color(0x00ACB8F5)),
            center = Offset(size.width, 0f),
            radius = size.width * 0.9f,
        ),
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x4098FF98), Color(0x0098FF98)),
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

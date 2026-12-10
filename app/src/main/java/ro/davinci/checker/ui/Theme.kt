package ro.davinci.checker.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Tema Clay Pop (direcția J din `plans/preview-ui-v5.html`), cu reglaj fin
 * de culori copiat ca model din antigem: accentul + fundalul alese în
 * panoul lateral (preseturi pe partea deschisă/neagră, salvate în
 * [ClayThemePrefs]) derivă întreagă schemă în [deriveClayPalette].
 * Fundalul negru e partea „black" — schemele Material și scalarii
 * [Premium] se schimbă împreună, fără restart.
 */
@Composable
fun CheckerTheme(content: @Composable () -> Unit) {
    val version = ClayThemePrefs.version.value
    val side = ClayThemePrefs.side
    val derived = remember(version, side) {
        deriveClayPalette(
            accentRaw = ClayThemePrefs.accentFor(side),
            background = ClayThemePrefs.backgroundFor(side),
            secondRaw = ClayThemePrefs.secondFor(side),
            dark = side == ClayThemePrefs.SIDE_BLACK,
        )
    }
    // Paleta Premium se aplică o singură dată per combinație de culori
    // (garda de cheie oprește bucla de recompoziție la scrierea stării).
    var appliedKey by remember { mutableStateOf("") }
    if (derived.key != appliedKey) {
        appliedKey = derived.key
        Premium.palette = derived.premium
    }
    MaterialTheme(
        colorScheme = derived.scheme,
        typography = Typography(),
        content = content,
    )
}

/** Culori semantice pentru ecusoane/text, din paleta activă (lizibile pe ambele fundaluri). */
val CheckerAmber: Color get() = Premium.palette.amber
val CheckerBlue: Color get() = Premium.palette.blue
val CheckerViolet: Color get() = Premium.palette.violet
val CheckerRed: Color get() = Premium.palette.red
val CheckerGreen: Color get() = Premium.palette.green

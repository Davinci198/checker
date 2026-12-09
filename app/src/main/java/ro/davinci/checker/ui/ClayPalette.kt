package ro.davinci.checker.ui

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow

/**
 * Paleta Clay derivată din trei culori alese de utilizator (accent, fundal,
 * al doilea accent) — model adaptat după antigem (`theme/CustomPalette.kt` +
 * `theme/ThemePresets.kt`): preseturile sunt doar trei culori, restul
 * (suprafețe, containeri, muted, schemele Material) se derivă prin amestec
 * din fundal/accent, iar accentul e întunecat/luminat până trece pragul de
 * contrast WCAG AA față de ce stă pe el.
 */
data class ClayPreset(
    val label: String,
    val accent: Color,
    val background: Color,
    val second: Color,
    /** true = preset pentru fundal negru, false = pentru fundal deschis. */
    val darkSide: Boolean,
)

val lightClayPresets: List<ClayPreset> = listOf(
    ClayPreset("Clay Roz", Color(0xFFCD4D7D), Color(0xFFF3F0FF), Color(0xFFF2789F), darkSide = false),
    ClayPreset("Lavandă", Color(0xFF6D4AC8), Color(0xFFF6F3FF), Color(0xFF9D8BFF), darkSide = false),
    ClayPreset("Sky", Color(0xFF2F5FD0), Color(0xFFEFF5FF), Color(0xFF56B4F9), darkSide = false),
    ClayPreset("Mentă", Color(0xFF1E7A46), Color(0xFFEFFAF0), Color(0xFF5FD08A), darkSide = false),
    ClayPreset("Piersică", Color(0xFFC2410C), Color(0xFFFFF6E8), Color(0xFFFFB59E), darkSide = false),
)

val blackClayPresets: List<ClayPreset> = listOf(
    ClayPreset("Negru Roz", Color(0xFFFF8FB5), Color(0xFF000000), Color(0xFFF2789F), darkSide = true),
    ClayPreset("Negru Violet", Color(0xFFB79CFF), Color(0xFF050208), Color(0xFF8B7CF0), darkSide = true),
    ClayPreset("Negru Albastru", Color(0xFF7FA8FF), Color(0xFF000000), Color(0xFF4A5FC1), darkSide = true),
    ClayPreset("Negru Mentă", Color(0xFF4ADE80), Color(0xFF020604), Color(0xFF2E9E62), darkSide = true),
    ClayPreset("Negru Pur", Color(0xFFF5F5F5), Color(0xFF000000), Color(0xFF9A9A9A), darkSide = true),
)

// ------------------------------------------------------------- ajutor de culoare (adaptat din antigem)

fun Color.mix(other: Color, t: Float): Color {
    val u = t.coerceIn(0f, 1f)
    return Color(
        red = red + (other.red - red) * u,
        green = green + (other.green - green) * u,
        blue = blue + (other.blue - blue) * u,
        alpha = alpha + (other.alpha - alpha) * u,
    )
}

fun Color.relativeLuminance(): Float {
    fun channel(c: Float): Float =
        if (c <= 0.03928f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
    return 0.2126f * channel(red) + 0.7152f * channel(green) + 0.0722f * channel(blue)
}

fun contrastRatio(a: Color, b: Color): Float {
    val la = a.relativeLuminance()
    val lb = b.relativeLuminance()
    return (max(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/** Alb sau negru, oricare se citește mai bine peste această culoare. */
fun Color.bestForeground(): Color =
    if (contrastRatio(this, Color.White) >= contrastRatio(this, Color.Black)) Color.White else Color.Black

/** Întunecă repetat până trece [min] contrast față de [against]. */
fun Color.darkenedFor(against: Color, min: Float = 4.5f): Color {
    var candidate = this
    var guard = 0
    while (contrastRatio(candidate, against) < min && guard < 40) {
        candidate = candidate.mix(Color.Black, 0.06f)
        guard++
    }
    return candidate
}

/** Luminează repetat până trece [min] contrast față de [against] (pentru accent pe fundal negru). */
fun Color.lightenedFor(against: Color, min: Float = 4.5f): Color {
    var candidate = this
    var guard = 0
    while (contrastRatio(candidate, against) < min && guard < 40) {
        candidate = candidate.mix(Color.White, 0.06f)
        guard++
    }
    return candidate
}

/** Culoarea unghiulară, doar ca detaliu: lățimea nu contează la contrast, păstrăm helperul mic de amestec. */
fun Color.shifted(amount: Float): Color = mix(if (amount >= 0f) Color.White else Color.Black, abs(amount))

// ------------------------------------------------------------- derivare

data class ClayDerived(
    /** Cheie stabilă a intrărilor; CheckerTheme o folosește ca gardă anti-buclă. */
    val key: String,
    val scheme: androidx.compose.material3.ColorScheme,
    val premium: PremiumPalette,
)

fun deriveClayPalette(accentRaw: Color, background: Color, secondRaw: Color, dark: Boolean): ClayDerived {
    val key = "${accentRaw.value}|${background.value}|${secondRaw.value}|$dark"
    return if (!dark) {
        val primary = accentRaw.darkenedFor(Color.White)
        val secondary = secondRaw.darkenedFor(Color.White)
        val ink = Color(0xFF2E2340)
        val muted = ink.mix(background, 0.45f)
        val surface = Color.White
        val surfaceVariant = background.mix(Color.White, 0.55f)
        val derived = androidx.compose.material3.lightColorScheme(
            primary = primary,
            onPrimary = primary.bestForeground(),
            primaryContainer = accentRaw.mix(Color.White, 0.82f),
            onPrimaryContainer = primary.mix(Color.Black, 0.25f),
            secondary = secondary,
            onSecondary = secondary.bestForeground(),
            secondaryContainer = background.mix(secondRaw, 0.14f),
            onSecondaryContainer = ink,
            tertiary = secondary,
            onTertiary = secondary.bestForeground(),
            tertiaryContainer = secondRaw.mix(Color.White, 0.82f),
            onTertiaryContainer = secondary.mix(Color.Black, 0.25f),
            background = background,
            onBackground = ink,
            surface = surface,
            onSurface = ink,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = muted,
            outline = background.mix(ink, 0.18f),
            outlineVariant = background.mix(ink, 0.08f),
            error = Color(0xFFD92D20),
            onError = Color.White,
            errorContainer = Color(0xFFFFE0DB),
            onErrorContainer = Color(0xFF7A271A),
            inverseSurface = ink,
            inverseOnSurface = background,
        )
        ClayDerived(
            key = key,
            scheme = derived,
            premium = PremiumPalette(
                surfaceBrush = Brush.verticalGradient(listOf(surface, surfaceVariant)),
                border = background.mix(ink, 0.10f),
                muted = muted,
                gradient = listOf(primary, secondary, primary.mix(Color.White, 0.20f)),
                green = Color(0xFF1E7A46),
                blue = Color(0xFF2F5FD0),
                violet = Color(0xFF6D4AC8),
                amber = Color(0xFFB97A00),
                red = Color(0xFFD92D20),
            ),
        )
    } else {
        val primary = accentRaw.lightenedFor(background)
        val secondary = secondRaw.lightenedFor(background)
        val ink = Color(0xFFF4F3FF)
        val muted = ink.mix(background, 0.38f)
        val surface = background.mix(Color.White, 0.07f)
        val surfaceVariant = background.mix(Color.White, 0.13f)
        val derived = androidx.compose.material3.darkColorScheme(
            primary = primary,
            onPrimary = primary.bestForeground(),
            primaryContainer = primary.mix(Color.Black, 0.55f),
            onPrimaryContainer = primary.mix(Color.White, 0.35f),
            secondary = secondary,
            onSecondary = secondary.bestForeground(),
            secondaryContainer = background.mix(Color.White, 0.10f),
            onSecondaryContainer = ink,
            tertiary = primary,
            onTertiary = primary.bestForeground(),
            tertiaryContainer = primary.mix(Color.Black, 0.55f),
            onTertiaryContainer = primary.mix(Color.White, 0.35f),
            background = background,
            onBackground = ink,
            surface = surface,
            onSurface = ink,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = muted,
            outline = background.mix(Color.White, 0.22f),
            outlineVariant = background.mix(Color.White, 0.13f),
            error = Color(0xFFFF8A80),
            onError = Color(0xFF2A0808),
            errorContainer = Color(0xFF3B1414),
            onErrorContainer = Color(0xFFFFD7D7),
            inverseSurface = ink,
            inverseOnSurface = background,
        )
        ClayDerived(
            key = key,
            scheme = derived,
            premium = PremiumPalette(
                surfaceBrush = Brush.verticalGradient(listOf(surface, surfaceVariant)),
                border = background.mix(Color.White, 0.16f),
                muted = muted,
                gradient = listOf(primary, secondary, primary.mix(Color.White, 0.20f)),
                green = Color(0xFF4ADE80),
                blue = Color(0xFF7FA8FF),
                violet = Color(0xFFB79CFF),
                amber = Color(0xFFFFC94D),
                red = Color(0xFFFF8A80),
            ),
        )
    }
}

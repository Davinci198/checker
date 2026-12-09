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

// Temele prestabilite copiate din antigem (`theme/ThemePresets.kt`): 15 deschise
// + 29 întunecate, fiecare doar accent + fundal + a doua culoare. `artId` din
// antigem (doar pictura cardului de galerie acolo) nu se copiază; culorile sunt identice.
val lightClayPresets: List<ClayPreset> = listOf(
    ClayPreset("Porcelain", Color(0xFFD97706), Color(0xFFF9F9FB), Color(0xFFB45309), darkSide = false),
    ClayPreset("Lavender", Color(0xFF7C3AED), Color(0xFFF8F6FD), Color(0xFFA855F7), darkSide = false),
    ClayPreset("Sky", Color(0xFF2563EB), Color(0xFFF5F8FC), Color(0xFF0EA5E9), darkSide = false),
    ClayPreset("Sakura", Color(0xFFDB2777), Color(0xFFFFF7F9), Color(0xFFC026D3), darkSide = false),
    ClayPreset("Mint", Color(0xFF059669), Color(0xFFF4FBF8), Color(0xFF0D9488), darkSide = false),
    ClayPreset("Linen", Color(0xFFC2410C), Color(0xFFFBF8F3), Color(0xFFEA580C), darkSide = false),
    ClayPreset("Paper", Color(0xFF9A3412), Color(0xFFF7F1E3), Color(0xFFB45309), darkSide = false),
    ClayPreset("Solarized Light", Color(0xFF268BD2), Color(0xFFFDF6E3), Color(0xFF2AA198), darkSide = false),
    ClayPreset("Mountain Mist", Color(0xFF3B6E8F), Color(0xFFEEF2F6), Color(0xFF5B8C7A), darkSide = false),
    ClayPreset("Sunny Sky", Color(0xFF2F7DD1), Color(0xFFF2F7FC), Color(0xFFE58E2A), darkSide = false),
    ClayPreset("Green Meadow", Color(0xFF3F8F4F), Color(0xFFF4F8F1), Color(0xFFD08A1E), darkSide = false),
    ClayPreset("Seaside", Color(0xFF1C8FB0), Color(0xFFF3F8FA), Color(0xFFE0784A), darkSide = false),
    ClayPreset("Desert Dawn", Color(0xFFC2652A), Color(0xFFFBF5EE), Color(0xFFB8862A), darkSide = false),
    ClayPreset("Lavender Fields", Color(0xFF7C5CC4), Color(0xFFF8F5FC), Color(0xFFC2588F), darkSide = false),
    ClayPreset("Autumn Leaves", Color(0xFFC0562B), Color(0xFFFBF6F0), Color(0xFFB57A1F), darkSide = false),
)

val blackClayPresets: List<ClayPreset> = listOf(
    ClayPreset("Amber Night", Color(0xFFD97706), Color(0xFF181816), Color(0xFFB45309), darkSide = true),
    ClayPreset("Midnight Aurora", Color(0xFFA78BFA), Color(0xFF0A0B14), Color(0xFF7C6AE6), darkSide = true),
    ClayPreset("Discord", Color(0xFF5865F2), Color(0xFF121214), Color(0xFF4752C4), darkSide = true),
    ClayPreset("Obsidian", Color(0xFF8B9CFF), Color(0xFF0D0E12), Color(0xFF6E7FF3), darkSide = true),
    ClayPreset("Graphite", Color(0xFFF0A04B), Color(0xFF121212), Color(0xFFD9822B), darkSide = true),
    ClayPreset("Midnight", Color(0xFF22D3EE), Color(0xFF000000), Color(0xFF0891B2), darkSide = true),
    ClayPreset("High Contrast", Color(0xFFFFD60A), Color(0xFF000000), Color(0xFF00E5FF), darkSide = true),
    ClayPreset("Mocha", Color(0xFFCBA6F7), Color(0xFF1E1E2E), Color(0xFFF5C2E7), darkSide = true),
    ClayPreset("Neon City", Color(0xFF7AA2F7), Color(0xFF1A1B26), Color(0xFFBB9AF7), darkSide = true),
    ClayPreset("Aurora", Color(0xFF2DD4BF), Color(0xFF0B1118), Color(0xFF34D399), darkSide = true),
    ClayPreset("Nord", Color(0xFF88C0D0), Color(0xFF2E3440), Color(0xFF81A1C1), darkSide = true),
    ClayPreset("Dracula", Color(0xFFBD93F9), Color(0xFF282A36), Color(0xFFFF79C6), darkSide = true),
    ClayPreset("Velvet", Color(0xFFEBBCBA), Color(0xFF191724), Color(0xFFC4A7E7), darkSide = true),
    ClayPreset("Deep Ocean", Color(0xFF38BDF8), Color(0xFF0B1426), Color(0xFF6366F1), darkSide = true),
    ClayPreset("Ember", Color(0xFFFE8019), Color(0xFF1D2021), Color(0xFFFABD2F), darkSide = true),
    ClayPreset("Forest", Color(0xFF4ADE80), Color(0xFF0F1A14), Color(0xFF2DD4BF), darkSide = true),
    ClayPreset("Sunset", Color(0xFFFB923C), Color(0xFF1C1020), Color(0xFFF472B6), darkSide = true),
    ClayPreset("Solarized Dark", Color(0xFF268BD2), Color(0xFF002B36), Color(0xFF2AA198), darkSide = true),
    ClayPreset("Starry Night", Color(0xFF8EA8FF), Color(0xFF0B1026), Color(0xFFB69CFF), darkSide = true),
    ClayPreset("Nebula", Color(0xFFC084FC), Color(0xFF0E0A1F), Color(0xFFF472B6), darkSide = true),
    ClayPreset("Moonlit Lake", Color(0xFF93C5FD), Color(0xFF0A1424), Color(0xFFC4B5FD), darkSide = true),
    ClayPreset("Ocean Dusk", Color(0xFF4FC3F7), Color(0xFF0D1726), Color(0xFFFF9E7A), darkSide = true),
    ClayPreset("Firefly Forest", Color(0xFFA3E635), Color(0xFF0B1610), Color(0xFF4ADE80), darkSide = true),
    ClayPreset("Dune Night", Color(0xFFF5B971), Color(0xFF140F1F), Color(0xFFE88B5A), darkSide = true),
    ClayPreset("Neon Skyline", Color(0xFFF472B6), Color(0xFF0F0B1E), Color(0xFF22D3EE), darkSide = true),
    ClayPreset("Deep Sea", Color(0xFF22D3EE), Color(0xFF04161F), Color(0xFF2DD4BF), darkSide = true),
    ClayPreset("Ember Peaks", Color(0xFFFB923C), Color(0xFF140C0A), Color(0xFFF43F5E), darkSide = true),
    ClayPreset("Winter Night", Color(0xFF93C5FD), Color(0xFF0B1220), Color(0xFFC7D2FE), darkSide = true),
    ClayPreset("Twilight Peaks", Color(0xFFC4B5FD), Color(0xFF120F24), Color(0xFFF9A8D4), darkSide = true),
    // Direcțiile A/C/F din preview-urile v2/v3 (7771/7772), adăugate ca preseturi
    // la cererea utilizatorului: doar paleta lor de culori (accent/fundal/a doua
    // culoare din CSS-ul mockupului), nu tipografia/densitatea completă.
    ClayPreset("Noir Electric", Color(0xFF3B82F6), Color(0xFF05070A), Color(0xFF161C26), darkSide = true),
    ClayPreset("Terminal Pro", Color(0xFFD97706), Color(0xFF070B14), Color(0xFF2563EB), darkSide = true),
    ClayPreset("Mono Industrial", Color(0xFFD71921), Color(0xFF0A0A0A), Color(0xFF1C1C1C), darkSide = true),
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
            surfaceDim = background.mix(ink, 0.05f),
            surfaceBright = Color.White,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = background.mix(Color.White, 0.70f),
            surfaceContainer = background.mix(Color.White, 0.45f),
            surfaceContainerHigh = background.mix(Color.White, 0.25f),
            surfaceContainerHighest = surfaceVariant,
            surfaceTint = primary,
            inverseSurface = ink,
            inverseOnSurface = background,
            inversePrimary = accentRaw.mix(Color.White, 0.82f),
            scrim = Color.Black,
            primaryFixed = accentRaw.mix(Color.White, 0.82f),
            onPrimaryFixed = primary.mix(Color.Black, 0.25f),
            primaryFixedDim = accentRaw.mix(Color.White, 0.82f).mix(primary, 0.25f),
            onPrimaryFixedVariant = primary.mix(Color.Black, 0.25f),
            secondaryFixed = background.mix(secondRaw, 0.14f),
            onSecondaryFixed = ink,
            secondaryFixedDim = background.mix(secondRaw, 0.14f).mix(secondary, 0.25f),
            onSecondaryFixedVariant = ink,
            tertiaryFixed = secondRaw.mix(Color.White, 0.82f),
            onTertiaryFixed = secondary.mix(Color.Black, 0.25f),
            tertiaryFixedDim = secondRaw.mix(Color.White, 0.82f).mix(secondary, 0.25f),
            onTertiaryFixedVariant = secondary.mix(Color.Black, 0.25f),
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
            surfaceDim = background,
            surfaceBright = background.mix(Color.White, 0.18f),
            surfaceContainerLowest = background,
            surfaceContainerLow = background.mix(Color.White, 0.05f),
            surfaceContainer = background.mix(Color.White, 0.09f),
            surfaceContainerHigh = background.mix(Color.White, 0.13f),
            surfaceContainerHighest = background.mix(Color.White, 0.18f),
            surfaceTint = primary,
            inverseSurface = ink,
            inverseOnSurface = background,
            inversePrimary = primary.mix(Color.Black, 0.55f),
            scrim = Color.Black,
            primaryFixed = primary.mix(Color.Black, 0.55f),
            onPrimaryFixed = primary.mix(Color.White, 0.35f),
            primaryFixedDim = primary.mix(Color.Black, 0.55f),
            onPrimaryFixedVariant = primary.mix(Color.White, 0.35f),
            secondaryFixed = background.mix(Color.White, 0.10f),
            onSecondaryFixed = ink,
            secondaryFixedDim = background.mix(Color.White, 0.10f),
            onSecondaryFixedVariant = ink,
            tertiaryFixed = primary.mix(Color.Black, 0.55f),
            onTertiaryFixed = primary.mix(Color.White, 0.35f),
            tertiaryFixedDim = primary.mix(Color.Black, 0.55f),
            onTertiaryFixedVariant = primary.mix(Color.White, 0.35f),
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

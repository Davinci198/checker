package ro.davinci.checker.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Tema Clay Pop (direcția J din `plans/preview-ui-v5.html`, aprobată de
 * utilizator): fundal lila foarte deschis, suprafețe albe, roz piersică
 * drept primar, lila drept secundar. Culorile „Checker*” sunt folosite ca
 * text/ecuson pe fundal deschis, deci sunt variantele saturate, lizibile,
 * ale nuanțelor pastel din mockup.
 */
private val Accent = Color(0xFFCD4D7D)
private val Blue = Color(0xFF2F5FD0)
private val Violet = Color(0xFF6D4AC8)
private val Amber = Color(0xFFB97A00)
private val Red = Color(0xFFD92D20)

private val CheckerColors = lightColorScheme(
    primary = Accent,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD6E0),
    onPrimaryContainer = Color(0xFF5C1030),
    secondary = Color(0xFF4A5FC1),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6E6FA),
    onSecondaryContainer = Color(0xFF2E2340),
    tertiary = Violet,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEFE9FF),
    onTertiaryContainer = Color(0xFF34215E),
    background = Color(0xFFF3F0FF),
    onBackground = Color(0xFF2E2340),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2E2340),
    surfaceVariant = Color(0xFFEDE9FA),
    onSurfaceVariant = Color(0xFF6A5F86),
    outline = Color(0xFFC9BEE3),
    outlineVariant = Color(0xFFE1D9F2),
    error = Red,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE0DB),
    onErrorContainer = Color(0xFF7A271A),
    inverseSurface = Color(0xFF2E2340),
    inverseOnSurface = Color(0xFFF3F0FF),
)

val CheckerAmber = Amber
val CheckerBlue = Blue
val CheckerViolet = Violet
val CheckerRed = Red
val CheckerGreen = Color(0xFF1E7A46)

@Composable
fun CheckerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CheckerColors,
        typography = Typography(),
        content = content,
    )
}

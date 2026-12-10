package ro.davinci.checker.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Culorile alese de utilizator (accent + fundal), salvate per parte
 * (deschis / negru), ca în antigem (`theme/ThemePrefs.kt`): un preset atins
 * pe partea deschisă nu schimbă niciodată partea neagră și invers.
 *
 * Citirea [version]/[side] într-un composable îl face să se redeseneze la
 * schimbare, fără restart: panoul lateral schimbă culorile pe loc.
 */
object ClayThemePrefs {

    const val SIDE_LIGHT = "light"
    const val SIDE_BLACK = "black"

    private const val FILE = "checker_appearance"
    private const val KEY_SIDE = "side"

    @Volatile
    private var prefs: SharedPreferences? = null

    /** Semnal de stare Compose: citit în CheckerTheme, bump la orice schimbare de culoare. */
    val version = mutableStateOf(0L)

    /** Partea activă: [SIDE_LIGHT] (fundal deschis) sau [SIDE_BLACK] (fundal negru). */
    var side by mutableStateOf(SIDE_LIGHT)
        private set

    fun init(context: Context) {
        if (prefs != null) return
        synchronized(this) {
            if (prefs == null) {
                prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            }
        }
        val stored = prefs?.getString(KEY_SIDE, SIDE_LIGHT)
        side = if (stored == SIDE_BLACK) SIDE_BLACK else SIDE_LIGHT
        bump()
    }

    private fun bump() {
        version.value++
    }

    private fun defaultPreset(side: String): ClayPreset =
        if (side == SIDE_BLACK) blackClayPresets.first() else lightClayPresets.first()

    private fun colorFor(base: String, side: String, fallback: Color): Color {
        val p = prefs ?: return fallback
        // toArgb(), nu value.toInt(): ULong-ul intern al Color nu e ARGB,
        // trunchierea lui dă o culoare aproape transparentă (accent invizibil).
        val argb = p.getInt("${base}_$side", fallback.toArgb())
        return Color(argb)
    }

    fun accentFor(side: String): Color =
        colorFor("accent", side, defaultPreset(side).accent)

    fun backgroundFor(side: String): Color =
        colorFor("background", side, defaultPreset(side).background)

    fun secondFor(side: String): Color =
        colorFor("second", side, defaultPreset(side).second)

    /** Aplică un preset pe partea lui (nu pe cea activă neapărat). */
    fun applyPreset(preset: ClayPreset) {
        val sideKey = if (preset.darkSide) SIDE_BLACK else SIDE_LIGHT
        prefs?.edit()
            ?.putInt("accent_$sideKey", preset.accent.toArgb())
            ?.putInt("background_$sideKey", preset.background.toArgb())
            ?.putInt("second_$sideKey", preset.second.toArgb())
            ?.apply()
        bump()
    }

    /**
     * Scrie cele trei culori pe o singură parte și redesenează tema pe loc —
     * echivalentul lui `ThemePrefs.setThemeForSide` din antigem, folosit de
     * pickerele HSV din panoul lateral (Accent / Fundal / A doua culoare).
     * Cealaltă parte rămâne neatinsă.
     */
    fun setThemeForSide(targetSide: String, accent: Color, background: Color, second: Color) {
        prefs?.edit()
            ?.putInt("accent_$targetSide", accent.toArgb())
            ?.putInt("background_$targetSide", background.toArgb())
            ?.putInt("second_$targetSide", second.toArgb())
            ?.apply()
        bump()
    }

    fun switchTo(newSide: String) {
        if (side == newSide) return
        prefs?.edit()?.putString(KEY_SIDE, newSide)?.apply()
        side = newSide
        bump()
    }
}

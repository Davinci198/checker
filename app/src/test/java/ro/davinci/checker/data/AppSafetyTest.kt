package ro.davinci.checker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.davinci.checker.UiState

class AppSafetyTest {

    private val roles = SafetyAdvisor.Roles(
        launcher = "com.launcher",
        keyboard = "com.tastatura",
        dialer = "com.telefon",
        sms = "com.mesaje",
        accessibility = setOf("com.accesibilitate"),
        admins = setOf("com.admin"),
    )

    private fun app(
        pkg: String = "com.exemplu.app",
        uid: Int = 10123,
        isSystem: Boolean = false,
        isPersistent: Boolean = false,
        foreground: Boolean = false,
    ) = AppEntry(
        packageName = pkg,
        label = pkg,
        uid = uid,
        isSystem = isSystem,
        isFrozen = false,
        versionName = "1.0",
        apkPaths = emptyList(),
        updatedAt = 0L,
        isPersistent = isPersistent,
        hasForegroundService = foreground,
    )

    private fun verdict(app: AppEntry, roles: SafetyAdvisor.Roles = this.roles) =
        SafetyAdvisor.evaluateSafety(app, roles, SELF)

    @Test
    fun chiar_checkerul_nu_seOpreste() {
        assertEquals(StopSafety.NEVER, verdict(app(pkg = SELF)).level)
    }

    @Test
    fun uidDeSistem_niciodata() {
        assertEquals(StopSafety.NEVER, verdict(app(uid = 1000)).level)
    }

    @Test
    fun android_areMotivulSpecificNuCelDeUid() {
        val v = verdict(app(pkg = "android", uid = 1000))
        assertEquals(StopSafety.NEVER, v.level)
        assertTrue(v.reason.contains("interfața de bază"))
    }

    @Test
    fun procesPersistent_niciodata() {
        assertEquals(StopSafety.NEVER, verdict(app(isPersistent = true)).level)
    }

    @Test
    fun roluriCritice_niciodata() {
        listOf("com.launcher", "com.tastatura", "com.telefon", "com.mesaje").forEach { pkg ->
            assertEquals(pkg, StopSafety.NEVER, verdict(app(pkg = pkg)).level)
        }
        assertEquals(StopSafety.NEVER, verdict(app(pkg = "com.accesibilitate")).level)
        assertEquals(StopSafety.NEVER, verdict(app(pkg = "com.admin")).level)
    }

    @Test
    fun roluriIndisponibile_nuDaSafe() {
        val v = verdict(app(), SafetyAdvisor.Roles(available = false))
        assertEquals(StopSafety.CAUTION, v.level)
        assertTrue(v.reason.contains("rolurile sistemului"))
    }

    @Test
    fun serviciuInPrimPlan_doarTemporar() {
        assertEquals(StopSafety.CAUTION, verdict(app(foreground = true)).level)
    }

    @Test
    fun aplicatieDeSistem_doarTemporar() {
        assertEquals(StopSafety.CAUTION, verdict(app(isSystem = true)).level)
    }

    @Test
    fun aplicatieObisnuita_deUtilizator_eSigur() {
        assertEquals(StopSafety.SAFE, verdict(app()).level)
    }

    @Test
    fun listaAlba_areIntaietateInUiState() {
        val entry = app().copy(safety = StopSafety.SAFE)
        val ui = UiState(whiteList = setOf(entry.packageName))
        assertEquals(StopSafety.NEVER, ui.safetyOf(entry))
        assertTrue(ui.safetyReasonOf(entry).contains("lista albă"))
        assertEquals(StopSafety.SAFE, UiState().safetyOf(entry))
    }

    private companion object {
        const val SELF = "ro.davinci.checker"
    }
}

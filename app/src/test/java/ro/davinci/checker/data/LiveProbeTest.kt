package ro.davinci.checker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.davinci.checker.shell.ShellBackend
import ro.davinci.checker.shell.ShellResult

/** Backend fals: întoarce un output canned, în formatul real al comenzii LiveProbe. */
private class FakeShell(var out: String) : ShellBackend {
    override val kind: ShellBackend.Kind = ShellBackend.Kind.ADB
    override val label: String = "fake"
    override fun probe(timeoutMs: Long): Boolean = true
    override fun exec(command: String, timeoutMs: Long): ShellResult =
        ShellResult(out, "", 0)
}

class LiveProbeTest {

    private var now = 100_000L
    private val probe = LiveProbe(nowMs = { now })

    private fun output(
        procLine: String = "  100 10123 1024",
        jiffLine: String = "100 1000 2 555",
        batteryCurrent: String = "-30000",
        freqBlock: String = "",
    ): String = buildString {
        appendLine("@@CHECKER_STAT")
        appendLine("cpu  100 0 100 800 0 0 0 0")
        appendLine("cpu0 50 0 50 400 0 0 0 0")
        appendLine("cpu1 50 0 50 400 0 0 0 0")
        appendLine("@@CHECKER_MEM")
        appendLine("MemTotal:       8000000 kB")
        appendLine("MemAvailable:   4000000 kB")
        appendLine("SwapTotal:      1000000 kB")
        appendLine("SwapFree:       900000 kB")
        appendLine("@@CHECKER_LOAD")
        appendLine("1.23 0.90 0.80 1/234 5678")
        appendLine("@@CHECKER_PROC")
        appendLine(procLine)
        appendLine("@@CHECKER_JIFF")
        appendLine(jiffLine)
        appendLine("@@CHECKER_THERM")
        appendLine("@@CHECKER_FREQ")
        append(freqBlock)
        appendLine("@@CHECKER_GPU")
        appendLine("@@CHECKER_BATT")
        appendLine("/sys/class/power_supply/battery/capacity:21")
        appendLine("/sys/class/power_supply/battery/status:discharging")
        appendLine("/sys/class/power_supply/battery/charge_full_design:5000000")
        appendLine("/sys/class/power_supply/battery/charge_full:4700000")
        appendLine("/sys/class/power_supply/battery/current_now:$batteryCurrent")
        appendLine("/sys/class/power_supply/battery/temp:280")
        appendLine("/sys/class/power_supply/battery/cycle_count:412")
        appendLine("/sys/class/power_supply/battery/health:Good")
    }

    @Test
    fun pidReused_nuAtribuieConsumulProcesuluiVechi() {
        val shell = FakeShell(output())

        // Eșantionul 1: procesul cu PID 100 pornit la 555.
        val first = probe.sample(shell)
        assertEquals(2, first.processes.getValue(10123).threadCount)

        // PID-ul 100 e acum al altui proces (starttime 999, jiffies mai mari).
        now += 2_000
        shell.out = output(jiffLine = "100 1500 3 999")
        val reused = probe.sample(shell)
        assertEquals(0f, reused.processes.getValue(10123).cpuPercent, 0.001f)
        assertEquals(3, reused.processes.getValue(10123).threadCount)

        // Același proces (starttime 999), +200 jiffies în 2 s la 100 Hz = 100%.
        now += 2_000
        shell.out = output(jiffLine = "100 1700 3 999")
        val third = probe.sample(shell)
        assertEquals(100f, third.processes.getValue(10123).cpuPercent, 0.01f)
    }

    @Test
    fun baterie_curentMicInMicroAmperiEImpartitCorect() {
        val sample = probe.sample(FakeShell(output(batteryCurrent = "-30000")))
        val battery = sample.stats.battery
        assertEquals(-30, battery?.currentMa)
        assertEquals(5000, battery?.designMah)
        assertEquals(4700, battery?.fullMah)
    }

    @Test
    fun baterie_curentMareInMicroAmperiEImpartitCorect() {
        val sample = probe.sample(FakeShell(output(batteryCurrent = "-1500000")))
        assertEquals(-1500, sample.stats.battery?.currentMa)
    }

    @Test
    fun clustere_sortateNumericNuLexicografic() {
        val freq = buildString {
            appendLine("/sys/devices/system/cpu/cpufreq/policy10/scaling_cur_freq:2000000")
            appendLine("/sys/devices/system/cpu/cpufreq/policy2/scaling_cur_freq:1800000")
        }
        val sample = probe.sample(FakeShell(output(freqBlock = freq)))
        assertEquals(
            listOf("policy2", "policy10"),
            sample.stats.clusters.map { it.policy },
        )
        assertTrue(sample.stats.clusters.none { it.currentMhz == 0 })
    }
}

package ro.davinci.checker.shell

import android.os.Binder
import android.os.Parcel
import java.util.concurrent.TimeUnit

/**
 * User service Shizuku.
 *
 * NU este un [android.app.Service]. Shizuku 13 pornește clasa într-un proces cu
 * uid `shell` prin `moe.shizuku.starter.ServiceStarter`, care încarcă clasa prin
 * reflection și o folosește direct ca [android.os.IBinder]. Un `Service` aici
 * dă `ClassCastException: ... cannot be cast to android.os.IBinder` și legătura
 * nu se stabilește niciodată (exact simptomul „Shizuku nu merge").
 *
 * Comunicarea e prin [Parcel]/`transact`, fără `aidl` sau `Messenger`.
 */
class ShellUserService : Binder() {

    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
        if (code == MSG_EXEC) {
            val command = data.readString().orEmpty()
            val timeoutMs = data.readInt().coerceIn(1_000, 120_000)
            val (exit, output) = runCommand(command, timeoutMs)
            reply?.writeInt(exit)
            reply?.writeString(output)
            return true
        }
        return super.onTransact(code, data, reply, flags)
    }

    private fun runCommand(command: String, timeoutMs: Int): Pair<Int, String> {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()

            val output = StringBuilder()
            process.inputStream.bufferedReader().use { reader ->
                val buffer = CharArray(8 * 1024)
                while (true) {
                    val read = reader.read(buffer)
                    if (read < 0) break
                    if (output.length < MAX_OUTPUT_CHARS) output.appendRange(buffer, 0, read)
                }
            }

            val finished = process.waitFor(timeoutMs.toLong(), TimeUnit.MILLISECONDS)
            if (!finished) {
                process.destroy()
                return -1 to "$output\nTimeout după $timeoutMs ms: $command"
            }
            process.exitValue() to output.toString()
        } catch (t: Throwable) {
            -1 to (t.message ?: t.javaClass.simpleName)
        }
    }

    companion object {
        const val MSG_EXEC = 1
        private const val MAX_OUTPUT_CHARS = 512 * 1024
    }
}

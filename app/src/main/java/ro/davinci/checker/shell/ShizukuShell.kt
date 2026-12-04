package ro.davinci.checker.shell

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.Parcel
import rikka.shizuku.Shizuku
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Backend Shizuku.
 *
 * Din versiunea 13, API-ul nu mai oferă `Shizuku.newProcess`; comenzile se
 * rulează printr-un user-service legat cu `Shizuku.bindUserService`. Clasa
 * [ShellUserService] e un [android.os.Binder] (nu un `Service`) și rulează într-un
 * proces cu uid `shell`, deci are exact privilegiile `adb shell`.
 */
class ShizukuShell(private val context: Context) : ShellBackend {

    override val kind: ShellBackend.Kind = ShellBackend.Kind.SHIZUKU
    override val label: String = "Shizuku (uid shell)"

    fun binderAlive(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun permissionGranted(): Boolean = runCatching {
        binderAlive() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    override fun probe(timeoutMs: Long): Boolean {
        if (!permissionGranted()) return false
        if (!ensureBound(timeoutMs)) return false
        val result = exec("echo checker-ok; id -u", timeoutMs)
        return result.code == 0 && result.out.contains("checker-ok")
    }

    override fun exec(command: String, timeoutMs: Long): ShellResult = synchronized(lock) {
        val binder = bound ?: return ShellResult("", "Serviciul Shizuku nu e conectat.", -1)
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeString(command)
            data.writeInt(timeoutMs.toInt().coerceIn(1_000, 120_000))
            binder.transact(ShellUserService.MSG_EXEC, data, reply, 0)
            val code = reply.readInt()
            val output = reply.readString().orEmpty()
            ShellResult(output, "", code)
        } catch (t: Throwable) {
            ShellResult("", t.message ?: t.javaClass.simpleName, -1)
        } finally {
            data.recycle()
            reply.recycle()
        }
    }

    override fun close() {
        // Legătura rămâne activă pe durata procesului: Shizuku refuză
        // rebind-ul repetat pe aceleași argumente.
    }

    private fun ensureBound(timeoutMs: Long): Boolean {
        bound?.let { return true }

        val latch = CountDownLatch(1)
        connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                bound = binder
                latch.countDown()
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                bound = null
            }
        }

        return try {
            val args = Shizuku.UserServiceArgs(
                ComponentName(context.packageName, ShellUserService::class.java.name),
            )
                .daemon(false)
                .processNameSuffix("shell")
                .debuggable(false)
                .version(1)

            Shizuku.bindUserService(args, connection!!)
            latch.await(timeoutMs.coerceAtLeast(5_000), TimeUnit.MILLISECONDS)
            bound != null
        } catch (t: Throwable) {
            bound = null
            false
        }
    }

    private val lock = Any()

    private companion object {
        @Volatile
        private var bound: IBinder? = null

        @Volatile
        private var connection: ServiceConnection? = null
    }
}

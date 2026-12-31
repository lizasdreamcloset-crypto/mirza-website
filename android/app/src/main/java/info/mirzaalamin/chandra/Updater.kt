package info.mirzaalamin.chandra

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class Update(val code: Int, val name: String, val notes: String, val sha256: String)

/**
 * অ্যাপের ভেতর থেকে আপডেট। ওয়েবসাইটের app/latest.json-এ নতুন সংস্করণের নম্বর থাকে, APK থাকে app/chandra.apk-এ।
 * একই কী দিয়ে সাইন করা না হলে Android নিজেই ইনস্টল আটকে দেয়।
 */
object Updater {
    private const val BASE = "https://www.mirzaalamin.info/app/"

    fun parse(json: String, current: Int): Update? {
        val o = JSONObject(json)
        val u = Update(o.getInt("versionCode"), o.getString("versionName"), o.optString("notes"), o.getString("sha256"))
        return u.takeIf { it.code > current }
    }

    /** নতুন সংস্করণ না থাকলে null */
    suspend fun check(current: Int): Update? = withContext(Dispatchers.IO) {
        open("latest.json") { c -> parse(c.inputStream.bufferedReader().use { it.readText() }, current) }
    }

    /** APK নামিয়ে যাচাই করে। progress ০ থেকে ১০০ */
    suspend fun download(ctx: Context, u: Update, progress: (Int) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(ctx.cacheDir, "updates").apply { deleteRecursively(); mkdirs() }
        val f = File(dir, "chandra-${u.code}.apk")
        val hash = MessageDigest.getInstance("SHA-256")
        open("chandra.apk") { c ->
            val total = c.contentLength
            var done = 0L
            c.inputStream.use { input ->
                f.outputStream().use { out ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        ensureActive()
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        hash.update(buf, 0, n)
                        done += n
                        if (total > 0) progress((done * 100 / total).toInt())
                    }
                }
            }
        }
        val got = hash.digest().joinToString("") { "%02x".format(it) }
        if (!got.equals(u.sha256, ignoreCase = true)) {
            f.delete()
            throw IOException("sha256 mismatch")
        }
        f
    }

    /** ইনস্টলের প্রশ্ন ছাড়া আপডেট বসানো সম্ভব কি না: Android 12+, আর এই অ্যাপের ইনস্টলের অনুমতি আগে থেকেই আছে */
    fun quiet(ctx: Context) = Build.VERSION.SDK_INT >= 31 && ctx.packageManager.canRequestPackageInstalls()

    /**
     * প্রশ্ন ছাড়া আপডেট বসায়। ঠিকমতো বসলে Android অ্যাপটা বন্ধ করে দেয়, তাই তখন কিছু ফেরত আসে না।
     * Android তবু অনুমতি চাইলে ask-এ সেই পর্দার Intent আসে; না হলে failed।
     */
    @RequiresApi(31)
    suspend fun installQuietly(ctx: Context, apk: File, ask: (Intent) -> Unit, failed: () -> Unit) {
        val action = ctx.packageName + ".INSTALLED"
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                val status = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
                if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                    @Suppress("DEPRECATION") val screen = i.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                    if (screen != null) return ask(screen)
                }
                runCatching { ctx.unregisterReceiver(this) }
                if (status != PackageInstaller.STATUS_SUCCESS) failed()
            }
        }
        ContextCompat.registerReceiver(ctx, receiver, IntentFilter(action), ContextCompat.RECEIVER_NOT_EXPORTED)
        try {
            withContext(Dispatchers.IO) {
                val installer = ctx.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                    setAppPackageName(ctx.packageName)
                    setSize(apk.length())
                    setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }
                val id = installer.createSession(params)
                installer.openSession(id).use { s ->
                    s.openWrite("chandra.apk", 0, apk.length()).use { out -> apk.inputStream().use { it.copyTo(out) }; s.fsync(out) }
                    val done = PendingIntent.getBroadcast(ctx, id, Intent(action).setPackage(ctx.packageName), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
                    s.commit(done.intentSender)
                }
            }
        } catch (e: Exception) {
            runCatching { ctx.unregisterReceiver(receiver) }
            throw e
        }
    }

    fun installIntent(ctx: Context, apk: File): Intent =
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(FileProvider.getUriForFile(ctx, ctx.packageName + ".files", apk), "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

    private inline fun <T> open(file: String, use: (HttpURLConnection) -> T): T {
        val c = URL(BASE + file).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 15_000
            c.readTimeout = 30_000
            c.useCaches = false
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
            return use(c)
        } finally {
            c.disconnect()
        }
    }
}

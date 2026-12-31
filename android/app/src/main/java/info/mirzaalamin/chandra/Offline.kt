package info.mirzaalamin.chandra

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.io.IOException
import java.security.KeyStore
import java.text.Normalizer
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * নেট ছাড়া ভোটার খোঁজা। তালিকা APK বা রিপোতে থাকে না, ব্যবহারকারী চাইলে সার্ভার থেকে নামে।
 * ফোনে থাকে অ্যাপের নিজের ফোল্ডারে, ওই ফোনের Android Keystore-এর চাবি দিয়ে এনক্রিপ্ট করা।
 */
object Offline {
    private const val ALIAS = "voters"
    private fun dir(ctx: Context) = File(ctx.noBackupFilesDir, "voters")
    private fun file(ctx: Context, ward: Int) = File(dir(ctx), "$ward.bin")

    class Pack(val ward: Int, val voters: List<Voter>)

    @Volatile private var cache: Pair<Pack, List<String>>? = null

    /** ৯টি ওয়ার্ডই নামানো আছে কি না */
    fun ready(ctx: Context) = (1..9).all { file(ctx, it).exists() }

    /** সার্ভারের পাঠানো প্যাক খোলে; ভুল বা অসম্পূর্ণ হলে ব্যর্থ হয় */
    fun open(pack: ByteArray, keyHex: String): ByteArray {
        val key = SecretKeySpec(keyHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray(), "AES")
        return Cipher.getInstance("AES/CBC/PKCS5Padding").run {
            init(Cipher.DECRYPT_MODE, key, IvParameterSpec(pack, 0, 16))
            doFinal(pack, 16, pack.size - 16)
        }
    }

    fun parse(plain: ByteArray): Pack {
        val s = StringBuilder(plain.size)
        for (b in plain) {
            val c = b.toInt() and 0xFF
            s.append(when { c >= 128 -> (0x980 + c - 128).toChar(); c == 1 -> '।'; c == 2 -> '·'; c == 3 -> '\u200C'; c == 4 -> '\u200D'; else -> c.toChar() })
        }
        val lines = s.split('\n')
        val head = lines[0].split('\t')
        if (head[0] != "V1") throw IOException("bad pack")
        val voters = lines.drop(1).filter { it.isNotEmpty() }.map { l ->
            val f = l.split('\t').map { it.trim() }
            Voter(name = f[0], father = f[1], mother = f[2], dob = f[3], voterNo = f[4], slipNo = f[5], center = f[6])
        }
        if (voters.isEmpty() || voters.size != head[2].toInt()) throw IOException("incomplete pack")
        return Pack(head[1].toInt(), voters)
    }

    /**
     * সব ওয়ার্ড নামলে তবেই পুরনো তালিকার জায়গায় বসে। progress ০ থেকে ১০০।
     * মাঝপথে নেট গেলে নামানো ওয়ার্ডগুলো এক দিন থাকে, পরের বার বাকিগুলো থেকে শুরু হয়।
     */
    suspend fun download(ctx: Context, secret: String, progress: (Int) -> Unit): Map<Int, Int> {
        val tmp = File(ctx.noBackupFilesDir, "voters-new").apply { mkdirs() }
        val counts = (1..9).associateWith { w ->
            val part = File(tmp, "$w.bin")
            val kept = if (System.currentTimeMillis() - part.lastModified() < 86_400_000) runCatching { parse(unseal(part.readBytes())) }.getOrNull() else null
            val p = kept ?: open(VoterApi.pack(w, secret.take(32)), secret.drop(32)).let { plain ->
                parse(plain).also { if (it.ward != w) throw IOException("wrong ward"); part.writeBytes(seal(plain)) }
            }
            progress(w * 100 / 9)
            p.voters.size
        }
        dir(ctx).deleteRecursively()
        if (!tmp.renameTo(dir(ctx))) throw IOException("rename")
        cache = null
        return counts
    }

    fun search(ctx: Context, ward: Int, name: String, dob: String?): List<Voter> {
        val (pack, norms) = cache?.takeIf { it.first.ward == ward }
            ?: parse(unseal(file(ctx, ward).readBytes())).let { p -> (p to p.voters.map { norm(it.name) }).also { cache = it } }
        return match(pack.voters, norms, name, dob)
    }

    /** সার্ভারের find_voter_slip-এর মতো একই নিয়ম */
    fun match(voters: List<Voter>, norms: List<String>, name: String, dob: String?): List<Voter> {
        val q = norm(name)
        if (name.isNotBlank() && q.length < 2 || name.isBlank() && dob == null) return emptyList()
        return voters.asSequence().filterIndexed { i, v -> (q.isEmpty() || q in norms[i]) && (dob == null || v.dob == dob) }.take(VoterApi.MAX_RESULTS).toList()
    }

    private const val FROM = "আইঈউঊএঐওঔীূ"
    private const val TO = "ািিুুেৈোৌিু"

    /** schema.sql-এর norm_name: ফাঁকা, চিহ্ন, হসন্ত, নুক্তা বাদ; স্বরবর্ণ আর কার একই */
    fun norm(t: String): String = buildString {
        for (c in Normalizer.normalize(t, Normalizer.Form.NFC).lowercase()) {
            val i = FROM.indexOf(c)
            when {
                i >= 0 -> append(TO[i])
                c == 'অ' || c == 'ঃ' || c == '\u09CD' || c == '\u09BC' -> {}
                c.isLetterOrDigit() || c.category.code[0] == 'M' -> append(c)
            }
        }
    }

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(
                KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build(),
            )
            generateKey()
        }
    }

    private fun seal(b: ByteArray): ByteArray = Cipher.getInstance("AES/GCM/NoPadding").run { init(Cipher.ENCRYPT_MODE, key()); iv + doFinal(b) }
    private fun unseal(b: ByteArray): ByteArray = Cipher.getInstance("AES/GCM/NoPadding").run { init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, b, 0, 12)); doFinal(b, 12, b.size - 12) }
}

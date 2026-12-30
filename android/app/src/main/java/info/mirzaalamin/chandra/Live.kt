package info.mirzaalamin.chandra

import org.json.JSONArray
import org.json.JSONObject
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

data class Notice(val title: String, val date: String, val text: String)
data class Contact(val name: String, val phone: String, val note: String = "")
data class Item(val name: String, val note: String = "")

/** ওয়েবসাইটের অ্যাডমিন প্যানেল থেকে লেখা তথ্য। অ্যাপ আপডেট ছাড়াই বদলায়। */
data class Live(
    val notices: List<Notice> = emptyList(),
    val numbers: List<Contact> = emptyList(),
    val markets: List<Item> = emptyList(),
    val schools: List<Item> = emptyList(),
    val donors: List<Contact> = emptyList(),
    val voteAt: Long = VOTE_AT,
    val voteHours: Int = 8,
) {
    companion object {
        /** ২১ জানুয়ারি ২০২৭, সকাল ৮টা (বাংলাদেশ) */
        const val VOTE_AT = 1_800_496_800_000L
        const val KEYS = "app_notices,app_numbers,app_markets,app_schools,app_donors,election"

        fun parse(json: String): Live {
            val rows = JSONArray(json).objects().associate { it.getString("key") to it.opt("value") }
            fun list(k: String) = (rows[k] as? JSONArray)?.objects().orEmpty()
            val e = rows["election"] as? JSONObject
            return Live(
                notices = list("app_notices").map { Notice(it.text("title"), it.text("date"), it.text("text")) }.filter { it.title.isNotEmpty() || it.text.isNotEmpty() },
                numbers = list("app_numbers").map { Contact(it.text("name"), it.text("phone")) }.filter { it.name.isNotEmpty() && dial(it.phone).isNotEmpty() },
                markets = list("app_markets").map { Item(it.text("name"), it.text("days")) }.filter { it.name.isNotEmpty() },
                schools = list("app_schools").map { Item(it.text("name"), it.text("note")) }.filter { it.name.isNotEmpty() },
                donors = list("app_donors").map { Contact(it.text("name"), it.text("phone"), it.text("group")) }.filter { it.name.isNotEmpty() && dial(it.phone).isNotEmpty() },
                voteAt = e?.let { time(it.text("at")) } ?: VOTE_AT,
                voteHours = e?.optInt("hours", 8) ?: 8,
            )
        }

        private fun time(s: String): Long? = try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.ROOT).parse(s)?.time
        } catch (_: ParseException) {
            null
        }
    }
}

/** কল করার নম্বর: বাংলা অঙ্ক, ফাঁকা বা ড্যাশ থাকলেও চলে */
fun dial(s: String): String = digits(s).let { if (it.startsWith("880")) "+$it" else it }

/** ভোট পর্যন্ত বাকি দিন, ঘণ্টা, মিনিট; ভোট শুরু হয়ে গেলে null */
fun remaining(now: Long, at: Long): Triple<Int, Int, Int>? {
    val m = (at - now + 59_999) / 60_000
    return if (m <= 0) null else Triple((m / 1440).toInt(), (m / 60 % 24).toInt(), (m % 60).toInt())
}

internal fun JSONArray.objects() = (0 until length()).mapNotNull { optJSONObject(it) }
internal fun JSONObject.text(k: String) = if (isNull(k)) "" else optString(k).trim()

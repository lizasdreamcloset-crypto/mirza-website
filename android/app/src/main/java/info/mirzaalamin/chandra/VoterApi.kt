package info.mirzaalamin.chandra

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class Voter(
    val name: String,
    val father: String,
    val mother: String,
    val dob: String,
    val voterNo: String,
    val slipNo: String,
    val center: String,
)

/** ভোটার তালিকা অ্যাপে থাকে না। সার্ভারের ফাংশন দিয়ে শুধু বাছাই করা ওয়ার্ডে খোঁজা হয়। */
object VoterApi {
    private const val BASE = "https://cezgtydmhwwbwdbnnjld.supabase.co/rest/v1/rpc/"

    // প্রকাশ্য (publishable) কী, ওয়েবসাইটেও এটিই আছে। এটি দিয়ে voters টেবিল পড়া যায় না।
    private const val KEY = "sb_publishable_MhdlMSX3KAcUUfMJ_qKm0g_8jhlAlBK"
    const val MAX_RESULTS = 30

    suspend fun search(ward: Int, name: String, dob: String?): List<Voter> {
        val body = JSONObject()
            .put("p_ward", ward)
            .put("p_name", name.ifBlank { null } ?: JSONObject.NULL)
            .put("p_dob", dob ?: JSONObject.NULL)
        return post("find_voter_slip", body).objects().map {
            Voter(
                name = it.text("name"), father = it.text("father"), mother = it.text("mother"),
                dob = it.text("dob"), voterNo = it.text("voter_no"),
                slipNo = it.text("slip_no"), center = it.text("center"),
            )
        }
    }

    suspend fun wardCounts(): Map<Int, Int> =
        post("voter_ward_counts", JSONObject()).objects().associate { it.getInt("ward") to it.getInt("total") }

    private suspend fun post(fn: String, body: JSONObject): JSONArray = withContext(Dispatchers.IO) {
        val c = URL(BASE + fn).openConnection() as HttpURLConnection
        try {
            c.requestMethod = "POST"
            c.connectTimeout = 15_000
            c.readTimeout = 20_000
            c.doOutput = true
            c.setRequestProperty("apikey", KEY)
            c.setRequestProperty("Content-Type", "application/json")
            c.outputStream.use { it.write(body.toString().toByteArray()) }
            if (c.responseCode != 200) throw ServerException(c.responseCode)
            JSONArray(c.inputStream.bufferedReader().use { it.readText() })
        } finally {
            c.disconnect()
        }
    }

    private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }
    private fun JSONObject.text(k: String) = if (isNull(k)) "" else getString(k).trim()
}

class ServerException(code: Int) : IOException("HTTP $code")

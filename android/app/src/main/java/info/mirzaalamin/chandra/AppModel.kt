package info.mirzaalamin.chandra

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class Status(val text: String, val error: Boolean = false)

enum class Page { Home, Voters, Union, Services, Numbers, Schools, Health, Markets, Worship, News, Donors, Settings, Frame }

class AppModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("wards", Context.MODE_PRIVATE)

    var counts by mutableStateOf((1..9).associateWith { prefs.getInt("w$it", 0) }.filterValues { it > 0 }); private set
    var page by mutableStateOf(Page.Home)
    /** শেষবার পাওয়া তথ্য ফোনে থাকে, তাই ইন্টারনেট না থাকলেও দেখা যায় */
    var live by mutableStateOf(prefs.getString("live", null)?.let { runCatching { Live.parse(it) }.getOrNull() } ?: Live()); private set
    /** ০ = ফোনের মতো, ১ = লাইট, ২ = ডার্ক */
    var theme by mutableStateOf(prefs.getInt("theme", 0)); private set
    var countsLoading by mutableStateOf(false); private set
    private var seen by mutableStateOf(prefs.getInt("seen", 0))
    /** না-পড়া নোটিশ থাকলে true */
    val unread get() = live.notices.isNotEmpty() && live.notices.hashCode() != seen
    val frame = FrameEdit()
    var ward by mutableStateOf(0); private set
    var name by mutableStateOf("")
    var day by mutableStateOf("")
    var month by mutableStateOf("")
    var year by mutableStateOf("")
    var results by mutableStateOf<List<Voter>>(emptyList()); private set
    var status by mutableStateOf<Status?>(null); private set
    /** খোঁজা ঠিকমতো হয়েছে, কিন্তু কেউ মেলেনি */
    var notFound by mutableStateOf(false); private set
    var searching by mutableStateOf(false); private set
    var selected by mutableStateOf<Voter?>(null)
    private var job: Job? = null

    var update by mutableStateOf<Update?>(null); private set
    /** নামানো চললে ০ থেকে ১০০, না চললে null */
    var progress by mutableStateOf<Int?>(null); private set
    var updateFailed by mutableStateOf(false); private set
    /** নামানো শেষ, ইনস্টলের অপেক্ষায় */
    var apk by mutableStateOf<File?>(null); private set

    /** সেটিংস থেকে নিজে আপডেট খুঁজলে তার ফল */
    var updateNote by mutableStateOf<Status?>(null); private set
    var checking by mutableStateOf(false); private set

    fun chooseTheme(i: Int) { theme = i; prefs.edit { putInt("theme", i) } }

    fun noticesSeen() { seen = live.notices.hashCode(); prefs.edit { putInt("seen", seen) } }

    fun checkUpdate(byHand: Boolean = false) {
        if (update != null || checking) return
        checking = true
        if (byHand) updateNote = null
        viewModelScope.launch {
            try {
                update = Updater.check(BuildConfig.VERSION_CODE)
                if (byHand && update == null) updateNote = Status("আপনার অ্যাপ একদম নতুন সংস্করণে আছে।")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // আপডেট দেখা না গেলে অ্যাপ আগের মতোই চলবে
                if (byHand) updateNote = Status("আপডেট দেখা গেল না। ইন্টারনেট চালু আছে কি না দেখুন।", true)
            } finally {
                checking = false
            }
        }
    }

    fun downloadUpdate() {
        val u = update ?: return
        if (progress != null) return
        progress = 0
        updateFailed = false
        viewModelScope.launch {
            try {
                apk = Updater.download(getApplication(), u) { progress = it }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                updateFailed = true
            }
            progress = null
        }
    }

    /** আপডেট বসানো চলছে; শেষ হলে Android অ্যাপটা বন্ধ করে দেয় */
    var installing by mutableStateOf(false); private set
    /** একবার না পারলে পরের চাপে সাধারণ ইনস্টলের পর্দা */
    private var quietFailed = false

    /** যেখানে সম্ভব প্রশ্ন ছাড়াই বসায়; না পারলে open দিয়ে Android-এর ইনস্টলের পর্দা খোলে */
    fun install(open: (Intent) -> Unit) {
        val f = apk ?: return
        if (installing) return
        val app = getApplication<Application>()
        val old = { installing = false; open(Updater.installIntent(app, f)) }
        if (Build.VERSION.SDK_INT < 31 || quietFailed || !Updater.quiet(app)) return old()
        installing = true
        viewModelScope.launch {
            try {
                Updater.installQuietly(app, f, ask = { installing = false; open(it) }, failed = { installing = false; quietFailed = true })
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                old()
            }
        }
    }

    /** ফোনে তালিকা রাখা থাকলে সেখানেই খোঁজা হয়, নেট লাগে না */
    var offline by mutableStateOf(Offline.ready(app)); private set
    var packProgress by mutableStateOf<Int?>(null); private set
    var packFailed by mutableStateOf(false); private set
    private var packTotal by mutableStateOf(prefs.getInt("pack", 0))
    /** সার্ভারের তালিকা বদলেছে, আবার নামানো দরকার */
    val offlineOld get() = offline && counts.size == 9 && counts.values.sum() != packTotal

    /** নেট থাকলে তালিকা নিজে থেকেই নামে (loadCounts থেকে); বোতাম শুধু আবার চেষ্টার জন্য */
    fun downloadPack() {
        if (packProgress != null) return
        packProgress = 0
        packFailed = false
        viewModelScope.launch {
            try {
                val got = withContext(Dispatchers.IO) { Offline.download(getApplication(), BuildConfig.OFFLINE_SECRET) { packProgress = it } }
                counts = got
                packTotal = got.values.sum()
                prefs.edit { putInt("pack", packTotal); got.forEach { (w, n) -> putInt("w$w", n) } }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                packFailed = true
            }
            offline = Offline.ready(getApplication())
            packProgress = null
        }
    }

    /** ফোনের তালিকা পড়া না গেলে null, তখন সার্ভারে খোঁজা হয় */
    private suspend fun searchHere(q: String, dob: String?): List<Voter>? =
        if (!offline) null else withContext(Dispatchers.IO) { runCatching { Offline.search(getApplication(), ward, q, dob) }.getOrNull() }

    fun loadLive() {
        viewModelScope.launch {
            try {
                val json = VoterApi.live()
                live = Live.parse(json)
                prefs.edit { putString("live", json) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // না পেলে আগের তথ্যই থাকবে
            }
        }
    }

    /** ওয়ার্ডের ভোটার সংখ্যা; তালিকা ফোনে না থাকলে বা বদলালে সেটাও নামানো শুরু হয় */
    fun loadCounts() {
        if (countsLoading) return
        countsLoading = true
        viewModelScope.launch {
            try {
                val fresh = VoterApi.wardCounts()
                if (fresh.isNotEmpty()) {
                    counts = fresh
                    prefs.edit { fresh.forEach { (w, n) -> putInt("w$w", n) } }
                    if (!offline || offlineOld) downloadPack()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // সংখ্যাটা শুধু দেখানোর জন্য, না পেলেও খোঁজা চলবে
                if (!offline && packProgress == null) packFailed = true
            } finally {
                countsLoading = false
            }
        }
    }

    fun openWard(n: Int) {
        job?.cancel()
        searching = false
        ward = n
        name = ""; day = ""; month = ""; year = ""
        results = emptyList(); status = null; selected = null
    }

    fun back() { when { selected != null -> selected = null; ward != 0 -> openWard(0); else -> page = Page.Home } }

    /** খোঁজা শুরু হলে true */
    fun search(): Boolean {
        results = emptyList()
        notFound = false
        val dob = when (val d = parseDob(day, month, year)) {
            Dob.Empty -> null
            Dob.Partial -> return fail("জন্মতারিখের দিন, মাস আর চার সংখ্যার সাল তিনটিই লিখুন।")
            Dob.Invalid -> return fail("এই জন্মতারিখটা সঠিক নয়।")
            is Dob.Ok -> d.iso
        }
        val q = name.trim()
        if (q.count { !it.isWhitespace() } < 2 && (q.isNotEmpty() || dob == null))
            return fail("নাম (অন্তত ২ অক্ষর) অথবা জন্মতারিখ লিখুন।")
        job?.cancel()
        searching = true
        status = null
        job = viewModelScope.launch {
            try {
                results = searchHere(q, dob) ?: VoterApi.search(ward, q, dob)
                notFound = results.isEmpty()
                status = when {
                    results.isEmpty() -> Status("এই ওয়ার্ডে মিল পাওয়া যায়নি। নামের বানান বদলে, বা শুধু জন্মতারিখ দিয়ে দেখুন।", true)
                    results.size >= VoterApi.MAX_RESULTS -> Status("প্রথম ${bn(VoterApi.MAX_RESULTS)} জনকে দেখানো হচ্ছে। কমাতে পুরো নাম বা জন্মতারিখ দিন।")
                    else -> Status("${bn(results.size)} জনকে পাওয়া গেছে। নামে চাপ দিন।")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: ServerException) {
                fail("সার্ভারে সমস্যা হচ্ছে। একটু পরে আবার চেষ্টা করুন।")
            } catch (_: Exception) {
                fail("খোঁজা গেল না। ইন্টারনেট চালু করে আবার চেষ্টা করুন। একবার নেট চালু রেখে অ্যাপ খুললে তালিকা নিজে থেকে নেমে যাবে, তখন নেট ছাড়াও খোঁজা যাবে।")
            }
            searching = false
        }
        return true
    }

    private fun fail(t: String): Boolean { status = Status(t, true); return false }
}

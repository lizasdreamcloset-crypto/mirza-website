package info.mirzaalamin.chandra

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Calendar

class Tile(val page: Page, val label: String, val icon: Int)

val tiles = listOf(
    Tile(Page.Union, "ইউনিয়ন পরিচিতি", R.drawable.d3_union),
    Tile(Page.Services, "ইউনিয়ন সেবা", R.drawable.d3_services),
    Tile(Page.Numbers, "জরুরি নম্বর", R.drawable.d3_numbers),
    Tile(Page.Schools, "স্কুল ও মাদ্রাসা", R.drawable.d3_schools),
    Tile(Page.Health, "স্বাস্থ্যসেবা", R.drawable.d3_health),
    Tile(Page.Markets, "হাট-বাজার", R.drawable.d3_markets),
    Tile(Page.Worship, "মসজিদ ও মন্দির", R.drawable.d3_worship),
    Tile(Page.News, "খবর ও নোটিশ", R.drawable.d3_news),
    Tile(Page.Donors, "রক্তদাতা", R.drawable.d3_donors),
)

private fun greeting() = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..11 -> "শুভ সকাল"
    in 12..15 -> "শুভ দুপুর"
    in 16..17 -> "শুভ বিকেল"
    in 18..20 -> "শুভ সন্ধ্যা"
    else -> "স্বাগতম"
}

@Composable
fun Home(m: AppModel) = Screen(tab = true) {
    Row(Modifier.padding(top = 12.dp).appear(0), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(greeting(), color = C.muted, style = Type.base)
            Text("১২ নং চান্দ্রা ইউনিয়ন", Modifier.semantics { heading() }, style = Type.title)
        }
        RoundButton(R.drawable.ic_bell, if (m.unread) "খবর ও নোটিশ, নতুন আছে" else "খবর ও নোটিশ", { m.page = Page.News }, m.unread)
    }
    Hero(m.live, Modifier.appear(1))
    m.update?.let { UpdateCard(m, it) }
    Glass(Modifier.fillMaxWidth().appear(2), { m.page = Page.Voters }, fill = Brand.goldFill, edge = remember { Brush.verticalGradient(listOf(Color(0xB3FFFFFF), Color(0x33FFFFFF))) }) {
        Row(Modifier.padding(start = 14.dp, end = 18.dp, top = 12.dp, bottom = 12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Icon3d(R.drawable.d3_voter, 72.dp)
            Column(Modifier.weight(1f)) {
                Text("ভোটার স্লিপ খুঁজুন", style = Type.number, color = Brand.onGold)
                Text("নাম বা জন্মতারিখ দিয়ে", style = Type.small, color = Color(0xFF4A3A0A))
            }
            Icon(painterResource(R.drawable.ic_go), null, tint = Brand.onGold)
        }
    }
    FrameCard(m, Modifier.appear(3))
    m.live.notices.firstOrNull()?.let { n ->
        Glass(Modifier.fillMaxWidth().appear(3), { m.page = Page.News }) {
            Row(Modifier.padding(14.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Icon3d(R.drawable.d3_news, 48.dp)
                Column(Modifier.weight(1f)) {
                    Text("সর্বশেষ নোটিশ", style = Type.small, color = C.muted)
                    Text(n.title.ifEmpty { n.text }, style = Type.strong, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
    val voters = if (m.counts.size == 9) m.counts.values.sum() else Union.VOTERS
    Row(Modifier.height(IntrinsicSize.Min).appear(4), Arrangement.spacedBy(10.dp)) {
        listOf(bnGroup(voters) to "ভোটার", "৯" to "ওয়ার্ড", "৩" to "গ্রাম ও মৌজা").forEachIndexed { i, (n, t) ->
            Glass(Modifier.weight(if (i == 0) 1.25f else 1f).fillMaxHeight(), { m.page = if (i < 2) Page.Voters else Page.Union }, RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(horizontal = 6.dp, vertical = 10.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                    Text(n, style = Type.number, color = C.accent, maxLines = 1)
                    Text(t, style = Type.label, color = C.muted, textAlign = TextAlign.Center)
                }
            }
        }
    }
    Title("ইউনিয়নের সব সেবা", Modifier.appear(5))
    tiles.chunked(3).forEachIndexed { r, row ->
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEachIndexed { i, t ->
                Glass(Modifier.weight(1f).fillMaxHeight().appear(6 + r * 3 + i), { m.page = t.page }, RoundedCornerShape(22.dp)) {
                    Column(Modifier.heightIn(min = 124.dp).padding(horizontal = 4.dp, vertical = 12.dp), Arrangement.spacedBy(8.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
                        Icon3d(t.icon, 60.dp)
                        Text(t.label, style = Type.label, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
    Text("এটি সরকারি অ্যাপ নয়। সংস্করণ ${bn(BuildConfig.VERSION_NAME)}", Modifier.fillMaxWidth().padding(top = 4.dp), C.muted, style = Type.small, textAlign = TextAlign.Center)
}

/** লোগো আর ভোটের কাউন্টডাউন */
@Composable
private fun Hero(l: Live, modifier: Modifier) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(1000 - System.currentTimeMillis() % 1000); now = System.currentTimeMillis() } }
    val left = remaining(now, l.voteAt)
    Glass(modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp), fill = Brand.hero, edge = remember { Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color(0x14FFFFFF))) }) {
        Column(
            Modifier.drawBehind {
                // চাঁদের আলো
                drawCircle(Brush.radialGradient(listOf(Color(0x59E9B949), Color.Transparent), Offset(size.width * .95f, 0f), size.width * .55f), size.width * .55f, Offset(size.width * .95f, 0f))
            }.padding(18.dp),
            Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_logo), null, Modifier.width(104.dp).aspectRatio(744f / 670f))
                Column(Modifier.weight(1f)) {
                    val (a, b) = when {
                        left != null -> "ইউপি নির্বাচনের বাকি" to "ভোটার স্লিপ আগেই নিয়ে রাখুন"
                        now < l.voteAt + l.voteHours * 3_600_000L -> "আজ ভোট" to "ভোটার স্লিপ সঙ্গে নিন"
                        else -> "আমাদের ইউনিয়ন" to "চাঁদপুর সদর, চাঁদপুর"
                    }
                    Text(a, style = Type.section, color = Brand.onGreen)
                    Text(b, style = Type.small, color = Brand.onGreenMuted)
                }
            }
            if (left != null) {
                val parts = left.zip(listOf("দিন", "ঘণ্টা", "মিনিট", "সেকেন্ড"))
                Row(
                    Modifier.clearAndSetSemantics { contentDescription = parts.take(3).joinToString(" ") { "${bn(it.first)} ${it.second}" } + " বাকি" },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) { parts.forEach { (n, t) -> Box(Modifier.weight(1f)) { SmallText { TimeBox(n, t, Modifier.fillMaxWidth()) } } } }
            }
        }
    }
}

@Composable
private fun TimeBox(n: Int, label: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundSmall).background(Color(0x24FFFFFF)).border(1.dp, Color(0x33FFFFFF), RoundSmall).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedContent(n, transitionSpec = { (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut()) }, label = "time") {
            Text(bn("%02d".format(java.util.Locale.ROOT, it)), style = Type.number, color = Color(0xFFFFD976), maxLines = 1)
        }
        Text(label, style = Type.label, color = Brand.onGreenMuted, maxLines = 1)
    }
}

@Composable
fun UpdateCard(m: AppModel, u: Update) {
    val ctx = LocalContext.current
    val install = { m.install { ctx.open(it, "ইনস্টল চালু করা গেল না।") } }
    var asked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(m.apk) { if (m.apk != null && !asked) { asked = true; install() } }
    Glass(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), Arrangement.spacedBy(10.dp)) {
            Text("নতুন আপডেট এসেছে (${bn(u.name)})", style = Type.card)
            if (u.notes.isNotBlank()) Text(u.notes, color = C.muted)
            val apk = m.apk
            val p = m.progress
            if (p != null) {
                val w by animateFloatAsState(p / 100f, label = "progress")
                LinearProgressIndicator({ w }, Modifier.fillMaxWidth().height(10.dp), color = C.accent, trackColor = C.soft)
            }
            MainButton(
                p?.let { "নামানো হচ্ছে… ${bn(it)}%" } ?: if (m.installing) "আপডেট বসছে…" else if (apk != null) "ইনস্টল করুন" else "আপডেট করুন",
                { if (apk != null) install() else m.downloadUpdate() }, enabled = p == null && !m.installing, icon = R.drawable.ic_update,
            )
            if (Updater.quiet(ctx)) Text("আপডেট বসলে অ্যাপটা নিজে বন্ধ হয়ে যাবে। তারপর আবার খুলুন।", color = C.muted)
            if (m.updateFailed) Text("আপডেট নামানো গেল না। ইন্টারনেট দেখে আবার চেষ্টা করুন।", color = C.red)
        }
    }
}

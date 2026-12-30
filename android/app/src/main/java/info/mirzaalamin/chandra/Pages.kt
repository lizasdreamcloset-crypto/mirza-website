package info.mirzaalamin.chandra

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import kotlinx.coroutines.delay

private class Tile(val page: Page, val label: String, val icon: Int)

private val tiles = listOf(
    Tile(Page.Union, "ইউনিয়ন পরিচিতি", R.drawable.ic_union),
    Tile(Page.Services, "ইউনিয়ন সেবা", R.drawable.ic_services),
    Tile(Page.Numbers, "জরুরি নম্বর", R.drawable.ic_call),
    Tile(Page.Schools, "স্কুল ও মাদ্রাসা", R.drawable.ic_schools),
    Tile(Page.Health, "স্বাস্থ্যসেবা", R.drawable.ic_health),
    Tile(Page.Markets, "হাট-বাজার", R.drawable.ic_markets),
    Tile(Page.Worship, "মসজিদ ও মন্দির", R.drawable.ic_worship),
    Tile(Page.News, "খবর ও নোটিশ", R.drawable.ic_news),
    Tile(Page.Donors, "রক্তদাতা", R.drawable.ic_donors),
)

@Composable
internal fun Home(m: AppModel) {
    // যে পাতায় এখনো কিছু নেই সেটা দেখানো হয় না; অ্যাডমিন প্যানেল থেকে লিখলে নিজে থেকে আসে
    val shown = tiles.filter { (it.page != Page.News || m.live.notices.isNotEmpty()) && (it.page != Page.Donors || m.live.donors.isNotEmpty()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().background(Green)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(start = 14.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(painterResource(R.drawable.ic_logo), "১২ নং চান্দ্রা", Modifier.width(108.dp).aspectRatio(744f / 670f))
            Countdown(m.live, Modifier.weight(1f))
        }
        Column(Modifier.windowInsetsPadding(sides).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            m.update?.let { UpdateCard(m, it) }
            Surface({ m.page = Page.Voters }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = Color(0xFFE9B949), contentColor = Ink) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(painterResource(R.drawable.ic_search), null, Modifier.size(32.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ভোটার স্লিপ খুঁজুন", fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 29.sp)
                        Text("নাম বা জন্মতারিখ দিয়ে", fontSize = 15.sp, lineHeight = 21.sp)
                    }
                    Icon(painterResource(R.drawable.ic_go), null)
                }
            }
            Title("ইউনিয়নের সব সেবা")
            shown.chunked(3).forEach { row ->
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { t ->
                        Surface({ m.page = t.page }, Modifier.weight(1f).fillMaxHeight().heightIn(min = if (row.size == 1) 84.dp else 112.dp), shape = RoundedCornerShape(14.dp), color = Color.White, border = BorderStroke(1.dp, Rule)) {
                            Column(Modifier.padding(horizontal = 4.dp, vertical = 12.dp), Arrangement.spacedBy(8.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
                                Icon(painterResource(t.icon), null, Modifier.size(32.dp), tint = if (t.page == Page.Donors) Red else Green)
                                Text(t.label, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
            Note("এটি সরকারি অ্যাপ নয়। সংস্করণ ${bn(BuildConfig.VERSION_NAME)}")
        }
    }
}

@Composable
private fun Countdown(l: Live, modifier: Modifier) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(60_000 - System.currentTimeMillis() % 60_000); now = System.currentTimeMillis() } }
    val left = remaining(now, l.voteAt)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (left == null) {
            Text(
                if (now < l.voteAt + l.voteHours * 3_600_000L) "আজ ভোট।\nভোটার স্লিপ সঙ্গে নিন।" else "১২ নং চান্দ্রা ইউনিয়ন\nচাঁদপুর সদর",
                color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 28.sp, textAlign = TextAlign.Center,
            )
            return@Column
        }
        Text("ইউপি নির্বাচনের বাকি", color = Color.White, fontSize = 15.sp, lineHeight = 21.sp)
        val parts = listOf(left.first to "দিন", left.second to "ঘণ্টা", left.third to "মিনিট")
        Row(
            Modifier.clearAndSetSemantics { contentDescription = parts.joinToString(" ") { "${bn(it.first)} ${it.second}" } },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            parts.forEach { (n, t) ->
                Surface(Modifier.weight(1f), shape = RoundedCornerShape(10.dp), color = Color.Transparent, border = BorderStroke(1.dp, Color(0xFF4B7B69))) {
                    Column(Modifier.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(bn("%02d".format(java.util.Locale.ROOT, n)), color = Color(0xFFE9B949), fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 32.sp, maxLines = 1)
                        Text(t, color = Color(0xFFD3E3DA), fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
internal fun InfoPage(m: AppModel) {
    val l = m.live
    val sub = when (m.page) {
        Page.Services -> "সেবার নামে চাপ দিলে বিস্তারিত দেখাবে"
        Page.Numbers, Page.Donors -> "নম্বরে চাপ দিলে ফোনের কল করার পাতা খুলবে"
        else -> "১২ নং চান্দ্রা ইউনিয়ন, চাঁদপুর সদর"
    }
    Column(Modifier.fillMaxSize()) {
        Header(tiles.first { it.page == m.page }.label, sub) { m.back() }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).windowInsetsPadding(sides).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (m.page) {
                Page.Services -> { Info.services.forEach { ServiceCard(it) }; Note(Info.SERVICES_NOTE) }
                Page.Numbers -> {
                    if (l.numbers.isNotEmpty()) { Title("আমাদের এলাকার নম্বর"); l.numbers.forEach { CallCard(it) } }
                    Title("সারা দেশের নম্বর"); Info.numbers.forEach { CallCard(it) }
                }
                Page.Schools -> {
                    Title("উচ্চ বিদ্যালয় ও মাদ্রাসা"); Items(Info.higher + l.schools)
                    Title("সরকারি প্রাথমিক বিদ্যালয়"); Items(Info.primary); Note(Info.SCHOOLS_NOTE)
                }
                Page.Health -> {
                    Title("ডাক্তারের পরামর্শ ও অ্যাম্বুলেন্স"); Info.numbers.filter { it.phone == "16263" || it.phone == "999" }.forEach { CallCard(it) }
                    Title("ইউনিয়ন উপ-স্বাস্থ্য কেন্দ্রের সেবা"); Items(Info.health); Note(Info.HEALTH_NOTE)
                }
                Page.Markets -> {
                    Title("বাজার"); Items(l.markets.ifEmpty { Info.markets })
                    Title("ব্যাংক"); Items(Info.bank); Note(Info.MARKETS_NOTE)
                }
                Page.Worship -> {
                    Info.mosques.forEach { (area, names) -> Title("$area: জামে মসজিদ"); Items(names.map { Item(it) }) }
                    Title("মন্দির"); Items(Info.temples); Note(Info.WORSHIP_NOTE)
                }
                Page.News -> l.notices.forEach { n ->
                    Panel {
                        if (n.date.isNotEmpty()) Text(bn(n.date), color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
                        if (n.title.isNotEmpty()) Text(n.title, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 27.sp)
                        if (n.text.isNotEmpty()) Text(n.text)
                    }
                }
                Page.Donors -> l.donors.forEach { CallCard(it) }
                else -> {}
            }
        }
    }
}

@Composable
private fun Title(t: String) = Text(t, Modifier.padding(top = 4.dp), fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 29.sp)

@Composable
private fun Note(t: String) = Text(t, color = Muted, fontSize = 15.sp, lineHeight = 22.sp)

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) =
    Surface(Modifier.fillMaxWidth(), shape = Shape, color = Color.White, border = BorderStroke(1.dp, Rule)) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(6.dp), content = content)
    }

@Composable
private fun Items(list: List<Item>) =
    Surface(Modifier.fillMaxWidth(), shape = Shape, color = Color.White, border = BorderStroke(1.dp, Rule)) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            list.forEachIndexed { i, it ->
                if (i > 0) HorizontalDivider(color = Rule)
                Column(Modifier.padding(vertical = 11.dp)) {
                    Text(it.name, fontWeight = FontWeight.Bold)
                    if (it.note.isNotEmpty()) Text(it.note, color = Muted, fontSize = 15.sp, lineHeight = 22.sp)
                }
            }
        }
    }

@Composable
private fun ServiceCard(s: Info.Service) {
    val ctx = LocalContext.current
    var open by rememberSaveable(s.title) { mutableStateOf(false) }
    Surface({ open = !open }, Modifier.fillMaxWidth(), shape = Shape, color = Color.White, border = BorderStroke(1.dp, if (open) Green else Rule)) {
        Column(Modifier.animateContentSize().padding(16.dp), Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.title, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 27.sp)
                Text(if (open) "−" else "+", color = Green, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            }
            if (open) {
                s.lines.forEach { Text(it) }
                s.link?.let { (label, url) ->
                    Button({ ctx.open(Intent(Intent.ACTION_VIEW, url.toUri())) }, Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = Shape) { Text(label) }
                }
            }
        }
    }
}

@Composable
private fun CallCard(c: Contact) {
    val ctx = LocalContext.current
    Surface({ ctx.open(Intent(Intent.ACTION_DIAL, "tel:${dial(c.phone)}".toUri())) }, Modifier.fillMaxWidth(), shape = Shape, color = Color.White, border = BorderStroke(1.dp, Rule)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (c.note.isNotEmpty()) Text(c.note, color = Red, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Column(Modifier.weight(1f)) {
                Text(bn(c.phone), color = Green, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp)
                Text(c.name, color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
            }
            Icon(painterResource(R.drawable.ic_call), "কল করুন", Modifier.background(Green, CircleShape).padding(11.dp).size(24.dp), tint = Color.White)
        }
    }
}

private fun Context.open(i: Intent) {
    if (runCatching { startActivity(i) }.isFailure) Toast.makeText(this, "এই ফোনে খোলা গেল না।", Toast.LENGTH_LONG).show()
}

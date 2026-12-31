package info.mirzaalamin.chandra

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

@Composable
fun InfoPage(m: AppModel, page: Page) {
    val l = m.live
    val sub = when (page) {
        Page.Services -> "সেবার নামে চাপ দিলে বিস্তারিত দেখাবে"
        Page.Numbers -> "নম্বরে চাপ দিলে ফোনের কল করার পাতা খুলবে"
        Page.Donors -> "দরকারের সময় যাঁরা রক্ত দিতে রাজি"
        else -> "১২ নং চান্দ্রা ইউনিয়ন, চাঁদপুর সদর"
    }
    val tab = page == Page.Services || page == Page.News
    Screen(tab) {
        val t = tiles.first { it.page == page }
        PageHead(t.label, sub, t.icon, if (tab) null else ({ m.back() }))
        when (page) {
            Page.Union -> {
                val voters = if (m.counts.size == 9) m.counts.values.sum() else Union.VOTERS
                Union.sections(voters).forEach { s -> Title(s.title); Facts(s.rows) }
                Note(Union.SOURCE)
            }
            Page.Services -> { Info.services.forEachIndexed { i, s -> ServiceCard(s, Modifier.appear(i)) }; Note(Info.SERVICES_NOTE) }
            Page.Numbers -> {
                if (l.numbers.isNotEmpty()) { Title("আমাদের এলাকার নম্বর"); l.numbers.forEach { CallCard(it) } }
                Title("সারা দেশের নম্বর"); Info.numbers.forEachIndexed { i, c -> CallCard(c, Modifier.appear(i)) }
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
            Page.News -> {
                LaunchedEffect(l.notices) { if (l.notices.isNotEmpty()) m.noticesSeen() }
                if (l.notices.isEmpty()) Empty(R.drawable.d3_news, "এখন কোনো নোটিশ নেই", "ইউনিয়নের নতুন খবর বা নোটিশ এলে এখানেই দেখতে পাবেন।")
                l.notices.forEachIndexed { i, n ->
                    Glass(Modifier.fillMaxWidth().appear(i)) {
                        Column(Modifier.padding(18.dp), Arrangement.spacedBy(6.dp)) {
                            if (n.date.isNotEmpty()) Text(bn(n.date), Modifier.background(C.soft, CircleShape).padding(horizontal = 12.dp, vertical = 3.dp), C.accent, style = Type.label)
                            if (n.title.isNotEmpty()) Text(n.title, style = Type.card)
                            if (n.text.isNotEmpty()) Text(n.text)
                        }
                    }
                }
            }
            Page.Donors -> {
                if (l.donors.isEmpty()) Empty(R.drawable.d3_donors, "রক্তদাতার তালিকা এখনো ফাঁকা", "রাজি রক্তদাতাদের নাম যোগ হলে গ্রুপ আর ফোন নম্বরসহ এখানে দেখাবে।")
                l.donors.forEachIndexed { i, c -> CallCard(c, Modifier.appear(i)) }
            }
            else -> {}
        }
    }
}

@Composable
private fun Facts(rows: List<Pair<String, String>>) = Glass(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
        rows.forEachIndexed { i, (k, v) ->
            if (i > 0) HorizontalDivider(color = C.line)
            Row(Modifier.padding(vertical = 13.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(k, Modifier.weight(2f), color = C.muted)
                Text(v, Modifier.weight(3f), style = Type.strong)
            }
        }
    }
}

@Composable
private fun ServiceCard(s: Info.Service, modifier: Modifier) {
    val ctx = LocalContext.current
    var open by rememberSaveable(s.title) { mutableStateOf(false) }
    val turn by animateFloatAsState(if (open) 180f else 0f, spring(.6f, 300f), label = "turn")
    Glass(modifier.fillMaxWidth().semantics { stateDescription = if (open) "খোলা" else "বন্ধ" }, { open = !open }) {
        Column(Modifier.animateContentSize(spring(.8f, 400f)).padding(18.dp), Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.title, Modifier.weight(1f), style = Type.card)
                Box(Modifier.size(34.dp).background(C.soft, CircleShape), Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_down), null, Modifier.size(18.dp).rotate(turn), tint = C.accent)
                }
            }
            if (open) {
                s.lines.forEach { Text(it) }
                s.link?.let { (label, url) -> MainButton(label, { ctx.open(Intent(Intent.ACTION_VIEW, url.toUri())) }, icon = R.drawable.ic_link) }
            }
        }
    }
}

@Composable
private fun CallCard(c: Contact, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    Glass(modifier.fillMaxWidth(), { ctx.open(Intent(Intent.ACTION_DIAL, "tel:${dial(c.phone)}".toUri())) }) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            if (c.note.isNotEmpty()) Text(c.note, color = C.red, style = Type.number)
            Column(Modifier.weight(1f)) {
                Text(bn(c.phone), color = C.accent, style = Type.number)
                Text(c.name, color = C.muted, style = Type.small)
            }
            Icon(painterResource(R.drawable.ic_call), "কল করুন", Modifier.background(Brand.green, CircleShape).padding(12.dp).size(24.dp), tint = Color.White)
        }
    }
}

@Composable
fun Settings(m: AppModel) = Screen(tab = true) {
    val ctx = LocalContext.current
    PageHead("সেটিংস", "অ্যাপটা নিজের মতো করে নিন", R.drawable.d3_settings)
    Title("অ্যাপের রং")
    Glass(Modifier.fillMaxWidth().appear(0)) {
        Row(Modifier.padding(6.dp).selectableGroup(), Arrangement.spacedBy(6.dp)) {
            listOf("ফোনের মতো", "লাইট", "ডার্ক").forEachIndexed { i, t ->
                val on = m.theme == i
                Box(
                    Modifier.weight(1f).heightIn(min = 50.dp).clip(RoundedCornerShape(18.dp)).then(if (on) Modifier.background(Brand.green) else Modifier)
                        .selectable(on, role = Role.RadioButton) { m.chooseTheme(i) }.padding(horizontal = 4.dp, vertical = 8.dp),
                    Alignment.Center,
                ) { Text(t, style = Type.strong, color = if (on) Color.White else C.muted, textAlign = TextAlign.Center) }
            }
        }
    }
    Title("আপডেট")
    val u = m.update
    if (u != null) UpdateCard(m, u) else Glass(Modifier.fillMaxWidth().appear(1)) {
        Column(Modifier.padding(18.dp), Arrangement.spacedBy(10.dp)) {
            Row {
                Text("এখনকার সংস্করণ", Modifier.weight(1f), color = C.muted)
                Text(bn(BuildConfig.VERSION_NAME), style = Type.strong)
            }
            SoftButton(if (m.checking) "দেখা হচ্ছে" else "নতুন আপডেট আছে কি না দেখুন", { m.checkUpdate(byHand = true) }, enabled = !m.checking, busy = m.checking)
            m.updateNote?.let { Text(it.text, color = if (it.error) C.red else C.accent) }
        }
    }
    Title("অন্যকে দিন")
    Glass(Modifier.fillMaxWidth().appear(2)) {
        Column(Modifier.padding(18.dp), Arrangement.spacedBy(10.dp)) {
            Text("ইউনিয়নের সবাইকে অ্যাপের লিংক পাঠান।", color = C.muted)
            MainButton("অ্যাপ শেয়ার করুন", {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "১২ নং চান্দ্রা ইউনিয়নের অ্যাপ। ভোটার স্লিপ আর ইউনিয়নের সব সেবা এক জায়গায়: https://www.mirzaalamin.info/app/chandra.apk")
                ctx.open(Intent.createChooser(send, "অ্যাপ শেয়ার করুন"))
            }, icon = R.drawable.ic_share)
        }
    }
    Note("এটি সরকারি অ্যাপ নয়। কোনো তথ্যে গরমিল থাকলে সরকারি তথ্যই সঠিক ধরবেন।")
}

fun Context.open(i: Intent, error: String = "এই ফোনে খোলা গেল না।") {
    if (runCatching { startActivity(i) }.isFailure) Toast.makeText(this, error, Toast.LENGTH_LONG).show()
}

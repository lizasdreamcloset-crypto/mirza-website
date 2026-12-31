package info.mirzaalamin.chandra

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Wards(m: AppModel) = Screen(tab = true) {
    PageHead("ভোটার স্লিপ", "ইউনিয়ন পরিষদ নির্বাচনের ভোটার তালিকা", R.drawable.d3_voter)
    Title("আপনার ওয়ার্ড বেছে নিন")
    (1..9).chunked(3).forEach { row ->
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { n ->
                Glass(Modifier.weight(1f).fillMaxHeight().appear(n), { m.openWard(n) }, RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(vertical = 14.dp, horizontal = 4.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                        Text(bn(n), color = C.accent, style = Type.title.copy(fontSize = Type.title.fontSize * 1.25f, lineHeight = Type.title.lineHeight * 1.2f))
                        Text("নং ওয়ার্ড", style = Type.label)
                        val c = m.counts[n]
                        when {
                            c != null -> Text("${bn(c)} ভোটার", color = C.muted, style = Type.label, textAlign = TextAlign.Center)
                            m.countsLoading -> Box(Modifier.padding(top = 5.dp).size(64.dp, 12.dp).shimmer())
                        }
                    }
                }
            }
        }
    }
    OfflineCard(m)
    Note("এটি সরকারি অ্যাপ নয়। এখানে কোনো তথ্যে গরমিল থাকলে নির্বাচন কমিশনের তালিকাই সঠিক ধরবেন।")
}

/** নেট ছাড়া খোঁজার জন্য তালিকা নামানো */
@Composable
private fun OfflineCard(m: AppModel) = Glass(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(18.dp), Arrangement.spacedBy(10.dp)) {
        val p = m.packProgress
        Text(if (m.offline) "নেট ছাড়াই খোঁজা যাচ্ছে" else "নেট ছাড়া খুঁজতে চান?", style = Type.card)
        Text(
            when {
                m.offlineOld -> "তালিকায় বদল এসেছে। নতুন তালিকাটা আবার নামিয়ে নিন।"
                m.offline -> "নয়টি ওয়ার্ডের তালিকা এই অ্যাপের ভেতরে লক করে রাখা আছে।"
                else -> "একবার নেট থাকতে তালিকা নামিয়ে রাখুন (প্রায় ৪ MB)। তালিকা শুধু অ্যাপের ভেতরেই থাকবে।"
            }, color = C.muted,
        )
        if (p != null) {
            val w by animateFloatAsState(p / 100f, label = "pack")
            LinearProgressIndicator({ w }, Modifier.fillMaxWidth().height(10.dp), color = C.accent, trackColor = C.soft)
        }
        val busy = p != null
        val label = if (p != null) "নামানো হচ্ছে… ${bn(p)}%" else if (m.offline) "তালিকা আবার নামান" else "তালিকা নামান"
        if (m.offline && !m.offlineOld) SoftButton(label, { m.downloadPack() }, enabled = !busy, icon = R.drawable.ic_update)
        else MainButton(label, { m.downloadPack() }, enabled = !busy, icon = R.drawable.ic_update)
        if (m.packFailed) Text("তালিকা নামানো গেল না। ইন্টারনেট দেখে আবার চেষ্টা করুন।", color = C.red)
    }
}

@Composable
fun Search(m: AppModel, ward: Int) {
    val focus = LocalFocusManager.current
    val list = rememberLazyListState()
    val go = { if (!m.searching && m.search()) focus.clearFocus() }
    // নতুন ফল এলে সেখানে নামে; স্লিপ দেখে ফিরলে আগের জায়গাতেই থাকে
    var shown by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(m.results) {
        val h = System.identityHashCode(m.results)
        if (m.results.isNotEmpty() && shown != h) { shown = h; list.animateScrollToItem(2) }
    }
    val pad = WindowInsets.safeDrawing.asPaddingValues()
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)), Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = 640.dp).fillMaxSize(), list,
            contentPadding = PaddingValues(18.dp, pad.calculateTopPadding(), 18.dp, pad.calculateBottomPadding() + 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { PageHead(wardName(ward), "নাম বা জন্মতারিখ, যেকোনো একটি দিন", R.drawable.d3_search) { m.back() } }
            item {
                Glass(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), Arrangement.spacedBy(8.dp)) {
                        Text("ভোটারের নাম", style = Type.strong)
                        OutlinedTextField(
                            m.name, { m.name = it.take(60) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundSmall,
                            placeholder = { Text("বাংলায় লিখুন, যেমন: করিম", color = C.muted) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { go() }),
                        )
                        Text("জন্মতারিখ", Modifier.padding(top = 6.dp), style = Type.strong)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumberBox("দিন", m.day, 2, Modifier.weight(1f)) { m.day = it }
                            NumberBox("মাস", m.month, 2, Modifier.weight(1f)) { m.month = it }
                            NumberBox("সাল", m.year, 4, Modifier.weight(1.4f), last = true, onDone = { go() }) { m.year = it }
                        }
                        MainButton(if (m.searching) "খোঁজা হচ্ছে" else "খুঁজুন", { go() }, Modifier.padding(top = 8.dp), enabled = !m.searching, icon = R.drawable.ic_search, busy = m.searching)
                    }
                }
            }
            if (m.searching) items(4) { Skeleton() }
            m.status?.let { s ->
                item {
                    if (s.error && m.notFound) Empty(R.drawable.d3_search, "মিল পাওয়া যায়নি", s.text)
                    else Text(s.text, color = if (s.error) C.red else C.accent, style = Type.strong)
                }
            }
            itemsIndexed(m.results) { _, v ->
                Glass(Modifier.fillMaxWidth().animateItem(), { focus.clearFocus(); m.selected = v }) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(v.name, style = Type.section)
                            if (v.father.isNotEmpty()) Text("পিতা: ${v.father}", color = C.muted, style = Type.small)
                            if (v.mother.isNotEmpty()) Text("মাতা: ${v.mother}", color = C.muted, style = Type.small)
                        }
                        Column(Modifier.padding(start = 12.dp), horizontalAlignment = Alignment.End) {
                            Text("ক্রমিক নং", color = C.muted, style = Type.label)
                            Text(bn(v.slipNo), color = C.accent, style = Type.number)
                        }
                    }
                }
            }
        }
    }
}

/** ফল আসার আগে তার জায়গায় ঝিলমিল করা ছায়া */
@Composable
private fun Skeleton() = Glass(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
    Row(Modifier.padding(16.dp), Arrangement.spacedBy(24.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(9.dp)) {
            Box(Modifier.fillMaxWidth(.7f).height(20.dp).shimmer())
            Box(Modifier.fillMaxWidth(.9f).height(13.dp).shimmer())
            Box(Modifier.fillMaxWidth(.8f).height(13.dp).shimmer())
        }
        Box(Modifier.size(52.dp, 34.dp).shimmer())
    }
}

@Composable
private fun NumberBox(label: String, value: String, max: Int, modifier: Modifier, last: Boolean = false, onDone: () -> Unit = {}, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        bn(value),
        { raw ->
            val d = digits(raw).take(max)
            val grew = d.length > value.length
            onChange(d)
            if (grew && d.length == max && !last) focus.moveFocus(FocusDirection.Next)
        },
        modifier, singleLine = true, shape = RoundSmall, label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = if (last) ImeAction.Search else ImeAction.Next),
        keyboardActions = KeyboardActions(onSearch = { onDone() }),
    )
}

@Composable
fun SlipView(v: Voter, ward: Int, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val bmp = remember(v, ward) { Slip.draw(ctx, v, ward) }
    val toast = { t: String -> Toast.makeText(ctx, t, Toast.LENGTH_LONG).show() }
    var busy by remember { mutableStateOf(false) }
    val save: () -> Unit = {
        scope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching { Slip.save(ctx, bmp, v, ward) }.isSuccess }
            toast(if (ok) "স্লিপ গ্যালারিতে রাখা হয়েছে" else "স্লিপ রাখা গেল না। শেয়ার করে দেখুন।")
        }
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) save() else toast("অনুমতি না দিলে গ্যালারিতে রাখা যাবে না। শেয়ার করতে পারবেন।")
    }
    Screen(tab = false) {
        PageHead("ভোটার স্লিপ", v.name, null, onBack)
        Glass(Modifier.fillMaxWidth().appear(0), fill = remember { Brush.linearGradient(listOf(Color.White, Color.White)) }) {
            Image(
                bmp.asImageBitmap(),
                "ক্রমিক নং ${bn(v.slipNo)}। " + Slip.fields(v, ward).joinToString("। ") { "${it.first}: ${it.second}" },
                Modifier.padding(6.dp).clip(RoundSmall).fillMaxWidth(), contentScale = ContentScale.FillWidth,
            )
        }
        MainButton("শেয়ার করুন", {
            scope.launch {
                busy = true
                val i = withContext(Dispatchers.IO) { runCatching { Slip.shareIntent(ctx, bmp, v, ward) }.getOrNull() }
                busy = false
                if (i != null) ctx.startActivity(i) else toast("শেয়ার করা গেল না।")
            }
        }, enabled = !busy, icon = R.drawable.ic_share, busy = busy)
        SoftButton("গ্যালারিতে রাখুন", {
            val p = Manifest.permission.WRITE_EXTERNAL_STORAGE
            if (Build.VERSION.SDK_INT >= 29 || ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED) save() else ask.launch(p)
        }, icon = R.drawable.ic_update)
    }
}

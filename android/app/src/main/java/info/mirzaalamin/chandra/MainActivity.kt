package info.mirzaalamin.chandra

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val Green = Color(0xFF0B4A36)
private val Paper = Color(0xFFFBF8F1)
private val Ink = Color(0xFF17211C)
private val Muted = Color(0xFF55625B)
private val Rule = Color(0xFFDCD5C3)
private val Gold = Color(0xFFE2B34B)
private val Red = Color(0xFFB3261E)
private val Anek = FontFamily(Font(R.font.anek_medium, FontWeight.Medium), Font(R.font.anek_bold, FontWeight.Bold))
private val Shape = RoundedCornerShape(12.dp)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(AColor.TRANSPARENT), SystemBarStyle.light(AColor.TRANSPARENT, 0x66000000))
        setContent { App() }
    }
}

@Composable
private fun App(m: AppModel = viewModel()) {
    val base = TextStyle(fontFamily = Anek, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 25.sp)
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Green, onPrimary = Color.White, background = Paper, surface = Paper, onSurface = Ink, onSurfaceVariant = Muted, outline = Color(0xFF8A938C), error = Red),
        typography = Typography(bodyLarge = base, labelLarge = base.copy(fontWeight = FontWeight.Bold)),
    ) {
        LaunchedEffect(Unit) { m.loadCounts() }
        // অ্যাপে ফিরে এলেও নতুন আপডেট দেখা হয়
        LifecycleResumeEffect(Unit) { m.checkUpdate(); onPauseOrDispose {} }
        BackHandler(m.ward != 0 || m.tab != 0) { m.back() }
        CompositionLocalProvider(LocalContentColor provides Ink, LocalTextStyle provides base) {
            Box(Modifier.fillMaxSize().background(Paper)) {
                val v = m.selected
                when {
                    m.ward == 0 -> Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f)) { if (m.tab == 0) Wards(m) else UnionPage(m) }
                        Menu(m)
                    }
                    v == null -> Search(m)
                    else -> SlipView(v, m.ward) { m.back() }
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, sub: String, onBack: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().background(Green)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(start = 20.dp, end = 20.dp, top = if (onBack == null) 24.dp else 4.dp, bottom = 18.dp),
    ) {
        if (onBack != null) TextButton(onBack, Modifier.offset(x = (-12).dp)) { Text("← পেছনে", color = Gold) }
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = if (onBack == null) 34.sp else 26.sp, lineHeight = if (onBack == null) 44.sp else 34.sp)
        Text(sub, color = Color(0xFFD3E3DA))
    }
}

private val horizontal @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
private val sides @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)

@Composable
private fun Menu(m: AppModel) {
    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
        listOf("ভোটার তালিকা" to R.drawable.ic_voters, "আমাদের ইউনিয়ন" to R.drawable.ic_union).forEachIndexed { i, (label, icon) ->
            NavigationBarItem(
                m.tab == i, { m.tab = i },
                icon = { Icon(painterResource(icon), null) },
                label = { Text(label, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Green, selectedTextColor = Green, indicatorColor = Color(0xFFDCEAE2),
                    unselectedIconColor = Muted, unselectedTextColor = Muted,
                ),
            )
        }
    }
}

@Composable
private fun UnionPage(m: AppModel) {
    val voters = if (m.counts.size == 9) m.counts.values.sum() else Union.VOTERS
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("আমাদের ইউনিয়ন", "১২ নং চান্দ্রা ইউনিয়ন, চাঁদপুর সদর")
        Column(Modifier.windowInsetsPadding(horizontal).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Union.sections(voters).forEach { s ->
                Text(s.title, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 30.sp)
                Surface(Modifier.fillMaxWidth(), shape = Shape, color = Color.White, border = BorderStroke(1.dp, Rule)) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        s.rows.forEachIndexed { i, (k, v) ->
                            if (i > 0) HorizontalDivider(color = Rule)
                            Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(k, Modifier.weight(2f), color = Muted)
                                Text(v, Modifier.weight(3f), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Text(Union.SOURCE, color = Muted, fontSize = 15.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun Wards(m: AppModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("১২ নং চান্দ্রা", "ইউনিয়ন পরিষদ নির্বাচনের ভোটার তালিকা")
        Column(Modifier.windowInsetsPadding(horizontal).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            m.update?.let { UpdateCard(m, it) }
            Text("আপনার ওয়ার্ড বেছে নিন", fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 30.sp)
            (1..9).chunked(3).forEach { row ->
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { n ->
                        Surface({ m.openWard(n) }, Modifier.weight(1f).fillMaxHeight(), shape = Shape, color = Color.White, border = BorderStroke(1.dp, Rule)) {
                            Column(Modifier.padding(vertical = 12.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(bn(n), color = Green, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp)
                                Text("নং ওয়ার্ড", fontSize = 15.sp, lineHeight = 21.sp)
                                Text(m.counts[n]?.let { "${bn(it)} ভোটার" } ?: "", color = Muted, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("এটি সরকারি অ্যাপ নয়। এখানে কোনো তথ্যে গরমিল থাকলে নির্বাচন কমিশনের তালিকাই সঠিক ধরবেন।", color = Muted, fontSize = 15.sp, lineHeight = 22.sp)
            Text("সংস্করণ ${bn(BuildConfig.VERSION_NAME)}", color = Muted, fontSize = 15.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun UpdateCard(m: AppModel, u: Update) {
    val ctx = LocalContext.current
    val install = { f: File ->
        if (runCatching { ctx.startActivity(Updater.installIntent(ctx, f)) }.isFailure)
            Toast.makeText(ctx, "ইনস্টল চালু করা গেল না।", Toast.LENGTH_LONG).show()
    }
    var asked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(m.apk) { m.apk?.let { if (!asked) { asked = true; install(it) } } }
    Surface(Modifier.fillMaxWidth(), shape = Shape, color = Color(0xFFFFF4D6), border = BorderStroke(1.dp, Gold)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("নতুন আপডেট এসেছে (${bn(u.name)})", fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 27.sp)
            if (u.notes.isNotBlank()) Text(u.notes)
            val apk = m.apk
            Button(
                { if (apk != null) install(apk) else m.downloadUpdate() },
                Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = m.progress == null, shape = Shape,
            ) {
                Text(m.progress?.let { "নামানো হচ্ছে… ${bn(it)}%" } ?: if (apk != null) "ইনস্টল করুন" else "আপডেট করুন")
            }
            if (m.updateFailed) Text("আপডেট নামানো গেল না। ইন্টারনেট দেখে আবার চেষ্টা করুন।", color = Red)
        }
    }
}

@Composable
private fun Search(m: AppModel) {
    val focus = LocalFocusManager.current
    val list = rememberLazyListState()
    val go = { if (!m.searching && m.search()) focus.clearFocus() }
    LaunchedEffect(m.results) { if (m.results.isNotEmpty()) list.animateScrollToItem(1) }
    Column(Modifier.fillMaxSize()) {
        Header(wardName(m.ward), "নাম বা জন্মতারিখ, যেকোনো একটি দিন") { m.back() }
        LazyColumn(
            Modifier.fillMaxSize().windowInsetsPadding(sides), list,
            contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ভোটারের নাম", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        m.name, { m.name = it.take(60) }, Modifier.fillMaxWidth(), singleLine = true, shape = Shape,
                        placeholder = { Text("বাংলায় লিখুন, যেমন: করিম", color = Muted) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { go() }),
                    )
                    Text("জন্মতারিখ", Modifier.padding(top = 6.dp), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberBox("দিন", m.day, 2, Modifier.weight(1f)) { m.day = it }
                        NumberBox("মাস", m.month, 2, Modifier.weight(1f)) { m.month = it }
                        NumberBox("সাল", m.year, 4, Modifier.weight(1.4f), last = true, onDone = { go() }) { m.year = it }
                    }
                    Button({ go() }, Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 54.dp), enabled = !m.searching, shape = Shape) {
                        Text(if (m.searching) "খোঁজা হচ্ছে…" else "খুঁজুন", fontSize = 19.sp)
                    }
                }
            }
            m.status?.let { item { Text(it.text, color = if (it.error) Red else Green) } }
            itemsIndexed(m.results) { _, v ->
                Surface({ focus.clearFocus(); m.selected = v }, Modifier.fillMaxWidth(), shape = Shape, color = Color.White, border = BorderStroke(1.dp, Rule)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(v.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp)
                            if (v.father.isNotEmpty()) Text("পিতা: ${v.father}", color = Muted, fontSize = 15.sp, lineHeight = 22.sp)
                            if (v.mother.isNotEmpty()) Text("মাতা: ${v.mother}", color = Muted, fontSize = 15.sp, lineHeight = 22.sp)
                        }
                        Column(Modifier.padding(start = 12.dp), horizontalAlignment = Alignment.End) {
                            Text("ক্রমিক নং", color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
                            Text(bn(v.slipNo), color = Green, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp)
                        }
                    }
                }
            }
        }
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
        modifier, singleLine = true, shape = Shape, label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = if (last) ImeAction.Search else ImeAction.Next),
        keyboardActions = KeyboardActions(onSearch = { onDone() }),
    )
}

@Composable
private fun SlipView(v: Voter, ward: Int, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val bmp = remember(v, ward) { Slip.draw(ctx, v, ward) }
    val toast = { t: String -> Toast.makeText(ctx, t, Toast.LENGTH_LONG).show() }
    val save: () -> Unit = {
        scope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching { Slip.save(ctx, bmp, v, ward) }.isSuccess }
            toast(if (ok) "স্লিপ গ্যালারিতে রাখা হয়েছে" else "স্লিপ রাখা গেল না। শেয়ার করে দেখুন।")
        }
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) save() else toast("অনুমতি না দিলে গ্যালারিতে রাখা যাবে না। শেয়ার করতে পারবেন।")
    }
    Column(Modifier.fillMaxSize()) {
        Header("ভোটার স্লিপ", v.name, onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).windowInsetsPadding(sides).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(
                bmp.asImageBitmap(),
                "ক্রমিক নং ${bn(v.slipNo)}। " + Slip.fields(v, ward).joinToString("। ") { "${it.first}: ${it.second}" },
                Modifier.fillMaxWidth().border(1.dp, Rule), contentScale = ContentScale.FillWidth,
            )
            Button({
                scope.launch {
                    val i = withContext(Dispatchers.IO) { runCatching { Slip.shareIntent(ctx, bmp, v, ward) }.getOrNull() }
                    if (i != null) ctx.startActivity(i) else toast("শেয়ার করা গেল না।")
                }
            }, Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = Shape) { Text("শেয়ার করুন", fontSize = 19.sp) }
            OutlinedButton({
                val p = Manifest.permission.WRITE_EXTERNAL_STORAGE
                if (Build.VERSION.SDK_INT >= 29 || ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED) save() else ask.launch(p)
            }, Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = Shape, border = BorderStroke(1.5.dp, Green), colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)) { Text("গ্যালারিতে রাখুন", fontSize = 19.sp) }
        }
    }
}

package info.mirzaalamin.chandra

import android.graphics.Color as AColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App() }
    }
}

private class Tab(val page: Page, val label: String, val icon: Int)

private val tabs = listOf(
    Tab(Page.Home, "হোম", R.drawable.ic_home),
    Tab(Page.Voters, "ভোটার", R.drawable.ic_vote),
    Tab(Page.Services, "সেবা", R.drawable.ic_services),
    Tab(Page.News, "নোটিশ", R.drawable.ic_bell),
    Tab(Page.Settings, "সেটিংস", R.drawable.ic_settings),
)

/** কোন পাতা খোলা। অ্যানিমেশনের সময় আগের পাতা নিজের তথ্য ধরে রাখে। */
private data class Route(val page: Page, val ward: Int, val voter: Voter?) {
    val tab = if (ward == 0) tabs.indexOfFirst { it.page == page } else -1
    val depth = when { voter != null -> 2; tab < 0 -> 1; else -> 0 }
    val key = if (voter != null) "slip" else if (ward != 0) "ward$ward" else page.name
}

@Composable
private fun App(m: AppModel = viewModel()) {
    val dark = isDark(m.theme)
    val activity = LocalActivity.current as? ComponentActivity
    LaunchedEffect(dark) {
        val clear = if (dark) SystemBarStyle.dark(AColor.TRANSPARENT) else SystemBarStyle.light(AColor.TRANSPARENT, 0x66000000)
        activity?.enableEdgeToEdge(clear, clear)
    }
    ChandraTheme(dark) {
        // অ্যাপে ফিরে এলেও নতুন আপডেট আর খবর দেখা হয়
        LifecycleResumeEffect(Unit) { m.checkUpdate(); m.loadLive(); m.loadCounts(); onPauseOrDispose {} }
        BackHandler(m.ward != 0 || m.page != Page.Home) { m.back() }
        val route = Route(m.page, m.ward, m.selected)
        val haze = rememberHazeState()
        val saved = rememberSaveableStateHolder()
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().hazeSource(haze).glow()) {
                AnimatedContent(route, transitionSpec = { move(initialState, targetState) }, contentKey = { it.key }, label = "page") { r ->
                    saved.SaveableStateProvider(r.key) {
                        when {
                            r.voter != null -> SlipView(r.voter, r.ward) { m.back() }
                            r.ward != 0 -> Search(m, r.ward)
                            r.page == Page.Home -> Home(m)
                            r.page == Page.Voters -> Wards(m)
                            r.page == Page.Settings -> Settings(m)
                            r.page == Page.Frame -> FramePage(m)
                            else -> InfoPage(m, r.page)
                        }
                    }
                }
                // উপরে ঘড়ি-ব্যাটারির নিচে লেখা যেন মিশে না যায়
                Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Brush.verticalGradient(listOf(C.bg, C.bg.copy(alpha = .8f)))))
            }
            AnimatedVisibility(
                route.tab >= 0, Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(spring(.75f, 380f)) { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut(),
            ) { SmallText { Menu(m, haze) } }
        }
    }
}

private fun move(a: Route, b: Route): ContentTransform {
    val ease = tween<Float>(260)
    if (a.depth == b.depth) {
        // মেনুর এক পাতা থেকে আরেক পাতা
        val d = if (b.tab >= a.tab) 1 else -1
        return (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { d * it / 7 } + fadeIn(ease)) togetherWith (slideOutHorizontally(tween(320)) { -d * it / 7 } + fadeOut(tween(140)))
    }
    // ভেতরে ঢোকা বা ফিরে আসা
    val deeper = b.depth > a.depth
    return (scaleIn(tween(320, easing = FastOutSlowInEasing), if (deeper) .93f else 1.05f) + fadeIn(ease)) togetherWith (scaleOut(tween(280), if (deeper) 1.05f else .93f) + fadeOut(tween(160)))
}

@Composable
private fun Menu(m: AppModel, haze: HazeState) {
    val shape = RoundedCornerShape(30.dp)
    val c = C
    val at = tabs.indexOfFirst { it.page == m.page }.coerceAtLeast(0)
    BoxWithConstraints(
        Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)).padding(horizontal = 14.dp, vertical = 10.dp)
            .widthIn(max = 560.dp).fillMaxWidth()
            .dropShadow(shape, Shadow(26.dp, Color(if (c.dark) 0x66000000 else 0x330B4A36), offset = DpOffset(0.dp, 10.dp)))
            .clip(shape)
            .hazeEffect(haze, HazeStyle(c.bg, HazeTint(c.bar.copy(alpha = if (c.dark) .62f else .68f)), 24.dp, 0.03f, HazeTint(c.bar.copy(alpha = .95f))))
            .border(1.dp, c.edge, shape).padding(6.dp),
    ) {
        val w = maxWidth / tabs.size
        val x by animateDpAsState(w * at, spring(.68f, 340f), label = "pill")
        Box(Modifier.offset { IntOffset(x.roundToPx(), 0) }.size(w, 62.dp).padding(horizontal = 3.dp).background(Brand.green, RoundedCornerShape(24.dp)))
        Row(Modifier.selectableGroup()) {
            tabs.forEachIndexed { i, t ->
                val on = i == at
                val lift by animateFloatAsState(if (on) 1f else 0f, spring(.5f, 420f), label = "lift")
                val tilt = remember { Animatable(0f) }
                var first by remember { mutableStateOf(true) }
                LaunchedEffect(on) {
                    if (on && !first) tilt.animateTo(0f, keyframes { durationMillis = 480; -16f at 110; 13f at 250; -6f at 370 })
                    first = false
                }
                val ink by animateColorAsState(if (on) Color.White else c.muted, label = "ink")
                Column(
                    Modifier.width(w).height(62.dp).clip(RoundedCornerShape(24.dp)).selectable(on, remember { MutableInteractionSource() }, null, role = Role.Tab) { m.page = t.page },
                    Arrangement.Center, Alignment.CenterHorizontally,
                ) {
                    Box {
                        Icon(painterResource(t.icon), null, Modifier.size(24.dp).graphicsLayer { val s = 1 + lift * .12f; scaleX = s; scaleY = s; rotationZ = tilt.value }, tint = ink)
                        if (t.page == Page.News && m.unread) Box(Modifier.align(Alignment.TopEnd).size(9.dp).background(Color(0xFFE23B34), RoundedCornerShape(5.dp)))
                    }
                    Text(t.label, color = ink, style = Type.label.copy(fontSize = 13.sp, lineHeight = 18.sp), maxLines = 1)
                }
            }
        }
    }
}

package info.mirzaalamin.chandra

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

val Round = RoundedCornerShape(24.dp)
val RoundSmall = RoundedCornerShape(16.dp)
internal val sides @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)

/** নরম রঙের আভা, এর উপর কার্ডগুলো কাচের মতো দেখায় */
@Composable
fun Modifier.glow(): Modifier {
    val c = C
    return background(c.bg).drawBehind {
        drawCircle(Brush.radialGradient(listOf(c.glowA, Color.Transparent), Offset(size.width * .05f, size.height * .08f), size.width * .95f), size.width * .95f, Offset(size.width * .05f, size.height * .08f))
        drawCircle(Brush.radialGradient(listOf(c.glowB, Color.Transparent), Offset(size.width, size.height * .42f), size.width * .8f), size.width * .8f, Offset(size.width, size.height * .42f))
        drawCircle(Brush.radialGradient(listOf(c.glowA, Color.Transparent), Offset(size.width * .2f, size.height), size.width * .85f), size.width * .85f, Offset(size.width * .2f, size.height))
    }
}

/** চাপ দিলে একটু দেবে যায়, ছাড়লে স্প্রিংয়ের মতো ফেরে */
fun Modifier.press(source: MutableInteractionSource): Modifier = composed {
    val down by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (down) .96f else 1f, spring(.45f, 500f), label = "press")
    graphicsLayer { scaleX = s; scaleY = s }
}

/** কার্ডগুলো একটার পর একটা ভেসে ওঠে, শুধু প্রথমবার */
fun Modifier.appear(index: Int): Modifier = composed {
    var done by rememberSaveable { mutableStateOf(false) }
    val a = remember { Animatable(if (done) 1f else 0f) }
    LaunchedEffect(Unit) { if (!done) { a.animateTo(1f, tween(420, index * 45, FastOutSlowInEasing)); done = true } }
    graphicsLayer { alpha = a.value; translationY = (1 - a.value) * 28.dp.toPx() }
}

fun Modifier.shimmer(shape: Shape = RoundSmall): Modifier = composed {
    val x by rememberInfiniteTransition(label = "shimmer").animateFloat(-1f, 2f, infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "x")
    val base = C.line
    val shine = if (C.dark) Color(0x33FFFFFF) else Color(0xB3FFFFFF)
    clip(shape).drawBehind {
        drawRect(base)
        drawRect(Brush.linearGradient(listOf(Color.Transparent, shine, Color.Transparent), Offset(size.width * x, 0f), Offset(size.width * (x + .6f), size.height)))
    }
}

/** গ্লাস কার্ড */
@Composable
fun Glass(
    modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, shape: Shape = Round, fill: Brush = C.glass, edge: Brush = C.edge,
    description: String? = null, role: Role? = Role.Button, content: @Composable BoxScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val c = C
    var m = modifier
    if (onClick != null) m = m.press(source)
    if (!c.dark) m = m.dropShadow(shape, Shadow(18.dp, c.shadow, offset = DpOffset(0.dp, 7.dp)))
    m = m.clip(shape).background(fill).border(1.dp, edge, shape)
    if (onClick != null) m = m.clickable(source, ripple(), role = role, onClick = onClick)
    if (description != null) m = m.semantics { contentDescription = description }
    Box(m, propagateMinConstraints = true, content = content)
}

@Composable
fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: Int? = null, busy: Boolean = false) =
    Pill(text, onClick, modifier, Brand.green, Brand.onGreen, enabled, icon, busy)

@Composable
fun SoftButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: Int? = null, busy: Boolean = false) {
    val s = C.soft
    Pill(text, onClick, modifier, remember(s) { Brush.linearGradient(listOf(s, s)) }, C.accent, enabled, icon, busy)
}

@Composable
private fun Pill(text: String, onClick: () -> Unit, modifier: Modifier, fill: Brush, ink: Color, enabled: Boolean, icon: Int?, busy: Boolean) {
    val source = remember { MutableInteractionSource() }
    Row(
        modifier.fillMaxWidth().press(source).heightIn(min = 56.dp).clip(RoundedCornerShape(20.dp)).background(fill)
            .clickable(source, ripple(color = ink), enabled, role = Role.Button, onClick = onClick).padding(horizontal = 18.dp, vertical = 12.dp),
        Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
    ) {
        if (icon != null && !busy) Icon(painterResource(icon), null, Modifier.size(22.dp), tint = ink)
        Text(text, style = Type.card, color = ink, textAlign = TextAlign.Center)
        if (busy) Dots(ink)
    }
}

/** লোড হওয়ার তিনটি নাচা বিন্দু */
@Composable
fun Dots(color: Color) {
    val t = rememberInfiniteTransition(label = "dots")
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(3) { i ->
            val y by t.animateFloat(0f, 1f, infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse, StartOffset(i * 140)), label = "dot")
            Box(Modifier.graphicsLayer { translationY = -y * 7.dp.toPx(); alpha = .5f + y / 2 }.size(7.dp).background(color, CircleShape))
        }
    }
}

@Composable
fun Icon3d(id: Int, size: Dp, modifier: Modifier = Modifier) = Image(painterResource(id), null, modifier.size(size))

@Composable
fun Title(t: String, modifier: Modifier = Modifier) = Text(t, modifier.padding(top = 6.dp).semantics { heading() }, style = Type.section)

@Composable
fun Note(t: String) = Text(t, color = C.muted, style = Type.small)

@Composable
fun RoundButton(icon: Int, label: String, onClick: () -> Unit, badge: Boolean = false) =
    Glass(Modifier.size(48.dp), onClick, CircleShape, description = label) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(24.dp), tint = C.accent)
            if (badge) Box(Modifier.align(Alignment.TopEnd).padding(11.dp).size(9.dp).background(Color(0xFFE23B34), CircleShape))
        }
    }

/** পাতার উপরের অংশ: পেছনে যাওয়ার বাটন, নাম আর 3D আইকন */
@Composable
fun PageHead(title: String, sub: String, icon: Int?, onBack: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (onBack != null) RoundButton(R.drawable.ic_back, "পেছনে", onBack)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, Modifier.semantics { heading() }, style = Type.title)
                Text(sub, color = C.muted, style = Type.small)
            }
            if (icon != null) Icon3d(icon, 76.dp, Modifier.padding(start = 8.dp))
        }
    }
}

/** সব পাতার কাঠামো। বড় পর্দায় লেখা মাঝখানে থাকে। */
@Composable
fun Screen(tab: Boolean, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 640.dp).fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 18.dp, end = 18.dp, bottom = if (tab) BAR_SPACE else 24.dp),
            Arrangement.spacedBy(12.dp), content = content,
        )
    }
}

/** ফোনে লেখা খুব বড় করা থাকলেও ছোট ঘরের লেখা যেন কেটে না যায় */
@Composable
fun SmallText(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, d.fontScale.coerceAtMost(1.1f)), content = content)
}

/** নিচের মেনুর জন্য রাখা জায়গা */
val BAR_SPACE = 108.dp

@Composable
fun Empty(icon: Int, title: String, text: String) {
    val y by rememberInfiniteTransition(label = "float").animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y")
    Glass(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 32.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
            Icon3d(icon, 112.dp, Modifier.graphicsLayer { translationY = -y * 9.dp.toPx() })
            Spacer(Modifier.height(4.dp))
            Text(title, style = Type.section, textAlign = TextAlign.Center)
            Text(text, color = C.muted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun Items(list: List<Item>) = Glass(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
        list.forEachIndexed { i, it ->
            if (i > 0) HorizontalDivider(color = C.line)
            Row(Modifier.padding(vertical = 12.dp), Arrangement.spacedBy(12.dp)) {
                Box(Modifier.padding(top = 9.dp).size(8.dp).background(Brand.gold, CircleShape))
                Column {
                    Text(it.name, style = Type.strong)
                    if (it.note.isNotEmpty()) Text(it.note, color = C.muted, style = Type.small)
                }
            }
        }
    }
}

package info.mirzaalamin.chandra

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** ফ্রেমে একটি লেখা: x মাঝখান, y লেখার মাঝের উচ্চতা, max সবচেয়ে বেশি চওড়া */
class FrameText(val x: Float, val y: Float, val size: Float, val max: Float, val color: Long)

/** box: ছবির ঘর (১০৮০×১০৮০-এর মাপে), turn: ঘরটা কত ডিগ্রি কাত। মাপগুলো ওয়েবসাইটের vote-frames.js-এর। */
class Frame(
    val id: String, val name: String, val art: Int, val thumb: Int, val box: RectF, val turn: Float,
    val top: Long, val bottom: Long, val nameText: FrameText, val areaText: FrameText,
)

private fun box(x: Int, y: Int, w: Int, h: Int) = RectF(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat())

val frames = listOf(
    Frame("gold", "সোনালি", R.drawable.vf_gold, R.drawable.vt_gold, box(156, 40, 768, 768), 0f, 0xFF5B5040, 0xFF2B251C, FrameText(540f, 908f, 64f, 640f, 0xFFFFFFFF), FrameText(540f, 978f, 37f, 540f, 0xFFF0DCAB)),
    Frame("flag", "লাল-সবুজ", R.drawable.vf_flag, R.drawable.vt_flag, box(0, 0, 1080, 780), 0f, 0xFFCFE0D6, 0xFF6F9484, FrameText(540f, 938f, 56f, 650f, 0xFFFFFFFF), FrameText(540f, 1000f, 36f, 500f, 0xFFC9ECDD)),
    Frame("ink", "কালির আঙুল", R.drawable.vf_ink, R.drawable.vt_ink, box(214, 26, 732, 732), 0f, 0xFFB9A4EE, 0xFF7C5FC9, FrameText(620f, 938f, 54f, 500f, 0xFFFFFFFF), FrameText(600f, 1000f, 35f, 400f, 0xFFD9CCFF)),
    Frame("seal", "ব্যালটের সিল", R.drawable.vf_seal, R.drawable.vt_seal, box(214, 108, 652, 602), -2.578f, 0xFFC8D3CD, 0xFF8FA39A, FrameText(540f, 938f, 56f, 620f, 0xFFC8102E), FrameText(540f, 1000f, 36f, 470f, 0xFF3B352A)),
    Frame("rosette", "ভোটার ব্যাজ", R.drawable.vf_rosette, R.drawable.vt_rosette, box(218, 108, 644, 644), 0f, 0xFF9CC4B4, 0xFF4F8A74, FrameText(540f, 912f, 62f, 650f, 0xFF00513A), FrameText(540f, 982f, 37f, 520f, 0xFF8C0F1B)),
    Frame("box", "ব্যালট বাক্স", R.drawable.vf_box, R.drawable.vt_box, box(260, 74, 560, 600), 0f, 0xFFC5D6E6, 0xFF7F9DB9, FrameText(540f, 915f, 58f, 660f, 0xFFD43D14), FrameText(540f, 982f, 37f, 520f, 0xFF0A3D73)),
)

/** সম্পাদনার অবস্থা। AppModel-এ থাকে, তাই পর্দা ঘুরলে বা পাতা বদলালেও হারায় না। ছবি ফোনের বাইরে যায় না। */
class FrameEdit {
    var id by mutableStateOf("gold")
    var photo by mutableStateOf<Bitmap?>(null)
    var zoom by mutableFloatStateOf(1f)
    /** ছবি কত সরেছে, ঘরের মাপের অনুপাতে */
    var x by mutableFloatStateOf(0f)
    var y by mutableFloatStateOf(0f)
    var name by mutableStateOf("")
    var ward by mutableIntStateOf(0)

    fun reset() { zoom = 1f; x = 0f; y = 0f }

    fun move(f: Frame, dx: Float, dy: Float, z: Float) {
        val p = photo ?: return
        zoom = (zoom * z).coerceIn(ZOOM.start, ZOOM.endInclusive)
        val mx = limit(p.width * scale(f, p), f.box.width())
        val my = limit(p.height * scale(f, p), f.box.height())
        x = (x + dx / f.box.width()).coerceIn(-mx, mx)
        y = (y + dy / f.box.height()).coerceIn(-my, my)
    }

    fun scale(f: Frame, p: Bitmap) = max(f.box.width() / p.width, f.box.height() / p.height) * zoom

    /** লম্বা ছবির উপরের দিকটা বেশি দেখায়, যাতে মাথা কেটে না যায় */
    fun lift(f: Frame, p: Bitmap) = max(0f, p.height * max(f.box.width() / p.width, f.box.height() / p.height) - f.box.height()) * .35f

    /** ছবি যেন ঘর থেকে পুরোপুরি বেরিয়ে না যায় */
    private fun limit(size: Float, room: Float) = abs(size - room) / 2 / room + .35f

    companion object { val ZOOM = .5f..4f }
}

object FrameArt {
    const val S = 1080
    const val NOTE = "আমার ভোট, আমার অধিকার"

    fun area(ward: Int) = (if (ward > 0) "${wardName(ward)}, " else "") + "১২ নং চান্দ্রা ইউনিয়ন"

    fun draw(ctx: Context, g: Canvas, f: Frame, art: Bitmap, e: FrameEdit) {
        val b = f.box
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        g.save()
        g.rotate(f.turn, 540f, 396f)
        g.clipRect(b)
        val photo = e.photo
        if (photo == null) {
            p.shader = LinearGradient(0f, b.top, 0f, b.bottom, f.top.toInt(), f.bottom.toInt(), Shader.TileMode.CLAMP)
            g.drawRect(b, p)
            p.shader = null
            p.color = 0x6BFFFFFF
            val u = min(b.width(), b.height())
            val cy = b.top + b.height() * .36f
            g.drawOval(b.centerX() - u * .155f, cy - u * .19f, b.centerX() + u * .155f, cy + u * .19f, p)
            g.drawOval(b.centerX() - u * .35f, cy + u * .24f, b.centerX() + u * .35f, cy + u * .86f, p)
        } else {
            g.drawColor(f.bottom.toInt())
            val k = e.scale(f, photo)
            g.drawBitmap(photo, Matrix().apply {
                setScale(k, k)
                postTranslate(b.centerX() - photo.width * k / 2 + e.x * b.width(), b.centerY() - photo.height * k / 2 + e.y * b.height() + e.lift(f, photo))
            }, p)
        }
        g.restore()
        g.drawBitmap(art, null, RectF(0f, 0f, S.toFloat(), S.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
        text(ctx, g, e.name.trim().ifEmpty { NOTE }, f.nameText, true)
        text(ctx, g, area(e.ward), f.areaText, false)
    }

    private fun text(ctx: Context, g: Canvas, t: String, at: FrameText, strong: Boolean) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = ResourcesCompat.getFont(ctx, if (strong) R.font.anek_bold else R.font.anek_medium)
            textSize = at.size
            textAlign = Paint.Align.CENTER
            color = at.color.toInt()
        }
        while (p.textSize > 14 && p.measureText(t) > at.max) p.textSize -= 1
        g.drawText(t, at.x, at.y + p.textSize * .33f, p)
    }

    fun art(ctx: Context, f: Frame): Bitmap = BitmapFactory.decodeResource(ctx.resources, f.art)

    fun make(ctx: Context, f: Frame, e: FrameEdit): Bitmap =
        Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888).also { draw(ctx, Canvas(it), f, art(ctx, f), e) }

    /** ফোনের ছবি পড়ে সর্বোচ্চ ১৬০০ পিক্সেলে, সোজা করে */
    fun read(ctx: Context, uri: Uri): Bitmap {
        val r = ctx.contentResolver
        if (Build.VERSION.SDK_INT >= 28) return ImageDecoder.decodeBitmap(ImageDecoder.createSource(r, uri)) { d, info, _ ->
            d.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val k = min(1f, MAX / max(info.size.width, info.size.height))
            d.setTargetSize(max(1, (info.size.width * k).roundToInt()), max(1, (info.size.height * k).roundToInt()))
        }
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        r.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
        o.inJustDecodeBounds = false
        o.inSampleSize = 1
        while (max(o.outWidth, o.outHeight) / (o.inSampleSize * 2) >= MAX) o.inSampleSize *= 2
        val raw = r.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) } ?: throw IOException("photo")
        val turn = when (r.openInputStream(uri)?.use { runCatching { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }.getOrDefault(1) }) { 3 -> 180f; 6 -> 90f; 8 -> 270f; else -> 0f }
        return if (turn == 0f) raw else Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, Matrix().apply { postRotate(turn) }, true)
    }

    private const val MAX = 1600f
}

/** হোম আর ভোটার পাতায় ফ্রেমের কার্ড */
@Composable
fun FrameCard(m: AppModel, modifier: Modifier = Modifier) {
    val list = m.live.frames
    if (list.isEmpty()) return
    Glass(modifier.fillMaxWidth(), { m.page = Page.Frame }) {
        Row(Modifier.padding(14.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            Image(painterResource((list.find { it.id == "flag" } ?: list[0]).thumb), null, Modifier.size(72.dp).clip(RoundSmall))
            Column(Modifier.weight(1f)) {
                Text("\"আমি ভোট দিয়েছি\" ফ্রেম", style = Type.card)
                Text("নিজের ছবি বসিয়ে শেয়ার করুন", style = Type.small, color = C.muted)
            }
            Icon(painterResource(R.drawable.ic_go), null, tint = C.accent)
        }
    }
}

@Composable
fun FramePage(m: AppModel) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val e = m.frame
    val list = m.live.frames.ifEmpty { frames }
    val f = list.find { it.id == e.id } ?: list[0]
    val art = remember(f) { FrameArt.art(ctx, f) }
    val toast = { t: String -> Toast.makeText(ctx, t, Toast.LENGTH_LONG).show() }
    var busy by remember { mutableStateOf(false) }
    val file = "ami-vote-diyechi-${f.id}.jpg"

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            val p = withContext(Dispatchers.IO) { runCatching { FrameArt.read(ctx, uri) }.getOrNull() }
            busy = false
            if (p == null) toast("ছবিটা খোলা গেল না। অন্য ছবি দিয়ে দেখুন।") else { e.photo = p; e.reset() }
        }
    }
    val choose: () -> Unit = {
        // কিছু ফোনে ছবি বাছার কোনো অ্যাপ থাকে না
        try { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        catch (_: ActivityNotFoundException) { toast("এই ফোনে ছবি বাছার অ্যাপ পাওয়া গেল না।") }
    }
    val save: () -> Unit = {
        scope.launch {
            busy = true
            val ok = withContext(Dispatchers.IO) { runCatching { Slip.saveImage(ctx, FrameArt.make(ctx, f, e), file) }.isSuccess }
            busy = false
            toast(if (ok) "ছবি গ্যালারিতে রাখা হয়েছে" else "ছবি রাখা গেল না। শেয়ার করে দেখুন।")
        }
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) save() else toast("অনুমতি না দিলে গ্যালারিতে রাখা যাবে না। শেয়ার করতে পারবেন।")
    }

    Screen(tab = false) {
        PageHead("আমি ভোট দিয়েছি", "ছবি বসিয়ে ফ্রেম বানান। ছবি আপনার ফোনেই থাকে।", null) { m.back() }
        // ছবি থাকলে আঙুলে টেনে সরানো আর দুই আঙুলে ছোট-বড় করা যায়
        val drag = if (e.photo == null) Modifier else Modifier.pointerInput(f) {
            detectTransformGestures { _, pan, z, _ -> val k = FrameArt.S.toFloat() / size.width; e.move(f, pan.x * k, pan.y * k, z) }
        }
        Glass(Modifier.fillMaxWidth().appear(0)) {
            androidx.compose.foundation.Canvas(
                Modifier.padding(6.dp).fillMaxWidth().aspectRatio(1f).clip(RoundSmall).then(drag).semantics { contentDescription = "${f.name} ফ্রেমে আপনার ছবি" },
            ) {
                val k = size.width / FrameArt.S
                drawIntoCanvas { c ->
                    c.save()
                    c.scale(k, k)
                    FrameArt.draw(ctx, c.nativeCanvas, f, art, e)
                    c.restore()
                }
            }
        }
        if (e.photo == null) MainButton("আপনার ছবি দিন", choose, enabled = !busy, busy = busy)
        else {
            Glass(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Text("ছবি টেনে সরান, এখানে ছোট-বড় করুন", style = Type.small, color = C.muted)
                    Slider(e.zoom, { e.move(f, 0f, 0f, it / e.zoom) }, Modifier.semantics { contentDescription = "ছবি ছোট-বড়" }, valueRange = FrameEdit.ZOOM,
                        colors = SliderDefaults.colors(thumbColor = C.accent, activeTrackColor = C.accent, inactiveTrackColor = C.soft))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SoftButton("ছবি বদলান", choose, Modifier.weight(1f), enabled = !busy)
                        SoftButton("আগের মতো", { e.reset() }, Modifier.weight(1f))
                    }
                }
            }
        }
        Title("ফ্রেম বেছে নিন")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), Arrangement.spacedBy(10.dp)) {
            list.forEach { x ->
                val on = x.id == f.id
                Column(
                    Modifier.width(100.dp).clip(RoundSmall).selectable(on, role = Role.RadioButton) { e.id = x.id; e.move(x, 0f, 0f, 1f) },
                    Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally,
                ) {
                    Image(painterResource(x.thumb), null, Modifier.size(100.dp).clip(RoundSmall).border(if (on) 3.dp else 1.dp, if (on) C.accent else C.line, RoundSmall))
                    Text(x.name, style = Type.label, color = if (on) C.accent else C.muted, maxLines = 1)
                }
            }
        }
        Title("আপনার নাম ও ওয়ার্ড")
        Glass(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    e.name, { e.name = it.take(35) }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundSmall,
                    label = { Text("নাম (না দিলেও চলবে)") },
                )
                (0..9).chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { n ->
                            val on = e.ward == n
                            val shape = RoundedCornerShape(16.dp)
                            Box(
                                Modifier.weight(1f).heightIn(min = 48.dp).clip(shape).border(if (on) 2.dp else 1.dp, if (on) C.accent else C.line, shape)
                                    .selectable(on, role = Role.RadioButton) { e.ward = n }.semantics { contentDescription = if (n == 0) "ওয়ার্ড ছাড়া" else wardName(n) },
                                Alignment.Center,
                            ) { SmallText { Text(if (n == 0) "নেই" else bn(n), style = Type.strong, color = if (on) C.accent else C.muted) } }
                        }
                    }
                }
                Note("ওয়ার্ড বেছে নিলে ছবির নিচে লেখা হবে।")
            }
        }
        if (e.photo != null) {
            MainButton("শেয়ার করুন", {
                scope.launch {
                    busy = true
                    val i = withContext(Dispatchers.IO) { runCatching { Slip.shareImage(ctx, FrameArt.make(ctx, f, e), file, "ছবি শেয়ার করুন") }.getOrNull() }
                    busy = false
                    if (i != null) ctx.open(i) else toast("শেয়ার করা গেল না।")
                }
            }, enabled = !busy, icon = R.drawable.ic_share, busy = busy)
            SoftButton("গ্যালারিতে রাখুন", {
                val p = Manifest.permission.WRITE_EXTERNAL_STORAGE
                if (Build.VERSION.SDK_INT >= 29 || ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED) save() else ask.launch(p)
            }, enabled = !busy, icon = R.drawable.ic_update)
        }
        Note("ভোট দেওয়ার পর ছবিটা বানান। ভোটকেন্দ্রের গোপন কক্ষে ছবি তুলবেন না।")
    }
}

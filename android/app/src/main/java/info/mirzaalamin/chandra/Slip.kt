package info.mirzaalamin.chandra

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.PathParser
import java.io.File
import java.io.IOException
import java.io.OutputStream

/** ওয়েবসাইটের স্লিপের মতোই একই নকশার ভোটার স্লিপ (ছবি) */
object Slip {
    private const val W = 1000
    private const val PAD = 60f
    private const val GROUP = "১২ নং চান্দ্রা ইউনিয়ন || CHANDRA"
    private const val FACEBOOK = "M9.101 23.691v-7.98H6.627v-3.667h2.474v-1.58c0-4.085 1.848-5.978 5.858-5.978.401 0 .955.042 1.468.103a8.68 8.68 0 0 1 1.141.195v3.325a8.623 8.623 0 0 0-.653-.036 26.805 26.805 0 0 0-.733-.009c-.707 0-1.259.096-1.675.309a1.686 1.686 0 0 0-.679.622c-.258.42-.374.995-.374 1.752v1.297h3.919l-.386 2.103-.287 1.564h-3.246v8.245C19.396 23.238 24 18.179 24 12.044c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.628 3.874 10.35 9.101 11.647Z"

    fun fields(v: Voter, ward: Int) = listOf(
        "নাম" to v.name, "পিতা" to v.father, "মাতা" to v.mother,
        "জন্মতারিখ" to bnDate(v.dob), "ভোটার নং" to bn(v.voterNo),
        "ওয়ার্ড" to wardName(ward), "এলাকা" to v.center,
    ).filter { it.second.isNotBlank() }

    fun draw(ctx: Context, v: Voter, ward: Int): Bitmap {
        val medium = ResourcesCompat.getFont(ctx, R.font.anek_medium)
        val bold = ResourcesCompat.getFont(ctx, R.font.anek_bold)
        val rows = fields(v, ward)
        val rowH = 64f
        val h = (330 + rows.size * rowH + 200).toInt()
        val bmp = Bitmap.createBitmap(W, h, Bitmap.Config.ARGB_8888)
        val g = Canvas(bmp)
        g.drawColor(Color.WHITE)

        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f }
        g.drawRect(20f, 20f, W - 20f, h - 20f, line)
        line.strokeWidth = 1.5f
        line.pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
        g.drawRect(34f, 34f, W - 34f, h - 34f, line)

        val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
        // y হলো লেখার মাঝের উচ্চতা
        fun text(t: String, x: Float, y: Float, size: Float, strong: Boolean, color: Int = Color.BLACK, center: Boolean = false, max: Float = 0f) {
            p.typeface = if (strong) bold else medium
            p.textSize = size
            p.color = color
            p.textAlign = if (center) Paint.Align.CENTER else Paint.Align.LEFT
            val s = if (max > 0) TextUtils.ellipsize(t, p, max, TextUtils.TruncateAt.END).toString() else t
            g.drawText(s, x, y + size * 0.33f, p)
        }
        val mid = W / 2f
        val fill = Paint()
        text("ভোটার স্লিপ", mid, 92f, 46f, true, center = true)
        text("১২নং চান্দ্রা ইউনিয়ন পরিষদ নির্বাচন", mid, 142f, 28f, false, center = true)
        g.drawRect(PAD, 180f, W - PAD, 182f, fill)
        text("ক্রমিক নং", PAD, 222f, 26f, false)
        text(bn(v.slipNo), PAD, 278f, 64f, true)
        var y = 350f
        for ((k, x) in rows) {
            text("$k:", PAD, y, 28f, false, 0xFF444444.toInt())
            text(x, PAD + 230, y, 32f, true, max = W - PAD * 2 - 230)
            y += rowH
        }
        g.drawRect(PAD, y - 20, W - PAD, y - 18.5f, fill)
        text("ভোট দিতে যাওয়ার সময় এই স্লিপটি সাথে রাখুন।", mid, y + 24, 24f, false, 0xFF333333.toInt(), center = true)

        // সৌজন্যে: [ফেসবুক আইকন] গ্রুপের নাম
        val pre = "সৌজন্যে: "
        p.typeface = bold; p.textSize = 28f
        val pw = p.measureText(pre)
        val icon = 34f
        val x0 = mid - (pw + icon + 10 + p.measureText(GROUP)) / 2
        val cy = y + 74
        text(pre, x0, cy, 28f, true)
        val fb = PathParser.createPathFromPathData(FACEBOOK)
        fb.transform(Matrix().apply { setScale(icon / 24, icon / 24); postTranslate(x0 + pw, cy - icon / 2) })
        g.drawPath(fb, Paint(Paint.ANTI_ALIAS_FLAG))
        text(GROUP, x0 + pw + icon + 10, cy, 28f, true)
        text("www.mirzaalamin.info", mid, y + 120, 24f, true, center = true)
        return bmp
    }

    private fun fileName(v: Voter, ward: Int) = "voter-slip-$ward-${digits(v.slipNo)}.png"

    private fun mime(name: String) = if (name.endsWith(".jpg")) "image/jpeg" else "image/png"
    private fun write(bmp: Bitmap, name: String, out: OutputStream) =
        if (name.endsWith(".jpg")) bmp.compress(Bitmap.CompressFormat.JPEG, 94, out) else bmp.compress(Bitmap.CompressFormat.PNG, 100, out)

    /** শেয়ারের জন্য cache-এ রেখে intent বানায়; আগের স্লিপগুলো মুছে দেয় */
    fun shareIntent(ctx: Context, bmp: Bitmap, v: Voter, ward: Int) = shareImage(ctx, bmp, fileName(v, ward), "স্লিপ শেয়ার করুন")

    fun shareImage(ctx: Context, bmp: Bitmap, name: String, title: String): Intent {
        val dir = File(ctx.cacheDir, "slips").apply { deleteRecursively(); mkdirs() }
        val f = File(dir, name)
        f.outputStream().use { write(bmp, name, it) }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).setType(mime(name)).putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        send.clipData = android.content.ClipData.newRawUri(null, uri)
        return Intent.createChooser(send, title)
    }

    /** গ্যালারিতে Pictures/Chandra ফোল্ডারে রাখে */
    fun save(ctx: Context, bmp: Bitmap, v: Voter, ward: Int) = saveImage(ctx, bmp, fileName(v, ward))

    fun saveImage(ctx: Context, bmp: Bitmap, name: String) {
        if (Build.VERSION.SDK_INT >= 29) {
            val r = ctx.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, mime(name))
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Chandra")
            }
            val uri = r.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: throw IOException("insert")
            try {
                (r.openOutputStream(uri) ?: throw IOException("open")).use { write(bmp, name, it) }
            } catch (e: IOException) {
                r.delete(uri, null, null)
                throw e
            }
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Chandra")
            dir.mkdirs()
            val f = File(dir, name)
            f.outputStream().use { write(bmp, name, it) }
            MediaScannerConnection.scanFile(ctx, arrayOf(f.path), null, null)
        }
    }
}

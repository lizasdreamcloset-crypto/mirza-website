package info.mirzaalamin.chandra

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** লাইট আর ডার্ক মোডের রং */
@Immutable
class Palette(
    val dark: Boolean,
    val bg: Color, val glowA: Color, val glowB: Color,
    val ink: Color, val muted: Color, val accent: Color, val soft: Color, val red: Color, val line: Color,
    val glassTop: Color, val glassBottom: Color, val edgeTop: Color, val edgeBottom: Color, val shadow: Color, val bar: Color,
) {
    val glass = Brush.verticalGradient(listOf(glassTop, glassBottom))
    val edge = Brush.verticalGradient(listOf(edgeTop, edgeBottom))
}

private val Light = Palette(
    dark = false,
    bg = Color(0xFFF2F6F1), glowA = Color(0x739CDFC1), glowB = Color(0x66F7D98C),
    ink = Color(0xFF12211B), muted = Color(0xFF53635B), accent = Color(0xFF0B5A41), soft = Color(0xFFDDEEE4), red = Color(0xFFB3261E), line = Color(0x1A0B4A36),
    glassTop = Color(0xE6FFFFFF), glassBottom = Color(0xB8FFFFFF), edgeTop = Color.White, edgeBottom = Color(0x240B4A36), shadow = Color(0x1F0B4A36), bar = Color(0xFFFDFEFC),
)
private val Dark = Palette(
    dark = true,
    bg = Color(0xFF07130F), glowA = Color(0x8C0F5C43), glowB = Color(0x4D7A5C17),
    ink = Color(0xFFEAF4EE), muted = Color(0xFFA7BAB0), accent = Color(0xFF66D9AA), soft = Color(0xFF16382C), red = Color(0xFFFF8F85), line = Color(0x1FFFFFFF),
    glassTop = Color(0x1FFFFFFF), glassBottom = Color(0x0FFFFFFF), edgeTop = Color(0x40FFFFFF), edgeBottom = Color(0x12FFFFFF), shadow = Color.Transparent, bar = Color(0xFF10241C),
)

private val LocalPalette = staticCompositionLocalOf { Light }
val C: Palette @Composable @ReadOnlyComposable get() = LocalPalette.current

/** দুই মোডেই একই থাকে */
object Brand {
    val gold = Color(0xFFE9B949)
    val onGold = Color(0xFF1D1602)
    val onGreen = Color.White
    val onGreenMuted = Color(0xFFCFE6DB)
    val green = Brush.linearGradient(listOf(Color(0xFF12825C), Color(0xFF0B4A36)))
    val hero = Brush.linearGradient(listOf(Color(0xFF14805C), Color(0xFF0B4A36), Color(0xFF06291E)))
    val goldFill = Brush.linearGradient(listOf(Color(0xFFFBD976), Color(0xFFE9AE35)))
}

private val Anek = FontFamily(Font(R.font.anek_medium, FontWeight.Medium), Font(R.font.anek_bold, FontWeight.Bold))

/** লেখার মাপ: সব পাতায় শুধু এগুলোই ব্যবহার হয় */
object Type {
    val base = TextStyle(fontFamily = Anek, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 25.sp)
    val strong = base.copy(fontWeight = FontWeight.Bold)
    val small = base.copy(fontSize = 15.sp, lineHeight = 22.sp)
    val label = base.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 19.sp)
    val card = base.copy(fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 27.sp)
    val section = base.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 29.sp)
    val number = base.copy(fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp)
    val title = base.copy(fontWeight = FontWeight.Bold, fontSize = 29.sp, lineHeight = 38.sp)
}

@Composable
fun isDark(choice: Int) = when (choice) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }

@Composable
fun ChandraTheme(dark: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) Dark else Light
    val scheme = if (dark) darkColorScheme(
        primary = p.accent, onPrimary = Color(0xFF04231A), background = p.bg, surface = p.bg, onSurface = p.ink, onSurfaceVariant = p.muted, outline = Color(0xFF5C7268), error = p.red,
    ) else lightColorScheme(
        primary = p.accent, onPrimary = Color.White, background = p.bg, surface = p.bg, onSurface = p.ink, onSurfaceVariant = p.muted, outline = Color(0xFF8A9A92), error = p.red,
    )
    MaterialTheme(scheme, typography = Typography(bodyLarge = Type.base, bodySmall = Type.small, labelLarge = Type.strong)) {
        CompositionLocalProvider(LocalPalette provides p, LocalContentColor provides p.ink, LocalTextStyle provides Type.base, content = content)
    }
}

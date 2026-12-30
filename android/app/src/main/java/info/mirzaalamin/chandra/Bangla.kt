package info.mirzaalamin.chandra

import java.util.Calendar
import java.util.GregorianCalendar

fun bn(n: Int) = bn(n.toString())
fun bn(s: String) = s.map { if (it in '0'..'9') '০' + (it - '0') else it }.joinToString("")

/** ২৯১৯৬ থেকে ২৯,১৯৬ (হাজার, লাখ, কোটি) */
fun bnGroup(n: Int): String {
    val s = n.toString()
    if (s.length <= 3) return bn(s)
    return bn(s.dropLast(3).reversed().chunked(2).joinToString(",").reversed() + "," + s.takeLast(3))
}

/** বাংলা বা ইংরেজি সংখ্যা থেকে শুধু ইংরেজি অঙ্ক */
fun digits(s: String) = s.mapNotNull {
    when (it) { in '0'..'9' -> it; in '০'..'৯' -> '0' + (it - '০'); else -> null }
}.joinToString("")

fun wardName(n: Int) = "${bn(n)} নং ওয়ার্ড"

/** 1990-02-05 থেকে ০৫/০২/১৯৯০ */
fun bnDate(iso: String): String {
    val p = iso.split("-")
    return if (p.size == 3) bn("${p[2]}/${p[1]}/${p[0]}") else bn(iso)
}

sealed interface Dob {
    data object Empty : Dob
    data object Partial : Dob
    data object Invalid : Dob
    data class Ok(val iso: String) : Dob
}

fun parseDob(day: String, month: String, year: String): Dob {
    if (day.isEmpty() && month.isEmpty() && year.isEmpty()) return Dob.Empty
    if (day.isEmpty() || month.isEmpty() || year.length != 4) return Dob.Partial
    val (d, m, y) = listOf(day.toInt(), month.toInt(), year.toInt())
    if (y !in 1900..Calendar.getInstance().get(Calendar.YEAR)) return Dob.Invalid
    return try {
        GregorianCalendar(y, m - 1, d).apply { isLenient = false }.time
        Dob.Ok("%04d-%02d-%02d".format(java.util.Locale.ROOT, y, m, d))
    } catch (_: IllegalArgumentException) {
        Dob.Invalid
    }
}

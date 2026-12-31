package info.mirzaalamin.chandra

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Base64

/** pack.txt আর norm.txt আসল Postgres-এ offline.sql ও schema.sql চালিয়ে বানানো (নামগুলো বানানো) */
class OfflineTest {
    private fun res(n: String) = javaClass.classLoader!!.getResource(n)!!.readText()

    @Test fun packFromServer() {
        val p = Offline.parse(Offline.open(Base64.getDecoder().decode(res("pack.txt").trim()), "ab".repeat(32)))
        assertEquals(1, p.ward)
        assertEquals(12, p.voters.size)
        val v = p.voters.first { it.slipNo == "0001" }
        assertEquals(Voter("আল-আমিন 1", "পিতা নাম 1", "মাতা নাম", "1970-01-02", "13022331921", "0001", "বাখরপুর (০২২৩) · পুরুষ তালিকা"), v)
        val n = p.voters.map { Offline.norm(it.name) }
        fun find(q: String, d: String? = null) = Offline.match(p.voters, n, q, d).map { it.slipNo }.sorted()
        assertEquals(listOf("0001", "0007"), find("আলামিন"))
        assertEquals(listOf("0006", "0012"), find("করিম"))
        assertEquals(listOf("0007"), find("আল আমিন", "1970-01-08"))
        assertEquals(listOf("0003"), find("", "1970-01-04"))
        assertEquals(emptyList<String>(), find("ক"))
    }

    @Test fun sameNormAsServer() = res("norm.txt").trim().lines().forEach { l ->
        val (a, b) = l.split('|')
        assertEquals(a, b, Offline.norm(a))
    }
}

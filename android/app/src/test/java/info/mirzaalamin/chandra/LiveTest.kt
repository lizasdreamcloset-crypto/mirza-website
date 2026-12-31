package info.mirzaalamin.chandra

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LiveTest {
    @Test fun adminLists() {
        val l = Live.parse(
            """[{"key":"app_numbers","value":[{"name":"পরিষদ","phone":"০১৭০০-০০০০০০"},{"name":"ফাঁকা","phone":""}]},
            {"key":"app_notices","value":[{"title":"সভা","date":"","text":null},{"title":"","text":""}]},
            {"key":"app_markets","value":"ভুল"},{"key":"election","value":{"at":"2027-01-21T09:00:00+06:00","hours":7}}]""",
        )
        assertEquals(listOf("01700000000"), l.numbers.map { dial(it.phone) })
        assertEquals(listOf(Notice("সভা", "", "")), l.notices)
        assertEquals(0, l.markets.size)
        assertEquals(Live.VOTE_AT + 3_600_000, l.voteAt)
        assertEquals(7, l.voteHours)
        assertEquals(Live(), Live.parse("[]"))
        assertEquals(Live.VOTE_AT, Live.parse("""[{"key":"election","value":{"at":"","hours":8}}]""").voteAt)
    }

    @Test fun countdown() {
        assertEquals(listOf(1, 1, 1, 5), remaining(0, 90_065_000))
        assertEquals(listOf(0, 0, 0, 1), remaining(0, 1))
        assertNull(remaining(5, 5))
        assertEquals("+8801700000000", dial("+880 1700-000000"))
    }
}

class FramesOffTest {
    @org.junit.Test fun adminCanHideDesigns() {
        val l = Live.parse("""[{"key":"frames","value":{"off":["ink","box"],"vote":false,"support":true}}]""")
        org.junit.Assert.assertEquals(listOf("gold", "flag", "seal", "rosette"), l.frames.map { it.id })
        org.junit.Assert.assertEquals(6, Live.parse("[]").frames.size)
    }
}

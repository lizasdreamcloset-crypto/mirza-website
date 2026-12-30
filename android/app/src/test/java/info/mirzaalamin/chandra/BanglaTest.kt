package info.mirzaalamin.chandra

import org.junit.Assert.assertEquals
import org.junit.Test

class BanglaTest {
    @Test fun numbers() {
        assertEquals("৪২০৪", bn(4204))
        assertEquals(listOf("৯৯৯", "২৯,১৯৬", "১২,৩৪,৫৬৭"), listOf(999, 29196, 1234567).map(::bnGroup))
        assertEquals("1990", digits("১৯9০ "))
        assertEquals("০৫/০২/১৯৯০", bnDate("1990-02-05"))
    }

    @Test fun dob() {
        assertEquals(Dob.Empty, parseDob("", "", ""))
        assertEquals(Dob.Partial, parseDob("5", "", "1990"))
        assertEquals(Dob.Partial, parseDob("5", "2", "90"))
        assertEquals(Dob.Invalid, parseDob("31", "2", "1990"))
        assertEquals(Dob.Invalid, parseDob("0", "2", "1990"))
        assertEquals(Dob.Invalid, parseDob("5", "13", "1990"))
        assertEquals(Dob.Ok("2000-02-29"), parseDob("29", "2", "2000"))
        assertEquals(Dob.Ok("1990-02-05"), parseDob("5", "2", "1990"))
    }
}

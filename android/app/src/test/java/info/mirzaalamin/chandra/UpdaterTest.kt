package info.mirzaalamin.chandra

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdaterTest {
    private val json = """{"versionCode":3,"versionName":"1.2","notes":"n","sha256":"ab"}"""

    @Test fun onlyNewer() {
        assertEquals("1.2", Updater.parse(json, 2)?.name)
        assertNull(Updater.parse(json, 3))
        assertNull(Updater.parse(json, 4))
    }
}

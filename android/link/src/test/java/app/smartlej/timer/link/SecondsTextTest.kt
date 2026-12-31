package app.smartlej.timer.link

import org.junit.Assert.assertEquals
import org.junit.Test

class SecondsTextTest {

    @Test
    fun timeIsShownWithHundredthsCutLikeOnTheDevice() {
        assertEquals("4.82", secondsTextOf(4829))
        assertEquals("12.05", secondsTextOf(12050))
    }
}

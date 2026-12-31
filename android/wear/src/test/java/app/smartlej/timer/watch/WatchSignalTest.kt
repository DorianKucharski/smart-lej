package app.smartlej.timer.watch

import app.smartlej.timer.link.LiveReading
import app.smartlej.timer.link.RunPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WatchSignalTest {

    private val ready = LiveReading(RunPhase.READY, 4820, 500, 3)
    private val flowing = LiveReading(RunPhase.FLOWING, 180, 56, 3)
    private val paused = LiveReading(RunPhase.PAUSED, 5100, 510, 3)

    @Test
    fun startOfRunIsSignalled() {
        assertEquals(WatchSignal.RUN_STARTED, signalBetween(ready, flowing))
    }

    @Test
    fun keptRunIsSignalled() {
        assertEquals(WatchSignal.RUN_WAS_KEPT, signalBetween(paused, LiveReading(RunPhase.READY, 5100, 510, 4)))
    }

    @Test
    fun droppedRunIsSilent() {
        assertNull(signalBetween(paused, ready))
    }

    @Test
    fun pauseAndNewFlowInOneRunAreSilent() {
        assertNull(signalBetween(flowing, paused))
        assertNull(signalBetween(paused, flowing))
    }

    @Test
    fun firstReadingAfterConnectionIsSilent() {
        assertNull(signalBetween(null, flowing))
        assertNull(signalBetween(flowing, null))
    }
}
